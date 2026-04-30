package com.example.millionaire

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.millionaire.data.QuestionDao
import com.example.millionaire.data.QuestionEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

sealed class GameState {
    object Loading : GameState()
    data class Success(
        val question: Question,
        val level: Int,
        val prize: String,
        val prizeList: List<String>
    ) : GameState()
    data class Win(val totalPrize: String) : GameState()
    data class GameOver(val prize: String) : GameState()
    data class Error(val error: String) : GameState()
}

@HiltViewModel
class GameViewModel @Inject constructor(
    private val dao: QuestionDao
) : ViewModel() {
    private val _state = MutableStateFlow<GameState>(GameState.Loading)
    val state: StateFlow<GameState> = _state
    
    private var currentLevel = 1
    private val prizes = listOf(
        "0", "100", "200", "300", "500", "1,000",
        "2,000", "4,000", "8,000", "16,000", "32,000",
        "64,000", "125,000", "250,000", "500,000", "1,000,000"
    )

    private val questionPool = mutableMapOf<Int, Question>()

    init {
        preloadAndStart()
    }

    private fun preloadAndStart() {
        viewModelScope.launch {
            // Быстрая загрузка всего, что есть в БД, в память
            withContext(Dispatchers.IO) {
                for (l in 1..15) {
                    dao.getRandomQuestion(l)?.let { localQ ->
                        questionPool[l] = Question(
                            localQ.id, localQ.question, localQ.options.split(","),
                            localQ.correctAnswerIndex, localQ.difficultyLevel
                        )
                    }
                }
            }
            fetchQuestion()
            
            // В фоне обновляем пул из сети, если чего-то не хватает
            launch(Dispatchers.IO) {
                for (l in 1..15) {
                    try {
                        val remoteQ = Network.api.getQuestion(l)
                        dao.insertQuestions(listOf(
                            QuestionEntity(remoteQ.id, remoteQ.question, remoteQ.options.joinToString(","), remoteQ.correctAnswerIndex, remoteQ.difficultyLevel)
                        ))
                        // Если в пуле еще нет вопроса для этого уровня, кладем
                        if (!questionPool.containsKey(l)) {
                            questionPool[l] = remoteQ
                        }
                    } catch (e: Exception) {}
                }
            }
        }
    }

    fun fetchQuestion() {
        if (currentLevel > 15) {
            _state.value = GameState.Win(prizes.last())
            return
        }

        val cached = questionPool[currentLevel]
        if (cached != null) {
            emitSuccess(cached)
        } else {
            viewModelScope.launch {
                _state.value = GameState.Loading
                // Если в пуле нет, пробуем еще раз из БД (вдруг только что записали)
                val localQ = withContext(Dispatchers.IO) { dao.getRandomQuestion(currentLevel) }
                if (localQ != null) {
                    val q = Question(localQ.id, localQ.question, localQ.options.split(","), localQ.correctAnswerIndex, localQ.difficultyLevel)
                    questionPool[currentLevel] = q
                    emitSuccess(q)
                } else {
                    _state.value = GameState.Error("Вопросы загружаются... Попробуйте через секунду.")
                }
            }
        }
    }

    private fun emitSuccess(q: Question) {
        _state.value = GameState.Success(
            question = q,
            level = currentLevel,
            prize = prizes[currentLevel],
            prizeList = prizes.drop(1).reversed()
        )
    }

    fun answer(index: Int, correct: Int) {
        if (index == correct) {
            if (currentLevel == 15) {
                _state.value = GameState.Win(prizes.last())
            } else {
                currentLevel++
                fetchQuestion()
            }
        } else {
            val finalPrize = getGuaranteedPrize(currentLevel)
            _state.value = GameState.GameOver(finalPrize)
        }
    }

    private fun getGuaranteedPrize(level: Int): String {
        return when {
            level > 10 -> prizes[10] // 32,000
            level > 5 -> prizes[5]   // 1,000
            else -> prizes[0]         // 0
        }
    }
    
    fun restart() {
        currentLevel = 1
        fetchQuestion()
    }
}

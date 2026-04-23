package com.example.millionaire

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewModelScope
import com.example.millionaire.data.QuestionDao
import com.example.millionaire.data.QuestionEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class GameState {
    object Loading : GameState()
    data class Success(val question: Question) : GameState()
    data class Error(val error: String) : GameState()
}

class GameViewModel(private val dao: QuestionDao) : ViewModel() {
    private val _state = MutableStateFlow<GameState>(GameState.Loading)
    val state: StateFlow<GameState> = _state
    private var currentLevel = 1

    init {
        fetchQuestion()
    }

    fun fetchQuestion() {
        viewModelScope.launch {
            _state.value = GameState.Loading
            try {
                // 1. Пытаемся взять из сети
                val q = Network.api.getQuestion(currentLevel)
                
                // Сохраняем свежий вопрос в локальную БД
                dao.insertQuestions(listOf(
                    QuestionEntity(
                        q.id,
                        q.question,
                        q.options.joinToString(","),
                        q.correctAnswerIndex,
                        q.difficultyLevel
                    )
                ))
                
                _state.value = GameState.Success(q)
            } catch (e: Exception) {
                // 2. Если сети нет, идем в локальную БД
                val localQ = dao.getRandomQuestion(currentLevel)
                if (localQ != null) {
                    _state.value = GameState.Success(Question(
                        localQ.id, localQ.question, localQ.options.split(","), localQ.correctAnswerIndex, localQ.difficultyLevel
                    ))
                } else {
                    _state.value = GameState.Error("Оффлайн режим: вопросы этого уровня еще не загружены")
                }
            }
        }
    }

    fun answer(index: Int, correct: Int) {
        if (index == correct) {
            currentLevel++
            fetchQuestion()
        } else {
            currentLevel = 1
            _state.value = GameState.Error("Game Over")
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(
                modelClass: Class<T>,
                extras: CreationExtras
            ): T {
                val application = checkNotNull(extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]) as MillionaireApp
                return GameViewModel(application.database.questionDao()) as T
            }
        }
    }
}
package com.example.millionaire

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.lifecycleScope
import com.example.millionaire.data.AppDatabase
import com.example.millionaire.data.QuestionEntity
import com.example.millionaire.ui.theme.MillionaireTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = AppDatabase.getDatabase(this)
        lifecycleScope.launch(Dispatchers.IO) {
            val dao = db.questionDao()
            dao.insertQuestions(listOf(
                QuestionEntity(
                    1,
                    "Как называется столица России?",
                    "Санкт-Петербург,Москва,Новосибирск,Екатеринбург",
                    1,
                    1
                ),
                QuestionEntity(2, "Сколько планет в Солнечной системе?", "7,8,9,10", 1, 2),
                QuestionEntity(
                    3,
                    "Кто написал \"Войну и мир\"?",
                    "Пушкин,Достоевский,Толстой,Чехов",
                    2,
                    3
                )
            ))
        }

        setContent {
            MillionaireTheme {
                GameScreen()
            }
        }
    }
}
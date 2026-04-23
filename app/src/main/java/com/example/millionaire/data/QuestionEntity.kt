package com.example.millionaire.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "questions")
data class QuestionEntity(
    @PrimaryKey val id: Int,
    val question: String,
    val options: String,
    val correctAnswerIndex: Int,
    val difficultyLevel: Int
)
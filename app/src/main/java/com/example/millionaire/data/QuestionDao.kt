package com.example.millionaire.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface QuestionDao {
    @Query("SELECT * FROM questions WHERE difficultyLevel = :level ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandomQuestion(level: Int): QuestionEntity?

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertQuestions(questions: List<QuestionEntity>)
}
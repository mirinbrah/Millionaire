package com.example.millionaire

import android.app.Application
import com.example.millionaire.data.AppDatabase

class MillionaireApp : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
}
package com.example.millionaire

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun GameScreen(vm: GameViewModel = hiltViewModel()) {
    val state by vm.state.collectAsState()

    Surface(modifier = Modifier.fillMaxSize()) {
        when (val s = state) {
            is GameState.Loading -> Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                CircularProgressIndicator()
            }

            is GameState.Success -> Row(modifier = Modifier.fillMaxSize()) {
                // Основная игровая зона
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Question ${s.level}",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "For: ${s.prize} RUB",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFFDAA520)
                    )
                    Spacer(Modifier.height(32.dp))
                    Text(
                        text = s.question.question,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(Modifier.height(32.dp))
                    s.question.options.forEachIndexed { i, opt ->
                        Button(
                            onClick = { vm.answer(i, s.question.correctAnswerIndex) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Text(opt)
                        }
                    }
                }

                // Боковая панель с призами
                Box(
                    modifier = Modifier
                        .width(120.dp)
                        .fillMaxHeight()
                        .background(Color(0xFF1A1A1A))
                        .padding(8.dp)
                ) {
                    LazyColumn(reverseLayout = false) {
                        itemsIndexed(s.prizeList) { index, prize ->
                            val levelFromBottom = 15 - index
                            val isCurrent = levelFromBottom == s.level
                            val isGuaranteed = levelFromBottom == 5 || levelFromBottom == 10 || levelFromBottom == 15
                            
                            Text(
                                text = "$levelFromBottom: $prize",
                                color = when {
                                    isCurrent -> Color.Yellow
                                    isGuaranteed -> Color.White
                                    else -> Color.Gray
                                },
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            is GameState.GameOver -> EndGameScreen("GAME OVER", "Your prize: ${s.prize}", vm)
            is GameState.Win -> EndGameScreen("CONGRATULATIONS!", "You are a millionaire!\n${s.totalPrize} RUB", vm)
            is GameState.Error -> EndGameScreen("ERROR", s.error, vm)
        }
    }
}

@Composable
fun EndGameScreen(title: String, message: String, vm: GameViewModel) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.error)
        Spacer(Modifier.height(16.dp))
        Text(message, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(32.dp))
        Button(onClick = { vm.restart() }) {
            Text("Try Again")
        }
    }
}

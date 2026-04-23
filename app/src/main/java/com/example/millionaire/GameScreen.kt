package com.example.millionaire

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun GameScreen(vm: GameViewModel = viewModel(factory = GameViewModel.Factory)) {
    val state by vm.state.collectAsState()

    Surface(modifier = Modifier.fillMaxSize()) {
        when (val s = state) {
            is GameState.Loading -> Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                CircularProgressIndicator()
            }

            is GameState.Error -> Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(s.error, color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(16.dp))
                Button(onClick = { vm.fetchQuestion() }) {
                    Text("Restart")
                }
            }

            is GameState.Success -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Level: ${s.question.difficultyLevel}",
                    style = MaterialTheme.typography.titleLarge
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
        }
    }
}
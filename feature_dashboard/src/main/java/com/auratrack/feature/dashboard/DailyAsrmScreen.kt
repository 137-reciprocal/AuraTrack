package com.auratrack.feature.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

/**
 * Daily ASRM Survey Screen (Section 7.3.4).
 * 5-item Altman Self-Rating Mania Scale.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyAsrmScreen(
    onSaved: () -> Unit,
    viewModel: DailyAsrmViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daily Self-Rating") }
            )
        },
        modifier = modifier
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        "Please answer these 5 questions about how you've felt today:",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                item {
                    AsrmQuestion(
                        question = "1. How would you describe your mood?",
                        selectedScore = uiState.moodScore,
                        onScoreSelected = { viewModel.updateMoodScore(it) }
                    )
                }

                item {
                    AsrmQuestion(
                        question = "2. How confident have you felt?",
                        selectedScore = uiState.selfConfidenceScore,
                        onScoreSelected = { viewModel.updateSelfConfidenceScore(it) }
                    )
                }

                item {
                    AsrmQuestion(
                        question = "3. How much sleep did you need?",
                        selectedScore = uiState.sleepScore,
                        onScoreSelected = { viewModel.updateSleepScore(it) }
                    )
                }

                item {
                    AsrmQuestion(
                        question = "4. How talkative have you been?",
                        selectedScore = uiState.speechScore,
                        onScoreSelected = { viewModel.updateSpeechScore(it) }
                    )
                }

                item {
                    AsrmQuestion(
                        question = "5. How active have you been?",
                        selectedScore = uiState.activityScore,
                        onScoreSelected = { viewModel.updateActivityScore(it) }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    viewModel.saveEntry()
                    onSaved()
                },
                enabled = uiState.canSave,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Today's Score")
            }
        }
    }
}

@Composable
private fun AsrmQuestion(
    question: String,
    selectedScore: Int?,
    onScoreSelected: (Int) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(question, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                (0..4).forEach { score ->
                    FilterChip(
                        selected = selectedScore == score,
                        onClick = { onScoreSelected(score) },
                        label = { Text(score.toString()) }
                    )
                }
            }
        }
    }
}

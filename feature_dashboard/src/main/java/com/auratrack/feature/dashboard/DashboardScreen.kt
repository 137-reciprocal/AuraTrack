package com.auratrack.feature.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottomAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStartAxis
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberColumnCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.common.component.rememberLineComponent
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.columnSeries
import com.patrykandpatrick.vico.core.cartesian.data.lineSeries
import com.patrykandpatrick.vico.core.common.component.ShapeComponent
import com.patrykandpatrick.vico.core.common.shape.Shape

/**
 * Dashboard screen (Section 7.3.3).
 * Displays insights and visualizations of all tracked data.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToAsrm: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Your Dashboard") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToAsrm) {
                Icon(Icons.Default.Add, "Log Daily Score")
            }
        },
        modifier = modifier
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Pattern Analysis Card
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Today's Insight",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(Modifier.height(8.dp))

                        if (uiState.isLoading) {
                            CircularProgressIndicator()
                        } else if (!uiState.baselineEstablished) {
                            // Show baseline learning message (Section 3.3)
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "Learning",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "AuraTrack is learning your personal baseline.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Keep logging your data! Insights will unlock in ${uiState.daysUntilBaseline} day${if (uiState.daysUntilBaseline != 1) "s" else ""}.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            Text(
                                text = uiState.latestInsight ?: "No insights yet. Keep tracking!",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            // Activity Trends Card
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Activity Trends (7 Days)",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(Modifier.height(16.dp))

                        if (uiState.last7DaysSteps.isNotEmpty()) {
                            Text(
                                "Daily Steps",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.height(8.dp))

                            val stepsModelProducer = remember { CartesianChartModelProducer.build() }
                            stepsModelProducer.tryRunTransaction {
                                columnSeries { series(uiState.last7DaysSteps.map { it.toDouble() }) }
                            }

                            CartesianChartHost(
                                chart = rememberCartesianChart(
                                    rememberColumnCartesianLayer(),
                                    startAxis = rememberStartAxis(),
                                    bottomAxis = rememberBottomAxis()
                                ),
                                modelProducer = stepsModelProducer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                            )

                            Spacer(Modifier.height(16.dp))
                        }

                        if (uiState.last7DaysActivityVariability.isNotEmpty()) {
                            Text(
                                "Activity Variability",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.height(8.dp))

                            val variabilityModelProducer = remember { CartesianChartModelProducer.build() }
                            variabilityModelProducer.tryRunTransaction {
                                lineSeries { series(uiState.last7DaysActivityVariability.map { it.toDouble() }) }
                            }

                            CartesianChartHost(
                                chart = rememberCartesianChart(
                                    rememberLineCartesianLayer(),
                                    startAxis = rememberStartAxis(),
                                    bottomAxis = rememberBottomAxis()
                                ),
                                modelProducer = variabilityModelProducer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                            )
                        }

                        if (uiState.last7DaysSteps.isEmpty() && uiState.last7DaysActivityVariability.isEmpty()) {
                            Text(
                                "No activity data yet",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            // Sleep & Circadian Card
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Sleep & Circadian",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(Modifier.height(16.dp))

                        if (uiState.last7DaysSleepDuration.isNotEmpty()) {
                            Text(
                                "Sleep Duration (hours)",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.height(8.dp))

                            val sleepModelProducer = remember { CartesianChartModelProducer.build() }
                            sleepModelProducer.tryRunTransaction {
                                columnSeries { series(uiState.last7DaysSleepDuration.map { it.toDouble() }) }
                            }

                            CartesianChartHost(
                                chart = rememberCartesianChart(
                                    rememberColumnCartesianLayer(),
                                    startAxis = rememberStartAxis(),
                                    bottomAxis = rememberBottomAxis()
                                ),
                                modelProducer = sleepModelProducer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                            )

                            Spacer(Modifier.height(16.dp))
                        }

                        if (uiState.last7DaysCircadianShift.isNotEmpty()) {
                            Text(
                                "Circadian Phase Shift (hours)",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.height(8.dp))

                            val circadianModelProducer = remember { CartesianChartModelProducer.build() }
                            circadianModelProducer.tryRunTransaction {
                                lineSeries { series(uiState.last7DaysCircadianShift.map { it.toDouble() }) }
                            }

                            CartesianChartHost(
                                chart = rememberCartesianChart(
                                    rememberLineCartesianLayer(),
                                    startAxis = rememberStartAxis(),
                                    bottomAxis = rememberBottomAxis()
                                ),
                                modelProducer = circadianModelProducer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                            )
                        }

                        if (uiState.last7DaysSleepDuration.isEmpty() && uiState.last7DaysCircadianShift.isEmpty()) {
                            Text(
                                "No sleep data yet",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            // ASRM & Heart Rate Card
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Reported & Vital",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(Modifier.height(16.dp))

                        if (uiState.last7DaysAsrmScore.isNotEmpty()) {
                            Text(
                                "ASRM Score (alert > 5)",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.height(8.dp))

                            val asrmModelProducer = remember { CartesianChartModelProducer.build() }
                            asrmModelProducer.tryRunTransaction {
                                lineSeries { series(uiState.last7DaysAsrmScore.map { it.toDouble() }) }
                            }

                            CartesianChartHost(
                                chart = rememberCartesianChart(
                                    rememberLineCartesianLayer(),
                                    startAxis = rememberStartAxis(),
                                    bottomAxis = rememberBottomAxis()
                                ),
                                modelProducer = asrmModelProducer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                            )

                            Spacer(Modifier.height(16.dp))
                        }

                        if (uiState.last7DaysHeartRate.isNotEmpty()) {
                            Text(
                                "Resting Heart Rate (alert > 60)",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.height(8.dp))

                            val hrModelProducer = remember { CartesianChartModelProducer.build() }
                            hrModelProducer.tryRunTransaction {
                                lineSeries { series(uiState.last7DaysHeartRate.map { it.toDouble() }) }
                            }

                            CartesianChartHost(
                                chart = rememberCartesianChart(
                                    rememberLineCartesianLayer(),
                                    startAxis = rememberStartAxis(),
                                    bottomAxis = rememberBottomAxis()
                                ),
                                modelProducer = hrModelProducer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                            )
                        }

                        if (uiState.last7DaysAsrmScore.isEmpty() && uiState.last7DaysHeartRate.isEmpty()) {
                            Text(
                                "No reported data yet. Log your daily ASRM score using the + button.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

package com.auratrack.feature.onboarding

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * Mandatory disclaimer screen (Section 2.1).
 * User must read and acknowledge before proceeding.
 */
@Composable
fun OnboardingDisclaimerScreen(onAcknowledge: () -> Unit) {
    val scrollState = rememberScrollState()
    var acknowledged by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Filled.Warning,
            contentDescription = "Warning",
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(40.dp)
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "Important Acknowledgement",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "AuraTrack is a General Wellness Tool. It is NOT a medical device.",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "AuraTrack is designed to help you track and visualize patterns in your daily activity, sleep, and self-reported mood. It is intended for informational and educational purposes only.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "This app DOES NOT:",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 8.dp)
        )
        Text(
            "- Provide medical advice, diagnoses, or treatment.\n" +
            "- Predict or diagnose a medical condition, including manic or depressive episodes.\n" +
            "- Replace or substitute for the care of a qualified healthcare professional.",
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "Do not use this app for self-diagnosis or as a substitute for consulting your doctor. The information provided may not be complete. If you are experiencing a medical or mental health emergency, please contact 911 or your healthcare provider immediately.",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )
        Spacer(Modifier.height(24.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { acknowledged = !acknowledged }
                .padding(vertical = 8.dp)
        ) {
            Checkbox(
                checked = acknowledged,
                onCheckedChange = { acknowledged = it }
            )
            Spacer(Modifier.width(8.dp))
            Text(
                "I understand and acknowledge these terms.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onAcknowledge,
            enabled = acknowledged,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Continue")
        }
    }
}

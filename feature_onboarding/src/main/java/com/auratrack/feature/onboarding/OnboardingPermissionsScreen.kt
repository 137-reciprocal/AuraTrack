package com.auratrack.feature.onboarding

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.HeartRateRecord
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.records.StepsRecord

/**
 * Permissions request screen for Health Connect (Section 7.3.2).
 * Requests READ permissions for Sleep, Steps, and Heart Rate.
 */
@Composable
fun OnboardingPermissionsScreen(
    onRequestPermissions: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity
    var permissionsGranted by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Define required Health Connect permissions (Section 3.1)
    val requiredPermissions = setOf(
        HealthPermission.getReadPermission(StepsRecord::class),
        HealthPermission.getReadPermission(SleepSessionRecord::class),
        HealthPermission.getReadPermission(HeartRateRecord::class)
    )

    // Create Health Connect client
    val healthConnectClient = remember {
        if (activity != null && HealthConnectClient.isAvailable(context)) {
            HealthConnectClient.getOrCreate(context)
        } else {
            null
        }
    }

    // Permission request launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract()
    ) { granted ->
        if (granted.containsAll(requiredPermissions)) {
            permissionsGranted = true
            onRequestPermissions()
        } else {
            errorMessage = "Some permissions were denied. AuraTrack needs all permissions to function properly."
        }
    }

    fun handleRequestPermissions() {
        if (healthConnectClient == null) {
            errorMessage = "Health Connect is not available on this device. Please install or update Health Connect from the Play Store."
            return
        }

        if (activity == null) {
            errorMessage = "Unable to request permissions"
            return
        }

        // Launch permission request
        permissionLauncher.launch(requiredPermissions)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Connect Your Data",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "AuraTrack works by analyzing your on-device data from Health Connect. Your data never leaves your phone.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Required Permissions:",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(8.dp))
                Text("• Sleep data", style = MaterialTheme.typography.bodyMedium)
                Text("• Step count", style = MaterialTheme.typography.bodyMedium)
                Text("• Heart rate", style = MaterialTheme.typography.bodyMedium)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = { handleRequestPermissions() },
            modifier = Modifier.fillMaxWidth(),
            enabled = healthConnectClient != null
        ) {
            Text("Request Permissions")
        }

        errorMessage?.let { message ->
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Skip button for development/testing
        TextButton(onClick = onRequestPermissions) {
            Text("Skip for now (Development)")
        }
    }
}

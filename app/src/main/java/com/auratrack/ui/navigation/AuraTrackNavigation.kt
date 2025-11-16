package com.auratrack.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.auratrack.feature.dashboard.DailyAsrmScreen
import com.auratrack.feature.dashboard.DashboardScreen
import com.auratrack.feature.onboarding.LoginScreen
import com.auratrack.feature.onboarding.OnboardingDisclaimerScreen
import com.auratrack.feature.onboarding.OnboardingPermissionsScreen

/**
 * Navigation routes for AuraTrack.
 */
sealed class AuraTrackRoute(val route: String) {
    object Disclaimer : AuraTrackRoute("disclaimer")
    object Login : AuraTrackRoute("login")
    object Permissions : AuraTrackRoute("permissions")
    object Dashboard : AuraTrackRoute("dashboard")
    object DailyAsrm : AuraTrackRoute("daily_asrm")
}

/**
 * Main navigation graph for AuraTrack.
 */
@Composable
fun AuraTrackNavHost(
    navController: NavHostController,
    startDestination: String = AuraTrackRoute.Disclaimer.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(AuraTrackRoute.Disclaimer.route) {
            OnboardingDisclaimerScreen(
                onAcknowledge = {
                    navController.navigate(AuraTrackRoute.Login.route) {
                        popUpTo(AuraTrackRoute.Disclaimer.route) { inclusive = true }
                    }
                }
            )
        }

        composable(AuraTrackRoute.Login.route) {
            LoginScreen(
                onSignInClick = {
                    navController.navigate(AuraTrackRoute.Permissions.route) {
                        popUpTo(AuraTrackRoute.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(AuraTrackRoute.Permissions.route) {
            OnboardingPermissionsScreen(
                onRequestPermissions = {
                    navController.navigate(AuraTrackRoute.Dashboard.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(AuraTrackRoute.Dashboard.route) {
            DashboardScreen(
                onNavigateToAsrm = {
                    navController.navigate(AuraTrackRoute.DailyAsrm.route)
                }
            )
        }

        composable(AuraTrackRoute.DailyAsrm.route) {
            DailyAsrmScreen(
                onSaved = {
                    navController.popBackStack()
                }
            )
        }
    }
}

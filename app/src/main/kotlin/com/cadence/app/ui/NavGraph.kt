package com.cadence.app.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.cadence.app.ui.calendar.CalendarScreen
import com.cadence.app.ui.home.HomeScreen
import com.cadence.app.ui.insights.InsightsScreen
import com.cadence.app.ui.onboarding.OnboardingSetupScreen
import com.cadence.app.ui.onboarding.WelcomeScreen
import com.cadence.app.ui.settings.SettingsScreen

sealed class Screen(val route: String) {
    // Onboarding: Welcome (with disclaimer) → Setup (mandatory) → main app
    object Welcome : Screen("onboarding/welcome")
    object OnboardingSetup : Screen("onboarding/setup")
    object Home : Screen("home")
    object Calendar : Screen("calendar")
    object Insights : Screen("insights")
    object Settings : Screen("settings")
}

@Composable
fun CadenceNavGraph(
    navController: NavHostController,
    startDestination: String,
    onLogDay: (String?) -> Unit
) {
    NavHost(navController = navController, startDestination = startDestination) {

        // Onboarding — 2 steps, both mandatory
        composable(Screen.Welcome.route) {
            // Disclaimer text is a single sentence in the welcome copy, not a separate gate
            WelcomeScreen(
                onNext = { navController.navigate(Screen.OnboardingSetup.route) }
            )
        }
        composable(Screen.OnboardingSetup.route) {
            OnboardingSetupScreen(
                onComplete = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                }
            )
        }

        // Main app
        composable(Screen.Home.route) {
            HomeScreen(
                onLogToday = { onLogDay(null) },
                onOpenSettings = { navController.navigate(Screen.Settings.route) }
            )
        }
        composable(Screen.Calendar.route) {
            CalendarScreen(
                onLogDay = { date -> onLogDay(date) },
                onOpenSettings = { navController.navigate(Screen.Settings.route) }
            )
        }
        composable(Screen.Insights.route) {
            InsightsScreen(
                onOpenSettings = { navController.navigate(Screen.Settings.route) }
            )
        }
        composable(Screen.Settings.route) {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
    }
}

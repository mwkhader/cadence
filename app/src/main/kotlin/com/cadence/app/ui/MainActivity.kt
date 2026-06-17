package com.cadence.app.ui

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import com.cadence.app.platform.BiometricLockGate
import com.cadence.app.platform.PreferencesRepository
import com.cadence.app.ui.log.LogEntrySheet
import com.cadence.app.ui.log.LogViewModel
import com.cadence.app.ui.scaffold.CadenceScaffold
import com.cadence.app.ui.theme.CadenceTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject lateinit var preferencesRepository: PreferencesRepository

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        lifecycleScope.launch {
            val prefs = preferencesRepository.preferences.first()
            val startDestination = if (prefs.onboardingComplete) Screen.Home.route
                                   else Screen.Welcome.route

            setContent {
                CadenceTheme {
                    BiometricLockGate(enabled = prefs.appLockEnabled) {
                    val navController = rememberNavController()
                    val logViewModel: LogViewModel = hiltViewModel()

                    var logTargetDate by rememberSaveable { mutableStateOf<String?>(null) }
                    var showLogSheet by rememberSaveable { mutableStateOf(false) }

                    CadenceScaffold(
                        navController = navController,
                        onFabClick = {
                            logTargetDate = null
                            showLogSheet = true
                        }
                    ) {
                        CadenceNavGraph(
                            navController = navController,
                            startDestination = startDestination,
                            onLogDay = { date ->
                                logTargetDate = date
                                showLogSheet = true
                            }
                        )
                    }

                    if (showLogSheet) {
                        LogEntrySheet(
                            targetDate = logTargetDate,
                            viewModel = logViewModel,
                            onDismiss = { showLogSheet = false }
                        )
                    }
                    } // BiometricLockGate
                }
            }
        }
    }
}

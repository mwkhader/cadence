package com.cadence.app.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.rememberNavController
import com.cadence.app.ui.log.LogEntrySheet
import com.cadence.app.ui.log.LogViewModel
import com.cadence.app.ui.scaffold.CadenceScaffold
import com.cadence.app.ui.theme.CadenceTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CadenceTheme {
                val navController = rememberNavController()
                val logViewModel: LogViewModel = hiltViewModel()

                var logTargetDate by rememberSaveable { mutableStateOf<String?>(null) }
                var showLogSheet by rememberSaveable { mutableStateOf(false) }

                // TODO: read from DataStore whether onboarding has been completed
                val startDestination = Screen.Welcome.route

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
            }
        }
    }
}

package lk.nibm.kd.hdse251f.wanderwise

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import lk.nibm.kd.hdse251f.wanderwise.ui.navigation.Screen
import lk.nibm.kd.hdse251f.wanderwise.ui.navigation.WanderWiseNavGraph
import lk.nibm.kd.hdse251f.wanderwise.ui.screens.auth.AuthViewModel
import lk.nibm.kd.hdse251f.wanderwise.ui.screens.settings.SettingsViewModel
import lk.nibm.kd.hdse251f.wanderwise.ui.theme.WanderWiseTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settingsViewModel: SettingsViewModel = hiltViewModel()
            val isDarkTheme by settingsViewModel.isDarkTheme.collectAsState()

            WanderWiseTheme(darkTheme = isDarkTheme) {
                val navController = rememberNavController()
                val authViewModel: AuthViewModel = hiltViewModel()

                // Wait for DataStore session to load before deciding route
                if (!authViewModel.sessionReady) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                } else {
                    val startDestination = if (authViewModel.isLoggedIn) {
                        Screen.Dashboard.route
                    } else {
                        Screen.Login.route
                    }

                    WanderWiseNavGraph(
                        navController = navController,
                        authViewModel = authViewModel,
                        startDestination = startDestination
                    )
                }
            }
        }
    }
}
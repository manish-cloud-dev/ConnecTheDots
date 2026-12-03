package com.example.dotsandboxes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dotsandboxes.model.GameScreen
import com.example.dotsandboxes.ui.GameplayScreen
import com.example.dotsandboxes.ui.SetupScreen
import com.example.dotsandboxes.viewmodel.GameViewModel

private val DotsAndBoxesColorScheme = lightColorScheme(
    primary = Color(0xFF2563EB),
    onPrimary = Color.White,
    secondary = Color(0xFFEF4444),
    onSecondary = Color.White,
    background = Color(0xFFF8FAFC),
    onBackground = Color(0xFF0F172A),
    surface = Color.White,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = Color(0xFF475569)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MaterialTheme(colorScheme = DotsAndBoxesColorScheme) {
                val gameViewModel: GameViewModel = viewModel()
                val uiState by gameViewModel.uiState.collectAsState()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background
                ) { innerPadding ->
                    when (uiState.screen) {
                        GameScreen.SETUP -> {
                            SetupScreen(
                                uiState = uiState,
                                onSelectIcon = gameViewModel::selectPlayerIcon,
                                onSelectGridSize = gameViewModel::selectGridSize,
                                onStartGame = gameViewModel::startGame,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }

                        GameScreen.PLAYING -> {
                            GameplayScreen(
                                uiState = uiState,
                                onEdgeTapped = gameViewModel::onEdgeTapped,
                                onRestartGame = gameViewModel::restartGame,
                                onQuitToSetup = gameViewModel::quitToSetup,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                    }
                }
            }
        }
    }
}

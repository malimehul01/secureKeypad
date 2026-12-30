package com.mehul.securekeypad

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mehul.securekeypad.data.LocalDataSource.PinSecurityManager
import com.mehul.securekeypad.presentation.screens.ConfirmPinScreen
import com.mehul.securekeypad.presentation.screens.CreatePinScreen
import com.mehul.securekeypad.presentation.screens.HomeScreen
import com.mehul.securekeypad.presentation.screens.PinScreen
import com.mehul.securekeypad.presentation.viewmodel.MainViewModel
import com.mehul.securekeypad.ui.theme.SecurekeypadTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SecurekeypadTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    SecureKeypad(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun SecureKeypad(
    modifier: Modifier = Modifier,
    viewModel: MainViewModel = viewModel()
) {
    val context = LocalContext.current
    val controller = rememberNavController()
    val pinManager= remember{ PinSecurityManager(context) }

    NavHost(
        startDestination = if (pinManager.isPinSet()) "pinscreen" else "createpin",
        navController = controller,
        modifier = modifier
    ) {
        composable("createpin") {
            CreatePinScreen(
                onNextClick = { controller.navigate("confirmpin") },
                viewModel = viewModel
            )
        }
        composable("confirmpin") {
            ConfirmPinScreen(
                onNextClick = {
                    controller.navigate("pinscreen") {
                        popUpTo(0)
                        launchSingleTop = true
                    }
                },
                viewModel = viewModel,
                pinManager
            )
        }
        composable("pinscreen") {
            PinScreen(
                onNextClick = {
                    controller.navigate("homescreen") {
                        popUpTo(0)
                        launchSingleTop = true
                    }
                },
                pinManager
            )
        }
        composable("homescreen") {
            HomeScreen()
        }
    }
}

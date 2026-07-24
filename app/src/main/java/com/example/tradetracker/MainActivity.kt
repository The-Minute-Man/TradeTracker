package com.example.tradetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.tradetracker.ui.LoginScreen
import com.example.tradetracker.ui.MainScreen
import com.example.tradetracker.ui.theme.TradeTrackerTheme
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TradeTrackerTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    TradeTrackerApp()
                }
            }
        }
    }
}

@Composable
fun TradeTrackerApp() {
    val auth = FirebaseAuth.getInstance()
    var currentUser by remember { mutableStateOf(auth.currentUser) }

    if (currentUser == null) {
        LoginScreen(onLoginSuccess = {
            currentUser = auth.currentUser
        })
    } else {
        MainScreen(onSignOut = {
            currentUser = null
        })
    }
}
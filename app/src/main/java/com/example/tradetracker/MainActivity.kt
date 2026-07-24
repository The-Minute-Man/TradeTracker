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

import android.content.Intent
import android.net.Uri
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import com.example.tradetracker.data.KiteApiService

class MainActivity : ComponentActivity() {
    val kiteApiService = KiteApiService()
    val kiteRequestToken = MutableStateFlow<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleIntent(intent)
        enableEdgeToEdge()
        setContent {
            TradeTrackerTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    TradeTrackerApp(kiteApiService, kiteRequestToken)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        val uri: Uri? = intent?.data
        if (uri != null && uri.scheme == "tradetracker" && uri.host == "kite_callback") {
            val requestToken = uri.getQueryParameter("request_token")
            if (requestToken != null) {
                kiteRequestToken.value = requestToken
            }
        }
    }
}

@Composable
fun TradeTrackerApp(kiteApiService: KiteApiService, requestTokenFlow: StateFlow<String?>) {
    val auth = FirebaseAuth.getInstance()
    var currentUser by remember { mutableStateOf(auth.currentUser) }
    val requestToken by requestTokenFlow.collectAsState()

    if (currentUser == null) {
        LoginScreen(onLoginSuccess = {
            currentUser = auth.currentUser
        })
    } else {
        MainScreen(
            onSignOut = { currentUser = null },
            kiteApiService = kiteApiService,
            requestToken = requestToken
        )
    }
}
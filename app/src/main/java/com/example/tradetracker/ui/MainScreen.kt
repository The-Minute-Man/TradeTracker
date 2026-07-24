package com.example.tradetracker.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tradetracker.data.Trade
import com.example.tradetracker.ui.components.Logo
import com.google.firebase.auth.FirebaseAuth

@Composable
fun MainScreen(onSignOut: () -> Unit) {
    var selectedTabIndex by remember { mutableStateOf(0) }
    val tabs = listOf("TODAY", "HISTORY", "BY TICKER", "SETTINGS")

    Scaffold(
        topBar = {
            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = { Text(title) }
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            when (selectedTabIndex) {
                0 -> TodayTab()
                1 -> HistoryTab()
                2 -> ByTickerTab()
                3 -> SettingsTab(onSignOut = onSignOut)
            }
        }
    }
}

@Composable
fun TodayTab() {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Market is UP today", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(16.dp))
                // Placeholder Canvas Graph
                Canvas(modifier = Modifier.fillMaxWidth().height(100.dp)) {
                    // Draw a simple placeholder line graph
                    drawLine(
                        color = Color(0xFF00D09C),
                        start = androidx.compose.ui.geometry.Offset(0f, size.height),
                        end = androidx.compose.ui.geometry.Offset(size.width, 0f),
                        strokeWidth = 4f
                    )
                }
            }
        }

        Button(
            onClick = { /* TODO: Hook for Kite OAuth API redirect */ },
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        ) {
            Text("Sync with Kite")
        }

        Text("Today's Trades", fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
        
        // Placeholder for LazyColumn
        val dummyTrades = listOf(
            Trade(tradingSymbol = "RELIANCE", tradeType = "buy", quantity = 10, price = 2500.0),
            Trade(tradingSymbol = "TCS", tradeType = "sell", quantity = 5, price = 3500.0)
        )
        
        LazyColumn {
            items(dummyTrades) { trade ->
                TradeItem(trade)
            }
        }
    }
}

@Composable
fun HistoryTab() {
    val dummyTrades = listOf(
        Trade(tradingSymbol = "INFY", tradeType = "buy", quantity = 20, price = 1450.0),
        Trade(tradingSymbol = "HDFC", tradeType = "sell", quantity = 15, price = 1600.0)
    )
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        LazyColumn {
            items(dummyTrades) { trade ->
                TradeItem(trade)
            }
        }
    }
}

@Composable
fun ByTickerTab() {
    var searchQuery by remember { mutableStateOf("") }
    
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Search by Ticker") },
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        )
        // Placeholder list
        Text("No trades found for ticker")
    }
}

@Composable
fun SettingsTab(onSignOut: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Logo(modifier = Modifier.padding(bottom = 32.dp))
        
        Button(
            onClick = { /* Export CSV Intent */ },
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        ) {
            Text("Export Data")
        }
        
        Button(
            onClick = { /* Import Zerodha Tradebook */ },
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        ) {
            Text("Import Zerodha Tradebook")
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        Button(
            onClick = {
                FirebaseAuth.getInstance().signOut()
                onSignOut()
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
        ) {
            Text("Sign Out")
        }
    }
}

@Composable
fun TradeItem(trade: Trade) {
    val isBuy = trade.tradeType.equals("buy", ignoreCase = true)
    val color = if (isBuy) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
    
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(trade.tradingSymbol, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("Qty: ${trade.quantity} @ ${trade.price}", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
            }
            
            Box(
                modifier = Modifier
                    .background(color = color.copy(alpha = 0.2f), shape = MaterialTheme.shapes.small)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = trade.tradeType.uppercase(),
                    color = color,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

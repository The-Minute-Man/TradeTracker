package com.example.tradetracker.data

data class Trade(
    val id: String = "",
    val userId: String = "",
    val tradingSymbol: String = "",
    val tradeType: String = "", // "buy" or "sell"
    val quantity: Int = 0,
    val price: Double = 0.0,
    val tradeDate: Long = 0L
)

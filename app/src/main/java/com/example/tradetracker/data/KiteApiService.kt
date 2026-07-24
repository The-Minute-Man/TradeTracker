package com.example.tradetracker.data

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import java.security.MessageDigest

data class KiteSessionResponse(
    val status: String,
    val data: KiteSessionData?
)

data class KiteSessionData(
    val access_token: String,
    val public_token: String
)

data class KiteTradesResponse(
    val status: String,
    val data: List<KiteTrade>?
)

data class KiteTrade(
    val trade_id: String,
    val order_id: String,
    val tradingsymbol: String,
    val transaction_type: String,
    val quantity: Int,
    val average_price: Double,
    val order_timestamp: String
)

class KiteApiService {
    private val client = OkHttpClient()
    private val gson = Gson()
    
    // In a real app, these would be stored securely (e.g., EncryptedSharedPreferences)
    var apiKey: String = ""
    var apiSecret: String = ""
    var accessToken: String? = null

    fun generateChecksum(requestToken: String): String {
        val input = apiKey + requestToken + apiSecret
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    suspend fun getAccessToken(requestToken: String): String? = withContext(Dispatchers.IO) {
        if (apiKey.isEmpty() || apiSecret.isEmpty()) return@withContext null
        
        val checksum = generateChecksum(requestToken)
        
        val formBody = FormBody.Builder()
            .add("api_key", apiKey)
            .add("request_token", requestToken)
            .add("checksum", checksum)
            .build()
            
        val request = Request.Builder()
            .url("https://api.kite.trade/session/token")
            .post(formBody)
            .build()
            
        try {
            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                val responseBody = response.body?.string()
                val sessionResponse = gson.fromJson(responseBody, KiteSessionResponse::class.java)
                if (sessionResponse.status == "success") {
                    accessToken = sessionResponse.data?.access_token
                    return@withContext accessToken
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return@withContext null
    }

    suspend fun getTrades(): List<Trade>? = withContext(Dispatchers.IO) {
        val token = accessToken ?: return@withContext null
        if (apiKey.isEmpty()) return@withContext null

        val request = Request.Builder()
            .url("https://api.kite.trade/portfolio/trades")
            .addHeader("X-Kite-Version", "3")
            .addHeader("Authorization", "token $apiKey:$token")
            .build()
            
        try {
            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                val responseBody = response.body?.string()
                val tradesResponse = gson.fromJson(responseBody, KiteTradesResponse::class.java)
                if (tradesResponse.status == "success") {
                    return@withContext tradesResponse.data?.map { kiteTrade ->
                        Trade(
                            id = kiteTrade.trade_id,
                            tradingSymbol = kiteTrade.tradingsymbol,
                            tradeType = if (kiteTrade.transaction_type.lowercase() == "buy") "buy" else "sell",
                            quantity = kiteTrade.quantity,
                            price = kiteTrade.average_price,
                            // Simplification: store string as 0L for dummy purposes or parse properly
                            tradeDate = 0L 
                        )
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return@withContext null
    }
}

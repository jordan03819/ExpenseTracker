package com.example.expensetracker

import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

object NetworkUtils {

    private const val API_URL = "https://open.er-api.com/v6/latest/MYR"

    fun fetchUsdExchangeRate(): Double? {
        return try {
            val url = URL(API_URL)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000

            val reader = BufferedReader(InputStreamReader(connection.inputStream))
            val response = java.lang.StringBuilder()
            var line: String?

            while (reader.readLine().also { line = it } != null) {
                response.append(line)
            }
            reader.close()

            val jsonObject = JSONObject(response.toString())
            val rates = jsonObject.getJSONObject("rates")

            rates.getDouble("USD")

        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
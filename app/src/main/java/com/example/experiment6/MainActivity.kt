package com.example.experiment6

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : AppCompatActivity() {

    private lateinit var tvStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvStatus = findViewById(R.id.tvStatus)
        findViewById<Button>(R.id.btnFetch).setOnClickListener { fetchQuote() }
    }

    private fun fetchQuote() {
        tvStatus.text = getString(R.string.status_loading)
        lifecycleScope.launch {
            try {
                val responseBody = withContext(Dispatchers.IO) { performHttpRequest() }
                val json = JSONObject(responseBody)
                val quote = json.getString("quote")
                val author = json.getString("author")
                val display = "\"$quote\" — $author"
                tvStatus.text = display
                Toast.makeText(this@MainActivity, display, Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                val reason = e.message ?: e.javaClass.simpleName
                tvStatus.text = getString(R.string.status_error, reason)
                Toast.makeText(
                    this@MainActivity,
                    getString(R.string.toast_error, reason),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun performHttpRequest(): String {
        val connection = URL(API_URL).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            val code = connection.responseCode
            if (code != HttpURLConnection.HTTP_OK) {
                throw Exception("HTTP $code")
            }
            return connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    companion object {
        private const val API_URL = "https://dummyjson.com/quotes/random"
    }
}

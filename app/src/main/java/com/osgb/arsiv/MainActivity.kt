package com.osgb.arsiv

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private var webView: WebView? = null
    private lateinit var urlInput: EditText
    private lateinit var saveBtn: Button

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            setContentView(R.layout.activity_main)

            webView = findViewById(R.id.webView)
            urlInput = findViewById(R.id.urlInput)
            saveBtn = findViewById(R.id.saveBtn)

            webView?.let { wv ->
                val settings: WebSettings = wv.settings
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.allowFileAccess = true

                wv.webViewClient = WebViewClient()
                wv.webChromeClient = WebChromeClient()
            }

            val prefs = getSharedPreferences("osgb_prefs", Context.MODE_PRIVATE)
            val savedUrl = prefs.getString("server_url", "") ?: ""

            if (savedUrl.isNotEmpty()) {
                urlInput.setText(savedUrl)
                loadTargetUrl(savedUrl)
            }

            saveBtn.setOnClickListener {
                var rawUrl = urlInput.text.toString().trim()
                if (rawUrl.isEmpty()) {
                    Toast.makeText(this, "Lütfen adres girin", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                if (!rawUrl.startsWith("http://") && !rawUrl.startsWith("https://")) {
                    rawUrl = "https://$rawUrl"
                }
                rawUrl = rawUrl.trimEnd('/')

                prefs.edit().putString("server_url", rawUrl).apply()
                urlInput.setText(rawUrl)
                loadTargetUrl(rawUrl)
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Başlatma hatası: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun loadTargetUrl(baseUrl: String) {
        webView?.loadUrl("$baseUrl/yukle")
    }

    override fun onBackPressed() {
        if (webView?.canGoBack() == true) {
            webView?.goBack()
        } else {
            super.onBackPressed()
        }
    }
}

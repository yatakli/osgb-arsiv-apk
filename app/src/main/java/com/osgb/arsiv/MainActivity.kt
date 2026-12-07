package com.osgb.arsiv

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.text.InputType
import android.webkit.HttpAuthHandler
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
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

                wv.webViewClient = object : WebViewClient() {
                    override fun onReceivedHttpAuthRequest(
                        view: WebView?,
                        handler: HttpAuthHandler?,
                        host: String?,
                        realm: String?
                    ) {
                        val prefs = getSharedPreferences("osgb_prefs", Context.MODE_PRIVATE)
                        val savedUser = prefs.getString("auth_user", "") ?: ""
                        val savedPass = prefs.getString("auth_pass", "") ?: ""

                        val layout = LinearLayout(this@MainActivity).apply {
                            orientation = LinearLayout.VERTICAL
                            setPadding(48, 24, 48, 8)
                        }

                        val userBox = EditText(this@MainActivity).apply {
                            hint = "Kullanıcı Adı"
                            setText(savedUser)
                            isSingleLine = true
                        }

                        val passBox = EditText(this@MainActivity).apply {
                            hint = "Şifre"
                            setText(savedPass)
                            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                            isSingleLine = true
                        }

                        layout.addView(userBox)
                        layout.addView(passBox)

                        AlertDialog.Builder(this@MainActivity)
                            .setTitle("OSGB Arşiv Girişi")
                            .setView(layout)
                            .setCancelable(false)
                            .setPositiveButton("Giriş") { _, _ ->
                                val u = userBox.text.toString().trim()
                                val p = passBox.text.toString()
                                prefs.edit()
                                    .putString("auth_user", u)
                                    .putString("auth_pass", p)
                                    .apply()
                                handler?.proceed(u, p)
                            }
                            .setNegativeButton("İptal") { _, _ ->
                                handler?.cancel()
                            }
                            .show()
                    }
                }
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

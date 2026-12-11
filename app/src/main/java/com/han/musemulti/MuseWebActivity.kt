package com.han.musemulti

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity

/**
 * Satu WebView per akun.
 *
 * Kuncinya: WebView.setDataDirectorySuffix(profileId) HARUS dipanggil
 * sebelum WebView pertama dibuat, dan tiap akun memakai suffix berbeda.
 * Dengan begitu cookie/storage tiap akun terisolasi.
 */
class MuseWebActivity : ComponentActivity() {

    companion object {
        const val EXTRA_ACCOUNT_ID = "account_id"
        const val EXTRA_ACCOUNT_NAME = "account_name"
        const val MUSE_URL = "https://muse.ai"
    }

    private lateinit var webView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        val accountId = intent.getStringExtra(EXTRA_ACCOUNT_ID) ?: "default"
        val accountName = intent.getStringExtra(EXTRA_ACCOUNT_NAME) ?: "Muse"

        // Isolasi profil — panggil sebelum membuat WebView.
        WebView.setDataDirectorySuffix("muse_$accountId")

        super.onCreate(savedInstanceState)
        title = "Muse — $accountName"

        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            webViewClient = WebViewClient()
            webChromeClient = WebChromeClient()
            loadUrl(MUSE_URL)
        }
        setContentView(webView)
    }

    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        if (::webView.isInitialized) webView.destroy()
        super.onDestroy()
    }
}

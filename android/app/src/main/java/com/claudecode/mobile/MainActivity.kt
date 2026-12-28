package com.claudecode.mobile

import android.annotation.SuppressLint
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.webkit.CookieManager
import android.webkit.SafeBrowsingResponse
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var root: FrameLayout
    private lateinit var webView: WebView
    private lateinit var progress: ProgressBar
    private lateinit var statusPanel: LinearLayout
    private lateinit var statusTitle: TextView
    private lateinit var statusMessage: TextView
    private lateinit var retryButton: Button
    private var loadFailed = false
    private val startUri: Uri by lazy { Uri.parse(BuildConfig.WEB_APP_URL) }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(32, 28, 25)
        window.navigationBarColor = Color.rgb(32, 28, 25)

        root = FrameLayout(this).apply { setBackgroundColor(BACKGROUND) }
        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            isIndeterminate = true
            visibility = View.GONE
        }
        statusTitle = TextView(this).apply {
            text = "Connecting to Claude Code"
            setTextColor(Color.WHITE)
            textSize = 19f
            gravity = Gravity.CENTER
        }
        statusMessage = TextView(this).apply {
            text = "Please wait while the workspace loads."
            setTextColor(Color.LTGRAY)
            textSize = 14f
            gravity = Gravity.CENTER
        }
        retryButton = Button(this).apply {
            text = "Try again"
            setOnClickListener { loadStartPage() }
        }
        statusPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(28), dp(24), dp(28), dp(24))
            addView(statusTitle, LinearLayout.LayoutParams(-1, -2))
            addView(statusMessage, LinearLayout.LayoutParams(-1, -2).apply {
                topMargin = dp(12)
            })
            addView(retryButton, LinearLayout.LayoutParams(-2, -2).apply {
                topMargin = dp(18)
                gravity = Gravity.CENTER
            })
        }

        webView = createWebView()
        root.addView(webView, FrameLayout.LayoutParams(-1, -1))
        root.addView(progress, FrameLayout.LayoutParams(-1, dp(3), Gravity.TOP))
        root.addView(statusPanel, FrameLayout.LayoutParams(-1, -1))
        setContentView(root)

        if (!isValidStartUri(startUri)) {
            showError(
                "App is not configured",
                "Set CLAUDE_CODE_WEB_URL to a valid public HTTPS address and rebuild the APK.",
                showRetry = false
            )
        } else {
            val restored = savedInstanceState != null && webView.restoreState(savedInstanceState) != null
            if (restored) {
                statusPanel.visibility = View.GONE
            } else {
                loadStartPage()
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun createWebView(): WebView = WebView(this).apply {
        setBackgroundColor(BACKGROUND)
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.databaseEnabled = true
        settings.loadsImagesAutomatically = true
        settings.javaScriptCanOpenWindowsAutomatically = false
        settings.allowFileAccess = false
        settings.allowContentAccess = false
        settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
        settings.setSupportMultipleWindows(false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            settings.safeBrowsingEnabled = true
        }
        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(this, false)
        webViewClient = AppWebViewClient()
        webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                this@MainActivity.progress.isIndeterminate = false
                this@MainActivity.progress.progress = newProgress
                this@MainActivity.progress.visibility = if (newProgress in 1..99) View.VISIBLE else View.GONE
            }
        }
    }

    private fun loadStartPage() {
        if (!isValidStartUri(startUri)) return
        loadFailed = false
        showLoading("Connecting to Claude Code…")
        webView.loadUrl(startUri.toString())
    }

    private fun showLoading(message: String) {
        statusTitle.text = "Claude Code"
        statusMessage.text = message
        retryButton.visibility = View.GONE
        statusPanel.visibility = View.VISIBLE
        progress.isIndeterminate = true
        progress.visibility = View.VISIBLE
    }

    private fun showError(title: String, message: String, showRetry: Boolean = true) {
        statusTitle.text = title
        statusMessage.text = message
        retryButton.visibility = if (showRetry) View.VISIBLE else View.GONE
        statusPanel.visibility = View.VISIBLE
        progress.visibility = View.GONE
    }

    private fun hideStatus() {
        statusPanel.visibility = View.GONE
        progress.visibility = View.GONE
    }

    private inner class AppWebViewClient : WebViewClient() {
        override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
            loadFailed = false
            showLoading("Loading your workspace…")
        }

        override fun onPageCommitVisible(view: WebView?, url: String?) {
            if (!loadFailed) hideStatus()
        }

        override fun onPageFinished(view: WebView?, url: String?) {
            if (!loadFailed) hideStatus()
        }

        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
            val uri = request.url
            if (isTrustedAppUrl(uri)) return false
            if (uri.scheme == "https" || uri.scheme == "http") {
                return openExternal(uri)
            }
            return true
        }

        override fun onReceivedError(
            view: WebView?,
            request: WebResourceRequest?,
            error: WebResourceError?
        ) {
            if (request?.isForMainFrame == true) {
                loadFailed = true
                showError(
                    "Connection problem",
                    "Claude Code could not be reached. Check your connection and try again."
                )
            }
        }

        override fun onReceivedHttpError(
            view: WebView?,
            request: WebResourceRequest?,
            errorResponse: WebResourceResponse?
        ) {
            if (request?.isForMainFrame == true && (errorResponse?.statusCode ?: 0) >= 500) {
                loadFailed = true
                showError(
                    "Server temporarily unavailable",
                    "The Claude Code server returned an error. Please try again in a moment."
                )
            }
        }

        override fun onSafeBrowsingHit(
            view: WebView?,
            request: WebResourceRequest?,
            threatType: Int,
            callback: SafeBrowsingResponse?
        ) {
            callback?.backToSafety(true)
            loadFailed = true
            showError(
                "Unsafe page blocked",
                "Android Safe Browsing blocked a page that may be harmful.",
                showRetry = false
            )
        }
    }

    private fun isTrustedAppUrl(uri: Uri): Boolean {
        return uri.scheme == "https" &&
            uri.host.equals(startUri.host, ignoreCase = true) &&
            effectivePort(uri) == effectivePort(startUri)
    }

    private fun effectivePort(uri: Uri): Int =
        if (uri.port != -1) uri.port else 443

    private fun isValidStartUri(uri: Uri): Boolean =
        uri.scheme == "https" &&
            !uri.host.isNullOrBlank() &&
            uri.userInfo == null &&
            uri.host != "example.invalid"

    private fun openExternal(uri: Uri): Boolean {
        return try {
            startActivity(Intent(Intent.ACTION_VIEW, uri))
            true
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, "No app can open this link", Toast.LENGTH_SHORT).show()
            true
        }
    }

    override fun onResume() {
        super.onResume()
        if (::webView.isInitialized) webView.onResume()
    }

    override fun onPause() {
        if (::webView.isInitialized) webView.onPause()
        super.onPause()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        if (::webView.isInitialized) webView.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    @Deprecated("Deprecated in Android API")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        if (::webView.isInitialized) {
            webView.stopLoading()
            webView.loadUrl("about:blank")
            webView.clearHistory()
            webView.removeAllViews()
            webView.destroy()
        }
        super.onDestroy()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    companion object {
        private val BACKGROUND = Color.rgb(32, 28, 25)
    }
}

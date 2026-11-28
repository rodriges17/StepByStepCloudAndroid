package com.stepbystep.salsa

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.webkit.*
import android.webkit.JavascriptInterface
import android.widget.*
import androidx.core.graphics.ColorUtils
import androidx.core.view.WindowCompat
import androidx.webkit.WebViewAssetLoader
import androidx.webkit.WebViewClientCompat

open class WebAppActivity : Activity() {
    protected lateinit var web: WebView
    protected lateinit var frame: android.widget.FrameLayout
    protected lateinit var nativeFiles: NativeFiles
    protected lateinit var nativeMedia: NativeMedia
    private lateinit var nativeNetwork: NativeNetwork
    private var playerFullscreen = false
    private var statusBackdrop = Color.rgb(33, 26, 43)
    private var navigationBackdrop = Color.rgb(23, 18, 31)
    private var fullscreenView: View? = null
    private var fullscreenCallback: WebChromeClient.CustomViewCallback? = null
    private var fileCallback: ValueCallback<Array<Uri>>? = null
    private val fileRequest = 734
    private lateinit var downloads: NativeFileDelivery
    private val appUrl = "https://appassets.androidplatform.net/android-bootstrap.html"

    private fun applySystemBarAppearance() {
        frame.setBackgroundColor(if (playerFullscreen) Color.TRANSPARENT else navigationBackdrop)
        frame.invalidate()
        WindowCompat.getInsetsController(window, frame).apply {
            isAppearanceLightStatusBars = !playerFullscreen && ColorUtils.calculateLuminance(statusBackdrop) > 0.179
            isAppearanceLightNavigationBars = !playerFullscreen && ColorUtils.calculateLuminance(navigationBackdrop) > 0.179
        }
    }

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        if (android.os.Build.VERSION.SDK_INT >= 29) window.isNavigationBarContrastEnforced = false
        frame = object : FrameLayout(this) {
            private val statusPaint = Paint()

            override fun onDraw(canvas: Canvas) {
                super.onDraw(canvas)
                statusPaint.color = statusBackdrop
                if (!playerFullscreen) {
                    canvas.drawRect(0f, 0f, width.toFloat(), paddingTop.toFloat(), statusPaint)
                }
            }
        }
        applySystemBarAppearance()
        web = WebView(this)
        frame.addView(web, android.widget.FrameLayout.LayoutParams(-1, -1))
        setContentView(frame)
        frame.setOnApplyWindowInsetsListener { view, insets ->
            if (playerFullscreen) view.setPadding(0, 0, 0, 0)
            else view.setPadding(insets.systemWindowInsetLeft, insets.systemWindowInsetTop,
                insets.systemWindowInsetRight, insets.systemWindowInsetBottom)
            val scale = resources.displayMetrics.density
            val top = if (playerFullscreen) insets.systemWindowInsetTop / scale else 0f
            val left = if (playerFullscreen) insets.systemWindowInsetLeft / scale else 0f
            val right = if (playerFullscreen) insets.systemWindowInsetRight / scale else 0f
            val bottom = if (playerFullscreen) insets.systemWindowInsetBottom / scale else 0f
            web.evaluateJavascript("window.stepNativePlayer?.insets({top:$top,left:$left,right:$right,bottom:$bottom})", null)
            // Do not pass the same system bars to WebView as another safe-area inset.
            if (android.os.Build.VERSION.SDK_INT >= 30) android.view.WindowInsets.CONSUMED
            else insets.consumeSystemWindowInsets()
        }
        nativeFiles =
            NativeFiles(this) { source -> runOnUiThread { if (!isDestroyed && !isFinishing) web.evaluateJavascript(source, null) } }
        nativeMedia = NativeMedia(this)
        downloads = NativeFileDelivery(this)
        nativeNetwork =
            NativeNetwork(this, nativeMedia) { source ->
                runOnUiThread { if (!isDestroyed) web.evaluateJavascript(source, null) }
            }
        val assets =
            WebViewAssetLoader.Builder()
                .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this))
                .addPathHandler(
                    "/native/",
                    WebViewAssetLoader.PathHandler { path -> nativeFiles.response(path) },
                )
                .addPathHandler(
                    "/network/",
                    WebViewAssetLoader.PathHandler { path -> nativeNetwork.response(path) },
                )
                .addPathHandler(
                    "/",
                    WebViewAssetLoader.PathHandler { path ->
                        when (path) {
                            "android-bootstrap.html" ->
                                WebResourceResponse(
                                    "text/html",
                                    "UTF-8",
                                    applicationContext.assets.open("android-bootstrap.html"),
                                )
                            "android-bootstrap.js" ->
                                WebResourceResponse(
                                    "application/javascript",
                                    "UTF-8",
                                    applicationContext.assets.open("android-bootstrap.js"),
                                )
                            else -> null
                        }
                    },
                )
                .build()
        web.webViewClient =
            object : WebViewClientCompat() {
                override fun shouldOverrideUrlLoading(
                    view: WebView,
                    request: WebResourceRequest,
                ): Boolean {
                    if (
                        request.url.scheme == "https" &&
                            request.url.host == "appassets.androidplatform.net" &&
                            (request.url.path.orEmpty().startsWith("/assets/") ||
                                request.url.path == "/android-bootstrap.html")
                    )
                        return false
                    if (request.isForMainFrame) {
                        if (request.url.scheme in listOf("https", "mailto"))
                            runCatching { startActivity(Intent(Intent.ACTION_VIEW, request.url)) }
                        return true
                    }
                    return false
                }

                override fun shouldInterceptRequest(
                    view: WebView,
                    request: WebResourceRequest,
                ): WebResourceResponse? = assets.shouldInterceptRequest(request.url)
            }
        web.webChromeClient =
            object : WebChromeClient() {
                override fun onShowCustomView(view: View, callback: CustomViewCallback) {
                    if (fullscreenView != null) {
                        callback.onCustomViewHidden()
                        return
                    }
                    fullscreenView = view
                    fullscreenCallback = callback
                    frame.addView(view, android.widget.FrameLayout.LayoutParams(-1, -1))
                    web.visibility = View.GONE
                    window.decorView.systemUiVisibility =
                        View.SYSTEM_UI_FLAG_FULLSCREEN or
                            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                }

                override fun onHideCustomView() {
                    closeFullscreen()
                }

                override fun onShowFileChooser(
                    view: WebView,
                    callback: ValueCallback<Array<Uri>>,
                    params: FileChooserParams,
                ): Boolean {
                    fileCallback?.onReceiveValue(null)
                    fileCallback = callback
                    return try {
                        val intent =
                            params.createIntent().apply {
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                        startActivityForResult(intent, fileRequest)
                        true
                    } catch (e: Exception) {
                        fileCallback = null
                        Toast.makeText(
                                this@WebAppActivity,
                                "Dateiauswahl nicht verfügbar",
                                Toast.LENGTH_LONG,
                            )
                            .show()
                        false
                    }
                }

                override fun onPermissionRequest(request: PermissionRequest) {
                    // Never blindly grant mic/camera; the embedded app only needs local file
                    // selection.
                    request.deny()
                }
            }
        web.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            allowFileAccess = false
            allowContentAccess = true
            javaScriptCanOpenWindowsAutomatically = false
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            mediaPlaybackRequiresUserGesture = true
        }
        web.addJavascriptInterface(downloads, "AndroidDownloads")
        web.addJavascriptInterface(nativeFiles, "AndroidFiles")
        web.addJavascriptInterface(nativeMedia, "NativeMedia")
        web.addJavascriptInterface(nativeNetwork, "AndroidNetwork")
        web.addJavascriptInterface(
            object {
                @JavascriptInterface
                fun versionName(): String =
                    activityVersionName()

                @JavascriptInterface
                fun rotate(landscape: Boolean) {
                    runOnUiThread {
                        requestedOrientation =
                            if (landscape) ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                            else ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                    }
                }

                @JavascriptInterface
                fun keepAwake(enabled: Boolean) {
                    runOnUiThread {
                        if (enabled)
                            window.addFlags(
                                android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                            )
                        else
                            window.clearFlags(
                                android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                            )
                    }
                }

                @JavascriptInterface
                fun systemBarColors(status: Int, navigation: Int) {
                    runOnUiThread {
                        statusBackdrop = status or Color.BLACK
                        navigationBackdrop = navigation or Color.BLACK
                        applySystemBarAppearance()
                    }
                }

                @JavascriptInterface
                fun fullscreen(enabled: Boolean) {
                    runOnUiThread {
                        playerFullscreen = enabled
                        if (android.os.Build.VERSION.SDK_INT >= 30) {
                            window.insetsController?.apply {
                                systemBarsBehavior = android.view.WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                                show(android.view.WindowInsets.Type.systemBars())
                            }
                        }
                        applySystemBarAppearance()
                        frame.requestApplyInsets()
                    }
                }
            },
            "AndroidPlatform",
        )
        configureNativeBridge()
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, false)
        receiveInitialIntent(intent)
        if (web.url.isNullOrEmpty()) web.loadUrl(appUrl)
    }

    @Suppress("DEPRECATION")
    private fun activityVersionName(): String =
        packageManager.getPackageInfo(packageName, 0).versionName.orEmpty()

    protected open fun configureNativeBridge() {}

    protected open fun receiveInitialIntent(incoming: Intent?) { handleSharedLogin(incoming) }

    protected open fun receiveNewIntent(incoming: Intent) {
        setIntent(incoming)
        handleSharedLogin(incoming)
    }

    protected fun handleSharedLogin(incoming: Intent?) {
        val raw = when (incoming?.action) {
            Intent.ACTION_VIEW -> incoming.dataString
            Intent.ACTION_SEND -> if (incoming.type == "text/plain") incoming.getStringExtra(Intent.EXTRA_TEXT) else null
            else -> null
        } ?: return
        val target = IncomingLink.classify(raw) as? IncomingLink.Login ?: return
        openSharedLogin(target.token)
    }

    protected fun openSharedLogin(token: String) {
        // Never open an external origin with the privileged JavaScript bridge.
        web.loadUrl(appUrl + "?token_hash=" + Uri.encode(token) + "&type=magiclink&cloud=1")
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        receiveNewIntent(intent)
    }

    @Deprecated("Android system file selection")
    override fun onActivityResult(code: Int, result: Int, data: Intent?) {
        super.onActivityResult(code, result, data)
        if (code == NativeFiles.PICK_DIRECTORY) {
            nativeFiles.picked(result, data)
            return
        }
        if (downloads.onActivityResult(code, result, data)) return
        if (code != fileRequest) return
        val uris =
            if (result == RESULT_OK && data != null) {
                val clips = data.clipData
                if (clips != null) Array(clips.itemCount) { clips.getItemAt(it).uri }
                else data.data?.let { arrayOf(it) }
            } else null
        fileCallback?.onReceiveValue(uris)
        fileCallback = null
    }

    private fun closeFullscreen() {
        val view = fullscreenView ?: return
        frame.removeView(view)
        fullscreenView = null
        web.visibility = View.VISIBLE
        window.decorView.systemUiVisibility = 0
        fullscreenCallback?.onCustomViewHidden()
        fullscreenCallback = null
    }

    protected fun closeFullscreenIfOpen(): Boolean {
        if (fullscreenView == null) return false
        closeFullscreen()
        return true
    }

    @Deprecated("Android navigation")
    override fun onBackPressed() {
        if (fullscreenView != null) closeFullscreen()
        else if (web.canGoBack()) web.goBack()
        else
            AlertDialog.Builder(this)
                .setMessage("Step by Step schließen?")
                .setNegativeButton("Abbrechen", null)
                .setPositiveButton("Schließen") { _, _ -> finish() }
                .show()
    }

    override fun onPause() {
        web.evaluateJavascript(
            "document.querySelectorAll('video').forEach(v=>v.pause()); window.dispatchEvent(new Event('nativepause'))",
            null,
        )
        web.onPause()
        window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        if (::web.isInitialized) web.onResume()
    }

    override fun onDestroy() {
        fileCallback?.onReceiveValue(null)
        fileCallback = null
        closeFullscreen()
        downloads.close()
        nativeNetwork.close()
        nativeFiles.close()
        nativeMedia.close()
        web.destroy()
        super.onDestroy()
    }
}

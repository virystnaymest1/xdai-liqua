package com.xdaistudio.xdaistudiobuildserver

import android.Manifest
import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.webkit.GeolocationPermissions
import android.webkit.PermissionRequest
import android.webkit.URLUtil
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import androidx.webkit.WebViewAssetLoader


class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private var progressBar: ProgressBar? = null
    private var splashView: LinearLayout? = null
    private var fileUploadCallback: ValueCallback<Array<Uri>>? = null
    private var splashFinished = false
    private var firstPageFinished = false
    private var pendingSharedText: String? = null
    
    private val assetLoader by lazy {
        WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this))
            .build()
    }

    private val fileChooserLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val uris = WebChromeClient.FileChooserParams.parseResult(result.resultCode, result.data)
        fileUploadCallback?.onReceiveValue(uris)
        fileUploadCallback = null
    }

    private val runtimePermLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (false) {
            WindowCompat.setDecorFitsSystemWindows(window, false)
            WindowInsetsControllerCompat(window, window.decorView).apply {
                hide(WindowInsetsCompat.Type.systemBars())
                systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        }

        requestConfiguredPermissions()

        val container = FrameLayout(this)
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        if (true) {
            progressBar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
                max = 100
                visibility = View.GONE
            }
            rootLayout.addView(
                progressBar,
                LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 8)
            )
        }

        swipeRefresh = SwipeRefreshLayout(this).apply {
            isEnabled = true
        }

        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.setSupportZoom(false)
            settings.builtInZoomControls = false
            settings.displayZoomControls = false
            settings.allowFileAccess = true
            settings.geolocationEnabled = true
            settings.loadWithOverviewMode = true
            settings.useWideViewPort = true
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            val customUa = ""
            if (customUa.isNotEmpty()) {
                settings.userAgentString = customUa
            }

            webViewClient = object : WebViewClient() {
                override fun shouldInterceptRequest(
                    view: WebView?,
                    request: WebResourceRequest?
                ): WebResourceResponse? {
                    val url = request?.url ?: return null
                    if (true && url.host == "appassets.androidplatform.net") {
                        return assetLoader.shouldInterceptRequest(url)
                    }
                    return super.shouldInterceptRequest(view, request)
                }

                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean {
                    val target = request?.url ?: return false
                    val scheme = target.scheme.orEmpty()
                    if (scheme == "http" || scheme == "https" || scheme == "file") {
                        if (true && "PROJECT_ZIP" == "WEB_URL") {
                            val homeHost = Uri.parse("https://appassets.androidplatform.net/assets/index.html").host
                            if (homeHost != null && target.host != null && target.host != homeHost) {
                                startActivity(Intent(Intent.ACTION_VIEW, target))
                                return true
                            }
                        }
                        return false
                    }
                    runCatching {
                        startActivity(Intent(Intent.ACTION_VIEW, target))
                    }
                    return true
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    if (!firstPageFinished) {
                        firstPageFinished = true
                        
                    }
                    swipeRefresh.isRefreshing = false
                    progressBar?.visibility = View.GONE
                    injectSharedText()
                    val customJs = ""
                    if (customJs.isNotEmpty()) {
                        view?.evaluateJavascript(customJs, null)
                    }
                }

                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: WebResourceError?
                ) {
                    if (request?.isForMainFrame == true && true) {
                        val offlineHtml = "<html><body style='background:#0b111e;color:#f1f5f9;font-family:sans-serif;display:flex;height:100vh;align-items:center;justify-content:center;text-align:center;padding:24px;'><div><h2 style='color:#00D084'>Offline</h2><p>No internet connection. Pull down to retry.</p></div></body></html>"
                        view?.loadDataWithBaseURL(null, offlineHtml, "text/html", "UTF-8", null)
                    }
                }
            }

            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    progressBar?.let { bar ->
                        bar.progress = newProgress
                        bar.visibility = if (newProgress in 1..99) View.VISIBLE else View.GONE
                    }
                }

                override fun onGeolocationPermissionsShowPrompt(
                    origin: String?,
                    callback: GeolocationPermissions.Callback?
                ) {
                    callback?.invoke(origin, true, false)
                }

                override fun onPermissionRequest(request: PermissionRequest?) {
                    if (request == null) return
                    val granted = request.resources.filter { resource ->
                        when (resource) {
                            PermissionRequest.RESOURCE_VIDEO_CAPTURE ->
                                false && ContextCompat.checkSelfPermission(
                                    this@MainActivity, Manifest.permission.CAMERA
                                ) == PackageManager.PERMISSION_GRANTED
                            PermissionRequest.RESOURCE_AUDIO_CAPTURE ->
                                false && ContextCompat.checkSelfPermission(
                                    this@MainActivity, Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                            else -> false
                        }
                    }.toTypedArray()
                    if (granted.isEmpty()) request.deny() else request.grant(granted)
                }

                override fun onShowFileChooser(
                    webView: WebView?,
                    filePathCallback: ValueCallback<Array<Uri>>?,
                    fileChooserParams: FileChooserParams?
                ): Boolean {
                    fileUploadCallback?.onReceiveValue(null)
                    fileUploadCallback = filePathCallback
                    val intent = fileChooserParams?.createIntent() ?: return false
                    return try {
                        fileChooserLauncher.launch(intent)
                        true
                    } catch (e: Exception) {
                        fileUploadCallback = null
                        false
                    }
                }
            }

            setDownloadListener { url, userAgent, contentDisposition, mimeType, _ ->
                runCatching {
                    val request = DownloadManager.Request(Uri.parse(url)).apply {
                        setMimeType(mimeType)
                        addRequestHeader("User-Agent", userAgent)
                        setTitle(URLUtil.guessFileName(url, contentDisposition, mimeType))
                        setNotificationVisibility(
                            DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED
                        )
                        setDestinationInExternalPublicDir(
                            Environment.DIRECTORY_DOWNLOADS,
                            URLUtil.guessFileName(url, contentDisposition, mimeType)
                        )
                    }
                    val dm = getSystemService(DOWNLOAD_SERVICE) as DownloadManager
                    dm.enqueue(request)
                    Toast.makeText(this@MainActivity, "Downloading file...", Toast.LENGTH_SHORT).show()
                }.onFailure {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                }
            }
        }

        swipeRefresh.setOnRefreshListener {
            if (webView.url == "about:blank" || webView.url == null) {
                webView.loadUrl("https://appassets.androidplatform.net/assets/index.html")
            } else {
                webView.reload()
            }
        }
        swipeRefresh.addView(webView)
        rootLayout.addView(
            swipeRefresh,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )
        
        container.addView(rootLayout)

        if (true) {
            splashView = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setBackgroundColor(Color.parseColor("#0B111E"))
                addView(TextView(this@MainActivity).apply {
                    text = "Xd Ai Studio Build Server"
                    textSize = 26f
                    setTextColor(Color.WHITE)
                    gravity = Gravity.CENTER
                })
                addView(TextView(this@MainActivity).apply {
                    text = "Powered by XD AI Studio"
                    textSize = 14f
                    setTextColor(Color.parseColor("#00D084"))
                    gravity = Gravity.CENTER
                    setPadding(0, 16, 0, 0)
                })
            }
            container.addView(splashView)
            Handler(Looper.getMainLooper()).postDelayed({
                splashFinished = true
                
                splashView?.animate()?.alpha(0f)?.setDuration(250)?.withEndAction {
                    splashView?.visibility = View.GONE
                }?.start()
            }, 2000)
        }

        setContentView(container)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack()
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })

        handleIncomingIntent(intent, true)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent, false)
    }

    private fun handleIncomingIntent(incoming: Intent?, initial: Boolean) {
        val entry = "https://appassets.androidplatform.net/assets/index.html"
        if (incoming?.action == Intent.ACTION_SEND && incoming.type == "text/plain") {
            val shared = incoming.getStringExtra(Intent.EXTRA_TEXT)?.trim().orEmpty()
            if (shared.startsWith("http://") || shared.startsWith("https://")) {
                webView.loadUrl(shared)
                return
            }
            if (shared.isNotEmpty()) {
                pendingSharedText = shared
                if (initial) webView.loadUrl(entry) else injectSharedText()
                return
            }
        }
        val data = incoming?.data
        val scheme = ""
        if (data != null && scheme.isNotEmpty() && data.scheme == scheme) {
            val target = data.getQueryParameter("url")
            if (!target.isNullOrBlank() &&
                (target.startsWith("http://") || target.startsWith("https://"))
            ) {
                webView.loadUrl(target)
                return
            }
            val path = data.path.orEmpty().trim('/')
            if (path.isNotEmpty() && path != "open") {
                val query = data.query?.let { "?" + it }.orEmpty()
                webView.loadUrl(entry.trimEnd('/') + "/" + path + query)
                return
            }
        }
        if (initial) webView.loadUrl(entry)
    }

    private fun injectSharedText() {
        val text = pendingSharedText ?: return
        val quoted = org.json.JSONObject.quote(text)
        webView.evaluateJavascript(
            "window.__xdSharedText=" + quoted +
                ";window.dispatchEvent(new CustomEvent('xd-shared-text',{detail:" + quoted + "}));",
            null
        )
        pendingSharedText = null
    }

    

    private fun requestConfiguredPermissions() {
        val toRequest = mutableListOf<String>()
        if (true) toRequest += Manifest.permission.ACCESS_FINE_LOCATION
        if (false) toRequest += Manifest.permission.CAMERA
        if (false) toRequest += Manifest.permission.RECORD_AUDIO
        if (true && android.os.Build.VERSION.SDK_INT >= 33) {
            toRequest += Manifest.permission.POST_NOTIFICATIONS
        }
        val missing = toRequest.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isNotEmpty()) {
            runtimePermLauncher.launch(missing.toTypedArray())
        }
    }
}
package com.aiverse.feature.agent.domain.tool.browser

import android.content.Context
import android.content.Intent
import android.content.MutableContextWrapper
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Base64
import android.view.ContextThemeWrapper
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.ConsoleMessage
import android.webkit.JavascriptInterface
import android.webkit.JsPromptResult
import android.webkit.JsResult
import android.webkit.MimeTypeMap
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.ValueCallback
import android.webkit.WebResourceRequest
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewFeature
import com.aiverse.R
import com.aiverse.core.util.FileLogger
import com.aiverse.feature.agent.domain.model.AgentImage
import com.aiverse.feature.workspace.domain.FileAccessProvider
import com.aiverse.feature.workspace.domain.PathHomeResolver
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton
import dagger.hilt.android.qualifiers.ApplicationContext

// 从 BrowserManager 拆出的扩展函数：Eruda 与开发者工具注入

    internal fun BrowserManager.loadErudaScript(): String {
        erudaScriptCache?.let { return it }
        val script = try {
            appContext.assets.open("plugin-ui/eruda.min.js").bufferedReader().use { it.readText() }
        } catch (e: Exception) {
            FileLogger.e(BrowserManager.TAG, "Failed to read eruda.min.js from assets", e)
            ""
        }
        erudaScriptCache = script
        return script
    }

    internal fun BrowserManager.injectEruda(wv: WebView, autoShow: Boolean) {
        val script = loadErudaScript()
        if (script.isBlank()) return
        val showCall = if (autoShow) "try { window.eruda.show(); } catch(e){}" else ""
        val js = """
            (function() {
                if (window.eruda) {
                    $showCall
                    return;
                }
                try {
                    $script
                    window.eruda.init();
                    $showCall
                } catch(e) {
                    console.error('Failed to init Eruda', e);
                }
            })()
        """.trimIndent()
        wv.evaluateJavascript(js, null)
    }

    internal suspend fun BrowserManager.toggleDevTools(tabId: String? = null): Boolean = withContext(Dispatchers.Main) {
        val targetId = tabId ?: activeTabId
        val tab = findTab(targetId) ?: return@withContext false
        val next = !tab.devToolsOpen
        tab.devToolsOpen = next

        try {
            WebView.setWebContentsDebuggingEnabled(true)
        } catch (e: Throwable) {
            FileLogger.w(BrowserManager.TAG, "Failed to setWebContentsDebuggingEnabled", e)
        }

        if (next) {
            injectEruda(tab.webView, autoShow = true)
        } else {
            val hideJs = """
                (function() {
                    if (window.eruda) {
                        try {
                            window.eruda.destroy();
                        } catch(e) {
                            try { window.eruda.hide(); } catch(_){}
                        }
                    }
                })()
            """.trimIndent()
            tab.webView.evaluateJavascript(hideJs, null)
        }
        publishState()
        next
    }

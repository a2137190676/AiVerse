package com.aiverse.feature.plugins.presentation

import android.annotation.SuppressLint
import android.net.Uri
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebView
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.material3.ExperimentalMaterial3Api
import compose.icons.feathericons.X
import com.aiverse.R
import com.aiverse.core.theme.AIEditorTheme
import com.aiverse.core.theme.Spacing
import com.aiverse.core.util.FileLogger
import com.aiverse.core.ui.AdaptiveModalBottomSheet
import compose.icons.FeatherIcons
import dagger.hilt.android.AndroidEntryPoint
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.CompletableDeferred
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * 插件应用内登录的承载页（`webview.login`）。
 *
 * 流程：用户在确认弹窗允许 → 加载目标站点登录页（与内置浏览器同走默认 profile）→
 * 用户在登录页完成后点右上角「保存」→ 读取该 URL 的 Cookie（含 HttpOnly，[CookieManager]
 * 不受 HttpOnly 限制）、按目标域二次过滤 → 回传 `{url, cookies}` 给挂起的 [PluginWebBridge.webviewLogin]。
 *
 * 安全边界：
 * - Cookie 仅内存传递：不落盘、不写日志；[FileLogger] 只记 pluginId / 错误码，绝不记 Cookie 值。
 * - resolve/reject 后只按登录页与目标域名清理本次写入的 Cookie，不清整盘默认 jar。
 *
 * 与 [PluginImportActivity] 同构：`@AndroidEntryPoint` + `ComponentActivity` + `AIEditorTheme`。
 * 宿主无关、返回栈干净：系统返回键 / 关闭按钮 → CANCELLED。
 */
@AndroidEntryPoint
class PluginLoginActivity : ComponentActivity() {

    private var requestStage by mutableStateOf(LoginStage.Confirm)
    private var loading by mutableStateOf(true)
    private var loginWebView by mutableStateOf<WebView?>(null)
    private var finished = false

    /** 离屏隐藏宿主：WebView 先挂上去触发 onAttachedToWindow，激活光栅化渲染管线（对齐内置浏览器）。 */
    private var hiddenHost: FrameLayout? = null

    /** 可见容器：Compose 界面出现后，把 WebView 从隐藏宿主移到这里铺满显示。 */
    private var visibleHost: FrameLayout? = null

    private val loginUrl by lazy { intent?.getStringExtra(EXTRA_LOGIN_URL).orEmpty() }
    private val targetDomain by lazy { intent?.getStringExtra(EXTRA_TARGET_DOMAIN).orEmpty() }
    private val pluginName by lazy { intent?.getStringExtra(EXTRA_PLUGIN_NAME).orEmpty() }
    private val cookieName by lazy { intent?.getStringExtra(EXTRA_COOKIE_NAME)?.takeIf { it.isNotEmpty() } }
    private val requestId by lazy { intent?.getStringExtra(EXTRA_REQUEST_ID).orEmpty() }
    /** 插件声明要读取的 localStorage 键（已由系统服务校验）；为空则不读取。 */
    private val localStorageKeys by lazy {
        intent?.getStringArrayExtra(EXTRA_LOCAL_STORAGE_KEYS)
            ?.filter { LOCAL_STORAGE_KEY.matches(it) }
            ?.take(MAX_LOCAL_STORAGE_KEYS)
            .orEmpty()
    }

    /** 当前登录 WebView 实际使用的 CookieManager。 */
    private var loginCookieManager: CookieManager? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        currentActivity.set(this)
        if (loginUrl.isBlank() || targetDomain.isBlank() || requestId.isBlank()) {
            FileLogger.w(TAG, "缺少登录参数")
            finish()
            return
        }
        // 离屏隐藏宿主（1×1、透明、移出屏），供 WebView 在可见前先挂到窗口上激活渲染管线。
        val host = FrameLayout(this).apply {
            layoutParams = ViewGroup.LayoutParams(1, 1)
            alpha = 0.001f
            translationX = -10000f
        }
        findViewById<ViewGroup>(android.R.id.content)?.addView(host)
        hiddenHost = host
        setContent {
            AIEditorTheme {
                when (requestStage) {
                    LoginStage.Confirm -> ConfirmScreen(
                        pluginName = pluginName,
                        domain = targetDomain,
                        onAllow = ::startLogin,
                        onCancel = { cancel() }
                    )
                    LoginStage.Web -> LoginScreen(
                        loading = loading,
                        onClose = { cancel() },
                        onSave = ::saveLogin
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        currentActivity.compareAndSet(this, null)
        // 兜底：无论正常 resolve/reject 还是系统回收，离开时都拆掉 WebView 并清 cookie jar。
        cleanupWebView()
        super.onDestroy()
    }

    /** 用户允许后创建登录 WebView（主线程）：先挂隐藏宿主激活渲染管线，再加载登录页。 */
    @SuppressLint("SetJavaScriptEnabled")
    private fun startLogin() {
        if (finished) return
        requestStage = LoginStage.Web
        val wv = PluginWebViewFactory.createLoginWebView(
            context = this,
            onCookieManagerResolved = { loginCookieManager = it },
            onNavigation = { /* 完成判定改由右上角保存按钮手动触发，导航不再自动回传 */ },
            onMainFrameError = { reject("INTERNAL", "sign-in page failed to load") },
            onLoadingChanged = { loading = it }
        )
        loginWebView = wv
        // 先挂隐藏宿主（已 attach 到窗口）激活光栅化管线，再加载登录页，避免 WebView 未挂窗口时首帧不合成。
        hiddenHost?.addView(wv)
        wv.loadUrl(loginUrl)
    }

    /**
     * 用户在登录页完成后手动点「保存」：读取当前页 Cookie，校验目标域与可选 cookieName，
     * 通过后作为成功结果回传；校验不过则留在页面提示，不关闭登录页。
     */
    private fun saveLogin() {
        if (finished) return
        val url = loginWebView?.url ?: loginUrl
        val host = runCatching { Uri.parse(url).host?.lowercase() }.getOrNull()
        if (host == null || !(host == targetDomain || host.endsWith(".$targetDomain"))) {
            toast(R.string.plugin_webview_login_save_domain_mismatch)
            return
        }
        val cookieManager = loginCookieManager ?: CookieManager.getInstance()
        val raw = runCatching { cookieManager.getCookie(url) }.getOrNull()
        if (raw.isNullOrBlank()) {
            toast(R.string.plugin_webview_login_save_no_cookie)
            return
        }
        if (cookieName != null && parseCookies(raw).none { it.first == cookieName }) {
            toast(R.string.plugin_webview_login_save_missing_session)
            return
        }
        val cookies = parseFilteredCookies(raw)
        if (localStorageKeys.isEmpty()) {
            resolve(Result.Success(url, cookies, null))
            return
        }
        // 读取插件声明的 localStorage 键：在登录页自身（目标域）里执行，只取指定键，不遍历。
        val wv = loginWebView
        if (wv == null) {
            resolve(Result.Success(url, cookies, null))
            return
        }
        val keysLiteral = localStorageKeys.joinToString(",") { "\"" + it.replace("\\", "\\\\").replace("\"", "\\\"") + "\"" }
        val script = "(function(){var o={};try{var ks=[$keysLiteral];" +
            "for(var i=0;i<ks.length;i++){var v=window.localStorage.getItem(ks[i]);if(v!==null&&v!==undefined){o[ks[i]]=v;}}}" +
            "catch(e){o.__error=String(e&&e.message||e);}return JSON.stringify(o);})()"
        wv.evaluateJavascript(script) { encoded ->
            if (finished) return@evaluateJavascript
            val values = parseLocalStorageResult(encoded)
            resolve(Result.Success(url, cookies, values))
        }
    }

    /** evaluateJavascript 回调是 JSON 编码后的字符串（或 null）；解出对象，只保留声明过的键。 */
    private fun parseLocalStorageResult(encoded: String?): JsonObject? {
        if (encoded.isNullOrBlank() || encoded == "null") return null
        val text = runCatching {
            (Json.parseToJsonElement(encoded) as? JsonPrimitive)?.content
        }.getOrNull() ?: return null
        val obj = runCatching { Json.parseToJsonElement(text) as? JsonObject }.getOrNull() ?: return null
        return buildJsonObject {
            obj.forEach { (k, v) ->
                val content = (v as? JsonPrimitive)?.contentOrNull ?: return@forEach
                if (k == "__error" || k in localStorageKeys) put(k, content)
            }
        }
    }

    private fun toast(@StringRes resId: Int) {
        Toast.makeText(this, getString(resId), Toast.LENGTH_LONG).show()
    }

    /**
     * 把 `CookieManager.getCookie(url)` 返回的 `name=value; ...` 串解析成 JSON 对象。
     *
     * 域约束说明：`getCookie(url)` 按 URL 作用域取值，属主域命中 targetDomain 的 cookie 才会
     * 出现在结果里（真正的域约束由 [saveLogin] 的 host 判定保证）。本方法**不再**逐条校验
     * cookie 属主域，只做格式转换并排除可能混入的属性名（Secure / HttpOnly / SameSite），
     * 请勿据本方法名误以为存在一道独立的按域过滤。
     */
    private fun parseFilteredCookies(raw: String) = buildJsonObject {
        parseCookies(raw).forEach { (key, value) ->
            if (!key.equals("Secure", true) && !key.equals("HttpOnly", true) && !key.equals("SameSite", true)) {
                put(key, value)
            }
        }
    }

    private fun parseCookies(raw: String): List<Pair<String, String>> =
        raw.split(';')
            .map { it.trim() }
            .mapNotNull { pair ->
                val idx = pair.indexOf('=')
                if (idx <= 0) null else pair.substring(0, idx).trim() to pair.substring(idx + 1).trim()
            }

    private fun resolve(result: Result) {
        if (finished) return
        finished = true
        PluginLoginActivity.complete(requestId, result)
        cleanupWebView()
        finish()
    }

    private fun reject(code: String, reason: String) {
        if (finished) return
        FileLogger.w(TAG, "登录未完成: code=$code")
        resolve(Result.Failure(code, reason))
    }

    private fun cancel() {
        if (finished) return
        reject("CANCELLED", "webview login cancelled")
    }

    /**
     * 拆掉登录 WebView 并清理本次登录写入的 Cookie。
     *
     * 登录 WebView 与浏览器同走默认 `CookieManager`，不能 `removeAllCookies(null)`，否则会连带
     * 清掉浏览器 / 其它 WebView 的登录态；这里只按登录页与目标域名清理本次写入的 Cookie。
     */
    private fun cleanupWebView() {
        loginWebView?.let { view ->
            (view.parent as? ViewGroup)?.removeView(view)
            runCatching { view.destroy() }
        }
        loginWebView = null
        visibleHost = null
        hiddenHost?.let { host ->
            (host.parent as? ViewGroup)?.removeView(host)
        }
        hiddenHost = null
        loginCookieManager?.let(::clearCookiesForLogin)
        loginCookieManager = null
    }

    /** 可见容器就绪后，把 WebView 从隐藏宿主移到可见容器，铺满显示。 */
    private fun attachToVisible(host: FrameLayout) {
        val wv = loginWebView ?: return
        visibleHost = host
        if (wv.parent !== host) {
            (wv.parent as? ViewGroup)?.removeView(wv)
            host.addView(
                wv,
                ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            )
        }
    }

    /** 降级到默认 jar 时，只清登录页与目标域名的 Cookie，不动整个全局 jar。 */
    private fun clearCookiesForLogin(cookieManager: CookieManager) {
        val urls = listOfNotNull(
            loginUrl.takeIf { it.isNotBlank() },
            "https://$targetDomain/"
        )
        urls.forEach { url ->
            val names = runCatching {
                parseCookies(cookieManager.getCookie(url).orEmpty()).map { it.first }
            }.getOrDefault(emptyList())
            names.forEach { name ->
                runCatching { cookieManager.setCookie(url, "$name=; Max-Age=0; Path=/") }
            }
        }
        runCatching { cookieManager.flush() }
    }

    @Composable
    @OptIn(ExperimentalMaterial3Api::class)
    private fun ConfirmScreen(
        pluginName: String,
        domain: String,
        onAllow: () -> Unit,
        onCancel: () -> Unit
    ) {
        AdaptiveModalBottomSheet(
            onDismissRequest = onCancel
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.lg)
                    .padding(bottom = Spacing.xl),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                Text(
                    text = stringResource(R.string.plugin_webview_login_confirm_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.plugin_webview_login_confirm_body, pluginName, domain),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(Spacing.sm))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.plugin_webview_login_confirm_cancel))
                    }
                    Button(
                        onClick = onAllow,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.plugin_webview_login_confirm_allow))
                    }
                }
                // Spacing 由主题 token 提供；此处仅占位以保持底部安全间距。
                Spacer(modifier = Modifier.height(Spacing.xs))
            }
        }
    }

    @Composable
    private fun LoginScreen(
        loading: Boolean,
        onClose: () -> Unit,
        onSave: () -> Unit
    ) {
        BackHandler(onBack = onClose)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.sm, vertical = Spacing.sm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = FeatherIcons.X,
                        contentDescription = stringResource(R.string.plugin_webview_login_confirm_cancel),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = stringResource(R.string.plugin_webview_login_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(start = Spacing.sm)
                )
                Spacer(modifier = Modifier.weight(1f))
                Button(onClick = onSave, enabled = !loading) {
                    Text(stringResource(R.string.plugin_webview_login_save))
                }
            }
            if (loading) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.sm)
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                val context = LocalContext.current
                val host = remember { FrameLayout(context) }
                loginWebView?.let { view ->
                    AndroidView(
                        factory = {
                            // 显式允许触摸聚焦，避免点击登录输入框不弹输入法。
                            view.isFocusable = true
                            view.isFocusableInTouchMode = true
                            // 可见容器就绪后，把 WebView 从隐藏宿主移到这里铺满显示。
                            attachToVisible(host)
                            host
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }

    /** 登录结果：成功带最终 URL、已过滤 Cookie 与插件声明的 localStorage 键值；失败带宿主错误码（不含凭证值）。 */
    sealed interface Result {
        data class Success(val url: String, val cookies: JsonObject, val localStorage: JsonObject?) : Result
        data class Failure(val code: String, val reason: String) : Result
    }

    private enum class LoginStage { Confirm, Web }

    companion object {
        private const val TAG = "PluginLoginActivity"
        const val EXTRA_REQUEST_ID = "requestId"
        const val EXTRA_LOGIN_URL = "loginUrl"
        const val EXTRA_TARGET_DOMAIN = "targetDomain"
        const val EXTRA_PLUGIN_NAME = "pluginName"
        const val EXTRA_COOKIE_NAME = "cookieName"
        const val EXTRA_LOCAL_STORAGE_KEYS = "localStorageKeys"
        private const val MAX_LOCAL_STORAGE_KEYS = 10
        private val LOCAL_STORAGE_KEY = Regex("^[A-Za-z0-9_.:-]{1,64}$")

        /**
         * pending-result 注册表：bridge 用 requestId 挂起等待，Activity 完成后 set 结果。
         * 仅内存持有，不落盘。
         */
        private val pending = ConcurrentHashMap<String, CompletableDeferred<Result>>()
        private val currentActivity = AtomicReference<PluginLoginActivity?>(null)

        /** 注册一个挂起结果；已存在（并发登录）返回非 null。requestId 由调用方（bridge）生成并显式传入。 */
        fun register(requestId: String, deferred: CompletableDeferred<Result>): CompletableDeferred<Result>? =
            pending.putIfAbsent(requestId, deferred)

        /** bridge 收尾（正常/超时/取消/页面关闭）时移除注册项。 */
        fun unregister(id: String) {
            pending.remove(id)
        }

        /** Activity 完成登录后回填结果。 */
        fun complete(id: String, result: Result) {
            pending[id]?.complete(result)
        }

        /**
         * 插件页面关闭（[PluginWebBridge.close]）时的联动：取消挂起结果、结束登录 Activity。
         * Cookie 清理由 Activity onDestroy 的 [cleanupWebView] 完成。
         */
        fun cancelForBridge() {
            val activity = currentActivity.getAndSet(null) ?: return
            // 以 CANCELLED 回填，令仍在 await 的 bridge 协程立刻恢复并走 finally.unregister；
            // 不 clear() 整表，避免抹掉注册项导致 unregister 语义失效。
            pending.forEach { (_, deferred) ->
                deferred.complete(Result.Failure("CANCELLED", "webview login cancelled"))
            }
            runCatching { activity.finish() }
        }
    }
}

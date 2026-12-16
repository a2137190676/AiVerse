package com.aiverse.feature.settings.data.auth

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import com.aiverse.feature.settings.domain.model.AIProviderConfig
import com.aiverse.feature.settings.domain.model.ProviderType
import com.aiverse.feature.settings.domain.repository.AIProviderRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import okhttp3.FormBody
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.SocketTimeoutException
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.inject.Inject
import javax.inject.Singleton

/** 一次订阅账号 OAuth 登录得到的凭据。 */
data class SubscriptionCredentials(
    val accessToken: String = "",
    val refreshToken: String = "",
    val expiresAtMillis: Long = 0L,
    val accountId: String = "",
    val email: String = "",
    val plan: String = ""
) {
    val isLoggedIn: Boolean get() = accessToken.isNotBlank()
}

/** 订阅登录 UI 状态；[status] 用简单枚举区分，成功态带凭据。 */
enum class SubscriptionLoginStatus { IDLE, WAITING, DEVICE_CODE, SUCCESS, ERROR, CANCELLED }

data class SubscriptionLoginState(
    val providerType: ProviderType? = null,
    val status: SubscriptionLoginStatus = SubscriptionLoginStatus.IDLE,
    val message: String = "",
    val verificationUrl: String = "",
    val userCode: String = "",
    val credentials: SubscriptionCredentials? = null
)

/**
 * ChatGPT 订阅 / Grok 订阅的 OAuth 管理器。
 *
 * 协议与 RikkaHub 的 ChatGPTAuth / GrokAuth / ProviderAccountManager 对齐：
 * - ChatGPT 使用 Codex CLI 的授权码 + PKCE 流程（固定 127.0.0.1:1455 回调，浏览器授权期间由
 *   [SubscriptionOAuthService] 前台保活）；token 刷新接口只接受 JSON，且不带 scope。
 * - Grok 使用 Grok CLI 设备码流程；刷新接口接受标准表单。
 * - 过期宽限 5 分钟；401 时强制刷新一次并重试（由适配器通过 [refreshAfterUnauthorized] 调用）。
 * token 入库存加密字段，刷新时自动回写仓库。
 */
@Singleton
class SubscriptionAuthManager @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val client: OkHttpClient,
    private val repository: AIProviderRepository
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val refreshMutex = Mutex()

    companion object {
        private const val CHATGPT_CLIENT_ID = "app_EMoamEEZ73f0CkXaXp7hrann"
        private const val CHATGPT_REDIRECT_URI = "http://127.0.0.1:1455/auth/callback"
        private const val CHATGPT_AUTH_URL = "https://auth.openai.com/oauth/authorize"
        private const val CHATGPT_TOKEN_URL = "https://auth.openai.com/oauth/token"
        private const val CHATGPT_SCOPE = "openid profile email offline_access"
        private const val CHATGPT_AUTH_CLAIM = "https://api.openai.com/auth"
        private const val CHATGPT_PROFILE_CLAIM = "https://api.openai.com/profile"

        private const val GROK_CLIENT_ID = "b1a00492-073a-47ea-816f-4c329264a828"
        private const val GROK_DEVICE_CODE_URL = "https://auth.x.ai/oauth2/device/code"
        private const val GROK_TOKEN_URL = "https://auth.x.ai/oauth2/token"
        private const val GROK_USERINFO_URL = "https://auth.x.ai/oauth2/userinfo"
        private const val GROK_SCOPE = "openid profile email offline_access grok-cli:access api:access"
        private const val GROK_DEFAULT_VERIFICATION_URI = "https://accounts.x.ai/device"
        private const val CHATGPT_USAGE_URL = "https://chatgpt.com/backend-api/wham/usage"
        private const val GROK_CLI_BASE_URL = "https://cli-chat-proxy.grok.com/v1"

        private const val LOGIN_TIMEOUT_MS = 10 * 60 * 1000L
        private const val TOKEN_REFRESH_LEEWAY_MS = 5 * 60 * 1000L
    }

    /** 启动订阅账号登录；[onState] 用于把等待/设备码/成功/失败状态回传 UI。 */
    suspend fun login(type: ProviderType, onState: (SubscriptionLoginState) -> Unit): SubscriptionCredentials {
        val creds = when (type) {
            ProviderType.CHATGPT_SUBSCRIPTION -> loginChatGPT(onState)
            ProviderType.GROK_SUBSCRIPTION -> loginGrok(onState)
            else -> throw IllegalArgumentException("不是账号订阅型提供商: $type")
        }
        onState(
            SubscriptionLoginState(
                providerType = type,
                status = SubscriptionLoginStatus.SUCCESS,
                message = "登录成功",
                credentials = creds
            )
        )
        return creds
    }

    /**
     * 保证 access token 可用：未过期直接返回；距过期不足 5 分钟（或过期/未知）则刷新并写回仓库。
     * 如果没有任何已登录凭据，返回原配置，由调用方报错提示先登录。
     */
    suspend fun ensureFresh(config: AIProviderConfig): AIProviderConfig {
        if (!config.type.isSubscription) return config
        if (config.subscriptionAccessToken.isBlank()) {
            throw IllegalStateException("请先在供应商配置中登录${config.type.subscriptionDefaultName}")
        }
        val now = System.currentTimeMillis()
        val expiresAt = config.subscriptionExpiresAt
        if (expiresAt > 0L && expiresAt - TOKEN_REFRESH_LEEWAY_MS > now) return config
        return refreshMutex.withLock {
            val latest = repository.getProviderById(config.id) ?: config
            val latestExpiresAt = latest.subscriptionExpiresAt
            if (latest.subscriptionAccessToken.isNotBlank() &&
                latestExpiresAt > 0L && latestExpiresAt - TOKEN_REFRESH_LEEWAY_MS > now
            ) {
                return@withLock latest
            }
            if (latest.subscriptionRefreshToken.isBlank()) {
                throw IllegalStateException("${latest.type.subscriptionDefaultName}登录已过期，请重新登录")
            }
            refreshLocked(latest)
        }
    }

    /**
     * 请求收到 401 时强制刷新一次（对应 RikkaHub 的 AccountTokenAuthenticator）。
     * 传入被服务端拒绝的 access token：若并发请求已刷新过，直接返回最新的 token，不重复轮换 refresh token。
     */
    suspend fun refreshAfterUnauthorized(config: AIProviderConfig, rejectedAccessToken: String): AIProviderConfig? {
        if (!config.type.isSubscription) return null
        return refreshMutex.withLock {
            val latest = repository.getProviderById(config.id) ?: config
            if (latest.subscriptionAccessToken.isNotBlank() &&
                rejectedAccessToken.isNotBlank() &&
                latest.subscriptionAccessToken != rejectedAccessToken
            ) {
                return@withLock latest
            }
            if (latest.subscriptionRefreshToken.isBlank()) return@withLock null
            runCatching { refreshLocked(latest) }.getOrNull()
        }
    }

    /** 为账号订阅型 provider 构造附加请求头（ChatGPT 需要账号 ID 与 Codex originator）。 */
    fun subscriptionHeaders(config: AIProviderConfig): Map<String, String> {
        // 与 RikkaHub configureAccountAuth 一致：先应用 customHeaders，账号鉴权头后写入并覆盖同名头。
        // Authorization 由 adapter 的 @Header 单独携带，这里剔除用户自定义的同名头，避免重复。
        val merged = linkedMapOf<String, String>()
        config.customHeaders.forEach { (name, value) ->
            if (name.isNotBlank() && !name.equals("Authorization", ignoreCase = true)) {
                merged[name] = value
            }
        }
        if (config.type == ProviderType.CHATGPT_SUBSCRIPTION) {
            if (config.subscriptionAccountId.isNotBlank()) {
                merged["ChatGPT-Account-ID"] = config.subscriptionAccountId
            }
            merged["originator"] = "codex_cli_rs"
        }
        return merged
    }

    /**
     * 查询账号订阅型提供商的用量窗口（与 RikkaHub 对齐）：
     * - ChatGPT: GET /backend-api/wham/usage，取 rate_limit 下的主/次窗口；
     * - Grok: GET cli-chat-proxy /billing?format=credits（按周），统一计费账号回退到 /billing（按月）。
     */
    suspend fun fetchSubscriptionQuota(config: AIProviderConfig): SubscriptionQuota? = withContext(Dispatchers.IO) {
        if (!config.type.isSubscription || config.subscriptionAccessToken.isBlank()) return@withContext null
        when (config.type) {
            ProviderType.CHATGPT_SUBSCRIPTION -> {
                val body = fetchQuotaBody(config, CHATGPT_USAGE_URL, grokCli = false) ?: return@withContext null
                parseCodexSubscriptionUsage(body, json)
            }
            ProviderType.GROK_SUBSCRIPTION -> {
                val creditsBody = fetchQuotaBody(config, "$GROK_CLI_BASE_URL/billing?format=credits", grokCli = true)
                    ?: return@withContext null
                val credits = runCatching { json.parseToJsonElement(creditsBody).jsonObject }.getOrNull()
                    ?: return@withContext null
                val weekly = parseGrokWeeklyUsage(credits)
                if (weekly != null && !credits.isUnifiedBilling()) return@withContext weekly
                val monthlyBody = fetchQuotaBody(config, "$GROK_CLI_BASE_URL/billing", grokCli = true)
                val monthly = monthlyBody?.let { runCatching { json.parseToJsonElement(it).jsonObject }.getOrNull() }
                    ?.let { parseGrokMonthlyUsage(it) }
                monthly ?: weekly ?: SubscriptionQuota(windows = emptyList(), limitReached = false)
            }
            else -> null
        }
    }

    private suspend fun fetchQuotaBody(config: AIProviderConfig, url: String, grokCli: Boolean): String? {
        var current = runCatching { ensureFresh(config) }.getOrElse { config }
        if (current.subscriptionAccessToken.isBlank()) return null
        repeat(2) { attempt ->
            val builder = Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .header("Authorization", "Bearer ${current.subscriptionAccessToken}")
            subscriptionHeaders(current).forEach { (name, value) -> builder.header(name, value) }
            if (grokCli) builder.header("X-XAI-Token-Auth", "xai-grok-cli")
            val result = runCatching {
                client.newCall(builder.get().build()).execute().use { response ->
                    response.code to response.body?.string().orEmpty()
                }
            }.getOrNull() ?: return null
            val (code, body) = result
            if (code in 200..299) return body.takeIf { it.isNotBlank() }
            if (code == 401 && attempt == 0) {
                val refreshed = refreshAfterUnauthorized(current, current.subscriptionAccessToken) ?: return null
                current = refreshed
            } else {
                return null
            }
        }
        return null
    }

    // ── ChatGPT：授权码 + PKCE ──

    private suspend fun loginChatGPT(onState: (SubscriptionLoginState) -> Unit): SubscriptionCredentials = withContext(Dispatchers.IO) {
        val verifier = randomUrlToken(32)
        val challenge = Base64.getUrlEncoder().withoutPadding()
            .encodeToString(MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray(Charsets.US_ASCII)))
        val state = randomUrlToken(16)
        // 用 OkHttp HttpUrl 构造与编码，参数顺序与 RikkaHub ChatGPTAuth.authorizationRequest 完全一致。
        val authUrl = CHATGPT_AUTH_URL.toHttpUrl().newBuilder()
            .addQueryParameter("response_type", "code")
            .addQueryParameter("client_id", CHATGPT_CLIENT_ID)
            .addQueryParameter("redirect_uri", CHATGPT_REDIRECT_URI)
            .addQueryParameter("code_challenge", challenge)
            .addQueryParameter("code_challenge_method", "S256")
            .addQueryParameter("state", state)
            .addQueryParameter("scope", CHATGPT_SCOPE)
            .addQueryParameter("id_token_add_organizations", "true")
            .addQueryParameter("codex_cli_simplified_flow", "true")
            .addQueryParameter("originator", "codex_cli_rs")
            .build()
            .toString()
        onState(
            SubscriptionLoginState(
                providerType = ProviderType.CHATGPT_SUBSCRIPTION,
                status = SubscriptionLoginStatus.WAITING,
                message = "请在浏览器中完成 ChatGPT 登录",
                verificationUrl = authUrl
            )
        )

        val server = ServerSocket()
        var fgsAcquired = false
        try {
            server.reuseAddress = true
            server.bind(InetSocketAddress(InetAddress.getByName("127.0.0.1"), 1455))
            server.soTimeout = 1000

            if (!SubscriptionOAuthService.acquire(context, state)) {
                throw IllegalStateException("无法启动授权回调保活服务，请重试")
            }
            fgsAcquired = true
            openBrowser(authUrl)

            val callback = withTimeout(LOGIN_TIMEOUT_MS) {
                while (true) {
                    currentCoroutineContext().ensureActive()
                    val socket = try {
                        server.accept()
                    } catch (_: SocketTimeoutException) {
                        null
                    } ?: continue
                    var accepted: OAuthCallbackResult? = null
                    socket.use { s ->
                        s.soTimeout = 3000
                        val requestLine = s.getInputStream().bufferedReader(Charsets.UTF_8).readLine().orEmpty()
                        val path = requestLine.split(" ").getOrNull(1).orEmpty()
                        val url = "http://127.0.0.1:1455$path".toHttpUrlOrNull()
                        if (url != null && url.encodedPath == "/auth/callback") {
                            val callbackState = url.queryParameter("state")
                            val code = url.queryParameter("code")
                            val error = url.queryParameter("error")
                            val errorDescription = url.queryParameter("error_description")
                            // 与 RikkaHub OAuthLoopbackCallbackServer 一致：state 不匹配或既无 code 又无 error
                            // 时回 400，不结束当前授权会话，继续等待正确的回调。
                            if (callbackState != state || (code.isNullOrBlank() && error.isNullOrBlank())) {
                                writeHttpResponse(s, 400, "Bad Request", "授权回调无效，请返回 AiVerse 重新发起登录。")
                            } else {
                                val html = if (error.isNullOrBlank()) {
                                    "登录成功，请返回 AiVerse 继续使用。"
                                } else {
                                    "登录未完成，请返回 AiVerse 查看错误详情。"
                                }
                                writeHttpResponse(s, 200, "OK", html)
                                accepted = OAuthCallbackResult(code, error, errorDescription)
                            }
                        } else {
                            s.getOutputStream().write(
                                "HTTP/1.1 404 Not Found\r\nContent-Length: 0\r\nConnection: close\r\n\r\n"
                                    .toByteArray(Charsets.US_ASCII)
                            )
                            s.getOutputStream().flush()
                        }
                    }
                    accepted?.let { return@withTimeout it }
                }
                @Suppress("UNREACHABLE_CODE")
                throw IllegalStateException("unreachable")
            }

            if (!callback.error.isNullOrBlank()) {
                throw IllegalStateException("ChatGPT 授权失败：${callback.errorDescription ?: callback.error}")
            }
            val code = callback.code ?: throw IllegalStateException("未收到授权码")
            exchangeChatGPTCode(code, verifier)
        } finally {
            runCatching { server.close() }
            if (fgsAcquired) {
                runCatching { SubscriptionOAuthService.release(context, state) }
            }
        }
    }

    private data class OAuthCallbackResult(
        val code: String?,
        val error: String?,
        val errorDescription: String?
    )

    private fun writeHttpResponse(socket: java.net.Socket, code: Int, status: String, message: String) {
        val html = "<html><body style='font-family:sans-serif;padding:32px'><h2>AiVerse</h2><p>$message</p></body></html>"
        val bytes = html.toByteArray(Charsets.UTF_8)
        val out = socket.getOutputStream()
        val header = "HTTP/1.1 $code $status\r\nContent-Type: text/html; charset=utf-8\r\n" +
            "Cache-Control: no-store\r\nContent-Length: ${bytes.size}\r\nConnection: close\r\n\r\n"
        out.write(header.toByteArray(Charsets.US_ASCII))
        out.write(bytes)
        out.flush()
    }

    private fun exchangeChatGPTCode(code: String, verifier: String): SubscriptionCredentials {
        val form = FormBody.Builder()
            .add("grant_type", "authorization_code")
            .add("code", code)
            .add("redirect_uri", CHATGPT_REDIRECT_URI)
            .add("client_id", CHATGPT_CLIENT_ID)
            .add("code_verifier", verifier)
            .build()
        val request = Request.Builder()
            .url(CHATGPT_TOKEN_URL)
            .header("Accept", "application/json")
            .post(form)
            .build()
        val body = executeJson(request, "ChatGPT 换取 token 失败")
        return parseTokenResponse(ProviderType.CHATGPT_SUBSCRIPTION, body, previous = null)
    }

    // ── Grok：设备码 ──

    private suspend fun loginGrok(onState: (SubscriptionLoginState) -> Unit): SubscriptionCredentials = withContext(Dispatchers.IO) {
        val form = FormBody.Builder()
            .add("client_id", GROK_CLIENT_ID)
            .add("scope", GROK_SCOPE)
            .build()
        val deviceJson = executeJson(
            Request.Builder()
                .url(GROK_DEVICE_CODE_URL)
                .header("Accept", "application/json")
                .post(form)
                .build(),
            "Grok 设备码申请失败"
        )
        val deviceCode = deviceJson.str("device_code") ?: throw IllegalStateException("Grok 设备码响应缺少 device_code")
        val userCode = deviceJson.str("user_code").orEmpty()
        val verificationUri = (deviceJson.str("verification_uri_complete")
            ?: deviceJson.str("verification_uri"))
            ?.takeIf { it.startsWith("https://") }
            ?: GROK_DEFAULT_VERIFICATION_URI
        val expiresIn = deviceJson.str("expires_in")?.toLongOrNull() ?: 600L
        var interval = (deviceJson.str("interval")?.toLongOrNull() ?: 5L).coerceIn(1L, 60L)

        onState(
            SubscriptionLoginState(
                providerType = ProviderType.GROK_SUBSCRIPTION,
                status = SubscriptionLoginStatus.DEVICE_CODE,
                message = if (userCode.isNotBlank()) "已在浏览器打开授权页，确认码：$userCode" else "请在浏览器中完成 Grok 授权",
                verificationUrl = verificationUri,
                userCode = userCode
            )
        )
        openBrowser(verificationUri)

        var waited = 0L
        while (waited < expiresIn) {
            delay(interval * 1000L)
            waited += interval
            val pollForm = FormBody.Builder()
                .add("grant_type", "urn:ietf:params:oauth:grant-type:device_code")
                .add("device_code", deviceCode)
                .add("client_id", GROK_CLIENT_ID)
                .build()
            val request = Request.Builder()
                .url(GROK_TOKEN_URL)
                .header("Accept", "application/json")
                .post(pollForm)
                .build()
            var obtained: SubscriptionCredentials? = null
            client.newCall(request).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                val obj = runCatching { json.parseToJsonElement(body).jsonObject }.getOrNull()
                if (resp.isSuccessful) {
                    val tokenObj = obj ?: throw IllegalStateException("Grok 授权响应格式异常")
                    if (tokenObj.str("access_token") == null) {
                        throw IllegalStateException("Grok 授权响应缺少 access_token")
                    }
                    var creds = parseTokenResponse(ProviderType.GROK_SUBSCRIPTION, tokenObj, previous = null)
                    if (creds.email.isBlank()) creds = creds.copy(email = fetchGrokEmail(creds.accessToken))
                    obtained = creds
                } else {
                    when (val error = obj.str("error") ?: "http_${resp.code}") {
                        "authorization_pending" -> Unit
                        "slow_down" -> interval += 5L
                        "access_denied" -> throw IllegalStateException("已拒绝 Grok 授权")
                        "expired_token" -> throw IllegalStateException("Grok 设备码已过期，请重试")
                        else -> throw IllegalStateException(
                            "Grok 授权失败（HTTP ${resp.code}）：${obj.str("error_description") ?: body.take(200)}"
                        )
                    }
                }
            }
            obtained?.let { return@withContext it }
        }
        throw IllegalStateException("Grok 设备码已过期，请重试")
    }

    private fun fetchGrokEmail(accessToken: String): String {
        return runCatching {
            val req = Request.Builder()
                .url(GROK_USERINFO_URL)
                .header("Authorization", "Bearer $accessToken")
                .header("Accept", "application/json")
                .get()
                .build()
            val obj = executeJson(req, "Grok 用户信息获取失败")
            obj.str("email").orEmpty()
        }.getOrDefault("")
    }

    private suspend fun refreshLocked(latest: AIProviderConfig): AIProviderConfig {
        val previous = SubscriptionCredentials(
            accessToken = latest.subscriptionAccessToken,
            refreshToken = latest.subscriptionRefreshToken,
            expiresAtMillis = latest.subscriptionExpiresAt,
            accountId = latest.subscriptionAccountId,
            email = latest.subscriptionEmail,
            plan = latest.subscriptionPlan
        )
        val creds = refreshToken(latest.type, latest.subscriptionRefreshToken, previous)
        val merged = creds.copy(
            // 与 RikkaHub 一致：刷新响应缺失的 refresh_token / accountId / email / plan 沿用旧值。
            refreshToken = creds.refreshToken.ifBlank { previous.refreshToken },
            email = creds.email.ifBlank { previous.email },
            accountId = creds.accountId.ifBlank { previous.accountId },
            plan = creds.plan.ifBlank { previous.plan }
        )
        val updated = latest.copy(
            subscriptionAccessToken = merged.accessToken,
            subscriptionRefreshToken = merged.refreshToken,
            subscriptionExpiresAt = merged.expiresAtMillis,
            subscriptionAccountId = merged.accountId,
            subscriptionEmail = merged.email,
            subscriptionPlan = merged.plan
        )
        repository.saveProvider(updated)
        return updated
    }

    private suspend fun refreshToken(
        type: ProviderType,
        refreshToken: String,
        previous: SubscriptionCredentials?
    ): SubscriptionCredentials {
        return withContext(Dispatchers.IO) {
            val tokenUrl = if (type == ProviderType.CHATGPT_SUBSCRIPTION) CHATGPT_TOKEN_URL else GROK_TOKEN_URL
            val clientId = if (type == ProviderType.CHATGPT_SUBSCRIPTION) CHATGPT_CLIENT_ID else GROK_CLIENT_ID
            // ChatGPT 刷新使用 JSON（且不带 scope，与 RikkaHub refreshRequest 一致）；Grok 使用标准表单。
            val request = if (type == ProviderType.CHATGPT_SUBSCRIPTION) {
                val payload = buildJsonObject {
                    put("grant_type", JsonPrimitive("refresh_token"))
                    put("refresh_token", JsonPrimitive(refreshToken))
                    put("client_id", JsonPrimitive(clientId))
                }.toString()
                Request.Builder()
                    .url(tokenUrl)
                    .header("Accept", "application/json")
                    .post(payload.toRequestBody("application/json; charset=utf-8".toMediaType()))
                    .build()
            } else {
                val form = FormBody.Builder()
                    .add("grant_type", "refresh_token")
                    .add("refresh_token", refreshToken)
                    .add("client_id", clientId)
                    .build()
                Request.Builder()
                    .url(tokenUrl)
                    .header("Accept", "application/json")
                    .post(form)
                    .build()
            }
            val body = executeJson(request, "${type.subscriptionDefaultName} token 刷新失败")
            parseTokenResponse(type, body, previous)
        }
    }

    private fun executeJson(request: Request, fallbackMessage: String): JsonObject {
        client.newCall(request).execute().use { resp ->
            val text = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                val obj = runCatching { json.parseToJsonElement(text).jsonObject }.getOrNull()
                val err = obj.str("error_description") ?: obj.str("error") ?: text.take(200)
                throw IllegalStateException("$fallbackMessage（HTTP ${resp.code}）：$err")
            }
            return runCatching { json.parseToJsonElement(text).jsonObject }
                .getOrElse { throw IllegalStateException("$fallbackMessage：响应格式异常") }
        }
    }

    /**
     * 与 RikkaHub ChatGPTAuth.toCredential / GrokAuth.toCredential 对齐：
     * 同时解码 access_token 与 id_token 的 JWT claims；响应缺失字段沿用 [previous]。
     */
    private fun parseTokenResponse(
        type: ProviderType,
        obj: JsonObject,
        previous: SubscriptionCredentials?
    ): SubscriptionCredentials {
        val access = obj.str("access_token") ?: throw IllegalStateException("响应缺少 access_token")
        val refresh = obj.str("refresh_token").orEmpty()
        val accessClaims = runCatching { decodeJwtPayload(access) }.getOrNull()
        val idClaims = obj.str("id_token")?.takeIf { it.isNotBlank() }
            ?.let { runCatching { decodeJwtPayload(it) }.getOrNull() }
        val expiresAtMillis = obj.str("expires_in")?.toLongOrNull()?.takeIf { it > 0 }?.let {
            System.currentTimeMillis() + it * 1000L
        } ?: accessClaims?.str("exp")?.toLongOrNull()?.let { it * 1000L } ?: 0L

        val accountId: String
        val email: String
        val plan: String
        if (type == ProviderType.CHATGPT_SUBSCRIPTION) {
            val authClaims = (idClaims ?: accessClaims)?.obj(CHATGPT_AUTH_CLAIM)
            accountId = authClaims?.str("chatgpt_account_id") ?: previous?.accountId ?: ""
            email = idClaims?.str("email")
                ?: idClaims?.obj(CHATGPT_PROFILE_CLAIM)?.str("email")
                ?: previous?.email
                ?: ""
            plan = authClaims?.str("chatgpt_plan_type") ?: previous?.plan ?: ""
        } else {
            accountId = accessClaims?.str("sub") ?: idClaims?.str("sub") ?: previous?.accountId ?: ""
            email = idClaims?.str("email") ?: accessClaims?.str("email") ?: previous?.email ?: ""
            plan = previous?.plan ?: ""
        }
        return SubscriptionCredentials(
            accessToken = access,
            refreshToken = refresh,
            expiresAtMillis = expiresAtMillis,
            accountId = accountId,
            email = email,
            plan = plan
        )
    }

    private fun decodeJwtPayload(token: String): JsonObject {
        val part = token.split('.').getOrNull(1) ?: throw IllegalArgumentException("not jwt")
        val decoded = String(Base64.getUrlDecoder().decode(part), Charsets.UTF_8)
        return json.parseToJsonElement(decoded).jsonObject
    }

    private fun openBrowser(url: String) {
        runCatching {
            val intent = CustomTabsIntent.Builder().setShowTitle(true).build().intent
            intent.data = Uri.parse(url)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }.recoverCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }.getOrElse {
            throw IllegalStateException("无法打开浏览器：${it.message ?: "未找到可用浏览器"}")
        }
    }

    private fun randomUrlToken(bytes: Int): String {
        val buf = ByteArray(bytes)
        SecureRandom().nextBytes(buf)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(buf)
    }

    private fun JsonObject?.str(key: String): String? =
        (this?.get(key) as? JsonPrimitive)?.contentOrNull

    private fun JsonObject?.obj(key: String): JsonObject? =
        this?.get(key)?.let { runCatching { it.jsonObject }.getOrNull() }
}

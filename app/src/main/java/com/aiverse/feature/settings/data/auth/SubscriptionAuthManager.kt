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
import kotlinx.coroutines.delay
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
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.net.InetAddress
import java.net.ServerSocket
import java.net.SocketTimeoutException
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import java.util.concurrent.TimeUnit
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
 * ChatGPT 使用 Codex CLI 的授权码 + PKCE 流程（本地 127.0.0.1:1455 回调）；
 * Grok 使用 Grok CLI 的设备码流程。token 入库存加密字段，刷新时自动回写仓库。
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

        private const val GROK_CLIENT_ID = "b1a00492-073a-47ea-816f-4c329264a828"
        private const val GROK_DEVICE_CODE_URL = "https://auth.x.ai/oauth2/device/code"
        private const val GROK_TOKEN_URL = "https://auth.x.ai/oauth2/token"
        private const val GROK_USERINFO_URL = "https://auth.x.ai/oauth2/userinfo"
        private const val GROK_SCOPE = "openid profile email offline_access grok-cli:access api:access"

        private const val LOGIN_TIMEOUT_MS = 10 * 60 * 1000L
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
     * 保证 access token 可用：未过期直接返回；临近过期（60 秒内）或已过期则刷新并写回仓库。
     * 如果没有任何已登录凭据，返回原配置，由调用方报错提示先登录。
     */
    suspend fun ensureFresh(config: AIProviderConfig): AIProviderConfig {
        if (!config.type.isSubscription) return config
        if (config.subscriptionAccessToken.isBlank()) {
            throw IllegalStateException("请先在供应商配置中登录${config.type.subscriptionDefaultName}")
        }
        val now = System.currentTimeMillis()
        val expiresAt = config.subscriptionExpiresAt
        if (expiresAt > now + 60_000L) return config
        return refreshMutex.withLock {
            val latest = repository.getProviderById(config.id) ?: config
            if (latest.subscriptionExpiresAt > now + 60_000L && latest.subscriptionAccessToken.isNotBlank()) {
                return@withLock latest
            }
            if (latest.subscriptionRefreshToken.isBlank()) {
                throw IllegalStateException("${latest.type.subscriptionDefaultName}登录已过期，请重新登录")
            }
            val creds = refreshToken(latest.type, latest.subscriptionRefreshToken)
            val merged = creds.copy(
                // 某些服务端刷新时不一定回传 refresh_token，保留旧值。
                refreshToken = creds.refreshToken.ifBlank { latest.subscriptionRefreshToken },
                email = creds.email.ifBlank { latest.subscriptionEmail },
                accountId = creds.accountId.ifBlank { latest.subscriptionAccountId },
                plan = creds.plan.ifBlank { latest.subscriptionPlan }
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
            updated
        }
    }

    /** 为账号订阅型 provider 构造附加请求头（ChatGPT 需要账号 ID 与 Codex originator）。 */
    fun subscriptionHeaders(config: AIProviderConfig): Map<String, String> {
        val base = buildMap {
            if (config.type == ProviderType.CHATGPT_SUBSCRIPTION) {
                put("originator", "codex_cli_rs")
                if (config.subscriptionAccountId.isNotBlank()) {
                    put("ChatGPT-Account-ID", config.subscriptionAccountId)
                }
            }
        }
        // 用户自定义头优先覆盖。
        return if (config.customHeaders.isEmpty()) base else base + config.customHeaders
    }

    // ── ChatGPT：授权码 + PKCE ──

    private suspend fun loginChatGPT(onState: (SubscriptionLoginState) -> Unit): SubscriptionCredentials = withContext(Dispatchers.IO) {
        val verifier = randomUrlToken(48)
        val challenge = Base64.getUrlEncoder().withoutPadding()
            .encodeToString(MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray(Charsets.US_ASCII)))
        val state = randomUrlToken(24)
        val authUrl = buildString {
            append(CHATGPT_AUTH_URL)
            append("?response_type=code")
            append("&client_id=").append(CHATGPT_CLIENT_ID)
            append("&redirect_uri=").append(Uri.encode(CHATGPT_REDIRECT_URI))
            append("&scope=").append(Uri.encode(CHATGPT_SCOPE))
            append("&code_challenge=").append(challenge)
            append("&code_challenge_method=S256")
            append("&state=").append(state)
            append("&id_token_add_organizations=true")
            append("&codex_cli_simplified_flow=true")
            append("&originator=codex_cli_rs")
        }
        onState(
            SubscriptionLoginState(
                providerType = ProviderType.CHATGPT_SUBSCRIPTION,
                status = SubscriptionLoginStatus.WAITING,
                message = "请在浏览器中完成 ChatGPT 登录",
                verificationUrl = authUrl
            )
        )

        val server = ServerSocket()
        try {
            server.reuseAddress = true
            server.bind(java.net.InetSocketAddress(InetAddress.getByName("127.0.0.1"), 1455))
            server.soTimeout = 1000
            openBrowser(authUrl)

            val callbackPath = withTimeout(LOGIN_TIMEOUT_MS) {
                var result: String? = null
                val deadline = System.currentTimeMillis() + LOGIN_TIMEOUT_MS
                while (result == null && System.currentTimeMillis() < deadline) {
                    val socket = try {
                        server.accept()
                    } catch (_: SocketTimeoutException) {
                        null
                    }
                    if (socket == null) continue
                    socket.use { s ->
                        s.soTimeout = 3000
                        val requestLine = s.getInputStream().bufferedReader(Charsets.UTF_8).readLine().orEmpty()
                        val path = requestLine.split(" ").getOrNull(1).orEmpty()
                        if (path.startsWith("/auth/callback")) {
                            val uri = Uri.parse("http://127.0.0.1:1455$path")
                            val html = if (uri.getQueryParameter("code") != null) {
                                "<html><body style='font-family:sans-serif;padding:32px'><h2>登录成功</h2><p>请返回 AiVerse 继续使用。</p></body></html>"
                            } else {
                                "<html><body style='font-family:sans-serif;padding:32px'><h2>登录未完成</h2><p>${Uri.decode(uri.getQueryParameter("error_description") ?: "未收到授权码")}</p></body></html>"
                            }
                            val bytes = html.toByteArray(Charsets.UTF_8)
                            val out = s.getOutputStream()
                            out.write(("HTTP/1.1 200 OK\r\nContent-Type: text/html; charset=utf-8\r\nContent-Length: ${bytes.size}\r\nConnection: close\r\n\r\n").toByteArray(Charsets.US_ASCII))
                            out.write(bytes)
                            out.flush()
                            result = path
                        } else {
                            s.getOutputStream().write("HTTP/1.1 404 Not Found\r\nConnection: close\r\n\r\n".toByteArray())
                        }
                    }
                }
                result ?: throw IllegalStateException("登录超时，请重试")
            }

            val uri = Uri.parse("http://127.0.0.1:1455$callbackPath")
            val err = uri.getQueryParameter("error")
            if (!err.isNullOrBlank()) {
                val desc = uri.getQueryParameter("error_description") ?: err
                throw IllegalStateException("ChatGPT 授权失败：$desc")
            }
            if (uri.getQueryParameter("state") != state) {
                throw IllegalStateException("登录校验失败（state 不匹配），请重试")
            }
            val code = uri.getQueryParameter("code") ?: throw IllegalStateException("未收到授权码")
            exchangeChatGPTCode(code, verifier)
        } finally {
            runCatching { server.close() }
        }
    }

    private fun exchangeChatGPTCode(code: String, verifier: String): SubscriptionCredentials {
        val form = FormBody.Builder()
            .add("grant_type", "authorization_code")
            .add("code", code)
            .add("redirect_uri", CHATGPT_REDIRECT_URI)
            .add("client_id", CHATGPT_CLIENT_ID)
            .add("code_verifier", verifier)
            .build()
        val request = Request.Builder().url(CHATGPT_TOKEN_URL).post(form).build()
        val body = executeJson(request, "ChatGPT 换取 token 失败")
        return parseTokenResponse(ProviderType.CHATGPT_SUBSCRIPTION, body)
    }

    // ── Grok：设备码 ──

    private suspend fun loginGrok(onState: (SubscriptionLoginState) -> Unit): SubscriptionCredentials = withContext(Dispatchers.IO) {
        val form = FormBody.Builder()
            .add("client_id", GROK_CLIENT_ID)
            .add("scope", GROK_SCOPE)
            .build()
        val deviceJson = executeJson(
            Request.Builder().url(GROK_DEVICE_CODE_URL).post(form).build(),
            "Grok 设备码申请失败"
        )
        val deviceCode = deviceJson.str("device_code") ?: throw IllegalStateException("Grok 设备码响应缺少 device_code")
        val userCode = deviceJson.str("user_code").orEmpty()
        val verificationUri = deviceJson.str("verification_uri_complete")
            ?: deviceJson.str("verification_uri")
            ?: "https://accounts.x.ai/device"
        val expiresIn = deviceJson.str("expires_in")?.toLongOrNull() ?: 600L
        var interval = (deviceJson.str("interval")?.toLongOrNull() ?: 5L).coerceAtLeast(1L)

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

        val deadline = System.currentTimeMillis() + expiresIn * 1000L
        var lastError = "Grok 授权超时，请重试"
        while (System.currentTimeMillis() < deadline) {
            delay(interval * 1000L)
            val pollForm = FormBody.Builder()
                .add("grant_type", "urn:ietf:params:oauth:grant-type:device_code")
                .add("device_code", deviceCode)
                .add("client_id", GROK_CLIENT_ID)
                .build()
            val request = Request.Builder().url(GROK_TOKEN_URL).post(pollForm).build()
            var obtained: SubscriptionCredentials? = null
            client.newCall(request).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                val obj = runCatching { json.parseToJsonElement(body).jsonObject }.getOrNull()
                if (resp.isSuccessful && obj != null && obj.str("access_token") != null) {
                    var creds = parseTokenResponse(ProviderType.GROK_SUBSCRIPTION, obj)
                    if (creds.email.isBlank()) creds = creds.copy(email = fetchGrokEmail(creds.accessToken))
                    obtained = creds
                } else {
                    when (val error = obj.str("error") ?: "invalid_response") {
                        "authorization_pending" -> Unit
                        "slow_down" -> interval += 5L
                        "access_denied" -> throw IllegalStateException("已拒绝 Grok 授权")
                        "expired_token" -> throw IllegalStateException("Grok 设备码已过期，请重试")
                        else -> {
                            lastError = obj.str("error_description") ?: "Grok 授权失败：$error"
                            if (resp.code in 400..499 && error != "authorization_pending") {
                                throw IllegalStateException(lastError)
                            }
                        }
                    }
                }
            }
            obtained?.let { return@withContext it }
        }
        throw IllegalStateException(lastError)
    }

    private fun fetchGrokEmail(accessToken: String): String {
        return runCatching {
            val req = Request.Builder()
                .url(GROK_USERINFO_URL)
                .header("Authorization", "Bearer $accessToken")
                .get()
                .build()
            val obj = executeJson(req, "Grok 用户信息获取失败")
            obj.str("email").orEmpty()
        }.getOrDefault("")
    }

    private suspend fun refreshToken(type: ProviderType, refreshToken: String): SubscriptionCredentials {
        return withContext(Dispatchers.IO) {
            val tokenUrl = if (type == ProviderType.CHATGPT_SUBSCRIPTION) CHATGPT_TOKEN_URL else GROK_TOKEN_URL
            val clientId = if (type == ProviderType.CHATGPT_SUBSCRIPTION) CHATGPT_CLIENT_ID else GROK_CLIENT_ID
            // ChatGPT 刷新使用 JSON 请求体；Grok 使用标准表单。
            val request = if (type == ProviderType.CHATGPT_SUBSCRIPTION) {
                val payload = buildJsonObject {
                    put("grant_type", JsonPrimitive("refresh_token"))
                    put("refresh_token", JsonPrimitive(refreshToken))
                    put("client_id", JsonPrimitive(clientId))
                    put("scope", JsonPrimitive(CHATGPT_SCOPE))
                }.toString()
                Request.Builder()
                    .url(tokenUrl)
                    .post(payload.toRequestBody("application/json; charset=utf-8".toMediaType()))
                    .build()
            } else {
                val form = FormBody.Builder()
                    .add("grant_type", "refresh_token")
                    .add("refresh_token", refreshToken)
                    .add("client_id", clientId)
                    .build()
                Request.Builder().url(tokenUrl).post(form).build()
            }
            val body = executeJson(request, "${type.subscriptionDefaultName} token 刷新失败")
            parseTokenResponse(type, body)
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

    private fun parseTokenResponse(type: ProviderType, obj: JsonObject): SubscriptionCredentials {
        val access = obj.str("access_token") ?: throw IllegalStateException("响应缺少 access_token")
        val refresh = obj.str("refresh_token").orEmpty()
        val expiresIn = obj.str("expires_in")?.toLongOrNull() ?: 3600L
        val idToken = obj.str("id_token").orEmpty()
        val jwt = runCatching { decodeJwtPayload(idToken) }.getOrNull()

        val email = obj.str("email")
            ?: jwt?.str("email")
            ?: ""
        val accountId: String
        val plan: String
        if (type == ProviderType.CHATGPT_SUBSCRIPTION) {
            val authClaims = jwt?.obj("https://api.openai.com/auth")
            accountId = authClaims?.str("chatgpt_account_id") ?: authClaims?.str("account_id") ?: ""
            plan = authClaims?.str("chatgpt_plan_type") ?: ""
        } else {
            accountId = jwt?.str("account_id") ?: jwt?.str("sub") ?: ""
            plan = jwt?.str("plan") ?: ""
        }
        return SubscriptionCredentials(
            accessToken = access,
            refreshToken = refresh,
            expiresAtMillis = System.currentTimeMillis() + expiresIn * 1000L - 60_000L,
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
            val intent = CustomTabsIntent.Builder().build().intent
            intent.data = Uri.parse(url)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }.recoverCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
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

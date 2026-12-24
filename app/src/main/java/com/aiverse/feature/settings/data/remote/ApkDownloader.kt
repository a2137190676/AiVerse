package com.aiverse.feature.settings.data.remote

import android.content.Context
import com.aiverse.R
import com.aiverse.core.net.AppProxy
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response

/** 更新包下载结果。 */
sealed interface ApkDownloadResult {
    /** 下载完成且（若有摘要）校验通过；[file] 已落在 filesDir，可直接交给安装器。 */
    data class Success(val file: File, val sha256: String) : ApkDownloadResult

    /** 下载失败，[message] 为失败原因。 */
    data class Failure(val message: String) : ApkDownloadResult
}

/**
 * 更新包下载：**单分片单流下载**，边写边算 sha256 并与清单里的 `digest` 核对。
 *
 * 优先使用更新 JSON 里的 `mirror_download_url` 镜像地址，失败后回退 `browser_download_url`
 * 官方直链；没有镜像字段时直接下载官方直链。每个地址最多 60 秒。与 [UpdateCheckService] 一样必须挂
 * [AppProxy.okHttpAuthenticator]——OkHttp 默认不响应代理的 407 质询，漏挂会让配了代理的用户
 * 下载必然失败（检测却正常，现象很迷惑）。
 *
 * 文件落 `filesDir/update/`（`file_paths.xml` 已声明 files-path，可直接 FileProvider 授权）。
 * 用持久目录而非 cacheDir：已下载通过自检的包要保留到安装完成，避免被系统低存储清理或
 * 「清理缓存」擦掉，下次检测同版本时直接复用本地包安装，不必重下。
 */
@Singleton
class ApkDownloader @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    private val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .proxyAuthenticator(AppProxy.okHttpAuthenticator)
            .build()
    }

    /**
     * 下载更新包：[mirrorUrl]（JSON 的 `mirror_download_url`）存在时优先尝试镜像，
     * 失败或超时后回退到官方直链 [url]（`browser_download_url`）；没有镜像时直接下载 [url]。
     * 每个地址最多等待 [DOWNLOAD_TIMEOUT_MS] 毫秒。
     *
     * [expectedSize] / [expectedSha256] 任一不符都视为该地址失败，因为镜像返回 HTML 错误页或
     * 半截文件时 HTTP 状态码可能仍是 200。
     */
    suspend fun download(
        url: String,
        fileName: String,
        expectedSize: Long,
        expectedSha256: String?,
        mirrorUrl: String? = null,
        onProgress: (downloaded: Long, total: Long) -> Unit
    ): ApkDownloadResult = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, UPDATE_DIR).apply { mkdirs() }
        // 旧版本落在 cacheDir/update 的包由 [localPackage] 按需迁移；这里不再每次下载都全量清空
        // 缓存目录（冗余 IO）。filesDir 内只清历史版本的包，保留当前文件。
        dir.listFiles()?.forEach { f ->
            if (f.name != fileName && !f.name.startsWith("$fileName.parts")) f.delete()
        }
        val dest = File(dir, fileName)
        val candidates = listOfNotNull(mirrorUrl?.takeIf { it.isNotBlank() }, url).distinct()

        var lastError = ""
        for (candidate in candidates) {
            val result = runCatching {
                withTimeoutOrNull(DOWNLOAD_TIMEOUT_MS) {
                    fetch(candidate, dest, expectedSize, expectedSha256, onProgress)
                }
            }
            result.getOrNull()?.let { return@withContext ApkDownloadResult.Success(dest, it) }
            lastError = result.exceptionOrNull()?.message.orEmpty()
                .ifBlank { context.getString(R.string.apk_download_timeout) }
            // 切换地址前清掉半成品文件（及旧版本遗留的 parts 目录），避免残留
            File(dir, "$fileName.parts").deleteRecursively()
            dest.delete()
        }
        ApkDownloadResult.Failure(lastError)
    }

    /** 更新包文件名规则（下载落盘与本地复用查找共用，避免两处拼接漂移）。 */
    fun packageFileName(tag: String): String = "AiVerse-$tag.apk"

    /**
     * 查找本地已下载好的指定版本更新包：命中且非空返回文件，否则 null。
     * 优先 filesDir 持久目录；旧版本落在 cacheDir 的包兜底复制迁移过来再删除原文件。
     * 迁移先写临时文件、校验大小一致后再原子改名，中途失败不会把唯一完整的旧包截断。
     */
    fun localPackage(tag: String): File? {
        val name = packageFileName(tag)
        val freshDir = File(context.filesDir, UPDATE_DIR)
        val fresh = File(freshDir, name)
        if (fresh.isFile && fresh.length() > 0) return fresh
        val legacy = File(File(context.cacheDir, UPDATE_DIR), name)
        if (legacy.isFile && legacy.length() > 0 && migrateLegacy(legacy, freshDir, fresh)) {
            return fresh
        }
        return null
    }

    /**
     * 把 cacheDir 旧包迁到持久目录：先写 `fresh.name.tmp`，字节数与源一致后再 `renameTo` 成
     * 正式文件，成功才删源包。任一步失败都清掉临时文件、保留源包，避免半截文件被误当可用包。
     */
    private fun migrateLegacy(legacy: File, freshDir: File, fresh: File): Boolean {
        val tmp = File(freshDir, "${fresh.name}.tmp")
        freshDir.mkdirs()
        return runCatching {
            tmp.delete()
            legacy.copyTo(tmp, overwrite = true)
            if (tmp.length() != legacy.length()) throw IOException("migrate size mismatch")
            if (fresh.exists()) fresh.delete()
            if (!tmp.renameTo(fresh)) throw IOException("rename failed")
            legacy.delete()
            true
        }.getOrElse {
            tmp.delete()
            false
        }
    }

    /** 计算文件 SHA-256 纯 hex；复用本地包时与 Release 摘要核对。调用方须在 IO 线程。 */
    fun sha256Of(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        file.inputStream().use { input ->
            while (true) {
                val n = input.read(buffer)
                if (n < 0) break
                digest.update(buffer, 0, n)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    /** 单地址整包下载：返回实际文件的 sha256，任一步不符抛异常。 */
    private suspend fun fetch(
        url: String,
        dest: File,
        expectedSize: Long,
        expectedSha256: String?,
        onProgress: (downloaded: Long, total: Long) -> Unit
    ): String = suspendCancellableCoroutine { cont ->
        val call = client.newCall(Request.Builder().url(url).build())
        cont.invokeOnCancellation { call.cancel() }
        call.enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                if (cont.isCancelled) return
                cont.resumeWithException(e)
            }

            override fun onResponse(call: Call, response: Response) {
                try {
                    if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
                    val body = response.body ?: throw IOException(context.getString(R.string.apk_empty_body))
                    // 服务器可能不给 Content-Length，退回 API 报的大小用于进度显示
                    val total = body.contentLength().takeIf { it > 0 } ?: expectedSize
                    val digest = MessageDigest.getInstance("SHA-256")
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    var read = 0L
                    var lastNotify = 0L
                    body.byteStream().use { input ->
                        dest.outputStream().use { output ->
                            while (true) {
                                val n = input.read(buffer)
                                if (n < 0) break
                                output.write(buffer, 0, n)
                                digest.update(buffer, 0, n)
                                read += n
                                val now = System.currentTimeMillis()
                                if (now - lastNotify >= PROGRESS_INTERVAL_MS) {
                                    lastNotify = now
                                    onProgress(read, total)
                                }
                            }
                        }
                    }
                    onProgress(read, total)
                    if (expectedSize > 0 && read != expectedSize) {
                        throw IOException(context.getString(R.string.apk_size_mismatch, read, expectedSize))
                    }
                    val sha = digest.digest().joinToString("") { "%02x".format(it) }
                    if (!expectedSha256.isNullOrBlank() && !sha.equals(expectedSha256, ignoreCase = true)) {
                        throw IOException(context.getString(R.string.apk_checksum_failed))
                    }
                    cont.resume(sha)
                } catch (e: Exception) {
                    dest.delete()
                    if (cont.isCancelled) return
                    cont.resumeWithException(e)
                }
            }
        })
    }

    private companion object {
        const val UPDATE_DIR = "update"
        const val CONNECT_TIMEOUT_SECONDS = 15L
        const val READ_TIMEOUT_SECONDS = 30L
        const val PROGRESS_INTERVAL_MS = 100L
        /** 单个地址的整包超时时间：60 秒内下不完就切换下一个地址（或失败）。 */
        const val DOWNLOAD_TIMEOUT_MS = 60_000L
    }
}

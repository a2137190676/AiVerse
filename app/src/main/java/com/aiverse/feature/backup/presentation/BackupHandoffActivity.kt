package com.aiverse.feature.backup.presentation

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.aiverse.R
import com.aiverse.core.theme.AIEditorTheme
import com.aiverse.core.theme.Spacing
import com.aiverse.core.util.FileLogger
import com.aiverse.feature.backup.domain.BackupManager
import com.aiverse.feature.backup.domain.HandoffProtocol
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** 交接导入页界面状态：加载中 / 成功 / 失败。 */
private sealed interface HandoffUiState {
    data object Loading : HandoffUiState
    data object Success : HandoffUiState
    data class Failure(val message: String) : HandoffUiState
}

/**
 * beta 接收正式版回传的备份数据：通道 1 用 FileProvider URI 直读，通道 2 从 127.0.0.1 HTTP 服务下载。
 * 文件头携带随机密钥（[HandoffProtocol]），剥掉后进入常规导入；导入完成回传确认给正式版，由其清理临时文件。
 *
 * 本页必须自带界面：导入中转圈、成功/失败都有可见反馈，完成后自动回 beta 主页；失败给出原因并允许退出，
 * 不能像早期版本那样停在空白 Activity。
 */
@AndroidEntryPoint
class BackupHandoffActivity : ComponentActivity() {

    @Inject
    lateinit var backupManager: BackupManager

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val _state = MutableStateFlow<HandoffUiState>(HandoffUiState.Loading)
    private val state: StateFlow<HandoffUiState> = _state.asStateFlow()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            AIEditorTheme {
                HandoffScreen(
                    state = state.collectAsStateWithLifecycle().value,
                    onExit = ::finish
                )
            }
        }
        val intent = intent ?: run { finish(); return }
        val requestId = intent.getStringExtra(HandoffProtocol.EXTRA_REQUEST_ID) ?: ""
        scope.launch {
            runCatching { importHandoff(intent, requestId) }
                .onFailure { throwable ->
                    FileLogger.e(TAG, "导入交接备份失败", throwable)
                    _state.value = HandoffUiState.Failure(throwable.message ?: getString(R.string.backup_unknown_exception))
                }
        }
    }

    /** 按 intent 里的通道取到剥离密钥头后的备份文件，导入后回传确认。 */
    private suspend fun importHandoff(intent: Intent, requestId: String) {
        val source = withContext(Dispatchers.IO) {
            intent.getStringExtra(HandoffProtocol.EXTRA_HANDOFF_URI)?.let { uri ->
                contentResolver.openInputStream(Uri.parse(uri)) ?: return@withContext null
            } ?: downloadFromHttp(
                intent.getIntExtra(HandoffProtocol.EXTRA_HANDOFF_PORT, -1),
                intent.getStringExtra(HandoffProtocol.EXTRA_HANDOFF_FILE)
            )?.inputStream()
        } ?: run {
            FileLogger.w(TAG, "取不到交接备份流")
            confirm(requestId)
            _state.value = HandoffUiState.Failure(getString(R.string.backup_read_failed))
            return
        }

        val payload = File(cacheDir, "handoff-payload.tar.gz")
        var password: CharArray? = null
        var prepared: File? = null
        try {
            source.use { input ->
                password = HandoffProtocol.stripKeyHeader(input, payload.outputStream().buffered())
            }
            prepared = backupManager.prepareImport(payload.inputStream(), password)
            val result = backupManager.import(prepared.inputStream(), null)
            result.onFailure { throw it }
            FileLogger.i(TAG, "导入交接备份成功")
            confirm(requestId)
            _state.value = HandoffUiState.Success
            delay(SUCCESS_RETURN_DELAY_MS)
            returnHome()
        } finally {
            prepared?.delete()
            payload.delete()
            password?.fill('\u0000')
        }
    }

    /** 通道 2：从正式版的 loopback HTTP 服务下载备份文件。 */
    private fun downloadFromHttp(port: Int, fileName: String?): File? {
        if (port <= 0 || fileName == null) return null
        val file = File(cacheDir, fileName)
        return try {
            val url = java.net.URL("http://127.0.0.1:$port/$fileName")
            val conn = url.openConnection() as java.net.HttpURLConnection
            conn.connectTimeout = 10_000
            conn.readTimeout = 30_000
            val input: java.io.InputStream = conn.inputStream
            input.use { stream ->
                val output = file.outputStream()
                output.use { out -> stream.copyTo(out) }
            }
            file
        } catch (e: Exception) {
            FileLogger.w(TAG, "HTTP 下载交接备份失败", e)
            null
        }
    }

    /** 回传确认给正式版（定向 com.aiverse），由其清理临时文件与 HTTP 服务。 */
    private fun confirm(requestId: String) {
        runCatching {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("aiverse://auth/confirmed"))
                .setPackage("com.aiverse")
                .putExtra(HandoffProtocol.EXTRA_REQUEST_ID, requestId)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }.onFailure { FileLogger.w(TAG, "回传确认失败", it) }
    }

    /** 导入结束回到 beta 主页，清掉交接页留在返回栈里。 */
    private fun returnHome() {
        runCatching {
            startActivity(Intent(this, com.aiverse.MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP))
        }
        finish()
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private companion object {
        const val TAG = "BackupHandoff"
        const val SUCCESS_RETURN_DELAY_MS = 900L
    }
}

/** 交接导入页：加载 / 成功 / 失败三态，全部居中展示。 */
@Composable
private fun HandoffScreen(
    state: HandoffUiState,
    onExit: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(Spacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        when (state) {
            is HandoffUiState.Loading -> {
                CircularProgressIndicator()
                Spacer(Modifier.height(Spacing.md))
                Text(
                    text = stringResource(R.string.backup_processing_data),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            is HandoffUiState.Success -> {
                Text(
                    text = stringResource(R.string.backup_import_done),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            is HandoffUiState.Failure -> {
                Text(
                    text = stringResource(R.string.backup_import_failed),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(Spacing.sm))
                Text(
                    text = state.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(Spacing.lg))
                Button(onClick = onExit) {
                    Text(stringResource(R.string.common_close))
                }
            }
        }
    }
}

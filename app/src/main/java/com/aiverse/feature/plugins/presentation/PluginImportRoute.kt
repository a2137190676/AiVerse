package com.aiverse.feature.plugins.presentation

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aiverse.R
import com.aiverse.core.theme.Spacing

/**
 * 协议直链插件导入页（`aiverse://plugin?url=`）：作为应用内真实路由挂在主 NavHost 下，
 * 不再是独立临时 Activity。下载校验完成后右上角提供「安装」，成功后由外层跳转
 * 到设置 → 插件已安装列表，返回栈保持 设置 → 对话页。
 */
@Composable
internal fun PluginImportRoute(
    url: String,
    onBack: () -> Unit,
    onInstalled: () -> Unit,
    viewModel: PluginsViewModel = hiltViewModel()
) {
    val state by viewModel.importState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(url) {
        // 已在同一路由收到新链接时清掉上一次预览，再开始新的下载校验。
        viewModel.dismissImport()
        viewModel.importFromUrl(url)
    }
    LaunchedEffect(viewModel) {
        viewModel.pluginInstalledEvents.collect {
            Toast.makeText(context, context.getString(R.string.plugin_import_success), Toast.LENGTH_LONG).show()
            onInstalled()
        }
    }
    DisposableEffect(viewModel) {
        onDispose { viewModel.dismissImport() }
    }

    Column(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
        PluginBackBar(
            onBack = onBack,
            title = stringResource(R.string.plugin_import_title),
            trailing = {
                val preview = state as? PluginImportState.Preview
                if (preview != null) {
                    Button(
                        onClick = viewModel::confirmInstall,
                        enabled = !preview.installing
                    ) {
                        if (preview.installing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(text = stringResource(R.string.plugin_import_confirm))
                        }
                    }
                }
            }
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(Spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(R.string.plugin_import_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(Spacing.md))
            when (val current = state) {
                PluginImportState.Idle, PluginImportState.Reading -> {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(Spacing.md))
                    Text(
                        text = stringResource(R.string.plugin_import_downloading),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                is PluginImportState.Preview -> {
                    val manifest = current.preview.manifest
                    Text(
                        text = "${manifest.id} ${manifest.version}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    current.error?.let { error ->
                        Spacer(modifier = Modifier.height(Spacing.sm))
                        Text(
                            text = pluginErrorMessage(error),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                is PluginImportState.Failed -> {
                    val message = current.messageRes?.let { stringResource(it) }
                        ?: current.errors.firstOrNull()?.let { pluginErrorMessage(it) }
                        ?: stringResource(R.string.plugin_import_failed)
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

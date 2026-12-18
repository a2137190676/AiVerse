package com.aiverse.feature.git.domain

import com.aiverse.feature.git.domain.model.GitHubCheckRun
import com.aiverse.feature.git.domain.model.GitHubCheckSummary
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName

/**
 * GitHub CI 接口（check-runs 与旧版 combined status）的响应解析。
 *
 * 每个字段都显式标注 JSON 字段名：Gson 按字段名反射取值，压缩构建里未标注的字段名会被混淆，
 * 解析出的名称、状态全是默认值（检查名空白、状态恒停在 queued），界面上就显示成未命名且一直进行中。
 */

private const val MAX_CHECK_SUMMARY_CHARS = 300

private data class CheckRunsResponse(
    @SerializedName("check_runs") val checkRuns: List<CheckRunDto> = emptyList()
)

private data class CheckRunDto(
    @SerializedName("name") val name: String = "",
    @SerializedName("status") val status: String = "",
    @SerializedName("conclusion") val conclusion: String? = null,
    @SerializedName("html_url") val htmlUrl: String = "",
    @SerializedName("output") val output: CheckOutputDto? = null
)

private data class CheckOutputDto(
    @SerializedName("title") val title: String? = null,
    @SerializedName("summary") val summary: String? = null
)

private data class CombinedStatusResponse(
    @SerializedName("state") val state: String = "",
    @SerializedName("statuses") val statuses: List<StatusDto> = emptyList()
)

private data class StatusDto(
    @SerializedName("context") val context: String = "",
    @SerializedName("state") val state: String = "",
    @SerializedName("description") val description: String? = null,
    @SerializedName("target_url") val targetUrl: String = ""
)

/** 解析 check-runs 响应；没有返回任何检查时返回 null，由调用方回退旧版状态接口。 */
internal fun parseCheckRunsResponse(gson: Gson, body: String): GitHubCheckSummary? {
    val response = gson.fromJson(body, CheckRunsResponse::class.java) ?: CheckRunsResponse()
    val runs = response.checkRuns.map { dto ->
        GitHubCheckRun(
            name = dto.name.ifBlank { dto.output?.title ?: "" },
            status = dto.status,
            conclusion = dto.conclusion,
            htmlUrl = dto.htmlUrl,
            summary = listOfNotNull(dto.output?.title, dto.output?.summary)
                .filter { it.isNotBlank() }
                .joinToString("\n")
                .take(MAX_CHECK_SUMMARY_CHARS)
                .takeIf { it.isNotBlank() }
        )
    }
    return if (runs.isEmpty()) null else summarizeChecks(runs)
}

/** 解析旧版 combined status 响应；没有状态时返回 null（外层按无 CI 数据处理）。 */
internal fun parseCombinedStatusResponse(gson: Gson, body: String): GitHubCheckSummary? {
    val response = gson.fromJson(body, CombinedStatusResponse::class.java) ?: CombinedStatusResponse()
    val converted = response.statuses.map { status ->
        when (status.state) {
            "success" -> GitHubCheckRun(
                name = status.context,
                status = "completed",
                conclusion = "success",
                htmlUrl = status.targetUrl,
                summary = status.description
            )
            "failure", "error" -> GitHubCheckRun(
                name = status.context,
                status = "completed",
                conclusion = "failure",
                htmlUrl = status.targetUrl,
                summary = status.description
            )
            "neutral" -> GitHubCheckRun(
                name = status.context,
                status = "completed",
                conclusion = "success",
                htmlUrl = status.targetUrl,
                summary = status.description
            )
            else -> GitHubCheckRun(
                name = status.context,
                status = "pending",
                conclusion = null,
                htmlUrl = status.targetUrl,
                summary = status.description
            )
        }
    }
    return if (converted.isEmpty()) null else summarizeChecks(converted, response.state.takeIf { it.isNotBlank() })
}

internal fun summarizeChecks(runs: List<GitHubCheckRun>, combinedState: String? = null): GitHubCheckSummary =
    GitHubCheckSummary(
        total = runs.size,
        success = runs.count { it.outcome == "success" },
        failure = runs.count { it.outcome == "failure" },
        pending = runs.count { it.outcome == "pending" },
        runs = runs,
        combinedState = combinedState
    )
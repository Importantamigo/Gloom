package dev.materii.gloom.api.model

import kotlinx.datetime.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WorkflowRunsResponse(
    @SerialName("workflow_runs") val workflowRuns: List<ModelWorkflowRun>,
    @SerialName("total_count") val totalCount: Int
)

@Serializable
data class ModelWorkflowRun(
    val id: Long,
    val name: String?,
    @SerialName("node_id") val nodeId: String,
    @SerialName("run_number") val runNumber: Int,
    @SerialName("head_branch") val headBranch: String?,
    @SerialName("head_sha") val headSha: String?,
    @SerialName("head_commit") val headCommit: HeadCommit?,
    @SerialName("display_title") val displayTitle: String?,
    val event: String,
    val status: String?,
    val conclusion: String?,
    @SerialName("created_at") val createdAt: Instant,
    @SerialName("updated_at") val updatedAt: Instant,
    @SerialName("run_started_at") val runStartedAt: Instant?,
    @SerialName("html_url") val htmlUrl: String,
    val actor: Actor?,
    @SerialName("run_attempt") val runAttempt: Int,
    @SerialName("run_duration_ms") val runDurationMs: Long? = null,
) {

    @Serializable
    data class HeadCommit(
        val id: String?,
        @SerialName("tree_id") val treeId: String?,
        val message: String?,
        val timestamp: Instant?
    )

    @Serializable
    data class Actor(
        val login: String,
        @SerialName("avatar_url") val avatarUrl: String
    )
}

@Serializable
data class ModelWorkflowRunDetails(
    val id: Long,
    @SerialName("node_id") val nodeId: String,
    val name: String?,
    @SerialName("run_number") val runNumber: Int,
    @SerialName("head_branch") val headBranch: String?,
    @SerialName("head_sha") val headSha: String?,
    @SerialName("head_commit") val headCommit: ModelWorkflowRun.HeadCommit?,
    @SerialName("display_title") val displayTitle: String?,
    val event: String,
    val status: String?,
    val conclusion: String?,
    @SerialName("created_at") val createdAt: Instant,
    @SerialName("updated_at") val updatedAt: Instant,
    @SerialName("run_started_at") val runStartedAt: Instant?,
    @SerialName("html_url") val htmlUrl: String,
    val actor: ModelWorkflowRun.Actor?,
    @SerialName("run_attempt") val runAttempt: Int,
    @SerialName("run_duration_ms") val runDurationMs: Long? = null,
)

@Serializable
data class ModelWorkflowJobs(
    @SerialName("total_count") val totalCount: Int,
    val jobs: List<ModelWorkflowJob>
)

@Serializable
data class ModelWorkflowJob(
    val id: Long,
    val name: String,
    val status: String,
    val conclusion: String?,
    @SerialName("started_at") val startedAt: Instant?,
    @SerialName("completed_at") val completedAt: Instant?,
    val steps: List<ModelWorkflowStep>?
)

@Serializable
data class ModelWorkflowStep(
    val name: String,
    val status: String,
    val conclusion: String?,
    val number: Int,
    @SerialName("started_at") val startedAt: Instant?,
    @SerialName("completed_at") val completedAt: Instant?
)

@Serializable
data class ModelWorkflowArtifacts(
    @SerialName("total_count") val totalCount: Int,
    val artifacts: List<ModelWorkflowArtifact>
)

@Serializable
data class ModelWorkflowArtifact(
    val id: Long,
    val name: String,
    @SerialName("size_in_bytes") val sizeInBytes: Long,
    val expired: Boolean,
    @SerialName("archive_download_url") val archiveDownloadUrl: String
)
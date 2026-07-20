package dev.materii.gloom.ui.screen.repo.tab

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.koin.koinScreenModel
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import dev.icerock.moko.resources.compose.stringResource
import dev.materii.gloom.Res
import dev.materii.gloom.api.model.ModelWorkflowArtifact
import dev.materii.gloom.api.model.ModelWorkflowJob
import dev.materii.gloom.api.model.ModelWorkflowRunDetails
import dev.materii.gloom.domain.manager.DownloadManager
import dev.materii.gloom.ui.component.Avatar
import dev.materii.gloom.ui.component.Label
import dev.materii.gloom.ui.component.ThinDivider
import dev.materii.gloom.ui.screen.repo.viewmodel.WorkflowRunViewModel
import dev.materii.gloom.util.TimeUtils
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf

class WorkflowRunScreen(
    private val owner: String,
    private val name: String,
    private val runId: String
) : Screen {

    override val key = "WorkflowRunScreen-$runId"

    @Composable
    @OptIn(ExperimentalMaterial3Api::class)
    override fun Content() {
        val viewModel: WorkflowRunViewModel = koinScreenModel { parametersOf(owner, name, runId) }
        val uiState by viewModel.uiState.collectAsState()
        val nav = LocalNavigator.currentOrThrow

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(Res.strings.title_workflow_run)) },
                    navigationIcon = {
                        IconButton(onClick = { nav.pop() }) {
                            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = null)
                        }
                    }
                )
            }
        ) { padding ->
            PullToRefreshBox(
                isRefreshing = uiState is WorkflowRunViewModel.UiState.Loading,
                onRefresh = viewModel::load,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .clipToBounds()
            ) {
                when (val state = uiState) {
                    is WorkflowRunViewModel.UiState.Loaded -> WorkflowRunContent(
                        run = state.run,
                        jobs = state.jobs,
                        artifacts = state.artifacts
                    )

                    is WorkflowRunViewModel.UiState.Loading -> {}
                    is WorkflowRunViewModel.UiState.Error -> {}
                }
            }
        }
    }
}

@Composable
private fun WorkflowRunContent(
    run: ModelWorkflowRunDetails,
    jobs: List<ModelWorkflowJob>,
    artifacts: List<ModelWorkflowArtifact>
) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = run.displayTitle ?: run.name ?: "",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val (text, color) = when {
                        run.status == "in_progress" -> "In progress" to MaterialTheme.colorScheme.primary
                        run.status == "queued" -> "Queued" to LocalContentColor.current.copy(alpha = 0.5f)
                        run.conclusion == "success" -> "Success" to Color(0xFF2DA44E)
                        run.conclusion == "failure" -> "Failed" to MaterialTheme.colorScheme.error
                        run.conclusion == "cancelled" -> "Cancelled" to LocalContentColor.current.copy(alpha = 0.5f)
                        run.conclusion == "skipped" -> "Skipped" to LocalContentColor.current.copy(alpha = 0.5f)
                        run.conclusion == "timed_out" -> "Timed out" to MaterialTheme.colorScheme.error
                        else -> "Unknown" to LocalContentColor.current.copy(alpha = 0.5f)
                    }
                    Label(text = text, textColor = color, borderColor = color)
                    Text(
                        text = run.name ?: "",
                        style = MaterialTheme.typography.labelMedium,
                        color = LocalContentColor.current.copy(alpha = 0.5f)
                    )
                    Text(
                        text = "#${run.runNumber}",
                        style = MaterialTheme.typography.labelMedium,
                        color = LocalContentColor.current.copy(alpha = 0.5f)
                    )
                }
                run.headBranch?.let { branch ->
                    MetaRow(icon = Icons.Outlined.AccountTree, text = branch)
                }
                run.headCommit?.let { commit ->
                    MetaRow(
                        icon = Icons.Outlined.Commit,
                        text = commit.message?.lines()?.firstOrNull() ?: ""
                    )
                }
                run.actor?.let { actor ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Avatar(url = actor.avatarUrl, modifier = Modifier.size(16.dp))
                        Text(text = actor.login, style = MaterialTheme.typography.labelMedium)
                    }
                }
                MetaRow(icon = Icons.Outlined.Schedule, text = TimeUtils.getTimeSince(run.createdAt))
                run.runDurationMs?.let { duration ->
                    MetaRow(icon = Icons.Outlined.Timer, text = formatDuration((duration / 1000).toInt()))
                }
            }
            ThinDivider()
        }

        if (jobs.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(Res.strings.title_jobs),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
            items(jobs, key = { it.id }) { job ->
                JobItem(job)
                ThinDivider()
            }
        }

        if (artifacts.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(Res.strings.title_artifacts),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
            items(artifacts, key = { it.id }) { artifact ->
                ArtifactItem(artifact)
                ThinDivider()
            }
        }
    }
}

@Composable
private fun JobItem(job: ModelWorkflowJob) {
    var expanded by remember { mutableStateOf(false) }
    val steps = job.steps ?: emptyList()

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusIcon(status = job.status, conclusion = job.conclusion, modifier = Modifier.size(16.dp))
            Text(
                text = job.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val startedAt = job.startedAt
            val completedAt = job.completedAt
            if (startedAt != null && completedAt != null) {
                val durationMs = completedAt.toEpochMilliseconds() - startedAt.toEpochMilliseconds()
                Text(
                    text = formatDuration((durationMs / 1000).toInt()),
                    style = MaterialTheme.typography.labelMedium,
                    color = LocalContentColor.current.copy(alpha = 0.5f)
                )
            }
            Icon(
                if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
        }

        if (expanded) {
            steps.forEach { step ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 44.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusIcon(status = step.status, conclusion = step.conclusion, modifier = Modifier.size(12.dp))
                    Text(
                        text = step.name,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val stepStartedAt = step.startedAt
                    val stepCompletedAt = step.completedAt
                    if (stepStartedAt != null && stepCompletedAt != null) {
                        val durationMs = stepCompletedAt.toEpochMilliseconds() - stepStartedAt.toEpochMilliseconds()
                        Text(
                            text = formatDuration((durationMs / 1000).toInt()),
                            style = MaterialTheme.typography.labelSmall,
                            color = LocalContentColor.current.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ArtifactItem(artifact: ModelWorkflowArtifact) {
    val downloadManager: DownloadManager = koinInject()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Outlined.FolderZip,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = if (artifact.expired) LocalContentColor.current.copy(alpha = 0.3f)
            else LocalContentColor.current
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = artifact.name,
                style = MaterialTheme.typography.bodyMedium,
                color = if (artifact.expired) LocalContentColor.current.copy(alpha = 0.5f)
                else LocalContentColor.current
            )
            Text(
                text = formatSize(artifact.sizeInBytes),
                style = MaterialTheme.typography.labelSmall,
                color = LocalContentColor.current.copy(alpha = 0.5f)
            )
        }
        if (artifact.expired) {
            Label(
                text = stringResource(Res.strings.label_expired),
                textColor = MaterialTheme.colorScheme.error,
                borderColor = MaterialTheme.colorScheme.error
            )
        } else {
            IconButton(onClick = {
                downloadManager.download(artifact.archiveDownloadUrl, "${artifact.name}.zip") {}
            }) {
                Icon(Icons.Outlined.Download, contentDescription = null)
            }
        }
    }
}

@Composable
private fun StatusIcon(
    status: String?,
    conclusion: String?,
    modifier: Modifier = Modifier
) {
    val (icon, tint) = when {
        status == "in_progress" -> Icons.Outlined.Schedule to MaterialTheme.colorScheme.primary
        status == "queued" -> Icons.Outlined.RadioButtonUnchecked to LocalContentColor.current.copy(alpha = 0.5f)
        conclusion == "success" -> Icons.Outlined.CheckCircle to Color(0xFF2DA44E)
        conclusion == "failure" -> Icons.Outlined.Cancel to MaterialTheme.colorScheme.error
        conclusion == "skipped" -> Icons.Outlined.RemoveCircleOutline to LocalContentColor.current.copy(alpha = 0.5f)
        conclusion == "cancelled" -> Icons.Outlined.Cancel to LocalContentColor.current.copy(alpha = 0.5f)
        else -> Icons.Outlined.RadioButtonUnchecked to LocalContentColor.current.copy(alpha = 0.5f)
    }
    Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = modifier)
}

@Composable
private fun MetaRow(icon: ImageVector, text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = LocalContentColor.current.copy(alpha = 0.5f)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = LocalContentColor.current.copy(alpha = 0.5f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun formatDuration(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return if (m > 0) "${m}m ${s}s" else "${s}s"
}

private fun formatSize(bytes: Long): String {
    return when {
        bytes >= 1_048_576 -> "${"%.1f".format(bytes / 1_048_576.0)} MB"
        bytes >= 1_024 -> "${"%.1f".format(bytes / 1_024.0)} KB"
        else -> "$bytes B"
    }
}
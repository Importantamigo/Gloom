package dev.materii.gloom.ui.screen.repo.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.materii.gloom.api.model.ModelWorkflowRun
import dev.materii.gloom.ui.component.Label
import dev.materii.gloom.util.TimeUtils

@Composable
fun WorkflowRunItem(
    run: ModelWorkflowRun,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            WorkflowStatusIcon(
                status = run.status,
                conclusion = run.conclusion,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = run.displayTitle ?: run.name ?: "",
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = TimeUtils.getTimeSince(run.createdAt),
                style = MaterialTheme.typography.labelLarge,
                color = LocalContentColor.current.copy(alpha = 0.5f),
                maxLines = 1
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = run.name ?: "",
                style = MaterialTheme.typography.labelMedium,
                color = LocalContentColor.current.copy(alpha = 0.5f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            run.headBranch?.let { branch ->
                Label(
                    text = branch,
                    textColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    borderColor = Color.Transparent,
                    fillColor = MaterialTheme.colorScheme.secondaryContainer
                )
            }
            Text(
                text = "#${run.runNumber}",
                style = MaterialTheme.typography.labelMedium,
                color = LocalContentColor.current.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
private fun WorkflowStatusIcon(
    status: String?,
    conclusion: String?,
    modifier: Modifier = Modifier
) {
    val (icon, tint) = when {
        status == "in_progress" -> Icons.Outlined.Schedule to MaterialTheme.colorScheme.primary
        status == "queued" -> Icons.Outlined.RadioButtonUnchecked to LocalContentColor.current.copy(alpha = 0.5f)
        conclusion == "success" -> Icons.Outlined.CheckCircle to Color(0xFF2DA44E)
        conclusion == "failure" -> Icons.Outlined.Cancel to MaterialTheme.colorScheme.error
        else -> Icons.Outlined.RadioButtonUnchecked to LocalContentColor.current.copy(alpha = 0.5f)
    }

    Icon(
        imageVector = icon,
        contentDescription = conclusion ?: status,
        tint = tint,
        modifier = modifier
    )
}
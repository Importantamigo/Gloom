package dev.materii.gloom.ui.screen.repo.tab

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import cafe.adriel.voyager.koin.koinScreenModel
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabOptions
import com.benasher44.uuid.uuid4
import dev.icerock.moko.resources.compose.stringResource
import dev.materii.gloom.Res
import dev.materii.gloom.ui.component.ThinDivider
import dev.materii.gloom.ui.screen.repo.component.WorkflowRunItem
import dev.materii.gloom.ui.screen.repo.viewmodel.RepoActionsViewModel
import dev.materii.gloom.ui.util.NavigationUtil.navigate
import org.koin.core.parameter.parametersOf

class ActionsTab(
    private val owner: String,
    private val name: String
) : Tab {

    override val key = "$owner/$name-${uuid4()}"
    override val options: TabOptions
        @Composable get() = TabOptions(1u, stringResource(Res.strings.repo_tab_actions))

    @Composable
    @OptIn(ExperimentalMaterial3Api::class)
    override fun Content() {
        val viewModel: RepoActionsViewModel = koinScreenModel { parametersOf(owner, name) }
        val uiState by viewModel.uiState.collectAsState()
        val nav = LocalNavigator.currentOrThrow  // Hoisted to composable scope

        PullToRefreshBox(
            isRefreshing = uiState is RepoActionsViewModel.UiState.Loading,
            onRefresh = viewModel::load,
            modifier = Modifier.fillMaxSize().clipToBounds()
        ) {
            when (val state = uiState) {
                is RepoActionsViewModel.UiState.Loaded -> {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(state.workflows, key = { it.id }) { workflow ->
                            val latestRunId = workflow.runs.nodes?.firstOrNull()?.workflowRunOverview?.id
                            WorkflowRunItem(
                                workflow = workflow,
                                onClick = { latestRunId?.let { nav.navigate(WorkflowRunScreen(it)) } }
                            )
                            ThinDivider()
                        }
                    }
                }

                is RepoActionsViewModel.UiState.Loading -> {}
                is RepoActionsViewModel.UiState.Error -> {}
            }
        }
    }
}
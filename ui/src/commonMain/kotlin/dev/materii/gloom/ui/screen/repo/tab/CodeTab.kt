package dev.materii.gloom.ui.screen.repo.tab

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.Commit
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.koin.koinScreenModel
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.navigator.currentOrThrow
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabOptions
import com.benasher44.uuid.uuid4
import dev.icerock.moko.resources.compose.stringResource
import dev.materii.gloom.Res
import dev.materii.gloom.ui.component.Label
import dev.materii.gloom.ui.screen.explorer.DirectoryListingScreen
import dev.materii.gloom.ui.screen.repo.CommitsScreen
import dev.materii.gloom.ui.screen.repo.viewmodel.RepoCodeViewModel
import dev.materii.gloom.ui.transition.SlideTransition
import dev.materii.gloom.ui.util.NavigationUtil.navigate
import org.koin.core.parameter.parametersOf

class CodeTab(
    private val owner: String,
    private val name: String
) : Tab {

    override val key = "$owner/$name-${uuid4()}"
    override val options: TabOptions
        @Composable get() = TabOptions(1u, stringResource(Res.strings.repo_tab_code))

    @Composable
    @OptIn(ExperimentalMaterial3Api::class)
    override fun Content() {
        val viewModel: RepoCodeViewModel = koinScreenModel { parametersOf(owner, name) }
        val uiState by viewModel.uiState.collectAsState()
        var showBranchSheet by remember { mutableStateOf(false) }

        PullToRefreshBox(
            isRefreshing = uiState is RepoCodeViewModel.UiState.Loading,
            onRefresh = viewModel::load,
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds()
        ) {
            when (val state = uiState) {
                is RepoCodeViewModel.UiState.Loaded -> {
                    val nav = LocalNavigator.currentOrThrow
                    val headline = state.latestCommit?.messageHeadline ?: ""
                    val commitType = headline
                        .takeIf { ":" in it }
                        ?.substringBefore(":")
                        ?.takeIf { it.isNotBlank() && it.length < 20 && !it.contains(" ") }
                    val commitMessage = if (commitType != null) headline.substringAfter(":").trim() else headline

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ElevatedCard(
                                onClick = { nav.navigate(CommitsScreen(state.id, state.selectedBranch)) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.elevatedCardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = commitMessage,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {

                                        if (commitType != null) {
                                            val typeColor = commitTypeColor(commitType)
                                            Label(
                                                text = commitType,
                                                textColor = Color.White,
                                                borderColor = typeColor,
                                                fillColor = typeColor
                                            )
                                        }
                                        Icon(
                                            Icons.Outlined.Commit,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = state.latestCommit?.abbreviatedOid ?: "",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 10.sp
                                        )
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.secondaryContainer)
                                            .clickable { showBranchSheet = true }
                                            .padding(vertical = 5.dp, horizontal = 10.dp)
                                    ) {
                                        Text(
                                            text = state.selectedBranch,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                        Icon(
                                            Icons.Outlined.ArrowDropDown,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp),
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                            }
                        }

                        key(state.selectedBranch) {
                            Navigator(
                                screen = DirectoryListingScreen(owner, name, "${state.selectedBranch}:")
                            ) { nav ->
                                SlideTransition(nav)
                            }
                        }
                    }

                    if (showBranchSheet) {
                        ModalBottomSheet(
                            onDismissRequest = { showBranchSheet = false }
                        ) {
                            state.branches.forEach { branch ->
                                ListItem(
                                    headlineContent = { Text(branch) },
                                    leadingContent = {
                                        if (branch == state.defaultBranch) {
                                            Icon(
                                                Icons.Outlined.AccountTree,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    },
                                    trailingContent = {
                                        if (branch == state.selectedBranch) {
                                            RadioButton(selected = true, onClick = null)
                                        }
                                    },
                                    modifier = Modifier.clickable {
                                        viewModel.selectBranch(branch)
                                        showBranchSheet = false
                                    }
                                )
                            }
                            Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
                        }
                    }
                }

                is RepoCodeViewModel.UiState.Loading -> {}
                is RepoCodeViewModel.UiState.Error -> {}
            }
        }
    }

    @Composable
    fun commitTypeColor(type: String): Color = when (type.lowercase().substringBefore("(")) {
        "feat" -> Color(0xFF2DA44E)
        "fix" -> Color(0xFFCF222B)
        "chore" -> Color(0xFFBF8700)
        "docs" -> Color(0xFF0969DA)
        "refactor" -> Color(0xFF8250DF)
        "style" -> Color(0xFFE16F24)
        "test" -> Color(0xFF1A7F37)
        "perf" -> Color(0xFF0550AE)
        "ci" -> Color(0xFF6E7781)
        "build" -> Color(0xFF953800)
        else -> MaterialTheme.colorScheme.primary
    }
}

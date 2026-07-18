package dev.materii.gloom.ui.screen.repo.viewmodel

import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import dev.materii.gloom.api.repository.GraphQLRepository
import dev.materii.gloom.api.util.GraphQLResponse
import dev.materii.gloom.gql.fragment.CommitDetails
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RepoCodeViewModel(
    private val gql: GraphQLRepository,
    private val owner: String,
    private val name: String
) : ScreenModel {

    sealed interface UiState {
        data class Loaded(
            val id: String,
            val defaultBranch: String,
            val selectedBranch: String,
            val branches: List<String>,
            val latestCommit: CommitDetails? = null
        ) : UiState

        object Loading : UiState
        object Error : UiState
    }

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        screenModelScope.launch {
            _uiState.emit(UiState.Loading)

            val defaultsRes = gql.getRepoDefaults(owner, name)
            val branchesRes = gql.getRepoBranches(owner, name)

            if (defaultsRes is GraphQLResponse.Success && defaultsRes.data != null) {
                val defaultBranch = defaultsRes.data!!.defaultBranchRef!!.name
                val branches = if (branchesRes is GraphQLResponse.Success) {
                    branchesRes.data
                } else {
                    listOf(defaultBranch)
                }
                val commitRes = gql.getRepoLatestCommit(owner, name, defaultBranch)
                val latestCommit = if (commitRes is GraphQLResponse.Success) commitRes.data else null

                _uiState.emit(
                    UiState.Loaded(
                        id = defaultsRes.data!!.id,
                        defaultBranch = defaultBranch,
                        selectedBranch = defaultBranch,
                        branches = branches,
                        latestCommit = latestCommit
                    )
                )
            } else {
                _uiState.emit(UiState.Error)
            }
        }
    }

    fun selectBranch(branch: String) {
        val current = _uiState.value as? UiState.Loaded ?: return
        _uiState.value = current.copy(selectedBranch = branch, latestCommit = null)
        screenModelScope.launch {
            val commitRes = gql.getRepoLatestCommit(owner, name, branch)
            val latestCommit = if (commitRes is GraphQLResponse.Success) commitRes.data else null
            val updated = _uiState.value as? UiState.Loaded ?: return@launch
            _uiState.value = updated.copy(latestCommit = latestCommit)
        }
    }
}
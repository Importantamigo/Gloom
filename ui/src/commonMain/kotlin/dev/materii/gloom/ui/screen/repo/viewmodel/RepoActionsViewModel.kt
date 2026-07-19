package dev.materii.gloom.ui.screen.repo.viewmodel

import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import dev.materii.gloom.api.repository.GraphQLRepository
import dev.materii.gloom.api.util.GraphQLResponse
import dev.materii.gloom.gql.RepoWorkflowsQuery
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RepoActionsViewModel(
    private val gql: GraphQLRepository,
    private val owner: String,
    private val name: String
) : ScreenModel {

    sealed interface UiState {
        data class Loaded(
            val workflows: List<RepoWorkflowsQuery.Node>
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
            val res = gql.getRepoWorkflows(owner, name)
            _uiState.emit(
                if (res is GraphQLResponse.Success && res.data != null)
                    UiState.Loaded(
                        res.data!!.repository?.workflows?.nodes?.filterNotNull() ?: emptyList()
                    )
                else
                    UiState.Error
            )
        }
    }
}
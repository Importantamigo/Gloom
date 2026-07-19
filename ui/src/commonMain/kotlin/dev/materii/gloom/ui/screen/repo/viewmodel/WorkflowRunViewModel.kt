package dev.materii.gloom.ui.screen.repo.viewmodel

import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import dev.materii.gloom.api.repository.GraphQLRepository
import dev.materii.gloom.api.util.GraphQLResponse
import dev.materii.gloom.gql.fragment.WorkflowRunDetails
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WorkflowRunViewModel(
    private val gql: GraphQLRepository,
    private val id: String
) : ScreenModel {

    sealed interface UiState {
        data class Loaded(val run: WorkflowRunDetails) : UiState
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
            val res = gql.getWorkflowRunDetails(id)
            _uiState.emit(
                if (res is GraphQLResponse.Success)
                    UiState.Loaded(res.data!!)
                else
                    UiState.Error
            )
        }
    }
}
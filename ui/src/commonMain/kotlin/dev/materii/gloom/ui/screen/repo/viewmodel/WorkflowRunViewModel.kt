package dev.materii.gloom.ui.screen.repo.viewmodel

import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import dev.materii.gloom.api.model.ModelWorkflowArtifact
import dev.materii.gloom.api.model.ModelWorkflowJob
import dev.materii.gloom.api.model.ModelWorkflowRunDetails
import dev.materii.gloom.api.repository.GithubRepository
import dev.materii.gloom.api.util.ApiResponse
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WorkflowRunViewModel(
    private val repo: GithubRepository,
    private val owner: String,
    private val name: String,
    private val runId: String
) : ScreenModel {

    sealed interface UiState {
        data class Loaded(
            val run: ModelWorkflowRunDetails,
            val jobs: List<ModelWorkflowJob>,
            val artifacts: List<ModelWorkflowArtifact>
        ) : UiState

        data object Loading : UiState
        data object Error : UiState
    }

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        screenModelScope.launch {
            _uiState.emit(UiState.Loading)
            val runRes = async { repo.getWorkflowRunDetails(owner, name, runId) }
            val jobsRes = async { repo.getWorkflowRunJobs(owner, name, runId) }
            val artifactsRes = async { repo.getWorkflowRunArtifacts(owner, name, runId) }

            val run = runRes.await()
            val jobs = jobsRes.await()
            val artifacts = artifactsRes.await()

            _uiState.emit(
                if (run is ApiResponse.Success && jobs is ApiResponse.Success && artifacts is ApiResponse.Success)
                    UiState.Loaded(
                        run = run.data,
                        jobs = jobs.data.jobs,
                        artifacts = artifacts.data.artifacts
                    )
                else
                    UiState.Error
            )
        }
    }
}
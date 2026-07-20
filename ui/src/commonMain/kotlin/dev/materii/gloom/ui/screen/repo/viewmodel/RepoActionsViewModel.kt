package dev.materii.gloom.ui.screen.repo.viewmodel

import dev.materii.gloom.api.model.ModelWorkflowRun
import dev.materii.gloom.api.model.WorkflowRunsResponse
import dev.materii.gloom.api.repository.GithubRepository
import dev.materii.gloom.api.util.getOrNull
import dev.materii.gloom.ui.screen.list.viewmodel.BaseRestListViewModel

class RepoActionsViewModel(
    private val repo: GithubRepository,
    private val owner: String,
    private val name: String
) : BaseRestListViewModel<ModelWorkflowRun, WorkflowRunsResponse?>() {

    override suspend fun loadPage(cursor: String?): WorkflowRunsResponse? {
        val page = cursor?.toIntOrNull() ?: 1
        return repo.getWorkflowRuns(owner, name, page).getOrNull()
    }

    override fun getCursor(data: WorkflowRunsResponse?, currentCursor: String?): String? {
        val runs = data?.workflowRuns ?: return null
        if (runs.size < 30) return null

        val currentPage = currentCursor?.toIntOrNull() ?: 1
        return (currentPage + 1).toString()
    }

    override fun createItems(data: WorkflowRunsResponse?): List<ModelWorkflowRun> {
        return data?.workflowRuns.orEmpty()
    }
}
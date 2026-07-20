package dev.materii.gloom.api.repository

import dev.materii.gloom.api.service.GithubApiService

class GithubRepository(
    private val service: GithubApiService
) {

    suspend fun getWorkflowRuns(owner: String, name: String, page: Int = 1) =
        service.getWorkflowRuns(owner, name, page)

    suspend fun getWorkflowRunDetails(owner: String, name: String, runId: String) =
        service.getWorkflowRunDetails(owner, name, runId)

    suspend fun getWorkflowRunJobs(owner: String, name: String, runId: String) =
        service.getWorkflowRunJobs(owner, name, runId)

    suspend fun getWorkflowRunArtifacts(owner: String, name: String, runId: String) =
        service.getWorkflowRunArtifacts(owner, name, runId)
}


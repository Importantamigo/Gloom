package dev.materii.gloom.api.service

import dev.materii.gloom.api.model.ModelWorkflowArtifacts
import dev.materii.gloom.api.model.ModelWorkflowJobs
import dev.materii.gloom.api.model.ModelWorkflowRunDetails
import dev.materii.gloom.api.model.WorkflowRunsResponse
import dev.materii.gloom.domain.manager.AuthManager
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.url
import io.ktor.http.HttpHeaders


class GithubApiService(
    private val client: HttpService,
    private val authManager: AuthManager
) {

    suspend fun getWorkflowRuns(
        owner: String,
        name: String,
        page: Int = 1,
        perPage: Int = 30
    ) = client.request<WorkflowRunsResponse> {
        url("https://api.github.com/repos/$owner/$name/actions/runs")
        header(HttpHeaders.Authorization, "Bearer ${authManager.authToken}")
        parameter("page", page)
        parameter("per_page", perPage)
        parameter("exclude_pull_requests", true)
    }

    suspend fun getWorkflowRunDetails(owner: String, name: String, runId: String) =
        client.request<ModelWorkflowRunDetails> {
            url("https://api.github.com/repos/$owner/$name/actions/runs/$runId")
            header(HttpHeaders.Authorization, "Bearer ${authManager.authToken}")
        }

    suspend fun getWorkflowRunJobs(owner: String, name: String, runId: String) =
        client.request<ModelWorkflowJobs> {
            url("https://api.github.com/repos/$owner/$name/actions/runs/$runId/jobs")
            header(HttpHeaders.Authorization, "Bearer ${authManager.authToken}")
        }

    suspend fun getWorkflowRunArtifacts(owner: String, name: String, runId: String) =
        client.request<ModelWorkflowArtifacts> {
            url("https://api.github.com/repos/$owner/$name/actions/runs/$runId/artifacts")
            header(HttpHeaders.Authorization, "Bearer ${authManager.authToken}")
        }
}


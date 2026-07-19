package dev.materii.gloom.api.service

import dev.materii.gloom.domain.manager.AuthManager

class GithubApiService(
    private val client: HttpService,
    private val authManager: AuthManager
) {
    // REST calls for Artifacts maybe?
}
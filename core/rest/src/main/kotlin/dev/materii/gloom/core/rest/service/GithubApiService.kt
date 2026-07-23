package dev.materii.gloom.core.rest.service

import dev.materii.gloom.core.manager.AuthManager

class GithubApiService(
    private val client: HttpService,
    private val authManager: AuthManager
) {
    // In case something is needed that's not in the GraphQL API
}
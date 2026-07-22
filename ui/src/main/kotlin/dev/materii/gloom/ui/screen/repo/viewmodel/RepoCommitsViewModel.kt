package dev.materii.gloom.ui.screen.repo.viewmodel

import dev.materii.gloom.api.repository.GraphQLRepository
import dev.materii.gloom.api.util.getOrNull
import dev.materii.gloom.core.graphql.CommitsQuery
import dev.materii.gloom.core.graphql.fragment.CommitDetails
import dev.materii.gloom.ui.screen.list.viewmodel.BaseListViewModel

class RepoCommitsViewModel(
    private val gql: GraphQLRepository,
    private val id: String,
    private val branch: String
) : BaseListViewModel<CommitDetails, CommitsQuery.Data?>() {

    override suspend fun loadPage(cursor: String?): CommitsQuery.Data? {
        return gql.getRepoCommits(id, branch, cursor).getOrNull()
    }

    override fun getCursor(data: CommitsQuery.Data?): String? {
        return data?.node?.onRepository?.gitObject?.onCommit?.history?.pageInfo?.endCursor
    }

    override fun createItems(data: CommitsQuery.Data?): List<CommitDetails> {
        return data?.node?.onRepository?.gitObject?.onCommit?.history?.nodes?.mapNotNull { it?.commitDetails }.orEmpty()
    }

}
package dev.materii.gloom.api.model

import dev.materii.gloom.core.graphql.ProfileQuery
import dev.materii.gloom.core.graphql.UserProfileQuery

data class ModelStatus(
    val emoji: String?,
    val message: String?
) {

    companion object {

        fun fromProfileQuery(pq: ProfileQuery.Data) = with(pq.viewer.userProfile.status) {
            if (this == null)
                ModelStatus(null, null)
            else
                ModelStatus(emoji, message)
        }

        fun fromUserProfileQuery(upq: UserProfileQuery.Data) =
            with(upq.repositoryOwner?.userProfile?.status) {
                if (this == null)
                    ModelStatus(null, null)
                else
                    ModelStatus(emoji, message)
            }

    }

}
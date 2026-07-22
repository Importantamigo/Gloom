package dev.materii.gloom.core.model.feed.entity

import dev.materii.gloom.core.graphql.fragment.FeedActor as Feedactor

/**
 * An entity that can do an action.
 *
 * @param login Username of the actor
 * @param avatarUrl Url to the actor's avatar
 * @param isOrg Whether or not this actor is an organization
 */
data class FeedActor(
    val login: String,
    val avatarUrl: String,
    val isOrg: Boolean
) {

    companion object {

        fun fromFragment(fragment: Feedactor) = with(fragment) {
            FeedActor(login = login, avatarUrl = avatarUrl, isOrg = false)
        }

    }

}
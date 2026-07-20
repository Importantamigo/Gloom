package dev.materii.gloom.ui.screen.list.viewmodel

import androidx.paging.*
import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope

abstract class BaseRestListViewModel<I : Any, D> : ScreenModel {

    val items = Pager(PagingConfig(pageSize = 30)) {
        object : PagingSource<String, I>() {
            override suspend fun load(params: LoadParams<String>): LoadResult<String, I> {
                val page = params.key

                val response = loadPage(page)

                val nextKey = getCursor(response, page)

                val nodes = createItems(response)

                return LoadResult.Page(
                    data = nodes,
                    nextKey = nextKey,
                    prevKey = null
                )
            }

            override fun getRefreshKey(state: PagingState<String, I>): String? =
                state.anchorPosition?.let {
                    state.closestPageToPosition(it)?.prevKey
                }
        }
    }.flow.cachedIn(screenModelScope)

    abstract suspend fun loadPage(cursor: String? = null): D

    abstract fun createItems(data: D): List<I>

    abstract fun getCursor(data: D, currentCursor: String?): String?

}
package com.xbot.data.datasource

import androidx.paging.PagingSource
import androidx.paging.PagingState
import arrow.core.Either
import com.xbot.common.error.AppError
import com.xbot.common.error.ErrorCode
import kotlin.math.max
import kotlinx.coroutines.CancellationException

// pageSize must equal the Pager's PagingConfig.pageSize: key math assumes it.
internal class CommonPagingSource<T : Any>(
    private val pageSize: Int = DEFAULT_PAGE_SIZE,
    private val loadPage: suspend (page: Int, limit: Int) -> Either<AppError, PaginatedResponse<T>>
) : PagingSource<Int, T>() {

    init {
        require(pageSize > 0) { "pageSize must be > 0, got $pageSize" }
    }

    @Suppress("TooGenericExceptionCaught") // Paging boundary: a mapper throw becomes an AppError.
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, T> {
        val pageIndex = params.key ?: FIRST_PAGE_INDEX
        val loadSize = params.loadSize
        return try {
            loadPage(pageIndex + 1, loadSize).fold(
                ifLeft = { error -> LoadResult.Error(error) },
                ifRight = { page ->
                    val newCount = page.items.size
                    val total = page.total
                    val itemsBefore = pageIndex * pageSize
                    val itemsAfter = max(total - (itemsBefore + newCount), 0)

                    val prevKey = if (pageIndex == FIRST_PAGE_INDEX) null else pageIndex - 1
                    // loadSize < pageSize would divide to 0 and reload the same page.
                    val nextKey = if (itemsAfter == 0) {
                        null
                    } else {
                        pageIndex + (loadSize / pageSize).coerceAtLeast(1)
                    }

                    LoadResult.Page(
                        data = page.items,
                        prevKey = prevKey,
                        nextKey = nextKey,
                        itemsBefore = itemsBefore,
                        itemsAfter = itemsAfter
                    )
                }
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            LoadResult.Error(e as? AppError ?: AppError(ErrorCode.UNKNOWN, cause = e))
        }
    }

    override fun getRefreshKey(state: PagingState<Int, T>): Int? {
        val anchorPosition = state.anchorPosition ?: return null
        return anchorPosition / pageSize
    }

    override val jumpingSupported: Boolean = true

    data class PaginatedResponse<T>(val items: List<T>, val total: Int)

    companion object {
        const val DEFAULT_PAGE_SIZE = 20
        private const val FIRST_PAGE_INDEX = 0
    }
}

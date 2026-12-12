package com.xbot.title.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import com.xbot.designsystem.utils.only

@Composable
internal fun SectionColumn(
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(),
    header: (@Composable PaneHeaderScope.() -> Unit)? = null,
    content: PaneSectionScope.() -> Unit
) {
    val headerScope = rememberListHeaderScope(listState, contentPadding)
    val horizontalPadding = contentPadding only WindowInsetsSides.Horizontal

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        state = listState,
        contentPadding = PaddingValues(
            top = if (header == null) contentPadding.calculateTopPadding() else 0.dp,
            bottom = contentPadding.calculateBottomPadding() + SectionBottomSpacing
        )
    ) {
        if (header != null) {
            item(key = HEADER_ITEM_KEY, contentType = HEADER_ITEM_KEY) {
                headerScope.header()
            }
        }
        PaneSectionScopeImpl(this, horizontalPadding).content()
    }
}

@Composable
internal fun <K : Any> PinnedSectionsColumn(
    sections: List<PaneSection<K>>,
    pagerState: PagerState,
    listState: LazyListState,
    contentPadding: PaddingValues,
    header: @Composable PaneHeaderScope.() -> Unit,
    modifier: Modifier = Modifier,
    content: PaneSectionScope.(section: K) -> Unit
) {
    val headerScope = rememberListHeaderScope(listState, contentPadding)
    val nestedScrollConnection = remember(listState) { CollapseHeaderFirstConnection(listState) }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val sectionsHeight = maxHeight - contentPadding.calculateTopPadding()

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = listState
        ) {
            item(key = HEADER_ITEM_KEY, contentType = HEADER_ITEM_KEY) {
                Box(modifier = Modifier.padding(bottom = HeaderSpacing)) {
                    headerScope.header()
                }
            }
            item(key = SECTIONS_ITEM_KEY, contentType = SECTIONS_ITEM_KEY) {
                Column(
                    modifier = Modifier
                        .height(sectionsHeight)
                        .nestedScroll(nestedScrollConnection)
                ) {
                    SectionTabRow(
                        sections = sections,
                        pagerState = pagerState,
                        contentPadding = contentPadding only WindowInsetsSides.Horizontal
                    )
                    SectionPager(
                        modifier = Modifier.weight(1f),
                        sections = sections,
                        pagerState = pagerState,
                        contentPadding = contentPadding only
                            (WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
                        content = content
                    )
                }
            }
        }
    }
}

@Composable
internal fun rememberPaneHeaderScope(
    contentPadding: PaddingValues = PaddingValues()
): PaneHeaderScope = remember(contentPadding) {
    object : PaneHeaderScope {
        override val scrollOffset: Int = 0
        override val contentPadding: PaddingValues = contentPadding
    }
}

@Composable
private fun rememberListHeaderScope(
    listState: LazyListState,
    contentPadding: PaddingValues
): PaneHeaderScope = remember(listState, contentPadding) {
    ListHeaderScope(listState, contentPadding)
}

private class ListHeaderScope(
    private val listState: LazyListState,
    override val contentPadding: PaddingValues
) : PaneHeaderScope {
    override val scrollOffset: Int
        get() = if (listState.firstVisibleItemIndex == 0) {
            listState.firstVisibleItemScrollOffset
        } else {
            0
        }
}

private class PaneSectionScopeImpl(
    listScope: LazyListScope,
    override val contentPadding: PaddingValues
) : PaneSectionScope,
    LazyListScope by listScope

private class CollapseHeaderFirstConnection(private val listState: LazyListState) :
    NestedScrollConnection {
    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset =
        if (available.y < 0f) {
            Offset(0f, -listState.dispatchRawDelta(-available.y))
        } else {
            Offset.Zero
        }
}

private val HeaderSpacing = 16.dp
private val SectionBottomSpacing = 16.dp
private const val HEADER_ITEM_KEY = "header"
private const val SECTIONS_ITEM_KEY = "sections"

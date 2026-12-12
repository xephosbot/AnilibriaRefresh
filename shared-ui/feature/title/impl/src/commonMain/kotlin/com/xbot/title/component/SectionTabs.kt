package com.xbot.title.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import com.xbot.designsystem.components.PagerTabRow
import com.xbot.designsystem.utils.only
import kotlinx.coroutines.flow.drop

@Composable
internal fun <K : Any> TabbedSections(
    sections: List<PaneSection<K>>,
    pagerState: PagerState,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    content: PaneSectionScope.(section: K) -> Unit
) {
    Column(modifier = modifier.fillMaxSize()) {
        SectionTabRow(
            sections = sections,
            pagerState = pagerState,
            contentPadding = contentPadding only
                (WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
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

@Composable
internal fun <K : Any> SectionTabRow(
    sections: List<PaneSection<K>>,
    pagerState: PagerState,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues()
) {
    val titles = remember(sections) { sections.map { it.title } }
    PagerTabRow(
        modifier = modifier,
        pagerState = pagerState,
        titles = titles,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        contentPadding = contentPadding
    )
}

@Composable
internal fun <K : Any> SectionPager(
    sections: List<PaneSection<K>>,
    pagerState: PagerState,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    content: PaneSectionScope.(section: K) -> Unit
) {
    key(pagerState) {
        HorizontalPager(
            state = pagerState,
            modifier = modifier
        ) { index ->
            val section = sections[index].key
            SectionColumn(contentPadding = contentPadding) {
                content(section)
            }
        }
    }
}

@Composable
internal fun <K : Any> rememberSectionPagerState(
    sections: List<PaneSection<K>>,
    selectedSection: K,
    onSectionSelect: (K) -> Unit
): PagerState {
    val keys = sections.map { it.key }
    val pagerState = key(keys) {
        rememberPagerState(initialPage = keys.indexOf(selectedSection).coerceAtLeast(0)) {
            keys.size
        }
    }
    val currentOnSectionSelect by rememberUpdatedState(onSectionSelect)

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }
            .drop(1)
            .collect { index -> currentOnSectionSelect(keys[index]) }
    }
    LaunchedEffect(pagerState, selectedSection) {
        val index = keys.indexOf(selectedSection)
        if (index >= 0 && index != pagerState.currentPage && !pagerState.isScrollInProgress) {
            pagerState.scrollToPage(index)
        }
    }
    return pagerState
}

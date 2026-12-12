package com.xbot.designsystem.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.xbot.designsystem.modifier.pagerTabIndicatorOffset
import com.xbot.designsystem.utils.AnilibertyPreview
import kotlinx.coroutines.launch

@Composable
fun PagerTabRow(
    pagerState: PagerState,
    titles: List<String>,
    modifier: Modifier = Modifier,
    containerColor: Color = TabRowDefaults.primaryContainerColor,
    contentPadding: PaddingValues = PaddingValues()
) {
    val scope = rememberCoroutineScope()

    Column(modifier = modifier) {
        PrimaryTabRow(
            modifier = Modifier.padding(contentPadding),
            selectedTabIndex = pagerState.currentPage,
            containerColor = containerColor,
            indicator = {
                TabRowDefaults.PrimaryIndicator(
                    modifier = Modifier.pagerTabIndicatorOffset(
                        pagerState,
                        matchContentSize = true
                    ),
                    width = Dp.Unspecified
                )
            },
            divider = {}
        ) {
            titles.forEachIndexed { index, title ->
                Tab(
                    selected = index == pagerState.currentPage,
                    onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                    text = { Text(text = title, style = MaterialTheme.typography.labelLarge) }
                )
            }
        }
        HorizontalDivider()
    }
}

@AnilibertyPreview
@Composable
private fun PagerTabRowPreview() {
    val titles = listOf("Серии", "О релизе", "Оценки")
    PagerTabRow(
        pagerState = rememberPagerState(initialPage = 1) { titles.size },
        titles = titles
    )
}

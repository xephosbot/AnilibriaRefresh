package com.xbot.title.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.layout.PaneScaffoldDirective
import androidx.compose.material3.adaptive.layout.SupportingPaneScaffold
import androidx.compose.material3.adaptive.layout.SupportingPaneScaffoldDefaults
import androidx.compose.material3.adaptive.layout.SupportingPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.ThreePaneScaffoldPaneScope
import androidx.compose.material3.adaptive.layout.ThreePaneScaffoldRole
import androidx.compose.material3.adaptive.layout.ThreePaneScaffoldValue
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.layout.calculateThreePaneScaffoldValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.xbot.designsystem.theme.LocalMargins

@Immutable
internal data class PaneSection<K : Any>(
    val key: K,
    val role: ThreePaneScaffoldRole,
    val title: String
)

internal interface PaneSectionScope : LazyListScope {
    val contentPadding: PaddingValues
}

@Stable
internal interface PaneHeaderScope {
    val scrollOffset: Int
    val contentPadding: PaddingValues
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
internal fun calculateSectionPaneScaffoldDirective(
    windowAdaptiveInfo: WindowAdaptiveInfo
): PaneScaffoldDirective {
    val directive = calculatePaneScaffoldDirective(windowAdaptiveInfo)
    return if (windowAdaptiveInfo.windowPosture.isTabletop) {
        directive.copy(
            maxHorizontalPartitions = 1,
            maxVerticalPartitions = 2
        )
    } else {
        val isSplitByHinge =
            directive.excludedBounds.isNotEmpty() && directive.maxHorizontalPartitions < 2
        directive.copy(
            maxHorizontalPartitions = if (isSplitByHinge) 2 else directive.maxHorizontalPartitions,
            horizontalPartitionSpacerSize = if (isSplitByHinge) {
                24.dp
            } else {
                directive.horizontalPartitionSpacerSize
            },
            maxVerticalPartitions = 1,
            verticalPartitionSpacerSize = 0.dp
        )
    }
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
internal fun <K : Any> SectionPaneScaffold(
    directive: PaneScaffoldDirective,
    sections: List<PaneSection<K>>,
    selectedSection: K,
    onSectionSelect: (K) -> Unit,
    modifier: Modifier = Modifier,
    topBar: @Composable (isHeaderCollapsed: Boolean) -> Unit = {},
    header: @Composable PaneHeaderScope.() -> Unit = {},
    content: PaneSectionScope.(section: K) -> Unit
) {
    val scaffoldDirective = directive.fitTo(sections)
    val scaffoldValue = calculateThreePaneScaffoldValue(
        maxHorizontalPartitions = scaffoldDirective.maxHorizontalPartitions,
        adaptStrategies = SupportingPaneScaffoldDefaults.adaptStrategies(),
        destinationHistory = emptyList(),
        maxVerticalPartitions = scaffoldDirective.maxVerticalPartitions
    )
    val layout = scaffoldValue.resolve(sections)
    val mainListState = rememberLazyListState()

    if (layout.isSinglePane) {
        SinglePaneLayout(
            modifier = modifier,
            sections = layout.main,
            selectedSection = selectedSection,
            onSectionSelect = onSectionSelect,
            listState = mainListState,
            topBar = topBar,
            header = header,
            content = content
        )
    } else {
        MultiPaneLayout(
            modifier = modifier,
            directive = scaffoldDirective,
            value = scaffoldValue,
            layout = layout,
            selectedSection = selectedSection,
            onSectionSelect = onSectionSelect,
            mainListState = mainListState,
            topBar = topBar,
            header = header,
            content = content
        )
    }
}

@Composable
private fun <K : Any> SinglePaneLayout(
    sections: List<PaneSection<K>>,
    selectedSection: K,
    onSectionSelect: (K) -> Unit,
    listState: LazyListState,
    topBar: @Composable (isHeaderCollapsed: Boolean) -> Unit,
    header: @Composable PaneHeaderScope.() -> Unit,
    content: PaneSectionScope.(section: K) -> Unit,
    modifier: Modifier = Modifier
) {
    val hasPinnedSections = sections.size > 1
    val isHeaderCollapsed by remember(listState, hasPinnedSections) {
        derivedStateOf {
            if (hasPinnedSections) {
                listState.layoutInfo.totalItemsCount > 0 && !listState.canScrollForward
            } else {
                listState.firstVisibleItemIndex > 0
            }
        }
    }
    val containerColor = MaterialTheme.colorScheme.surfaceContainer
    val scrimEndColor = animateColorAsState(
        targetValue = if (isHeaderCollapsed) containerColor else containerColor.copy(alpha = 0f)
    )

    Scaffold(
        modifier = modifier,
        topBar = {
            Box(
                modifier = Modifier.drawBehind {
                    drawRect(Brush.verticalGradient(listOf(containerColor, scrimEndColor.value)))
                }
            ) {
                topBar(isHeaderCollapsed)
            }
        },
        containerColor = containerColor,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        SectionsPane(
            sections = sections,
            selectedSection = selectedSection,
            onSectionSelect = onSectionSelect,
            contentPadding = innerPadding,
            listState = listState,
            header = header,
            content = content
        )
    }
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
private fun <K : Any> MultiPaneLayout(
    directive: PaneScaffoldDirective,
    value: ThreePaneScaffoldValue,
    layout: SectionLayout<K>,
    selectedSection: K,
    onSectionSelect: (K) -> Unit,
    mainListState: LazyListState,
    topBar: @Composable (isHeaderCollapsed: Boolean) -> Unit,
    header: @Composable PaneHeaderScope.() -> Unit,
    content: PaneSectionScope.(section: K) -> Unit,
    modifier: Modifier = Modifier
) {
    val isHeaderCollapsed by remember(mainListState) {
        derivedStateOf { mainListState.firstVisibleItemIndex > 0 }
    }

    Column(modifier = modifier.background(MaterialTheme.colorScheme.surface)) {
        topBar(isHeaderCollapsed)
        SupportingPaneScaffold(
            directive = directive,
            value = value,
            modifier = Modifier
                .weight(1f)
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(
                        WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom
                    )
                ),
            mainPane = {
                SectionAnimatedPane {
                    SectionsPane(
                        sections = layout.main,
                        selectedSection = selectedSection,
                        onSectionSelect = onSectionSelect,
                        listState = mainListState,
                        header = header,
                        content = content
                    )
                }
            },
            supportingPane = {
                SectionAnimatedPane(modifier = Modifier.preferredHeight(0.5f)) {
                    SectionsPane(
                        sections = layout.supporting,
                        selectedSection = selectedSection,
                        onSectionSelect = onSectionSelect,
                        content = content
                    )
                }
            },
            extraPane = {
                SectionAnimatedPane {
                    SectionsPane(
                        sections = layout.extra,
                        selectedSection = selectedSection,
                        onSectionSelect = onSectionSelect,
                        content = content
                    )
                }
            }
        )
    }
}

@Composable
private fun <K : Any> SectionsPane(
    sections: List<PaneSection<K>>,
    selectedSection: K,
    onSectionSelect: (K) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    listState: LazyListState = rememberLazyListState(),
    header: (@Composable PaneHeaderScope.() -> Unit)? = null,
    content: PaneSectionScope.(section: K) -> Unit
) {
    if (sections.size < 2) {
        val section = sections.firstOrNull()?.key
        SectionColumn(
            modifier = modifier,
            listState = listState,
            contentPadding = contentPadding,
            header = header
        ) {
            section?.let { content(it) }
        }
    } else {
        val pagerState = rememberSectionPagerState(sections, selectedSection, onSectionSelect)
        if (header != null) {
            PinnedSectionsColumn(
                modifier = modifier,
                sections = sections,
                pagerState = pagerState,
                listState = listState,
                contentPadding = contentPadding,
                header = header,
                content = content
            )
        } else {
            TabbedSections(
                modifier = modifier,
                sections = sections,
                pagerState = pagerState,
                contentPadding = contentPadding,
                content = content
            )
        }
    }
}

private class SectionLayout<K : Any>(
    val main: List<PaneSection<K>>,
    val supporting: List<PaneSection<K>>,
    val extra: List<PaneSection<K>>
) {
    val isSinglePane: Boolean
        get() = supporting.isEmpty() && extra.isEmpty()
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
private fun PaneScaffoldDirective.fitTo(tabSections: List<PaneSection<*>>): PaneScaffoldDirective {
    val sidePaneCount = tabSections.map { it.role }
        .distinct()
        .count { it != SupportingPaneScaffoldRole.Main }
    return copy(
        maxHorizontalPartitions = minOf(maxHorizontalPartitions, 1 + sidePaneCount),
        maxVerticalPartitions = if (tabSections.isEmpty()) 1 else maxVerticalPartitions
    )
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
private fun <K : Any> ThreePaneScaffoldValue.resolve(
    tabSections: List<PaneSection<K>>
): SectionLayout<K> {
    fun withRoles(vararg roles: ThreePaneScaffoldRole) = tabSections.filter { it.role in roles }

    val supportingValue = this[SupportingPaneScaffoldRole.Supporting]
    val isSupportingSideBySide = supportingValue == PaneAdaptedValue.Expanded
    val isExtraSideBySide = this[SupportingPaneScaffoldRole.Extra] == PaneAdaptedValue.Expanded
    return when {
        isSupportingSideBySide && isExtraSideBySide -> SectionLayout(
            main = withRoles(SupportingPaneScaffoldRole.Main),
            supporting = withRoles(SupportingPaneScaffoldRole.Supporting),
            extra = withRoles(SupportingPaneScaffoldRole.Extra)
        )

        isSupportingSideBySide -> SectionLayout(
            main = withRoles(SupportingPaneScaffoldRole.Main),
            supporting = withRoles(
                SupportingPaneScaffoldRole.Supporting,
                SupportingPaneScaffoldRole.Extra
            ),
            extra = emptyList()
        )

        supportingValue != PaneAdaptedValue.Hidden -> SectionLayout(
            main = emptyList(),
            supporting = tabSections,
            extra = emptyList()
        )

        else -> SectionLayout(
            main = tabSections,
            supporting = emptyList(),
            extra = emptyList()
        )
    }
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
private fun ThreePaneScaffoldPaneScope.SectionAnimatedPane(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val margin = LocalMargins.current.horizontal
    AnimatedPane(
        modifier = modifier
            .preferredWidth(1f)
            .paneMargins(PaddingValues(start = margin, end = margin, bottom = margin))
            .clip(MaterialTheme.shapes.extraLarge)
            .background(MaterialTheme.colorScheme.surfaceContainer)
    ) {
        content()
    }
}

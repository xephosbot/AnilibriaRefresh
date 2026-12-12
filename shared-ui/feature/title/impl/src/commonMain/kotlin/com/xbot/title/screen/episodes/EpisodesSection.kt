package com.xbot.title.screen.episodes

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.xbot.designsystem.components.ConnectedToggleButton
import com.xbot.designsystem.components.EpisodeListItem
import com.xbot.designsystem.components.Header
import com.xbot.designsystem.components.SectionDefaults
import com.xbot.designsystem.components.SingleChoiceConnectedButtonGroup
import com.xbot.designsystem.components.section
import com.xbot.designsystem.utils.AnilibertyPreview
import com.xbot.domain.fixtures.EpisodeFixtures
import com.xbot.domain.models.Episode
import com.xbot.domain.models.EpisodeProgress
import com.xbot.resources.Res
import com.xbot.resources.release_details_sort_newest
import com.xbot.resources.release_details_sort_oldest
import com.xbot.resources.release_details_tab_episodes
import com.xbot.title.EpisodesSort
import com.xbot.title.component.PaneSectionScope
import com.xbot.title.component.SectionColumn
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

internal fun PaneSectionScope.episodesSection(
    episodes: List<Episode>,
    currentProgress: EpisodeProgress?,
    sort: EpisodesSort,
    onSortChange: (EpisodesSort) -> Unit,
    onEpisodeClick: (Episode) -> Unit
) {
    val horizontalPadding = contentPadding

    item(key = EPISODES_HEADER_KEY, contentType = EPISODES_HEADER_KEY) {
        EpisodesHeader(
            modifier = Modifier.padding(horizontalPadding),
            sort = sort,
            onSortChange = onSortChange
        )
    }
    itemsIndexed(
        items = episodes,
        key = { _, episode -> episode.id },
        contentType = { _, _ -> EPISODE_CONTENT_TYPE }
    ) { index, episode ->
        EpisodeListItem(
            modifier = Modifier.section(
                index = index,
                itemsCount = episodes.size,
                sectionSpacing = SectionDefaults.spacing(contentPadding = horizontalPadding)
            ),
            episode = episode,
            selected = episode.id == currentProgress?.episodeId,
            onClick = { onEpisodeClick(episode) }
        )
    }
}

@Composable
private fun EpisodesHeader(
    sort: EpisodesSort,
    onSortChange: (EpisodesSort) -> Unit,
    modifier: Modifier = Modifier
) {
    Header(
        modifier = modifier,
        title = { Text(text = stringResource(Res.string.release_details_tab_episodes)) },
        content = {
            SingleChoiceConnectedButtonGroup(
                items = EpisodesSort.entries,
                selectedItem = sort
            ) { selected, item ->
                ConnectedToggleButton(
                    checked = selected,
                    onCheckedChange = { onSortChange(item) },
                    height = ButtonDefaults.ExtraSmallContainerHeight
                ) {
                    Text(text = stringResource(item.labelRes))
                }
            }
        }
    )
}

private val EpisodesSort.labelRes: StringResource
    get() = when (this) {
        EpisodesSort.OldestFirst -> Res.string.release_details_sort_oldest
        EpisodesSort.NewestFirst -> Res.string.release_details_sort_newest
    }

@AnilibertyPreview
@Composable
private fun EpisodesSectionPreview() {
    SectionColumn {
        episodesSection(
            episodes = EpisodeFixtures.list(count = 8),
            currentProgress = null,
            sort = EpisodesSort.OldestFirst,
            onSortChange = {},
            onEpisodeClick = {}
        )
    }
}

private const val EPISODES_HEADER_KEY = "episodes-header"
private const val EPISODE_CONTENT_TYPE = "episode"

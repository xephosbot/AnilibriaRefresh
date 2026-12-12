package com.xbot.title.screen.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.xbot.designsystem.components.ExpandableText
import com.xbot.designsystem.components.Header
import com.xbot.designsystem.components.MemberItem
import com.xbot.designsystem.components.PosterImage
import com.xbot.designsystem.components.PreferenceItem
import com.xbot.designsystem.components.SmallReleaseCard
import com.xbot.designsystem.components.section
import com.xbot.designsystem.icons.AnilibertyIcons
import com.xbot.designsystem.icons.OpenInNew
import com.xbot.designsystem.icons.SmartDisplay
import com.xbot.designsystem.icons.Timer
import com.xbot.designsystem.icons.Update
import com.xbot.designsystem.utils.AnilibertyPreview
import com.xbot.domain.fixtures.ReleaseFixtures
import com.xbot.domain.fixtures.createReleaseDetails
import com.xbot.domain.models.Genre
import com.xbot.domain.models.Release
import com.xbot.domain.models.ReleaseMember
import com.xbot.formatters.toLocalizedString
import com.xbot.resources.Res
import com.xbot.resources.label_genres
import com.xbot.resources.label_members
import com.xbot.resources.release_details_details
import com.xbot.resources.release_details_external_player
import com.xbot.resources.release_details_franchise
import com.xbot.resources.release_details_last_update
import com.xbot.resources.release_details_player_not_working
import com.xbot.resources.release_details_read_more
import com.xbot.resources.release_details_show_less
import com.xbot.resources.release_details_synopsis
import com.xbot.resources.release_details_total_duration
import com.xbot.resources.release_details_total_duration_value
import com.xbot.title.component.PaneSectionScope
import com.xbot.title.component.SectionColumn
import com.xbot.title.component.totalDurationMinutes
import kotlin.time.Duration.Companion.minutes
import kotlinx.datetime.LocalDateTime
import org.jetbrains.compose.resources.stringResource

internal fun PaneSectionScope.synopsisItems(description: String?) {
    if (description.isNullOrBlank()) return
    val horizontalPadding = contentPadding

    item(key = "synopsis_header") {
        Header(modifier = Modifier.padding(horizontalPadding), title = {
            Text(text = stringResource(Res.string.release_details_synopsis))
        })
    }
    item(key = "synopsis") {
        ExpandableText(
            modifier = Modifier
                .padding(horizontalPadding)
                .padding(horizontal = 16.dp),
            text = description,
            style = MaterialTheme.typography.bodyLarge.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant
            ),
            collapsedMaxLine = SYNOPSIS_COLLAPSED_LINES,
            showMoreText = "… " + stringResource(Res.string.release_details_read_more),
            showLessText = " " + stringResource(Res.string.release_details_show_less)
        )
    }
}

internal fun PaneSectionScope.franchiseItems(
    releases: List<Release>,
    onAllClick: () -> Unit,
    onReleaseClick: (Release) -> Unit
) {
    if (releases.isEmpty()) return
    val horizontalPadding = contentPadding

    item(key = "franchise_header") {
        Header(
            modifier = Modifier.padding(horizontalPadding),
            title = { Text(text = stringResource(Res.string.release_details_franchise)) },
            onClick = onAllClick
        )
    }
    item(key = FRANCHISE_KEY) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp) + horizontalPadding,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items = releases, key = { it.id }) { release ->
                SmallReleaseCard(
                    release = release,
                    onClick = onReleaseClick
                )
            }
        }
    }
}

internal fun PaneSectionScope.genresItems(genres: List<Genre>, onGenreClick: (Genre) -> Unit) {
    if (genres.isEmpty()) return
    val horizontalPadding = contentPadding

    item(key = "genres_header") {
        Header(modifier = Modifier.padding(horizontalPadding), title = {
            Text(text = stringResource(Res.string.label_genres))
        })
    }
    item(key = "genres") {
        FlowRow(
            modifier = Modifier
                .padding(horizontalPadding)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            genres.forEach { genre ->
                GenreChip(
                    genre = genre,
                    onClick = { onGenreClick(genre) }
                )
            }
        }
    }
}

internal fun PaneSectionScope.membersItems(
    members: List<ReleaseMember>,
    onMemberClick: (ReleaseMember) -> Unit
) {
    if (members.isEmpty()) return
    val horizontalPadding = contentPadding

    item(key = "members_header") {
        Header(modifier = Modifier.padding(horizontalPadding), title = {
            Text(text = stringResource(Res.string.label_members))
        })
    }
    item(key = "members") {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp) + horizontalPadding,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items = members, key = { it.id }) { member ->
                MemberItem(
                    releaseMember = member,
                    onClick = { onMemberClick(member) }
                )
            }
        }
    }
}

internal fun PaneSectionScope.releaseDetailsItems(
    totalDurationMinutes: Int?,
    lastUpdate: LocalDateTime?,
    onExternalPlayerClick: (() -> Unit)?
) {
    val horizontalPadding = contentPadding

    item(key = "details_header") {
        Header(modifier = Modifier.padding(horizontalPadding), title = {
            Text(text = stringResource(Res.string.release_details_details))
        })
    }
    item(key = "details") {
        ReleaseDetailsList(
            modifier = Modifier.padding(horizontalPadding),
            totalDurationMinutes = totalDurationMinutes,
            lastUpdate = lastUpdate,
            onExternalPlayerClick = onExternalPlayerClick
        )
    }
}

@Composable
private fun GenreChip(genre: Genre, onClick: () -> Unit, modifier: Modifier = Modifier) {
    AssistChip(
        onClick = onClick,
        modifier = modifier.height(GenreChipHeight),
        label = { Text(text = genre.name) },
        leadingIcon = {
            PosterImage(
                modifier = Modifier
                    .size(GenreChipImageSize)
                    .clip(CircleShape),
                poster = genre.image
            )
        },
        trailingIcon = genre.releasesCount?.let { count -> { Text(text = count.toString()) } },
        shape = CircleShape,
        colors = AssistChipDefaults.assistChipColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            trailingIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        border = null,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(start = 4.dp, end = 14.dp)
    )
}

@Composable
private fun ReleaseDetailsList(
    totalDurationMinutes: Int?,
    lastUpdate: LocalDateTime?,
    onExternalPlayerClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val totalDuration = totalDurationMinutes?.let { minutes ->
        DetailsRow(
            icon = AnilibertyIcons.Timer,
            label = stringResource(Res.string.release_details_total_duration),
            value = stringResource(
                Res.string.release_details_total_duration_value,
                minutes.minutes.toLocalizedString()
            )
        )
    }
    val lastUpdateRow = lastUpdate?.let { freshAt ->
        DetailsRow(
            icon = AnilibertyIcons.Update,
            label = stringResource(Res.string.release_details_last_update),
            value = freshAt.toLocalizedString()
        )
    }
    val externalPlayer = onExternalPlayerClick?.let { onClick ->
        DetailsRow(
            icon = AnilibertyIcons.SmartDisplay,
            label = stringResource(Res.string.release_details_player_not_working),
            value = stringResource(Res.string.release_details_external_player),
            onClick = onClick
        )
    }
    val rows = listOfNotNull(totalDuration, lastUpdateRow, externalPlayer)
    Column(modifier = modifier) {
        rows.forEachIndexed { index, row ->
            PreferenceItem(
                modifier = Modifier.section(index, rows.size),
                headlineContent = { Text(text = row.value) },
                supportingContent = { Text(text = row.label) },
                leadingContent = {
                    Icon(
                        imageVector = row.icon,
                        contentDescription = null
                    )
                },
                trailingContent = row.onClick?.let {
                    {
                        Icon(
                            imageVector = AnilibertyIcons.OpenInNew,
                            contentDescription = null
                        )
                    }
                },
                onClick = row.onClick
            )
        }
    }
}

private data class DetailsRow(
    val icon: ImageVector,
    val label: String,
    val value: String,
    val onClick: (() -> Unit)? = null
)

@AnilibertyPreview
@Composable
private fun AboutSectionPreview() {
    val details = createReleaseDetails()
    SectionColumn {
        synopsisItems(details.release.description)
        franchiseItems(
            releases = ReleaseFixtures.list(count = 3),
            onAllClick = {},
            onReleaseClick = {}
        )
        genresItems(genres = details.genres, onGenreClick = {})
        membersItems(members = details.releaseMembers, onMemberClick = {})
        releaseDetailsItems(
            totalDurationMinutes = details.release.totalDurationMinutes,
            lastUpdate = details.freshAt,
            onExternalPlayerClick = {}
        )
    }
}

private val GenreChipHeight = 44.dp
private val GenreChipImageSize = 36.dp
private const val FRANCHISE_KEY = "franchise"
private const val SYNOPSIS_COLLAPSED_LINES = 4

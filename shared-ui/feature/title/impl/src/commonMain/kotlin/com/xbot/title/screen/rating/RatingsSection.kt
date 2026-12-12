package com.xbot.title.screen.rating

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.xbot.designsystem.components.Header
import com.xbot.designsystem.icons.AnilibertyIcons
import com.xbot.designsystem.icons.Insights
import com.xbot.designsystem.icons.MyAnimeListLogo
import com.xbot.designsystem.icons.ShikimoriLogo
import com.xbot.designsystem.utils.AnilibertyPreview
import com.xbot.domain.fixtures.createReleaseDetails
import com.xbot.domain.models.ExternalRating
import com.xbot.domain.models.ReleaseRating
import com.xbot.domain.models.enums.CollectionType
import com.xbot.formatters.formatCompact
import com.xbot.formatters.formatDecimal
import com.xbot.formatters.stringRes
import com.xbot.resources.Res
import com.xbot.resources.release_details_dropped_insight
import com.xbot.resources.release_details_external_votes
import com.xbot.resources.release_details_rating_votes
import com.xbot.resources.release_details_tab_ratings
import com.xbot.resources.release_details_who_watches
import com.xbot.title.component.CollectionStatusOrder
import com.xbot.title.component.PaneSectionScope
import com.xbot.title.component.SectionColumn
import com.xbot.title.component.formatGrouped
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

internal fun PaneSectionScope.ratingsSection(
    rating: ReleaseRating?,
    shikimoriRating: ExternalRating?,
    myAnimeListRating: ExternalRating?,
    collectionCounts: Map<CollectionType, Int>,
    onUrlClick: (String) -> Unit
) {
    val horizontalPadding = contentPadding

    if (rating != null || shikimoriRating != null || myAnimeListRating != null) {
        item(key = "rating_header") {
            Header(modifier = Modifier.padding(horizontalPadding), title = {
                Text(text = stringResource(Res.string.release_details_tab_ratings))
            })
        }
        item(key = "rating") {
            RatingCard(
                modifier = Modifier
                    .padding(horizontalPadding)
                    .padding(horizontal = 16.dp),
                rating = rating,
                externalRatings = listOfNotNull(
                    shikimoriRating?.let {
                        ExternalRatingSource(AnilibertyIcons.ShikimoriLogo, SHIKIMORI_LABEL, it)
                    },
                    myAnimeListRating?.let {
                        ExternalRatingSource(
                            AnilibertyIcons.MyAnimeListLogo,
                            MY_ANIME_LIST_LABEL,
                            it
                        )
                    }
                ),
                onUrlClick = onUrlClick
            )
        }
    }
    if (collectionCounts.values.sum() > 0) {
        item(key = "community_header") {
            Header(modifier = Modifier.padding(horizontalPadding), title = {
                Text(text = stringResource(Res.string.release_details_who_watches))
            })
        }
        item(key = "community") {
            CommunityCard(
                modifier = Modifier
                    .padding(horizontalPadding)
                    .padding(horizontal = 16.dp),
                collections = collectionCounts
            )
        }
    }
}

@Immutable
private data class ExternalRatingSource(
    val logo: ImageVector,
    val name: String,
    val rating: ExternalRating
)

@Composable
private fun RatingCard(
    rating: ReleaseRating?,
    externalRatings: List<ExternalRatingSource>,
    onUrlClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    RatingsCard(modifier = modifier) {
        rating?.let { rating ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                rating.average?.let { average ->
                    ScoreBadge(average = average, votes = rating.votes)
                }
                RatingHistogram(
                    modifier = Modifier.weight(1f),
                    votesByScore = rating.votesByScore
                )
            }
        }
        if (externalRatings.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                externalRatings.forEach { source ->
                    ExternalRatingTile(
                        modifier = Modifier.weight(1f),
                        source = source,
                        onClick = { onUrlClick(source.rating.url) }
                    )
                }
            }
        }
    }
}

@Composable
private fun RatingsCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceBright)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            content = content
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ScoreBadge(average: Double, votes: Int, modifier: Modifier = Modifier) {
    val shape = MaterialShapes.Cookie9Sided.toShape()
    Column(
        modifier = modifier
            .size(104.dp)
            .background(color = MaterialTheme.colorScheme.primary, shape = shape),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = average.formatDecimal(),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onPrimary
        )
        Text(
            text = pluralStringResource(Res.plurals.release_details_rating_votes, votes, votes),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimary
        )
    }
}

@Composable
private fun ExternalRatingTile(
    source: ExternalRatingSource,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                modifier = Modifier.size(32.dp),
                imageVector = source.logo,
                contentDescription = null
            )
            Column {
                Text(
                    text = source.rating.rating.formatDecimal(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = source.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = pluralStringResource(
                        Res.plurals.release_details_external_votes,
                        source.rating.votes,
                        source.rating.votes.formatCompact()
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CommunityCard(collections: Map<CollectionType, Int>, modifier: Modifier = Modifier) {
    val total = collections.values.sum()
    val abandonedShare = (collections[CollectionType.ABANDONED] ?: 0).toDouble() / total

    RatingsCard(modifier = modifier) {
        StackedBar(
            segments = CollectionStatusOrder.map { status ->
                BarSegment(value = collections[status] ?: 0, color = status.chartColor())
            }
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            maxItemsInEachRow = 2,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CollectionStatusOrder.forEach { status ->
                LegendItem(
                    modifier = Modifier.weight(1f),
                    color = status.chartColor(),
                    label = stringResource(status.stringRes),
                    value = (collections[status] ?: 0).formatGrouped()
                )
            }
        }
        if (abandonedShare < DROPPED_INSIGHT_THRESHOLD) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = AnilibertyIcons.Insights,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(
                        Res.string.release_details_dropped_insight,
                        "${(abandonedShare * 100).formatDecimal(digits = 1)}%"
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String, value: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color = color, shape = CircleShape)
        )
        Text(
            modifier = Modifier.weight(1f),
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(text = value, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun CollectionType.chartColor(): Color = when (this) {
    CollectionType.WATCHING -> MaterialTheme.colorScheme.primary
    CollectionType.PLANNED -> MaterialTheme.colorScheme.tertiary
    CollectionType.WATCHED -> MaterialTheme.colorScheme.secondary
    CollectionType.POSTPONED -> MaterialTheme.colorScheme.inversePrimary
    CollectionType.ABANDONED -> MaterialTheme.colorScheme.outlineVariant
}

@AnilibertyPreview
@Composable
private fun RatingsSectionPreview() {
    val details = createReleaseDetails()
    SectionColumn {
        ratingsSection(
            rating = details.rating,
            shikimoriRating = details.shikimoriRating,
            myAnimeListRating = details.myAnimeListRating,
            collectionCounts = details.collectionCounts,
            onUrlClick = {}
        )
    }
}

private const val DROPPED_INSIGHT_THRESHOLD = 0.05
private const val SHIKIMORI_LABEL = "Shikimori"
private const val MY_ANIME_LIST_LABEL = "MyAnimeList"

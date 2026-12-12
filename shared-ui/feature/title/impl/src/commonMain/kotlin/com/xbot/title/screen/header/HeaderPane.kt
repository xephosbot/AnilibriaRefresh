package com.xbot.title.screen.header

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.xbot.common.AsyncResult
import com.xbot.designsystem.components.BannerCard
import com.xbot.designsystem.components.BannerCardDefaults
import com.xbot.designsystem.components.ConnectedToggleButton
import com.xbot.designsystem.components.LargeReleaseCard
import com.xbot.designsystem.components.SingleChoiceConnectedButtonGroup
import com.xbot.designsystem.components.icon
import com.xbot.designsystem.icons.AnilibertyIcons
import com.xbot.designsystem.icons.Copyright
import com.xbot.designsystem.icons.Error
import com.xbot.designsystem.icons.OpenInNew
import com.xbot.designsystem.icons.PublicOff
import com.xbot.designsystem.modifier.verticalParallax
import com.xbot.designsystem.utils.AnilibertyPreview
import com.xbot.designsystem.utils.only
import com.xbot.domain.fixtures.createReleaseDetails
import com.xbot.domain.models.Release
import com.xbot.domain.models.enums.CollectionType
import com.xbot.formatters.stringRes
import com.xbot.resources.Res
import com.xbot.resources.release_details_open_external_player
import com.xbot.resources.stringResource
import com.xbot.title.TitleScreenState
import com.xbot.title.component.CollectionStatusOrder
import com.xbot.title.component.FavoriteButton
import com.xbot.title.component.PaneHeaderScope
import com.xbot.title.component.PlayButton
import com.xbot.title.component.PlayButtonState
import com.xbot.title.component.ReleaseStatusBanner
import com.xbot.title.component.playButtonState
import com.xbot.title.component.rememberPaneHeaderScope
import com.xbot.title.component.statusBanner
import org.jetbrains.compose.resources.stringResource

@Composable
context(scope: PaneHeaderScope)
internal fun HeaderPane(
    release: Release?,
    alternativeName: String?,
    playButton: PlayButtonState,
    isBlocked: Boolean,
    isFavorite: Boolean,
    collectionStatus: CollectionType?,
    statusBanner: ReleaseStatusBanner,
    onPlayClick: () -> Unit,
    onFavoriteToggle: () -> Unit,
    onCollectionStatusSelect: (CollectionType?) -> Unit,
    onExternalPlayerClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val horizontalPadding = PaddingValues(horizontal = 16.dp) +
        scope.contentPadding.only(WindowInsetsSides.Horizontal)

    Column(modifier = modifier) {
        LargeReleaseCard(
            modifier = Modifier.verticalParallax { scope.scrollOffset },
            contentModifier = Modifier.animateContentSize(),
            release = release,
            contentPadding = horizontalPadding
        ) { contentAlignment ->
            alternativeName?.let { name ->
                Text(
                    text = name.lines().joinToString(" "),
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = if (contentAlignment == Alignment.Start) {
                        TextAlign.Start
                    } else {
                        TextAlign.Center
                    },
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            PrimaryActions(
                playButton = playButton,
                isBlocked = isBlocked,
                isFavorite = isFavorite,
                favoritesCount = release?.favoritesCount ?: 0,
                onPlayClick = onPlayClick,
                onFavoriteToggle = onFavoriteToggle
            )
        }

        CollectionStatusGroup(
            modifier = Modifier.padding(top = 10.dp),
            selected = collectionStatus,
            onSelect = onCollectionStatusSelect,
            contentPadding = horizontalPadding
        )

        StatusBanner(
            modifier = Modifier
                .padding(horizontalPadding)
                .padding(top = 10.dp),
            banner = statusBanner,
            onExternalPlayerClick = onExternalPlayerClick
        )
    }
}

@Composable
internal fun PrimaryActions(
    playButton: PlayButtonState,
    isBlocked: Boolean,
    isFavorite: Boolean,
    favoritesCount: Int,
    onPlayClick: () -> Unit,
    onFavoriteToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth().height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PlayButton(
            modifier = Modifier.weight(1f),
            title = stringResource(playButton.title),
            subtitle = stringResource(playButton.subtitle),
            onClick = onPlayClick,
            progress = playButton.progress,
            enabled = !isBlocked
        )
        FavoriteButton(
            modifier = Modifier
                .fillMaxHeight()
                .aspectRatio(1f, matchHeightConstraintsFirst = true),
            checked = isFavorite,
            count = favoritesCount,
            onCheckedChange = { onFavoriteToggle() }
        )
    }
}

@Composable
internal fun StatusBanner(
    banner: ReleaseStatusBanner,
    onExternalPlayerClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (banner) {
        ReleaseStatusBanner.None -> Unit

        is ReleaseStatusBanner.Blocked -> {
            val colors = BannerCardDefaults.errorColors()
            BannerCard(
                modifier = modifier,
                icon = when (banner) {
                    is ReleaseStatusBanner.GeoBlocked -> AnilibertyIcons.PublicOff
                    is ReleaseStatusBanner.CopyrightBlocked -> AnilibertyIcons.Copyright
                },
                title = stringResource(banner.title),
                text = banner.description?.let { stringResource(it) },
                colors = colors,
                action = if (banner.hasExternalPlayer) {
                    {
                        ExternalPlayerButton(
                            colors = BannerCardDefaults.actionColors(colors),
                            onClick = onExternalPlayerClick
                        )
                    }
                } else {
                    null
                }
            )
        }

        is ReleaseStatusBanner.Notification -> BannerCard(
            modifier = modifier,
            icon = AnilibertyIcons.Error,
            text = stringResource(banner.text)
        )
    }
}

@Composable
private fun ExternalPlayerButton(
    colors: ButtonColors,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(onClick = onClick, modifier = modifier, colors = colors) {
        Icon(
            modifier = Modifier.size(ButtonDefaults.IconSize),
            imageVector = AnilibertyIcons.OpenInNew,
            contentDescription = null
        )
        Text(
            modifier = Modifier.padding(start = ButtonDefaults.IconSpacing),
            text = stringResource(Res.string.release_details_open_external_player)
        )
    }
}

@Composable
internal fun CollectionStatusGroup(
    selected: CollectionType?,
    onSelect: (CollectionType?) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues()
) {
    SingleChoiceConnectedButtonGroup(
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .padding(contentPadding),
        items = CollectionStatusOrder,
        selectedItem = selected
    ) { checked, status ->
        ConnectedToggleButton(
            checked = checked,
            onCheckedChange = { isChecked -> onSelect(if (isChecked) status else null) }
        ) {
            Icon(
                modifier = Modifier.size(ButtonDefaults.IconSize),
                imageVector = status.icon,
                contentDescription = null
            )
            Text(
                modifier = Modifier.padding(start = ButtonDefaults.IconSpacing),
                text = stringResource(status.stringRes)
            )
        }
    }
}

@AnilibertyPreview
@Composable
private fun HeaderPanePreview() {
    val state = TitleScreenState(details = AsyncResult.Success(createReleaseDetails()))
    with(rememberPaneHeaderScope()) {
        HeaderPane(
            release = state.release,
            alternativeName = state.releaseDetails?.alternativeName,
            playButton = state.playButtonState,
            isBlocked = state.isBlocked,
            isFavorite = state.isFavorite,
            collectionStatus = state.collectionStatus,
            statusBanner = state.statusBanner,
            onPlayClick = {},
            onFavoriteToggle = {},
            onCollectionStatusSelect = {},
            onExternalPlayerClick = {}
        )
    }
}

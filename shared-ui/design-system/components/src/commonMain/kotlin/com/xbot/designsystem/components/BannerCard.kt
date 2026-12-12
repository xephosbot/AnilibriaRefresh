package com.xbot.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.xbot.designsystem.icons.AnilibertyIcons
import com.xbot.designsystem.icons.Error
import com.xbot.designsystem.icons.OpenInNew
import com.xbot.designsystem.icons.PublicOff
import com.xbot.designsystem.utils.AnilibertyPreview

@Composable
fun BannerCard(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    title: String? = null,
    text: String? = null,
    colors: BannerCardColors = BannerCardDefaults.colors(),
    action: (@Composable () -> Unit)? = null
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = colors.containerColor,
            contentColor = colors.contentColor
        )
    ) {
        Row(
            modifier = Modifier.padding(BannerCardDefaults.ContentPadding),
            horizontalArrangement = Arrangement.spacedBy(BannerCardDefaults.IconSpacing),
            verticalAlignment = if (title == null && action == null) {
                Alignment.CenterVertically
            } else {
                Alignment.Top
            }
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = colors.iconColor)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(BannerCardDefaults.TextSpacing)
            ) {
                title?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                text?.let { Text(text = it, style = MaterialTheme.typography.bodyMedium) }
                action?.let {
                    Row(modifier = Modifier.padding(top = BannerCardDefaults.ActionSpacing)) {
                        it()
                    }
                }
            }
        }
    }
}

@Immutable
class BannerCardColors(val containerColor: Color, val contentColor: Color, val iconColor: Color) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is BannerCardColors) return false
        return containerColor == other.containerColor &&
            contentColor == other.contentColor &&
            iconColor == other.iconColor
    }

    override fun hashCode(): Int {
        var result = containerColor.hashCode()
        result = 31 * result + contentColor.hashCode()
        result = 31 * result + iconColor.hashCode()
        return result
    }
}

object BannerCardDefaults {
    internal val ContentPadding = 16.dp
    internal val IconSpacing = 12.dp
    internal val TextSpacing = 2.dp
    internal val ActionSpacing = 8.dp

    @Composable
    fun colors(
        containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor: Color = MaterialTheme.colorScheme.onSurface,
        iconColor: Color = MaterialTheme.colorScheme.primary
    ): BannerCardColors = BannerCardColors(containerColor, contentColor, iconColor)

    @Composable
    fun errorColors(): BannerCardColors = colors(
        containerColor = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        iconColor = MaterialTheme.colorScheme.onErrorContainer
    )

    @Composable
    fun actionColors(colors: BannerCardColors): ButtonColors = ButtonDefaults.buttonColors(
        containerColor = colors.contentColor,
        contentColor = colors.containerColor
    )
}

@AnilibertyPreview
@Composable
private fun BannerCardPreview() {
    val colors = BannerCardDefaults.errorColors()
    BannerCard(
        icon = AnilibertyIcons.PublicOff,
        title = "Серии недоступны в вашем регионе",
        text = "Правообладатель ограничил показ. Смотреть можно во внешнем плеере.",
        colors = colors,
        action = {
            Button(onClick = {}, colors = BannerCardDefaults.actionColors(colors)) {
                Icon(
                    modifier = Modifier.size(ButtonDefaults.IconSize),
                    imageVector = AnilibertyIcons.OpenInNew,
                    contentDescription = null
                )
                Text(
                    modifier = Modifier.padding(start = ButtonDefaults.IconSpacing),
                    text = "Открыть внешний плеер"
                )
            }
        }
    )
}

@AnilibertyPreview
@Composable
private fun BannerCardInfoPreview() {
    BannerCard(
        icon = AnilibertyIcons.Error,
        text = "Серии выходят по воскресеньям"
    )
}

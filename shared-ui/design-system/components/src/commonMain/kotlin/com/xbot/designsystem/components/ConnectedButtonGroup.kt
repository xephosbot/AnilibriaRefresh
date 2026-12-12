package com.xbot.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalToggleButton
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.xbot.designsystem.utils.AnilibertyPreview

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun <T> SingleChoiceConnectedButtonGroup(
    items: List<T>,
    selectedItem: T?,
    modifier: Modifier = Modifier,
    spacing: Dp = ButtonGroupDefaults.ConnectedSpaceBetween,
    itemContent: @Composable ConnectedButtonGroupScope.(selected: Boolean, item: T) -> Unit
) {
    Row(
        modifier = modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEachIndexed { index, item ->
            val scope = ConnectedButtonGroupScopeImpl(
                rowScope = this,
                shapes = connectedButtonShapes(index = index, count = items.size)
            )
            scope.itemContent(item == selectedItem, item)
        }
    }
}

@Stable
interface ConnectedButtonGroupScope : RowScope {
    val shapes: ToggleButtonShapes
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ConnectedButtonGroupScope.ConnectedToggleButton(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = ButtonDefaults.MinHeight,
    contentPadding: PaddingValues = ButtonDefaults.contentPaddingFor(height),
    content: @Composable RowScope.() -> Unit
) {
    FilledTonalToggleButton(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier.heightIn(min = height),
        enabled = enabled,
        shapes = shapes,
        contentPadding = contentPadding,
        content = content
    )
}

private class ConnectedButtonGroupScopeImpl(
    rowScope: RowScope,
    override val shapes: ToggleButtonShapes
) : ConnectedButtonGroupScope,
    RowScope by rowScope

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun connectedButtonShapes(index: Int, count: Int): ToggleButtonShapes = when (index) {
    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
    count - 1 -> ButtonGroupDefaults.connectedTrailingButtonShapes()
    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@AnilibertyPreview
@Composable
private fun SingleChoiceConnectedButtonGroupPreview() {
    val items = listOf("Item 1", "Item 2", "Item 3")
    var selectedItem by remember { mutableStateOf(items[0]) }

    SingleChoiceConnectedButtonGroup(
        items = items,
        selectedItem = selectedItem
    ) { selected, item ->
        ConnectedToggleButton(
            checked = selected,
            onCheckedChange = { selectedItem = item },
            height = ButtonDefaults.ExtraSmallContainerHeight
        ) {
            Text(text = item)
        }
    }
}

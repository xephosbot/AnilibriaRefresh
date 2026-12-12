package com.xbot.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.uikit.LocalUIViewController
import platform.UIKit.UIActivityViewController
import platform.UIKit.popoverPresentationController

@Composable
actual fun rememberTextSharer(): TextSharer {
    val viewController = LocalUIViewController.current
    return remember(viewController) {
        TextSharer { text ->
            val activityController = UIActivityViewController(
                activityItems = listOf(text),
                applicationActivities = null
            )
            // iPad presents the sheet as a popover, which crashes without an anchor
            activityController.popoverPresentationController?.sourceView = viewController.view
            viewController.presentViewController(
                activityController,
                animated = true,
                completion = null
            )
        }
    }
}

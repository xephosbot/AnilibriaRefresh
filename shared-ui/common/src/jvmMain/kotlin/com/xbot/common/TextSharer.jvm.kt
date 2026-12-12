package com.xbot.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalClipboard
import kotlinx.coroutines.launch

@Composable
actual fun rememberTextSharer(): TextSharer {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    return remember(clipboard, scope) {
        TextSharer { text -> scope.launch { clipboard.copyText(text) } }
    }
}

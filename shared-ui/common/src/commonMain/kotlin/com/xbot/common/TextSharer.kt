package com.xbot.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable

@Stable
fun interface TextSharer {
    fun share(text: String)
}

@Composable
expect fun rememberTextSharer(): TextSharer

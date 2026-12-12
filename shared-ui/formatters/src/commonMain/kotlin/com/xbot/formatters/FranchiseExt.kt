package com.xbot.formatters

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.intl.Locale
import com.xbot.domain.models.Franchise
import com.xbot.localization.LocalAppLanguage

@Composable
fun Franchise.localizedName(): String {
    val locale = Locale(LocalAppLanguage.current)
    return localizedName(locale)
}

fun Franchise.localizedName(locale: Locale): String = when (locale.language) {
    "ru" -> name
    else -> englishName
}

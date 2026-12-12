package com.xbot.aniliberty.convention

import io.kotzilla.gradle.ext.KotzillaExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

// Workaround: Kotzilla 3.0.1: its compiler plugin breaks Kotlin 2.5; it hooks in when Compose does.
internal fun Project.configureKotzilla() {
    val composeCompiler = libs.plugins.compose.compiler.get().pluginId
    check(!pluginManager.hasPlugin(composeCompiler)) {
        "$path: apply ${libs.plugins.kotzilla.get().pluginId} before $composeCompiler"
    }
    extensions.configure<KotzillaExtension> {
        composeInstrumentation.set(false)
    }
}

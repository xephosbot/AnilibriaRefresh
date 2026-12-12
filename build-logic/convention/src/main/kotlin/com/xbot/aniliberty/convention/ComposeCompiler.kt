package com.xbot.aniliberty.convention

import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.compose.compiler.gradle.ComposeCompilerGradlePluginExtension

internal fun Project.configureComposeCompiler() {
    val reportsDir = providers.gradleProperty("compose.compiler.reports")
        .filter { it.toBoolean() }
        .flatMap { layout.buildDirectory.dir("compose_compiler") }
    extensions.configure<ComposeCompilerGradlePluginExtension> {
        reportsDestination.set(reportsDir)
        metricsDestination.set(reportsDir)
    }
}

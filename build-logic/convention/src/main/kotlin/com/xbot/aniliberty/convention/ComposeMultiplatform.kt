package com.xbot.aniliberty.convention

import org.gradle.api.Project
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

internal fun Project.configureComposeMultiplatform(kotlin: KotlinMultiplatformExtension) {
    kotlin.sourceSets.named("commonMain") {
        dependencies {
            implementation(libs.compose.preview)
        }
    }
    androidRuntimeClasspath(libs.compose.ui.tooling)
}

package com.xbot.aniliberty.convention

import org.gradle.api.Project
import org.gradle.kotlin.dsl.getByType
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

internal fun Project.configureKotlinMultiplatform() {
    val kotlin = extensions.getByType<KotlinMultiplatformExtension>()
    configureKotlin(kotlin)
    kotlin.compilerOptions.optIn.add("kotlin.experimental.ExperimentalObjCRefinement")
    kotlin.applyAnilibertyHierarchy()
    kotlin.sourceSets.named("commonTest") {
        dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
        }
    }
    withPlugin(libs.plugins.android.multiplatform.library) { configureAndroidLibrary(kotlin) }
    withPlugin(libs.plugins.compose.multiplatform) { configureComposeMultiplatform(kotlin) }
    withPlugin(libs.plugins.compose.compiler) { configureComposeCompiler() }
    withPlugin(libs.plugins.kotzilla) { configureKotzilla() }
}

@OptIn(ExperimentalKotlinGradlePluginApi::class)
private fun KotlinMultiplatformExtension.applyAnilibertyHierarchy() {
    applyDefaultHierarchyTemplate {
        common {
            group("nonAndroid") {
                withJvm()
                group("native")
            }
        }
    }
}

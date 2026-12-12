package com.xbot.aniliberty.convention

import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

internal fun Project.configureKotlinJvm() {
    configureKotlin(extensions.getByType<KotlinJvmProjectExtension>())
    dependencies {
        testImplementation(libs.kotlin.test)
    }
    withPlugin(libs.plugins.compose.compiler) { configureComposeCompiler() }
}

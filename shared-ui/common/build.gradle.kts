import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi

plugins {
    alias(libs.plugins.android.multiplatform.library)
    alias(libs.plugins.aniliberty.kotlin.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.compose.multiplatform)
}

kotlin {
    android {}
    iosArm64()
    iosSimulatorArm64()
    jvm()

    @OptIn(ExperimentalKotlinGradlePluginApi::class)
    dependencies {
        api(projects.shared.core.domain)
        api(projects.sharedUi.navigation.api)
        implementation(libs.compose.foundation)
        implementation(libs.lifecycle.runtime.compose)
        implementation(libs.kotlinx.serialization.core)
        implementation(libs.koin.core)
    }
}

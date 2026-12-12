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
        api(libs.compose.resources)
        api(libs.navigation3.runtime)
        api(libs.lifecycle.viewmodel.compose)
        api(libs.lifecycle.viewmodel.navigation3)
        implementation(libs.compose.runtime)
        implementation(libs.compose.ui)
    }
}

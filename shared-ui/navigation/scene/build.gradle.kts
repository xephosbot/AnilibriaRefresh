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
        api(libs.navigation3.runtime)
        api(libs.navigation3.ui)
        api(libs.lifecycle.viewmodel.compose)
        api(libs.declarative.snackbar.compose)
        implementation(projects.sharedUi.resource)
        implementation(libs.compose.runtime)
        implementation(libs.compose.ui)
        implementation(libs.compose.material3)
    }
}

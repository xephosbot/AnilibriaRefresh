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
        api(projects.sharedUi.navigation.api)
        implementation(projects.sharedUi.feature.home.api)
        implementation(projects.sharedUi.feature.favorite.api)
        implementation(projects.sharedUi.feature.preference.api)
        implementation(projects.sharedUi.feature.search.api)
        implementation(projects.sharedUi.feature.login.api)
        implementation(projects.sharedUi.feature.title.api)
        implementation(libs.navigation3.ui)
        implementation(libs.kermit)
        implementation(libs.kotlinx.serialization.core)
    }
}

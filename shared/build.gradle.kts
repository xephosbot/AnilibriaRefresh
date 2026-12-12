import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi

plugins {
    alias(libs.plugins.android.multiplatform.library)
    alias(libs.plugins.aniliberty.kotlin.multiplatform)
}

kotlin {
    android {}

    iosArm64()
    iosSimulatorArm64()

    jvm()

    @OptIn(ExperimentalKotlinGradlePluginApi::class)
    dependencies {
        api(projects.shared.common)
        api(projects.shared.core.domain)
        api(projects.shared.core.network)
        api(projects.shared.core.data)
        api(projects.shared.state.home)
        api(projects.shared.state.login)
        api(projects.shared.state.player)
        api(projects.shared.state.preference)
        api(projects.shared.state.search)
        api(projects.shared.state.title)
    }
}

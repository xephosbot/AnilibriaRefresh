plugins {
    alias(libs.plugins.android.multiplatform.library)
    alias(libs.plugins.aniliberty.kotlin.multiplatform)
    alias(libs.plugins.kotzilla)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.koin.compiler)
}

kotlin {
    android {}
    iosArm64()
    iosSimulatorArm64()
    jvm()

    sourceSets.commonMain.dependencies {
        implementation(projects.shared.common)
        implementation(projects.shared.state.home)
        implementation(projects.shared.core.testFixtures)
        implementation(projects.sharedUi.common)
        implementation(projects.sharedUi.designSystem.icons)
        implementation(projects.sharedUi.designSystem.components)
        implementation(projects.sharedUi.navigation.scene)
        implementation(projects.sharedUi.feature.home.api)
        implementation(projects.sharedUi.feature.player.api)
        implementation(projects.sharedUi.feature.title.api)
        implementation(projects.sharedUi.feature.login.api)
        implementation(libs.compose.foundation)
        implementation(libs.navigation3.ui)
        implementation(libs.lifecycle.viewmodel.compose)
        implementation(libs.lifecycle.runtime.compose)
        implementation(libs.kotlinx.datetime)
        implementation(libs.kotlinx.serialization.core)
        implementation(libs.arrow.core)
        implementation(libs.orbitmvi.compose)
        implementation(libs.koin.compose)
        implementation(libs.koin.compose.viewmodel)
        implementation(libs.koin.compose.navigation3)
        implementation(libs.koin.annotations)
        implementation(libs.kotzilla.sdk.compose)
    }
}

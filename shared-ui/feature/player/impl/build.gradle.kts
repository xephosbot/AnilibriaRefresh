plugins {
    alias(libs.plugins.android.multiplatform.library)
    alias(libs.plugins.aniliberty.kotlin.multiplatform)
    alias(libs.plugins.kotzilla)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.koin.compiler)
}

kotlin {
    android {
        androidResources {
            enable = true
        }
    }
    iosArm64()
    iosSimulatorArm64()
    jvm()

    sourceSets.commonMain.dependencies {
        implementation(projects.shared.common)
        implementation(projects.shared.state.player)
        implementation(projects.shared.core.testFixtures)
        implementation(projects.sharedUi.common)
        implementation(projects.sharedUi.designSystem.icons)
        implementation(projects.sharedUi.designSystem.components)
        implementation(projects.sharedUi.navigation.scene)
        implementation(projects.sharedUi.feature.player.api)
        implementation(libs.compose.foundation)
        implementation(libs.navigation3.ui)
        implementation(libs.lifecycle.viewmodel.compose)
        implementation(libs.lifecycle.runtime.compose)
        implementation(libs.kotlinx.datetime)
        implementation(libs.kotlinx.serialization.core)
        implementation(libs.kotlinx.atomicfu)
        implementation(libs.arrow.core)
        implementation(libs.orbitmvi.compose)
        implementation(libs.koin.compose)
        implementation(libs.koin.compose.viewmodel)
        implementation(libs.koin.compose.navigation3)
        implementation(libs.koin.annotations)
        implementation(libs.kermit)
        implementation(libs.videoplayer.compose)
        implementation(libs.kotzilla.sdk.compose)
    }

    sourceSets {
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.core.pip)
            implementation(libs.androidx.media3.common.ktx)
            implementation(libs.androidx.media3.exoplayer)
            implementation(libs.androidx.media3.exoplayer.hls)
        }
    }
}

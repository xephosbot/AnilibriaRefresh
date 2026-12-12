import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi

plugins {
    alias(libs.plugins.android.multiplatform.library)
    alias(libs.plugins.aniliberty.kotlin.multiplatform)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.kotlin.ksp)
    alias(libs.plugins.ktorfit)
    alias(libs.plugins.koin.compiler)
}

kotlin {
    android {
        withHostTest {}
    }
    iosArm64()
    iosSimulatorArm64()
    jvm()

    @OptIn(ExperimentalKotlinGradlePluginApi::class)
    dependencies {
        api(projects.shared.common)
        implementation(libs.ktor.client.core)
        implementation(libs.ktor.client.content.negotiation)
        implementation(libs.ktor.client.encoding)
        implementation(libs.ktor.client.logging)
        api(libs.ktor.client.auth)
        implementation(libs.ktorfit.lib.light)
        implementation(libs.ktor.serialization.kotlinx.json)
        implementation(libs.kotlinx.atomicfu)
        implementation(libs.kotlinx.serialization.json)
        implementation(libs.arrow.core)
        implementation(libs.cryptography.core)
        implementation(libs.cryptography.provider.optimal)
        implementation(libs.koin.core)
        implementation(libs.koin.annotations)
        implementation(libs.kermit)
    }

    sourceSets {
        commonTest.dependencies {
            implementation(libs.ktor.client.mock)
        }
        androidMain.dependencies {
            implementation(libs.androidx.annotation)
            implementation(libs.ktor.client.okhttp)
        }
        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
        }
        jvmMain.dependencies {
            implementation(libs.ktor.client.cio)
        }
    }
}

// Workaround: Ktorfit 2.7.5: its compiler plugin targets Kotlin 2.4 and only serves `create<T>()`.
ktorfit {
    compilerPluginVersion = "-"
}

import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi

plugins {
    alias(libs.plugins.android.multiplatform.library)
    alias(libs.plugins.aniliberty.kotlin.multiplatform)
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
        api(projects.shared.core.domain)
        implementation(projects.shared.core.network)
        implementation(projects.shared.common)
        // TODO: временно api вместо implementation — compileSafety не резолвит тип
        //  биндинга, если его нет на classpath точки сборки графа (:shared-ui)
        api(libs.androidx.datastore.core)
        api(libs.androidx.datastore.preferences)
        implementation(libs.androidx.paging.core)
        implementation(libs.kotlinx.coroutines.core)
        implementation(libs.kotlinx.datetime)
        implementation(libs.ktor.client.auth)
        implementation(libs.arrow.core)
        implementation(libs.kermit)
        implementation(libs.koin.core)
        implementation(libs.koin.annotations)
    }

    sourceSets {
        androidMain.dependencies {
            implementation(libs.koin.android)
            implementation(libs.androidx.datastore.tink)
            implementation(libs.tink.android)
        }
        jvmMain.dependencies {
            implementation(libs.java.keyring)
        }
    }
}

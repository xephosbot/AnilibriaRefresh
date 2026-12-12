package com.xbot.aniliberty.convention

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.Project
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

internal fun Project.configureAndroidLibrary(kotlin: KotlinMultiplatformExtension) {
    val namespace = "com.xbot" + path.replace("-", "").replace(':', '.')
    kotlin.targets.withType<KotlinMultiplatformAndroidLibraryTarget>().configureEach {
        this.namespace = namespace
        compileSdk {
            version = release(libs.versions.android.compilesdk.get().toInt()) {
                minorApiLevel = libs.versions.android.compilesdkminor.get().toInt()
            }
        }
        minSdk {
            version = release(libs.versions.android.minsdk.get().toInt())
        }
    }
}

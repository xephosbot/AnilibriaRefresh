package com.xbot.aniliberty.convention

import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension

internal fun Project.configureAndroidApplication() {
    extensions.configure<ApplicationExtension> {
        compileSdk {
            version = release(libs.versions.android.compilesdk.get().toInt()) {
                minorApiLevel = libs.versions.android.compilesdkminor.get().toInt()
            }
        }
        defaultConfig {
            minSdk {
                version = release(libs.versions.android.minsdk.get().toInt())
            }
            targetSdk {
                version = release(libs.versions.android.targetsdk.get().toInt())
            }
        }
        compileOptions {
            sourceCompatibility = JavaVersion.toVersion(ANILIBERTY_JDK)
            targetCompatibility = JavaVersion.toVersion(ANILIBERTY_JDK)
        }
    }
    configureKotlin(extensions.getByName("kotlin") as KotlinProjectExtension)
    withPlugin(libs.plugins.compose.compiler) {
        configureComposeCompiler()
        dependencies {
            debugImplementation(libs.compose.ui.tooling)
        }
    }
    withPlugin(libs.plugins.kotzilla) { configureKotzilla() }
}

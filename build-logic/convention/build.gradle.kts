import org.gradle.initialization.DependenciesAccessors
import org.gradle.kotlin.dsl.support.serviceOf

plugins {
    `kotlin-dsl`
}

// Workaround: compileOnly, so the root's `apply false` pins plugin versions for modules' `alias`.
dependencies {
    compileOnly(libs.kotlin.gradle.plugin)
    compileOnly(libs.compose.compiler.gradle.plugin)
    compileOnly(libs.android.gradle.plugin)
    compileOnly(libs.compose.gradle.plugin)
    compileOnly(libs.detekt.gradle.plugin)
    compileOnly(libs.kotzilla.gradle.plugin)
    // Workaround: the catalog's generated accessors, so plugins read `libs` as build scripts do.
    gradle.serviceOf<DependenciesAccessors>().classes.asFiles.forEach {
        compileOnly(files(it.absolutePath))
    }
}

tasks.validatePlugins {
    enableStricterValidation = true
}

gradlePlugin {
    plugins {
        register("kotlinMultiplatform") {
            id = libs.plugins.aniliberty.kotlin.multiplatform.get().pluginId
            implementationClass = "KotlinMultiplatformConventionPlugin"
        }
        register("kotlinJvm") {
            id = libs.plugins.aniliberty.kotlin.jvm.get().pluginId
            implementationClass = "KotlinJvmConventionPlugin"
        }
        register("androidApplication") {
            id = libs.plugins.aniliberty.android.application.get().pluginId
            implementationClass = "AndroidApplicationConventionPlugin"
        }
        register("lint") {
            id = libs.plugins.aniliberty.lint.get().pluginId
            implementationClass = "LintConventionPlugin"
        }
    }
}

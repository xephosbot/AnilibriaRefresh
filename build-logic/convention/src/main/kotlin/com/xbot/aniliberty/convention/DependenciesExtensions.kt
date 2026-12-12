package com.xbot.aniliberty.convention

import org.gradle.api.Project
import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.DependencyHandlerScope

internal fun DependencyHandlerScope.testImplementation(
    dependency: Provider<MinimalExternalModuleDependency>
) {
    add("testImplementation", dependency)
}

internal fun DependencyHandlerScope.debugImplementation(
    dependency: Provider<MinimalExternalModuleDependency>
) {
    add("debugImplementation", dependency)
}

internal fun DependencyHandlerScope.detektPlugins(
    dependency: Provider<MinimalExternalModuleDependency>
) {
    add("detektPlugins", dependency)
}

internal fun Project.androidRuntimeClasspath(
    dependency: Provider<MinimalExternalModuleDependency>
) {
    configurations.named {
        it == "androidRuntimeClasspath"
    }.configureEach { dependencies.addLater(dependency) }
}

package com.xbot.aniliberty.convention

import org.gradle.accessors.dm.LibrariesForLibs
import org.gradle.api.Project
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.getByType
import org.gradle.plugin.use.PluginDependency

internal val Project.libs: LibrariesForLibs
    get() = extensions.getByType<LibrariesForLibs>()

internal fun Project.applyPlugin(plugin: Provider<PluginDependency>) {
    pluginManager.apply(plugin.get().pluginId)
}

internal fun Project.withPlugin(plugin: Provider<PluginDependency>, action: () -> Unit) {
    pluginManager.withPlugin(plugin.get().pluginId) { action() }
}

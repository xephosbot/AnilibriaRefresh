package com.xbot.aniliberty.convention

import dev.detekt.gradle.extensions.DetektExtension
import org.gradle.api.Project
import org.gradle.api.attributes.Bundling
import org.gradle.api.attributes.Category
import org.gradle.api.attributes.Usage
import org.gradle.api.file.ConfigurableFileTree
import org.gradle.api.plugins.JvmToolchainsPlugin
import org.gradle.api.tasks.JavaExec
import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.gradle.jvm.toolchain.JavaToolchainService
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.named
import org.gradle.kotlin.dsl.register
import org.gradle.language.base.plugins.LifecycleBasePlugin

private val IGNORED_DIRS = listOf("**/build/**", "**/.gradle/**", "**/.kotlin/**", "**/.claude/**")
private val KTLINT_TARGETS = listOf("**/src/**/*.kt", "**/*.kts") + IGNORED_DIRS.map { "!$it" }

internal fun Project.configureDetekt() {
    dependencies {
        detektPlugins(libs.detekt.rules.compose)
    }
    extensions.configure<DetektExtension> {
        buildUponDefaultConfig.set(true)
        config.setFrom(file("config/detekt/detekt.yml"))
        basePath.set(projectDir)
        baseline.set(file("config/detekt/baseline.xml"))
        parallel.set(true)
        source.setFrom(sourceTree("**/src/**/*.kt"))
    }
}

// Workaround: Spotless 8.12 can't run ktlint 2 (diffplug/spotless#3207), so its CLI runs instead.
internal fun Project.configureKtlint() {
    val ktlint = configurations.dependencyScope("ktlint")
    val ktlintClasspath = configurations.resolvable("ktlintClasspath") {
        extendsFrom(ktlint.get())
        attributes {
            attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME))
            attribute(Category.CATEGORY_ATTRIBUTE, objects.named(Category.LIBRARY))
            attribute(Bundling.BUNDLING_ATTRIBUTE, objects.named(Bundling.SHADOWED))
        }
    }
    dependencies.addProvider(ktlint.name, libs.ktlint.cli)
    pluginManager.apply(JvmToolchainsPlugin::class.java)
    val launcher = extensions.getByType<JavaToolchainService>().launcherFor {
        languageVersion.set(JavaLanguageVersion.of(ANILIBERTY_JDK))
    }
    val ktlintCheck = tasks.register<JavaExec>("ktlintCheck") {
        group = LifecycleBasePlugin.VERIFICATION_GROUP
        description = "Checks Kotlin sources and build scripts with ktlint."
        classpath = ktlintClasspath.get()
        mainClass.set("io.github.ktlint.core.Main")
        javaLauncher.set(launcher)
        args(listOf("--relative") + KTLINT_TARGETS)
    }
    tasks.register<JavaExec>("ktlintFormat") {
        group = LifecycleBasePlugin.VERIFICATION_GROUP
        description = "Formats Kotlin sources and build scripts with ktlint."
        classpath = ktlintClasspath.get()
        mainClass.set("io.github.ktlint.core.Main")
        javaLauncher.set(launcher)
        args(listOf("--relative", "--format") + KTLINT_TARGETS)
    }
    tasks.named { it == LifecycleBasePlugin.CHECK_TASK_NAME }.configureEach {
        dependsOn(ktlintCheck)
    }
}

private fun Project.sourceTree(pattern: String): ConfigurableFileTree = fileTree(projectDir) {
    include(pattern)
    exclude(IGNORED_DIRS)
}

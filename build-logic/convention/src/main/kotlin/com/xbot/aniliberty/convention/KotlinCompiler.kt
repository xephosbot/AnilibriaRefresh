package com.xbot.aniliberty.convention

import org.gradle.api.Project
import org.jetbrains.kotlin.gradle.dsl.HasConfigurableKotlinCompilerOptions
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension

internal const val ANILIBERTY_JDK = 21

private val ANILIBERTY_COMPILER_ARGS = listOf(
    "-Xcollection-literals",
    "-Xcontext-sensitive-resolution",
    "-Xexplicit-context-arguments",
    "-Xexpect-actual-classes",
    "-Xname-based-destructuring=name-mismatch"
)

internal fun Project.configureKotlin(kotlin: KotlinProjectExtension) {
    kotlin.jvmToolchain(ANILIBERTY_JDK)
    (kotlin as HasConfigurableKotlinCompilerOptions<*>).compilerOptions.freeCompilerArgs.addAll(
        ANILIBERTY_COMPILER_ARGS
    )
}

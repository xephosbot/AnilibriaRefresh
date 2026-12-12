import org.jetbrains.compose.desktop.application.dsl.AotMode
import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.compose.desktop.application.tasks.AbstractJPackageTask

plugins {
    alias(libs.plugins.aniliberty.kotlin.jvm)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.compose.multiplatform)
}

dependencies {
    implementation(projects.sharedUi)
    implementation(projects.sharedUi.navigation.api)
    implementation(libs.compose.runtime)
    implementation(libs.compose.ui)
    implementation(libs.kotlinx.coroutines.swing)
    implementation(libs.koin.core)
    implementation(libs.slf4j)
}

// Workaround: composemediaplayer 0.11.4 publishes kotlinx-coroutines-test as a runtime dependency.
configurations.runtimeClasspath {
    exclude(group = "org.jetbrains.kotlinx", module = "kotlinx-coroutines-test")
    exclude(group = "org.jetbrains.kotlinx", module = "kotlinx-coroutines-test-jvm")
}

val desktopRuntime = javaToolchains.launcherFor {
    languageVersion = JavaLanguageVersion.of(25)
    vendor = JvmVendorSpec.JETBRAINS
}

compose.desktop {
    application {
        mainClass = "MainKt"
        // AOT needs JDK 25, the libraries stay on the build's JDK 21.
        javaHome = desktopRuntime.get().metadata.installationPath.asFile.absolutePath
        jvmArgs += listOf(
            "--enable-native-access=ALL-UNNAMED",
            "-XX:+UseCompactObjectHeaders",
            "-Dskiko.rendering.macos.metalSynchronousLiveResize=true",
            "-Dskiko.rendering.windows.direct3DSynchronousLiveResize=true"
        )

        buildTypes.release {
            proguard {
                version = libs.versions.proguard
                obfuscate = true
                optimize = true
                joinOutputJars = true
                configurationFiles.from(project.file("compose-desktop.pro"))
            }
            aot {
                mode = AotMode.AotPrebuild
            }
        }

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "Aniliberty Refresh"
            packageVersion = "1.0.0"
            modules("jdk.security.auth", "java.instrument", "java.management", "jdk.unsupported")

            macOS {
                bundleID = "com.xbot.aniliberty"
                dockName = "Aniliberty"
                iconFile.set(project.file("src/main/resources/icons/AppIcon.icns"))
                jvmArgs("-Dapple.awt.application.appearance=system")
            }
            windows {
                upgradeUuid = "7f0323f1-8f05-44b4-9884-33dbc7aff7af"
                iconFile.set(project.file("src/main/resources/icons/AppIcon.ico"))
            }
            linux {
                iconFile.set(project.file("src/main/resources/icons/AppIcon.png"))
            }
        }
    }
}

// Workaround: ProGuard 7.10 doesn't create the directory of compose-desktop.pro's -printmapping.
tasks.matching { it.name == "proguardReleaseJars" }.configureEach {
    val mapping = layout.buildDirectory.file("proguard/mapping.txt")
    outputs.file(mapping)
    doFirst { mapping.get().asFile.parentFile.mkdirs() }
}

val generateAssetsCar = tasks.register<Exec>("generateAssetsCar") {
    group = "build"
    description = "Generate Assets.car for macOS"

    val scriptPath = rootProject.file("actool")
    val iconPath = project.file("src/main/resources/icons/AppIcon.icon")
    val outputPath = project.file("src/main/resources/icons")

    commandLine(
        "bash",
        scriptPath.absolutePath,
        iconPath.absolutePath,
        outputPath.absolutePath,
        "AppIcon"
    )

    inputs.dir(iconPath)
    outputs.file(outputPath.resolve("Assets.car"))

    onlyIf { System.getProperty("os.name").contains("Mac") }
}

if (System.getProperty("os.name").contains("Mac")) {
    project.afterEvaluate {
        listOf(
            "createDistributableImpl",
            "createReleaseDistributableImpl"
        ).forEach { name ->
            tasks.named<AbstractJPackageTask>(name) {
                configureMacOSPackageTask(
                    packageName = packageName,
                    iconFile = iconFile,
                    destinationDir = destinationDir,
                    replaceIconFile = true
                )
            }
        }
    }
}

fun Task.configureMacOSPackageTask(
    packageName: Property<String>,
    iconFile: RegularFileProperty,
    destinationDir: DirectoryProperty,
    replaceIconFile: Boolean = false
) {
    val assetsCarFile = project.file("src/main/resources/icons/Assets.car")
    inputs.file(assetsCarFile)

    doLast {
        val appContentDir = destinationDir.get().asFile
            .resolve("${packageName.get()}.app")
            .resolve("Contents")
        val bundleResourceDir = appContentDir.resolve("Resources")
        val infoListFile = appContentDir.resolve("Info.plist")

        val infoListFileContent = infoListFile.readText()
        if (!infoListFileContent.contains("CFBundleIconName")) {
            infoListFile.writeText(
                infoListFileContent.replace(
                    "<key>CFBundleIconFile</key>",
                    """
                        <key>CFBundleIconName</key>
                        <string>${iconFile.get().asFile.nameWithoutExtension}</string>
                        <key>CFBundleIconFile</key>
                    """.trimIndent()
                )
            )
        }
        assetsCarFile.copyTo(
            target = bundleResourceDir.resolve(assetsCarFile.name),
            overwrite = true
        )
        if (replaceIconFile) {
            val oldIconFile = bundleResourceDir.resolve("${packageName.get()}.icns")
            oldIconFile.renameTo(bundleResourceDir.resolve(iconFile.get().asFile.name))
        }
    }
}

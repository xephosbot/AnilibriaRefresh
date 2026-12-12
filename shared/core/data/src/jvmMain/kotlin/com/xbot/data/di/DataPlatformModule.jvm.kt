package com.xbot.data.di

import com.xbot.data.datasource.KeyringTokenStore
import com.xbot.data.datasource.SecureTokenStore
import java.io.File
import okio.Path.Companion.toOkioPath
import org.koin.core.annotation.Module
import org.koin.core.annotation.Singleton
import org.koin.core.scope.Scope

@Module
actual class DataPlatformModule {

    @Singleton
    internal actual fun provideDataStoreDir(scope: Scope): DataStoreDirWrapper =
        DataStoreDirWrapper(appDataDir().toOkioPath())

    @Singleton
    internal actual fun provideSecureTokenStore(scope: Scope): SecureTokenStore =
        KeyringTokenStore()
}

private fun appDataDir(): File {
    val os = System.getProperty("os.name").lowercase()
    val home = File(System.getProperty("user.home"))
    val base = when {
        "mac" in os -> home.resolve("Library/Application Support")
        "win" in os -> System.getenv("APPDATA")?.let(::File) ?: home.resolve("AppData/Roaming")
        else -> System.getenv("XDG_DATA_HOME")?.let(::File) ?: home.resolve(".local/share")
    }
    return base.resolve(APP_DIR_NAME).also { val _ = it.mkdirs() }
}

private const val APP_DIR_NAME = "AnilibertyRefresh"

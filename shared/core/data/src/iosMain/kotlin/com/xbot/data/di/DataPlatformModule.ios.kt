package com.xbot.data.di

import com.xbot.data.datasource.KeychainTokenStore
import com.xbot.data.datasource.SecureTokenStore
import kotlinx.cinterop.ExperimentalForeignApi
import okio.Path.Companion.toPath
import org.koin.core.annotation.Module
import org.koin.core.annotation.Singleton
import org.koin.core.scope.Scope
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

@Module
actual class DataPlatformModule {

    @Singleton
    internal actual fun provideDataStoreDir(scope: Scope): DataStoreDirWrapper {
        @OptIn(ExperimentalForeignApi::class)
        val directory = NSFileManager.defaultManager.URLForDirectory(
            directory = NSApplicationSupportDirectory,
            inDomain = NSUserDomainMask,
            appropriateForURL = null,
            create = true,
            error = null
        )
        val path = requireNotNull(directory?.path) { "Application Support is unavailable" }
        return DataStoreDirWrapper(path.toPath())
    }

    @Singleton
    internal actual fun provideSecureTokenStore(scope: Scope): SecureTokenStore =
        KeychainTokenStore()
}

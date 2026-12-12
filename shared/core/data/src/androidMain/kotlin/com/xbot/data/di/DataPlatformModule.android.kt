package com.xbot.data.di

import com.xbot.data.datasource.EncryptedTokenStore
import com.xbot.data.datasource.SecureTokenStore
import okio.Path.Companion.toOkioPath
import org.koin.android.ext.koin.androidContext
import org.koin.core.annotation.Module
import org.koin.core.annotation.Singleton
import org.koin.core.scope.Scope

@Module
actual class DataPlatformModule {

    @Singleton
    internal actual fun provideDataStoreDir(scope: Scope): DataStoreDirWrapper =
        DataStoreDirWrapper(scope.androidContext().filesDir.toOkioPath())

    @Singleton
    internal actual fun provideSecureTokenStore(scope: Scope): SecureTokenStore =
        EncryptedTokenStore(scope.androidContext())
}

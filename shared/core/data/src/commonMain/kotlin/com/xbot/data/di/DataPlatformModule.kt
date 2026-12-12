package com.xbot.data.di

import com.xbot.data.datasource.SecureTokenStore
import kotlin.jvm.JvmInline
import okio.Path
import org.koin.core.annotation.Module
import org.koin.core.annotation.Singleton
import org.koin.core.scope.Scope

@Module
expect class DataPlatformModule {

    @Singleton
    internal fun provideDataStoreDir(scope: Scope): DataStoreDirWrapper

    @Singleton
    internal fun provideSecureTokenStore(scope: Scope): SecureTokenStore
}

@JvmInline
internal value class DataStoreDirWrapper(val path: Path)

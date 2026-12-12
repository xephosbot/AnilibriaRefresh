package com.xbot.data.datasource

internal interface SecureTokenStore {
    suspend fun read(): String?

    suspend fun write(token: String?)
}

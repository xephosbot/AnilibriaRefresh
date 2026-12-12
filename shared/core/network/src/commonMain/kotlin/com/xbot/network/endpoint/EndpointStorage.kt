package com.xbot.network.endpoint

interface EndpointStorage {
    suspend fun read(): String?

    suspend fun write(state: String)
}

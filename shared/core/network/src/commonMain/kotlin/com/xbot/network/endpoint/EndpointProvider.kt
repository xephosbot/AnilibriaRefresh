package com.xbot.network.endpoint

import kotlinx.coroutines.flow.StateFlow

interface EndpointProvider {
    val endpoints: StateFlow<Endpoints>

    val activeApiOrigin: StateFlow<String>
}

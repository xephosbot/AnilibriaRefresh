package com.xbot.network.utils

import com.xbot.network.endpoint.EndpointProvider
import org.koin.core.annotation.Singleton

@Singleton
internal class ImageUrlProviderImpl(private val endpointProvider: EndpointProvider) :
    ImageUrlProvider {
    override fun getFullUrl(path: String?): String? = when {
        path == null -> null

        path.startsWith("http") -> path

        else -> endpointProvider.endpoints.value.images.first() +
            (if (path.startsWith("/")) path else "/$path")
    }
}

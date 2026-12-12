package com.xbot.sharedapp.coil

import coil3.intercept.Interceptor
import coil3.request.ImageResult

// Keyed by path, so moving images to another host keeps the disk cache.
internal class ImagePathCacheKeyInterceptor : Interceptor {
    override suspend fun intercept(chain: Interceptor.Chain): ImageResult {
        val path = chain.request.data as? String
        if (path == null || path.startsWith("http") || chain.request.diskCacheKey != null) {
            return chain.proceed()
        }
        return chain.withRequest(chain.request.newBuilder().diskCacheKey(path).build()).proceed()
    }
}

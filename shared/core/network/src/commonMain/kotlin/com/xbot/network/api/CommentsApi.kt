package com.xbot.network.api

import arrow.core.Either
import com.xbot.common.error.AppError
import com.xbot.network.models.dto.ReleaseCommentDto
import com.xbot.network.models.requests.CreateReleaseCommentRequest
import com.xbot.network.models.requests.UpdateReleaseCommentRequest
import com.xbot.network.models.responses.ReleaseCommentsResponse
import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.DELETE
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.PATCH
import de.jensklingenberg.ktorfit.http.POST
import de.jensklingenberg.ktorfit.http.Path
import de.jensklingenberg.ktorfit.http.Query

interface CommentsApi {
    @GET("anime/releases/{releaseId}/comments")
    suspend fun getComments(
        @Path("releaseId") releaseId: Int,
        @Query("limit") limit: Int? = null,
        @Query("cursor") cursor: String? = null
    ): Either<AppError, ReleaseCommentsResponse>

    @GET("anime/releases/{releaseId}/comments/{commentId}/replies")
    suspend fun getReplies(
        @Path("releaseId") releaseId: Int,
        @Path("commentId") commentId: String,
        @Query("limit") limit: Int? = null,
        @Query("cursor") cursor: String? = null
    ): Either<AppError, ReleaseCommentsResponse>

    @POST("anime/releases/{releaseId}/comments")
    suspend fun createComment(
        @Path("releaseId") releaseId: Int,
        @Body request: CreateReleaseCommentRequest
    ): Either<AppError, ReleaseCommentDto>

    @PATCH("anime/releases/{releaseId}/comments/{commentId}")
    suspend fun updateComment(
        @Path("releaseId") releaseId: Int,
        @Path("commentId") commentId: String,
        @Body request: UpdateReleaseCommentRequest
    ): Either<AppError, ReleaseCommentDto>

    @DELETE("anime/releases/{releaseId}/comments/{commentId}")
    suspend fun deleteComment(
        @Path("releaseId") releaseId: Int,
        @Path("commentId") commentId: String
    ): Either<AppError, ReleaseCommentDto>

    @POST("anime/releases/{releaseId}/comments/{commentId}/like")
    suspend fun likeComment(
        @Path("releaseId") releaseId: Int,
        @Path("commentId") commentId: String
    ): Either<AppError, ReleaseCommentDto>

    @DELETE("anime/releases/{releaseId}/comments/{commentId}/like")
    suspend fun unlikeComment(
        @Path("releaseId") releaseId: Int,
        @Path("commentId") commentId: String
    ): Either<AppError, ReleaseCommentDto>
}

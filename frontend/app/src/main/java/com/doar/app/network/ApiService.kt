package com.doar.app.network

import com.doar.app.model.ApiResponse
import com.doar.app.model.ConfirmEmailChangeRequest
import com.doar.app.model.CreateOfferResponse
import com.doar.app.model.CreateUserRequest
import com.doar.app.model.CreateUserResponse
import com.doar.app.model.LoginRequest
import com.doar.app.model.LoginResponse
import com.doar.app.model.FindNearbyOffer
import com.doar.app.model.MessageDTO
import com.doar.app.model.MyOffersResponse
import com.doar.app.model.Offer
import com.doar.app.model.OfferRequest
import com.doar.app.model.PageResponse
import com.doar.app.model.PasswordRecoveryRequest
import com.doar.app.model.RefreshTokenRequest
import com.doar.app.model.RequestNewRequest
import com.doar.app.model.RequestsResponse
import com.doar.app.model.ResetPasswordRequest
import com.doar.app.model.UpdateEmailRequest
import com.doar.app.model.UpdateUserRequest
import com.doar.app.model.UpdateUsernameRequest
import com.doar.app.model.User
import com.doar.app.model.VerifyAccountRequest
import okhttp3.MultipartBody
import okhttp3.RequestBody

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query


interface PublicApiService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): ApiResponse<LoginResponse>

    @POST("auth/refresh-token")
    suspend fun refreshToken(@Body request: RefreshTokenRequest): ApiResponse<LoginResponse>

    @POST("users")
    suspend fun createUser(@Body request: CreateUserRequest): ApiResponse<CreateUserResponse>

    @POST("verification-codes/verify-account")
    suspend fun verifyAccount(@Body request: VerifyAccountRequest): ApiResponse<Void>

    @POST("verification-codes/request-new")
    suspend fun requestNew(@Body request: RequestNewRequest): ApiResponse<Void>

    @GET("offers/nearby")
    suspend fun findNearbyOffers(
        @Query("userLat") userLat: Double,
        @Query("userLon") userLon: Double,
        @Query("radiusKm") radiusKm: Double? = null,
        @Query("category") category: String? = null,
        @Query("name") name: String? = null,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): PageResponse<FindNearbyOffer>

    @POST("auth/forgot-password")
    suspend fun forgotPassword(@Body request: PasswordRecoveryRequest): ApiResponse<Map<String, String>>

    @POST("auth/reset-password")
    suspend fun resetPassword(@Body request: ResetPasswordRequest): ApiResponse<Void>
}

interface AuthenticatedApiService {

    @GET("users/me")
    suspend fun getMe(): ApiResponse<User>

    @PATCH("users/me")
    suspend fun updateMe(@Body request: UpdateUserRequest): ApiResponse<User>

    @PATCH("users/me/change-username")
    suspend fun updateUsername(@Body request: UpdateUsernameRequest): ApiResponse<Void>

    @PATCH("users/me/request-email-change")
    suspend fun requestEmailChange(@Body request: UpdateEmailRequest): ApiResponse<Void>

    @POST("users/me/confirm-email-change")
    suspend fun confirmEmailChange(@Body request: ConfirmEmailChangeRequest): ApiResponse<Void>

    @POST("users/me/request-deletion")
    suspend fun requestAccountDeletion(): ApiResponse<Void>

    @POST("users/me/cancel-deletion")
    suspend fun cancelAccountDeletion(): ApiResponse<Void>

    @POST("auth/logout")
    suspend fun logout(): Unit

    @GET("offer-messages/{roomId}/messages")
    suspend fun getMessages(
        @Path("roomId") roomId: String,
        @Query("page") page: Int,
        @Query("size") size: Int = 20
    ): PageResponse<MessageDTO>

    @Multipart
    @POST("offers")
    suspend fun createOffer(
        @Part("offer") offer: RequestBody,
        @Part images: List<MultipartBody.Part>
    ): ApiResponse<CreateOfferResponse>

    @GET("offers/{id}")
    suspend fun getOfferById(@Path("id") offerId: String): ApiResponse<Offer>

    @POST("offers/{id}/requests")
    suspend fun createOfferRequest(@Path("id") offerId: String): ApiResponse<OfferRequest>

    @GET("users/{userId}/offers")
    suspend fun myOffers(
        @Path("userId") userId: String,
        @Query("name") name: String? = null,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): ApiResponse<PageResponse<MyOffersResponse>>

    //ta certo 👍
    @GET("offers/nearby")
    suspend fun findNearbyOffers(
        @Query("userLat") userLat: Double,
        @Query("userLon") userLon: Double,
        @Query("radiusKm") radiusKm: Double? = null,
        @Query("category") category: String? = null,
        @Query("name") name: String? = null,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): PageResponse<FindNearbyOffer>

    @GET("users/{userId}/offer-requests/received")
    suspend fun receivedRequests(
        @Path("userId") userId: String,
        @Query("name") name: String? = null,
        @Query("page") page:  Int = 0,
        @Query("size") size: Int = 20
    ): ApiResponse<PageResponse<RequestsResponse>>

    @GET("users/{userId}/offer-requests/made")
    suspend fun madeRequests(
        @Path("userId") userId: String,
        @Query("name") name: String? = null,
        @Query("page") page:  Int = 0,
        @Query("size") size: Int = 20
    ): ApiResponse<PageResponse<RequestsResponse>>


    @POST("offers/{offerId}/requests/{requestId}/accept")
    suspend fun acceptRequest(
        @Path("offerId") offerId: String,
        @Path("requestId") requestId: String
    ): Unit

    @POST("offers/{offerId}/requests/{requestId}/reject")
    suspend fun rejectRequest(
        @Path("offerId") offerId: String,
        @Path("requestId") requestId: String
    ): Unit

    @POST("offers/{offerId}/requests/{requestId}/cancel")
    suspend fun cancelRequest(
        @Path("offerId") offerId: String,
        @Path("requestId") requestId: String
    ): Unit

    @Multipart
    @PATCH("offers/{id}")
    suspend fun updateOffer(
        @Path("id") offerId: String,
        @Part("offer") offer: RequestBody,
        @Part images: List<MultipartBody.Part>? = null
    ): ApiResponse<Offer>

    @DELETE("offers/{id}")
    suspend fun deleteOffer(
        @Path("id") offerId: String
    ): ApiResponse<Void>
}
package dev.rowatch.app.core.api

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface CatalogService {
    // Limit only accepts 10, 28, or 30 (server-enforced).
    @GET("v1/search/items/details")
    suspend fun search(
        @Query("Category") category: Int? = null,
        @Query("Keyword") keyword: String? = null,
        @Query("Limit") limit: Int = 30,
        @Query("Cursor") cursor: String? = null,
    ): CatalogPage

    @POST("v1/catalog/items/details")
    suspend fun itemDetails(@Body body: ItemDetailsRequest): CatalogItemsResponse
}

interface EconomyService {
    // Official Roblox RAP + price history for limiteds (first-party data — legally clean).
    @GET("v1/assets/{assetId}/resale-data")
    suspend fun resaleData(@Path("assetId") assetId: Long): ResaleData
}

interface ThumbnailsService {
    // assetIds is comma-separated; size like "420x420".
    @GET("v1/assets")
    suspend fun assetThumbnails(
        @Query("assetIds") assetIds: String,
        @Query("size") size: String = "420x420",
        @Query("format") format: String = "Png",
    ): ThumbnailsResponse

    @GET("v1/users/avatar")
    suspend fun userAvatars(
        @Query("userIds") userIds: String,
        @Query("size") size: String = "420x420",
        @Query("format") format: String = "Png",
        @Query("isCircular") isCircular: Boolean = false,
    ): ThumbnailsResponse
}

interface UsersService {
    @POST("v1/usernames/users")
    suspend fun usernamesToIds(@Body body: UsernamesRequest): UsersResponse
}

interface AvatarService {
    // What the user's avatar is currently wearing (public data).
    @GET("v1/users/{userId}/avatar")
    suspend fun currentlyWearing(@Path("userId") userId: Long): AvatarResponse
}

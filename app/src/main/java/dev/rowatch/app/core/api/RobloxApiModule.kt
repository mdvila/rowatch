package dev.rowatch.app.core.api

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.rowatch.app.BuildConfig
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RobloxApiModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        explicitNulls = false
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(csrf: CsrfInterceptor, retry: RetryInterceptor): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor { chain ->
                chain.proceed(
                    chain.request().newBuilder()
                        .header("User-Agent", "RoWatch/${BuildConfig.VERSION_NAME} (Android)")
                        .build(),
                )
            }
            .addInterceptor(retry)
            .addInterceptor(csrf)
            .apply {
                if (BuildConfig.DEBUG) {
                    addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BASIC))
                }
            }
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()

    private fun retrofit(client: OkHttpClient, json: Json, baseUrl: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

    @Provides
    @Singleton
    fun provideCatalogService(client: OkHttpClient, json: Json): CatalogService =
        retrofit(client, json, "https://catalog.roblox.com/").create(CatalogService::class.java)

    @Provides
    @Singleton
    fun provideEconomyService(client: OkHttpClient, json: Json): EconomyService =
        retrofit(client, json, "https://economy.roblox.com/").create(EconomyService::class.java)

    @Provides
    @Singleton
    fun provideThumbnailsService(client: OkHttpClient, json: Json): ThumbnailsService =
        retrofit(client, json, "https://thumbnails.roblox.com/").create(ThumbnailsService::class.java)

    @Provides
    @Singleton
    fun provideUsersService(client: OkHttpClient, json: Json): UsersService =
        retrofit(client, json, "https://users.roblox.com/").create(UsersService::class.java)

    @Provides
    @Singleton
    fun provideAvatarService(client: OkHttpClient, json: Json): AvatarService =
        retrofit(client, json, "https://avatar.roblox.com/").create(AvatarService::class.java)
}

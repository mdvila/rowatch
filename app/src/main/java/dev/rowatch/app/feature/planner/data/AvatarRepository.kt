package dev.rowatch.app.feature.planner.data

import dev.rowatch.app.core.api.AvatarService
import dev.rowatch.app.core.api.ItemKey
import dev.rowatch.app.core.api.ThumbnailsService
import dev.rowatch.app.core.api.UserInfo
import dev.rowatch.app.core.api.UsernamesRequest
import dev.rowatch.app.core.api.UsersService
import dev.rowatch.app.feature.alerts.data.CatalogRepository
import javax.inject.Inject
import javax.inject.Singleton

// One worn item, enriched with catalog price + thumbnail where available.
data class WornItem(
    val assetId: Long,
    val name: String,
    val assetTypeName: String?,
    val price: Long?,
    val thumbnailUrl: String?,
)

data class AvatarLook(
    val user: UserInfo,
    val avatarImageUrl: String?,
    val items: List<WornItem>,
) {
    val totalCost: Long get() = items.sumOf { it.price ?: 0L }
    val unpricedCount: Int get() = items.count { it.price == null }
}

@Singleton
class AvatarRepository @Inject constructor(
    private val users: UsersService,
    private val avatar: AvatarService,
    private val thumbnails: ThumbnailsService,
    private val catalog: CatalogRepository,
) {

    suspend fun lookupUser(username: String): UserInfo? =
        users.usernamesToIds(UsernamesRequest(listOf(username.trim())))
            .data.firstOrNull()

    suspend fun currentLook(user: UserInfo): AvatarLook {
        val worn = avatar.currentlyWearing(user.id).assets
        val ids = worn.map { it.id }
        // Prices come from batch catalog details; anything not purchasable stays unpriced.
        val details = try {
            catalog.batchItemDetails(ids.map { ItemKey("Asset", it) }).associateBy { it.id }
        } catch (e: Exception) {
            emptyMap()
        }
        val thumbs = try {
            catalog.assetThumbnails(ids)
        } catch (e: Exception) {
            emptyMap()
        }
        val avatarImage = try {
            thumbnails.userAvatars(user.id.toString())
                .data.firstOrNull()?.imageUrl
        } catch (e: Exception) {
            null
        }
        return AvatarLook(
            user = user,
            avatarImageUrl = avatarImage,
            items = worn.map { asset ->
                val detail = details[asset.id]
                WornItem(
                    assetId = asset.id,
                    name = asset.name,
                    assetTypeName = asset.assetType?.name,
                    price = detail?.price ?: detail?.lowestResalePrice,
                    thumbnailUrl = thumbs[asset.id],
                )
            },
        )
    }
}

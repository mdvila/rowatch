package dev.rowatch.app.core.api

import kotlinx.serialization.Serializable

// Field names verified against live responses on 2026-07-21.

@Serializable
data class CatalogPage(
    val keyword: String? = null,
    val previousPageCursor: String? = null,
    val nextPageCursor: String? = null,
    val data: List<CatalogItem> = emptyList(),
)

@Serializable
data class CatalogItem(
    val id: Long,
    val itemType: String = "Asset",
    val assetType: Int? = null,
    val name: String = "",
    val description: String? = null,
    val itemRestrictions: List<String> = emptyList(),
    val creatorType: String? = null,
    val creatorTargetId: Long? = null,
    val creatorName: String? = null,
    val creatorHasVerifiedBadge: Boolean = false,
    val price: Long? = null,
    val lowestPrice: Long? = null,
    val lowestResalePrice: Long? = null,
    val unitsAvailableForConsumption: Long? = null,
    val totalQuantity: Long? = null,
    val favoriteCount: Long? = null,
    val offSaleDeadline: String? = null,
    val saleLocationType: String? = null,
    val hasResellers: Boolean? = null,
    val isOffSale: Boolean? = null,
    val collectibleItemId: String? = null,
) {
    val isLimited: Boolean
        get() = itemRestrictions.any { it == "Limited" || it == "LimitedUnique" || it == "Collectible" }
}

@Serializable
data class ItemDetailsRequest(val items: List<ItemKey>)

@Serializable
data class ItemKey(val itemType: String, val id: Long)

@Serializable
data class CatalogItemsResponse(val data: List<CatalogItem> = emptyList())

@Serializable
data class ResaleData(
    val assetStock: Long? = null,
    val sales: Long? = null,
    val numberRemaining: Long? = null,
    val recentAveragePrice: Long? = null,
    val originalPrice: Long? = null,
    val priceDataPoints: List<PricePoint> = emptyList(),
)

@Serializable
data class PricePoint(val value: Long, val date: String)

@Serializable
data class UsernamesRequest(
    val usernames: List<String>,
    val excludeBannedUsers: Boolean = true,
)

@Serializable
data class UsersResponse(val data: List<UserInfo> = emptyList())

@Serializable
data class UserInfo(
    val requestedUsername: String? = null,
    val hasVerifiedBadge: Boolean = false,
    val id: Long,
    val name: String = "",
    val displayName: String = "",
)

@Serializable
data class AvatarResponse(
    val playerAvatarType: String? = null,
    val assets: List<AvatarAsset> = emptyList(),
)

@Serializable
data class AvatarAsset(
    val id: Long,
    val name: String = "",
    val assetType: AvatarAssetType? = null,
    val currentVersionId: Long? = null,
)

@Serializable
data class AvatarAssetType(val id: Int, val name: String = "")

@Serializable
data class ThumbnailsResponse(val data: List<AssetThumbnail> = emptyList())

@Serializable
data class AssetThumbnail(
    val targetId: Long,
    val state: String = "",
    val imageUrl: String? = null,
)

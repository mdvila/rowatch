package dev.rowatch.app.feature.alerts.data

import dev.rowatch.app.core.api.CatalogItem
import dev.rowatch.app.core.api.CatalogService
import dev.rowatch.app.core.api.EconomyService
import dev.rowatch.app.core.api.ItemDetailsRequest
import dev.rowatch.app.core.api.ItemKey
import dev.rowatch.app.core.api.ResaleData
import dev.rowatch.app.core.api.ThumbnailsService
import kotlinx.coroutines.CancellationException
import javax.inject.Inject
import javax.inject.Singleton

data class CatalogListItem(
    val id: Long,
    val itemType: String,
    val name: String,
    val creatorName: String?,
    val price: Long?,
    val lowestResalePrice: Long?,
    val isLimited: Boolean,
    val isOffSale: Boolean,
    val thumbnailUrl: String?,
) {
    // Best price to show in a list row: direct price, else cheapest reseller.
    val displayPrice: Long?
        get() = price ?: lowestResalePrice
}

data class SearchPage(
    val items: List<CatalogListItem>,
    val nextCursor: String?,
)

@Singleton
class CatalogRepository @Inject constructor(
    private val catalog: CatalogService,
    private val economy: EconomyService,
    private val thumbnails: ThumbnailsService,
) {

    suspend fun searchPage(keyword: String, cursor: String?): SearchPage {
        val page = catalog.search(keyword = keyword, cursor = cursor)
        // Thumbnails are decorative and live on a separate host — a 429/5xx there
        // must not fail the whole result list.
        val thumbs = try {
            assetThumbnails(page.data.filter { it.itemType == "Asset" }.map { it.id })
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emptyMap()
        }
        return SearchPage(
            items = page.data.map { it.toListItem(thumbs[it.id]) },
            nextCursor = page.nextPageCursor,
        )
    }

    // Thumbnails endpoint covers assets only; bundles fall back to a placeholder in the UI.
    suspend fun assetThumbnails(assetIds: List<Long>): Map<Long, String> {
        if (assetIds.isEmpty()) return emptyMap()
        return thumbnails.assetThumbnails(assetIds.joinToString(","))
            .data
            .mapNotNull { thumb -> thumb.imageUrl?.let { thumb.targetId to it } }
            .toMap()
    }

    suspend fun itemDetails(itemType: String, id: Long): CatalogItem? =
        catalog.itemDetails(ItemDetailsRequest(listOf(ItemKey(itemType, id))))
            .data.firstOrNull()

    suspend fun batchItemDetails(keys: List<ItemKey>): List<CatalogItem> {
        if (keys.isEmpty()) return emptyList()
        // Roblox caps batch details around 120 keys; stay well under it.
        return keys.chunked(100).flatMap { chunk ->
            catalog.itemDetails(ItemDetailsRequest(chunk)).data
        }
    }

    suspend fun resaleData(assetId: Long): ResaleData = economy.resaleData(assetId)

    private fun CatalogItem.toListItem(thumbnailUrl: String?) = CatalogListItem(
        id = id,
        itemType = itemType,
        name = name,
        creatorName = creatorName,
        price = price,
        lowestResalePrice = lowestResalePrice,
        isLimited = isLimited,
        isOffSale = isOffSale == true,
        thumbnailUrl = thumbnailUrl,
    )
}
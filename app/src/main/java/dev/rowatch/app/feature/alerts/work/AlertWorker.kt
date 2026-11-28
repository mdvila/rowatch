package dev.rowatch.app.feature.alerts.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dev.rowatch.app.core.api.ItemKey
import dev.rowatch.app.core.db.WatchedItemDao
import dev.rowatch.app.feature.alerts.data.CatalogRepository
import kotlinx.coroutines.CancellationException

@HiltWorker
class AlertWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val dao: WatchedItemDao,
    private val repository: CatalogRepository,
    private val notifier: AlertNotifier,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val watched = dao.getAll()
        if (watched.isEmpty()) return Result.success()

        val fresh = try {
            repository.batchItemDetails(watched.map { ItemKey(it.itemType, it.assetId) })
                .associateBy { it.id }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Network trouble or Roblox hiccup — WorkManager retries with backoff.
            return Result.retry()
        }

        val now = System.currentTimeMillis()
        watched.forEach { item ->
            val current = fresh[item.assetId] ?: return@forEach
            val snapshot = ItemSnapshot(
                price = current.price,
                lowestResalePrice = current.lowestResalePrice,
                unitsAvailable = current.unitsAvailableForConsumption,
                isOffSale = current.isOffSale,
            )
            DiffEngine.diff(item, snapshot).forEach(notifier::notify)
            // Targeted update of last-seen columns only — preserves any config the user
            // edited while this poll was running.
            dao.updateLastSeen(
                assetId = item.assetId,
                lastPrice = snapshot.price,
                lastLowestResalePrice = snapshot.lowestResalePrice,
                lastUnitsAvailable = snapshot.unitsAvailable,
                lastIsOffSale = snapshot.isOffSale,
                lastCheckedAtMillis = now,
            )
        }
        return Result.success()
    }
}

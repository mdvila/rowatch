package dev.rowatch.app.feature.alerts.work

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.net.toUri
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.rowatch.app.MainActivity
import dev.rowatch.app.R
import dev.rowatch.app.core.ui.formatRobux
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AlertNotifier @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    private val manager: NotificationManager
        get() = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    fun notify(event: AlertEvent) {
        // POST_NOTIFICATIONS exists only on 13+; below that notifications are always allowed.
        if (Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        ensureChannels()

        val (channel, body) = when (event) {
            is AlertEvent.Restock ->
                CHANNEL_RESTOCK to context.getString(R.string.notif_restock_body)

            is AlertEvent.PriceDrop ->
                CHANNEL_PRICE to context.getString(
                    R.string.notif_price_drop_body,
                    priceText(event.newPrice),
                )

            is AlertEvent.ResaleLow ->
                CHANNEL_PRICE to context.getString(
                    R.string.notif_resale_low_body,
                    priceText(event.newPrice),
                )
        }

        val tapIntent = Intent(
            Intent.ACTION_VIEW,
            "rowatch://item/${event.item.itemType}/${event.item.assetId}".toUri(),
            context,
            MainActivity::class.java,
        )
        val pending = PendingIntent.getActivity(
            context,
            event.item.assetId.toInt(),
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_stat_alert)
            .setContentTitle(event.item.name)
            .setContentText(body)
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()

        // One slot per item and alert type so a restock doesn't overwrite a price drop.
        // Compute in Long first — modern asset IDs are 10-11 digits, so multiplying an
        // Int-reduced id by 3 would overflow and collapse distinct items onto one slot.
        val notificationId = ((event.item.assetId * 3 + typeIndex(event)) % Int.MAX_VALUE).toInt()
        manager.notify(notificationId, notification)
    }

    private fun typeIndex(event: AlertEvent) = when (event) {
        is AlertEvent.Restock -> 0
        is AlertEvent.PriceDrop -> 1
        is AlertEvent.ResaleLow -> 2
    }

    // Match the UI: a price of 0 reads as "Free", not "0 Robux".
    private fun priceText(amount: Long): String =
        if (amount == 0L) context.getString(R.string.price_free) else formatRobux(context, amount)

    private fun ensureChannels() {
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_RESTOCK,
                context.getString(R.string.notif_channel_restock),
                NotificationManager.IMPORTANCE_DEFAULT,
            ),
        )
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_PRICE,
                context.getString(R.string.notif_channel_price),
                NotificationManager.IMPORTANCE_DEFAULT,
            ),
        )
    }

    private companion object {
        const val CHANNEL_RESTOCK = "alerts_restock"
        const val CHANNEL_PRICE = "alerts_price"
    }
}

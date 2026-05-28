package com.example.roomio

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.roomio.data.Listing

object NotificationHelper {

    private const val CHANNEL_ID   = "listing_alerts"
    private const val CHANNEL_NAME = "Listing Alerts"
    private const val CHANNEL_DESC = "Notifies you when a new listing matches your saved preferences"

    /** Call once from Application.onCreate() */
    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = CHANNEL_DESC }

            context.getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }

    /**
     * Shows a notification for [listing].
     * The notification ID is derived from the listing ID so each listing
     * produces at most one notification (subsequent calls for the same ID
     * update the existing notification rather than stacking new ones).
     */
    fun showListingAlert(context: Context, listing: Listing) {
        val intent = Intent(context, ListingDetailActivity::class.java).apply {
            putExtra("listing_id", listing.id)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            listing.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notifications)
            .setContentTitle("New listing matches your preferences!")
            .setContentText("${listing.title} — P${listing.price}/mo in ${listing.location}")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(
                        "${listing.title}\n" +
                        "Price: P${listing.price}/mo\n" +
                        "Location: ${listing.location}\n" +
                        "Available: ${listing.availableDate}"
                    )
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        // Use the listing's hash as notification ID to deduplicate
        NotificationManagerCompat.from(context).notify(listing.id.hashCode(), notification)
    }
}

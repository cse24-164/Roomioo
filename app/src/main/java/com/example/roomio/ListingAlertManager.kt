package com.example.roomio

import android.content.Context
import android.content.SharedPreferences
import com.example.roomio.data.Listing
import com.example.roomio.model.FilterState
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Compares incoming Firestore listings against the user's saved FilterState
 * and fires a notification for every new match.
 *
 * "Seen" listing IDs are persisted in SharedPreferences so the same listing
 * never triggers more than one notification across restarts.
 */
class ListingAlertManager(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("seen_listings", Context.MODE_PRIVATE)

    private val appContext: Context = context.applicationContext

    /**
     * Call this every time the Firestore snapshot delivers a new set of listings.
     * Pass the current saved [filter] so we can check for matches.
     */
    fun checkForAlerts(listings: List<Listing>, filter: FilterState) {
        if (!filter.isActive) return           // no saved preferences → nothing to match

        val seenIds = getSeenIds()

        listings
            .filter { it.id !in seenIds }      // only brand-new listings
            .filter { matches(it, filter) }    // only listings that satisfy the filter
            .forEach { listing ->
                NotificationHelper.showListingAlert(appContext, listing)
                markSeen(listing.id)
            }
    }

    /** Updates the seen set with all current listing IDs (suppresses future alerts). */
    fun markAllSeen(listings: List<Listing>) {
        val ids = listings.map { it.id }.toSet()
        prefs.edit().putStringSet(KEY_SEEN, ids).apply()
    }

    // ── Private helpers ──────────────────────────────────────────────────────

    private fun matches(listing: Listing, filter: FilterState): Boolean {
        // Price
        if (listing.price !in filter.priceMin..filter.priceMax) return false

        // Location
        if (filter.location.isNotBlank() &&
            !listing.location.contains(filter.location, ignoreCase = true)) return false

        // Property type (detected from title)
        if (filter.propertyType != "All") {
            val detectedType = detectPropertyType(listing.title)
            if (detectedType != filter.propertyType) return false
        }

        // Availability date — listing must be available on or after the preferred date
        if (filter.availabilityDate.isNotBlank() && listing.availableDate.isNotBlank()) {
            if (!isAvailableOnOrAfter(listing.availableDate, filter.availabilityDate)) return false
        }

        // Skip reserved listings
        if (listing.isReserved) return false

        return true
    }

    private fun detectPropertyType(title: String): String = when {
        title.contains("studio", ignoreCase = true)    -> "Studio"
        title.contains("shared", ignoreCase = true)    -> "Shared"
        title.contains("apartment", ignoreCase = true) -> "Apartment"
        title.contains("room", ignoreCase = true)      -> "Single Room"
        else -> "All"
    }

    private fun isAvailableOnOrAfter(listingDate: String, filterDate: String): Boolean {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val listing = sdf.parse(listingDate) ?: return true
            val filter  = sdf.parse(filterDate)  ?: return true
            !listing.before(filter)
        } catch (e: Exception) {
            true // if we can't parse, don't block the listing
        }
    }

    private fun getSeenIds(): Set<String> =
        prefs.getStringSet(KEY_SEEN, emptySet()) ?: emptySet()

    private fun markSeen(id: String) {
        val updated = getSeenIds().toMutableSet().also { it.add(id) }
        prefs.edit().putStringSet(KEY_SEEN, updated).apply()
    }

    companion object {
        private const val KEY_SEEN = "seen_listing_ids"
    }
}

package com.example.roomio

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import java.util.Date

data class ListingItem(
    val id: String,
    val name: String,
    val location: String,
    val price: String,
    val status: String, // "AVAILABLE" or "RESERVED"
    val imageUrl: String = ""
)

data class InquiryItem(
    val id: String,
    val inquirerName: String,
    val initials: String,
    val message: String,
    val time: String,
    val avatarColor: Int = 0,
    val timestampMillis: Long = 0L
)

data class LandlordDashboardState(
    val landlordName: String = "Host",
    val activeListings: Int = 0,
    val pendingInquiries: Int = 0,
    val totalEarnings: String = "BWP 0",
    val listings: List<ListingItem> = emptyList(),
    val inquiries: List<InquiryItem> = emptyList(),
    val isLoading: Boolean = false
)

class LandlordHomeViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    private val _state = MutableLiveData(LandlordDashboardState())
    val state: LiveData<LandlordDashboardState> = _state

    private var listingsListener: ListenerRegistration? = null
    private var reservationsListener: ListenerRegistration? = null

    fun loadFromFirebase(landlordId: String) {
        _state.value = _state.value?.copy(isLoading = true)

        // Fetch landlord's name
        db.collection("users").document(landlordId).get()
            .addOnSuccessListener { doc ->
                val name = doc.getString("name") ?: "Host"
                _state.value = _state.value?.copy(landlordName = name)
            }

        // Listen to landlord's listings
        listingsListener?.remove()
        listingsListener = db.collection("listings")
            .whereEqualTo("landlordId", landlordId)
            .addSnapshotListener { snap, _ ->
                val listings = snap?.documents?.mapNotNull { doc ->
                    val title = doc.getString("title") ?: return@mapNotNull null
                    val location = doc.getString("location") ?: ""
                    val price = doc.getLong("price")?.toInt() ?: 0
                    val isReserved = doc.getBoolean("isReserved") ?: false
                    ListingItem(
                        id = doc.id,
                        name = title,
                        location = location,
                        price = "BWP $price /mo",
                        status = if (isReserved) "RESERVED" else "AVAILABLE",
                        imageUrl = doc.getString("imageUrl") ?: ""
                    )
                } ?: emptyList()

                val activeCount = listings.count { it.status == "AVAILABLE" }
                _state.value = _state.value?.copy(
                    listings = listings,
                    activeListings = activeCount,
                    isLoading = false
                )
            }

        // Listen to reservations for this landlord
        reservationsListener?.remove()
        reservationsListener = db.collection("reservations")
            .whereEqualTo("landlordId", landlordId)
            .addSnapshotListener { snap, _ ->
                val inquiries = snap?.documents?.mapNotNull { doc ->
                    val tenantName = doc.getString("tenantName") ?: return@mapNotNull null
                    val listingTitle = doc.getString("listingTitle") ?: "a listing"
                    val total = doc.getDouble("total") ?: 0.0
                    val ts = doc.getTimestamp("timestamp")
                    InquiryItem(
                        id = doc.id,
                        inquirerName = tenantName,
                        initials = tenantName.split(" ")
                            .mapNotNull { it.firstOrNull()?.toString() }
                            .take(2).joinToString(""),
                        message = "\"Reserved: $listingTitle — BWP ${String.format("%,.0f", total)}\"",
                        time = relativeTime(ts?.toDate()),
                        timestampMillis = ts?.toDate()?.time ?: 0L
                    )
                }?.sortedByDescending { it.timestampMillis } ?: emptyList()

                val totalEarnings = snap?.documents?.sumOf { it.getDouble("total") ?: 0.0 } ?: 0.0

                _state.value = _state.value?.copy(
                    inquiries = inquiries,
                    pendingInquiries = inquiries.size,
                    totalEarnings = "BWP ${String.format("%,.0f", totalEarnings)}"
                )
            }
    }

    private fun relativeTime(date: Date?): String {
        if (date == null) return "Just now"
        val diff = Date().time - date.time
        val minutes = diff / 60_000
        val hours = minutes / 60
        val days = hours / 24
        return when {
            minutes < 1 -> "Just now"
            minutes < 60 -> "$minutes min ago"
            hours < 24 -> "$hours ${if (hours == 1L) "hour" else "hours"} ago"
            days == 1L -> "Yesterday"
            else -> "$days days ago"
        }
    }

    fun onEditListing(listingId: String) {
        // TODO: Navigate to edit listing screen
    }

    fun onReplyInquiry(inquiryId: String) {
        // Handled in Activity by opening ChatActivity
    }

    override fun onCleared() {
        super.onCleared()
        listingsListener?.remove()
        reservationsListener?.remove()
    }
}

package com.example.roomio

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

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
    val avatarColor: Int = 0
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

    private val _state = MutableLiveData(LandlordDashboardState())
    val state: LiveData<LandlordDashboardState> = _state

    init {
        loadMockData()
    }

    private fun loadMockData() {
        _state.value = LandlordDashboardState(
            landlordName = "Host",
            activeListings = 12,
            pendingInquiries = 5,
            totalEarnings = "BWP 24,500",
            listings = listOf(
                ListingItem(
                    id = "1",
                    name = "Phase 2 Bachelor Pad",
                    location = "Gaborone, Phase 2",
                    price = "BWP 2,500 /mo",
                    status = "AVAILABLE"
                ),
                ListingItem(
                    id = "2",
                    name = "Main Mall Studio",
                    location = "Main Mall, Central",
                    price = "BWP 3,200 /mo",
                    status = "RESERVED"
                )
            ),
            inquiries = listOf(
                InquiryItem(
                    id = "1",
                    inquirerName = "Thabo M.",
                    initials = "TM",
                    message = "\"Is this available for next semester?\"",
                    time = "2 hours ago"
                ),
                InquiryItem(
                    id = "2",
                    inquirerName = "Lesedi K.",
                    initials = "LK",
                    message = "\"Can I schedule a viewing for Saturday?\"",
                    time = "5 hours ago"
                ),
                InquiryItem(
                    id = "3",
                    inquirerName = "Bontle N.",
                    initials = "BN",
                    message = "\"What is the deposit amount?\"",
                    time = "Yesterday"
                )
            )
        )
    }

    // TODO: Replace with real Firebase data
    fun loadFromFirebase(landlordId: String) {
        _state.value = _state.value?.copy(isLoading = true)
        // FirebaseFirestore.getInstance()
        //     .collection("listings")
        //     .whereEqualTo("landlordId", landlordId)
        //     .get()
        //     .addOnSuccessListener { ... }
    }

    fun onEditListing(listingId: String) {
        // TODO: Navigate to edit listing screen
    }

    fun onReplyInquiry(inquiryId: String) {
        // TODO: Navigate to chat screen
    }
}
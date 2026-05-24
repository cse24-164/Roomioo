package com.example.roomio

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.roomio.data.ListingRepository
import com.example.roomio.data.Listing

data class TenantListing(
    val id: String,
    val name: String,
    val location: String,
    val price: String,
    val status: String = "AVAILABLE",
    val category: String = "All",
    val imageUrl: String = "",
    val isSaved: Boolean = false
)

data class TenantHomeState(
    val userName: String = "Student",
    val selectedCategory: String = "All",
    val searchQuery: String = "",
    val featuredListings: List<TenantListing> = emptyList(),
    val nearbyListings: List<TenantListing> = emptyList(),
    val isLoading: Boolean = false
)

class TenantHomeViewModel : ViewModel() {

    private val repository = ListingRepository()

    private val _state = MutableLiveData(TenantHomeState())
    val state: LiveData<TenantHomeState> = _state

    private var allListings: List<TenantListing> = emptyList()

    fun loadFromFirebase() {
        _state.value = _state.value?.copy(isLoading = true)

        repository.getAllListings { listings ->

            println("🔥 Firestore returned: ${listings.size}")

            val mappedListings = listings.map { listing ->

                val category = when {
                    listing.title.contains("studio", true) -> "Studio"
                    listing.title.contains("shared", true) -> "Shared"
                    listing.title.contains("room", true) -> "Single Room"
                    listing.title.contains("apartment", true) -> "Apartment"
                    else -> "All"
                }

                TenantListing(
                    id = listing.id,
                    name = listing.title,
                    location = listing.location,
                    price = "BWP ${listing.price}/mo",
                    status = if (listing.isReserved) "RESERVED" else "AVAILABLE",
                    category = category,
                    imageUrl = listing.imageUrl
                )
            }

            allListings = mappedListings

            _state.value = _state.value?.copy(
                isLoading = false,
                featuredListings = mappedListings.take(4),
                nearbyListings = mappedListings
            )
        }
    }

    fun onCategorySelected(category: String) {
        val filtered = if (category == "All") allListings
        else allListings.filter { it.category == category }

        _state.value = _state.value?.copy(
            selectedCategory = category,
            nearbyListings = filtered
        )
    }

    fun onSearch(query: String) {
        val filtered = if (query.isBlank()) allListings
        else allListings.filter {
            it.name.contains(query, ignoreCase = true) ||
                    it.location.contains(query, ignoreCase = true)
        }

        _state.value = _state.value?.copy(
            searchQuery = query,
            nearbyListings = filtered
        )
    }
}
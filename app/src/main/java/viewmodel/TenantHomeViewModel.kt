package com.example.roomio

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.roomio.FilterPreferencesManager
import com.example.roomio.ListingAlertManager
import com.example.roomio.data.ListingRepository
import com.example.roomio.data.Listing
import com.example.roomio.model.FilterState
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

data class TenantListing(
    val id: String,
    val name: String,
    val location: String,
    val price: String,
    val rawPrice: Int = 0,
    val availabilityDate: String = "",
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
    val isLoading: Boolean = false,
    val isEmpty: Boolean = false,
    val activeFilterCount: Int = 0
)

class TenantHomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository      = ListingRepository()
    private val prefManager     = FilterPreferencesManager(application)
    private val alertManager    = ListingAlertManager(application)

    private val _state = MutableLiveData(TenantHomeState())
    val state: LiveData<TenantHomeState> = _state

    private val _activeFilter = MutableLiveData(FilterState.DEFAULT)
    val activeFilter: LiveData<FilterState> = _activeFilter

    // In-memory source of truth — filtered views are derived from this
    private var allListings: List<TenantListing> = emptyList()
    private var rawListings: List<Listing>        = emptyList()

    init {
        // Load saved preferences then start Firestore listener
        viewModelScope.launch {
            prefManager.filterFlow.collect { savedFilter ->
                _activeFilter.postValue(savedFilter)
                recomputeDisplayLists()
            }
        }
    }

    fun loadFromFirebase() {
        _state.value = _state.value?.copy(isLoading = true)

        repository.getAllListings { listings ->
            rawListings = listings

            allListings = listings.map { it.toTenantListing() }

            // Mark all current listings as seen on first load so only future
            // arrivals trigger notifications
            alertManager.markAllSeen(listings)

            recomputeDisplayLists()
        }
    }

    // ── Filter actions ───────────────────────────────────────────────────────

    fun applyFilter(filter: FilterState) {
        _activeFilter.value = filter
        viewModelScope.launch { prefManager.save(filter) }
        recomputeDisplayLists()
    }

    fun clearFilter() {
        _activeFilter.value = FilterState.DEFAULT
        viewModelScope.launch { prefManager.clear() }
        recomputeDisplayLists()
    }

    fun onCategorySelected(category: String) {
        _state.value = _state.value?.copy(selectedCategory = category)
        recomputeDisplayLists()
    }

    fun onSearch(query: String) {
        _state.value = _state.value?.copy(searchQuery = query)
        recomputeDisplayLists()
    }

    // ── Core filter engine ───────────────────────────────────────────────────

    /**
     * Derives the visible lists by applying search query + category chip +
     * advanced FilterState — all client-side on the already-fetched data.
     */
    private fun recomputeDisplayLists() {
        val currentState = _state.value ?: return
        val filter       = _activeFilter.value ?: FilterState.DEFAULT
        val query        = currentState.searchQuery
        val category     = currentState.selectedCategory

        val filtered = allListings.filter { listing ->

            // 1. Text search
            val matchesQuery = query.isBlank() ||
                listing.name.contains(query, ignoreCase = true) ||
                listing.location.contains(query, ignoreCase = true)

            // 2. Category chip (overridden by advanced filter's propertyType)
            val effectiveType = if (filter.propertyType != "All") filter.propertyType else category
            val matchesCategory = effectiveType == "All" || listing.category == effectiveType

            // 3. Price range
            val matchesPrice = listing.rawPrice in filter.priceMin..filter.priceMax

            // 4. Location substring
            val matchesLocation = filter.location.isBlank() ||
                listing.location.contains(filter.location, ignoreCase = true)

            // 5. Availability date — show listings available on or after the chosen date
            val matchesDate = filter.availabilityDate.isBlank() ||
                listing.availabilityDate.isBlank() ||
                isAvailableOnOrAfter(listing.availabilityDate, filter.availabilityDate)

            matchesQuery && matchesCategory && matchesPrice && matchesLocation && matchesDate
        }

        _state.postValue(
            currentState.copy(
                isLoading        = false,
                featuredListings = filtered.take(4),
                nearbyListings   = filtered,
                isEmpty          = filtered.isEmpty(),
                activeFilterCount = filter.activeCount
            )
        )
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private fun Listing.toTenantListing(): TenantListing {
        val category = when {
            title.contains("studio",    ignoreCase = true) -> "Studio"
            title.contains("shared",    ignoreCase = true) -> "Shared"
            title.contains("room",      ignoreCase = true) -> "Single Room"
            title.contains("apartment", ignoreCase = true) -> "Apartment"
            else -> "All"
        }
        return TenantListing(
            id              = id,
            name            = title,
            location        = location,
            price           = "BWP $price/mo",
            rawPrice        = price,
            availabilityDate = availableDate,
            status          = if (isReserved) "RESERVED" else "AVAILABLE",
            category        = category,
            imageUrl        = imageUrl
        )
    }

    private fun isAvailableOnOrAfter(listingDate: String, filterDate: String): Boolean {
        return try {
            val sdf    = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val listing = sdf.parse(listingDate) ?: return true
            val filter  = sdf.parse(filterDate)  ?: return true
            !listing.before(filter)
        } catch (e: Exception) {
            true
        }
    }
}

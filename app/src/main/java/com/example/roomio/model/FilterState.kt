package com.example.roomio.model

/**
 * Immutable snapshot of the user's active filter configuration.
 * Passed between ViewModel, FilterBottomSheet, and DataStore.
 */
data class FilterState(
    val priceMin: Int = 0,
    val priceMax: Int = 10_000,
    val location: String = "",
    val propertyType: String = "All",
    val availabilityDate: String = "",   // ISO format: yyyy-MM-dd
    val amenities: Set<String> = emptySet(),
    val genderPreference: String = "Any" // "Any" | "Male Only" | "Female Only"
) {
    /** True when at least one filter is non-default. */
    val isActive: Boolean
        get() = priceMin > 0 || priceMax < 10_000 || location.isNotBlank() ||
                propertyType != "All"  || availabilityDate.isNotBlank() ||
                amenities.isNotEmpty() || genderPreference != "Any"

    /** Number of distinct active filter groups — shown in the badge. */
    val activeCount: Int
        get() {
            var n = 0
            if (priceMin > 0 || priceMax < 10_000) n++
            if (location.isNotBlank())              n++
            if (propertyType != "All")              n++
            if (availabilityDate.isNotBlank())      n++
            if (amenities.isNotEmpty())             n++
            if (genderPreference != "Any")          n++
            return n
        }

    companion object {
        val DEFAULT = FilterState()
        val AMENITY_OPTIONS = listOf("WiFi", "Security", "Parking", "Water", "Electricity")
        const val PRICE_MAX_BOUND = 10_000
    }
}

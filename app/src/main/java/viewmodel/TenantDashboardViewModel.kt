package com.example.roomio

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

data class ActiveLease(
    val propertyName: String = "Modern Studio near UB",
    val address: String = "452 University Blvd, District 4",
    val depositAmount: String = "BWP 1,250",
    val nextPaymentDate: String = "Oct 01",
    val status: String = "ACTIVE"
)

data class ActivityItem(
    val id: String,
    val title: String,
    val description: String,
    val time: String,
    val iconType: String = "message" // "message" or "invoice"
)

data class TenantDashboardState(
    val tenantName: String = "Alex",
    val activeLease: ActiveLease = ActiveLease(),
    val savedProperties: List<TenantListing> = emptyList(),
    val recentActivity: List<ActivityItem> = emptyList(),
    val isLoading: Boolean = false
)

class TenantDashboardViewModel : ViewModel() {

    private val _state = MutableLiveData(TenantDashboardState())
    val state: LiveData<TenantDashboardState> = _state

    init {
        loadMockData()
    }

    private fun loadMockData() {
        _state.value = TenantDashboardState(
            tenantName = "Alex",
            activeLease = ActiveLease(
                propertyName = "Modern Studio near UB",
                address = "452 University Blvd, District 4",
                depositAmount = "BWP 1,250",
                nextPaymentDate = "Oct 01",
                status = "ACTIVE"
            ),
            savedProperties = listOf(
                TenantListing(
                    id = "1",
                    name = "Loft at University Square",
                    location = "0.2 miles from Campus",
                    price = "BWP 950/mo"
                ),
                TenantListing(
                    id = "2",
                    name = "The Hub Residence",
                    location = "0.5 miles from Campus",
                    price = "BWP 1,100/mo"
                )
            ),
            recentActivity = listOf(
                ActivityItem(
                    id = "1",
                    title = "Property Manager - Sarah",
                    description = "The maintenance team will be visiting tomorrow at 10am.",
                    time = "2h ago",
                    iconType = "message"
                ),
                ActivityItem(
                    id = "2",
                    title = "Rent Invoice Received",
                    description = "Invoice #RM-2024-009 for October rent has been issued.",
                    time = "1d ago",
                    iconType = "invoice"
                )
            )
        )
    }

    // TODO: Load from Firebase
    fun loadFromFirebase(userId: String) {
        _state.value = _state.value?.copy(isLoading = true)
        // FirebaseFirestore.getInstance()
        //     .collection("leases")
        //     .whereEqualTo("tenantId", userId)
        //     .get()
        //     .addOnSuccessListener { ... }
    }
}
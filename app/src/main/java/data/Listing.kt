package com.example.roomio.data
data class Listing(
    val id: String = "",
    val title: String = "",
    val price: Int = 0,
    val location: String = "",
    val deposit: Int = 0,
    val availableDate: String = "",
    val description: String = "",
    val imageUrl: String = "",
    var isReserved: Boolean = false,
    val landlordId: String = ""
)
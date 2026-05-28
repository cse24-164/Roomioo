package com.example.roomio.service

import com.example.roomio.data.Listing
import com.example.roomio.data.Student

private val firstNames = listOf(
    "Thabo", "Lesedi", "Bontle", "Kagiso", "Tshego",
    "Mpho", "Naledi", "Kabo", "Onkabetse", "Ditiro"
)
private val lastNames = listOf(
    "Molapo", "Kgosi", "Sithole", "Dube", "Nkosi",
    "Moeng", "Tlhong", "Kebonang", "Gaone", "Phiri"
)
private val locations = listOf(
    "Gaborone, Phase 2", "Main Mall, Central", "Block 8, Gaborone",
    "Broadhurst, Gaborone", "Tlokweng", "Mogoditshane",
    "Old Naledi", "Phakalane Estate", "Riverwalk Area", "Extension 14"
)
private val titlePrefixes = listOf(
    "Modern Studio", "Cozy Shared Room", "Bachelor Apartment",
    "Single Room", "Studio near UB", "Furnished Studio",
    "Student Apartment", "Shared House Room", "Compact Studio"
)

fun generateStudents(count: Int): List<Student> {
    return (1..count).map { i ->
        val first = firstNames[i % firstNames.size]
        val last = lastNames[i % lastNames.size]
        Student(
            id = "student_$i",
            name = "$first $last",
            email = "${first.lowercase()}.$i@ub.bw",
            phone = "7${(1000000..9999999).random()}"
        )
    }
}

fun generateListings(count: Int, students: List<Student>): List<Listing> {
    return (1..count).map { i ->
        val title = "${titlePrefixes[i % titlePrefixes.size]} $i"
        val location = locations[i % locations.size]
        val price = (800..4000).random()
        val landlord = students.getOrNull(i % students.size)
        Listing(
            id = "listing_$i",
            title = title,
            price = price,
            location = location,
            deposit = price,
            availableDate = "2026-0${(1..9).random()}-01",
            description = "A comfortable $title located in $location. Ideal for students.",
            imageUrl = "",
            isReserved = (i % 5 == 0),
            landlordId = landlord?.id ?: ""
        )
    }
}

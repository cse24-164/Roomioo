package com.example.roomio
import com.google.firebase.firestore.FirebaseFirestore
import com.example.roomio.service.generateStudents
import com.example.roomio.service.generateListings

class SeedService {

    private val db = FirebaseFirestore.getInstance()

    fun seedDatabase() {

        val students = generateStudents(50)
        val listings = generateListings(50, students)

        var completedWrites = 0
        val totalWrites = students.size + listings.size

        fun checkDone() {
            completedWrites++
            if (completedWrites == totalWrites) {
                println(" Seeding COMPLETE")
            }
        }

        //  Seed students
        students.forEach { student ->
            db.collection("students")
                .document(student.id)
                .set(
                    mapOf(
                        "id" to student.id,
                        "name" to student.name,
                        "email" to student.email,
                        "phone" to student.phone
                    )
                )
                .addOnSuccessListener { checkDone() }
                .addOnFailureListener { checkDone() }
        }

        // 🔥 Seed listings
        listings.forEach { listing ->
            db.collection("listings")
                .document(listing.id)
                .set(
                    mapOf(
                        "id" to listing.id,
                        "title" to listing.title,
                        "price" to listing.price,
                        "location" to listing.location,
                        "deposit" to listing.deposit,
                        "availableDate" to listing.availableDate,
                        "description" to listing.description,
                        "imageUrl" to listing.imageUrl,
                        "isReserved" to listing.isReserved,
                        "landlordId" to listing.landlordId
                    )
                )
                .addOnSuccessListener { checkDone() }
                .addOnFailureListener { checkDone() }
        }
    }
}
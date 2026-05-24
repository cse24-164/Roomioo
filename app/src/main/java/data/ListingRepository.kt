package com.example.roomio.data

import com.google.firebase.firestore.FirebaseFirestore

class ListingRepository {

    private val db = FirebaseFirestore.getInstance()
    private val listingsRef = db.collection("listings")

    fun getAllListings(onResult: (List<Listing>) -> Unit) {

        listingsRef.addSnapshotListener { snapshot, error ->

            if (error != null || snapshot == null) {
                onResult(emptyList())
                return@addSnapshotListener
            }

            val listings = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Listing::class.java)?.copy(id = doc.id)
            }

            onResult(listings)
        }
    }

    fun getListingById(id: String, onResult: (Listing?) -> Unit) {
        listingsRef.document(id)
            .get()
            .addOnSuccessListener { doc ->
                val listing = doc.toObject(Listing::class.java)?.copy(id = doc.id)
                onResult(listing)
            }
            .addOnFailureListener {
                onResult(null)
            }
    }

    fun reserveListing(listingId: String, onComplete: (Boolean) -> Unit) {
        listingsRef.document(listingId)
            .update("isReserved", true)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }
}
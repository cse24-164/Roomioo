package com.example.roomio

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.roomio.viewmodel.ListingViewModel


class ListingDetailActivity : AppCompatActivity() {

    private val viewModel: ListingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_listing_detail)

        val reserveBtn = findViewById<Button>(R.id.reserveBtn)
        val messageBtn = findViewById<Button>(R.id.messageBtn)

        val listingId = intent.getStringExtra("listing_id")

        if (listingId != null) {
            viewModel.loadListing(listingId)
        } else {
            Toast.makeText(this, "Listing not found", Toast.LENGTH_SHORT).show()
            finish()
        }
        reserveBtn.setOnClickListener {
            val success = viewModel.reserveListing()

            if (success) {
                Toast.makeText(this, "Reserved successfully!", Toast.LENGTH_SHORT).show()
                // Navigate to Payment screen
            } else {
                Toast.makeText(this, "Already reserved!", Toast.LENGTH_SHORT).show()
            }
        }

        messageBtn.setOnClickListener {
            Toast.makeText(this, "Opening chat...", Toast.LENGTH_SHORT).show()
        }
    }
}
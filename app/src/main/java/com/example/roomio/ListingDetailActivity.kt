package com.example.roomio

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.roomio.viewmodel.ListingViewModel

class ListingDetailActivity : AppCompatActivity() {

    private val viewModel: ListingViewModel by viewModels()

    private lateinit var tvTitle: TextView
    private lateinit var tvLocation: TextView
    private lateinit var tvPrice: TextView
    private lateinit var tvDeposit: TextView
    private lateinit var tvAvailability: TextView
    private lateinit var tvDescription: TextView
    private lateinit var reserveBtn: Button
    private lateinit var messageBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_listing_detail)

        tvTitle = findViewById(R.id.title)
        tvLocation = findViewById(R.id.location)
        tvPrice = findViewById(R.id.price)
        tvDeposit = findViewById(R.id.deposit)
        tvAvailability = findViewById(R.id.availability)
        tvDescription = findViewById(R.id.description)
        reserveBtn = findViewById(R.id.reserveBtn)
        messageBtn = findViewById(R.id.messageBtn)

        val listingId = intent.getStringExtra("listing_id")
        if (listingId == null) {
            Toast.makeText(this, "Listing not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        viewModel.loadListing(listingId)
        observeViewModel()

        reserveBtn.setOnClickListener {
            val listing = viewModel.listing.value
            if (listing == null) {
                Toast.makeText(this, "Loading listing, please wait…", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (listing.isReserved) {
                Toast.makeText(this, "This listing is already reserved", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            reserveBtn.isEnabled = false
            viewModel.reserveListing { success ->
                reserveBtn.isEnabled = true
                if (success) {
                    Toast.makeText(this, "Reserved successfully!", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, PaymentActivity::class.java))
                } else {
                    Toast.makeText(this, "Could not reserve. Please try again.", Toast.LENGTH_SHORT).show()
                }
            }
        }

        messageBtn.setOnClickListener {
            startActivity(Intent(this, ChatActivity::class.java))
        }
    }

    private fun observeViewModel() {
        viewModel.listing.observe(this) { listing ->
            if (listing == null) return@observe
            tvTitle.text = listing.title
            tvLocation.text = listing.location
            tvPrice.text = "P ${listing.price}/month"
            tvDeposit.text = "Deposit: P ${listing.deposit}"
            tvAvailability.text = "Available from: ${listing.availableDate}"
            tvDescription.text = listing.description.ifBlank { "No description provided." }

            if (listing.isReserved) {
                reserveBtn.isEnabled = false
                reserveBtn.text = "Already Reserved"
            } else {
                reserveBtn.isEnabled = true
                reserveBtn.text = "Reserve Now"
            }
        }
    }
}

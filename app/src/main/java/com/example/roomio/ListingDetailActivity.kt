package com.example.roomio

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.android.material.button.MaterialButton
import com.example.roomio.viewmodel.ListingViewModel

class ListingDetailActivity : AppCompatActivity() {

    private val viewModel: ListingViewModel by viewModels()

    private lateinit var listingImage: ImageView
    private lateinit var tvTitle: TextView
    private lateinit var tvLocation: TextView
    private lateinit var tvPrice: TextView
    private lateinit var tvDeposit: TextView
    private lateinit var tvAvailability: TextView
    private lateinit var tvDescription: TextView
    private lateinit var tvStatusBadge: TextView
    private lateinit var reserveBtn: MaterialButton
    private lateinit var messageBtn: MaterialButton
    private lateinit var btnBack: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_listing_detail)

        listingImage = findViewById(R.id.listingImage)
        tvTitle = findViewById(R.id.title)
        tvLocation = findViewById(R.id.location)
        tvPrice = findViewById(R.id.price)
        tvDeposit = findViewById(R.id.deposit)
        tvAvailability = findViewById(R.id.availability)
        tvDescription = findViewById(R.id.description)
        tvStatusBadge = findViewById(R.id.tvStatusBadge)
        reserveBtn = findViewById(R.id.reserveBtn)
        messageBtn = findViewById(R.id.messageBtn)
        btnBack = findViewById(R.id.btnBack)

        btnBack.setOnClickListener { finish() }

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
            val intent = Intent(this, PaymentActivity::class.java).apply {
                putExtra("listing_id", listing.id)
                putExtra("listing_title", listing.title)
                putExtra("listing_location", listing.location)
                putExtra("listing_deposit", listing.deposit)
                putExtra("listing_image_url", listing.imageUrl)
                putExtra("landlord_id", listing.landlordId)
            }
            reserveBtn.isEnabled = true
            startActivity(intent)
        }

        messageBtn.setOnClickListener {
            val listing = viewModel.listing.value
            val intent = Intent(this, ChatActivity::class.java).apply {
                putExtra("landlord_id", listing?.landlordId ?: "")
                putExtra("listing_id", listing?.id ?: "")
                putExtra("listing_title", listing?.title ?: "")
            }
            startActivity(intent)
        }
    }

    private fun observeViewModel() {
        viewModel.listing.observe(this) { listing ->
            if (listing == null) return@observe

            tvTitle.text = listing.title
            tvLocation.text = listing.location
            tvPrice.text = "P ${String.format("%,d", listing.price)}"
            tvDeposit.text = "P ${String.format("%,d", listing.deposit)}"
            tvAvailability.text = listing.availableDate
            tvDescription.text = listing.description.ifBlank { "No description provided." }

            if (listing.isReserved) {
                tvStatusBadge.text = "Reserved"
                tvStatusBadge.setBackgroundResource(R.drawable.tag_reserved_bg)
                reserveBtn.isEnabled = false
                reserveBtn.text = "Already Reserved"
            } else {
                tvStatusBadge.text = "Available"
                tvStatusBadge.setBackgroundResource(R.drawable.tag_available_bg)
                reserveBtn.isEnabled = true
                reserveBtn.text = "Reserve Now"
            }

            // Load image via Cloudinary
            val imageUrl = CloudinaryConfig.buildUrl(listing.imageUrl, width = 800, height = 560)
            Glide.with(this)
                .load(imageUrl.ifBlank { null })
                .placeholder(R.color.border_gray)
                .error(R.color.border_gray)
                .centerCrop()
                .into(listingImage)
        }
    }
}

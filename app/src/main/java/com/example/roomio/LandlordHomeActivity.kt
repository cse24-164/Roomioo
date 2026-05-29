package com.example.roomio

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.auth.FirebaseAuth

class LandlordHomeActivity : AppCompatActivity() {

    private val viewModel: LandlordHomeViewModel by viewModels()

    private lateinit var tvWelcome: TextView
    private lateinit var tvActiveListings: TextView
    private lateinit var tvPendingInquiries: TextView
    private lateinit var tvTotalEarnings: TextView
    private lateinit var rvListings: RecyclerView
    private lateinit var rvInquiries: RecyclerView
    private lateinit var fabAddListing: FloatingActionButton
    private lateinit var tvViewAll: TextView

    // Bottom nav
    private lateinit var navDashboard: LinearLayout
    private lateinit var navProperties: LinearLayout
    private lateinit var navInquiries: LinearLayout
    private lateinit var navProfile: LinearLayout

    private lateinit var listingsAdapter: ListingsAdapter
    private lateinit var inquiriesAdapter: InquiriesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_landlord_home)

        initViews()
        setupRecyclerViews()
        observeViewModel()
        setupListeners()

        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid != null) {
            viewModel.loadFromFirebase(uid)
        }
    }

    private fun initViews() {
        tvWelcome = findViewById(R.id.tvWelcome)
        tvActiveListings = findViewById(R.id.tvActiveListings)
        tvPendingInquiries = findViewById(R.id.tvPendingInquiries)
        tvTotalEarnings = findViewById(R.id.tvTotalEarnings)
        rvListings = findViewById(R.id.rvListings)
        rvInquiries = findViewById(R.id.rvInquiries)
        fabAddListing = findViewById(R.id.fabAddListing)
        tvViewAll = findViewById(R.id.tvViewAll)
        navDashboard = findViewById(R.id.navDashboard)
        navProperties = findViewById(R.id.navProperties)
        navInquiries = findViewById(R.id.navInquiries)
        navProfile = findViewById(R.id.navProfile)
    }

    private fun setupRecyclerViews() {
        listingsAdapter = ListingsAdapter { listingId ->
            viewModel.onEditListing(listingId)
            Toast.makeText(this, "Edit listing: $listingId", Toast.LENGTH_SHORT).show()
        }
        rvListings.layoutManager = LinearLayoutManager(this)
        rvListings.adapter = listingsAdapter

        inquiriesAdapter = InquiriesAdapter { inquiryId ->
            viewModel.onReplyInquiry(inquiryId)
            startActivity(Intent(this, ChatActivity::class.java))
        }
        rvInquiries.layoutManager = LinearLayoutManager(this)
        rvInquiries.adapter = inquiriesAdapter
    }

    private fun observeViewModel() {
        viewModel.state.observe(this) { state ->
            tvWelcome.text = "Welcome back, ${state.landlordName}"
            tvActiveListings.text = state.activeListings.toString()
            tvPendingInquiries.text = state.pendingInquiries.toString()
            tvTotalEarnings.text = state.totalEarnings
            listingsAdapter.submitList(state.listings)
            inquiriesAdapter.submitList(state.inquiries)
        }
    }

    private fun setupListeners() {
        fabAddListing.setOnClickListener {
            // TODO: Navigate to AddListingActivity
            Toast.makeText(this, "Add new listing", Toast.LENGTH_SHORT).show()
        }

        tvViewAll.setOnClickListener {
            startActivity(Intent(this, AllListingsActivity::class.java))
        }

        navDashboard.setOnClickListener { /* already here */ }
        navProperties.setOnClickListener {
            Toast.makeText(this, "Properties", Toast.LENGTH_SHORT).show()
        }
        navInquiries.setOnClickListener {
            Toast.makeText(this, "Inquiries", Toast.LENGTH_SHORT).show()
        }
        navProfile.setOnClickListener {
            startActivity(Intent(this, LandlordProfileActivity::class.java))
        }
    }
}

// ─── Listings Adapter ────────────────────────────────────────────────────────

private val LISTING_ITEM_DIFF = object : DiffUtil.ItemCallback<ListingItem>() {
    override fun areItemsTheSame(a: ListingItem, b: ListingItem) = a.id == b.id
    override fun areContentsTheSame(a: ListingItem, b: ListingItem) = a == b
}

private val INQUIRY_ITEM_DIFF = object : DiffUtil.ItemCallback<InquiryItem>() {
    override fun areItemsTheSame(a: InquiryItem, b: InquiryItem) = a.id == b.id
    override fun areContentsTheSame(a: InquiryItem, b: InquiryItem) = a == b
}

class ListingsAdapter(
    private val onEdit: (String) -> Unit
) : ListAdapter<ListingItem, ListingsAdapter.ViewHolder>(LISTING_ITEM_DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_landlord_listing, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val ivImage: ImageView = view.findViewById(R.id.ivPropertyImage)
        private val tvName: TextView = view.findViewById(R.id.tvPropertyName)
        private val tvLocation: TextView = view.findViewById(R.id.tvLocation)
        private val tvPrice: TextView = view.findViewById(R.id.tvPrice)
        private val tvStatus: TextView = view.findViewById(R.id.tvStatus)
        private val btnEdit: ImageButton = view.findViewById(R.id.btnEdit)

        fun bind(item: ListingItem) {
            tvName.text = item.name
            tvLocation.text = item.location
            tvPrice.text = item.price
            tvStatus.text = item.status

            if (item.status == "AVAILABLE") {
                tvStatus.setTextColor(Color.parseColor("#4CAF50"))
                tvStatus.setBackgroundResource(R.drawable.tag_available_bg)
            } else {
                tvStatus.setTextColor(Color.parseColor("#E8560A"))
                tvStatus.setBackgroundResource(R.drawable.tag_reserved_bg)
            }

            val url = CloudinaryConfig.buildUrl(item.imageUrl, width = 180, height = 160)
            Glide.with(ivImage)
                .load(url.ifBlank { null })
                .placeholder(R.color.border_gray)
                .error(R.color.border_gray)
                .transition(DrawableTransitionOptions.withCrossFade())
                .centerCrop()
                .into(ivImage)

            btnEdit.setOnClickListener { onEdit(item.id) }
        }
    }
}

// ─── Inquiries Adapter ───────────────────────────────────────────────────────

class InquiriesAdapter(
    private val onReply: (String) -> Unit
) : ListAdapter<InquiryItem, InquiriesAdapter.ViewHolder>(INQUIRY_ITEM_DIFF) {

    private val avatarColors = listOf(
        "#9E9E9E", "#78909C", "#8D6E63", "#7986CB", "#4DB6AC"
    )

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_inquiry, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position), avatarColors[position % avatarColors.size])
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val tvInitials: TextView = view.findViewById(R.id.tvAvatarInitials)
        private val tvName: TextView = view.findViewById(R.id.tvInquirerName)
        private val tvTime: TextView = view.findViewById(R.id.tvTime)
        private val tvMessage: TextView = view.findViewById(R.id.tvMessage)
        private val tvReply: TextView = view.findViewById(R.id.tvReplyNow)

        fun bind(item: InquiryItem, color: String) {
            tvInitials.text = item.initials
            tvInitials.setBackgroundColor(Color.parseColor(color))
            tvName.text = item.inquirerName
            tvTime.text = item.time
            tvMessage.text = item.message
            tvReply.setOnClickListener { onReply(item.id) }
        }
    }
}
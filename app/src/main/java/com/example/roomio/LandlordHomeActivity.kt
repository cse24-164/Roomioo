package com.example.roomio

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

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
            // TODO: Navigate to ChatActivity
            Toast.makeText(this, "Reply to inquiry: $inquiryId", Toast.LENGTH_SHORT).show()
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
            // TODO: Navigate to AllListingsActivity
            Toast.makeText(this, "View all listings", Toast.LENGTH_SHORT).show()
        }

        navDashboard.setOnClickListener { /* already here */ }
        navProperties.setOnClickListener {
            Toast.makeText(this, "Properties", Toast.LENGTH_SHORT).show()
        }
        navInquiries.setOnClickListener {
            Toast.makeText(this, "Inquiries", Toast.LENGTH_SHORT).show()
        }
        navProfile.setOnClickListener {
            Toast.makeText(this, "Profile", Toast.LENGTH_SHORT).show()
        }
    }
}

// ─── Listings Adapter ────────────────────────────────────────────────────────

class ListingsAdapter(
    private val onEdit: (String) -> Unit
) : RecyclerView.Adapter<ListingsAdapter.ViewHolder>() {

    private var items: List<ListingItem> = emptyList()

    fun submitList(list: List<ListingItem>) {
        items = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_landlord_listing, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount() = items.size

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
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

            btnEdit.setOnClickListener { onEdit(item.id) }
        }
    }
}

// ─── Inquiries Adapter ───────────────────────────────────────────────────────

class InquiriesAdapter(
    private val onReply: (String) -> Unit
) : RecyclerView.Adapter<InquiriesAdapter.ViewHolder>() {

    private var items: List<InquiryItem> = emptyList()

    private val avatarColors = listOf(
        "#9E9E9E", "#78909C", "#8D6E63", "#7986CB", "#4DB6AC"
    )

    fun submitList(list: List<InquiryItem>) {
        items = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_inquiry, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position], avatarColors[position % avatarColors.size])
    }

    override fun getItemCount() = items.size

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
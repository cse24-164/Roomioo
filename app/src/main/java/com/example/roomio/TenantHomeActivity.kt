package com.example.roomio

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textfield.TextInputEditText

class TenantHomeActivity : AppCompatActivity() {

    private val viewModel: TenantHomeViewModel by viewModels()

    private lateinit var tvUserName: TextView
    private lateinit var etSearch: TextInputEditText
    private lateinit var rvFeatured: RecyclerView
    private lateinit var rvNearby: RecyclerView
    private lateinit var tvSeeAll: TextView
    private lateinit var tvSeeAllNearby: TextView

    // Category chips
    private lateinit var catAll: TextView
    private lateinit var catStudio: TextView
    private lateinit var catSingle: TextView
    private lateinit var catShared: TextView
    private lateinit var catApartment: TextView

    // Bottom nav
    private lateinit var navExplore: LinearLayout
    private lateinit var navSaved: LinearLayout
    private lateinit var navMessages: LinearLayout
    private lateinit var navProfile: LinearLayout

    private lateinit var featuredAdapter: FeaturedListingAdapter
    private lateinit var nearbyAdapter: NearbyListingAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tenant_home)

        initViews()
        setupRecyclerViews()
        observeViewModel()
        setupListeners()

        viewModel.loadFromFirebase()
    }

    private fun initViews() {
        tvUserName = findViewById(R.id.tvUserName)
        etSearch = findViewById(R.id.etSearch)
        rvFeatured = findViewById(R.id.rvFeatured)
        rvNearby = findViewById(R.id.rvNearby)
        tvSeeAll = findViewById(R.id.tvSeeAll)
        tvSeeAllNearby = findViewById(R.id.tvSeeAllNearby)
        catAll = findViewById(R.id.catAll)
        catStudio = findViewById(R.id.catStudio)
        catSingle = findViewById(R.id.catSingle)
        catShared = findViewById(R.id.catShared)
        catApartment = findViewById(R.id.catApartment)
        navExplore = findViewById(R.id.navExplore)
        navSaved = findViewById(R.id.navSaved)
        navMessages = findViewById(R.id.navMessages)
        navProfile = findViewById(R.id.navProfile)
    }

    private fun setupRecyclerViews() {
        featuredAdapter = FeaturedListingAdapter { listing ->
            // TODO: Navigate to ListingDetailActivity
            Toast.makeText(this, "Tapped: ${listing.name}", Toast.LENGTH_SHORT).show()
        }
        rvFeatured.layoutManager = LinearLayoutManager(
            this, LinearLayoutManager.HORIZONTAL, false
        )
        rvFeatured.adapter = featuredAdapter

        nearbyAdapter = NearbyListingAdapter { listing ->
            // TODO: Navigate to ListingDetailActivity
            Toast.makeText(this, "Tapped: ${listing.name}", Toast.LENGTH_SHORT).show()
        }
        rvNearby.layoutManager = LinearLayoutManager(this)
        rvNearby.adapter = nearbyAdapter
    }

    private fun observeViewModel() {
        viewModel.state.observe(this) { state ->
            tvUserName.text = state.userName
            featuredAdapter.submitList(state.featuredListings)
            nearbyAdapter.submitList(state.nearbyListings)
            updateCategoryUI(state.selectedCategory)
        }
    }

    private fun setupListeners() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                viewModel.onSearch(s.toString())
            }
        })

        catAll.setOnClickListener { viewModel.onCategorySelected("All") }
        catStudio.setOnClickListener { viewModel.onCategorySelected("Studio") }
        catSingle.setOnClickListener { viewModel.onCategorySelected("Single Room") }
        catShared.setOnClickListener { viewModel.onCategorySelected("Shared") }
        catApartment.setOnClickListener { viewModel.onCategorySelected("Apartment") }

        tvSeeAll.setOnClickListener {
            Toast.makeText(this, "See all featured", Toast.LENGTH_SHORT).show()
        }
        tvSeeAllNearby.setOnClickListener {
            Toast.makeText(this, "See all nearby", Toast.LENGTH_SHORT).show()
        }

        navExplore.setOnClickListener { /* already here */ }
        navSaved.setOnClickListener {
            Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show()
        }
        navMessages.setOnClickListener {
            startActivity(android.content.Intent(this, ChatActivity::class.java))
        }
        navProfile.setOnClickListener {
            Toast.makeText(this, "Profile", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateCategoryUI(selected: String) {
        val categories = mapOf(
            "All" to catAll,
            "Studio" to catStudio,
            "Single Room" to catSingle,
            "Shared" to catShared,
            "Apartment" to catApartment
        )
        categories.forEach { (name, view) ->
            if (name == selected) {
                view.setBackgroundResource(R.drawable.category_selected_bg)
                view.setTextColor(getColor(R.color.white))
            } else {
                view.setBackgroundResource(R.drawable.category_unselected_bg)
                view.setTextColor(getColor(R.color.text_dark))
            }
        }
    }
}

// ─── Featured Adapter ────────────────────────────────────────────────────────

class FeaturedListingAdapter(
    private val onClick: (TenantListing) -> Unit
) : RecyclerView.Adapter<FeaturedListingAdapter.ViewHolder>() {

    private var items: List<TenantListing> = emptyList()

    fun submitList(list: List<TenantListing>) {
        items = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_listing_featured, parent, false)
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
        private val btnFavorite: ImageButton = view.findViewById(R.id.btnFavorite)

        fun bind(item: TenantListing) {
            tvName.text = item.name
            tvLocation.text = item.location
            tvPrice.text = item.price
            itemView.setOnClickListener { onClick(item) }
            btnFavorite.setOnClickListener {
                Toast.makeText(itemView.context, "Saved!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

// ─── Nearby Adapter ──────────────────────────────────────────────────────────

class NearbyListingAdapter(
    private val onClick: (TenantListing) -> Unit
) : RecyclerView.Adapter<NearbyListingAdapter.ViewHolder>() {

    private var items: List<TenantListing> = emptyList()

    fun submitList(list: List<TenantListing>) {
        items = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_listing_nearby, parent, false)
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
        private val tvBadge: TextView = view.findViewById(R.id.tvBadge)

        fun bind(item: TenantListing) {
            tvName.text = item.name
            tvLocation.text = item.location
            tvPrice.text = item.price
            tvBadge.text = item.status
            itemView.setOnClickListener { onClick(item) }
        }
    }
}
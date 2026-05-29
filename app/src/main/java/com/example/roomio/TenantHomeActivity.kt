package com.example.roomio

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.google.android.material.textfield.TextInputEditText

class TenantHomeActivity : AppCompatActivity() {

    private val viewModel: TenantHomeViewModel by viewModels()

    private lateinit var tvUserName: TextView
    private lateinit var etSearch: TextInputEditText
    private lateinit var btnFilter: ImageButton
    private lateinit var tvFilterBadge: TextView
    private lateinit var rvFeatured: RecyclerView
    private lateinit var rvNearby: RecyclerView
    private lateinit var tvSeeAll: TextView
    private lateinit var tvSeeAllNearby: TextView
    private lateinit var sectionFeatured: LinearLayout
    private lateinit var sectionNearby: LinearLayout
    private lateinit var emptyState: LinearLayout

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

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* best-effort */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tenant_home)

        initViews()
        setupRecyclerViews()
        observeViewModel()
        setupListeners()
        requestNotificationPermission()

        viewModel.loadFromFirebase()
    }

    private fun initViews() {
        tvUserName      = findViewById(R.id.tvUserName)
        etSearch        = findViewById(R.id.etSearch)
        btnFilter       = findViewById(R.id.btnFilter)
        tvFilterBadge   = findViewById(R.id.tvFilterBadge)
        rvFeatured      = findViewById(R.id.rvFeatured)
        rvNearby        = findViewById(R.id.rvNearby)
        tvSeeAll        = findViewById(R.id.tvSeeAll)
        tvSeeAllNearby  = findViewById(R.id.tvSeeAllNearby)
        sectionFeatured = findViewById(R.id.sectionFeatured)
        sectionNearby   = findViewById(R.id.sectionNearby)
        emptyState      = findViewById(R.id.emptyState)
        catAll          = findViewById(R.id.catAll)
        catStudio       = findViewById(R.id.catStudio)
        catSingle       = findViewById(R.id.catSingle)
        catShared       = findViewById(R.id.catShared)
        catApartment    = findViewById(R.id.catApartment)
        navExplore      = findViewById(R.id.navExplore)
        navSaved        = findViewById(R.id.navSaved)
        navMessages     = findViewById(R.id.navMessages)
        navProfile      = findViewById(R.id.navProfile)
    }

    private fun setupRecyclerViews() {
        featuredAdapter = FeaturedListingAdapter(
            onClick = { listing -> openListingDetail(listing.id) },
            onSave  = { listing -> viewModel.toggleSave(listing) }
        )
        rvFeatured.layoutManager = LinearLayoutManager(
            this, LinearLayoutManager.HORIZONTAL, false
        )
        rvFeatured.adapter = featuredAdapter

        nearbyAdapter = NearbyListingAdapter(
            onClick = { listing -> openListingDetail(listing.id) },
            onSave  = { listing -> viewModel.toggleSave(listing) }
        )
        rvNearby.layoutManager = LinearLayoutManager(this)
        rvNearby.adapter = nearbyAdapter
    }

    private fun openListingDetail(listingId: String) {
        startActivity(
            Intent(this, ListingDetailActivity::class.java)
                .putExtra("listing_id", listingId)
        )
    }

    private fun observeViewModel() {
        viewModel.state.observe(this) { state ->
            tvUserName.text = state.userName
            featuredAdapter.submitList(state.featuredListings)
            nearbyAdapter.submitList(state.nearbyListings)
            updateCategoryUI(state.selectedCategory)

            val showEmpty = state.isEmpty && !state.isLoading
            emptyState.visibility      = if (showEmpty) View.VISIBLE else View.GONE
            sectionFeatured.visibility = if (showEmpty) View.GONE    else View.VISIBLE
            rvFeatured.visibility      = if (showEmpty) View.GONE    else View.VISIBLE
            sectionNearby.visibility   = if (showEmpty) View.GONE    else View.VISIBLE
            rvNearby.visibility        = if (showEmpty) View.GONE    else View.VISIBLE

            updateFilterBadge(state.activeFilterCount)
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

        btnFilter.setOnClickListener { showFilterSheet() }

        catAll.setOnClickListener       { viewModel.onCategorySelected("All") }
        catStudio.setOnClickListener    { viewModel.onCategorySelected("Studio") }
        catSingle.setOnClickListener    { viewModel.onCategorySelected("Single Room") }
        catShared.setOnClickListener    { viewModel.onCategorySelected("Shared") }
        catApartment.setOnClickListener { viewModel.onCategorySelected("Apartment") }

        tvSeeAll.setOnClickListener {
            startActivity(Intent(this, AllListingsActivity::class.java))
        }
        tvSeeAllNearby.setOnClickListener {
            startActivity(Intent(this, AllListingsActivity::class.java))
        }

        navExplore.setOnClickListener  { /* already here */ }
        navSaved.setOnClickListener    { startActivity(Intent(this, SavedListingsActivity::class.java)) }
        navMessages.setOnClickListener { startActivity(Intent(this, ConversationsActivity::class.java)) }
        navProfile.setOnClickListener  { startActivity(Intent(this, TenantProfileActivity::class.java)) }
    }

    private fun showFilterSheet() {
        val currentFilter = viewModel.activeFilter.value ?: return
        FilterBottomSheetFragment.newInstance(
            filter  = currentFilter,
            onApply = { filter -> viewModel.applyFilter(filter) },
            onClear = { viewModel.clearFilter() }
        ).show(supportFragmentManager, "filter")
    }

    private fun updateFilterBadge(count: Int) {
        if (count > 0) {
            tvFilterBadge.text       = count.toString()
            tvFilterBadge.visibility = View.VISIBLE
        } else {
            tvFilterBadge.visibility = View.GONE
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun updateCategoryUI(selected: String) {
        val categories = mapOf(
            "All"         to catAll,
            "Studio"      to catStudio,
            "Single Room" to catSingle,
            "Shared"      to catShared,
            "Apartment"   to catApartment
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

private val TENANT_LISTING_DIFF = object : DiffUtil.ItemCallback<TenantListing>() {
    override fun areItemsTheSame(a: TenantListing, b: TenantListing) = a.id == b.id
    override fun areContentsTheSame(a: TenantListing, b: TenantListing) = a == b
}

class FeaturedListingAdapter(
    private val onClick: (TenantListing) -> Unit,
    private val onSave:  (TenantListing) -> Unit
) : ListAdapter<TenantListing, FeaturedListingAdapter.ViewHolder>(TENANT_LISTING_DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_listing_featured, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val ivImage: ImageView  = view.findViewById(R.id.ivPropertyImage)
        private val tvName: TextView    = view.findViewById(R.id.tvPropertyName)
        private val tvLocation: TextView = view.findViewById(R.id.tvLocation)
        private val tvPrice: TextView   = view.findViewById(R.id.tvPrice)
        private val btnFavorite: ImageButton = view.findViewById(R.id.btnFavorite)

        fun bind(item: TenantListing) {
            tvName.text     = item.name
            tvLocation.text = item.location
            tvPrice.text    = item.price

            btnFavorite.setImageResource(
                if (item.isSaved) R.drawable.ic_favorite else R.drawable.ic_favorite_border
            )

            val url = CloudinaryConfig.buildUrl(item.imageUrl, width = 400, height = 260)
            Glide.with(ivImage)
                .load(url.ifBlank { null })
                .placeholder(R.color.border_gray)
                .error(R.color.border_gray)
                .transition(DrawableTransitionOptions.withCrossFade())
                .centerCrop()
                .into(ivImage)

            itemView.setOnClickListener { onClick(item) }
            btnFavorite.setOnClickListener { onSave(item) }
        }
    }
}

// ─── Nearby Adapter ──────────────────────────────────────────────────────────

class NearbyListingAdapter(
    private val onClick: (TenantListing) -> Unit,
    private val onSave:  (TenantListing) -> Unit
) : ListAdapter<TenantListing, NearbyListingAdapter.ViewHolder>(TENANT_LISTING_DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_listing_nearby, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val ivImage: ImageView   = view.findViewById(R.id.ivPropertyImage)
        private val tvName: TextView     = view.findViewById(R.id.tvPropertyName)
        private val tvLocation: TextView = view.findViewById(R.id.tvLocation)
        private val tvPrice: TextView    = view.findViewById(R.id.tvPrice)
        private val tvBadge: TextView    = view.findViewById(R.id.tvBadge)
        private val btnFavorite: ImageButton = view.findViewById(R.id.btnFavorite)

        fun bind(item: TenantListing) {
            tvName.text     = item.name
            tvLocation.text = item.location
            tvPrice.text    = item.price
            tvBadge.text    = item.status

            btnFavorite.setImageResource(
                if (item.isSaved) R.drawable.ic_favorite else R.drawable.ic_favorite_border
            )

            val url = CloudinaryConfig.buildUrl(item.imageUrl, width = 180, height = 160)
            Glide.with(ivImage)
                .load(url.ifBlank { null })
                .placeholder(R.color.border_gray)
                .error(R.color.border_gray)
                .transition(DrawableTransitionOptions.withCrossFade())
                .centerCrop()
                .into(ivImage)

            itemView.setOnClickListener { onClick(item) }
            btnFavorite.setOnClickListener { onSave(item) }
        }
    }
}

package com.example.roomio

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class TenantDashboardActivity : AppCompatActivity() {

    private val viewModel: TenantDashboardViewModel by viewModels()

    private lateinit var tvHello: TextView
    private lateinit var tvLeaseStatus: TextView
    private lateinit var tvLeasePropertyName: TextView
    private lateinit var tvLeaseAddress: TextView
    private lateinit var tvDepositAmount: TextView
    private lateinit var tvNextPayment: TextView
    private lateinit var btnViewLease: com.google.android.material.button.MaterialButton
    private lateinit var rvSavedProperties: RecyclerView
    private lateinit var rvActivity: RecyclerView
    private lateinit var tvSeeAllSaved: TextView

    // Quick actions
    private lateinit var actionPayDeposit: LinearLayout
    private lateinit var actionMaintenance: LinearLayout
    private lateinit var actionMessages: LinearLayout
    private lateinit var actionDocuments: LinearLayout

    // Bottom nav
    private lateinit var navHome: LinearLayout
    private lateinit var navSaved: LinearLayout
    private lateinit var navMyLease: LinearLayout
    private lateinit var navMessages: LinearLayout

    private lateinit var savedAdapter: FeaturedListingAdapter
    private lateinit var activityAdapter: ActivityAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tenant_dashboard)

        initViews()
        setupRecyclerViews()
        observeViewModel()
        setupListeners()
    }

    private fun initViews() {
        tvHello = findViewById(R.id.tvHello)
        tvLeaseStatus = findViewById(R.id.tvLeaseStatus)
        tvLeasePropertyName = findViewById(R.id.tvLeasePropertyName)
        tvLeaseAddress = findViewById(R.id.tvLeaseAddress)
        tvDepositAmount = findViewById(R.id.tvDepositAmount)
        tvNextPayment = findViewById(R.id.tvNextPayment)
        btnViewLease = findViewById(R.id.btnViewLease)
        rvSavedProperties = findViewById(R.id.rvSavedProperties)
        rvActivity = findViewById(R.id.rvActivity)
        tvSeeAllSaved = findViewById(R.id.tvSeeAllSaved)
        actionPayDeposit = findViewById(R.id.actionPayDeposit)
        actionMaintenance = findViewById(R.id.actionMaintenance)
        actionMessages = findViewById(R.id.actionMessages)
        actionDocuments = findViewById(R.id.actionDocuments)
        navHome = findViewById(R.id.navHome)
        navSaved = findViewById(R.id.navSaved)
        navMyLease = findViewById(R.id.navMyLease)
        navMessages = findViewById(R.id.navMessages)
    }

    private fun setupRecyclerViews() {
        savedAdapter = FeaturedListingAdapter { listing ->
            Toast.makeText(this, "Tapped: ${listing.name}", Toast.LENGTH_SHORT).show()
        }
        rvSavedProperties.layoutManager = LinearLayoutManager(
            this, LinearLayoutManager.HORIZONTAL, false
        )
        rvSavedProperties.adapter = savedAdapter

        activityAdapter = ActivityAdapter()
        rvActivity.layoutManager = LinearLayoutManager(this)
        rvActivity.adapter = activityAdapter
    }

    private fun observeViewModel() {
        viewModel.state.observe(this) { state ->
            tvHello.text = "Hello, ${state.tenantName}"
            tvLeaseStatus.text = state.activeLease.status
            tvLeasePropertyName.text = state.activeLease.propertyName
            tvLeaseAddress.text = state.activeLease.address
            tvDepositAmount.text = state.activeLease.depositAmount
            tvNextPayment.text = state.activeLease.nextPaymentDate
            savedAdapter.submitList(state.savedProperties)
            activityAdapter.submitList(state.recentActivity)
        }
    }

    private fun setupListeners() {
        btnViewLease.setOnClickListener {
            // TODO: Navigate to lease detail screen
            Toast.makeText(this, "View Lease Agreement", Toast.LENGTH_SHORT).show()
        }

        actionPayDeposit.setOnClickListener {
            startActivity(Intent(this, PaymentActivity::class.java))
        }

        actionMaintenance.setOnClickListener {
            Toast.makeText(this, "Maintenance request coming soon", Toast.LENGTH_SHORT).show()
        }

        actionMessages.setOnClickListener {
            startActivity(Intent(this, ChatActivity::class.java))
        }

        actionDocuments.setOnClickListener {
            Toast.makeText(this, "Documents coming soon", Toast.LENGTH_SHORT).show()
        }

        tvSeeAllSaved.setOnClickListener {
            startActivity(Intent(this, TenantHomeActivity::class.java))
        }

        navHome.setOnClickListener { /* already here */ }
        navSaved.setOnClickListener {
            Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show()
        }
        navMyLease.setOnClickListener {
            Toast.makeText(this, "My Lease", Toast.LENGTH_SHORT).show()
        }
        navMessages.setOnClickListener {
            startActivity(Intent(this, ChatActivity::class.java))
        }
    }
}

// ─── Activity Adapter ────────────────────────────────────────────────────────

class ActivityAdapter : RecyclerView.Adapter<ActivityAdapter.ViewHolder>() {

    private var items: List<ActivityItem> = emptyList()

    fun submitList(list: List<ActivityItem>) {
        items = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_activity, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
        // Add divider visibility
        holder.setDivider(position < items.size - 1)
    }

    override fun getItemCount() = items.size

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val ivIcon: ImageView = view.findViewById(R.id.ivActivityIcon)
        private val tvTitle: TextView = view.findViewById(R.id.tvActivityTitle)
        private val tvDesc: TextView = view.findViewById(R.id.tvActivityDesc)
        private val tvTime: TextView = view.findViewById(R.id.tvActivityTime)
        private val divider: View = view.findViewById(R.id.divider)

        fun bind(item: ActivityItem) {
            tvTitle.text = item.title
            tvDesc.text = item.description
            tvTime.text = item.time

            if (item.iconType == "invoice") {
                ivIcon.setImageResource(R.drawable.ic_insert_drive_file)
            } else {
                ivIcon.setImageResource(R.drawable.ic_person)
            }
        }

        fun setDivider(show: Boolean) {
            divider.visibility = if (show) View.VISIBLE else View.GONE
        }
    }
}
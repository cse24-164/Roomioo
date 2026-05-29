package com.example.roomio

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class PaymentActivity : AppCompatActivity() {

    private val viewModel: PaymentViewModel by viewModels()

    private lateinit var btnBack: ImageButton
    private lateinit var ivPropertyImage: ImageView
    private lateinit var tvPropertyName: TextView
    private lateinit var tvPropertyLocation: TextView
    private lateinit var tvCheckIn: TextView
    private lateinit var tvDuration: TextView
    private lateinit var tvRoomNumber: TextView
    private lateinit var tvTenantName: TextView
    private lateinit var tvStudentId: TextView
    private lateinit var tvDeposit: TextView
    private lateinit var tvServiceFee: TextView
    private lateinit var tvTotal: TextView
    private lateinit var btnPay: MaterialButton

    private lateinit var layoutCardOption: LinearLayout
    private lateinit var layoutMobileMoneyOption: LinearLayout
    private lateinit var rbCard: RadioButton
    private lateinit var rbMobileMoney: RadioButton

    private lateinit var layoutCardFields: LinearLayout
    private lateinit var tilCardholderName: TextInputLayout
    private lateinit var tilCardNumber: TextInputLayout
    private lateinit var tilExpiry: TextInputLayout
    private lateinit var tilCvv: TextInputLayout
    private lateinit var etCardholderName: TextInputEditText
    private lateinit var etCardNumber: TextInputEditText
    private lateinit var etExpiry: TextInputEditText
    private lateinit var etCvv: TextInputEditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment)

        initViews()

        // Load listing data from the intent
        val listingId = intent.getStringExtra("listing_id") ?: ""
        val listingTitle = intent.getStringExtra("listing_title") ?: ""
        val listingLocation = intent.getStringExtra("listing_location") ?: ""
        val deposit = intent.getIntExtra("listing_deposit", 2500)
        val imageUrl = intent.getStringExtra("listing_image_url") ?: ""
        val landlordId = intent.getStringExtra("landlord_id") ?: ""

        viewModel.loadListingData(listingId, listingTitle, listingLocation, deposit, imageUrl, landlordId)

        observeViewModel()
        setupListeners()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        ivPropertyImage = findViewById(R.id.ivPropertyImage)
        tvPropertyName = findViewById(R.id.tvPropertyName)
        tvPropertyLocation = findViewById(R.id.tvPropertyLocation)
        tvCheckIn = findViewById(R.id.tvCheckIn)
        tvDuration = findViewById(R.id.tvDuration)
        tvRoomNumber = findViewById(R.id.tvRoomNumber)
        tvTenantName = findViewById(R.id.tvTenantName)
        tvStudentId = findViewById(R.id.tvStudentId)
        tvDeposit = findViewById(R.id.tvDeposit)
        tvServiceFee = findViewById(R.id.tvServiceFee)
        tvTotal = findViewById(R.id.tvTotal)
        btnPay = findViewById(R.id.btnPay)
        layoutCardOption = findViewById(R.id.layoutCardOption)
        layoutMobileMoneyOption = findViewById(R.id.layoutMobileMoneyOption)
        rbCard = findViewById(R.id.rbCard)
        rbMobileMoney = findViewById(R.id.rbMobileMoney)
        layoutCardFields = findViewById(R.id.layoutCardFields)
        tilCardholderName = findViewById(R.id.tilCardholderName)
        tilCardNumber = findViewById(R.id.tilCardNumber)
        tilExpiry = findViewById(R.id.tilExpiry)
        tilCvv = findViewById(R.id.tilCvv)
        etCardholderName = findViewById(R.id.etCardholderName)
        etCardNumber = findViewById(R.id.etCardNumber)
        etExpiry = findViewById(R.id.etExpiry)
        etCvv = findViewById(R.id.etCvv)
    }

    private fun observeViewModel() {
        viewModel.state.observe(this) { state ->
            tvPropertyName.text = state.propertyName
            tvPropertyLocation.text = state.propertyLocation
            tvCheckIn.text = state.checkIn
            tvDuration.text = state.duration
            tvRoomNumber.text = state.roomNumber
            tvTenantName.text = state.tenantName
            tvStudentId.text = state.studentId.ifBlank { "—" }
            tvDeposit.text = state.depositFormatted
            tvServiceFee.text = state.serviceFeeFormatted
            tvTotal.text = state.totalFormatted
            btnPay.text = "🔒  Pay ${state.totalFormatted} Securely"

            // Load property image
            val imgUrl = CloudinaryConfig.buildUrl(state.propertyImageUrl, width = 600, height = 280)
            Glide.with(this)
                .load(imgUrl.ifBlank { null })
                .placeholder(R.color.border_gray)
                .error(R.color.border_gray)
                .centerCrop()
                .into(ivPropertyImage)

            rbCard.isChecked = state.selectedPaymentMethod == PaymentMethod.CARD
            rbMobileMoney.isChecked = state.selectedPaymentMethod == PaymentMethod.MOBILE_MONEY
            layoutCardFields.visibility = if (state.selectedPaymentMethod == PaymentMethod.CARD)
                View.VISIBLE else View.GONE

            btnPay.isEnabled = !state.isLoading

            state.errorMessage?.let {
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
            }

            if (state.paymentSuccess) {
                Toast.makeText(this, "Reservation confirmed! Payment successful.", Toast.LENGTH_LONG).show()
                val intent = Intent(this, TenantHomeActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                startActivity(intent)
                finish()
            }
        }

        viewModel.cardNumber.observe(this) { formatted ->
            if (etCardNumber.text.toString() != formatted) {
                etCardNumber.setText(formatted)
                etCardNumber.setSelection(formatted.length)
            }
        }

        viewModel.expiry.observe(this) { formatted ->
            if (etExpiry.text.toString() != formatted) {
                etExpiry.setText(formatted)
                etExpiry.setSelection(formatted.length)
            }
        }
    }

    private fun setupListeners() {
        btnBack.setOnClickListener { finish() }

        layoutCardOption.setOnClickListener { viewModel.selectPaymentMethod(PaymentMethod.CARD) }
        rbCard.setOnClickListener { viewModel.selectPaymentMethod(PaymentMethod.CARD) }
        layoutMobileMoneyOption.setOnClickListener { viewModel.selectPaymentMethod(PaymentMethod.MOBILE_MONEY) }
        rbMobileMoney.setOnClickListener { viewModel.selectPaymentMethod(PaymentMethod.MOBILE_MONEY) }

        etCardholderName.addTextChangedListener(simpleWatcher { viewModel.onCardholderNameChanged(it) })
        etCardNumber.addTextChangedListener(simpleWatcher { viewModel.onCardNumberChanged(it) })
        etExpiry.addTextChangedListener(simpleWatcher { viewModel.onExpiryChanged(it) })
        etCvv.addTextChangedListener(simpleWatcher { viewModel.onCvvChanged(it) })

        btnPay.setOnClickListener { viewModel.submitPayment() }
    }

    private fun simpleWatcher(onChanged: (String) -> Unit) = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        override fun afterTextChanged(s: Editable?) { onChanged(s.toString()) }
    }
}

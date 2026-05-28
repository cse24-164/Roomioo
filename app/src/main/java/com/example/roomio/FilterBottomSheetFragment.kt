package com.example.roomio

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import com.example.roomio.model.FilterState
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.slider.RangeSlider
import java.text.SimpleDateFormat
import java.util.*

class FilterBottomSheetFragment : BottomSheetDialogFragment() {

    var onApply: ((FilterState) -> Unit)? = null
    var onClear: (() -> Unit)? = null
    private var initialFilter: FilterState = FilterState.DEFAULT

    // ── Views ────────────────────────────────────────────────────────────────
    private lateinit var btnClose: ImageButton
    private lateinit var priceSlider: RangeSlider
    private lateinit var tvPriceRange: TextView
    private lateinit var etLocation: EditText
    private lateinit var rgPropertyType: RadioGroup
    private lateinit var btnPickDate: MaterialButton
    private lateinit var tvSelectedDate: TextView
    private lateinit var cbWifi: CheckBox
    private lateinit var cbSecurity: CheckBox
    private lateinit var cbParking: CheckBox
    private lateinit var cbWater: CheckBox
    private lateinit var cbElectricity: CheckBox
    private lateinit var rgGender: RadioGroup
    private lateinit var rbGenderAny: RadioButton
    private lateinit var rbGenderMale: RadioButton
    private lateinit var rbGenderFemale: RadioButton
    private lateinit var btnClear: MaterialButton
    private lateinit var btnApply: MaterialButton

    private var selectedDate: String = ""

    companion object {
        fun newInstance(
            filter: FilterState,
            onApply: (FilterState) -> Unit,
            onClear: () -> Unit
        ) = FilterBottomSheetFragment().apply {
            this.initialFilter = filter
            this.onApply       = onApply
            this.onClear       = onClear
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_filter_bottom_sheet, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        bindViews(view)
        populateWithInitialFilter()
        setupListeners()
    }

    // ── Binding ──────────────────────────────────────────────────────────────

    private fun bindViews(v: View) {
        btnClose        = v.findViewById(R.id.btnCloseFilter)
        priceSlider = v.findViewById(R.id.priceRangeSlider)
        priceSlider.valueFrom = 0f
        priceSlider.valueTo   = 10_000f
        priceSlider.stepSize  = 100f
        priceSlider.values    = listOf(0f, 10_000f)
        priceSlider.labelBehavior = 2 // LABEL_GONE
        val orange = androidx.core.content.ContextCompat.getColor(requireContext(), R.color.roomio_orange)
        val gray   = androidx.core.content.ContextCompat.getColor(requireContext(), R.color.border_gray)
        priceSlider.thumbTintList        = android.content.res.ColorStateList.valueOf(orange)
        priceSlider.trackActiveTintList  = android.content.res.ColorStateList.valueOf(orange)
        priceSlider.trackInactiveTintList = android.content.res.ColorStateList.valueOf(gray)
        priceSlider.haloTintList         = android.content.res.ColorStateList.valueOf(orange)
        tvPriceRange    = v.findViewById(R.id.tvPriceRange)
        etLocation      = v.findViewById(R.id.etFilterLocation)
        rgPropertyType  = v.findViewById(R.id.rgPropertyType)
        btnPickDate     = v.findViewById(R.id.btnPickDate)
        tvSelectedDate  = v.findViewById(R.id.tvSelectedDate)
        cbWifi          = v.findViewById(R.id.cbWifi)
        cbSecurity      = v.findViewById(R.id.cbSecurity)
        cbParking       = v.findViewById(R.id.cbParking)
        cbWater         = v.findViewById(R.id.cbWater)
        cbElectricity   = v.findViewById(R.id.cbElectricity)
        rgGender        = v.findViewById(R.id.rgGender)
        rbGenderAny     = v.findViewById(R.id.rbGenderAny)
        rbGenderMale    = v.findViewById(R.id.rbGenderMale)
        rbGenderFemale  = v.findViewById(R.id.rbGenderFemale)
        btnClear        = v.findViewById(R.id.btnClearFilters)
        btnApply        = v.findViewById(R.id.btnApplyFilters)
    }

    private fun populateWithInitialFilter() {
        with(initialFilter) {
            // Price slider
            priceSlider.values = listOf(priceMin.toFloat(), priceMax.toFloat())
            updatePriceLabel(priceMin, priceMax)

            // Location
            etLocation.setText(location)

            // Property type radio
            val radioId = when (propertyType) {
                "Studio"      -> R.id.rbStudio
                "Single Room" -> R.id.rbSingleRoom
                "Shared"      -> R.id.rbShared
                "Apartment"   -> R.id.rbApartment
                else          -> R.id.rbTypeAll
            }
            rgPropertyType.check(radioId)

            // Date
            selectedDate = availabilityDate
            tvSelectedDate.text = if (availabilityDate.isBlank()) "Not set" else availabilityDate
            tvSelectedDate.visibility = if (availabilityDate.isBlank()) View.GONE else View.VISIBLE

            // Amenities
            cbWifi.isChecked         = "WiFi"        in amenities
            cbSecurity.isChecked     = "Security"    in amenities
            cbParking.isChecked      = "Parking"     in amenities
            cbWater.isChecked        = "Water"       in amenities
            cbElectricity.isChecked  = "Electricity" in amenities

            // Gender
            when (genderPreference) {
                "Male Only"   -> rgGender.check(R.id.rbGenderMale)
                "Female Only" -> rgGender.check(R.id.rbGenderFemale)
                else          -> rgGender.check(R.id.rbGenderAny)
            }
        }
    }

    // ── Listeners ────────────────────────────────────────────────────────────

    private fun setupListeners() {
        btnClose.setOnClickListener { dismiss() }

        priceSlider.addOnChangeListener { slider, _, _ ->
            val min = slider.values[0].toInt()
            val max = slider.values[1].toInt()
            updatePriceLabel(min, max)
        }

        btnPickDate.setOnClickListener { showDatePicker() }

        btnClear.setOnClickListener {
            onClear?.invoke()
            dismiss()
        }

        btnApply.setOnClickListener {
            onApply?.invoke(buildFilterState())
            dismiss()
        }
    }

    private fun showDatePicker() {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                selectedDate = String.format("%04d-%02d-%02d", year, month + 1, day)
                val display  = String.format("%02d %s %04d", day, monthName(month), year)
                tvSelectedDate.text       = display
                tvSelectedDate.visibility = View.VISIBLE
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).apply {
            datePicker.minDate = System.currentTimeMillis()
        }.show()
    }

    // ── Build result ─────────────────────────────────────────────────────────

    private fun buildFilterState(): FilterState {
        val amenities = mutableSetOf<String>()
        if (cbWifi.isChecked)        amenities += "WiFi"
        if (cbSecurity.isChecked)    amenities += "Security"
        if (cbParking.isChecked)     amenities += "Parking"
        if (cbWater.isChecked)       amenities += "Water"
        if (cbElectricity.isChecked) amenities += "Electricity"

        val propertyType = when (rgPropertyType.checkedRadioButtonId) {
            R.id.rbStudio     -> "Studio"
            R.id.rbSingleRoom -> "Single Room"
            R.id.rbShared     -> "Shared"
            R.id.rbApartment  -> "Apartment"
            else              -> "All"
        }

        val gender = when (rgGender.checkedRadioButtonId) {
            R.id.rbGenderMale   -> "Male Only"
            R.id.rbGenderFemale -> "Female Only"
            else                -> "Any"
        }

        return FilterState(
            priceMin         = priceSlider.values[0].toInt(),
            priceMax         = priceSlider.values[1].toInt(),
            location         = etLocation.text.toString().trim(),
            propertyType     = propertyType,
            availabilityDate = selectedDate,
            amenities        = amenities,
            genderPreference = gender
        )
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private fun updatePriceLabel(min: Int, max: Int) {
        tvPriceRange.text = "BWP $min – BWP $max /mo"
    }

    private fun monthName(month: Int): String {
        val months = arrayOf(
            "Jan","Feb","Mar","Apr","May","Jun",
            "Jul","Aug","Sep","Oct","Nov","Dec"
        )
        return months.getOrElse(month) { "" }
    }
}

package com.example.roomio

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

enum class PaymentMethod { CARD, MOBILE_MONEY }

data class PaymentState(
    val propertyName: String = "",
    val propertyLocation: String = "",
    val propertyImageUrl: String = "",
    val checkIn: String = "To be confirmed",
    val duration: String = "1 Semester (5 Months)",
    val roomNumber: String = "To be assigned",
    val tenantName: String = "Student",
    val studentId: String = "",
    val deposit: Double = 0.0,
    val serviceFee: Double = 150.00,
    val selectedPaymentMethod: PaymentMethod = PaymentMethod.CARD,
    val isLoading: Boolean = false,
    val paymentSuccess: Boolean = false,
    val errorMessage: String? = null
) {
    val total: Double get() = deposit + serviceFee
    val totalFormatted: String get() = "P ${String.format("%,.2f", total)}"
    val depositFormatted: String get() = "P ${String.format("%,.2f", deposit)}"
    val serviceFeeFormatted: String get() = "P ${String.format("%,.2f", serviceFee)}"
}

class PaymentViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _state = MutableLiveData(PaymentState())
    val state: LiveData<PaymentState> = _state

    private val _cardholderName = MutableLiveData("")
    val cardholderName: LiveData<String> = _cardholderName

    private val _cardNumber = MutableLiveData("")
    val cardNumber: LiveData<String> = _cardNumber

    private val _expiry = MutableLiveData("")
    val expiry: LiveData<String> = _expiry

    private val _cvv = MutableLiveData("")
    val cvv: LiveData<String> = _cvv

    private var listingId: String = ""
    private var landlordId: String = ""

    fun loadListingData(
        listingId: String,
        listingTitle: String,
        location: String,
        deposit: Int,
        imageUrl: String,
        landlordId: String
    ) {
        this.listingId = listingId
        this.landlordId = landlordId

        _state.value = _state.value?.copy(
            propertyName = listingTitle,
            propertyLocation = location,
            deposit = deposit.toDouble(),
            propertyImageUrl = imageUrl
        )

        // Fetch tenant name from Firestore
        val uid = auth.currentUser?.uid ?: return
        db.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                val name = doc.getString("name") ?: "Student"
                _state.value = _state.value?.copy(
                    tenantName = name,
                    studentId = uid.take(8).uppercase()
                )
            }
    }

    fun selectPaymentMethod(method: PaymentMethod) {
        _state.value = _state.value?.copy(selectedPaymentMethod = method)
    }

    fun onCardholderNameChanged(value: String) { _cardholderName.value = value }
    fun onCardNumberChanged(value: String) { _cardNumber.value = formatCardNumber(value) }
    fun onExpiryChanged(value: String) { _expiry.value = formatExpiry(value) }
    fun onCvvChanged(value: String) { _cvv.value = value }

    fun submitPayment() {
        if (!validateInputs()) return

        val state = _state.value ?: return
        val uid = auth.currentUser?.uid
        if (uid == null) {
            _state.value = state.copy(errorMessage = "Please log in to continue")
            return
        }

        _state.value = state.copy(isLoading = true, errorMessage = null)

        val reservation = hashMapOf(
            "listingId" to listingId,
            "listingTitle" to state.propertyName,
            "listingLocation" to state.propertyLocation,
            "tenantId" to uid,
            "tenantName" to state.tenantName,
            "landlordId" to landlordId,
            "amount" to state.deposit,
            "serviceFee" to state.serviceFee,
            "total" to state.total,
            "paymentMethod" to state.selectedPaymentMethod.name,
            "timestamp" to Timestamp.now()
        )

        db.collection("reservations").add(reservation)
            .addOnSuccessListener {
                if (listingId.isNotBlank()) {
                    db.collection("listings").document(listingId)
                        .update("isReserved", true)
                }
                _state.value = _state.value?.copy(isLoading = false, paymentSuccess = true)
            }
            .addOnFailureListener { e ->
                _state.value = _state.value?.copy(
                    isLoading = false,
                    errorMessage = "Payment failed: ${e.message}"
                )
            }
    }

    private fun validateInputs(): Boolean {
        val state = _state.value ?: return false

        if (state.selectedPaymentMethod == PaymentMethod.CARD) {
            if (_cardholderName.value.isNullOrBlank()) {
                _state.value = state.copy(errorMessage = "Please enter cardholder name")
                return false
            }
            if ((_cardNumber.value?.replace(" ", "")?.length ?: 0) < 16) {
                _state.value = state.copy(errorMessage = "Please enter a valid card number")
                return false
            }
            if ((_expiry.value?.length ?: 0) < 5) {
                _state.value = state.copy(errorMessage = "Please enter a valid expiry date")
                return false
            }
            if ((_cvv.value?.length ?: 0) < 3) {
                _state.value = state.copy(errorMessage = "Please enter a valid CVV")
                return false
            }
        }
        return true
    }

    private fun formatCardNumber(input: String): String {
        val digits = input.filter { it.isDigit() }.take(16)
        return digits.chunked(4).joinToString(" ")
    }

    private fun formatExpiry(input: String): String {
        val digits = input.filter { it.isDigit() }.take(4)
        return if (digits.length >= 2) "${digits.take(2)}/${digits.drop(2)}" else digits
    }
}

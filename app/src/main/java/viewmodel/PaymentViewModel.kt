package com.example.roomio

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

enum class PaymentMethod { CARD, MOBILE_MONEY }

data class PaymentState(
    val propertyName: String = "Premium Studio Suite",
    val propertyLocation: String = "University Heights, Gaborone",
    val checkIn: String = "Aug 15, 2024",
    val duration: String = "1 Semester (5 Months)",
    val roomNumber: String = "Block B, 402",
    val tenantName: String = "Student Name",
    val studentId: String = "UB-2024-890",
    val deposit: Double = 2500.00,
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

    private val _state = MutableLiveData(PaymentState())
    val state: LiveData<PaymentState> = _state

    // Card field states
    private val _cardholderName = MutableLiveData("")
    val cardholderName: LiveData<String> = _cardholderName

    private val _cardNumber = MutableLiveData("")
    val cardNumber: LiveData<String> = _cardNumber

    private val _expiry = MutableLiveData("")
    val expiry: LiveData<String> = _expiry

    private val _cvv = MutableLiveData("")
    val cvv: LiveData<String> = _cvv

    fun selectPaymentMethod(method: PaymentMethod) {
        _state.value = _state.value?.copy(selectedPaymentMethod = method)
    }

    fun onCardholderNameChanged(value: String) { _cardholderName.value = value }
    fun onCardNumberChanged(value: String) { _cardNumber.value = formatCardNumber(value) }
    fun onExpiryChanged(value: String) { _expiry.value = formatExpiry(value) }
    fun onCvvChanged(value: String) { _cvv.value = value }

    fun submitPayment(): Boolean {
        if (!validateInputs()) return false

        _state.value = _state.value?.copy(isLoading = true, errorMessage = null)

        // TODO: Integrate with your payment gateway (Stripe, PayFast, etc.)
        // Simulate success for now
        _state.value = _state.value?.copy(isLoading = false, paymentSuccess = true)
        return true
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
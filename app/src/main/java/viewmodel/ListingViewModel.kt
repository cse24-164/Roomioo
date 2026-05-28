package com.example.roomio.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.roomio.data.ListingRepository
import com.example.roomio.data.Listing

class ListingViewModel : ViewModel() {

    private val repository = ListingRepository()

    private val _listing = MutableLiveData<Listing?>()
    val listing: LiveData<Listing?> = _listing

    fun loadListing(id: String) {
        repository.getListingById(id) { result ->
            _listing.postValue(result)
        }
    }

    // Async reservation with result callback — the old sync version was incorrect
    fun reserveListing(onResult: (Boolean) -> Unit) {
        val current = _listing.value
        if (current == null || current.isReserved) {
            onResult(false)
            return
        }
        repository.reserveListing(current.id) { success ->
            if (success) {
                _listing.postValue(current.copy(isReserved = true))
            }
            onResult(success)
        }
    }
}

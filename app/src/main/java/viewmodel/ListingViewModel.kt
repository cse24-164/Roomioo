package com.example.roomio.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.roomio.data.ListingRepository
import com.example.roomio.data.Listing

class ListingViewModel : ViewModel() {

    private val repository = ListingRepository()

    private val _listing = MutableLiveData<Listing>()
    val listing: LiveData<Listing> = _listing


    fun loadListing(id: String) {
        repository.getListingById(id) { result ->
            _listing.value = result
        }
    }

    fun reserveListing(): Boolean {
        val current = _listing.value ?: return false

        return if (!current.isReserved) {
            repository.reserveListing(current.id) { success ->
                if (success) {
                    _listing.postValue(current.copy(isReserved = true))
                }
            }
            true
        } else {
            false
        }
    }
}
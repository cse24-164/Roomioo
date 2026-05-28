package com.example.roomio

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.example.roomio.model.FilterState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

// Top-level extension — one DataStore instance per process
private val Context.filterDataStore: DataStore<Preferences> by preferencesDataStore(name = "filter_prefs")

class FilterPreferencesManager(context: Context) {

    private val dataStore = context.applicationContext.filterDataStore

    companion object {
        private val KEY_PRICE_MIN    = intPreferencesKey("price_min")
        private val KEY_PRICE_MAX    = intPreferencesKey("price_max")
        private val KEY_LOCATION     = stringPreferencesKey("location")
        private val KEY_PROP_TYPE    = stringPreferencesKey("property_type")
        private val KEY_DATE         = stringPreferencesKey("availability_date")
        private val KEY_AMENITIES    = stringPreferencesKey("amenities")      // comma-separated
        private val KEY_GENDER       = stringPreferencesKey("gender_pref")
    }

    /** Emits the saved FilterState, defaulting gracefully on any read error. */
    val filterFlow: Flow<FilterState> = dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { prefs ->
            FilterState(
                priceMin          = prefs[KEY_PRICE_MIN] ?: 0,
                priceMax          = prefs[KEY_PRICE_MAX] ?: FilterState.PRICE_MAX_BOUND,
                location          = prefs[KEY_LOCATION]  ?: "",
                propertyType      = prefs[KEY_PROP_TYPE] ?: "All",
                availabilityDate  = prefs[KEY_DATE]      ?: "",
                amenities         = prefs[KEY_AMENITIES]
                    ?.split(",")?.filter { it.isNotBlank() }?.toSet() ?: emptySet(),
                genderPreference  = prefs[KEY_GENDER]    ?: "Any"
            )
        }

    suspend fun save(filter: FilterState) {
        dataStore.edit { prefs ->
            prefs[KEY_PRICE_MIN] = filter.priceMin
            prefs[KEY_PRICE_MAX] = filter.priceMax
            prefs[KEY_LOCATION]  = filter.location
            prefs[KEY_PROP_TYPE] = filter.propertyType
            prefs[KEY_DATE]      = filter.availabilityDate
            prefs[KEY_AMENITIES] = filter.amenities.joinToString(",")
            prefs[KEY_GENDER]    = filter.genderPreference
        }
    }

    suspend fun clear() {
        dataStore.edit { it.clear() }
    }
}

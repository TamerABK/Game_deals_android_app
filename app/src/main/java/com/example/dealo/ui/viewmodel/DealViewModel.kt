package com.example.dealo.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dealo.data.model.GameDeal
import com.example.dealo.data.model.Store
import com.example.dealo.data.model.DealRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch



class DealViewModel(private val repository: DealRepository) : ViewModel() {

    private val _deals = MutableStateFlow<List<GameDeal>>(emptyList())
    val deals: StateFlow<List<GameDeal>> = _deals

    private val _stores = MutableStateFlow<List<Store>>(emptyList())
    val stores: StateFlow<List<Store>> = _stores
    private var lastStoreIdRequested: String? = null
    fun loadDeals(storeId: String? = null, force: Boolean = false) {
        viewModelScope.launch {
            if (!force && _deals.value.isNotEmpty() && lastStoreIdRequested == storeId) {
                Log.d("DealViewModel", "Skipping loadDeals — already loaded for storeId=$storeId")
                return@launch
            }

            _deals.value = repository.getDeals(storeId)
            lastStoreIdRequested = storeId
            Log.i("DealViewModel", "Loaded ${_deals.value.size} deals for storeId=$storeId")
        }
    }

    fun loadStores(force: Boolean = false) {
        viewModelScope.launch {
            if (!force && _stores.value.isNotEmpty()) {
                Log.d("DealViewModel", "Skipping loadStores — already loaded")
                return@launch
            }

            _stores.value = repository.getActiveStores()
            Log.d("DealViewModel", "Loaded ${_stores.value.size} stores")
        }
    }
}

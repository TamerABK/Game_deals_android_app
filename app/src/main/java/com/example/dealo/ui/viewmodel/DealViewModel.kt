package com.example.dealo.ui.viewmodel

import android.util.Log
import androidx.compose.runtime.mutableStateMapOf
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

    private val imageSizeCache = mutableStateMapOf<String, Pair<Int, Int>>()
    private var lastStoreIdRequested: String? = null


    fun getSizeCache(): Map<String, Pair<Int,Int>> {
        return imageSizeCache
    }

    fun addToSizeCache(key: String, size: Pair<Int,Int>) {
        imageSizeCache[key] = size
    }
    fun loadDeals(storeId: String,  wifiAvailable: Boolean  ,force: Boolean = false) {
        viewModelScope.launch {
            if (!force && _deals.value.isNotEmpty() && lastStoreIdRequested == storeId) {
                Log.d("DealViewModel", "Skipping loadDeals — already loaded for storeId=$storeId")
                return@launch
            }

            if (wifiAvailable){
                _deals.value +=  repository.getDeals(storeId, reset = true)
            }else{
                _deals.value =  repository.getCachedDealsByStore(storeId = storeId)
            }
            lastStoreIdRequested = storeId
            Log.i("DealViewModel", "Loaded ${_deals.value.size} deals for storeId=$storeId")
        }
    }

    fun loadStores( wifiAvailable: Boolean, force: Boolean = false) {
        viewModelScope.launch {
            if (!force && _stores.value.isNotEmpty()) {
                Log.d("DealViewModel", "Skipping loadStores — already loaded")
                return@launch
            }
                if (wifiAvailable) {
                    _stores.value = repository.getActiveStores()
                }else{
                    _stores.value = repository.getCachedStores()
                }
            Log.d("DealViewModel", "Loaded ${_stores.value.size} stores")
        }
    }

    fun loadMoreDeals(){
        viewModelScope.launch {
            _deals.value += repository.getDeals(lastStoreIdRequested, reset = false)
        }
    }

    fun searchCachedDeals(query: String){
        viewModelScope.launch {
            _deals.value = repository.searchCachedDeals(query)
        }
    }

    fun searchDealByTitle(title: String){
        viewModelScope.launch {
            _deals.value = repository.searchByTitle(title)
        }
    }

    fun getCachedDeals(){
        viewModelScope.launch {
            _deals.value = repository.getCachedDeals();
        }
    }
}

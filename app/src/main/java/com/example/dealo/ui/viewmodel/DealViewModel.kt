package com.example.dealo.ui.viewmodel

import android.util.Log
import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dealo.data.model.GameDeal
import com.example.dealo.data.model.Store
import com.example.dealo.data.model.DealRepository
import com.example.dealo.data.model.FavoriteGame
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlin.collections.remove

class DealViewModel(private val repository: DealRepository) : ViewModel() {

    private val _deals = MutableStateFlow<List<GameDeal>>(emptyList())
    val deals: StateFlow<List<GameDeal>> = _deals

    private val _favorites_deals = MutableStateFlow<List<GameDeal>>(emptyList())
    val favorites_deals: StateFlow<List<GameDeal>> = _favorites_deals

    private val _favoriteIds = MutableStateFlow<List<FavoriteGame>>(emptyList())
    val favoritesIds: StateFlow<List<FavoriteGame>> = _favoriteIds


    private val togglingFavorites = mutableSetOf<String>()

    private val _stores = MutableStateFlow<List<Store>>(emptyList())
    val stores: StateFlow<List<Store>> = _stores


    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val imageSizeCache = mutableStateMapOf<String, Pair<Int, Int>>()
    private var lastStoreIdRequested: String? = null



    init { loadFavorites() }

    private fun loadFavorites() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _favorites_deals.value = repository.getFavorites()
                _favoriteIds.value = repository.getFavoritesFromDb()
            } catch (e: Exception) {
                Log.d("DealViewModel","Failed to load favorites: ${e.message}")
            }
        }
    }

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

            _isLoading.value = true
            try {
                if (wifiAvailable){
                    _deals.value +=  repository.getDeals(storeId, reset = true)
                } else {
                    _deals.value =  repository.getCachedDealsByStore(storeId = storeId)
                }
                lastStoreIdRequested = storeId
                Log.i("DealViewModel", "Loaded ${_deals.value.size} deals for storeId=$storeId")

                if (force) {
                    _favorites_deals.value = repository.getFavorites()
                    _favoriteIds.value = repository.getFavoritesFromDb()
                }
            } finally {
                _isLoading.value = false
            }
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
            } else {
                _stores.value = repository.getCachedStores()
            }
            Log.d("DealViewModel", "Loaded ${_stores.value.size} stores")
        }
    }

    fun loadMoreDeals(){
        viewModelScope.launch {
            _isLoading.value = true
            try{
                _deals.value += repository.getDeals(lastStoreIdRequested, reset = false)
                Log.i("DealViewModel", "Loaded more deals, total now ${_deals.value.size}")
            } finally {
                _isLoading.value = false
            }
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

    fun searchFavorites(query: String) {
        viewModelScope.launch {
            if (query.isEmpty()){
                _favorites_deals.value = repository.getFavorites()
                return@launch
            }else {
                val unfilteredMatches = repository.searchCachedDeals(query)
                _favorites_deals.value = unfilteredMatches.filter { deal ->
                    _favoriteIds.value.any { fav -> fav.id == deal.dealID }
                }
            }
        }
    }

    fun getStoreNameById(storeId: String): String {
        return _stores.value.find { it.storeID == storeId }?.storeName ?: "Unknown Store"
    }

    fun handleFavorite(deal: GameDeal) {
        val id = deal.dealID


        synchronized(togglingFavorites) {
            if (togglingFavorites.contains(id)) {
                Log.d("DealViewModel", "Toggle already in progress for $id — ignoring duplicate")
                return
            }
            togglingFavorites.add(id)
        }


        val current = _favorites_deals.value
        _favorites_deals.value = if (current.any { it.dealID == id }) {
            current.filter { it.dealID != id }
        } else {
            current + deal
        }

        val currentIds = _favoriteIds.value
        _favoriteIds.value = if (currentIds.any { it.id == id }) {
            currentIds.filter { it.id != id }
        } else {

            currentIds + FavoriteGame(id = id, title = deal.title,)
        }



        viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.addOrRemoveFromFavorite(deal)

                runCatching {
                    _favoriteIds.value = repository.getFavoritesFromDb()
                }.onFailure {
                    Log.d("DealViewModel", "Favorites DB refresh failed: ${it.message}")
                }
            } catch (e: Exception) {
                Log.e("DealViewModel", "Persist toggle failed: ${e.message}")
            } finally {
                synchronized(togglingFavorites) { togglingFavorites.remove(id) }
            }
        }
    }



}

package com.example.dealo

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.lifecycleScope
import com.example.dealo.data.local.AppDatabase
import com.example.dealo.data.model.DealRepository
import com.example.dealo.data.model.GameDeal
import com.example.dealo.data.remote.ApiClient
import com.example.dealo.ui.components.GamesList
import com.example.dealo.ui.components.PromoCard
import com.example.dealo.ui.components.SearchBar
import com.example.dealo.ui.components.TopBar
import com.example.dealo.ui.theme.DealoTheme
import com.example.dealo.ui.viewmodel.DealViewModel
import com.example.dealo.ui.viewmodel.DealViewModelFactory
import com.example.dealo.util.NetworkUtils

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.getValue

class MainActivity : ComponentActivity() {

    private lateinit var repository : DealRepository

    private val viewModel: DealViewModel by viewModels {
        DealViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        repository= DealRepository(
            db = AppDatabase.getInstance(context = applicationContext),
            api = ApiClient.api,
            pagesPerBatch = 1
        )

        val wifiAvailable = NetworkUtils.isWifiConnected(this)
        Log.i("MainActivity", "WiFi available: $wifiAvailable")

        if (wifiAvailable){
            lifecycleScope.launch(Dispatchers.IO) {
                repository.clearCache()
            }
        }

        viewModel.loadStores(wifiAvailable  )
        viewModel.loadDeals("1", wifiAvailable )

        enableEdgeToEdge()


        setContent {
            DealoTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val deals by viewModel.deals.collectAsState()

                    Column {
                        TopBar(onSearch = viewModel::searchCachedDeals, onSearchClick = viewModel::searchDealByTitle)

                        GamesList(deals = deals, viewModel = viewModel, modifier= Modifier.padding(innerPadding))

                    }
                }
            }
        }
    }
}

//@Composable
//fun GamesList(deals: List<GameDeal>,viewModel: DealViewModel, modifier: Modifier = Modifier) {
//    LazyColumn(modifier = modifier.fillMaxWidth()) {
//        items(deals,key={ it.dealID}) { deal ->
//            PromoCard(deal = deal, imageSizeCache = viewModel.getSizeCache(), onImageSizeReady = { key, size ->
//                viewModel.addToSizeCache(key, size)
//            })
//        }
//    }
//}
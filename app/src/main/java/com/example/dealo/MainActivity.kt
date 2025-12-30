package com.example.dealo

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.example.dealo.data.local.AppDatabase
import com.example.dealo.data.model.DealRepository
import com.example.dealo.data.remote.ApiClient
import com.example.dealo.ui.components.FavoritesPage
import com.example.dealo.ui.components.GamesList
import com.example.dealo.ui.components.StoreSelector
import com.example.dealo.ui.components.TopBar
import com.example.dealo.ui.theme.DealoTheme
import com.example.dealo.ui.viewmodel.DealViewModel
import com.example.dealo.ui.viewmodel.DealViewModelFactory
import com.example.dealo.util.NetworkUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.saveable.rememberSaveable
import com.example.dealo.ui.theme.LightGradient
import com.example.dealo.ui.theme.ChipYellow
import com.example.dealo.ui.theme.Description

class MainActivity : ComponentActivity() {

    private lateinit var repository: DealRepository

    private val viewModel: DealViewModel by viewModels {
        DealViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        repository = DealRepository(
            db = AppDatabase.getInstance(context = applicationContext),
            api = ApiClient.api,
            pagesPerBatch = 2
        )

        val wifiAvailable = NetworkUtils.isWifiConnected(this)
        Log.i("MainActivity", "WiFi available: $wifiAvailable")

        if (wifiAvailable) {
            lifecycleScope.launch(Dispatchers.IO) {
                repository.clearCache()
            }
        }



        enableEdgeToEdge()

        setContent {

            DealoTheme {

                val drawerState = rememberDrawerState(DrawerValue.Closed)
                val scope = rememberCoroutineScope()
                val context = LocalContext.current
                val gradient = LightGradient


                var currentPage by rememberSaveable { mutableStateOf("Stores") }
                val deals by viewModel.deals.collectAsState()




                val onSearch: (String) -> Unit = { q ->
                    if (currentPage == "Favorites") {
                        viewModel.searchFavorites(q)
                    } else {
                        viewModel.searchCachedDeals(q)
                    }
                }
                val onSearchClick: (String) -> Unit = { q ->
                    if (currentPage == "Favorites") {
                        viewModel.searchFavorites(q)
                    } else {
                        viewModel.searchDealByTitle(q)
                    }
                }

                ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {


                        ModalDrawerSheet(
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(280.dp),
                            drawerShape = RoundedCornerShape(0.dp),
                            drawerContainerColor = Color.Transparent
                        ) {

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(brush = gradient)
                                    .padding(16.dp)
                            ) {
                                Column {
                                    NavigationDrawerItem(
                                        label = { Text("Stores", style = MaterialTheme.typography.headlineMedium) },
                                        selected = currentPage == "Stores",
                                        onClick = {
                                            scope.launch { drawerState.close() }
                                            currentPage = "Stores"
                                        },
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        colors = NavigationDrawerItemDefaults.colors(
                                            selectedContainerColor = ChipYellow,
                                        )
                                    )
                                    NavigationDrawerItem(
                                        label = { Text("Favorites", style = MaterialTheme.typography.headlineMedium) },
                                        selected = currentPage == "Favorites",
                                        onClick = {
                                            scope.launch { drawerState.close() }
                                            currentPage = "Favorites"
                                        },
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        colors = NavigationDrawerItemDefaults.colors(
                                            selectedContainerColor = ChipYellow,
                                        )
                                    )
                                }
                            }
                        }
                    }
                ) {

                    LaunchedEffect(Unit) {
                        viewModel.loadStores(wifiAvailable)
                        viewModel.loadDeals("1", wifiAvailable)
                    }

                    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                        val deals by viewModel.deals.collectAsState()

                        var selectedStoreId by remember { mutableStateOf<String?>("1") }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {

                            TopBar(
                                onMenuClick = { scope.launch { drawerState.open() } },
                                onSearch = onSearch,
                                onSearchClick = onSearchClick,

                            )

                            when (currentPage) {
                                "Stores" -> {
                                    StoreSelector(
                                        viewModel = viewModel,
                                        selectedStoreId = selectedStoreId,
                                        onStoreSelected = { store ->
                                            selectedStoreId = store.storeID
                                            viewModel.loadDeals(storeId = store.storeID, wifiAvailable = false, force = true)
                                        }
                                    )

                                    GamesList(
                                        deals = deals,
                                        viewModel = viewModel,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                "Favorites" -> {
                                    FavoritesPage(
                                        viewModel = viewModel,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                else -> {

                                    StoreSelector(
                                        viewModel = viewModel,
                                        selectedStoreId = selectedStoreId,
                                        onStoreSelected = { store ->
                                            selectedStoreId = store.storeID
                                            viewModel.loadDeals(storeId = store.storeID, wifiAvailable = false, force = true)
                                        }
                                    )

                                    GamesList(
                                        deals = deals,
                                        viewModel = viewModel,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

package com.example.dealo

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.dealo.data.model.DealRepository
import com.example.dealo.data.model.GameDeal
import com.example.dealo.data.remote.ApiClient
import com.example.dealo.ui.components.GameCard
import com.example.dealo.ui.components.PreviewGameCard
import com.example.dealo.ui.components.PromoCard
import com.example.dealo.ui.theme.DealoTheme
import com.example.dealo.ui.viewmodel.DealViewModel
import com.example.dealo.ui.viewmodel.DealViewModelFactory
import kotlin.getValue

class MainActivity : ComponentActivity() {

    private val repository = DealRepository(
        api = ApiClient.api,
        pagesPerBatch = 10
    )

    private val viewModel: DealViewModel by viewModels {
        DealViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        viewModel.loadStores()
        viewModel.loadDeals("1")

        setContent {
            DealoTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val deals by viewModel.deals.collectAsState()

                    GamesList(deals = deals, modifier = Modifier.padding(innerPadding))

                    Text(text = "Welcome to Dealo!")
                }
            }
        }
    }
}

@Composable
fun GamesList(deals: List<GameDeal>, modifier: Modifier = Modifier) {
    LazyColumn(modifier = modifier) {
        items(deals) { deal ->
            PromoCard(deal = deal)
        }
    }
}
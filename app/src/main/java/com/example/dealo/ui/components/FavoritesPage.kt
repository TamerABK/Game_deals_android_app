package com.example.dealo.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.saveable.rememberSaveable
import com.example.dealo.R
import com.example.dealo.data.model.GameDeal
import com.example.dealo.ui.theme.ChipYellow
import com.example.dealo.ui.theme.NeonCyan
import com.example.dealo.ui.viewmodel.DealViewModel

@Composable
fun FavoritesPage(
    viewModel: DealViewModel,
    modifier: Modifier = Modifier,
) {
    val favorites = viewModel.favorites_deals.collectAsState(initial = emptyList()).value

    var selectedDealId by rememberSaveable { mutableStateOf<String?>(null) }
    val favoritesId by viewModel.favoritesIds.collectAsState(initial = emptyList())

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Favorites",
            modifier = Modifier.padding(top = 16.dp, start = 10.dp),
            color = NeonCyan,
            style = MaterialTheme.typography.headlineLarge
        )
        if ( favorites.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        painter = painterResource(R.drawable.sad_square),
                        contentDescription = "No deals found",
                        tint = NeonCyan,
                        modifier = Modifier.size(64.dp)
                    )
                    Text(
                        text = "No deals found",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ChipYellow
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Try changing the store or search terms.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ChipYellow
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                items(favorites, key = { it.dealID }) { deal ->
                    PromoCard(
                        deal = deal,
                        imageSizeCache = viewModel.getSizeCache(),
                        onClick = { selectedDealId = deal.dealID },
                        onImageSizeReady = { key, size ->
                            viewModel.addToSizeCache(
                                key,
                                size
                            )
                        }
                    )
                }
                item {
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }


        val selectedDeal = favorites.firstOrNull { it.dealID == selectedDealId }

        selectedDeal?.let { deal ->
            val isFav = favoritesId.any { it.id == deal.dealID }
            DetailsPage(
                gameDeal = deal,
                storeName = viewModel.getStoreNameById(deal.storeID),
                imageSizeCache = viewModel.getSizeCache(),
                onBack = { selectedDealId = null },
                isFavorited = isFav,
                onFavoriteToggle = viewModel::handleFavorite,
            )
        }
    }
}

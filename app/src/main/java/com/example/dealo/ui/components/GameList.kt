package com.example.dealo.ui.components

import android.util.Log
import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.material3.Text
import androidx.compose.material3.CircularProgressIndicator
import com.example.dealo.data.model.GameDeal
import com.example.dealo.ui.viewmodel.DealViewModel
import kotlinx.coroutines.launch
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.res.painterResource
import com.example.dealo.R
import com.example.dealo.ui.theme.NeonCyan
import androidx.compose.ui.platform.LocalConfiguration
import com.example.dealo.ui.theme.ChipYellow
import com.example.dealo.ui.theme.Description

@Composable
fun GamesList(deals: List<GameDeal>, viewModel: DealViewModel, modifier: Modifier = Modifier) {
    val leftColumnState = rememberLazyListState()
    val rightColumnState = rememberLazyListState()
    val rowState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    var isLoadingMore by remember { mutableStateOf(false) }
    val isLoading by viewModel.isLoading.collectAsState()


    var selectedDealId by rememberSaveable { mutableStateOf<String?>(null) }

    val favorites by viewModel.favoritesIds.collectAsState(initial = emptyList())

    val sizeCache = viewModel.getSizeCache()
    val portraitDeals = deals.filter { deal ->
        sizeCache[deal.thumb]?.let { (w, h) -> h > w } == true
    }
    val landscapeDeals = deals.filter { it !in portraitDeals }

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    if (isLoading && deals.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(modifier = Modifier.size(36.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Loading deals...", style= Description, color= ChipYellow)
            }
        }
    } else if (!isLoading && deals.isEmpty()) {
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
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            if (!isLandscape) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp)
                        .fillMaxHeight(),
                ) {
                    if (portraitDeals.isNotEmpty()) {
                        Text(
                            text = "Trending Deals",
                            modifier = Modifier.padding(top = 16.dp, start = 10.dp),
                            color = NeonCyan,
                            style = MaterialTheme.typography.headlineLarge
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        LazyRow(
                            state = rowState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 120.dp, max = 220.dp)
                                .padding(start = 12.dp, end = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp)
                        ) {
                            items(portraitDeals, key = { it.dealID }) { deal ->
                                Box(
                                    modifier = Modifier.wrapContentWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Log.d("GamesList", "Displaying portrait deal: ${deal.releaseDate}")
                                    PromoCard(
                                        deal = deal,
                                        imageSizeCache = sizeCache,
                                        onClick = { selectedDealId = deal.dealID },
                                        onImageSizeReady = { key, size ->
                                            viewModel.addToSizeCache(
                                                key,
                                                size
                                            )
                                        }
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    Text(
                        text = "New Deals",
                        modifier = Modifier.padding(top = 16.dp, start = 10.dp),
                        color = ChipYellow,
                        style = MaterialTheme.typography.headlineMedium
                    )

                    LazyColumn(
                        state = rightColumnState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(vertical = 16.dp,)
                    ) {
                        items(landscapeDeals, key = { it.dealID }) { deal ->
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                PromoCard(
                                    deal = deal,
                                    imageSizeCache = sizeCache,
                                    onClick = { selectedDealId = deal.dealID },
                                    onImageSizeReady = { key, size ->
                                        viewModel.addToSizeCache(
                                            key,
                                            size
                                        )
                                    }
                                )
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isLoading) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(36.dp),
                                            strokeWidth = 3.dp
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(text = "Loading deals...")
                                    }
                                } else {
                                    IconButton(onClick = {
                                        if (!isLoadingMore) {
                                            isLoadingMore = true
                                            coroutineScope.launch {
                                                viewModel.loadMoreDeals()
                                                isLoadingMore = false
                                            }
                                        }
                                    }) {
                                        Icon(
                                            painter = painterResource(R.drawable.down_arrow),
                                            contentDescription = "Load more",
                                            tint = NeonCyan
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(20.dp))
                        }
                    }
                }
            } else {
                val screenWidth = configuration.screenWidthDp.dp
                val rowHorizontalPadding = 12.dp * 2
                val interColumnSpacing = 12.dp
                val availableForColumns =
                    (screenWidth - rowHorizontalPadding - interColumnSpacing).coerceAtLeast(0.dp)
                val columnWidth = (availableForColumns / 2f).coerceAtLeast(100.dp)

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Column() {
                        if (portraitDeals.isNotEmpty()) {
                            Text(
                                text = "Trending Deals",
                                modifier = Modifier.padding(top = 16.dp, start = 10.dp),
                                color = NeonCyan,
                                style = MaterialTheme.typography.headlineMedium
                            )

                            LazyColumn(
                                state = leftColumnState,
                                modifier = Modifier
                                    .width(columnWidth)
                                    .fillMaxHeight(),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(vertical = 16.dp, horizontal = 8.dp)
                            ) {
                                items(portraitDeals, key = { it.dealID }) { deal ->
                                    Box(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        PromoCard(
                                            deal = deal,
                                            imageSizeCache = sizeCache,
                                            onClick = { selectedDealId = deal.dealID },
                                            onImageSizeReady = { key, size ->
                                                viewModel.addToSizeCache(
                                                    key,
                                                    size
                                                )
                                            }
                                        )
                                    }
                                }
                                item { Spacer(modifier = Modifier.height(12.dp)) }
                            }
                        }
                    }
                    Column {
                        Text(
                            text = "New Deals",
                            modifier = Modifier.padding(top = 16.dp, start = 10.dp),
                            color = ChipYellow,
                            style = MaterialTheme.typography.headlineMedium
                        )
                        LazyColumn(
                            state = rightColumnState,
                            modifier = Modifier
                                .width(columnWidth)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(vertical = 16.dp, horizontal = 8.dp)
                        ) {
                            items(landscapeDeals, key = { it.dealID }) { deal ->
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    PromoCard(
                                        deal = deal,
                                        imageSizeCache = sizeCache,
                                        onClick = { selectedDealId = deal.dealID },
                                        onImageSizeReady = { key, size ->
                                            viewModel.addToSizeCache(
                                                key,
                                                size
                                            )
                                        }
                                    )
                                }
                            }

                            item {
                                Spacer(modifier = Modifier.height(12.dp))
                            }

                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isLoading) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(36.dp),
                                                strokeWidth = 3.dp
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text(text = "Loading deals...")
                                        }
                                    } else {
                                        IconButton(onClick = {
                                            if (!isLoadingMore) {
                                                isLoadingMore = true
                                                coroutineScope.launch {
                                                    viewModel.loadMoreDeals()
                                                    isLoadingMore = false
                                                }
                                            }
                                        }) {
                                            Icon(
                                                painter = painterResource(R.drawable.down_arrow),
                                                contentDescription = "Load more",
                                                tint = NeonCyan
                                            )
                                        }
                                    }
                                }
                            }

                            item {
                                Spacer(modifier = Modifier.height(20.dp))
                            }
                        }
                    }
                }
            }


            val selectedDeal = deals.firstOrNull { it.dealID == selectedDealId }

            selectedDeal?.let { deal ->
                val isFav = favorites.any { it.id == deal.dealID }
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
}

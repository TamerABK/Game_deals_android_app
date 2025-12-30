package com.example.dealo.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.dealo.data.model.Store
import com.example.dealo.ui.viewmodel.DealViewModel
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp

@Composable
fun StoreSelector(
    viewModel: DealViewModel,
    selectedStoreId: String?,
    onStoreSelected: (Store) -> Unit,
    modifier: Modifier = Modifier,
    iconSize: Dp = 42.dp
) {

    val stores by viewModel.stores.collectAsState(initial = emptyList())

    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (stores.isEmpty()) {
            item {
                Surface(
                    tonalElevation = 2.dp,
                    shape = CircleShape
                ) {
                    Box(
                        modifier = Modifier.size(iconSize),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No active stores",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        items(stores, key = { it.storeID }) { store ->

            val url = store.images.logo.takeIf { it.isNotBlank() }?.let { "https://www.cheapshark.com$it" }

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                shape = CircleShape,
                modifier = Modifier
                    .size(iconSize)
                    .clip(CircleShape)
                    .then(
                        if (store.storeID == selectedStoreId)
                            Modifier.border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                        else Modifier
                    )
            ) {
                IconButton(
                    onClick = {

                        onStoreSelected(store)
                    },
                    modifier = Modifier.size(iconSize)
                ) {
                    if (url != null) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(url)
                                .crossfade(true)
                                .build(),
                            contentDescription = "Store ${store.storeName}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(iconSize)
                        )
                    } else {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(iconSize),
                        ) {
                            Box(
                                modifier = Modifier.size(iconSize),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = store.storeName.take(2).uppercase(),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

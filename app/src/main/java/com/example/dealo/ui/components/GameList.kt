package com.example.dealo.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.Alignment
import androidx.compose.material3.Text
import androidx.compose.material3.CircularProgressIndicator
import com.example.dealo.data.model.GameDeal
import com.example.dealo.ui.viewmodel.DealViewModel
import kotlinx.coroutines.launch
import androidx.compose.animation.core.animateFloatAsState

@Composable
fun GamesList(deals: List<GameDeal>, viewModel: DealViewModel, modifier: Modifier = Modifier) {
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current

    val pullThresholdDp = 80.dp
    val pullThresholdPx = with(density) { pullThresholdDp.toPx() }

    var pullAccum by remember { mutableFloatStateOf(0f) }
    var isLoadingMore by remember { mutableStateOf(false) }

    val cooldownMs = 20_000L
    val lastLoadMillis = remember { mutableLongStateOf(0L) }

    val nestedScrollConn = remember {
        object : NestedScrollConnection {

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                val total = listState.layoutInfo.totalItemsCount
                val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                val atEnd = total > 0 && lastVisible >= total - 1

                if (available.y < 0f && atEnd && !isLoadingMore) {
                    pullAccum = (pullAccum - available.y).coerceAtLeast(0f)

                    if (pullAccum >= pullThresholdPx) {
                        val now = System.currentTimeMillis()
                        val elapsed = now - lastLoadMillis.longValue
                        if (elapsed >= cooldownMs) {
                            lastLoadMillis.longValue = now
                            isLoadingMore = true
                            pullAccum = 0f
                            coroutineScope.launch {
                                viewModel.loadMoreDeals()
                                isLoadingMore = false
                            }
                        } else {
                            pullAccum = 0f
                        }
                    }
                } else if (available.y > 0f) {
                    pullAccum = 0f
                }
                return Offset.Zero
            }

            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y > 0f) {
                    pullAccum = 0f
                }
                return Offset.Zero
            }
        }
    }

    Box(modifier = modifier.fillMaxWidth()) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .nestedScroll(nestedScrollConn)
        ) {
            items(deals, key = { it.dealID }) { deal ->
                PromoCard(
                    deal = deal,
                    imageSizeCache = viewModel.getSizeCache(),
                    onImageSizeReady = { key, size -> viewModel.addToSizeCache(key, size) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        if (pullAccum > 0f || isLoadingMore) {
            val rawProgress = (pullAccum / pullThresholdPx).coerceIn(0f, 1f)
            val animatedProgress by animateFloatAsState(targetValue = rawProgress)

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp)
                    .background(color = androidx.compose.material3.MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isLoadingMore) {
                    // indeterminate spinner while loading
                    CircularProgressIndicator(modifier = Modifier.size(36.dp))
                } else {
                    // determinate spinner that fills as the user tugs
                    CircularProgressIndicator(progress = animatedProgress, strokeWidth = 3.dp, modifier = Modifier.size(36.dp))
                }
            }
        }
    }
}

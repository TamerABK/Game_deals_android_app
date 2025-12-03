package com.example.dealo.ui.components

import android.graphics.drawable.BitmapDrawable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.request.ImageRequest
import coil.request.SuccessResult
import coil.compose.AsyncImage

@Composable
fun PromoCard(
    deal: com.example.dealo.data.model.GameDeal,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    cardWidth: Dp = 260.dp,
    imageSizeCache: Map<String, Pair<Int, Int>>,
    onImageSizeReady: (String, Pair<Int, Int>) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val key = deal.thumb

    val cached = imageSizeCache[key]
    val isCached = cached != null && cached.first > 0 && cached.second > 0

    if (!isCached) {
        if (key.isNotEmpty()) {
            val request = ImageRequest.Builder(context)
                .data(key)
                .crossfade(true)
                .listener(onSuccess = { _, result ->
                    val drawable = (result as? SuccessResult)?.drawable
                    val bitmap = (drawable as? BitmapDrawable)?.bitmap
                    if (bitmap != null) {
                        onImageSizeReady(key, Pair(bitmap.width, bitmap.height))
                    }
                })
                .build()

            AsyncImage(
                model = request,
                contentDescription = null,
                modifier = Modifier
                    .size(1.dp)
                    .alpha(0f)
            )
        }
        return
    }


    val validSizes = imageSizeCache.values.filter { it.first > 0 && it.second > 0 }
    val (widestPx, tallestPx) = if (validSizes.isNotEmpty()) {
        val maxW = validSizes.maxOf { it.first }
        val maxH = validSizes.maxOf { it.second }
        Pair(maxW, maxH)
    } else {
        Pair(cached.first, cached.second)
    }

    val availableWidthPx = with(density) { cardWidth.toPx() }
    val scale = if (widestPx > 0) availableWidthPx / widestPx.toFloat() else 1f
    val targetHeightPx = tallestPx * scale
    val cardHeight = with(density) { targetHeightPx.toDp() }

    Card(
        modifier = modifier
            .width(cardWidth)
            .height(cardHeight),
        shape = RoundedCornerShape(cornerRadius)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {

            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(key)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(23.dp)
                    .align(Alignment.BottomEnd)
                    .offset(x = 90.dp, y = (-10).dp)
                    .graphicsLayer { rotationZ = -45f }
                    .background(Color(0xFFFFE66D))
            ) {
                Text(
                    text = (deal.savings.take(2).ifBlank { "0" } + "% OFF"),
                    color = Color.Black,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(start = 36.dp, end = 12.dp)
                )
            }
        }
    }
}

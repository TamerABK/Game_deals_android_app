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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.request.ImageRequest
import coil.request.SuccessResult
import coil.compose.AsyncImage
import com.example.dealo.ui.theme.ChipText
import com.example.dealo.ui.theme.ChipYellow

@Composable
fun PromoCard(
    deal: com.example.dealo.data.model.GameDeal,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    cardWidth: Dp = 260.dp,
    maxCardWidth: Dp = 1000.dp,
    minCardWidth: Dp = 0.dp,
    minCardHeight: Dp = 0.dp,
    imageSizeCache: Map<String, Pair<Int, Int>>,
    onImageSizeReady: (String, Pair<Int, Int>) -> Unit = { _, _ -> },
    landscapeAspectRatio: Float = 24f / 9f,
    portraitAspectRatio: Float = 12f / 16f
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

    val (imgW, imgH) = cached ?: Pair(1, 1)
    val imageRatio = if (imgH > 0) imgW.toFloat() / imgH.toFloat() else 1f
    val chosenAspectRatio = if (imgW >= imgH) landscapeAspectRatio else portraitAspectRatio


    val baseWidthPx = with(density) { cardWidth.toPx() }
    val maxWidthPx = with(density) { maxCardWidth.toPx() }
    val minWidthPx = with(density) { minCardWidth.toPx() }
    val requiredWidthPx = with(density) { (minCardHeight * chosenAspectRatio).toPx() }


    var finalWidthPx = maxOf(baseWidthPx, minWidthPx, requiredWidthPx).coerceAtMost(maxWidthPx)


    var cardHeightPx = finalWidthPx / chosenAspectRatio


    val neededWidthForFullImagePx = cardHeightPx * imageRatio


    if (neededWidthForFullImagePx > finalWidthPx) {
        finalWidthPx = neededWidthForFullImagePx.coerceAtMost(maxWidthPx)

        cardHeightPx = finalWidthPx / chosenAspectRatio
    }

    val finalCardWidth = with(density) { finalWidthPx.toDp() }
    val finalCardHeight = with(density) { cardHeightPx.toDp() }

    Card(
        modifier = modifier
            .width(finalCardWidth)
            .height(finalCardHeight),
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

            val savingsValue = deal.savings.filter { it.isDigit() }.toIntOrNull() ?: 0
            if (savingsValue > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(23.dp)
                        .align(Alignment.BottomEnd)
                        .offset(x = 90.dp, y = (-10).dp)
                        .graphicsLayer { rotationZ = -45f }
                        .background(ChipYellow)
                ) {
                    Text(
                        text = (deal.savings.take(2).ifBlank { "0" } + "% OFF"),
                        style = ChipText,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(start = 36.dp, end = 12.dp, bottom = 1.dp)
                    )
                }
            }
        }
    }
}

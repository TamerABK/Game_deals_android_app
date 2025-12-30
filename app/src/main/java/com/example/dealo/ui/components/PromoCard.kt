package com.example.dealo.ui.components

import android.graphics.drawable.BitmapDrawable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.request.ImageRequest
import coil.request.SuccessResult
import coil.compose.AsyncImage
import com.example.dealo.data.model.GameDeal
import com.example.dealo.ui.theme.ChipText
import com.example.dealo.ui.theme.ChipYellow

@Composable
fun PromoCard(
    deal: GameDeal,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    cornerRadius: Dp = 24.dp,
    cardWidth: Dp = 300.dp,
    maxCardWidth: Dp = 1000.dp,
    minCardWidth: Dp = 0.dp,
    minCardHeight: Dp = 0.dp,
    imageSizeCache: Map<String, Pair<Int, Int>>,
    onImageSizeReady: (String, Pair<Int, Int>) -> Unit = { _, _ -> },
    landscapeAspectRatio: Float = 24f / 9f,
    portraitAspectRatio: Float = 12f / 16f,
    minLandscapeCardWidth: Dp = cardWidth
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
    val isLandscape = imgW >= imgH
    val chosenAspectRatio = if (isLandscape) landscapeAspectRatio else portraitAspectRatio

    val baseWidthPx = with(density) { cardWidth.toPx() }
    val maxWidthPx = with(density) { maxCardWidth.toPx() }
    val minWidthPx = with(density) { minCardWidth.toPx() }
    val requiredWidthPx = with(density) { (minCardHeight * chosenAspectRatio).toPx() }

    val minLandscapeWidthPx = with(density) { minLandscapeCardWidth.toPx() }

    var finalWidthPx = maxOf(
        baseWidthPx,
        minWidthPx,
        requiredWidthPx,
        if (isLandscape) minLandscapeWidthPx else 0f
    ).coerceAtMost(maxWidthPx)

    var cardHeightPx = finalWidthPx / chosenAspectRatio

    val neededWidthForFullImagePx = cardHeightPx * imageRatio

    if (neededWidthForFullImagePx > finalWidthPx) {
        finalWidthPx = neededWidthForFullImagePx.coerceAtMost(maxWidthPx)
        cardHeightPx = finalWidthPx / chosenAspectRatio
    }

    val finalCardWidth = with(density) { finalWidthPx.toDp() }
    val finalCardHeight = with(density) { cardHeightPx.toDp() }

    val scale = 0.8f
    val scaledCardWidth = finalCardWidth * scale
    val scaledCardHeight = finalCardHeight * scale
    val scaledCornerRadius = cornerRadius * scale

    Card(
        modifier = modifier
            .width(scaledCardWidth)
            .height(scaledCardHeight)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(scaledCornerRadius)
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
                val xOffset: Dp
                val yOffset: Dp

                if (scaledCardWidth > scaledCardHeight) {

                    xOffset = scaledCardWidth * 0.35f
                    yOffset = -scaledCardHeight * 0.06f
                } else {

                    xOffset = scaledCardWidth * 0.24f
                    yOffset = -scaledCardHeight * 0.06f
                }


                val ribbonWidth = scaledCardWidth * 1.4f
                val ribbonHeight = if (scaledCardWidth > scaledCardHeight) {
                    scaledCardHeight * 0.18f
                } else {
                    scaledCardHeight * 0.14f
                }

                val textXOffset = ribbonHeight * 0.4f

                val fontSize = with(density) { (ribbonHeight.toPx() * 0.65f).toSp() }

                Box(
                    modifier = Modifier
                        .width(ribbonWidth)
                        .height(ribbonHeight)
                        .align(Alignment.BottomEnd)
                        .offset(x = xOffset, y = yOffset)
                        .graphicsLayer { rotationZ = -45f }
                        .background(ChipYellow),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = (deal.savings.take(2).ifBlank { "0" } + "% OFF"),
                        style = ChipText.copy(fontSize = fontSize),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.offset(x = textXOffset)
                    )
                }
            }
        }
    }
}

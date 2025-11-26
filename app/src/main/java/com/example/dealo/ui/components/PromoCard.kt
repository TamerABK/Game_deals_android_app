package com.example.dealo.ui.components

import android.content.Context
import android.graphics.drawable.BitmapDrawable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.ImageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class ImagePalette(
    val width: Int,
    val height: Int
)

private suspend fun extractImagePalette(context: Context, imageUrl: String?): ImagePalette? {
    if (imageUrl.isNullOrBlank()) return null
    val request = ImageRequest.Builder(context)
        .data(imageUrl)
        .allowHardware(false)
        .build()
    val loader = ImageLoader.Builder(context).build()
    val result = withContext(Dispatchers.IO) { loader.execute(request) }
    val drawable = (result as? SuccessResult)?.drawable ?: return null
    val bitmap = (drawable as? BitmapDrawable)?.bitmap ?: return null
    return ImagePalette(width = bitmap.width, height = bitmap.height)
}

@Composable
fun PromoCard(
    deal: com.example.dealo.data.model.GameDeal,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    cardWidth: Dp = 260.dp
) {
    val context = LocalContext.current

    val defaultPalette = ImagePalette(width = 0, height = 0)

    val imagePalette = produceState(initialValue = defaultPalette, key1 = deal.thumb) {
        val res = extractImagePalette(context, deal.thumb)
        if (res != null) value = res
    }.value

    val isLoaded = imagePalette.width > 0 && imagePalette.height > 0

    val cardHeight = if (isLoaded) {
        cardWidth * (imagePalette.height.toFloat() / imagePalette.width.toFloat())
    } else {
        320.dp
    }

    Box(
        modifier = modifier
            .width(cardWidth)
            .height(cardHeight)
            .clip(RoundedCornerShape(cornerRadius))
    ) {
        if (!isLoaded) {
            // placeholder reserves space so lists can measure and scroll
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Color.LightGray)
            )
        } else {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(deal.thumb)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(cardHeight)
                    .clip(RoundedCornerShape(cornerRadius))
            )
        }

        // ribbon (shown over placeholder or image)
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
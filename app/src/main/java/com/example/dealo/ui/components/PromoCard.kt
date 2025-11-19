package com.example.dealo.ui.components

import android.content.Context
import android.graphics.drawable.BitmapDrawable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.palette.graphics.Palette
import coil.ImageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import coil.compose.AsyncImage
import coil.request.ImageResult
import com.example.dealo.data.model.GameDeal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private suspend fun extractPaletteColors(context: Context, imageUrl: String?): Pair<Int, Int>? {
    if (imageUrl.isNullOrBlank()) return null
    val request = ImageRequest.Builder(context)
        .data(imageUrl)
        .allowHardware(false) // needed to get Bitmap from drawable
        .build()
    val loader = ImageLoader.Builder(context).build()
    val result = withContext(Dispatchers.IO) { loader.execute(request) }
    val drawable = (result as? SuccessResult)?.drawable ?: return null
    val bitmap = (drawable as? BitmapDrawable)?.bitmap ?: return null
    val palette = Palette.from(bitmap).generate()
    // fallback ordering: vibrant -> dominant -> muted -> defaults
    val default1 = 0xFF7C4DFF.toInt()
    val default2 = 0xFF4B00D6.toInt()
    val c1 = palette.getVibrantColor(palette.getDominantColor(default1))
    val c2 = palette.getMutedColor(palette.getLightVibrantColor(default2))
    return Pair(c1, c2)
}

@Composable
fun PromoCard(
    deal: GameDeal,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    cardWidth: Dp = 260.dp
) {
    val context = LocalContext.current


    val paletteColors = produceState(
        initialValue = Pair(Color(0xFF7C4DFF), Color(0xFF4B00D6)),
        key1 = deal.thumb
    ) {
        val ints = extractPaletteColors(context, deal.thumb)
        if (ints != null) {
            value = Pair(Color(ints.first), Color(ints.second))
        }
    }.value

    Box(
        modifier = modifier
            .width(cardWidth)
            .height(320.dp)
            .clip(RoundedCornerShape(cornerRadius))
    ) {
        // blurred hazy gradient background based on the image palette
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            paletteColors.first.copy(alpha = 0.98f),
                            paletteColors.second.copy(alpha = 0.98f)
                        )
                    )
                )
                .blur(40.dp) // strong blur for the hazy effect
                .graphicsLayer { alpha = 0.95f }
        )

        // actual image shown in full (no cropping)
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(deal.thumb)
                .crossfade(true)
                .build(),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .matchParentSize()
                .clip(RoundedCornerShape(cornerRadius))
        )

        // ribbon / overlays (keep as before)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .align(Alignment.BottomEnd)
                .offset(x = (60).dp, y = (-18).dp)
                .graphicsLayer { rotationZ = -45f }
                .background(Color.Black.copy(alpha = 0.95f))
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .align(Alignment.BottomEnd)
                .offset(x = (60).dp, y = (-18).dp)
                .graphicsLayer { rotationZ = -45f }
                .background(Color(0xFFFFE66D))
        ) {
            Text(
                text = (deal.savings.take(2).ifBlank { "0" } + "% OFF"),
                color = Color.Black,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(start = 36.dp, end = 12.dp)
            )
        }

        Box(
            modifier = Modifier
                .padding(12.dp)
                .align(Alignment.TopStart)
        ) {
            Text(
                text = deal.title,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
        }

        Box(
            modifier = Modifier
                .padding(12.dp)
                .align(Alignment.BottomStart)
        ) {
            Column {
                Text(
                    text = "Now: $${deal.salePrice}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Was: $${deal.normalPrice}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                )
            }
        }
    }
}

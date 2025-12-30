package com.example.dealo.ui.components

import android.util.Log
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.dealo.data.model.GameDeal
import com.example.dealo.data.model.savingsText
import com.example.dealo.ui.theme.ChipYellow
import com.example.dealo.ui.theme.LightGradient
import com.example.dealo.ui.theme.NeonCyan
import java.text.DateFormat
import java.util.Date
import java.util.Locale
import com.example.dealo.R
import com.example.dealo.ui.theme.TestGradient
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.size.Size
import com.example.dealo.ui.theme.seacrhBarTextStyle
import kotlin.times
import androidx.core.net.toUri
import kotlin.div
import kotlin.times

fun Modifier.thickLineThrough(thickness: Dp = 2.dp, lineColor: Color = Color.White): Modifier =
    this.drawWithContent {
        drawContent()
        val y = size.height / 2f
        drawLine(
            color = lineColor,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = thickness.toPx(),
            cap = StrokeCap.Round
        )
    }

@Composable
fun DetailsPage(
    gameDeal: GameDeal,
    storeName: String,
    imageSizeCache: Map<String, Pair<Int, Int>>,
    isFavorited: Boolean,
    onFavoriteToggle: (GameDeal) -> Unit,
    onBack: () -> Unit = {}
) {
    var visible by remember { mutableStateOf(true) }
    val ctx = LocalContext.current
    val highQualityRequest = ImageRequest.Builder(ctx)
        .data(gameDeal.thumb)
        .size(Size.ORIGINAL)
        .allowHardware(false)
        .bitmapConfig(Bitmap.Config.ARGB_8888)
        .crossfade(true)
        .diskCachePolicy(CachePolicy.ENABLED)
        .memoryCachePolicy(CachePolicy.ENABLED)
        .build()

    if (visible) {
        Dialog(
            onDismissRequest = {
                visible = false
                onBack()
            },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                FullscreenDetailsContent(
                    gameDeal = gameDeal,
                    storeName = storeName,
                    imageSizeCache = imageSizeCache,
                    imageRequest = highQualityRequest,
                    isFavorited = isFavorited,
                    onFavoriteToggle = onFavoriteToggle,

                )
            }
        }
    }
}

@Composable
private fun FullscreenDetailsContent(
    gameDeal: GameDeal,
    storeName: String,
    imageSizeCache: Map<String, Pair<Int, Int>>,
    imageRequest: ImageRequest,
    isFavorited: Boolean,
    onFavoriteToggle: (GameDeal) -> Unit,

) {
    val config = LocalConfiguration.current
    val isLandscape = config.orientation == Configuration.ORIENTATION_LANDSCAPE
    val bgGradient = LightGradient

    val context = LocalContext.current
    val storeUrl = "https://www.cheapshark.com/redirect?dealID=${gameDeal.dealID}"

    val cached = imageSizeCache[gameDeal.thumb]
    val aspectRatio = cached?.let { (w, h) ->
        if (w > 0 && h > 0) w.toFloat() / h.toFloat() else 16f / 9f
    } ?: (16f / 9f)

    val density = LocalDensity.current
    val screenWidthDp = config.screenWidthDp.dp
    val screenWidthPx = with(density) { screenWidthDp.toPx() }
    val imageHeightPx = if (aspectRatio > 0f) screenWidthPx / aspectRatio else screenWidthPx / (16f / 9f)
    val imageHeightDp = with(density) { imageHeightPx.toDp() }
    val screenHeightDp = config.screenHeightDp.dp
    val bgMinHeight = (screenHeightDp - (imageHeightDp * 0.65f)).coerceAtLeast(0.dp)

    val maxImageHeightFraction = 0.60f
    val maxImageHeightDp = screenHeightDp * maxImageHeightFraction
    val finalImageHeightDp = imageHeightDp.coerceAtMost(maxImageHeightDp)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.Transparent
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (isLandscape) {
                Row(modifier = Modifier.fillMaxSize().background(LightGradient), verticalAlignment = Alignment.Top) {
                    LeftColumn(
                        gameDeal = gameDeal,
                        aspectRatio = aspectRatio,
                        maxImageHeight = finalImageHeightDp,
                        imageRequest = imageRequest,
                        modifier = Modifier.weight(0.45f)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    RightColumn(
                        gameDeal,
                        storeName,
                        Modifier.weight(0.55f),
                        isFavorited = isFavorited,
                        onFavoriteToggle = onFavoriteToggle
                    )
                }
            } else {

                val scale = if (aspectRatio > 1f) {
                    0.9f
                } else {
                    1f
                }
                val portraitImageHeightDp = (finalImageHeightDp * scale).coerceAtMost(screenHeightDp * 0.95f)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    AsyncImage(
                        model = imageRequest,
                        contentDescription = gameDeal.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(portraitImageHeightDp)
                            .align(Alignment.TopCenter),
                        contentScale = ContentScale.Crop
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = portraitImageHeightDp *0.90f)
                            .heightIn(min = bgMinHeight)
                            .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                            .background(bgGradient)
                            .padding(horizontal = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = gameDeal.title,
                                style = MaterialTheme.typography.displayLarge.copy(fontSize = 46.sp),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFFFE000)
                            )

                            Spacer(modifier = Modifier.height(24.dp))
                            Row(modifier = Modifier.padding(start = 8.dp, end = 24.dp).fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(
                                    text = gameDeal.dealRating.takeIf { it.isNotBlank() }
                                        ?.let { "Rating: $it" } ?: "No description available.",
                                    style = seacrhBarTextStyle,
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 10.dp)
                                )

                                IconButton(
                                    onClick = { onFavoriteToggle(gameDeal) },
                                    modifier = Modifier
                                        .size(44.dp)

                                ) {
                                    Icon(
                                        painter = painterResource(id = if (isFavorited) R.drawable.favorite_filled else R.drawable.favorite),
                                        contentDescription = "Favorite",
                                        tint = Color.Red,
                                        modifier = Modifier.size(28.dp)
                                    )

                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                InfoColumn(label = "RELEASE DATE", value = formattedRelease(gameDeal), modifier = Modifier.padding(start = 48.dp))
                                InfoColumn(label = "PLATFORM", value = storeName.ifBlank { gameDeal.storeID.ifBlank { "Unknown" } }, modifier = Modifier.padding(end=48.dp))
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            Surface(
                                shape = RoundedCornerShape(28.dp),
                                color = Color(0x66FFFFFF),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(72.dp)
                                    .padding(horizontal = 8.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 20.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    StatBlock(title = gameDeal.savingsText(), label = "Savings", icon = R.drawable.savings)
                                    StatBlock(title = gameDeal.metacriticScore ?: "-", label = "Metacritic", icon = R.drawable.award)
                                    StatBlock(title = gameDeal.dealRating, label = "Score", icon = R.drawable.score_sheet)
                                }
                            }

                            Spacer(modifier = Modifier.height(22.dp))

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$${gameDeal.salePrice}",
                                    style= seacrhBarTextStyle,
                                    color = NeonCyan,
                                    fontSize = 44.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(modifier = Modifier.height(1.dp))
                                Text(
                                    text = "$${gameDeal.normalPrice}",
                                    style= seacrhBarTextStyle,
                                    color = ChipYellow,
                                    modifier = Modifier.thickLineThrough(thickness = 3.dp, lineColor = Color.Red),
                                    fontSize = 20.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(28.dp))

                            Button(
                                onClick =  {

                                    try {
                                        val intent = Intent(Intent.ACTION_VIEW, storeUrl.toUri())
                                        context.startActivity(intent)
                                    } catch (e: Exception) {
                                        e.message?.let { Log.d("DetailsScreen",it) }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(72.dp)
                                    .padding(horizontal = 8.dp)
                                    .shadow(6.dp, RoundedCornerShape(36.dp)),
                                colors = ButtonDefaults.buttonColors(containerColor = ChipYellow),
                                shape = RoundedCornerShape(36.dp)
                            ) {
                                Text(
                                    text = "Go to Store",
                                    fontSize = 24.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }
                }
            }
        }
    }
}


@Composable
private fun LeftColumn(
    gameDeal: GameDeal,
    aspectRatio: Float,
    maxImageHeight: Dp,
    imageRequest: ImageRequest,
    modifier: Modifier = Modifier,
) {
    val safeAspect = aspectRatio.takeIf { it > 0f } ?: (16f / 9f)
    val isPortrait = safeAspect < 1f

    Column(
        modifier = modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isPortrait) {

            AsyncImage(
                model = imageRequest,
                contentDescription = gameDeal.title,
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .heightIn(max = maxImageHeight)
                    .aspectRatio(safeAspect)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Fit
            )
        } else {

            AsyncImage(
                model = imageRequest,
                contentDescription = gameDeal.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(safeAspect)
                    .heightIn(max = maxImageHeight)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}



@Composable
private fun RightColumn(
    gameDeal: GameDeal,
    storeName: String,
    modifier: Modifier = Modifier,
    isFavorited: Boolean,
    onFavoriteToggle: (GameDeal) -> Unit
) {
    val context = LocalContext.current
    val storeUrl = "https://www.cheapshark.com/redirect?dealID=${gameDeal.dealID}"

    Column(
        modifier = modifier
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
            .padding(8.dp)
    ) {
        Text(
            text = gameDeal.title,
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.ExtraBold,
            color = ChipYellow
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.padding(start = 8.dp, end = 24.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = gameDeal.dealRating.takeIf { it.isNotBlank() }
                    ?.let { "Rating: $it" } ?: "No description available.",
                style = seacrhBarTextStyle,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 10.dp)
            )

            IconButton(
                onClick = { onFavoriteToggle(gameDeal) },
                modifier = Modifier
                    .size(44.dp)

            ) {
                Icon(
                    painter = painterResource(id = if (isFavorited) R.drawable.favorite_filled else R.drawable.favorite),
                    contentDescription = "Favorite",
                    tint = Color.Red,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            InfoColumn(label = "RELEASE DATE", value = formattedRelease(gameDeal), modifier = Modifier.padding(start = 36.dp))
            InfoColumn(label = "PLATFORM", value = storeName.ifBlank { gameDeal.storeID.ifBlank { "Unknown" } },modifier = Modifier.padding(end = 36.dp))
        }

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color(0x66FFFFFF),
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatBlock(title = gameDeal.savingsText(), label = "Savings", icon = R.drawable.savings)
                StatBlock(title = gameDeal.metacriticScore ?: "-", label = "Metacritic", icon = R.drawable.award)
                StatBlock(title = gameDeal.dealRating, label = "Score", icon = R.drawable.score_sheet)
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row( modifier = Modifier.fillMaxWidth(),horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "$${gameDeal.salePrice}",
                style= seacrhBarTextStyle,
                color = NeonCyan,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "$${gameDeal.normalPrice}",
                style= seacrhBarTextStyle,
                color = ChipYellow,
                modifier = Modifier.thickLineThrough(thickness = 3.dp, lineColor = Color.Red),
                fontSize = 20.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {

                try {
                    val intent = Intent(Intent.ACTION_VIEW, storeUrl.toUri())
                    context.startActivity(intent)
                } catch (e: Exception) {
                    e.message?.let { Log.d("DetailsScreen",it) }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            shape = RoundedCornerShape(32.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ChipYellow)
        ) {
            Text(text = "Go To Store", fontWeight = FontWeight.ExtraBold, color = Color.Black)
        }
    }
}

@Composable
private fun InfoColumn(label: String, value: String, modifier: Modifier =Modifier) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Text(text = label, style = MaterialTheme.typography.labelLarge, color = NeonCyan, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = value, style = MaterialTheme.typography.bodyLarge, color = Color.White)
    }
}

@Composable
private fun StatBlock(title: String, label: String, icon : Int) {
    Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = "",
            tint = ChipYellow,
            modifier = Modifier.size(32.dp).align(Alignment.CenterVertically).padding(end = 6.dp)
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = ChipYellow,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = Color.White)
        }
    }
}

private fun formattedRelease(gameDeal: GameDeal): String {
    return if (gameDeal.releaseDate > 0) {
        try {
            DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.getDefault())
                .format(Date(gameDeal.releaseDate * 1000L))
        } catch (e: Exception) {
            "Unknown"
        }
    } else {
        "Unknown"
    }
}

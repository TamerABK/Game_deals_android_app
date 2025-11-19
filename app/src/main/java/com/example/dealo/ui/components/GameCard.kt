package com.example.dealo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.dealo.R
import com.example.dealo.data.model.GameDeal
import com.example.dealo.ui.theme.Dimens
import com.example.dealo.ui.theme.Purple80
import com.example.dealo.ui.theme.Shapes

@Composable
fun GameCard(deal: GameDeal) {
    Column(
        modifier = Modifier
            .padding(Dimens.PaddingLarge)
            .border(1.dp, Purple80, Shapes.medium)
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(deal.thumb)
                .crossfade(true)
                .build(),
            contentDescription = deal.title,
            contentScale = ContentScale.Crop,
            placeholder = painterResource(R.drawable.placeholder),
            error = painterResource(R.drawable.error_image),
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .clip(RoundedCornerShape(8.dp))
        )

        Text(text = deal.title)
        Text(text = "Sale Price: ${deal.salePrice}$")
        Text(text = "Normal Price: ${deal.normalPrice}$")
        Text(text = "Savings: ${"%.2f".format(deal.savings.toFloat())}%")
        if (deal.metacriticScore?.isNotEmpty() ?: false) {
            Text(text = "Metacritic Score: ${deal.metacriticScore}")
        }
    }
}


@Preview(showBackground = true)
@Composable
fun PreviewGameCard() {
    val sampleDeal = GameDeal(
        internalName = "HITMAN2SILENTASSASSIN",
        title = "Hitman 2: Silent Assassin",
        metacriticLink = "/game/hitman-2-silent-assassin/",
        dealID = "9LFlfPPXEpdvcFz68YG4VUutBRsMNuc2at1lcODyQYk%3D",
        storeID = "1",
        gameID = "334",
        salePrice = "0.89",
        normalPrice = "8.99",
        isOnSale = "1",
        savings = "90.100111",
        metacriticScore = "87",
        steamRatingText = "Mostly Positive",
        steamRatingPercent = "78",
        steamRatingCount = "1640",
        steamAppID = "6850",
        releaseDate = 1033430400,
        lastChange = 1760376873,
        dealRating = "9.8",
        thumb = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/6850/capsule_231x87.jpg?t=1732293077"
    )
    GameCard(deal = sampleDeal)
}

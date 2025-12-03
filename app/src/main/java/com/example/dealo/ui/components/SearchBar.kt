package com.example.dealo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dealo.R

@Composable
fun YellowCardWithShadow(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier.padding(top = 20.dp), contentAlignment = Alignment.Center) {

        Box(
            modifier = Modifier
                .offset(y = 5.dp, x = 0.dp)
                .graphicsLayer {
                    rotationZ = 1.5f
                    transformOrigin = TransformOrigin(0f, 0f)
                }
                .clip(
                    GenericShape { size, _ ->
                        moveTo(0f, 0f)
                        lineTo(size.width, 0f)
                        lineTo(size.width, size.height)
                        lineTo(0f, size.height)
                        close()
                    }
                )
                .background(Color.Black)
                .height(28.dp)
                .fillMaxWidth()
        )

        Box(
            modifier = Modifier
                .background(Color(0xFFFFEF38))
                .height(32.dp)
                .fillMaxWidth()
        ) {
            content()
        }
    }
}

@Composable
fun SearchBar(value: String, onValueChange: (String) -> Unit) {
    YellowCardWithShadow(modifier = Modifier.fillMaxWidth(0.65f).padding(horizontal = 10.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
        ) {
            Icon(
                painter = painterResource(id = R.drawable.search_icon),
                contentDescription = "Search",
                tint = Color.Black,
                modifier = Modifier.padding(horizontal =6.dp, vertical =6.dp).size(20.dp)
            )
            Spacer(Modifier.width(18.dp))
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
                textStyle = LocalTextStyle.current.copy(
                    color = Color.Black,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                ),

            )
        }
    }
}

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
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dealo.R
import com.example.dealo.ui.theme.ChipYellow
import com.example.dealo.ui.theme.seacrhBarTextStyle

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
                .background(ChipYellow)
                .height(32.dp)
                .fillMaxWidth()
        ) {
            content()
        }
    }
}



@Composable
fun SearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    onClick: (String) ->Unit,
    cursorWidth: Dp = 2.dp,
    cursorHeightFactor: Float = 0.7f
) {

    var tfv by remember { mutableStateOf(TextFieldValue(text = value)) }
    LaunchedEffect(value) {
        if (value != tfv.text) tfv = tfv.copy(text = value)
    }

    var layoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
    val cursorColor = Color.Black
    val density = LocalDensity.current

    YellowCardWithShadow(modifier = Modifier.fillMaxWidth(1f).padding(horizontal = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(
                onClick = { onClick(tfv.text) }
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.search_icon),
                    contentDescription = "Search",
                    tint = Color.Black,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp).size(20.dp)
                )
            }
            Spacer(Modifier.width(18.dp))

            BasicTextField(
                value = tfv,
                onValueChange = {
                    tfv = it
                    onValueChange(it.text)
                },
                singleLine = true,
                cursorBrush = SolidColor(Color.Transparent), // hide default cursor
                onTextLayout = { layoutResult = it },
                textStyle = seacrhBarTextStyle,
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically)
                    .drawBehind {
                        val lr = layoutResult ?: return@drawBehind
                        val sel = tfv.selection
                        val offset = sel.end.coerceIn(0, tfv.text.length)
                        val rect = lr.getCursorRect(offset) // caret rect
                        val cw = with(density) { cursorWidth.toPx() }
                        val ch = rect.height * cursorHeightFactor
                        val cx = rect.left
                        val cy = rect.top + (rect.height - ch) / 2f
                        drawRect(color = cursorColor, topLeft = Offset(cx, cy), size = Size(cw, ch))
                    }
            )
        }
    }
}

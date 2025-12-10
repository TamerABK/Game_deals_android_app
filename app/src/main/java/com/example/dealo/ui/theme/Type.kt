package com.example.dealo.ui.theme


import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

import com.example.dealo.R


val beboFont = FontFamily(Font(R.font.dgbebot, FontWeight.Normal))

val acuminFont = FontFamily(Font(R.font.acuminvariableconcept, FontWeight.Normal))
val SectionHeader = TextStyle(
    fontFamily = beboFont,
    fontWeight = FontWeight.ExtraBold,
    fontSize = 32.sp,
    letterSpacing = 1.sp
)

val DealHeader = TextStyle(
    fontFamily = beboFont,
    fontWeight = FontWeight.Bold,
    fontSize = 24.sp,
    letterSpacing = 0.5.sp
)

val seacrhBarTextStyle = TextStyle(
    fontFamily = beboFont,
    fontWeight = FontWeight.Medium,
    fontSize = 16.sp
)
val GameTitle = TextStyle(
    fontFamily = acuminFont,
    fontWeight = FontWeight.Bold,
    fontSize = 20.sp
)

val Description = TextStyle(
    fontFamily = acuminFont,
    fontWeight = FontWeight.Medium,
    fontSize = 16.sp
)

val ChipText = TextStyle(
    fontFamily = beboFont,
    fontWeight = FontWeight.SemiBold,
    fontSize = 16.sp
)

val SmallUiText = TextStyle(
    fontFamily = acuminFont,
    fontWeight = FontWeight.Medium,
    fontSize = 14.sp
)

val AppTypography = Typography(
    headlineLarge = SectionHeader,
    headlineMedium = DealHeader,
    titleLarge = GameTitle,
    bodyLarge = Description,
    labelLarge = ChipText,
    labelMedium = SmallUiText
)

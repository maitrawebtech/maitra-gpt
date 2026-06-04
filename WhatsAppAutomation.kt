package com.maitra.maitragpt.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val MaitraTypography = Typography(
    displayLarge  = TextStyle(fontSize = 36.sp, fontWeight = FontWeight.Black,  letterSpacing = 3.sp,   color = NeonBlue),
    headlineLarge = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold,   letterSpacing = 1.sp,   color = TextPrimary),
    headlineMedium= TextStyle(fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary),
    titleMedium   = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium,  color = TextPrimary),
    bodyLarge     = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Normal,  lineHeight = 24.sp, color = TextPrimary),
    bodyMedium    = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Normal,  lineHeight = 20.sp, color = TextPrimary),
    labelSmall    = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Medium,  letterSpacing = 1.2.sp, color = TextSecondary)
)

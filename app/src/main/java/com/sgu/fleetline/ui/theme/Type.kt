package com.sgu.fleetline.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Typography tokens from `designs/tokens.json`.
 *
 * Roboto is the platform default font on Android, so [FontFamily.Default]
 * resolves to Roboto without bundling font files.
 */
object FleetlineType {
    val HeadingScreen = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.sp,
    )
    val HeadingAppBar = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.sp,
    )
    val HeadingSection = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 20.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.sp,
    )
    val TitleCard = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.sp,
    )
    val TitleCompact = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 16.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.sp,
    )
    val BodyDefault = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.sp,
    )
    val BodySupporting = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.sp,
    )
    val LabelLink = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.sp,
    )
    val LabelMetadata = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.sp,
    )
}

/** Material3 typography slot mapping for the design tokens. */
val FleetlineTypography = Typography(
    displaySmall = FleetlineType.HeadingScreen,
    headlineSmall = FleetlineType.HeadingScreen,
    titleLarge = FleetlineType.HeadingSection,
    titleMedium = FleetlineType.TitleCard,
    titleSmall = FleetlineType.TitleCompact,
    bodyLarge = FleetlineType.BodyDefault,
    bodyMedium = FleetlineType.BodyDefault,
    bodySmall = FleetlineType.BodySupporting,
    labelLarge = FleetlineType.LabelLink,
    labelMedium = FleetlineType.LabelMetadata,
    labelSmall = FleetlineType.LabelMetadata,
)

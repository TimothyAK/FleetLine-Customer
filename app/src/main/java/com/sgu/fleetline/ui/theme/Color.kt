package com.sgu.fleetline.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Design tokens sourced from `designs/tokens.json`.
 * These are the raw semantic colors. Compose screens should prefer
 * [androidx.compose.material3.MaterialTheme.colorScheme] roles, which are
 * mapped from these values in [FleetlineTheme].
 */

// Surface
val SurfaceDefault = Color(0xFFFFFFFF)
val SurfaceCanvas = Color(0xFFF7F9FB)
val SurfaceSelected = Color(0xFFDFEBF9)
val SurfaceNotice = Color(0xFFEAF0F8)
val SurfaceSkeleton = Color(0xFFE4EAF1)
val SurfaceError = Color(0xFFFFF0EE)

// Text
val TextPrimary = Color(0xFF18212F)
val TextSecondary = Color(0xFF536173)
val TextLink = Color(0xFF0E2140)
val TextOnPrimary = Color(0xFFFFFFFF)
val TextErrorTitle = Color(0xFFA31B1B)
val TextErrorBody = Color(0xFF752525)

// Action
val ActionPrimary = Color(0xFF0E2140)
val ActionDestructive = Color(0xFFA82222)

// Border
val BorderSecondary = Color(0xFFC8CFDA)

// Dark theme (derived; not part of the source tokens)
val DarkBackground = Color(0xFF0F1216)
val DarkSurface = Color(0xFF171C24)
val DarkSurfaceVariant = Color(0xFF2A323E)
val DarkOnSurface = Color(0xFFE4E9F0)
val DarkOnSurfaceVariant = Color(0xFFC2CAD6)
val DarkOutline = Color(0xFF4A5462)
val DarkPrimary = Color(0xFFB9CBE8)
val DarkOnPrimary = Color(0xFF0E2140)
val DarkError = Color(0xFFFFB4AB)
val DarkErrorContainer = Color(0xFF93000A)
val DarkOnErrorContainer = Color(0xFFFFDAD6)

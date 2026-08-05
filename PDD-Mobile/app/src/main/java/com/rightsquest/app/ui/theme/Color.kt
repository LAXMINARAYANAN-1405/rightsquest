package com.rightsquest.app.ui.theme

import androidx.compose.ui.graphics.Color

// RightsQuest design system — Refined Brand Palette (Phase 3 Green Branding)
val PrimaryGreen = Color(0xFF22C55E)
val SecondaryGreen = Color(0xFF16A34A)

// Light mode
val BackgroundLight = Color(0xFFFFFFFF)
val SurfaceLight = Color(0xFFF5F7F5)
val TextPrimaryLight = Color(0xFF111111)
val TextSecondaryLight = Color(0xFF6B7280)
val BorderLight = Color(0xFFE0E0E0)

// Dark mode
val BackgroundDark = Color(0xFF0B0F0C)
val SurfaceDark = Color(0xFF121714)
val TextPrimaryDark = Color(0xFFFFFFFF)
val TextSecondaryDark = Color(0xFF9CA3AF)
val BorderDark = Color(0xFF222824)

// Semantic (same for both modes)
val SuccessGreen = Color(0xFF2ECC71)
val ErrorRed = Color(0xFFE74C3C)
val WarningAmber = Color(0xFFF39C12)

// Card & components opacity tokens
val CardSurface = Color(0x14FFFFFF)
val CardBorder = Color(0x1FFFFFFF)

// Legacy system compatibility mappings
val PrimaryBlue = PrimaryGreen
val DarkBlue = SecondaryGreen
val DeepNavy = BackgroundDark
val MidNavy = Color(0xFF0F1F14) // Dark mode subtle gradient end
val MutedBlue = TextSecondaryDark
val RqWhite = Color(0xFFFFFFFF)
val WhiteDim25 = Color(0x40FFFFFF)
val WhiteDim35 = Color(0x59FFFFFF)
val WhiteDim40 = Color(0x66FFFFFF)

// Premium light auth colors mapped to new green branding
val AuthPrimaryBlue = PrimaryGreen
val AuthBackground = BackgroundLight
val AuthTextPrimary = TextPrimaryLight
val AuthTextSecondary = TextSecondaryLight
val AuthFieldBorder = BorderLight
val AuthFieldBorderFocused = PrimaryGreen
val AuthSurfaceWhite = Color(0xFFFFFFFF)

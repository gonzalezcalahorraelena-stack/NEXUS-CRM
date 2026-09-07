package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// ==========================================
// Vivid Precision Design System Color Tokens
// ==========================================

val VividPrimary = Color(0xFF4648D4)               // Electric Violet Primary
val VividOnPrimary = Color(0xFFFFFFFF)
val VividPrimaryContainer = Color(0xFF6063EE)
val VividOnPrimaryContainer = Color(0xFFFFFBFF)
val VividInversePrimary = Color(0xFFC0C1FF)

val VividSecondary = Color(0xFF006591)             // Sky Blue / Precision Blue
val VividOnSecondary = Color(0xFFFFFFFF)
val VividSecondaryContainer = Color(0xFF39B8FD)
val VividOnSecondaryContainer = Color(0xFF004666)

val VividTertiary = Color(0xFF904900)              // Warm Amber / Bronze
val VividOnTertiary = Color(0xFFFFFFFF)
val VividTertiaryContainer = Color(0xFFB55D00)
val VividOnTertiaryContainer = Color(0xFFFFFBFF)

val VividError = Color(0xFFBA1A1A)
val VividOnError = Color(0xFFFFFFFF)
val VividErrorContainer = Color(0xFFFFDAD6)
val VividOnErrorContainer = Color(0xFF93000A)

val VividBackground = Color(0xFFF8F9FF)            // Lightest slate tint
val VividOnBackground = Color(0xFF0B1C30)          // Near-black Onyx

val VividSurface = Color(0xFFF8F9FF)
val VividSurfaceDim = Color(0xFFCBDBF5)
val VividSurfaceBright = Color(0xFFF8F9FF)
val VividSurfaceContainerLowest = Color(0xFFFFFFFF) // Pure white card surface
val VividSurfaceContainerLow = Color(0xFFEFF4FF)
val VividSurfaceContainer = Color(0xFFE5EEFF)
val VividSurfaceContainerHigh = Color(0xFFDCE9FF)
val VividSurfaceContainerHighest = Color(0xFFD3E4FE)
val VividSurfaceVariant = Color(0xFFD3E4FE)

val VividOnSurface = Color(0xFF0B1C30)
val VividOnSurfaceVariant = Color(0xFF464554)
val VividInverseSurface = Color(0xFF213145)
val VividInverseOnSurface = Color(0xFFEAF1FF)

val VividOutline = Color(0xFF767586)
val VividOutlineVariant = Color(0xFFC7C4D7)
val VividSurfaceTint = Color(0xFF494BD6)

// Fixed Variants
val VividPrimaryFixed = Color(0xFFE1E0FF)
val VividPrimaryFixedDim = Color(0xFFC0C1FF)
val VividOnPrimaryFixed = Color(0xFF07006C)
val VividOnPrimaryFixedVariant = Color(0xFF2F2EBE)

val VividSecondaryFixed = Color(0xFFC9E6FF)
val VividSecondaryFixedDim = Color(0xFF89CEFF)
val VividOnSecondaryFixed = Color(0xFF001E2F)
val VividOnSecondaryFixedVariant = Color(0xFF004C6E)

val VividTertiaryFixed = Color(0xFFFFDCC5)
val VividTertiaryFixedDim = Color(0xFFFFB783)
val VividOnTertiaryFixed = Color(0xFF301400)
val VividOnTertiaryFixedVariant = Color(0xFF703700)

// Bento & Component Semantic Mapping to Vivid Precision
val BentoBackground = VividBackground
val BentoSurface = VividSurfaceContainerLowest
val BentoSurfaceVariant = VividSurfaceContainerLow
val BentoHeroContainer = VividPrimaryFixed
val BentoHeroOnContainer = VividOnPrimaryFixed
val BentoBorder = VividOutlineVariant
val BentoBorderLight = VividSurfaceContainerHighest
val BentoTextPrimary = VividOnSurface
val BentoTextSecondary = VividOnSurfaceVariant
val BentoPrimary = VividPrimary

// Badges & Status Chips
val BentoBadgeSky = VividSecondaryFixed
val BentoBadgeSkyText = VividOnSecondaryFixed
val BentoBadgeMint = Color(0xFFD1FAE5)
val BentoBadgeMintText = Color(0xFF065F46)
val BentoBadgeAlert = VividErrorContainer
val BentoBadgeAlertText = VividOnErrorContainer
val BentoBadgeAmber = VividTertiaryFixed
val BentoBadgeAmberText = VividOnTertiaryFixed

// Brand Aliases
val BrandPrimary = VividPrimary
val BrandPrimaryVariant = VividPrimaryContainer
val BrandSecondary = VividSecondary
val BrandSecondaryContainer = VividSecondaryContainer
val BrandAccent = VividTertiary
val BrandBackgroundLight = VividBackground
val BrandSurfaceLight = VividSurfaceContainerLowest
val BrandSurfaceLightVariant = VividSurfaceContainerLow

// Dark Theme Palette
val BrandBackgroundDark = Color(0xFF0B1420)
val BrandSurfaceDark = Color(0xFF132030)
val BrandSurfaceDarkVariant = Color(0xFF1C2C40)
val BrandBorderDark = Color(0xFF3B4B60)

// Functional Status Colors
val StatusWon = Color(0xFF059669)
val StatusWonContainer = Color(0xFFD1FAE5)
val StatusProgress = VividSecondary
val StatusProgressContainer = VividSecondaryFixed
val StatusNegotiation = VividTertiary
val StatusNegotiationContainer = VividTertiaryFixed
val StatusLost = VividError
val StatusLostContainer = VividErrorContainer
val StatusPurple = VividPrimary
val StatusPurpleContainer = VividPrimaryFixed
val StatusTeal = Color(0xFF0D9488)
val StatusTealContainer = Color(0xFFCCFBF1)

// Office Sync Architecture Colors
val FrontOfficeColor = VividPrimary
val MiddleOfficeColor = VividSecondary
val BackOfficeColor = Color(0xFF059669)



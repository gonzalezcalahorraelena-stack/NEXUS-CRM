package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Bento Grid Theme Palette
val BentoBackground = Color(0xFFF7F2FA)          // Soft lavender canvas
val BentoSurface = Color(0xFFFFFFFF)             // Clean white tile
val BentoSurfaceVariant = Color(0xFFF3EDF7)      // Light lilac tinted tile
val BentoHeroContainer = Color(0xFFEADDFF)       // Hero Lavender card
val BentoHeroOnContainer = Color(0xFF21005D)     // Deep Royal Violet text/icons
val BentoBorder = Color(0xFFCAC4D0)              // Crisp tile border
val BentoBorderLight = Color(0xFFE7E0EC)         // Subtle tile border
val BentoTextPrimary = Color(0xFF1D1B20)         // Slate Onyx
val BentoTextSecondary = Color(0xFF49454F)       // Neutral Muted
val BentoPrimary = Color(0xFF6750A4)             // Signature Purple Accent

// Bento Accent Badge Colors
val BentoBadgeSky = Color(0xFFD3E3FD)            // Soft sky blue badge
val BentoBadgeSkyText = Color(0xFF041E49)        // Deep navy text
val BentoBadgeMint = Color(0xFFC4EED0)           // Soft sage/mint badge
val BentoBadgeMintText = Color(0xFF072711)       // Forest green text
val BentoBadgeAlert = Color(0xFFFFDAD6)          // Urgent Coral badge
val BentoBadgeAlertText = Color(0xFF410002)      // Deep Crimson text
val BentoBadgeAmber = Color(0xFFFEF3C7)          // Warm Amber badge
val BentoBadgeAmberText = Color(0xFF78350F)      // Deep Amber text

// Brand aliases for compatibility across views
val BrandPrimary = BentoHeroOnContainer
val BrandPrimaryVariant = Color(0xFF381E72)
val BrandSecondary = BentoPrimary
val BrandSecondaryContainer = BentoHeroContainer
val BrandAccent = Color(0xFF386A20)
val BrandBackgroundLight = BentoBackground
val BrandSurfaceLight = BentoSurface
val BrandSurfaceLightVariant = BentoSurfaceVariant

// Dark Theme Colors
val BrandBackgroundDark = Color(0xFF141218)
val BrandSurfaceDark = Color(0xFF211F26)
val BrandSurfaceDarkVariant = Color(0xFF2B2930)
val BrandBorderDark = Color(0xFF49454F)

// Functional Status Colors (Bento aligned)
val StatusWon = Color(0xFF1B6E32)                // Rich Emerald
val StatusWonContainer = BentoBadgeMint
val StatusProgress = Color(0xFF0B57D0)           // Sky Blue
val StatusProgressContainer = BentoBadgeSky
val StatusNegotiation = Color(0xFFB45309)        // Amber
val StatusNegotiationContainer = BentoBadgeAmber
val StatusLost = Color(0xFFB3261E)               // Red Alert
val StatusLostContainer = BentoBadgeAlert
val StatusPurple = BentoPrimary
val StatusPurpleContainer = BentoHeroContainer
val StatusTeal = Color(0xFF006A60)
val StatusTealContainer = Color(0xFFC4EED0)

// Office Sync Architecture Colors
val FrontOfficeColor = Color(0xFF6750A4)         // Purple: CRM, Ventas, Marketing
val MiddleOfficeColor = Color(0xFF006A60)        // Teal: Cotejo, Riesgo, Legal
val BackOfficeColor = Color(0xFF1B6E32)          // Green: ERP, Facturación, Almacén


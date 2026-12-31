package com.lyang.savings.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Primary Minimalist Fintech Palette (Emerald & Ink)
val BrandGreen = Color(0xFF059669)       // Refined Emerald (Light primary)
val BrandGreenLight = Color(0xFF10B981)  // Bright Emerald (Dark primary)
val BrandGreenDark = Color(0xFF047857)
val BrandBlack = Color(0xFF0F172A)       // Deep Slate Ink
val BrandWhite = Color(0xFFFFFFFF)

// Secondary / Accent colors (kept for compatibility & semantic accents)
val BrandOrange = Color(0xFFD97706)      // Refined Warm Amber
val BrandOrangeLight = Color(0xFFF59E0B)
val SecondaryBlue = Color(0xFF2563EB)    // Crisp Royal Blue

// Minimalist Neutral Surfaces
val BgLight = Color(0xFFF6F7F9)          // Apple Wallet / Notion cool off-white
val SurfaceLight = Color(0xFFFFFFFF)
val SurfaceVariantLight = Color(0xFFEEF1F5)
val BorderLight = Color(0xFFE5E7EB)
val TextPrimaryLight = Color(0xFF0F172A)
val TextSecondaryLight = Color(0xFF64748B)

val BgDark = Color(0xFF0B0D10)           // Deep Obsidian
val SurfaceDark = Color(0xFF14171C)
val SurfaceVariantDark = Color(0xFF1E2229)
val BorderDark = Color(0xFF242933)
val TextPrimaryDark = Color(0xFFF8FAFC)
val TextSecondaryDark = Color(0xFF94A3B8)

// Gradients
val GreenGradient = Brush.verticalGradient(listOf(BrandGreen, BrandGreenLight))
val DarkGradient = Brush.verticalGradient(listOf(Color(0xFF1E242B), Color(0xFF0F172A)))

// Semantic Status Colors
val Success = Color(0xFF059669)
val Warning = Color(0xFFD97706)
val Error = Color(0xFFDC2626)

// Standard Material Colors (for compatibility)
val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)
val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

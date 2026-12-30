package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Dark-First Athletic Palette (Obsidian Carbon + Electric Volt + Performance Cyan + Signal Amber)
val ObsidianBg = Color(0xFF0C0F14)
val ObsidianSurface = Color(0xFF131820)
val ObsidianSurfaceVariant = Color(0xFF1B222D)
val ObsidianSurfaceElevated = Color(0xFF232C3B)
val ObsidianOutline = Color(0xFF334155)
val ObsidianOutlineVariant = Color(0xFF222B38)

val ElectricVolt = Color(0xFFC8FF2E)
val OnElectricVolt = Color(0xFF101800)
val ElectricVoltContainer = Color(0xFF263306)
val OnElectricVoltContainer = Color(0xFFDCFF78)

val PerformanceCyan = Color(0xFF38BDF8)
val OnPerformanceCyan = Color(0xFF002030)
val PerformanceCyanContainer = Color(0xFF0B2A3D)
val OnPerformanceCyanContainer = Color(0xFFBAE6FD)

val SignalAmber = Color(0xFFFF8A3D)
val OnSignalAmber = Color(0xFF291100)
val SignalAmberContainer = Color(0xFF3D1D08)
val OnSignalAmberContainer = Color(0xFFFFD0B0)

val ChalkWhite = Color(0xFFF3F6FA)
val SlateMuted = Color(0xFF94A3B8)
val CoralError = Color(0xFFFF5C72)
val OnCoralError = Color(0xFF3D000D)

// Light Palette (High-Contrast Athletic Chalk)
val LightBg = Color(0xFFF5F7FA)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFE8EEF5)
val LightOutline = Color(0xFFCBD5E1)
val LightPrimary = Color(0xFF4D7C0F)
val LightPrimaryContainer = Color(0xFFECFCCB)
val LightOnPrimaryContainer = Color(0xFF1A2E05)
val LightSecondary = Color(0xFF0284C7)
val LightSecondaryContainer = Color(0xFFE0F2FE)
val LightOnSecondaryContainer = Color(0xFF082F49)
val LightTertiary = Color(0xFFEA580C)
val LightTertiaryContainer = Color(0xFFFFEDD5)
val LightOnTertiaryContainer = Color(0xFF431407)
val LightOnSurface = Color(0xFF0F172A)
val LightOnSurfaceVariant = Color(0xFF475569)

// Semantic status accents
val EmeraldSuccessDark = Color(0xFF22C55E)
val EmeraldSuccessContainerDark = Color(0xFF0A2E1A)
val EmeraldSuccessLight = Color(0xFF15803D)
val EmeraldSuccessContainerLight = Color(0xFFDCFCE7)

@Immutable
data class AthleticColors(
    val success: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val deload: Color,
    val deloadContainer: Color,
    val onDeloadContainer: Color,
    val neutralBadge: Color,
    val onNeutralBadge: Color,
    val cardElevated: Color,
    val heroGradientStart: Color,
    val heroGradientEnd: Color,
)

val DarkAthleticColors = AthleticColors(
    success = EmeraldSuccessDark,
    successContainer = EmeraldSuccessContainerDark,
    onSuccessContainer = Color(0xFF86EFAC),
    warning = SignalAmber,
    warningContainer = SignalAmberContainer,
    onWarningContainer = OnSignalAmberContainer,
    deload = PerformanceCyan,
    deloadContainer = PerformanceCyanContainer,
    onDeloadContainer = OnPerformanceCyanContainer,
    neutralBadge = Color(0xFF242D3B),
    onNeutralBadge = SlateMuted,
    cardElevated = ObsidianSurfaceElevated,
    heroGradientStart = Color(0xFF17222D),
    heroGradientEnd = Color(0xFF10171F),
)

val LightAthleticColors = AthleticColors(
    success = EmeraldSuccessLight,
    successContainer = EmeraldSuccessContainerLight,
    onSuccessContainer = Color(0xFF14532D),
    warning = LightTertiary,
    warningContainer = LightTertiaryContainer,
    onWarningContainer = LightOnTertiaryContainer,
    deload = LightSecondary,
    deloadContainer = LightSecondaryContainer,
    onDeloadContainer = LightOnSecondaryContainer,
    neutralBadge = Color(0xFFE2E8F0),
    onNeutralBadge = Color(0xFF475569),
    cardElevated = Color(0xFFF1F5F9),
    heroGradientStart = Color(0xFFEFF6FF),
    heroGradientEnd = Color(0xFFF8FAFC),
)

val LocalAthleticColors = staticCompositionLocalOf { DarkAthleticColors }

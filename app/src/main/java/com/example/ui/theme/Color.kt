package com.example.ui.theme

import androidx.compose.ui.graphics.Color

enum class AccentPreset(
    val id: String,
    val labelEn: String,
    val labelAr: String,
    val primary: Color,
    val primaryMuted: Color,
    val onPrimary: Color,
    val container: Color,
    val borderGlow: Color
) {
    CYAN(
        id = "cyan",
        labelEn = "Cyan",
        labelAr = "سماوي",
        primary = Color(0xFF38BDF8),
        primaryMuted = Color(0xFF0EA5E9),
        onPrimary = Color(0xFF061621),
        container = Color(0xFF0D283A),
        borderGlow = Color(0x5538BDF8)
    ),
    EMERALD(
        id = "emerald",
        labelEn = "Emerald",
        labelAr = "زمردي",
        primary = Color(0xFF10B981),
        primaryMuted = Color(0xFF059669),
        onPrimary = Color(0xFF042217),
        container = Color(0xFF0B2920),
        borderGlow = Color(0x5510B981)
    ),
    GOLD(
        id = "gold",
        labelEn = "Gold",
        labelAr = "ذهبي",
        primary = Color(0xFFF59E0B),
        primaryMuted = Color(0xFFD97706),
        onPrimary = Color(0xFF211402),
        container = Color(0xFF2E2108),
        borderGlow = Color(0x55F59E0B)
    ),
    PURPLE(
        id = "purple",
        labelEn = "Purple",
        labelAr = "بنفسجي",
        primary = Color(0xFFA855F7),
        primaryMuted = Color(0xFF9333EA),
        onPrimary = Color(0xFF1C0533),
        container = Color(0xFF27113D),
        borderGlow = Color(0x55A855F7)
    );

    companion object {
        fun fromId(id: String?): AccentPreset = entries.firstOrNull { it.id == id } ?: CYAN
    }
}

enum class BackgroundPreset(
    val id: String,
    val labelEn: String,
    val labelAr: String,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val keyCap: Color,
    val keyCapSpecial: Color,
    val borderSubtle: Color
) {
    MIDNIGHT(
        id = "midnight",
        labelEn = "Midnight",
        labelAr = "منتصف الليل",
        background = Color(0xFF0D1117),
        surface = Color(0xFF161B22),
        surfaceElevated = Color(0xFF1C222B),
        keyCap = Color(0xFF21262D),
        keyCapSpecial = Color(0xFF191E26),
        borderSubtle = Color(0xFF30363D)
    ),
    OBSIDIAN(
        id = "obsidian",
        labelEn = "Obsidian",
        labelAr = "أوبسيديان",
        background = Color(0xFF05070A),
        surface = Color(0xFF0D1016),
        surfaceElevated = Color(0xFF141821),
        keyCap = Color(0xFF1A1F29),
        keyCapSpecial = Color(0xFF11151C),
        borderSubtle = Color(0xFF252B36)
    ),
    CARBON(
        id = "carbon",
        labelEn = "Carbon",
        labelAr = "كاربون",
        background = Color(0xFF14181F),
        surface = Color(0xFF1D232C),
        surfaceElevated = Color(0xFF252C38),
        keyCap = Color(0xFF2D3542),
        keyCapSpecial = Color(0xFF212833),
        borderSubtle = Color(0xFF3B4556)
    ),
    DEEP_NAVY(
        id = "deep_navy",
        labelEn = "Deep Navy",
        labelAr = "كحلي داكن",
        background = Color(0xFF091124),
        surface = Color(0xFF101B36),
        surfaceElevated = Color(0xFF172546),
        keyCap = Color(0xFF1D2E54),
        keyCapSpecial = Color(0xFF14213F),
        borderSubtle = Color(0xFF293E6E)
    );

    companion object {
        fun fromId(id: String?): BackgroundPreset = entries.firstOrNull { it.id == id } ?: MIDNIGHT
    }
}

val TextPrimary = Color(0xFFF0F6FC)
val TextSecondary = Color(0xFF9AA5B4)
val TextTertiary = Color(0xFF6E7785)
val DecorationGold = Color(0xFFF59E0B)
val DecorationEmerald = Color(0xFF10B981)
val ErrorCoral = Color(0xFFF87171)
val ErrorContainerDark = Color(0xFF3A1518)

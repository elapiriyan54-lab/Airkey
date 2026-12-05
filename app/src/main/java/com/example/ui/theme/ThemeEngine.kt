package com.example.ui.theme

import androidx.compose.ui.graphics.Color

enum class BackdropPattern {
    LIQUID_GOLD,
    OCEAN_WATER,
    PASTEL_ORBS,
    MATTE_CARBON,
    FOREST_LEAVES,
    NEON_PLASMA,
    AURORA_RIBBONS,
    EMERALD_JEWEL,
    HONEY_AMBER,
    BERRY_BUBBLES,
    LAVA_EMBERS
}

data class AirKeyThemeStyle(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val isLight: Boolean,
    val backgroundColors: List<Color>,
    val glassSurface: Color,
    val glassSecondarySurface: Color,
    val glassSpecularTop: Color,
    val borderColors: List<Color>,
    val accentPrimary: Color,
    val accentSecondary: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val gridLineColor: Color,
    val keycapGradient: List<Color>,
    val keycapPressed: Color,
    val keycapText: Color,
    val pillColors: List<Color>,
    val glowColor: Color,
    val pattern: BackdropPattern
)

/**
 * Authentic Skeuomorphic Hardware Material Palettes across all 11 visual themes
 * (preserving 0.20f–0.45f translucent panel & keycap base alphas so physical textures shine through).
 */
object AirKeyThemes {

    val allThemes: List<AirKeyThemeStyle> = listOf(
        // 1. Default: Brushed Graphite & Gold (Anodized Obsidian • Brass Trim)
        AirKeyThemeStyle(
            id = "midnight_gold",
            displayName = "Brushed Graphite & Gold",
            subtitle = "Anodized Obsidian • Brass Trim",
            isLight = false,
            backgroundColors = listOf(Color(0xFF0A0B0E), Color(0xFF1E1910), Color(0xFF07080B)),
            glassSurface = Color(0x52151411),          // 32% brushed graphite
            glassSecondarySurface = Color(0x5C191610), // 36% graphite console
            glassSpecularTop = Color(0xB8FFE8AA),
            borderColors = listOf(Color(0xFFF6D27A), Color(0xFF9C7228), Color(0xFFFFECBA)),
            accentPrimary = Color(0xFFF5CA6B),
            accentSecondary = Color(0xFFFFE9AD),
            textPrimary = Color(0xFFFFFAF0),
            textSecondary = Color(0xFFE0CAA0),
            gridLineColor = Color(0x40F5CA6B),
            keycapGradient = listOf(Color(0x66272116), Color(0x4D110E09)), // 30%-40%
            keycapPressed = Color(0x995C4317),
            keycapText = Color(0xFFFFF7E3),
            pillColors = listOf(Color(0x521C1710)),
            glowColor = Color(0xFFF5CA6B),
            pattern = BackdropPattern.LIQUID_GOLD
        ),
        // 2. Cobalt Anodized Aluminum (Machined Sapphire • Chrome)
        AirKeyThemeStyle(
            id = "ocean_blue",
            displayName = "Cobalt Anodized Aluminum",
            subtitle = "Brushed Sapphire • Chrome",
            isLight = false,
            backgroundColors = listOf(Color(0xFF061629), Color(0xFF0F3E68), Color(0xFF05182E)),
            glassSurface = Color(0x5209233D),          // 32% anodized cobalt
            glassSecondarySurface = Color(0x5C071B30), // 36%
            glassSpecularTop = Color(0xBFD9F8FF),
            borderColors = listOf(Color(0xFF9EEFFF), Color(0xFF289FD9), Color(0xFFD6F9FF)),
            accentPrimary = Color(0xFF5EE3FF),
            accentSecondary = Color(0xFFBDF5FF),
            textPrimary = Color(0xFFF4FDFF),
            textSecondary = Color(0xFFBBE7F7),
            gridLineColor = Color(0x3D8AE8FF),
            keycapGradient = listOf(Color(0x610F3E66), Color(0x4A061C33)), // 29%-38%
            keycapPressed = Color(0x941677AD),
            keycapText = Color(0xFFFFFFFF),
            pillColors = listOf(Color(0x52092D4D)),
            glowColor = Color(0xFF3CD6FF),
            pattern = BackdropPattern.OCEAN_WATER
        ),
        // 3. Warm Ceramic & Pearl (Tactile Porcelain • Brushed Silver)
        AirKeyThemeStyle(
            id = "soft_pastel",
            displayName = "Warm Ceramic & Pearl",
            subtitle = "Satin Porcelain • Silver Trim",
            isLight = true,
            backgroundColors = listOf(Color(0xFFF6ECE8), Color(0xFFE5EEF4), Color(0xFFEDE8F5)),
            glassSurface = Color(0x5EFFFFFF),          // 37% satin ceramic surface
            glassSecondarySurface = Color(0x6BFFFFFF), // 42%
            glassSpecularTop = Color(0xF5FFFFFF),
            borderColors = listOf(Color(0xFFFFFFFF), Color(0xFFC5BDD6), Color(0xFFFFFFFF)),
            accentPrimary = Color(0xFF6342C7),
            accentSecondary = Color(0xFFC9467A),
            textPrimary = Color(0xFF1D1829),
            textSecondary = Color(0xFF4B435E),
            gridLineColor = Color(0x3D8A78B8),
            keycapGradient = listOf(Color(0x70FFFFFF), Color(0x54F2ECFC)), // 33%-44%
            keycapPressed = Color(0xA8DDD0F7),
            keycapText = Color(0xFF1E1730),
            pillColors = listOf(
                Color(0x5EE8F4F2),
                Color(0x5EF9EAF0),
                Color(0x5EFAEDE2),
                Color(0x5EEDE8F7)
            ),
            glowColor = Color(0xFFC3AEF7),
            pattern = BackdropPattern.PASTEL_ORBS
        ),
        // 4. Tactile Slate & Steel (Bead-Blasted Slate • Gunmetal)
        AirKeyThemeStyle(
            id = "minimal_dark",
            displayName = "Tactile Slate & Steel",
            subtitle = "Bead-Blasted Slate • Gunmetal",
            isLight = false,
            backgroundColors = listOf(Color(0xFF101319), Color(0xFF202631), Color(0xFF0C0F14)),
            glassSurface = Color(0x571E222B),          // 34% milled slate metal
            glassSecondarySurface = Color(0x63181C24), // 39%
            glassSpecularTop = Color(0x8CE6EEFF),
            borderColors = listOf(Color(0xFF8492AD), Color(0xFF3E4554), Color(0xFF98A6C2)),
            accentPrimary = Color(0xFF8AA8FF),
            accentSecondary = Color(0xFFC4D4FF),
            textPrimary = Color(0xFFF7F9FC),
            textSecondary = Color(0xFFB8C2D6),
            gridLineColor = Color(0x33FFFFFF),
            keycapGradient = listOf(Color(0x692D3340), Color(0x4F171B22)), // 31%-41%
            keycapPressed = Color(0x94414C69),
            keycapText = Color(0xFFF7F9FC),
            pillColors = listOf(Color(0x54232833)),
            glowColor = Color(0xFF7E9FFF),
            pattern = BackdropPattern.MATTE_CARBON
        ),
        // 5. Forest Teak & Moss (Oiled Timber • Botanical Slate)
        AirKeyThemeStyle(
            id = "forest_nature",
            displayName = "Forest Teak & Moss",
            subtitle = "Oiled Timber • Brass Inlay",
            isLight = false,
            backgroundColors = listOf(Color(0xFF08170D), Color(0xFF183F22), Color(0xFF0A2110)),
            glassSurface = Color(0x4F0C2414),          // 31% deep oiled timber-slate
            glassSecondarySurface = Color(0x59081B0F), // 35%
            glassSpecularTop = Color(0xB3DBFFCA),
            borderColors = listOf(Color(0xFFB7F59C), Color(0xFF428A4E), Color(0xFFD8FFC4)),
            accentPrimary = Color(0xFF8EEB6E),
            accentSecondary = Color(0xFFD4FFBA),
            textPrimary = Color(0xFFF5FFF2),
            textSecondary = Color(0xFFC2E8BA),
            gridLineColor = Color(0x3DA2EB8A),
            keycapGradient = listOf(Color(0x61173E21), Color(0x470B2111)), // 28%-38%
            keycapPressed = Color(0x942A733B),
            keycapText = Color(0xFFF5FFF2),
            pillColors = listOf(Color(0x4F113019)),
            glowColor = Color(0xFF7BE35D),
            pattern = BackdropPattern.FOREST_LEAVES
        ),
        // 6. Carbon Kevlar & Neon (Woven Kevlar • Lit Neon Tube)
        AirKeyThemeStyle(
            id = "neon_cyber",
            displayName = "Carbon Kevlar & Neon",
            subtitle = "Woven Kevlar • Neon Channel",
            isLight = false,
            backgroundColors = listOf(Color(0xFF080512), Color(0xFF1A0B2E), Color(0xFF050F1E)),
            glassSurface = Color(0x4F100C24),          // 31% woven kevlar deck
            glassSecondarySurface = Color(0x590B081B), // 35%
            glassSpecularTop = Color(0xB3B5F7FF),
            borderColors = listOf(Color(0xFFFF3DA0), Color(0xFF8C5EFF), Color(0xFF00ECFF)),
            accentPrimary = Color(0xFF00E5FF),
            accentSecondary = Color(0xFFFF4DA6),
            textPrimary = Color(0xFFFFFFFF),
            textSecondary = Color(0xFFD2D6FF),
            gridLineColor = Color(0x3D00E5FF),
            keycapGradient = listOf(Color(0x611D133B), Color(0x470B091A)), // 28%-38%
            keycapPressed = Color(0x94521875),
            keycapText = Color(0xFFFFFFFF),
            pillColors = listOf(Color(0x4F160F30)),
            glowColor = Color(0xFFFF369B),
            pattern = BackdropPattern.NEON_PLASMA
        ),
        // 7. Amethyst Titanium (Brushed Plum Alloy • Teal)
        AirKeyThemeStyle(
            id = "aurora_violet",
            displayName = "Amethyst Titanium",
            subtitle = "Brushed Violet Alloy • Teal",
            isLight = false,
            backgroundColors = listOf(Color(0xFF0B0621), Color(0xFF251554), Color(0xFF101F52)),
            glassSurface = Color(0x4F19103D),          // 31% anodized titanium
            glassSecondarySurface = Color(0x59130C30), // 35%
            glassSpecularTop = Color(0xB3DED0FF),
            borderColors = listOf(Color(0xFFCBB0FF), Color(0xFF6376FF), Color(0xFF72F5EB)),
            accentPrimary = Color(0xFFBD96FF),
            accentSecondary = Color(0xFF6FF5E4),
            textPrimary = Color(0xFFF8F5FF),
            textSecondary = Color(0xFFD0C5F8),
            gridLineColor = Color(0x3DAE91FF),
            keycapGradient = listOf(Color(0x612E1D6E), Color(0x47140D38)), // 28%-38%
            keycapPressed = Color(0x945335B8),
            keycapText = Color(0xFFF8F5FF),
            pillColors = listOf(Color(0x4F20154D)),
            glowColor = Color(0xFF9C6EFF),
            pattern = BackdropPattern.AURORA_RIBBONS
        ),
        // 8. Emerald Baize & Brass (Textured Felt • Mitered Gold)
        AirKeyThemeStyle(
            id = "emerald_gold",
            displayName = "Emerald Baize & Brass",
            subtitle = "Textured Felt • Brass Hardware",
            isLight = false,
            backgroundColors = listOf(Color(0xFF041A12), Color(0xFF0C402E), Color(0xFF03140D)),
            glassSurface = Color(0x4F072419),          // 31% emerald baize
            glassSecondarySurface = Color(0x59051B13), // 35%
            glassSpecularTop = Color(0xA6FFE8AD),
            borderColors = listOf(Color(0xFFF5D482), Color(0xFF9C7628), Color(0xFFFFEEBD)),
            accentPrimary = Color(0xFFF3CF7A),
            accentSecondary = Color(0xFF57E8B3),
            textPrimary = Color(0xFFFFF8E6),
            textSecondary = Color(0xFFD1DEC9),
            gridLineColor = Color(0x3AF2CE79),
            keycapGradient = listOf(Color(0x610D402D), Color(0x47051F15)), // 28%-38%
            keycapPressed = Color(0x9414694B),
            keycapText = Color(0xFFFFF2CF),
            pillColors = listOf(Color(0x4F082B1E)),
            glowColor = Color(0xFFE8C468),
            pattern = BackdropPattern.EMERALD_JEWEL
        ),
        // 9. Warm Leather & Brass (Stitched Saddle Leather • Brass)
        AirKeyThemeStyle(
            id = "amber_honey",
            displayName = "Warm Leather & Brass",
            subtitle = "Stitched Saddle Leather • Amber",
            isLight = false,
            backgroundColors = listOf(Color(0xFF261105), Color(0xFF6B3210), Color(0xFF331707)),
            glassSurface = Color(0x52281508),          // 32% stitched saddle leather
            glassSecondarySurface = Color(0x5C1E0F06), // 36%
            glassSpecularTop = Color(0xB8FFEBBF),
            borderColors = listOf(Color(0xFFFFDF8E), Color(0xFFD98426), Color(0xFFFFF2C7)),
            accentPrimary = Color(0xFFFFCF61),
            accentSecondary = Color(0xFFFF9F2E),
            textPrimary = Color(0xFFFFF9F0),
            textSecondary = Color(0xFFF5D5A6),
            gridLineColor = Color(0x3DFFD166),
            keycapGradient = listOf(Color(0x614F270B), Color(0x47231004)), // 28%-38%
            keycapPressed = Color(0x949E4D0E),
            keycapText = Color(0xFFFFF8ED),
            pillColors = listOf(Color(0x4F331908)),
            glowColor = Color(0xFFFFB703),
            pattern = BackdropPattern.HONEY_AMBER
        ),
        // 10. Burgundy Velvet Leather (Tooled Plum Leather • Rose Gold)
        AirKeyThemeStyle(
            id = "berry_magenta",
            displayName = "Burgundy Velvet Leather",
            subtitle = "Tooled Plum • Rose Gold",
            isLight = false,
            backgroundColors = listOf(Color(0xFF21071B), Color(0xFF5E1445), Color(0xFF2E0829)),
            glassSurface = Color(0x52240A1E),          // 32% grained plum leather
            glassSecondarySurface = Color(0x5C1A0716), // 36%
            glassSpecularTop = Color(0xB8FFE0F5),
            borderColors = listOf(Color(0xFFFFB5E3), Color(0xFFD93B9C), Color(0xFFFFDCF3)),
            accentPrimary = Color(0xFFFF7FD8),
            accentSecondary = Color(0xFFDDA8FF),
            textPrimary = Color(0xFFFFF7FC),
            textSecondary = Color(0xFFF5C9E6),
            gridLineColor = Color(0x3DFF8CE0),
            keycapGradient = listOf(Color(0x614D123D), Color(0x4721071C)), // 28%-38%
            keycapPressed = Color(0x949C2273),
            keycapText = Color(0xFFFFF7FC),
            pillColors = listOf(Color(0x4F300B28)),
            glowColor = Color(0xFFFF52B8),
            pattern = BackdropPattern.BERRY_BUBBLES
        ),
        // 11. Deep Carbon & Copper (Forged Carbon • Hammered Copper)
        AirKeyThemeStyle(
            id = "fiery_lava",
            displayName = "Deep Carbon & Copper",
            subtitle = "Forged Basalt • Hammered Copper",
            isLight = false,
            backgroundColors = listOf(Color(0xFF0E0806), Color(0xFF33150B), Color(0xFF140805)),
            glassSurface = Color(0x521C0D09),          // 32% forged carbon-copper
            glassSecondarySurface = Color(0x5C140906), // 36%
            glassSpecularTop = Color(0xA6FFB885),
            borderColors = listOf(Color(0xFFFF8347), Color(0xFFCF7636), Color(0xFFFFBA6B)),
            accentPrimary = Color(0xFFFF864D),
            accentSecondary = Color(0xFFFFC773),
            textPrimary = Color(0xFFFFF6F0),
            textSecondary = Color(0xFFF5C5AD),
            gridLineColor = Color(0x3DFF7736),
            keycapGradient = listOf(Color(0x6133140A), Color(0x47140704)), // 28%-38%
            keycapPressed = Color(0x947D2E10),
            keycapText = Color(0xFFFFF5ED),
            pillColors = listOf(Color(0x4F240D07)),
            glowColor = Color(0xFFFF6D2B),
            pattern = BackdropPattern.LAVA_EMBERS
        )
    )

    fun byId(id: String): AirKeyThemeStyle {
        return allThemes.firstOrNull { it.id == id } ?: allThemes.first()
    }
}

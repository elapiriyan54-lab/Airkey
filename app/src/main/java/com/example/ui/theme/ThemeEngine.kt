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
 * True translucent Liquid Glass palette across all 11 visual themes (0.22f–0.42f glass fill)
 * so rich full-screen Background Images shine clearly through the Touchpad, Shortcuts, and Keycaps.
 */
object AirKeyThemes {

    val allThemes: List<AirKeyThemeStyle> = listOf(
        // 1. Default: Midnight Black & Gold (Obsidian Liquid Glass)
        AirKeyThemeStyle(
            id = "midnight_gold",
            displayName = "Midnight Black Gold",
            subtitle = "Obsidian Liquid Glass",
            isLight = false,
            backgroundColors = listOf(Color(0xFF040406), Color(0xFF171107), Color(0xFF060608)),
            glassSurface = Color(0x4D141008),          // ~30% translucent obsidian glass
            glassSecondarySurface = Color(0x591B140A), // ~35% translucent obsidian deck
            glassSpecularTop = Color(0xA6FFE8AA),
            borderColors = listOf(Color(0xFFF6D27A), Color(0xFF9C7228), Color(0xFFFFEAB0)),
            accentPrimary = Color(0xFFF3C86B),
            accentSecondary = Color(0xFFFFE6A3),
            textPrimary = Color(0xFFFFF8E8),
            textSecondary = Color(0xFFDDC797),
            gridLineColor = Color(0x45F3C86B),
            keycapGradient = listOf(Color(0x5E281E0E), Color(0x470B0906)), // ~28%-37%
            keycapPressed = Color(0x8A594116),
            keycapText = Color(0xFFFFF5DB),
            pillColors = listOf(Color(0x471B150A)),
            glowColor = Color(0xFFF3C86B),
            pattern = BackdropPattern.LIQUID_GOLD
        ),
        // 2. Ocean Blue Water (Liquid Water Glass)
        AirKeyThemeStyle(
            id = "ocean_blue",
            displayName = "Ocean Blue",
            subtitle = "Liquid Water Glass",
            isLight = false,
            backgroundColors = listOf(Color(0xFF021A33), Color(0xFF0B5282), Color(0xFF042847)),
            glassSurface = Color(0x420C5B8F),          // ~26% crystal water glass
            glassSecondarySurface = Color(0x4F073F66), // ~31%
            glassSpecularTop = Color(0xB3D4F6FF),
            borderColors = listOf(Color(0xFFB3F1FF), Color(0xFF35B2E6), Color(0xFFE0FAFF)),
            accentPrimary = Color(0xFF63E4FF),
            accentSecondary = Color(0xFFC2F6FF),
            textPrimary = Color(0xFFF4FDFF),
            textSecondary = Color(0xFFC2EEFA),
            gridLineColor = Color(0x44A8EEFF),
            keycapGradient = listOf(Color(0x5C1272AD), Color(0x4006385C)), // ~25%-36%
            keycapPressed = Color(0x8C1E9BD6),
            keycapText = Color(0xFFFFFFFF),
            pillColors = listOf(Color(0x450E5C8F)),
            glowColor = Color(0xFF45D8FF),
            pattern = BackdropPattern.OCEAN_WATER
        ),
        // 3. Soft Pastel Frosted Glass
        AirKeyThemeStyle(
            id = "soft_pastel",
            displayName = "Soft Pastel",
            subtitle = "Iridescent Frosted Glass",
            isLight = true,
            backgroundColors = listOf(Color(0xFFFADAE9), Color(0xFFD5F3FA), Color(0xFFE6DCF7)),
            glassSurface = Color(0x59FFFFFF),          // ~35% frosted pearl glass
            glassSecondarySurface = Color(0x66FFFFFF), // ~40%
            glassSpecularTop = Color(0xEBFFFFFF),
            borderColors = listOf(Color(0xFFFFFFFF), Color(0xFFD8D0EC), Color(0xFFFFFFFF)),
            accentPrimary = Color(0xFF835CE0),
            accentSecondary = Color(0xFFEA6E9C),
            textPrimary = Color(0xFF231D33),
            textSecondary = Color(0xFF53496B),
            gridLineColor = Color(0x409887C2),
            keycapGradient = listOf(Color(0x6BFFFFFF), Color(0x52EFE9FA)), // ~32%-42%
            keycapPressed = Color(0x9CE0CEF9),
            keycapText = Color(0xFF261E38),
            pillColors = listOf(
                Color(0x5CE0F5F2),
                Color(0x5CFCE2EE),
                Color(0x5CFCE7D6),
                Color(0x5CE9E0FA)
            ),
            glowColor = Color(0xFFCBB6F8),
            pattern = BackdropPattern.PASTEL_ORBS
        ),
        // 4. Minimal Matte Dark (Smoked Carbon Glass)
        AirKeyThemeStyle(
            id = "minimal_dark",
            displayName = "Minimal Dark",
            subtitle = "Smoked Carbon Glass",
            isLight = false,
            backgroundColors = listOf(Color(0xFF101216), Color(0xFF1E222A), Color(0xFF0D0F13)),
            glassSurface = Color(0x5422252C),          // ~33% smoked carbon glass
            glassSecondarySurface = Color(0x61191C22), // ~38%
            glassSpecularTop = Color(0x66E4ECFF),
            borderColors = listOf(Color(0xFF6B768F), Color(0xFF393E4A), Color(0xFF75829E)),
            accentPrimary = Color(0xFF84A4FF),
            accentSecondary = Color(0xFFB8CAFF),
            textPrimary = Color(0xFFF5F7FA),
            textSecondary = Color(0xFFB6C0D4),
            gridLineColor = Color(0x36FFFFFF),
            keycapGradient = listOf(Color(0x662F343F), Color(0x4D1A1D24)), // ~30%-40%
            keycapPressed = Color(0x94434E6B),
            keycapText = Color(0xFFF4F6FB),
            pillColors = listOf(Color(0x52262A34)),
            glowColor = Color(0xFF7B9CFF),
            pattern = BackdropPattern.MATTE_CARBON
        ),
        // 5. Forest Green Nature (Botanical Dew Glass)
        AirKeyThemeStyle(
            id = "forest_nature",
            displayName = "Forest Green Nature",
            subtitle = "Botanical Dew Glass",
            isLight = false,
            backgroundColors = listOf(Color(0xFF071C0E), Color(0xFF1A4B26), Color(0xFF0D2B15)),
            glassSurface = Color(0x42184722),          // ~26% dew leaf glass
            glassSecondarySurface = Color(0x4F113619), // ~31%
            glassSpecularTop = Color(0xA6DBFFCA),
            borderColors = listOf(Color(0xFFBEF7A3), Color(0xFF479453), Color(0xFFDCFFC7)),
            accentPrimary = Color(0xFF93ED72),
            accentSecondary = Color(0xFFD9FFC2),
            textPrimary = Color(0xFFF4FFF2),
            textSecondary = Color(0xFFC8EBC0),
            gridLineColor = Color(0x40A8F291),
            keycapGradient = listOf(Color(0x59226330), Color(0x400D3015)), // ~25%-35%
            keycapPressed = Color(0x8A328A45),
            keycapText = Color(0xFFF5FFF2),
            pillColors = listOf(Color(0x471E5229)),
            glowColor = Color(0xFF7CE85E),
            pattern = BackdropPattern.FOREST_LEAVES
        ),
        // 6. Neon Cyber Pink-Cyan (Plasma Glass)
        AirKeyThemeStyle(
            id = "neon_cyber",
            displayName = "Neon Cyber",
            subtitle = "Pink-Cyan Plasma Glass",
            isLight = false,
            backgroundColors = listOf(Color(0xFF06030E), Color(0xFF190930), Color(0xFF040D1A)),
            glassSurface = Color(0x45120D29),          // ~27% cyber glass
            glassSecondarySurface = Color(0x520C081F), // ~32%
            glassSpecularTop = Color(0xA6AEF7FF),
            borderColors = listOf(Color(0xFFFF389E), Color(0xFF8C5EFF), Color(0xFF00ECFF)),
            accentPrimary = Color(0xFF00E5FF),
            accentSecondary = Color(0xFFFF3D9F),
            textPrimary = Color(0xFFFFFFFF),
            textSecondary = Color(0xFFD0D4FF),
            gridLineColor = Color(0x4500E5FF),
            keycapGradient = listOf(Color(0x5C1D133B), Color(0x4209081A)), // ~26%-36%
            keycapPressed = Color(0x8A4E1670),
            keycapText = Color(0xFFFFFFFF),
            pillColors = listOf(Color(0x4A181133)),
            glowColor = Color(0xFFFF2E93),
            pattern = BackdropPattern.NEON_PLASMA
        ),
        // 7. Aurora Violet-Blue (Cosmic Borealis Glass)
        AirKeyThemeStyle(
            id = "aurora_violet",
            displayName = "Aurora Violet",
            subtitle = "Cosmic Borealis Glass",
            isLight = false,
            backgroundColors = listOf(Color(0xFF0C0526), Color(0xFF2B1669), Color(0xFF142466)),
            glassSurface = Color(0x47281861),          // ~28% aurora glass
            glassSecondarySurface = Color(0x541D114A), // ~33%
            glassSpecularTop = Color(0xA6DAC9FF),
            borderColors = listOf(Color(0xFFCBB0FF), Color(0xFF6376FF), Color(0xFF72F5EB)),
            accentPrimary = Color(0xFFB990FF),
            accentSecondary = Color(0xFF6FF5E4),
            textPrimary = Color(0xFFF7F4FF),
            textSecondary = Color(0xFFD2C7FA),
            gridLineColor = Color(0x42AE91FF),
            keycapGradient = listOf(Color(0x5C3D258F), Color(0x4219104A)), // ~26%-36%
            keycapPressed = Color(0x8C5D3CC9),
            keycapText = Color(0xFFF6F2FF),
            pillColors = listOf(Color(0x4A2E1D6E)),
            glowColor = Color(0xFF9C6EFF),
            pattern = BackdropPattern.AURORA_RIBBONS
        ),
        // 8. Emerald Green & Gold (Royal Jeweler Glass)
        AirKeyThemeStyle(
            id = "emerald_gold",
            displayName = "Emerald Gold",
            subtitle = "Royal Jeweler Glass",
            isLight = false,
            backgroundColors = listOf(Color(0xFF021A12), Color(0xFF094531), Color(0xFF02140D)),
            glassSurface = Color(0x47063625),          // ~28% emerald crystal glass
            glassSecondarySurface = Color(0x5404261A), // ~33%
            glassSpecularTop = Color(0x99FFE7A8),
            borderColors = listOf(Color(0xFFF5D482), Color(0xFFA88030), Color(0xFFFFEEBD)),
            accentPrimary = Color(0xFFF2CE79),
            accentSecondary = Color(0xFF52E8AF),
            textPrimary = Color(0xFFFFF4D1),
            textSecondary = Color(0xFFD4C99E),
            gridLineColor = Color(0x3DF2CE79),
            keycapGradient = listOf(Color(0x5E0E543B), Color(0x45042419)), // ~27%-37%
            keycapPressed = Color(0x8C167855),
            keycapText = Color(0xFFFDE5A2),
            pillColors = listOf(Color(0x4A083D2B)),
            glowColor = Color(0xFFE8C468),
            pattern = BackdropPattern.EMERALD_JEWEL
        ),
        // 9. Amber / Honey Gold (Sunlit Molten Glass)
        AirKeyThemeStyle(
            id = "amber_honey",
            displayName = "Amber Honey",
            subtitle = "Sunlit Molten Glass",
            isLight = false,
            backgroundColors = listOf(Color(0xFF4F1B00), Color(0xFFC25B06), Color(0xFF7D3300)),
            glassSurface = Color(0x42BA5808),          // ~26% sunlit amber glass
            glassSecondarySurface = Color(0x4F8F3E02), // ~31%
            glassSpecularTop = Color(0xB3FFEBBF),
            borderColors = listOf(Color(0xFFFFE8A8), Color(0xFFFAA332), Color(0xFFFFF4CF)),
            accentPrimary = Color(0xFFFFD470),
            accentSecondary = Color(0xFFFFA524),
            textPrimary = Color(0xFFFFFFFF),
            textSecondary = Color(0xFFFFE7BD),
            gridLineColor = Color(0x45FFD166),
            keycapGradient = listOf(Color(0x59E07614), Color(0x408C3B02)), // ~25%-35%
            keycapPressed = Color(0x8CF7A131),
            keycapText = Color(0xFFFFFFFF),
            pillColors = listOf(Color(0x45AD4E06)),
            glowColor = Color(0xFFFFB703),
            pattern = BackdropPattern.HONEY_AMBER
        ),
        // 10. Berry / Magenta (Crystal Bubble Glass)
        AirKeyThemeStyle(
            id = "berry_magenta",
            displayName = "Berry Magenta",
            subtitle = "Crystal Bubble Glass",
            isLight = false,
            backgroundColors = listOf(Color(0xFF38052B), Color(0xFFA61A72), Color(0xFF5C0C4F)),
            glassSurface = Color(0x42B81D7A),          // ~26% berry crystal glass
            glassSecondarySurface = Color(0x4F88125E), // ~31%
            glassSpecularTop = Color(0xB3FFE0F5),
            borderColors = listOf(Color(0xFFFFC4EA), Color(0xFFEB49AC), Color(0xFFFFE0F5)),
            accentPrimary = Color(0xFFFF82DC),
            accentSecondary = Color(0xFFDDA8FF),
            textPrimary = Color(0xFFFFFFFF),
            textSecondary = Color(0xFFFFD6ED),
            gridLineColor = Color(0x45FF99E2),
            keycapGradient = listOf(Color(0x59DB2790), Color(0x407D135C)), // ~25%-35%
            keycapPressed = Color(0x8CF252B3),
            keycapText = Color(0xFFFFFFFF),
            pillColors = listOf(Color(0x45A31A6D)),
            glowColor = Color(0xFFFF52B8),
            pattern = BackdropPattern.BERRY_BUBBLES
        ),
        // 11. Fiery Lava Red-Orange (Volcanic Ember Glass)
        AirKeyThemeStyle(
            id = "fiery_lava",
            displayName = "Fiery Lava",
            subtitle = "Volcanic Ember Glass",
            isLight = false,
            backgroundColors = listOf(Color(0xFF0A0201), Color(0xFF330A02), Color(0xFF120402)),
            glassSurface = Color(0x4A210904),          // ~29% volcanic obsidian glass
            glassSecondarySurface = Color(0x57170603), // ~34%
            glassSpecularTop = Color(0x9EFFA86B),
            borderColors = listOf(Color(0xFFFF5E00), Color(0xFFFFB438), Color(0xFFFF3800)),
            accentPrimary = Color(0xFFFF6624),
            accentSecondary = Color(0xFFFFBC3D),
            textPrimary = Color(0xFFFFF6F0),
            textSecondary = Color(0xFFFFC2A3),
            gridLineColor = Color(0x45FF5E1A),
            keycapGradient = listOf(Color(0x5E300D05), Color(0x45120502)), // ~27%-37%
            keycapPressed = Color(0x8C7D2007),
            keycapText = Color(0xFFFFF4EB),
            pillColors = listOf(Color(0x4A290B04)),
            glowColor = Color(0xFFFF4D00),
            pattern = BackdropPattern.LAVA_EMBERS
        )
    )

    fun byId(id: String): AirKeyThemeStyle {
        return allThemes.firstOrNull { it.id == id } ?: allThemes.first()
    }
}

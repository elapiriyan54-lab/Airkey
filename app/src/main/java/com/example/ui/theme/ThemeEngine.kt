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
            backgroundColors = listOf(Color(0xFF040406), Color(0xFF181106), Color(0xFF060609)),
            glassSurface = Color(0x4D120F09),          // 30% obsidian glass
            glassSecondarySurface = Color(0x5918130B), // 35% obsidian deck
            glassSpecularTop = Color(0xB3FFE8AA),
            borderColors = listOf(Color(0xFFF6D27A), Color(0xFF9C7228), Color(0xFFFFECBA)),
            accentPrimary = Color(0xFFF5CA6B),
            accentSecondary = Color(0xFFFFE9AD),
            textPrimary = Color(0xFFFFFAF0),
            textSecondary = Color(0xFFE0CAA0),
            gridLineColor = Color(0x40F5CA6B),
            keycapGradient = listOf(Color(0x61241B0D), Color(0x470B0906)), // 28%-38%
            keycapPressed = Color(0x945C4317),
            keycapText = Color(0xFFFFF7E3),
            pillColors = listOf(Color(0x4D1A140B)),
            glowColor = Color(0xFFF5CA6B),
            pattern = BackdropPattern.LIQUID_GOLD
        ),
        // 2. Ocean Blue Water (Deep Sapphire Crystal Glass)
        AirKeyThemeStyle(
            id = "ocean_blue",
            displayName = "Ocean Blue",
            subtitle = "Sapphire Water Glass",
            isLight = false,
            backgroundColors = listOf(Color(0xFF021429), Color(0xFF084B7A), Color(0xFF031F3B)),
            glassSurface = Color(0x4D051F36),          // 30% deep sapphire-obsidian glass
            glassSecondarySurface = Color(0x5904182B), // 35%
            glassSpecularTop = Color(0xBFD9F8FF),
            borderColors = listOf(Color(0xFF9EEFFF), Color(0xFF289FD9), Color(0xFFD6F9FF)),
            accentPrimary = Color(0xFF5EE3FF),
            accentSecondary = Color(0xFFBDF5FF),
            textPrimary = Color(0xFFF4FDFF),
            textSecondary = Color(0xFFBBE7F7),
            gridLineColor = Color(0x3D8AE8FF),
            keycapGradient = listOf(Color(0x5E0B3B61), Color(0x45041A2E)), // 27%-37%
            keycapPressed = Color(0x941677AD),
            keycapText = Color(0xFFFFFFFF),
            pillColors = listOf(Color(0x4D072A47)),
            glowColor = Color(0xFF3CD6FF),
            pattern = BackdropPattern.OCEAN_WATER
        ),
        // 3. Soft Pastel Frosted Glass (Luminous Pearl Frost)
        AirKeyThemeStyle(
            id = "soft_pastel",
            displayName = "Soft Pastel",
            subtitle = "Pearl Iridescent Glass",
            isLight = true,
            backgroundColors = listOf(Color(0xFFFCE2EE), Color(0xFFDDF5FA), Color(0xFFEBE2FA)),
            glassSurface = Color(0x5CFFFFFF),          // 36% crisp frosted pearl
            glassSecondarySurface = Color(0x6BFFFFFF), // 42%
            glassSpecularTop = Color(0xF5FFFFFF),
            borderColors = listOf(Color(0xFFFFFFFF), Color(0xFFCBBEE8), Color(0xFFFFFFFF)),
            accentPrimary = Color(0xFF6E44D4),
            accentSecondary = Color(0xFFD94A84),
            textPrimary = Color(0xFF1D162E),
            textSecondary = Color(0xFF493F63),
            gridLineColor = Color(0x3D8A78B8),
            keycapGradient = listOf(Color(0x70FFFFFF), Color(0x54F2ECFC)), // 33%-44%
            keycapPressed = Color(0xA8DDD0F7),
            keycapText = Color(0xFF1E1730),
            pillColors = listOf(
                Color(0x5EE6F7F4),
                Color(0x5EFCE6F0),
                Color(0x5EFCEBDA),
                Color(0x5EECE4FA)
            ),
            glowColor = Color(0xFFC3AEF7),
            pattern = BackdropPattern.PASTEL_ORBS
        ),
        // 4. Minimal Matte Dark (Smoked Titanium Carbon Glass)
        AirKeyThemeStyle(
            id = "minimal_dark",
            displayName = "Minimal Dark",
            subtitle = "Smoked Titanium Glass",
            isLight = false,
            backgroundColors = listOf(Color(0xFF0E1015), Color(0xFF1B1F28), Color(0xFF0A0C10)),
            glassSurface = Color(0x541B1E26),          // 33% smoked titanium glass
            glassSecondarySurface = Color(0x61151820), // 38%
            glassSpecularTop = Color(0x80E6EEFF),
            borderColors = listOf(Color(0xFF7B87A3), Color(0xFF3E4554), Color(0xFF8C9AB8)),
            accentPrimary = Color(0xFF8AA8FF),
            accentSecondary = Color(0xFFC4D4FF),
            textPrimary = Color(0xFFF7F9FC),
            textSecondary = Color(0xFFB8C2D6),
            gridLineColor = Color(0x33FFFFFF),
            keycapGradient = listOf(Color(0x662B303B), Color(0x4D161920)), // 30%-40%
            keycapPressed = Color(0x94414C69),
            keycapText = Color(0xFFF7F9FC),
            pillColors = listOf(Color(0x5221252F)),
            glowColor = Color(0xFF7E9FFF),
            pattern = BackdropPattern.MATTE_CARBON
        ),
        // 5. Forest Green Nature (Deep Moss Dew Glass)
        AirKeyThemeStyle(
            id = "forest_nature",
            displayName = "Forest Green Nature",
            subtitle = "Botanical Dew Glass",
            isLight = false,
            backgroundColors = listOf(Color(0xFF05140A), Color(0xFF143D1E), Color(0xFF08210F)),
            glassSurface = Color(0x4D092112),          // 30% deep botanical obsidian
            glassSecondarySurface = Color(0x59071A0E), // 35%
            glassSpecularTop = Color(0xB3DBFFCA),
            borderColors = listOf(Color(0xFFB7F59C), Color(0xFF428A4E), Color(0xFFD8FFC4)),
            accentPrimary = Color(0xFF8EEB6E),
            accentSecondary = Color(0xFFD4FFBA),
            textPrimary = Color(0xFFF5FFF2),
            textSecondary = Color(0xFFC2E8BA),
            gridLineColor = Color(0x3DA2EB8A),
            keycapGradient = listOf(Color(0x5E143B1F), Color(0x45091F0F)), // 27%-37%
            keycapPressed = Color(0x942A733B),
            keycapText = Color(0xFFF5FFF2),
            pillColors = listOf(Color(0x4D0F2E18)),
            glowColor = Color(0xFF7BE35D),
            pattern = BackdropPattern.FOREST_LEAVES
        ),
        // 6. Neon Cyber Pink-Cyan (Obsidian Plasma Glass)
        AirKeyThemeStyle(
            id = "neon_cyber",
            displayName = "Neon Cyber",
            subtitle = "Pink-Cyan Plasma Glass",
            isLight = false,
            backgroundColors = listOf(Color(0xFF06030E), Color(0xFF190830), Color(0xFF040D1C)),
            glassSurface = Color(0x4D0E0A21),          // 30% cyber obsidian glass
            glassSecondarySurface = Color(0x590A071A), // 35%
            glassSpecularTop = Color(0xB3B5F7FF),
            borderColors = listOf(Color(0xFFFF3DA0), Color(0xFF8C5EFF), Color(0xFF00ECFF)),
            accentPrimary = Color(0xFF00E5FF),
            accentSecondary = Color(0xFFFF4DA6),
            textPrimary = Color(0xFFFFFFFF),
            textSecondary = Color(0xFFD2D6FF),
            gridLineColor = Color(0x3D00E5FF),
            keycapGradient = listOf(Color(0x5E1B1138), Color(0x45090818)), // 27%-37%
            keycapPressed = Color(0x94521875),
            keycapText = Color(0xFFFFFFFF),
            pillColors = listOf(Color(0x4D150E2E)),
            glowColor = Color(0xFFFF369B),
            pattern = BackdropPattern.NEON_PLASMA
        ),
        // 7. Aurora Violet-Blue (Cosmic Borealis Glass)
        AirKeyThemeStyle(
            id = "aurora_violet",
            displayName = "Aurora Violet",
            subtitle = "Cosmic Borealis Glass",
            isLight = false,
            backgroundColors = listOf(Color(0xFF09041E), Color(0xFF231259), Color(0xFF0F1D57)),
            glassSurface = Color(0x4D170E3B),          // 30% cosmic obsidian glass
            glassSecondarySurface = Color(0x59120B2E), // 35%
            glassSpecularTop = Color(0xB3DED0FF),
            borderColors = listOf(Color(0xFFCBB0FF), Color(0xFF6376FF), Color(0xFF72F5EB)),
            accentPrimary = Color(0xFFBD96FF),
            accentSecondary = Color(0xFF6FF5E4),
            textPrimary = Color(0xFFF8F5FF),
            textSecondary = Color(0xFFD0C5F8),
            gridLineColor = Color(0x3DAE91FF),
            keycapGradient = listOf(Color(0x5E2C1B6B), Color(0x45120C36)), // 27%-37%
            keycapPressed = Color(0x945335B8),
            keycapText = Color(0xFFF8F5FF),
            pillColors = listOf(Color(0x4D1E134A)),
            glowColor = Color(0xFF9C6EFF),
            pattern = BackdropPattern.AURORA_RIBBONS
        ),
        // 8. Emerald Green & Gold (Royal Jeweler Glass)
        AirKeyThemeStyle(
            id = "emerald_gold",
            displayName = "Emerald Gold",
            subtitle = "Royal Jeweler Glass",
            isLight = false,
            backgroundColors = listOf(Color(0xFF02160F), Color(0xFF083D2B), Color(0xFF02110B)),
            glassSurface = Color(0x4D052117),          // 30% royal emerald-obsidian
            glassSecondarySurface = Color(0x59031912), // 35%
            glassSpecularTop = Color(0xA6FFE8AD),
            borderColors = listOf(Color(0xFFF5D482), Color(0xFF9C7628), Color(0xFFFFEEBD)),
            accentPrimary = Color(0xFFF3CF7A),
            accentSecondary = Color(0xFF57E8B3),
            textPrimary = Color(0xFFFFF8E6),
            textSecondary = Color(0xFFD1DEC9),
            gridLineColor = Color(0x3AF2CE79),
            keycapGradient = listOf(Color(0x5E0B3D2B), Color(0x45031C13)), // 27%-37%
            keycapPressed = Color(0x9414694B),
            keycapText = Color(0xFFFFF2CF),
            pillColors = listOf(Color(0x4D06291D)),
            glowColor = Color(0xFFE8C468),
            pattern = BackdropPattern.EMERALD_JEWEL
        ),
        // 9. Amber / Honey Gold (Espresso Amber Glass)
        AirKeyThemeStyle(
            id = "amber_honey",
            displayName = "Amber Honey",
            subtitle = "Espresso Amber Glass",
            isLight = false,
            backgroundColors = listOf(Color(0xFF210B00), Color(0xFF7A3103), Color(0xFF3B1500)),
            glassSurface = Color(0x4D241105),          // 30% rich espresso glass over molten gold
            glassSecondarySurface = Color(0x591B0C03), // 35%
            glassSpecularTop = Color(0xB8FFEBBF),
            borderColors = listOf(Color(0xFFFFDF8E), Color(0xFFE38A1E), Color(0xFFFFF2C7)),
            accentPrimary = Color(0xFFFFCF61),
            accentSecondary = Color(0xFFFF9F2E),
            textPrimary = Color(0xFFFFF9F0),
            textSecondary = Color(0xFFF5D5A6),
            gridLineColor = Color(0x3DFFD166),
            keycapGradient = listOf(Color(0x5E4A2207), Color(0x451F0D03)), // 27%-37%
            keycapPressed = Color(0x949E4D0E),
            keycapText = Color(0xFFFFF8ED),
            pillColors = listOf(Color(0x4D301606)),
            glowColor = Color(0xFFFFB703),
            pattern = BackdropPattern.HONEY_AMBER
        ),
        // 10. Berry / Magenta (Velvet Plum Crystal Glass)
        AirKeyThemeStyle(
            id = "berry_magenta",
            displayName = "Berry Magenta",
            subtitle = "Velvet Plum Glass",
            isLight = false,
            backgroundColors = listOf(Color(0xFF1F0319), Color(0xFF6E0E4F), Color(0xFF33062E)),
            glassSurface = Color(0x4D21071C),          // 30% velvet plum-obsidian glass
            glassSecondarySurface = Color(0x59180515), // 35%
            glassSpecularTop = Color(0xB8FFE0F5),
            borderColors = listOf(Color(0xFFFFB5E3), Color(0xFFD93B9C), Color(0xFFFFDCF3)),
            accentPrimary = Color(0xFFFF7FD8),
            accentSecondary = Color(0xFFDDA8FF),
            textPrimary = Color(0xFFFFF7FC),
            textSecondary = Color(0xFFF5C9E6),
            gridLineColor = Color(0x3DFF8CE0),
            keycapGradient = listOf(Color(0x5E4D0E3B), Color(0x451E0519)), // 27%-37%
            keycapPressed = Color(0x949C2273),
            keycapText = Color(0xFFFFF7FC),
            pillColors = listOf(Color(0x4D2E0926)),
            glowColor = Color(0xFFFF52B8),
            pattern = BackdropPattern.BERRY_BUBBLES
        ),
        // 11. Fiery Lava Red-Orange (Volcanic Basalt Glass)
        AirKeyThemeStyle(
            id = "fiery_lava",
            displayName = "Fiery Lava",
            subtitle = "Volcanic Basalt Glass",
            isLight = false,
            backgroundColors = listOf(Color(0xFF0A0201), Color(0xFF330902), Color(0xFF120302)),
            glassSurface = Color(0x4D1A0704),          // 30% volcanic basalt glass
            glassSecondarySurface = Color(0x59120503), // 35%
            glassSpecularTop = Color(0xA6FFB075),
            borderColors = listOf(Color(0xFFFF6D24), Color(0xFFFFBA42), Color(0xFFFF451A)),
            accentPrimary = Color(0xFFFF7236),
            accentSecondary = Color(0xFFFFC04D),
            textPrimary = Color(0xFFFFF6F0),
            textSecondary = Color(0xFFF7C2A8),
            gridLineColor = Color(0x3DFF6524),
            keycapGradient = listOf(Color(0x5E300E06), Color(0x45120502)), // 27%-37%
            keycapPressed = Color(0x947D2409),
            keycapText = Color(0xFFFFF5ED),
            pillColors = listOf(Color(0x4D240904)),
            glowColor = Color(0xFFFF5514),
            pattern = BackdropPattern.LAVA_EMBERS
        )
    )

    fun byId(id: String): AirKeyThemeStyle {
        return allThemes.firstOrNull { it.id == id } ?: allThemes.first()
    }
}

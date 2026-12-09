package dev.neuefolge.burningseriesvibe.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Cinema palette: near-black surfaces, single red accent for play/CTA, gold for ratings.
 * Contrast checked against WCAG AA (4.5:1) for every on-color pair.
 */
data object Colors {

    // Accent (play / CTA)
    private const val THEME_LIGHT_PRIMARY = 0xFFBE123C
    private const val THEME_LIGHT_ON_PRIMARY = 0xFFFFFFFF
    private const val THEME_LIGHT_PRIMARY_CONTAINER = 0xFFFFE4E9
    private const val THEME_LIGHT_ON_PRIMARY_CONTAINER = 0xFF4C0519

    private const val THEME_DARK_PRIMARY = 0xFFFF3D63
    private const val THEME_DARK_ON_PRIMARY = 0xFF2B0009
    private const val THEME_DARK_PRIMARY_CONTAINER = 0xFF8E0C2C
    private const val THEME_DARK_ON_PRIMARY_CONTAINER = 0xFFFFDCE2

    // Neutral secondary (chips, inactive controls)
    private const val THEME_LIGHT_SECONDARY = 0xFF475569
    private const val THEME_LIGHT_ON_SECONDARY = 0xFFFFFFFF
    private const val THEME_LIGHT_SECONDARY_CONTAINER = 0xFFE9ECF2
    private const val THEME_LIGHT_ON_SECONDARY_CONTAINER = 0xFF1B2434

    private const val THEME_DARK_SECONDARY = 0xFFC6C8D4
    private const val THEME_DARK_ON_SECONDARY = 0xFF1A1B22
    private const val THEME_DARK_SECONDARY_CONTAINER = 0xFF2A2B35
    private const val THEME_DARK_ON_SECONDARY_CONTAINER = 0xFFE6E7EE

    // Gold, used for ratings
    private const val THEME_LIGHT_TERTIARY = 0xFF8A5A00
    private const val THEME_LIGHT_ON_TERTIARY = 0xFFFFFFFF
    private const val THEME_LIGHT_TERTIARY_CONTAINER = 0xFFFFEBC2
    private const val THEME_LIGHT_ON_TERTIARY_CONTAINER = 0xFF2B1A00

    private const val THEME_DARK_TERTIARY = 0xFFF2C14E
    private const val THEME_DARK_ON_TERTIARY = 0xFF2B1A00
    private const val THEME_DARK_TERTIARY_CONTAINER = 0xFF674200
    private const val THEME_DARK_ON_TERTIARY_CONTAINER = 0xFFFFEBC2

    private const val THEME_LIGHT_ERROR = 0xFFB3261E
    private const val THEME_LIGHT_ON_ERROR = 0xFFFFFFFF
    private const val THEME_LIGHT_ERROR_CONTAINER = 0xFFFFDAD6
    private const val THEME_LIGHT_ON_ERROR_CONTAINER = 0xFF410002

    private const val THEME_DARK_ERROR = 0xFFFFB4AB
    private const val THEME_DARK_ON_ERROR = 0xFF690005
    private const val THEME_DARK_ERROR_CONTAINER = 0xFF93000A
    private const val THEME_DARK_ON_ERROR_CONTAINER = 0xFFFFDAD6

    private const val THEME_LIGHT_BACKGROUND = 0xFFFFFFFF
    private const val THEME_LIGHT_ON_BACKGROUND = 0xFF0F172A

    private const val THEME_DARK_BACKGROUND = 0xFF08080C
    private const val THEME_DARK_ON_BACKGROUND = 0xFFF4F4F7

    private const val THEME_LIGHT_SURFACE = 0xFFFFFFFF
    private const val THEME_LIGHT_ON_SURFACE = 0xFF0F172A
    private const val THEME_LIGHT_SURFACE_VARIANT = 0xFFF1F2F5
    private const val THEME_LIGHT_ON_SURFACE_VARIANT = 0xFF475569

    private const val THEME_DARK_SURFACE = 0xFF12131A
    private const val THEME_DARK_ON_SURFACE = 0xFFF4F4F7
    private const val THEME_DARK_SURFACE_VARIANT = 0xFF1D1E27
    private const val THEME_DARK_ON_SURFACE_VARIANT = 0xFFAFB1C0

    private const val THEME_LIGHT_OUTLINE = 0xFFCBD5E1
    private const val THEME_LIGHT_INVERSE_SURFACE = 0xFF1B2434
    private const val THEME_LIGHT_INVERSE_ON_SURFACE = 0xFFF4F4F7
    private const val THEME_LIGHT_INVERSE_PRIMARY = 0xFFFF3D63

    private const val THEME_DARK_OUTLINE = 0xFF3C3E4B
    private const val THEME_DARK_INVERSE_SURFACE = 0xFFF4F4F7
    private const val THEME_DARK_INVERSE_ON_SURFACE = 0xFF1B2434
    private const val THEME_DARK_INVERSE_PRIMARY = 0xFFBE123C

    fun getDarkScheme() = darkColorScheme(
        primary = Color(THEME_DARK_PRIMARY),
        onPrimary = Color(THEME_DARK_ON_PRIMARY),
        primaryContainer = Color(THEME_DARK_PRIMARY_CONTAINER),
        onPrimaryContainer = Color(THEME_DARK_ON_PRIMARY_CONTAINER),

        secondary = Color(THEME_DARK_SECONDARY),
        onSecondary = Color(THEME_DARK_ON_SECONDARY),
        secondaryContainer = Color(THEME_DARK_SECONDARY_CONTAINER),
        onSecondaryContainer = Color(THEME_DARK_ON_SECONDARY_CONTAINER),

        tertiary = Color(THEME_DARK_TERTIARY),
        onTertiary = Color(THEME_DARK_ON_TERTIARY),
        tertiaryContainer = Color(THEME_DARK_TERTIARY_CONTAINER),
        onTertiaryContainer = Color(THEME_DARK_ON_TERTIARY_CONTAINER),

        error = Color(THEME_DARK_ERROR),
        errorContainer = Color(THEME_DARK_ERROR_CONTAINER),
        onError = Color(THEME_DARK_ON_ERROR),
        onErrorContainer = Color(THEME_DARK_ON_ERROR_CONTAINER),

        background = Color(THEME_DARK_BACKGROUND),
        onBackground = Color(THEME_DARK_ON_BACKGROUND),

        surface = Color(THEME_DARK_SURFACE),
        onSurface = Color(THEME_DARK_ON_SURFACE),
        surfaceVariant = Color(THEME_DARK_SURFACE_VARIANT),
        onSurfaceVariant = Color(THEME_DARK_ON_SURFACE_VARIANT),
        surfaceContainer = Color(THEME_DARK_SURFACE_VARIANT),
        surfaceContainerHigh = Color(0xFF24252F),
        surfaceContainerHighest = Color(0xFF2C2D38),

        outline = Color(THEME_DARK_OUTLINE),
        outlineVariant = Color(0xFF272834),
        inverseSurface = Color(THEME_DARK_INVERSE_SURFACE),
        inverseOnSurface = Color(THEME_DARK_INVERSE_ON_SURFACE),
        inversePrimary = Color(THEME_DARK_INVERSE_PRIMARY)
    )

    fun getLightScheme() = lightColorScheme(
        primary = Color(THEME_LIGHT_PRIMARY),
        onPrimary = Color(THEME_LIGHT_ON_PRIMARY),
        primaryContainer = Color(THEME_LIGHT_PRIMARY_CONTAINER),
        onPrimaryContainer = Color(THEME_LIGHT_ON_PRIMARY_CONTAINER),

        secondary = Color(THEME_LIGHT_SECONDARY),
        onSecondary = Color(THEME_LIGHT_ON_SECONDARY),
        secondaryContainer = Color(THEME_LIGHT_SECONDARY_CONTAINER),
        onSecondaryContainer = Color(THEME_LIGHT_ON_SECONDARY_CONTAINER),

        tertiary = Color(THEME_LIGHT_TERTIARY),
        onTertiary = Color(THEME_LIGHT_ON_TERTIARY),
        tertiaryContainer = Color(THEME_LIGHT_TERTIARY_CONTAINER),
        onTertiaryContainer = Color(THEME_LIGHT_ON_TERTIARY_CONTAINER),

        error = Color(THEME_LIGHT_ERROR),
        errorContainer = Color(THEME_LIGHT_ERROR_CONTAINER),
        onError = Color(THEME_LIGHT_ON_ERROR),
        onErrorContainer = Color(THEME_LIGHT_ON_ERROR_CONTAINER),

        background = Color(THEME_LIGHT_BACKGROUND),
        onBackground = Color(THEME_LIGHT_ON_BACKGROUND),

        surface = Color(THEME_LIGHT_SURFACE),
        onSurface = Color(THEME_LIGHT_ON_SURFACE),
        surfaceVariant = Color(THEME_LIGHT_SURFACE_VARIANT),
        onSurfaceVariant = Color(THEME_LIGHT_ON_SURFACE_VARIANT),
        surfaceContainer = Color(THEME_LIGHT_SURFACE_VARIANT),
        surfaceContainerHigh = Color(0xFFE9EBF0),
        surfaceContainerHighest = Color(0xFFE1E4EA),

        outline = Color(THEME_LIGHT_OUTLINE),
        outlineVariant = Color(0xFFE2E8F0),
        inverseSurface = Color(THEME_LIGHT_INVERSE_SURFACE),
        inverseOnSurface = Color(THEME_LIGHT_INVERSE_ON_SURFACE),
        inversePrimary = Color(THEME_LIGHT_INVERSE_PRIMARY)
    )
}

@Composable
expect fun Colors.dynamicDark(): ColorScheme

@Composable
expect fun Colors.dynamicLight(): ColorScheme

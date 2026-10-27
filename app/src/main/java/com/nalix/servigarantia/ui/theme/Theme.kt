package com.nalix.servigarantia.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val EsquemaClaro = lightColorScheme(
    primary = TealPrimario,
    onPrimary = Color.White,
    primaryContainer = MentaClara,
    onPrimaryContainer = TealPrimarioOscuro,
    inversePrimary = TealPrimarioNoche,

    secondary = TealPrimarioOscuro,
    onSecondary = Color.White,
    secondaryContainer = SuperficieAlternativa,
    onSecondaryContainer = TextoPrincipal,

    tertiary = VerdeAcento,
    onTertiary = VerdeSobreAcento,
    tertiaryContainer = VerdeContenedor,
    onTertiaryContainer = VerdeSobreContenedor,

    background = FondoAplicacion,
    onBackground = TextoPrincipal,
    surface = Superficie,
    onSurface = TextoPrincipal,
    surfaceVariant = SuperficieAlternativa,
    onSurfaceVariant = TextoSecundario,

    inverseSurface = TextoPrincipal,
    inverseOnSurface = Superficie,

    error = RojoError,
    onError = RojoSobreError,
    errorContainer = RojoContenedor,
    onErrorContainer = RojoSobreContenedor,

    outline = Borde,
    outlineVariant = BordeSutil,
    scrim = Color(0x99000000)
)

private val EsquemaOscuro = darkColorScheme(
    primary = TealPrimarioNoche,
    onPrimary = TealSobrePrimarioNoche,
    primaryContainer = TealContenedorNoche,
    onPrimaryContainer = TealSobreContenedorNoche,
    inversePrimary = TealPrimario,

    secondary = TurquesaNoche,
    onSecondary = TurquesaSobreNoche,
    secondaryContainer = TurquesaContenedorNoche,
    onSecondaryContainer = TurquesaSobreContenedorNoche,

    tertiary = VerdeAcentoOscuro,
    onTertiary = VerdeSobreAcentoOscuro,
    tertiaryContainer = VerdeContenedorOscuro,
    onTertiaryContainer = VerdeSobreContenedorOscuro,

    background = FondoAplicacionOscuro,
    onBackground = TextoPrincipalOscuro,
    surface = SuperficieOscura,
    onSurface = TextoPrincipalOscuro,
    surfaceVariant = SuperficieAlternativaOscura,
    onSurfaceVariant = TextoSecundarioOscuro,

    inverseSurface = TextoPrincipalOscuro,
    inverseOnSurface = FondoAplicacionOscuro,

    error = RojoErrorOscuro,
    onError = RojoSobreErrorOscuro,
    errorContainer = RojoContenedorOscuro,
    onErrorContainer = RojoSobreContenedorOscuro,

    outline = BordeOscuro,
    outlineVariant = BordeSutilOscuro,
    scrim = Color(0x99000000)
)

@Composable
fun ServiGarantiaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context)
            else dynamicLightColorScheme(context)
        }

        darkTheme -> EsquemaOscuro
        else -> EsquemaClaro
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = FormasAplicacion,
        content = content
    )
}
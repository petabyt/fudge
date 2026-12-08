package dev.danielc.fudge.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.ripple.RippleAlpha
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RippleConfiguration
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

fun FudgeRippleConfig(fg: Color = Color.White): RippleConfiguration {
    return RippleConfiguration(color = fg, rippleAlpha = RippleAlpha(
        0.16f,
        0.1f,
        0.08f,
        0.4f
    ))
}

@Composable
fun errorButtonColors(): ButtonColors {
    return ButtonColors(
        containerColor = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        disabledContainerColor = MaterialTheme.colorScheme.errorContainer.copy(0.5f),
        disabledContentColor = MaterialTheme.colorScheme.onErrorContainer.copy(0.5f)
    )
}
@Composable
fun errorIconButtonColors(): IconButtonColors {
    return IconButtonColors(
        containerColor = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        disabledContainerColor = MaterialTheme.colorScheme.errorContainer.copy(0.5f),
        disabledContentColor = MaterialTheme.colorScheme.onErrorContainer.copy(0.5f),
    )
}
@Composable
fun primaryIconButtonColors(opacity: Float = 1f, opacityDisabled: Float = 0.8f): IconButtonColors {
    return IconButtonColors(
        containerColor = MaterialTheme.colorScheme.primary.copy(opacity),
        contentColor = MaterialTheme.colorScheme.onPrimary.copy(opacity),
        disabledContainerColor = MaterialTheme.colorScheme.primary.copy(opacityDisabled),
        disabledContentColor = MaterialTheme.colorScheme.onPrimary.copy(opacityDisabled),
    )
}
@Composable
fun secondaryIconButtonColors(opacity: Float = 1f, opacityDisabled: Float = 0.8f): IconButtonColors {
    return IconButtonColors(
        containerColor = MaterialTheme.colorScheme.secondary.copy(opacity),
        contentColor = MaterialTheme.colorScheme.onSecondary.copy(opacity),
        disabledContainerColor = MaterialTheme.colorScheme.secondary.copy(opacityDisabled),
        disabledContentColor = MaterialTheme.colorScheme.onSecondary.copy(opacityDisabled),
    )
}

@Composable
expect fun FudgeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
)
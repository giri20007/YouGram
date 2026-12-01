package io.github.aedev.flow.ui.components.videoplayer.controls

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.aedev.flow.ui.theme.LocalFrostGlassEnabled
import io.github.aedev.flow.ui.theme.PlayerScrimAffordance
import io.github.aedev.flow.ui.theme.PlayerScrimContent

/**
 * A round icon button resting on video.
 *
 * [FilledIconButton] rather than [androidx.compose.material3.IconButton] because the player's
 * buttons are laid out against fixed pill and row heights: `IconButton` reserves a 48dp minimum
 * interactive size, which would grow a 28dp pill's slot and move everything beside it.
 */
@Composable
internal fun PlayerPillIconButton(
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String?,
    buttonSize: Dp,
    iconSize: Dp,
    modifier: Modifier = Modifier,
    containerColor: Color = PlayerScrimAffordance,
    contentColor: Color = PlayerScrimContent,
    haptic: HapticFeedbackType? = HapticFeedbackType.ContextClick,
    interactionSource: MutableInteractionSource? = null,
) {
    val haptics = LocalHapticFeedback.current
    val frostGlass = LocalFrostGlassEnabled.current
    val resolvedContainer =
        if (frostGlass && containerColor == PlayerScrimAffordance) {
            Color.Black.copy(alpha = 0.36f)
        } else {
            containerColor
        }
    val glassRimModifier =
        if (frostGlass) {
            Modifier.border(
                BorderStroke(
                    1.dp,
                    Brush.linearGradient(
                        colors = listOf(Color.White.copy(alpha = 0.36f), Color.White.copy(alpha = 0.08f)),
                    ),
                ),
                CircleShape,
            )
        } else {
            Modifier
        }
    FilledIconButton(
        onClick = {
            haptic?.let(haptics::performHapticFeedback)
            onClick()
        },
        shapes = IconButtonDefaults.shapes(),
        colors =
            IconButtonDefaults.filledIconButtonColors(
                containerColor = resolvedContainer,
                contentColor = contentColor,
            ),
        modifier = modifier.size(buttonSize).then(glassRimModifier),
        interactionSource = interactionSource,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(iconSize),
        )
    }
}

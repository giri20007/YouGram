/*
 * Copyright (C) 2025-2026 Flow | A-EDev
 *
 * This file is part of Flow (https://github.com/Flow-Tube/Flow).
 */

package io.github.aedev.flow.ui.components.shared

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableChipColors
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import io.github.aedev.flow.ui.theme.LocalFrostGlassEnabled
import io.github.aedev.flow.ui.theme.frostGlassBorder

/**
 * The single filter chip for every surface: home feed chips, search filters, browse tabs,
 * library content filters. Selection shows through the shape and the fill, with no check, so a
 * chip keeps its width when it is picked.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun frostChipColors(): SelectableChipColors =
    FilterChipDefaults.filterChipColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.44f),
        labelColor = MaterialTheme.colorScheme.onSurface,
        iconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.24f),
        selectedLabelColor = MaterialTheme.colorScheme.primary,
        selectedLeadingIconColor = MaterialTheme.colorScheme.primary,
        selectedTrailingIconColor = MaterialTheme.colorScheme.primary,
    )

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FlowFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val frostGlass = LocalFrostGlassEnabled.current
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        shapes = FilterChipDefaults.shapes(),
        colors = if (frostGlass) frostChipColors() else FilterChipDefaults.filterChipColors(),
        border = if (frostGlass) frostGlassBorder(strong = selected) else FilterChipDefaults.filterChipBorder(enabled = true, selected = selected),
        modifier = modifier,
    )
}

/**
 * A filter chip that opens a menu instead of toggling. [selected] marks that a non-default option is
 * active; the chevron tells it apart from a chip that toggles.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FlowDropdownFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val frostGlass = LocalFrostGlassEnabled.current
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        shapes = FilterChipDefaults.shapes(),
        colors = if (frostGlass) frostChipColors() else FilterChipDefaults.filterChipColors(),
        border = if (frostGlass) frostGlassBorder(strong = selected) else FilterChipDefaults.filterChipBorder(enabled = true, selected = selected),
        modifier = modifier,
        trailingIcon = {
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                modifier = Modifier.size(FilterChipDefaults.IconSize),
            )
        },
    )
}

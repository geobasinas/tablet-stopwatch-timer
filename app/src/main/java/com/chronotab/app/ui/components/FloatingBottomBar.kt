package com.chronotab.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.HourglassFull
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chronotab.app.NavTab

@Composable
fun FloatingBottomBar(
    selectedTab: NavTab,
    onSelectTab: (NavTab) -> Unit,
    isTablet: Boolean,
    modifier: Modifier = Modifier
) {
    val barHeight = if (isTablet) 78.dp else 66.dp
    val horizontalPad = if (isTablet) 14.dp else 10.dp
    val itemSpacing = if (isTablet) 10.dp else 6.dp

    Box(
        modifier = modifier
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = if (isTablet) 20.dp else 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
            ),
            tonalElevation = 0.dp,
            shadowElevation = 0.dp
        ) {
            Row(
                modifier = Modifier
                    .height(barHeight)
                    .padding(horizontal = horizontalPad, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(itemSpacing),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavTab.entries.forEach { tab ->
                    val selected = tab == selectedTab
                    FloatingNavItem(
                        tab = tab,
                        selected = selected,
                        isTablet = isTablet,
                        onClick = { onSelectTab(tab) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingNavItem(
    tab: NavTab,
    selected: Boolean,
    isTablet: Boolean,
    onClick: () -> Unit
) {
    val containerColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            Color.Transparent
        },
        label = "navBg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        label = "navFg"
    )
    val horizontalPadding by animateDpAsState(
        targetValue = when {
            isTablet && selected -> 28.dp
            isTablet -> 22.dp
            selected -> 20.dp
            else -> 14.dp
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "navPad"
    )

    val icon: ImageVector = when (tab) {
        NavTab.STOPWATCH -> if (selected) Icons.Rounded.Timer else Icons.Outlined.Timer
        NavTab.TIMER -> if (selected) Icons.Rounded.HourglassFull else Icons.Outlined.HourglassEmpty
        NavTab.SETTINGS -> if (selected) Icons.Rounded.Settings else Icons.Outlined.Settings
    }

    val interactionSource = remember { MutableInteractionSource() }

    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(containerColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(
                horizontal = horizontalPadding,
                vertical = if (isTablet) 14.dp else 10.dp
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = tab.label,
            tint = contentColor,
            modifier = Modifier.size(if (isTablet) 28.dp else 24.dp)
        )
        if (isTablet || selected) {
            Spacer(modifier = Modifier.width(if (isTablet) 10.dp else 8.dp))
            Text(
                text = tab.label,
                color = contentColor,
                fontSize = if (isTablet) 18.sp else 15.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

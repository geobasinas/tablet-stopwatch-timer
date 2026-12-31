package com.chronotab.app.ui.components

import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlin.math.abs

/**
 * Infinite wrap-around vertical drag wheel picker.
 * Scrolling past (itemCount - 1) seamlessly wraps to 0, and scrolling above 0 wraps to (itemCount - 1).
 */
@Composable
fun InfiniteWheelPicker(
    itemCount: Int,
    value: Int,
    revision: Int,
    onValueChange: (Int) -> Unit,
    itemHeight: Dp,
    fontSize: TextUnit,
    hapticsEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val totalItems = Int.MAX_VALUE
    val middleBase = remember(itemCount) {
        val half = totalItems / 2
        half - (half % itemCount)
    }

    val initialIndex = remember(itemCount) {
        middleBase + ((value % itemCount) + itemCount) % itemCount
    }

    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)
    val haptic = LocalHapticFeedback.current

    var lastReportedValue by remember { mutableIntStateOf(value) }
    var initialized by remember { mutableIntStateOf(0) }

    // Smoothly scroll when an external preset updates the picker revision
    LaunchedEffect(revision) {
        if (initialized == 0) {
            initialized = 1
            return@LaunchedEffect
        }
        val currentCenter = listState.layoutInfo.let { info ->
            val viewportCenter = (info.viewportStartOffset + info.viewportEndOffset) / 2
            info.visibleItemsInfo.minByOrNull { abs((it.offset + it.size / 2) - viewportCenter) }?.index
        } ?: listState.firstVisibleItemIndex

        val currentMod = ((currentCenter % itemCount) + itemCount) % itemCount
        val targetMod = ((value % itemCount) + itemCount) % itemCount
        var delta = targetMod - currentMod
        if (delta > itemCount / 2) delta -= itemCount
        if (delta < -itemCount / 2) delta += itemCount

        lastReportedValue = targetMod
        if (delta != 0) {
            listState.animateScrollToItem(currentCenter + delta)
        }
    }

    // Track whichever item is closest to the vertical center of the wheel
    LaunchedEffect(listState, itemCount) {
        snapshotFlow {
            val info = listState.layoutInfo
            if (info.visibleItemsInfo.isEmpty()) return@snapshotFlow null
            val viewportCenter = (info.viewportStartOffset + info.viewportEndOffset) / 2
            info.visibleItemsInfo.minByOrNull {
                abs((it.offset + it.size / 2) - viewportCenter)
            }?.index
        }
            .filterNotNull()
            .distinctUntilChanged()
            .collect { centerIndex ->
                val newValue = ((centerIndex % itemCount) + itemCount) % itemCount
                if (newValue != lastReportedValue) {
                    lastReportedValue = newValue
                    if (hapticsEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onValueChange(newValue)
                }
            }
    }

    Box(
        modifier = modifier.height(itemHeight * 3),
        contentAlignment = Alignment.Center
    ) {
        LazyColumn(
            state = listState,
            flingBehavior = flingBehavior,
            contentPadding = PaddingValues(vertical = itemHeight),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize()
        ) {
            items(count = totalItems, key = { it }) { index ->
                val displayValue = ((index % itemCount) + itemCount) % itemCount

                val distanceFraction by remember {
                    derivedStateOf {
                        val info = listState.layoutInfo
                        val itemInfo = info.visibleItemsInfo.firstOrNull { it.index == index }
                        if (itemInfo == null || itemInfo.size == 0) {
                            1f
                        } else {
                            val viewportCenter = (info.viewportStartOffset + info.viewportEndOffset) / 2f
                            val itemCenter = itemInfo.offset + itemInfo.size / 2f
                            (abs(itemCenter - viewportCenter) / itemInfo.size.toFloat()).coerceIn(0f, 1.5f)
                        }
                    }
                }

                val scale = (1f - 0.28f * distanceFraction).coerceIn(0.68f, 1f)
                val alpha = (1f - 0.66f * distanceFraction).coerceIn(0.24f, 1f)
                val isCentered = distanceFraction < 0.35f

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(itemHeight),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "%02d".format(displayValue),
                        style = TextStyle(
                            fontSize = fontSize,
                            fontWeight = if (isCentered) FontWeight.Bold else FontWeight.Medium,
                            fontFeatureSettings = "tnum"
                        ),
                        color = if (isCentered) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        modifier = Modifier.graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            this.alpha = alpha
                        }
                    )
                }
            }
        }
    }
}

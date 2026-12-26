package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.NavigationDestination
import com.example.ui.theme.FieryCoral
import com.example.ui.theme.FieryCoralGlow
import com.example.ui.theme.HairlineGlassBorder
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Apple iOS 26 Liquid Glass Unified Navigation Capsule powered by io.github.kyant0:backdrop.
 * Features a lightly smoked dark glass dock and a crystal-clear, zero-blur optical active pill
 * with crisp edge lens refraction and zero-recomposition, momentum-driven spring physics.
 */
@Composable
fun LiquidGlassBottomBar(
    backdrop: LayerBackdrop,
    destinations: List<NavigationDestination>,
    currentDestination: NavigationDestination,
    onSelectDestination: (NavigationDestination) -> Unit,
    modifier: Modifier = Modifier,
    inboxBadgeCount: Int = 0
) {
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()

    val selectedIndex = destinations.indexOf(currentDestination).coerceAtLeast(0)
    val currentSelectedIndex by rememberUpdatedState(selectedIndex)
    val animatedIndex = remember { Animatable(selectedIndex.toFloat()) }
    val pressSwellAnim = remember { Animatable(0f) }
    val velocityTracker = remember { VelocityTracker() }

    val fluidSettleSpring = remember {
        spring<Float>(
            dampingRatio = 0.78f,
            stiffness = Spring.StiffnessMediumLow
        )
    }

    var isScrubbing by remember { mutableStateOf(false) }
    var containerWidthPx by remember { mutableIntStateOf(0) }
    var lastHapticSlot by remember { mutableIntStateOf(selectedIndex) }
    var skipLaunchedEffectSlot by remember { mutableIntStateOf(-1) }

    LaunchedEffect(selectedIndex) {
        if (isScrubbing) return@LaunchedEffect
        if (skipLaunchedEffectSlot == selectedIndex) {
            skipLaunchedEffectSlot = -1
            return@LaunchedEffect
        }
        skipLaunchedEffectSlot = -1
        lastHapticSlot = selectedIndex
        animatedIndex.animateTo(
            targetValue = selectedIndex.toFloat(),
            animationSpec = fluidSettleSpring
        )
    }

    val pillShape = RoundedCornerShape(50)
    val innerPillShape = RoundedCornerShape(50)
    val horizontalInsetDp = 5.dp
    val horizontalInsetPx = with(density) { horizontalInsetDp.toPx() }

    val itemCount = destinations.size.coerceAtLeast(1)
    val usableWidthPx = (containerWidthPx - horizontalInsetPx * 2f).coerceAtLeast(1f)
    val slotWidthPx = usableWidthPx / itemCount

    val activeGlassBlue = Color(0xFF60A5FF)

    Box(
        modifier = modifier
            .widthIn(max = 560.dp)
            .fillMaxWidth()
            .height(66.dp)
            .testTag("bottom_nav_bar")
            .onSizeChanged { containerWidthPx = it.width }
            .pointerInput(destinations, containerWidthPx) {
                if (containerWidthPx <= 0) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    velocityTracker.resetTracking()
                    velocityTracker.addPosition(down.uptimeMillis, down.position)

                    val drag = awaitHorizontalTouchSlopOrCancellation(down.id) { change, _ ->
                        change.consume()
                        velocityTracker.addPosition(change.uptimeMillis, change.position)
                    }

                    if (drag != null) {
                        isScrubbing = true
                        val startNormalized = ((drag.position.x - horizontalInsetPx - slotWidthPx * 0.5f) / slotWidthPx)
                            .coerceIn(0f, (itemCount - 1).toFloat())
                        coroutineScope.launch {
                            animatedIndex.snapTo(startNormalized)
                        }
                        coroutineScope.launch {
                            pressSwellAnim.animateTo(
                                targetValue = 1f,
                                animationSpec = spring(
                                    dampingRatio = 0.72f,
                                    stiffness = Spring.StiffnessMedium
                                )
                            )
                        }
                        val initialSlot = startNormalized.roundToInt().coerceIn(0, itemCount - 1)
                        if (initialSlot != lastHapticSlot) {
                            lastHapticSlot = initialSlot
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }

                        val dragCompleted = horizontalDrag(drag.id) { change ->
                            change.consume()
                            velocityTracker.addPosition(change.uptimeMillis, change.position)
                            val normalized = ((change.position.x - horizontalInsetPx - slotWidthPx * 0.5f) / slotWidthPx)
                                .coerceIn(0f, (itemCount - 1).toFloat())
                            coroutineScope.launch {
                                animatedIndex.snapTo(normalized)
                            }
                            val slot = normalized.roundToInt().coerceIn(0, itemCount - 1)
                            if (slot != lastHapticSlot) {
                                lastHapticSlot = slot
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        }

                        isScrubbing = false
                        coroutineScope.launch {
                            pressSwellAnim.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(
                                    dampingRatio = 0.75f,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            )
                        }

                        if (dragCompleted) {
                            val velocityPxPerSec = velocityTracker.calculateVelocity().x
                            val velocitySlotsPerSec = (velocityPxPerSec / slotWidthPx).coerceIn(-18f, 18f)
                            val projected = animatedIndex.value + velocitySlotsPerSec * 0.10f
                            val targetSlot = projected.roundToInt().coerceIn(0, itemCount - 1)

                            if (targetSlot != lastHapticSlot) {
                                lastHapticSlot = targetSlot
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            if (targetSlot != currentSelectedIndex) {
                                skipLaunchedEffectSlot = targetSlot
                                onSelectDestination(destinations[targetSlot])
                            } else {
                                skipLaunchedEffectSlot = -1
                            }
                            coroutineScope.launch {
                                animatedIndex.animateTo(
                                    targetValue = targetSlot.toFloat(),
                                    initialVelocity = velocitySlotsPerSec,
                                    animationSpec = fluidSettleSpring
                                )
                            }
                        } else {
                            skipLaunchedEffectSlot = -1
                            coroutineScope.launch {
                                animatedIndex.animateTo(
                                    targetValue = currentSelectedIndex.toFloat(),
                                    animationSpec = fluidSettleSpring
                                )
                            }
                        }
                    }
                }
            }
    ) {
        // Layer 1: Lightly Smoked Liquid Glass Dock
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBackdrop(
                    backdrop = backdrop,
                    shape = { pillShape },
                    effects = {
                        vibrancy()
                        blur(14.dp.toPx())
                        lens(
                            refractionHeight = 10.dp.toPx(),
                            refractionAmount = 20.dp.toPx(),
                            depthEffect = true,
                            chromaticAberration = true
                        )
                    },
                    highlight = { Highlight.Default },
                    shadow = {
                        Shadow(
                            radius = 20.dp,
                            offset = DpOffset(0.dp, 8.dp),
                            color = PureBlack.copy(alpha = 0.36f)
                        )
                    },
                    innerShadow = { InnerShadow.Default },
                    onDrawSurface = {
                        drawRect(Color(0xFF0E121C).copy(alpha = 0.44f))
                    }
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            PureWhite.copy(alpha = 0.32f),
                            HairlineGlassBorder.copy(alpha = 0.58f)
                        )
                    ),
                    shape = pillShape
                )
        )

        // Layer 2 + Layer 3: Crystal-Clear See-Through Optical Pill underneath razor-sharp tab icons and labels
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = horizontalInsetDp, vertical = 5.dp)
        ) {
            // Clear Optical Glass Capsule (zero center blur; crisp edge lens refraction)
            if (containerWidthPx > 0) {
                val indicatorWidthDp = with(density) { slotWidthPx.toDp() }

                Box(
                    modifier = Modifier
                        .offset {
                            val px = animatedIndex.value * slotWidthPx
                            IntOffset(x = px.toInt(), y = 0)
                        }
                        .width(indicatorWidthDp)
                        .fillMaxHeight()
                        .testTag("bottom_nav_active_pill")
                        .drawBackdrop(
                            backdrop = backdrop,
                            shape = { innerPillShape },
                            effects = {
                                vibrancy()
                                lens(
                                    refractionHeight = 11.dp.toPx(),
                                    refractionAmount = 22.dp.toPx(),
                                    depthEffect = true,
                                    chromaticAberration = true
                                )
                            },
                            highlight = { Highlight.Default },
                            shadow = {
                                Shadow(
                                    radius = 8.dp,
                                    offset = DpOffset(0.dp, 2.dp),
                                    color = PureBlack.copy(alpha = 0.10f)
                                )
                            },
                            layerBlock = {
                                val px = animatedIndex.value * slotWidthPx
                                translationX = px - px.toInt()
                                val velStretch = (abs(animatedIndex.velocity) * 0.022f).coerceIn(0f, 0.16f)
                                val pressSwell = pressSwellAnim.value * 0.05f
                                scaleX = 1f + velStretch + pressSwell
                                scaleY = (1f - velStretch * 0.35f + pressSwell * 0.75f).coerceAtLeast(0.88f)
                            },
                            onDrawSurface = {
                                drawRect(PureWhite.copy(alpha = 0.02f))
                                val strokePx = 1.dp.toPx()
                                val cornerRadiusPx = size.height * 0.5f
                                drawRoundRect(
                                    brush = Brush.verticalGradient(
                                        listOf(
                                            PureWhite.copy(alpha = 0.72f),
                                            activeGlassBlue.copy(alpha = 0.28f),
                                            PureWhite.copy(alpha = 0.38f)
                                        )
                                    ),
                                    topLeft = Offset(strokePx * 0.5f, strokePx * 0.5f),
                                    size = Size(size.width - strokePx, size.height - strokePx),
                                    cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
                                    style = Stroke(width = strokePx)
                                )
                            }
                        )
                )
            }

            // Crisp Destination Slots rendered cleanly above the clear glass pill without blur
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                destinations.forEachIndexed { index, destination ->
                    val isSelected = index == selectedIndex

                    val (iconFilled, iconOutlined) = when (destination) {
                        NavigationDestination.NEARBY -> Icons.Filled.Shield to Icons.Outlined.Shield
                        NavigationDestination.MAP -> Icons.Filled.Map to Icons.Outlined.Map
                        NavigationDestination.ACTIVITY -> Icons.Filled.CheckCircle to Icons.Outlined.CheckCircle
                        NavigationDestination.INBOX -> Icons.Filled.ChatBubble to Icons.Outlined.ChatBubbleOutline
                    }

                    val compactDisplayLabel = when (destination) {
                        NavigationDestination.NEARBY -> "Nearby"
                        NavigationDestination.MAP -> "Map"
                        NavigationDestination.ACTIVITY -> "Activity"
                        NavigationDestination.INBOX -> "Inbox"
                    }

                    val tintColor by animateColorAsState(
                        targetValue = when {
                            isSelected -> activeGlassBlue
                            else -> PureWhite.copy(alpha = 0.90f)
                        },
                        label = "navTint"
                    )

                    val interactionSource = remember { MutableInteractionSource() }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(innerPillShape)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = ripple(bounded = true, color = PureWhite.copy(alpha = 0.14f)),
                                role = Role.Tab,
                                onClick = {
                                    if (!isSelected) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectDestination(destination)
                                    }
                                }
                            )
                            .graphicsLayer {
                                val proximity = (1f - abs(animatedIndex.value - index)).coerceIn(0f, 1f)
                                val contentScale = 1f + 0.08f * proximity
                                scaleX = contentScale
                                scaleY = contentScale
                            }
                            .testTag("nav_item_${destination.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        val showInboxBadge = destination == NavigationDestination.INBOX && inboxBadgeCount > 0
                        val badgeText = if (inboxBadgeCount > 99) "99+" else inboxBadgeCount.toString()
                        val iconContentDescription = if (showInboxBadge) {
                            "${destination.label}, $inboxBadgeCount unread"
                        } else {
                            destination.label
                        }

                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isSelected) iconFilled else iconOutlined,
                                contentDescription = iconContentDescription,
                                tint = tintColor,
                                modifier = Modifier.size(19.dp)
                            )
                            if (destination == NavigationDestination.INBOX) {
                                androidx.compose.animation.AnimatedVisibility(
                                    visible = inboxBadgeCount > 0,
                                    enter = scaleIn(
                                        initialScale = 0.6f,
                                        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium)
                                    ) + fadeIn(),
                                    exit = scaleOut(targetScale = 0.6f) + fadeOut(),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 10.dp, y = (-6).dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .defaultMinSize(minWidth = 17.dp, minHeight = 16.dp)
                                            .clip(CircleShape)
                                            .background(FieryCoral)
                                            .border(1.dp, FieryCoralGlow.copy(alpha = 0.85f), CircleShape)
                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                            .testTag("inbox_dock_badge"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = badgeText,
                                            fontFamily = PlusJakartaFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp,
                                            lineHeight = 10.sp,
                                            color = PureWhite,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = compactDisplayLabel,
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 10.sp,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Clip,
                            color = tintColor
                        )
                    }
                }
            }
        }
    }
}

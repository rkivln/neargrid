package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.AmberLight
import com.example.ui.theme.CobaltDeep
import com.example.ui.theme.CobaltGlow
import com.example.ui.theme.DarkGlassCard
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.ElevatedGlassSurface
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.FieryCoral
import com.example.ui.theme.FieryCoralGlow
import com.example.ui.theme.HairlineGlassBorder
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.PureWhite

data class ChatWallpaperPreset(
    val id: String,
    val label: String,
    val description: String,
    val topGlow: Color,
    val bottomGlow: Color,
    val baseColor: Color,
    val subtleDots: Boolean = true
)

data class ChatBubbleThemePreset(
    val id: String,
    val label: String,
    val primary: Color,
    val deep: Color,
    val glow: Color,
    val textColor: Color = PureWhite
)

val CHAT_WALLPAPER_PRESETS = listOf(
    ChatWallpaperPreset(
        id = "OBSIDIAN_MESH",
        label = "Obsidian Mesh",
        description = "Balanced cobalt & emerald glass",
        topGlow = Color(0xFF1A3A8A),
        bottomGlow = Color(0xFF0A4737),
        baseColor = ObsidianCanvas,
        subtleDots = true
    ),
    ChatWallpaperPreset(
        id = "COBALT_AURORA",
        label = "Cobalt Aurora",
        description = "Deep electric blue atmosphere",
        topGlow = Color(0xFF2152E6),
        bottomGlow = Color(0xFF112055),
        baseColor = Color(0xFF070A14),
        subtleDots = true
    ),
    ChatWallpaperPreset(
        id = "EMERALD_NIGHT",
        label = "Emerald Night",
        description = "Calm safety-watch mint aura",
        topGlow = Color(0xFF0A5E46),
        bottomGlow = Color(0xFF072B24),
        baseColor = Color(0xFF070E0D),
        subtleDots = true
    ),
    ChatWallpaperPreset(
        id = "CORAL_EMBER",
        label = "Coral Ember",
        description = "Warm dusk alert gradient",
        topGlow = Color(0xFF6B2219),
        bottomGlow = Color(0xFF261224),
        baseColor = Color(0xFF0D090C),
        subtleDots = true
    ),
    ChatWallpaperPreset(
        id = "MINIMAL_VOID",
        label = "Minimal Void",
        description = "Pure distraction-free obsidian",
        topGlow = Color(0xFF141824),
        bottomGlow = Color(0xFF090B10),
        baseColor = ObsidianCanvas,
        subtleDots = false
    )
)

val CHAT_BUBBLE_THEME_PRESETS = listOf(
    ChatBubbleThemePreset(
        id = "ELECTRIC_COBALT",
        label = "Electric Cobalt",
        primary = ElectricCobalt,
        deep = CobaltDeep,
        glow = CobaltGlow
    ),
    ChatBubbleThemePreset(
        id = "EMERALD_MINT",
        label = "Emerald Mint",
        primary = Color(0xFF059669),
        deep = Color(0xFF065F46),
        glow = EmeraldLight
    ),
    ChatBubbleThemePreset(
        id = "FIERY_CORAL",
        label = "Fiery Coral",
        primary = Color(0xFFE03E26),
        deep = Color(0xFF9B2212),
        glow = FieryCoralGlow
    ),
    ChatBubbleThemePreset(
        id = "AMBER_GLOW",
        label = "Amber Glow",
        primary = Color(0xFFD97706),
        deep = Color(0xFF92400E),
        glow = AmberLight
    ),
    ChatBubbleThemePreset(
        id = "VIOLET_GLOW",
        label = "Violet Glow",
        primary = Color(0xFF7C3AED),
        deep = Color(0xFF4C1D95),
        glow = Color(0xFFC4B5FD)
    )
)

fun resolveWallpaperPreset(id: String?): ChatWallpaperPreset {
    return CHAT_WALLPAPER_PRESETS.firstOrNull { it.id == id } ?: CHAT_WALLPAPER_PRESETS.first()
}

fun resolveBubbleThemePreset(id: String?): ChatBubbleThemePreset {
    return CHAT_BUBBLE_THEME_PRESETS.firstOrNull { it.id == id } ?: CHAT_BUBBLE_THEME_PRESETS.first()
}

@Composable
fun ChatWallpaperBackground(
    wallpaperId: String?,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val preset = resolveWallpaperPreset(wallpaperId)
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(preset.baseColor)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(preset.topGlow.copy(alpha = 0.50f), Color.Transparent),
                    center = Offset(size.width * 0.16f, size.height * 0.12f),
                    radius = size.maxDimension * 0.65f
                ),
                radius = size.maxDimension * 0.65f,
                center = Offset(size.width * 0.16f, size.height * 0.12f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(preset.bottomGlow.copy(alpha = 0.42f), Color.Transparent),
                    center = Offset(size.width * 0.88f, size.height * 0.82f),
                    radius = size.maxDimension * 0.58f
                ),
                radius = size.maxDimension * 0.58f,
                center = Offset(size.width * 0.88f, size.height * 0.82f)
            )
            if (preset.subtleDots) {
                val step = 52f
                val dotColor = Color.White.copy(alpha = 0.035f)
                var y = step / 2f
                while (y < size.height) {
                    var x = step / 2f
                    while (x < size.width) {
                        drawCircle(color = dotColor, radius = 1.6f, center = Offset(x, y))
                        x += step
                    }
                    y += step
                }
            }
        }
        content()
    }
}

@Composable
fun ChatThemeMiniPreview(
    wallpaperId: String,
    bubbleThemeId: String,
    modifier: Modifier = Modifier
) {
    val theme = resolveBubbleThemePreset(bubbleThemeId)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = DarkGlassCard,
        border = BorderStroke(1.dp, HairlineGlassBorder)
    ) {
        ChatWallpaperBackground(
            wallpaperId = wallpaperId,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 5.dp),
                    color = ElevatedGlassSurface.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, HairlineGlassBorder),
                    modifier = Modifier.align(Alignment.Start)
                ) {
                    Text(
                        text = "Streetlight near Gate B is back on!",
                        fontFamily = PlusJakartaFontFamily,
                        fontSize = 12.sp,
                        color = ObsidianInk,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.End)
                        .background(
                            brush = Brush.horizontalGradient(listOf(theme.deep, theme.primary)),
                            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 5.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Awesome, thanks for the update ❤️",
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = theme.textColor
                    )
                }
            }
        }
    }
}

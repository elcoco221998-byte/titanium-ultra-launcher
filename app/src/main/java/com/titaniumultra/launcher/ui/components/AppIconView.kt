package com.titaniumultra.launcher.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titaniumultra.launcher.data.AppEntry
import com.titaniumultra.launcher.data.IconShapeStyle
import com.titaniumultra.launcher.data.IconTintMode
import com.titaniumultra.launcher.ui.theme.LocalTitaniumTokens

fun iconShapeFor(style: IconShapeStyle): Shape = when (style) {
    IconShapeStyle.SQUIRCLE -> RoundedCornerShape(percent = 34)
    IconShapeStyle.GLASS_TILE -> RoundedCornerShape(18.dp)
    IconShapeStyle.CIRCLE -> CircleShape
    IconShapeStyle.NEON_RIM -> RoundedCornerShape(percent = 30)
    IconShapeStyle.TEARDROP -> RoundedCornerShape(
        topStartPercent = 50,
        topEndPercent = 50,
        bottomStartPercent = 50,
        bottomEndPercent = 16
    )
}

@Composable
fun AppIconView(
    app: AppEntry,
    size: Dp,
    shapeStyle: IconShapeStyle,
    tintMode: IconTintMode = IconTintMode.ORIGINAL,
    modifier: Modifier = Modifier
) {
    val tokens = LocalTitaniumTokens.current
    val shape = iconShapeFor(shapeStyle)

    val borderBrush = when (shapeStyle) {
        IconShapeStyle.NEON_RIM -> Brush.linearGradient(listOf(tokens.accent, tokens.accentSecondary))
        IconShapeStyle.GLASS_TILE -> Brush.verticalGradient(listOf(tokens.glassBorderTop, tokens.glassBorderBottom))
        else -> Brush.verticalGradient(listOf(tokens.cardBorder, Color.Transparent))
    }

    val borderWidth = when (shapeStyle) {
        IconShapeStyle.NEON_RIM -> 1.6.dp
        IconShapeStyle.GLASS_TILE -> 1.1.dp
        else -> 0.8.dp
    }

    val iconColorFilter = remember(tintMode, tokens.accent) {
        when (tintMode) {
            IconTintMode.ORIGINAL -> null
            IconTintMode.MONOCHROME_TITANIUM -> ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
            IconTintMode.ACCENT_GLASS -> ColorFilter.tint(tokens.accent.copy(alpha = 0.45f), BlendMode.SrcAtop)
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(tokens.cardSurfaceElevated, tokens.cardSurface)
                )
            )
            .border(borderWidth, borderBrush, shape),
        contentAlignment = Alignment.Center
    ) {
        if (app.icon != null) {
            Image(
                bitmap = app.icon,
                contentDescription = app.label,
                contentScale = ContentScale.Crop,
                colorFilter = iconColorFilter,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (shapeStyle == IconShapeStyle.GLASS_TILE || shapeStyle == IconShapeStyle.NEON_RIM) 3.dp else 0.dp)
                    .clip(shape)
            )
        } else {
            Text(
                text = app.label.take(1).uppercase(),
                color = tokens.accent,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.42f).sp
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BouncyAppTile(
    app: AppEntry,
    iconSize: Dp,
    shapeStyle: IconShapeStyle,
    showLabel: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    tintMode: IconTintMode = IconTintMode.ORIGINAL,
    modifier: Modifier = Modifier
) {
    val tokens = LocalTitaniumTokens.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.86f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "iconBounce"
    )

    Column(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(18.dp))
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(vertical = 4.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AppIconView(
            app = app,
            size = iconSize,
            shapeStyle = shapeStyle,
            tintMode = tintMode
        )
        if (showLabel) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = app.label,
                color = tokens.textPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

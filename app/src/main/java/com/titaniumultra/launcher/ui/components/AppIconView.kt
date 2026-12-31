package com.titaniumultra.launcher.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.titaniumultra.launcher.data.AppEntry
import com.titaniumultra.launcher.data.IconShapeStyle
import com.titaniumultra.launcher.ui.theme.LocalTitaniumTokens

fun iconShapeFor(style: IconShapeStyle): Shape = when (style) {
    IconShapeStyle.SQUIRCLE -> RoundedCornerShape(percent = 34)
    IconShapeStyle.CIRCLE -> CircleShape
    IconShapeStyle.ROUNDED -> RoundedCornerShape(12.dp)
    IconShapeStyle.TEARDROP -> RoundedCornerShape(
        topStartPercent = 50,
        topEndPercent = 50,
        bottomStartPercent = 50,
        bottomEndPercent = 14
    )
    IconShapeStyle.MINIMAL -> RoundedCornerShape(10.dp)
}

@Composable
fun AppIconView(
    app: AppEntry,
    size: Dp,
    shapeStyle: IconShapeStyle,
    modifier: Modifier = Modifier
) {
    val tokens = LocalTitaniumTokens.current
    val shape = iconShapeFor(shapeStyle)
    val isMinimal = shapeStyle == IconShapeStyle.MINIMAL

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(if (isMinimal) Color.Transparent else tokens.cardSurface)
            .then(
                if (isMinimal) Modifier else Modifier.border(0.75.dp, tokens.cardBorder, shape)
            ),
        contentAlignment = Alignment.Center
    ) {
        if (app.icon != null) {
            Image(
                bitmap = app.icon,
                contentDescription = app.label,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (isMinimal) 2.dp else 0.dp)
            )
        } else {
            Text(
                text = app.label.take(1).uppercase(),
                color = tokens.accent,
                fontWeight = FontWeight.SemiBold,
                fontSize = (size.value * 0.42f).sp
            )
        }
    }
}

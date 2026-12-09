package com.velox.player.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.velox.player.ui.theme.*

@Composable
fun TactileCard(
    modifier: Modifier = Modifier,
    borderColor: Color = SlateBorder,
    containerColor: Color = SlateSurface,
    shadowColor: Color = borderColor.copy(alpha = 0.55f),
    cornerRadius: Dp = 18.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val clickMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier

    Box(
        modifier = modifier
            .drawBehind {
                drawRoundRect(
                    color = shadowColor,
                    topLeft = Offset(0f, 4.dp.toPx()),
                    size = Size(size.width, size.height),
                    cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
                )
            }
            .clip(shape)
            .background(containerColor, shape)
            .border(BorderStroke(1.5.dp, borderColor), shape)
            .then(clickMod)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            content = content
        )
    }
}

@Composable
fun TactilePillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    accentColor: Color = WarmAmber,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(50)
    val bg = if (selected) accentColor else SlateSurface
    val textColor = if (selected) TextOnAccent else TextPrimary
    val border = if (selected) accentColor else SlateBorder

    Surface(
        modifier = modifier
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = bg,
        border = BorderStroke(1.2.dp, border)
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

@Composable
fun StatMetricTile(
    label: String,
    value: String,
    unit: String,
    borderColor: Color,
    bgTint: Color,
    modifier: Modifier = Modifier
) {
    TactileCard(
        modifier = modifier,
        borderColor = borderColor,
        containerColor = bgTint,
        shadowColor = borderColor.copy(alpha = 0.6f),
        cornerRadius = 16.dp
    ) {
        Text(
            text = label.uppercase(),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = value,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = TextPrimary
            )
            if (unit.isNotEmpty()) {
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = unit,
                    fontSize = 12.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(bottom = 3.dp)
                )
            }
        }
    }
}

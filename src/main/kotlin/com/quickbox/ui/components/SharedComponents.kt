package com.quickbox.ui.components

import com.quickbox.ui.theme.AppTheme
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TabItem(text: String, iconType: String, isSelected: Boolean, onClick: () -> Unit) {
    var isHovered by remember { mutableStateOf(false) }
    
    val contentColor = if (isSelected) Color.White else if (isHovered) AppTheme.textPrimary else AppTheme.textSecondary
    val bg = if (isSelected) AppTheme.accent else if (isHovered) AppTheme.accent.copy(alpha = 0.1f) else Color.Transparent
    val borderCol = if (isSelected) AppTheme.accent else if (isHovered) AppTheme.accent.copy(alpha = 0.5f) else AppTheme.border
    
    Box(
        modifier = Modifier
            .height(28.dp)
            .background(bg, RoundedCornerShape(14.dp))
            .border(1.dp, borderCol, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        if (event.type == PointerEventType.Enter) isHovered = true
                        else if (event.type == PointerEventType.Exit) isHovered = false
                    }
                }
            }
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (iconType.isNotEmpty()) {
                IconCanvas(iconType, contentColor)
                Spacer(modifier = Modifier.width(6.dp))
            }
            BasicText(text, style = TextStyle(color = contentColor, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal))
        }
    }
}

@Composable
fun IconCanvas(type: String, color: Color) {
    Canvas(modifier = Modifier.size(12.dp)) {
        val stroke = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        if (type == "snippet") {
            val path = Path().apply {
                moveTo(size.width * 0.35f, size.height * 0.2f)
                lineTo(size.width * 0.1f, size.height * 0.5f)
                lineTo(size.width * 0.35f, size.height * 0.8f)
                moveTo(size.width * 0.65f, size.height * 0.2f)
                lineTo(size.width * 0.9f, size.height * 0.5f)
                lineTo(size.width * 0.65f, size.height * 0.8f)
            }
            drawPath(path, color = color, style = stroke)
        } else if (type == "link") {
            val path = Path().apply {
                moveTo(size.width * 0.2f, size.height * 0.8f)
                lineTo(size.width * 0.4f, size.height * 0.6f)
                moveTo(size.width * 0.8f, size.height * 0.2f)
                lineTo(size.width * 0.6f, size.height * 0.4f)
                moveTo(size.width * 0.3f, size.height * 0.7f)
                lineTo(size.width * 0.7f, size.height * 0.3f)
            }
            drawPath(path, color = color, style = stroke)
        } else if (type == "add") {
            val path = Path().apply {
                moveTo(size.width * 0.5f, size.height * 0.1f)
                lineTo(size.width * 0.5f, size.height * 0.9f)
                moveTo(size.width * 0.1f, size.height * 0.5f)
                lineTo(size.width * 0.9f, size.height * 0.5f)
            }
            drawPath(path, color = color, style = stroke)
        }
    }
}

@Composable
fun CardActionButton(text: String, hoverAccent: Color, onClick: () -> Unit) {
    Box(modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(AppTheme.actionBg).clickable(onClick = onClick).padding(horizontal = 8.dp, vertical = 4.dp)) {
        BasicText(text, style = TextStyle(color = AppTheme.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Medium))
    }
}

package com.quickbox.ui.components

import com.quickbox.ui.theme.AppTheme
import com.quickbox.ui.utils.SyntaxHighlighter
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intellij.openapi.ui.Messages
import com.quickbox.QuickBoxBundle
import com.quickbox.domain.QuickItem
import com.quickbox.presentation.QuickBoxIntent

@Composable
fun SnippetCard(snippet: QuickItem.Snippet, onIntent: (QuickBoxIntent) -> Unit, onEdit: () -> Unit) {
    var isHovered by remember { mutableStateOf(false) }
    
    Box(modifier = Modifier.fillMaxWidth()
        .shadow(if (isHovered) 8.dp else 4.dp, RoundedCornerShape(12.dp))
        .background(if (isHovered) AppTheme.inputBg else AppTheme.cardBg)
        .border(1.dp, AppTheme.border, RoundedCornerShape(12.dp))
        .pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent()
                    if (event.type == PointerEventType.Enter) isHovered = true
                    else if (event.type == PointerEventType.Exit) isHovered = false
                }
            }
        }
        .clickable(onClick = onEdit)
        .padding(16.dp)) {
        Column {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                BasicText(snippet.languageId.uppercase(), style = TextStyle(color = AppTheme.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold))
                Row {
                    if (snippet.gistUrl != null) {
                        CardActionButton("Open", AppTheme.accent) { onIntent(QuickBoxIntent.OpenUrl(snippet.gistUrl)) }
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    CardActionButton(QuickBoxBundle.message("action.copy"), AppTheme.accent) { onIntent(QuickBoxIntent.CopyItem(snippet.code)) }
                    Spacer(modifier = Modifier.width(8.dp))
                    CardActionButton(QuickBoxBundle.message("action.delete"), Color(0xFFE55353)) { 
                        if (Messages.showYesNoDialog(QuickBoxBundle.message("dialog.confirm.delete.snippet"), QuickBoxBundle.message("dialog.confirm.delete.title"), Messages.getQuestionIcon()) == Messages.YES) {
                            onIntent(QuickBoxIntent.DeleteItem(snippet.id))
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            val codeLines = snippet.code.lines()
            val displayCode = if (codeLines.size > 10) {
                codeLines.take(10).joinToString("\n") + "\n..."
            } else {
                snippet.code
            }
            BasicText(
                text = SyntaxHighlighter.highlight(displayCode, AppTheme.isDark), 
                style = TextStyle(color = AppTheme.textPrimary, fontSize = 13.sp, lineHeight = 18.sp, fontFamily = FontFamily.Monospace)
            )
        }
    }
}

@Composable
fun LinkCard(link: QuickItem.Link, onIntent: (QuickBoxIntent) -> Unit, onEdit: () -> Unit) {
    var isHovered by remember { mutableStateOf(false) }
    
    Box(modifier = Modifier.fillMaxWidth()
        .shadow(if (isHovered) 8.dp else 4.dp, RoundedCornerShape(12.dp))
        .background(if (isHovered) AppTheme.inputBg else AppTheme.cardBg)
        .border(1.dp, AppTheme.border, RoundedCornerShape(12.dp))
        .pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent()
                    if (event.type == PointerEventType.Enter) isHovered = true
                    else if (event.type == PointerEventType.Exit) isHovered = false
                }
            }
        }
        .clickable(onClick = onEdit)
        .padding(16.dp)) {
        Column {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                BasicText(QuickBoxBundle.message("card.label.link"), style = TextStyle(color = AppTheme.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold))
                Row {
                    CardActionButton("Open", AppTheme.accent) { onIntent(QuickBoxIntent.OpenUrl(link.url)) }
                    Spacer(modifier = Modifier.width(8.dp))
                    CardActionButton(QuickBoxBundle.message("action.copy"), AppTheme.accent) { onIntent(QuickBoxIntent.CopyItem(link.url)) }
                    Spacer(modifier = Modifier.width(8.dp))
                    CardActionButton(QuickBoxBundle.message("action.delete"), Color(0xFFE55353)) { 
                        if (Messages.showYesNoDialog(QuickBoxBundle.message("dialog.confirm.delete.link"), QuickBoxBundle.message("dialog.confirm.delete.title"), Messages.getQuestionIcon()) == Messages.YES) {
                            onIntent(QuickBoxIntent.DeleteItem(link.id))
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            BasicText(link.title ?: link.url, style = TextStyle(color = AppTheme.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium))
            if (link.title != null) {
                Spacer(modifier = Modifier.height(6.dp))
                BasicText(link.url, style = TextStyle(color = AppTheme.textSecondary, fontSize = 11.sp))
            }
        }
    }
}

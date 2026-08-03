package com.quickbox.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.awt.ComposePanel
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intellij.openapi.ui.DialogWrapper
import com.quickbox.QuickBoxBundle
import com.quickbox.domain.ItemScope
import com.quickbox.domain.QuickItem
import com.quickbox.presentation.AddType
import com.quickbox.presentation.QuickBoxIntent
import com.quickbox.presentation.QuickBoxViewModel
import com.quickbox.ui.theme.AppTheme
import com.quickbox.ui.components.*
import com.quickbox.ui.utils.*
import org.jetbrains.jewel.intui.standalone.theme.IntUiTheme
import java.awt.Dimension
import javax.swing.Action
import javax.swing.JComponent

class QuickBoxAddDialog(
    parentComponent: java.awt.Component,
    private val viewModel: QuickBoxViewModel,
    private val editItem: QuickItem? = null
) : DialogWrapper(parentComponent, false) {

    init {
        title = if (editItem == null) QuickBoxBundle.message("action.add.new") else QuickBoxBundle.message("title.edit.item")
        isModal = false
        init()
    }

    override fun createActions(): Array<Action> = emptyArray()

    override fun createCenterPanel(): JComponent {
        return ComposePanel().apply {
            preferredSize = Dimension(500, 350)
            setContent {
                IntUiTheme(isDark = AppTheme.isDark) {
                    AddDialogApp(viewModel, editItem) { close(OK_EXIT_CODE) }
                }
            }
        }
    }
}

// Removed SyntaxVisualTransformation as it's extracted to SyntaxHighlighter.kt

@Composable
fun AddDialogApp(viewModel: QuickBoxViewModel, editItem: QuickItem?, onClose: () -> Unit) {
    val initialType = if (editItem is QuickItem.Link) AddType.LINK else AddType.SNIPPET
    var addType by remember { mutableStateOf(initialType) }
    var scope by remember { mutableStateOf(editItem?.scope ?: ItemScope.PROJECT) }
    
    val initialCodeOrUrl = when (editItem) {
        is QuickItem.Snippet -> editItem.code
        is QuickItem.Link -> editItem.url
        null -> ""
    }
    var inputCodeOrUrl by remember { mutableStateOf(initialCodeOrUrl) }
    
    val initialLang = (editItem as? QuickItem.Snippet)?.languageId ?: ""
    var inputLang by remember { mutableStateOf(initialLang) }
    
    val gistService = remember { com.intellij.openapi.components.service<com.quickbox.service.GistService>() }
    var hasGistToken by remember { mutableStateOf(false) }
    var saveToGist by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            hasGistToken = gistService.getToken() != null
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(AppTheme.bg).padding(16.dp)) {
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TabItem(
                text = QuickBoxBundle.message("label.snippet"), 
                iconType = "snippet",
                isSelected = addType == AddType.SNIPPET, 
                onClick = { if (editItem == null) addType = AddType.SNIPPET }
            )
            TabItem(
                text = QuickBoxBundle.message("label.link"), 
                iconType = "link",
                isSelected = addType == AddType.LINK, 
                onClick = { if (editItem == null) addType = AddType.LINK }
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicText(QuickBoxBundle.message("label.save.to"), style = TextStyle(color = AppTheme.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium))
            Spacer(modifier = Modifier.width(4.dp))
            TabItem(
                text = QuickBoxBundle.message("tab.project"), 
                iconType = "",
                isSelected = scope == ItemScope.PROJECT, 
                onClick = { if (editItem == null) scope = ItemScope.PROJECT }
            )
            TabItem(
                text = QuickBoxBundle.message("tab.global"), 
                iconType = "",
                isSelected = scope == ItemScope.GLOBAL, 
                onClick = { if (editItem == null) scope = ItemScope.GLOBAL }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        
        Box(modifier = Modifier.fillMaxWidth().weight(1f).background(AppTheme.inputBg, RoundedCornerShape(6.dp)).border(1.dp, AppTheme.border, RoundedCornerShape(6.dp)).padding(10.dp)) {
            if (inputCodeOrUrl.isEmpty()) {
                BasicText(if (addType == AddType.SNIPPET) QuickBoxBundle.message("placeholder.snippet") else QuickBoxBundle.message("placeholder.link"), style = TextStyle(color = Color.Gray, fontSize = 13.sp))
            }
            BasicTextField(
                value = inputCodeOrUrl,
                onValueChange = { inputCodeOrUrl = it },
                modifier = Modifier.fillMaxSize(),
                textStyle = TextStyle(color = AppTheme.textPrimary, fontSize = 13.sp, fontFamily = if (addType == AddType.SNIPPET) androidx.compose.ui.text.font.FontFamily.Monospace else androidx.compose.ui.text.font.FontFamily.Default),
                cursorBrush = SolidColor(AppTheme.textPrimary),
                visualTransformation = if (addType == AddType.SNIPPET) SyntaxVisualTransformation(AppTheme.isDark) else VisualTransformation.None
            )
        }
        
        AnimatedVisibility(
            visible = addType == AddType.SNIPPET,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column {
                Spacer(modifier = Modifier.height(8.dp))
                Box(modifier = Modifier.fillMaxWidth().background(AppTheme.inputBg, RoundedCornerShape(6.dp)).border(1.dp, AppTheme.border, RoundedCornerShape(6.dp)).padding(10.dp)) {
                    if (inputLang.isEmpty()) BasicText(QuickBoxBundle.message("placeholder.language"), style = TextStyle(color = Color.Gray, fontSize = 13.sp))
                    BasicTextField(
                        value = inputLang,
                        onValueChange = { inputLang = it },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(color = AppTheme.textPrimary, fontSize = 13.sp),
                        cursorBrush = SolidColor(AppTheme.textPrimary)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                if (editItem == null) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { if (hasGistToken) saveToGist = !saveToGist }) {
                        Box(modifier = Modifier.size(16.dp).border(1.dp, AppTheme.border, RoundedCornerShape(4.dp)).background(if (saveToGist) AppTheme.accent else Color.Transparent), contentAlignment = Alignment.Center) {
                            if (saveToGist) BasicText("✓", style = TextStyle(color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        BasicText("Save to GitHub Gist", style = TextStyle(color = if (hasGistToken) AppTheme.textPrimary else AppTheme.textSecondary, fontSize = 12.sp))
                        if (!hasGistToken) {
                            Spacer(modifier = Modifier.width(8.dp))
                            BasicText(
                                "(Configure Token in Settings)", 
                                style = TextStyle(color = AppTheme.textSecondary, fontSize = 10.sp, textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline),
                                modifier = Modifier.clickable {
                                    viewModel.onIntent(QuickBoxIntent.OpenSettings)
                                    onClose()
                                }
                            )
                        }
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .background(AppTheme.accent, RoundedCornerShape(8.dp))
                .clip(RoundedCornerShape(8.dp))
                .clickable {
                    viewModel.onIntent(QuickBoxIntent.AddTypeChanged(addType))
                    if (editItem == null) {
                        viewModel.onIntent(QuickBoxIntent.SaveItem(inputCodeOrUrl, inputLang.ifBlank { "text" }, scope, saveToGist))
                    } else {
                        viewModel.onIntent(QuickBoxIntent.UpdateItem(editItem.id, addType, inputCodeOrUrl, inputLang.ifBlank { "text" }))
                    }
                    onClose()
                },
            contentAlignment = Alignment.Center
        ) {
            BasicText(if (editItem == null) QuickBoxBundle.message("action.save") else QuickBoxBundle.message("action.update"), style = TextStyle(color = Color.White, fontWeight = FontWeight.SemiBold))
        }
    }
}

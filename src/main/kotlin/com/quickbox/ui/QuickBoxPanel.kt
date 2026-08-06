package com.quickbox.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.awt.ComposePanel
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intellij.openapi.components.service
import com.intellij.openapi.project.Project
import com.quickbox.QuickBoxBundle
import com.quickbox.domain.QuickItem
import com.quickbox.presentation.QuickBoxIntent
import com.quickbox.presentation.QuickBoxUiState
import com.quickbox.presentation.QuickBoxViewModel
import com.quickbox.ui.components.IconCanvas
import com.quickbox.ui.components.LinkCard
import com.quickbox.ui.components.SnippetCard
import com.quickbox.ui.components.TabItem
import com.quickbox.ui.theme.AppTheme
import org.jetbrains.compose.resources.decodeToSvgPainter
import org.jetbrains.jewel.intui.standalone.theme.IntUiTheme

fun QuickBoxPanel(project: Project): ComposePanel {
    return ComposePanel().apply {
        val viewModel = project.service<QuickBoxViewModel>()
        setContent {
            IntUiTheme(isDark = AppTheme.isDark) {
                QuickBoxApp(
                    state = viewModel.state.collectAsState().value,
                    onIntent = viewModel::onIntent,
                    onAddClicked = { QuickBoxAddDialog(this@apply, viewModel).show() },
                    onEditClicked = { item -> QuickBoxAddDialog(this@apply, viewModel, item).show() }
                )
            }
        }
    }
}

@Composable
fun QuickBoxApp(
    state: QuickBoxUiState,
    onIntent: (QuickBoxIntent) -> Unit,
    onAddClicked: () -> Unit,
    onEditClicked: (QuickItem) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(AppTheme.bg).padding(16.dp)) {
        // Top Bar
        Row(modifier = Modifier.fillMaxWidth().height(40.dp), verticalAlignment = Alignment.CenterVertically) {
            // Rounded Square App Icon
            Box(
                modifier = Modifier.size(40.dp).background(AppTheme.accent, RoundedCornerShape(10.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                val density = androidx.compose.ui.platform.LocalDensity.current
                val painter = remember("icons/quickBoxIcon.svg", density) {
                    val stream = AppTheme::class.java.getResourceAsStream("/icons/quickBoxIcon.svg")
                    stream?.use { it.readAllBytes().decodeToSvgPainter(density) }
                        ?: androidx.compose.ui.graphics.painter.ColorPainter(Color.Transparent)
                }
                androidx.compose.foundation.Image(
                    painter = painter,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                    colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(Color.White)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))

            Box(
                modifier = Modifier.weight(1f).fillMaxHeight()
                    .background(AppTheme.inputBg, RoundedCornerShape(8.dp))
                    .border(1.dp, AppTheme.border, RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (state.searchQuery.isEmpty()) BasicText(
                    QuickBoxBundle.message("action.search.placeholder"),
                    style = TextStyle(color = Color.Gray)
                )
                BasicTextField(
                    value = state.searchQuery,
                    onValueChange = { onIntent(QuickBoxIntent.SearchQueryChanged(it)) },
                    textStyle = TextStyle(color = AppTheme.textPrimary),
                    cursorBrush = androidx.compose.ui.graphics.SolidColor(AppTheme.textPrimary),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            
            if (state.hasGitHubToken) {
                Box(
                    modifier = Modifier
                        .height(36.dp)
                        .background(Color(0xFF238636).copy(alpha = if (state.isSyncing) 0.6f else 1f), RoundedCornerShape(8.dp))
                        .clip(RoundedCornerShape(8.dp))
                        .let { if (state.isSyncing) it else it.clickable(onClick = { onIntent(QuickBoxIntent.SyncGists) }) }
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (state.isSyncing) {
                            org.jetbrains.jewel.ui.component.CircularProgressIndicator(
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        BasicText(
                            if (state.isSyncing) "Syncing..." else "Sync Gists",
                            style = TextStyle(color = Color.White, fontWeight = FontWeight.SemiBold)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
            }
            Box(
                modifier = Modifier
                    .height(36.dp)
                    .background(AppTheme.accent, RoundedCornerShape(8.dp))
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onAddClicked)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconCanvas("add", Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    BasicText(
                        QuickBoxBundle.message("action.add.new"),
                        style = TextStyle(color = Color.White, fontWeight = FontWeight.SemiBold)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                BasicText(
                    QuickBoxBundle.message("label.scope"),
                    style = TextStyle(color = AppTheme.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                )
                TabItem(QuickBoxBundle.message("tab.all"), "", state.scopeFilter == com.quickbox.presentation.ScopeFilter.ALL) {
                    onIntent(
                        QuickBoxIntent.ScopeFilterChanged(com.quickbox.presentation.ScopeFilter.ALL)
                    )
                }
                TabItem(QuickBoxBundle.message("tab.project"), "", state.scopeFilter == com.quickbox.presentation.ScopeFilter.PROJECT) {
                    onIntent(
                        QuickBoxIntent.ScopeFilterChanged(com.quickbox.presentation.ScopeFilter.PROJECT)
                    )
                }
                TabItem(QuickBoxBundle.message("tab.global"), "", state.scopeFilter == com.quickbox.presentation.ScopeFilter.GLOBAL) {
                    onIntent(
                        QuickBoxIntent.ScopeFilterChanged(com.quickbox.presentation.ScopeFilter.GLOBAL)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                BasicText(
                    QuickBoxBundle.message("label.sort"),
                    style = TextStyle(color = AppTheme.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                )
                TabItem(QuickBoxBundle.message("tab.recent"), "", state.sortFilter == com.quickbox.presentation.SortFilter.RECENT) {
                    onIntent(
                        QuickBoxIntent.SortFilterChanged(com.quickbox.presentation.SortFilter.RECENT)
                    )
                }
                TabItem(QuickBoxBundle.message("tab.oldest"), "", state.sortFilter == com.quickbox.presentation.SortFilter.OLDEST) {
                    onIntent(
                        QuickBoxIntent.SortFilterChanged(com.quickbox.presentation.SortFilter.OLDEST)
                    )
                }
                TabItem(QuickBoxBundle.message("tab.az"), "", state.sortFilter == com.quickbox.presentation.SortFilter.A_Z) {
                    onIntent(
                        QuickBoxIntent.SortFilterChanged(com.quickbox.presentation.SortFilter.A_Z)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            BasicText(
                "Type:",
                style = TextStyle(color = AppTheme.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            )
            TabItem("Local Snippets", "", state.typeFilter == com.quickbox.presentation.TypeFilter.SNIPPETS) {
                onIntent(QuickBoxIntent.TypeFilterChanged(com.quickbox.presentation.TypeFilter.SNIPPETS))
            }
            TabItem("Links", "", state.typeFilter == com.quickbox.presentation.TypeFilter.LINKS) {
                onIntent(QuickBoxIntent.TypeFilterChanged(com.quickbox.presentation.TypeFilter.LINKS))
            }
            TabItem("Gists", "", state.typeFilter == com.quickbox.presentation.TypeFilter.GISTS) {
                onIntent(QuickBoxIntent.TypeFilterChanged(com.quickbox.presentation.TypeFilter.GISTS))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (state.filteredItems.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (state.items.isEmpty()) {
                    BasicText(
                        QuickBoxBundle.message("msg.empty.state"),
                        style = TextStyle(color = AppTheme.textSecondary, fontSize = 14.sp)
                    )
                } else if (state.searchQuery.isNotEmpty()) {
                    BasicText(
                        QuickBoxBundle.message("msg.no.results", state.searchQuery),
                        style = TextStyle(color = AppTheme.textSecondary, fontSize = 14.sp)
                    )
                } else {
                    BasicText(
                        "No items match the selected filters.",
                        style = TextStyle(color = AppTheme.textSecondary, fontSize = 14.sp)
                    )
                }
            }
        } else {
            LazyVerticalStaggeredGrid(
                columns = StaggeredGridCells.Adaptive(300.dp),
                verticalItemSpacing = 16.dp,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(state.filteredItems, key = { it.id }) { item ->
                    var isVisible by remember { mutableStateOf(false) }
                    LaunchedEffect(item.id) { isVisible = true }

                    androidx.compose.animation.AnimatedVisibility(
                        visible = isVisible,
                        enter = androidx.compose.animation.fadeIn() + androidx.compose.animation.scaleIn(initialScale = 0.95f),
                        exit = androidx.compose.animation.fadeOut() + androidx.compose.animation.scaleOut(targetScale = 0.95f),
                        modifier = Modifier.fillMaxWidth() // Ensure it spans the cell width
                    ) {
                        when (item) {
                            is QuickItem.Snippet -> SnippetCard(item, onIntent, { onEditClicked(item) })
                            is QuickItem.Link -> LinkCard(item, onIntent, { onEditClicked(item) })
                        }
                    }
                }
            }
        }
    }
}

package com.quickbox.presentation

import com.quickbox.domain.ItemScope
import com.quickbox.domain.QuickItem

/**
 * Represents the single source of truth for the Compose UI.
 */
data class QuickBoxUiState(
    val items: List<QuickItem> = emptyList(),
    val searchQuery: String = "",
    val scopeFilter: ScopeFilter = ScopeFilter.ALL,
    val sortFilter: SortFilter = SortFilter.RECENT,
    val typeFilter: TypeFilter = TypeFilter.SNIPPETS,
    val isAdding: Boolean = false,
    val addType: AddType = AddType.SNIPPET,
    val hasGitHubToken: Boolean = false,
    val isSyncing: Boolean = false
) {
    val filteredItems: List<QuickItem>
        get() {
            var result = items
            if (scopeFilter != ScopeFilter.ALL) {
                val targetScope = if (scopeFilter == ScopeFilter.PROJECT) ItemScope.PROJECT else ItemScope.GLOBAL
                result = result.filter { it.scope == targetScope }
            }
            if (typeFilter != TypeFilter.ALL) {
                result = result.filter { item ->
                    when (typeFilter) {
                        TypeFilter.ALL -> true // Handled above, but compiler needs it for exhaustiveness if we don't use if
                        TypeFilter.GISTS -> item is QuickItem.Snippet && item.gistUrl != null
                        TypeFilter.SNIPPETS -> item is QuickItem.Snippet && item.gistUrl == null
                        TypeFilter.LINKS -> item is QuickItem.Link
                    }
                }
            }
            if (searchQuery.isNotBlank()) {
                val query = searchQuery.lowercase()
                result = result.filter { item ->
                    when (item) {
                        is QuickItem.Snippet -> item.code.lowercase().contains(query) || item.languageId.lowercase().contains(query)
                        is QuickItem.Link -> item.url.lowercase().contains(query) || (item.title?.lowercase()?.contains(query) == true)
                    }
                }
            }
            result = when (sortFilter) {
                SortFilter.RECENT -> result.sortedByDescending { it.timestamp }
                SortFilter.OLDEST -> result.sortedBy { it.timestamp }
                SortFilter.A_Z -> result.sortedBy { 
                    when(it) {
                        is QuickItem.Snippet -> it.code.take(10).lowercase()
                        is QuickItem.Link -> it.title?.lowercase() ?: it.url.lowercase()
                    }
                }
            }
            return result
        }
}

enum class AddType { SNIPPET, LINK }
enum class ScopeFilter { ALL, PROJECT, GLOBAL }
enum class SortFilter { RECENT, OLDEST, A_Z }
enum class TypeFilter { ALL, SNIPPETS, LINKS, GISTS }

/**
 * Represents all possible actions a user can take in the UI.
 */
sealed interface QuickBoxIntent {
    data class SearchQueryChanged(val query: String) : QuickBoxIntent
    data class ScopeFilterChanged(val filter: ScopeFilter) : QuickBoxIntent
    data class SortFilterChanged(val filter: SortFilter) : QuickBoxIntent
    data class TypeFilterChanged(val filter: TypeFilter) : QuickBoxIntent
    object ToggleAddMode : QuickBoxIntent
    data class AddTypeChanged(val type: AddType) : QuickBoxIntent
    data class SaveItem(val codeOrUrl: String, val language: String = "text", val scope: ItemScope = ItemScope.PROJECT, val saveToGist: Boolean = false) : QuickBoxIntent
    data class UpdateItem(val id: String, val type: AddType, val codeOrUrl: String, val language: String = "text") : QuickBoxIntent
    data class DeleteItem(val id: String) : QuickBoxIntent
    data class CopyItem(val text: String) : QuickBoxIntent
    data class OpenUrl(val url: String) : QuickBoxIntent
    object OpenSettings : QuickBoxIntent
    object SyncGists : QuickBoxIntent
}

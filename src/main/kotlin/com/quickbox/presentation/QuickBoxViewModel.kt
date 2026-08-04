package com.quickbox.presentation

import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import com.intellij.openapi.project.Project
import com.quickbox.domain.ItemScope
import com.quickbox.domain.QuickItem
import com.quickbox.state.QuickBoxGlobalState
import com.quickbox.state.QuickBoxState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection

/**
 * ViewModel that processes Intents and updates the single UI State.
 * Registered as an IntelliJ Project Service, leveraging the IDE's built-in DI container.
 */

@Service(Service.Level.PROJECT)
class QuickBoxViewModel(private val project: Project) {
    
    private val scope = CoroutineScope(kotlinx.coroutines.Dispatchers.Main)
    
    private val projectRepository = project.service<QuickBoxState>()
    private val globalRepository = service<QuickBoxGlobalState>()
    
    private val _state = MutableStateFlow(QuickBoxUiState())
    val state: StateFlow<QuickBoxUiState> = _state.asStateFlow()

    init {
        val token = service<com.quickbox.service.GistService>().getToken()
        _state.update { it.copy(hasGitHubToken = !token.isNullOrBlank()) }
        
        scope.launch {
            combine(projectRepository.items, globalRepository.items) { proj, glob ->
                (proj + glob).sortedByDescending { it.timestamp }
            }.collect { items ->
                _state.update { it.copy(items = items) }
            }
        }
        
        if (!token.isNullOrBlank()) {
            onIntent(QuickBoxIntent.SyncGists)
        }
    }

    private fun notifyUser(message: String) {
        NotificationGroupManager.getInstance()
            .getNotificationGroup("QuickBox Notifications")
            ?.createNotification(message, NotificationType.INFORMATION)
            ?.notify(project)
    }

    fun onIntent(intent: QuickBoxIntent) {
        when (intent) {
            is QuickBoxIntent.SearchQueryChanged -> _state.update { it.copy(searchQuery = intent.query) }
            is QuickBoxIntent.ScopeFilterChanged -> _state.update { it.copy(scopeFilter = intent.filter) }
            is QuickBoxIntent.SortFilterChanged -> _state.update { it.copy(sortFilter = intent.filter) }
            is QuickBoxIntent.TypeFilterChanged -> _state.update { it.copy(typeFilter = intent.filter) }
            is QuickBoxIntent.ToggleAddMode -> _state.update { it.copy(isAdding = !it.isAdding) }
            is QuickBoxIntent.AddTypeChanged -> _state.update { it.copy(addType = intent.type) }
            is QuickBoxIntent.SaveItem -> {
                val repo = if (intent.scope == ItemScope.PROJECT) projectRepository else globalRepository
                if (state.value.addType == AddType.SNIPPET) {
                    val id = repo.addSnippet(intent.codeOrUrl, intent.language)
                    if (intent.saveToGist) {
                        scope.launch {
                            val gistUrl = service<com.quickbox.service.GistService>().createGist("snippet.${intent.language}", intent.codeOrUrl, false)
                            if (gistUrl != null) {
                                repo.updateGistUrl(id, gistUrl)
                                notifyUser("Snippet uploaded to GitHub Gist")
                            } else {
                                notifyUser("Failed to upload snippet to GitHub Gist")
                            }
                        }
                    }
                } else {
                    repo.addLink(intent.codeOrUrl)
                }
                _state.update { it.copy(isAdding = false) }
                notifyUser("Successfully saved to QuickBox")
            }
            is QuickBoxIntent.UpdateItem -> {
                val item = state.value.items.find { it.id == intent.id }
                if (item != null) {
                    val repo = if (item.scope == ItemScope.PROJECT) projectRepository else globalRepository
                    if (intent.type == AddType.SNIPPET) {
                        repo.updateSnippet(intent.id, intent.codeOrUrl, intent.language)
                    } else {
                        repo.updateLink(intent.id, intent.codeOrUrl)
                    }
                    notifyUser("Successfully updated item")
                }
            }
            is QuickBoxIntent.DeleteItem -> {
                val item = state.value.items.find { it.id == intent.id }
                if (item is QuickItem.Snippet && item.gistUrl != null) {
                    scope.launch {
                        service<com.quickbox.service.GistService>().deleteGist(item.gistUrl)
                        notifyUser("Gist deleted from GitHub")
                    }
                }
                projectRepository.deleteItem(intent.id)
                globalRepository.deleteItem(intent.id)
                notifyUser("Item deleted from QuickBox")
            }
            is QuickBoxIntent.CopyItem -> {
                val selection = StringSelection(intent.text)
                Toolkit.getDefaultToolkit().systemClipboard.setContents(selection, selection)
                notifyUser("Copied to clipboard")
            }
            is QuickBoxIntent.OpenUrl -> {
                com.intellij.ide.BrowserUtil.browse(intent.url)
            }
            is QuickBoxIntent.OpenSettings -> {
                com.intellij.openapi.options.ShowSettingsUtil.getInstance().showSettingsDialog(project, com.quickbox.settings.QuickBoxSettingsConfigurable::class.java)
                val token = service<com.quickbox.service.GistService>().getToken()
                _state.update { it.copy(hasGitHubToken = !token.isNullOrBlank()) }
            }
            is QuickBoxIntent.SyncGists -> {
                if (state.value.isSyncing) return
                
                scope.launch {
                    _state.update { it.copy(isSyncing = true) }
                    notifyUser("Syncing gists from GitHub...")
                    try {
                        val gists = service<com.quickbox.service.GistService>().fetchAllGists()
                        globalRepository.syncGists(gists)
                        notifyUser("Successfully synced ${gists.size} gists!")
                    } catch (e: Exception) {
                        notifyUser("Failed to sync gists: ${e.message}")
                    } finally {
                        _state.update { it.copy(isSyncing = false) }
                    }
                }
            }
        }
    }
}

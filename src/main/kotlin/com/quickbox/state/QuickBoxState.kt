package com.quickbox.state

import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.project.Project
import com.quickbox.domain.QuickItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

import com.intellij.openapi.components.service
import com.quickbox.service.LinkMetadataService

@Service(Service.Level.PROJECT)
@State(name = "QuickBoxProjectState", storages = [Storage("QuickBoxState.xml")])
class QuickBoxState(private val project: Project) : PersistentStateComponent<QuickBoxState.MyState>, QuickBoxRepository {
    
    class MyState {
        var items: MutableList<StateItem> = mutableListOf()
    }
    
    class StateItem {
        var id: String = ""
        var timestamp: Long = 0
        var type: String = "" // "snippet" or "link"
        var code: String = ""
        var languageId: String = ""
        var url: String = ""
        var title: String = ""
        var autoTags: String = "" // comma separated
        var gistUrl: String = ""
    }

    private val _items = MutableStateFlow<List<QuickItem>>(emptyList())
    override val items: StateFlow<List<QuickItem>> = _items.asStateFlow()

    override fun getState(): MyState {
        val state = MyState()
        state.items = _items.value.map { item ->
            val stateItem = StateItem()
            stateItem.id = item.id
            stateItem.timestamp = item.timestamp
            stateItem.autoTags = item.autoTags.joinToString(",")
            when (item) {
                is QuickItem.Snippet -> {
                    stateItem.type = "snippet"
                    stateItem.code = item.code
                    stateItem.languageId = item.languageId
                    stateItem.gistUrl = item.gistUrl ?: ""
                }
                is QuickItem.Link -> {
                    stateItem.type = "link"
                    stateItem.url = item.url
                    stateItem.title = item.title ?: ""
                }
            }
            stateItem
        }.toMutableList()
        return state
    }

    override fun loadState(state: MyState) {
        val loadedItems = state.items.mapNotNull { stateItem ->
            val tags = if (stateItem.autoTags.isNotBlank()) stateItem.autoTags.split(",") else emptyList()
            when (stateItem.type) {
                "snippet" -> QuickItem.Snippet(
                    id = stateItem.id,
                    timestamp = stateItem.timestamp,
                    autoTags = tags,
                    scope = com.quickbox.domain.ItemScope.PROJECT,
                    code = stateItem.code,
                    languageId = stateItem.languageId,
                    gistUrl = stateItem.gistUrl.takeIf { it.isNotBlank() }
                )
                "link" -> QuickItem.Link(
                    id = stateItem.id,
                    timestamp = stateItem.timestamp,
                    autoTags = tags,
                    scope = com.quickbox.domain.ItemScope.PROJECT,
                    url = stateItem.url,
                    title = stateItem.title.takeIf { it.isNotBlank() }
                )
                else -> null
            }
        }
        _items.value = loadedItems
    }

    override fun addSnippet(code: String, languageId: String): String {
        val id = UUID.randomUUID().toString()
        val snippet = QuickItem.Snippet(
            id = id,
            timestamp = System.currentTimeMillis(),
            autoTags = listOf(languageId),
            scope = com.quickbox.domain.ItemScope.PROJECT,
            code = code,
            languageId = languageId,
            gistUrl = null
        )
        _items.value = listOf(snippet) + _items.value
        return id
    }

    override fun addLink(url: String) {
        val linkId = UUID.randomUUID().toString()
        val link = QuickItem.Link(
            id = linkId,
            timestamp = System.currentTimeMillis(),
            autoTags = listOf("link"),
            scope = com.quickbox.domain.ItemScope.PROJECT,
            url = url
        )
        _items.value = listOf(link) + _items.value

        // Delegate to metadata service
        com.intellij.openapi.components.service<LinkMetadataService>().fetchTitleAsync(url) { title ->
            updateLinkTitle(linkId, title)
        }
    }

    override fun updateSnippet(id: String, newCode: String, newLanguageId: String) {
        _items.value = _items.value.map { item ->
            if (item.id == id && item is QuickItem.Snippet) {
                item.copy(code = newCode, languageId = newLanguageId, autoTags = listOf(newLanguageId))
            } else item
        }
    }

    override fun updateLink(id: String, newUrl: String) {
        _items.value = _items.value.map { item ->
            if (item.id == id && item is QuickItem.Link) {
                item.copy(url = newUrl)
            } else item
        }
    }

    override fun updateLinkTitle(id: String, title: String) {
        _items.value = _items.value.map { item ->
            if (item.id == id && item is QuickItem.Link) {
                item.copy(title = title)
            } else item
        }
    }

    override fun updateGistUrl(id: String, gistUrl: String) {
        _items.value = _items.value.map { item ->
            if (item.id == id && item is QuickItem.Snippet) {
                item.copy(gistUrl = gistUrl)
            } else item
        }
    }

    override fun deleteItem(id: String) {
        _items.value = _items.value.filter { it.id != id }
    }

    override fun syncGists(gists: List<QuickItem.Snippet>) {
        // Gists are global, not project-specific.
    }
}

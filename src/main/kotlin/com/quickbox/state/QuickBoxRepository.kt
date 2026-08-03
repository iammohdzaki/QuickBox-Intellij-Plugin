package com.quickbox.state

import com.quickbox.domain.QuickItem
import kotlinx.coroutines.flow.StateFlow

interface QuickBoxRepository {
    val items: StateFlow<List<QuickItem>>
    
    fun addSnippet(code: String, languageId: String = "text")
    fun addLink(url: String)
    fun updateSnippet(id: String, newCode: String, newLanguageId: String)
    fun updateLink(id: String, newUrl: String)
    fun updateLinkTitle(id: String, title: String)
    fun deleteItem(id: String)
}

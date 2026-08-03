package com.quickbox.domain

enum class ItemScope { PROJECT, GLOBAL }

sealed class QuickItem {
    abstract val id: String
    abstract val timestamp: Long
    abstract val autoTags: List<String>
    abstract val scope: ItemScope

    data class Snippet(
        override val id: String, 
        override val timestamp: Long,
        override val autoTags: List<String>,
        override val scope: ItemScope,
        val code: String, 
        val languageId: String,
        val gistUrl: String? = null
    ) : QuickItem()

    data class Link(
        override val id: String, 
        override val timestamp: Long,
        override val autoTags: List<String>,
        override val scope: ItemScope,
        val url: String,
        val title: String? = null
    ) : QuickItem()
}

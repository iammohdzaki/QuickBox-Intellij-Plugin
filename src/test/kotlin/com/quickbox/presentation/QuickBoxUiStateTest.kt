package com.quickbox.presentation

import com.quickbox.domain.ItemScope
import com.quickbox.domain.QuickItem
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.UUID

class QuickBoxUiStateTest { // forced rebuild

    private val sampleItems = listOf(
        QuickItem.Snippet(
            id = UUID.randomUUID().toString(),
            code = "fun hello() {}",
            languageId = "kotlin",
            scope = ItemScope.PROJECT,
            timestamp = 1000L,
            autoTags = emptyList(),
            gistUrl = null
        ),
        QuickItem.Link(
            id = UUID.randomUUID().toString(),
            url = "https://github.com",
            title = "GitHub",
            scope = ItemScope.GLOBAL,
            timestamp = 2000L,
            autoTags = emptyList()
        ),
        QuickItem.Snippet(
            id = UUID.randomUUID().toString(),
            code = "print('hello')",
            languageId = "python",
            scope = ItemScope.PROJECT,
            timestamp = 3000L,
            autoTags = emptyList(),
            gistUrl = null
        )
    )

    @Test
    fun testScopeFiltering() {
        val state = QuickBoxUiState(
            items = sampleItems, 
            scopeFilter = ScopeFilter.PROJECT,
            typeFilter = TypeFilter.ALL
        )
        val filtered = state.filteredItems
        
        assertEquals("Should only return project items", 2, filtered.size)
        assert(filtered.all { it.scope == ItemScope.PROJECT })
    }

    @Test
    fun testSearchFiltering() {
        val state = QuickBoxUiState(
            items = sampleItems, 
            searchQuery = "github",
            typeFilter = TypeFilter.ALL
        )
        val filtered = state.filteredItems
        
        assertEquals("Should find the github link", 1, filtered.size)
        assertEquals("https://github.com", (filtered[0] as QuickItem.Link).url)
    }

    @Test
    fun testSortingRecent() {
        val state = QuickBoxUiState(
            items = sampleItems, 
            sortFilter = SortFilter.RECENT,
            typeFilter = TypeFilter.ALL
        )
        val filtered = state.filteredItems
        
        // 3000L, 2000L, 1000L
        assertEquals(3000L, filtered[0].timestamp)
        assertEquals(2000L, filtered[1].timestamp)
        assertEquals(1000L, filtered[2].timestamp)
    }

    @Test
    fun testSortingOldest() {
        val state = QuickBoxUiState(
            items = sampleItems, 
            sortFilter = SortFilter.OLDEST,
            typeFilter = TypeFilter.ALL
        )
        val filtered = state.filteredItems
        
        // 1000L, 2000L, 3000L
        assertEquals(1000L, filtered[0].timestamp)
        assertEquals(2000L, filtered[1].timestamp)
        assertEquals(3000L, filtered[2].timestamp)
    }
}

package com.quickbox.actions

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.components.service
import com.quickbox.state.QuickBoxState

class AddToQuickBoxAction : AnAction("Add to QuickBox", "Save selected text or link to QuickBox", null) {
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val editor = e.getData(CommonDataKeys.EDITOR) ?: return
        val selectedText = editor.selectionModel.selectedText

        if (selectedText != null && selectedText.isNotBlank()) {
            val state = project.service<QuickBoxState>()
            
            // Simple heuristic to check if it's a URL
            if (selectedText.trim().startsWith("http://") || selectedText.trim().startsWith("https://")) {
                state.addLink(selectedText.trim())
            } else {
                // If we could extract the file extension or language, we would pass it here
                val virtualFile = e.getData(CommonDataKeys.VIRTUAL_FILE)
                val languageId = virtualFile?.extension ?: "text"
                state.addSnippet(selectedText, languageId)
            }
        }
    }

    override fun update(e: AnActionEvent) {
        // Only enable if there is an editor and some text is selected
        val editor = e.getData(CommonDataKeys.EDITOR)
        val hasSelection = editor?.selectionModel?.hasSelection() ?: false
        e.presentation.isEnabledAndVisible = e.project != null && hasSelection
    }
}

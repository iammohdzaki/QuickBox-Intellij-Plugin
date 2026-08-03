package com.quickbox.actions

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.quickbox.ui.QuickBoxWindow

class ShowQuickBoxAction : AnAction("Open QuickBox", "Launch the QuickBox floating window", null) {
    
    // Keep a single instance per action so we don't spawn infinite windows
    private var window: QuickBoxWindow? = null

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        
        if (window == null) {
            window = QuickBoxWindow(project)
        }
        
        window?.show()
    }
}

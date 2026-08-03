package com.quickbox.settings

import com.intellij.openapi.components.service
import com.intellij.openapi.options.Configurable
import com.quickbox.service.GistService
import java.awt.BorderLayout
import java.awt.FlowLayout
import javax.swing.*

class QuickBoxSettingsConfigurable : Configurable {

    private var component: JPanel? = null
    private var tokenField: JPasswordField? = null

    override fun getDisplayName(): String = "QuickBox"

    override fun createComponent(): JComponent {
        val panel = JPanel(BorderLayout())
        
        val contentPanel = JPanel()
        contentPanel.layout = BoxLayout(contentPanel, BoxLayout.Y_AXIS)

        // Token Input
        val tokenPanel = JPanel(FlowLayout(FlowLayout.LEFT))
        tokenPanel.add(JLabel("GitHub Personal Access Token (with 'gist' scope):"))
        
        tokenField = JPasswordField(30)
        tokenPanel.add(tokenField)
        
        contentPanel.add(tokenPanel)
        
        // Instructions
        val instructionsPanel = JPanel(FlowLayout(FlowLayout.LEFT))
        val instructions = JLabel("<html><small>Provide a GitHub PAT to enable one-click Gist sync for your snippets.<br>This token is stored securely in your system keychain.</small></html>")
        instructionsPanel.add(instructions)
        contentPanel.add(instructionsPanel)

        // Action Link
        val linkPanel = JPanel(FlowLayout(FlowLayout.LEFT))
        val createTokenLink = com.intellij.ui.components.ActionLink("Create a new GitHub Token") {
            com.intellij.ide.BrowserUtil.browse("https://github.com/settings/tokens/new?scopes=gist&description=QuickBox+IntelliJ+Plugin")
        }
        linkPanel.add(createTokenLink)
        contentPanel.add(linkPanel)

        panel.add(contentPanel, BorderLayout.NORTH)
        
        component = panel
        
        // Load initial state
        val service = service<GistService>()
        tokenField?.text = service.getToken() ?: ""
        
        return panel
    }

    override fun isModified(): Boolean {
        val service = service<GistService>()
        val currentToken = service.getToken() ?: ""
        val newText = String(tokenField?.password ?: CharArray(0))
        return currentToken != newText
    }

    override fun apply() {
        val service = service<GistService>()
        service.setToken(String(tokenField?.password ?: CharArray(0)))
    }

    override fun reset() {
        val service = service<GistService>()
        tokenField?.text = service.getToken() ?: ""
    }

    override fun disposeUIResources() {
        component = null
        tokenField = null
    }
}

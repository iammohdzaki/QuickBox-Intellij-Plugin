package com.quickbox.ui

import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.WindowManager
import java.awt.Dimension
import javax.swing.JFrame

class QuickBoxWindow(project: Project) {
    private val frame = JFrame("QuickBox")

    init {
        val parentFrame = WindowManager.getInstance().getFrame(project)

        val panel = QuickBoxPanel(project)
        panel.preferredSize = Dimension(1000, 750)

        frame.contentPane = panel
        frame.pack()

        // Center it relative to the IDE window
        if (parentFrame != null) {
            frame.setLocationRelativeTo(parentFrame)
        } else {
            frame.setLocationRelativeTo(null)
        }

        try {
            val image = com.intellij.util.IconUtil.toImage(QuickBoxIcons.ActionIcon)
            frame.iconImage = image
        } catch (e: Exception) {
            // Ignore if icon rendering fails
        }

        // Optional: Hide the window when closed instead of destroying it completely
        frame.defaultCloseOperation = JFrame.HIDE_ON_CLOSE
    }

    fun show() {
        frame.isVisible = true
        frame.toFront()
    }
}

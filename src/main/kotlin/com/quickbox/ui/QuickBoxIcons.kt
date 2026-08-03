package com.quickbox.ui

import com.intellij.openapi.util.IconLoader

/**
 * Central registry for all QuickBox icons.
 * Icons are loaded lazily via [IconLoader.getIcon] using classpath-relative paths.
 */
object QuickBoxIcons {
    @JvmField
    val ActionIcon = IconLoader.getIcon("/icons/quickBoxIcon.svg", QuickBoxIcons::class.java)
}

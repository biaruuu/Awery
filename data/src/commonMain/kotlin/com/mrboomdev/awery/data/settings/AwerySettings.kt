@file:Suppress("ClassName")

package com.mrboomdev.awery.data.settings

import com.russhwolf.settings.ExperimentalSettingsApi
import com.russhwolf.settings.coroutines.getBooleanFlow
import com.russhwolf.settings.set
import kotlinx.coroutines.flow.Flow

private const val EXTENSION_IS_ENABLED_PREFIX = "ext_enabled_"

/**
 * Value of [AwerySettings.primaryColor] which selects the monochrome palette.
 * Non-negative values are seed colors, other negative values mean Material You.
 */
const val PRIMARY_COLOR_MONOCHROME = -2L

/**
 * Application settings.
 */
object AwerySettings {
    @OptIn(ExperimentalSettingsApi::class)
	fun observeIsExtensionEnabled(id: String): Flow<Boolean> {
        return settings.getBooleanFlow(EXTENSION_IS_ENABLED_PREFIX + id, true)
    }

    fun isExtensionEnabled(id: String): Boolean {
        return settings.getBoolean(EXTENSION_IS_ENABLED_PREFIX + id, true)
    }
    
    fun setExtensionEnabled(id: String, isEnabled: Boolean) {
        settings[EXTENSION_IS_ENABLED_PREFIX + id] = isEnabled
    }
    
    val aweryServerInstance by setting("http://awery.mrboomdev.ru:80")
    val aweryServerToken by setting("")
    val mediaHistory by setting(true)
    val hideBookmarks by setting(false)
    val hideBookmarksFromLists by setting(emptyList<String>())
    val darkTheme by setting(DarkTheme.ON)
    val primaryColor by setting(PRIMARY_COLOR_MONOCHROME)
    
    /**
     * Base urls of the user's streaming servers (Anivexa API instances).
     * Nothing is preconfigured; users add their own.
     */
    val streamingServers by setting(emptyList<String>())
    val amoledTheme by setting(false)
    val libraryStyle by setting(LibraryStyle.TABBED)
    val adultContent by setting(AdultContent.HIDE)
    val defaultPlayerFitMode by setting(PlayerFitMode.FIT)
    val playerDoubleTapSeek by setting(15)
    val mainDefaultTab by setting(MainTab.HOME)
    val libraryDefaultTab by setting(-1L)
    val showIds by setting(false)
    val username by setting("")
    val expandRepositoriesList by setting(true)
    val showNavigationLabels by setting(NavigationLabels.SHOW)

    /**
     * From 0 to 100
     */
    val wallpaperOpacity by setting(50)
    
    val introDidWelcome by setting(false)
    val introDidTheme by setting(false)
    
    enum class NavigationLabels {
        SHOW, ACTIVE, HIDE
    }

    enum class MainTab {
        HOME, SEARCH, NOTIFICATIONS, LIBRARY
    }

    enum class DarkTheme {
        AUTO, ON, OFF
    }

    enum class PlayerFitMode {
        FIT, FILL, CROP
    }
    
    enum class AdultContent {
        SHOW, HIDE, ONLY/*, STRICT*/
    }
    
    enum class LibraryStyle {
        TABBED,
        COLUMN
    }
}
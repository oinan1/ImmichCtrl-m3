package com.oinanleo.immichctrl.m3.ui.nav

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavHostController

/** One place that knows where things open. */
class Navigator(val nav: NavHostController) {

    fun navigate(route: Any) {
        android.util.Log.d("NavBug", "navigate route=$route current=${nav.currentDestination?.route}")
        nav.navigate(route) { launchSingleTop = true }
    }

    /**
     * Back from a pushed screen. Ignored while a navigation is still running (a second tap, or Space on a still-focused
     * back button, arrives while the previous screen animates out) and on the root screen: popping the root left an
     * empty NavHost (a blank tab under the bar).
     */
    fun back() {
        val hasPrev = nav.previousBackStackEntry != null
        val state = nav.currentBackStackEntry?.lifecycle?.currentState
        android.util.Log.d("NavBug", "back hasPrev=$hasPrev state=$state")
        if (hasPrev) nav.popBackStack()
    }

    companion object {
        /** Whether Back may pop: there is a screen under this one, and this one has finished arriving. */
        fun shouldPop(hasPrevious: Boolean, currentResumed: Boolean): Boolean = hasPrevious && currentResumed
    }

    fun album(id: String?) {
        if (!id.isNullOrBlank()) navigate(AlbumRoute(id))
    }

    fun person(id: String?) {
        if (!id.isNullOrBlank()) navigate(PersonRoute(id))
    }
}

val LocalNavigator = staticCompositionLocalOf<Navigator> { error("No navigator") }

/** Screens set this while they show their own bottom bar (selection actions) in place of the tabs. */
val LocalHideTabs = staticCompositionLocalOf<MutableState<Boolean>> { mutableStateOf(false) }

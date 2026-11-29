package com.navarro.showcase.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.navarro.showcase.ui.showdetail.ShowDetailRoute
import com.navarro.showcase.ui.showlist.ShowListRoute

@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = ShowListDestination,
        modifier = modifier,
    ) {
        composable<ShowListDestination> { entry ->
            ShowListRoute(
                onShowClick = { show ->
                    if (entry.isResumed()) {
                        navController.navigate(ShowDetailDestination(show.id))
                    }
                },
            )
        }

        composable<ShowDetailDestination> { entry ->
            ShowDetailRoute(
                onBack = {
                    if (entry.isResumed()) {
                        navController.popBackStack()
                    }
                },
            )
        }
    }
}

private fun NavBackStackEntry.isResumed(): Boolean =
    lifecycle.currentState == Lifecycle.State.RESUMED

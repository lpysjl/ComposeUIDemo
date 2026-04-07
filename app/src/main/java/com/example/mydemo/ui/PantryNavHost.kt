package com.example.mydemo.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable 
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mydemo.ui.form.ItemFormScreen
import com.example.mydemo.ui.list.ItemListScreen
import com.example.mydemo.ui.settings.SettingsScreen

object Routes {
    const val LIST = "list"
    const val SETTINGS = "settings"
    const val FORM = "form"
    const val FORM_ARG_ID = "itemId"
    fun form(itemId: Long = 0L) = "$FORM?$FORM_ARG_ID=$itemId"
}

@Composable
fun PantryNavHost() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = Routes.LIST) {
        composable(Routes.LIST) {
            ItemListScreen(
                onAdd = { nav.navigate(Routes.form(0L)) },
                onEdit = { id -> nav.navigate(Routes.form(id)) },
                onSettings = { nav.navigate(Routes.SETTINGS) },
            )
        }
        composable(
            route = "${Routes.FORM}?${Routes.FORM_ARG_ID}={${Routes.FORM_ARG_ID}}",
            arguments = listOf(
                navArgument(Routes.FORM_ARG_ID) {
                    type = NavType.LongType
                    defaultValue = 0L
                }
            ),
        ) { entry ->
            val id = entry.arguments?.getLong(Routes.FORM_ARG_ID) ?: 0L
            ItemFormScreen(itemId = id, onBack = { nav.popBackStack() })
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(onBack = { nav.popBackStack() })
        }
    }
}

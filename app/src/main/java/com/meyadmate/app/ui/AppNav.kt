package com.meyadmate.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.meyadmate.app.R
import com.meyadmate.app.data.ItemType

private data class Tab(val route: String, val label: Int, val icon: ImageVector)

@Composable
fun AppNav(openItem: MutableState<Long?>) {
    val nav = rememberNavController()
    val vm: MeyadViewModel = viewModel()
    val route = nav.currentBackStackEntryAsState().value?.destination?.route
    val tabs = listOf(
        Tab("home", R.string.nav_home, Icons.Outlined.Home),
        Tab("expiry", R.string.nav_expiry, Icons.Outlined.Schedule),
        Tab("warranty", R.string.nav_warranty, Icons.Outlined.VerifiedUser),
        Tab("settings", R.string.nav_settings, Icons.Outlined.Tune),
    )

    // Notification tap -> open that item's details
    LaunchedEffect(openItem.value) {
        openItem.value?.let { nav.navigate("details/$it"); openItem.value = null }
    }

    Scaffold(
        bottomBar = {
            if (tabs.any { it.route == route }) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = route == tab.route,
                            onClick = {
                                nav.navigate(tab.route) {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, null) },
                            label = { Text(stringResource(tab.label)) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(nav, startDestination = "home", modifier = Modifier.padding(padding)) {
            composable("home") {
                HomeScreen(vm, onAdd = { nav.navigate("add/$it") }, onOpen = { nav.navigate("details/$it") })
            }
            composable("expiry") {
                ItemListScreen(vm, ItemType.EXPIRY, onAdd = { nav.navigate("add/${ItemType.EXPIRY}") }, onOpen = { nav.navigate("details/$it") })
            }
            composable("warranty") {
                ItemListScreen(vm, ItemType.WARRANTY, onAdd = { nav.navigate("add/${ItemType.WARRANTY}") }, onOpen = { nav.navigate("details/$it") })
            }
            composable("settings") { SettingsScreen(vm) }
            composable(
                "add/{type}?id={id}",
                arguments = listOf(
                    navArgument("type") { type = NavType.StringType },
                    navArgument("id") { type = NavType.LongType; defaultValue = -1L },
                ),
            ) { entry ->
                AddEditScreen(
                    vm,
                    initialType = entry.arguments!!.getString("type")!!,
                    itemId = entry.arguments!!.getLong("id"),
                    onClose = { nav.popBackStack() },
                )
            }
            composable("details/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                DetailsScreen(
                    vm, entry.arguments!!.getLong("id"),
                    onBack = { nav.popBackStack() },
                    onEdit = { type, id -> nav.navigate("add/$type?id=$id") },
                )
            }
        }
    }
}

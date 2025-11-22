package com.doar.app.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.doar.app.navigator.AppNavigator
import com.doar.app.navigator.Screen
import com.doar.app.ui.theme.DoaappTheme

data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(
        route = Screen.FindNearbyOffers.route,
        label = "Início",
        icon = Icons.Outlined.Home
    ),
    BottomNavItem(
        route = Screen.Requests.route,
        label = "Solicitações",
        icon = Icons.Outlined.Handshake
    ),
    BottomNavItem(
        route = Screen.MyOffers.route,
        label = "Minhas Doações",
        icon = Icons.Outlined.Inventory2
    )
)

@Composable
fun BottomNav(
    navigator: AppNavigator,
    navController: NavHostController
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.background,
    ) {
        bottomNavItems.forEach { item ->
            val selected = currentRoute?.startsWith(item.route) == true

            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = LocalContentColor.current
                    )
                },
                label = {
                    Text(text = item.label, fontSize = 12.sp)
                },
                selected = selected,
                onClick = {
                    if (!selected) {
                        navigator.navigateTo(item.route)
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.secondary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    unselectedTextColor = MaterialTheme.colorScheme.secondary,
                    indicatorColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BottomNavPreview() {
    val navController = rememberNavController()
    val navigator = AppNavigator()

    DoaappTheme {
        BottomNav(
            navigator = navigator,
            navController = navController
        )
    }
}
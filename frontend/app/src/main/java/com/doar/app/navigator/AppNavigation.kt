package com.doar.app.navigator

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.doar.app.network.WebSocketService
import com.doar.app.route.CreateAccountRoute
import com.doar.app.route.FindNearbyOffersRoute
import com.doar.app.route.CreateOfferRoute
import com.doar.app.route.EditOfferRoute
import com.doar.app.route.ForgotPasswordRoute
import com.doar.app.route.LoginRoute
import com.doar.app.route.MapPickerRoute
import com.doar.app.route.MapRadiusRoute
import com.doar.app.route.MyOffersRoute
import com.doar.app.route.OFFER_ID_KEY
import com.doar.app.route.OFFER_NAME_KEY
import com.doar.app.route.OfferChatRoute
import com.doar.app.route.OfferDetailRoute
import com.doar.app.route.ProfileRoute
import com.doar.app.route.RequestsRoute
import com.doar.app.route.ResetPasswordRoute
import com.doar.app.route.VerificationRoute
import com.doar.app.screen.RootAppScaffold
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class NavigatorViewModel @Inject constructor(
    val navigator: AppNavigator,
    webSocketService: WebSocketService
) : ViewModel()

@Composable
fun AppNavigation(
    navigatorViewModel: NavigatorViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val navigator = navigatorViewModel.navigator

    LaunchedEffect(navController, navigator) {
        navigator.commands.collect { command ->
            when (command) {
                is NavigationCommand.NavigateUp -> {
                    navController.navigateUp()
                }
                is NavigationCommand.NavigateTo -> {
                    navController.navigate(command.route, command.options)
                }
            }
        }
    }


    RootAppScaffold {
        NavHost(
            navController = navController,
            startDestination = Screen.FindNearbyOffers.route
        ) {
            composable(Screen.Login.route) { LoginRoute() }
            composable(Screen.Profile.route) {
                ProfileRoute()
            }
            composable(Screen.ForgotPassword.route) {
                ForgotPasswordRoute()
            }
            composable(
                route = Screen.ResetPassword.route,
                arguments = listOf(navArgument("identifier") { type = NavType.StringType })
            ) {
                ResetPasswordRoute()
            }
            composable(Screen.CreateAccount.route) { CreateAccountRoute() }
            composable(
                route = Screen.Verification.route,
                arguments = listOf(navArgument("login") { type = NavType.StringType })
            ) {
                VerificationRoute()
            }
            composable(route = Screen.FindNearbyOffers.route) {
                FindNearbyOffersRoute(navigator = navigator, navController = navController)
            }

            composable(route = Screen.CreateOffer.route) {
                CreateOfferRoute(navController = navController)
            }
            composable(
                route = Screen.MapPicker.route,
                arguments = listOf(
                    navArgument("lat") {
                        type = NavType.FloatType
                        defaultValue = -1f
                    },
                    navArgument("lon") {
                        type = NavType.FloatType
                        defaultValue = -1f
                    }
                )
            ) { backStackEntry ->
                val arguments = requireNotNull(backStackEntry.arguments)
                val lat = arguments.getFloat("lat")
                val lon = arguments.getFloat("lon")

                MapPickerRoute(
                    navController = navController,
                    lat = lat,
                    lon = lon
                )
            }
            composable(
                route = Screen.OfferDetail.route,
                arguments = listOf(
                    navArgument("offerId") {
                        type = NavType.StringType
                    },
                    navArgument("userLat") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    },
                    navArgument("userLon") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) {
                OfferDetailRoute(navigator = navigator)
            }
            composable(
                route = Screen.MapRadius.route,
                arguments = listOf(
                    navArgument("lat") { type = NavType.FloatType },
                    navArgument("lon") { type = NavType.FloatType },
                    navArgument("radius") { type = NavType.IntType }
                )
            ) { backStackEntry ->
                val arguments = requireNotNull(backStackEntry.arguments)
                val lat = arguments.getFloat("lat")
                val lon = arguments.getFloat("lon")
                val radius = arguments.getInt("radius")
                MapRadiusRoute(
                    navController = navController,
                    lat = lat,
                    lon = lon,
                    radius = radius
                )
            }
            composable(route = Screen.MyOffers.route) {
                MyOffersRoute(
                    navigator = navigator,
                    navController = navController
                )
            }
            composable(
                route = Screen.EditOffer.route,
                arguments = listOf(navArgument("offerId") { type = NavType.StringType })
            ) { backStackEntry ->
                val arguments = requireNotNull(backStackEntry.arguments)
                val offerId = arguments.getString("offerId") ?: ""
                EditOfferRoute(
                    offerId = offerId,
                    navigator = navigator,
                    navController = navController
                )
            }
            composable(route = Screen.Requests.route) {
                RequestsRoute(
                    navigator = navigator,
                    navController = navController
                )
            }
            composable(
                route = Screen.OfferChat.route,
                arguments = listOf(
                    navArgument(OFFER_ID_KEY) { type = NavType.StringType },
                    navArgument(OFFER_NAME_KEY) { type = NavType.StringType }
                )
            ) {
                OfferChatRoute(
                    navController = navController
                )
            }
        }
    }
}
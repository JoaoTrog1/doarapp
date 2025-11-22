package com.doar.app.navigator

import com.doar.app.route.OFFER_ID_KEY
import com.doar.app.route.OFFER_NAME_KEY

sealed class Screen(val route: String) {
    object Splash : Screen("splash_screen")
    object Login : Screen("login_screen")
    object Profile : Screen("profile_screen")
    object ForgotPassword : Screen("forgot_password")
    object ResetPassword : Screen("reset_password/{identifier}") {
        fun createRoute(identifier: String) = "reset_password/$identifier"
    }
    object CreateAccount : Screen("create_account")
    object FindNearbyOffers : Screen("find_nearby_offers_screen")
    object OfferRegistration : Screen("offer_registration_screen")
    object Verification : Screen("verification_screen/{login}") {
        fun createRoute(login: String) = "verification_screen/$login"
    }
    object CreateOffer : Screen("create_offer_screen")
    object MapPicker : Screen("map_picker_screen?lat={lat}&lon={lon}") {
        fun createRoute(lat: Float?, lon: Float?): String {
            return if (lat != null && lon != null) {
                "map_picker_screen?lat=$lat&lon=$lon"
            } else {
                "map_picker_screen"
            }
        }
    }
    object OfferDetail : Screen("offer_detail/{offerId}?userLat={userLat}&userLon={userLon}") {
        fun createRoute(offerId: String, userLat: Double?, userLon: Double?): String {
            var route = "offer_detail/$offerId"
            if (userLat != null && userLon != null) {
                route += "?userLat=$userLat&userLon=$userLon"
            }
            return route
        }
    }
    object MapRadius : Screen("map_radius_screen?lat={lat}&lon={lon}&radius={radius}") {
        fun createRoute(lat: Double, lon: Double, radius: Int) = "map_radius_screen?lat=$lat&lon=$lon&radius=$radius"
    }
    object MyOffers : Screen("my_offers_screen")
    object Requests : Screen("requests_screen")

    object OfferChat : Screen("offer_chat/{$OFFER_ID_KEY}/{$OFFER_NAME_KEY}") {
        fun createRoute(offerId: String, offerName: String) = "offer_chat/$offerId/$offerName"
    }
    object EditOffer : Screen("edit_offer_screen/{offerId}") {
        fun createRoute(offerId: String): String = "edit_offer_screen/$offerId"
    }
}
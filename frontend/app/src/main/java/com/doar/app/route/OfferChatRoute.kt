package com.doar.app.route

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.doar.app.screen.OfferChatScreen
import com.doar.app.viewmodel.OfferChatViewModel

const val OFFER_ID_KEY = "offerId"
const val OFFER_NAME_KEY = "offerName"
@Composable
fun OfferChatRoute(
    navController: NavHostController,
    viewModel: OfferChatViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    OfferChatScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onNavigateBack = { navController.popBackStack() }
    )
}
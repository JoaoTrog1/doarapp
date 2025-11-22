package com.doar.app.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.doar.app.R
import com.doar.app.components.BottomNav
import com.doar.app.components.CustomText
import com.doar.app.components.Header
import com.doar.app.components.LoginAlertBanner
import com.doar.app.components.MinimalOfferWithStatus
import com.doar.app.navigator.AppNavigator
import com.doar.app.ui.theme.Dimens
import com.doar.app.ui.theme.DoaappTheme
import com.doar.app.viewmodel.RequestsEvent
import com.doar.app.viewmodel.RequestsScreenState
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import kotlinx.coroutines.flow.filter

@Composable
fun RequestsScreen(
    state: RequestsScreenState,
    onEvent: (RequestsEvent) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToOfferChat: (offerId: String, offerName: String) -> Unit,
    navigator: AppNavigator,
    navController: NavHostController
) {

    var selectedTabIndex by remember { mutableStateOf(0) }

    val isInitialLoading = if (selectedTabIndex == 0) {
        state.isReceivedLoading && state.receivedRequests.isEmpty()
    } else {
        state.isMadeLoading && state.madeRequests.isEmpty()
    }

    val isRefreshingState = (state.isReceivedLoading || state.isMadeLoading) && !isInitialLoading
    val swipeRefreshState = rememberSwipeRefreshState(isRefreshing = isRefreshingState)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.primary,
        topBar = {
            Header(
                title = stringResource(id = R.string.REQUESTS_TITLE),
                startIcon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(id = R.string.BACK),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                },
                onStartIconClick = onNavigateBack
            )
        },
        bottomBar = {
            Column {
                if (!state.isUserLoggedIn) {
                    LoginAlertBanner(onLoginClick = onNavigateToLogin)
                }
                Divider(color = MaterialTheme.colorScheme.tertiary, thickness = 1.dp)
                BottomNav(
                    navigator = navigator,
                    navController = navController
                )
            }
        },
    ) { innerPadding ->
        SwipeRefresh(
            state = swipeRefreshState,
            onRefresh = { onEvent(RequestsEvent.Refresh) },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(
                        RoundedCornerShape(
                            topStart = Dimens.CornerRadiusExtraLarge,
                            topEnd = Dimens.CornerRadiusExtraLarge
                        )
                    )
                    .background(MaterialTheme.colorScheme.background)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                val selectedColor = MaterialTheme.colorScheme.primary
                val selectedTextColor = MaterialTheme.colorScheme.onPrimary
                val unselectedColor = MaterialTheme.colorScheme.background
                val unselectedTextColor = MaterialTheme.colorScheme.onBackground

                OutlinedButton(
                    onClick = { selectedTabIndex = 0 },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (selectedTabIndex == 0) selectedColor else unselectedColor,
                        contentColor = if (selectedTabIndex == 0) selectedTextColor else unselectedTextColor
                    ),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (selectedTabIndex == 0) selectedColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    )
                ) {
                    Text(
                        text = "Recebidas",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selectedTabIndex == 0) FontWeight.Bold else FontWeight.Normal
                    )
                }

                OutlinedButton(
                    onClick = { selectedTabIndex = 1 },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (selectedTabIndex == 1) selectedColor else unselectedColor,
                        contentColor = if (selectedTabIndex == 1) selectedTextColor else unselectedTextColor
                    ),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (selectedTabIndex == 1) selectedColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    )
                ) {
                    Text(
                        text = "Realizadas",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selectedTabIndex == 1) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
                if (isInitialLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                when (selectedTabIndex) {
                    0 -> ReceivedRequestsList(state, onEvent, onNavigateToOfferChat)
                    1 -> MadeRequestsList(state, onEvent, onNavigateToOfferChat)
                }
            }
        }
    }
}
}



@Composable
private fun ReceivedRequestsList(
    state: RequestsScreenState,
    onEvent: (RequestsEvent) -> Unit,
    onNavigateToOfferChat: (offerId: String, offerName: String) -> Unit
) {
    val listState = rememberLazyListState()

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(
            start = Dimens.PaddingMedium,
            end = Dimens.PaddingMedium,
            bottom = Dimens.PaddingMedium,
            top = Dimens.PaddingMedium
        )
    ) {
        if (state.receivedRequests.isEmpty() && !state.isReceivedLoading) {
            item {
                CustomText(
                    "Nenhuma solicitação recebida encontrada.",
                    MaterialTheme.colorScheme.secondary
                )
            }
        }

        items(state.receivedRequests, key = { it.id }) { request ->
            MinimalOfferWithStatus(
                name = request.offer.name,
                category = request.offer.offerCategory,
                status = request.status,
                userName = request.requester.name,
                isActionLoading = state.isActionLoading,
                onClick = { onNavigateToOfferChat(request.id, request.offer.name) },
                onAccept = { onEvent(RequestsEvent.AcceptRequest(request.offer.id, request.id)) },
                onReject = { onEvent(RequestsEvent.RejectRequest(request.offer.id, request.id)) }
            )
        }

        if (state.isReceivedLoading && state.receivedPage > 0) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }

    LaunchedEffect(listState) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .filter { lastIndex ->
                if (lastIndex == null) return@filter false
                val totalItems = listState.layoutInfo.totalItemsCount
                val buffer = 3
                (lastIndex >= totalItems - 1 - buffer)
            }
            .collect {
                if (!state.isReceivedLoading && state.receivedPage < state.receivedTotalPages - 1) {
                    onEvent(RequestsEvent.LoadReceivedPage(state.receivedPage + 1))
                }
            }
    }
}

@Composable
private fun MadeRequestsList(
    state: RequestsScreenState,
    onEvent: (RequestsEvent) -> Unit,
    onNavigateToOfferChat: (offerId: String, offerName: String) -> Unit
) {
    val listState = rememberLazyListState()

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(
            start = Dimens.PaddingMedium,
            end = Dimens.PaddingMedium,
            bottom = Dimens.PaddingMedium,
            top = Dimens.PaddingMedium
        )
    ) {
        if (state.madeRequests.isEmpty() && !state.isMadeLoading) {
            item {
                CustomText(
                    "Nenhuma solicitação realizada encontrada.",
                    MaterialTheme.colorScheme.secondary
                )
            }
        }

        items(state.madeRequests, key = { it.id }) { request ->
            MinimalOfferWithStatus(
                name = request.offer.name,
                category = request.offer.offerCategory,
                status = request.status,
                userName = request.owner.name,
                isActionLoading = state.isActionLoading,
                onClick = { onNavigateToOfferChat(request.id, request.offer.name) },
                onAccept = {},
                onReject = { onEvent(RequestsEvent.CancelRequest(request.offer.id, request.id)) },
                isMade = true
            )
        }

        if (state.isMadeLoading && state.madePage > 0) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }

    LaunchedEffect(listState) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .filter { lastIndex ->
                if (lastIndex == null) return@filter false
                val totalItems = listState.layoutInfo.totalItemsCount
                val buffer = 3
                (lastIndex >= totalItems - 1 - buffer)
            }
            .collect {
                if (!state.isMadeLoading && state.madePage < state.madeTotalPages - 1) {
                    onEvent(RequestsEvent.LoadMadePage(state.madePage + 1))
                }
            }
    }
}

@Preview(name = "Default Requests", showBackground = true)
@Composable
fun RequestsScreenDefaultPreview() {
    DoaappTheme {
        RequestsScreen(
            state = RequestsScreenState(),
            onEvent = {},
            onNavigateBack = {},
            onNavigateToLogin = {},
            navigator = AppNavigator(),
            navController = rememberNavController(),
            onNavigateToOfferChat = { _, _ -> }
        )
    }
}
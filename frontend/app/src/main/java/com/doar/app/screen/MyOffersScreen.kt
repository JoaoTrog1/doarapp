package com.doar.app.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.doar.app.R
import com.doar.app.components.BottomNav
import com.doar.app.components.CustomText
import com.doar.app.components.Header
import com.doar.app.components.LoginAlertBanner
import com.doar.app.components.MinimalOffer
import com.doar.app.components.Subtitle
import com.doar.app.navigator.AppNavigator
import com.doar.app.ui.theme.Dimens
import com.doar.app.ui.theme.DoaappTheme
import com.doar.app.viewmodel.MyOffersEvent
import com.doar.app.viewmodel.MyOffersScreenState
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlin.math.exp

@Composable
fun MyOffersScreen(
    state: MyOffersScreenState,
    onEvent: (MyOffersEvent) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToLogin: () -> Unit,

    navigator: AppNavigator,
    navController: NavHostController
) {
    val listState = rememberLazyListState()
    val isInitialLoading = state.isLoading && state.offers.isEmpty()
    val swipeRefreshState = rememberSwipeRefreshState(
        isRefreshing = state.isLoading && !isInitialLoading
    )

    LaunchedEffect(listState, state.offers.size) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .distinctUntilChanged()
            .collect { index ->
                val totalItems = state.offers.size
                if (
                    index != null &&
                    index >= totalItems - 2 &&
                    !state.isLoading &&
                    totalItems > 0 &&
                    state.page < state.totalPages - 1
                ) {
                    onEvent(MyOffersEvent.LoadNextPage)
                }
            }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.primary,
        topBar = {
            Header(
                title = stringResource(id = R.string.MY_OFFERS_TITLE),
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
            onRefresh = { onEvent(MyOffersEvent.Refresh) },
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
                if (isInitialLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(Dimens.PaddingMedium),
                        contentPadding = PaddingValues(
                            start = Dimens.PaddingMedium,
                            end = Dimens.PaddingMedium,
                            bottom = Dimens.PaddingMedium,
                            top = Dimens.PaddingMedium
                        )
                    ) {
                        item {
                            Subtitle(stringResource(R.string.MY_OFFERS_DESCRIPTION))
                        }

                        if (state.offers.isEmpty() && !state.isLoading) {
                            item {
                                CustomText(
                                    "Nenhuma doação ou serviço encontrada.",
                                    MaterialTheme.colorScheme.secondary
                                )
                            }
                        } else {
                            items(state.offers, key = { it.id }) { offer ->
                                MinimalOffer(
                                    name = offer.name,
                                    category = offer.offerCategory,
                                    offerStatus = offer.offerStatus,
                                    onEditClick = {
                                        onEvent(MyOffersEvent.OnEditOfferClick(offer.id))
                                    },
                                    onDeleteClick = {
                                        onEvent(MyOffersEvent.OnDeleteOfferClick(offer.id))
                                    }
                                )
                            }

                            if (state.isLoading && state.page > 0) {
                                item {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 16.dp),
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        CircularProgressIndicator()
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Default My Offers", showBackground = true)
@Composable
fun MyOffersScreenDefaultPreview() {
    DoaappTheme {
        MyOffersScreen(
            state = MyOffersScreenState(),
            onEvent = {},
            onNavigateBack = {},
            onNavigateToLogin = {},
            navigator = AppNavigator(),
            navController = rememberNavController()
        )
    }
}

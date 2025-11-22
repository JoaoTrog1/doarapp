package com.doar.app.screen

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.outlined.Message
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.doar.app.R
import com.doar.app.components.AppButton
import com.doar.app.components.CustomMessage
import com.doar.app.components.ExpandableText
import com.doar.app.components.FullScreenImageViewer
import com.doar.app.components.InfoCard
import com.doar.app.components.MessageType
import com.doar.app.components.StaticMapView
import com.doar.app.model.OfferCategory
import com.doar.app.ui.theme.Dimens
import com.doar.app.util.AppMessageManager
import com.doar.app.util.formatDistance
import com.doar.app.viewmodel.OfferDetailEvent
import com.doar.app.viewmodel.OfferDetailState
import org.osmdroid.util.GeoPoint

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfferDetailScreen(
    state: OfferDetailState,
    onEvent: (OfferDetailEvent) -> Unit,
    onNavigateBack: () -> Unit
) {
    var selectedImageIndex by remember { mutableStateOf<Int?>(null) }
    val context = LocalContext.current
    LaunchedEffect(state.requestSuccess, state.requestApiError) {
        if (state.requestSuccess) {
            AppMessageManager.showMessage(CustomMessage(context.getString(R.string.REQUEST_SUCCESS_MESSAGE), MessageType.SUCCESS))
            onEvent(OfferDetailEvent.OnFeedbackMessageShown)
        }
    }



    if (selectedImageIndex != null && state.offer?.images != null) {
        val imageUrls = state.offer.images.map { it.url }
        if (imageUrls.isNotEmpty()) {
            FullScreenImageViewer(
                imageUrls = imageUrls,
                initialPage = selectedImageIndex!!,
                onDismiss = { selectedImageIndex = null }
            )
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (state.offer != null) {
                AppButton(
                    text = stringResource(id = R.string.REQUEST),
                    modifier = Modifier
                        .padding(
                            start = Dimens.PaddingLarge,
                            end = Dimens.PaddingLarge,
                            bottom = Dimens.PaddingMedium
                        )
                        .navigationBarsPadding(),
                    onClick = { onEvent(OfferDetailEvent.OnRequestClicked) },
                    isLoading = state.isRequesting,
                    icon = Icons.Outlined.Message
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            when {
                state.isLoading -> { CircularProgressIndicator(modifier = Modifier.align(Alignment.Center)) }
                state.apiError != null -> { }
                state.offer != null -> {
                    val offer = state.offer
                    val offerLocation = GeoPoint(offer.latitude, offer.longitude)
                    val categoryTitle = OfferCategory.fromApiKey(offer.offerCategory)?.let { category ->
                        stringResource(id = category.titleResId)
                    } ?: offer.offerCategory

                    Column(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(300.dp)
                        ) {
                            StaticMapView(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(Dimens.CornerRadiusLarge)),
                                center = offerLocation,
                                circleRadiusInMeters = 400.0
                            )

                            Text(
                                text = "© OpenStreetMap contributors",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(
                                        bottom = 26.dp,
                                        start = 2.dp
                                    )
                                    .background(
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
                                        RoundedCornerShape(Dimens.CornerRadiusSmall)
                                    )
                                    .padding(horizontal = Dimens.PaddingSmall, vertical = 2.dp)
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .offset(y = (-24).dp)
                                .clip(
                                    RoundedCornerShape(
                                        topStart = Dimens.CornerRadiusExtraLarge,
                                        topEnd = Dimens.CornerRadiusExtraLarge
                                    )
                                )
                                .background(MaterialTheme.colorScheme.background)
                                .padding(
                                    top = Dimens.PaddingLarge,
                                    start = Dimens.PaddingLarge,
                                    end = Dimens.PaddingLarge
                                )
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(Dimens.PaddingSmall)
                        ) {
                            if (offer.images.isNotEmpty()) {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(Dimens.PaddingSmall)
                                ) {
                                    itemsIndexed(offer.images.filter { true }) { index, image ->
                                        AsyncImage(
                                            model = image.url,
                                            contentDescription = offer.name,
                                            modifier = Modifier
                                                .size(Dimens.OfferImage)
                                                .clip(RoundedCornerShape(Dimens.CornerRadiusExtraLarge))
                                                .clickable { selectedImageIndex = index },
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                }
                            }

                            Text(
                                text = offer.name,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = categoryTitle,
                                color = MaterialTheme.colorScheme.secondary,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            val distanceText = state.distanceInKm?.let { formatDistance(it) }

                            if (distanceText != null) {
                                InfoCard(
                                    text = stringResource(R.string.OFFER_DISTANCE_FOR_FROM_LOCATION, distanceText),
                                    icon = Icons.Outlined.Place
                                )
                            } else {
                                InfoCard(
                                    text = "Calculando distância...",
                                    icon = Icons.Outlined.Place
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Notes,
                                    contentDescription = stringResource(id = R.string.DESCRIPTION),
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(id = R.string.DESCRIPTION),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            ExpandableText(
                                text = offer.description,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            state.offerAddress?.let { address ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Place,
                                        contentDescription = stringResource(id = R.string.LOCATION_LABEL),
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = address,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.secondary,
                                    )
                                }
                            }
                        }
                    }

                    FilledIconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .statusBarsPadding()
                            .padding(Dimens.PaddingSmall),
                        shape = RoundedCornerShape(Dimens.CornerRadiusMedium),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = stringResource(id = R.string.BACK),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
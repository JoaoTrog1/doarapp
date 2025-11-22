package com.doar.app.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EditLocation
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.outlined.ImageNotSupported
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.doar.app.R
import com.doar.app.model.OfferCategory
import com.doar.app.ui.theme.Dimens
import com.doar.app.ui.theme.DoaappTheme
import com.doar.app.util.formatDistance

@Composable
fun OfferCard(
    name: String,
    category: String,
    distance: Double,
    imageUrl: String?,
    onClick: () -> Unit
) {

    val displayedCategory = OfferCategory.fromApiKey(category)?.let {
        stringResource(id = it.titleResId)
    } ?: category

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(Dimens.CornerRadiusExtraLarge),
        color =  MaterialTheme.colorScheme.background,
        border = BorderStroke(width = Dimens.BorderStrokeWidthMedium, color = MaterialTheme.colorScheme.tertiary),
        modifier = Modifier
            .fillMaxWidth()
    ) {
        Row(
            Modifier
                .padding(
                    start = 8.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = 8.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (!imageUrl.isNullOrEmpty()) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = name,
                    modifier = Modifier
                        .size(Dimens.OfferImage)
                        .clip(RoundedCornerShape(Dimens.CornerRadiusExtraLarge)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(Dimens.OfferImage)
                        .clip(RoundedCornerShape(Dimens.CornerRadiusExtraLarge))
                        .background(Color.LightGray.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ImageNotSupported,
                        contentDescription = "Sem imagem",
                        tint = Color.Gray,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.height(104.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.secondary
                    )

                    CustomText(
                        displayedCategory,
                        MaterialTheme.colorScheme.secondary
                    )
                }

                Row (verticalAlignment = Alignment.CenterVertically){
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        tint = MaterialTheme.colorScheme.primary,
                        contentDescription = ""
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    CustomText(
                        stringResource(id = R.string.OFFER_DISTANCE_FOR_FROM_LOCATION, formatDistance(distance)),
                        MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Preview(name = "Offer Without Image")
@Composable
fun OfferPreviewWithoutImage() {
    DoaappTheme {
        OfferCard(
            name = "Exemplo Sem Imagem",
            category = "FURNITURE",
            distance = 5.393434243429,
            imageUrl = null,
            onClick = {}
        )
    }
}



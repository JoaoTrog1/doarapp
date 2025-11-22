package com.doar.app.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.doar.app.R
import com.doar.app.ui.theme.Dimens

private val IMAGE_PREVIEW_SIZE = 70.dp
private const val MAX_IMAGES = 4

@Composable
fun ImagePicker(
    title: String, 
    selectedImages: List<Any>,
    onImagesSelected: (List<Uri>) -> Unit,
    onImageRemoved: (Any) -> Unit,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    errorMessage: String? = null
) {
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (uris.isNotEmpty()) {
            val totalImages = selectedImages.size + uris.size
            if (totalImages <= MAX_IMAGES) {
                onImagesSelected(uris)
            } else {
                val remainingSpace = MAX_IMAGES - selectedImages.size
                onImagesSelected(uris.take(remainingSpace))
            }
        }
    }

    Column(modifier = modifier) {
        if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(modifier = Modifier.height(Dimens.SpacerHeightSmall))
        }

        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(Dimens.SpacerHeightSmall))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(Dimens.PaddingSmall)
        ) {
            items(selectedImages) { imageSource ->
                ImagePreviewItem(
                    imageSource = imageSource,
                    onRemoveClick = { onImageRemoved(imageSource) }
                )
            }

            if (selectedImages.size < MAX_IMAGES) {
                item {
                    AddImageButton(
                        onClick = { imagePickerLauncher.launch("image/*") }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(Dimens.SpacerHeightSmall))
    }
}

@Composable
private fun ImagePreviewItem(
    imageSource: Any,
    onRemoveClick: () -> Unit
) {
    Box(
        modifier = Modifier.size(IMAGE_PREVIEW_SIZE),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = imageSource, // model pode ser Uri ou String (URL)
            contentDescription = stringResource(R.string.SELECTED_IMAGE_PREVIEW),
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(Dimens.CornerRadiusSmall)),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(Dimens.CornerRadiusSmall))
                .background(Color.Black.copy(alpha = 0.4f))
                .clickable(onClick = onRemoveClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = stringResource(R.string.REMOVE_IMAGE),
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun AddImageButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(IMAGE_PREVIEW_SIZE)
            .clip(RoundedCornerShape(Dimens.CornerRadiusSmall))
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(Dimens.CornerRadiusSmall)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.AddPhotoAlternate,
            contentDescription = stringResource(R.string.ADD_IMAGES),
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(28.dp)
        )
    }
}


@Preview(showBackground = true, name = "Image Picker Preview")
@Composable
fun ImagePickerPreview() {
    var sampleImages by remember {
        mutableStateOf(
            listOf<Any>(
                "https://picsum.photos/id/237/200/300",
                Uri.parse("android.resource://com.doar.app/drawable/ic_launcher_foreground")
            )
        )
    }

    MaterialTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            ImagePicker(
                title = "Selected Images (Mixed)",
                selectedImages = sampleImages,
                onImagesSelected = { uris ->
                    sampleImages = sampleImages + uris
                },
                onImageRemoved = { item ->
                    sampleImages = sampleImages.filter { it != item }
                }
            )
        }
    }
}
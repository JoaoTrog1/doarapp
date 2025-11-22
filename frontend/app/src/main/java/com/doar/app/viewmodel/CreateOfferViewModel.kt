package com.doar.app.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.doar.app.R
import com.doar.app.components.CustomMessage
import com.doar.app.components.MessageType
import com.doar.app.model.OfferCategory
import com.doar.app.model.CreateOfferRequest
import com.doar.app.navigator.AppNavigator
import com.doar.app.network.AuthenticatedApiService
import com.doar.app.util.AppMessageManager
import com.doar.app.util.Resource
import com.doar.app.util.SafeApiCall
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import javax.inject.Inject

data class CreateOfferScreenState(
    val nameValue: String = "",
    val descriptionValue: String = "",
    val categoryOptions: List<OfferCategory> = OfferCategory.entries,
    val selectedImages: List<Uri> = emptyList(),

    val latitude: Double? = null,
    val longitude: Double? = null,
    val addressValue: String = "",
    val locationError: Int? = null,

    val categoryValue: String = "",

    val nameError: Int? = null,
    val descriptionError: Int? = null,
    val categoryError: Int? = null,

    val apiError: String? = null,
    val isLoading: Boolean = false,
    val creationSuccess: Boolean = false
)

sealed interface CreateOfferEvent {
    data class NameChanged(val value: String) : CreateOfferEvent
    data class DescriptionChanged(val value: String) : CreateOfferEvent
    data class CategoryChanged(val category: OfferCategory) : CreateOfferEvent
    data class ImagesSelected(val uris: List<Uri>) : CreateOfferEvent
    data class ImageRemoved(val uri: Uri) : CreateOfferEvent
    data class LocationUpdated(val lat: Double, val lon: Double, val address: String) : CreateOfferEvent

    object SubmitClicked : CreateOfferEvent
}

@HiltViewModel
class CreateOfferViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val apiService: AuthenticatedApiService,
    private val safeApiCall: SafeApiCall,
    private val navigator: AppNavigator,
    private val json: Json,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateOfferScreenState())
    val uiState = _uiState.asStateFlow()

    private val maxImages = 4

    fun onEvent(event: CreateOfferEvent) {
        when (event) {
            is CreateOfferEvent.NameChanged -> _uiState.update { it.copy(nameValue = event.value, nameError = null) }
            is CreateOfferEvent.DescriptionChanged -> _uiState.update { it.copy(descriptionValue = event.value, descriptionError = null) }
            is CreateOfferEvent.CategoryChanged -> {
                _uiState.update { it.copy(categoryValue = event.category.apiKey, categoryError = null) }
            }
            is CreateOfferEvent.ImagesSelected -> {
                _uiState.update { currentState ->
                    val updatedImages = (currentState.selectedImages + event.uris)
                        .distinct()
                        .take(maxImages)
                    currentState.copy(selectedImages = updatedImages)
                }
            }
            is CreateOfferEvent.ImageRemoved -> {
                _uiState.update { currentState ->
                    currentState.copy(
                        selectedImages = currentState.selectedImages.filterNot { it == event.uri }
                    )
                }
            }
            is CreateOfferEvent.LocationUpdated -> {
                _uiState.update {
                    it.copy(
                        latitude = event.lat,
                        longitude = event.lon,
                        addressValue = event.address,
                        locationError = null
                    )
                }
            }
            CreateOfferEvent.SubmitClicked -> submitForm()
        }
    }

    private fun submitForm() {
        if (!validateFields()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val currentState = _uiState.value

            val latitude = currentState.latitude ?: return@launch
            val longitude = currentState.longitude ?: return@launch

            val requestDto = CreateOfferRequest(
                name = currentState.nameValue,
                description = currentState.descriptionValue,
                latitude = latitude,
                longitude = longitude,
                offerCategory = currentState.categoryValue
            )

            val dtoAsJson = json.encodeToString(CreateOfferRequest.serializer(), requestDto)
            val dtoRequestBody = dtoAsJson.toRequestBody("application/json; charset=utf-8".toMediaTypeOrNull())

            val imageParts = currentState.selectedImages.mapNotNull { uri ->
                createFileFromUri(context, uri)?.let { file ->
                    val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
                    MultipartBody.Part.createFormData("images", file.name, requestFile)
                }
            }

            when (val result = safeApiCall.execute { apiService.createOffer(dtoRequestBody, imageParts) }) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false, creationSuccess = true) }
                    AppMessageManager.showMessage(
                        CustomMessage(
                            "Doação publicada com sucesso!",
                            MessageType.SUCCESS
                        )
                    )
                    onNavigateBack()
                }
                is Resource.Error -> _uiState.update { it.copy(isLoading = false, apiError = result.message) }
                is Resource.Loading -> {}
            }
        }
    }

    private fun validateFields(): Boolean {
        val state = _uiState.value
        val nameError = when {
            state.nameValue.isBlank() -> R.string.ERROR_FIELD_REQUIRED
            state.nameValue.length < 3 -> R.string.ERROR_TITLE_MIN_LENGTH
            state.nameValue.length > 100 -> R.string.ERROR_TITLE_MAX_LENGTH
            else -> null
        }
        val descriptionError = when {
            state.descriptionValue.isBlank() -> R.string.ERROR_FIELD_REQUIRED
            state.descriptionValue.length < 3 -> R.string.ERROR_DESC_MIN_LENGTH
            state.descriptionValue.length > 500 -> R.string.ERROR_DESC_MAX_LENGTH
            else -> null
        }
        val categoryError = if (state.categoryValue.isBlank()) R.string.ERROR_FIELD_REQUIRED else null
        val locationError = if (state.latitude == null || state.longitude == null) R.string.ERROR_FIELD_REQUIRED else null



        _uiState.update {
            it.copy(
                nameError = nameError,
                descriptionError = descriptionError,
                categoryError = categoryError,
                locationError = locationError
            )
        }

        return listOf(nameError, descriptionError, categoryError).all { it == null } && locationError == null
    }

    private fun createFileFromUri(context: Context, uri: Uri): File? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val file = File(context.cacheDir, "upload_${UUID.randomUUID()}.tmp")
            val outputStream = FileOutputStream(file)
            inputStream?.copyTo(outputStream)
            inputStream?.close()
            outputStream.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun onNavigateBack() {
        navigator.navigateUp()
    }
}
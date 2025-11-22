package com.doar.app.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.doar.app.R
import com.doar.app.components.CustomMessage
import com.doar.app.components.MessageType
import com.doar.app.model.EditOfferRequest // 👈 Usando o DTO de edição
import com.doar.app.model.OfferCategory
import com.doar.app.model.OfferImage // 👈 Usando o modelo da API
import com.doar.app.navigator.AppNavigator
import com.doar.app.network.AuthenticatedApiService
import com.doar.app.network.AuthRepository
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

data class EditOfferScreenState(
    val offerId: String = "",
    val nameValue: String = "",
    val descriptionValue: String = "",
    val categoryOptions: List<OfferCategory> = OfferCategory.entries,

    val originalImages: List<OfferImage> = emptyList(),
    val existingImages: List<OfferImage> = emptyList(),
    val newLocalImageUris: List<Uri> = emptyList(),

    val latitude: Double? = null,
    val longitude: Double? = null,
    val locationError: Int? = null,

    val categoryValue: String = "",

    val nameError: Int? = null,
    val descriptionError: Int? = null,
    val categoryError: Int? = null,

    val apiError: String? = null,
    val isLoading: Boolean = false,
    val offerLoaded: Boolean = false,
    val offerSaved: Boolean = false
)

sealed interface EditOfferEvent {
    data class NameChanged(val value: String) : EditOfferEvent
    data class DescriptionChanged(val value: String) : EditOfferEvent
    data class CategoryChanged(val category: OfferCategory) : EditOfferEvent

    data class ImagesSelected(val uris: List<Uri>) : EditOfferEvent
    data class LocalImageRemoved(val uri: Uri) : EditOfferEvent
    data class RemoteImageRemoved(val imageId: String) : EditOfferEvent

    data class LocationUpdated(val lat: Double, val lon: Double, val address: String) : EditOfferEvent
    object SubmitClicked : EditOfferEvent
}

@HiltViewModel
class EditOfferViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val apiService: AuthenticatedApiService,
    private val safeApiCall: SafeApiCall,
    private val authRepository: AuthRepository,
    private val navigator: AppNavigator,
    private val json: Json
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditOfferScreenState())
    val uiState = _uiState.asStateFlow()
    private val maxImages = 4

    fun loadOffer(offerId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, apiError = null, offerLoaded = false) }

            when (val result = safeApiCall.execute { apiService.getOfferById(offerId) }) {
                is Resource.Success -> {
                    result.data?.data?.let { offerData ->
                        _uiState.update {
                            it.copy(
                                offerId = offerData.id,
                                nameValue = offerData.name,
                                descriptionValue = offerData.description,
                                latitude = offerData.latitude,
                                longitude = offerData.longitude,
                                categoryValue = offerData.offerCategory,
                                existingImages = offerData.images,
                                originalImages = offerData.images,
                                newLocalImageUris = emptyList(),
                                isLoading = false,
                                offerLoaded = true
                            )
                        }
                    } ?: run {
                        _uiState.update { it.copy(apiError = "Dados da oferta inválidos.", isLoading = false) }
                    }
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(apiError = result.message, isLoading = false) }
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun onEvent(event: EditOfferEvent) {
        when (event) {
            is EditOfferEvent.NameChanged ->
                _uiState.update { it.copy(nameValue = event.value, nameError = null) }

            is EditOfferEvent.DescriptionChanged ->
                _uiState.update {
                    it.copy(
                        descriptionValue = event.value,
                        descriptionError = null
                    )
                }

            is EditOfferEvent.CategoryChanged ->
                _uiState.update {
                    it.copy(
                        categoryValue = event.category.apiKey,
                        categoryError = null
                    )
                }

            is EditOfferEvent.ImagesSelected -> {
                _uiState.update { current ->
                    val totalImages = current.existingImages.size + current.newLocalImageUris.size
                    val spaceLeft = maxImages - totalImages

                    if (spaceLeft > 0) {
                        val imagesToAdd = event.uris.take(spaceLeft)
                        val updatedUris = (current.newLocalImageUris + imagesToAdd).distinct()
                        current.copy(newLocalImageUris = updatedUris)
                    } else {
                        current
                    }
                }
            }

            is EditOfferEvent.LocalImageRemoved -> {
                _uiState.update { current ->
                    current.copy(
                        newLocalImageUris = current.newLocalImageUris.filterNot { it == event.uri }
                    )
                }
            }

            is EditOfferEvent.RemoteImageRemoved -> {
                _uiState.update { current ->
                    current.copy(
                        existingImages = current.existingImages.filterNot { it.id == event.imageId }
                    )
                }
            }

            is EditOfferEvent.LocationUpdated -> {
                _uiState.update {
                    it.copy(
                        latitude = event.lat,
                        longitude = event.lon,
                        locationError = null
                    )
                }
            }

            EditOfferEvent.SubmitClicked -> submitForm()
        }
    }

    private fun submitForm() {
        if (!validateFields()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val currentState = _uiState.value

            val originalIds = currentState.originalImages.map { it.id }
            val currentIds = currentState.existingImages.map { it.id }
            val idsToDelete = originalIds.filter { !currentIds.contains(it) }

            val latitude = currentState.latitude ?: return@launch
            val longitude = currentState.longitude ?: return@launch

            val requestDto = EditOfferRequest(
                name = currentState.nameValue,
                description = currentState.descriptionValue,
                latitude = latitude,
                longitude = longitude,
                offerCategory = currentState.categoryValue,
                imagesToKeep = currentState.existingImages.map { it.id },
                deletedImageIds = idsToDelete
            )

            val dtoJson = json.encodeToString(EditOfferRequest.serializer(), requestDto)
            val dtoRequestBody = dtoJson.toRequestBody("application/json; charset=utf-8".toMediaTypeOrNull())

            val imageParts = currentState.newLocalImageUris.mapNotNull { uri ->
                createFileFromUri(uri)?.let { file ->
                    val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
                    MultipartBody.Part.createFormData("images", file.name, requestFile)
                }
            }

            when (val result = safeApiCall.execute { apiService.updateOffer(currentState.offerId, dtoRequestBody, imageParts) }) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false, offerSaved = true) }
                    AppMessageManager.showMessage(CustomMessage("Doação atualizada com sucesso!", MessageType.SUCCESS))
                }
                is Resource.Error -> _uiState.update { it.copy(isLoading = false, apiError = result.message) }
                else -> {}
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

    private fun createFileFromUri(uri: Uri): File? {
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
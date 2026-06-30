package com.example.organizationhub

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.State
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

sealed interface ReceiptUiState {
    object Idle : ReceiptUiState
    object Loading : ReceiptUiState
    data class Success(val response: ReceiptResponse) : ReceiptUiState
    data class Error(val message: String) : ReceiptUiState
}

class ReceiptViewModel : ViewModel() {
    private val _uiState = mutableStateOf<ReceiptUiState>(ReceiptUiState.Idle)
    val uiState: State<ReceiptUiState> = _uiState

    // Updated to catch the dynamic data passed from the PaymentScreen!
    fun uploadPaymentData(
        context: Context,
        imageUri: Uri,
        collectionId: String,
        memberName: String,
        amountPaid: String
    ) {
        viewModelScope.launch {
            _uiState.value = ReceiptUiState.Loading
            try {
                // 1. Convert the Image URI into a byte array
                val inputStream = context.contentResolver.openInputStream(imageUri)
                val bytes = inputStream?.readBytes() ?: return@launch

                // 2. Prepare the File Part
                val requestFile = bytes.toRequestBody("image/jpeg".toMediaTypeOrNull())
                val receiptPart = MultipartBody.Part.createFormData("receipt", "upload.jpg", requestFile)

                // 3. Prepare the Text Fields dynamically (No more hardcoded data!)
                val collectionIdBody = collectionId.toRequestBody("text/plain".toMediaTypeOrNull())
                val memberNameBody = memberName.toRequestBody("text/plain".toMediaTypeOrNull())
                val amountPaidBody = amountPaid.toRequestBody("text/plain".toMediaTypeOrNull())

                // 4. Send to Node.js backend
                val response = RetrofitClient.apiService.uploadReceipt(
                    collectionIdBody, memberNameBody, amountPaidBody, receiptPart
                )

                _uiState.value = ReceiptUiState.Success(response)
            } catch (e: Exception) {
                _uiState.value = ReceiptUiState.Error(e.localizedMessage ?: "Upload failed")
            }
        }
    }

    fun resetState() {
        _uiState.value = ReceiptUiState.Idle
    }
}
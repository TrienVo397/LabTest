package rmit.ad.labtest.util

sealed class UiState<out T> {
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String, val throwable: Throwable? = null) : UiState<Nothing>()
    object Empty : UiState<Nothing>()
}

// Extension functions for easier state handling
inline fun <T> UiState<T>.onSuccess(action: (T) -> Unit): UiState<T> {
    if (this is UiState.Success) action(data)
    return this
}

inline fun <T> UiState<T>.onError(action: (String, Throwable?) -> Unit): UiState<T> {
    if (this is UiState.Error) action(message, throwable)
    return this
}

inline fun <T> UiState<T>.onLoading(action: () -> Unit): UiState<T> {
    if (this is UiState.Loading) action()
    return this
}

// Common UI event classes
sealed class UiEvent {
    object NavigateUp : UiEvent()
    data class ShowSnackbar(val message: String) : UiEvent()
    data class ShowToast(val message: String) : UiEvent()
    data class Navigate(val route: String) : UiEvent()
}

// Form validation helpers
data class ValidationResult(
    val isValid: Boolean,
    val errorMessage: String? = null
)

fun String.validateNotEmpty(fieldName: String): ValidationResult {
    return if (this.isBlank()) {
        ValidationResult(false, "$fieldName cannot be empty")
    } else {
        ValidationResult(true)
    }
}

fun String.validateNumeric(fieldName: String): ValidationResult {
    return try {
        this.toDouble()
        ValidationResult(true)
    } catch (e: NumberFormatException) {
        ValidationResult(false, "$fieldName must be a valid number")
    }
}

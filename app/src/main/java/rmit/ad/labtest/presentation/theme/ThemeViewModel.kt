package rmit.ad.labtest.presentation.theme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import rmit.ad.labtest.domain.usecase.GetUserPreferences
import rmit.ad.labtest.domain.usecase.UpdateUserPreferences
import rmit.ad.labtest.domain.model.UserPreferences
import javax.inject.Inject

data class ThemeState(
    val isDarkTheme: Boolean? = null,
    val isLoading: Boolean = true
)

@HiltViewModel
class ThemeViewModel @Inject constructor(
    private val getUserPreferences: GetUserPreferences,
    private val updateUserPreferences: UpdateUserPreferences
) : ViewModel() {

    private val _themeState = MutableStateFlow(ThemeState())
    val themeState: StateFlow<ThemeState> = _themeState.asStateFlow()

    init {
        loadThemePreference()
    }

    private fun loadThemePreference() {
        viewModelScope.launch {
            getUserPreferences().collect { preferences ->
                _themeState.value = _themeState.value.copy(
                    isDarkTheme = preferences.isDarkTheme,
                    isLoading = false
                )
            }
        }
    }

    fun toggleTheme() {
        viewModelScope.launch {
            val currentPreferences = getUserPreferences()
            val currentState = _themeState.value
            val newDarkTheme = !(currentState.isDarkTheme ?: false)
            
            // Update local state immediately for smooth UI
            _themeState.value = currentState.copy(isDarkTheme = newDarkTheme)
            
            // Update preferences in storage
            currentPreferences.collect { preferences ->
                updateUserPreferences(
                    preferences.copy(isDarkTheme = newDarkTheme)
                )
                return@collect
            }
        }
    }
}
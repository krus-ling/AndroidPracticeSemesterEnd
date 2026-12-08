package ru.urfu.android.practice_semester_end.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.urfu.android.practice_semester_end.data.ThemePreferences
import ru.urfu.android.practice_semester_end.notes.impl.domain.usecase.ClearNotesUseCase

class SettingsViewModel(
    private val themePreferences: ThemePreferences,
    private val clearNotes: ClearNotesUseCase,
) : ViewModel() {

    private val _darkTheme = MutableStateFlow(themePreferences.getDarkTheme())
    val darkTheme = _darkTheme.asStateFlow()

    private val _clearState = MutableStateFlow(ClearState.Idle)
    val clearState = _clearState.asStateFlow()

    fun setDarkTheme(enabled: Boolean) {
        themePreferences.setDarkTheme(enabled)
        _darkTheme.value = enabled
    }

    fun deleteAllNotes() {
        if (_clearState.value == ClearState.Clearing) return

        _clearState.value = ClearState.Clearing
        viewModelScope.launch {
            _clearState.value = try {
                clearNotes()
                ClearState.Cleared
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                ClearState.Failed
            }
        }
    }

    enum class ClearState {
        Idle,
        Clearing,
        Cleared,
        Failed,
    }
}

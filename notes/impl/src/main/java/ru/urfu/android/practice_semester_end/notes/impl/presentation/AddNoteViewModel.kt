package ru.urfu.android.practice_semester_end.notes.impl.presentation

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.urfu.android.practice_semester_end.core.navigation.Navigator
import ru.urfu.android.practice_semester_end.notes.impl.domain.usecase.AddNoteUseCase
import ru.urfu.android.practice_semester_end.notes.impl.presentation.model.AddNoteViewState
import java.io.File


class AddNoteViewModel(
    private val navigator: Navigator,
    private val addNote: AddNoteUseCase,
) : ViewModel() {

    private val mutableState = MutableStateFlow(AddNoteViewState())
    val viewState = mutableState.asStateFlow()

    fun onTextChange(text: String) {
        mutableState.update { it.copy(text = text) }
    }

    fun onImageSelected(uri: Uri?) {
        mutableState.update { it.copy(imageUri = uri) }
    }

    fun onBack() {
        navigator.goBack()
    }

    fun onSaveClicked(context: Context) {
        viewModelScope.launch {
            val currentState = viewState.value

            val localImagePath = withContext(Dispatchers.IO) {
                currentState.imageUri?.let { uri ->
                    copyImageToInternalStorage(context, uri)
                }
            }

            addNote(currentState.text, localImagePath)
            navigator.goBack()
        }
    }

    private fun copyImageToInternalStorage(context: Context, uri: Uri): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val file = File(context.filesDir, "note_image_${System.currentTimeMillis()}.jpg")

            inputStream.use { input ->
                file.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
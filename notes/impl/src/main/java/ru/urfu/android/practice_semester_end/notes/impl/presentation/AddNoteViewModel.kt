package ru.urfu.android.practice_semester_end.notes.impl.presentation

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.urfu.android.practice_semester_end.core.navigation.Navigator
import ru.urfu.android.practice_semester_end.events.api.EventCatalog
import ru.urfu.android.practice_semester_end.events.api.EventSummary
import ru.urfu.android.practice_semester_end.notes.impl.domain.usecase.AddNoteUseCase
import ru.urfu.android.practice_semester_end.notes.impl.presentation.model.AddNoteViewState
import ru.urfu.android.practice_semester_end.notes.impl.presentation.model.EventLoadState
import java.io.File


class AddNoteViewModel(
    private val navigator: Navigator,
    private val addNote: AddNoteUseCase,
    private val catalog: EventCatalog,
) : ViewModel() {

    private val mutableState = MutableStateFlow(AddNoteViewState())
    private var catalogLoad: Job? = null
    val viewState = mutableState.asStateFlow()

    fun onTextChange(text: String) {
        mutableState.update { it.copy(text = text) }
    }

    fun onImageSelected(uri: Uri?) {
        mutableState.update { it.copy(imageUri = uri) }
    }

    fun loadEvents() {
        if (catalogLoad?.isActive == true || viewState.value.eventLoadState is EventLoadState.Loaded) return

        mutableState.update { it.copy(eventLoadState = EventLoadState.Loading) }
        catalogLoad = viewModelScope.launch {
            try {
                val events = catalog.getEvents()
                mutableState.update { it.copy(eventLoadState = EventLoadState.Loaded(events)) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                mutableState.update { it.copy(eventLoadState = EventLoadState.Failed) }
            }
        }
    }

    fun onEventSelected(event: EventSummary?) {
        mutableState.update { it.copy(selectedEvent = event) }
    }

    fun onBack() {
        if (!viewState.value.isSaving) navigator.goBack()
    }

    fun onSaveClicked(context: Context) {
        val currentState = viewState.value
        if (currentState.text.isBlank() || currentState.isSaving) return

        mutableState.update { it.copy(isSaving = true, saveFailed = false) }
        viewModelScope.launch {
            val localImagePath = withContext(Dispatchers.IO) {
                currentState.imageUri?.let { uri ->
                    copyImageToInternalStorage(context, uri)
                }
            }

            try {
                addNote(currentState.text, localImagePath, currentState.selectedEvent)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                withContext(Dispatchers.IO) { localImagePath?.let { File(it).delete() } }
                mutableState.update { it.copy(isSaving = false, saveFailed = true) }
                return@launch
            }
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

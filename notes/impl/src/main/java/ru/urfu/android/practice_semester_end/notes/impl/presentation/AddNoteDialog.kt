package ru.urfu.android.practice_semester_end.notes.impl.presentation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import org.koin.androidx.compose.koinViewModel
import ru.urfu.android.practice_semester_end.events.api.EventSummary
import ru.urfu.android.practice_semester_end.notes.impl.presentation.model.AddNoteViewState

@Composable
fun AddNoteDialog(
    canAccessEvents: Boolean,
    onRequestEventAccess: () -> Unit,
    viewModel: AddNoteViewModel = koinViewModel(),
) {
    val state by viewModel.viewState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> viewModel.onImageSelected(uri) }
    )

    AddNoteDialog(
        state = state,
        canAccessEvents = canAccessEvents,
        onRequestEventAccess = onRequestEventAccess,
        onLoadEvents = viewModel::loadEvents,
        onEventSelected = viewModel::onEventSelected,
        onTextChange = viewModel::onTextChange,
        onImageClick = {
            photoPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        },
        onSaveClick = { viewModel.onSaveClicked(context) },
        onDismiss = viewModel::onBack,
    )
}

@Composable
fun AddNoteDialog(
    state: AddNoteViewState,
    canAccessEvents: Boolean = true,
    onRequestEventAccess: () -> Unit = {},
    onLoadEvents: () -> Unit = {},
    onEventSelected: (EventSummary?) -> Unit = {},
    onTextChange: (String) -> Unit = {},
    onImageClick: () -> Unit = {},
    onSaveClick: () -> Unit = {},
    onDismiss: () -> Unit = {},
) {
    var pickingEvent by rememberSaveable { mutableStateOf(false) }
    if (pickingEvent) {
        LaunchedEffect(canAccessEvents) {
            if (canAccessEvents) onLoadEvents()
        }
        EventPickerDialog(
            loadState = state.eventLoadState,
            canAccessEvents = canAccessEvents,
            selectedEventId = state.selectedEvent?.id,
            onRequestEventAccess = onRequestEventAccess,
            onRetry = onLoadEvents,
            onSelect = { event ->
                onEventSelected(event)
                pickingEvent = false
            },
            onDismiss = { pickingEvent = false },
        )
        return
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Новая заметка") },
        text = {
            Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = state.text,
                    onValueChange = onTextChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Текст заметки") },
                    enabled = !state.isSaving,
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onImageClick,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isSaving,
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Прикрепить фото")
                }
                if (state.imageUri != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    AsyncImage(
                        model = state.imageUri,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp),
                        contentScale = ContentScale.Crop
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text("Событие (необязательно)", style = MaterialTheme.typography.labelLarge)
                OutlinedButton(
                    onClick = { pickingEvent = true },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isSaving,
                ) {
                    Text(
                        text = state.selectedEvent?.title ?: "Выбрать событие",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (state.saveFailed) {
                    Text("Не удалось сохранить заметку", color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onSaveClick,
                enabled = state.text.isNotBlank() && !state.isSaving,
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !state.isSaving) {
                Text("Отмена")
            }
        },
    )
}

@Preview(showBackground = true)
@Composable
private fun AddNoteDialogPreview() {
    MaterialTheme {
        AddNoteDialog(state = AddNoteViewState("Пример текста"))
    }
}

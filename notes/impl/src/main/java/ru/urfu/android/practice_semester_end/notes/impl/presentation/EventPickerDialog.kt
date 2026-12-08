package ru.urfu.android.practice_semester_end.notes.impl.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import ru.urfu.android.practice_semester_end.events.api.EventSummary
import ru.urfu.android.practice_semester_end.notes.impl.presentation.model.EventLoadState

@Composable
internal fun EventPickerDialog(
    loadState: EventLoadState,
    canAccessEvents: Boolean,
    selectedEventId: Long?,
    onRequestEventAccess: () -> Unit,
    onRetry: () -> Unit,
    onSelect: (EventSummary?) -> Unit,
    onDismiss: () -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val events = (loadState as? EventLoadState.Loaded)?.events.orEmpty()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Выбор события") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (canAccessEvents && events.isNotEmpty()) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Поиск по названию") },
                        singleLine = true,
                    )
                }
                Column(modifier = Modifier.selectableGroup()) {
                    EventOption(
                        title = "Без события",
                        selected = selectedEventId == null,
                        onClick = { onSelect(null) },
                    )
                    when {
                        !canAccessEvents -> TextButton(onClick = onRequestEventAccess) {
                            Text("Разрешить доступ к событиям")
                        }
                        loadState == EventLoadState.Loading -> Text("Загрузка событий…")
                        loadState == EventLoadState.Failed -> {
                            Text("Не удалось загрузить события")
                            TextButton(onClick = onRetry) { Text("Повторить") }
                        }
                        events.isEmpty() -> Text("Нет доступных событий")
                        else -> EventResults(events, query.trim(), selectedEventId, onSelect)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Назад") } },
    )
}

@Composable
private fun EventResults(
    events: List<EventSummary>,
    search: String,
    selectedEventId: Long?,
    onSelect: (EventSummary) -> Unit,
) {
    val matches = remember(events, search) {
        if (search.isEmpty()) events else events.filter { it.title.contains(search, ignoreCase = true) }
    }
    val listState = rememberLazyListState()

    LaunchedEffect(search) {
        listState.scrollToItem(0)
    }

    LazyColumn(
        modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp),
        state = listState,
    ) {
        if (matches.isEmpty()) {
            item {
                Text("События не найдены", modifier = Modifier.padding(vertical = 12.dp))
            }
        }
        items(matches, key = EventSummary::id) { event ->
            EventOption(
                title = event.title,
                selected = event.id == selectedEventId,
                onClick = { onSelect(event) },
            )
        }
    }
}

@Composable
private fun EventOption(title: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(title)
    }
}

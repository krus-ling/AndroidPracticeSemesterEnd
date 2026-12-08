package ru.urfu.android.practice_semester_end.events.impl.presentation

import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ru.urfu.android.practice_semester_end.events.impl.domain.model.Event

@Composable
fun EventListItem(
    event: Event,
    onCreateNoteClick: (Event) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    ListItem(
        modifier = modifier,
        headlineContent = { Text(event.title) },
        supportingContent = { Text(event.details) },
        trailingContent = {
            TextButton(onClick = { onCreateNoteClick(event) }) {
                Text("Заметка")
            }
        },
    )
}
package ru.urfu.android.practice_semester_end.events.impl.presentation

import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.Icon
import ru.urfu.android.practice_semester_end.events.impl.domain.model.Event
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.Alignment

@Composable
fun EventListItem(
    event: Event,
    onCreateNoteClick: (Event) -> Unit = {},
    onNotificationClick: (Event) -> Unit,
    modifier: Modifier = Modifier,
) {
    val description = if (event.time.isNullOrBlank()) {
        event.details
    } else {
        "${event.time} · ${event.details}"
    }

    ListItem(
        modifier = modifier,
        headlineContent = { Text(event.title) },
        supportingContent = { Text(description) },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { onCreateNoteClick(event) }) {
                    Text("Заметка")
                }
                IconButton(onClick = { onNotificationClick(event) }) {
                    Icon(
                        painter = painterResource(id = android.R.drawable.ic_popup_reminder),
                        contentDescription = "Уведомление о событии",
                    )
                }
            }
        },
    )
}
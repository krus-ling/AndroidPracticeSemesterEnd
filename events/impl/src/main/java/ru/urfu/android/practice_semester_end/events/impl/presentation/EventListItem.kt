package ru.urfu.android.practice_semester_end.events.impl.presentation

import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.Icon
import ru.urfu.android.practice_semester_end.events.impl.domain.model.Event

@Composable
fun EventListItem(
    event: Event,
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
            IconButton(onClick = { onNotificationClick(event) }) {
                Icon(
                    painter = painterResource(id = android.R.drawable.ic_popup_reminder),
                    contentDescription = "Уведомление о событии",
                )
            }
        },
    )
}
package ru.urfu.android.practice_semester_end.events.impl.presentation

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import ru.urfu.android.practice_semester_end.events.impl.domain.model.Event
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.Alignment

private val eventTimeFormatter = DateTimeFormatter.ofPattern(
    "dd.MM.yyyy, HH:mm",
    Locale.forLanguageTag("ru"),
)

@Composable
fun EventListItem(
    event: Event,
    onCreateNoteClick: (Event) -> Unit = {},
    onNotificationClick: (Event) -> Unit,
    modifier: Modifier = Modifier,
) {
    val formattedTime = formatEventTime(event.time)

    ListItem(
        modifier = modifier,
        overlineContent = formattedTime?.let { { Text(it) } },
        headlineContent = { Text(event.title) },
        supportingContent = { Text(event.details) },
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

internal fun formatEventTime(rawTime: String?): String? {
    if (rawTime.isNullOrBlank()) return null
    return try {
        LocalDateTime.parse(rawTime).format(eventTimeFormatter)
    } catch (_: Exception) {
        rawTime
    }
}
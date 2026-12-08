package ru.urfu.android.practice_semester_end.notes.impl.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import ru.urfu.android.practice_semester_end.notes.impl.domain.model.Note
import java.io.File

@Composable
fun NoteListItem(
    note: Note,
    onImageClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    ListItem(
        modifier = modifier,
        leadingContent = if (!note.imagePath.isNullOrBlank()) {
            {
                AsyncImage(
                    model = File(note.imagePath),
                    contentDescription = "Открыть фото",
                    modifier = Modifier
                        .size(56.dp)
                        .clickable { onImageClick(note.imagePath) },
                    contentScale = ContentScale.Crop
                )
            }
        } else {
            null
        },
        headlineContent = { Text(note.text) },
        supportingContent = note.event?.let { event -> { Text(event.title) } },
    )
}

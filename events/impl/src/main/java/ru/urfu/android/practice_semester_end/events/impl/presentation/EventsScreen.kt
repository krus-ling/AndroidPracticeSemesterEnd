package ru.urfu.android.practice_semester_end.events.impl.presentation

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import ru.urfu.android.practice_semester_end.events.impl.R
import ru.urfu.android.practice_semester_end.events.impl.domain.model.Event
import ru.urfu.android.practice_semester_end.events.impl.presentation.model.EventsViewState


@Composable
fun EventsScreen(
    canAccessEvents: Boolean,
    onRequestEventAccess: () -> Unit,
    onCreateNoteClick: (Event) -> Unit = {},
    viewModel: EventsViewModel = koinViewModel(),
) {
    val events by viewModel.events.collectAsStateWithLifecycle()
    val viewState by viewModel.viewState.collectAsStateWithLifecycle()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = {},
    )

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(canAccessEvents) {
        viewModel.refresh(canAccessEvents)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTitle(title = stringResource(R.string.events_title))
        if (!canAccessEvents) {
            Button(onClick = onRequestEventAccess, modifier = Modifier.padding(horizontal = 16.dp)) {
                Text("Разрешить доступ к локальной сети")
            }
        }
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            when (viewState) {
                EventsViewState.Loading -> item {
                    Box(
                        modifier = Modifier.fillParentMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                }

                EventsViewState.Loaded -> {
                    if (events.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier.fillParentMaxSize(),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(text = stringResource(R.string.events_empty))
                            }
                        }
                    }
                }

                EventsViewState.ConnectionError, EventsViewState.LoadError -> item {
                    val message = if (viewState == EventsViewState.ConnectionError) {
                        R.string.events_connection_error
                    } else {
                        R.string.events_load_error
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(text = stringResource(message), textAlign = TextAlign.Center)
                        Button(onClick = { viewModel.refresh(canAccessEvents) }) {
                            Text(text = stringResource(R.string.events_retry))
                        }
                    }
                }
            }

            if (viewState != EventsViewState.Loading) {
                items(events, key = { it.id }) { event ->
                    EventListItem(
                        event = event,
                        onNotificationClick = viewModel::onScheduleDemoNotification,
                        onCreateNoteClick = onCreateNoteClick,
                    )
                }
            }
        }
    }
}

@Composable
private fun ScreenTitle(title: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(text = title, style = MaterialTheme.typography.titleLarge)
    }
}
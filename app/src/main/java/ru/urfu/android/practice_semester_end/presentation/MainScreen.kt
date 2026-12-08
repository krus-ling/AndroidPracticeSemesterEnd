package ru.urfu.android.practice_semester_end.presentation

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.ui.NavDisplay
import org.koin.compose.koinInject
import ru.urfu.android.practice_semester_end.R
import ru.urfu.android.practice_semester_end.core.navigation.Navigator
import ru.urfu.android.practice_semester_end.core.navigation.Route
import ru.urfu.android.practice_semester_end.events.impl.presentation.EventsScreen
import ru.urfu.android.practice_semester_end.events.impl.presentation.navigation.EventsRoute
import ru.urfu.android.practice_semester_end.notes.impl.presentation.AddNoteDialog
import ru.urfu.android.practice_semester_end.notes.impl.presentation.NotesScreen
import ru.urfu.android.practice_semester_end.notes.impl.presentation.navigation.AddNoteRoute
import ru.urfu.android.practice_semester_end.notes.impl.presentation.navigation.NotesRoute
import ru.urfu.android.practice_semester_end.presentation.navigation.SettingsRoute

@Composable
fun MainScreen(
    darkTheme: Boolean,
    settingsViewModel: SettingsViewModel,
    navigator: Navigator = koinInject(),
) {
    val dialogSceneStrategy = remember { DialogSceneStrategy<Route>() }
    val context = LocalContext.current
    var canAccessEvents by remember(context) { mutableStateOf(context.hasLocalNetworkAccess()) }
    val requestLocalNetworkAccess = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted -> canAccessEvents = granted }
    val onRequestEventAccess = { requestLocalNetworkAccess.launch(Manifest.permission.ACCESS_LOCAL_NETWORK) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        canAccessEvents = context.hasLocalNetworkAccess()
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                val current = navigator.backStack.lastOrNull()
                NavigationBarItem(
                    selected = current == EventsRoute,
                    onClick = { if (current != EventsRoute) navigator.goTo(EventsRoute) },
                    icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) },
                    label = { Text("События") },
                )
                NavigationBarItem(
                    selected = current == NotesRoute,
                    onClick = { if (current != NotesRoute) navigator.goTo(NotesRoute) },
                    icon = { Icon(Icons.Default.Create, contentDescription = null) },
                    label = { Text("Заметки") },
                )
                NavigationBarItem(
                    selected = current == SettingsRoute,
                    onClick = { if (current != SettingsRoute) navigator.goTo(SettingsRoute) },
                    icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                    label = { Text(stringResource(R.string.settings_title)) },
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            NavDisplay(
                backStack = navigator.backStack,
                onBack = navigator::goBack,
                sceneStrategy = dialogSceneStrategy,
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
                entryProvider = entryProvider {
                    entry<EventsRoute> {
                        EventsScreen(
                            onCreateNoteClick = { navigator.goTo(AddNoteRoute) },
                            canAccessEvents = canAccessEvents,
                            onRequestEventAccess = onRequestEventAccess,
                        )
                    }
                    entry<NotesRoute> {
                        NotesScreen()
                    }
                    entry<SettingsRoute> {
                        SettingsScreen(darkTheme = darkTheme, viewModel = settingsViewModel)
                    }
                    entry<AddNoteRoute>(
                        metadata = DialogSceneStrategy.dialog(),
                    ) {
                        AddNoteDialog(
                            canAccessEvents = canAccessEvents,
                            onRequestEventAccess = onRequestEventAccess,
                        )
                    }
                },
            )
        }
    }
}

private fun Context.hasLocalNetworkAccess(): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.CINNAMON_BUN ||
        checkSelfPermission(Manifest.permission.ACCESS_LOCAL_NETWORK) == PackageManager.PERMISSION_GRANTED

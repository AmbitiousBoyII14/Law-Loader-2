package com.lawloader.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lawloader.app.ui.screens.AutomationScreen
import com.lawloader.app.ui.screens.DetailScreen
import com.lawloader.app.ui.screens.DiagnosticsScreen
import com.lawloader.app.ui.screens.HomeScreen
import com.lawloader.app.ui.screens.LibraryScreen
import com.lawloader.app.ui.screens.LogsScreen
import com.lawloader.app.ui.screens.ProfilesScreen
import com.lawloader.app.ui.screens.RuntimeScreen
import com.lawloader.app.ui.screens.SettingsScreen

private enum class Tab(
    val label: String,
    val filled: ImageVector,
    val outlined: ImageVector
) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home),
    LIBRARY("Library", Icons.Filled.Layers, Icons.Outlined.Layers),
    RUNTIME("Runtime", Icons.Filled.Speed, Icons.Outlined.Speed),
    LOGS("Logs", Icons.Filled.Description, Icons.Outlined.Description),
    SETTINGS("Settings", Icons.Filled.Settings, Icons.Outlined.Settings)
}

/** Screens that sit above the tab bar and are reached from Home or Settings. */
private sealed interface Overlay {
    data class Detail(val packageName: String) : Overlay
    data object Profiles : Overlay
    data object Automation : Overlay
    data object Diagnostics : Overlay
}

@Composable
fun LawLoaderApp(
    vm: MainViewModel,
    onPickFile: () -> Unit
) {
    val state by vm.state.collectAsStateWithLifecycle()
    var tab by remember { mutableStateOf(Tab.HOME) }
    var overlay by remember { mutableStateOf<Overlay?>(null) }
    var showCreateProfile by remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            vm.consumeMessage()
        }
    }

    if (showCreateProfile) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateProfile = false },
            title = { Text("New profile") },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Profile name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (name.isNotBlank()) vm.createProfile(name)
                        showCreateProfile = false
                    }
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateProfile = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (overlay == null) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp
                ) {
                    Tab.entries.forEach { t ->
                        val selected = tab == t
                        NavigationBarItem(
                            selected = selected,
                            onClick = { tab = t },
                            icon = {
                                Icon(
                                    imageVector = if (selected) t.filled else t.outlined,
                                    contentDescription = t.label,
                                    modifier = Modifier.size(21.dp)
                                )
                            },
                            label = { Text(t.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
        ) {
            when (val current = overlay) {
                is Overlay.Detail -> DetailScreen(
                    packageName = current.packageName,
                    state = state,
                    onBack = { overlay = null },
                    onLaunch = vm::launch,
                    onStop = vm::stop,
                    onClearData = vm::clearData,
                    onUninstall = { pkg ->
                        vm.uninstall(pkg)
                        overlay = null
                    },
                    onSetProfile = vm::setProfile
                )

                Overlay.Profiles -> ProfilesScreen(
                    state = state,
                    usage = vm::profileUsage,
                    onCreateProfile = { showCreateProfile = true },
                    onBack = { overlay = null }
                )

                Overlay.Automation -> AutomationScreen(
                    state = state,
                    onToggleRule = vm::toggleRule,
                    onNewRule = { vm.notify("Rule editor is not implemented yet") },
                    onBack = { overlay = null }
                )

                Overlay.Diagnostics -> DiagnosticsScreen(
                    state = state,
                    onRun = vm::runDiagnostics,
                    onBack = { overlay = null }
                )

                null -> when (tab) {
                    Tab.HOME -> HomeScreen(
                        state = state,
                        onOpenLibrary = { tab = Tab.LIBRARY },
                        onOpenProfiles = { overlay = Overlay.Profiles },
                        onOpenDiagnostics = {
                            vm.runDiagnostics()
                            overlay = Overlay.Diagnostics
                        },
                        onOpenLogs = { tab = Tab.LOGS },
                        onOpenRuntime = { tab = Tab.RUNTIME },
                        onOpenDetail = { overlay = Overlay.Detail(it) },
                        onLaunch = vm::launch
                    )

                    Tab.LIBRARY -> LibraryScreen(
                        state = state,
                        onClone = vm::clone,
                        onOpenDetail = { overlay = Overlay.Detail(it) },
                        onImportFile = onPickFile
                    )

                    Tab.RUNTIME -> RuntimeScreen(
                        state = state,
                        onStop = vm::stop,
                        onLaunch = vm::launch,
                        onOpenDetail = { overlay = Overlay.Detail(it) }
                    )

                    Tab.LOGS -> LogsScreen(state = state, onRefresh = vm::refreshLogs)

                    Tab.SETTINGS -> SettingsScreen(
                        state = state,
                        themeMode = vm.themeMode(),
                        onThemeChange = vm::setTheme,
                        hideRoot = vm.hideRoot(),
                        onHideRoot = vm::setHideRoot,
                        rotateId = vm.rotateId(),
                        onRotateId = vm::setRotateId,
                        blockClipboard = vm.blockClipboard(),
                        onBlockClipboard = vm::setBlockClipboard,
                        keepAlive = vm.keepAlive(),
                        onKeepAlive = vm::setKeepAlive,
                        showSystem = vm.showSystem(),
                        onShowSystem = vm::setShowSystem,
                        onOpenProfiles = { overlay = Overlay.Profiles },
                        onOpenAutomation = { overlay = Overlay.Automation },
                        onOpenDiagnostics = {
                            vm.runDiagnostics()
                            overlay = Overlay.Diagnostics
                        },
                        onClearCache = vm::clearCache,
                        onInstallGms = vm::installGms
                    )
                }
            }
        }
    }
}

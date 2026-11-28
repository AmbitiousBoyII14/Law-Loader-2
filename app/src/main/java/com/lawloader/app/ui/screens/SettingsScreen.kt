package com.lawloader.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lawloader.app.BuildConfig
import com.lawloader.app.ui.MainViewModel
import com.lawloader.app.ui.UiState
import com.lawloader.app.ui.components.Divider
import com.lawloader.app.ui.components.IconRow
import com.lawloader.app.ui.components.LawCard
import com.lawloader.app.ui.components.ScreenHeader
import com.lawloader.app.ui.components.SectionHeader

@Composable
fun SettingsScreen(
    state: UiState,
    themeMode: String,
    onThemeChange: (String) -> Unit,
    hideRoot: Boolean,
    onHideRoot: (Boolean) -> Unit,
    rotateId: Boolean,
    onRotateId: (Boolean) -> Unit,
    blockClipboard: Boolean,
    onBlockClipboard: (Boolean) -> Unit,
    keepAlive: Boolean,
    onKeepAlive: (Boolean) -> Unit,
    showSystem: Boolean,
    onShowSystem: (Boolean) -> Unit,
    onOpenProfiles: () -> Unit,
    onOpenAutomation: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    onClearCache: () -> Unit,
    onInstallGms: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
    ) {
        ScreenHeader("Settings", "Law Loader ${BuildConfig.VERSION_NAME}")

        SectionHeader("Runtime")
        LawCard(padding = 4) {
            IconRow(
                Icons.Outlined.Layers,
                "Isolation profiles",
                "${state.profiles.size} profiles configured",
                trailing = { Chevron() },
                onClick = onOpenProfiles
            )
            Divider()
            IconRow(
                Icons.Outlined.PlayCircle,
                "Automation rules",
                "${state.rules.count { it.enabled }} of ${state.rules.size} enabled",
                trailing = { Chevron() },
                onClick = onOpenAutomation
            )
            Divider()
            IconRow(
                Icons.Outlined.BugReport,
                "Diagnostics",
                "Run a full sandbox check",
                trailing = { Chevron() },
                onClick = onOpenDiagnostics
            )
            Divider()
            IconRow(
                Icons.Outlined.Storage,
                "Show system apps",
                "Include system packages in the library",
                trailing = { Switch(checked = showSystem, onCheckedChange = onShowSystem) }
            )
            Divider()
            IconRow(
                Icons.Outlined.PlayCircle,
                "Keep clones alive",
                "Restart processes after being killed",
                trailing = { Switch(checked = keepAlive, onCheckedChange = onKeepAlive) }
            )
        }

        Spacer(Modifier.height(18.dp))
        SectionHeader("Privacy")
        LawCard(padding = 4) {
            IconRow(
                Icons.Outlined.Lock,
                "Hide root",
                "Mask su binaries from clones",
                trailing = { Switch(checked = hideRoot, onCheckedChange = onHideRoot) }
            )
            Divider()
            IconRow(
                Icons.Outlined.Lock,
                "Rotate device ID",
                "New identifier per clone",
                trailing = { Switch(checked = rotateId, onCheckedChange = onRotateId) }
            )
            Divider()
            IconRow(
                Icons.Outlined.Lock,
                "Block clipboard",
                "Clones cannot read the host clipboard",
                trailing = { Switch(checked = blockClipboard, onCheckedChange = onBlockClipboard) }
            )
        }

        Spacer(Modifier.height(18.dp))
        SectionHeader("Appearance")
        LawCard(padding = 14) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.Palette,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    "Theme",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("light" to "Light", "dark" to "Dark", "system" to "System").forEach { (id, label) ->
                    val selected = themeMode == id
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(11.dp))
                            .background(
                                if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .clickable { onThemeChange(id) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        SectionHeader("Storage")
        LawCard(padding = 4) {
            IconRow(
                Icons.Outlined.DeleteSweep,
                "Clear host cache",
                "Frees ${MainViewModel.formatBytes(state.cacheBytes)}",
                trailing = { Chevron() },
                onClick = onClearCache
            )
            Divider()
            IconRow(
                Icons.Outlined.Storage,
                "Sandbox data",
                MainViewModel.formatBytes(state.sandboxBytes)
            )
        }

        Spacer(Modifier.height(18.dp))
        SectionHeader("Google services")
        LawCard(padding = 4) {
            IconRow(
                Icons.Outlined.PlayCircle,
                if (state.gmsInstalled) "Google services installed" else "Install Google services",
                if (!state.gmsSupported) "Not supported on this device"
                else if (state.gmsInstalled) "Available to all clones"
                else "Required by apps that depend on GMS",
                trailing = { Chevron() },
                onClick = if (state.gmsSupported && !state.gmsInstalled) onInstallGms else null
            )
        }

        Spacer(Modifier.height(18.dp))
        SectionHeader("About")
        LawCard(padding = 4) {
            IconRow(
                Icons.Outlined.BugReport,
                "Version",
                "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) · BlackBox virtualisation"
            )
        }

        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun Chevron() {
    Icon(
        Icons.Outlined.ChevronRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(18.dp)
    )
}

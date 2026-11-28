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
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lawloader.app.data.CloneApp
import com.lawloader.app.data.IsolationProfile
import com.lawloader.app.ui.LawColors
import com.lawloader.app.ui.MainViewModel
import com.lawloader.app.ui.UiState
import com.lawloader.app.ui.components.AppAvatar
import com.lawloader.app.ui.components.Divider
import com.lawloader.app.ui.components.LawCard
import com.lawloader.app.ui.components.Pill
import com.lawloader.app.ui.components.SectionHeader
import com.lawloader.app.ui.components.StatusPill

private enum class DetailTab(val label: String) { OVERVIEW("Overview"), PERMISSIONS("Permissions"), DATA("Data") }

@Composable
fun DetailScreen(
    packageName: String,
    state: UiState,
    onBack: () -> Unit,
    onLaunch: (String) -> Unit,
    onStop: (String) -> Unit,
    onClearData: (String) -> Unit,
    onUninstall: (String) -> Unit,
    onSetProfile: (String, String) -> Unit
) {
    val clone: CloneApp? = state.clones.firstOrNull { it.packageName == packageName }
    var tab by remember { mutableStateOf(DetailTab.OVERVIEW) }

    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 6.dp)) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                "App settings",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (clone == null) {
            LawCard {
                Text(
                    "This package is not installed in the sandbox.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            return@Column
        }

        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Spacer(Modifier.height(6.dp))
            LawCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppAvatar(clone.label, size = 54, icon = clone.icon)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            clone.label,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            clone.packageName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    StatusPill(clone.running)
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ActionButton(
                        label = if (clone.running) "Stop" else "Launch",
                        icon = if (clone.running) Icons.Outlined.Stop else Icons.Outlined.PlayArrow,
                        primary = true,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (clone.running) onStop(clone.packageName) else onLaunch(clone.packageName)
                    }
                    ActionButton(
                        label = "Clear data",
                        icon = Icons.Outlined.Delete,
                        primary = false,
                        modifier = Modifier.weight(1f)
                    ) { onClearData(clone.packageName) }
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DetailTab.entries.forEach { t ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(11.dp))
                            .background(
                                if (tab == t) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surface
                            )
                            .clickable { tab = t }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            t.label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (tab == t) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            when (tab) {
                DetailTab.OVERVIEW -> OverviewTab(clone, state.profiles, onSetProfile)
                DetailTab.PERMISSIONS -> PermissionsTab()
                DetailTab.DATA -> DataTab(clone, onClearData, onUninstall)
            }

            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun OverviewTab(
    clone: CloneApp,
    profiles: List<IsolationProfile>,
    onSetProfile: (String, String) -> Unit
) {
    SectionHeader("Isolation profile")
    Text(
        "Controls what the clone can see of the host device.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(10.dp))
    profiles.forEach { profile ->
        val selected = profile.id == clone.profileId
        LawCard(
            padding = 13,
            onClick = { onSetProfile(clone.packageName, profile.id) }
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) {
                        Box(
                            Modifier
                                .size(7.dp)
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.onPrimary)
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        profile.name,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        profile.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }

    Spacer(Modifier.height(10.dp))
    SectionHeader("Behaviour")
    LawCard {
        ToggleRow("Fake location", "Report a fixed coordinate", false)
        Divider()
        ToggleRow("Hide root", "Mask su binaries and mounts", true)
        Divider()
        ToggleRow("Allow screenshots", "Clear FLAG_SECURE in this clone", false)
        Divider()
        ToggleRow("Keep alive", "Restart after being killed", false)
    }
}

@Composable
private fun PermissionsTab() {
    SectionHeader("Granted at clone level")
    Text(
        "These are answered by the sandbox, not the host.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(10.dp))
    LawCard {
        PermissionRow("Location", "Approximate only", LawColors.Warn)
        Divider()
        PermissionRow("Storage", "Scoped to clone directory", LawColors.Ok)
        Divider()
        PermissionRow("Contacts", "Empty address book", LawColors.Ok)
        Divider()
        PermissionRow("Camera", "Blocked", LawColors.Bad)
    }
}

@Composable
private fun DataTab(
    clone: CloneApp,
    onClearData: (String) -> Unit,
    onUninstall: (String) -> Unit
) {
    SectionHeader("Storage breakdown")
    Text(
        "Clone data lives in its own directory.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(10.dp))
    LawCard {
        DataRow("App code", "read-only")
        Divider()
        DataRow("User data", "writable")
        Divider()
        DataRow("Cache", "clearable")
    }

    Spacer(Modifier.height(20.dp))
    SectionHeader("Danger zone")
    Text(
        "These actions cannot be undone.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(10.dp))
    LawCard(padding = 0) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClearData(clone.packageName) }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Clear clone data",
                style = MaterialTheme.typography.bodyLarge,
                color = LawColors.Warn,
                modifier = Modifier.weight(1f)
            )
        }
        Divider()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onUninstall(clone.packageName) }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Uninstall clone",
                style = MaterialTheme.typography.bodyLarge,
                color = LawColors.Bad,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ActionButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    primary: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (primary) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surfaceVariant
            )
            .clickable { onClick() }
            .padding(vertical = 11.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (primary) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(17.dp)
        )
        Spacer(Modifier.width(7.dp))
        Text(
            label,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (primary) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ToggleRow(title: String, subtitle: String, initial: Boolean) {
    var checked by remember { mutableStateOf(initial) }
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = { checked = it })
    }
}

@Composable
private fun PermissionRow(title: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Pill(value, color, color.copy(alpha = 0.12f))
    }
}

@Composable
private fun DataRow(title: String, note: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Text(
            note,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

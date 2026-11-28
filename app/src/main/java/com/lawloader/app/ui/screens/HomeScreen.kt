package com.lawloader.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lawloader.app.data.CloneApp
import com.lawloader.app.ui.LawColors
import com.lawloader.app.ui.MainViewModel
import com.lawloader.app.ui.UiState
import com.lawloader.app.ui.components.AppAvatar
import com.lawloader.app.ui.components.LawCard
import com.lawloader.app.ui.components.Pill
import com.lawloader.app.ui.components.ScreenHeader
import com.lawloader.app.ui.components.SectionHeader
import com.lawloader.app.ui.components.StatTile
import com.lawloader.app.ui.components.StatusPill

@Composable
fun HomeScreen(
    state: UiState,
    onOpenLibrary: () -> Unit,
    onOpenProfiles: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    onOpenLogs: () -> Unit,
    onOpenRuntime: () -> Unit,
    onOpenDetail: (String) -> Unit,
    onLaunch: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
    ) {
        ScreenHeader(
            title = "Good morning",
            subtitle = "${state.clones.count { it.running }} running · ${state.clones.size} total"
        )

        RuntimeHero(state)

        Spacer(Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile(
                label = "Clones",
                value = state.clones.size.toString(),
                modifier = Modifier.weight(1f),
                onClick = onOpenLibrary
            )
            StatTile(
                label = "Running",
                value = state.clones.count { it.running }.toString(),
                modifier = Modifier.weight(1f),
                accent = LawColors.Ok,
                onClick = onOpenRuntime
            )
            StatTile(
                label = "Profiles",
                value = state.profiles.size.toString(),
                modifier = Modifier.weight(1f),
                onClick = onOpenProfiles
            )
        }

        Spacer(Modifier.height(20.dp))
        SectionHeader("Quick actions")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickAction("Clone app", Icons.Outlined.ContentCopy, Modifier.weight(1f), onOpenLibrary)
            QuickAction("Profiles", Icons.Outlined.Layers, Modifier.weight(1f), onOpenProfiles)
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickAction("Diagnose", Icons.Outlined.BugReport, Modifier.weight(1f), onOpenDiagnostics)
            QuickAction("Logs", Icons.Outlined.Description, Modifier.weight(1f), onOpenLogs)
        }

        Spacer(Modifier.height(20.dp))
        SectionHeader("Storage")
        LawCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.Storage,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "Sandbox data",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        "${MainViewModel.formatBytes(state.sandboxBytes)} used · cache ${MainViewModel.formatBytes(state.cacheBytes)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        SectionHeader("Recent", action = "See all", onAction = onOpenLibrary)
        if (state.clones.isEmpty()) {
            LawCard {
                Text(
                    "No clones yet. Open the library and clone a package to get started.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            state.clones.take(3).forEach { clone ->
                CloneRow(clone, onClick = { onOpenDetail(clone.packageName) }, onLaunch = { onLaunch(clone.packageName) })
                Spacer(Modifier.height(8.dp))
            }
        }

        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun RuntimeHero(state: UiState) {
    val running = state.clones.count { it.running }
    val healthy = running > 0
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    listOf(LawColors.Accent, LawColors.AccentDeep)
                )
            )
            .padding(18.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.Bolt,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        if (healthy) "Runtime active" else "Runtime idle",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        if (healthy) "Sandbox healthy" else "No clones running",
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 12.sp
                    )
                }
                Pill(
                    text = if (healthy) "LIVE" else "IDLE",
                    color = Color.White,
                    background = Color.White.copy(alpha = 0.2f)
                )
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                HeroStat("Clones", state.clones.size.toString())
                HeroStat("Running", running.toString())
                HeroStat("Profiles", state.profiles.size.toString())
            }
        }
    }
}

@Composable
private fun HeroStat(label: String, value: String) {
    Column {
        Text(value, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(label, color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
    }
}

@Composable
private fun QuickAction(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    LawCard(modifier = modifier, padding = 14, onClick = onClick) {
        Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.height(8.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun CloneRow(clone: CloneApp, onClick: () -> Unit, onLaunch: () -> Unit) {
    LawCard(padding = 12, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppAvatar(clone.label, icon = clone.icon)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    clone.label,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "${clone.packageName} · ${clone.profileId} profile",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(8.dp))
            StatusPill(clone.running)
        }
    }
}

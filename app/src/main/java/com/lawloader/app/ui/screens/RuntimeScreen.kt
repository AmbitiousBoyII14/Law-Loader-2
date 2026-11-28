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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lawloader.app.data.CloneApp
import com.lawloader.app.ui.LawColors
import com.lawloader.app.ui.UiState
import com.lawloader.app.ui.components.AppAvatar
import com.lawloader.app.ui.components.EmptyState
import com.lawloader.app.ui.components.LawCard
import com.lawloader.app.ui.components.Pill
import com.lawloader.app.ui.components.ScreenHeader
import com.lawloader.app.ui.components.StatTile
import com.lawloader.app.ui.components.StatusPill

@Composable
fun RuntimeScreen(
    state: UiState,
    onStop: (String) -> Unit,
    onLaunch: (String) -> Unit,
    onOpenDetail: (String) -> Unit
) {
    val running = state.clones.filter { it.running }
    val stopped = state.clones.filterNot { it.running }

    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        ScreenHeader("Runtime", "Live process monitor")

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile("Processes", running.size.toString(), Modifier.weight(1f))
            StatTile("Clones", state.clones.size.toString(), Modifier.weight(1f), accent = LawColors.AccentDeep)
            StatTile("Stopped", stopped.size.toString(), Modifier.weight(1f), accent = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Spacer(Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (state.clones.isEmpty()) {
                item { EmptyState("No clones", "Clone a package to see it here.") }
            }
            if (running.isNotEmpty()) {
                item {
                    Text(
                        "ACTIVE",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                    )
                }
                items(running, key = { it.packageName }) { clone ->
                    ProcessCard(clone, onStop, onLaunch, onOpenDetail)
                }
            }
            if (stopped.isNotEmpty()) {
                item {
                    Text(
                        "STOPPED",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 12.dp, bottom = 2.dp)
                    )
                }
                items(stopped, key = { it.packageName }) { clone ->
                    ProcessCard(clone, onStop, onLaunch, onOpenDetail)
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun ProcessCard(
    clone: CloneApp,
    onStop: (String) -> Unit,
    onLaunch: (String) -> Unit,
    onOpenDetail: (String) -> Unit
) {
    LawCard(padding = 13, onClick = { onOpenDetail(clone.packageName) }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppAvatar(clone.label, size = 40, icon = clone.icon)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    clone.label,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    "user ${clone.userId} · ${clone.profileId}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StatusPill(clone.running)
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MiniAction(
                if (clone.running) "Stop" else "Start",
                Modifier.weight(1f)
            ) { if (clone.running) onStop(clone.packageName) else onLaunch(clone.packageName) }
            MiniAction("Details", Modifier.weight(1f)) { onOpenDetail(clone.packageName) }
        }
    }
}

@Composable
private fun MiniAction(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable { onClick() }
            .padding(vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

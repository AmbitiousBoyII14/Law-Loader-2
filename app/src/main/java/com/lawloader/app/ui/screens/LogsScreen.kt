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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lawloader.app.data.AppLog
import com.lawloader.app.data.LogEntry
import com.lawloader.app.data.LogLevel
import com.lawloader.app.ui.LawColors
import com.lawloader.app.ui.UiState
import com.lawloader.app.ui.components.EmptyState
import com.lawloader.app.ui.components.LawCard
import com.lawloader.app.ui.components.ScreenHeader

@Composable
fun LogsScreen(state: UiState, onRefresh: () -> Unit) {
    var filter by remember { mutableStateOf<LogLevel?>(null) }

    val visible = state.logs.filter { filter == null || it.level == filter }

    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        ScreenHeader("Logs", "Runtime forensics")

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LevelChip("All", filter == null) { filter = null }
            LevelChip("Info", filter == LogLevel.INFO) { filter = LogLevel.INFO }
            LevelChip("Warn", filter == LogLevel.WARN) { filter = LogLevel.WARN }
            LevelChip("Error", filter == LogLevel.ERROR) { filter = LogLevel.ERROR }
        }

        Spacer(Modifier.height(14.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (visible.isEmpty()) {
                item { EmptyState("No entries", "Nothing has been logged at this level yet.") }
            }
            items(visible, key = { "${it.timestamp}-${it.message.hashCode()}" }) { entry ->
                LogRow(entry)
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun LevelChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surface
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 7.dp)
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

@Composable
private fun LogRow(entry: LogEntry) {
    val (color, soft) = when (entry.level) {
        LogLevel.INFO -> LawColors.Accent to LawColors.AccentSoft
        LogLevel.WARN -> LawColors.Warn to LawColors.WarnSoft
        LogLevel.ERROR -> LawColors.Bad to LawColors.BadSoft
    }
    LawCard(padding = 11) {
        Row(verticalAlignment = Alignment.Top) {
            Text(
                AppLog.formatTime(entry),
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(5.dp))
                    .background(soft)
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            ) {
                Text(
                    entry.level.name.take(1),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    entry.tag,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = color
                )
                Text(
                    entry.message,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

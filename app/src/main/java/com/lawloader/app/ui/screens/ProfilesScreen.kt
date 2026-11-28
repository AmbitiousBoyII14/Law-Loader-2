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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lawloader.app.data.IsolationProfile
import com.lawloader.app.data.ProfileKind
import com.lawloader.app.ui.LawColors
import com.lawloader.app.ui.UiState
import com.lawloader.app.ui.components.BackHeader
import com.lawloader.app.ui.components.LawCard
import com.lawloader.app.ui.components.Pill
import com.lawloader.app.ui.components.ScreenHeader

@Composable
fun ProfilesScreen(
    state: UiState,
    usage: (String) -> Int,
    onCreateProfile: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
    ) {
        BackHeader("Isolation profiles", onBack)
        ScreenHeader(
            "Profiles",
            "A profile is a reusable set of sandbox rules. Assign one to any clone instead of toggling a dozen switches each time."
        )

        state.profiles.forEach { profile ->
            ProfileCard(profile, usage(profile.id))
            Spacer(Modifier.height(10.dp))
        }

        Spacer(Modifier.height(6.dp))
        LawCard(padding = 15, onClick = onCreateProfile) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.Add,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        "Create profile",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        "Start from Strict and adjust",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun ProfileCard(profile: IsolationProfile, usage: Int) {
    val accent = when (profile.kind) {
        ProfileKind.STRICT -> LawColors.Accent
        ProfileKind.BALANCED -> LawColors.Ok
        ProfileKind.DEV -> LawColors.Warn
    }
    LawCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(accent)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                profile.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            if (profile.builtIn && profile.id == "strict") {
                Pill("Default", accent, accent.copy(alpha = 0.12f))
            } else {
                Pill(
                    if (usage == 1) "1 clone" else "$usage clones",
                    MaterialTheme.colorScheme.onSurfaceVariant,
                    MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            profile.description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            profile.traits.take(4).forEach { trait ->
                Pill(trait, accent, accent.copy(alpha = 0.10f))
            }
        }
    }
}

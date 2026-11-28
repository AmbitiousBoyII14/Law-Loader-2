package com.lawloader.app.data

import android.graphics.drawable.Drawable

/** A package that exists on the host device and can be cloned. */
data class HostApp(
    val label: String,
    val packageName: String,
    val icon: Drawable?,
    val isSystem: Boolean,
    val sizeBytes: Long
)

/** A package installed inside a sandbox user (a "clone"). */
data class CloneApp(
    val label: String,
    val packageName: String,
    val icon: Drawable?,
    val userId: Int,
    val profileId: String,
    val running: Boolean
)

enum class ProfileKind { STRICT, BALANCED, DEV }

data class IsolationProfile(
    val id: String,
    val name: String,
    val kind: ProfileKind,
    val description: String,
    val traits: List<String>,
    val builtIn: Boolean = false
)

enum class TriggerKind { APP_BACKGROUND, CLONE_CREATED, SCHEDULE, PROCESS_CRASH }

data class AutomationRule(
    val id: String,
    val name: String,
    val trigger: TriggerKind,
    val triggerLabel: String,
    val actionLabel: String,
    val enabled: Boolean
)

enum class LogLevel { INFO, WARN, ERROR }

data class LogEntry(
    val timestamp: Long,
    val level: LogLevel,
    val tag: String,
    val message: String
)

enum class CheckState { PASS, WARN, FAIL }

data class DiagnosticCheck(
    val title: String,
    val detail: String,
    val state: CheckState
)

data class DiagnosticsReport(
    val score: Int,
    val checks: List<DiagnosticCheck>
) {
    val passed get() = checks.count { it.state == CheckState.PASS }
    val warned get() = checks.count { it.state == CheckState.WARN }
    val failed get() = checks.count { it.state == CheckState.FAIL }
    val headline: String
        get() = when {
            failed > 0 -> "Needs attention"
            warned > 0 -> "Mostly healthy"
            else -> "Healthy"
        }
}

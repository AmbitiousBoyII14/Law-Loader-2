package com.lawloader.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lawloader.app.data.AppLog
import com.lawloader.app.data.AutomationRule
import com.lawloader.app.data.CheckState
import com.lawloader.app.data.CloneApp
import com.lawloader.app.data.DiagnosticCheck
import com.lawloader.app.data.DiagnosticsReport
import com.lawloader.app.data.HostApp
import com.lawloader.app.data.IsolationProfile
import com.lawloader.app.data.LogEntry
import com.lawloader.app.data.Prefs
import com.lawloader.app.data.ProfileKind
import com.lawloader.app.data.Repository
import com.lawloader.app.data.TriggerKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class UiState(
    val loading: Boolean = true,
    val hostApps: List<HostApp> = emptyList(),
    val clones: List<CloneApp> = emptyList(),
    val profiles: List<IsolationProfile> = emptyList(),
    val rules: List<AutomationRule> = emptyList(),
    val logs: List<LogEntry> = emptyList(),
    val diagnostics: DiagnosticsReport? = null,
    val sandboxBytes: Long = 0L,
    val cacheBytes: Long = 0L,
    val userId: Int = 0,
    val gmsInstalled: Boolean = false,
    val gmsSupported: Boolean = false,
    val hasAllFiles: Boolean = false,
    val themeMode: String = "system",
    val message: String? = null
)

class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val prefs = Prefs(app)
    private val repo = Repository(prefs)

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        AppLog.info("Boot", "Law Loader ${com.lawloader.app.BuildConfig.VERSION_NAME} starting")
        refreshAll()
    }

    // ------------------------------------------------------------ refresh

    fun refreshAll() {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true)
            val snapshot = withContext(Dispatchers.IO) {
                val userId = repo.ensureUser()
                prefs.activeUserId = userId
                val host = repo.hostApps(prefs.showSystemApps)
                val clones = repo.clones(userId)
                AppLog.info("Boot", "Sandbox user $userId, ${clones.size} clones, ${host.size} host packages")
                Snapshot(
                    userId = userId,
                    host = host,
                    clones = clones,
                    sandbox = repo.sandboxBytes(),
                    cache = repo.hostCacheBytes(),
                    gmsInstalled = repo.gmsInstalled(userId),
                    gmsSupported = repo.gmsSupported(),
                    hasAllFiles = repo.hasAllFilesAccess()
                )
            }
            _state.value = _state.value.copy(
                loading = false,
                userId = snapshot.userId,
                hostApps = snapshot.host,
                clones = snapshot.clones,
                sandboxBytes = snapshot.sandbox,
                cacheBytes = snapshot.cache,
                gmsInstalled = snapshot.gmsInstalled,
                gmsSupported = snapshot.gmsSupported,
                hasAllFiles = snapshot.hasAllFiles,
                profiles = buildProfiles(),
                rules = buildRules(),
                logs = AppLog.snapshot().reversed(),
                themeMode = prefs.themeMode
            )
        }
    }

    private data class Snapshot(
        val userId: Int,
        val host: List<HostApp>,
        val clones: List<CloneApp>,
        val sandbox: Long,
        val cache: Long,
        val gmsInstalled: Boolean,
        val gmsSupported: Boolean,
        val hasAllFiles: Boolean
    )

    fun refreshLogs() {
        _state.value = _state.value.copy(logs = AppLog.snapshot().reversed())
    }

    // ------------------------------------------------------------ actions

    fun clone(packageName: String) {
        viewModelScope.launch {
            val userId = _state.value.userId
            val result = withContext(Dispatchers.IO) { repo.cloneFromHost(packageName, userId) }
            _state.value = _state.value.copy(
                message = result.fold(
                    onSuccess = { "Cloned $it" },
                    onFailure = { "Clone failed: ${it.message}" }
                )
            )
            refreshAll()
        }
    }

    fun installFile(file: File) {
        viewModelScope.launch {
            val userId = _state.value.userId
            val result = withContext(Dispatchers.IO) { repo.installFromFile(file, userId) }
            _state.value = _state.value.copy(
                message = result.fold(
                    onSuccess = { "Installed $it" },
                    onFailure = { "Install failed: ${it.message}" }
                )
            )
            refreshAll()
        }
    }

    fun launch(packageName: String) {
        viewModelScope.launch {
            val userId = _state.value.userId
            val ok = withContext(Dispatchers.IO) { repo.launch(packageName, userId) }
            if (!ok) {
                _state.value = _state.value.copy(message = "Could not start $packageName")
            }
            refreshAll()
        }
    }

    fun stop(packageName: String) {
        viewModelScope.launch {
            val userId = _state.value.userId
            withContext(Dispatchers.IO) { repo.stop(packageName, userId) }
            refreshAll()
        }
    }

    fun clearData(packageName: String) {
        viewModelScope.launch {
            val userId = _state.value.userId
            withContext(Dispatchers.IO) { repo.clearData(packageName, userId) }
            _state.value = _state.value.copy(message = "Cleared data for $packageName")
            refreshAll()
        }
    }

    fun uninstall(packageName: String) {
        viewModelScope.launch {
            val userId = _state.value.userId
            withContext(Dispatchers.IO) { repo.uninstall(packageName, userId) }
            _state.value = _state.value.copy(message = "Uninstalled $packageName")
            refreshAll()
        }
    }

    fun setProfile(packageName: String, profileId: String) {
        prefs.setProfileFor(packageName, profileId)
        AppLog.info("Profiles", "$packageName assigned profile $profileId")
        refreshAll()
    }

    fun clearCache() {
        viewModelScope.launch {
            val freed = withContext(Dispatchers.IO) { repo.clearHostCache() }
            _state.value = _state.value.copy(message = "Freed ${formatBytes(freed)}")
            refreshAll()
        }
    }

    fun installGms() {
        viewModelScope.launch {
            val userId = _state.value.userId
            val ok = withContext(Dispatchers.IO) { repo.installGms(userId) }
            _state.value = _state.value.copy(
                message = if (ok) "Google services installed" else "Google services install failed"
            )
            refreshAll()
        }
    }

    fun consumeMessage() {
        _state.value = _state.value.copy(message = null)
    }

    fun notify(text: String) {
        _state.value = _state.value.copy(message = text)
    }

    /** Rule enablement is persisted so a toggle survives a restart. */
    fun toggleRule(ruleId: String, enabled: Boolean) {
        val updated = _state.value.rules.map {
            if (it.id == ruleId) it.copy(enabled = enabled) else it
        }
        _state.value = _state.value.copy(rules = updated)
        prefs.setRulesJson(updated.joinToString(";") { "${it.id}=${it.enabled}" })
        AppLog.info("Automation", "Rule $ruleId ${if (enabled) "enabled" else "disabled"}")
    }

    // ---------------------------------------------------------- settings

    fun setTheme(mode: String) {
        prefs.themeMode = mode
        _state.value = _state.value.copy(themeMode = mode)
    }

    fun themeMode(): String = _state.value.themeMode

    fun setHideRoot(v: Boolean) { prefs.hideRoot = v; refreshAll() }
    fun setRotateId(v: Boolean) { prefs.rotateDeviceId = v; refreshAll() }
    fun setBlockClipboard(v: Boolean) { prefs.blockClipboard = v; refreshAll() }
    fun setKeepAlive(v: Boolean) { prefs.keepClonesAlive = v; refreshAll() }
    fun setShowSystem(v: Boolean) { prefs.showSystemApps = v; refreshAll() }

    fun hideRoot() = prefs.hideRoot
    fun rotateId() = prefs.rotateDeviceId
    fun blockClipboard() = prefs.blockClipboard
    fun keepAlive() = prefs.keepClonesAlive
    fun showSystem() = prefs.showSystemApps

    // ---------------------------------------------------------- profiles

    private fun buildProfiles(): List<IsolationProfile> {
        val builtIn = listOf(
            IsolationProfile(
                id = "strict",
                name = "Strict",
                kind = ProfileKind.STRICT,
                description = "Maximum separation. Fresh identifiers, no sensors, no root visibility.",
                traits = listOf("Fresh device ID", "No root", "Sensors off", "No clipboard"),
                builtIn = true
            ),
            IsolationProfile(
                id = "balanced",
                name = "Balanced",
                kind = ProfileKind.BALANCED,
                description = "Everyday use. Fresh identifiers but hardware features stay available.",
                traits = listOf("Fresh device ID", "Sensors on", "Clipboard"),
                builtIn = true
            ),
            IsolationProfile(
                id = "dev",
                name = "Dev",
                kind = ProfileKind.DEV,
                description = "For debugging. Full host access and verbose logging.",
                traits = listOf("Host IDs", "Root visible", "Verbose logs"),
                builtIn = true
            )
        )
        val custom = prefs.customProfiles().map { id ->
            IsolationProfile(
                id = id,
                name = id.replaceFirstChar { it.uppercase() },
                kind = ProfileKind.BALANCED,
                description = "Custom profile derived from Balanced.",
                traits = listOf("Custom"),
                builtIn = false
            )
        }
        return builtIn + custom
    }

    fun createProfile(name: String) {
        val id = name.lowercase().replace(Regex("[^a-z0-9]"), "_").ifBlank { "profile" }
        prefs.addCustomProfile(id)
        AppLog.info("Profiles", "Created profile $id")
        refreshAll()
    }

    fun profileUsage(profileId: String): Int =
        _state.value.clones.count { it.profileId == profileId }

    // -------------------------------------------------------- automation

    private fun buildRules(): List<AutomationRule> {
        val saved = prefs.rulesJson()
            .split(";")
            .filter { it.contains("=") }
            .associate { it.substringBefore("=") to it.substringAfter("=").toBoolean() }

        fun enabled(id: String, default: Boolean) = saved[id] ?: default

        return listOf(
            AutomationRule(
                id = "freeze_bg",
                name = "Freeze on background",
                trigger = TriggerKind.APP_BACKGROUND,
                triggerLabel = "App goes to background",
                actionLabel = "Freeze process",
                enabled = enabled("freeze_bg", true)
            ),
            AutomationRule(
                id = "strict_first",
                name = "Strict on first launch",
                trigger = TriggerKind.CLONE_CREATED,
                triggerLabel = "New clone created",
                actionLabel = "Apply Strict profile",
                enabled = enabled("strict_first", true)
            ),
            AutomationRule(
                id = "cache_weekly",
                name = "Clear cache weekly",
                trigger = TriggerKind.SCHEDULE,
                triggerLabel = "Every Sunday 03:00",
                actionLabel = "Clear clone cache",
                enabled = enabled("cache_weekly", true)
            ),
            AutomationRule(
                id = "crash_alert",
                name = "Alert on crash",
                trigger = TriggerKind.PROCESS_CRASH,
                triggerLabel = "Process exits abnormally",
                actionLabel = "Notify and save log",
                enabled = enabled("crash_alert", false)
            )
        )
    }

    // ------------------------------------------------------- diagnostics

    fun runDiagnostics() {
        viewModelScope.launch {
            val report = withContext(Dispatchers.IO) { buildDiagnostics() }
            _state.value = _state.value.copy(diagnostics = report)
            AppLog.info("Diagnostics", "Score ${report.score}, ${report.failed} failures")
        }
    }

    private fun buildDiagnostics(): DiagnosticsReport {
        val checks = mutableListOf<DiagnosticCheck>()
        val s = _state.value

        // 0. Boot stages. This is the check that would have named the 5.0.0
        //    crash: the engine failed at class-load time and every other
        //    check reported a symptom rather than the cause.
        val bootFailure = com.lawloader.app.Boot.firstFailure()
        checks += if (bootFailure == null) {
            DiagnosticCheck(
                "Startup",
                "All ${com.lawloader.app.Boot.snapshot().size} boot stages passed",
                CheckState.PASS
            )
        } else {
            DiagnosticCheck(
                "Startup",
                "Failed at '${bootFailure.stage.label}': ${bootFailure.detail}",
                CheckState.FAIL
            )
        }

        // 1. Sandbox initialised
        val users = repo.users()
        checks += if (users.isNotEmpty()) {
            DiagnosticCheck("Sandbox initialised", "User ${users.first()} reachable", CheckState.PASS)
        } else {
            DiagnosticCheck("Sandbox initialised", "No sandbox user could be created", CheckState.FAIL)
        }

        // 2. Storage writable
        checks += if (repo.externalStorageWritable()) {
            DiagnosticCheck("Storage writable", "External storage is writable", CheckState.PASS)
        } else {
            DiagnosticCheck("Storage writable", "External storage is not writable", CheckState.FAIL)
        }

        // 3. All-files access
        checks += if (s.hasAllFiles) {
            DiagnosticCheck("All-files access", "Granted", CheckState.PASS)
        } else {
            DiagnosticCheck("All-files access", "Not granted — clones may fail to read data", CheckState.WARN)
        }

        // 4. Profiles valid
        val profileIds = s.profiles.map { it.id }.toSet()
        val orphaned = s.clones.filter { it.profileId !in profileIds }
        checks += if (orphaned.isEmpty()) {
            DiagnosticCheck("Profiles valid", "${s.profiles.size} profiles, no orphaned assignments", CheckState.PASS)
        } else {
            DiagnosticCheck(
                "Profiles valid",
                "${orphaned.size} clone(s) reference a missing profile",
                CheckState.WARN
            )
        }

        // 5. Clones present
        checks += if (s.clones.isNotEmpty()) {
            DiagnosticCheck("Clones present", "${s.clones.size} clone(s) installed", CheckState.PASS)
        } else {
            DiagnosticCheck("Clones present", "No clones installed yet", CheckState.WARN)
        }

        // 6. Google services
        checks += when {
            !s.gmsSupported -> DiagnosticCheck("Google services", "Not supported on this device", CheckState.WARN)
            s.gmsInstalled -> DiagnosticCheck("Google services", "Installed in sandbox", CheckState.PASS)
            else -> DiagnosticCheck("Google services", "Not installed — apps needing GMS will fail", CheckState.WARN)
        }

        // 7. Log pipeline
        checks += if (s.logs.isNotEmpty()) {
            DiagnosticCheck("Log pipeline", "${s.logs.size} entries captured", CheckState.PASS)
        } else {
            DiagnosticCheck("Log pipeline", "No entries captured yet", CheckState.WARN)
        }

        val total = checks.size
        val score = if (total == 0) 0 else {
            val points = checks.sumOf { check ->
                when (check.state) {
                    CheckState.PASS -> 100L
                    CheckState.WARN -> 50L
                    CheckState.FAIL -> 0L
                }
            }
            (points / total).toInt()
        }
        return DiagnosticsReport(score, checks)
    }

    companion object {
        fun formatBytes(bytes: Long): String = when {
            bytes >= 1_073_741_824 -> String.format("%.1f GB", bytes / 1_073_741_824.0)
            bytes >= 1_048_576 -> String.format("%.0f MB", bytes / 1_048_576.0)
            bytes >= 1024 -> String.format("%.0f KB", bytes / 1024.0)
            else -> "$bytes B"
        }
    }
}

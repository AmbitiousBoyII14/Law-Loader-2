package com.lawloader.app.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

/**
 * Single owner of persisted settings. The old app scattered preferences across
 * three different stores with three different key schemes; this replaces them.
 */
class Prefs(context: Context) {

    private val sp: SharedPreferences =
        context.getSharedPreferences("law_loader_settings", Context.MODE_PRIVATE)

    var themeMode: String
        get() = sp.getString(KEY_THEME, "system") ?: "system"
        set(v) = sp.edit { putString(KEY_THEME, v) }

    var hideRoot: Boolean
        get() = sp.getBoolean(KEY_HIDE_ROOT, false)
        set(v) = sp.edit { putBoolean(KEY_HIDE_ROOT, v) }

    var rotateDeviceId: Boolean
        get() = sp.getBoolean(KEY_ROTATE_ID, true)
        set(v) = sp.edit { putBoolean(KEY_ROTATE_ID, v) }

    var blockClipboard: Boolean
        get() = sp.getBoolean(KEY_BLOCK_CLIP, false)
        set(v) = sp.edit { putBoolean(KEY_BLOCK_CLIP, v) }

    var keepClonesAlive: Boolean
        get() = sp.getBoolean(KEY_KEEP_ALIVE, false)
        set(v) = sp.edit { putBoolean(KEY_KEEP_ALIVE, v) }

    var showSystemApps: Boolean
        get() = sp.getBoolean(KEY_SHOW_SYSTEM, false)
        set(v) = sp.edit { putBoolean(KEY_SHOW_SYSTEM, v) }

    var activeUserId: Int
        get() = sp.getInt(KEY_ACTIVE_USER, 0)
        set(v) = sp.edit { putInt(KEY_ACTIVE_USER, v) }

    /** Profile assignment per package, stored as "pkg=profileId" pairs. */
    fun profileFor(packageName: String): String =
        sp.getString("profile_$packageName", "strict") ?: "strict"

    fun setProfileFor(packageName: String, profileId: String) =
        sp.edit { putString("profile_$packageName", profileId) }

    fun customProfiles(): Set<String> =
        sp.getStringSet(KEY_CUSTOM_PROFILES, emptySet()) ?: emptySet()

    fun addCustomProfile(id: String) =
        sp.edit { putStringSet(KEY_CUSTOM_PROFILES, customProfiles() + id) }

    fun removeCustomProfile(id: String) =
        sp.edit { putStringSet(KEY_CUSTOM_PROFILES, customProfiles() - id) }

    fun rulesJson(): String = sp.getString(KEY_RULES, "") ?: ""

    fun setRulesJson(json: String) = sp.edit { putString(KEY_RULES, json) }

    private companion object {
        const val KEY_THEME = "theme_mode"
        const val KEY_HIDE_ROOT = "hide_root"
        const val KEY_ROTATE_ID = "rotate_device_id"
        const val KEY_BLOCK_CLIP = "block_clipboard"
        const val KEY_KEEP_ALIVE = "keep_clones_alive"
        const val KEY_SHOW_SYSTEM = "show_system_apps"
        const val KEY_ACTIVE_USER = "active_user_id"
        const val KEY_CUSTOM_PROFILES = "custom_profiles"
        const val KEY_RULES = "automation_rules"
    }
}

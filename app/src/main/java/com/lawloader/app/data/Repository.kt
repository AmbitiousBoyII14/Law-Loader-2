package com.lawloader.app.data

import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Environment
import android.util.Log
import top.niunaijun.blackbox.BlackBoxCore
import top.niunaijun.blackbox.utils.AbiUtils
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/**
 * The only place in the app that talks to the virtualisation engine.
 *
 * Every value returned here is read from the engine or the filesystem. Nothing
 * is synthesised: if the engine cannot answer, the caller gets an empty list or
 * a null, and the UI shows an empty state rather than an invented number.
 */
class Repository(private val prefs: Prefs) {

    private val core get() = BlackBoxCore.get()

    /**
     * Packages launched through this app during the current process lifetime.
     * The engine exposes no "is this clone alive" query, so we report only what
     * we actually started and never claim a process is running on a guess.
     */
    private val launchedThisSession = ConcurrentHashMap.newKeySet<String>()

    fun isRunning(packageName: String): Boolean = launchedThisSession.contains(packageName)

    // ---------------------------------------------------------------- users

    fun users(): List<Int> = try {
        core.users.map { it.id }
    } catch (t: Throwable) {
        AppLog.error("Engine", "users() failed: ${t.message}")
        emptyList()
    }

    fun ensureUser(): Int {
        val existing = users()
        if (existing.isNotEmpty()) return existing.first()
        return try {
            val created = core.createUser(0)
            AppLog.info("Engine", "Created sandbox user ${created.id}")
            created.id
        } catch (t: Throwable) {
            AppLog.error("Engine", "createUser failed: ${t.message}")
            0
        }
    }

    // ------------------------------------------------------- host packages

    fun hostApps(includeSystem: Boolean): List<HostApp> {
        val pm = BlackBoxCore.getPackageManager() ?: return emptyList()
        val result = mutableListOf<HostApp>()
        val installed = try {
            pm.getInstalledApplications(0)
        } catch (t: Throwable) {
            AppLog.error("Engine", "getInstalledApplications failed: ${t.message}")
            return emptyList()
        }
        for (info in installed) {
            try {
                val isSystem = (info.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                if (isSystem && !includeSystem) continue
                if (core.isBlackBoxApp(info.packageName)) continue
                val sourceDir = info.sourceDir ?: continue
                if (!AbiUtils.isSupport(File(sourceDir))) continue

                result += HostApp(
                    label = labelOf(pm, info),
                    packageName = info.packageName,
                    icon = iconOf(pm, info),
                    isSystem = isSystem,
                    sizeBytes = File(sourceDir).length()
                )
            } catch (t: Throwable) {
                Log.w("Repository", "skip ${info.packageName}: ${t.message}")
            }
        }
        return result.sortedBy { it.label.lowercase() }
    }

    private fun labelOf(pm: PackageManager, info: ApplicationInfo): String = try {
        pm.getApplicationLabel(info).toString()
    } catch (t: Throwable) {
        info.packageName
    }

    private fun iconOf(pm: PackageManager, info: ApplicationInfo): Drawable? = try {
        pm.getApplicationIcon(info)
    } catch (t: Throwable) {
        null
    }

    // ------------------------------------------------------------- clones

    fun clones(userId: Int): List<CloneApp> {
        val pm = BlackBoxCore.getPackageManager() ?: return emptyList()
        val installed = try {
            core.getInstalledApplications(0, userId)
        } catch (t: Throwable) {
            AppLog.error("Engine", "getInstalledApplications(user=$userId) failed: ${t.message}")
            return emptyList()
        }
        return installed.mapNotNull { info ->
            try {
                CloneApp(
                    label = labelOf(pm, info),
                    packageName = info.packageName,
                    icon = iconOf(pm, info),
                    userId = userId,
                    profileId = prefs.profileFor(info.packageName),
                    running = isRunning(info.packageName)
                )
            } catch (t: Throwable) {
                null
            }
        }.sortedBy { it.label.lowercase() }
    }

    fun isInstalled(packageName: String, userId: Int): Boolean = try {
        core.isInstalled(packageName, userId)
    } catch (t: Throwable) {
        false
    }

    // ------------------------------------------------------------ actions

    fun cloneFromHost(packageName: String, userId: Int): Result<String> = try {
        val res = core.installPackageAsUser(packageName, userId)
        if (res.success) {
            AppLog.info("Install", "$packageName cloned into user $userId")
            Result.success(packageName)
        } else {
            AppLog.error("Install", "$packageName failed: ${res.msg}")
            Result.failure(IllegalStateException(res.msg ?: "install failed"))
        }
    } catch (t: Throwable) {
        AppLog.error("Install", "$packageName threw: ${t.message}")
        Result.failure(t)
    }

    fun installFromFile(file: File, userId: Int): Result<String> = try {
        val res = core.installPackageAsUser(file, userId)
        if (res.success) {
            AppLog.info("Install", "${file.name} installed into user $userId")
            Result.success(res.packageName ?: file.name)
        } else {
            AppLog.error("Install", "${file.name} failed: ${res.msg}")
            Result.failure(IllegalStateException(res.msg ?: "install failed"))
        }
    } catch (t: Throwable) {
        AppLog.error("Install", "${file.name} threw: ${t.message}")
        Result.failure(t)
    }

    fun launch(packageName: String, userId: Int): Boolean = try {
        val ok = core.launchApk(packageName, userId)
        if (ok) {
            launchedThisSession.add(packageName)
            AppLog.info("Launch", "$packageName started in user $userId")
        } else {
            AppLog.warn("Launch", "$packageName refused to start")
        }
        ok
    } catch (t: Throwable) {
        AppLog.error("Launch", "$packageName threw: ${t.message}")
        false
    }

    fun stop(packageName: String, userId: Int) {
        try {
            core.stopPackage(packageName, userId)
            launchedThisSession.remove(packageName)
            AppLog.info("Runtime", "$packageName stopped")
        } catch (t: Throwable) {
            AppLog.error("Runtime", "stop $packageName failed: ${t.message}")
        }
    }

    fun clearData(packageName: String, userId: Int) {
        try {
            core.clearPackage(packageName, userId)
            AppLog.info("Storage", "Cleared data for $packageName")
        } catch (t: Throwable) {
            AppLog.error("Storage", "clear $packageName failed: ${t.message}")
        }
    }

    fun uninstall(packageName: String, userId: Int) {
        try {
            core.uninstallPackageAsUser(packageName, userId)
            launchedThisSession.remove(packageName)
            AppLog.info("Install", "$packageName uninstalled from user $userId")
        } catch (t: Throwable) {
            AppLog.error("Install", "uninstall $packageName failed: ${t.message}")
        }
    }

    // -------------------------------------------------------------- gms

    fun gmsSupported(): Boolean = try {
        core.isSupportGms()
    } catch (t: Throwable) {
        false
    }

    fun gmsInstalled(userId: Int): Boolean = try {
        core.isInstallGms(userId)
    } catch (t: Throwable) {
        false
    }

    fun installGms(userId: Int): Boolean = try {
        val res = core.installGms(userId)
        AppLog.info("GMS", "install result success=${res.success} msg=${res.msg}")
        res.success
    } catch (t: Throwable) {
        AppLog.error("GMS", "installGms failed: ${t.message}")
        false
    }

    fun uninstallGms(userId: Int): Boolean = try {
        core.uninstallGms(userId)
    } catch (t: Throwable) {
        false
    }

    // ------------------------------------------------------------ storage

    /** Bytes used by the sandbox root, measured rather than estimated. */
    fun sandboxBytes(): Long {
        val root = try {
            File(BlackBoxCore.getContext().filesDir, "blackbox")
        } catch (t: Throwable) {
            return 0L
        }
        if (!root.exists()) return 0L
        return try {
            root.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        } catch (t: Throwable) {
            0L
        }
    }

    fun hostCacheBytes(): Long = try {
        BlackBoxCore.getContext().cacheDir?.walkTopDown()?.filter { it.isFile }?.sumOf { it.length() } ?: 0L
    } catch (t: Throwable) {
        0L
    }

    fun clearHostCache(): Long {
        val before = hostCacheBytes()
        try {
            BlackBoxCore.getContext().cacheDir?.listFiles()?.forEach { it.deleteRecursively() }
        } catch (t: Throwable) {
            AppLog.error("Storage", "cache clear failed: ${t.message}")
        }
        val after = hostCacheBytes()
        val freed = (before - after).coerceAtLeast(0)
        AppLog.info("Storage", "Cache sweep freed ${freed / 1024} KB")
        return freed
    }

    fun hasAllFilesAccess(): Boolean = try {
        core.hasAllFilesAccess()
    } catch (t: Throwable) {
        false
    }

    fun externalStorageWritable(): Boolean = try {
        Environment.getExternalStorageDirectory()?.canWrite() == true
    } catch (t: Throwable) {
        false
    }
}

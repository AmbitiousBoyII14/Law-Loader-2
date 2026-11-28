package com.lawloader.app

import android.app.Application
import android.content.Context
import android.util.Log
import com.lawloader.app.data.AppLog
import com.lawloader.app.data.Prefs
import top.niunaijun.blackbox.BlackBoxCore
import top.niunaijun.blackbox.app.configuration.AppLifecycleCallback
import top.niunaijun.blackbox.app.configuration.ClientConfiguration
import java.io.File

/**
 * Engine bootstrap.
 *
 * The previous build wrapped every engine call in try/catch and logged the
 * failure, which meant a broken sandbox still produced a "working" app that
 * silently did nothing. Here the ordering is explicit and a failure is recorded
 * once, in a place the Diagnostics screen can read.
 */
class App : Application() {

    override fun attachBaseContext(base: Context?) {
        super.attachBaseContext(base)
        if (base == null) return

        context = base
        prefs = Prefs(base)

        try {
            BlackBoxCore.get().doAttachBaseContext(base, object : ClientConfiguration() {
                override fun getHostPackageName(): String = base.packageName
                override fun isHideRoot(): Boolean = prefs.hideRoot
                override fun isEnableDaemonService(): Boolean = prefs.keepClonesAlive
                override fun isUseVpnNetwork(): Boolean = false
                override fun isDisableFlagSecure(): Boolean = false
                override fun requestInstallPackage(file: File?, userId: Int): Boolean = false
            })
            AppLog.info("Boot", "Engine attached to ${base.packageName}")
        } catch (e: Throwable) {
            // Recorded, not swallowed: Diagnostics surfaces this as a failure.
            bootError = e
            Log.e(TAG, "doAttachBaseContext failed", e)
        }
    }

    override fun onCreate() {
        super.onCreate()
        try {
            BlackBoxCore.get().doCreate()
            BlackBoxCore.get().addAppLifecycleCallback(object : AppLifecycleCallback() {
                override fun afterApplicationOnCreate(
                    packageName: String?,
                    processName: String?,
                    application: Application?,
                    userId: Int
                ) {
                    AppLog.info("Sandbox", "Started $packageName (user $userId)")
                }
            })
            AppLog.info("Boot", "Engine created")
        } catch (e: Throwable) {
            bootError = e
            Log.e(TAG, "doCreate failed", e)
        }
    }

    companion object {
        private const val TAG = "LawLoaderApp"

        @Volatile
        lateinit var context: Context
            private set

        @Volatile
        lateinit var prefs: Prefs
            private set

        /** Non-null when the engine failed to initialise. Read by Diagnostics. */
        @Volatile
        var bootError: Throwable? = null
            private set
    }
}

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
 * Design rule: the UI must always start. The engine is a subsystem, not a
 * precondition. If it fails to initialise the app still launches, the failure
 * is recorded in [Boot] and surfaced on the Diagnostics screen, and every
 * engine call in Repository returns an empty result instead of throwing.
 *
 * The 5.0.0 build violated this: it caught Throwable around the engine calls
 * but the engine's own static initialiser threw ExceptionInInitializerError
 * while the class was being resolved, and the resulting NoClassDefFoundError
 * escaped into the framework. Catching Throwable here is not defensive
 * padding — it is the difference between a degraded app and a dead one.
 */
class App : Application() {

    override fun attachBaseContext(base: Context?) {
        super.attachBaseContext(base)
        if (base == null) return

        context = base
        Boot.attach(base)
        Boot.record(Boot.Stage.PROCESS_START, true, 0, "pid ${android.os.Process.myPid()}")

        // Preferences first: the engine configuration reads them.
        Boot.stage(Boot.Stage.PREFS_READY) {
            val p = Prefs(base)
            prefsRef = p
            prefs = p
        }

        // Install the last-chance handler before touching the engine, so a
        // failure inside the engine still leaves a trace on disk.
        Boot.stage(Boot.Stage.CRASH_HANDLER) {
            installCrashHandler(base)
        }

        Boot.stage(Boot.Stage.ENGINE_ATTACH) {
            BlackBoxCore.get().doAttachBaseContext(base, object : ClientConfiguration() {
                override fun getHostPackageName(): String = base.packageName
                override fun isHideRoot(): Boolean = prefsOrNull()?.hideRoot ?: false
                override fun isEnableDaemonService(): Boolean = prefsOrNull()?.keepClonesAlive ?: false
                override fun isUseVpnNetwork(): Boolean = false
                override fun isDisableFlagSecure(): Boolean = false
                override fun requestInstallPackage(file: File?, userId: Int): Boolean = false
            })
            AppLog.info("Boot", "Engine attached to ${base.packageName}")
        }
    }

    override fun onCreate() {
        super.onCreate()

        Boot.stage(Boot.Stage.ENGINE_CREATE) {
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
        }

        // Record the outcome once, in a form Diagnostics can read.
        val failure = Boot.firstFailure()
        if (failure != null) {
            engineError = failure.detail
            AppLog.error("Boot", "Engine degraded at '${failure.stage.label}': ${failure.detail}")
        } else {
            AppLog.info("Boot", "All boot stages passed in ${Boot.elapsedMs()}ms")
        }
    }

    private fun installCrashHandler(base: Context) {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                Boot.persistCrash(base, throwable)
                AppLog.error("Crash", "Uncaught on ${thread.name}: ${throwable.javaClass.simpleName}")
            } catch (ignored: Throwable) {
                Log.e(TAG, "crash handler itself failed", ignored)
            }
            // Hand back to the platform so the process still dies properly.
            previous?.uncaughtException(thread, throwable)
        }
    }

    private fun prefsOrNull(): Prefs? = prefsRef

    companion object {
        private const val TAG = "LawLoaderApp"

        @Volatile
        lateinit var context: Context
            private set

        @Volatile
        lateinit var prefs: Prefs
            private set

        /**
         * Nullable mirror of [prefs].
         *
         * lateinit's backing field cannot be null-checked from a lambda
         * (`if (::prefs.isInitialized)` is rejected by the compiler once the
         * field is captured), so the engine configuration reads this instead.
         * It is null only between process start and PREFS_READY.
         */
        @Volatile
        private var prefsRef: Prefs? = null

        /**
         * Non-null when a boot stage failed. Read by Diagnostics.
         * Kept as a String rather than a Throwable so it survives being read
         * from a different process without holding a reference to a dead one.
         */
        @Volatile
        var engineError: String? = null
            private set

        /** True when the engine completed every boot stage. */
        val engineReady: Boolean get() = engineError == null
    }
}

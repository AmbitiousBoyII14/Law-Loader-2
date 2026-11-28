package com.lawloader.app

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lawloader.app.data.AppLog
import com.lawloader.app.ui.LawLoaderApp
import com.lawloader.app.ui.LawLoaderTheme
import com.lawloader.app.ui.MainViewModel
import java.io.File

class MainActivity : ComponentActivity() {

    private val vm: MainViewModel by viewModels()

    private val pickFile = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) {
            AppLog.info("Import", "File picker cancelled")
            return@registerForActivityResult
        }
        val file = copyToCache(uri)
        if (file != null) {
            vm.installFile(file)
        } else {
            AppLog.error("Import", "Could not read the selected file")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        AppLog.info("UI", "MainActivity created")

        setContent {
            val state by vm.state.collectAsStateWithLifecycle()
            val dark = when (state.themeMode) {
                "dark" -> true
                "light" -> false
                else -> isSystemInDarkTheme()
            }
            LawLoaderTheme(darkTheme = dark) {
                LawLoaderApp(
                    vm = vm,
                    onPickFile = {
                        pickFile.launch(
                            arrayOf(
                                "application/vnd.android.package-archive",
                                "application/octet-stream",
                                "application/zip"
                            )
                        )
                    }
                )
            }
        }
    }

    /** Copies a content:// URI into the cache so the engine can read a real path. */
    private fun copyToCache(uri: Uri): File? = try {
        val name = uri.lastPathSegment?.substringAfterLast('/') ?: "import.apk"
        val safe = name.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        val out = File(cacheDir, "import_${System.currentTimeMillis()}_$safe")
        contentResolver.openInputStream(uri)?.use { input ->
            out.outputStream().use { output -> input.copyTo(output) }
        }
        if (out.exists() && out.length() > 0) out else null
    } catch (e: Exception) {
        AppLog.error("Import", "copy failed: ${e.message}")
        null
    }
}

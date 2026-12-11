package com.modstudio.app.ui.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File

object ApkActions {

    fun share(context: Context, path: String): Boolean {
        val file = File(path)
        if (!file.isFile) return false
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
        val bundle = file.extension.equals("apks", ignoreCase = true)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = if (bundle) "application/x-zip-compressed" else "application/vnd.android.package-archive"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return runCatching {
            context.startActivity(
                Intent.createChooser(intent, if (bundle) "Share patched APK bundle" else "Share patched APK"),
            )
            true
        }.getOrDefault(false)
    }

    fun install(context: Context, path: String): Boolean {
        val file = File(path)
        if (!file.isFile) return false
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
        val bundle = file.extension.equals("apks", ignoreCase = true)
        val intent = if (bundle) {
            Intent(Intent.ACTION_SEND).apply {
                type = "application/x-zip-compressed"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } else {
            Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        return runCatching {
            if (bundle) {
                context.startActivity(
                    Intent.createChooser(intent, "Open APK bundle with SAI or an installer"),
                )
            } else {
                context.startActivity(intent)
            }
            true
        }.getOrElse { error ->
            if (error is ActivityNotFoundException) {
                Toast.makeText(
                    context,
                    if (bundle) "Install an APK bundle installer such as SAI" else "No app installer is available",
                    Toast.LENGTH_SHORT,
                ).show()
            }
            false
        }
    }
}

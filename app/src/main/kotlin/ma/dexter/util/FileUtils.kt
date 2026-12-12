package ma.dexter.util

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.core.content.ContextCompat
import java.io.File

val storagePath: File
    @Suppress("DEPRECATION")
    get() = Environment.getExternalStorageDirectory()

fun hasStorageAccess(context: Context): Boolean {
    return if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        Environment.isExternalStorageManager()
    } else {
        legacyStoragePermissions.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
    }
}

val legacyStoragePermissions = arrayOf(
    Manifest.permission.READ_EXTERNAL_STORAGE,
    Manifest.permission.WRITE_EXTERNAL_STORAGE,
)

fun createAllFileAccessListIntent(): Intent {
    return Intent(
        Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION
    )
}

/**
 * Get [File] with a unique name, based on [baseName] and
 * [extension]. Makes the File unique by the Windows way, that is:
 *
 * If "[baseName].[extension]" doesn't exist, just returns that.
 * Otherwise, returns "[baseName] (N).[extension]" where **N** is
 * some number >= 2.
 */
fun getFileWithUniqueName(
    baseName: String,
    extension: String,
    directory: File,
): File {
    var count = 1
    while (true) {
        val file = File(
            directory,
            baseName + (if (count > 1) " ($count)" else "") + "." + extension
        )

        if (file.exists()) {
            count++
        } else {
            return file
        }
    }
}

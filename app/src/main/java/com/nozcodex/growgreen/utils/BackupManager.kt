package com.nozcodex.growgreen.utils

import android.content.Context
import android.net.Uri
import java.io.FileOutputStream
import java.io.InputStream

class BackupManager(private val context: Context) {
    
    fun exportDatabase(uri: Uri) {
        val dbFile = context.getDatabasePath("growgreen_secure_db")
        if (dbFile.exists()) {
            context.contentResolver.openOutputStream(uri)?.use { output ->
                output.write(dbFile.readBytes())
            }
        }
    }
    
    fun importDatabase(uri: Uri) {
        val dbFile = context.getDatabasePath("growgreen_secure_db")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(dbFile).use { output ->
                input.copyTo(output)
            }
        }
    }
}

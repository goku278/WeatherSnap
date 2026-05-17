package com.example.weatherapp.util

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TempFileManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    fun createTempImageFile(): File {
        val timestamp = System.currentTimeMillis()
        return File.createTempFile("IMG_${timestamp}_", ".jpg", context.cacheDir)
    }
    
    fun deleteTempFiles(vararg filePaths: String) {
        filePaths.forEach { path ->
            val file = File(path)
            if (file.exists() && file.absolutePath.contains("/cache/")) {
                file.delete()
            }
        }
    }
    
    fun cleanupAllTempFiles() {
        context.cacheDir.listFiles()?.forEach { file ->
            if (file.name.startsWith("IMG_") || file.name.startsWith("compressed_")) {
                file.delete()
            }
        }
    }
}
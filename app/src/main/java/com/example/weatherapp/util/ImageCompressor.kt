package com.example.weatherapp.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ImageCompressor @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    data class CompressionResult(
        val originalPath: String,
        val compressedPath: String,
        val originalSize: Long,
        val compressedSize: Long
    )
    
    suspend fun compressImage(originalImagePath: String): CompressionResult {
        val originalFile = File(originalImagePath)
        val originalSize = originalFile.length()
        
        // Decode bitmap with options
        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        BitmapFactory.decodeFile(originalImagePath, options)
        
        // Calculate sample size
        var sampleSize = 1
        while (options.outWidth / sampleSize > 1024 && options.outHeight / sampleSize > 1024) {
            sampleSize *= 2
        }
        
        // Decode with sample size
        options.inJustDecodeBounds = false
        options.inSampleSize = sampleSize
        
        var bitmap = BitmapFactory.decodeFile(originalImagePath, options)
        
        // Compress to JPEG with quality reduction
        val compressedFile = File.createTempFile("compressed_", ".jpg", context.cacheDir)
        FileOutputStream(compressedFile).use { outputStream ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 70, outputStream)
        }
        
        // Further reduce if still too large (> 500KB)
        var currentSize = compressedFile.length()
        var quality = 70
        while (currentSize > 500 * 1024 && quality > 30) {
            quality -= 10
            bitmap = BitmapFactory.decodeFile(originalImagePath, options)
            FileOutputStream(compressedFile).use { outputStream ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)
            }
            currentSize = compressedFile.length()
        }
        
        bitmap.recycle()
        
        return CompressionResult(
            originalPath = originalImagePath,
            compressedPath = compressedFile.absolutePath,
            originalSize = originalSize,
            compressedSize = currentSize
        )
    }
}
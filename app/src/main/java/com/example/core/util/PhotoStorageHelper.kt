package com.example.core.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.UUID

object PhotoStorageHelper {
    private const val PHOTOS_DIR = "jardin_photos"
    private const val MAX_DIMENSION = 1280

    private fun ensureDir(context: Context): File =
        File(context.filesDir, PHOTOS_DIR).apply { if (!exists()) mkdirs() }

    /**
     * Copies and downscales a photo selected via Android's zero-permission Photo Picker
     * into private app-internal storage so it remains available offline and private.
     */
    suspend fun savePickedPhoto(context: Context, sourceUri: Uri): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val outFile = File(ensureDir(context), "${UUID.randomUUID()}.jpg")
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    BitmapFactory.decodeStream(input, null, bounds)
                }
                val sampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, MAX_DIMENSION)
                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val decoded = context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    BitmapFactory.decodeStream(input, null, decodeOpts)
                } ?: throw IllegalStateException("Unable to read image")

                val scaled = scaleDownIfNeeded(decoded, MAX_DIMENSION)
                FileOutputStream(outFile).use { fos ->
                    scaled.compress(Bitmap.CompressFormat.JPEG, 82, fos)
                }
                if (scaled !== decoded) decoded.recycle()
                scaled.recycle()
                outFile.absolutePath
            }
        }

    fun deleteLocalFile(path: String?) {
        if (path.isNullOrBlank()) return
        runCatching {
            val file = File(path)
            if (file.exists()) file.delete()
        }
    }

    /**
     * Saves a local photo file to the device gallery under Pictures/JardinPro
     * using MediaStore (zero broad storage permissions required on Android 10+).
     */
    suspend fun exportPhotoToGallery(context: Context, localPath: String, fileName: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val srcFile = File(localPath)
                if (!srcFile.exists()) throw IllegalStateException("File missing")

                val safeName = fileName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, safeName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        put(
                            MediaStore.Images.Media.RELATIVE_PATH,
                            "${Environment.DIRECTORY_PICTURES}/JardinPro",
                        )
                        put(MediaStore.Images.Media.IS_PENDING, 1)
                    }
                }
                val uri = context.contentResolver.insert(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    values,
                ) ?: throw IllegalStateException("Could not create MediaStore entry")

                context.contentResolver.openOutputStream(uri)?.use { out ->
                    FileInputStream(srcFile).use { input -> input.copyTo(out) }
                } ?: throw IllegalStateException("Could not open output stream")

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    context.contentResolver.update(uri, values, null, null)
                }
            }
        }

    private fun calculateInSampleSize(width: Int, height: Int, maxDim: Int): Int {
        var inSampleSize = 1
        val largest = maxOf(width, height)
        if (largest > maxDim) {
            var half = largest / 2
            while (half / inSampleSize >= maxDim) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
        val largest = maxOf(bitmap.width, bitmap.height)
        if (largest <= maxDim) return bitmap
        val ratio = maxDim.toFloat() / largest.toFloat()
        val newW = (bitmap.width * ratio).toInt().coerceAtLeast(1)
        val newH = (bitmap.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, newW, newH, true)
    }
}

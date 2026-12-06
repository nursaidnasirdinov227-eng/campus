package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object MediaStorageHelper {
    private const val MAX_IMAGE_DIMENSION = 720
    private const val MAX_BASE64_LENGTH = 300_000

    suspend fun encodeImageUriToBase64(context: Context, uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        try {
            val input = context.contentResolver.openInputStream(uri)
                ?: return@withContext Result.failure(IllegalArgumentException("Rasmni ochib bo'lmadi"))
            val originalBitmap = input.use { BitmapFactory.decodeStream(it) }
                ?: return@withContext Result.failure(IllegalArgumentException("Rasm formati qo'llab-quvvatlanmaydi"))

            val scaledBitmap = scaleBitmap(originalBitmap, MAX_IMAGE_DIMENSION)
            var quality = 78
            var encoded: String
            do {
                val outputStream = ByteArrayOutputStream()
                scaledBitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)
                encoded = Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
                quality -= 12
            } while (encoded.length > MAX_BASE64_LENGTH && quality >= 30)

            if (scaledBitmap != originalBitmap) {
                scaledBitmap.recycle()
            }
            originalBitmap.recycle()

            if (encoded.length > MAX_BASE64_LENGTH) {
                Result.failure(IllegalArgumentException("Rasm hajmi juda katta. Kichikroq rasm tanlang."))
            } else {
                Result.success(encoded)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    data class LocalVideoResult(
        val localUriString: String,
        val thumbnailBase64: String
    )

    suspend fun persistVideoUriLocally(context: Context, uri: Uri): Result<LocalVideoResult> = withContext(Dispatchers.IO) {
        try {
            val videosDir = File(context.filesDir, "academy_videos")
            if (!videosDir.exists()) videosDir.mkdirs()

            val targetFile = File(videosDir, "vid_${UUID.randomUUID()}.mp4")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(targetFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext Result.failure(IllegalArgumentException("Videoni o'qib bo'lmadi"))

            val thumbnailBase64 = extractVideoThumbnailBase64(targetFile.absolutePath)
            Result.success(
                LocalVideoResult(
                    localUriString = Uri.fromFile(targetFile).toString(),
                    thumbnailBase64 = thumbnailBase64
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun extractVideoThumbnailBase64(filePath: String): String {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(filePath)
            val frame = retriever.getFrameAtTime(500_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: return ""
            val scaled = scaleBitmap(frame, 480)
            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 70, out)
            val encoded = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
            if (scaled != frame) scaled.recycle()
            frame.recycle()
            if (encoded.length <= MAX_BASE64_LENGTH) encoded else ""
        } catch (_: Exception) {
            ""
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
            }
        }
    }

    fun decodeBase64ToBitmap(base64: String): Bitmap? {
        if (base64.isBlank()) return null
        return try {
            val cleanBase64 = base64.substringAfter("base64,", base64)
            val bytes = Base64.decode(cleanBase64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) {
            null
        }
    }

    private fun scaleBitmap(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= maxDimension && height <= maxDimension) return bitmap
        val ratio = width.toFloat() / height.toFloat()
        val newWidth: Int
        val newHeight: Int
        if (width > height) {
            newWidth = maxDimension
            newHeight = (maxDimension / ratio).toInt().coerceAtLeast(1)
        } else {
            newHeight = maxDimension
            newWidth = (maxDimension * ratio).toInt().coerceAtLeast(1)
        }
        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }
}

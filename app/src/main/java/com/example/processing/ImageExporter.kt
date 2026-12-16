package com.example.processing

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.model.SavedImageInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedOutputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ImageExporter {

    const val ALBUM_DIRECTORY = "Pictures/Camma"

    suspend fun saveToGallery(
        context: Context,
        bitmap: Bitmap,
        customFilename: String? = null,
        format: Bitmap.CompressFormat = Bitmap.CompressFormat.JPEG,
        quality: Int = 95,
        targetMaxDimension: Int? = null,
        stripSensitiveExif: Boolean = true
    ): Result<SavedImageInfo> = withContext(Dispatchers.IO) {
        val finalBitmap = scaleBitmapIfNeeded(bitmap, targetMaxDimension)
        try {

            val extension = if (format == Bitmap.CompressFormat.PNG) "png" else "jpg"
            val mimeType = if (format == Bitmap.CompressFormat.PNG) "image/png" else "image/jpeg"

            val rawBaseName = customFilename?.trim()?.takeIf { it.isNotEmpty() } ?: run {
                val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
                "Camma_$timestamp"
            }
            val baseName = rawBaseName.replace(Regex("""[\\/:*?"<>|]"""), "_").trim().ifEmpty {
                val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
                "Camma_$timestamp"
            }
            val filename = if (baseName.endsWith(".$extension", ignoreCase = true)) {
                baseName
            } else {
                "$baseName.$extension"
            }

            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                put(MediaStore.MediaColumns.DATE_ADDED, System.currentTimeMillis() / 1000)
                if (!stripSensitiveExif) {
                    put(MediaStore.MediaColumns.DATE_TAKEN, System.currentTimeMillis())
                    put(MediaStore.Images.Media.DESCRIPTION, "Edited with Camma Photo Studio")
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Camma")
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }
            }

            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                ?: return@withContext Result.failure(Exception("Could not create MediaStore entry in Pictures/Camma"))

            var bytesWritten = 0L

            val openedStream = resolver.openOutputStream(uri)
            if (openedStream == null) {
                runCatching { resolver.delete(uri, null, null) }
                return@withContext Result.failure(Exception("Unable to open output stream for saved image"))
            }

            openedStream.use { rawStream: OutputStream ->
                val bufferedStream = BufferedOutputStream(rawStream, 32 * 1024)
                val countingStream = CountingOutputStream(bufferedStream)
                val success = writeEncodedBitmap(
                    bitmap = finalBitmap,
                    format = format,
                    quality = quality,
                    stripSensitiveExif = stripSensitiveExif,
                    output = countingStream
                )
                countingStream.flush()
                bytesWritten = countingStream.bytesWritten

                if (!success) {
                    runCatching { resolver.delete(uri, null, null) }
                    return@withContext Result.failure(Exception("Failed to compress and save image to gallery"))
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                contentValues.clear()
                contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                try {
                    resolver.update(uri, contentValues, null, null)
                } catch (e: Exception) {
                    runCatching { resolver.delete(uri, null, null) }
                    return@withContext Result.failure(e)
                }
            } else {
                // Pre-Android 10: resolve real filesystem path if present and trigger MediaScanner
                try {
                    val filePath = resolver.query(
                        uri,
                        arrayOf(MediaStore.Images.Media.DATA),
                        null,
                        null,
                        null
                    )?.use { cursor ->
                        if (cursor.moveToFirst()) cursor.getString(0) else null
                    }
                    if (!filePath.isNullOrBlank()) {
                        MediaScannerConnection.scanFile(
                            context,
                            arrayOf(filePath),
                            arrayOf(mimeType),
                            null
                        )
                    }
                } catch (_: Exception) {
                    // Non-fatal if legacy scan fails
                }
            }

            val info = SavedImageInfo(
                uri = uri,
                filename = filename,
                albumPath = ALBUM_DIRECTORY,
                mimeType = mimeType,
                width = finalBitmap.width,
                height = finalBitmap.height,
                fileSizeBytes = bytesWritten,
                savedTimestamp = System.currentTimeMillis()
            )

            Result.success(info)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            if (finalBitmap !== bitmap && !finalBitmap.isRecycled) {
                finalBitmap.recycle()
            }
        }
    }

    fun createViewInGalleryIntent(uri: Uri, mimeType: String): Intent {
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    suspend fun shareBitmap(
        context: Context,
        bitmap: Bitmap,
        stripSensitiveExif: Boolean = true
    ): Result<Intent> = withContext(Dispatchers.IO) {
        try {
            val cachePath = File(context.cacheDir, "images")
            cachePath.mkdirs()

            // Prune temporary share images older than 24 hours
            val cutoffMs = System.currentTimeMillis() - 86_400_000L
            cachePath.listFiles()?.forEach { oldFile ->
                if (oldFile.isFile && oldFile.lastModified() < cutoffMs) {
                    runCatching { oldFile.delete() }
                }
            }

            val file = File(cachePath, "camma_share_${System.currentTimeMillis()}.jpg")
            val compressed = BufferedOutputStream(FileOutputStream(file), 32 * 1024).use { out ->
                val ok = writeEncodedBitmap(
                    bitmap = bitmap,
                    format = Bitmap.CompressFormat.JPEG,
                    quality = 95,
                    stripSensitiveExif = stripSensitiveExif,
                    output = out
                )
                out.flush()
                ok
            }
            if (!compressed) {
                runCatching { file.delete() }
                return@withContext Result.failure(Exception("Failed to encode photo for sharing"))
            }

            val contentUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/jpeg"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            Result.success(Intent.createChooser(shareIntent, "Share edited photo"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    internal fun writeEncodedBitmap(
        bitmap: Bitmap,
        format: Bitmap.CompressFormat,
        quality: Int,
        stripSensitiveExif: Boolean,
        output: OutputStream
    ): Boolean {
        if (!stripSensitiveExif || format != Bitmap.CompressFormat.JPEG) {
            return bitmap.compress(format, quality, output)
        }
        val buffer = ByteArrayOutputStream(64 * 1024)
        val ok = bitmap.compress(Bitmap.CompressFormat.JPEG, quality, buffer)
        if (!ok) return false
        val cleaned = stripJpegApp1AndCommentMarkers(buffer.toByteArray())
        output.write(cleaned)
        return true
    }

    /**
     * Removes any APP1 (Exif/XMP, 0xFFE1) and COM (comment, 0xFFFE) segments from an encoded JPEG
     * while preserving SOI, APP0 (JFIF), ICC profile, quantization/Huffman tables, and entropy data.
     */
    internal fun stripJpegApp1AndCommentMarkers(jpegBytes: ByteArray): ByteArray {
        if (jpegBytes.size < 4 || jpegBytes[0] != 0xFF.toByte() || jpegBytes[1] != 0xD8.toByte()) {
            return jpegBytes
        }
        val out = ByteArrayOutputStream(jpegBytes.size)
        out.write(0xFF)
        out.write(0xD8)

        var pos = 2
        while (pos + 1 < jpegBytes.size) {
            while (pos < jpegBytes.size && jpegBytes[pos] != 0xFF.toByte()) {
                pos++
            }
            while (pos + 1 < jpegBytes.size && jpegBytes[pos + 1] == 0xFF.toByte()) {
                pos++
            }
            if (pos + 1 >= jpegBytes.size) break

            val marker = jpegBytes[pos + 1].toInt() and 0xFF
            // Start of Scan (0xDA) or End of Image (0xD9): copy remainder verbatim
            if (marker == 0xDA || marker == 0xD9) {
                out.write(jpegBytes, pos, jpegBytes.size - pos)
                break
            }
            // Standalone markers without length field
            if (marker == 0x00 || marker == 0x01 || marker in 0xD0..0xD8) {
                out.write(jpegBytes, pos, 2)
                pos += 2
                continue
            }
            if (pos + 3 >= jpegBytes.size) {
                out.write(jpegBytes, pos, jpegBytes.size - pos)
                break
            }
            val segLen = ((jpegBytes[pos + 2].toInt() and 0xFF) shl 8) or (jpegBytes[pos + 3].toInt() and 0xFF)
            if (segLen < 2 || pos + 2 + segLen > jpegBytes.size) {
                out.write(jpegBytes, pos, jpegBytes.size - pos)
                break
            }
            // Strip APP1 (0xE1: EXIF/GPS/XMP) and COM (0xFE: comments)
            if (marker != 0xE1 && marker != 0xFE) {
                out.write(jpegBytes, pos, 2 + segLen)
            }
            pos += 2 + segLen
        }
        return out.toByteArray()
    }

    private fun scaleBitmapIfNeeded(bitmap: Bitmap, maxDimension: Int?): Bitmap {
        if (maxDimension == null || maxDimension <= 0) return bitmap
        val width = bitmap.width
        val height = bitmap.height
        val maxSide = maxOf(width, height)
        if (maxSide <= maxDimension) return bitmap

        val ratio = maxDimension.toFloat() / maxSide
        val targetWidth = (width * ratio).toInt().coerceAtLeast(1)
        val targetHeight = (height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetWidth, targetHeight, true)
    }

    private class CountingOutputStream(private val target: OutputStream) : OutputStream() {
        var bytesWritten: Long = 0L
            private set

        override fun write(b: Int) {
            target.write(b)
            bytesWritten++
        }

        override fun write(b: ByteArray, off: Int, len: Int) {
            target.write(b, off, len)
            bytesWritten += len
        }

        override fun flush() = target.flush()
        override fun close() = target.close()
    }
}

package lk.nibm.kd.hdse251f.wanderwise.util

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object ImageHelper {

    /**
     * Copies a content:// URI image to app-internal storage so it persists permanently.
     * Returns the absolute file path that can be stored in Room DB.
     */
    fun copyToInternalStorage(context: Context, uri: Uri): String? {
        return try {
            val dir = File(context.filesDir, "journal_images")
            if (!dir.exists()) dir.mkdirs()
            val fileName = "img_${UUID.randomUUID()}.jpg"
            val destFile = File(dir, fileName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            }
            destFile.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Creates a temporary file for camera capture and returns both the File and its content URI.
     */
    fun createCameraTempFile(context: Context): Pair<File, Uri> {
        val dir = File(context.cacheDir, "camera_photos")
        if (!dir.exists()) dir.mkdirs()
        val file = File(dir, "photo_${UUID.randomUUID()}.jpg")
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        return file to uri
    }

    /**
     * Copies a camera temp file to permanent internal storage.
     */
    fun moveCameraFileToInternal(context: Context, tempFile: File): String? {
        return try {
            val dir = File(context.filesDir, "journal_images")
            if (!dir.exists()) dir.mkdirs()
            val destFile = File(dir, "img_${UUID.randomUUID()}.jpg")
            tempFile.copyTo(destFile, overwrite = true)
            tempFile.delete()
            destFile.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}


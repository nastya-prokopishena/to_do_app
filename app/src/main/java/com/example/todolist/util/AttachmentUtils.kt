package com.example.todolist.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.webkit.MimeTypeMap
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object AttachmentUtils {

    fun copyToInternalStorage(
        context: Context,
        uri: Uri
    ): String {
        val resolver = context.contentResolver
        val input = resolver.openInputStream(uri) ?: return ""

        val fileName =
            resolver.query(uri, null, null, null, null)
                ?.use { cursor ->
                    val index = cursor.getColumnIndex("_display_name")
                    if (index != -1 && cursor.moveToFirst())
                        cursor.getString(index)
                    else "file_${System.currentTimeMillis()}"
                }
                ?: "file_${System.currentTimeMillis()}"

        val file = File(context.filesDir, fileName)

        FileOutputStream(file).use { output ->
            input.copyTo(output)
        }
        input.close()

        return file.absolutePath
    }

    fun openFile(context: Context, filePath: String) {
        val file = File(filePath)

        if (!file.exists()) {
            Toast.makeText(context, "File not found", Toast.LENGTH_SHORT).show()
            return
        }

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            file
        )

        val mimeType = getMimeType(file.name)

        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        try {
            context.startActivity(
                Intent.createChooser(intent, "Open file")
            )
        } catch (e: Exception) {
            Toast.makeText(
                context,
                "Not Such program to open this file",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun getMimeType(fileName: String): String {
        val extension = fileName.substringAfterLast('.', "").lowercase()

        return when (extension) {
            "jpg", "jpeg", "png", "webp" -> "image/*"
            "mp4", "mkv", "avi", "webm" -> "video/*"
            "pdf" -> "application/pdf"
            "txt" -> "text/plain"
            else -> "*/*"
        }
    }


    fun deleteFile(path: String) {
        File(path).delete()
    }
}

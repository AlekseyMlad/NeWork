package ru.netology.nework.util

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File

fun Uri.toFile(context: Context): File {
    val inputStream = context.contentResolver.openInputStream(this)
    val tempFile = File.createTempFile("tmp_", ".tmp", context.cacheDir)
    tempFile.outputStream().use {
        inputStream?.copyTo(it)
    }
    inputStream?.close()
    return tempFile
}

fun getFileSize(uri: Uri, context: Context): Long? {
    val cursor = context.contentResolver.query(uri, null, null, null, null)
    return cursor?.use {
        val sizeIndex = it.getColumnIndex(OpenableColumns.SIZE)
        it.moveToFirst()
        it.getLong(sizeIndex)
    }
}

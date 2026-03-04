package com.example.tiendarecyclerview.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import kotlin.math.max

object UploadUtils {

    fun uriToMultipart(
        context: Context,
        uri: Uri,
        partName: String = "image"
    ): MultipartBody.Part {
        val mime = context.contentResolver.getType(uri) ?: "image/*"

        // Si es imagen, la comprimimos para evitar 413
        val file = if (mime.startsWith("image/")) {
            uriToCompressedJpeg(context, uri, maxSide = 1280, quality = 82)
        } else {
            uriToTempFile(context, uri)
        }

        val body = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
        return MultipartBody.Part.createFormData(partName, file.name, body)
    }

    private fun uriToCompressedJpeg(
        context: Context,
        uri: Uri,
        maxSide: Int,
        quality: Int
    ): File {
        // 1) leer bounds
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { input ->
            BitmapFactory.decodeStream(input, null, bounds)
        }

        val srcW = bounds.outWidth
        val srcH = bounds.outHeight

        // Si no se pudo leer, fallback a copia normal
        if (srcW <= 0 || srcH <= 0) return uriToTempFile(context, uri)

        // 2) calcular inSampleSize
        val biggest = max(srcW, srcH)
        var sample = 1
        while (biggest / sample > maxSide) sample *= 2

        val opts = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }

        val bmp = context.contentResolver.openInputStream(uri)?.use { input ->
            BitmapFactory.decodeStream(input, null, opts)
        } ?: return uriToTempFile(context, uri)

        val outFile = File.createTempFile("upload_", ".jpg", context.cacheDir)
        outFile.outputStream().use { out ->
            bmp.compress(Bitmap.CompressFormat.JPEG, quality, out)
        }
        bmp.recycle()

        return outFile
    }

    private fun uriToTempFile(context: Context, uri: Uri): File {
        val input = context.contentResolver.openInputStream(uri)
            ?: throw IllegalArgumentException("No se pudo leer el Uri")

        val outFile = File.createTempFile("upload_", ".tmp", context.cacheDir)
        input.use { inp ->
            outFile.outputStream().use { out ->
                inp.copyTo(out)
            }
        }
        return outFile
    }
}
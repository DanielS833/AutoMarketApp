package com.example.tiendarecyclerview.util

import android.content.Context
import com.example.tiendarecyclerview.data.config.BackendConfig

object UrlUtils {

    fun absolute(context: Context, url: String?): String? {
        if (url.isNullOrBlank()) return null

        val lower = url.lowercase()
        if (lower.startsWith("http://") || lower.startsWith("https://")) return url
        if (lower.startsWith("content://") || lower.startsWith("file://")) return url

        val base = BackendConfig(context).getBaseUrl()

        val baseNormalized = if (base.endsWith("/")) base else "$base/"
        val clean = url.removePrefix("/")

        return baseNormalized + clean
    }
}
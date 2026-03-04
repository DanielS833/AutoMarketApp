package com.example.tiendarecyclerview.data.config

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackendConfig @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun getBaseUrl(): String {
        return prefs.getString(KEY_BASE_URL, DEFAULT_BASE_URL) ?: DEFAULT_BASE_URL
    }

    fun setBaseUrl(input: String) {
        val normalized = normalizeBaseUrl(input)
        prefs.edit().putString(KEY_BASE_URL, normalized).apply()
    }

    fun reset() {
        prefs.edit().putString(KEY_BASE_URL, DEFAULT_BASE_URL).apply()
    }

    private fun normalizeBaseUrl(raw: String): String {
        var url = raw.trim()
        if (url.isBlank()) return DEFAULT_BASE_URL

        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "http://$url"
        }

        if (!url.endsWith("/")) url += "/"

        return url
    }

    companion object {
        private const val PREFS = "backend_prefs"
        private const val KEY_BASE_URL = "base_url"

        private const val DEFAULT_BASE_URL = "https://capitularly-convergent-saniya.ngrok-free.dev/"
    }
}

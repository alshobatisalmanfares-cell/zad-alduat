package com.zadalduat.app.data

import com.zadalduat.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Read-only client for the admin backend's public REST API. */
object RemoteApi {
    private suspend fun get(path: String): JSONArray = withContext(Dispatchers.IO) {
        val conn = URL("${BuildConfig.BACKEND_URL}/rest/v1/$path").openConnection() as HttpURLConnection
        try {
            conn.connectTimeout = 10_000
            conn.readTimeout = 20_000
            conn.setRequestProperty("apikey", BuildConfig.BACKEND_KEY)
            conn.setRequestProperty("Accept", "application/json")
            val code = conn.responseCode
            if (code !in 200..299) throw IllegalStateException("HTTP $code")
            JSONArray(conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() })
        } finally { conn.disconnect() }
    }

    private fun JSONObject.str(k: String) = if (isNull(k)) "" else optString(k, "")
    private fun JSONObject.strings(k: String): List<String> {
        val a = optJSONArray(k) ?: return emptyList()
        return (0 until a.length()).mapNotNull { a.optString(it).trim().takeIf(String::isNotEmpty) }
    }
    private fun JSONArray.objects() = (0 until length()).map { getJSONObject(it) }

    suspend fun khutab() = get("khutab?select=id,title,content,category,categories,tags,date,created_at&order=created_at.desc").objects().map {
        val cats = it.strings("categories").ifEmpty { listOf(it.str("category")).filter(String::isNotBlank) }
        Khutbah(it.str("id"), it.str("title"), it.str("content"), cats.distinct(), it.strings("tags"), it.str("date"), it.str("created_at"))
    }
    suspend fun azkar() = get("azkar?select=id,title,text,category,count,sort_order&order=sort_order.asc").objects().map {
        Dhikr(it.str("id"), it.str("title"), it.str("text"), it.str("category"), it.optInt("count", 1).coerceAtLeast(1), it.optInt("sort_order", 0))
    }
    suspend fun categories() = get("categories?select=id,name&order=created_at").objects().map { Category(it.str("id"), it.str("name")) }
    suspend fun hadithOfDay() = get("app_settings?select=value&key=eq.hadith_of_day").objects().firstOrNull()?.str("value")
}

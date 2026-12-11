package com.zadalduat.app.data

import androidx.core.text.HtmlCompat
import java.text.Normalizer

object TextUtils {
    private val marks = Regex("[\\u0610-\\u061a\\u064b-\\u065f\\u0670\\u06d6-\\u06edـ]")
    private val tags = Regex("<[^>]*>")
    private val spaces = Regex("\\s+")
    private val htmlLike = Regex("<[a-zA-Z][\\s\\S]*>")

    /** Same normalization as the web app: strips tashkeel, tatweel and HTML; unifies alef/ya. */
    fun normalize(v: String): String = Normalizer.normalize(v, Normalizer.Form.NFKC).lowercase()
        .replace(marks, "").replace(Regex("[أإآٱ]"), "ا").replace('ى', 'ي')
        .replace(tags, " ").replace(spaces, " ").trim()

    /** Full plain text of admin content, keeping line breaks. Plain text is returned unchanged. */
    fun plain(content: String): String {
        if (!htmlLike.containsMatchIn(content)) return content.trim()
        val html = content.replace(Regex("(?i)</(p|div|li|h[1-6])>"), "$0<br>")
        return HtmlCompat.fromHtml(html, HtmlCompat.FROM_HTML_MODE_LEGACY).toString()
            .replace(Regex("\n{3,}"), "\n\n").trim()
    }

    fun preview(content: String, max: Int = 160) = plain(content).replace(spaces, " ").take(max)
}

/** Pre-normalized search index entry, built once per data change rather than per keystroke. */
data class IndexedKhutbah(val item: Khutbah, val haystack: String)

fun Khutbah.indexed() = IndexedKhutbah(this, TextUtils.normalize(listOf(title, content, categories.joinToString(" "), tags.joinToString(" ")).joinToString(" ")))

fun List<IndexedKhutbah>.search(query: String, category: String?): List<Khutbah> {
    val tokens = TextUtils.normalize(query).split(' ').filter(String::isNotEmpty)
    return asSequence()
        .filter { category == null || category in it.item.categories }
        .filter { e -> tokens.all { e.haystack.contains(it) } }
        .map { it.item }.toList()
}

private val AZKAR_ORDER = listOf("أذكار الصباح", "أذكار المساء", "أذكار الصلاة", "أذكار بعد الصلاة", "أذكار النوم",
    "أذكار الاستيقاظ", "أدعية مأثورة", "التسبيح والأذكار العامة", "التسبيح", "أدعية متنوعة")

fun azkarCategoryRank(name: String) = AZKAR_ORDER.indexOf(name.trim()).let { if (it < 0) AZKAR_ORDER.size else it }

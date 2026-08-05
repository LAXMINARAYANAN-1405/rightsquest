package com.rightsquest.app.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp

object LanguageEngine {
    /**
     * Localize text according to preferred language preference: "en", "ta", or "both".
     * Stack English and Tamil text separated by a newline in "both" mode.
     * English first, Tamil below with slightly smaller typography.
     */
    fun getLocalizedText(
        textEn: String?,
        textTa: String?,
        preferredLanguage: String
    ): AnnotatedString {
        val en = textEn ?: ""
        val ta = textTa ?: ""
        return when (preferredLanguage.lowercase()) {
            "en" -> AnnotatedString(en.ifBlank { ta })
            "ta" -> AnnotatedString(ta.ifBlank { en })
            else -> { // "both" or "bilingual"
                if (en.isNotBlank() && ta.isNotBlank()) {
                    buildAnnotatedString {
                        append(en)
                        append("\n")
                        withStyle(style = SpanStyle(fontSize = 12.sp)) {
                            append(ta)
                        }
                    }
                } else if (en.isNotBlank()) {
                    AnnotatedString(en)
                } else {
                    AnnotatedString(ta)
                }
            }
        }
    }

    /**
     * Localize a list of texts (e.g. actions list or documents list) using the same logic.
     */
    fun getLocalizedTextList(
        listEn: List<String>?,
        listTa: List<String>?,
        preferredLanguage: String
    ): List<AnnotatedString> {
        val en = listEn ?: emptyList()
        val ta = listTa ?: emptyList()
        return when (preferredLanguage.lowercase()) {
            "en" -> en.map { AnnotatedString(it) }.ifEmpty { ta.map { AnnotatedString(it) } }
            "ta" -> ta.map { AnnotatedString(it) }.ifEmpty { en.map { AnnotatedString(it) } }
            else -> { // "both" or "bilingual"
                val size = maxOf(en.size, ta.size)
                List(size) { i ->
                    val itemEn = en.getOrNull(i) ?: ""
                    val itemTa = ta.getOrNull(i) ?: ""
                    if (itemEn.isNotBlank() && itemTa.isNotBlank()) {
                        buildAnnotatedString {
                            append(itemEn)
                            append("\n")
                            withStyle(style = SpanStyle(fontSize = 12.sp)) {
                                append(itemTa)
                            }
                        }
                    } else if (itemEn.isNotBlank()) {
                        AnnotatedString(itemEn)
                    } else {
                        AnnotatedString(itemTa)
                    }
                }
            }
        }
    }
}

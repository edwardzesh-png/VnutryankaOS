package com.example.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

sealed interface QuickCommandIntent {
    data class MathResult(val expression: String, val formatted: String) : QuickCommandIntent
    data class OpenDialer(val query: String) : QuickCommandIntent
    data class OpenMessages(val query: String) : QuickCommandIntent
    data object OpenSettings : QuickCommandIntent
    data object OpenThemeEditor : QuickCommandIntent
    data object OpenIconEditor : QuickCommandIntent
    data object OpenPhotoEditor : QuickCommandIntent
    data object OpenGuide : QuickCommandIntent
    data object ToggleDarkMode : QuickCommandIntent
    data object ToggleMinimalMode : QuickCommandIntent
    data object OpenExplorer : QuickCommandIntent
    data object OpenGallery : QuickCommandIntent
}

/**
 * Safe recursive-descent arithmetic evaluator and natural command parser for Win+S quick command bar.
 */
object QuickCommandEngine {

    fun tryEvaluateMath(rawInput: String): String? {
        val cleaned = rawInput.trim()
            .removePrefix("=")
            .replace(',', '.')
            .replace("×", "*")
            .replace("÷", "/")
            .replace(" ", "")
        if (cleaned.isEmpty()) return null
        if (!cleaned.any { it in "+-*/%()" } && !rawInput.trim().startsWith("=")) return null
        if (!cleaned.all { it.isDigit() || it in "+-*/%()." }) return null

        val value = runCatching {
            Parser(cleaned).parseAll()
        }.getOrNull() ?: return null
        if (value.isNaN() || value.isInfinite()) return null

        val df = DecimalFormat("#,##0.######", DecimalFormatSymbols(Locale.US)).apply {
            isGroupingUsed = false
        }
        return df.format(value)
    }

    fun parseCommandIntent(rawInput: String): QuickCommandIntent? {
        val q = rawInput.trim()
        if (q.isEmpty()) return null

        tryEvaluateMath(q)?.let { res ->
            return QuickCommandIntent.MathResult(q.removePrefix("=").trim(), res)
        }

        val lower = q.lowercase()
        return when {
            lower.startsWith("звонок ") || lower.startsWith("позвони ") || lower.startsWith("call ") ->
                QuickCommandIntent.OpenDialer(q.substringAfter(' ').trim())
            lower == "звонки" || lower == "телефон" ->
                QuickCommandIntent.OpenDialer("")
            lower.startsWith("смс ") || lower.startsWith("напиши ") || lower.startsWith("sms ") ->
                QuickCommandIntent.OpenMessages(q.substringAfter(' ').trim())
            lower == "сообщения" || lower == "смс" ->
                QuickCommandIntent.OpenMessages("")
            lower.contains("тёмн") || lower.contains("темн") || lower.contains("светл") || lower == "dark" ->
                QuickCommandIntent.ToggleDarkMode
            lower.contains("минимал") ->
                QuickCommandIntent.ToggleMinimalMode
            lower.contains("настрой") || lower.contains("параметр") || lower == "settings" ->
                QuickCommandIntent.OpenSettings
            lower.contains("цвет") || lower.contains("палитр") || lower.contains("тема") ->
                QuickCommandIntent.OpenThemeEditor
            lower.contains("икон") || lower.contains("знач") ->
                QuickCommandIntent.OpenIconEditor
            lower.contains("фото") || lower.contains("обои") ->
                QuickCommandIntent.OpenPhotoEditor
            lower.contains("проводник") || lower.contains("файл") ->
                QuickCommandIntent.OpenExplorer
            lower.contains("галер") ->
                QuickCommandIntent.OpenGallery
            lower.contains("гид") || lower.contains("справк") || lower.contains("help") ->
                QuickCommandIntent.OpenGuide
            else -> null
        }
    }

    private class Parser(private val src: String) {
        private var pos = 0

        fun parseAll(): Double {
            val v = parseExpr()
            if (pos != src.length) error("Unexpected char at $pos")
            return v
        }

        private fun parseExpr(): Double {
            var x = parseTerm()
            while (pos < src.length) {
                when (src[pos]) {
                    '+' -> { pos++; x += parseTerm() }
                    '-' -> { pos++; x -= parseTerm() }
                    else -> break
                }
            }
            return x
        }

        private fun parseTerm(): Double {
            var x = parseFactor()
            while (pos < src.length) {
                when (src[pos]) {
                    '*' -> { pos++; x *= parseFactor() }
                    '/' -> {
                        pos++
                        val d = parseFactor()
                        if (d == 0.0) error("Division by zero")
                        x /= d
                    }
                    '%' -> { pos++; x %= parseFactor() }
                    else -> break
                }
            }
            return x
        }

        private fun parseFactor(): Double {
            if (pos < src.length && src[pos] == '+') {
                pos++
                return parseFactor()
            }
            if (pos < src.length && src[pos] == '-') {
                pos++
                return -parseFactor()
            }
            if (pos < src.length && src[pos] == '(') {
                pos++
                val v = parseExpr()
                if (pos >= src.length || src[pos] != ')') error("Missing closing ')'")
                pos++
                return v
            }
            val start = pos
            while (pos < src.length && (src[pos].isDigit() || src[pos] == '.')) pos++
            if (start == pos) error("Number expected at $pos")
            val num = src.substring(start, pos).toDouble()
            // Support trailing % as /100 when not followed by another digit
            if (pos < src.length && src[pos] == '%' &&
                (pos + 1 >= src.length || !src[pos + 1].isDigit())
            ) {
                pos++
                return num / 100.0
            }
            return num
        }
    }
}

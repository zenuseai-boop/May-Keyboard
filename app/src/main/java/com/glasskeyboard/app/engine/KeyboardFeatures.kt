package com.glasskeyboard.app.engine

import java.text.DecimalFormat
import kotlin.math.abs

enum class AppContextMode {
    CHAT,
    PRODUCTIVITY,
    GENERAL
}

object KeyboardFeatures {

    // 1. App-Aware Context Detection
    fun detectAppContext(packageName: String?): AppContextMode {
        if (packageName.isNullOrBlank()) return AppContextMode.GENERAL
        val lower = packageName.lowercase()
        return when {
            listOf("messenger", "telegram", "viber", "whatsapp", "instagram", "facebook", "line", "discord")
                .any { lower.contains(it) } -> AppContextMode.CHAT
            listOf("gmail", "mail", "docs", "notes", "keep", "notion", "slack", "office", "word")
                .any { lower.contains(it) } -> AppContextMode.PRODUCTIVITY
            else -> AppContextMode.GENERAL
        }
    }

    // 2. Inline Math Calculator (e.g. "15000*3=" -> "45,000")
    fun evaluateInlineMath(textBeforeCursor: String): Pair<Int, String>? {
        if (!textBeforeCursor.endsWith("=")) return null
        val exprMatch = Regex("([0-9]+(?:\.[0-9]+)?(?:\s*[+\-*/×÷]\s*[0-9]+(?:\.[0-9]+)?)+)=$")
            .find(textBeforeCursor) ?: return null

        val fullMatch = exprMatch.value
        val rawExpr = exprMatch.groupValues[1]
            .replace("×", "*")
            .replace("÷", "/")
            .replace("\s+".toRegex(), "")

        return try {
            val result = evalSimpleExpression(rawExpr)
            val formatted = if (abs(result - result.toLong()) < 1e-9) {
                DecimalFormat("#,###").format(result.toLong())
            } else {
                DecimalFormat("#,###.##").format(result)
            }
            Pair(fullMatch.length, formatted)
        } catch (_: Exception) {
            null
        }
    }

    private fun evalSimpleExpression(expr: String): Double {
        // Recursive descent parser for +, -, *, /
        var pos = 0
        fun parseExpression(): Double {
            var x = parseTerm()
            while (pos < expr.length) {
                when (expr[pos]) {
                    '+' -> { pos++; x += parseTerm() }
                    '-' -> { pos++; x -= parseTerm() }
                    else -> return x
                }
            }
            return x
        }
        fun parseTerm(): Double {
            var x = parseFactor()
            while (pos < expr.length) {
                when (expr[pos]) {
                    '*' -> { pos++; x *= parseFactor() }
                    '/' -> { pos++; val d = parseFactor(); if (d == 0.0) throw ArithmeticException("Div0"); x /= d }
                    else -> return x
                }
            }
            return x
        }
        fun parseFactor(): Double {
            val start = pos
            while (pos < expr.length && (expr[pos].isDigit() || expr[pos] == '.')) pos++
            return expr.substring(start, pos).toDouble()
        }
        return parseExpression()
    }

    // 3. Burglish -> Burmese Smart Transliteration Dictionary
    private val burglishMap = mapOf(
        "mingalaba" to "မင်္ဂလာပါ",
        "mingalarpar" to "မင်္ဂလာပါ",
        "naykaunglar" to "နေကောင်းလား",
        "naykaung" to "နေကောင်း",
        "kyaezu" to "ကျေးဇူး",
        "kyayzu" to "ကျေးဇူး",
        "kyaezubar" to "ကျေးဇူးပါ",
        "hote" to "ဟုတ်",
        "hotekae" to "ဟုတ်ကဲ့",
        "ok" to "အိုကေ",
        "bylolal" to "ဘယ်လိုလဲ",
        "bylol" to "ဘယ်လိုလဲ",
        "baloknelal" to "ဘာလုပ်နေလဲ",
        "sarpyibylar" to "စားပြီးပြီလား",
        "sarpyibi" to "စားပြီးပြီ",
        "ya" to "ရတယ်",
        "yatal" to "ရတယ်",
        "mayabu" to "မရဘူး",
        "thi" to "သိတယ်",
        "mathibu" to "မသိဘူး",
        "chit" to "ချစ်တယ်",
        "kaung" to "ကောင်းတယ်",
        "kaungtal" to "ကောင်းတယ်",
        "khana" to "ခဏ",
        "khanasount" to "ခဏစောင့်",
        "lanel" to "လာနေပြီ",
        "pyan" to "ပြန်",
        "thwar" to "သွား",
        "myanmar" to "မြန်မာ",
        "yangon" to "ရန်ကုန်"
    )

    fun getBurglishSuggestions(currentWord: String): List<String> {
        val lower = currentWord.lowercase().trim()
        if (lower.length < 2) return emptyList()
        val exact = burglishMap[lower]
        val prefixMatches = burglishMap.entries
            .filter { it.key.startsWith(lower) && it.value != exact }
            .map { it.value }
            .distinct()
            .take(2)
        return listOfNotNull(exact) + prefixMatches
    }

    // 4. Lightweight Zawgyi Detection & Basic Normalization to Unicode
    fun isLikelyZawgyi(text: String): Boolean {
        val zgPatterns = listOf(
            "\u1031[\u1000-\u1021]", // E-vowel before consonant
            "[\u1060-\u1097]",        // Zawgyi-only code points
            "\u103A\u1037",           // Asat + dot below wrong order
            "\u103B[\u1000-\u1021]"  // Medial ra before consonant
        )
        return zgPatterns.any { Regex(it).containsMatchIn(text) }
    }

    fun convertZawgyiToUnicode(input: String): String {
        if (!isLikelyZawgyi(input)) return input
        var out = input
        // Reorder medial ra & e-vowel before consonant
        out = out.replace(Regex("(\u1031)([\u1000-\u1021])"), "$2$1")
        out = out.replace(Regex("([\u103B\u107E-\u1084])([\u1000-\u1021])"), "$2\u103C")
        // Common Zawgyi codepoint replacements
        val map = mapOf(
            "ဳ" to "ု",
            "ဴ" to "ူ",
            "္" to "်",
            "်" to "ျ",
            "ျ" to "ြ",
            "ြ" to "ွ",
            "ွ" to "ှ",
            "ၚ" to "ါ်",
            "ၤ" to "င်္",
            "ၽ" to "ျ",
            "ႊ" to "ွှ",
            "ႏ" to "န",
            "႐" to "ရ",
            "႔" to "့",
            "႕" to "့"
        )
        map.forEach { (k, v) -> out = out.replace(k, v) }
        return out
    }
}

package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    private val indonesiaLocale = Locale.forLanguageTag("id-ID")

    private fun isoFormatter(): SimpleDateFormat =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }

    private fun fullIndoFormatter(): SimpleDateFormat =
        SimpleDateFormat("EEEE, d MMM yyyy", indonesiaLocale)

    private fun shortIndoFormatter(): SimpleDateFormat =
        SimpleDateFormat("d MMM", indonesiaLocale)

    private fun dayLetterFormatter(): SimpleDateFormat =
        SimpleDateFormat("EEE", indonesiaLocale)

    fun todayIso(): String = isoFormatter().format(Date())

    fun epochMillisToIso(millis: Long): String {
        val cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = millis
        }
        return isoFormatter().apply {
            timeZone = java.util.TimeZone.getTimeZone("UTC")
        }.format(cal.time)
    }

    fun isoToEpochMillis(iso: String): Long {
        val utcFmt = isoFormatter().apply {
            timeZone = java.util.TimeZone.getTimeZone("UTC")
        }
        val parsed = runCatching { utcFmt.parse(iso) }.getOrNull() ?: Date()
        return parsed.time
    }

    fun shiftDays(iso: String, deltaDays: Int): String {
        val parsed = runCatching { isoFormatter().parse(iso) }.getOrNull() ?: Date()
        val cal = Calendar.getInstance().apply {
            time = parsed
            add(Calendar.DAY_OF_YEAR, deltaDays)
        }
        return isoFormatter().format(cal.time)
    }

    fun lastNDaysIso(endIso: String, days: Int): List<String> {
        val result = mutableListOf<String>()
        for (i in (days - 1) downTo 0) {
            result.add(shiftDays(endIso, -i))
        }
        return result
    }

    fun formatDisplayDate(iso: String): String {
        val today = todayIso()
        val yesterday = shiftDays(today, -1)
        val parsed = runCatching { isoFormatter().parse(iso) }.getOrNull() ?: return iso
        val shortDate = SimpleDateFormat("d MMM yyyy", indonesiaLocale).format(parsed)
        return when (iso) {
            today -> "Hari Ini, $shortDate"
            yesterday -> "Kemarin, $shortDate"
            else -> fullIndoFormatter().format(parsed).replaceFirstChar { it.uppercase(indonesiaLocale) }
        }
    }

    fun formatGroupDate(iso: String): String {
        val today = todayIso()
        val yesterday = shiftDays(today, -1)
        val parsed = runCatching { isoFormatter().parse(iso) }.getOrNull() ?: return iso
        val formatted = fullIndoFormatter().format(parsed).replaceFirstChar { it.uppercase(indonesiaLocale) }
        return when (iso) {
            today -> "Hari Ini · $formatted"
            yesterday -> "Kemarin · $formatted"
            else -> formatted
        }
    }

    fun formatShortDayLabel(iso: String): String {
        val parsed = runCatching { isoFormatter().parse(iso) }.getOrNull() ?: return iso.takeLast(2)
        return dayLetterFormatter().format(parsed).take(3).replaceFirstChar { it.uppercase(indonesiaLocale) }
    }

    fun formatShortDateLabel(iso: String): String {
        val parsed = runCatching { isoFormatter().parse(iso) }.getOrNull() ?: return iso.takeLast(2)
        return shortIndoFormatter().format(parsed)
    }

    fun formatFeedWeight(grams: Int): String {
        if (grams <= 0) return "0 g"
        return if (grams >= 1000) {
            val kg = grams / 1000.0
            if (grams % 1000 == 0) {
                "${grams / 1000} kg"
            } else {
                String.format(indonesiaLocale, "%.2f kg", kg).replace(",00", "")
            }
        } else {
            "$grams g"
        }
    }

    fun formatRupiah(amount: Int): String {
        val formatter = java.text.NumberFormat.getIntegerInstance(indonesiaLocale)
        return "Rp${formatter.format(amount)}"
    }
}

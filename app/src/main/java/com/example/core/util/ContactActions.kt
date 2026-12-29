package com.example.core.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ContactActions {
    fun dialPhone(context: Context, rawPhone: String): Boolean {
        val clean = rawPhone.replace(Regex("[^0-9+]"), "")
        if (clean.isBlank()) return false
        return try {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean"))
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    fun openWhatsApp(context: Context, rawNumber: String, message: String): Boolean {
        var digits = rawNumber.replace(Regex("[^0-9]"), "")
        if (digits.isBlank()) return false
        // Automatically prefix Tunisian country code (+216) for local 8-digit numbers
        if (digits.length == 8) {
            digits = "216$digits"
        }
        val encodedMsg = URLEncoder.encode(message, "UTF-8")
        val uri = Uri.parse("https://wa.me/$digits?text=$encodedMsg")
        return try {
            val intent = Intent(Intent.ACTION_VIEW, uri)
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }
}

object DateFormatters {
    fun formatDate(millis: Long, isArabic: Boolean): String {
        val locale = if (isArabic) Locale("ar", "TN") else Locale.FRENCH
        return SimpleDateFormat("dd MMM yyyy", locale).format(Date(millis))
    }

    fun formatDateShort(millis: Long, isArabic: Boolean): String {
        val locale = if (isArabic) Locale("ar", "TN") else Locale.FRENCH
        return SimpleDateFormat("dd/MM/yyyy", locale).format(Date(millis))
    }

    fun formatDateTime(millis: Long, isArabic: Boolean): String {
        val locale = if (isArabic) Locale("ar", "TN") else Locale.FRENCH
        return SimpleDateFormat("dd MMM yyyy · HH:mm", locale).format(Date(millis))
    }

    fun formatTime(millis: Long): String =
        SimpleDateFormat("HH:mm", Locale.US).format(Date(millis))

    fun formatDayBadge(millis: Long, isArabic: Boolean): Pair<String, String> {
        val locale = if (isArabic) Locale("ar", "TN") else Locale.FRENCH
        val day = SimpleDateFormat("dd", Locale.US).format(Date(millis))
        val month = SimpleDateFormat("MMM", locale).format(Date(millis)).uppercase(locale)
        return day to month
    }
}

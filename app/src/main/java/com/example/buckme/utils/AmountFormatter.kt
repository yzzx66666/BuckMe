package com.example.buckme.utils

import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object AmountFormatter {

    private val currencyFormat = DecimalFormat("#,##0.00")

    fun formatCentsToCurrency(cents: Long, currencySymbol: String = "$"): String {
        val dollars = cents / 100.0
        val isNegative = cents < 0
        val absDollars = abs(dollars)
        val formatted = currencyFormat.format(absDollars)
        return if (isNegative) "-$currencySymbol$formatted" else "$currencySymbol$formatted"
    }

    fun parseCurrencyToCents(input: String): Long? {
        val trimmed = input.trim().replace(",", "")
        if (trimmed.isEmpty()) return null
        
        return try {
            val parts = trimmed.split(".")
            if (parts.size > 2) return null
            
            val integerPart = parts[0].toLongOrNull() ?: return null
            if (integerPart < 0) return null
            
            val decimalPartString = if (parts.size == 2) parts[1] else ""
            if (decimalPartString.length > 2) return null // Max 2 decimal places allowed
            
            val decimalPart = when (decimalPartString.length) {
                0 -> 0L
                1 -> (decimalPartString + "0").toLong()
                2 -> decimalPartString.toLong()
                else -> return null
            }
            
            integerPart * 100L + decimalPart
        } catch (e: Exception) {
            null
        }
    }

    fun formatDate(timestamp: Long, pattern: String = "yyyy-MM-dd"): String {
        val sdf = SimpleDateFormat(pattern, Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    fun formatDateTime(timestamp: Long, pattern: String = "yyyy-MM-dd HH:mm"): String {
        val sdf = SimpleDateFormat(pattern, Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
}

package com.techinfo.expense.core.model

import kotlin.math.abs

/**
 * Pure Kotlin currency formatting helper shared by Android and future iOS.
 * Converts integer minor units (e.g., 25050 -> "INR 250.50").
 */
object MoneyFormatter {
    fun formatMinorUnits(amountMinor: Long, currencyCode: String = "INR"): String {
        val sign = if (amountMinor < 0) "-" else ""
        val absValue = abs(amountMinor)
        val major = absValue / 100
        val minor = absValue % 100
        val minorStr = minor.toString().padStart(2, '0')
        return "$sign$currencyCode $major.$minorStr"
    }

    /**
     * Parses a user-entered decimal string (e.g., "123.45") into minor units (12345L).
     * Returns null when the input is not a valid non-negative amount with up to 2 decimal places.
     */
    fun parseToMinorUnits(input: String): Long? {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return null
        val match = Regex("^(\\d+)(?:\\.(\\d{1,2}))?$").matchEntire(trimmed) ?: return null
        val major = match.groupValues[1].toLongOrNull() ?: return null
        val minorPart = match.groupValues[2].padEnd(2, '0').ifEmpty { "00" }.toLongOrNull() ?: return null
        return major * 100 + minorPart
    }
}

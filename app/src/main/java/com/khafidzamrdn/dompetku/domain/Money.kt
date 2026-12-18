package com.khafidzamrdn.dompetku.domain

object Money {
    const val MAX_AMOUNT = 9_999_999_999_999L
    const val MAX_DIGITS = 13

    fun sanitizeDigits(input: String): String =
        input.filter { it.isDigit() }.trimStart('0').take(MAX_DIGITS)

    fun groupDigits(digits: String): String {
        if (digits.isEmpty()) return ""
        return digits.reversed().chunked(3).joinToString(".").reversed()
    }

    fun formatInput(digits: String): String = groupDigits(digits)

    fun parseDigits(digits: String): Long? =
        digits.filter { it.isDigit() }
            .trimStart('0')
            .toLongOrNull()
            ?.takeIf { it > 0L }
            ?.coerceAtMost(MAX_AMOUNT)

    fun formatRupiah(amount: Long): String {
        if (amount == 0L) return "Rp 0"
        val negative = amount < 0L
        val absolute = if (amount == Long.MIN_VALUE) Long.MAX_VALUE else kotlin.math.abs(amount)
        val body = "Rp ${groupDigits(absolute.toString())}"
        return if (negative) "-$body" else body
    }

    fun formatCompactRupiah(amount: Long): String {
        if (amount == 0L) return "Rp 0"
        val negative = amount < 0L
        val absolute = if (amount == Long.MIN_VALUE) Long.MAX_VALUE else kotlin.math.abs(amount)
        val sign = if (negative) "-" else ""
        return when {
            absolute >= 1_000_000_000L -> sign + compact(absolute, 1_000_000_000L, "M")
            absolute >= 1_000_000L -> sign + compact(absolute, 1_000_000L, "jt")
            absolute >= 1_000L -> sign + compact(absolute, 1_000L, "rb")
            else -> "${sign}Rp $absolute"
        }
    }

    fun formatSignedRupiah(amount: Long): String = when {
        amount > 0L -> "+${formatRupiah(amount)}"
        amount < 0L -> "−${formatRupiah(absoluteAmount(amount))}"
        else -> formatRupiah(0L)
    }

    fun formatSignedCompactRupiah(amount: Long): String = when {
        amount > 0L -> "+${formatCompactRupiah(amount)}"
        amount < 0L -> "−${formatCompactRupiah(absoluteAmount(amount))}"
        else -> formatCompactRupiah(0L)
    }

    private fun absoluteAmount(amount: Long): Long =
        if (amount == Long.MIN_VALUE) Long.MAX_VALUE else kotlin.math.abs(amount)

    private fun compact(absolute: Long, unit: Long, suffix: String): String {
        val tenths = (absolute + unit / 20L) / (unit / 10L)
        val whole = tenths / 10L
        val fraction = tenths % 10L
        return if (fraction == 0L) {
            "Rp $whole $suffix"
        } else {
            "Rp $whole,$fraction $suffix"
        }
    }
}

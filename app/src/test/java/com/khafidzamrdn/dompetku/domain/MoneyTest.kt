package com.khafidzamrdn.dompetku.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyTest {

    @Test
    fun formatRupiah_formatsPositiveZeroAndNegative() {
        assertEquals("Rp 0", Money.formatRupiah(0L))
        assertEquals("Rp 1.250.000", Money.formatRupiah(1_250_000L))
        assertEquals("-Rp 25.000", Money.formatRupiah(-25_000L))
        assertEquals("Rp 9.999.999.999.999", Money.formatRupiah(Money.MAX_AMOUNT))
    }

    @Test
    fun sanitizeDigits_stripsNonDigitsLeadingZerosAndLimitsLength() {
        assertEquals("123", Money.sanitizeDigits("Rp 00.1.2.3"))
        assertEquals("", Money.sanitizeDigits("000"))
        assertEquals("1234567890123", Money.sanitizeDigits("12345678901234567"))
    }

    @Test
    fun parseDigits_rejectsEmptyAndZeroAndCapsAtMax() {
        assertNull(Money.parseDigits(""))
        assertNull(Money.parseDigits("0"))
        assertNull(Money.parseDigits("abc"))
        assertEquals(12_500L, Money.parseDigits("0012500"))
        assertEquals(Money.MAX_AMOUNT, Money.parseDigits("9999999999999"))
    }

    @Test
    fun formatInput_groupsThousands() {
        assertEquals("", Money.formatInput(""))
        assertEquals("1.250.000", Money.formatInput("1250000"))
    }

    @Test
    fun formatSignedRupiah_usesExplicitPlusAndMinus() {
        assertEquals("+Rp 25.000", Money.formatSignedRupiah(25_000L))
        assertEquals("−Rp 25.000", Money.formatSignedRupiah(-25_000L))
        assertEquals("Rp 0", Money.formatSignedRupiah(0L))
        assertEquals("+Rp 1,5 jt", Money.formatSignedCompactRupiah(1_500_000L))
        assertEquals("−Rp 1,5 jt", Money.formatSignedCompactRupiah(-1_500_000L))
        assertEquals("Rp 0", Money.formatSignedCompactRupiah(0L))
    }

    @Test
    fun formatCompactRupiah_usesIndonesianUnits() {
        assertEquals("Rp 999", Money.formatCompactRupiah(999L))
        assertEquals("Rp 15 rb", Money.formatCompactRupiah(15_000L))
        assertEquals("Rp 1,3 jt", Money.formatCompactRupiah(1_250_000L))
        assertEquals("Rp 2 jt", Money.formatCompactRupiah(2_000_000L))
        assertEquals("Rp 1 M", Money.formatCompactRupiah(1_000_000_000L))
        assertEquals("-Rp 1,5 jt", Money.formatCompactRupiah(-1_500_000L))
    }
}

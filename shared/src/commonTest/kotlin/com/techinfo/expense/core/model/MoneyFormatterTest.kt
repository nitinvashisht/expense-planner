package com.techinfo.expense.core.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MoneyFormatterTest {

    @Test
    fun formatsPositiveZeroAndNegativeAmounts() {
        assertEquals("INR 250.50", MoneyFormatter.formatMinorUnits(25050L, "INR"))
        assertEquals("INR 0.00", MoneyFormatter.formatMinorUnits(0L, "INR"))
        assertEquals("-USD 12.05", MoneyFormatter.formatMinorUnits(-1205L, "USD"))
    }

    @Test
    fun parsesValidAndRejectsInvalidInputs() {
        assertEquals(12345L, MoneyFormatter.parseToMinorUnits("123.45"))
        assertEquals(12300L, MoneyFormatter.parseToMinorUnits("123"))
        assertEquals(12350L, MoneyFormatter.parseToMinorUnits("123.5"))
        assertNull(MoneyFormatter.parseToMinorUnits(""))
        assertNull(MoneyFormatter.parseToMinorUnits("-5"))
        assertNull(MoneyFormatter.parseToMinorUnits("12.345"))
        assertNull(MoneyFormatter.parseToMinorUnits("abc"))
    }
}

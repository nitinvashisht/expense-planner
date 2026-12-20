package com.techinfo.expense

import com.techinfo.expense.core.model.MoneyFormatter
import org.junit.Assert.assertEquals
import org.junit.Test

class AndroidSmokeTest {
    @Test
    fun sharedFormatterIsReachableFromAndroidModule() {
        assertEquals("INR 99.95", MoneyFormatter.formatMinorUnits(9995L, "INR"))
    }
}

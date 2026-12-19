package com.nicos.percentageswithanimationcompose

import com.nicos.percentageswithanimationcompose.utils.percentageTextFormatter.formatPercentageText
import org.junit.Assert.assertEquals
import org.junit.Test

class PercentageTextFormatterTest {

    @Test
    fun withoutSymbol_showsTheRawValue() {
        // No symbol: the value itself, truncated, whatever the max is
        assertEquals("50", formatPercentageText(50f, 100f, showPercentageSymbol = false))
        assertEquals("150", formatPercentageText(150f, 200f, showPercentageSymbol = false))
        assertEquals("42", formatPercentageText(42.9f, 100f, showPercentageSymbol = false))
    }

    @Test
    fun withSymbol_showsThePercentageOfMax() {
        assertEquals("50%", formatPercentageText(50f, 100f, showPercentageSymbol = true))
        // Max isn't 100: 100 of 200 is 50%, not 100% (bug #32)
        assertEquals("50%", formatPercentageText(100f, 200f, showPercentageSymbol = true))
        assertEquals("100%", formatPercentageText(200f, 200f, showPercentageSymbol = true))
    }

    @Test
    fun withSymbol_maxOfZero_showsZero() {
        // No division by zero
        assertEquals("0%", formatPercentageText(10f, 0f, showPercentageSymbol = true))
    }

    @Test
    fun withSymbol_everyWholeValue_isExact() {
        // Checks 0..max for several maxes; catches float rounding like 53 of 100 showing "52%" (bug #44)
        for (max in listOf(3, 7, 10, 50, 100, 200, 360, 1000)) {
            for (value in 0..max) {
                val expected = "${value * 100 / max}%"
                val actual = formatPercentageText(
                    value.toFloat(),
                    max.toFloat(),
                    showPercentageSymbol = true
                )
                assertEquals("value $value of max $max", expected, actual)
            }
        }
    }
}
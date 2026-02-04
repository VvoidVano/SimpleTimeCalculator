package com.yjy.simpletimecal

import org.junit.Assert.assertEquals
import org.junit.Test

class TimeCalculatorTest {
    @Test
    fun testAutoCalcLogic() {
        val start = TimeCalculatorLogic.parseInputToMinutes("1200") // 12:00
        val add = TimeCalculatorLogic.parseInputToMinutes("330")   // 3:30
        val result = TimeCalculatorLogic.calculate(start, add, "+")
        assertEquals("15:30", TimeCalculatorLogic.formatMinutes(result))
    }

    @Test
    fun testMidnightWrap() {
        val start = TimeCalculatorLogic.parseInputToMinutes("2300") // 23:00
        val add = TimeCalculatorLogic.parseInputToMinutes("200")    // 2:00
        val result = TimeCalculatorLogic.calculate(start, add, "+")
        assertEquals("1:00", TimeCalculatorLogic.formatMinutes(result))
    }

    @Test
    fun testNegativeWrap() {
        val start = TimeCalculatorLogic.parseInputToMinutes("100")  // 1:00
        val sub = TimeCalculatorLogic.parseInputToMinutes("200")    // 2:00
        val result = TimeCalculatorLogic.calculate(start, sub, "-")
        assertEquals("23:00", TimeCalculatorLogic.formatMinutes(result))
    }
}
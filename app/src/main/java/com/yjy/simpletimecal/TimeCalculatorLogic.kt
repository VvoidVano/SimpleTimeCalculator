package com.yjy.simpletimecal

object TimeCalculatorLogic {
    /**
     * Parses input like "1234" into 754 minutes (12 hours * 60 + 34 minutes).
     */
    fun parseInputToMinutes(input: String): Long {
        if (input.isEmpty()) return 0L
        val value = input.toLongOrNull() ?: 0L
        val h = value / 100
        val m = value % 100
        return h * 60 + m
    }

    /**
     * Formats total minutes into "H:MM" or "HH:MM" format, 
     * wrapping around at 24 hours (1440 minutes).
     */
    fun formatMinutes(totalMinutes: Long): String {
        // Handle 24-hour wrap around (1440 minutes in a day)
        val normalizedMinutes = ((totalMinutes % 1440) + 1440) % 1440
        val h = normalizedMinutes / 60
        val m = normalizedMinutes % 60
        return "$h:${m.toString().padStart(2, '0')}"
    }

    /**
     * Performs calculation based on the operation.
     */
    fun calculate(v1: Long, v2: Long, operation: String?): Long {
        return when (operation) {
            "+" -> v1 + v2
            "-" -> v1 - v2
            else -> v2
        }
    }
}

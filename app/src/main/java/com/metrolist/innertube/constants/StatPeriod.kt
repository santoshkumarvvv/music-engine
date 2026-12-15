package com.metrolist.innertube.constants

import java.util.Calendar

enum class StatPeriod {
    WEEK_1,
    MONTH_1,
    MONTH_3,
    MONTH_6,
    YEAR_1,
    ALL;

    fun toTimeMillis(): Long {
        val cal = Calendar.getInstance()
        when (this) {
            WEEK_1 -> cal.add(Calendar.WEEK_OF_YEAR, -1)
            MONTH_1 -> cal.add(Calendar.MONTH, -1)
            MONTH_3 -> cal.add(Calendar.MONTH, -3)
            MONTH_6 -> cal.add(Calendar.MONTH, -6)
            YEAR_1 -> cal.add(Calendar.YEAR, -1)
            ALL -> return 0L
        }
        return cal.timeInMillis
    }
}

package com.homnay.todo.data

import java.time.LocalDate
import java.time.temporal.ChronoUnit

object Dates {
    private val DOW = listOf("Thứ hai", "Thứ ba", "Thứ tư", "Thứ năm", "Thứ sáu", "Thứ bảy", "Chủ nhật")
    private val SHORT = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")

    fun dow(d: LocalDate) = DOW[d.dayOfWeek.value - 1]
    fun shortDow(d: LocalDate) = SHORT[d.dayOfWeek.value - 1]
    fun header(d: LocalDate) = "${dow(d)}, ${d.dayOfMonth} tháng ${d.monthValue}"

    fun label(due: LocalDate?, time: String, today: LocalDate = LocalDate.now()): String {
        val day = due?.let {
            when (val diff = ChronoUnit.DAYS.between(today, it)) {
                0L -> "Hôm nay"
                1L -> "Ngày mai"
                -1L -> "Hôm qua"
                in 2L..6L -> dow(it)
                else -> "${it.dayOfMonth}/${it.monthValue}" + if (it.year != today.year) "/${it.year}" else ""
            }
        }
        return listOfNotNull(day, time.ifEmpty { null }).joinToString(" · ")
    }
}

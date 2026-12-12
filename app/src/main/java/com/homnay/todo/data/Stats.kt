package com.homnay.todo.data

import java.time.LocalDate

/** Các con số cho màn hình tổng quan và widget. */
class Stats(tasks: List<Task>, val today: LocalDate = LocalDate.now()) {
    private val forToday = tasks.filter { t ->
        t.due == today || (t.doneOn == today && t.due != null && !t.due.isAfter(today))
    }
    val doneToday = forToday.count { it.done }
    val totalToday = forToday.size
    val progress = if (totalToday == 0) 0f else doneToday.toFloat() / totalToday
    val overdue = tasks.count { !it.done && it.due != null && it.due.isBefore(today) }

    /** Việc chưa xong đến hạn hôm nay hoặc trước đó, việc quá hạn và gấp lên đầu. */
    val next: List<Task> = tasks.filter { !it.done && it.due != null && !it.due.isAfter(today) }
        .sortedWith(compareBy<Task>({ it.due }, { -it.priority }, { it.time.ifEmpty { "99" } }))

    val days: List<LocalDate> = (6 downTo 0).map { today.minusDays(it.toLong()) }
    val week: List<Int> = days.map { d -> tasks.count { it.doneOn == d } }
    val weekTotal = week.sum()

    /** Số ngày liên tiếp có ít nhất một việc xong (tính cả hôm nay nếu đã xong việc). */
    val streak: Int = run {
        val doneDays = tasks.mapNotNull { it.doneOn }.toSet()
        var d = if (today in doneDays) today else today.minusDays(1)
        var k = 0
        while (d in doneDays) { k++; d = d.minusDays(1) }
        k
    }
}

package com.homnay.todo.data

import java.time.LocalDate

data class Parsed(val title: String, val due: LocalDate?, val time: String, val priority: Int, val tag: String)

/** Hiểu câu gõ nhanh: "Họp nhóm mai 9h !cao #congviec". */
object QuickParse {
    private val I = setOf(RegexOption.IGNORE_CASE)

    fun parse(text: String, today: LocalDate = LocalDate.now()): Parsed {
        var s = " $text "
        var due: LocalDate? = null
        var time = ""
        var p = 0
        var tag = ""
        fun take(re: String, fn: (MatchResult) -> Unit) {
            val r = Regex(re, I)
            val m = r.find(s) ?: return
            fn(m)
            s = s.replaceRange(m.range, " ")
        }
        take("""\s!(cao|gấp|gap|3)(?=\s)""") { p = 3 }
        take("""\s!(vừa|vua|tb|2)(?=\s)""") { p = 2 }
        take("""\s!(thấp|thap|1)(?=\s)""") { p = 1 }
        take("""\s#([^\s#]+)(?=\s)""") { tag = it.groupValues[1].replace('-', ' ').replace('_', ' ') }
        take("""\s(\d{1,2})(?:h|:|giờ ?)(\d{2})?(?:p|')?(?=\s)""") {
            val h = it.groupValues[1].toInt()
            val mi = it.groupValues[2].ifEmpty { "0" }.toInt()
            if (h < 24 && mi < 60) time = "%02d:%02d".format(h, mi)
        }
        take("""\s(\d{1,2})/(\d{1,2})(?:/(\d{2,4}))?(?=\s)""") {
            val d = it.groupValues[1].toInt()
            val mo = it.groupValues[2].toInt()
            var y = it.groupValues[3].ifEmpty { today.year.toString() }.toInt()
            if (y < 100) y += 2000
            runCatching { LocalDate.of(y, mo, d) }.getOrNull()?.let { x ->
                due = if (it.groupValues[3].isEmpty() && x.isBefore(today)) x.plusYears(1) else x
            }
        }
        take("""\s(hôm nay|hom nay|nay)(?=\s)""") { due = today }
        take("""\s(ngày mốt|ngay mot|mốt|mot)(?=\s)""") { due = today.plusDays(2) }
        take("""\s(ngày mai|ngay mai|mai)(?=\s)""") { due = today.plusDays(1) }
        take("""\s(tuần sau|tuan sau)(?=\s)""") { due = today.plusDays(7) }
        take("""\s(chủ nhật|chu nhat|cn|thứ ?([2-7])|thu ?([2-7])|t([2-7]))(?=\s)""") {
            val n = it.groupValues.drop(2).firstOrNull { g -> g.isNotEmpty() }
            // java.time: thứ hai = 1 ... chủ nhật = 7; "thứ 2" là thứ hai
            val target = n?.toInt()?.minus(1) ?: 7
            var k = (target - today.dayOfWeek.value + 7) % 7
            if (k == 0) k = 7
            due = today.plusDays(k.toLong())
        }
        if (time.isNotEmpty() && due == null) due = today
        return Parsed(s.replace(Regex("\\s+"), " ").trim(), due, time, p, tag)
    }
}

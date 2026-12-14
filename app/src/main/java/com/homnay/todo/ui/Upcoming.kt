package com.homnay.todo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.homnay.todo.data.Dates
import com.homnay.todo.data.Task
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Màn hình Sắp tới: dải 14 ngày tới ở trên, bên dưới là lịch việc theo từng ngày (từ ngày mai trở đi). */
@Composable
fun Upcoming(tasks: List<Task>, today: LocalDate, onToggle: (Task) -> Unit, onOpen: (Task) -> Unit) {
    val cs = MaterialTheme.colorScheme
    val future = tasks.filter { !it.done && it.due != null && it.due.isAfter(today) }
    val byDay = future.groupBy { it.due!! }.toSortedMap()
        .mapValues { (_, l) -> l.sortedWith(compareBy<Task>({ it.time.ifEmpty { "99" } }, { -it.priority })) }
    val strip = (1..14).map { today.plusDays(it.toLong()) }
    val week = future.count { !it.due!!.isAfter(today.plusDays(7)) }

    // Vị trí tiêu đề của từng ngày trong danh sách, để chạm vào dải ngày thì cuộn tới đúng chỗ.
    val headerIndex = HashMap<LocalDate, Int>()
    var idx = 2
    byDay.forEach { (d, l) -> headerIndex[d] = idx; idx += 1 + l.size }

    val list = rememberLazyListState()
    val scope = rememberCoroutineScope()

    LazyColumn(Modifier.fillMaxSize(), state = list, contentPadding = PaddingValues(bottom = 24.dp)) {
        item(key = "sum") {
            Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp)) {
                Text("Sắp tới", style = MaterialTheme.typography.headlineMedium)
                Text(
                    if (future.isEmpty()) "Chưa có việc nào sau hôm nay."
                    else "$week việc trong 7 ngày tới · ${future.size} việc tất cả",
                    style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant,
                )
            }
        }
        item(key = "strip") {
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(strip, key = { it.toString() }) { d ->
                    val n = byDay[d]?.size ?: 0
                    val hasHigh = byDay[d]?.any { it.priority == 3 } == true
                    Column(
                        Modifier.width(56.dp).clip(RoundedCornerShape(16.dp))
                            .then(if (n > 0) Modifier.background(bandColor()) else Modifier.border(1.dp, cs.outlineVariant, RoundedCornerShape(16.dp)))
                            .clickable(enabled = n > 0) { headerIndex[d]?.let { scope.launch { list.animateScrollToItem(it) } } }
                            .padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        val fg = if (n > 0) Color.White else cs.onSurfaceVariant
                        Text(Dates.shortDow(d), style = MaterialTheme.typography.labelSmall, color = fg)
                        Text("${d.dayOfMonth}", style = MaterialTheme.typography.titleLarge, color = if (n > 0) Color.White else cs.onSurface)
                        Box(Modifier.height(18.dp), contentAlignment = Alignment.Center) {
                            if (n > 0) Box(
                                Modifier.size(18.dp).clip(CircleShape).background(if (hasHigh) Coral else Color.White.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center,
                            ) { Text("$n", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }
        }
        if (byDay.isEmpty()) item(key = "empty") {
            Text(
                "Thêm việc có ngày, ví dụ \"Đóng tiền nhà thứ 6\", ở thẻ Danh sách để thấy chúng ở đây.",
                Modifier.fillMaxWidth().padding(40.dp), textAlign = TextAlign.Center, color = cs.onSurfaceVariant,
            )
        }
        byDay.forEach { (d, l) ->
            item(key = "d-$d") { DayHeader(d, today, l.size) }
            items(l, key = { it.id }) { t ->
                Column(Modifier.padding(horizontal = 4.dp)) { TaskRow(t, today, { onToggle(t) }, { onOpen(t) }) }
            }
        }
    }
}

@Composable
private fun DayHeader(d: LocalDate, today: LocalDate, count: Int) {
    val cs = MaterialTheme.colorScheme
    val diff = ChronoUnit.DAYS.between(today, d)
    val name = if (diff == 1L) "Ngày mai" else Dates.dow(d)
    val sub = when {
        diff >= 7 -> "${d.dayOfMonth}/${d.monthValue} · còn $diff ngày"
        else -> "${d.dayOfMonth}/${d.monthValue}"
    }
    Row(
        Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 4.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        Text(name, style = MaterialTheme.typography.titleMedium, color = if (diff == 1L) cs.primary else cs.onSurface)
        Spacer(Modifier.width(8.dp))
        Text(sub, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, modifier = Modifier.weight(1f))
        Text("$count việc", style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
    }
}

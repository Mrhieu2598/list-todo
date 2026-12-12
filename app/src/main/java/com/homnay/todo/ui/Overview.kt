package com.homnay.todo.ui

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.homnay.todo.data.Dates
import com.homnay.todo.data.Stats
import com.homnay.todo.data.Task
import com.homnay.todo.widget.LargeReceiver
import com.homnay.todo.widget.SmallReceiver
import java.time.LocalDate

private val W = Color.White
private val W70 = Color.White.copy(alpha = 0.75f)

/** Màn hình tổng quan: giống widget nhưng to hơn, kèm nút đặt widget lên màn hình chính. */
@Composable
fun Overview(tasks: List<Task>, today: LocalDate, onToggle: (Task) -> Unit, onSeeOverdue: () -> Unit, onSeeAll: () -> Unit) {
    val s = Stats(tasks, today)
    val ctx = LocalContext.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(bandColor()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(132.dp), contentAlignment = Alignment.Center) {
                    ProgressRing(s.progress, Modifier.fillMaxSize(), W.copy(alpha = 0.22f), W)
                    Text("${(s.progress * 100).toInt()}%", style = MaterialTheme.typography.headlineMedium, color = W)
                }
                Spacer(Modifier.width(18.dp))
                Column {
                    Text("${s.doneToday}/${s.totalToday}", style = MaterialTheme.typography.displaySmall, color = W)
                    Text(
                        if (s.totalToday > 0 && s.doneToday == s.totalToday) "Xong hết rồi, tuyệt!" else "việc hôm nay đã xong",
                        style = MaterialTheme.typography.bodyMedium, color = W70,
                    )
                }
            }
            if (s.overdue > 0) {
                Button(
                    onSeeOverdue, Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Coral, contentColor = W),
                    shape = RoundedCornerShape(14.dp),
                ) { Text("${s.overdue} việc đã quá hạn, xem ngay") }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (s.next.isEmpty()) Text("Không còn việc nào cho hôm nay.", color = W70)
                s.next.take(3).forEach { t ->
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(W.copy(alpha = 0.1f)).padding(end = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RoundCheck(false, { onToggle(t) }, W, size = 24.dp, label = "Hoàn thành ${t.title}")
                        Text(t.title, Modifier.weight(1f), color = W, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        val late = t.due != null && t.due.isBefore(today)
                        Text(if (late) "Quá hạn" else t.time, style = MaterialTheme.typography.bodySmall, color = if (late) Color(0xFFFFB3A8) else W70)
                    }
                }
                if (s.next.size > 3) Text("và ${s.next.size - 3} việc nữa", style = MaterialTheme.typography.bodySmall, color = W70)
            }
            WeekBars(s)
            Row(Modifier.fillMaxWidth().padding(top = 4.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("Chuỗi ngày làm việc", style = MaterialTheme.typography.bodySmall, color = W70)
                    Text("${s.streak} ngày", style = MaterialTheme.typography.titleLarge, color = W)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Xong tuần này", style = MaterialTheme.typography.bodySmall, color = W70)
                    Text("${s.weekTotal} việc", style = MaterialTheme.typography.titleLarge, color = W)
                }
            }
        }

        OutlinedButton(onSeeAll, Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp)) { Text("Mở danh sách việc") }

        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(MaterialTheme.colorScheme.surfaceContainer).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Widget màn hình chính", style = MaterialTheme.typography.titleMedium)
            Text(
                "Cỡ nhỏ 2×2 chỉ có vòng tiến độ. Cỡ lớn 4×3 có thêm việc kế tiếp (chạm để đánh dấu xong) và cột 7 ngày.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            val mgr = AppWidgetManager.getInstance(ctx)
            val canPin = Build.VERSION.SDK_INT >= 26 && mgr.isRequestPinAppWidgetSupported
            if (canPin) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button({ mgr.requestPinAppWidget(ComponentName(ctx, LargeReceiver::class.java), null, null) }, Modifier.weight(1f).height(48.dp)) {
                        Icon(Icons.Rounded.Widgets, null); Spacer(Modifier.width(6.dp)); Text("Đặt cỡ lớn")
                    }
                    OutlinedButton({ mgr.requestPinAppWidget(ComponentName(ctx, SmallReceiver::class.java), null, null) }, Modifier.weight(1f).height(48.dp)) {
                        Text("Đặt cỡ nhỏ")
                    }
                }
            } else {
                Text("Nhấn giữ màn hình chính, chọn Tiện ích (Widget), tìm \"Hôm nay\".", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun WeekBars(s: Stats) {
    val mx = (s.week.maxOrNull() ?: 0).coerceAtLeast(1)
    Row(Modifier.fillMaxWidth().height(116.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        s.week.forEachIndexed { i, n ->
            val isToday = i == s.week.lastIndex
            Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$n", style = MaterialTheme.typography.labelSmall, color = W70)
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
                    Box(
                        Modifier.width(26.dp).fillMaxHeight((n.toFloat() / mx).coerceAtLeast(0.04f))
                            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 3.dp, bottomEnd = 3.dp))
                            .background(if (isToday) W else W.copy(alpha = 0.35f)),
                    )
                }
                Text(
                    if (isToday) "Nay" else Dates.shortDow(s.days[i]),
                    style = MaterialTheme.typography.labelSmall, color = W,
                    fontWeight = if (isToday) FontWeight.Bold else null,
                )
            }
        }
    }
}

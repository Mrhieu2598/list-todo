package com.homnay.todo.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.homnay.todo.data.Dates
import com.homnay.todo.data.Sub
import com.homnay.todo.data.Task
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditSheet(task: Task, tags: List<String>, onDismiss: () -> Unit, onSave: (Task) -> Unit, onDelete: () -> Unit) {
    val ctx = LocalContext.current
    val cs = MaterialTheme.colorScheme
    var title by remember(task.id) { mutableStateOf(task.title) }
    var due by remember(task.id) { mutableStateOf(task.due) }
    var time by remember(task.id) { mutableStateOf(task.time) }
    var prio by remember(task.id) { mutableStateOf(task.priority) }
    var tag by remember(task.id) { mutableStateOf(task.tag) }
    var note by remember(task.id) { mutableStateOf(task.note) }
    val subs = remember(task.id) { mutableStateListOf<Sub>().apply { addAll(task.subs) } }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).imePadding().navigationBarsPadding()
                .padding(horizontal = 20.dp).padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text("Sửa việc", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(title, { title = it }, Modifier.fillMaxWidth(), label = { Text("Tên việc") }, shape = RoundedCornerShape(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton({
                    val d = due ?: LocalDate.now()
                    DatePickerDialog(ctx, { _, y, m, day -> due = LocalDate.of(y, m + 1, day) }, d.year, d.monthValue - 1, d.dayOfMonth).show()
                }, Modifier.weight(1f).height(48.dp)) {
                    Icon(Icons.Rounded.Event, null); Spacer(Modifier.width(6.dp))
                    Text(due?.let { Dates.label(it, "") } ?: "Chọn ngày")
                }
                OutlinedButton({
                    val h = time.substringBefore(":", "9").toIntOrNull() ?: 9
                    val mi = time.substringAfter(":", "0").toIntOrNull() ?: 0
                    TimePickerDialog(ctx, { _, hh, mm -> time = "%02d:%02d".format(hh, mm); if (due == null) due = LocalDate.now() }, h, mi, true).show()
                }, Modifier.weight(1f).height(48.dp)) {
                    Icon(Icons.Rounded.Schedule, null); Spacer(Modifier.width(6.dp))
                    Text(time.ifEmpty { "Chọn giờ" })
                }
            }
            if (due != null || time.isNotEmpty()) {
                TextButton({ due = null; time = "" }) { Text("Bỏ ngày và giờ") }
            }

            Text("Ưu tiên", style = MaterialTheme.typography.labelLarge, color = cs.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                priorityName.forEachIndexed { i, n -> FilterChip(prio == i, { prio = i }, { Text(n) }) }
            }

            OutlinedTextField(tag, { tag = it }, Modifier.fillMaxWidth(), label = { Text("Nhãn") }, singleLine = true, shape = RoundedCornerShape(12.dp))
            val others = tags.filter { it != tag }
            if (others.isNotEmpty()) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                others.take(4).forEach { g -> FilterChip(false, { tag = g }, { Text("#$g") }) }
            }

            OutlinedTextField(note, { note = it }, Modifier.fillMaxWidth(), label = { Text("Ghi chú") }, minLines = 2, shape = RoundedCornerShape(12.dp))

            Text("Việc con", style = MaterialTheme.typography.labelLarge, color = cs.onSurfaceVariant)
            subs.forEachIndexed { i, s ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RoundCheck(s.done, { subs[i] = s.copy(done = !s.done) }, if (s.done) Ok else cs.onSurfaceVariant, size = 22.dp)
                    OutlinedTextField(s.text, { subs[i] = s.copy(text = it) }, Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(10.dp))
                    IconButton({ subs.removeAt(i) }) { Icon(Icons.Rounded.Close, "Xoá việc con") }
                }
            }
            TextButton({ subs.add(Sub("")) }) { Icon(Icons.Rounded.Add, null); Spacer(Modifier.width(4.dp)); Text("Thêm việc con") }

            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onDelete) { Text("Xoá việc", color = Coral) }
                Spacer(Modifier.weight(1f))
                TextButton(onDismiss) { Text("Huỷ") }
                Spacer(Modifier.width(8.dp))
                Button({
                    onSave(
                        task.copy(
                            title = title.trim().ifEmpty { task.title }, due = due, time = time, priority = prio,
                            tag = tag.trim(), note = note.trim(), subs = subs.filter { it.text.isNotBlank() },
                        ),
                    )
                }, Modifier.height(48.dp)) { Text("Lưu") }
            }
        }
    }
}

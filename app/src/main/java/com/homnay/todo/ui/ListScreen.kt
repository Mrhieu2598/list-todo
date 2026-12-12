package com.homnay.todo.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.homnay.todo.data.Dates
import com.homnay.todo.data.QuickParse
import com.homnay.todo.data.Task
import java.time.LocalDate

private class Group(val key: String, val title: String, val items: List<Task>, val color: Color? = null)

@Composable
fun ListScreen(
    tasks: List<Task>, today: LocalDate,
    onAdd: (Task) -> Unit, onToggle: (Task) -> Unit, onOpen: (Task) -> Unit, onClearSamples: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    var input by rememberSaveable { mutableStateOf("") }
    var query by rememberSaveable { mutableStateOf("") }
    var tag by rememberSaveable { mutableStateOf("") }
    var showDone by rememberSaveable { mutableStateOf(false) }

    val parsed = QuickParse.parse(input, today)
    fun submit() {
        if (parsed.title.isBlank()) return
        onAdd(Task(title = parsed.title, due = parsed.due, time = parsed.time, priority = parsed.priority, tag = parsed.tag))
        input = ""
    }

    val tags = tasks.map { it.tag }.filter { it.isNotEmpty() }.distinct()
    val q = query.trim().lowercase()
    val vis = tasks.filter { t ->
        (tag.isEmpty() || t.tag == tag) && (q.isEmpty() || "${t.title} ${t.tag} ${t.note}".lowercase().contains(q))
    }
    val open = vis.filter { !it.done }
    val byTime = compareBy<Task>({ it.due }, { it.time.ifEmpty { "99" } }, { -it.priority })
    val groups = listOf(
        Group("od", "Quá hạn", open.filter { it.due != null && it.due.isBefore(today) }.sortedWith(byTime), Coral),
        Group("td", "Hôm nay", open.filter { it.due == today }.sortedWith(byTime)),
        Group("up", "Sắp tới", open.filter { it.due != null && it.due.isAfter(today) }.sortedWith(byTime)),
        Group("nd", "Không có hạn", open.filter { it.due == null }.sortedByDescending { it.priority }),
    ).filter { it.items.isNotEmpty() }
    val done = vis.filter { it.done }.sortedByDescending { it.doneOn }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item(key = "add") {
            Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        input, { input = it }, Modifier.weight(1f),
                        placeholder = { Text("Thêm việc… vd: Họp nhóm mai 9h !cao") },
                        singleLine = true, shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { submit() }),
                    )
                    Spacer(Modifier.width(8.dp))
                    FilledIconButton(
                        { submit() }, Modifier.padding(top = 6.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = Coral, contentColor = Color.White),
                    ) { Icon(Icons.Rounded.Add, "Thêm việc") }
                }
                val hint = if (input.isBlank()) {
                    "Gõ mai, thứ 6, 20/12, 9h30, !cao, #nhãn để đặt ngày, giờ, ưu tiên, nhãn."
                } else {
                    val bits = listOfNotNull(
                        Dates.label(parsed.due, parsed.time, today).ifEmpty { null },
                        if (parsed.priority > 0) "Ưu tiên ${priorityName[parsed.priority].lowercase()}" else null,
                        if (parsed.tag.isNotEmpty()) "#${parsed.tag}" else null,
                    )
                    if (bits.isEmpty()) "Sẽ thêm vào mục Không có hạn" else "Sẽ thêm: ${parsed.title.ifEmpty { "…" }} · ${bits.joinToString(" · ")}"
                }
                Text(hint, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp, start = 4.dp))
                OutlinedTextField(
                    query, { query = it }, Modifier.fillMaxWidth().padding(top = 10.dp),
                    placeholder = { Text("Tìm việc") }, singleLine = true, shape = RoundedCornerShape(14.dp),
                    leadingIcon = { Icon(Icons.Rounded.Search, null) },
                    trailingIcon = { if (query.isNotEmpty()) IconButton({ query = "" }) { Icon(Icons.Rounded.Close, "Xoá tìm kiếm") } },
                )
            }
        }
        if (tags.isNotEmpty()) item(key = "tags") {
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { FilterChip(tag.isEmpty(), { tag = "" }, { Text("Tất cả") }) }
                items(tags) { g -> FilterChip(tag == g, { tag = if (tag == g) "" else g }, { Text("#$g") }) }
            }
        }
        if (vis.isEmpty()) item(key = "empty") {
            Text(
                if (tasks.isEmpty()) "Chưa có việc nào. Gõ việc đầu tiên vào ô phía trên nhé." else "Không có việc nào khớp.",
                Modifier.fillMaxWidth().padding(40.dp), textAlign = TextAlign.Center, color = cs.onSurfaceVariant,
            )
        }
        groups.forEach { g ->
            item(key = "h-${g.key}") {
                Text(
                    "${g.title}  ${g.items.size}", style = MaterialTheme.typography.titleSmall,
                    color = g.color ?: cs.onSurfaceVariant, modifier = Modifier.padding(start = 20.dp, top = 20.dp, bottom = 2.dp),
                )
            }
            items(g.items, key = { it.id }) { t ->
                Column(Modifier.padding(horizontal = 4.dp)) { TaskRow(t, today, { onToggle(t) }, { onOpen(t) }) }
            }
        }
        if (done.isNotEmpty()) {
            item(key = "h-done") {
                Row(
                    Modifier.fillMaxWidth().clickable { showDone = !showDone }.padding(start = 20.dp, end = 16.dp, top = 20.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Đã xong  ${done.size}", style = MaterialTheme.typography.titleSmall, color = cs.onSurfaceVariant, modifier = Modifier.weight(1f))
                    Icon(if (showDone) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, if (showDone) "Thu gọn" else "Mở rộng", tint = cs.onSurfaceVariant)
                }
            }
            if (showDone) items(done, key = { it.id }) { t ->
                Column(Modifier.padding(horizontal = 4.dp)) { TaskRow(t, today, { onToggle(t) }, { onOpen(t) }) }
            }
        }
        if (tasks.any { it.sample }) item(key = "sample") {
            Row(Modifier.padding(horizontal = 20.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Đây là các việc mẫu để bạn xem thử.", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, modifier = Modifier.weight(1f))
                TextButton(onClearSamples) { Text("Xoá việc mẫu") }
            }
        }
    }
}

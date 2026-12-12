package com.homnay.todo.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.homnay.todo.data.Dates
import com.homnay.todo.data.Task
import java.time.LocalDate

/** Ô tick tròn, vùng chạm 48dp. */
@Composable
fun RoundCheck(checked: Boolean, onClick: () -> Unit, color: Color, size: Dp = 26.dp, label: String = "") {
    Box(
        Modifier.size(48.dp).clip(CircleShape).clickable(role = Role.Checkbox, onClickLabel = label, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(size).clip(CircleShape)
                .then(if (checked) Modifier.background(color) else Modifier.border(2.dp, color, CircleShape)),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(size * 0.7f))
        }
    }
}

@Composable
fun ProgressRing(progress: Float, modifier: Modifier, track: Color, bar: Color, stroke: Dp = 14.dp) {
    Canvas(modifier) {
        val sw = stroke.toPx()
        val tl = Offset(sw / 2, sw / 2)
        val sz = Size(size.width - sw, size.height - sw)
        drawArc(track, 0f, 360f, false, tl, sz, style = Stroke(sw))
        if (progress > 0f) drawArc(bar, -90f, 360f * progress.coerceIn(0f, 1f), false, tl, sz, style = Stroke(sw, cap = StrokeCap.Round))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TaskRow(t: Task, today: LocalDate, onToggle: () -> Unit, onOpen: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val late = !t.done && t.due != null && t.due.isBefore(today)
    Column {
        Row(Modifier.fillMaxWidth().padding(end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            RoundCheck(t.done, onToggle, if (t.done) Ok else cs.onSurfaceVariant, label = "Hoàn thành ${t.title}")
            Column(Modifier.weight(1f).clickable(onClick = onOpen).padding(vertical = 10.dp)) {
                Text(
                    t.title, style = MaterialTheme.typography.bodyLarge,
                    color = if (t.done) cs.onSurfaceVariant else cs.onSurface,
                    textDecoration = if (t.done) TextDecoration.LineThrough else null,
                    maxLines = 3, overflow = TextOverflow.Ellipsis,
                )
                val bits = buildList {
                    val d = Dates.label(t.due, t.time, today)
                    if (d.isNotEmpty() && !t.done) add(d to if (late) Coral else cs.onSurfaceVariant)
                    if (t.tag.isNotEmpty()) add("#${t.tag}" to cs.primary)
                    if (t.subs.isNotEmpty()) add("${t.subs.count { it.done }}/${t.subs.size} việc con" to cs.onSurfaceVariant)
                    if (t.note.isNotEmpty()) add("Có ghi chú" to cs.onSurfaceVariant)
                }
                if (bits.isNotEmpty()) FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    bits.forEach { (s, c) ->
                        Text(s, style = MaterialTheme.typography.bodySmall, color = c, fontWeight = if (c == Coral) FontWeight.SemiBold else null, maxLines = 1)
                    }
                }
            }
            if (t.priority > 0) Box(Modifier.size(10.dp).clip(CircleShape).background(priorityColor(t.priority)))
        }
        HorizontalDivider(color = cs.outlineVariant)
    }
}

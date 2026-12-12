package com.homnay.todo.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.homnay.todo.MainActivity
import com.homnay.todo.TodoApp
import com.homnay.todo.data.Dates
import com.homnay.todo.data.Stats
import com.homnay.todo.data.Task
import java.time.LocalDate

private val Teal = Color(0xFF0B5D63)
private val White = ColorProvider(Color.White)
private val Soft = ColorProvider(Color(0xCCFFFFFF))
private val Coral = ColorProvider(Color(0xFFFFB3A8))

val TaskKey = ActionParameters.Key<String>("task")

private fun repo(context: Context) = (context.applicationContext as TodoApp).repo

/** Bấm vào một việc trên widget là đánh dấu xong ngay, không cần mở app. */
class ToggleAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val id = parameters[TaskKey] ?: return
        (context.applicationContext as TodoApp).repo.toggle(id)
        Widgets.updateAll(context)
    }
}

object Widgets {
    suspend fun updateAll(context: Context) {
        runCatching {
            SmallWidget().updateAll(context)
            LargeWidget().updateAll(context)
        }
    }
}

@Composable
private fun Shell(content: @Composable () -> Unit) {
    Box(
        GlanceModifier.fillMaxSize().appWidgetBackground().cornerRadius(24.dp).background(Teal)
            .clickable(actionStartActivity<MainActivity>()),
    ) { content() }
}

class SmallWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repo = repo(context)
        provideContent {
            val tasks = repo.tasks.collectAsState().value
            val s = Stats(tasks, LocalDate.now())
            val size = LocalSize.current
            val ctx = LocalContext.current
            val ring = (minOf(size.width.value, size.height.value) - 56f).coerceIn(48f, 160f)
            Shell {
                Column(
                    GlanceModifier.fillMaxSize().padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        ImageProvider(Art.ring(ctx, ring, s.progress, "${(s.progress * 100).toInt()}%")),
                        "Đã xong ${s.doneToday} trên ${s.totalToday} việc hôm nay",
                        GlanceModifier.size(ring.dp),
                    )
                    Spacer(GlanceModifier.height(6.dp))
                    Text("${s.doneToday}/${s.totalToday} việc hôm nay", style = TextStyle(color = White, fontSize = 13.sp, fontWeight = FontWeight.Medium))
                    if (s.overdue > 0) Text("${s.overdue} quá hạn", style = TextStyle(color = Coral, fontSize = 12.sp, fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}

class LargeWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repo = repo(context)
        provideContent {
            val tasks = repo.tasks.collectAsState().value
            val today = LocalDate.now()
            val s = Stats(tasks, today)
            val size = LocalSize.current
            val ctx = LocalContext.current
            val tall = size.height.value >= 220f
            val ringDp = if (tall) 96f else (size.height.value - 40f).coerceIn(56f, 96f)
            val rowsRoom = ((size.height.value - 44f - (if (tall) 96f else 0f)) / 34f).toInt().coerceIn(1, 5)
            val next = s.next.take(rowsRoom)
            Shell {
                Column(GlanceModifier.fillMaxSize().padding(14.dp)) {
                    Row(GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.Vertical.Top) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Image(
                                ImageProvider(Art.ring(ctx, ringDp, s.progress, "${s.doneToday}/${s.totalToday}")),
                                "Đã xong ${s.doneToday} trên ${s.totalToday} việc hôm nay",
                                GlanceModifier.size(ringDp.dp),
                            )
                        }
                        Spacer(GlanceModifier.width(12.dp))
                        Column(GlanceModifier.defaultWeight()) {
                            Text(Dates.header(today), style = TextStyle(color = Soft, fontSize = 12.sp), maxLines = 1)
                            if (s.overdue > 0) {
                                Text("${s.overdue} việc quá hạn", style = TextStyle(color = Coral, fontSize = 12.sp, fontWeight = FontWeight.Bold), maxLines = 1)
                            }
                            Spacer(GlanceModifier.height(4.dp))
                            if (next.isEmpty()) {
                                Text(
                                    if (s.totalToday > 0) "Xong hết việc hôm nay!" else "Hôm nay chưa có việc nào",
                                    style = TextStyle(color = White, fontSize = 15.sp, fontWeight = FontWeight.Bold),
                                )
                            }
                            next.forEach { t -> TaskRow(ctx, t, today) }
                        }
                    }
                    if (tall) {
                        Spacer(GlanceModifier.defaultWeight())
                        val w = size.width.value - 28f
                        Image(
                            ImageProvider(Art.week(ctx, w, 84f, s.week, s.days.mapIndexed { i, d -> if (i == 6) "Nay" else Dates.shortDow(d) })),
                            "Số việc xong 7 ngày qua: ${s.week.joinToString()}",
                            GlanceModifier.fillMaxWidth().height(84.dp),
                        )
                        Text(
                            "Chuỗi ${s.streak} ngày · Tuần này xong ${s.weekTotal} việc",
                            style = TextStyle(color = Soft, fontSize = 12.sp), maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TaskRow(ctx: Context, t: Task, today: LocalDate) {
    val late = t.due != null && t.due.isBefore(today)
    Row(
        GlanceModifier.fillMaxWidth().height(34.dp)
            .clickable(actionRunCallback<ToggleAction>(actionParametersOf(TaskKey to t.id))),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(ImageProvider(Art.check(ctx, 20f, false)), "Đánh dấu xong ${t.title}", GlanceModifier.size(20.dp))
        Spacer(GlanceModifier.width(10.dp))
        Text(t.title, GlanceModifier.defaultWeight(), style = TextStyle(color = White, fontSize = 14.sp), maxLines = 1)
        val side = if (late) "Quá hạn" else t.time
        if (side.isNotEmpty()) {
            Text(side, style = TextStyle(color = if (late) Coral else Soft, fontSize = 12.sp), maxLines = 1)
        }
    }
}

class SmallReceiver : GlanceAppWidgetReceiver() { override val glanceAppWidget: GlanceAppWidget = SmallWidget() }
class LargeReceiver : GlanceAppWidgetReceiver() { override val glanceAppWidget: GlanceAppWidget = LargeWidget() }

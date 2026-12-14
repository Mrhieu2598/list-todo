package com.homnay.todo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.homnay.todo.data.Dates
import com.homnay.todo.data.Repo
import com.homnay.todo.data.Task
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun AppScreen(repo: Repo) {
    val tasks by repo.tasks.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var editingId by rememberSaveable { mutableStateOf<String?>(null) }
    val snack = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val today = LocalDate.now()

    /** Làm một thay đổi và cho phép hoàn tác trong vài giây. */
    fun withUndo(msg: String, action: () -> Unit) {
        val before = repo.snapshot()
        action()
        scope.launch {
            snack.currentSnackbarData?.dismiss()
            val r = snack.showSnackbar(msg, actionLabel = "Hoàn tác", duration = SnackbarDuration.Short)
            if (r == SnackbarResult.ActionPerformed) repo.restore(before)
        }
    }
    val toggle: (Task) -> Unit = { t -> withUndo(if (t.done) "Đã mở lại việc" else "Đã xong: ${t.title}") { repo.toggle(t.id) } }

    Scaffold(
        topBar = {
            Column(Modifier.fillMaxWidth().background(bandColor()).statusBarsPadding().padding(horizontal = 20.dp, vertical = 14.dp)) {
                Text("Hôm nay", style = MaterialTheme.typography.displaySmall, color = Color.White)
                Text(Dates.header(today), style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.8f))
            }
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(tab == 0, { tab = 0 }, { Icon(Icons.Rounded.DonutLarge, null) }, label = { Text("Tổng quan") })
                NavigationBarItem(tab == 1, { tab = 1 }, { Icon(Icons.Rounded.CalendarMonth, null) }, label = { Text("Sắp tới") })
                NavigationBarItem(tab == 2, { tab = 2 }, { Icon(Icons.Rounded.Checklist, null) }, label = { Text("Danh sách") })
            }
        },
        snackbarHost = { SnackbarHost(snack) },
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            when (tab) {
                0 -> Overview(tasks, today, onToggle = toggle, onSeeOverdue = { tab = 2 }, onSeeAll = { tab = 2 })
                1 -> Upcoming(tasks, today, onToggle = toggle, onOpen = { editingId = it.id })
                else -> ListScreen(
                    tasks, today,
                    onAdd = { repo.add(it) },
                    onToggle = toggle,
                    onOpen = { editingId = it.id },
                    onClearSamples = { withUndo("Đã xoá việc mẫu") { repo.clearSamples() } },
                )
            }
        }
    }

    val editing = tasks.firstOrNull { it.id == editingId }
    if (editing != null) {
        EditSheet(
            editing,
            tags = tasks.map { it.tag }.filter { it.isNotEmpty() }.distinct(),
            onDismiss = { editingId = null },
            onSave = { repo.update(it); editingId = null },
            onDelete = { withUndo("Đã xoá: ${editing.title}") { repo.delete(editing.id) }; editingId = null },
        )
    }
}

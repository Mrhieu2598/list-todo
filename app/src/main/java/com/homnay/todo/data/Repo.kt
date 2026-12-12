package com.homnay.todo.data

import android.content.Context
import com.homnay.todo.widget.Widgets
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray
import java.io.File
import java.time.LocalDate

/** Lưu toàn bộ việc trong một tệp JSON của app; mọi thay đổi cập nhật luôn widget. */
class Repo(private val context: Context) {
    private val file = File(context.filesDir, "tasks.json")
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _tasks = MutableStateFlow(load())
    val tasks: StateFlow<List<Task>> = _tasks

    private fun load(): List<Task> {
        if (!file.exists()) return Seed.tasks(LocalDate.now()).also { write(it) }
        return runCatching {
            val a = JSONArray(file.readText())
            (0 until a.length()).map { Task.fromJson(a.getJSONObject(it)) }
        }.getOrElse { emptyList() }
    }

    private fun write(list: List<Task>) {
        val a = JSONArray().apply { list.forEach { put(it.toJson()) } }
        val tmp = File(file.parentFile, "tasks.json.tmp")
        tmp.writeText(a.toString())
        tmp.renameTo(file)
    }

    @Synchronized
    private fun set(list: List<Task>) {
        _tasks.value = list
        write(list)
        scope.launch { Widgets.updateAll(context) }
    }

    fun snapshot(): List<Task> = _tasks.value
    fun restore(list: List<Task>) = set(list)

    fun add(t: Task) = set(listOf(t) + _tasks.value)

    fun toggle(id: String) = set(_tasks.value.map {
        if (it.id == id) it.copy(doneOn = if (it.done) null else LocalDate.now()) else it
    })

    fun update(t: Task) = set(_tasks.value.map { if (it.id == t.id) t else it })

    fun delete(id: String) = set(_tasks.value.filterNot { it.id == id })

    fun clearSamples() = set(_tasks.value.filterNot { it.sample })

}

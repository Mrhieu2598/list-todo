package com.homnay.todo.data

import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.util.UUID

data class Sub(val text: String, val done: Boolean = false)

data class Task(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val due: LocalDate? = null,
    /** Giờ dạng "HH:mm", rỗng nếu không có. */
    val time: String = "",
    /** 0 không, 1 thấp, 2 vừa, 3 cao. */
    val priority: Int = 0,
    val tag: String = "",
    val note: String = "",
    val subs: List<Sub> = emptyList(),
    /** Ngày hoàn thành, null nếu chưa xong. */
    val doneOn: LocalDate? = null,
    val sample: Boolean = false,
) {
    val done get() = doneOn != null

    fun toJson(): JSONObject = JSONObject()
        .put("id", id).put("title", title).put("due", due?.toString() ?: "")
        .put("time", time).put("p", priority).put("tag", tag).put("note", note)
        .put("done", doneOn?.toString() ?: "").put("sample", sample)
        .put("subs", JSONArray().apply { subs.forEach { put(JSONObject().put("t", it.text).put("d", it.done)) } })

    companion object {
        private fun date(s: String) = if (s.isBlank()) null else runCatching { LocalDate.parse(s) }.getOrNull()

        fun fromJson(o: JSONObject): Task {
            val sa = o.optJSONArray("subs") ?: JSONArray()
            return Task(
                id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
                title = o.optString("title"),
                due = date(o.optString("due")),
                time = o.optString("time"),
                priority = o.optInt("p"),
                tag = o.optString("tag"),
                note = o.optString("note"),
                subs = (0 until sa.length()).map { i -> sa.getJSONObject(i).let { Sub(it.optString("t"), it.optBoolean("d")) } },
                doneOn = date(o.optString("done")),
                sample = o.optBoolean("sample"),
            )
        }
    }
}

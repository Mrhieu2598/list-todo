package com.homnay.todo.data

import java.time.LocalDate

/** Việc mẫu cho lần mở đầu tiên, xoá bằng nút "Xoá việc mẫu". */
object Seed {
    fun tasks(t: LocalDate): List<Task> {
        fun mk(title: String, due: Int?, time: String, p: Int, tag: String, done: Int? = null) = Task(
            title = title, due = due?.let { t.plusDays(it.toLong()) }, time = time, priority = p, tag = tag,
            doneOn = done?.let { t.plusDays(it.toLong()) }, sample = true,
        )
        return listOf(
            mk("Gửi báo cáo tuần", -1, "17:00", 3, "Công việc"),
            mk("Họp nhóm dự án", 0, "09:00", 3, "Công việc", 0),
            mk("Trả lời email khách hàng", 0, "10:30", 2, "Công việc", 0),
            mk("Đi chợ mua rau, trứng, sữa", 0, "18:00", 1, "Mua sắm"),
            mk("Tập thể dục 30 phút", 0, "", 2, "Cá nhân"),
            mk("Gọi điện cho mẹ", 0, "20:00", 0, "Cá nhân"),
            mk("Đóng tiền điện", 2, "", 2, "Cá nhân"),
            mk("Đọc xong chương 4", null, "", 0, "Cá nhân"),
            mk("Chuẩn bị slide thuyết trình", -1, "", 2, "Công việc", -1),
            mk("Dọn bàn làm việc", -2, "", 1, "Cá nhân", -2),
            mk("Đặt lịch khám răng", -3, "", 1, "Cá nhân", -3),
            mk("Viết kế hoạch tháng", -4, "", 2, "Công việc", -4),
            mk("Mua quà sinh nhật", -4, "", 1, "Mua sắm", -4),
            mk("Sửa lỗi đăng nhập", -5, "", 3, "Công việc", -5),
        )
    }
}

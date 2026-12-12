package com.homnay.todo.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.core.content.res.ResourcesCompat
import com.homnay.todo.R

/** Vẽ sẵn các phần đồ hoạ của widget thành ảnh, vì widget chỉ hiển thị được ảnh và chữ đơn giản. */
object Art {
    const val WHITE = 0xFFFFFFFF.toInt()
    const val FAINT = 0x40FFFFFF
    const val CORAL = 0xFFFF5A47.toInt()

    private fun face(ctx: Context, id: Int) = runCatching { ResourcesCompat.getFont(ctx, id) }.getOrNull() ?: Typeface.DEFAULT_BOLD

    /** Vòng tiến độ, chữ phần trăm ở giữa. sizeDp là cạnh ảnh. */
    fun ring(ctx: Context, sizeDp: Float, progress: Float, label: String): Bitmap {
        val d = ctx.resources.displayMetrics.density
        val px = (sizeDp * d).toInt().coerceAtLeast(1)
        val bmp = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val sw = px * 0.12f
        val r = RectF(sw / 2, sw / 2, px - sw / 2, px - sw / 2)
        val st = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = sw; strokeCap = Paint.Cap.ROUND }
        st.color = FAINT; c.drawArc(r, 0f, 360f, false, st)
        if (progress > 0f) { st.color = WHITE; c.drawArc(r, -90f, 360f * progress.coerceIn(0f, 1f), false, st) }
        val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = WHITE; textAlign = Paint.Align.CENTER; typeface = face(ctx, R.font.be_vietnam_pro_extrabold)
            textSize = px * 0.26f
        }
        val y = px / 2f - (tp.descent() + tp.ascent()) / 2
        c.drawText(label, px / 2f, y, tp)
        return bmp
    }

    /** Ô tròn để tick trên widget. */
    fun check(ctx: Context, sizeDp: Float, checked: Boolean): Bitmap {
        val d = ctx.resources.displayMetrics.density
        val px = (sizeDp * d).toInt().coerceAtLeast(1)
        val bmp = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val sw = 2f * d
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = WHITE; style = Paint.Style.STROKE; strokeWidth = sw }
        if (checked) { p.style = Paint.Style.FILL }
        c.drawCircle(px / 2f, px / 2f, px / 2f - sw, p)
        return bmp
    }

    /** Cột 7 ngày: số việc xong mỗi ngày, hôm nay tô trắng đậm. */
    fun week(ctx: Context, wDp: Float, hDp: Float, counts: List<Int>, labels: List<String>): Bitmap {
        val d = ctx.resources.displayMetrics.density
        val w = (wDp * d).toInt().coerceAtLeast(1)
        val h = (hDp * d).toInt().coerceAtLeast(1)
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = WHITE; textAlign = Paint.Align.CENTER; textSize = 11f * d; typeface = face(ctx, R.font.be_vietnam_pro_regular)
        }
        val labelH = 16f * d
        val numH = 14f * d
        val top = numH
        val bottom = h - labelH
        val mx = (counts.maxOrNull() ?: 0).coerceAtLeast(1)
        val slot = w / 7f
        val bw = (slot * 0.5f).coerceAtMost(22f * d)
        val bar = Paint(Paint.ANTI_ALIAS_FLAG)
        counts.forEachIndexed { i, n ->
            val cx = slot * i + slot / 2
            val bh = ((bottom - top) * n / mx).coerceAtLeast(3f * d)
            bar.color = if (i == counts.lastIndex) WHITE else 0x66FFFFFF
            c.drawRoundRect(RectF(cx - bw / 2, bottom - bh, cx + bw / 2, bottom), 4f * d, 4f * d, bar)
            tp.alpha = if (i == counts.lastIndex) 255 else 200
            c.drawText(n.toString(), cx, bottom - bh - 4f * d, tp)
            c.drawText(labels[i], cx, h - 3f * d, tp)
        }
        return bmp
    }
}

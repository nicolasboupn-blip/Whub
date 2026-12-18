package com.widgethub.app

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView

fun Context.dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

/** Add a child to a vertical LinearLayout with a top margin in dp. */
fun LinearLayout.add(
    v: View,
    topDp: Int = 0,
    w: Int = ViewGroup.LayoutParams.MATCH_PARENT,
    h: Int = ViewGroup.LayoutParams.WRAP_CONTENT
): View {
    val p = LinearLayout.LayoutParams(w, h)
    p.topMargin = context.dp(topDp)
    addView(v, p)
    return v
}

/** Small helpers so the app screens can be built in code (no XML needed). */
object Ui {
    val BG = 0xFF0F1115.toInt()
    val CARD = 0xFF1A1D24.toInt()
    val CHIP = 0xFF262A33.toInt()
    val TEXT = 0xFFFFFFFF.toInt()
    val SUB = 0xFF9AA0AD.toInt()
    val ACCENT = 0xFF6C8CFF.toInt()

    fun round(ctx: Context, color: Int, rDp: Int): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = ctx.dp(rDp).toFloat()
        }

    fun text(ctx: Context, s: String, sp: Float = 14f, color: Int = TEXT, bold: Boolean = false): TextView =
        TextView(ctx).apply {
            text = s
            textSize = sp
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }

    fun section(ctx: Context, s: String): TextView = text(ctx, s, 12f, SUB, true)

    fun button(ctx: Context, label: String, filled: Boolean = true, onClick: () -> Unit): TextView =
        text(ctx, label, 14f, if (filled) Color.WHITE else ACCENT, true).apply {
            gravity = Gravity.CENTER
            setPadding(ctx.dp(16), ctx.dp(12), ctx.dp(16), ctx.dp(12))
            background = round(ctx, if (filled) ACCENT else 0x226C8CFF, 12)
            setOnClickListener { onClick() }
        }

    fun card(ctx: Context): LinearLayout =
        LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            background = round(ctx, CARD, 18)
            setPadding(ctx.dp(16), ctx.dp(16), ctx.dp(16), ctx.dp(16))
        }
}

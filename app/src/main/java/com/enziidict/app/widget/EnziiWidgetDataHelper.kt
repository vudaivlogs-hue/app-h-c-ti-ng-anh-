package com.enziidict.app.widget

import com.enziidict.app.R

object EnziiWidgetDataHelper {
    fun resolveMascotDrawableRes(studiedToday: Boolean, streakDays: Int): Int {
        return when {
            studiedToday && streakDays >= 3 -> R.drawable.mascot_dui_happy
            studiedToday -> R.drawable.mascot_dui_smart
            streakDays > 0 -> R.drawable.mascot_dui_sleepy
            else -> R.drawable.mascot_dui_inquisitive
        }
    }

    fun formatStreakText(streakDays: Int): String = "🔥 ${streakDays.coerceAtLeast(0)} ngày"

    fun formatStatusText(dueCount: Int, studiedToday: Boolean): String {
        return when {
            dueCount > 0 -> "$dueCount từ chờ ôn"
            studiedToday -> "Đã đạt mục tiêu"
            else -> "Mở học 2 phút"
        }
    }
}

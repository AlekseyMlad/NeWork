package ru.netology.nework.util

import android.graphics.Color
import android.graphics.drawable.Drawable
import kotlin.math.abs

object AvatarGenerator {

    fun createAvatar(userId: Long, userName: String): Drawable {
        val initials = getInitials(userName)
        val color = getColorForUserId(userId)
        return TextDrawable(initials, color)
    }

    private fun getInitials(name: String): String {
        val words = name.split(" ").filter { it.isNotBlank() }
        return when {
            words.size >= 2 -> "${words[0].first()}${words[1].first()}"
            words.size == 1 -> "${words[0].first()}"
            else -> ""
        }.uppercase()
    }

    private fun getColorForUserId(userId: Long): Int {
        val hsv = floatArrayOf(0f, 0.6f, 0.8f)
        hsv[0] = (abs(userId.hashCode()) % 360).toFloat()
        return Color.HSVToColor(hsv)
    }
}

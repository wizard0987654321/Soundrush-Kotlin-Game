package de.thm.soundrush.utils

import com.badlogic.gdx.graphics.Color

/**
 * Nützliche Kotlin Extensions
 */

// Color mit Alpha
fun Color.withAlpha(alpha: Float): Color {
    return Color(this.r, this.g, this.b, alpha)
}

// Formatierte Zeit (z.B. für Song-Länge)
fun Float.toTimeString(): String {
    val minutes = (this / 60).toInt()
    val seconds = (this % 60).toInt()
    return String.format("%d:%02d", minutes, seconds)
}

// Score formatieren mit Tausender-Trennung
fun Int.formatScore(): String {
    return String.format("%,d", this)
}

// Prozent formatieren
fun Float.toPercentString(): String {
    return String.format("%.1f%%", this)
}

// Clamp für Float
fun Float.clamp(min: Float, max: Float): Float {
    return this.coerceIn(min, max)
}

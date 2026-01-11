package de.thm.soundrush.data

data class Lane(
    val index: Int,
    val yPosition: Float,
    val height: Float
) {
    val centerY: Float = yPosition + height / 2f
}

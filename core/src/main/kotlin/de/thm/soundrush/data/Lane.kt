package de.thm.soundrush.data

data class Lane(
    val index: Int,
    val yPosition: Float,
    val height: Float
) {
    val bottomY: Float = yPosition
    val topY: Float = yPosition + height
    val centerY: Float = yPosition + (height / 2f)
}

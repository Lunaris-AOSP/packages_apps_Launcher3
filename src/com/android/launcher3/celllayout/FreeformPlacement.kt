/*
 * Copyright (C) 2026 Lunaris AOSP
 * SPDX-License-Identifier: Apache-2.0
 */
package com.android.launcher3.celllayout

data class FreeformPlacement
@JvmOverloads
constructor(
    val centerX: Float,
    val centerY: Float,
    val width: Float = 0f,
    val height: Float = 0f,
    val scale: Float = 1f,
) {
    fun hasSize(): Boolean = width > 0f && height > 0f

    fun hasSameSize(other: FreeformPlacement): Boolean =
        width == other.width && height == other.height && scale == other.scale

    fun withCenter(x: Float, y: Float) = copy(centerX = x, centerY = y)

    fun withSize(w: Float, h: Float) = copy(width = w, height = h)

    fun withScale(value: Float) = copy(scale = value.coerceIn(MIN_SCALE, MAX_SCALE))

    fun serialize(): String =
        listOf(centerX, centerY, width, height, scale).joinToString(SEPARATOR)

    companion object {
        const val MIN_SCALE = 0.5f
        const val MAX_SCALE = 4f
        private const val SEPARATOR = ","
        private const val FIELD_COUNT = 5

        @JvmStatic
        fun parse(value: String?): FreeformPlacement? {
            if (value.isNullOrEmpty()) return null
            val fields = value.split(SEPARATOR).map { it.toFloatOrNull() ?: return null }
            if (fields.size != FIELD_COUNT || fields.any { !it.isFinite() }) return null
            return FreeformPlacement(
                centerX = fields[0].coerceIn(0f, 1f),
                centerY = fields[1].coerceIn(0f, 1f),
                width = fields[2].coerceIn(0f, 1f),
                height = fields[3].coerceIn(0f, 1f),
                scale = fields[4].coerceIn(MIN_SCALE, MAX_SCALE),
            )
        }
    }
}

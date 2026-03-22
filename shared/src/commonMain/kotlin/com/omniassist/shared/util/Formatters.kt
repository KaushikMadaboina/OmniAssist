package com.omniassist.shared.util

import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

fun formatMoney(amount: Double): String {
    val rounded = (amount * 100).roundToInt() / 100.0
    val whole = abs(rounded).toLong()
    val cents = ((abs(rounded) - whole) * 100).roundToInt().coerceIn(0, 99)
    val sign = if (rounded < 0) "-" else ""
    return "${sign}Rs $whole.${cents.toString().padStart(2, '0')}"
}

fun formatDate(epochMillis: Long): String {
    val date = Instant.fromEpochMilliseconds(epochMillis)
        .toLocalDateTime(TimeZone.currentSystemDefault())
        .date
    val month = date.month.name.lowercase()
        .replaceFirstChar { it.uppercase() }
    return "$month ${date.dayOfMonth}, ${date.year}"
}

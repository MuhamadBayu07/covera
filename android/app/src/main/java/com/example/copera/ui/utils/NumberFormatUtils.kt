
package com.example.copera.ui.utils

import java.math.BigDecimal

/**
 * Menghilangkan angka nol yang tidak diperlukan di belakang desimal.
 * Contoh: 10.0 -> 10, 10.500 -> 10.5
 */
fun formatAppNumber(value: Number): String {
    val raw = value.toString()

    if (raw == "NaN" || raw == "Infinity" || raw == "-Infinity") {
        return "0"
    }

    return try {
        BigDecimal(raw)
            .stripTrailingZeros()
            .toPlainString()
    } catch (e: NumberFormatException) {
        raw
    }
}

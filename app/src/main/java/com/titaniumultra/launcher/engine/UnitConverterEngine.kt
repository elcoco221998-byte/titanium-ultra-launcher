package com.titaniumultra.launcher.engine

import java.util.Locale

/**
 * Instant unit and reference currency converter for Universal Search.
 * Examples: "100 usd to mxn", "10 km a mi", "30 c to f", "256 gb to mb", "75 kg to lb".
 */
object UnitConverterEngine {

    private val pattern = Regex(
        """^\s*(-?\d+(?:[.,]\d+)?)\s*([a-zA-Z°]+)\s+(?:to|a|en)\s+([a-zA-Z°]+)\s*$""",
        RegexOption.IGNORE_CASE
    )

    fun convertOrNull(query: String): String? {
        val match = pattern.matchEntire(query.trim()) ?: return null
        val value = match.groupValues[1].replace(',', '.').toDoubleOrNull() ?: return null
        val from = match.groupValues[2].lowercase().removePrefix("°")
        val to = match.groupValues[3].lowercase().removePrefix("°")
        if (from == to) return null

        val converted = convertTemperature(value, from, to)
            ?: convertLinear(value, from, to, lengthToMeters)
            ?: convertLinear(value, from, to, massToGrams)
            ?: convertLinear(value, from, to, dataToMb)
            ?: convertLinear(value, from, to, currencyToUsd)
            ?: return null

        val formatted = String.format(Locale.US, "%.4f", converted).trimEnd('0').trimEnd('.')
        return "$formatted ${to.uppercase()}"
    }

    private fun convertTemperature(value: Double, from: String, to: String): Double? {
        val c = when (from) {
            "c", "cel", "celsius" -> value
            "f", "fah", "fahrenheit" -> (value - 32.0) * 5.0 / 9.0
            "k", "kelvin" -> value - 273.15
            else -> return null
        }
        return when (to) {
            "c", "cel", "celsius" -> c
            "f", "fah", "fahrenheit" -> c * 9.0 / 5.0 + 32.0
            "k", "kelvin" -> c + 273.15
            else -> null
        }
    }

    private fun convertLinear(value: Double, from: String, to: String, table: Map<String, Double>): Double? {
        val f = table[from] ?: return null
        val t = table[to] ?: return null
        return (value * f) / t
    }

    private val lengthToMeters = mapOf(
        "mm" to 0.001, "cm" to 0.01, "m" to 1.0, "km" to 1000.0,
        "in" to 0.0254, "ft" to 0.3048, "yd" to 0.9144, "mi" to 1609.344
    )

    private val massToGrams = mapOf(
        "mg" to 0.001, "g" to 1.0, "kg" to 1000.0, "oz" to 28.3495, "lb" to 453.59237
    )

    private val dataToMb = mapOf(
        "kb" to 1.0 / 1024.0, "mb" to 1.0, "gb" to 1024.0, "tb" to 1024.0 * 1024.0
    )

    private val currencyToUsd = mapOf(
        "usd" to 1.0, "eur" to 1.08, "mxn" to 0.050, "cop" to 0.00024,
        "ars" to 0.00095, "clp" to 0.00105, "pen" to 0.268, "gbp" to 1.27, "brl" to 0.175
    )
}

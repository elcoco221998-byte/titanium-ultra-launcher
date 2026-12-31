package com.titaniumultra.launcher.engine

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * Pure Kotlin recursive-descent math expression evaluator for Universal Search.
 * Supports +, -, *, /, %, ^, parentheses, decimals, pi, and sqrt/sin/cos/tan/abs.
 */
object MathExpressionEvaluator {

    private val allowedCharsRegex = Regex("^[0-9+\\-*/%^().,\\sA-Za-z]+$")
    private val operatorPresenceRegex = Regex("[+\\-*/%^()]|(sqrt|sin|cos|tan|abs|pi)", RegexOption.IGNORE_CASE)

    fun evaluateOrNull(rawInput: String): String? {
        val cleaned = rawInput.trim().replace(',', '.')
        if (cleaned.length < 2 || !allowedCharsRegex.matches(cleaned)) return null
        if (!operatorPresenceRegex.containsMatchIn(cleaned)) return null
        if (!cleaned.any { it.isDigit() } && !cleaned.equals("pi", ignoreCase = true)) return null

        return try {
            val parser = Parser(cleaned)
            val result = parser.parseExpression()
            if (parser.hasRemaining() || result.isNaN() || result.isInfinite()) {
                null
            } else {
                formatNumber(result)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun formatNumber(value: Double): String {
        val rounded = if (abs(value - floor(value)) < 1e-9 && abs(value) < 1e15) {
            value.toLong().toString()
        } else {
            String.format(java.util.Locale.US, "%.6f", value)
                .trimEnd('0')
                .trimEnd('.')
        }
        return if (rounded == "-0") "0" else rounded
    }

    private class Parser(private val input: String) {
        private var pos = 0

        fun hasRemaining(): Boolean {
            skipWhitespace()
            return pos < input.length
        }

        fun parseExpression(): Double {
            var left = parseTerm()
            while (true) {
                skipWhitespace()
                left = when {
                    match('+') -> left + parseTerm()
                    match('-') -> left - parseTerm()
                    else -> return left
                }
            }
        }

        private fun parseTerm(): Double {
            var left = parsePower()
            while (true) {
                skipWhitespace()
                left = when {
                    match('*') -> left * parsePower()
                    match('/') -> {
                        val divisor = parsePower()
                        if (divisor == 0.0) throw ArithmeticException("Division by zero")
                        left / divisor
                    }
                    match('%') -> {
                        val divisor = parsePower()
                        if (divisor == 0.0) throw ArithmeticException("Modulo by zero")
                        left % divisor
                    }
                    else -> return left
                }
            }
        }

        private fun parsePower(): Double {
            val base = parseUnary()
            skipWhitespace()
            return if (match('^')) {
                base.pow(parsePower())
            } else {
                base
            }
        }

        private fun parseUnary(): Double {
            skipWhitespace()
            return when {
                match('+') -> parseUnary()
                match('-') -> -parseUnary()
                else -> parsePrimary()
            }
        }

        private fun parsePrimary(): Double {
            skipWhitespace()
            if (match('(')) {
                val value = parseExpression()
                skipWhitespace()
                if (!match(')')) throw IllegalArgumentException("Missing closing parenthesis")
                return value
            }

            if (pos < input.length && input[pos].isLetter()) {
                val start = pos
                while (pos < input.length && input[pos].isLetter()) pos++
                val identifier = input.substring(start, pos).lowercase()
                if (identifier == "pi") return Math.PI
                skipWhitespace()
                if (!match('(')) throw IllegalArgumentException("Expected '(' after $identifier")
                val arg = parseExpression()
                skipWhitespace()
                if (!match(')')) throw IllegalArgumentException("Missing ')' after $identifier")
                return when (identifier) {
                    "sqrt" -> {
                        if (arg < 0.0) throw ArithmeticException("Negative sqrt")
                        sqrt(arg)
                    }
                    "sin" -> sin(Math.toRadians(arg))
                    "cos" -> cos(Math.toRadians(arg))
                    "tan" -> tan(Math.toRadians(arg))
                    "abs" -> abs(arg)
                    else -> throw IllegalArgumentException("Unknown function $identifier")
                }
            }

            val start = pos
            var hasDot = false
            while (pos < input.length && (input[pos].isDigit() || (input[pos] == '.' && !hasDot))) {
                if (input[pos] == '.') hasDot = true
                pos++
            }
            if (start == pos) throw IllegalArgumentException("Expected number at $pos")
            return input.substring(start, pos).toDouble()
        }

        private fun skipWhitespace() {
            while (pos < input.length && input[pos].isWhitespace()) pos++
        }

        private fun match(expected: Char): Boolean {
            if (pos < input.length && input[pos] == expected) {
                pos++
                return true
            }
            return false
        }
    }
}

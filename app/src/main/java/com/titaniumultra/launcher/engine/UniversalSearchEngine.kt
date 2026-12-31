package com.titaniumultra.launcher.engine

import com.titaniumultra.launcher.data.AppEntry
import com.titaniumultra.launcher.data.QuickCommand
import com.titaniumultra.launcher.data.UniversalSearchResult
import java.text.Normalizer

object UniversalSearchEngine {

    val allCommands: List<QuickCommand> = listOf(
        QuickCommand("flashlight", ">linterna", "Linterna LED", "Encender o apagar el flash del S25 Ultra"),
        QuickCommand("vault", ">boveda", "Bóveda Privada", "Acceder a tus apps ocultas con huella o PIN"),
        QuickCommand("spen_note", ">nota", "Nota Rápida S-Pen", "Abrir lienzo de dibujo y notas rápidas"),
        QuickCommand("settings", ">personalizar", "Personalizar Launcher", "Temas, cuadrícula, íconos y gestos"),
        QuickCommand("wifi", ">wifi", "Ajustes Wi-Fi", "Abrir redes inalámbricas de Samsung"),
        QuickCommand("bluetooth", ">bt", "Ajustes Bluetooth", "Gestionar Galaxy Buds, S-Pen y dispositivos"),
        QuickCommand("display", ">pantalla", "Pantalla 120Hz", "Brillo, fluidez de movimiento y modo oscuro"),
        QuickCommand("battery", ">bateria", "Batería y Cuidado", "Estado de carga y protección de batería"),
        QuickCommand("theme_cycle", ">tema", "Cambiar Tema", "Alternar instantáneamente al siguiente tema"),
        QuickCommand("lock", ">bloquear", "Bloquear Pantalla", "Apagar pantalla al instante")
    )

    fun search(
        query: String,
        visibleApps: List<AppEntry>,
        maxApps: Int = 18
    ): UniversalSearchResult {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            val frequent = visibleApps
                .sortedWith(compareByDescending<AppEntry> { it.launchCount }.thenBy { it.label.lowercase() })
                .take(8)
            return UniversalSearchResult(
                query = "",
                mathResult = null,
                matchingCommands = allCommands.take(4),
                matchingApps = frequent
            )
        }

        val normalizedQuery = normalize(trimmed)
        val mathResult = MathExpressionEvaluator.evaluateOrNull(trimmed)

        val commandQuery = normalizedQuery.removePrefix(">")
        val matchingCommands = if (trimmed.startsWith(">")) {
            allCommands.filter { cmd ->
                commandQuery.isEmpty() ||
                    normalize(cmd.trigger).contains(commandQuery) ||
                    normalize(cmd.title).contains(commandQuery) ||
                    normalize(cmd.subtitle).contains(commandQuery)
            }
        } else {
            allCommands.filter { cmd ->
                val bareTrigger = normalize(cmd.trigger).removePrefix(">")
                bareTrigger.startsWith(normalizedQuery) || normalize(cmd.title).startsWith(normalizedQuery)
            }.take(3)
        }

        val scoredApps = visibleApps.mapNotNull { app ->
            val score = scoreApp(normalizedQuery, app)
            if (score > 0) app to score else null
        }.sortedWith(
            compareByDescending<Pair<AppEntry, Int>> { it.second }
                .thenByDescending { it.first.launchCount }
                .thenBy { it.first.label.lowercase() }
        ).take(maxApps).map { it.first }

        return UniversalSearchResult(
            query = trimmed,
            mathResult = mathResult,
            matchingCommands = matchingCommands,
            matchingApps = scoredApps
        )
    }

    private fun scoreApp(normalizedQuery: String, app: AppEntry): Int {
        val label = normalize(app.label)
        val pkg = normalize(app.packageName)

        return when {
            label == normalizedQuery -> 1000
            label.startsWith(normalizedQuery) -> 750 + (100 - label.length.coerceAtMost(99))
            matchesAcronym(label, normalizedQuery) -> 600
            label.split(' ', '-', '_').any { it.startsWith(normalizedQuery) } -> 500
            label.contains(normalizedQuery) -> 350
            isSubsequence(normalizedQuery, label) -> 200
            pkg.contains(normalizedQuery) -> 120
            else -> 0
        }
    }

    private fun matchesAcronym(label: String, query: String): Boolean {
        if (query.length < 2) return false
        val initials = label.split(' ', '-', '_')
            .filter { it.isNotEmpty() }
            .map { it.first() }
            .joinToString("")
        return initials.startsWith(query)
    }

    private fun isSubsequence(needle: String, haystack: String): Boolean {
        if (needle.length < 2) return false
        var ni = 0
        for (ch in haystack) {
            if (ni < needle.length && ch == needle[ni]) ni++
        }
        return ni == needle.length
    }

    internal fun normalize(input: String): String {
        val decomposed = Normalizer.normalize(input.lowercase(), Normalizer.Form.NFD)
        return decomposed.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
    }
}

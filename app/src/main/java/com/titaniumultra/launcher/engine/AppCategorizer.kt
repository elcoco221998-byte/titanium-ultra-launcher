package com.titaniumultra.launcher.engine

import com.titaniumultra.launcher.data.AppEntry

enum class SmartAppCategory(val displayName: String) {
    ALL("Todas"),
    SOCIAL("Social"),
    MEDIA("Media"),
    GAMES("Juegos"),
    PRODUCTIVITY("Trabajo"),
    SYSTEM("Sistema")
}

object AppCategorizer {

    fun categorize(app: AppEntry): SmartAppCategory {
        val pkg = app.packageName.lowercase()
        val lbl = app.label.lowercase()

        return when {
            pkg.contains("whatsapp") || pkg.contains("telegram") || pkg.contains("instagram") ||
                pkg.contains("facebook") || pkg.contains("messenger") || pkg.contains("discord") ||
                pkg.contains("twitter") || pkg.contains("snapchat") || pkg.contains("tiktok") ||
                pkg.contains("messaging") || pkg.contains("dialer") || pkg.contains("phone") ||
                pkg.contains("contacts") || pkg.contains("reddit") -> SmartAppCategory.SOCIAL

            pkg.contains("spotify") || pkg.contains("youtube") || pkg.contains("netflix") ||
                pkg.contains("music") || pkg.contains("gallery") || pkg.contains("camera") ||
                pkg.contains("photos") || pkg.contains("video") || pkg.contains("twitch") ||
                pkg.contains("disney") || pkg.contains("primevideo") || pkg.contains("max") -> SmartAppCategory.MEDIA

            pkg.contains("game") || pkg.contains("supercell") || pkg.contains("roblox") ||
                pkg.contains("minecraft") || pkg.contains("pubg") || pkg.contains("activision") ||
                pkg.contains("epic") || pkg.contains("riot") || pkg.contains("ea.") ||
                pkg.contains("gameloft") || pkg.contains("mihoyo") || lbl.contains("game") -> SmartAppCategory.GAMES

            pkg.contains("gmail") || pkg.contains("mail") || pkg.contains("docs") ||
                pkg.contains("sheets") || pkg.contains("drive") || pkg.contains("notes") ||
                pkg.contains("calendar") || pkg.contains("office") || pkg.contains("notion") ||
                pkg.contains("slack") || pkg.contains("teams") || pkg.contains("chrome") ||
                pkg.contains("browser") || pkg.contains("maps") || pkg.contains("bank") ||
                pkg.contains("wallet") || pkg.contains("chatgpt") || pkg.contains("gemini") -> SmartAppCategory.PRODUCTIVITY

            app.isSystemApp || pkg.contains("settings") || pkg.contains("samsung") ||
                pkg.contains("shizuku") || pkg.contains("clock") || pkg.contains("calculator") ||
                pkg.contains("files") -> SmartAppCategory.SYSTEM

            else -> SmartAppCategory.PRODUCTIVITY
        }
    }
}

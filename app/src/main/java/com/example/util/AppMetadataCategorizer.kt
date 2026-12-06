package com.example.util

import com.example.data.model.AppCategory
import com.example.data.model.InstalledApp
import com.example.data.model.LauncherFolder

data class CategoryClassification(
    val category: AppCategory,
    val source: String
)

object AppMetadataCategorizer {
    private const val ANDROID_CATEGORY_UNDEFINED = -1
    private const val ANDROID_CATEGORY_GAME = 0
    private const val ANDROID_CATEGORY_AUDIO = 1
    private const val ANDROID_CATEGORY_VIDEO = 2
    private const val ANDROID_CATEGORY_IMAGE = 3
    private const val ANDROID_CATEGORY_SOCIAL = 4
    private const val ANDROID_CATEGORY_NEWS = 5
    private const val ANDROID_CATEGORY_MAPS = 6
    private const val ANDROID_CATEGORY_PRODUCTIVITY = 7
    private const val ANDROID_CATEGORY_ACCESSIBILITY = 8
    private const val FLAG_IS_GAME_MASK = 0x02000000

    private val socialTokens = listOf(
        "whatsapp", "telegram", "vkontakte", "vk.", "viber", "discord", "instagram",
        "facebook", "tiktok", "musically", "threads", "twitter", "x.com", "skype",
        "signal", "snapchat", "ok.ru", "odnoklassniki", "messenger", "wechat",
        "reddit", "pinterest", "linkedin", "tinder", "chat", "social", "dating",
        "max.", "tam.tam", "element", "threema", "icq"
    )

    private val gameTokens = listOf(
        "game", "pubg", "roblox", "minecraft", "brawl", "chess", "sudoku", "puzzle",
        "arcade", "unity", "supercell", "mojang", "mihoyo", "hoyoverse", "genshin",
        "standoff", "tanki", "wot", "dota", "clash", "solitaire", "tetris", "casino",
        "racing", "shooter", "rpg", "quest", "emulator", "playgames", "steam", "epicgames"
    )

    private val productivityTokens = listOf(
        "docs", "sheets", "slides", "office", "word", "excel", "powerpoint",
        "notion", "trello", "slack", "zoom", "meet", "teams", "calendar", "keep",
        "notes", "evernote", "todo", "todoist", "ticktick", "drive", "dropbox",
        "mail", "gmail", "outlook", "yandex.disk", "yandex.mail", "obsidian",
        "asana", "jira", "figma", "github", "gitlab", "termux", "code", "editor",
        "pdf", "reader", "scan", "scanner", "office", "banking", "bank", "sberbank",
        "tinkoff", "tbank", "yandex.taxi", "wallet", "finance", "calc", "work"
    )

    private val mediaTokens = listOf(
        "youtube", "spotify", "music", "video", "player", "vlc", "netflix",
        "kinopoisk", "ivi", "okko", "wink", "rutube", "vkvideo", "camera",
        "gallery", "photos", "snapseed", "lightroom", "vsco", "podcast", "radio",
        "twitch", "soundcloud", "deezer", "yandex.music", "audible", "bookmate",
        "litres", "shazam", "mxplayer"
    )

    fun sanitizeFirestoreDocId(packageName: String): String {
        val sanitized = packageName.trim()
            .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            .trim('_')
            .ifBlank { "app_entry" }
        return sanitized.take(128)
    }

    fun classifyFromAndroidMeta(
        androidCategoryInt: Int,
        appFlags: Int,
        packageName: String,
        label: String
    ): CategoryClassification {
        if ((appFlags and FLAG_IS_GAME_MASK) != 0 || androidCategoryInt == ANDROID_CATEGORY_GAME) {
            return CategoryClassification(AppCategory.GAMES, "android_meta")
        }
        when (androidCategoryInt) {
            ANDROID_CATEGORY_SOCIAL -> return CategoryClassification(AppCategory.SOCIAL, "android_meta")
            ANDROID_CATEGORY_PRODUCTIVITY -> return CategoryClassification(AppCategory.PRODUCTIVITY, "android_meta")
            ANDROID_CATEGORY_AUDIO,
            ANDROID_CATEGORY_VIDEO,
            ANDROID_CATEGORY_IMAGE -> return CategoryClassification(AppCategory.MEDIA, "android_meta")
            ANDROID_CATEGORY_NEWS -> return CategoryClassification(AppCategory.SOCIAL, "android_meta")
            ANDROID_CATEGORY_MAPS,
            ANDROID_CATEGORY_ACCESSIBILITY -> return CategoryClassification(AppCategory.UTILITIES, "android_meta")
            ANDROID_CATEGORY_UNDEFINED -> Unit
        }
        return classify(packageName = packageName, label = label)
    }

    fun classify(packageName: String, label: String): CategoryClassification {
        val pkg = packageName.lowercase()
        val lbl = label.lowercase()
        val combined = "$pkg $lbl"

        if (gameTokens.any { combined.contains(it) }) {
            return CategoryClassification(AppCategory.GAMES, "heuristic")
        }
        if (socialTokens.any { combined.contains(it) }) {
            return CategoryClassification(AppCategory.SOCIAL, "heuristic")
        }
        if (productivityTokens.any { combined.contains(it) }) {
            return CategoryClassification(AppCategory.PRODUCTIVITY, "heuristic")
        }
        if (mediaTokens.any { combined.contains(it) }) {
            return CategoryClassification(AppCategory.MEDIA, "heuristic")
        }
        return CategoryClassification(AppCategory.UTILITIES, "heuristic")
    }

    fun autoFolderId(category: AppCategory): String =
        "auto_cat_${category.name.lowercase()}"

    fun buildAutoGroupedFolders(
        userId: String,
        apps: List<InstalledApp>,
        existingFolders: List<LauncherFolder>
    ): List<LauncherFolder> {
        val grouped = apps.groupBy { it.category }
        val existingById = existingFolders.associateBy { it.id }

        return AppCategory.entries.mapNotNull { category ->
            val categoryApps = grouped[category].orEmpty()
            if (categoryApps.isEmpty()) return@mapNotNull null
            val docId = autoFolderId(category)
            val existing = existingById[docId]
                ?: existingFolders.firstOrNull {
                    it.name.equals(category.folderName, ignoreCase = true) ||
                        it.name.equals(category.title, ignoreCase = true)
                }
            val mergedPackages = categoryApps.map { it.packageName }.distinct().take(30)
            LauncherFolder(
                id = existing?.id?.takeIf { it.isNotBlank() } ?: docId,
                userId = userId,
                name = existing?.name?.takeIf { it.isNotBlank() } ?: category.folderName,
                colorHex = existing?.colorHex?.takeIf { it.isNotBlank() } ?: category.defaultColorHex,
                packageNames = mergedPackages,
                pageIndex = existing?.pageIndex ?: 0
            )
        }
    }
}

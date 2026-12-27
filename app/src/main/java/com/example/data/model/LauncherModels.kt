package com.example.data.model

import android.appwidget.AppWidgetProviderInfo
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class IconShapeOption(val label: String) {
    STAMP("Штамп"),
    CIRCLE("Круг"),
    SQUIRCLE("Сквиркл"),
    SQUARE("Квадрат"),
    TEARDROP("Капля");

    companion object {
        fun fromRaw(raw: String): IconShapeOption =
            entries.firstOrNull { it.name == raw } ?: STAMP
    }
}

enum class DesktopLayoutMode(val label: String) {
    LUMIA_TILES("Плитки Lumia"),
    MATERIAL_SCREEN("Экран Material"),
    WIN_DESKTOP("Рабочий стол Win"),
    WIN11_PHONE("Win11 / WinPhone");

    companion object {
        fun fromRaw(raw: String): DesktopLayoutMode =
            entries.firstOrNull { it.name == raw } ?: LUMIA_TILES
    }
}

enum class TaskbarAlignment(val label: String) {
    LEFT("Слева"),
    CENTER("По центру");

    companion object {
        fun fromRaw(raw: String?): TaskbarAlignment =
            entries.firstOrNull { it.name == raw } ?: CENTER
    }
}

enum class MetroTileSize(val cols: Int, val rows: Int, val label: String) {
    SMALL(1, 1, "1×1 Малая"),
    WIDE_STRIP(2, 1, "2×1 Полоса"),
    MEDIUM(2, 2, "2×2 Средняя"),
    WIDE(4, 2, "4×2 Широкая"),
    LARGE(4, 4, "4×4 Большая");

    fun nextSize(): MetroTileSize {
        val all = entries
        return all[(ordinal + 1) % all.size]
    }

    companion object {
        fun fromRaw(raw: String?): MetroTileSize =
            entries.firstOrNull { it.name == raw } ?: MEDIUM
    }
}

enum class MetroTileStyle(val label: String) {
    LUMIA_ACCENT("Lumia Акцент"),
    FROSTED_GLASS("Матовое стекло"),
    MONOCHROME_INK("Печать чернилами");

    companion object {
        fun fromRaw(raw: String): MetroTileStyle =
            entries.firstOrNull { it.name == raw } ?: LUMIA_ACCENT
    }
}

enum class IconTintMode(val label: String) {
    ORIGINAL("Оригинальные"),
    METRO_WHITE("Светлые Metro"),
    MONOCHROME_INK("Монохром"),
    ACCENT_DUOTONE("Дуотон акцента");

    companion object {
        fun fromRaw(raw: String): IconTintMode =
            entries.firstOrNull { it.name == raw } ?: ORIGINAL
    }
}

enum class DesktopTransitionStyle(val label: String) {
    SLIDE("Скольжение"),
    DEPTH("Глубина"),
    STACK("Стек"),
    FADE("Растворение"),
    PARALLAX("Параллакс");

    companion object {
        fun fromRaw(raw: String): DesktopTransitionStyle =
            entries.firstOrNull { it.name == raw } ?: DEPTH
    }
}

data class GridLayoutSpec(
    val index: Int,
    val title: String,
    val columns: Int,
    val rows: Int,
    val description: String
)

object GridCatalog {
    val grids = listOf(
        GridLayoutSpec(0, "4×5 Классика", 4, 5, "Сбалансированная студийная сетка"),
        GridLayoutSpec(1, "5×5 Ателье", 5, 5, "Квадратная симметрия для папок и виджетов"),
        GridLayoutSpec(2, "5×6 Плотная", 5, 6, "Максимум иконок на одном экране"),
        GridLayoutSpec(3, "3×4 Минимал", 3, 4, "Крупные оттиски с обилием воздуха"),
        GridLayoutSpec(4, "4×6 Журнал", 4, 6, "Вертикальный ритм для быстрых списков")
    )

    fun byIndex(index: Int): GridLayoutSpec = grids.getOrElse(index) { grids.first() }
}

data class LockScreenStyleSpec(
    val index: Int,
    val title: String,
    val subtitle: String
)

object LockScreenCatalog {
    val styles = listOf(
        LockScreenStyleSpec(0, "Печать Внутрянки", "Вращающийся штамп мастерской и лента уведомлений"),
        LockScreenStyleSpec(1, "Прожектор Нуар", "Театральный свет, крупные часы и карточки событий"),
        LockScreenStyleSpec(2, "Чернильная строка", "Минималистичная типографика и быстрый ответ"),
        LockScreenStyleSpec(3, "Медиа-дека", "Управление плеером, погодой и виджетом GPU"),
        LockScreenStyleSpec(4, "Асимметричная сетка", "Разделённые карточки уведомлений со свайпом")
    )
}

@Keep
@IgnoreExtraProperties
data class LauncherProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Мастер Внутрянки",
    val activeThemeId: String = "vnutryanka_ink_stamp",
    val darkMode: Boolean = false,
    val accentHex: String = "#2B3440",
    val iconShape: String = IconShapeOption.STAMP.name,
    val fontStyle: String = "Playfair Display",
    val gridIndex: Int = 0,
    val transitionStyle: String = DesktopTransitionStyle.DEPTH.name,
    val minimalMode: Boolean = false,
    val gpuSaverMode: Boolean = false,
    val lockScreenIndex: Int = 0,
    val wallpaperStyle: String = "StampInk",
    val gestures: Map<String, String> = mapOf(
        "swipeUp" to "DRAWER",
        "swipeDown" to "QUICK_SETTINGS",
        "doubleTap" to "LOCK_SCREEN",
        "pinchIn" to "CUSTOMIZATION_HUB",
        "edgeSwipe" to "VOICE_COMMAND"
    ),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

const val NESTED_FOLDER_PREFIX = "folder:"

@Keep
@IgnoreExtraProperties
data class LauncherFolder(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "Мастерская",
    val colorHex: String = "#2B3440",
    val packageNames: List<String> = emptyList(),
    val pageIndex: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun childFolderIds(): List<String> =
        packageNames.filter { it.startsWith(NESTED_FOLDER_PREFIX) }.map { it.removePrefix(NESTED_FOLDER_PREFIX) }

    fun appPackageNames(): List<String> =
        packageNames.filterNot { it.startsWith(NESTED_FOLDER_PREFIX) }
}

@Keep
@IgnoreExtraProperties
data class CustomTheme(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "Свой оттиск",
    val darkMode: Boolean = false,
    val backgroundHex: String = "#F7F5F0",
    val surfaceHex: String = "#ECE8DF",
    val inkHex: String = "#141316",
    val accentHex: String = "#2B3440",
    val iconShape: String = IconShapeOption.STAMP.name,
    val fontKey: String = "Playfair Display",
    val wallpaperPattern: String = "StampInk",
    val stickerLabels: List<String> = listOf("ВНУТРЯНКА", "EST. 2026"),
    val crossPlatformTarget: String = "Android / Web / Desktop / iOS",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomWidget(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "Заметка мастерской",
    val widgetType: String = "ATELIER_CARD",
    val developerName: String = "Мастерская Внутрянка",
    val accentHex: String = "#2B3440",
    val bodyText: String = "Сфокусируйся на главном: чистый рабочий стол и оттиск.",
    val spanCols: Int = 2,
    val spanRows: Int = 1,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LauncherExtension(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "Монохром-пак",
    val category: String = "THEME_PACK",
    val version: String = "1.0.0",
    val author: String = "Vnutryanka Workshop",
    val enabled: Boolean = true,
    val configValues: Map<String, String> = mapOf("mode" to "ink"),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudBackup(
    @DocumentId val id: String = "",
    val userId: String = "",
    val label: String = "Снимок интерфейса",
    val deviceName: String = "Android Device",
    val activeThemeId: String = "vnutryanka_ink_stamp",
    val gridIndex: Int = 0,
    val summary: String = "",
    val snapshotData: Map<String, Any> = emptyMap(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatRoom(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val title: String = "Студия Внутрянки",
    val inviteCode: String = "",
    val sharedThemeName: String = "Внутрянка · Монохромная печать",
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    val sharedPresetName: String = "",
    val sharedAccentHex: String = "",
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class AppCategory(
    val title: String,
    val folderName: String,
    val shortBadge: String,
    val defaultColorHex: String
) {
    SOCIAL("Соцсети", "Social", "SOC", "#0284C7"),
    GAMES("Игры", "Games", "GAME", "#A6262E"),
    PRODUCTIVITY("Работа", "Productivity", "PROD", "#047857"),
    MEDIA("Медиа", "Media", "MED", "#6D28D9"),
    UTILITIES("Инструменты", "Utilities", "UTIL", "#2B3440");

    companion object {
        fun fromRaw(raw: String?): AppCategory =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: UTILITIES
    }
}

@Keep
@IgnoreExtraProperties
data class AppCategoryEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val packageName: String = "",
    val appLabel: String = "",
    val category: String = AppCategory.UTILITIES.name,
    val source: String = "heuristic",
    val manualOverride: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class InstalledApp(
    val label: String,
    val packageName: String,
    val icon: Drawable? = null,
    val isPinned: Boolean = false,
    val category: AppCategory = AppCategory.UTILITIES,
    val categorySource: String = "heuristic",
    val manualOverride: Boolean = false
)

data class SystemWidgetSummary(
    val label: String,
    val packageName: String,
    val minWidthDp: Int,
    val minHeightDp: Int,
    val providerInfo: AppWidgetProviderInfo
)

enum class StudioDestination {
    DESKTOP,
    HUB,
    THEMES,
    THEME_EDITOR,
    ICON_EDITOR,
    PHOTO_EDITOR,
    LOCK_SCREENS,
    WIDGETS_EXTENSIONS,
    CLOUD_CHAT,
    GUIDE,
    WIN_SETTINGS,
    SYSTEM_APPS
}

enum class SystemAppTab(val label: String) {
    DIALER("Звонки"),
    MESSAGES("Сообщения"),
    EXPLORER("Проводник"),
    GALLERY("Галерея")
}

enum class IconBackingStyle(val label: String, val hint: String) {
    NONE("Без подложки", "Чистый значок без рамки и фона"),
    SOLID_SURFACE("Карточка темы", "Плотная подложка цвета поверхности"),
    ACCENT_GRADIENT("Градиент акцента", "Объёмная заливка Lumia из выбранного акцента"),
    FROSTED_GLASS("Матовое стекло", "Полупрозрачное стекло со светлой окантовкой"),
    INK_STAMP("Оттиск чернил", "Контрастная графитная подложка мастерской");

    companion object {
        fun fromRaw(raw: String?): IconBackingStyle =
            entries.firstOrNull { it.name == raw } ?: SOLID_SURFACE
    }
}

enum class CustomIconShapeOption(val label: String) {
    GLOBAL("По теме"),
    STAMP("Штамп"),
    CIRCLE("Круг"),
    SQUIRCLE("Сквиркл"),
    SQUARE("Квадрат"),
    TEARDROP("Капля"),
    HEXAGON("Гексагон"),
    DIAMOND("Ромб"),
    OCTAGON("Октагон"),
    ARCH("Арка"),
    PILL("Капсула");

    fun toOverrideKey(): String = if (this == GLOBAL) "" else name

    companion object {
        fun fromRaw(raw: String?): CustomIconShapeOption {
            if (raw.isNullOrBlank()) return GLOBAL
            return entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: GLOBAL
        }
    }
}

enum class IconMaskOption(val label: String, val hint: String) {
    NONE("Без маски", "Чистый контур без наложения"),
    SOFT_RING("Тонкое кольцо", "Деликатный внутренний кант по форме"),
    DOUBLE_FRAME("Двойная рамка", "Внешняя и внутренняя графичные линии"),
    FROST_GLOSS("Глянцевый блик", "Оптический световой блик Liquid Glass"),
    VIGNETTE_DEPTH("Глубина линзы", "Мягкое затемнение краёв под стекло"),
    STAMP_CUT("Штамп-перфорация", "Пунктирный вырез типографской марки"),
    DOT_HALFTONE("Полутон", "Рисографическая сетка точек по углам"),
    GLASS_RIM("Световая кромка", "Яркая верхняя грань и отблеск снизу");

    fun toOverrideKey(): String = if (this == NONE) "" else name

    companion object {
        fun fromRaw(raw: String?): IconMaskOption {
            if (raw.isNullOrBlank()) return NONE
            return entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: NONE
        }
    }
}

data class AppIconOverride(
    val packageName: String,
    val customLabel: String = "",
    val badgeText: String = "",
    val tintHex: String = "",
    val customImagePath: String = "",
    val customShape: String = "",
    val customMask: String = "",
    val maskIntensity: Float = DEFAULT_MASK_INTENSITY,
    val customPaddingDp: Int = INHERIT_PADDING_DP
) {
    fun resolvedShapeKey(globalShape: IconShapeOption): String {
        val parsed = CustomIconShapeOption.fromRaw(customShape)
        return if (parsed == CustomIconShapeOption.GLOBAL) globalShape.name else parsed.name
    }

    fun resolvedShapeOption(): CustomIconShapeOption = CustomIconShapeOption.fromRaw(customShape)

    fun resolvedMask(): IconMaskOption = IconMaskOption.fromRaw(customMask)

    fun clampedMaskIntensity(): Float = maskIntensity.coerceIn(0f, 1f)

    fun resolvedPaddingDp(globalPaddingDp: Int): Int {
        return if (customPaddingDp < 0) globalPaddingDp.coerceIn(MIN_PADDING_DP, MAX_PADDING_DP)
        else customPaddingDp.coerceIn(MIN_PADDING_DP, MAX_PADDING_DP)
    }

    fun hasAnyCustomization(): Boolean {
        return customLabel.isNotBlank() ||
            badgeText.isNotBlank() ||
            tintHex.isNotBlank() ||
            customImagePath.isNotBlank() ||
            CustomIconShapeOption.fromRaw(customShape) != CustomIconShapeOption.GLOBAL ||
            IconMaskOption.fromRaw(customMask) != IconMaskOption.NONE ||
            customPaddingDp >= 0
    }

    fun sanitized(): AppIconOverride = copy(
        customLabel = customLabel.trim(),
        badgeText = badgeText.trim().take(6),
        tintHex = tintHex.trim(),
        customImagePath = customImagePath.trim(),
        customShape = CustomIconShapeOption.fromRaw(customShape).toOverrideKey(),
        customMask = IconMaskOption.fromRaw(customMask).toOverrideKey(),
        maskIntensity = clampedMaskIntensity(),
        customPaddingDp = if (customPaddingDp < 0) INHERIT_PADDING_DP else customPaddingDp.coerceIn(MIN_PADDING_DP, MAX_PADDING_DP)
    )

    companion object {
        const val DEFAULT_MASK_INTENSITY = 0.75f
        const val INHERIT_PADDING_DP = -1
        const val MIN_PADDING_DP = 0
        const val MAX_PADDING_DP = 14
    }
}

enum class HapticProfile(val label: String, val hint: String) {
    NONE("Отключено", "Без тактильного отклика при касании"),
    INK_STAMP("Типографский штамп", "Короткий упругий щелчок как оттиск на бумаге"),
    LUMIA_GLASS("Стекло Lumia", "Чёткий плавный импульс на плитки и папки"),
    MECHANICAL("Механический отклик", "Усиленная тактильная фиксация действий");

    companion object {
        fun fromRaw(raw: String?): HapticProfile =
            entries.firstOrNull { it.name == raw } ?: INK_STAMP
    }
}

enum class FocusProfileMode(val label: String, val hint: String) {
    MANUAL("Ручной режим", "Всегда оставляет выбранную тему и раскладку"),
    SMART_TIME("День / Вечер (по часам)", "Днём — рабочий режим, после 19:00 — тёмная палитра и Lumia"),
    WORKSHOP_WIFI("Мастерская на Wi-Fi", "При подключении к Wi-Fi включает Win-стол и виджеты"),
    NIGHT_FOCUS("Ночной фокус", "Тёмный режим, минимализм и экономия GPU");

    companion object {
        fun fromRaw(raw: String?): FocusProfileMode =
            entries.firstOrNull { it.name == raw } ?: MANUAL
    }
}

enum class LayerKind {
    PHOTO,
    STICKER,
    TEXT_INK,
    COLOR_WASH
}

enum class MaskShape {
    NONE,
    CIRCLE,
    STAMP_RING,
    VIGNETTE_FADE,
    FREEHAND_BRUSH
}

enum class BlendStyle(val label: String, val hint: String) {
    NORMAL("Обычный", "Перекрывает нижний слой без смешивания цветов"),
    MULTIPLY("Умножение", "Затемняет и убирает белый фон — идеально для штампов"),
    SCREEN("Экран (свет)", "Осветляет кадр и убирает чёрный фон — для бликов"),
    OVERLAY("Перекрытие", "Повышает контраст, усиливая тени и светлые акценты")
}

data class EditorLayer(
    val id: String,
    val name: String,
    val kind: LayerKind,
    val visible: Boolean = true,
    val opacity: Float = 1f,
    val blendStyle: BlendStyle = BlendStyle.NORMAL,
    val bitmap: Bitmap? = null,
    val textContent: String = "",
    val colorHex: String = "#141316",
    val offsetXFraction: Float = 0.5f,
    val offsetYFraction: Float = 0.5f,
    val scale: Float = 1f,
    val rotationDeg: Float = 0f,
    val flipHorizontal: Boolean = false,
    val flipVertical: Boolean = false
)

data class PhotoFilterState(
    val exposure: Float = 0f,       // -1..1
    val contrast: Float = 1f,       // 0.5..2.0
    val saturation: Float = 1f,     // 0..2.0
    val warmth: Float = 0f,         // -1..1
    val tint: Float = 0f,           // -1..1 (green-magenta)
    val sharpness: Float = 0f,      // 0..1
    val vignette: Float = 0.15f,    // 0..1
    val grain: Float = 0.1f,        // 0..1
    val presetName: String = "Оригинал"
)

data class LockNotificationItem(
    val id: String,
    val appName: String,
    val title: String,
    val body: String,
    val timeLabel: String,
    val expanded: Boolean = false,
    val repliedText: String = ""
)

data class SavedPalettePreset(
    val id: String,
    val name: String,
    val primaryHex: String,
    val accentHex: String,
    val backgroundHex: String = "",
    val surfaceHex: String = "",
    val inkHex: String = "",
    val darkMode: Boolean = false
)

data class WorkshopStampItem(
    val id: String,
    val text: String,
    val xFraction: Float = 0.72f,
    val yFraction: Float = 0.22f,
    val rotationDeg: Float = -6f,
    val colorHex: String = ""
)

data class CustomizationSnapshot(
    val label: String,
    val activeThemeId: String,
    val darkMode: Boolean,
    val minimalMode: Boolean,
    val gpuSaverMode: Boolean,
    val accentHex: String,
    val iconShape: String,
    val fontStyle: String,
    val gridIndex: Int,
    val wallpaperStyle: String,
    val desktopLayout: String,
    val tileStyle: String,
    val tileCornerDp: Int,
    val iconTintMode: String,
    val iconScale: Float,
    val customPrimaryHex: String,
    val customAccentHex: String,
    val customBackgroundHex: String,
    val customSurfaceHex: String,
    val customInkHex: String,
    val letterpressEnabled: Boolean,
    val adaptiveRailEnabled: Boolean,
    val monetTintEnabled: Boolean
)

data class ParsedCrossPlatformTheme(
    val schema: String,
    val id: String,
    val name: String,
    val darkMode: Boolean,
    val primaryHex: String,
    val accentHex: String,
    val backgroundHex: String,
    val surfaceHex: String,
    val inkHex: String,
    val iconShape: String,
    val fontKey: String,
    val wallpaperStyle: String
)

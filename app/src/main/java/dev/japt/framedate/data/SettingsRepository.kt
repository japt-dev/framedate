package dev.japt.framedate.data

import android.content.Context
import android.content.SharedPreferences
import dev.japt.framedate.domain.FilenameTemplatePreset
import dev.japt.framedate.ui.FileViewMode

enum class ThemeMode(val label: String) {
    SYSTEM("Sistema"),
    LIGHT("Claro"),
    DARK("Oscuro")
}

enum class FolderSortOrder(val label: String) {
    RECENT("Recientes"),
    NAME_ASC("Nombre"),
    COUNT_DESC("Cantidad")
}

data class AppSettings(
    // Appearance (JAPT Swiss default + optional Material You & AMOLED)
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val useDynamicColor: Boolean = false,
    val amoledBlack: Boolean = false,

    // Save & Export workflow (inspired by ExifToolGUI / Lightroom / XnView MP)
    val defaultOverwriteOriginals: Boolean = true,
    val copyFolderName: String = "FrameDate",
    val copyFilePrefix: String = "fixed_",
    val renameCopiesByDate: Boolean = false,
    val renameTemplate: FilenameTemplatePreset = FilenameTemplatePreset.STANDARD,
    val defaultConvertHeicToJpeg: Boolean = true,
    val heicJpegQuality: Int = 95,

    // Date, Time & Browsing (inspired by DigiKam / Photo Mechanic)
    val use24HourFormat: Boolean = true,
    val fixedDateIncrementSeconds: Int = 1,
    val folderSortOrder: FolderSortOrder = FolderSortOrder.RECENT,
    val defaultFileViewMode: FileViewMode = FileViewMode.LIST,
    val includeSubfoldersOnFolderImport: Boolean = true,
    val hasCompletedOnboarding: Boolean = false
)

class SettingsRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("framedate_settings", Context.MODE_PRIVATE)

    fun load(): AppSettings {
        val themeName = prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name).orEmpty()
        val sortName = prefs.getString(KEY_FOLDER_SORT, FolderSortOrder.RECENT.name).orEmpty()
        val viewName = prefs.getString(KEY_FILE_VIEW, FileViewMode.LIST.name).orEmpty()
        val templateName = prefs.getString(KEY_RENAME_TEMPLATE, FilenameTemplatePreset.STANDARD.name).orEmpty()

        return AppSettings(
            themeMode = runCatching { ThemeMode.valueOf(themeName) }.getOrDefault(ThemeMode.SYSTEM),
            useDynamicColor = prefs.getBoolean(KEY_DYNAMIC_COLOR, false),
            amoledBlack = prefs.getBoolean(KEY_AMOLED_BLACK, false),
            defaultOverwriteOriginals = prefs.getBoolean(KEY_OVERWRITE, true),
            copyFolderName = prefs.getString(KEY_COPY_FOLDER, "FrameDate")?.ifBlank { "FrameDate" } ?: "FrameDate",
            copyFilePrefix = prefs.getString(KEY_COPY_PREFIX, "fixed_") ?: "fixed_",
            renameCopiesByDate = prefs.getBoolean(KEY_RENAME_BY_DATE, false),
            renameTemplate = runCatching { FilenameTemplatePreset.valueOf(templateName) }.getOrDefault(FilenameTemplatePreset.STANDARD),
            defaultConvertHeicToJpeg = prefs.getBoolean(KEY_CONVERT_HEIC, true),
            heicJpegQuality = prefs.getInt(KEY_HEIC_QUALITY, 95).coerceIn(80, 100),
            use24HourFormat = prefs.getBoolean(KEY_24H, true),
            fixedDateIncrementSeconds = prefs.getInt(KEY_INCREMENT_SEC, 1).coerceIn(1, 3600),
            folderSortOrder = runCatching { FolderSortOrder.valueOf(sortName) }.getOrDefault(FolderSortOrder.RECENT),
            defaultFileViewMode = runCatching { FileViewMode.valueOf(viewName) }.getOrDefault(FileViewMode.LIST),
            includeSubfoldersOnFolderImport = prefs.getBoolean(KEY_RECURSIVE_SAF, true),
            hasCompletedOnboarding = prefs.getBoolean(KEY_ONBOARDING_DONE, false)
        )
    }

    fun save(settings: AppSettings) {
        prefs.edit()
            .putString(KEY_THEME_MODE, settings.themeMode.name)
            .putBoolean(KEY_DYNAMIC_COLOR, settings.useDynamicColor)
            .putBoolean(KEY_AMOLED_BLACK, settings.amoledBlack)
            .putBoolean(KEY_OVERWRITE, settings.defaultOverwriteOriginals)
            .putString(KEY_COPY_FOLDER, sanitizeFolderName(settings.copyFolderName))
            .putString(KEY_COPY_PREFIX, sanitizeFilePrefix(settings.copyFilePrefix))
            .putBoolean(KEY_RENAME_BY_DATE, settings.renameCopiesByDate)
            .putString(KEY_RENAME_TEMPLATE, settings.renameTemplate.name)
            .putBoolean(KEY_CONVERT_HEIC, settings.defaultConvertHeicToJpeg)
            .putInt(KEY_HEIC_QUALITY, settings.heicJpegQuality.coerceIn(80, 100))
            .putBoolean(KEY_24H, settings.use24HourFormat)
            .putInt(KEY_INCREMENT_SEC, settings.fixedDateIncrementSeconds.coerceIn(1, 3600))
            .putString(KEY_FOLDER_SORT, settings.folderSortOrder.name)
            .putString(KEY_FILE_VIEW, settings.defaultFileViewMode.name)
            .putBoolean(KEY_RECURSIVE_SAF, settings.includeSubfoldersOnFolderImport)
            .putBoolean(KEY_ONBOARDING_DONE, settings.hasCompletedOnboarding)
            .apply()
    }

    companion object {
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_DYNAMIC_COLOR = "dynamic_color"
        private const val KEY_AMOLED_BLACK = "amoled_black"
        private const val KEY_OVERWRITE = "default_overwrite"
        private const val KEY_COPY_FOLDER = "copy_folder"
        private const val KEY_COPY_PREFIX = "copy_prefix"
        private const val KEY_RENAME_BY_DATE = "rename_by_date"
        private const val KEY_RENAME_TEMPLATE = "rename_template"
        private const val KEY_CONVERT_HEIC = "convert_heic"
        private const val KEY_HEIC_QUALITY = "heic_quality"
        private const val KEY_24H = "use_24h"
        private const val KEY_INCREMENT_SEC = "increment_seconds"
        private const val KEY_FOLDER_SORT = "folder_sort"
        private const val KEY_FILE_VIEW = "file_view"
        private const val KEY_RECURSIVE_SAF = "recursive_saf"
        private const val KEY_ONBOARDING_DONE = "onboarding_done"

        fun sanitizeFolderName(raw: String): String {
            val cleaned = raw.trim().replace(Regex("""[/\\:*?"<>|]"""), "")
            return cleaned.ifBlank { "FrameDate" }
        }

        fun sanitizeFilePrefix(raw: String): String {
            return raw.replace(Regex("""[/\\:*?"<>|]"""), "")
        }
    }
}

package dev.japt.framedate.domain.model

import android.net.Uri
import androidx.compose.runtime.Immutable
import dev.japt.framedate.domain.FilenameTemplatePreset
import java.time.ZoneId

enum class MediaKind {
    IMAGE,
    VIDEO
}

enum class MediaFormat(val badge: String, val supportsInPlaceExif: Boolean) {
    JPEG("JPG", true),
    PNG("PNG", true),
    WEBP("WEBP", true),
    DNG("DNG", true),
    HEIC("HEIC", false),
    AVIF("AVIF", false),
    GIF("GIF", false),
    BMP("BMP", false),
    TIFF("TIFF", false),
    MP4("MP4", true),
    MOV("MOV", true),
    THREE_GP("3GP", true),
    MKV("MKV", false),
    WEBM("WEBM", false),
    AVI("AVI", false),
    OTHER("FILE", false);

    val isIsoBmffVideo: Boolean
        get() = this == MP4 || this == MOV || this == THREE_GP

    companion object {
        fun fromMimeAndName(mimeType: String?, displayName: String?): MediaFormat {
            val mime = mimeType?.lowercase().orEmpty()
            val name = displayName?.lowercase().orEmpty()
            return when {
                mime.contains("jpeg") || mime.contains("jpg") || name.endsWith(".jpg") || name.endsWith(".jpeg") -> JPEG
                mime.contains("png") || name.endsWith(".png") -> PNG
                mime.contains("webp") || name.endsWith(".webp") -> WEBP
                mime.contains("dng") || mime.contains("adobe-dng") || name.endsWith(".dng") -> DNG
                mime.contains("heic") || mime.contains("heif") || name.endsWith(".heic") || name.endsWith(".heif") -> HEIC
                mime.contains("avif") || name.endsWith(".avif") -> AVIF
                mime.contains("gif") || name.endsWith(".gif") -> GIF
                mime.contains("bmp") || name.endsWith(".bmp") -> BMP
                mime.contains("tiff") || name.endsWith(".tif") || name.endsWith(".tiff") -> TIFF
                mime.contains("quicktime") || name.endsWith(".mov") -> MOV
                mime.contains("3gpp") || mime.contains("3gp") || name.endsWith(".3gp") || name.endsWith(".3gpp") -> THREE_GP
                mime.contains("mp4") || mime.contains("m4v") || name.endsWith(".mp4") || name.endsWith(".m4v") -> MP4
                mime.contains("matroska") || name.endsWith(".mkv") -> MKV
                mime.contains("webm") || name.endsWith(".webm") -> WEBM
                mime.contains("msvideo") || mime.contains("avi") || name.endsWith(".avi") -> AVI
                else -> OTHER
            }
        }
    }
}

@Immutable
data class MediaItem(
    val id: Long,
    val uri: Uri,
    val displayName: String,
    val relativePath: String = "",
    val mimeType: String,
    val kind: MediaKind,
    val format: MediaFormat,
    val sizeBytes: Long,
    val durationMs: Long? = null,
    val bucketName: String = "",
    val dateTakenMillis: Long,
    val exifDateMillis: Long? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val description: String? = null,
    val cameraMake: String? = null,
    val cameraModel: String? = null,
    val lensModel: String? = null,
    val exposureSummary: String? = null,
    val resolution: String? = null,
    val artist: String? = null,
    val copyright: String? = null,
    val exifOffsetTime: String? = null,
    val isFromSaf: Boolean = false
) {
    val effectiveDateMillis: Long
        get() = exifDateMillis ?: dateTakenMillis

    val folderDisplayPath: String
        get() = relativePath.trimEnd('/').ifBlank { bucketName.ifBlank { "Almacenamiento" } }

    val fullDisplayPath: String
        get() {
            val folder = relativePath.trimEnd('/')
            return if (folder.isNotBlank()) "$folder/$displayName" else displayName
        }
}

enum class DateEditMode {
    NONE,
    SHIFT,
    FIXED,
    FROM_FILENAME
}

@Immutable
data class DateShiftDelta(
    val years: Int = 0,
    val months: Int = 0,
    val days: Int = 0,
    val hours: Int = 0,
    val minutes: Int = 0,
    val seconds: Int = 0
) {
    val isZero: Boolean
        get() = years == 0 && months == 0 && days == 0 && hours == 0 && minutes == 0 && seconds == 0
}

enum class GpsEditMode {
    UNCHANGED,
    SET,
    CLEAR
}

@Immutable
data class BatchEditConfig(
    val dateMode: DateEditMode = DateEditMode.SHIFT,
    val shiftDelta: DateShiftDelta = DateShiftDelta(years = 1),
    val fixedDateTimeMillis: Long = System.currentTimeMillis(),
    val incrementSecondsPerItem: Boolean = true,
    val incrementStepSeconds: Int = 1,
    val zoneId: ZoneId = ZoneId.systemDefault(),
    val customTimezoneOffset: String? = null,
    val gpsMode: GpsEditMode = GpsEditMode.UNCHANGED,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val editDescription: Boolean = false,
    val description: String = "",
    val editAuthor: Boolean = false,
    val artist: String = "",
    val copyright: String = "",
    val overwriteOriginals: Boolean = true,
    val convertHeicToJpeg: Boolean = true,
    val heicJpegQuality: Int = 95,
    val copyFolderName: String = "FrameDate",
    val copyFilePrefix: String = "fixed_",
    val renameCopiesByDate: Boolean = false,
    val renameTemplate: FilenameTemplatePreset = FilenameTemplatePreset.STANDARD,
    val stripPrivacyMetadata: Boolean = false
) {
    val hasAnyChange: Boolean
        get() = (dateMode == DateEditMode.SHIFT && !shiftDelta.isZero) ||
            dateMode == DateEditMode.FIXED ||
            dateMode == DateEditMode.FROM_FILENAME ||
            customTimezoneOffset != null ||
            gpsMode == GpsEditMode.CLEAR ||
            (gpsMode == GpsEditMode.SET && latitude != null && longitude != null) ||
            editDescription ||
            editAuthor ||
            stripPrivacyMetadata
}

@Immutable
data class BatchItemResult(
    val item: MediaItem,
    val success: Boolean,
    val message: String,
    val newDateMillis: Long? = null,
    val convertedToJpeg: Boolean = false
)

@Immutable
data class BatchProgress(
    val processed: Int,
    val total: Int,
    val currentFileName: String
)

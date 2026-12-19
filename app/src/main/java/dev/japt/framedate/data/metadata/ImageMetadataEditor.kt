package dev.japt.framedate.data.metadata

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.exifinterface.media.ExifInterface
import dev.japt.framedate.domain.DateCalculator
import dev.japt.framedate.domain.GeoPoint
import dev.japt.framedate.domain.model.GpsEditMode
import java.io.File
import java.io.FileOutputStream
import java.time.ZoneId

data class ImageMetadata(
    val dateTakenMillis: Long? = null,
    val location: GeoPoint? = null,
    val description: String? = null,
    val cameraMake: String? = null,
    val cameraModel: String? = null,
    val lensModel: String? = null,
    val exposureSummary: String? = null,
    val resolution: String? = null,
    val artist: String? = null,
    val copyright: String? = null,
    val offsetTime: String? = null
)

object ImageMetadataEditor {

    private val preservedCameraTags = listOf(
        ExifInterface.TAG_MAKE,
        ExifInterface.TAG_MODEL,
        ExifInterface.TAG_ORIENTATION,
        ExifInterface.TAG_F_NUMBER,
        ExifInterface.TAG_EXPOSURE_TIME,
        ExifInterface.TAG_PHOTOGRAPHIC_SENSITIVITY,
        ExifInterface.TAG_FOCAL_LENGTH,
        ExifInterface.TAG_WHITE_BALANCE,
        ExifInterface.TAG_FLASH,
        ExifInterface.TAG_LENS_MODEL
    )

    fun readMetadata(file: File, fallbackZone: ZoneId = ZoneId.systemDefault()): ImageMetadata {
        return runCatching {
            val exif = ExifInterface(file.absolutePath)
            val dateStr = exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL)
                ?: exif.getAttribute(ExifInterface.TAG_DATETIME_DIGITIZED)
                ?: exif.getAttribute(ExifInterface.TAG_DATETIME)
            val offsetStr = exif.getAttribute(ExifInterface.TAG_OFFSET_TIME_ORIGINAL)
                ?: exif.getAttribute(ExifInterface.TAG_OFFSET_TIME_DIGITIZED)
                ?: exif.getAttribute(ExifInterface.TAG_OFFSET_TIME)
            val parsedDate = DateCalculator.parseExifDateTime(dateStr, offsetStr, fallbackZone)
            val latLong = exif.latLong
            val location = if (latLong != null && latLong.size == 2) {
                GeoPoint(latLong[0], latLong[1])
            } else {
                null
            }
            val desc = exif.getAttribute(ExifInterface.TAG_IMAGE_DESCRIPTION)
                ?: exif.getAttribute(ExifInterface.TAG_USER_COMMENT)
            val make = exif.getAttribute(ExifInterface.TAG_MAKE)?.trim()?.takeIf { it.isNotBlank() }
            val model = exif.getAttribute(ExifInterface.TAG_MODEL)?.trim()?.takeIf { it.isNotBlank() }
            val lens = exif.getAttribute(ExifInterface.TAG_LENS_MODEL)?.trim()?.takeIf { it.isNotBlank() }
            val artist = exif.getAttribute(ExifInterface.TAG_ARTIST)?.trim()?.takeIf { it.isNotBlank() }
            val copyright = exif.getAttribute(ExifInterface.TAG_COPYRIGHT)?.trim()?.takeIf { it.isNotBlank() }
            val width = exif.getAttributeInt(ExifInterface.TAG_IMAGE_WIDTH, 0)
            val height = exif.getAttributeInt(ExifInterface.TAG_IMAGE_LENGTH, 0)
            val resolution = if (width > 0 && height > 0) "$width × $height" else null

            val fNum = exif.getAttribute(ExifInterface.TAG_F_NUMBER)?.let { "f/$it" }
            val iso = exif.getAttribute(ExifInterface.TAG_PHOTOGRAPHIC_SENSITIVITY)?.let { "ISO $it" }
            val exp = exif.getAttribute(ExifInterface.TAG_EXPOSURE_TIME)?.let { "${it}s" }
            val exposureSummary = listOfNotNull(fNum, exp, iso).joinToString(" · ").takeIf { it.isNotBlank() }

            ImageMetadata(
                dateTakenMillis = parsedDate,
                location = location,
                description = desc?.takeIf { it.isNotBlank() },
                cameraMake = make,
                cameraModel = model,
                lensModel = lens,
                exposureSummary = exposureSummary,
                resolution = resolution,
                artist = artist,
                copyright = copyright,
                offsetTime = offsetStr?.trim()?.takeIf { it.isNotBlank() }
            )
        }.getOrElse { ImageMetadata() }
    }

    private val privacySensitiveTags = listOf(
        ExifInterface.TAG_MAKE,
        ExifInterface.TAG_MODEL,
        ExifInterface.TAG_LENS_MAKE,
        ExifInterface.TAG_LENS_MODEL,
        ExifInterface.TAG_LENS_SERIAL_NUMBER,
        ExifInterface.TAG_BODY_SERIAL_NUMBER,
        ExifInterface.TAG_CAMERA_OWNER_NAME,
        ExifInterface.TAG_SOFTWARE,
        ExifInterface.TAG_ARTIST,
        ExifInterface.TAG_COPYRIGHT,
        ExifInterface.TAG_MAKER_NOTE,
        ExifInterface.TAG_DEVICE_SETTING_DESCRIPTION,
        ExifInterface.TAG_GPS_LATITUDE,
        ExifInterface.TAG_GPS_LATITUDE_REF,
        ExifInterface.TAG_GPS_LONGITUDE,
        ExifInterface.TAG_GPS_LONGITUDE_REF,
        ExifInterface.TAG_GPS_ALTITUDE,
        ExifInterface.TAG_GPS_ALTITUDE_REF,
        ExifInterface.TAG_GPS_DATESTAMP,
        ExifInterface.TAG_GPS_TIMESTAMP,
        ExifInterface.TAG_GPS_PROCESSING_METHOD
    )

    fun writeMetadata(
        file: File,
        newEpochMillis: Long?,
        zoneId: ZoneId,
        gpsMode: GpsEditMode,
        latitude: Double?,
        longitude: Double?,
        editDescription: Boolean,
        description: String?,
        stripPrivacyMetadata: Boolean = false,
        editAuthor: Boolean = false,
        artist: String? = null,
        copyright: String? = null,
        customTimezoneOffset: String? = null
    ) {
        val exif = ExifInterface(file.absolutePath)
        applyExifAttributes(
            exif = exif,
            newEpochMillis = newEpochMillis,
            zoneId = zoneId,
            gpsMode = gpsMode,
            latitude = latitude,
            longitude = longitude,
            editDescription = editDescription,
            description = description,
            stripPrivacyMetadata = stripPrivacyMetadata,
            editAuthor = editAuthor,
            artist = artist,
            copyright = copyright,
            customTimezoneOffset = customTimezoneOffset
        )
        exif.saveAttributes()
        if (newEpochMillis != null) {
            file.setLastModified(newEpochMillis)
        }
    }

    /**
     * Converts a HEIC/HEIF file to a high-quality JPEG (95%), preserving original camera EXIF tags
     * and applying the new batch metadata so Google Photos reads DateTimeOriginal reliably.
     */
    fun convertHeicToJpegWithMetadata(
        sourceHeicFile: File,
        targetJpegFile: File,
        newEpochMillis: Long?,
        zoneId: ZoneId,
        gpsMode: GpsEditMode,
        latitude: Double?,
        longitude: Double?,
        editDescription: Boolean,
        description: String?,
        jpegQuality: Int = 95,
        stripPrivacyMetadata: Boolean = false,
        editAuthor: Boolean = false,
        artist: String? = null,
        copyright: String? = null,
        customTimezoneOffset: String? = null
    ) {
        val sourceExif = runCatching { ExifInterface(sourceHeicFile.absolutePath) }.getOrNull()
        val bitmap = BitmapFactory.decodeFile(sourceHeicFile.absolutePath)
            ?: throw IllegalStateException("No se pudo decodificar la imagen HEIC")

        try {
            FileOutputStream(targetJpegFile).use { out ->
                val ok = bitmap.compress(Bitmap.CompressFormat.JPEG, jpegQuality.coerceIn(80, 100), out)
                if (!ok) throw IllegalStateException("Error al comprimir imagen a JPEG")
            }
        } finally {
            bitmap.recycle()
        }

        val targetExif = ExifInterface(targetJpegFile.absolutePath)
        if (sourceExif != null && !stripPrivacyMetadata) {
            for (tag in preservedCameraTags) {
                sourceExif.getAttribute(tag)?.let { targetExif.setAttribute(tag, it) }
            }
            if (gpsMode == GpsEditMode.UNCHANGED) {
                sourceExif.latLong?.let { targetExif.setLatLong(it[0], it[1]) }
            }
            if (!editDescription) {
                sourceExif.getAttribute(ExifInterface.TAG_IMAGE_DESCRIPTION)?.let {
                    targetExif.setAttribute(ExifInterface.TAG_IMAGE_DESCRIPTION, it)
                }
            }
        } else if (sourceExif != null) {
            // Preserve orientation only when stripping privacy metadata
            sourceExif.getAttribute(ExifInterface.TAG_ORIENTATION)?.let {
                targetExif.setAttribute(ExifInterface.TAG_ORIENTATION, it)
            }
        }

        applyExifAttributes(
            exif = targetExif,
            newEpochMillis = newEpochMillis,
            zoneId = zoneId,
            gpsMode = gpsMode,
            latitude = latitude,
            longitude = longitude,
            editDescription = editDescription,
            description = description,
            stripPrivacyMetadata = stripPrivacyMetadata,
            editAuthor = editAuthor,
            artist = artist,
            copyright = copyright,
            customTimezoneOffset = customTimezoneOffset
        )
        targetExif.saveAttributes()
        if (newEpochMillis != null) {
            targetJpegFile.setLastModified(newEpochMillis)
        }
    }

    private fun applyExifAttributes(
        exif: ExifInterface,
        newEpochMillis: Long?,
        zoneId: ZoneId,
        gpsMode: GpsEditMode,
        latitude: Double?,
        longitude: Double?,
        editDescription: Boolean,
        description: String?,
        stripPrivacyMetadata: Boolean = false,
        editAuthor: Boolean = false,
        artist: String? = null,
        copyright: String? = null,
        customTimezoneOffset: String? = null
    ) {
        if (stripPrivacyMetadata) {
            for (tag in privacySensitiveTags) {
                exif.setAttribute(tag, null)
            }
        }

        val normalizedCustomOffset = dev.japt.framedate.domain.TimezoneOffsetCalculator.normalize(customTimezoneOffset)

        if (newEpochMillis != null) {
            val formatted = DateCalculator.formatExifDateTime(newEpochMillis, zoneId)
            val offset = normalizedCustomOffset ?: DateCalculator.formatExifOffset(newEpochMillis, zoneId)
            exif.setAttribute(ExifInterface.TAG_DATETIME_ORIGINAL, formatted)
            exif.setAttribute(ExifInterface.TAG_DATETIME_DIGITIZED, formatted)
            exif.setAttribute(ExifInterface.TAG_DATETIME, formatted)
            exif.setAttribute(ExifInterface.TAG_OFFSET_TIME_ORIGINAL, offset)
            exif.setAttribute(ExifInterface.TAG_OFFSET_TIME_DIGITIZED, offset)
            exif.setAttribute(ExifInterface.TAG_OFFSET_TIME, offset)

            if (exif.latLong != null || gpsMode == GpsEditMode.SET) {
                exif.setAttribute(ExifInterface.TAG_GPS_DATESTAMP, DateCalculator.formatGpsDateStamp(newEpochMillis))
                exif.setAttribute(ExifInterface.TAG_GPS_TIMESTAMP, DateCalculator.formatGpsTimeStamp(newEpochMillis))
            }
        } else if (normalizedCustomOffset != null) {
            exif.setAttribute(ExifInterface.TAG_OFFSET_TIME_ORIGINAL, normalizedCustomOffset)
            exif.setAttribute(ExifInterface.TAG_OFFSET_TIME_DIGITIZED, normalizedCustomOffset)
            exif.setAttribute(ExifInterface.TAG_OFFSET_TIME, normalizedCustomOffset)
        }

        when (gpsMode) {
            GpsEditMode.UNCHANGED -> Unit
            GpsEditMode.SET -> {
                if (latitude != null && longitude != null) {
                    exif.setLatLong(latitude, longitude)
                    if (newEpochMillis != null) {
                        exif.setAttribute(ExifInterface.TAG_GPS_DATESTAMP, DateCalculator.formatGpsDateStamp(newEpochMillis))
                        exif.setAttribute(ExifInterface.TAG_GPS_TIMESTAMP, DateCalculator.formatGpsTimeStamp(newEpochMillis))
                    }
                }
            }
            GpsEditMode.CLEAR -> {
                exif.setAttribute(ExifInterface.TAG_GPS_LATITUDE, null)
                exif.setAttribute(ExifInterface.TAG_GPS_LATITUDE_REF, null)
                exif.setAttribute(ExifInterface.TAG_GPS_LONGITUDE, null)
                exif.setAttribute(ExifInterface.TAG_GPS_LONGITUDE_REF, null)
                exif.setAttribute(ExifInterface.TAG_GPS_ALTITUDE, null)
                exif.setAttribute(ExifInterface.TAG_GPS_ALTITUDE_REF, null)
                exif.setAttribute(ExifInterface.TAG_GPS_DATESTAMP, null)
                exif.setAttribute(ExifInterface.TAG_GPS_TIMESTAMP, null)
            }
        }

        if (editDescription) {
            val cleanDesc = description?.trim().orEmpty()
            exif.setAttribute(ExifInterface.TAG_IMAGE_DESCRIPTION, cleanDesc.ifEmpty { null })
            exif.setAttribute(ExifInterface.TAG_USER_COMMENT, cleanDesc.ifEmpty { null })
        }

        if (editAuthor) {
            val cleanArtist = artist?.trim().orEmpty()
            val cleanCopyright = copyright?.trim().orEmpty()
            exif.setAttribute(ExifInterface.TAG_ARTIST, cleanArtist.ifEmpty { null })
            exif.setAttribute(ExifInterface.TAG_COPYRIGHT, cleanCopyright.ifEmpty { null })
        }
    }
}

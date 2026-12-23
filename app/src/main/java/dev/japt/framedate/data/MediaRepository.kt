package dev.japt.framedate.data

import android.Manifest
import android.content.ContentResolver
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.provider.OpenableColumns
import androidx.core.content.ContextCompat
import dev.japt.framedate.data.metadata.ImageMetadataEditor
import dev.japt.framedate.data.metadata.Mp4MetadataEditor
import dev.japt.framedate.domain.BatchUndoSnapshot
import dev.japt.framedate.domain.DateCalculator
import dev.japt.framedate.domain.model.BatchEditConfig
import dev.japt.framedate.domain.model.BatchItemResult
import dev.japt.framedate.domain.model.BatchProgress
import dev.japt.framedate.domain.model.DateEditMode
import dev.japt.framedate.domain.model.GpsEditMode
import dev.japt.framedate.domain.model.MediaFormat
import dev.japt.framedate.domain.model.MediaItem
import dev.japt.framedate.domain.model.MediaKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.coroutines.coroutineContext

class MediaRepository(private val context: Context) {

    private val resolver: ContentResolver = context.contentResolver

    suspend fun loadGalleryMedia(): List<MediaItem> = withContext(Dispatchers.IO) {
        val items = mutableListOf<MediaItem>()
        items.addAll(queryImages())
        items.addAll(queryVideos())
        items.sortedByDescending { it.effectiveDateMillis }
    }

    private fun queryImages(): List<MediaItem> {
        val result = mutableListOf<MediaItem>()
        val collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.RELATIVE_PATH,
            MediaStore.Images.Media.MIME_TYPE,
            MediaStore.Images.Media.SIZE,
            MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
            MediaStore.Images.Media.DATE_TAKEN,
            MediaStore.Images.Media.DATE_MODIFIED
        )

        resolver.query(
            collection,
            projection,
            null,
            null,
            "${MediaStore.Images.Media.DATE_TAKEN} DESC, ${MediaStore.Images.Media.DATE_MODIFIED} DESC"
        )?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
            val relPathCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.RELATIVE_PATH)
            val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.MIME_TYPE)
            val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)
            val bucketCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)
            val dateTakenCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_TAKEN)
            val dateModCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_MODIFIED)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val name = cursor.getString(nameCol) ?: "IMG_$id"
                val relPath = cursor.getString(relPathCol) ?: ""
                val mime = cursor.getString(mimeCol) ?: "image/jpeg"
                val size = cursor.getLong(sizeCol)
                val bucket = cursor.getString(bucketCol) ?: "Galería"
                val dateTaken = cursor.getLong(dateTakenCol)
                val dateMod = cursor.getLong(dateModCol) * 1000L
                val effectiveDate = if (dateTaken > 0L) dateTaken else dateMod
                val uri = ContentUris.withAppendedId(collection, id)

                result.add(
                    MediaItem(
                        id = id,
                        uri = uri,
                        displayName = name,
                        relativePath = relPath,
                        mimeType = mime,
                        kind = MediaKind.IMAGE,
                        format = MediaFormat.fromMimeAndName(mime, name),
                        sizeBytes = size,
                        bucketName = bucket,
                        dateTakenMillis = effectiveDate
                    )
                )
            }
        }
        return result
    }

    private fun queryVideos(): List<MediaItem> {
        val result = mutableListOf<MediaItem>()
        val collection = MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DISPLAY_NAME,
            MediaStore.Video.Media.RELATIVE_PATH,
            MediaStore.Video.Media.MIME_TYPE,
            MediaStore.Video.Media.SIZE,
            MediaStore.Video.Media.DURATION,
            MediaStore.Video.Media.BUCKET_DISPLAY_NAME,
            MediaStore.Video.Media.DATE_TAKEN,
            MediaStore.Video.Media.DATE_MODIFIED
        )

        resolver.query(
            collection,
            projection,
            null,
            null,
            "${MediaStore.Video.Media.DATE_TAKEN} DESC, ${MediaStore.Video.Media.DATE_MODIFIED} DESC"
        )?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
            val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
            val relPathCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.RELATIVE_PATH)
            val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.MIME_TYPE)
            val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
            val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
            val bucketCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.BUCKET_DISPLAY_NAME)
            val dateTakenCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_TAKEN)
            val dateModCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_MODIFIED)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val name = cursor.getString(nameCol) ?: "VID_$id"
                val relPath = cursor.getString(relPathCol) ?: ""
                val mime = cursor.getString(mimeCol) ?: "video/mp4"
                val size = cursor.getLong(sizeCol)
                val duration = cursor.getLong(durationCol)
                val bucket = cursor.getString(bucketCol) ?: "Videos"
                val dateTaken = cursor.getLong(dateTakenCol)
                val dateMod = cursor.getLong(dateModCol) * 1000L
                val effectiveDate = if (dateTaken > 0L) dateTaken else dateMod
                val uri = ContentUris.withAppendedId(collection, id)

                result.add(
                    MediaItem(
                        id = -id, // negative to avoid colliding with Image IDs
                        uri = uri,
                        displayName = name,
                        relativePath = relPath,
                        mimeType = mime,
                        kind = MediaKind.VIDEO,
                        format = MediaFormat.fromMimeAndName(mime, name),
                        sizeBytes = size,
                        durationMs = duration,
                        bucketName = bucket,
                        dateTakenMillis = effectiveDate
                    )
                )
            }
        }
        return result
    }

    suspend fun resolveSafUris(uris: List<Uri>): List<MediaItem> = withContext(Dispatchers.IO) {
        uris.mapIndexedNotNull { idx, uri ->
            runCatching {
                var name = "archivo_${idx + 1}"
                var size = 0L
                resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)
                    ?.use { c ->
                        if (c.moveToFirst()) {
                            c.getColumnIndex(OpenableColumns.DISPLAY_NAME).takeIf { it >= 0 }?.let {
                                name = c.getString(it) ?: name
                            }
                            c.getColumnIndex(OpenableColumns.SIZE).takeIf { it >= 0 }?.let {
                                size = c.getLong(it)
                            }
                        }
                    }
                val mime = resolver.getType(uri) ?: guessMimeFromName(name)
                val format = MediaFormat.fromMimeAndName(mime, name)
                val kind = if (mime.startsWith("video/") || format == MediaFormat.MP4 || format == MediaFormat.MOV) {
                    MediaKind.VIDEO
                } else {
                    MediaKind.IMAGE
                }

                val readableFolder = extractReadableSafFolder(uri, name)
                MediaItem(
                    id = uri.toString().hashCode().toLong(),
                    uri = uri,
                    displayName = name,
                    relativePath = readableFolder,
                    mimeType = mime,
                    kind = kind,
                    format = format,
                    sizeBytes = size,
                    bucketName = readableFolder.substringAfterLast('/').ifBlank { "Importados" },
                    dateTakenMillis = System.currentTimeMillis(),
                    isFromSaf = true
                )
            }.getOrNull()
        }
    }

    /**
     * Resolves all supported image/video files inside a user-selected SAF folder (ACTION_OPEN_DOCUMENT_TREE),
     * optionally traversing subfolders up to [maxDepth] (ideal for unzipped WeTransfer / Drive archives).
     */
    suspend fun resolveSafTreeUri(
        treeUri: Uri,
        recursive: Boolean = true,
        maxDepth: Int = 5
    ): List<MediaItem> = withContext(Dispatchers.IO) {
        val rootDocId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull()
            ?: return@withContext emptyList()
        val rootPath = rootDocId.substringAfter(':', rootDocId).trim('/')
        val result = mutableListOf<MediaItem>()
        collectSafChildren(treeUri, rootDocId, rootPath, recursive, depth = 0, maxDepth = maxDepth, out = result)
        result.sortedBy { it.fullDisplayPath }
    }

    private fun collectSafChildren(
        treeUri: Uri,
        parentDocId: String,
        parentDisplayPath: String,
        recursive: Boolean,
        depth: Int,
        maxDepth: Int,
        out: MutableList<MediaItem>
    ) {
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId)
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE,
            DocumentsContract.Document.COLUMN_SIZE,
            DocumentsContract.Document.COLUMN_LAST_MODIFIED
        )

        resolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
            val nameCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
            val mimeCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_MIME_TYPE)
            val sizeCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_SIZE)
            val modCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_LAST_MODIFIED)

            while (cursor.moveToNext()) {
                val docId = cursor.getString(idCol) ?: continue
                val name = cursor.getString(nameCol) ?: continue
                val mime = cursor.getString(mimeCol) ?: guessMimeFromName(name)
                if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                    if (recursive && depth < maxDepth) {
                        val subPath = if (parentDisplayPath.isBlank()) name else "$parentDisplayPath/$name"
                        collectSafChildren(treeUri, docId, subPath, true, depth + 1, maxDepth, out)
                    }
                    continue
                }

                val format = MediaFormat.fromMimeAndName(mime, name)
                val isImage = mime.startsWith("image/") || format in listOf(
                    MediaFormat.JPEG, MediaFormat.PNG, MediaFormat.WEBP, MediaFormat.DNG,
                    MediaFormat.HEIC, MediaFormat.AVIF, MediaFormat.GIF, MediaFormat.BMP, MediaFormat.TIFF
                )
                val isVideo = mime.startsWith("video/") || format in listOf(
                    MediaFormat.MP4, MediaFormat.MOV, MediaFormat.THREE_GP,
                    MediaFormat.MKV, MediaFormat.WEBM, MediaFormat.AVI
                )
                if (!isImage && !isVideo) continue

                val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                val size = cursor.getLong(sizeCol)
                val lastMod = cursor.getLong(modCol).takeIf { it > 0L } ?: System.currentTimeMillis()

                out.add(
                    MediaItem(
                        id = docUri.toString().hashCode().toLong(),
                        uri = docUri,
                        displayName = name,
                        relativePath = parentDisplayPath,
                        mimeType = mime,
                        kind = if (isVideo) MediaKind.VIDEO else MediaKind.IMAGE,
                        format = format,
                        sizeBytes = size,
                        bucketName = parentDisplayPath.substringAfterLast('/').ifBlank { "Carpeta" },
                        dateTakenMillis = lastMod,
                        isFromSaf = true
                    )
                )
            }
        }
    }

    suspend fun readReferenceTimestamp(uri: Uri): Long? = withContext(Dispatchers.IO) {
        val resolved = resolveSafUris(listOf(uri)).firstOrNull() ?: return@withContext null
        val enriched = enrichItemsWithEmbeddedMetadata(listOf(resolved)).firstOrNull() ?: return@withContext null
        enriched.effectiveDateMillis.takeIf { it > 0L }
    }

    private fun extractReadableSafFolder(uri: Uri, fileName: String): String {
        val docId = runCatching { DocumentsContract.getDocumentId(uri) }.getOrNull() ?: return ""
        val cleaned = docId.substringAfter(':', docId)
        val withoutFile = if (cleaned.endsWith(fileName)) {
            cleaned.removeSuffix(fileName).trimEnd('/')
        } else {
            cleaned.substringBeforeLast('/', "")
        }
        return withoutFile
    }

    /**
     * Reads embedded EXIF / MP4 header metadata for the selected batch so the preview
     * shows the exact original timestamp, GPS and description stored inside each file.
     */
    suspend fun enrichItemsWithEmbeddedMetadata(items: List<MediaItem>): List<MediaItem> =
        withContext(Dispatchers.IO) {
            items.map { item ->
                coroutineContext.ensureActive()
                val temp = copyUriToTempFile(item) ?: return@map item
                try {
                    when (item.kind) {
                        MediaKind.IMAGE -> {
                            val meta = ImageMetadataEditor.readMetadata(temp)
                            item.copy(
                                exifDateMillis = meta.dateTakenMillis ?: item.dateTakenMillis,
                                latitude = meta.location?.latitude,
                                longitude = meta.location?.longitude,
                                description = meta.description,
                                cameraMake = meta.cameraMake,
                                cameraModel = meta.cameraModel,
                                lensModel = meta.lensModel,
                                exposureSummary = meta.exposureSummary,
                                resolution = meta.resolution,
                                artist = meta.artist,
                                copyright = meta.copyright,
                                exifOffsetTime = meta.offsetTime
                            )
                        }
                        MediaKind.VIDEO -> {
                            val meta = Mp4MetadataEditor.readMetadata(temp)
                            item.copy(
                                exifDateMillis = meta.creationTimeMillis ?: item.dateTakenMillis,
                                latitude = meta.location?.latitude,
                                longitude = meta.location?.longitude,
                                description = meta.description
                            )
                        }
                    }
                } finally {
                    temp.delete()
                }
            }
        }

    suspend fun applyBatchEdit(
        items: List<MediaItem>,
        config: BatchEditConfig,
        onProgress: (BatchProgress) -> Unit
    ): List<BatchItemResult> = withContext(Dispatchers.IO) {
        val sortedItems = items.sortedBy { it.effectiveDateMillis }
        val results = mutableListOf<BatchItemResult>()

        sortedItems.forEachIndexed { index, item ->
            coroutineContext.ensureActive()
            onProgress(BatchProgress(index, sortedItems.size, item.displayName))
            val targetDate = DateCalculator.computeTargetDate(
                originalMillis = item.effectiveDateMillis,
                indexInBatch = index,
                config = config,
                displayName = item.displayName
            )
            val result = processSingleItem(item, targetDate, config, sequenceIndex = index)
            results.add(result)
            onProgress(BatchProgress(index + 1, sortedItems.size, item.displayName))
        }
        results
    }

    suspend fun restoreFromUndoSnapshot(
        snapshot: BatchUndoSnapshot,
        onProgress: (BatchProgress) -> Unit
    ): List<BatchItemResult> = withContext(Dispatchers.IO) {
        val results = mutableListOf<BatchItemResult>()
        snapshot.entries.forEachIndexed { index, entry ->
            coroutineContext.ensureActive()
            onProgress(BatchProgress(index, snapshot.entries.size, entry.displayName))
            val item = MediaItem(
                id = entry.uriString.hashCode().toLong(),
                uri = Uri.parse(entry.uriString),
                displayName = entry.displayName,
                mimeType = entry.mimeType,
                kind = entry.kind,
                format = entry.format,
                sizeBytes = 0L,
                dateTakenMillis = entry.originalDateMillis,
                exifDateMillis = entry.originalDateMillis,
                latitude = entry.originalLatitude,
                longitude = entry.originalLongitude,
                description = entry.originalDescription,
                isFromSaf = entry.isFromSaf
            )
            val restoreConfig = BatchEditConfig(
                dateMode = DateEditMode.FIXED,
                fixedDateTimeMillis = entry.originalDateMillis,
                incrementSecondsPerItem = false,
                gpsMode = if (entry.originalLatitude != null && entry.originalLongitude != null) {
                    GpsEditMode.SET
                } else {
                    GpsEditMode.CLEAR
                },
                latitude = entry.originalLatitude,
                longitude = entry.originalLongitude,
                editDescription = true,
                description = entry.originalDescription.orEmpty(),
                overwriteOriginals = true,
                convertHeicToJpeg = false
            )
            val res = processSingleItem(item, entry.originalDateMillis, restoreConfig)
            results.add(
                if (res.success) res.copy(message = "Metadatos originales restaurados") else res
            )
            onProgress(BatchProgress(index + 1, snapshot.entries.size, entry.displayName))
        }
        results
    }

    private fun processSingleItem(
        item: MediaItem,
        targetDateMillis: Long?,
        config: BatchEditConfig,
        sequenceIndex: Int = 0
    ): BatchItemResult {
        val tempIn = copyUriToTempFile(item)
            ?: return BatchItemResult(item, false, "No se pudo leer el archivo original")
        var tempOut: File? = null

        return try {
            when {
                item.format == MediaFormat.HEIC -> {
                    if (config.convertHeicToJpeg) {
                        val jpgFile = File(context.cacheDir, "heic_conv_${System.nanoTime()}.jpg")
                        tempOut = jpgFile
                        ImageMetadataEditor.convertHeicToJpegWithMetadata(
                            sourceHeicFile = tempIn,
                            targetJpegFile = jpgFile,
                            newEpochMillis = targetDateMillis,
                            zoneId = config.zoneId,
                            gpsMode = config.gpsMode,
                            latitude = config.latitude,
                            longitude = config.longitude,
                            editDescription = config.editDescription,
                            description = config.description,
                            jpegQuality = config.heicJpegQuality,
                            stripPrivacyMetadata = config.stripPrivacyMetadata,
                            editAuthor = config.editAuthor,
                            artist = config.artist,
                            copyright = config.copyright,
                            customTimezoneOffset = config.customTimezoneOffset
                        )
                        val effectiveDate = targetDateMillis ?: item.effectiveDateMillis
                        val newName = buildCopyDisplayName(
                            originalName = replaceExtension(item.displayName, "jpg"),
                            kind = MediaKind.IMAGE,
                            effectiveDateMillis = effectiveDate,
                            config = config,
                            sequenceIndex = sequenceIndex
                        )
                        val folderName = SettingsRepository.sanitizeFolderName(config.copyFolderName)
                        saveAsNewMediaStoreCopy(
                            sourceFile = jpgFile,
                            displayName = newName,
                            mimeType = "image/jpeg",
                            kind = MediaKind.IMAGE,
                            dateTakenMillis = effectiveDate,
                            folderName = folderName
                        )
                        BatchItemResult(
                            item = item,
                            success = true,
                            message = "Convertido a JPEG (${config.heicJpegQuality}%) en Pictures/$folderName",
                            newDateMillis = targetDateMillis,
                            convertedToJpeg = true
                        )
                    } else {
                        if (targetDateMillis != null && !item.isFromSaf) {
                            updateMediaStoreTimestamps(item.uri, targetDateMillis)
                        }
                        BatchItemResult(
                            item = item,
                            success = true,
                            message = "Actualizada fecha en MediaStore (HEIC no soporta escritura EXIF in-place)",
                            newDateMillis = targetDateMillis
                        )
                    }
                }

                item.kind == MediaKind.IMAGE && item.format.supportsInPlaceExif -> {
                    ImageMetadataEditor.writeMetadata(
                        file = tempIn,
                        newEpochMillis = targetDateMillis,
                        zoneId = config.zoneId,
                        gpsMode = config.gpsMode,
                        latitude = config.latitude,
                        longitude = config.longitude,
                        editDescription = config.editDescription,
                        description = config.description,
                        stripPrivacyMetadata = config.stripPrivacyMetadata,
                        editAuthor = config.editAuthor,
                        artist = config.artist,
                        copyright = config.copyright,
                        customTimezoneOffset = config.customTimezoneOffset
                    )
                    persistModifiedFile(item, tempIn, targetDateMillis, config, sequenceIndex)
                }

                item.kind == MediaKind.VIDEO && item.format.isIsoBmffVideo -> {
                    val effectiveGpsMode = if (config.stripPrivacyMetadata && config.gpsMode == dev.japt.framedate.domain.model.GpsEditMode.UNCHANGED) {
                        dev.japt.framedate.domain.model.GpsEditMode.CLEAR
                    } else {
                        config.gpsMode
                    }
                    Mp4MetadataEditor.writeMetadata(
                        file = tempIn,
                        newEpochMillis = targetDateMillis,
                        gpsMode = effectiveGpsMode,
                        latitude = config.latitude,
                        longitude = config.longitude,
                        editDescription = config.editDescription || config.stripPrivacyMetadata,
                        description = if (config.editDescription) config.description else ""
                    )
                    persistModifiedFile(item, tempIn, targetDateMillis, config, sequenceIndex)
                }

                item.format in listOf(
                    MediaFormat.GIF, MediaFormat.AVIF, MediaFormat.BMP, MediaFormat.TIFF,
                    MediaFormat.MKV, MediaFormat.WEBM, MediaFormat.AVI
                ) -> {
                    val effectiveDate = targetDateMillis ?: item.effectiveDateMillis
                    if (config.overwriteOriginals) {
                        if (targetDateMillis != null && !item.isFromSaf) {
                            val persisted = updateMediaStoreTimestamps(item.uri, targetDateMillis)
                            if (persisted) {
                                BatchItemResult(
                                    item = item,
                                    success = true,
                                    message = "Fecha actualizada en MediaStore (${item.format.badge} no tiene bloque EXIF)",
                                    newDateMillis = targetDateMillis
                                )
                            } else {
                                BatchItemResult(
                                    item = item,
                                    success = false,
                                    message = "Android no permite cambiar la fecha de ${item.format.badge} in-place. Usa 'Usar copias' para guardarlo con la nueva fecha."
                                )
                            }
                        } else {
                            BatchItemResult(
                                item = item,
                                success = false,
                                message = "${item.format.badge} no soporta edición EXIF in-place. Usa 'Usar copias' para guardarlo con la nueva fecha."
                            )
                        }
                    } else {
                        val folderName = SettingsRepository.sanitizeFolderName(config.copyFolderName)
                        val outName = buildCopyDisplayName(
                            originalName = item.displayName,
                            kind = item.kind,
                            effectiveDateMillis = effectiveDate,
                            config = config,
                            sequenceIndex = sequenceIndex
                        )
                        saveAsNewMediaStoreCopy(
                            sourceFile = tempIn,
                            displayName = outName,
                            mimeType = item.mimeType,
                            kind = item.kind,
                            dateTakenMillis = effectiveDate,
                            folderName = folderName
                        )
                        val dir = if (item.kind == MediaKind.IMAGE) "Pictures" else "Movies"
                        BatchItemResult(
                            item = item,
                            success = true,
                            message = "Copia ${item.format.badge} guardada en $dir/$folderName ($outName)",
                            newDateMillis = targetDateMillis
                        )
                    }
                }

                else -> {
                    BatchItemResult(
                        item = item,
                        success = false,
                        message = "Formato ${item.format.badge} no soportado para edición de metadatos"
                    )
                }
            }
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            BatchItemResult(
                item = item,
                success = false,
                message = e.localizedMessage ?: "Error al procesar el archivo"
            )
        } finally {
            tempIn.delete()
            tempOut?.delete()
        }
    }

    private fun persistModifiedFile(
        item: MediaItem,
        modifiedFile: File,
        targetDateMillis: Long?,
        config: BatchEditConfig,
        sequenceIndex: Int = 0
    ): BatchItemResult {
        val effectiveDate = targetDateMillis ?: item.effectiveDateMillis
        return if (config.overwriteOriginals) {
            resolver.openOutputStream(item.uri, "wt")?.use { out ->
                modifiedFile.inputStream().use { input -> input.copyTo(out) }
            } ?: throw IllegalStateException("Sin permiso de escritura sobre el archivo original")

            if (!item.isFromSaf && targetDateMillis != null) {
                updateMediaStoreTimestamps(item.uri, targetDateMillis)
            }
            BatchItemResult(
                item = item,
                success = true,
                message = "Actualizado correctamente",
                newDateMillis = targetDateMillis
            )
        } else {
            val folderName = SettingsRepository.sanitizeFolderName(config.copyFolderName)
            val outName = buildCopyDisplayName(
                originalName = item.displayName,
                kind = item.kind,
                effectiveDateMillis = effectiveDate,
                config = config,
                sequenceIndex = sequenceIndex
            )
            saveAsNewMediaStoreCopy(
                sourceFile = modifiedFile,
                displayName = outName,
                mimeType = item.mimeType,
                kind = item.kind,
                dateTakenMillis = effectiveDate,
                folderName = folderName
            )
            val folder = if (item.kind == MediaKind.IMAGE) "Pictures/$folderName" else "Movies/$folderName"
            BatchItemResult(
                item = item,
                success = true,
                message = "Copia guardada en $folder ($outName)",
                newDateMillis = targetDateMillis
            )
        }
    }

    private fun buildCopyDisplayName(
        originalName: String,
        kind: MediaKind,
        effectiveDateMillis: Long,
        config: BatchEditConfig,
        sequenceIndex: Int = 0
    ): String {
        val prefix = SettingsRepository.sanitizeFilePrefix(config.copyFilePrefix)
        return if (config.renameCopiesByDate) {
            dev.japt.framedate.domain.FilenameTemplateFormatter.format(
                pattern = config.renameTemplate.pattern,
                originalName = originalName,
                kind = kind,
                epochMillis = effectiveDateMillis,
                sequenceIndex = sequenceIndex,
                zoneId = config.zoneId,
                prefix = prefix
            )
        } else {
            "$prefix$originalName"
        }
    }

    private fun saveAsNewMediaStoreCopy(
        sourceFile: File,
        displayName: String,
        mimeType: String,
        kind: MediaKind,
        dateTakenMillis: Long,
        folderName: String = "FrameDate"
    ) {
        val collection = if (kind == MediaKind.IMAGE) {
            MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        } else {
            MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        }
        val relativePath = if (kind == MediaKind.IMAGE) {
            "${Environment.DIRECTORY_PICTURES}/$folderName"
        } else {
            "${Environment.DIRECTORY_MOVIES}/$folderName"
        }

        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, displayName)
            put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
            put(MediaStore.MediaColumns.RELATIVE_PATH, relativePath)
            put(MediaStore.MediaColumns.DATE_TAKEN, dateTakenMillis)
            put(MediaStore.MediaColumns.DATE_MODIFIED, dateTakenMillis / 1000L)
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }

        val newUri = resolver.insert(collection, values)
            ?: throw IllegalStateException("No se pudo crear la copia en MediaStore")

        try {
            resolver.openOutputStream(newUri)?.use { out ->
                sourceFile.inputStream().use { input -> input.copyTo(out) }
            } ?: throw IllegalStateException("No se pudo abrir stream de salida para la copia")

            val doneValues = ContentValues().apply {
                put(MediaStore.MediaColumns.IS_PENDING, 0)
                put(MediaStore.MediaColumns.DATE_TAKEN, dateTakenMillis)
                put(MediaStore.MediaColumns.DATE_MODIFIED, dateTakenMillis / 1000L)
            }
            resolver.update(newUri, doneValues, null, null)
        } catch (e: Exception) {
            resolver.delete(newUri, null, null)
            throw e
        }
    }

    private fun updateMediaStoreTimestamps(uri: Uri, targetDateMillis: Long): Boolean {
        return runCatching {
            // On Android 11+, DATE_MODIFIED is read-only in MediaStore.update() and causes
            // MediaProvider to reject or ignore the entire ContentValues batch if included.
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DATE_TAKEN, targetDateMillis)
            }
            val updatedRows = resolver.update(uri, values, null, null)
            if (updatedRows <= 0) return@runCatching false

            // Verify MediaStore actually persisted DATE_TAKEN
            resolver.query(
                uri,
                arrayOf(MediaStore.MediaColumns.DATE_TAKEN),
                null,
                null,
                null
            )?.use { c ->
                if (c.moveToFirst()) {
                    val stored = c.getLong(0)
                    kotlin.math.abs(stored - targetDateMillis) < 2_000L
                } else {
                    false
                }
            } ?: false
        }.getOrDefault(false)
    }

    private fun copyUriToTempFile(item: MediaItem): File? {
        val requiredBytes = if (item.sizeBytes > 0L) item.sizeBytes + 32L * 1024L * 1024L else 32L * 1024L * 1024L
        if (context.cacheDir.usableSpace < requiredBytes) {
            throw IllegalStateException("Espacio insuficiente en caché para procesar ${item.displayName}")
        }

        val readUri = if (!item.isFromSaf && hasMediaLocationPermission()) {
            runCatching { MediaStore.setRequireOriginal(item.uri) }.getOrElse { item.uri }
        } else {
            item.uri
        }

        val ext = item.displayName.substringAfterLast('.', "tmp")
        val temp = File(context.cacheDir, "ms_${System.nanoTime()}.$ext")
        return runCatching {
            resolver.openInputStream(readUri)?.use { input ->
                FileOutputStream(temp).use { output -> input.copyTo(output) }
            } ?: return null
            temp
        }.getOrElse {
            temp.delete()
            null
        }
    }

    private fun hasMediaLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_MEDIA_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun guessMimeFromName(name: String): String {
        val lower = name.lowercase()
        return when {
            lower.endsWith(".jpg") || lower.endsWith(".jpeg") -> "image/jpeg"
            lower.endsWith(".png") -> "image/png"
            lower.endsWith(".webp") -> "image/webp"
            lower.endsWith(".dng") -> "image/x-adobe-dng"
            lower.endsWith(".heic") || lower.endsWith(".heif") -> "image/heic"
            lower.endsWith(".avif") -> "image/avif"
            lower.endsWith(".gif") -> "image/gif"
            lower.endsWith(".bmp") -> "image/bmp"
            lower.endsWith(".tif") || lower.endsWith(".tiff") -> "image/tiff"
            lower.endsWith(".mov") -> "video/quicktime"
            lower.endsWith(".3gp") || lower.endsWith(".3gpp") -> "video/3gpp"
            lower.endsWith(".mp4") || lower.endsWith(".m4v") -> "video/mp4"
            lower.endsWith(".mkv") -> "video/x-matroska"
            lower.endsWith(".webm") -> "video/webm"
            lower.endsWith(".avi") -> "video/x-msvideo"
            else -> "application/octet-stream"
        }
    }

    private fun replaceExtension(name: String, newExt: String): String {
        val base = name.substringBeforeLast('.', name)
        return "$base.$newExt"
    }

    private fun prefixCopyName(name: String): String {
        return "fixed_$name"
    }
}

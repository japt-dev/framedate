package com.japt.metashift.data.metadata

import com.japt.metashift.domain.CoordinateParser
import com.japt.metashift.domain.GeoPoint
import com.japt.metashift.domain.model.GpsEditMode
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.charset.StandardCharsets

data class Mp4Metadata(
    val creationTimeMillis: Long? = null,
    val location: GeoPoint? = null,
    val description: String? = null
)

/**
 * Pure Kotlin ISO BMFF (MP4 / QuickTime MOV) metadata reader and editor.
 * Updates mvhd, tkhd, and mdhd creation/modification timestamps in-place,
 * and supports reading/writing QuickTime GPS (©xyz) and description (©cmt/©nam)
 * inside moov/udta with automatic stco/co64 chunk offset adjustment when moov precedes mdat.
 */
object Mp4MetadataEditor {

    // Seconds between 1904-01-01T00:00:00Z (QuickTime/MP4 epoch) and 1970-01-01T00:00:00Z (Unix epoch)
    const val MAC_EPOCH_OFFSET_SECONDS: Long = 2_082_844_800L

    private const val BOX_MOOV = "moov"
    private const val BOX_MDAT = "mdat"
    private const val BOX_MVHD = "mvhd"
    private const val BOX_TRAK = "trak"
    private const val BOX_TKHD = "tkhd"
    private const val BOX_MDIA = "mdia"
    private const val BOX_MDHD = "mdhd"
    private const val BOX_UDTA = "udta"
    private const val BOX_META = "meta"
    private const val BOX_ILST = "ilst"
    private const val BOX_STCO = "stco"
    private const val BOX_CO64 = "co64"

    private val TYPE_XYZ = byteArrayOf(0xA9.toByte(), 'x'.code.toByte(), 'y'.code.toByte(), 'z'.code.toByte())
    private val TYPE_CMT = byteArrayOf(0xA9.toByte(), 'c'.code.toByte(), 'm'.code.toByte(), 't'.code.toByte())
    private val TYPE_NAM = byteArrayOf(0xA9.toByte(), 'n'.code.toByte(), 'a'.code.toByte(), 'm'.code.toByte())

    private data class BoxHeader(
        val offset: Long,
        val size: Long,
        val headerSize: Int,
        val typeBytes: ByteArray
    ) {
        val type: String
            get() = String(typeBytes, StandardCharsets.ISO_8859_1)

        val contentStart: Long
            get() = offset + headerSize

        val end: Long
            get() = offset + size
    }

    fun readMetadata(file: File): Mp4Metadata {
        if (!file.exists() || file.length() < 8) return Mp4Metadata()
        RandomAccessFile(file, "r").use { raf ->
            val topBoxes = listBoxes(raf, 0L, raf.length())
            val moov = topBoxes.firstOrNull { it.type == BOX_MOOV } ?: return Mp4Metadata()
            val moovChildren = listBoxes(raf, moov.contentStart, moov.end)

            var creationMillis: Long? = null
            var location: GeoPoint? = null
            var description: String? = null

            moovChildren.firstOrNull { it.type == BOX_MVHD }?.let { mvhd ->
                creationMillis = readTimestampFromHeaderBox(raf, mvhd)
            }

            moovChildren.firstOrNull { it.type == BOX_UDTA }?.let { udta ->
                val udtaBytes = readSlice(raf, udta.contentStart, (udta.end - udta.contentStart).toInt())
                location = extractXyzLocation(udtaBytes)
                description = extractDescriptionFromUdta(udtaBytes)
            }

            return Mp4Metadata(
                creationTimeMillis = creationMillis,
                location = location,
                description = description
            )
        }
    }

    fun writeMetadata(
        file: File,
        newEpochMillis: Long?,
        gpsMode: GpsEditMode = GpsEditMode.UNCHANGED,
        latitude: Double? = null,
        longitude: Double? = null,
        editDescription: Boolean = false,
        description: String? = null
    ) {
        val needsUdtaRewrite = gpsMode != GpsEditMode.UNCHANGED || editDescription

        // Fast & completely safe in-place timestamp update when udta doesn't need size changes
        if (newEpochMillis != null && !needsUdtaRewrite) {
            updateTimestampsInPlace(file, newEpochMillis)
            return
        }

        // Full moov rewrite when udta changes size (GPS or description)
        RandomAccessFile(file, "r").use { raf ->
            val fileLength = raf.length()
            val topBoxes = listBoxes(raf, 0L, fileLength)
            val moov = topBoxes.firstOrNull { it.type == BOX_MOOV }
                ?: throw IllegalArgumentException("No se encontró el átomo 'moov' en el video")
            val mdat = topBoxes.firstOrNull { it.type == BOX_MDAT }

            val moovPayload = readSlice(raf, moov.contentStart, (moov.end - moov.contentStart).toInt())
            val updatedPayload = rewriteMoovPayload(
                moovPayload = moovPayload,
                newEpochMillis = newEpochMillis,
                gpsMode = gpsMode,
                latitude = latitude,
                longitude = longitude,
                editDescription = editDescription,
                description = description
            )

            val newMoovBox = buildBox(BOX_MOOV.toByteArray(StandardCharsets.ISO_8859_1), updatedPayload)
            val delta = newMoovBox.size.toLong() - moov.size

            // If moov appears before mdat and its size changed, adjust stco/co64 offsets inside moov
            if (delta != 0L && mdat != null && moov.offset < mdat.offset) {
                adjustChunkOffsetsInBuffer(newMoovBox, 8, newMoovBox.size, delta)
            }

            val tempFile = File(file.parentFile, "${file.name}.tmp_${System.nanoTime()}")
            try {
                FileOutputStream(tempFile).use { out ->
                    // Copy bytes before moov
                    copyRange(raf, 0L, moov.offset, out)
                    // Write updated moov
                    out.write(newMoovBox)
                    // Copy bytes after moov
                    copyRange(raf, moov.end, fileLength - moov.end, out)
                }
                // Copy temp back into original file
                tempFile.inputStream().use { input ->
                    FileOutputStream(file, false).use { output ->
                        input.copyTo(output)
                    }
                }
            } finally {
                tempFile.delete()
            }
        }
    }

    private fun updateTimestampsInPlace(file: File, newEpochMillis: Long) {
        val macSeconds = (newEpochMillis / 1000L + MAC_EPOCH_OFFSET_SECONDS).coerceAtLeast(0L)
        RandomAccessFile(file, "rw").use { raf ->
            val topBoxes = listBoxes(raf, 0L, raf.length())
            val moov = topBoxes.firstOrNull { it.type == BOX_MOOV }
                ?: throw IllegalArgumentException("No se encontró el átomo 'moov' en el video")
            val moovChildren = listBoxes(raf, moov.contentStart, moov.end)

            for (child in moovChildren) {
                when (child.type) {
                    BOX_MVHD -> writeTimestampToHeaderBox(raf, child, macSeconds)
                    BOX_TRAK -> {
                        val trakChildren = listBoxes(raf, child.contentStart, child.end)
                        for (tChild in trakChildren) {
                            when (tChild.type) {
                                BOX_TKHD -> writeTimestampToHeaderBox(raf, tChild, macSeconds)
                                BOX_MDIA -> {
                                    val mdiaChildren = listBoxes(raf, tChild.contentStart, tChild.end)
                                    mdiaChildren.firstOrNull { it.type == BOX_MDHD }?.let { mdhd ->
                                        writeTimestampToHeaderBox(raf, mdhd, macSeconds)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun readTimestampFromHeaderBox(raf: RandomAccessFile, box: BoxHeader): Long? {
        if (box.size < box.headerSize + 12) return null
        raf.seek(box.contentStart)
        val version = raf.readUnsignedByte()
        raf.skipBytes(3) // flags
        val macSeconds = if (version == 1) {
            if (box.size < box.headerSize + 20) return null
            raf.readLong()
        } else {
            raf.readInt().toLong() and 0xFFFFFFFFL
        }
        if (macSeconds == 0L) return null
        val unixSeconds = macSeconds - MAC_EPOCH_OFFSET_SECONDS
        return if (unixSeconds > 0L) unixSeconds * 1000L else null
    }

    private fun writeTimestampToHeaderBox(raf: RandomAccessFile, box: BoxHeader, macSeconds: Long) {
        if (box.size < box.headerSize + 12) return
        raf.seek(box.contentStart)
        val version = raf.readUnsignedByte()
        raf.seek(box.contentStart + 4) // skip version (1) + flags (3)
        if (version == 1) {
            if (box.size < box.headerSize + 20) return
            raf.writeLong(macSeconds) // creation_time
            raf.writeLong(macSeconds) // modification_time
        } else {
            val sec32 = macSeconds.coerceIn(0L, 0xFFFFFFFFL).toInt()
            raf.writeInt(sec32) // creation_time
            raf.writeInt(sec32) // modification_time
        }
    }

    private fun rewriteMoovPayload(
        moovPayload: ByteArray,
        newEpochMillis: Long?,
        gpsMode: GpsEditMode,
        latitude: Double?,
        longitude: Double?,
        editDescription: Boolean,
        description: String?
    ): ByteArray {
        val children = parseBufferBoxes(moovPayload, 0, moovPayload.size)
        val out = ByteArrayOutputStream()
        var existingUdtaPayload: ByteArray? = null

        val macSeconds = newEpochMillis?.let { (it / 1000L + MAC_EPOCH_OFFSET_SECONDS).coerceAtLeast(0L) }

        for (child in children) {
            val boxBytes = moovPayload.copyOfRange(child.offset.toInt(), child.end.toInt())
            when (child.type) {
                BOX_UDTA -> {
                    existingUdtaPayload = moovPayload.copyOfRange(child.contentStart.toInt(), child.end.toInt())
                }
                BOX_MVHD -> {
                    if (macSeconds != null) {
                        patchHeaderBoxInMemory(boxBytes, child.headerSize, macSeconds)
                    }
                    out.write(boxBytes)
                }
                BOX_TRAK -> {
                    if (macSeconds != null) {
                        patchTrakTimestampsInMemory(boxBytes, child.headerSize, macSeconds)
                    }
                    out.write(boxBytes)
                }
                else -> out.write(boxBytes)
            }
        }

        val newUdtaPayload = buildUpdatedUdtaPayload(
            existingUdtaPayload = existingUdtaPayload,
            gpsMode = gpsMode,
            latitude = latitude,
            longitude = longitude,
            editDescription = editDescription,
            description = description
        )
        if (newUdtaPayload.isNotEmpty()) {
            out.write(buildBox(BOX_UDTA.toByteArray(StandardCharsets.ISO_8859_1), newUdtaPayload))
        }
        return out.toByteArray()
    }

    private fun buildUpdatedUdtaPayload(
        existingUdtaPayload: ByteArray?,
        gpsMode: GpsEditMode,
        latitude: Double?,
        longitude: Double?,
        editDescription: Boolean,
        description: String?
    ): ByteArray {
        val out = ByteArrayOutputStream()
        if (existingUdtaPayload != null) {
            val children = parseBufferBoxes(existingUdtaPayload, 0, existingUdtaPayload.size)
            for (child in children) {
                val isXyz = child.typeBytes.contentEquals(TYPE_XYZ)
                val isMeta = child.type == BOX_META
                if (isXyz && gpsMode != GpsEditMode.UNCHANGED) continue
                if (isMeta && editDescription) continue
                out.write(existingUdtaPayload, child.offset.toInt(), (child.end - child.offset).toInt())
            }
        }

        if (gpsMode == GpsEditMode.SET && latitude != null && longitude != null) {
            val iso6709 = CoordinateParser.toIso6709(latitude, longitude).toByteArray(StandardCharsets.UTF_8)
            val xyzPayload = ByteBuffer.allocate(4 + iso6709.size).order(ByteOrder.BIG_ENDIAN).apply {
                putShort(iso6709.size.toShort())
                putShort(0x15C7.toShort()) // QuickTime 'und' / English language code
                put(iso6709)
            }.array()
            out.write(buildBox(TYPE_XYZ, xyzPayload))
        }

        if (editDescription && !description.isNullOrBlank()) {
            out.write(buildMetaDescriptionBox(description))
        }

        return out.toByteArray()
    }

    private fun buildMetaDescriptionBox(description: String): ByteArray {
        val textBytes = description.toByteArray(StandardCharsets.UTF_8)

        // hdlr box (33 bytes total)
        val hdlrPayload = ByteBuffer.allocate(25).order(ByteOrder.BIG_ENDIAN).apply {
            putInt(0) // version + flags
            putInt(0) // pre_defined
            put("mdir".toByteArray(StandardCharsets.ISO_8859_1))
            put("appl".toByteArray(StandardCharsets.ISO_8859_1))
            putInt(0)
            putInt(0)
            put(0) // empty name
        }.array()
        val hdlrBox = buildBox("hdlr".toByteArray(StandardCharsets.ISO_8859_1), hdlrPayload)

        // data atom: type=1 (UTF-8), locale=0, value=textBytes
        val dataPayload = ByteBuffer.allocate(8 + textBytes.size).order(ByteOrder.BIG_ENDIAN).apply {
            putInt(1)
            putInt(0)
            put(textBytes)
        }.array()
        val dataBox = buildBox("data".toByteArray(StandardCharsets.ISO_8859_1), dataPayload)

        val cmtBox = buildBox(TYPE_CMT, dataBox)
        val namBox = buildBox(TYPE_NAM, dataBox)

        val ilstPayload = ByteArrayOutputStream().apply {
            write(namBox)
            write(cmtBox)
        }.toByteArray()
        val ilstBox = buildBox(BOX_ILST.toByteArray(StandardCharsets.ISO_8859_1), ilstPayload)

        // meta is a FullBox (4 zero bytes before children)
        val metaPayload = ByteArrayOutputStream().apply {
            write(ByteArray(4))
            write(hdlrBox)
            write(ilstBox)
        }.toByteArray()
        return buildBox(BOX_META.toByteArray(StandardCharsets.ISO_8859_1), metaPayload)
    }

    private fun extractXyzLocation(udtaPayload: ByteArray): GeoPoint? {
        val children = parseBufferBoxes(udtaPayload, 0, udtaPayload.size)
        val xyz = children.firstOrNull { it.typeBytes.contentEquals(TYPE_XYZ) } ?: return null
        val start = xyz.contentStart.toInt()
        val end = xyz.end.toInt()
        if (end - start <= 4) return null
        val strLen = ((udtaPayload[start].toInt() and 0xFF) shl 8) or (udtaPayload[start + 1].toInt() and 0xFF)
        val textStart = start + 4
        val textEnd = (textStart + strLen).coerceAtMost(end)
        if (textEnd <= textStart) return null
        val iso = String(udtaPayload, textStart, textEnd - textStart, StandardCharsets.UTF_8)
        return CoordinateParser.parse(iso)
    }

    private fun extractDescriptionFromUdta(udtaPayload: ByteArray): String? {
        val children = parseBufferBoxes(udtaPayload, 0, udtaPayload.size)
        val meta = children.firstOrNull { it.type == BOX_META } ?: return null
        val metaStart = meta.contentStart.toInt() + 4 // FullBox version + flags
        val metaEnd = meta.end.toInt()
        if (metaStart >= metaEnd) return null

        val metaChildren = parseBufferBoxes(udtaPayload, metaStart, metaEnd)
        val ilst = metaChildren.firstOrNull { it.type == BOX_ILST } ?: return null
        val ilstChildren = parseBufferBoxes(udtaPayload, ilst.contentStart.toInt(), ilst.end.toInt())

        val target = ilstChildren.firstOrNull {
            it.typeBytes.contentEquals(TYPE_CMT) || it.typeBytes.contentEquals(TYPE_NAM)
        } ?: return null

        val targetChildren = parseBufferBoxes(udtaPayload, target.contentStart.toInt(), target.end.toInt())
        val data = targetChildren.firstOrNull { it.type == "data" } ?: return null
        val textStart = data.contentStart.toInt() + 8
        val textEnd = data.end.toInt()
        if (textStart >= textEnd) return null
        return String(udtaPayload, textStart, textEnd - textStart, StandardCharsets.UTF_8)
    }

    private fun patchTrakTimestampsInMemory(trakBytes: ByteArray, headerSize: Int, macSeconds: Long) {
        val children = parseBufferBoxes(trakBytes, headerSize, trakBytes.size)
        for (child in children) {
            when (child.type) {
                BOX_TKHD -> patchHeaderBoxInMemory(trakBytes, child.offset.toInt() + child.headerSize, macSeconds)
                BOX_MDIA -> {
                    val mdiaChildren = parseBufferBoxes(trakBytes, child.contentStart.toInt(), child.end.toInt())
                    mdiaChildren.firstOrNull { it.type == BOX_MDHD }?.let { mdhd ->
                        patchHeaderBoxInMemory(trakBytes, mdhd.offset.toInt() + mdhd.headerSize, macSeconds)
                    }
                }
            }
        }
    }

    private fun patchHeaderBoxInMemory(buffer: ByteArray, contentStart: Int, macSeconds: Long) {
        if (contentStart + 12 > buffer.size) return
        val version = buffer[contentStart].toInt() and 0xFF
        val bb = ByteBuffer.wrap(buffer).order(ByteOrder.BIG_ENDIAN)
        if (version == 1) {
            if (contentStart + 20 > buffer.size) return
            bb.putLong(contentStart + 4, macSeconds)
            bb.putLong(contentStart + 12, macSeconds)
        } else {
            val sec32 = macSeconds.coerceIn(0L, 0xFFFFFFFFL).toInt()
            bb.putInt(contentStart + 4, sec32)
            bb.putInt(contentStart + 8, sec32)
        }
    }

    private fun adjustChunkOffsetsInBuffer(buffer: ByteArray, start: Int, end: Int, delta: Long) {
        val containerTypes = setOf(BOX_MOOV, BOX_TRAK, BOX_MDIA, "minf", "stbl", "edts")
        val boxes = parseBufferBoxes(buffer, start, end)
        val bb = ByteBuffer.wrap(buffer).order(ByteOrder.BIG_ENDIAN)

        for (box in boxes) {
            val cs = box.contentStart.toInt()
            val be = box.end.toInt()
            when (box.type) {
                BOX_STCO -> {
                    if (cs + 8 <= be) {
                        val count = bb.getInt(cs + 4)
                        var pos = cs + 8
                        for (i in 0 until count) {
                            if (pos + 4 > be) break
                            val oldVal = bb.getInt(pos).toLong() and 0xFFFFFFFFL
                            val newVal = (oldVal + delta).coerceAtLeast(0L)
                            bb.putInt(pos, newVal.toInt())
                            pos += 4
                        }
                    }
                }
                BOX_CO64 -> {
                    if (cs + 8 <= be) {
                        val count = bb.getInt(cs + 4)
                        var pos = cs + 8
                        for (i in 0 until count) {
                            if (pos + 8 > be) break
                            val oldVal = bb.getLong(pos)
                            bb.putLong(pos, (oldVal + delta).coerceAtLeast(0L))
                            pos += 8
                        }
                    }
                }
                in containerTypes -> adjustChunkOffsetsInBuffer(buffer, cs, be, delta)
            }
        }
    }

    private fun buildBox(typeBytes: ByteArray, payload: ByteArray): ByteArray {
        val totalSize = 8 + payload.size
        return ByteBuffer.allocate(totalSize).order(ByteOrder.BIG_ENDIAN).apply {
            putInt(totalSize)
            put(typeBytes, 0, 4)
            put(payload)
        }.array()
    }

    private fun listBoxes(raf: RandomAccessFile, start: Long, end: Long): List<BoxHeader> {
        val boxes = mutableListOf<BoxHeader>()
        var pos = start
        val headerBuf = ByteArray(8)
        while (pos + 8 <= end) {
            raf.seek(pos)
            if (raf.read(headerBuf) != 8) break
            val bb = ByteBuffer.wrap(headerBuf).order(ByteOrder.BIG_ENDIAN)
            val size32 = bb.getInt(0).toLong() and 0xFFFFFFFFL
            val typeBytes = headerBuf.copyOfRange(4, 8)
            val (boxSize, headerSize) = when (size32) {
                0L -> (end - pos) to 8
                1L -> {
                    if (pos + 16 > end) break
                    val largeSize = raf.readLong()
                    largeSize to 16
                }
                else -> size32 to 8
            }
            if (boxSize < headerSize || pos + boxSize > end) break
            boxes.add(BoxHeader(pos, boxSize, headerSize, typeBytes))
            pos += boxSize
        }
        return boxes
    }

    private fun parseBufferBoxes(buffer: ByteArray, start: Int, end: Int): List<BoxHeader> {
        val boxes = mutableListOf<BoxHeader>()
        val bb = ByteBuffer.wrap(buffer).order(ByteOrder.BIG_ENDIAN)
        var pos = start
        while (pos + 8 <= end) {
            val size32 = bb.getInt(pos).toLong() and 0xFFFFFFFFL
            val typeBytes = buffer.copyOfRange(pos + 4, pos + 8)
            val (boxSize, headerSize) = when (size32) {
                0L -> (end - pos).toLong() to 8
                1L -> {
                    if (pos + 16 > end) break
                    bb.getLong(pos + 8) to 16
                }
                else -> size32 to 8
            }
            if (boxSize < headerSize || pos + boxSize > end) break
            boxes.add(BoxHeader(pos.toLong(), boxSize, headerSize, typeBytes))
            pos += boxSize.toInt()
        }
        return boxes
    }

    private fun readSlice(raf: RandomAccessFile, offset: Long, length: Int): ByteArray {
        val bytes = ByteArray(length)
        raf.seek(offset)
        raf.readFully(bytes)
        return bytes
    }

    private fun copyRange(raf: RandomAccessFile, offset: Long, length: Long, out: FileOutputStream) {
        if (length <= 0L) return
        raf.seek(offset)
        val buffer = ByteArray(64 * 1024)
        var remaining = length
        while (remaining > 0L) {
            val toRead = minOf(buffer.size.toLong(), remaining).toInt()
            val read = raf.read(buffer, 0, toRead)
            if (read <= 0) break
            out.write(buffer, 0, read)
            remaining -= read
        }
    }
}

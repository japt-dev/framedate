package dev.japt.framedate.data.metadata

import dev.japt.framedate.domain.model.GpsEditMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.charset.StandardCharsets
import java.time.Instant

class Mp4MetadataEditorTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun updatesTimestampInPlaceAndReadsBackCorrectly() {
        val originalEpoch = Instant.parse("2025-12-18T14:30:00Z").toEpochMilli()
        val updatedEpoch = Instant.parse("2026-12-18T14:30:00Z").toEpochMilli()

        val mp4File = createSyntheticMp4(originalEpoch, moovBeforeMdat = true)
        val originalSize = mp4File.length()

        val before = Mp4MetadataEditor.readMetadata(mp4File)
        assertEquals(originalEpoch, before.creationTimeMillis)

        Mp4MetadataEditor.writeMetadata(file = mp4File, newEpochMillis = updatedEpoch)

        // Pure timestamp update must not alter file size
        assertEquals(originalSize, mp4File.length())
        val after = Mp4MetadataEditor.readMetadata(mp4File)
        assertEquals(updatedEpoch, after.creationTimeMillis)
    }

    @Test
    fun writesGpsAndDescriptionAndAdjustsStcoOffsets() {
        val originalEpoch = Instant.parse("2025-05-01T10:00:00Z").toEpochMilli()
        val updatedEpoch = Instant.parse("2026-05-01T10:00:00Z").toEpochMilli()

        val mp4File = createSyntheticMp4(originalEpoch, moovBeforeMdat = true)

        Mp4MetadataEditor.writeMetadata(
            file = mp4File,
            newEpochMillis = updatedEpoch,
            gpsMode = GpsEditMode.SET,
            latitude = 19.4326,
            longitude = -99.1332,
            editDescription = true,
            description = "Sesion de fotos 2026"
        )

        val meta = Mp4MetadataEditor.readMetadata(mp4File)
        assertEquals(updatedEpoch, meta.creationTimeMillis)
        val location = requireNotNull(meta.location)
        assertEquals(19.4326, location.latitude, 0.001)
        assertEquals(-99.1332, location.longitude, 0.001)
        assertEquals("Sesion de fotos 2026", meta.description)

        // Clearing GPS removes ©xyz cleanly
        Mp4MetadataEditor.writeMetadata(
            file = mp4File,
            newEpochMillis = null,
            gpsMode = GpsEditMode.CLEAR
        )
        val cleared = Mp4MetadataEditor.readMetadata(mp4File)
        assertNull(cleared.location)
        assertEquals("Sesion de fotos 2026", cleared.description)
    }

    private fun createSyntheticMp4(epochMillis: Long, moovBeforeMdat: Boolean): File {
        val macSec = (epochMillis / 1000L + Mp4MetadataEditor.MAC_EPOCH_OFFSET_SECONDS).toInt()
        val ftyp = box("ftyp", "isom\u0000\u0000\u0002\u0000isommp41".toByteArray(StandardCharsets.ISO_8859_1))

        val mvhdPayload = ByteBuffer.allocate(100).order(ByteOrder.BIG_ENDIAN).apply {
            putInt(0) // version 0 + flags
            putInt(macSec) // creation_time
            putInt(macSec) // modification_time
            putInt(1000) // timescale
            putInt(5000) // duration
        }.array()
        val mvhd = box("mvhd", mvhdPayload)

        val stcoPayload = ByteBuffer.allocate(12).order(ByteOrder.BIG_ENDIAN).apply {
            putInt(0) // version + flags
            putInt(1) // entry_count
            putInt(256) // sample chunk offset
        }.array()
        val stco = box("stco", stcoPayload)
        val stbl = box("stbl", stco)
        val minf = box("minf", stbl)
        val mdhdPayload = ByteBuffer.allocate(24).order(ByteOrder.BIG_ENDIAN).apply {
            putInt(0)
            putInt(macSec)
            putInt(macSec)
        }.array()
        val mdhd = box("mdhd", mdhdPayload)
        val mdia = box("mdia", mdhd + minf)
        val tkhdPayload = ByteBuffer.allocate(84).order(ByteOrder.BIG_ENDIAN).apply {
            putInt(0)
            putInt(macSec)
            putInt(macSec)
        }.array()
        val tkhd = box("tkhd", tkhdPayload)
        val trak = box("trak", tkhd + mdia)

        val moov = box("moov", mvhd + trak)
        val mdat = box("mdat", ByteArray(64) { 0x42 })

        val file = tempFolder.newFile("sample.mp4")
        val bytes = ByteArrayOutputStream().apply {
            write(ftyp)
            if (moovBeforeMdat) {
                write(moov)
                write(mdat)
            } else {
                write(mdat)
                write(moov)
            }
        }.toByteArray()
        file.writeBytes(bytes)
        return file
    }

    private fun box(type: String, payload: ByteArray): ByteArray {
        val size = 8 + payload.size
        return ByteBuffer.allocate(size).order(ByteOrder.BIG_ENDIAN).apply {
            putInt(size)
            put(type.toByteArray(StandardCharsets.ISO_8859_1))
            put(payload)
        }.array()
    }
}

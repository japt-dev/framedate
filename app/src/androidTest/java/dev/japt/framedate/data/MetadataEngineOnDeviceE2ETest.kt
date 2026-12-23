package dev.japt.framedate.data

import android.graphics.Bitmap
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.japt.framedate.data.metadata.ImageMetadataEditor
import dev.japt.framedate.data.metadata.Mp4MetadataEditor
import dev.japt.framedate.domain.model.GpsEditMode
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.io.File
import java.io.FileOutputStream
import java.time.ZoneOffset
import java.time.ZonedDateTime

/**
 * Real on-device E2E integration tests for EXIF (ImageMetadataEditor) and
 * ISO BMFF (Mp4MetadataEditor) using isolated temp fixtures in cacheDir.
 */
@RunWith(AndroidJUnit4::class)
class MetadataEngineOnDeviceE2ETest {

    private lateinit var testDir: File

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        testDir = File(context.cacheDir, "e2e_metadata_${System.nanoTime()}").apply { mkdirs() }
    }

    @After
    fun tearDown() {
        testDir.deleteRecursively()
    }

    @Test
    fun jpeg_writeReadAndStripPrivacy_worksOnRealDevice() {
        val jpegFile = File(testDir, "fixture_photo.jpg")
        val bmp = Bitmap.createBitmap(32, 32, Bitmap.Config.ARGB_8888)
        FileOutputStream(jpegFile).use { out ->
            assertTrue(bmp.compress(Bitmap.CompressFormat.JPEG, 95, out))
        }
        bmp.recycle()

        val targetEpoch = ZonedDateTime.of(2025, 6, 15, 14, 30, 0, 0, ZoneOffset.of("-06:00"))
            .toInstant()
            .toEpochMilli()

        ImageMetadataEditor.writeMetadata(
            file = jpegFile,
            newEpochMillis = targetEpoch,
            zoneId = ZoneOffset.of("-06:00"),
            gpsMode = GpsEditMode.SET,
            latitude = 19.4326,
            longitude = -99.1332,
            editDescription = true,
            description = "FrameDate E2E Fixture",
            stripPrivacyMetadata = false,
            editAuthor = true,
            artist = "JAPT",
            copyright = "MIT",
            customTimezoneOffset = "-06:00"
        )

        val readBack = ImageMetadataEditor.readMetadata(jpegFile, ZoneOffset.of("-06:00"))
        assertEquals(targetEpoch, readBack.dateTakenMillis)
        assertEquals("-06:00", readBack.offsetTime)
        assertNotNull(readBack.location)
        assertEquals(19.4326, requireNotNull(readBack.location).latitude, 0.001)
        assertEquals(-99.1332, requireNotNull(readBack.location).longitude, 0.001)
        assertEquals("FrameDate E2E Fixture", readBack.description)
        assertEquals("JAPT", readBack.artist)
        assertEquals("MIT", readBack.copyright)

        // Strip privacy metadata while preserving the corrected date
        ImageMetadataEditor.writeMetadata(
            file = jpegFile,
            newEpochMillis = targetEpoch,
            zoneId = ZoneOffset.of("-06:00"),
            gpsMode = GpsEditMode.UNCHANGED,
            latitude = null,
            longitude = null,
            editDescription = false,
            description = null,
            stripPrivacyMetadata = true
        )

        val stripped = ImageMetadataEditor.readMetadata(jpegFile, ZoneOffset.of("-06:00"))
        assertEquals(targetEpoch, stripped.dateTakenMillis)
        assertNull(stripped.location)
        assertNull(stripped.artist)
        assertNull(stripped.copyright)
    }

    @Test
    fun mp4_patchCreationTimeAndLocation_worksOnRealDevice() {
        val mp4File = File(testDir, "fixture_video.mp4")
        val initialEpoch = ZonedDateTime.of(2024, 1, 10, 8, 0, 0, 0, ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
        val updatedEpoch = ZonedDateTime.of(2026, 12, 23, 18, 45, 0, 0, ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()

        mp4File.writeBytes(buildMinimalMp4(initialEpoch))

        Mp4MetadataEditor.writeMetadata(
            file = mp4File,
            newEpochMillis = updatedEpoch,
            gpsMode = GpsEditMode.SET,
            latitude = 32.5149,
            longitude = -117.0382,
            editDescription = true,
            description = "FrameDate MP4 E2E"
        )

        val meta = Mp4MetadataEditor.readMetadata(mp4File)
        assertEquals(updatedEpoch, meta.creationTimeMillis)
        val location = requireNotNull(meta.location)
        assertEquals(32.5149, location.latitude, 0.001)
        assertEquals(-117.0382, location.longitude, 0.001)
        assertEquals("FrameDate MP4 E2E", meta.description)
    }

    private fun buildMinimalMp4(creationEpochMillis: Long): ByteArray {
        val mp4Time = ((creationEpochMillis / 1000L) + 2_082_844_800L).toInt()
        val mvhdBody = ByteArrayOutputStream().apply {
            DataOutputStream(this).use { d ->
                d.writeInt(0) // version 0 + flags
                d.writeInt(mp4Time) // creation_time
                d.writeInt(mp4Time) // modification_time
                d.writeInt(1000) // timescale
                d.writeInt(5000) // duration
                d.write(ByteArray(80))
            }
        }.toByteArray()

        val mvhdBox = box("mvhd", mvhdBody)
        val moovBox = box("moov", mvhdBox)
        val ftypBox = box("ftyp", "isom\u0000\u0000\u0200isommp41".toByteArray(Charsets.ISO_8859_1))
        return ftypBox + moovBox
    }

    private fun box(type: String, payload: ByteArray): ByteArray {
        val out = ByteArrayOutputStream()
        DataOutputStream(out).use { d ->
            d.writeInt(8 + payload.size)
            d.write(type.toByteArray(Charsets.ISO_8859_1))
            d.write(payload)
        }
        return out.toByteArray()
    }
}

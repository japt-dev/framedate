package dev.japt.framedate.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MediaFormatTest {

    @Test
    fun `JPEG format detection and capabilities`() {
        assertEquals(MediaFormat.JPEG, MediaFormat.fromMimeAndName("image/jpeg", "photo.jpg"))
        assertEquals(MediaFormat.JPEG, MediaFormat.fromMimeAndName(null, "PHOTO.JPEG"))
        assertEquals("JPG", MediaFormat.JPEG.badge)
        assertTrue(MediaFormat.JPEG.supportsInPlaceExif)
        assertFalse(MediaFormat.JPEG.isIsoBmffVideo)
    }

    @Test
    fun `PNG format detection and capabilities`() {
        assertEquals(MediaFormat.PNG, MediaFormat.fromMimeAndName("image/png", "shot.png"))
        assertEquals(MediaFormat.PNG, MediaFormat.fromMimeAndName(null, "SCREEN.PNG"))
        assertEquals("PNG", MediaFormat.PNG.badge)
        assertTrue(MediaFormat.PNG.supportsInPlaceExif)
    }

    @Test
    fun `WEBP format detection and capabilities`() {
        assertEquals(MediaFormat.WEBP, MediaFormat.fromMimeAndName("image/webp", "sticker.webp"))
        assertEquals(MediaFormat.WEBP, MediaFormat.fromMimeAndName(null, "img.WEBP"))
        assertEquals("WEBP", MediaFormat.WEBP.badge)
        assertTrue(MediaFormat.WEBP.supportsInPlaceExif)
    }

    @Test
    fun `DNG RAW format detection and in-place EXIF capability`() {
        assertEquals(MediaFormat.DNG, MediaFormat.fromMimeAndName("image/x-adobe-dng", "RAW_001.dng"))
        assertEquals(MediaFormat.DNG, MediaFormat.fromMimeAndName(null, "ExpertRAW.DNG"))
        assertEquals("DNG", MediaFormat.DNG.badge)
        assertTrue(MediaFormat.DNG.supportsInPlaceExif)
    }

    @Test
    fun `HEIC and HEIF format detection`() {
        assertEquals(MediaFormat.HEIC, MediaFormat.fromMimeAndName("image/heic", "IMG_001.heic"))
        assertEquals(MediaFormat.HEIC, MediaFormat.fromMimeAndName("image/heif", "IMG_001.heif"))
        assertEquals("HEIC", MediaFormat.HEIC.badge)
        assertFalse(MediaFormat.HEIC.supportsInPlaceExif)
    }

    @Test
    fun `AVIF format detection`() {
        assertEquals(MediaFormat.AVIF, MediaFormat.fromMimeAndName("image/avif", "photo.avif"))
        assertEquals(MediaFormat.AVIF, MediaFormat.fromMimeAndName(null, "PHOTO.AVIF"))
        assertEquals("AVIF", MediaFormat.AVIF.badge)
        assertFalse(MediaFormat.AVIF.supportsInPlaceExif)
    }

    @Test
    fun `GIF format detection`() {
        assertEquals(MediaFormat.GIF, MediaFormat.fromMimeAndName("image/gif", "20261210_190334_exported.gif"))
        assertEquals(MediaFormat.GIF, MediaFormat.fromMimeAndName(null, "anim.GIF"))
        assertEquals("GIF", MediaFormat.GIF.badge)
        assertFalse(MediaFormat.GIF.supportsInPlaceExif)
    }

    @Test
    fun `BMP and TIFF format detection`() {
        assertEquals(MediaFormat.BMP, MediaFormat.fromMimeAndName("image/bmp", "scan.bmp"))
        assertEquals("BMP", MediaFormat.BMP.badge)
        assertFalse(MediaFormat.BMP.supportsInPlaceExif)

        assertEquals(MediaFormat.TIFF, MediaFormat.fromMimeAndName("image/tiff", "doc.tif"))
        assertEquals(MediaFormat.TIFF, MediaFormat.fromMimeAndName(null, "doc.tiff"))
        assertEquals("TIFF", MediaFormat.TIFF.badge)
        assertFalse(MediaFormat.TIFF.supportsInPlaceExif)
    }

    @Test
    fun `MP4 and M4V ISO BMFF video format detection`() {
        assertEquals(MediaFormat.MP4, MediaFormat.fromMimeAndName("video/mp4", "VID_001.mp4"))
        assertEquals(MediaFormat.MP4, MediaFormat.fromMimeAndName(null, "clip.m4v"))
        assertEquals("MP4", MediaFormat.MP4.badge)
        assertTrue(MediaFormat.MP4.isIsoBmffVideo)
    }

    @Test
    fun `MOV QuickTime ISO BMFF video format detection`() {
        assertEquals(MediaFormat.MOV, MediaFormat.fromMimeAndName("video/quicktime", "IMG_001.MOV"))
        assertEquals("MOV", MediaFormat.MOV.badge)
        assertTrue(MediaFormat.MOV.isIsoBmffVideo)
    }

    @Test
    fun `3GP ISO BMFF video format detection`() {
        assertEquals(MediaFormat.THREE_GP, MediaFormat.fromMimeAndName("video/3gpp", "old.3gp"))
        assertEquals(MediaFormat.THREE_GP, MediaFormat.fromMimeAndName(null, "clip.3gpp"))
        assertEquals("3GP", MediaFormat.THREE_GP.badge)
        assertTrue(MediaFormat.THREE_GP.isIsoBmffVideo)
    }

    @Test
    fun `MKV, WEBM and AVI container video format detection`() {
        assertEquals(MediaFormat.MKV, MediaFormat.fromMimeAndName("video/x-matroska", "movie.mkv"))
        assertEquals("MKV", MediaFormat.MKV.badge)
        assertFalse(MediaFormat.MKV.isIsoBmffVideo)

        assertEquals(MediaFormat.WEBM, MediaFormat.fromMimeAndName("video/webm", "clip.webm"))
        assertEquals("WEBM", MediaFormat.WEBM.badge)
        assertFalse(MediaFormat.WEBM.isIsoBmffVideo)

        assertEquals(MediaFormat.AVI, MediaFormat.fromMimeAndName("video/x-msvideo", "clip.avi"))
        assertEquals("AVI", MediaFormat.AVI.badge)
        assertFalse(MediaFormat.AVI.isIsoBmffVideo)
    }

    @Test
    fun `unknown format falls back to OTHER`() {
        assertEquals(MediaFormat.OTHER, MediaFormat.fromMimeAndName("application/octet-stream", "archive.bin"))
        assertEquals("FILE", MediaFormat.OTHER.badge)
        assertFalse(MediaFormat.OTHER.supportsInPlaceExif)
        assertFalse(MediaFormat.OTHER.isIsoBmffVideo)
    }
}

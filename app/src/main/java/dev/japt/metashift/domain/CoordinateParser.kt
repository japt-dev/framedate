package dev.japt.metashift.domain

import java.util.Locale
import kotlin.math.abs

data class GeoPoint(val latitude: Double, val longitude: Double)

object CoordinateParser {

    private val decimalPairRegex = Regex("""(-?\d{1,2}(?:\.\d+)?)\s*[,;\s]\s*(-?\d{1,3}(?:\.\d+)?)""")
    private val googleMapsAtRegex = Regex("""@(-?\d{1,2}\.\d+),(-?\d{1,3}\.\d+)""")
    private val iso6709Regex = Regex("""([+-]\d{1,2}(?:\.\d+)?)([+-]\d{1,3}(?:\.\d+)?)""")

    fun parse(input: String): GeoPoint? {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return null

        googleMapsAtRegex.find(trimmed)?.let { match ->
            val lat = match.groupValues[1].toDoubleOrNull()
            val lon = match.groupValues[2].toDoubleOrNull()
            if (lat != null && lon != null && isValid(lat, lon)) {
                return GeoPoint(lat, lon)
            }
        }

        if (trimmed.startsWith("+") || trimmed.startsWith("-")) {
            iso6709Regex.find(trimmed)?.let { match ->
                val lat = match.groupValues[1].toDoubleOrNull()
                val lon = match.groupValues[2].toDoubleOrNull()
                if (lat != null && lon != null && isValid(lat, lon) && trimmed.contains("/")) {
                    return GeoPoint(lat, lon)
                }
            }
        }

        decimalPairRegex.find(trimmed)?.let { match ->
            val lat = match.groupValues[1].toDoubleOrNull()
            val lon = match.groupValues[2].toDoubleOrNull()
            if (lat != null && lon != null && isValid(lat, lon)) {
                return GeoPoint(lat, lon)
            }
        }

        return null
    }

    fun isValid(latitude: Double, longitude: Double): Boolean {
        return latitude in -90.0..90.0 && longitude in -180.0..180.0
    }

    /**
     * Formats coordinates as ISO 6709 string used in QuickTime/MP4 ©xyz atoms (e.g. "+19.4326-099.1332/").
     */
    fun toIso6709(latitude: Double, longitude: Double): String {
        val latSign = if (latitude >= 0) "+" else "-"
        val lonSign = if (longitude >= 0) "+" else "-"
        val latStr = String.format(Locale.US, "%07.4f", abs(latitude))
        val lonStr = String.format(Locale.US, "%08.4f", abs(longitude))
        return "$latSign$latStr$lonSign$lonStr/"
    }

    fun formatReadable(latitude: Double, longitude: Double): String {
        return String.format(Locale.US, "%.5f, %.5f", latitude, longitude)
    }
}

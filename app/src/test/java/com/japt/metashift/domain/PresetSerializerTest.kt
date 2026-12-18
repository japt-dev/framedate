package com.japt.metashift.domain

import com.japt.metashift.domain.model.BatchEditConfig
import com.japt.metashift.domain.model.DateEditMode
import com.japt.metashift.domain.model.DateShiftDelta
import com.japt.metashift.domain.model.GpsEditMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PresetSerializerTest {

    @Test
    fun roundTripSerializesCustomPresetsAndSkipsBuiltIns() {
        val custom = BatchPreset(
            id = "custom_1",
            name = "Camara vieja -6h",
            dateMode = DateEditMode.SHIFT,
            shiftDelta = DateShiftDelta(years = 1, hours = -6),
            gpsMode = GpsEditMode.CLEAR,
            stripPrivacyMetadata = true,
            isBuiltIn = false
        )
        val builtIn = BatchPreset.builtInPresets.first()

        val encoded = PresetSerializer.serialize(listOf(builtIn, custom))
        val decoded = PresetSerializer.deserialize(encoded)

        assertEquals(1, decoded.size)
        assertEquals(custom, decoded.first())
    }

    @Test
    fun applyingPresetUpdatesBatchConfigCleanly() {
        val preset = BatchPreset(
            id = "p2",
            name = "WhatsApp",
            dateMode = DateEditMode.FROM_FILENAME,
            gpsMode = GpsEditMode.CLEAR,
            stripPrivacyMetadata = true
        )
        val updated = preset.applyTo(BatchEditConfig())
        assertEquals(DateEditMode.FROM_FILENAME, updated.dateMode)
        assertEquals(GpsEditMode.CLEAR, updated.gpsMode)
        assertTrue(updated.stripPrivacyMetadata)
    }
}

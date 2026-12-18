package dev.japt.metashift.data

import android.content.Context
import dev.japt.metashift.domain.BatchPreset
import dev.japt.metashift.domain.PresetSerializer

class PresetRepository(context: Context) {

    private val prefs = context.getSharedPreferences("metashift_presets", Context.MODE_PRIVATE)

    fun loadAll(): List<BatchPreset> {
        val raw = prefs.getString(KEY_CUSTOM_PRESETS, "").orEmpty()
        val custom = PresetSerializer.deserialize(raw)
        return BatchPreset.builtInPresets + custom
    }

    fun saveCustomPreset(preset: BatchPreset): List<BatchPreset> {
        val existingCustom = loadAll().filter { !it.isBuiltIn }
        val updatedCustom = existingCustom.filterNot { it.id == preset.id } + preset.copy(isBuiltIn = false)
        prefs.edit().putString(KEY_CUSTOM_PRESETS, PresetSerializer.serialize(updatedCustom)).apply()
        return BatchPreset.builtInPresets + updatedCustom
    }

    fun deleteCustomPreset(presetId: String): List<BatchPreset> {
        val updatedCustom = loadAll().filter { !it.isBuiltIn && it.id != presetId }
        prefs.edit().putString(KEY_CUSTOM_PRESETS, PresetSerializer.serialize(updatedCustom)).apply()
        return BatchPreset.builtInPresets + updatedCustom
    }

    companion object {
        private const val KEY_CUSTOM_PRESETS = "custom_presets_v1"
    }
}

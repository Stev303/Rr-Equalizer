package com.rrequalizer.pro.preset

import android.content.Context
import com.rrequalizer.pro.model.*
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class ManualPresetStorage(context: Context) {

    companion object {
        private const val PREFS_NAME = "rr_equalizer_manual_presets_prefs"
        private const val KEY_SAVED_PRESETS = "saved_manual_presets_json"
        private const val KEY_LAST_STATE = "last_active_dsp_state_json"
    }

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadSavedPresets(): List<SavedManualPreset> {
        val raw = prefs.getString(KEY_SAVED_PRESETS, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            val result = mutableListOf<SavedManualPreset>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val id = obj.getString("id")
                val name = obj.getString("name")
                val createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                val stateObj = obj.getJSONObject("state")
                val state = jsonToState(stateObj).copy(
                    activePreset = GenrePresetType.CUSTOM,
                    customPresetName = name
                )
                result.add(SavedManualPreset(id = id, name = name, createdAt = createdAt, state = state))
            }
            result
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveManualPreset(
        name: String,
        state: DspMasterState,
        overwriteId: String? = null
    ): List<SavedManualPreset> {
        val cleanName = name.trim().ifEmpty { "Preset Manual" }
        val currentList = loadSavedPresets().toMutableList()
        val presetState = state.copy(
            activePreset = GenrePresetType.CUSTOM,
            customPresetName = cleanName
        )

        val existingIndex = when {
            overwriteId != null -> currentList.indexOfFirst { it.id == overwriteId }
            else -> currentList.indexOfFirst { it.name.equals(cleanName, ignoreCase = true) }
        }

        if (existingIndex >= 0) {
            val old = currentList[existingIndex]
            currentList[existingIndex] = old.copy(
                name = cleanName,
                createdAt = System.currentTimeMillis(),
                state = presetState
            )
        } else {
            currentList.add(
                0,
                SavedManualPreset(
                    id = UUID.randomUUID().toString(),
                    name = cleanName,
                    createdAt = System.currentTimeMillis(),
                    state = presetState
                )
            )
        }

        persistPresetList(currentList)
        saveLastActiveState(presetState)
        return currentList
    }

    fun deleteManualPreset(id: String): List<SavedManualPreset> {
        val updated = loadSavedPresets().filterNot { it.id == id }
        persistPresetList(updated)
        return updated
    }

    fun saveLastActiveState(state: DspMasterState) {
        try {
            prefs.edit().putString(KEY_LAST_STATE, stateToJson(state).toString()).apply()
        } catch (_: Exception) { }
    }

    fun loadLastActiveState(): DspMasterState? {
        val raw = prefs.getString(KEY_LAST_STATE, null) ?: return null
        return try {
            jsonToState(JSONObject(raw))
        } catch (_: Exception) {
            null
        }
    }

    private fun persistPresetList(list: List<SavedManualPreset>) {
        val array = JSONArray()
        list.forEach { item ->
            val obj = JSONObject().apply {
                put("id", item.id)
                put("name", item.name)
                put("createdAt", item.createdAt)
                put("state", stateToJson(item.state))
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_SAVED_PRESETS, array.toString()).apply()
    }

    private fun stateToJson(state: DspMasterState): JSONObject {
        val graphicArr = JSONArray()
        state.graphicBandsDb.forEach { graphicArr.put(it.toDouble()) }

        val paramArr = JSONArray()
        state.parametricBands.forEach { band ->
            val bObj = JSONObject().apply {
                put("id", band.id)
                put("label", band.label)
                put("minFreq", band.minFreq.toDouble())
                put("maxFreq", band.maxFreq.toDouble())
                put("frequencyHz", band.frequencyHz.toDouble())
                put("gainDb", band.gainDb.toDouble())
                put("qFactor", band.qFactor.toDouble())
                put("filterType", band.filterType.name)
                put("enabled", band.enabled)
            }
            paramArr.put(bObj)
        }

        val compObj = JSONObject().apply {
            put("enabled", state.compressor.enabled)
            put("thresholdDb", state.compressor.thresholdDb.toDouble())
            put("ratio", state.compressor.ratio.toDouble())
            put("attackMs", state.compressor.attackMs.toDouble())
            put("releaseMs", state.compressor.releaseMs.toDouble())
            put("kneeWidthDb", state.compressor.kneeWidthDb.toDouble())
            put("makeupGainDb", state.compressor.makeupGainDb.toDouble())
        }

        val limObj = JSONObject().apply {
            put("enabled", state.limiter.enabled)
            put("thresholdDb", state.limiter.thresholdDb.toDouble())
            put("attackMs", state.limiter.attackMs.toDouble())
            put("releaseMs", state.limiter.releaseMs.toDouble())
            put("ratio", state.limiter.ratio.toDouble())
            put("postGainDb", state.limiter.postGainDb.toDouble())
        }

        return JSONObject().apply {
            put("isMasterEnabled", state.isMasterEnabled)
            put("activePreset", state.activePreset.name)
            put("customPresetName", state.customPresetName ?: "")
            put("preGainDb", state.preGainDb.toDouble())
            put("graphicBandsDb", graphicArr)
            put("parametricBands", paramArr)
            put("bassBoostStrength", state.bassBoostStrength.toDouble())
            put("bassPunchFreqHz", state.bassPunchFreqHz.toDouble())
            put("clarityStrength", state.clarityStrength.toDouble())
            put("stereoBalance", state.stereoBalance.toDouble())
            put("compressor", compObj)
            put("limiter", limObj)
        }
    }

    private fun jsonToState(obj: JSONObject): DspMasterState {
        val fallback = FriskPresetRepository.getPresetState(GenrePresetType.DANGDUT)

        val presetType = try {
            GenrePresetType.valueOf(obj.optString("activePreset", GenrePresetType.DANGDUT.name))
        } catch (_: Exception) {
            GenrePresetType.CUSTOM
        }

        val savedName = obj.optString("customPresetName", "").ifBlank { null }

        val graphicArr = obj.optJSONArray("graphicBandsDb")
        val graphicList = if (graphicArr != null && graphicArr.length() == 10) {
            List(10) { idx -> graphicArr.optDouble(idx, 0.0).toFloat() }
        } else {
            fallback.graphicBandsDb
        }

        val paramArr = obj.optJSONArray("parametricBands")
        val paramList = if (paramArr != null && paramArr.length() > 0) {
            List(paramArr.length()) { idx ->
                val bObj = paramArr.getJSONObject(idx)
                val filterType = try {
                    ParametricFilterType.valueOf(bObj.optString("filterType", ParametricFilterType.PEAKING.name))
                } catch (_: Exception) {
                    ParametricFilterType.PEAKING
                }
                ParametricBand(
                    id = bObj.optInt("id", idx),
                    label = bObj.optString("label", "Band ${idx + 1}"),
                    minFreq = bObj.optDouble("minFreq", 25.0).toFloat(),
                    maxFreq = bObj.optDouble("maxFreq", 18000.0).toFloat(),
                    frequencyHz = bObj.optDouble("frequencyHz", 1000.0).toFloat(),
                    gainDb = bObj.optDouble("gainDb", 0.0).toFloat(),
                    qFactor = bObj.optDouble("qFactor", 1.5).toFloat(),
                    filterType = filterType,
                    enabled = bObj.optBoolean("enabled", true)
                )
            }
        } else {
            fallback.parametricBands
        }

        val compObj = obj.optJSONObject("compressor")
        val compressor = if (compObj != null) {
            CompressorConfig(
                enabled = compObj.optBoolean("enabled", true),
                thresholdDb = compObj.optDouble("thresholdDb", -18.0).toFloat(),
                ratio = compObj.optDouble("ratio", 3.0).toFloat(),
                attackMs = compObj.optDouble("attackMs", 12.0).toFloat(),
                releaseMs = compObj.optDouble("releaseMs", 100.0).toFloat(),
                kneeWidthDb = compObj.optDouble("kneeWidthDb", 6.0).toFloat(),
                makeupGainDb = compObj.optDouble("makeupGainDb", 1.5).toFloat()
            )
        } else {
            fallback.compressor
        }

        val limObj = obj.optJSONObject("limiter")
        val limiter = if (limObj != null) {
            LimiterConfig(
                enabled = limObj.optBoolean("enabled", true),
                thresholdDb = limObj.optDouble("thresholdDb", -0.5).toFloat(),
                attackMs = limObj.optDouble("attackMs", 1.0).toFloat(),
                releaseMs = limObj.optDouble("releaseMs", 50.0).toFloat(),
                ratio = limObj.optDouble("ratio", 10.0).toFloat(),
                postGainDb = limObj.optDouble("postGainDb", 0.0).toFloat()
            )
        } else {
            fallback.limiter
        }

        return DspMasterState(
            isMasterEnabled = obj.optBoolean("isMasterEnabled", true),
            activePreset = presetType,
            customPresetName = savedName,
            preGainDb = obj.optDouble("preGainDb", 0.0).toFloat(),
            graphicBandsDb = graphicList,
            parametricBands = paramList,
            bassBoostStrength = obj.optDouble("bassBoostStrength", 0.5).toFloat(),
            bassPunchFreqHz = obj.optDouble("bassPunchFreqHz", 58.0).toFloat(),
            clarityStrength = obj.optDouble("clarityStrength", 0.5).toFloat(),
            stereoBalance = obj.optDouble("stereoBalance", 0.0).toFloat(),
            compressor = compressor,
            limiter = limiter
        )
    }
}

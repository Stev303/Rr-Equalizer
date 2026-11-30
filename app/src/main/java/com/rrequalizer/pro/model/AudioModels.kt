package com.rrequalizer.pro.model

enum class GenrePresetType(val title: String, val subtitle: String) {
    DANGDUT("Dangdut Pro", "Kendang Punch & Vokal Jernih"),
    POP("Pop Pro", "Silky Vocal & Modern Broadcast"),
    ROCK("Rock Pro", "Tight Mid-Punch & Guitar Bite"),
    JAZZ_FUSION("Jazz Fusion", "Wide Headroom & Articulated Bass"),
    CUSTOM("Custom Studio", "Penyesuaian Manual Pengguna")
}

enum class ParametricFilterType(val label: String) {
    LOW_SHELF("Low Shelf"),
    PEAKING("Peaking (Bell)"),
    HIGH_SHELF("High Shelf")
}

data class ParametricBand(
    val id: Int,
    val label: String,
    val minFreq: Float,
    val maxFreq: Float,
    val frequencyHz: Float,
    val gainDb: Float,
    val qFactor: Float,
    val filterType: ParametricFilterType = ParametricFilterType.PEAKING,
    val enabled: Boolean = true
)

data class CompressorConfig(
    val enabled: Boolean = true,
    val thresholdDb: Float = -18f,
    val ratio: Float = 3.0f,
    val attackMs: Float = 12f,
    val releaseMs: Float = 100f,
    val kneeWidthDb: Float = 6f,
    val makeupGainDb: Float = 1.5f
)

data class LimiterConfig(
    val enabled: Boolean = true,
    val thresholdDb: Float = -0.5f,
    val attackMs: Float = 1.0f,
    val releaseMs: Float = 50f,
    val ratio: Float = 10.0f,
    val postGainDb: Float = 0.0f
)

data class DspMasterState(
    val isMasterEnabled: Boolean = true,
    val activePreset: GenrePresetType = GenrePresetType.DANGDUT,
    val customPresetName: String? = null,
    val preGainDb: Float = 0f,
    val graphicBandsDb: List<Float> = List(10) { 0f },
    val parametricBands: List<ParametricBand> = emptyList(),
    val bassBoostStrength: Float = 0.5f,
    val bassPunchFreqHz: Float = 58f,
    val clarityStrength: Float = 0.5f,
    val stereoBalance: Float = 0.0f,
    val compressor: CompressorConfig = CompressorConfig(),
    val limiter: LimiterConfig = LimiterConfig()
)

data class SavedManualPreset(
    val id: String,
    val name: String,
    val createdAt: Long,
    val state: DspMasterState
)

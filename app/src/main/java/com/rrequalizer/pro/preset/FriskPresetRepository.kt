package com.rrequalizer.pro.preset

import com.rrequalizer.pro.model.*

object FriskPresetRepository {

    val GRAPHIC_FREQUENCIES = listOf(
        31f, 62f, 125f, 250f, 500f, 1000f, 2000f, 4000f, 8000f, 16000f
    )

    val GRAPHIC_LABELS = listOf(
        "31", "62", "125", "250", "500", "1k", "2k", "4k", "8k", "16k"
    )

    fun getPresetState(type: GenrePresetType): DspMasterState {
        return when (type) {
            GenrePresetType.DANGDUT -> DspMasterState(
                isMasterEnabled = true,
                activePreset = GenrePresetType.DANGDUT,
                customPresetName = null,
                preGainDb = -1.0f,
                graphicBandsDb = listOf(4.5f, 5.5f, 1.5f, -3.5f, -2.0f, 1.0f, 3.0f, 3.5f, 1.5f, 3.5f),
                parametricBands = listOf(
                    ParametricBand(0, "Sub Kendang", 25f, 140f, 55f, 3.0f, 1.4f, ParametricFilterType.LOW_SHELF),
                    ParametricBand(1, "Frisk Mud Cut", 150f, 550f, 310f, -3.5f, 3.8f, ParametricFilterType.PEAKING),
                    ParametricBand(2, "Tak Snap", 600f, 2200f, 1650f, 2.0f, 2.2f, ParametricFilterType.PEAKING),
                    ParametricBand(3, "Vokal Presence", 2300f, 6500f, 3400f, 2.8f, 1.8f, ParametricFilterType.PEAKING),
                    ParametricBand(4, "Suling & Air", 6600f, 18000f, 11500f, 2.5f, 0.9f, ParametricFilterType.HIGH_SHELF)
                ),
                bassBoostStrength = 0.65f,
                bassPunchFreqHz = 55f,
                clarityStrength = 0.55f,
                stereoBalance = 0.0f,
                compressor = CompressorConfig(
                    enabled = true,
                    thresholdDb = -16f,
                    ratio = 3.2f,
                    attackMs = 12f,
                    releaseMs = 90f,
                    kneeWidthDb = 6f,
                    makeupGainDb = 1.5f
                ),
                limiter = LimiterConfig(enabled = true, thresholdDb = -0.5f, releaseMs = 45f)
            )

            GenrePresetType.POP -> DspMasterState(
                isMasterEnabled = true,
                activePreset = GenrePresetType.POP,
                customPresetName = null,
                preGainDb = -0.5f,
                graphicBandsDb = listOf(3.0f, 3.5f, 1.0f, -3.0f, -1.5f, 0.5f, 2.0f, 3.0f, 2.5f, 4.0f),
                parametricBands = listOf(
                    ParametricBand(0, "Warm Sub", 25f, 140f, 48f, 2.5f, 1.1f, ParametricFilterType.LOW_SHELF),
                    ParametricBand(1, "Frisk Boxy Cut", 150f, 550f, 280f, -3.0f, 3.5f, ParametricFilterType.PEAKING),
                    ParametricBand(2, "Vocal Body", 600f, 2200f, 1200f, 0.8f, 1.6f, ParametricFilterType.PEAKING),
                    ParametricBand(3, "Silky Presence", 2300f, 6500f, 3200f, 2.4f, 1.5f, ParametricFilterType.PEAKING),
                    ParametricBand(4, "Broadcast Air", 6600f, 18000f, 12500f, 3.2f, 0.8f, ParametricFilterType.HIGH_SHELF)
                ),
                bassBoostStrength = 0.45f,
                bassPunchFreqHz = 50f,
                clarityStrength = 0.60f,
                stereoBalance = 0.0f,
                compressor = CompressorConfig(
                    enabled = true,
                    thresholdDb = -18f,
                    ratio = 2.8f,
                    attackMs = 15f,
                    releaseMs = 110f,
                    kneeWidthDb = 8f,
                    makeupGainDb = 1.8f
                ),
                limiter = LimiterConfig(enabled = true, thresholdDb = -0.5f, releaseMs = 55f)
            )

            GenrePresetType.ROCK -> DspMasterState(
                isMasterEnabled = true,
                activePreset = GenrePresetType.ROCK,
                customPresetName = null,
                preGainDb = -1.0f,
                graphicBandsDb = listOf(2.5f, 4.0f, 2.0f, -2.5f, -1.0f, 2.0f, 3.5f, 3.0f, 2.0f, 2.5f),
                parametricBands = listOf(
                    ParametricBand(0, "Kick Thump", 25f, 140f, 65f, 3.2f, 1.6f, ParametricFilterType.LOW_SHELF),
                    ParametricBand(1, "Frisk Mud Cut", 150f, 550f, 340f, -2.8f, 3.0f, ParametricFilterType.PEAKING),
                    ParametricBand(2, "Snare & Riff", 600f, 2200f, 1450f, 2.5f, 1.8f, ParametricFilterType.PEAKING),
                    ParametricBand(3, "Guitar Bite", 2300f, 6500f, 3600f, 2.8f, 1.7f, ParametricFilterType.PEAKING),
                    ParametricBand(4, "Cymbal Edge", 6600f, 18000f, 10000f, 2.0f, 1.0f, ParametricFilterType.HIGH_SHELF)
                ),
                bassBoostStrength = 0.50f,
                bassPunchFreqHz = 65f,
                clarityStrength = 0.50f,
                stereoBalance = 0.0f,
                compressor = CompressorConfig(
                    enabled = true,
                    thresholdDb = -15f,
                    ratio = 4.0f,
                    attackMs = 8f,
                    releaseMs = 80f,
                    kneeWidthDb = 4f,
                    makeupGainDb = 2.0f
                ),
                limiter = LimiterConfig(enabled = true, thresholdDb = -0.3f, releaseMs = 40f)
            )

            GenrePresetType.JAZZ_FUSION -> DspMasterState(
                isMasterEnabled = true,
                activePreset = GenrePresetType.JAZZ_FUSION,
                customPresetName = null,
                preGainDb = 0.0f,
                graphicBandsDb = listOf(2.0f, 3.0f, 1.5f, -2.0f, -0.5f, 1.0f, 2.5f, 2.0f, 3.0f, 4.5f),
                parametricBands = listOf(
                    ParametricBand(0, "Upright/Slap Sub", 25f, 140f, 52f, 2.2f, 1.2f, ParametricFilterType.LOW_SHELF),
                    ParametricBand(1, "Frisk Resonance Cut", 150f, 550f, 260f, -2.2f, 4.0f, ParametricFilterType.PEAKING),
                    ParametricBand(2, "Rhodes & Horn", 600f, 2200f, 1100f, 1.2f, 1.4f, ParametricFilterType.PEAKING),
                    ParametricBand(3, "String Articulation", 2300f, 6500f, 2900f, 2.0f, 1.5f, ParametricFilterType.PEAKING),
                    ParametricBand(4, "Hi-Hat Shimmer", 6600f, 18000f, 13500f, 3.5f, 0.7f, ParametricFilterType.HIGH_SHELF)
                ),
                bassBoostStrength = 0.35f,
                bassPunchFreqHz = 52f,
                clarityStrength = 0.70f,
                stereoBalance = 0.0f,
                compressor = CompressorConfig(
                    enabled = true,
                    thresholdDb = -20f,
                    ratio = 2.0f,
                    attackMs = 25f,
                    releaseMs = 140f,
                    kneeWidthDb = 10f,
                    makeupGainDb = 1.0f
                ),
                limiter = LimiterConfig(enabled = true, thresholdDb = -1.0f, releaseMs = 70f)
            )

            GenrePresetType.CUSTOM -> getPresetState(GenrePresetType.POP).copy(
                activePreset = GenrePresetType.CUSTOM
            )
        }
    }
}

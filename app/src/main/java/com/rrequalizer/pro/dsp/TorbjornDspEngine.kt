package com.rrequalizer.pro.dsp

import android.media.audiofx.BassBoost
import android.media.audiofx.DynamicsProcessing
import android.util.Log
import com.rrequalizer.pro.model.DspMasterState
import kotlin.math.max
import kotlin.math.min

class TorbjornDspEngine(private val audioSessionId: Int = 0) {

    companion object {
        private const val TAG = "TorbjornDspEngine"
        private const val PRE_EQ_BANDS = 10
        private const val MBC_BANDS = 3
        private const val POST_EQ_BANDS = 5

        private val PRE_EQ_CUTOFFS = floatArrayOf(
            45f, 90f, 180f, 360f, 720f, 1450f, 2900f, 5800f, 11500f, 20000f
        )
    }

    private var dynamicsProcessing: DynamicsProcessing? = null
    private var bassBoost: BassBoost? = null

    init {
        initializeEngine()
    }

    private fun initializeEngine() {
        try {
            release()

            val config = DynamicsProcessing.Config.Builder(
                DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION,
                2,
                true, PRE_EQ_BANDS,
                true, MBC_BANDS,
                true, POST_EQ_BANDS,
                true
            ).build()

            dynamicsProcessing = DynamicsProcessing(0, audioSessionId, config).apply {
                enabled = true
            }

            bassBoost = BassBoost(0, audioSessionId).apply {
                enabled = true
            }

            Log.i(TAG, "Rr Equalizer DSP Engine aktif pada session: $audioSessionId")
        } catch (e: Exception) {
            Log.e(TAG, "Gagal inisialisasi DSP Engine: ${e.message}", e)
        }
    }

    fun applyState(state: DspMasterState) {
        val dp = dynamicsProcessing ?: return
        try {
            dp.enabled = state.isMasterEnabled
            bassBoost?.enabled = state.isMasterEnabled && state.bassBoostStrength > 0.01f

            if (!state.isMasterEnabled) return

            applyStereoBalanceAndPreGain(dp, state.stereoBalance, state.preGainDb)
            applyGraphicEqAndBass(dp, state)
            applyCompressor(dp, state)
            applyParametricEqAndClarity(dp, state)
            applyLimiter(dp, state)

        } catch (e: Exception) {
            Log.e(TAG, "Error menerapkan state DSP: ${e.message}", e)
        }
    }

    private fun applyStereoBalanceAndPreGain(
        dp: DynamicsProcessing,
        balance: Float,
        preGainDb: Float
    ) {
        val clampedBalance = balance.coerceIn(-1f, 1f)
        val leftAttenuation = if (clampedBalance > 0f) -36f * (clampedBalance * clampedBalance) else 0f
        val rightAttenuation = if (clampedBalance < 0f) -36f * (clampedBalance * clampedBalance) else 0f

        dp.getChannelByChannelIndex(0)?.let { leftChannel ->
            leftChannel.inputGain = preGainDb + leftAttenuation
            dp.setChannelTo(0, leftChannel)
        }
        dp.getChannelByChannelIndex(1)?.let { rightChannel ->
            rightChannel.inputGain = preGainDb + rightAttenuation
            dp.setChannelTo(1, rightChannel)
        }
    }

    private fun applyGraphicEqAndBass(dp: DynamicsProcessing, state: DspMasterState) {
        try {
            if (bassBoost?.strengthSupported == true) {
                val strengthPermille = (state.bassBoostStrength.coerceIn(0f, 1f) * 850f).toInt().toShort()
                bassBoost?.setStrength(strengthPermille)
            }
        } catch (_: Exception) { }

        val extraSubDb = state.bassBoostStrength * 4.5f
        val extraPunchDb = state.bassBoostStrength * 3.0f

        for (i in 0 until PRE_EQ_BANDS) {
            var bandGain = state.graphicBandsDb.getOrElse(i) { 0f }
            if (i == 0) bandGain += extraSubDb
            if (i == 1) bandGain += extraPunchDb

            val eqBand = DynamicsProcessing.EqBand(
                true,
                PRE_EQ_CUTOFFS[i],
                bandGain.coerceIn(-15f, 15f)
            )
            dp.setPreEqBandAllChannelsTo(i, eqBand)
        }
    }

    private fun applyCompressor(dp: DynamicsProcessing, state: DspMasterState) {
        val comp = state.compressor
        val mbcCutoffs = floatArrayOf(220f, 3500f, 20000f)

        for (band in 0 until MBC_BANDS) {
            val bandRatioScale = when (band) {
                0 -> 1.05f
                1 -> 1.0f
                else -> 0.85f
            }

            val mbcBand = DynamicsProcessing.MbcBand(
                comp.enabled,
                mbcCutoffs[band],
                comp.attackMs.coerceIn(0.5f, 200f),
                comp.releaseMs.coerceIn(10f, 1000f),
                if (comp.enabled) (comp.ratio * bandRatioScale).coerceIn(1f, 20f) else 1f,
                comp.thresholdDb.coerceIn(-60f, 0f),
                comp.kneeWidthDb.coerceIn(0f, 24f),
                -90f,
                1.0f,
                0.0f,
                if (comp.enabled) comp.makeupGainDb else 0f
            )
            dp.setMbcBandAllChannelsTo(band, mbcBand)
        }
    }

    private fun applyParametricEqAndClarity(dp: DynamicsProcessing, state: DspMasterState) {
        val sortedBands = state.parametricBands.sortedBy { it.frequencyHz }.take(POST_EQ_BANDS)

        val clarityPresenceBoost = state.clarityStrength * 3.2f
        val clarityAirBoost = state.clarityStrength * 4.0f

        var previousCutoff = 20f

        for (i in 0 until POST_EQ_BANDS) {
            val param = sortedBands.getOrNull(i)
            if (param != null) {
                val qCompensation = when {
                    param.qFactor >= 4.0f -> 0.85f
                    param.qFactor <= 1.0f -> 1.10f
                    else -> 1.0f
                }

                var effectiveGain = if (param.enabled) param.gainDb * qCompensation else 0f
                if (i == 3) effectiveGain += clarityPresenceBoost
                if (i == 4) effectiveGain += clarityAirBoost

                val safeCutoff = max(previousCutoff + 20f, min(20000f, param.frequencyHz * 1.35f))
                previousCutoff = safeCutoff

                val postBand = DynamicsProcessing.EqBand(
                    param.enabled || (i >= 3 && state.clarityStrength > 0.01f),
                    safeCutoff,
                    effectiveGain.coerceIn(-15f, 15f)
                )
                dp.setPostEqBandAllChannelsTo(i, postBand)
            }
        }
    }

    private fun applyLimiter(dp: DynamicsProcessing, state: DspMasterState) {
        val lim = state.limiter
        val limiterObj = DynamicsProcessing.Limiter(
            true,
            lim.enabled,
            0,
            lim.attackMs.coerceIn(0.1f, 50f),
            lim.releaseMs.coerceIn(5f, 500f),
            if (lim.enabled) lim.ratio.coerceIn(1f, 30f) else 1f,
            lim.thresholdDb.coerceIn(-24f, 0f),
            lim.postGainDb.coerceIn(-12f, 12f)
        )
        dp.setLimiterAllChannelsTo(limiterObj)
    }

    fun release() {
        try {
            dynamicsProcessing?.release()
            dynamicsProcessing = null
            bassBoost?.release()
            bassBoost = null
        } catch (e: Exception) {
            Log.e(TAG, "Error saat release DSP: ${e.message}")
        }
    }
}

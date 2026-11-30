package com.rrequalizer.pro.dsp

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.rrequalizer.pro.model.DspMasterState

class EqualizerForegroundService : Service() {

    inner class LocalBinder : Binder() {
        fun getService(): EqualizerForegroundService = this@EqualizerForegroundService
    }

    private val binder = LocalBinder()
    lateinit var dspEngine: TorbjornDspEngine
        private set

    override fun onCreate() {
        super.onCreate()
        dspEngine = TorbjornDspEngine(audioSessionId = 0)
        startForegroundNotification()
    }

    override fun onBind(intent: Intent?): IBinder = binder

    fun updateDspState(state: DspMasterState) {
        if (::dspEngine.isInitialized) {
            dspEngine.applyState(state)
        }
    }

    private fun startForegroundNotification() {
        val channelId = "rr_equalizer_dsp_channel"
        val channel = NotificationChannel(
            channelId,
            "Rr Equalizer Pro Engine",
            NotificationManager.IMPORTANCE_LOW
        )
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)

        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Rr Equalizer Aktif")
            .setContentText("Torbjörn Frisk DSP Engine sedang memproses audio")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setOngoing(true)
            .build()

        startForeground(1001, notification)
    }

    override fun onDestroy() {
        if (::dspEngine.isInitialized) {
            dspEngine.release()
        }
        super.onDestroy()
    }
}

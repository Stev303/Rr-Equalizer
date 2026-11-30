package com.rrequalizer.pro

import android.Manifest
import android.content.*
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.core.content.ContextCompat
import com.rrequalizer.pro.dsp.EqualizerForegroundService
import com.rrequalizer.pro.model.GenrePresetType
import com.rrequalizer.pro.preset.FriskPresetRepository
import com.rrequalizer.pro.preset.ManualPresetStorage
import com.rrequalizer.pro.ui.EqualizerProScreen

class MainActivity : ComponentActivity() {

    private var eqService: EqualizerForegroundService? = null
    private var isBound = false
    private lateinit var presetStorage: ManualPresetStorage

    private var currentDspState by mutableStateOf(
        FriskPresetRepository.getPresetState(GenrePresetType.DANGDUT)
    )
    private var savedManualPresets by mutableStateOf(emptyList<com.rrequalizer.pro.model.SavedManualPreset>())

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as EqualizerForegroundService.LocalBinder
            eqService = binder.getService()
            isBound = true
            eqService?.updateDspState(currentDspState)
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            isBound = false
            eqService = null
        }
    }

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        presetStorage = ManualPresetStorage(applicationContext)
        savedManualPresets = presetStorage.loadSavedPresets()
        presetStorage.loadLastActiveState()?.let { restoredState ->
            currentDspState = restoredState
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        val serviceIntent = Intent(this, EqualizerForegroundService::class.java)
        startForegroundService(serviceIntent)
        bindService(serviceIntent, connection, Context.BIND_AUTO_CREATE)

        setContent {
            EqualizerProScreen(
                state = currentDspState,
                savedManualPresets = savedManualPresets,
                onStateChanged = { newState ->
                    currentDspState = newState
                    eqService?.updateDspState(newState)
                    presetStorage.saveLastActiveState(newState)
                },
                onSaveManualPreset = { name, overwriteId ->
                    savedManualPresets = presetStorage.saveManualPreset(
                        name = name,
                        state = currentDspState,
                        overwriteId = overwriteId
                    )
                    val updatedState = currentDspState.copy(
                        activePreset = GenrePresetType.CUSTOM,
                        customPresetName = name
                    )
                    currentDspState = updatedState
                    eqService?.updateDspState(updatedState)
                    Toast.makeText(this, "Preset '$name' tersimpan", Toast.LENGTH_SHORT).show()
                },
                onSelectManualPreset = { manualPreset ->
                    val loadedState = manualPreset.state.copy(
                        isMasterEnabled = currentDspState.isMasterEnabled,
                        activePreset = GenrePresetType.CUSTOM,
                        customPresetName = manualPreset.name
                    )
                    currentDspState = loadedState
                    eqService?.updateDspState(loadedState)
                    presetStorage.saveLastActiveState(loadedState)
                    Toast.makeText(this, "Memuat preset '${manualPreset.name}'", Toast.LENGTH_SHORT).show()
                },
                onDeleteManualPreset = { manualPreset ->
                    savedManualPresets = presetStorage.deleteManualPreset(manualPreset.id)
                    if (currentDspState.customPresetName.equals(manualPreset.name, ignoreCase = true)) {
                        val cleared = currentDspState.copy(customPresetName = null)
                        currentDspState = cleared
                        presetStorage.saveLastActiveState(cleared)
                    }
                    Toast.makeText(this, "Preset '${manualPreset.name}' dihapus", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }

    override fun onDestroy() {
        if (isBound) {
            unbindService(connection)
            isBound = false
        }
        super.onDestroy()
    }
}

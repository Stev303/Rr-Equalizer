package com.rrequalizer.pro.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rrequalizer.pro.model.*
import com.rrequalizer.pro.preset.FriskPresetRepository
import com.rrequalizer.pro.ui.components.FrequencyResponseCanvas
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun EqualizerProScreen(
    state: DspMasterState,
    savedManualPresets: List<SavedManualPreset>,
    onStateChanged: (DspMasterState) -> Unit,
    onSaveManualPreset: (name: String, overwriteId: String?) -> Unit,
    onSelectManualPreset: (SavedManualPreset) -> Unit,
    onDeleteManualPreset: (SavedManualPreset) -> Unit
) {
    var selectedParamBandIndex by remember { mutableIntStateOf(1) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var presetNameInput by remember { mutableStateOf("") }
    var presetToDelete by remember { mutableStateOf<SavedManualPreset?>(null) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF090D10)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "RR EQUALIZER PRO",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Signature DSP Engine • Torbjörn Frisk Profile",
                            color = Color(0xFF00E5FF),
                            fontSize = 11.sp
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (state.isMasterEnabled) "DSP ON" else "BYPASS",
                            color = if (state.isMasterEnabled) Color(0xFF00E5FF) else Color.Gray,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Switch(
                            checked = state.isMasterEnabled,
                            onCheckedChange = { onStateChanged(state.copy(isMasterEnabled = it)) },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF00E5FF))
                        )
                    }
                }
            }

            item {
                FrequencyResponseCanvas(state = state)
            }

            // PRESET BAWAAN (TORBJORN FRISK)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "PRO GENRE PRESETS (TORBJÖRN FRISK TUNING)",
                        color = Color(0xFFB0BEC5),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val presets = listOf(
                            GenrePresetType.DANGDUT,
                            GenrePresetType.POP,
                            GenrePresetType.ROCK,
                            GenrePresetType.JAZZ_FUSION
                        )
                        items(presets) { preset ->
                            val isSelected = state.activePreset == preset
                            Column(
                                modifier = Modifier
                                    .background(
                                        if (isSelected) Color(0xFF003640) else Color(0xFF121920),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .border(
                                        1.dp,
                                        if (isSelected) Color(0xFF00E5FF) else Color(0xFF263238),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        onStateChanged(
                                            FriskPresetRepository.getPresetState(preset)
                                                .copy(isMasterEnabled = state.isMasterEnabled)
                                        )
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = preset.title,
                                    color = if (isSelected) Color(0xFF00E5FF) else Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = preset.subtitle,
                                    color = Color(0xFF90A4AE),
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }

            // PRESET MANUAL TERSIMPAN + TOMBOL SIMPAN PRESET
            item {
                StudioRackCard(title = "PRESET MANUAL TERSIMPAN (CUSTOM USER)") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val statusText = if (state.activePreset == GenrePresetType.CUSTOM && !state.customPresetName.isNullOrBlank()) {
                            "Aktif: ${state.customPresetName}"
                        } else if (state.activePreset == GenrePresetType.CUSTOM) {
                            "Mode Custom (Belum Disimpan)"
                        } else {
                            "Edit slider lalu simpan sebagai preset baru"
                        }

                        Text(
                            text = statusText,
                            color = if (state.activePreset == GenrePresetType.CUSTOM) Color(0xFFFFB300) else Color(0xFF90A4AE),
                            fontSize = 11.sp,
                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                        )

                        Button(
                            onClick = {
                                presetNameInput = state.customPresetName
                                    ?: "Custom Preset #${savedManualPresets.size + 1}"
                                showSaveDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF00E5FF),
                                contentColor = Color(0xFF090D10)
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Save,
                                contentDescription = "Simpan Preset",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Simpan Preset",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (savedManualPresets.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF151E26), RoundedCornerShape(10.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "Belum ada preset manual tersimpan. Ubah pengaturan EQ, Bass, atau Compressor lalu tekan 'Simpan Preset'.",
                                color = Color(0xFF78909C),
                                fontSize = 11.sp
                            )
                        }
                    } else {
                        val dateFormatter = remember { SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()) }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(savedManualPresets, key = { it.id }) { manualPreset ->
                                val isSelected = state.activePreset == GenrePresetType.CUSTOM &&
                                    state.customPresetName.equals(manualPreset.name, ignoreCase = true)

                                Row(
                                    modifier = Modifier
                                        .background(
                                            if (isSelected) Color(0xFF2B2100) else Color(0xFF151E26),
                                            RoundedCornerShape(12.dp)
                                        )
                                        .border(
                                            1.dp,
                                            if (isSelected) Color(0xFFFFB300) else Color(0xFF263238),
                                            RoundedCornerShape(12.dp)
                                        )
                                        .clickable { onSelectManualPreset(manualPreset) }
                                        .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.padding(end = 6.dp)) {
                                        Text(
                                            text = manualPreset.name,
                                            color = if (isSelected) Color(0xFFFFB300) else Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                        Text(
                                            text = "Bass ${(manualPreset.state.bassBoostStrength * 100).toInt()}% • ${dateFormatter.format(Date(manualPreset.createdAt))}",
                                            color = Color(0xFF90A4AE),
                                            fontSize = 10.sp
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            onSaveManualPreset(manualPreset.name, manualPreset.id)
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Save,
                                            contentDescription = "Timpa Preset",
                                            tint = Color(0xFF00E5FF),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }

                                    IconButton(
                                        onClick = { presetToDelete = manualPreset },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Hapus Preset",
                                            tint = Color(0xFFFF5252),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 10-BAND GRAPHIC EQUALIZER
            item {
                StudioRackCard(title = "10-BAND GRAPHIC EQUALIZER (-12dB s/d +12dB)") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(185.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        state.graphicBandsDb.forEachIndexed { index, gainDb ->
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "${if (gainDb > 0) "+" else ""}${String.format(Locale.US, "%.1f", gainDb)}",
                                    color = Color(0xFF00E5FF),
                                    fontSize = 9.sp
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Slider(
                                        value = gainDb,
                                        onValueChange = { newVal ->
                                            val updated = state.graphicBandsDb.toMutableList()
                                            updated[index] = (newVal * 10).roundToInt() / 10f
                                            onStateChanged(
                                                state.copy(
                                                    activePreset = GenrePresetType.CUSTOM,
                                                    graphicBandsDb = updated
                                                )
                                            )
                                        },
                                        valueRange = -12f..12f,
                                        modifier = Modifier
                                            .width(130.dp)
                                            .rotate(270f),
                                        colors = SliderDefaults.colors(
                                            thumbColor = Color(0xFF00E5FF),
                                            activeTrackColor = Color(0xFF00E5FF)
                                        )
                                    )
                                }
                                Text(
                                    text = FriskPresetRepository.GRAPHIC_LABELS[index],
                                    color = Color(0xFFB0BEC5),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // 5-BAND PARAMETRIC EQ
            item {
                val activeBand = state.parametricBands.getOrNull(selectedParamBandIndex)
                StudioRackCard(title = "5-BAND PARAMETRIC EQ (SURGICAL Q-TUNING)") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        state.parametricBands.forEachIndexed { idx, band ->
                            val selected = idx == selectedParamBandIndex
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        if (selected) Color(0xFFFFB300).copy(alpha = 0.2f) else Color(0xFF1A232B),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .border(
                                        1.dp,
                                        if (selected) Color(0xFFFFB300) else Color.Transparent,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { selectedParamBandIndex = idx }
                                    .padding(vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "B${idx + 1}",
                                    color = if (selected) Color(0xFFFFB300) else Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${band.frequencyHz.toInt()}Hz",
                                    color = if (selected) Color(0xFFFFB300) else Color(0xFFB0BEC5),
                                    fontSize = 9.sp
                                )
                            }
                        }
                    }

                    if (activeBand != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Band Aktif: ${activeBand.label} (${activeBand.filterType.label})",
                            color = Color(0xFFFFB300),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )

                        ParameterSliderRow(
                            label = "Frequency",
                            valueText = "${activeBand.frequencyHz.toInt()} Hz",
                            value = activeBand.frequencyHz,
                            range = activeBand.minFreq..activeBand.maxFreq,
                            accentColor = Color(0xFFFFB300)
                        ) { newFreq ->
                            updateParametricBand(state, selectedParamBandIndex, onStateChanged) {
                                it.copy(frequencyHz = newFreq)
                            }
                        }

                        ParameterSliderRow(
                            label = "Gain",
                            valueText = "${String.format(Locale.US, "%.1f", activeBand.gainDb)} dB",
                            value = activeBand.gainDb,
                            range = -12f..12f,
                            accentColor = Color(0xFF00E5FF)
                        ) { newGain ->
                            updateParametricBand(state, selectedParamBandIndex, onStateChanged) {
                                it.copy(gainDb = newGain)
                            }
                        }

                        ParameterSliderRow(
                            label = "Q-Factor (Lebar Pita)",
                            valueText = "Q ${String.format(Locale.US, "%.1f", activeBand.qFactor)}",
                            value = activeBand.qFactor,
                            range = 0.5f..10.0f,
                            accentColor = Color(0xFF69F0AE)
                        ) { newQ ->
                            updateParametricBand(state, selectedParamBandIndex, onStateChanged) {
                                it.copy(qFactor = newQ)
                            }
                        }
                    }
                }
            }

            // BASS BOOSTER, CLARITY & AUDIO BALANCE
            item {
                StudioRackCard(title = "BASS BOOSTER, CLARITY & AUDIO BALANCE") {
                    ParameterSliderRow(
                        label = "Penguat Bass (Sub & Punch)",
                        valueText = "${(state.bassBoostStrength * 100).toInt()}%",
                        value = state.bassBoostStrength,
                        range = 0f..1f,
                        accentColor = Color(0xFFFF5252)
                    ) {
                        onStateChanged(state.copy(activePreset = GenrePresetType.CUSTOM, bassBoostStrength = it))
                    }

                    ParameterSliderRow(
                        label = "Clarity (Kejernihan Vokal & Air)",
                        valueText = "${(state.clarityStrength * 100).toInt()}%",
                        value = state.clarityStrength,
                        range = 0f..1f,
                        accentColor = Color(0xFF00E5FF)
                    ) {
                        onStateChanged(state.copy(activePreset = GenrePresetType.CUSTOM, clarityStrength = it))
                    }

                    val balanceLabel = when {
                        state.stereoBalance < -0.05f -> "L ${(-state.stereoBalance * 100).toInt()}%"
                        state.stereoBalance > 0.05f -> "R ${(state.stereoBalance * 100).toInt()}%"
                        else -> "CENTER (0%)"
                    }
                    ParameterSliderRow(
                        label = "Keseimbangan Audio (L / R)",
                        valueText = balanceLabel,
                        value = state.stereoBalance,
                        range = -1f..1f,
                        accentColor = Color(0xFFFFD740)
                    ) {
                        val snapped = if (abs(it) < 0.04f) 0f else it
                        onStateChanged(state.copy(activePreset = GenrePresetType.CUSTOM, stereoBalance = snapped))
                    }
                }
            }

            // COMPRESSOR & LIMITER
            item {
                StudioRackCard(title = "DYNAMICS: MULTI-BAND COMPRESSOR & LIMITER") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Compressor", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Switch(
                            checked = state.compressor.enabled,
                            onCheckedChange = {
                                onStateChanged(
                                    state.copy(
                                        activePreset = GenrePresetType.CUSTOM,
                                        compressor = state.compressor.copy(enabled = it)
                                    )
                                )
                            }
                        )
                    }

                    ParameterSliderRow(
                        label = "Threshold",
                        valueText = "${state.compressor.thresholdDb.toInt()} dB",
                        value = state.compressor.thresholdDb,
                        range = -40f..0f,
                        accentColor = Color(0xFF40C4FF)
                    ) {
                        onStateChanged(
                            state.copy(
                                activePreset = GenrePresetType.CUSTOM,
                                compressor = state.compressor.copy(thresholdDb = it)
                            )
                        )
                    }

                    ParameterSliderRow(
                        label = "Ratio",
                        valueText = "${String.format(Locale.US, "%.1f", state.compressor.ratio)}:1",
                        value = state.compressor.ratio,
                        range = 1f..12f,
                        accentColor = Color(0xFF40C4FF)
                    ) {
                        onStateChanged(
                            state.copy(
                                activePreset = GenrePresetType.CUSTOM,
                                compressor = state.compressor.copy(ratio = it)
                            )
                        )
                    }

                    ParameterSliderRow(
                        label = "Attack / Release",
                        valueText = "${state.compressor.attackMs.toInt()}ms / ${state.compressor.releaseMs.toInt()}ms",
                        value = state.compressor.attackMs,
                        range = 1f..80f,
                        accentColor = Color(0xFF40C4FF)
                    ) { atk ->
                        onStateChanged(
                            state.copy(
                                activePreset = GenrePresetType.CUSTOM,
                                compressor = state.compressor.copy(
                                    attackMs = atk,
                                    releaseMs = (atk * 7.5f).coerceIn(40f, 400f)
                                )
                            )
                        )
                    }

                    HorizontalDivider(color = Color(0xFF263238), modifier = Modifier.padding(vertical = 8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Brickwall Limiter (Anti-Clip)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Switch(
                            checked = state.limiter.enabled,
                            onCheckedChange = {
                                onStateChanged(
                                    state.copy(
                                        activePreset = GenrePresetType.CUSTOM,
                                        limiter = state.limiter.copy(enabled = it)
                                    )
                                )
                            }
                        )
                    }

                    ParameterSliderRow(
                        label = "Ceiling Threshold",
                        valueText = "${String.format(Locale.US, "%.1f", state.limiter.thresholdDb)} dB",
                        value = state.limiter.thresholdDb,
                        range = -12f..0f,
                        accentColor = Color(0xFFFF5252)
                    ) {
                        onStateChanged(
                            state.copy(
                                activePreset = GenrePresetType.CUSTOM,
                                limiter = state.limiter.copy(thresholdDb = it)
                            )
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }

        // DIALOG SIMPAN PRESET MANUAL
        if (showSaveDialog) {
            AlertDialog(
                onDismissRequest = { showSaveDialog = false },
                containerColor = Color(0xFF121920),
                title = {
                    Text(
                        text = "Simpan Preset Manual",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Masukkan nama preset untuk menyimpan seluruh setelan EQ, Parametric, Bass, Clarity, Balance, Compressor, dan Limiter:",
                            color = Color(0xFFB0BEC5),
                            fontSize = 12.sp
                        )
                        OutlinedTextField(
                            value = presetNameInput,
                            onValueChange = { presetNameInput = it },
                            singleLine = true,
                            label = { Text("Nama Preset", color = Color(0xFF90A4AE)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFF00E5FF),
                                unfocusedBorderColor = Color(0xFF37474F),
                                cursorColor = Color(0xFF00E5FF)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val finalName = presetNameInput.trim().ifEmpty {
                                "Custom Preset #${savedManualPresets.size + 1}"
                            }
                            onSaveManualPreset(finalName, null)
                            showSaveDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF00E5FF),
                            contentColor = Color(0xFF090D10)
                        )
                    ) {
                        Text("Simpan", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showSaveDialog = false }) {
                        Text("Batal", color = Color(0xFF90A4AE))
                    }
                }
            )
        }

        // DIALOG KONFIRMASI HAPUS PRESET
        val targetDelete = presetToDelete
        if (targetDelete != null) {
            AlertDialog(
                onDismissRequest = { presetToDelete = null },
                containerColor = Color(0xFF121920),
                title = {
                    Text(
                        text = "Hapus Preset Manual?",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = "Preset '${targetDelete.name}' akan dihapus permanen dari daftar tersimpan.",
                        color = Color(0xFFB0BEC5),
                        fontSize = 13.sp
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            onDeleteManualPreset(targetDelete)
                            presetToDelete = null
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFF5252),
                            contentColor = Color.White
                        )
                    ) {
                        Text("Hapus", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { presetToDelete = null }) {
                        Text("Batal", color = Color(0xFF90A4AE))
                    }
                }
            )
        }
    }
}

private fun updateParametricBand(
    state: DspMasterState,
    index: Int,
    onStateChanged: (DspMasterState) -> Unit,
    transform: (ParametricBand) -> ParametricBand
) {
    val updated = state.parametricBands.toMutableList()
    updated[index] = transform(updated[index])
    onStateChanged(state.copy(activePreset = GenrePresetType.CUSTOM, parametricBands = updated))
}

@Composable
private fun StudioRackCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF10171D), RoundedCornerShape(14.dp))
            .border(1.dp, Color(0xFF1F2D36), RoundedCornerShape(14.dp))
            .padding(14.dp)
    ) {
        Text(
            text = title,
            color = Color(0xFF90A4AE),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        content()
    }
}

@Composable
private fun ParameterSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    accentColor: Color,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, color = Color(0xFFCFD8DC), fontSize = 12.sp)
            Text(text = valueText, color = accentColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = accentColor,
                activeTrackColor = accentColor,
                inactiveTrackColor = Color(0xFF263238)
            )
        )
    }
}

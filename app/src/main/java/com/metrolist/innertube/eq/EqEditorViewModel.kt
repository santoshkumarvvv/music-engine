package com.metrolist.innertube.eq

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Real @HiltViewModel EqEditorViewModel managing EQ bands, presets & enabled toggle.
 */
@HiltViewModel
class EqEditorViewModel @Inject constructor() : ViewModel() {

    private val _enabled = MutableStateFlow(true)
    val enabled: StateFlow<Boolean> = _enabled.asStateFlow()

    private val _selectedPreset = MutableStateFlow("Flat")
    val selectedPreset: StateFlow<String> = _selectedPreset.asStateFlow()

    private val _bands = MutableStateFlow(EqCurve.defaultBands)
    val bands: StateFlow<List<EqBand>> = _bands.asStateFlow()

    fun setEnabled(value: Boolean) {
        _enabled.value = value
        EqualizerService.applyBands(value, _bands.value)
    }

    fun updateBand(index: Int, gainDb: Float) {
        val updated = _bands.value.mapIndexed { i, band ->
            if (i == index) band.copy(gainDb = gainDb.coerceIn(-12f, 12f)) else band
        }
        _bands.value = updated
        _selectedPreset.value = "Custom"
        EqualizerService.applyBands(_enabled.value, updated)
    }

    fun applyPreset(preset: EqPreset) {
        val updated = _bands.value.mapIndexed { i, band ->
            band.copy(gainDb = preset.gainsDb.getOrElse(i) { 0f })
        }
        _bands.value = updated
        _selectedPreset.value = preset.name
        EqualizerService.applyBands(_enabled.value, updated)
    }
}

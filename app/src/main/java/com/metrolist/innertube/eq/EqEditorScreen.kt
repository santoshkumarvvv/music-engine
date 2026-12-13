package com.metrolist.innertube.eq

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.metrolist.innertube.ui.component.IrideFolio
import com.metrolist.innertube.ui.theme.FolioShape
import com.metrolist.innertube.ui.theme.MikasaColors
import com.metrolist.innertube.ui.theme.SatoshiFontFamily
import com.metrolist.innertube.ui.theme.fillSelected
import com.metrolist.innertube.ui.theme.folioTypewriterFontFamily
import com.metrolist.innertube.ui.theme.strokeCard
import com.metrolist.innertube.ui.theme.textPrimary

/**
 * StarSound EqEditorScreen — Pure Black + Crimson Red Parametric/5-Band EQ Editor
 * wired to @HiltViewModel EqEditorViewModel.
 */
@Composable
fun EqEditorScreen(
    bottomContentPadding: Dp,
    onBack: () -> Unit,
    viewModel: EqEditorViewModel = hiltViewModel(),
) {
    val enabled by viewModel.enabled.collectAsStateWithLifecycle()
    val bands by viewModel.bands.collectAsStateWithLifecycle()
    val selectedPreset by viewModel.selectedPreset.collectAsStateWithLifecycle()

    LazyColumn(
        contentPadding = PaddingValues(top = 12.dp, bottom = bottomContentPadding + 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(MikasaColors.PureBlack),
    ) {
        item(key = "eq_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MikasaColors.SurfaceCard)
                            .border(0.6.dp, MaterialTheme.colorScheme.strokeCard, CircleShape),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Text(
                        text = "Equalizer",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = SatoshiFontFamily,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black,
                        ),
                        color = MaterialTheme.colorScheme.textPrimary,
                    )
                }
                Switch(
                    checked = enabled,
                    onCheckedChange = viewModel::setEnabled,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = MikasaColors.RedPrimary,
                    ),
                )
            }
        }

        item(key = "eq_curve") {
            EqualizerResponseCurve(
                bands = bands,
                modifier = Modifier.padding(horizontal = IrideFolio.HorizontalPadding),
            )
        }

        item(key = "eq_presets") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = IrideFolio.HorizontalPadding),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                EqCurve.presets.forEach { preset ->
                    val active = selectedPreset == preset.name
                    Surface(
                        onClick = { viewModel.applyPreset(preset) },
                        shape = FolioShape(10.dp),
                        color = if (active) MaterialTheme.colorScheme.fillSelected else MikasaColors.SurfaceCard,
                        border = BorderStroke(1.dp, if (active) MikasaColors.RedPrimary else MaterialTheme.colorScheme.strokeCard),
                    ) {
                        Text(
                            text = preset.name,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = folioTypewriterFontFamily(),
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = MaterialTheme.colorScheme.textPrimary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        )
                    }
                }
            }
        }

        item(key = "eq_sliders") {
            Surface(
                shape = FolioShape(16.dp),
                color = MikasaColors.SurfaceCard,
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.strokeCard),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = IrideFolio.HorizontalPadding),
            ) {
                Column(modifier = Modifier.padding(vertical = 18.dp, horizontal = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        bands.forEachIndexed { idx, band ->
                            VerticalGainSlider(
                                band = band,
                                onGainChange = { viewModel.updateBand(idx, it) },
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                }
            }
        }
    }
}

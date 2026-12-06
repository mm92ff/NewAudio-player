package com.example.newaudio.feature.player.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.core.os.ConfigurationCompat
import com.example.newaudio.R
import com.example.newaudio.util.Constants.Playback.NORMAL_SPEED_TENTHS
import com.example.newaudio.util.Constants.Playback.VIDEO_SPEED_TENTHS
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

@Composable
internal fun VideoPlaybackSpeedButton(
    speed: Float,
    onSpeedChange: (Int) -> Unit,
    onPickerVisibilityChange: (Boolean) -> Unit = {}
) {
    var expanded by remember { mutableStateOf(false) }
    val currentTenths = (speed * 10).roundToInt()
    var pendingTenths by remember(currentTenths, expanded) {
        mutableIntStateOf(currentTenths.coerceIn(VIDEO_SPEED_TENTHS))
    }
    val locale = ConfigurationCompat.getLocales(LocalConfiguration.current)[0] ?: Locale.getDefault()
    val format = remember(locale) {
        NumberFormat.getNumberInstance(locale).apply { maximumFractionDigits = 1 }
    }
    val label = stringResource(R.string.video_playback_speed)
    val currentLabel = "${format.format(speed.toDouble())}×"
    val pendingLabel = "${format.format(pendingTenths / 10.0)}×"

    Box {
        IconButton(
            onClick = {
                expanded = true
                onPickerVisibilityChange(true)
            },
            modifier = Modifier.semantics {
                contentDescription = label
                stateDescription = currentLabel
            }
        ) {
            Text(currentLabel, modifier = Modifier.clearAndSetSemantics {})
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
                onPickerVisibilityChange(false)
            }
        ) {
            Column(Modifier.width(232.dp).padding(horizontal = 16.dp)) {
                Text(label, style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = pendingTenths.toFloat(),
                    onValueChange = { pendingTenths = it.roundToInt() },
                    onValueChangeFinished = {
                        if (pendingTenths != currentTenths) onSpeedChange(pendingTenths)
                    },
                    valueRange = VIDEO_SPEED_TENTHS.first.toFloat()..VIDEO_SPEED_TENTHS.last.toFloat(),
                    steps = VIDEO_SPEED_TENTHS.last - VIDEO_SPEED_TENTHS.first - 1,
                    modifier = Modifier.semantics {
                        contentDescription = label
                        stateDescription = pendingLabel
                    }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(pendingLabel, style = MaterialTheme.typography.titleMedium)
                    TextButton(
                        onClick = {
                            pendingTenths = NORMAL_SPEED_TENTHS
                            onSpeedChange(NORMAL_SPEED_TENTHS)
                        },
                        enabled = pendingTenths != NORMAL_SPEED_TENTHS
                    ) {
                        Text(stringResource(R.string.video_reset_playback_speed))
                    }
                }
            }
        }
    }
}

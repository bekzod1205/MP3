package uz.gita.bekzod1205.mp3.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MusicProgressSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier
) {
    val thumbColor = MaterialTheme.colorScheme.primary
    val inactiveColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f)
    val activeColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)

    Slider(
        value = value,
        onValueChange = onValueChange,
        onValueChangeFinished = onValueChangeFinished,
        valueRange = valueRange,
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp),
        colors = SliderDefaults.colors(
            thumbColor = Color.Transparent,
            activeTrackColor = Color.Transparent,
            inactiveTrackColor = Color.Transparent
        ),
        thumb = {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .shadow(6.dp, CircleShape)
                    .background(thumbColor, CircleShape)
            )
        },
        track = { sliderPositions ->
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
            ) {
                val trackHeight = size.height
                val trackWidth = size.width
                val radius = trackHeight / 2

                // Inactive track
                drawRoundRect(
                    color = inactiveColor,
                    cornerRadius = CornerRadius(radius, radius),
                    size = Size(trackWidth, trackHeight),
                    topLeft = Offset(0f, center.y - radius)
                )

                // Active track
                drawRoundRect(
                    color = activeColor,
                    cornerRadius = CornerRadius(radius, radius),
                    size = Size(trackWidth * sliderPositions.valueRange.endInclusive, trackHeight),
                    topLeft = Offset(0f, center.y - radius)
                )
            }
        }
    )
}

package uz.gita.bekzod1205.mp3.presentation.screen.music_detail

import android.os.Parcelable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.hilt.getViewModel
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import coil.compose.AsyncImage
import kotlinx.parcelize.Parcelize
import org.orbitmvi.orbit.compose.collectAsState
import uz.gita.bekzod1205.mp3.R
import uz.gita.bekzod1205.mp3.data.model.MusicData
import uz.gita.bekzod1205.mp3.ui.component.MusicProgressSlider
import uz.gita.bekzod1205.mp3.ui.theme.MP3Theme
import uz.gita.bekzod1205.mp3.utils.convertToMMSS
import uz.gita.bekzod1205.mp3.utils.toMinuteSecond

@Parcelize
class MusicDetailScreen(private val index: Int) : Screen, Parcelable {

    @Composable
    override fun Content() {
        val viewModel: MusicDetailScreenContract.ViewModel =
            getViewModel<MusicDetailScreenViewModel>()
        val uiState = viewModel.collectAsState().value

        LaunchedEffect(Unit) {
            viewModel.onEventDispatcher(
                MusicDetailScreenContract.Intent.LoadData(index)
            )
        }

        MP3Theme {
            uiState.musicData?.let {
                MusicDetailScreenContent(
                    it, viewModel::onEventDispatcher, uiState
                )
            }
        }
    }
}

@Composable
private fun MusicDetailScreenContent(
    musicData: MusicData,
    onEventDispatcher: (MusicDetailScreenContract.Intent) -> Unit = {},
    uiState: MusicDetailScreenContract.UIState,
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
    ) { paddingValues ->
        val navigator = LocalNavigator.currentOrThrow
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {

            Box(
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowLeft,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(20.dp)
                        .clickable { navigator.pop() })
                Text(
                    text = "Music Player",
                    style = MaterialTheme.typography.titleMedium.copy(color = MaterialTheme.colorScheme.onPrimary),
                    modifier = Modifier.align(Alignment.Center)
                )
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = null,
                    modifier = Modifier
                        .size(20.dp)
                        .align(Alignment.CenterEnd)
                )
            }

            AsyncImage(
                model = musicData.photoUri,
                contentDescription = null,
                modifier = Modifier
                    .size(280.dp)
                    .clip(RoundedCornerShape(16.dp)),
                error = painterResource(R.drawable.img)
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = musicData.title, style = MaterialTheme.typography.titleLarge.copy(
                        color = Color.Black
                    ), maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Bold
                )
                Text(
                    text = musicData.artist, style = MaterialTheme.typography.bodySmall.copy(
                        color = Color.Black.copy(alpha = 0.7f)
                    ), maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.W400
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {

                var slider by remember { mutableStateOf<Float?>(null) }
                var isUserInteracting by remember { mutableStateOf(false) }

                val durationMs = musicData.duration.toLong()
                val progressMs = uiState.progress
                val progressFraction = if (durationMs > 0L) {
                    progressMs.toFloat() / durationMs.toFloat()
                } else 0f

                MusicProgressSlider(
                    value = slider ?: progressFraction,
                    onValueChange = {
                        slider = it
                        isUserInteracting = true
                    },
                    onValueChangeFinished = {
                        slider?.let { finalFraction ->
                            onEventDispatcher(
                                MusicDetailScreenContract.Intent.ChangeProgress(
                                    finalFraction,
                                    musicData.duration.toLong()
                                )
                            )
                        }
                        isUserInteracting = false
                    },
                    valueRange = 0f..1f,
                    modifier = Modifier.fillMaxWidth()
                )
                LaunchedEffect(uiState.progress, isUserInteracting) {
                    if (!isUserInteracting) slider = null
                }

                Spacer(Modifier.height(8.dp))

                val displayedMs =
                    slider?.let { (it * durationMs).toLong().coerceIn(0L, durationMs) }
                        ?: progressMs

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = displayedMs.toLong().convertToMMSS(),
                        color = Color.Black.copy(alpha = 0.6f),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = musicData.duration.toMinuteSecond(),
                        color = Color.Black.copy(alpha = 0.6f),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painterResource(R.drawable.ic_prev),
                    null,
                    tint = Color.Black,
                    modifier = Modifier
                        .size(24.dp)
                        .clickable {
                            onEventDispatcher(MusicDetailScreenContract.Intent.Prev)
                        })
                Icon(
                    painter = painterResource(
                        if (uiState.isPlaying) R.drawable.ic_play
                        else R.drawable.ic_pause
                    ), contentDescription = null, modifier = Modifier
                        .size(34.dp)
                        .clickable {
                            onEventDispatcher(MusicDetailScreenContract.Intent.PlayPause)
                        }, tint = Color.Black
                )
                Icon(
                    painterResource(R.drawable.ic_next),
                    null,
                    modifier = Modifier
                        .size(24.dp)
                        .clickable {
                            onEventDispatcher(MusicDetailScreenContract.Intent.Next)
                        },
                    tint = Color.Black
                )
            }
        }
    }
}
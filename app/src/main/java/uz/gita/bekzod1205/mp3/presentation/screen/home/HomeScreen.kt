package uz.gita.bekzod1205.mp3.presentation.screen.home

import android.annotation.SuppressLint
import android.content.Context
import android.media.MediaPlayer
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import coil.compose.AsyncImage
import uz.gita.bekzod1205.mp3.R
import uz.gita.bekzod1205.mp3.data.model.MusicData
import uz.gita.bekzod1205.mp3.ui.theme.MP3Theme
import androidx.core.net.toUri
import cafe.adriel.voyager.hilt.getViewModel
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import org.orbitmvi.orbit.compose.collectAsState
import uz.gita.bekzod1205.mp3.presentation.screen.music_detail.MusicDetailScreen

class HomeScreen : Screen {

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val viewModel: HomeScreenContract.ViewModel = getViewModel<HomeScreenViewModel>()
        val uiState = viewModel.collectAsState().value
        val navigator = LocalNavigator.currentOrThrow
        LaunchedEffect(Unit) {
            viewModel.onEventDispatcher(HomeScreenContract.Intent.LoadData)
        }
        MP3Theme {
            Scaffold(
                modifier = Modifier.fillMaxSize(), topBar = {
                    TopAppBar(
                        title = {
                            Text(
                                text = "MP3 Player", fontWeight = FontWeight.Bold
                            )
                        })
                }) { innerPadding ->
                Column(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                ) {
                    LazyColumn(
                        modifier = Modifier.weight(1f)
                    ) {
                        items(uiState.musicList.size) {
                            MusicItem(
                                musicData = uiState.musicList[it],
                                onClick = {
                                    navigator.push(MusicDetailScreen(it))
                                }
                            )
                        }
                    }
//                    if (currentMusic != null) {
//                        Box(
//                            modifier = Modifier
//                                .fillMaxWidth()
//                                .height(1.dp)
//                                .background(Color.Gray),
//                        )
//                        MusicPlayer(context, currentMusic!!)
//                    }
                }
            }
        }
    }
}

@Composable
private fun MusicItem(
    musicData: MusicData, onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .clickable {
                onClick?.invoke()
            }) {
        AsyncImage(
            model = musicData.photoUri,
            contentDescription = null,
            modifier = Modifier
                .padding(8.dp)
                .size(50.dp)
                .clip(
                    shape = RoundedCornerShape(10.dp)
                ),
            error = painterResource(R.drawable.img),
            placeholder = painterResource(R.drawable.img),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .align(Alignment.CenterVertically)
        ) {
            Text(
                modifier = Modifier.padding(horizontal = 10.dp),
                text = musicData.title,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                fontSize = 22.sp
            )
            Text(
                modifier = Modifier.padding(horizontal = 10.dp),
                text = musicData.artist,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
                color = Color.Gray,
                fontSize = 16.sp
            )
        }
        Text(
            modifier = Modifier.align(Alignment.CenterVertically),
            text = formatMillis(musicData.duration.toLong())
        )
    }
}

@SuppressLint("DefaultLocale")
fun formatMillis(millis: Long): String {
    val minutes = (millis / 1000) / 60
    val seconds = (millis / 1000) % 60
    return String.format("%d:%02d", minutes, seconds)
}

@Composable
fun MusicPlayer(context: Context, musicData: MusicData) {
    var isPlaying by remember { mutableStateOf(true) }
    var mediaPlayer: MediaPlayer? by remember { mutableStateOf(null) }

    DisposableEffect(musicData.dataUri.toUri()) {
        mediaPlayer = MediaPlayer.create(context, musicData.dataUri.toUri())
        onDispose {
            mediaPlayer?.release()
        }
    }
    if (isPlaying) {
        mediaPlayer?.start()
    } else {
        mediaPlayer?.pause()
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp)
    ) {
        AsyncImage(
            model = musicData.photoUri,
            contentDescription = null,
            modifier = Modifier
                .padding(8.dp)
                .size(50.dp)
                .clip(
                    shape = RoundedCornerShape(10.dp)
                ),
            error = painterResource(R.drawable.img),
            placeholder = painterResource(R.drawable.img),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .align(Alignment.CenterVertically)
        ) {
            Text(
                modifier = Modifier.padding(horizontal = 10.dp),
                text = musicData.title,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                fontSize = 20.sp
            )
            Text(
                modifier = Modifier.padding(horizontal = 10.dp),
                text = musicData.artist,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
                color = Color.Gray,
                fontSize = 16.sp
            )
        }
        Image(
            painter = painterResource(id = if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play),
            contentDescription = null,
            modifier = Modifier
                .size(40.dp)
                .align(Alignment.CenterVertically)
                .clickable {
                    isPlaying = !isPlaying
                }
        )
    }
}

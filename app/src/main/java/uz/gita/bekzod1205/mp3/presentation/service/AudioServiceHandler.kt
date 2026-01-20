package uz.gita.bekzod1205.mp3.presentation.service

import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import uz.gita.bekzod1205.mp3.data.model.AudioState
import uz.gita.bekzod1205.mp3.data.model.PlayerEvent
import uz.gita.bekzod1205.mp3.utils._audioListFlow
import javax.inject.Inject
import kotlin.text.toLong

class AudioServiceHandler @Inject constructor(
    private val exoPlayer: ExoPlayer
) : Player.Listener {


    private val _audioState: MutableStateFlow<AudioState> = MutableStateFlow(AudioState.Initial)

    val audioState: StateFlow<AudioState> = _audioState.asStateFlow()

    private var job: Job? = null

    private val _isPlayingFlow = MutableStateFlow(false)
    val isPlayingFlow: StateFlow<Boolean> = _isPlayingFlow.asStateFlow()

    private val scope = CoroutineScope(Dispatchers.Main + Job())

    init {
        exoPlayer.addListener(this)
        _audioListFlow.onEach { list ->
            exoPlayer.setMediaItems(list.map {
                MediaItem.Builder()
                    .setUri(it.dataUri)
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setAlbumArtist(it.artist)
                            .setDisplayTitle(it.title)
                            .setSubtitle(it.title)
                            .build()
                    ).build()
            })
            exoPlayer.prepare()
        }.launchIn(scope)
    }

    override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
        val newIndex = exoPlayer.currentMediaItemIndex
        _audioState.value = AudioState.CurrentPlaying(newIndex)
        _isPlayingFlow.value = exoPlayer.isPlaying

        if (exoPlayer.isPlaying) {
            scope.launch {
                startProgressUpdate()
            }
        }
        super.onMediaItemTransition(mediaItem, reason)
    }


    fun onPlayerEvents(
        playerEvent: PlayerEvent, selectAudiIndex: Int = -1,
        seekPosition: Long = 0,
    ) {
        scope.launch {
            when (playerEvent) {
                PlayerEvent.Backward -> exoPlayer.seekBack()
                PlayerEvent.Forward -> exoPlayer.seekForward()
                PlayerEvent.PlayPause -> playOrPause()
                PlayerEvent.SeekTo -> exoPlayer.seekTo(seekPosition)
                PlayerEvent.SeekToNext -> exoPlayer.seekToNext()
                PlayerEvent.SeekToPrev -> exoPlayer.seekToPrevious()
                PlayerEvent.SelectedAudioChange -> {
                    when (selectAudiIndex) {
                        exoPlayer.currentMediaItemIndex -> {
                            playOrPause()
                        }

                        else -> {
                            exoPlayer.seekToDefaultPosition(selectAudiIndex)
                            _audioState.value = AudioState.Playing(isPlaying = true)
                            exoPlayer.playWhenReady = true
                            startProgressUpdate()
                        }
                    }
                }

                PlayerEvent.Stop -> stopProgressUpdate()
                is PlayerEvent.UpdateProgress -> {
                    exoPlayer.seekTo((exoPlayer.duration * playerEvent.newProgress).toLong())
                }
            }
        }
    }

    override fun onPlaybackStateChanged(playbackState: Int) {
        when (playbackState) {
            ExoPlayer.STATE_BUFFERING -> _audioState.value =
                AudioState.Buffering(exoPlayer.currentPosition)

            ExoPlayer.STATE_READY -> _audioState.value =
                AudioState.Ready(exoPlayer.duration)
        }
    }

    override fun onIsPlayingChanged(isPlaying: Boolean) {
        _audioState.value = AudioState.Playing(isPlaying = isPlaying)
        _audioState.value = AudioState.CurrentPlaying(exoPlayer.currentMediaItemIndex)
        if (isPlaying) {
            scope.launch {
                startProgressUpdate()
            }
        } else {
            stopProgressUpdate()
        }
        super.onIsPlayingChanged(isPlaying)
    }

    private suspend fun playOrPause() {
        if (exoPlayer.isPlaying) {
            exoPlayer.pause()
            stopProgressUpdate()
        } else {
            exoPlayer.play()
            _audioState.value = AudioState.Playing(
                isPlaying = true
            )
            startProgressUpdate()
        }
    }

    private suspend fun startProgressUpdate() = job.run {
        while (true) {
            delay(500)
            _audioState.value = AudioState.Progress(exoPlayer.currentPosition)
        }
    }

    private fun stopProgressUpdate() {
        job?.cancel()
        _audioState.value = AudioState.Playing(isPlaying = true)
    }

}
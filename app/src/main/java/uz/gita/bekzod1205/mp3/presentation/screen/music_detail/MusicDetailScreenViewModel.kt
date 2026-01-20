package uz.gita.bekzod1205.mp3.presentation.screen.music_detail

import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import okhttp3.internal.concurrent.formatDuration
import org.orbitmvi.orbit.viewmodel.container
import uz.gita.bekzod1205.mp3.data.model.AudioState
import uz.gita.bekzod1205.mp3.data.model.PlayerEvent
import uz.gita.bekzod1205.mp3.domain.repository.AppRepository
import uz.gita.bekzod1205.mp3.presentation.service.AudioService
import uz.gita.bekzod1205.mp3.presentation.service.AudioServiceHandler
import uz.gita.bekzod1205.mp3.utils._currentAudioFlow
import javax.inject.Inject
import kotlin.jvm.java


@HiltViewModel
class MusicDetailScreenViewModel @Inject constructor(
    val repository: AppRepository,
    val audioServiceHandler: AudioServiceHandler,
    @ApplicationContext private val context: Context
) : ViewModel(),
    MusicDetailScreenContract.ViewModel {

    private var isServiceRunning: Boolean = false
    override val container =
        container<MusicDetailScreenContract.UIState, MusicDetailScreenContract.SideEffect>(
            MusicDetailScreenContract.UIState(null, false)
        )

    init {
        intent {
            _currentAudioFlow.collect {
                reduce {
                    state.copy(musicData = it)
                }
            }
        }
        audioServiceHandler.audioState.onEach { mediaState ->
            when (mediaState) {
                is AudioState.Initial -> {}
                is AudioState.Buffering -> {
                    calculateProgressValue(mediaState.progress)
                }

                is AudioState.Playing -> {}
                is AudioState.Progress -> calculateProgressValue(mediaState.progress)
                is AudioState.Ready -> {
                    intent {
                        reduce {
                            state.copy(
                                duration = mediaState.duration
                            )
                        }
                    }
                }

                is AudioState.CurrentPlaying -> intent {
                }
            }
        }.launchIn(viewModelScope)
    }

    private fun calculateProgressValue(currentProgress: Long) = intent {
        reduce {
            this.state.copy(
                progress = currentProgress.toFloat()
            )
        }
    }

    override fun onEventDispatcher(intent: MusicDetailScreenContract.Intent) {
        when (intent) {
            is MusicDetailScreenContract.Intent.LoadData -> {
                intent {
                    startService()
                    audioServiceHandler.onPlayerEvents(
                        PlayerEvent.SelectedAudioChange,
                        intent.index
                    )
                    audioServiceHandler.onPlayerEvents(PlayerEvent.PlayPause)
                }
            }

            MusicDetailScreenContract.Intent.PlayPause -> {
                audioServiceHandler.onPlayerEvents(PlayerEvent.PlayPause)
                intent {
                    reduce {
                        state.copy(isPlaying = !state.isPlaying)
                    }
                }
            }

            MusicDetailScreenContract.Intent.Next -> {
                audioServiceHandler.onPlayerEvents(PlayerEvent.SeekToNext)
                audioServiceHandler.onPlayerEvents(
                    PlayerEvent.SelectedAudioChange,
                )
                intent {
                    reduce {
                        state.copy(isPlaying = false)
                    }
                }
            }

            MusicDetailScreenContract.Intent.Prev -> {
                audioServiceHandler.onPlayerEvents(PlayerEvent.SeekToPrev)
            }

            is MusicDetailScreenContract.Intent.ChangeProgress -> {
                audioServiceHandler.onPlayerEvents(
                    playerEvent = PlayerEvent.SeekTo,
                    seekPosition = (intent.duration * intent.progress).toLong()
                )
                intent {
                    reduce {
                        state.copy(progress = intent.progress)
                    }
                }
            }
        }
    }

    private fun startService() {
        if (!isServiceRunning) {
            val intent = Intent(context, AudioService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
            isServiceRunning = true
        }
    }
}
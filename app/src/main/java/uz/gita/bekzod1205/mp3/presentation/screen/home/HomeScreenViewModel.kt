package uz.gita.bekzod1205.mp3.presentation.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import org.orbitmvi.orbit.viewmodel.container
import uz.gita.bekzod1205.mp3.data.model.AudioState
import uz.gita.bekzod1205.mp3.domain.repository.AppRepository
import uz.gita.bekzod1205.mp3.presentation.service.AudioServiceHandler
import uz.gita.bekzod1205.mp3.utils._audioListFlow
import uz.gita.bekzod1205.mp3.utils._currentAudioFlow
import javax.inject.Inject

@HiltViewModel
class HomeScreenViewModel @Inject constructor(
    private val repository: AppRepository,
    private val handler: AudioServiceHandler
) : ViewModel(), HomeScreenContract.ViewModel {
    init {
        viewModelScope.launch{
            repository.loadMusics()

            handler.audioState.collect {
                when(it){
                    is AudioState.Buffering -> {

                    }
                    is AudioState.CurrentPlaying -> {
                        _currentAudioFlow.emit(_audioListFlow.value[it.mediaItemIndex])
                    }
                    AudioState.Initial -> {

                    }
                    is AudioState.Playing -> {

                    }
                    is AudioState.Progress -> {

                    }
                    is AudioState.Ready -> {

                    }
                }
            }
        }
    }
    override fun onEventDispatcher(intent: HomeScreenContract.Intent) {
        intent {
            when (intent) {
                is HomeScreenContract.Intent.LoadData -> {
                    _audioListFlow.collect {
                        reduce {
                            state.copy(musicList = it)
                        }
                    }
                }
            }
        }
    }

    override val container = container<HomeScreenContract.UIState, HomeScreenContract.SideEffect>(
        HomeScreenContract.UIState(emptyList())
    )
}
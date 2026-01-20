package uz.gita.bekzod1205.mp3.presentation.screen.music_detail

import org.orbitmvi.orbit.ContainerHost
import uz.gita.bekzod1205.mp3.data.model.MusicData

interface MusicDetailScreenContract {
    interface ViewModel : ContainerHost<UIState, SideEffect> {
        fun onEventDispatcher(intent: Intent)
    }

    data class UIState(
        val musicData: MusicData?,
        val isPlaying: Boolean,
        val duration: Long = 0,
        val progress: Float = 0f
    )

    interface SideEffect

    interface Intent {
        data class LoadData(
            val index: Int
        ) : Intent

        data object PlayPause : Intent
        data object Next : Intent
        data object Prev : Intent
        data class ChangeProgress(
            val progress: Float,
            val duration: Long
        ) : Intent
    }
}
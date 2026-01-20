package uz.gita.bekzod1205.mp3.presentation.screen.home

import org.orbitmvi.orbit.ContainerHost
import uz.gita.bekzod1205.mp3.data.model.MusicData

interface HomeScreenContract {
    interface ViewModel : ContainerHost<UIState, SideEffect> {
        fun onEventDispatcher(intent: Intent)
    }

    data class UIState(
        val musicList: List<MusicData>
    )

    interface SideEffect

    interface Intent {
        data object LoadData : Intent

    }
}
package uz.gita.bekzod1205.mp3.domain.repository

import uz.gita.bekzod1205.mp3.data.model.MusicData

interface AppRepository {
    suspend fun loadMusics(): List<MusicData>
}
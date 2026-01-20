package uz.gita.bekzod1205.mp3.data.model

import android.net.Uri

data class MusicData(
    val id: Long,
    val title: String,
    val artist: String,
    val dataUri: String,
    val photoUri:Uri,
    val duration: String
)

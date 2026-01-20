package uz.gita.bekzod1205.mp3.data.repository

import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import dagger.hilt.android.qualifiers.ApplicationContext
import uz.gita.bekzod1205.mp3.data.model.MusicData
import uz.gita.bekzod1205.mp3.domain.repository.AppRepository
import uz.gita.bekzod1205.mp3.utils._audioListFlow
import javax.inject.Inject

class AppRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : AppRepository {
    override suspend fun loadMusics(): List<MusicData> {
        val musicList = mutableListOf<MusicData>()
        val collectionUri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        else MediaStore.Audio.Media.EXTERNAL_CONTENT_URI

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATA
        )
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        val sortOrder = "${MediaStore.Audio.Media.TITLE} ASC"

        context.contentResolver.query(collectionUri, projection, selection, null, sortOrder)
            ?.use { cursor ->
                val idColumnName = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleColumnName = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistColumnName = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val dataUriColumnName = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
                val durationColumnName =
                    cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                val photoUriColumnName =
                    cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idColumnName)
                    val title = cursor.getString(titleColumnName)
                    val artist = cursor.getString(artistColumnName)
                    val albumId = cursor.getLong(photoUriColumnName)
                    val dataUri = cursor.getString(dataUriColumnName)
                    val duration = cursor.getLong(durationColumnName)
                    val photo = Uri.parse("content://media/external/audio/albumart/$albumId")
                    musicList.add(
                        MusicData(
                            id = id,
                            title,
                            artist,
                            dataUri,
                            photo,
                            duration.toString()
                        )
                    )
                }
            }
        _audioListFlow.emit(musicList)
        return musicList
    }
}
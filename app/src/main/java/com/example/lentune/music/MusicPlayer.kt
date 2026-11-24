package com.example.lentune.music
import android.content.Context
import androidx.compose.material3.FabPosition
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.media3.exoplayer.ExoPlayer
import com.example.lentune.music.Track
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.media3.common.C
import androidx.media3.exoplayer.source.ClippingMediaSource
import com.example.lentune.music.MusicLibrary
import com.google.common.base.Objects

class MusicPlayer (context: Context){
    val appcontext = context.applicationContext
    private val player = ExoPlayer.Builder(appcontext).build()
    var currentindex by mutableStateOf(0)
        private set
    var isactive by mutableStateOf(false)
        private set
    var currentpose by mutableStateOf(0L)
        private set
    var timemusic by mutableStateOf(0L)
        private set

    private val listener = object : Player.Listener{
        override fun onIsPlayingChanged(isPlaying: Boolean){
            if (isPlaying){
                isactive = true
            }
            else{
                isactive = false
            }
        }
        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int){
            val duration = player.duration
            if (duration != C.TIME_UNSET){
                timemusic = duration
            }
            currentindex = player.currentMediaItemIndex
        }
        override fun onPlaybackStateChanged(state: Int){
            if (state == Player.STATE_READY) {
                val duration = player.duration
                if (duration != C.TIME_UNSET){
                    timemusic = duration
                }
            }
        }
    }

    init {
        player.addListener(listener)
    }
    fun playPause(){
        if (player.isPlaying)
            player.pause()
        else
            player.play()
    }
    fun next(){
        player.seekToNextMediaItem()
    }
    fun previous(){
        player.seekToPrevious()
    }
    fun moove( positionEnMs: Long){
            player.seekTo(positionEnMs)
    }
    fun actupos(){
        currentpose = player.currentPosition
        val duration = player.duration
        if (duration != C.TIME_UNSET){
            timemusic = duration
        }
    }


    fun release(){
        player.release()
    }
    fun jouer(index: Int){
        player.seekTo(index, 0L) // 0L c'est pour le timecode
        player.prepare()
        player.play()
    }
    fun charger(track: List<Track>){
        val item = track.map({val chemin = MusicLibrary.cheminmusic(it)
            MediaItem.fromUri(chemin)})
        player.setMediaItems(item)
        currentindex = 0
        player.repeatMode = Player.REPEAT_MODE_ALL
        player.prepare()
    }


}
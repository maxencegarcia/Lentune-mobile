package com.example.lentune.music
import android.content.Context
import androidx.compose.material3.FabPosition
import androidx.media3.exoplayer.ExoPlayer
import com.example.lentune.music.Track
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import com.example.lentune.music.MusicLibrary

class MusicPlayer (context: Context){
    val appcontext = context.applicationContext
    private val player = ExoPlayer.Builder(appcontext).build()
    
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
        player.repeatMode = Player.REPEAT_MODE_ALL
        player.prepare()
    }


}
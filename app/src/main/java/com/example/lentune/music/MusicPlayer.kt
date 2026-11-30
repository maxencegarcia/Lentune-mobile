package com.example.lentune.music

import android.content.ComponentName
import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors

class MusicPlayer (context: Context){
    val appcontext = context.applicationContext
    // private val player = ExoPlayer.Builder(appcontext).build()
    private var controller: MediaController? =null
    private lateinit var controllerfuture: ListenableFuture<MediaController>
    var currentindex by mutableStateOf(0)
        private set
    var isactive by mutableStateOf(false)
        private set
    var currentpose by mutableStateOf(0L)
        private set
    var timemusic by mutableStateOf(0L)
        private set
    private var pendingTracks: List<Track>? = null
    private var sizetrack = 2 // 2 c'est juste pour proteger d'une erreur si jamais je met 0
    var random by mutableStateOf(true)
        private set
    private var valuerandom = 0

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
            val player = controller ?: return
            val duration = player.duration
            if (duration != C.TIME_UNSET){
                timemusic = duration
            }
            currentindex = player.currentMediaItemIndex
            if (random == true){
                player.shuffleModeEnabled =true
            }
            else
                player.shuffleModeEnabled = false
        }
        override fun onPlaybackStateChanged(state: Int){
            val player = controller ?: return
            if (state == Player.STATE_READY) {
                val duration = player.duration
                if (duration != C.TIME_UNSET){
                    timemusic = duration
                }
            }
        }
    }

    // modif pour fonctionner plus tard en back
    init {
        val sessionToken = SessionToken(
            appcontext,
            ComponentName(appcontext, PlaybackService::class.java)
        )

        controllerfuture = MediaController.Builder(
            appcontext,
            sessionToken
        ).buildAsync()

        controllerfuture.addListener({
            controller = controllerfuture.get()

            // On ajoute le liste une fois co
            controller?.addListener(listener)
            controller?.let { player ->
                currentindex = player.currentMediaItemIndex
                isactive = player.isPlaying
                currentpose = player.currentPosition

                if (player.duration != C.TIME_UNSET) {
                    timemusic = player.duration
                }
            }

            // recup état actuel
            controller?.let { player ->
                currentindex = player.currentMediaItemIndex
                isactive = player.isPlaying
                currentpose = player.currentPosition

                if (player.duration != C.TIME_UNSET) {
                    timemusic = player.duration
                }
            }
            pendingTracks?.let { tracks ->
                charger(tracks)
                pendingTracks = null
            }

        },  MoreExecutors.directExecutor())
    }
    fun playPause(){
        val player = controller ?: return
        if (player.isPlaying)
            player.pause()
        else
            player.play()
    }
    fun next(){
        val player = controller ?: return
        if (random == true){
            valuerandom = (0 until sizetrack).random()
            player.seekTo(valuerandom, 0)
        }else
            player.seekToNextMediaItem()
    }
    fun previous(){
        val player = controller ?: return
        if (random == true){
            valuerandom = (0 until sizetrack).random()
            player.seekTo(valuerandom, 0)
        }else
            player.seekToPrevious()
    }
    fun moove( positionEnMs: Long){
        val player = controller ?: return
        player.seekTo(positionEnMs)
    }
    fun actupos(){
        val player = controller ?: return
        currentpose = player.currentPosition
        val duration = player.duration
        if (duration != C.TIME_UNSET){
            timemusic = duration
        }
    }

    fun toggleRandom(){
        random = !random
        controller?.shuffleModeEnabled = random
    }
    fun release() {
        controller?.removeListener(listener)
        MediaController.releaseFuture(controllerfuture)
        controller = null
    }
    fun jouer(index: Int){
        val player = controller ?: return
        if (index !in 0 until player.mediaItemCount) return
        player.seekTo(index, 0L) // 0L c'est pour le timecode
        player.prepare()
        player.play()
    }
    fun charger(track: List<Track>){
        val player = controller
        if (player == null){
            pendingTracks = track
            return
        }
        val item = track.map({val chemin = MusicLibrary.cheminmusic(it)
            MediaItem.fromUri(chemin)})
        player.setMediaItems(item)
        currentindex = 0
        sizetrack = track.size
        player.repeatMode = Player.REPEAT_MODE_ALL
        player.prepare()
    }
    fun ajouter(track: Track) {
        val player = controller ?: return
        player.addMediaItem(MediaItem.fromUri(MusicLibrary.cheminmusic(track)))
        sizetrack = player.mediaItemCount
    }


}
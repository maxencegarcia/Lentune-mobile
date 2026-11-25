package com.example.lentune.music
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.google.common.util.concurrent.Service

class PlaybackService : MediaSessionService(){

    private lateinit var player: ExoPlayer
    private lateinit var mediaSession: MediaSession
    override fun onCreate() {
        super.onCreate()
        val audioattribute = AudioAttributes.Builder().setUsage(C.USAGE_MEDIA).build()
        player = ExoPlayer.Builder(this).setHandleAudioBecomingNoisy(true).setAudioAttributes(audioattribute, true).build()
        mediaSession = MediaSession.Builder(this, player).build()
    }

    // c'est pour donner acces a la session au controller
    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession {
        return mediaSession
    }

    override fun onDestroy() {
        mediaSession.release()
        player.release()
        super.onDestroy()
    }
}
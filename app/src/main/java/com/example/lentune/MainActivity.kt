
package com.example.lentune

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.lentune.downloader.MusicDownloader
import com.example.lentune.music.MusicLibrary
import com.example.lentune.music.MusicPlayer
import com.example.lentune.music.MusicScreen
import com.example.lentune.ui.theme.LentuneTheme

class MainActivity : ComponentActivity() {

    private lateinit var musicPlayer: MusicPlayer
    private lateinit var musicDownloader: MusicDownloader

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        musicPlayer = MusicPlayer(this)
        musicPlayer.charger(MusicLibrary.morceaux)
        musicPlayer.jouer(0)
        musicDownloader = MusicDownloader(this)
//        musicDownloader.downloadFromurl("https://archive.org/details/ttb2026-09-06.ca-14.flac/01-Don't+Let+Me+Slide.flac")

        enableEdgeToEdge()

        setContent {
            LentuneTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->

                    MusicScreen(
                        musicPlayer = musicPlayer,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        musicPlayer.release()
    }
}

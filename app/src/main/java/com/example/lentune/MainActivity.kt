
package com.example.lentune

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.lentune.music.MusicLibrary
import com.example.lentune.music.MusicPlayer
import com.example.lentune.ui.theme.LentuneTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private lateinit var musicPlayer: MusicPlayer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        musicPlayer = MusicPlayer(this)
        musicPlayer.charger(MusicLibrary.morceaux)
        musicPlayer.jouer(0)

        enableEdgeToEdge()

        setContent {
            LentuneTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->

                    LaunchedEffect(musicPlayer.isactive) {
                        while (musicPlayer.isactive) {
                            musicPlayer.actupos()
                            delay(500)
                        }
                    }

                    val track = MusicLibrary.morceaux
                        .getOrNull(musicPlayer.currentindex)

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        // Info morceaux
                        if (track != null) {
                            Text(text = track.titre)

                            track.artiste?.let {
                                Text(text = it)
                            }
                        } else {
                            Text("Aucun morceau")
                        }

                        // pos et format
                        Text(
                            text = "${formatTime(musicPlayer.currentpose)} / " +
                                    formatTime(musicPlayer.timemusic)
                        )

                        // Commandes pour music
                        Row(
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { musicPlayer.previous() }
                            ) {
                                Text("Précédent")
                            }

                            Button(
                                onClick = { musicPlayer.playPause() }
                            ) {
                                Text(
                                    if (musicPlayer.isactive) "Pause"
                                    else "Lecture"
                                )
                            }

                            Button(
                                onClick = { musicPlayer.next() }
                            ) {
                                Text("Suivant")
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        musicPlayer.release()
    }
}

// conversion millisecondes vers mm:ss
fun formatTime(timeMs: Long): String {
    val totalSeconds = timeMs.coerceAtLeast(0L) / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60

    return "%02d:%02d".format(minutes, seconds)
}


package com.example.lentune.music

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import kotlinx.coroutines.delay

@Composable
fun MusicScreen(
    musicPlayer: MusicPlayer,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(musicPlayer.isactive) {
        while (musicPlayer.isactive) {
            musicPlayer.actupos()
            delay(500)
        }
    }

    val track = MusicLibrary.morceaux
        .getOrNull(musicPlayer.currentindex)

    Column(
        modifier = modifier.fillMaxSize(),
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

        // Position et durée
        Text(
            text = "${formatTime(musicPlayer.currentpose)} / " +
                    formatTime(musicPlayer.timemusic)
        )
        

        // Commandes musicales
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(onClick = { musicPlayer.previous() }) {
                Text("Précédent")
            }

            Button(onClick = { musicPlayer.playPause() }) {
                Text(
                    if (musicPlayer.isactive) "Pause"
                    else "Lecture"
                )
            }

            Button(onClick = { musicPlayer.next() }) {
                Text("Suivant")
            }
        }
    }
}
private fun formatTime(ms: Long): String {
    val minutes = (ms / 1000) / 60
    val secondes = (ms / 1000) % 60

    return "%d:%02d".format(minutes, secondes)
}

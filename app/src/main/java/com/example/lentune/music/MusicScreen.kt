
package com.example.lentune.music

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.example.lentune.music.MusicLibrary.chemincover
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

        if (track!=null){
            if (track.artiste!= null)
                Text(text = track.artiste)
        }

        if (track != null) {
            val context = LocalContext.current
            val chemin = chemincover(track)
            val cover = context.assets.open(chemin)
            Image(remember(track.nom_cover){BitmapFactory.decodeStream(cover).asImageBitmap()}, track.nom_cover, modifier = Modifier.fillMaxWidth(0.9f).aspectRatio(3f/4f), contentScale = ContentScale.Crop)
        }

        // Info morceaux
        if (track != null) {
            Text(text = track.titre)
            if (track.artiste!= null)
                Text(text = track.artiste)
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
//@Composable
//fun cover(context: Context, ){
//    return context.assets.open()
//}
private fun formatTime(ms: Long): String {
    val minutes = (ms / 1000) / 60
    val secondes = (ms / 1000) % 60

    return "%d:%02d".format(minutes, secondes)
}

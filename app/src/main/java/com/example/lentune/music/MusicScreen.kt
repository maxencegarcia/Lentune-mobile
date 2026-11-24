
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.example.lentune.music.MusicLibrary.chemincover
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch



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
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    ModalNavigationDrawer(drawerState = drawerState, drawerContent = { ModalDrawerSheet { Text("WaW jolie bibliothèque"); LazyColumn { itemsIndexed(MusicLibrary.morceaux) { index, morceau -> NavigationDrawerItem(label = { Text(morceau.titre) }, selected = index == musicPlayer.currentindex, onClick = { musicPlayer.jouer(index); scope.launch { drawerState.close() } }) } } } })
    {
        Column(
            modifier = modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            IconButton({scope.launch { drawerState.open()} }) {
                Icon(imageVector = Icons.Default.Menu, contentDescription = "magnifique menu de musique")
            }



            // nom artiste en haut
            if (track!=null){
                if (track.artiste!= null)
                    Text(text = track.artiste)
            }

            // la cover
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
            var valeurslider by remember { mutableStateOf<Float>(0f) } // le <Float est useless
            var manualmoove by remember { mutableStateOf(false) } // pour eviter un bug de slider
            if (track!=null){
                Slider(value = valeurslider, onValueChange = {newvalue -> valeurslider = newvalue; manualmoove =true}, valueRange = 0f..musicPlayer.timemusic.toFloat(), onValueChangeFinished = {musicPlayer.moove(valeurslider.toLong()); musicPlayer.actupos(); manualmoove = false})
            }
            if (!manualmoove) {
                LaunchedEffect(musicPlayer.currentpose) {
                    valeurslider = musicPlayer.currentpose.toFloat()
                }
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

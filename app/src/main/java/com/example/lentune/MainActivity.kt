package com.example.lentune

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.lentune.music.MusicLibrary
import com.example.lentune.music.MusicPlayer
import com.example.lentune.ui.theme.LentuneTheme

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
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(onClick = { musicPlayer.previous() }) { Text("Précédent") }
                        Button(onClick = { musicPlayer.playPause() }) { Text("Lecture/Pause") }
                        Button(onClick = { musicPlayer.next() }) { Text("Suivant") }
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

//@Composable
//fun Greeting(name: String, modifier: Modifier = Modifier) {
//    Text(
//        text = "Hello $name!",
//        modifier = modifier
//    )
//}
//
//@Preview(showBackground = true)
//@Composable
//fun GreetingPreview() {
//    LentuneTheme {
//        Greeting("Android")
//    }
//}
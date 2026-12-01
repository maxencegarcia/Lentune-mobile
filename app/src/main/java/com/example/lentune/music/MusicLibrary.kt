package com.example.lentune.music
import androidx.compose.runtime.mutableStateListOf
data class Track(val id: String, val titre: String, val artiste: String?="Je sais pas c'est qui", val nom_fichier: String, val nom_cover: String = "default_cover.png", val uri: String? =null, val uricover: String? = null)
object MusicLibrary{
    val morceaux = mutableStateListOf<Track>()

    init {
        morceaux.add(
            Track(id = "1", titre = "Musique1", artiste = "wow c'est moi", nom_fichier = "musique1.mp3", nom_cover = "cover1.png")
        )
        morceaux.add(
            Track(id = "2", titre = "Musique2", nom_fichier = "musique2.mp3", nom_cover = "cover2.png")
        )
        morceaux.add(
            Track(id = "3", titre = "Musique3", nom_fichier = "musique3.mp3", nom_cover = "cover3.png")
        )

    }
    fun ajouter(track: Track){
        morceaux.add(track)
    }
    fun cheminmusic(track: Track): String {
        if (track.uri == null) {
            var dest = "asset:///music/"
            dest += track.nom_fichier
            return dest
        }
        else return track.uri
    }
    fun chemincover(track: Track): String {
        if (track.uricover == null) {
            var dest = "covers/"
            dest += track.nom_cover
            return dest
        }else return track.uricover
    }
}
package com.example.lentune.downloader

import android.content.Context
import dev.ffmpegkit_maintained.ytdlp.YtDlp
import dev.ffmpegkit_maintained.ytdlp.YtDlpRequest
import android.util.Log
import dev.ffmpegkit_maintained.ytdlp.YtDlpResponse
import java.io.File
import java.io.IOException

class MusicDownloader(context: Context){
    private val appContext = context.applicationContext
    private val MusicDir = File(appContext.filesDir, "music") // je ne peux pas ecrire dans assets donc j'écris ici
    private val CoverDir = File(MusicDir, "covers") // idem



    init {
        MusicDir.mkdirs()
        CoverDir.mkdirs()
    }
    fun downloadFromurl(url: String){
        //Log.d("Lentune", "Fonction downloadFromurl appelée")
        try {
            //Log.d("Lentune", "try")
            //YtDlp.init(appContext)
            val request = YtDlpRequest(url).apply {
                addOption("-o", "${MusicDir.absolutePath}/%(id)s.%(ext)s")
                addOption("-f", "bestaudio[ext=m4a]/bestaudio")
            }
            //Log.d("Lentune", "avant ")
            YtDlp.executeAsync(request, { progress, eta, line ->
                Log.d("Lentune", "CALLBACK REÇU")
                Log.d("Lentune", "Progression : $progress%")
                Log.d("Lentune", "Temps restant : $eta secondes")
                Log.d("Lentune", "Sortie yt-dlp : $line")})
            //Log.d("Lentune", "Après executeAsync")

        }catch (e: Exception){Log.e("Lentune", "Erreur au démarrage du téléchargement", e)}

    }
}
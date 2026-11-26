package com.example.lentune

import android.app.Application
import android.util.Log
import dev.ffmpegkit_maintained.ytdlp.YtDlp
import java.io.IOException

class LentuneApplication : Application(){
    override fun onCreate() {
        super.onCreate()
        try {
            YtDlp.init(this)
            Log.d("Lentune", "yt-dlp initialisé avec succès")
        }catch (e: Exception){Log.e("chargement","pb avec le init de ytdlp", e)}
    }
}
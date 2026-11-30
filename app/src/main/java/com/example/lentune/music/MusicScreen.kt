package com.example.lentune.music

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.example.lentune.music.MusicLibrary.chemincover
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.foundation.text.input.TextFieldLineLimits
import kotlinx.coroutines.withContext
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.contract.ActivityResultContracts.GetContent
import com.example.lentune.music.MusicLibrary.morceaux
import android.util.Log


// ---------- Palette noir / orange ----------
private val LentuneOrange = Color(0xFFFF7A00)
private val LentuneBlack = Color(0xFF000000)
private val LentuneSurface = Color(0xFF121212)
private val LentuneSurfaceHigh = Color(0xFF2A1500)
private val LentuneTextPrimary = Color(0xFFFFFFFF)
private val LentuneTextSecondary = Color(0xFFB3B3B3)
private val LentuneTrackInactive = Color(0xFF4D4D4D)

private val LentuneColorScheme = darkColorScheme(
    primary = LentuneOrange,
    onPrimary = LentuneBlack,
    background = LentuneBlack,
    onBackground = LentuneTextPrimary,
    surface = LentuneSurface,
    onSurface = LentuneTextPrimary
)

// ---------- Cache des pochettes (limité à 16 Mo) ----------
private val coverCache = object : LruCache<String, ImageBitmap>(16 * 1024) {
    override fun sizeOf(key: String, value: ImageBitmap): Int =
        value.width * value.height * 4 / 1024
}

// Décode l'image en taille réduite (inSampleSize) puis la met en cache
private fun chargerCover(context: Context, chemin: String, taille: Int): ImageBitmap? {
    val cle = "$chemin@$taille"
    coverCache.get(cle)?.let { return it }
    return runCatching {
        val bornes = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.assets.open(chemin).use { BitmapFactory.decodeStream(it, null, bornes) }
        var echantillon = 1
        while (bornes.outWidth / (echantillon * 2) >= taille) echantillon *= 2
        val options = BitmapFactory.Options().apply { inSampleSize = echantillon }
        context.assets.open(chemin).use { BitmapFactory.decodeStream(it, null, options) }
            ?.asImageBitmap()
    }.getOrNull()?.also { coverCache.put(cle, it) }
}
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
    val contextadd = LocalContext.current

    // Icônes de la barre d'état / navigation en clair sur fond noir
    val activity = LocalContext.current as? Activity
    SideEffect {
        val window = activity?.window ?: return@SideEffect
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.isAppearanceLightStatusBars = false
        controller.isAppearanceLightNavigationBars = false
    }

    var track = MusicLibrary.morceaux
        .getOrNull(musicPlayer.currentindex)
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    MaterialTheme(colorScheme = LentuneColorScheme) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet(
                    drawerContainerColor = LentuneSurface,
                    drawerContentColor = LentuneTextPrimary
                ) {
                    var recherche = rememberTextFieldState(initialText = "")
                    TextField(
                        state = recherche,
                        lineLimits = TextFieldLineLimits.SingleLine,
                        placeholder = { Text("Rechercher une musique", fontSize = 15.sp) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null
                            )
                        },
                        shape = RoundedCornerShape(28.dp),
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = LentuneTextPrimary,
                            unfocusedTextColor = LentuneTextPrimary,
                            focusedContainerColor = Color(0xFF262626),
                            unfocusedContainerColor = Color(0xFF1E1E1E),
                            cursorColor = LentuneOrange,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent,
                            focusedPlaceholderColor = LentuneTextSecondary,
                            unfocusedPlaceholderColor = LentuneTextSecondary,
                            focusedLeadingIconColor = LentuneOrange,
                            unfocusedLeadingIconColor = LentuneTextSecondary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                    val texteRecherche = recherche.text.toString()
                    val tracks: List<Track> = if (texteRecherche.isEmpty()) {
                        MusicLibrary.morceaux
                    } else {
                        MusicLibrary.morceaux.filter {
                            it.titre.contains(texteRecherche, ignoreCase = true) ||
                                    it.artiste?.contains(texteRecherche, ignoreCase = true) == true
                        }
                    }
                    val getContent = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
                        uri?.let {
                            try {
                                contextadd.contentResolver.takePersistableUriPermission(
                                    it, Intent.FLAG_GRANT_READ_URI_PERMISSION
                                )
                            } catch (e: SecurityException) {
                                Log.w("Lentune", "Permission persistante refusée pour $it", e)
                            }
                            val id = it.toString()
                            if (MusicLibrary.morceaux.any { t -> t.id == id }) return@let // déjà ajouté
                            val titre = getFileName(contextadd, it).substringBeforeLast('.')
                            val track = Track(id = id, titre = titre, nom_fichier = titre, uri = id)
                            MusicLibrary.ajouter(track)
                            musicPlayer.ajouter(track)
                        }
                    }
                    IconButton(
                        onClick = {
                            getContent.launch(arrayOf("audio/*"))
                        }
                    ) {
                        Text("Choisir une musique")
                    }
                    Text(
                        text = "WaW jolie bibliothèque",
                        color = LentuneTextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 24.dp, top = 32.dp, bottom = 16.dp)
                    )
                    LazyColumn(modifier = Modifier.padding(horizontal = 12.dp)) {
                        itemsIndexed(
                            items = tracks,
                            key = { _, morceau -> morceau.id }
                        ) { _, morceau ->
                            val indexOriginal = MusicLibrary.morceaux.indexOf(morceau)
                            LibraryItem(
                                morceau = morceau,
                                selected = indexOriginal == musicPlayer.currentindex,
                                onClick = {
                                    musicPlayer.jouer(indexOriginal)
                                    scope.launch { drawerState.close() }
                                }
                            )
                        }
                    }
                }
            }
        ) {
            // Fond plein écran (derrière la barre d'état), le contenu respecte les marges
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF3D1F00), Color(0xFF120A02), LentuneBlack)
                        )
                    )
            ) {
                Column(
                    modifier = modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Barre du haut
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton({ scope.launch { drawerState.open() } }) {
                            Icon(
                                imageVector = Icons.Rounded.Menu,
                                contentDescription = "magnifique menu de musique",
                                tint = LentuneTextPrimary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Text(
                            text = "Lecture en cours",
                            color = LentuneTextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 1.5.sp
                        )
                        Spacer(modifier = Modifier.width(48.dp))
                    }

                    // la cover (prend la place disponible, toujours carrée)
                    BoxWithConstraints(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val cote = if (maxWidth < maxHeight) maxWidth else maxHeight
                        if (track != null) {
                            CoverImage(
                                track = track,
                                taillePx = 1000,
                                corner = 14.dp,
                                modifier = Modifier
                                    .size(cote)
                                    .shadow(
                                        elevation = 28.dp,
                                        shape = RoundedCornerShape(14.dp),
                                        ambientColor = LentuneOrange,
                                        spotColor = LentuneOrange
                                    )
                            )
                        }
                    }

                    // Info morceaux
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        if (track != null) {
                            Text(
                                text = track.titre,
                                color = LentuneTextPrimary,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (track.artiste != null)
                                Text(
                                    text = track.artiste,
                                    color = LentuneTextSecondary,
                                    fontSize = 16.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                        } else {
                            Text(
                                text = "Aucun morceau",
                                color = LentuneTextPrimary,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    var valeurslider by remember { mutableStateOf<Float>(0f) } // le <Float est useless
                    var manualmoove by remember { mutableStateOf(false) } // pour eviter un bug de slider
                    if (track != null) {
                        Slider(
                            value = valeurslider,
                            onValueChange = { newvalue -> valeurslider = newvalue; manualmoove = true },
                            valueRange = 0f..musicPlayer.timemusic.toFloat(),
                            onValueChangeFinished = {
                                musicPlayer.moove(valeurslider.toLong()); musicPlayer.actupos(); manualmoove = false
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = LentuneOrange,
                                activeTrackColor = LentuneOrange,
                                inactiveTrackColor = LentuneTrackInactive
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (!manualmoove) {
                        LaunchedEffect(musicPlayer.currentpose) {
                            valeurslider = musicPlayer.currentpose.toFloat()
                        }
                    }

                    // Position et durée
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = formatTime(musicPlayer.currentpose),
                            color = LentuneTextSecondary,
                            fontSize = 12.sp
                        )
                        Text(
                            text = formatTime(musicPlayer.timemusic),
                            color = LentuneTextSecondary,
                            fontSize = 12.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Commandes musicales
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 28.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Bouton aléatoire (orange + point quand activé)
                        IconButton(
                            onClick = { musicPlayer.toggleRandom() },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shuffle,
                                    contentDescription = if (musicPlayer.random) "Aléatoire activé"
                                    else "Aléatoire désactivé",
                                    tint = if (musicPlayer.random) LentuneOrange else LentuneTextSecondary,
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Box(
                                    modifier = Modifier
                                        .size(4.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (musicPlayer.random) LentuneOrange else Color.Transparent
                                        )
                                )
                            }
                        }

                        IconButton(
                            onClick = { musicPlayer.previous() },
                            modifier = Modifier.size(56.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipPrevious,
                                contentDescription = "Précédent",
                                tint = LentuneTextPrimary,
                                modifier = Modifier.size(40.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(LentuneOrange)
                                .clickable { musicPlayer.playPause() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (musicPlayer.isactive) Icons.Rounded.Pause
                                else Icons.Rounded.PlayArrow,
                                contentDescription = if (musicPlayer.isactive) "Pause" else "Lecture",
                                tint = LentuneBlack,
                                modifier = Modifier.size(42.dp)
                            )
                        }

                        IconButton(
                            onClick = { musicPlayer.next() },
                            modifier = Modifier.size(56.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipNext,
                                contentDescription = "Suivant",
                                tint = LentuneTextPrimary,
                                modifier = Modifier.size(40.dp)
                            )
                        }

                        // Même largeur que le bouton aléatoire, pour garder les commandes centrées
                        Spacer(modifier = Modifier.size(48.dp))
                    }
                }
            }
        }
    }
}

// Pochette arrondie, décodée en taille réduite hors du thread principal ;
// si l'image est introuvable, carré orange sombre avec une note
@Composable
private fun CoverImage(
    track: Track,
    taillePx: Int,
    modifier: Modifier = Modifier,
    corner: Dp = 8.dp
) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(null, track.nom_cover, track.uricover) {
        value = withContext(Dispatchers.IO) {
            chargerCover(context, chemincover(track), taillePx)
        }
    }
    val image = bitmap
    val shape = RoundedCornerShape(corner)
    if (image != null) {
        Image(
            bitmap = image,
            contentDescription = track.nom_cover,
            modifier = modifier.clip(shape),
            contentScale = ContentScale.Crop
        )
    } else {
        Box(
            modifier = modifier
                .clip(shape)
                .background(LentuneSurfaceHigh),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.MusicNote,
                contentDescription = null,
                tint = LentuneOrange
            )
        }
    }
}

// Ligne de la bibliothèque (tiroir) : mini pochette + titre + artiste
@Composable
private fun LibraryItem(
    morceau: Track,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) LentuneOrange.copy(alpha = 0.15f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CoverImage(
            track = morceau,
            taillePx = 160,
            corner = 6.dp,
            modifier = Modifier.size(52.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column {
            Text(
                text = morceau.titre,
                color = if (selected) LentuneOrange else LentuneTextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (morceau.artiste != null)
                Text(
                    text = morceau.artiste,
                    color = LentuneTextSecondary,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
        }
    }
}

private fun formatTime(ms: Long): String {
    val minutes = (ms / 1000) / 60
    val secondes = (ms / 1000) % 60

    return "%d:%02d".format(minutes, secondes)
}
 // pour les import de musique
fun getFileName(context: Context, uri: Uri): String {
    var result = "Fichier inconnu"

    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (index >= 0) {
                result = cursor.getString(index)
            }
        }
    }

    return result
}
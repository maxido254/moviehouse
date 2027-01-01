package com.maxido.moviehouse

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.maxido.moviehouse.data.MovieBoxApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private val Bg = Color(0xFF090711)
private val Panel = Color(0xFF171326)
private val Accent = Color(0xFFB99AFF)
private val Muted = Color(0xFFAAA2BB)

private data class Film(
    val title: String,
    val poster: String,
    val id: String,
    val type: Int = 1,
    val year: String = "",
    val rating: String = ""
)

private fun JsonObject.string(vararg keys: String): String {
    for (key in keys) {
        val value = get(key) ?: continue
        if (value.isJsonPrimitive && !value.asJsonPrimitive.isBoolean) {
            val text = runCatching { value.asString }.getOrNull().orEmpty()
            if (text.isNotBlank() && text != "null") return text
        }
    }
    return ""
}

private fun JsonObject.obj(key: String): JsonObject? =
    get(key)?.takeIf { it.isJsonObject }?.asJsonObject

private fun JsonElement?.arrayOrNull() =
    this?.takeIf { it.isJsonArray }?.asJsonArray

private fun parseFilms(root: JsonObject): List<Film> {
    val result = linkedMapOf<String, Film>()
    fun addArray(element: JsonElement?) {
        val array = element.arrayOrNull() ?: return
        array.forEach { item ->
            if (!item.isJsonObject) return@forEach
            val obj = item.asJsonObject
            val id = obj.string("subjectId", "subject_id", "id")
            val title = obj.string("title", "name", "subjectName")
            val cover = obj.obj("cover")
            val poster = cover?.string("url", "path")
                ?: obj.string("poster", "poster_url", "coverUrl", "image")
            if (id.isNotBlank() && title.isNotBlank()) {
                result[id] = Film(
                    title = title,
                    poster = poster,
                    id = id,
                    type = obj.string("subjectType", "type").toIntOrNull() ?: 1,
                    year = obj.string("releaseDate", "year").take(4),
                    rating = obj.string("imdbRatingValue", "rating")
                )
            }
        }
    }
    fun inspect(obj: JsonObject) {
        addArray(obj.get("items"))
        addArray(obj.get("list"))
        addArray(obj.get("subjects"))
        obj.obj("data")?.let { data ->
            addArray(data.get("items"))
            addArray(data.get("list"))
            addArray(data.get("subjects"))
            data.obj("data")?.let { nested ->
                addArray(nested.get("items"))
                addArray(nested.get("list"))
            }
        }
    }
    inspect(root)
    root.getAsJsonArray("sections")?.forEach { section ->
        if (section.isJsonObject) inspect(section.asJsonObject)
    }
    return result.values.toList()
}

private fun playableUrl(root: JsonObject): String? {
    val data = root.obj("data") ?: root
    if (data.get("limited")?.toString() == "true" ||
        data.get("vipLocked")?.toString() == "true" ||
        data.get("hasResource")?.toString() == "false") return null
    val streams = data.get("streams").arrayOrNull()
        ?: data.get("sources").arrayOrNull()
        ?: return null
    return streams.firstNotNullOfOrNull { item ->
        if (!item.isJsonObject) return@firstNotNullOfOrNull null
        val stream = item.asJsonObject
        if (stream.get("vipLocked")?.toString() == "true" ||
            (stream.has("drm") && !stream.get("drm").isJsonNull &&
                stream.get("drm").toString() !in listOf("false", "\"\"", "null"))) return@firstNotNullOfOrNull null
        val candidate = stream.string("url", "playUrl", "src")
        val uri = runCatching { Uri.parse(candidate) }.getOrNull()
        if (uri?.scheme == "https" && uri.host != null &&
            !candidate.contains("placeholder", true) &&
            !candidate.contains("preview", true)) candidate else null
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MovieHouse(this) }
    }
}

@Composable
private fun MovieHouse(ctx: Context) {
    val scope = rememberCoroutineScope()
    val api = remember { MovieBoxApi.create() }
    var tab by remember { mutableStateOf("Home") }
    var query by remember { mutableStateOf("") }
    var films by remember { mutableStateOf(emptyList<Film>()) }
    var selected by remember { mutableStateOf<Film?>(null) }
    var video by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    var description by remember { mutableStateOf("") }
    var savedIds by remember {
        mutableStateOf(ctx.getSharedPreferences("moviehouse", Context.MODE_PRIVATE)
            .getStringSet("saved_ids", emptySet())?.toSet() ?: emptySet())
    }

    fun loadHome() {
        scope.launch {
            loading = true
            error = null
            try {
                films = parseFilms(api.trending())
                if (films.isEmpty()) error = "MovieBox returned no catalogue items."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = e.message ?: "MovieBox catalogue request failed."
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(Unit) { loadHome() }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Accent, background = Bg, surface = Panel
    )) {
        Scaffold(
            containerColor = Bg,
            bottomBar = {
                NavigationBar(containerColor = Color(0xFF100D1B)) {
                    listOf("Home", "Search", "My List", "Downloads").forEach { item ->
                        val icon = when (item) {
                            "Home" -> Icons.Default.Home
                            "Search" -> Icons.Default.Search
                            "My List" -> Icons.Default.BookmarkBorder
                            else -> Icons.Default.Download
                        }
                        NavigationBarItem(
                            selected = tab == item,
                            onClick = { tab = item; selected = null; video = null; error = null },
                            icon = { Icon(icon, null) },
                            label = { Text(item, fontSize = 10.sp) }
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                Row(
                    Modifier.fillMaxWidth().padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Image(
                            painter = painterResource(id = R.drawable.moviehouse_logo),
                            contentDescription = "MovieHouse logo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(width = 112.dp, height = 86.dp)
                        )
                        Text("Movies worth your time", color = Muted, fontSize = 11.sp)
                    }
                    Icon(
                        if (error == null) Icons.Default.CloudDone else Icons.Default.CloudOff,
                        null, tint = Accent
                    )
                }

                when {
                    video != null -> Player(ctx, video!!, selected?.title ?: "Now playing") { video = null }
                    selected != null -> Column(Modifier.fillMaxSize().padding(20.dp)) {
                        TextButton(onClick = { selected = null }) {
                            Icon(Icons.Default.ArrowBack, null); Text("Back")
                        }
                        Text(selected!!.title, color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                        if (selected!!.year.isNotBlank() || selected!!.rating.isNotBlank()) {
                            Text(listOf(selected!!.year, selected!!.rating).filter { it.isNotBlank() }.joinToString(" • "), color = Muted)
                        }
                        if (description.isNotBlank()) Text(description, color = Muted, modifier = Modifier.padding(vertical = 12.dp))
                        Button(enabled = !loading, onClick = {
                            val film = selected!!
                            scope.launch {
                                loading = true; error = null
                                try {
                                    val detail = api.detail(film.id)
                                    val data = detail.obj("data") ?: detail
                                    val subject = data.obj("subject") ?: data
                                    description = subject.string("description", "intro", "content")
                                    val stream = api.playInfo(film.id)
                                    val source = playableUrl(stream)
                                    if (source == null) error = "MovieBox did not return an unrestricted, direct HTTPS stream for this title."
                                    else video = source
                                } catch (e: CancellationException) {
                                    throw e
                                } catch (e: Exception) {
                                    error = e.message ?: "MovieBox playback request failed."
                                } finally { loading = false }
                            }
                        }) { Icon(Icons.Default.PlayArrow, null); Text("Play") }

                        OutlinedButton(enabled = !loading, onClick = {
                            val film = selected!!
                            scope.launch {
                                loading = true; error = null
                                try {
                                    val source = playableUrl(api.playInfo(film.id))
                                    if (source == null) error = "No downloadable direct stream was provided by MovieBox."
                                    else {
                                        val safeName = film.title.replace(Regex("[^A-Za-z0-9._ -]"), "").take(100).ifBlank { "Movie" }
                                        val request = DownloadManager.Request(Uri.parse(source))
                                            .setTitle(film.title)
                                            .setDescription("MovieHouse download")
                                            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                                            .setDestinationInExternalPublicDir(
                                                Environment.DIRECTORY_MOVIES, "MovieHouse/$safeName.mp4"
                                            )
                                        (ctx.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
                                        error = "Download queued. Check your download notification."
                                    }
                                } catch (e: CancellationException) {
                                    throw e
                                } catch (e: Exception) {
                                    error = e.message ?: "Download request failed."
                                } finally { loading = false }
                            }
                        }) { Icon(Icons.Default.Download, null); Text("Download") }

                        OutlinedButton(onClick = {
                            val id = selected!!.id
                            val next = savedIds.toMutableSet().apply {
                                if (contains(id)) remove(id) else add(id)
                            }.toSet()
                            savedIds = next
                            ctx.getSharedPreferences("moviehouse", Context.MODE_PRIVATE)
                                .edit().putStringSet("saved_ids", next).apply()
                        }) {
                            Icon(Icons.Default.BookmarkBorder, null)
                            Text(if (selected!!.id in savedIds) "Remove from My List" else "Add to My List")
                        }
                    }

                    tab == "Search" -> Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                        OutlinedTextField(
                            value = query, onValueChange = { query = it },
                            modifier = Modifier.fillMaxWidth(), singleLine = true,
                            label = { Text("Search movies and series") },
                            trailingIcon = {
                                IconButton(enabled = !loading, onClick = {
                                    scope.launch {
                                        if (query.isNotBlank()) {
                                            loading = true; error = null
                                            try {
                                                films = parseFilms(api.search(mapOf("keyword" to query, "page" to 1, "pageSize" to 20)))
                                                if (films.isEmpty()) error = "No matching titles were returned."
                                            } catch (e: CancellationException) {
                                                throw e
                                            } catch (e: Exception) {
                                                error = e.message ?: "MovieBox search failed."
                                            } finally { loading = false }
                                        }
                                    }
                                }) { Icon(Icons.Default.Search, null) }
                            }
                        )
                        FilmList(films) { selected = it; description = "" }
                    }

                    tab == "My List" -> {
                        val saved = films.filter { it.id in savedIds }
                        FilmList(saved) { selected = it; description = "" }
                    }

                    tab == "Downloads" -> Blank("Downloaded videos are saved in Movies/MovieHouse on your phone and can be opened with a video player.")
                    else -> {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Discover", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            TextButton(enabled = !loading, onClick = { loadHome() }) {
                                Icon(Icons.Default.Refresh, null); Text("Refresh")
                            }
                        }
                        FilmList(films) { selected = it; description = "" }
                    }
                }
                if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
                error?.let { Text(it, color = Color(0xFFFF9B9B), modifier = Modifier.padding(14.dp)) }
            }
        }
    }
}

@Composable
private fun FilmList(films: List<Film>, onSelect: (Film) -> Unit) {
    if (films.isEmpty()) {
        Blank("No titles to show yet. Check your connection or try another search.")
        return
    }
    LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(films, key = { it.id }) { film ->
            Row(
                Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp))
                    .clickable { onSelect(film) }.padding(9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = film.poster, contentDescription = film.title,
                    modifier = Modifier.size(76.dp, 104.dp)
                )
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f)) {
                    Text(film.title, color = Color.White, fontWeight = FontWeight.SemiBold)
                    val meta = listOf(film.year, film.rating).filter { it.isNotBlank() }.joinToString(" • ")
                    if (meta.isNotBlank()) Text(meta, color = Accent, fontSize = 11.sp)
                    Text("View details", color = Muted, fontSize = 11.sp)
                }
                Icon(Icons.Default.ChevronRight, null, tint = Muted)
            }
        }
    }
}

@Composable
private fun Blank(message: String) {
    Box(Modifier.fillMaxSize().padding(26.dp), contentAlignment = Alignment.Center) {
        Text(message, color = Muted)
    }
}

@Composable
private fun Player(ctx: Context, url: String, title: String, onBack: () -> Unit) {
    val player = remember(url) {
        ExoPlayer.Builder(ctx).build().apply {
            setMediaItem(MediaItem.fromUri(url))
            prepare()
            playWhenReady = true
        }
    }
    DisposableEffect(player) { onDispose { player.release() } }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
        TextButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null); Text("Back") }
        Text(title, color = Color.White, modifier = Modifier.padding(12.dp))
        AndroidView(
            factory = { viewContext -> PlayerView(viewContext).also { view -> view.player = player; view.useController = true } },
            update = { it.player = player },
            modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)
        )
    }
}

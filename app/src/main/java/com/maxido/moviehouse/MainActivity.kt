package com.maxido.moviehouse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF080B12)
private val Panel = Color(0xFF141A26)
private val Accent = Color(0xFF8B5CF6)
private val Muted = Color(0xFF9AA4B5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MovieHouseApp() }
    }
}

@Composable
private fun MovieHouseApp() {
    var tab by remember { mutableStateOf("Home") }
    var query by remember { mutableStateOf("") }
    MaterialTheme(colorScheme = darkColorScheme(background = Ink, surface = Panel, primary = Accent)) {
        Scaffold(containerColor = Ink, bottomBar = {
            NavigationBar(containerColor = Panel) {
                listOf("Home", "Search", "Downloads", "Live TV").forEach { label ->
                    val icon = when (label) { "Search" -> Icons.Default.Search; "Downloads" -> Icons.Default.Download; "Live TV" -> Icons.Default.LiveTv; else -> Icons.Default.Home }
                    NavigationBarItem(selected = tab == label, onClick = { tab = label }, icon = { Icon(icon, contentDescription = label) }, label = { Text(label) })
                }
            }
        }) { inset ->
            Column(Modifier.fillMaxSize().padding(inset).background(Ink).padding(20.dp)) {
                Spacer(Modifier.height(18.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("MOVIE", color = Muted, fontSize = 10.sp, letterSpacing = 3.sp)
                        Text("HOUSE", color = Color.White, fontSize = 29.sp, fontWeight = FontWeight.Black)
                    }
                    Surface(color = Panel, shape = RoundedCornerShape(50)) {
                        Text("MOVIEBOX", Modifier.padding(horizontal = 14.dp, vertical = 8.dp), color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(26.dp))
                when (tab) {
                    "Search" -> {
                        Text("Find something to watch", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(14.dp))
                        OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), placeholder = { Text("Search movies and series") }, singleLine = true)
                        Text("MovieBox search will activate after the cloud API is deployed.", color = Muted, fontSize = 12.sp)
                    }
                    "Downloads" -> EmptyState("Your downloads", "Saved videos will be available offline on this phone.")
                    "Live TV" -> EmptyState("Live TV", "Live broadcasts need an active internet connection.")
                    else -> {
                        Text("Your next movie night starts here.", color = Muted, fontSize = 14.sp)
                        Spacer(Modifier.height(18.dp))
                        Surface(Modifier.fillMaxWidth().height(190.dp), shape = RoundedCornerShape(24.dp), color = Panel) {
                            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.Bottom) {
                                Text("MOVIEBOX PICKS", color = Accent, fontSize = 11.sp, letterSpacing = 2.sp)
                                Spacer(Modifier.height(8.dp))
                                Text("Discover movies & series", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                                Text("One catalogue. A simpler way to watch.", color = Muted, fontSize = 13.sp)
                            }
                        }
                        Spacer(Modifier.height(26.dp))
                        Text("Browse", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(listOf("Movies", "TV Series", "Anime", "Continue Watching")) { item ->
                                Surface(color = Panel, shape = RoundedCornerShape(14.dp)) {
                                    Text(item, Modifier.padding(horizontal = 16.dp, vertical = 12.dp), color = Color.White)
                                }
                            }
                        }
                        Spacer(Modifier.height(22.dp))
                        Text("Cloud API", color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text("Not configured yet.", color = Muted, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyState(title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth().padding(top = 44.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(subtitle, color = Muted, fontSize = 13.sp)
    }
}
package com.maxido.moviehouse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF090711)
private val SurfaceDark = Color(0xFF171326)
private val SurfaceLight = Color(0xFF211A35)
private val Purple = Color(0xFF9B72FF)
private val Lavender = Color(0xFFD8C8FF)
private val SoftText = Color(0xFFAAA2BB)
private val White = Color(0xFFF9F6FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MovieHouseApp() }
    }
}

private enum class Tab(val label: String) {
    HOME("Home"), SEARCH("Search"), SAVED("My List"), DOWNLOADS("Downloads"), LIVE("Live TV")
}

@Composable
private fun MovieHouseApp() {
    var selected by remember { mutableStateOf(Tab.HOME) }
    var query by remember { mutableStateOf("") }
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Purple, secondary = Lavender, background = Background,
            surface = SurfaceDark, onBackground = White, onSurface = White
        )
    ) {
        Scaffold(
            containerColor = Background,
            bottomBar = {
                NavigationBar(
                    containerColor = Color(0xFF100D1B),
                    contentColor = SoftText,
                    tonalElevation = 0.dp
                ) {
                    Tab.entries.forEach { tab ->
                        val icon = when (tab) {
                            Tab.HOME -> Icons.Default.Home
                            Tab.SEARCH -> Icons.Default.Search
                            Tab.SAVED -> Icons.Default.BookmarkBorder
                            Tab.DOWNLOADS -> Icons.Default.Download
                            Tab.LIVE -> Icons.Default.LiveTv
                        }
                        NavigationBarItem(
                            selected = selected == tab,
                            onClick = { selected = tab },
                            icon = { Icon(icon, contentDescription = tab.label, modifier = Modifier.size(21.dp)) },
                            label = { Text(tab.label, fontSize = 10.sp, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Lavender,
                                selectedTextColor = Lavender,
                                indicatorColor = Color(0xFF30234D),
                                unselectedIconColor = SoftText,
                                unselectedTextColor = SoftText
                            )
                        )
                    }
                }
            }
        ) { padding ->
            when (selected) {
                Tab.HOME -> HomeScreen(padding, onSearch = { selected = Tab.SEARCH }, onLive = { selected = Tab.LIVE })
                Tab.SEARCH -> SearchScreen(padding, query, { query = it })
                Tab.SAVED -> SimpleScreen(padding, Icons.Default.BookmarkBorder, "Your list, your way", "Save films and series here and they’ll be easy to find next time.")
                Tab.DOWNLOADS -> SimpleScreen(padding, Icons.Default.Download, "Ready when you are", "Your downloaded videos will live here for offline watching on this phone.")
                Tab.LIVE -> SimpleScreen(padding, Icons.Default.LiveTv, "Live, as it happens", "Choose a live channel when the TV guide is connected. Live broadcasts need an internet connection.")
            }
        }
    }
}

@Composable
private fun Header() {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(42.dp).clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(listOf(Color(0xFFB18CFF), Color(0xFF6036C8)))),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = White, modifier = Modifier.size(28.dp))
        }
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text("MOVIE", color = SoftText, fontSize = 9.sp, letterSpacing = 3.sp, fontWeight = FontWeight.Bold)
            Text("HOUSE", color = White, fontSize = 22.sp, letterSpacing = 1.sp, fontWeight = FontWeight.Black)
        }
        Surface(color = SurfaceLight, shape = CircleShape) {
            Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF9B83FF)))
                Spacer(Modifier.width(7.dp))
                Text("YOUR MOVIE SPACE", color = Lavender, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = .5.sp)
            }
        }
    }
}

@Composable
private fun HomeScreen(padding: PaddingValues, onSearch: () -> Unit, onLive: () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(23.dp)
    ) {
        item { Header() }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Good evening.", color = White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                    Text("Settle in. Your next favourite is waiting.", color = SoftText, fontSize = 13.sp)
                }
                IconButton(onClick = onSearch, modifier = Modifier.clip(CircleShape).background(SurfaceDark)) {
                    Icon(Icons.Default.Search, contentDescription = "Search", tint = Lavender)
                }
            }
        }
        item {
            Box(
                Modifier.fillMaxWidth().height(245.dp).clip(RoundedCornerShape(28.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF493078), Color(0xFF211632), Color(0xFF15101F))))
            ) {
                Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0x223D246B), Color.Transparent))))
                Column(Modifier.align(Alignment.BottomStart).padding(22.dp)) {
                    Surface(color = Color(0x337E5BD0), shape = CircleShape) {
                        Text("THE MOVIEHOUSE EDIT", Modifier.padding(horizontal = 11.dp, vertical = 6.dp), color = Lavender, fontSize = 9.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Stories worth\\nstaying in for.", color = White, fontSize = 30.sp, lineHeight = 34.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(7.dp))
                    Text("Find something that feels just right.", color = Color(0xFFD0C6E0), fontSize = 12.sp)
                    Spacer(Modifier.height(15.dp))
                    Button(onClick = onSearch, shape = CircleShape, contentPadding = PaddingValues(horizontal = 19.dp, vertical = 10.dp), colors = ButtonDefaults.buttonColors(containerColor = Lavender, contentColor = Color(0xFF24163D))) {
                        Icon(Icons.Default.Explore, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(7.dp))
                        Text("Explore movies", fontWeight = FontWeight.Bold)
                    }
                }
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0x55E4D8FF), modifier = Modifier.align(Alignment.TopEnd).padding(25.dp).size(42.dp))
            }
        }
        item {
            SectionHeading("Pick your mood", "A little inspiration")
            Spacer(Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                items(listOf("Feel-good", "Thrillers", "Adventure", "Romance", "Comedy", "Sci-fi")) { mood ->
                    Surface(color = SurfaceDark, shape = CircleShape, modifier = Modifier.clickable { onSearch() }) {
                        Text(mood, Modifier.padding(horizontal = 16.dp, vertical = 11.dp), color = Lavender, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
        item {
            SectionHeading("Make it a movie night", "Your catalogue will appear here")
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FeatureTile("Movies", "Big-screen stories", Icons.Default.Movie, Modifier.weight(1f), onSearch)
                FeatureTile("Series", "One more episode", Icons.Default.Tv, Modifier.weight(1f), onSearch)
            }
        }
        item {
            Surface(
                modifier = Modifier.fillMaxWidth().clickable { onLive() },
                shape = RoundedCornerShape(20.dp), color = SurfaceDark
            ) {
                Row(Modifier.padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(43.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFF35234F)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.LiveTv, contentDescription = null, tint = Lavender)
                    }
                    Spacer(Modifier.width(13.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Fancy live TV?", color = White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Catch live channels while you’re online.", color = SoftText, fontSize = 11.sp)
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Lavender)
                }
            }
        }
        item {
            Text("Made for your downtime.", color = Color(0xFF777087), fontSize = 11.sp, modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}

@Composable
private fun SectionHeading(title: String, subtitle: String) {
    Column {
        Text(title, color = White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = SoftText, fontSize = 11.sp)
    }
}

@Composable
private fun FeatureTile(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Surface(modifier.clickable { onClick() }, color = SurfaceDark, shape = RoundedCornerShape(19.dp)) {
        Column(Modifier.padding(16.dp)) {
            Icon(icon, contentDescription = null, tint = Lavender, modifier = Modifier.size(25.dp))
            Spacer(Modifier.height(17.dp))
            Text(title, color = White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(subtitle, color = SoftText, fontSize = 10.sp)
        }
    }
}

@Composable
private fun SearchScreen(padding: PaddingValues, query: String, onQuery: (String) -> Unit) {
    Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp, vertical = 24.dp)) {
        Header()
        Spacer(Modifier.height(30.dp))
        Text("What are we watching?", color = White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("Search for a film, a series, or a feeling.", color = SoftText, fontSize = 12.sp)
        Spacer(Modifier.height(18.dp))
        OutlinedTextField(
            value = query, onValueChange = onQuery, modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Movie or series title", color = SoftText) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Lavender) },
            trailingIcon = { if (query.isNotEmpty()) IconButton(onClick = { onQuery("") }) { Icon(Icons.Default.Close, contentDescription = "Clear") } },
            singleLine = true, shape = RoundedCornerShape(17.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Purple, unfocusedBorderColor = Color(0xFF3A324B),
                focusedTextColor = White, unfocusedTextColor = White,
                cursorColor = Lavender
            )
        )
        Spacer(Modifier.height(24.dp))
        Text("A good place to start", color = White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("Try a title, or browse by mood from the Home tab. Movie search will become active when the MovieBox connection is configured.", color = SoftText, fontSize = 12.sp, lineHeight = 19.sp)
    }
}

@Composable
private fun SimpleScreen(padding: PaddingValues, icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, description: String) {
    Column(
        Modifier.fillMaxSize().padding(padding).padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(Modifier.size(86.dp).clip(RoundedCornerShape(28.dp)).background(Brush.linearGradient(listOf(Color(0xFF493078), Color(0xFF241A36)))), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = Lavender, modifier = Modifier.size(38.dp))
        }
        Spacer(Modifier.height(22.dp))
        Text(title, color = White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(9.dp))
        Text(description, color = SoftText, fontSize = 13.sp, lineHeight = 20.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

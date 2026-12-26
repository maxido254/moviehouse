package com.maxido.moviehouse

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.google.gson.JsonObject
import com.maxido.moviehouse.data.MovieBoxApi
import kotlinx.coroutines.launch

private val Bg=Color(0xFF090711)
private val Panel=Color(0xFF171326)
private val Accent=Color(0xFFB99AFF)
private val Muted=Color(0xFFAAA2BB)
private data class Film(val title:String,val poster:String,val slug:String,val id:String,val badge:String="")
private fun JsonObject.text(k:String)=get(k)?.takeIf{it.isJsonPrimitive}?.asString.orEmpty()
private fun parse(root:JsonObject):List<Film> {
 val out=linkedMapOf<String,Film>()
 root.getAsJsonArray("sections")?.forEach { sec ->
  sec.asJsonObject.getAsJsonArray("items")?.forEach { raw ->
   val o=raw.asJsonObject; val id=o.text("subject_id"); val title=o.text("name")
   if(id.isNotBlank() && title.isNotBlank()) out[id]=Film(title,o.text("poster_url"),o.text("slug"),id,o.text("badge"))
  }
 }
 root.getAsJsonArray("items")?.forEach { raw ->
  val o=raw.asJsonObject; val id=o.text("subject_id"); val title=o.text("name")
  if(id.isNotBlank() && title.isNotBlank()) out[id]=Film(title,o.text("poster_url"),o.text("slug"),id)
 }
 return out.values.toList()
}

class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{MovieHouse(this)}}
}

@Composable private fun MovieHouse(ctx:Context){
 val scope= rememberCoroutineScope()
 val prefs=ctx.getSharedPreferences("moviehouse",Context.MODE_PRIVATE)
 var url by remember{mutableStateOf(prefs.getString("api_url",BuildConfig.MOVIEHOUSE_API_BASE_URL).orEmpty())}
 var api by remember{mutableStateOf<MovieBoxApi?>(null)}
 var tab by remember{mutableStateOf("Home")}
 var query by remember{mutableStateOf("")}
 var films by remember{mutableStateOf(emptyList<Film>())}
 var selected by remember{mutableStateOf<Film?>(null)}
 var video by remember{mutableStateOf<String?>(null)}
 var error by remember{mutableStateOf<String?>(null)}
 var loading by remember{mutableStateOf(false)}
 var description by remember{mutableStateOf("")}
 fun connect(){
  scope.launch{
   loading=true;error=null
   try{
    val endpoint=url.trim().let{if(it.endsWith("/"))it else "$it/"}
    val service=MovieBoxApi.create(endpoint);service.health()
    api=service;url=endpoint;prefs.edit().putString("api_url",endpoint).apply()
    films=parse(service.home())
    if(films.isEmpty())error="The catalogue returned no titles."
   }catch(e:Exception){error=e.message ?: "Could not connect to catalogue."}
   loading=false
  }
 }
 LaunchedEffect(Unit){if(url.startsWith("https://")&&!url.contains("example.invalid"))connect()}
 MaterialTheme(colorScheme=darkColorScheme(primary=Accent,background=Bg,surface=Panel)){
  Scaffold(containerColor=Bg,bottomBar={
   NavigationBar(containerColor=Color(0xFF100D1B)){
    listOf("Home","Search","My List","Downloads").forEach{t->
     val icon=when(t){"Home"->Icons.Default.Home;"Search"->Icons.Default.Search;"My List"->Icons.Default.BookmarkBorder;else->Icons.Default.Download}
     NavigationBarItem(selected=tab==t,onClick={tab=t;selected=null;video=null},icon={Icon(icon,null)},label={Text(t,fontSize=10.sp)})
    }
   }
  }){pad->
   Column(Modifier.fillMaxSize().padding(pad)){
    Row(Modifier.fillMaxWidth().padding(18.dp),verticalAlignment=Alignment.CenterVertically){
     Column(Modifier.weight(1f)){Text("MOVIEHOUSE",color=Accent,fontSize=22.sp,fontWeight=FontWeight.Black);Text("Movies worth your time",color=Muted,fontSize=11.sp)}
     Icon(if(api==null)Icons.Default.CloudOff else Icons.Default.CloudDone,null,tint=Accent)
    }
    when{
     video!=null->Player(ctx,video!!,selected?.title ?: "Now playing"){video=null}
     selected!=null->Column(Modifier.fillMaxSize().padding(20.dp)){
      TextButton(onClick={selected=null}){Icon(Icons.Default.ArrowBack,null);Text("Back")}
      Text(selected!!.title,color=Color.White,fontSize=25.sp,fontWeight=FontWeight.Bold)
      if(description.isNotBlank())Text(description,color=Muted,modifier=Modifier.padding(vertical=12.dp))
      Button(enabled=api!=null,onClick={
       val f=selected!!
       scope.launch{
        loading=true;error=null
        try{
         val d=api!!.detail(f.slug);val data=d.getAsJsonObject("data")?:d
         description=data.getAsJsonObject("subject")?.text("description") ?: data.text("description")
         val s=api!!.stream(f.id,f.slug)
         val sources=s.getAsJsonArray("sources")
         val media=sources?.firstOrNull()?.asJsonObject?.text("url")
         if(media.isNullOrBlank())error="No playable source was returned for this title." else video=media
        }catch(e:Exception){error=e.message ?: "Unable to resolve playback."}
        loading=false
       }
      }){Icon(Icons.Default.PlayArrow,null);Text("Play")}
      OutlinedButton(enabled=api!=null,onClick={
       val f=selected!!
       scope.launch{
        try{
         val s=api!!.stream(f.id,f.slug);val media=s.getAsJsonArray("sources")?.firstOrNull()?.asJsonObject?.text("url")
         if(media.isNullOrBlank())error="No downloadable source is available."
         else{
          val req=DownloadManager.Request(Uri.parse(media)).setTitle(f.title).setDescription("MovieHouse download")
           .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
           .setDestinationInExternalPublicDir(Environment.DIRECTORY_MOVIES,"MovieHouse/"+f.title.replace(Regex("[^A-Za-z0-9._ -]"),"")+".mp4")
          (ctx.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).enqueue(req)
          error="Download queued. Check your phone's download notification."
         }
        }catch(e:Exception){error=e.message ?: "Download failed."}
       }
      }){Icon(Icons.Default.Download,null);Text("Download")}
      error?.let{Text(it,color=Color(0xFFFF9B9B))}
     }
     tab=="Search"->Column(Modifier.fillMaxSize().padding(horizontal=16.dp)){
      OutlinedTextField(value=query,onValueChange={query=it},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Search movies and series")},trailingIcon={
       IconButton(onClick={
        scope.launch{if(query.isNotBlank()&&api!=null){loading=true;error=null;try{films=parse(api!!.search(query))}catch(e:Exception){error=e.message ?: "Search failed"};loading=false}}
       }){Icon(Icons.Default.Search,null)}
      })
      TextButton(onClick={connect()}){Text("Search")}
      FilmList(films){selected=it}
     }
     tab=="My List"->Blank("Your saved titles will appear here.")
     tab=="Downloads"->Blank("Downloads are saved in Movies/MovieHouse on your phone.")
     else->{
      Row(Modifier.fillMaxWidth().padding(horizontal=18.dp),verticalAlignment=Alignment.CenterVertically){
       Text("Discover",color=Color.White,fontSize=24.sp,fontWeight=FontWeight.Bold,modifier=Modifier.weight(1f))
       TextButton(onClick={connect()}){Icon(Icons.Default.Refresh,null);Text("Refresh")}
      }
      if(api==null)Column(Modifier.padding(20.dp)){
       Text("Connect your catalogue",color=Color.White,fontSize=18.sp,fontWeight=FontWeight.Bold)
       Text("Enter your hosted HTTPS API address. This is required once; your laptop does not need to stay online.",color=Muted)
       OutlinedTextField(value=url,onValueChange={url=it},modifier=Modifier.fillMaxWidth(),label={Text("API server URL")},singleLine=true)
       Button(onClick={connect()},enabled=!loading&&url.startsWith("https://")){Text("Connect")}
      }else FilmList(films){selected=it}
     }
    }
    if(loading)LinearProgressIndicator(Modifier.fillMaxWidth())
    error?.let{Text(it,color=Color(0xFFFF9B9B),modifier=Modifier.padding(14.dp))}
   }
  }
 }
}

@Composable private fun FilmList(films:List<Film>,onSelect:(Film)->Unit){
 if(films.isEmpty()){Blank("No titles found. Refresh the catalogue or search for a title.");return}
 LazyColumn(contentPadding=PaddingValues(14.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
  items(films){f->
   Row(Modifier.fillMaxWidth().background(Panel,RoundedCornerShape(14.dp)).clickable{onSelect(f)}.padding(9.dp),verticalAlignment=Alignment.CenterVertically){
    AsyncImage(model=f.poster,contentDescription=f.title,modifier=Modifier.size(76.dp,104.dp))
    Spacer(Modifier.width(13.dp))
    Column(Modifier.weight(1f)){Text(f.title,color=Color.White,fontWeight=FontWeight.SemiBold);if(f.badge.isNotBlank())Text(f.badge,color=Accent,fontSize=11.sp);Text("View details",color=Muted,fontSize=11.sp)}
    Icon(Icons.Default.ChevronRight,null,tint=Muted)
   }
  }
 }
}
@Composable private fun Blank(message:String){Box(Modifier.fillMaxSize().padding(26.dp),contentAlignment=Alignment.Center){Text(message,color=Muted)}}
@Composable private fun Player(ctx:Context,url:String,title:String,onBack:()->Unit){
 val player= remember(url){ExoPlayer.Builder(ctx).build().apply{setMediaItem(MediaItem.fromUri(url));prepare();playWhenReady=true}}
 DisposableEffect(player){onDispose{player.release()}}
 Column(Modifier.fillMaxSize(),verticalArrangement=Arrangement.Center){
  TextButton(onClick=onBack){Icon(Icons.Default.ArrowBack,null);Text("Back")}
  Text(title,color=Color.White,modifier=Modifier.padding(12.dp))
  AndroidView(factory={PlayerView(it).apply{player.also{this.player=it};useController=true}},modifier=Modifier.fillMaxWidth().aspectRatio(16f/9f))
 }
}

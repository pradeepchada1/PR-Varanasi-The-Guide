package com.prmakers.varanasiguide

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Saffron = Color(0xFFB85C24)
private val Ink = Color(0xFF27243A)
private val Canvas = Color(0xFFFFFAF4)
private val Lavender = Color(0xFFF0ECFA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { VaranasiGuideApp() }
    }
}

@Composable
private fun VaranasiGuideApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    MaterialTheme(colorScheme = lightColorScheme(primary = Saffron, onPrimary = Color.White, background = Canvas, surface = Color.White, onSurface = Ink, secondary = Color(0xFF75669A))) {
        Scaffold(containerColor = Canvas, bottomBar = {
            NavigationBar(containerColor = Color.White) {
                val items = listOf("Home", "Temples", "Map", "Journey", "Community")
                val icons = listOf(Icons.Default.Home, Icons.Default.Landscape, Icons.Default.Map, Icons.Default.Explore, Icons.Default.People)
                items.forEachIndexed { index, label ->
                    NavigationBarItem(selected = selectedTab == index, onClick = { selectedTab = index }, icon = { Icon(icons[index], contentDescription = label) }, label = { Text(label, fontSize = 10.sp) })
                }
            }
        }) { padding ->
            when (selectedTab) {
                0 -> HomeScreen(Modifier.padding(padding))
                1 -> PlaceholderScreen("Temple Explorer", "Discover famous, historic and lesser-known temples across Varanasi.", Modifier.padding(padding))
                2 -> PlaceholderScreen("Explore Map", "Your downloadable Varanasi map will live here. Map data will be stored on this device.", Modifier.padding(padding))
                3 -> PlaceholderScreen("My Journey", "Build a darshan plan, save places and track the places you visit.", Modifier.padding(padding))
                else -> PlaceholderScreen("Kashi Community", "Share useful local knowledge. Contributions will be reviewed before publication.", Modifier.padding(padding))
            }
        }
    }
}

@Composable
private fun HomeScreen(modifier: Modifier = Modifier) {
    LazyColumn(modifier = modifier.fillMaxSize(), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        item {
            Text("NAMASTE, WELCOME TO", color = Saffron, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Text("Varanasi", color = Ink, fontSize = 32.sp, fontWeight = FontWeight.Bold)
            Text("The Guide", color = Color(0xFF75669A), fontSize = 19.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(12.dp))
            Surface(shape = RoundedCornerShape(18.dp), color = Color.White, tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(horizontal = 16.dp, vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Search, contentDescription = null, tint = Saffron)
                    Spacer(Modifier.width(10.dp))
                    Text("Search temples, ghats, places...", color = Color.Gray)
                }
            }
        }
        item {
            Surface(shape = RoundedCornerShape(24.dp), color = Lavender, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Explore the spiritual heart of India", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Temples, sacred ghats, local discoveries and practical travel help — together in one guide.", color = Color(0xFF514C63), fontSize = 14.sp, lineHeight = 21.sp)
                    Text("Offline-first • Free for everyone", color = Saffron, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        item { Text("Explore Kashi", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold) }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FeatureRow("Temples", "Famous and lesser-known sacred places", "ॐ")
                FeatureRow("Ghats & Ganga Aarti", "Explore the riverfront and its traditions", "दी")
                FeatureRow("History & Heritage", "Stories, architecture and cultural context", "इत")
                FeatureRow("Plan Your Darshan", "Create a practical visit plan", "✓")
                FeatureRow("Community Tips", "Useful information shared by visitors", "♡")
            }
        }
        item { Text("Information will show its source and last-verified date. Live timings and arrangements can change; check official notices before travelling.", color = Color.Gray, fontSize = 11.sp, lineHeight = 16.sp) }
    }
}

@Composable
private fun FeatureRow(title: String, subtitle: String, symbol: String) {
    Surface(shape = RoundedCornerShape(18.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).background(Lavender, CircleShape), contentAlignment = Alignment.Center) { Text(symbol, color = Saffron, fontWeight = FontWeight.Bold, fontSize = 17.sp) }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Text(subtitle, color = Color.Gray, fontSize = 12.sp)
            }
            Text("›", color = Saffron, fontSize = 25.sp)
        }
    }
}

@Composable
private fun PlaceholderScreen(title: String, description: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.Explore, contentDescription = null, tint = Saffron, modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(16.dp))
        Text(title, color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(description, color = Color.Gray, fontSize = 14.sp, lineHeight = 21.sp)
        Spacer(Modifier.height(16.dp))
        Text("Planned for the next development phases", color = Saffron, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

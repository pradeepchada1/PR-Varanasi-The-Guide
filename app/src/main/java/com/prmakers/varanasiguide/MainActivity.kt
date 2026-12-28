package com.prmakers.varanasiguide

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Saffron = Color(0xFFB85C24)
private val Ink = Color(0xFF27243A)
private val Canvas = Color(0xFFFFFAF4)
private val Lavender = Color(0xFFF0ECFA)
private val Muted = Color(0xFF716C7D)

private enum class Tab(val label: String) { HOME("Home"), TEMPLES("Temples"), MAP("Explore"), JOURNEY("Journey"), MORE("More") }
private val categories = listOf("All", "Temples", "Ghats", "Heritage", "Visitor help")
private val languages = listOf("English", "हिन्दी", "తెలుగు", "தமிழ்", "ಕನ್ನಡ", "മലയാളം", "मराठी", "ગુજરાતી", "বাংলা", "ਪੰਜਾਬੀ", "ଓଡ଼ିଆ", "অসমীয়া", "اردو")
private data class GuidePlace(
    val id: String, val name: String, val category: String, val summary: String,
    val sourceLabel: String, val sourceUrl: String, val checked: String = "2026-12-28"
)

private val starterPlaces = listOf(
    GuidePlace("kashi-vishwanath", "Shri Kashi Vishwanath Temple", "Temples",
        "Dedicated to Lord Shiva and revered as a Jyotirlinga. The present temple structure is attributed to Maharani Ahilyabai Holkar in 1780; the temple's own history and local traditions should be read separately.",
        "District Varanasi, Government of Uttar Pradesh", "https://varanasi.nic.in/temples-of-importance/"),
    GuidePlace("maa-annapurna", "Maa Annapurna Temple", "Temples",
        "A temple dedicated to Goddess Annapurna, associated with nourishment. The district tourism listing places it near Kashi Vishwanath Temple.",
        "District Varanasi, Government of Uttar Pradesh", "https://varanasi.nic.in/temples-of-importance/"),
    GuidePlace("sankatha", "Sankatha Temple", "Temples",
        "A temple dedicated to Devi Sankatha, listed near Sindhia Ghat. The district listing also mentions Navagraha shrines in the vicinity.",
        "District Varanasi, Government of Uttar Pradesh", "https://varanasi.nic.in/temples-of-importance/"),
    GuidePlace("kal-bhairav", "Kal Bhairav Temple", "Temples",
        "An important Shiva temple in Varanasi. The belief that Kal Bhairav is the guardian or Kotwal of Kashi is a religious tradition, not a measurable historical claim.",
        "District Varanasi, Government of Uttar Pradesh", "https://varanasi.nic.in/temples-of-importance/"),
    GuidePlace("mrityunjay-mahadev", "Mrityunjay Mahadev Temple", "Temples",
        "A Shiva temple on the Daranagar–Kal Bhairav route. The district listing notes a nearby well of religious significance; health-related claims about its water are not verified here.",
        "District Varanasi, Government of Uttar Pradesh", "https://varanasi.nic.in/temples-of-importance/"),
    GuidePlace("new-vishwanath", "New Vishwanath Temple (BHU)", "Temples",
        "A modern temple within Banaras Hindu University, planned by Pandit Madan Mohan Malaviya and built by the Birla family, according to the district listing.",
        "District Varanasi, Government of Uttar Pradesh", "https://varanasi.nic.in/temples-of-importance/"),
    GuidePlace("tulsi-manas", "Tulsi Manas Temple", "Temples",
        "A temple dedicated to Lord Rama. The district listing associates the site with Tulsidas and the Ramcharitmanas tradition.",
        "District Varanasi, Government of Uttar Pradesh", "https://varanasi.nic.in/temples-of-importance/"),
    GuidePlace("sankat-mochan", "Sankat Mochan Hanuman Temple", "Temples",
        "A Hanuman temple associated with Goswami Tulsidas. The Kashi official portal describes its devotional and cultural importance, including the annual music festival.",
        "Kashi Official Web Portal", "https://www.darshan.kashi.gov.in/listing-details/shri-sankat-mochan-temple"),
    GuidePlace("durga-kund", "Shri Durga Temple (Durga Kund)", "Temples",
        "A temple dedicated to Goddess Durga beside the sacred Durga Kund. The district listing describes the temple as an 18th-century structure.",
        "Kashi Official Web Portal", "https://www.darshan.kashi.gov.in/listing-details/shri-durga-temple"),
    GuidePlace("bharat-mata", "Bharat Mata Temple", "Temples",
        "A distinctive temple housing a marble relief map of India. The district listing records its inauguration by Mahatma Gandhi in 1936.",
        "District Varanasi, Government of Uttar Pradesh", "https://varanasi.nic.in/temples-of-importance/"),
    GuidePlace("dashashwamedh-ghat", "Dashashwamedh Ghat", "Ghats",
        "A major Ganga riverfront ghat. The district's published sacred-ghats article names it among the places associated with Ganga Aarti; this is not a guarantee of today's schedule.",
        "District Varanasi, Government of Uttar Pradesh", "https://varanasi.nic.in/hi/18588-2/attachment/2018040913/"),
    GuidePlace("assi-ghat", "Assi Ghat", "Ghats",
        "A well-known southern riverfront ghat. The district's published sacred-ghats article mentions Ganga Aarti and morning cultural activities at Assi; confirm current programmes locally.",
        "District Varanasi, Government of Uttar Pradesh", "https://varanasi.nic.in/hi/18588-2/attachment/2018040913/"),
    GuidePlace("kedar-ghat", "Kedar Ghat", "Ghats",
        "A Ganga riverfront ghat named by the district's published sacred-ghats article among places associated with Ganga Aarti. No current event timing is asserted.",
        "District Varanasi, Government of Uttar Pradesh", "https://varanasi.nic.in/hi/18588-2/attachment/2018040913/"),
    GuidePlace("panchganga-ghat", "Panchganga Ghat", "Ghats",
        "A Ganga riverfront ghat named by the district's published sacred-ghats article among places associated with Ganga Aarti. No current event timing is asserted.",
        "District Varanasi, Government of Uttar Pradesh", "https://varanasi.nic.in/hi/18588-2/attachment/2018040913/"),
    GuidePlace("sheetla-ghat", "Sheetla Ghat", "Ghats",
        "A Ganga riverfront ghat named by the district's published sacred-ghats article among places associated with Ganga Aarti. No current event timing is asserted.",
        "District Varanasi, Government of Uttar Pradesh", "https://varanasi.nic.in/hi/18588-2/attachment/2018040913/")
)


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { VaranasiGuideApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VaranasiGuideApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("varanasi_guide_local", Context.MODE_PRIVATE) }
    var tab by remember { mutableStateOf(Tab.HOME) }
    var page by remember { mutableStateOf("Home") }
    var query by remember { mutableStateOf("") }
    var language by remember { mutableStateOf(prefs.getString("language", "English") ?: "English") }
    var category by remember { mutableStateOf("All") }
    var draftTitle by remember { mutableStateOf("") }
    var draftDetails by remember { mutableStateOf("") }
    var draftType by remember { mutableStateOf("Place correction") }
    var notice by remember { mutableStateOf<String?>(null) }
    val saved = remember { mutableStateListOf<String>().apply { addAll(prefs.getStringSet("saved_places", emptySet()) ?: emptySet()) } }
    val itinerary = remember { mutableStateListOf<String>().apply { addAll(prefs.getStringSet("itinerary", emptySet()) ?: emptySet()) } }
    val visited = remember { mutableStateListOf<String>().apply { addAll(prefs.getStringSet("visited_places", emptySet()) ?: emptySet()) } }
    val drafts = remember { mutableStateListOf<String>().apply { addAll(prefs.getStringSet("community_drafts", emptySet()) ?: emptySet()) } }

    fun persist(key: String, values: List<String>) { prefs.edit().putStringSet(key, values.toSet()).apply() }
    fun open(destination: String) {
        page = destination
        tab = when (destination) {
            "Temples" -> Tab.TEMPLES
            "Explore Map" -> Tab.MAP
            "My Journey" -> Tab.JOURNEY
            "Community & More", "Community Contribution", "Visitor Essentials", "Ghats & Riverfront", "History & Heritage", "About & Data" -> Tab.MORE
            else -> tab
        }
    }

    MaterialTheme(colorScheme = lightColorScheme(primary = Saffron, onPrimary = Color.White, background = Canvas, surface = Color.White, onSurface = Ink, secondary = Color(0xFF75669A))) {
        Scaffold(
            containerColor = Canvas,
            topBar = {
                TopAppBar(
                    title = { Column { Text("Varanasi - The Guide", fontWeight = FontWeight.Bold, fontSize = 17.sp); Text("A free guide to Kashi", fontSize = 11.sp, color = Muted) } },
                    actions = {
                        var expanded by remember { mutableStateOf(false) }
                        TextButton(onClick = { expanded = true }) { Text(language, color = Saffron, fontSize = 12.sp) }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            languages.forEach { option ->
                                DropdownMenuItem(text = { Text(option) }, onClick = {
                                    language = option
                                    prefs.edit().putString("language", option).apply()
                                    expanded = false
                                    notice = "Language preference saved. Translated content packs are not included yet."
                                })
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Canvas)
                )
            },
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    Tab.values().forEach { item ->
                        val icon = when (item) {
                            Tab.HOME -> Icons.Default.Home
                            Tab.TEMPLES -> Icons.Default.TempleHindu
                            Tab.MAP -> Icons.Default.Map
                            Tab.JOURNEY -> Icons.Default.Explore
                            Tab.MORE -> Icons.Default.MoreHoriz
                        }
                        NavigationBarItem(selected = tab == item, onClick = { tab = item; page = item.label },
                            icon = { Icon(icon, contentDescription = item.label) }, label = { Text(item.label, fontSize = 10.sp) })
                    }
                }
            }
        ) { padding ->
            when (tab) {
                Tab.HOME -> HomeScreen(Modifier.padding(padding), ::open, query, { query = it })
                Tab.TEMPLES -> DirectoryScreen(Modifier.padding(padding), query, { query = it }, category, { category = it }, saved, itinerary, visited, ::persist)
                Tab.MAP -> MapScreen(Modifier.padding(padding), ::open)
                Tab.JOURNEY -> JourneyScreen(Modifier.padding(padding), saved, itinerary, visited, ::persist)
                Tab.MORE -> MoreScreen(Modifier.padding(padding), page, { page = it }, draftTitle, { draftTitle = it }, draftDetails, { draftDetails = it },
                    draftType, { draftType = it }, drafts, { persist("community_drafts", drafts) }, notice, { notice = it })
            }
        }
    }
}

@Composable
private fun HomeScreen(modifier: Modifier, onOpen: (String) -> Unit, query: String, onQuery: (String) -> Unit) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
        item {
            Text("NAMASTE, WELCOME TO", color = Saffron, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Text("Kashi", color = Ink, fontSize = 34.sp, fontWeight = FontWeight.Bold)
            Text("Your companion for discovering Varanasi", color = Muted, fontSize = 14.sp)
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(query, onQuery, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Search temples, ghats and places") },
                leadingIcon = { Icon(Icons.Default.Search, null) }, singleLine = true, shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences))
            if (query.isNotBlank()) TextButton(onClick = { onOpen("Temples") }) { Text("Search the directory for “$query”") }
        }
        item {
            Surface(color = Lavender, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("Explore the spiritual heart of India", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Ink)
                    Text("A practical, respectful guide to sacred places, the riverfront, heritage and visitor essentials.", color = Ink, fontSize = 14.sp, lineHeight = 21.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.OfflineBolt, null, tint = Saffron, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Designed to work offline • Free for everyone", color = Saffron, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        item { Text("Explore Kashi", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Ink) }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                HomeTile("Temple directory", "Major, historic and lesser-known temples", "ॐ") { onOpen("Temples") }
                HomeTile("Ghats & Ganga riverfront", "History, access and visitor guidance", "गं") { onOpen("Ghats & Riverfront") }
                HomeTile("History & heritage", "Architecture, culture and documented history", "इत") { onOpen("History & Heritage") }
                HomeTile("Explore map", "Offline map packages and place locations", "⌖") { onOpen("Explore Map") }
                HomeTile("Plan your journey", "Save places and build your own itinerary", "✓") { onOpen("My Journey") }
                HomeTile("Visitor essentials", "Transport, food, stays and useful services", "＋") { onOpen("Visitor Essentials") }
            }
        }
        item { Text("We distinguish verified facts, historical records, religious traditions and community reports. Time-sensitive information always needs a last-checked date.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp) }
    }
}

@Composable
private fun HomeTile(title: String, subtitle: String, symbol: String, onClick: () -> Unit) {
    Surface(color = Color.White, shape = RoundedCornerShape(17.dp), modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).background(Lavender, CircleShape), contentAlignment = Alignment.Center) { Text(symbol, color = Saffron, fontWeight = FontWeight.Bold, fontSize = 17.sp) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) { Text(title, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp); Text(subtitle, color = Muted, fontSize = 11.sp) }
            Icon(Icons.Default.ChevronRight, null, tint = Saffron)
        }
    }
}

@Composable
private fun DirectoryScreen(modifier: Modifier, query: String, onQuery: (String) -> Unit, category: String, onCategory: (String) -> Unit,
    saved: MutableList<String>, itinerary: MutableList<String>, visited: MutableList<String>, persist: (String, List<String>) -> Unit) {
    val uriHandler = LocalUriHandler.current
    val visiblePlaces = starterPlaces.filter { place ->
        (category == "All" || category == place.category) &&
            (query.isBlank() || place.name.contains(query, true) || place.summary.contains(query, true))
    }
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Discover sacred places", color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text("Starter directory • source-checked from government tourism listings", color = Muted, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(query, onQuery, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Search by name or detail") },
                leadingIcon = { Icon(Icons.Default.Search, null) }, singleLine = true)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                categories.forEach { option -> FilterChip(selected = category == option, onClick = { onCategory(option) }, label = { Text(option, fontSize = 10.sp) }) }
            }
        }
        item { Text("${visiblePlaces.size} listed places", color = Saffron, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
        if (visiblePlaces.isEmpty()) item {
            Surface(color = Color.White, shape = RoundedCornerShape(16.dp)) {
                Text("No matching records in the current starter catalogue. More temples, including smaller neighbourhood shrines, will be added after source review.", Modifier.padding(18.dp), color = Muted, fontSize = 13.sp)
            }
        }
        items(visiblePlaces, key = { it.id }) { place ->
            Surface(color = Color.White, shape = RoundedCornerShape(17.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(place.name, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(place.summary, color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
                    Text("Source: ${place.sourceLabel} ↗", color = Saffron, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable { uriHandler.openUri(place.sourceUrl) })
                    Text("Checked: ${place.checked} • Opening hours and access not confirmed here", color = Muted, fontSize = 10.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            if (!saved.contains(place.name)) { saved.add(place.name); persist("saved_places", saved) }
                        }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.BookmarkBorder, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(5.dp)); Text(if (saved.contains(place.name)) "Saved" else "Save")
                        }
                        Button(onClick = {
                            if (!itinerary.contains(place.name)) { itinerary.add(place.name); persist("itinerary", itinerary) }
                        }, modifier = Modifier.weight(1f)) { Text(if (itinerary.contains(place.name)) "In journey" else "Add to journey") }
                    }
                    TextButton(onClick = {
                        if (visited.contains(place.name)) visited.remove(place.name) else visited.add(place.name)
                        persist("visited_places", visited)
                    }) {
                        Icon(if (visited.contains(place.name)) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(if (visited.contains(place.name)) "Visited" else "Mark as visited")
                    }
                }
            }
        }
        item { Text("These are initial records, not a complete temple census. Religious beliefs are labelled as traditions; volatile timings are intentionally omitted until verified.", color = Muted, fontSize = 10.sp, lineHeight = 15.sp) }
    }
}

@Composable
private fun MapScreen(modifier: Modifier, onOpen: (String) -> Unit) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Explore Varanasi", color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Surface(color = Color.White, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth().weight(1f)) {
            Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Icon(Icons.Default.Map, null, tint = Saffron, modifier = Modifier.size(58.dp))
                Spacer(Modifier.height(12.dp))
                Text("Offline map package", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text("The map screen is prepared, but map tiles and routing data are not bundled yet. Offline maps need a properly licensed downloadable dataset and local road-routing data. We will not bulk-download from public OSM tile servers or depend on a paid map API.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
                Spacer(Modifier.height(12.dp))
                Text("OpenStreetMap data requires attribution and licence compliance when integrated.", color = Saffron, fontSize = 11.sp)
            }
        }
        Button(onClick = { onOpen("Visitor Essentials") }, modifier = Modifier.fillMaxWidth()) { Text("Visitor essentials") }
    }
}

@Composable
private fun JourneyScreen(modifier: Modifier, saved: MutableList<String>, itinerary: MutableList<String>, visited: MutableList<String>, persist: (String, List<String>) -> Unit) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        item {
            Text("My Journey", color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text("Your plans and saved places are stored locally on this device.", color = Muted, fontSize = 13.sp)
            Text("My itinerary", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
        if (itinerary.isEmpty()) item {
            Surface(color = Color.White, shape = RoundedCornerShape(16.dp)) {
                Text("Your itinerary is empty. When place records are connected, you will be able to add them here and organise your visit without an account.", Modifier.padding(16.dp), color = Muted, fontSize = 13.sp)
            }
        }
        items(itinerary.toList()) { place -> ListRow(place, "In your itinerary", Icons.Default.Event) { itinerary.remove(place); persist("itinerary", itinerary) } }
        item { Text("Saved places (${saved.size})", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold) }
        items(saved.toList()) { place -> ListRow(place, "Saved locally", Icons.Default.Bookmark) { saved.remove(place); persist("saved_places", saved) } }
        item { Text("Visited checklist (${visited.size})", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold) }
        if (visited.isEmpty()) item { Text("Places you mark as visited will appear here.", color = Muted, fontSize = 12.sp) }
        items(visited.toList()) { place -> ListRow(place, "Visited", Icons.Default.CheckCircle) { visited.remove(place); persist("visited_places", visited) } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MoreScreen(modifier: Modifier, page: String, setPage: (String) -> Unit, title: String, setTitle: (String) -> Unit,
    details: String, setDetails: (String) -> Unit, type: String, setType: (String) -> Unit,
    drafts: MutableList<String>, persist: () -> Unit, notice: String?, setNotice: (String?) -> Unit) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        item {
            Text(if (page == "Community & More" || page == "More") "More for your visit" else page, color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text("Helpful information and community tools", color = Muted, fontSize = 13.sp)
        }
        if (page == "Community & More" || page == "More") {
            item { HomeTile("Ghats & Riverfront", "Riverfront guide and safety notes", "गं") { setPage("Ghats & Riverfront") } }
            item { HomeTile("History & Heritage", "Historical and cultural references", "इत") { setPage("History & Heritage") } }
            item { HomeTile("Visitor Essentials", "Food, stays, transport and services", "＋") { setPage("Visitor Essentials") } }
            item { HomeTile("Community contribution", "Prepare a correction or local tip", "♡") { setPage("Community Contribution") } }
            item { HomeTile("About & data principles", "Sources, privacy and offline use", "i") { setPage("About & Data") } }
        } else if (page == "Community Contribution") {
            item {
                Text("Contribute a correction or visitor tip", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Drafts are saved only on this device. They are not uploaded or visible to other visitors. Public publishing needs a free, moderated distribution process and is not enabled yet.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
            }
            item {
                var expanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                    OutlinedTextField(value = type, onValueChange = {}, readOnly = true, label = { Text("Contribution type") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) }, modifier = Modifier.menuAnchor().fillMaxWidth())
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        listOf("Place correction", "Local visitor tip", "Accessibility update", "Historical reference").forEach { option ->
                            DropdownMenuItem(text = { Text(option) }, onClick = { setType(option); expanded = false })
                        }
                    }
                }
            }
            item { OutlinedTextField(title, setTitle, modifier = Modifier.fillMaxWidth(), label = { Text("Place or subject") }, singleLine = true) }
            item { OutlinedTextField(details, setDetails, modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp), label = { Text("Details and source, if known") },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)) }
            item {
                Button(onClick = {
                    if (title.isNotBlank() && details.isNotBlank()) {
                        drafts.add(0, "$type — $title: $details")
                        persist(); setTitle(""); setDetails(""); setNotice("Draft saved on this device.")
                    } else setNotice("Please enter a subject and details.")
                }, modifier = Modifier.fillMaxWidth()) { Text("Save draft locally") }
            }
            if (!notice.isNullOrBlank()) item { Text(notice ?: "", color = Saffron, fontSize = 12.sp) }
            item { Text("Local drafts (${drafts.size})", color = Ink, fontWeight = FontWeight.Bold) }
            items(drafts) { Text("• $it", color = Muted, fontSize = 12.sp) }
        } else {
            item {
                Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(when (page) {
                            "Ghats & Riverfront" -> "Ghats and riverfront guide"
                            "History & Heritage" -> "History, architecture and living traditions"
                            "Visitor Essentials" -> "Visitor essentials"
                            else -> "About this guide"
                        }, color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(when (page) {
                            "Ghats & Riverfront" -> "Individual ghat records will include verified names, access notes, facilities, safety guidance, source references and checked dates. Aarti schedules are time-sensitive and will not be guessed."
                            "History & Heritage" -> "Entries will clearly separate documented history, scholarly interpretation, religious belief and local oral tradition, with references for factual claims."
                            "Visitor Essentials" -> "Directory sections will cover food, accommodation, transport, hospitals, toilets, drinking water and parking. Contact details and operating information will show when they were last checked."
                            else -> "This app is designed to remain free: no ads, subscriptions, mandatory account or paid APIs. Personal journey data stays on your device. Location will only be requested if a future nearby or navigation feature needs it."
                        }, color = Muted, fontSize = 13.sp, lineHeight = 20.sp)
                        Text("Content status: awaiting source-checked records", color = Saffron, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                    }
                }
            }
            item { OutlinedButton(onClick = { setPage("Community & More"); setNotice(null) }, modifier = Modifier.fillMaxWidth()) { Text("Back to More") } }
        }
    }
}

@Composable
private fun ListRow(title: String, subtitle: String, icon: ImageVector, onRemove: () -> Unit) {
    Surface(color = Color.White, shape = RoundedCornerShape(15.dp), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Saffron)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) { Text(title, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold); Text(subtitle, color = Muted, fontSize = 11.sp) }
            IconButton(onClick = onRemove) { Icon(Icons.Default.DeleteOutline, contentDescription = "Remove", tint = Muted) }
        }
    }
}

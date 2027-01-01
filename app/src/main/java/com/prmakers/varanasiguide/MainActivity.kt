package com.prmakers.varanasiguide

import android.app.Application
import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.graphics.Brush
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import java.io.FileOutputStream
import java.io.FileInputStream
import java.io.DataInputStream
import java.util.PriorityQueue
import java.util.zip.GZIPInputStream
import org.mapsforge.core.model.LatLong
import org.mapsforge.map.android.graphics.AndroidGraphicFactory
import org.mapsforge.map.android.util.AndroidUtil
import org.mapsforge.map.android.view.MapView as MapsforgeMapView
import org.mapsforge.map.layer.renderer.TileRendererLayer
import org.mapsforge.map.layer.overlay.Marker
import org.mapsforge.map.layer.overlay.Polyline
import org.mapsforge.core.graphics.Style
import org.json.JSONObject
import org.json.JSONArray
import org.mapsforge.map.reader.MapFile
import org.mapsforge.map.rendertheme.internal.MapsforgeThemes


private val LocalAppLanguage = androidx.compose.runtime.compositionLocalOf { "English" }
private val appTranslations: Map<String, Map<String, String>> = mapOf(
    "हिन्दी" to mapOf(
        "Home" to "होम",
        "Temples" to "मंदिर",
        "Explore" to "खोजें",
        "Journey" to "मेरी यात्रा",
        "More" to "और",
        "A free guide to Kashi" to "काशी के लिए निःशुल्क मार्गदर्शिका",
        "Discover sacred places" to "पवित्र स्थलों की खोज करें",
        "Explore the city" to "शहर की खोज करें",
        "Choose a starting point for your Kashi visit" to "काशी यात्रा की शुरुआत यहाँ से करें",
        "Temple directory" to "मंदिर सूची",
        "Ghats & Ganga riverfront" to "घाट और गंगा तट",
        "History & heritage" to "इतिहास और विरासत",
        "Explore map" to "मानचित्र देखें",
        "Plan your journey" to "अपनी यात्रा बनाएँ",
        "Visitor essentials" to "यात्रियों के लिए ज़रूरी जानकारी",
        "Information with care" to "सत्यापित जानकारी",
        "Search temples, ghats and places" to "मंदिर, घाट और स्थान खोजें",
        "Explore Kashi" to "काशी घूमें",
        "Search by name or detail" to "नाम या जानकारी से खोजें",
        "All" to "सभी",
        "Ghats" to "घाट",
        "View place details" to "स्थान का विवरण देखें",
        "Save" to "सहेजें",
        "Saved" to "सहेजा गया",
        "Add to journey" to "यात्रा में जोड़ें",
        "In journey" to "यात्रा में शामिल",
        "Mark as visited" to "देखे गए के रूप में चिह्नित करें",
        "Visited" to "देख लिया",
        "My Journey" to "मेरी यात्रा",
        "My itinerary" to "मेरी यात्रा योजना",
        "More for your visit" to "आपकी यात्रा के लिए और जानकारी",
        "Helpful information and community tools" to "उपयोगी जानकारी और समुदाय सुविधाएँ",
        "Community contribution" to "समुदाय का योगदान",
        "Contribute a correction or visitor tip" to "सुधार या यात्री सुझाव दें",
        "Contribution type" to "योगदान का प्रकार",
        "Place or subject" to "स्थान या विषय",
        "Details and source, if known" to "विवरण और स्रोत, यदि ज्ञात हो",
        "Save draft locally" to "ड्राफ़्ट डिवाइस में सहेजें",
        "Back to More" to "वापस जाएँ",
        "Open source" to "स्रोत खोलें",
        "Close" to "बंद करें",
        "Offline map package" to "ऑफ़लाइन मानचित्र",
        "Not available in this build yet" to "इस संस्करण में अभी उपलब्ध नहीं"
    ),
    "తెలుగు" to mapOf(
        "Home" to "హోమ్",
        "Temples" to "దేవాలయాలు",
        "Explore" to "అన్వేషణ",
        "Journey" to "నా ప్రయాణం",
        "More" to "మరిన్ని",
        "A free guide to Kashi" to "కాశీకి ఉచిత మార్గదర్శిని",
        "Discover sacred places" to "పవిత్ర స్థలాలను కనుగొనండి",
        "Explore the city" to "నగరాన్ని అన్వేషించండి",
        "Choose a starting point for your Kashi visit" to "మీ కాశీ యాత్రను ఇక్కడ ప్రారంభించండి",
        "Temple directory" to "దేవాలయాల జాబితా",
        "Ghats & Ganga riverfront" to "ఘాట్‌లు & గంగా తీరం",
        "History & heritage" to "చరిత్ర & వారసత్వం",
        "Explore map" to "మ్యాప్ చూడండి",
        "Plan your journey" to "మీ ప్రయాణాన్ని ప్లాన్ చేయండి",
        "Visitor essentials" to "ప్రయాణికులకు అవసరమైన సమాచారం",
        "Information with care" to "జాగ్రత్తగా ధృవీకరించిన సమాచారం",
        "Search temples, ghats and places" to "దేవాలయాలు, ఘాట్‌లు, ప్రదేశాలు వెతకండి",
        "Explore Kashi" to "కాశీని అన్వేషించండి",
        "Search by name or detail" to "పేరు లేదా వివరాలతో వెతకండి",
        "All" to "అన్నీ",
        "Ghats" to "ఘాట్‌లు",
        "View place details" to "ప్రదేశ వివరాలు చూడండి",
        "Save" to "సేవ్ చేయండి",
        "Saved" to "సేవ్ చేయబడింది",
        "Add to journey" to "ప్రయాణంలో చేర్చండి",
        "In journey" to "ప్రయాణంలో ఉంది",
        "Mark as visited" to "సందర్శించినట్లు గుర్తించండి",
        "Visited" to "సందర్శించారు",
        "My Journey" to "నా ప్రయాణం",
        "My itinerary" to "నా ప్రయాణ ప్రణాళిక",
        "More for your visit" to "మీ యాత్రకు మరింత సమాచారం",
        "Helpful information and community tools" to "ఉపయోగకరమైన సమాచారం మరియు కమ్యూనిటీ సాధనాలు",
        "Community contribution" to "కమ్యూనిటీ సహకారం",
        "Contribute a correction or visitor tip" to "సవరణ లేదా ప్రయాణికుల సూచన ఇవ్వండి",
        "Contribution type" to "సహకారం రకం",
        "Place or subject" to "ప్రదేశం లేదా విషయం",
        "Details and source, if known" to "వివరాలు మరియు మూలం, తెలిస్తే",
        "Save draft locally" to "డ్రాఫ్ట్‌ను పరికరంలో సేవ్ చేయండి",
        "Back to More" to "వెనక్కి వెళ్లండి",
        "Open source" to "మూలాన్ని తెరవండి",
        "Close" to "మూసివేయండి",
        "Offline map package" to "ఆఫ్‌లైన్ మ్యాప్",
        "Not available in this build yet" to "ఈ వెర్షన్‌లో ఇంకా అందుబాటులో లేదు"
    )
)
private val extraTranslations = mapOf(
    "हिन्दी" to mapOf(
        "NAMASTE  •  WELCOME TO KASHI" to "नमस्ते • काशी में आपका स्वागत है",
        "Discover the\\nsoul of Varanasi." to "वाराणसी की आत्मा को जानें।",
        "Sacred places, riverfront stories and practical guidance — thoughtfully brought together." to "पवित्र स्थल, घाटों की कथाएँ और उपयोगी यात्रा जानकारी।",
        "Sources and checked dates are shown. Timings and facilities are not guessed." to "स्रोत और जाँच की तारीख दी गई है। समय और सुविधाओं का अनुमान नहीं लगाया गया है।",
        "Free for everyone • No ads • No subscription • No account required" to "सभी के लिए निःशुल्क • विज्ञापन नहीं • सदस्यता नहीं • खाता आवश्यक नहीं",
        "Starter directory • source-checked from government tourism listings" to "प्रारंभिक सूची • सरकारी पर्यटन स्रोतों से जाँची गई",
        "No matching records in the current starter catalogue. More temples, including smaller neighbourhood shrines, will be added after source review." to "इस प्रारंभिक सूची में कोई मेल नहीं मिला। स्रोतों की जाँच के बाद और मंदिर जोड़े जाएँगे।"
    ),
    "తెలుగు" to mapOf(
        "NAMASTE  •  WELCOME TO KASHI" to "నమస్తే • కాశీకి స్వాగతం",
        "Discover the\\nsoul of Varanasi." to "వారణాసి ఆత్మను అన్వేషించండి.",
        "Sacred places, riverfront stories and practical guidance — thoughtfully brought together." to "పవిత్ర స్థలాలు, ఘాట్‌ల కథలు, ప్రయాణానికి ఉపయోగపడే సమాచారం — ఒకే చోట.",
        "Sources and checked dates are shown. Timings and facilities are not guessed." to "మూలాలు, పరిశీలించిన తేదీలు చూపబడతాయి. సమయాలు, సౌకర్యాలు ఊహించి ఇవ్వబడవు.",
        "Free for everyone • No ads • No subscription • No account required" to "అందరికీ ఉచితం • ప్రకటనలు లేవు • చందా లేదు • ఖాతా అవసరం లేదు",
        "Starter directory • source-checked from government tourism listings" to "ప్రారంభ జాబితా • ప్రభుత్వ పర్యాటక వనరులతో పరిశీలించబడింది",
        "No matching records in the current starter catalogue. More temples, including smaller neighbourhood shrines, will be added after source review." to "ప్రస్తుత ప్రారంభ జాబితాలో సరిపోలే సమాచారం లేదు. మూలాలను పరిశీలించిన తర్వాత మరిన్ని దేవాలయాలు చేర్చబడతాయి."
    )
)
@Composable private fun tr(text: String): String { val key = text.replace("\n", "\\n"); return extraTranslations[LocalAppLanguage.current]?.get(key) ?: appTranslations[LocalAppLanguage.current]?.get(key) ?: text }

private val Saffron = Color(0xFFB85C24)
private val Ink = Color(0xFF27243A)
private val Canvas = Color(0xFFFFFAF4)
private val Lavender = Color(0xFFF0ECFA)
private val Muted = Color(0xFF716C7D)

private enum class Tab(val label: String) { HOME("Home"), TEMPLES("Temples"), MAP("Explore"), JOURNEY("Journey"), MORE("More") }
private val categories = listOf("All", "Temples", "Ghats")
private val languages = listOf("English", "हिन्दी", "తెలుగు")
private data class OfflinePlace(val name: String, val latitude: Double, val longitude: Double, val category: String)

private data class WalkingGraph(
    val latitudes: IntArray,
    val longitudes: IntArray,
    val offsets: IntArray,
    val edgeTargets: IntArray,
    val edgeDistances: FloatArray
)
private data class WalkingRoute(val points: List<LatLong>, val distanceMeters: Double)
private data class RouteQueueNode(val node: Int, val score: Double)

private fun geoDistance(lat1Value: Double, lon1Value: Double, lat2Value: Double, lon2Value: Double): Double {
    val radius = 6371000.0
    val lat1 = Math.toRadians(lat1Value)
    val lat2 = Math.toRadians(lat2Value)
    val dLat = Math.toRadians(lat2Value - lat1Value)
    val dLon = Math.toRadians(lon2Value - lon1Value)
    val h = kotlin.math.sin(dLat / 2) * kotlin.math.sin(dLat / 2) +
        kotlin.math.cos(lat1) * kotlin.math.cos(lat2) *
        kotlin.math.sin(dLon / 2) * kotlin.math.sin(dLon / 2)
    return 2 * radius * kotlin.math.asin(kotlin.math.sqrt(h.coerceIn(0.0, 1.0)))
}

private fun loadWalkingGraph(file: File): WalkingGraph {
    DataInputStream(GZIPInputStream(FileInputStream(file))).use { input ->
        val magic = ByteArray(4)
        input.readFully(magic)
        check(String(magic, Charsets.US_ASCII) == "VWG1") { "Unsupported walking graph format" }
        val nodeCount = input.readInt()
        val edgeCount = input.readInt()
        require(nodeCount in 1..2_000_000 && edgeCount in 1..8_000_000) { "Invalid walking graph size" }

        val latitudes = IntArray(nodeCount)
        val longitudes = IntArray(nodeCount)
        for (i in 0 until nodeCount) {
            latitudes[i] = input.readInt()
            longitudes[i] = input.readInt()
        }

        val edgeFrom = IntArray(edgeCount)
        val edgeTargets = IntArray(edgeCount)
        val edgeDistances = FloatArray(edgeCount)
        val degree = IntArray(nodeCount)
        for (i in 0 until edgeCount) {
            val from = input.readInt()
            val to = input.readInt()
            val distance = input.readFloat()
            require(from in 0 until nodeCount && to in 0 until nodeCount && distance >= 0f) { "Invalid walking edge" }
            edgeFrom[i] = from
            edgeTargets[i] = to
            edgeDistances[i] = distance
            degree[from]++
        }

        val offsets = IntArray(nodeCount + 1)
        for (i in 0 until nodeCount) offsets[i + 1] = offsets[i] + degree[i]
        val cursor = offsets.copyOf()
        val sortedTargets = IntArray(edgeCount)
        val sortedDistances = FloatArray(edgeCount)
        for (i in 0 until edgeCount) {
            val position = cursor[edgeFrom[i]]++
            sortedTargets[position] = edgeTargets[i]
            sortedDistances[position] = edgeDistances[i]
        }
        return WalkingGraph(latitudes, longitudes, offsets, sortedTargets, sortedDistances)
    }
}

private fun graphDistance(graph: WalkingGraph, a: Int, b: Int): Double =
    geoDistance(
        graph.latitudes[a] / 1_000_000.0,
        graph.longitudes[a] / 1_000_000.0,
        graph.latitudes[b] / 1_000_000.0,
        graph.longitudes[b] / 1_000_000.0
    )

private fun nearestGraphNode(graph: WalkingGraph, target: LatLong): Pair<Int, Double> {
    var bestIndex = -1
    var bestDistance = Double.POSITIVE_INFINITY
    for (index in graph.latitudes.indices) {
        val distance = geoDistance(
            graph.latitudes[index] / 1_000_000.0,
            graph.longitudes[index] / 1_000_000.0,
            target.latitude,
            target.longitude
        )
        if (distance < bestDistance) {
            bestDistance = distance
            bestIndex = index
        }
    }
    return bestIndex to bestDistance
}

private fun findOfflineWalkingRoute(file: File, start: LatLong, end: LatLong): WalkingRoute? {
    val graph = loadWalkingGraph(file)
    if (graph.latitudes.isEmpty()) return null
    val (startNode, startOffset) = nearestGraphNode(graph, start)
    val (endNode, endOffset) = nearestGraphNode(graph, end)
    if (startNode < 0 || endNode < 0 || startOffset > 800.0 || endOffset > 800.0) return null

    val scores = DoubleArray(graph.latitudes.size) { Double.POSITIVE_INFINITY }
    val parents = IntArray(graph.latitudes.size) { -1 }
    val closed = BooleanArray(graph.latitudes.size)
    val queue = PriorityQueue<RouteQueueNode>(compareBy { it.score })
    scores[startNode] = 0.0
    queue.add(RouteQueueNode(startNode, graphDistance(graph, startNode, endNode)))

    while (queue.isNotEmpty()) {
        val current = queue.poll().node
        if (closed[current]) continue
        if (current == endNode) break
        closed[current] = true
        for (edgeIndex in graph.offsets[current] until graph.offsets[current + 1]) {
            val next = graph.edgeTargets[edgeIndex]
            if (!closed[next]) {
                val candidate = scores[current] + graph.edgeDistances[edgeIndex].toDouble()
                if (candidate < scores[next]) {
                    scores[next] = candidate
                    parents[next] = current
                    queue.add(RouteQueueNode(next, candidate + graphDistance(graph, next, endNode)))
                }
            }
        }
    }
    if (!scores[endNode].isFinite()) return null
    val path = mutableListOf<LatLong>()
    var cursor = endNode
    while (cursor >= 0) {
        path.add(LatLong(graph.latitudes[cursor] / 1_000_000.0, graph.longitudes[cursor] / 1_000_000.0))
        if (cursor == startNode) break
        cursor = parents[cursor]
    }
    if (path.size == 0 || cursor != startNode) return null
    path.reverse()
    return WalkingRoute(path, scores[endNode] + startOffset + endOffset)
}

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
        AndroidGraphicFactory.createInstance(application)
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
    BackHandler(enabled = tab != Tab.HOME || page != "Home") {
        if (tab == Tab.MORE && page != "More" && page != "Community & More") { page = "More"; notice = null }
        else { tab = Tab.HOME; page = "Home" }
    }
    val saved = remember { mutableStateListOf<String>().apply { addAll(prefs.getStringSet("saved_places", emptySet()) ?: emptySet()) } }
    val itinerary = remember { mutableStateListOf<String>().apply { addAll(prefs.getStringSet("itinerary", emptySet()) ?: emptySet()) } }
    val visited = remember { mutableStateListOf<String>().apply { addAll(prefs.getStringSet("visited_places", emptySet()) ?: emptySet()) } }
    val drafts = remember { mutableStateListOf<String>().apply { addAll((prefs.getString("community_drafts_list", null)?.lines() ?: (prefs.getStringSet("community_drafts", emptySet()) ?: emptySet()).toList()).filter { it.isNotBlank() }) } }

    fun persist(key: String, values: List<String>) { val edit = prefs.edit(); if (key == "community_drafts") edit.putString("community_drafts_list", values.joinToString("\n")) else edit.putStringSet(key, values.toSet()); edit.apply() }
    fun open(destination: String) {
        page = destination
        tab = when (destination) {
            "Temples" -> Tab.TEMPLES
            "Explore Map" -> Tab.MAP
            "My Journey" -> Tab.JOURNEY
            "Community & More", "Community Contribution", "Visitor Essentials", "Ghats & Riverfront", "History & Heritage", "About & Data", "India Transport" -> Tab.MORE
            else -> tab
        }
    }

    CompositionLocalProvider(LocalAppLanguage provides language) {
    MaterialTheme(colorScheme = lightColorScheme(primary = Saffron, onPrimary = Color.White, background = Canvas, surface = Color.White, onSurface = Ink, secondary = Color(0xFF75669A))) {
        Scaffold(
            containerColor = Canvas,
            topBar = {
                TopAppBar(
                    title = { Column { Text("Varanasi - The Guide", fontWeight = FontWeight.Bold, fontSize = 17.sp); Text(tr("A free guide to Kashi"), fontSize = 11.sp, color = Muted) } },
                    actions = {
                        var expanded by remember { mutableStateOf(false) }
                        TextButton(onClick = { expanded = true }) { Text(language, color = Saffron, fontSize = 12.sp) }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            languages.forEach { option ->
                                DropdownMenuItem(text = { Text(option) }, onClick = {
                                    language = option
                                    prefs.edit().putString("language", option).apply()
                                    expanded = false
                                    notice = null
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
                            icon = { Icon(icon, contentDescription = tr(item.label)) }, label = { Text(tr(item.label), fontSize = 10.sp) })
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
}

@Composable
private fun HomeScreen(modifier: Modifier, onOpen: (String) -> Unit, query: String, onQuery: (String) -> Unit) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Surface(
                color = Color.Transparent, shape = RoundedCornerShape(28.dp), modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    Modifier.background(Brush.linearGradient(listOf(Color(0xFF4C345F), Color(0xFF80503F), Color(0xFFBD784D)))).padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(tr("NAMASTE  •  WELCOME TO KASHI"), color = Color.White.copy(alpha = .88f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    Text(tr("Discover the\nsoul of Varanasi."), color = Color.White, fontSize = 31.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold)
                    Text(tr("Sacred places, riverfront stories and practical guidance — thoughtfully brought together."), color = Color.White.copy(alpha = .92f), fontSize = 13.sp, lineHeight = 19.sp)
                    OutlinedTextField(
                        value = query, onValueChange = onQuery, modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Search temples, ghats and places", fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, null) }, singleLine = true,
                        shape = RoundedCornerShape(15.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White, unfocusedContainerColor = Color.White,
                            focusedBorderColor = Color.White, unfocusedBorderColor = Color.White,
                            focusedTextColor = Ink, unfocusedTextColor = Ink
                        )
                    )
                    Button(onClick = { onOpen("Temples") }, modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF874126))) {
                        Text("Explore Kashi", fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(7.dp)); Icon(Icons.Default.ArrowForward, null, modifier = Modifier.size(17.dp))
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HomeStat("15", "Initial place records", Icons.Default.TempleHindu, Modifier.weight(1f))
                HomeStat("Offline", "Personal journey", Icons.Default.Bookmark, Modifier.weight(1f))
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(tr("Explore the city"), color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(tr("Choose a starting point for your Kashi visit"), color = Muted, fontSize = 11.sp)
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HomeTile(tr("Temple directory"), "Source-attributed sacred place records", "ॐ") { onOpen("Temples") }
                HomeTile(tr("Ghats & Ganga riverfront"), "Explore the riverfront and its traditions", "गं") { onOpen("Ghats & Riverfront") }
                HomeTile(tr("History & heritage"), "Culture, architecture and documented history", "इत") { onOpen("History & Heritage") }
                HomeTile(tr("Explore map"), "Map package and routing availability", "⌖") { onOpen("Explore Map") }
                HomeTile(tr("Plan your journey"), "Save places and build an itinerary", "✓") { onOpen("My Journey") }
                HomeTile(tr("Visitor essentials"), "Transport, health and practical guidance", "＋") { onOpen("Visitor Essentials") }
            }
        }
        item {
            Surface(color = Color.White, shape = RoundedCornerShape(18.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEAE4DF))) {
                Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.VerifiedUser, null, tint = Saffron, modifier = Modifier.size(23.dp))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(tr("Information with care"), color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(tr("Sources and checked dates are shown. Timings and facilities are not guessed."), color = Muted, fontSize = 10.sp, lineHeight = 15.sp)
                    }
                }
            }
        }
        item { Text(tr("Free for everyone • No ads • No subscription • No account required"), color = Muted, fontSize = 10.sp, modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center) }
    }
}

@Composable
private fun HomeStat(value: String, label: String, icon: ImageVector, modifier: Modifier) {
    Surface(modifier, color = Color.White, shape = RoundedCornerShape(18.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEAE4DF))) {
        Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(36.dp).background(Lavender, CircleShape), contentAlignment = Alignment.Center) { Icon(icon, null, tint = Saffron) }
            Spacer(Modifier.width(9.dp))
            Column {
                Text(value, color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text(label, color = Muted, fontSize = 9.sp)
            }
        }
    }
}

@Composable
private fun HomeTile(title: String, subtitle: String, symbol: String, onClick: () -> Unit) {
    Surface(color = Color.White, shape = RoundedCornerShape(18.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEAE4DF)),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(45.dp).background(Lavender, RoundedCornerShape(15.dp)), contentAlignment = Alignment.Center) {
                Text(symbol, color = Saffron, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(subtitle, color = Muted, fontSize = 10.sp)
            }
            Icon(Icons.Default.ChevronRight, null, tint = Muted)
        }
    }
}

@Composable
private fun DirectoryScreen(modifier: Modifier, query: String, onQuery: (String) -> Unit, category: String, onCategory: (String) -> Unit,
    saved: MutableList<String>, itinerary: MutableList<String>, visited: MutableList<String>, persist: (String, List<String>) -> Unit) {
    val uriHandler = LocalUriHandler.current
    var detailPlace by remember { mutableStateOf<GuidePlace?>(null) }
    val visiblePlaces = starterPlaces.filter { place ->
        (category == "All" || category == place.category) &&
            (query.isBlank() || place.name.contains(query, true) || place.summary.contains(query, true))
    }
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text(tr("Discover sacred places"), color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text(tr("Starter directory • source-checked from government tourism listings"), color = Muted, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(query, onQuery, modifier = Modifier.fillMaxWidth(), placeholder = { Text(tr("Search by name or detail")) },
                leadingIcon = { Icon(Icons.Default.Search, null) }, singleLine = true)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                categories.forEach { option -> FilterChip(selected = category == option, onClick = { onCategory(option) }, label = { Text(tr(option), fontSize = 10.sp) }) }
            }
        }
        item { Text("${visiblePlaces.size} listed places", color = Saffron, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
        if (visiblePlaces.isEmpty()) item {
            Surface(color = Color.White, shape = RoundedCornerShape(16.dp)) {
                Text(tr("No matching records in the current starter catalogue. More temples, including smaller neighbourhood shrines, will be added after source review."), Modifier.padding(18.dp), color = Muted, fontSize = 13.sp)
            }
        }
        items(visiblePlaces, key = { it.id }) { place ->
            Surface(color = Color.White, shape = RoundedCornerShape(17.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(place.name, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { detailPlace = place })
                    Text(place.summary, color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
                    TextButton(onClick = { detailPlace = place }, contentPadding = PaddingValues(0.dp)) { Text(tr("View place details"), color = Saffron, fontSize = 11.sp) }
                    Text("Source: ${place.sourceLabel} ↗", color = Saffron, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable { uriHandler.openUri(place.sourceUrl) })
                    Text("Checked: ${place.checked} • Opening hours and access not confirmed here", color = Muted, fontSize = 10.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            if (!saved.contains(place.name)) { saved.add(place.name); persist("saved_places", saved) }
                        }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.BookmarkBorder, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(5.dp)); Text(if (saved.contains(place.name)) tr("Saved") else tr("Save"))
                        }
                        Button(onClick = {
                            if (!itinerary.contains(place.name)) { itinerary.add(place.name); persist("itinerary", itinerary) }
                        }, modifier = Modifier.weight(1f)) { Text(if (itinerary.contains(place.name)) tr("In journey") else tr("Add to journey")) }
                    }
                    TextButton(onClick = {
                        if (visited.contains(place.name)) visited.remove(place.name) else visited.add(place.name)
                        persist("visited_places", visited)
                    }) {
                        Icon(if (visited.contains(place.name)) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(if (visited.contains(place.name)) tr("Visited") else tr("Mark as visited"))
                    }
                }
            }
        }
        item { Text("These are initial records, not a complete temple census. Religious beliefs are labelled as traditions; volatile timings are intentionally omitted until verified.", color = Muted, fontSize = 10.sp, lineHeight = 15.sp) }
    }
    detailPlace?.let { place ->
        AlertDialog(
            onDismissRequest = { detailPlace = null },
            title = { Text(place.name, color = Ink, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(place.summary, color = Muted, fontSize = 13.sp)
                    Text("Source: " + place.sourceLabel, color = Saffron, fontSize = 11.sp)
                    Text("Checked: " + place.checked + " • Hours and access are not confirmed.", color = Muted, fontSize = 10.sp)
                }
            },
            confirmButton = { TextButton(onClick = { uriHandler.openUri(place.sourceUrl) }) { Text(tr("Open source")) } },
            dismissButton = { TextButton(onClick = { detailPlace = null }) { Text(tr("Close")) } }
        )
    }
}

@Composable
private fun MapScreen(modifier: Modifier, onOpen: (String) -> Unit) {
    val context = LocalContext.current
    val mapDirectory = remember { context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir }
    val mapFile = remember { File(mapDirectory, "varanasi-city.map") }
    val placesFile = remember { File(mapDirectory, "varanasi-places.json") }
    var hasMap by remember { mutableStateOf(mapFile.exists() && mapFile.length() > 0L) }
    var places by remember { mutableStateOf(emptyList<OfflinePlace>()) }
    val graphFile = remember { File(mapDirectory, "varanasi-walking-graph.bin.gz") }
    var placeQuery by remember { mutableStateOf("") }
    var routeFromQuery by remember { mutableStateOf("") }
    var routeToQuery by remember { mutableStateOf("") }
    var routePoints by remember { mutableStateOf(emptyList<LatLong>()) }
    var routeSummary by remember { mutableStateOf<String?>(null) }
    var calculatingRoute by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    fun refreshOfflineFiles() {
        hasMap = mapFile.exists() && mapFile.length() > 0L
        places = runCatching {
            if (!placesFile.exists()) emptyList() else {
                val array = JSONObject(placesFile.readText()).getJSONArray("places")
                (0 until array.length()).mapNotNull { i ->
                    val item = array.getJSONObject(i)
                    OfflinePlace(
                        item.optString("name"),
                        item.optDouble("lat", Double.NaN),
                        item.optDouble("lon", Double.NaN),
                        item.optString("category")
                    ).takeIf { it.name.isNotBlank() && it.latitude.isFinite() && it.longitude.isFinite() }
                }
            }
        }.getOrDefault(emptyList())
    }

    fun startOfflinePackageDownload() {
        runCatching {
            val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val assets = listOf(
                "varanasi-city.map" to "https://github.com/pradeepchada1/PR-Varanasi-The-Guide/releases/download/varanasi-city-map-v1/varanasi-city.map",
                "varanasi-places.json" to "https://github.com/pradeepchada1/PR-Varanasi-The-Guide/releases/download/varanasi-city-map-v1/varanasi-places.json",
                "varanasi-walking-graph.bin.gz" to "https://github.com/pradeepchada1/PR-Varanasi-The-Guide/releases/download/varanasi-city-map-v1/varanasi-walking-graph.bin.gz"
            )
            var queued = 0
            assets.forEach { (fileName, url) ->
                val destination = File(mapDirectory, fileName)
                if (!destination.exists() || destination.length() == 0L) {
                    destination.delete()
                    val request = DownloadManager.Request(Uri.parse(url))
                        .setTitle("Varanasi offline data")
                        .setDescription("Downloading $fileName")
                        .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                        .setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, fileName)
                    manager.enqueue(request)
                    queued++
                }
            }
            message = if (queued == 0) "All offline data files are already present." else "Started $queued missing file download(s). After they finish, tap Check files."
        }.onFailure { message = "Could not start download: ${it.localizedMessage ?: "unknown error"}" }
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(mapFile).use { output -> input.copyTo(output) }
                } ?: error("Unable to read the selected file")
            }.onSuccess {
                refreshOfflineFiles()
                message = if (hasMap) "Offline map imported. You can now explore without internet." else "The selected file was empty."
            }.onFailure { message = "Could not import map: ${it.localizedMessage ?: "unknown error"}" }
        }
    }

    val mapView = remember(hasMap, places, routePoints) {
        if (!hasMap) null else runCatching {
            MapsforgeMapView(context).apply {
                setBuiltInZoomControls(true)
                mapScaleBar.isVisible = true
                val cache = AndroidUtil.createTileCache(
                    context, "varanasi-map-cache",
                    model.displayModel.tileSize, 1f, model.frameBufferModel.overdrawFactor
                )
                val store = MapFile(mapFile)
                val layer = TileRendererLayer(cache, store, model.mapViewPosition, AndroidGraphicFactory.INSTANCE)
                layer.setXmlRenderTheme(MapsforgeThemes.DEFAULT)
                layer.setTextScale(1.15f)
                layerManager.layers.add(layer)
                val markerCategories = setOf("place_of_worship", "attraction", "museum", "viewpoint", "historic", "station", "bus_station")
                val markerDrawable = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(android.graphics.Color.rgb(184, 92, 36))
                    setStroke(2, android.graphics.Color.WHITE)
                    setSize(22, 22)
                }
                places.asSequence().filter { it.category in markerCategories }.take(250).forEach { place ->
                    val bitmap = AndroidGraphicFactory.convertToBitmap(markerDrawable)
                    layerManager.layers.add(Marker(LatLong(place.latitude, place.longitude), bitmap, -bitmap.width / 2, -bitmap.height))
                }
                if (routePoints.size > 1) {
                    val routePaint = AndroidGraphicFactory.INSTANCE.createPaint()
                    routePaint.setColor(org.mapsforge.core.graphics.Color.BLUE)
                    routePaint.setStrokeWidth(7f)
                    routePaint.setStyle(Style.STROKE)
                    val routeLayer = Polyline(routePaint, AndroidGraphicFactory.INSTANCE)
                    routeLayer.setPoints(routePoints)
                    layerManager.layers.add(routeLayer)
                    setCenter(routePoints.first())
                    setZoomLevel(15.toByte())
                } else {
                    setCenter(LatLong(25.3734, 82.9329))
                    setZoomLevel(13.toByte())
                }
            }
        }.getOrElse {
            message = "Map file could not be opened: ${it.localizedMessage ?: "unsupported or damaged file"}"
            null
        }
    }
    DisposableEffect(mapView) {
        onDispose { mapView?.destroyAll() }
    }

    val filteredPlaces = remember(places, placeQuery) {
        if (placeQuery.isBlank()) emptyList()
        else places.filter { it.name.contains(placeQuery.trim(), ignoreCase = true) }.take(12)
    }

    Column(modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(tr("Explore Varanasi"), color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("Offline vector map • place search and markers use downloaded OSM data", color = Muted, fontSize = 11.sp)
        if (mapView != null) {
            TextButton(onClick = { startOfflinePackageDownload() }) { Text("Download missing offline data") }
            OutlinedTextField(
                value = placeQuery, onValueChange = { placeQuery = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Search offline places") },
                placeholder = { Text("Temple, ghat, station or service") }
            )
            if (filteredPlaces.isNotEmpty()) {
                LazyColumn(Modifier.fillMaxWidth().heightIn(max = 132.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    items(filteredPlaces) { place ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f).clickable {
                                mapView.setCenter(LatLong(place.latitude, place.longitude))
                                mapView.setZoomLevel(17.toByte())
                                placeQuery = place.name
                            }.padding(vertical = 5.dp)) {
                                Text(place.name, color = Ink, fontSize = 12.sp)
                                Text(place.category, color = Muted, fontSize = 9.sp)
                            }
                            TextButton(onClick = { routeFromQuery = place.name }) { Text("From", fontSize = 10.sp) }
                            TextButton(onClick = { routeToQuery = place.name }) { Text("To", fontSize = 10.sp) }
                        }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(routeFromQuery, { routeFromQuery = it }, modifier = Modifier.weight(1f), singleLine = true, label = { Text("Start") })
                OutlinedTextField(routeToQuery, { routeToQuery = it }, modifier = Modifier.weight(1f), singleLine = true, label = { Text("Destination") })
            }
            Button(
                onClick = {
                    val startPlace = places.firstOrNull { it.name.equals(routeFromQuery.trim(), ignoreCase = true) }
                    val endPlace = places.firstOrNull { it.name.equals(routeToQuery.trim(), ignoreCase = true) }
                    if (startPlace == null || endPlace == null) {
                        routeSummary = "Choose both endpoints from the offline place search results."
                    } else if (!graphFile.exists() || graphFile.length() == 0L) {
                        routeSummary = "Walking graph is not installed. Download the offline city package first."
                    } else {
                        calculatingRoute = true
                        routeSummary = "Calculating an offline walking route…"
                        Thread {
                            val result = runCatching {
                                findOfflineWalkingRoute(graphFile, LatLong(startPlace.latitude, startPlace.longitude), LatLong(endPlace.latitude, endPlace.longitude))
                            }
                            val route = result.getOrNull()
                            routePoints = route?.points ?: emptyList()
                            routeSummary = when {
                                result.isFailure -> "Could not read the offline walking graph: " + (result.exceptionOrNull()?.localizedMessage ?: "unknown error")
                                route == null -> "No route found. One or both places may be too far from a mapped pedestrian path."
                                else -> "Offline walking preview: " + String.format(java.util.Locale.US, "%.2f km", route.distanceMeters / 1000.0) + " • " + route.points.size + " path points."
                            }
                            calculatingRoute = false
                        }.start()
                    }
                },
                enabled = !calculatingRoute && routeFromQuery.isNotBlank() && routeToQuery.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (calculatingRoute) "Calculating…" else "Find offline walking route") }
            routeSummary?.let { Text(it, color = Saffron, fontSize = 10.sp, lineHeight = 14.sp) }
            AndroidView(factory = { mapView }, modifier = Modifier.weight(1f).fillMaxWidth())
            Text("Map and place data © OpenStreetMap contributors • ODbL 1.0. OSM places may be incomplete or misplaced; coverage envelope is not a legal boundary. Walking preview is not turn-by-turn or accessibility guidance.", color = Muted, fontSize = 9.sp)
        } else {
            Surface(
                color = Color.White, shape = RoundedCornerShape(22.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEAE4DF)),
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                Column(Modifier.fillMaxSize().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Icon(Icons.Default.Map, null, tint = Saffron, modifier = Modifier.size(54.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("Your offline Varanasi map", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Text(
                        if (hasMap) "Map file found. Reopen Explore to retry rendering." else "Download the city map, searchable place records and walking graph when the package is published, or import a compatible Mapsforge .map file.",
                        color = Muted, fontSize = 12.sp, lineHeight = 18.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { startOfflinePackageDownload() }) { Text("Download offline city package") }
                    OutlinedButton(onClick = { picker.launch(arrayOf("*/*")) }) { Text("Import a Mapsforge .map file") }
                }
            }
        }
        message?.let { Text(it, color = Saffron, fontSize = 10.sp) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = { refreshOfflineFiles(); message = if (hasMap) "Map detected • ${places.size} offline places • walking graph " + if (graphFile.exists() && graphFile.length() > 0L) "present." else "missing or still downloading." else "Map package is not installed yet." }, modifier = Modifier.weight(1f)) { Text("Check files") }
            Button(onClick = { onOpen("Visitor Essentials") }, modifier = Modifier.weight(1f)) { Text("Visitor essentials") }
        }
    }
}

@Composable
private fun JourneyScreen(modifier: Modifier, saved: MutableList<String>, itinerary: MutableList<String>, visited: MutableList<String>, persist: (String, List<String>) -> Unit) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        item {
            Text(tr("My Journey"), color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text("Your plans and saved places are stored locally on this device.", color = Muted, fontSize = 13.sp)
            Text(tr("My itinerary"), color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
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
            Text(tr("Helpful information and community tools"), color = Muted, fontSize = 13.sp)
        }
        if (page == "Community & More" || page == "More") {
            item { HomeTile("Ghats & Riverfront", "Riverfront guide and safety notes", "गं") { setPage("Ghats & Riverfront") } }
            item { HomeTile("History & Heritage", "Historical and cultural references", "इत") { setPage("History & Heritage") } }
            item { HomeTile("India-wide Transport", "Rail, buses, flights, metro and local travel", "↗") { setPage("India Transport") } }
            item { HomeTile("Visitor Essentials", "Food, stays, transport and services", "＋") { setPage("Visitor Essentials") } }
            item { HomeTile("Community contribution", "Prepare a correction or local tip", "♡") { setPage("Community Contribution") } }
            item { HomeTile("About & data principles", "Sources, privacy and offline use", "i") { setPage("About & Data") } }
        } else if (page == "India Transport") {
            item { IndiaTransportScreen() }
            item { OutlinedButton(onClick = { setPage("Community & More") }, modifier = Modifier.fillMaxWidth()) { Text("Back to More") } }
        } else if (page == "Community Contribution") {
            item {
                Text(tr("Contribute a correction or visitor tip"), color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Drafts are saved only on this device. They are not uploaded or visible to other visitors. Public publishing needs a free, moderated distribution process and is not enabled yet.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
            }
            item {
                var expanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                    OutlinedTextField(value = type, onValueChange = {}, readOnly = true, label = { Text(tr("Contribution type")) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) }, modifier = Modifier.menuAnchor().fillMaxWidth())
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        listOf("Place correction", "Local visitor tip", "Accessibility update", "Historical reference").forEach { option ->
                            DropdownMenuItem(text = { Text(option) }, onClick = { setType(option); expanded = false })
                        }
                    }
                }
            }
            item { OutlinedTextField(title, setTitle, modifier = Modifier.fillMaxWidth(), label = { Text(tr("Place or subject")) }, singleLine = true) }
            item { OutlinedTextField(details, setDetails, modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp), label = { Text(tr("Details and source, if known")) },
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
            items(drafts) { draft ->
                Surface(color = Color.White, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(horizontal = 13.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(draft, color = Muted, fontSize = 11.sp, modifier = Modifier.weight(1f))
                        IconButton(onClick = { drafts.remove(draft); persist() }) { Icon(Icons.Default.DeleteOutline, contentDescription = "Delete draft", tint = Muted) }
                    }
                }
            }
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
private fun IndiaTransportScreen() {
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("varanasi_guide_local", Context.MODE_PRIVATE) }
    val savedTravelNotes = remember {
        mutableStateListOf<String>().apply {
            val array = runCatching { JSONArray(prefs.getString("india_transport_notes_json", "[]")) }.getOrNull()
            if (array != null) for (i in 0 until array.length()) add(array.optString(i))
        }
    }
    fun persistTravelNotes() {
        val array = JSONArray()
        savedTravelNotes.forEach { array.put(it) }
        prefs.edit().putString("india_transport_notes_json", array.toString()).apply()
    }
    var travelFrom by remember { mutableStateOf("") }
    var travelTo by remember { mutableStateOf("") }
    var travelMode by remember { mutableStateOf("Train") }
    var travelNote by remember { mutableStateOf("") }
    val transportCards = listOf(
        Triple("Indian Railways", "Offline guide: train classes, reservation terms, station facilities, interchange planning and safe boarding. Online: live running status, current timetable, fares, seat availability and booking.", listOf(
            "IRCTC ticket booking" to "https://www.irctc.co.in/",
            "NTES live train enquiry" to "https://enquiry.indianrail.gov.in/",
            "Indian Railways official portal" to "https://indianrailways.gov.in/",
            "RailMadad passenger support" to "https://railmadad.indianrailways.gov.in/"
        )),
        Triple("State and intercity buses", "Offline guide: understand ordinary, express, sleeper and AC services; identify the state operator and bus terminal; confirm the destination and boarding point. Routes, fares and seat availability change and must be checked with the operator.", listOf(
            "CIRT directory of State Road Transport Undertakings" to "https://www.cirtindia.com/about-us.php?tab=quality",
            "APSRTC" to "https://apsrtc.ap.gov.in/",
            "TGSRTC" to "https://www.tgsrtcbus.in/",
            "KSRTC (Karnataka)" to "https://ksrtc.in/",
            "UPSRTC" to "https://www.upsrtconline.co.in/",
            "GSRTC" to "https://gsrtc.in/",
            "RSRTC" to "https://rsrtconline.rajasthan.gov.in/",
            "MSRTC" to "https://msrtc.maharashtra.gov.in/",
            "OSRTC" to "https://osrtc.in/",
            "HRTC" to "https://online.hrtchp.com/",
            "Kerala KSRTC" to "https://www.keralartc.com/",
            "Tamil Nadu TNSTC" to "https://www.tnstc.in/",
            "Uttarakhand Transport Corporation" to "https://utconline.uk.gov.in/",
            "Haryana Roadways" to "https://hartrans.gov.in/",
            "Delhi Transport Corporation" to "https://dtc.delhi.gov.in/"
        )),
        Triple("Domestic flights and airports", "Offline guide: airport check-in steps, baggage preparation, identity documents, transfer planning and passenger assistance. Live flight status, fares, terminal changes and schedules require current airline or airport information.", listOf(
            "DGCA licensed public-use aerodromes" to "https://www.dgca.gov.in/",
            "Airports Authority of India" to "https://www.aai.aero/",
            "AAI airport directory" to "https://www.aaibusinessdevelopment.com/list-of-airports/",
            "Air India" to "https://www.airindia.com/",
            "IndiGo" to "https://www.goindigo.in/",
            "Air India Express" to "https://www.airindiaexpress.com/",
            "Akasa Air" to "https://www.akasaair.com/",
            "SpiceJet" to "https://www.spicejet.com/"
        )),
        Triple("Metro, RRTS and urban rail", "The cities below are listed in the Ministry of Housing and Urban Affairs' operational network statement dated 28 December 2026. Individual corridors, extensions, operating hours and fares can change; check the relevant operator before travel.", listOf(
            "Delhi / NCR (Delhi, Noida, Ghaziabad, Faridabad, Ballabhgarh, Bahadurgarh, Greater Noida, Gurugram)" to "https://www.delhimetrorail.com/",
            "Delhi–Ghaziabad–Meerut RRTS" to "https://ncrtc.in/",
            "Bengaluru" to "https://english.bmrc.co.in/",
            "Hyderabad" to "https://www.ltmetro.com/",
            "Kolkata" to "https://mtp.indianrailways.gov.in/",
            "Chennai" to "https://chennaimetrorail.org/",
            "Jaipur" to "https://transport.rajasthan.gov.in/content/transportportal/en/metro.html",
            "Kochi" to "https://kochimetro.org/",
            "Lucknow" to "https://www.lmrcl.com/",
            "Kanpur" to "https://www.upmetrorail.com/",
            "Agra" to "https://www.upmetrorail.com/",
            "Mumbai" to "https://www.mmmocl.co.in/",
            "Nagpur" to "https://www.metrorailnagpur.com/",
            "Pune" to "https://www.punemetrorail.org/",
            "Ahmedabad–Gandhinagar" to "https://www.gujaratmetrorail.com/",
            "Bhopal and Indore" to "https://www.mpmetrorail.com/",
            "Patna" to "https://www.pmrl.org.in/"
        )),
        Triple("Local transport and safer journeys", "Offline guide: city buses, suburban rail, auto-rickshaws, e-rickshaws, taxis and app-based cabs. Confirm the destination, agree on a fare or use the meter, use recognised pickup points, keep valuables secure and follow local traffic rules. Availability and local rules differ by city.", listOf(
            "Ministry of Road Transport and Highways" to "https://morth.nic.in/",
            "National Highways Authority of India" to "https://nhai.gov.in/",
            "112 India emergency response" to "https://112.gov.in/"
        ))
    )
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Travel across India", color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("One national transport guide, separate from the Varanasi city map. General guidance is available offline; current operational information opens through official services when internet is available.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
        Surface(color = Lavender, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Offline vs live information", color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text("Offline: travel terminology, planning checklists, interchange tips and safety guidance. Online: live train/flight status, route changes, schedules, fares, seat availability and bookings. This app does not sell tickets.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
            }
        }
        Surface(color = Color.White, shape = RoundedCornerShape(18.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEAE4DF)), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("My offline travel notes", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("Save your own origin, destination and travel reminders on this device. These are notes, not confirmed schedules or bookings.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
                OutlinedTextField(travelFrom, { travelFrom = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("From") })
                OutlinedTextField(travelTo, { travelTo = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("To") })
                OutlinedTextField(travelMode, { travelMode = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Transport mode") })
                OutlinedTextField(travelNote, { travelNote = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Travel note (optional)") }, minLines = 2)
                Button(
                    onClick = {
                        val item = JSONObject()
                            .put("from", travelFrom.trim())
                            .put("to", travelTo.trim())
                            .put("mode", travelMode.trim().ifBlank { "Other" })
                            .put("note", travelNote.trim())
                            .toString()
                        savedTravelNotes.add(0, item)
                        persistTravelNotes()
                        travelFrom = ""
                        travelTo = ""
                        travelNote = ""
                    },
                    enabled = travelFrom.isNotBlank() && travelTo.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Save travel note offline") }
                if (savedTravelNotes.isNotEmpty()) {
                    Divider(color = Color(0xFFEAE4DF))
                    Text("Saved notes", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    savedTravelNotes.toList().forEach { raw ->
                        val entry = runCatching { JSONObject(raw) }.getOrNull()
                        if (entry != null) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(entry.optString("from") + " → " + entry.optString("to"), color = Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    Text(entry.optString("mode") + if (entry.optString("note").isBlank()) "" else " • " + entry.optString("note"), color = Muted, fontSize = 10.sp)
                                }
                                TextButton(onClick = {
                                    savedTravelNotes.remove(raw)
                                    prefs.edit().putStringSet("india_transport_notes", savedTravelNotes.toSet()).apply()
                                }) { Text("Delete", color = Saffron, fontSize = 10.sp) }
                            }
                        }
                    }
                }
            }
        }
        transportCards.forEach { (heading, guidance, links) ->
            Surface(color = Color.White, shape = RoundedCornerShape(18.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEAE4DF)), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(heading, color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text(guidance, color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
                    Text("Official information and operator links", color = Saffron, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    links.forEach { (label, url) ->
                        Text("↗  $label", color = Saffron, fontSize = 12.sp, modifier = Modifier.clickable { uriHandler.openUri(url) })
                    }
                }
            }
        }
        Text("Sources and review: MoHUA / Press Information Bureau metro network statement (28 Dec 2026); CIRT State Transport Undertakings directory; DGCA and AAI airport references. This guide is not a live feed. Always confirm the latest service status with the operator.", color = Muted, fontSize = 10.sp, lineHeight = 15.sp)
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

package com.awaazswap.app.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.awaazswap.app.audio.ConnectionState
import com.awaazswap.app.audio.LiveVoiceEngine
import com.awaazswap.app.data.AmbienceMode
import com.awaazswap.app.data.VoiceCatalog
import com.awaazswap.app.data.VoiceCategory
import com.awaazswap.app.service.CallForegroundService

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioScreen() {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("awaazswap_v19", Context.MODE_PRIVATE) }

    var selectedTab by remember { mutableIntStateOf(0) }
    var serverUrl by remember {
        mutableStateOf(prefs.getString("server_url", "wss://your-server.example.com") ?: "wss://your-server.example.com")
    }
    var roomId by remember {
        mutableStateOf(prefs.getString("room_id", "bhai-room-1") ?: "bhai-room-1")
    }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(VoiceCategory.ALL) }
    var selectedVoice by remember { mutableStateOf(VoiceCatalog.modes.first()) }
    var selectedAmbience by remember { mutableStateOf(AmbienceMode.NONE) }
    var pitchOffset by remember { mutableFloatStateOf(0f) }
    var intensity by remember { mutableFloatStateOf(1.0f) }
    var sillyBoost by remember { mutableStateOf(false) }
    var speakerOn by remember { mutableStateOf(false) }
    var connState by remember { mutableStateOf(ConnectionState.IDLE) }
    var micLevel by remember { mutableFloatStateOf(0f) }
    var status by remember { mutableStateOf("Select a male or FX voice (36 built-in) • v19 Studio Pro") }

    val engine = remember {
        LiveVoiceEngine(
            onStatus = { status = it },
            onState = { connState = it },
            onLevel = { micLevel = it }
        )
    }

    val filteredVoices = remember(selectedCategory, searchQuery) {
        VoiceCatalog.modes.filter { voice ->
            val catMatch = selectedCategory == VoiceCategory.ALL || voice.category == selectedCategory
            val q = searchQuery.trim().lowercase()
            val queryMatch = q.isEmpty() ||
                voice.name.lowercase().contains(q) ||
                voice.region.lowercase().contains(q) ||
                voice.texture.lowercase().contains(q)
            catMatch && queryMatch
        }
    }

    DisposableEffect(Unit) {
        onDispose { engine.stop() }
    }

    fun persistConnection() {
        prefs.edit()
            .putString("server_url", serverUrl.trim())
            .putString("room_id", roomId.trim())
            .apply()
    }

    fun startSession(asPreview: Boolean) {
        persistConnection()
        engine.setSpeakerMode(speakerOn, context)
        val ok = engine.start(
            baseUrl = serverUrl,
            roomId = roomId,
            presetId = selectedVoice.id,
            pitchOffset = pitchOffset,
            intensity = intensity,
            sillyMode = sillyBoost,
            ambience = selectedAmbience,
            previewOnly = asPreview
        )
        if (ok && !asPreview) {
            val svc = Intent(context, CallForegroundService::class.java).apply {
                putExtra("room", roomId)
                putExtra("voice", selectedVoice.name)
            }
            ContextCompat.startForegroundService(context, svc)
        }
    }

    val pendingPreview = remember { mutableStateOf(false) }
    val micLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startSession(pendingPreview.value)
        else status = "Microphone permission is required for live voice transformation."
    }

    fun requestStart(asPreview: Boolean) {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (granted) startSession(asPreview)
        else {
            pendingPreview.value = asPreview
            micLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val badgeColor by animateColorAsState(
        when (connState) {
            ConnectionState.LIVE -> MaterialTheme.colorScheme.primaryContainer
            ConnectionState.PREVIEW -> MaterialTheme.colorScheme.secondaryContainer
            ConnectionState.ERROR -> MaterialTheme.colorScheme.errorContainer
            else -> MaterialTheme.colorScheme.surfaceVariant
        },
        label = "statusBadge"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AwaazSwap Studio v19") },
                actions = {
                    Surface(color = badgeColor, shape = MaterialTheme.shapes.small) {
                        Text(
                            connState.name,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.GraphicEq, null) },
                    label = { Text("Voices") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Headphones, null) },
                    label = { Text("Room & FX") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Info, null) },
                    label = { Text("Call Guide") }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Active: ${selectedVoice.name} • ${selectedVoice.texture}", style = MaterialTheme.typography.titleSmall)
                    LinearProgressIndicator(progress = { micLevel }, modifier = Modifier.fillMaxWidth())
                    Text(status, style = MaterialTheme.typography.bodySmall)
                }
            }

            when (selectedTab) {
                0 -> {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        leadingIcon = { Icon(Icons.Default.Search, null) },
                        label = { Text("Search voice, age, city, or texture") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(VoiceCategory.entries) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat.label) }
                            )
                        }
                    }
                    LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(filteredVoices) { voice ->
                            val selected = selectedVoice.id == voice.id
                            ElevatedCard(
                                onClick = {
                                    selectedVoice = voice
                                    engine.syncConfig(selectedVoice.id, pitchOffset, intensity, sillyBoost, selectedAmbience)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = if (selected) "✓ ${voice.name}" else voice.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            modifier = Modifier.weight(1f)
                                        )
                                        AssistChip(onClick = {}, label = { Text(voice.region) })
                                    }
                                    Text("${voice.texture} • ${voice.description}", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
                1 -> {
                    OutlinedTextField(
                        value = serverUrl,
                        onValueChange = { serverUrl = it },
                        label = { Text("Server WS URL (wss://...)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = roomId,
                        onValueChange = { roomId = it },
                        label = { Text("Room ID") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Pitch Offset: ${"%.1f".format(pitchOffset)} st  •  Effect Mix: ${(intensity * 100).toInt()}%")
                    Slider(
                        value = pitchOffset,
                        onValueChange = {
                            pitchOffset = it
                            engine.syncConfig(selectedVoice.id, pitchOffset, intensity, sillyBoost, selectedAmbience)
                        },
                        valueRange = -12f..12f
                    )
                    Slider(
                        value = intensity,
                        onValueChange = {
                            intensity = it
                            engine.syncConfig(selectedVoice.id, pitchOffset, intensity, sillyBoost, selectedAmbience)
                        },
                        valueRange = 0.2f..1.5f
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(AmbienceMode.entries) { amb ->
                            FilterChip(
                                selected = selectedAmbience == amb,
                                onClick = {
                                    selectedAmbience = amb
                                    engine.syncConfig(selectedVoice.id, pitchOffset, intensity, sillyBoost, selectedAmbience)
                                },
                                label = { Text(amb.label) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = sillyBoost,
                                onCheckedChange = {
                                    sillyBoost = it
                                    engine.syncConfig(selectedVoice.id, pitchOffset, intensity, sillyBoost, selectedAmbience)
                                }
                            )
                            Text("Silly Boost")
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = speakerOn,
                                onCheckedChange = {
                                    speakerOn = it
                                    engine.setSpeakerMode(it, context)
                                }
                            )
                            Text("Speaker")
                        }
                    }
                    Spacer(Modifier.weight(1f))
                }
                else -> {
                    LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Supported vs. Unsupported Call Types", style = MaterialTheme.typography.titleMedium)
                                    Text("• Supported: Two-way live voice rooms between devices running AwaazSwap over wss:// WebSocket PCM streaming, plus local headphone Preview Voice.")
                                    Text("• Not Supported on Stock Android: Hijacking SIM/carrier cellular calls or another app's (such as WhatsApp's) live microphone stream. Android's OS security sandbox blocks third-party apps from intercepting carrier uplink audio.")
                                }
                            }
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = {
                        if (connState == ConnectionState.PREVIEW) engine.stop()
                        else requestStart(asPreview = true)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (connState == ConnectionState.PREVIEW) "Stop Preview" else "Preview Voice")
                }
                Button(
                    onClick = {
                        if (connState == ConnectionState.LIVE || connState == ConnectionState.CONNECTING) {
                            engine.stop()
                            context.stopService(Intent(context, CallForegroundService::class.java))
                        } else {
                            requestStart(asPreview = false)
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        if (connState == ConnectionState.LIVE || connState == ConnectionState.CONNECTING) Icons.Default.CallEnd else Icons.Default.Call,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (connState == ConnectionState.LIVE || connState == ConnectionState.CONNECTING) "Hang Up" else "Call Room")
                }
            }
        }
    }
}

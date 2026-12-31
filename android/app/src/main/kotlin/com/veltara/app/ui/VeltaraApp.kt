package com.veltara.app.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.veltara.app.AppViewModel
import com.veltara.app.Screen

private val tabs = listOf(
    Triple(Screen.CHAT, "Chat", Icons.AutoMirrored.Filled.Chat),
    Triple(Screen.TASKS, "Tasks", Icons.Filled.Checklist),
    Triple(Screen.PROJECTS, "Projects", Icons.Filled.Folder),
    Triple(Screen.BROWSER, "Browser", Icons.Filled.Language),
    Triple(Screen.SETTINGS, "Settings", Icons.Filled.Settings),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VeltaraApp(model: AppViewModel) {
    var showVoice by remember { mutableStateOf(false) }
    var showActivity by remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }

    model.notice?.let { message ->
        LaunchedEffect(message) {
            snackbar.showSnackbar(message)
            model.notice = null
        }
    }
    BackHandler(enabled = model.screen != Screen.HOME) { model.back() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    TextButton(onClick = { model.navigate(Screen.HOME) }, modifier = Modifier.testTag("home")) {
                        Text("VELTARA", color = Violet, fontWeight = FontWeight.Bold, fontSize = 20.sp, letterSpacing = 3.sp)
                    }
                },
                actions = {
                    IconButton(onClick = { showVoice = true }, modifier = Modifier.testTag("voice")) {
                        Icon(Icons.Filled.Mic, "Voice command")
                    }
                    IconButton(onClick = { showActivity = true }, modifier = Modifier.testTag("activity")) {
                        val running = model.chatStreaming || model.pageBusy || model.suggestingFor != null
                        BadgedBox(badge = { if (running) Badge(containerColor = Cyan) }) {
                            Icon(Icons.Filled.Timeline, if (running) "Activity, কাজ চলছে" else "Activity")
                        }
                    }
                },
            )
        },
        bottomBar = {
            NavigationBar(containerColor = SurfaceColor) {
                for ((screen, label, icon) in tabs) {
                    NavigationBarItem(
                        selected = model.screen == screen,
                        onClick = { model.navigate(screen) },
                        icon = { Icon(icon, null) },
                        label = { Text(label, maxLines = 1, fontSize = 11.sp) },
                        modifier = Modifier.testTag("tab-${screen.name}"),
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding()) {
            val screen: @Composable (Screen) -> Unit = {
                when (it) {
                    Screen.HOME -> HomeScreen(model) { showVoice = true }
                    Screen.CHAT -> ChatScreen(model) { showVoice = true }
                    Screen.TASKS -> TasksScreen(model)
                    Screen.PROJECTS -> ProjectsScreen(model)
                    Screen.BROWSER -> BrowserScreen(model)
                    Screen.SETTINGS -> SettingsScreen(model)
                    Screen.CODE_STUDIO -> CodeStudioScreen(model)
                }
            }
            if (model.data.settings.animations) Crossfade(model.screen, label = "screen") { screen(it) }
            else screen(model.screen)
        }
    }

    if (showVoice) VoiceSheet(model) {
        model.voice.cancel()
        model.clearTranscript()
        showVoice = false
    }
    if (showActivity) ActivitySheet(model) { showActivity = false }
    model.cancelByVoice?.let { id ->
        val title = model.data.tasks.firstOrNull { it.id == id }?.title.orEmpty()
        ConfirmDialog(
            "Task বাতিল করবেন?", "\"$title\" বাতিল করলে আর resume করা যাবে না।", "বাতিল করুন",
            onConfirm = { model.cancelTask(id) }, onDismiss = { model.cancelByVoice = null },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VoiceSheet(model: AppViewModel, onClose: () -> Unit) {
    val context = LocalContext.current
    val voice = model.voice
    var typed by remember { mutableStateOf("") }
    var denied by remember { mutableStateOf(false) }
    fun granted() = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { denied = !it }

    /** Returns true when recording started; otherwise asks for permission first. */
    fun start(): Boolean {
        if (!granted()) {
            permission.launch(Manifest.permission.RECORD_AUDIO)
            return false
        }
        model.clearTranscript()
        voice.start(model.data.settings.voiceLocale)
        return true
    }

    ModalBottomSheet(onDismissRequest = onClose, containerColor = SurfaceColor) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                if (voice.listening) "● Microphone চালু — শুনছি" else "Microphone বন্ধ",
                color = if (voice.listening) Cyan else TextSecondary,
                modifier = Modifier.testTag("mic-status"),
            )
            Surface(
                shape = CircleShape,
                color = if (voice.listening) Cyan else Violet,
                modifier = Modifier.size(96.dp).pointerInput(model.data.settings.voiceLocale) {
                    awaitEachGesture {
                        awaitFirstDown()
                        val started = start()
                        waitForUpOrCancellation()
                        if (started) voice.finish()
                    }
                },
            ) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Filled.Mic, "চেপে ধরে বলুন", tint = Ink, modifier = Modifier.size(40.dp)) }
            }
            Muted("চেপে ধরে বলুন, ছেড়ে দিন। অথবা নিচের button ব্যবহার করুন।")
            OutlinedButton(onClick = { if (voice.listening) voice.finish() else start() }) {
                Text(if (voice.listening) "Stop" else "Tap করে শুরু")
            }
            if (voice.listening) TextButton(onClick = { voice.cancel() }) { Text("বাতিল (কিছু পাঠানো হবে না)") }
            if (denied) Text("Microphone permission দেওয়া হয়নি। নিচে লিখে command দিতে পারেন।", color = Amber, textAlign = TextAlign.Center)
            voice.error?.let { Text(it, color = Amber, textAlign = TextAlign.Center) }
            val shown = if (voice.listening) voice.partial else model.voiceTranscript
            if (shown.isNotBlank()) {
                Panel {
                    Muted("শোনা গেছে")
                    Text(shown)
                    if (!voice.listening) {
                        Button(onClick = { model.useTranscriptInChat(); onClose() }) { Text("Chat box-এ নিন") }
                        if (model.data.settings.agentEnabled) {
                            OutlinedButton(onClick = { model.runAgent(shown); onClose() }) { Text("Phone-এ করো (AI)") }
                        }
                    }
                }
            }
            OutlinedTextField(
                typed, { typed = it },
                label = { Text("অথবা command লিখুন") },
                placeholder = { Text("Task Center খোলো") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    TextButton(enabled = typed.isNotBlank(), onClick = { model.onTranscript(typed); typed = "" }) { Text("চালাও") }
                },
            )
            Muted("Command শুধু VELTARA-র ভিতরে কাজ করে। Speech recognition ফোনের service করে, যা audio online-এ পাঠাতে পারে।")
            TextButton(onClick = onClose) { Text("বন্ধ করুন") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ActivitySheet(model: AppViewModel, onClose: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onClose, containerColor = SurfaceColor) {
        LazyColumn(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item { Heading("এখন চলছে") }
            if (model.chatStreaming) item { Running("Chat reply আসছে", model::stopChat) }
            if (model.pageBusy) item { Running("Web page-এর সারাংশ হচ্ছে", { model.stopPage() }) }
            model.suggestingFor?.let { item { Running("Task-এর ধাপ প্রস্তাব হচ্ছে", model::stopSuggesting) } }
            if (!model.chatStreaming && !model.pageBusy && model.suggestingFor == null) item { Muted("কোনো AI অনুরোধ চলছে না") }
            val running = model.data.tasks.filter { it.canPause }
            items(running, key = { it.id }) { task ->
                Panel {
                    Text(task.title)
                    Muted(task.progress?.let { "${task.doneCount}/${task.subtasks.size} ধাপ শেষ" } ?: "ধাপ নেই, অগ্রগতি মাপা যায় না")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { model.pauseTask(task.id) }) { Text("Pause") }
                        OutlinedButton(onClick = { onClose(); model.cancelByVoice = task.id }) { Text("Stop") }
                    }
                }
            }
            item { Heading("ইতিহাস") }
            if (model.data.activity.isEmpty()) item { Muted("এখনো কিছু নেই") }
            items(model.data.activity.asReversed()) { Muted("${formatTime(it.timestamp)}  ${it.message}") }
            item { TextButton(onClick = model::clearActivity) { Text("ইতিহাস মুছুন") } }
        }
    }
}

@Composable
private fun Running(label: String, onStop: () -> Unit) {
    Panel {
        Text(label)
        LinearProgressIndicator(Modifier.fillMaxWidth())
        OutlinedButton(onClick = onStop) { Text("Stop") }
    }
}

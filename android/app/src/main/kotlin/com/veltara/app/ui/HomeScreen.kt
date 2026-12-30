package com.veltara.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.veltara.app.AppViewModel
import com.veltara.app.Screen

@Composable
fun HomeScreen(model: AppViewModel, onVoice: () -> Unit) {
    val data = model.data
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp).testTag("screen-HOME"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("আজ কী বানাবো?", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Panel(onClick = { model.navigate(Screen.SETTINGS) }) {
            Heading("AI provider")
            Text(
                if (model.providerReady) "Configure করা আছে • ${data.settings.mode.name}" else "Configure করা হয়নি — tap করে যোগ করুন",
                color = if (model.providerReady) Cyan else Amber,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { model.navigate(Screen.CHAT) }, modifier = Modifier.weight(1f)) { Text("Chat") }
            OutlinedButton(onClick = onVoice, modifier = Modifier.weight(1f)) { Text("Voice") }
            OutlinedButton(onClick = { model.navigate(Screen.BROWSER) }, modifier = Modifier.weight(1f)) { Text("Research") }
        }

        Heading("চলমান কাজ")
        val active = data.tasks.filter { !it.status.isTerminal }.take(3)
        if (active.isEmpty()) Panel(onClick = { model.navigate(Screen.TASKS) }) { Muted("কোনো খোলা task নেই। Task Center খুলুন।") }
        for (task in active) {
            Panel(onClick = { model.openTaskId = task.id; model.navigate(Screen.TASKS) }) {
                Text(task.title, fontWeight = FontWeight.SemiBold)
                val (label, color) = task.status.label()
                Text(label, color = color)
                task.progress?.let {
                    LinearProgressIndicator(progress = { it }, modifier = Modifier.fillMaxWidth())
                    Muted("${task.doneCount}/${task.subtasks.size} ধাপ")
                }
            }
        }

        Heading("Projects")
        if (data.projects.isEmpty()) Panel(onClick = { model.navigate(Screen.PROJECTS) }) { Muted("প্রথম project তৈরি করুন") }
        for (project in data.projects.take(3)) {
            Panel(onClick = { model.openProjectId = project.id; model.openFile = null; model.navigate(Screen.PROJECTS) }) {
                Text(project.name, fontWeight = FontWeight.SemiBold)
                Muted("তৈরি ${formatTime(project.createdAt)}")
            }
        }
    }
}

@Composable
fun CodeStudioScreen(model: AppViewModel) {
    Column(Modifier.fillMaxSize().padding(16.dp).testTag("screen-CODE_STUDIO"), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Panel {
            Heading("Code Studio — এখনো তৈরি হয়নি")
            Text("Code diff, live preview আর code চালানো পরের ধাপে আসবে।")
            Muted("এখন Projects-এ text ফাইল তৈরি, edit, import ও export করা যায়।")
            Button(onClick = { model.navigate(Screen.PROJECTS) }) { Text("Projects খুলুন") }
        }
    }
}

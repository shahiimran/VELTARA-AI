package com.veltara.app.ui

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.veltara.app.AppViewModel
import com.veltara.app.Screen
import com.veltara.core.Project

@Composable
fun ProjectsScreen(model: AppViewModel) {
    val project = model.data.projects.firstOrNull { it.id == model.openProjectId }
    val path = model.openFile
    Box(Modifier.fillMaxSize().testTag("screen-PROJECTS")) {
        when {
            project == null -> ProjectList(model)
            path == null -> FileList(model, project)
            else -> Editor(model, project, path)
        }
    }
}

@Composable
private fun ProjectList(model: AppViewModel) {
    var creating by remember { mutableStateOf(false) }
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Text("Projects", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Button(onClick = { creating = true }) { Text("নতুন project") }
        }
        if (model.data.projects.isEmpty()) item { Muted("এখনো কোনো project নেই") }
        items(model.data.projects, key = { it.id }) { project ->
            Panel(onClick = { model.openProjectId = project.id }) {
                Text(project.name, fontWeight = FontWeight.SemiBold)
                Muted("তৈরি ${formatTime(project.createdAt)}")
            }
        }
    }
    if (creating) InputDialog("নতুন project", "নাম", model::createProject) { creating = false }
}

@Composable
private fun FileList(model: AppViewModel, project: Project) {
    val context = LocalContext.current
    var creating by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    val paths = remember(project.id, model.filesVersion) { model.files.list(project.id) }
    val import = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            val name = context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { if (it.moveToFirst()) it.getString(0) else null }
            model.importFile(project.id, uri, name ?: "imported.txt")
        }
    }
    val exportZip = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        if (uri != null) model.export(uri, project.id, null)
    }

    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            TextButton(onClick = { model.openProjectId = null }) { Text("‹ সব project") }
            Text(project.name, style = MaterialTheme.typography.headlineSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { creating = true }) { Text("নতুন ফাইল") }
                OutlinedButton(onClick = { import.launch(arrayOf("text/*", "application/json", "application/octet-stream")) }) { Text("Import") }
                OutlinedButton(enabled = paths.isNotEmpty(), onClick = { exportZip.launch("veltara-project.zip") }) { Text("ZIP") }
            }
        }
        item { Heading("ফাইল ও artifact") }
        if (paths.isEmpty()) item { Muted("কোনো ফাইল নেই") }
        items(paths, key = { it }) { path -> Panel(onClick = { model.openFile = path }) { Text(path) } }
        val tasks = model.data.tasks.filter { it.projectId == project.id }
        item { Heading("এই project-এর task") }
        if (tasks.isEmpty()) item { Muted("কোনো task যুক্ত নেই") }
        items(tasks, key = { it.id }) { task ->
            Panel(onClick = { model.openTaskId = task.id; model.navigate(Screen.TASKS) }) {
                Text(task.title)
                Muted(task.status.label().first)
            }
        }
        item {
            if (model.data.sources.isNotEmpty()) OutlinedButton(onClick = { model.sourcesToProject(project.id) }) { Text("Research sources যোগ করুন") }
            TextButton(onClick = { confirmDelete = true }) { Text("Project মুছুন", color = Red) }
        }
    }

    if (creating) InputDialog("নতুন ফাইল", "নাম, যেমন notes.md", { name ->
        if (model.saveFile(project.id, name.trim(), "", false)) model.openFile = name.trim()
    }) { creating = false }
    if (confirmDelete) ConfirmDialog(
        "Project মুছবেন?", "\"${project.name}\"-এর সব ফাইল স্থায়ীভাবে মুছে যাবে।", "মুছুন",
        onConfirm = { model.deleteProject(project.id) }, onDismiss = { confirmDelete = false },
    )
}

@Composable
private fun Editor(model: AppViewModel, project: Project, path: String) {
    val original = remember(project.id, path, model.filesVersion) { runCatching { model.files.read(project.id, path) } }
    // Not saved into the instance-state Bundle: a large file there would crash the app.
    var text by remember(project.id, path) { mutableStateOf(original.getOrDefault("")) }
    var confirmDelete by remember { mutableStateOf(false) }
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        if (uri != null) model.export(uri, project.id, path)
    }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = { model.openFile = null }) { Text("‹ ${project.name}") }
        Heading(path)
        original.exceptionOrNull()?.let { Text(it.message ?: "পড়া যায়নি", color = Red) }
        val changed = original.isSuccess && text != original.getOrNull()
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(enabled = changed, onClick = { model.saveFile(project.id, path, text, true) }) { Text("Save") }
            OutlinedButton(enabled = original.isSuccess && !changed, onClick = { export.launch(path.substringAfterLast('/')) }) { Text("Export") }
            TextButton(onClick = { confirmDelete = true }) { Text("মুছুন", color = Red) }
        }
        if (changed) Muted("Save না করা পরিবর্তন আছে (বের হলে হারাবে)")
        OutlinedTextField(
            text, { text = it },
            enabled = original.isSuccess,
            textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 14.sp),
            modifier = Modifier.fillMaxWidth().weight(1f),
        )
    }
    if (confirmDelete) ConfirmDialog(
        "ফাইল মুছবেন?", path, "মুছুন",
        onConfirm = { model.deleteFile(project.id, path) }, onDismiss = { confirmDelete = false },
    )
}

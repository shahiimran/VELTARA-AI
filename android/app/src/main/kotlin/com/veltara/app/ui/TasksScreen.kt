package com.veltara.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.veltara.app.AppViewModel
import com.veltara.core.Priority
import com.veltara.core.Task
import com.veltara.core.TaskStatus

private val filters: List<Pair<String, (Task) -> Boolean>> = listOf(
    "All" to { _ -> true },
    "Running" to { t -> t.status == TaskStatus.RUNNING },
    "Waiting" to { t -> t.status == TaskStatus.DRAFT || t.status == TaskStatus.PAUSED || t.status == TaskStatus.BLOCKED },
    "Done" to { t -> t.status.isTerminal },
)

@Composable
fun TasksScreen(model: AppViewModel) {
    val task = model.data.tasks.firstOrNull { it.id == model.openTaskId }
    Box(Modifier.fillMaxSize().testTag("screen-TASKS")) {
        if (task == null) TaskList(model) else TaskDetail(model, task)
    }
}

@Composable
private fun TaskList(model: AppViewModel) {
    var filter by remember { mutableIntStateOf(0) }
    var creating by remember { mutableStateOf(false) }
    val shown = model.data.tasks.filter(filters[filter].second).sortedByDescending { it.priority }
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Text("Task Center", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                filters.forEachIndexed { index, (name, _) ->
                    FilterChip(selected = filter == index, onClick = { filter = index }, label = { Text(name) })
                }
            }
            Button(onClick = { creating = true }, modifier = Modifier.testTag("new-task")) { Text("নতুন task") }
        }
        if (shown.isEmpty()) item { Muted("এখানে কোনো task নেই") }
        items(shown, key = { it.id }) { task ->
            Panel(onClick = { model.openTaskId = task.id }) {
                Text(task.title, fontWeight = FontWeight.SemiBold)
                val (label, color) = task.status.label()
                Text("$label • ${task.priority.name}", color = color)
                task.progress?.let {
                    LinearProgressIndicator(progress = { it }, modifier = Modifier.fillMaxWidth())
                    Muted("${task.doneCount}/${task.subtasks.size} ধাপ")
                }
            }
        }
    }
    if (creating) NewTaskDialog(model) { creating = false }
}

@Composable
private fun NewTaskDialog(model: AppViewModel, onDismiss: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var steps by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf(Priority.NORMAL) }
    var projectId by remember { mutableStateOf(model.openProjectId) }
    var menu by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("নতুন task") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Title") }, modifier = Modifier.testTag("task-title"))
                OutlinedTextField(description, { description = it }, label = { Text("বিবরণ") })
                OutlinedTextField(steps, { steps = it }, label = { Text("ধাপ (প্রতি লাইনে একটি)") }, minLines = 3)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (p in Priority.entries) FilterChip(priority == p, { priority = p }, { Text(p.name) })
                }
                Box {
                    OutlinedButton(onClick = { menu = true }) {
                        Text("Project: " + (model.data.projects.firstOrNull { it.id == projectId }?.name ?: "নেই"))
                    }
                    DropdownMenu(menu, { menu = false }) {
                        DropdownMenuItem({ Text("নেই") }, { projectId = null; menu = false })
                        for (p in model.data.projects) DropdownMenuItem({ Text(p.name) }, { projectId = p.id; menu = false })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = title.isNotBlank(),
                onClick = { model.createTask(title, description, priority, steps.lines(), projectId); onDismiss() },
                modifier = Modifier.testTag("task-create"),
            ) { Text("তৈরি করুন") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("থাক") } },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TaskDetail(model: AppViewModel, task: Task) {
    var confirm by remember(task.id) { mutableStateOf<String?>(null) }
    var adding by remember(task.id) { mutableStateOf(false) }
    var blocking by remember(task.id) { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        TextButton(onClick = { model.openTaskId = null }) { Text("‹ সব task") }
        Text(task.title, style = MaterialTheme.typography.headlineSmall)
        val (label, color) = task.status.label()
        Text("$label • ${task.priority.name}", color = color, modifier = Modifier.testTag("task-status"))
        if (task.description.isNotBlank()) Text(task.description)
        Muted("ID ${task.id}\nতৈরি ${formatTime(task.createdAt)} • শেষ পরিবর্তন ${formatTime(task.updatedAt)}")
        val progress = task.progress
        if (progress != null) {
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
            Muted("${task.doneCount}/${task.subtasks.size} ধাপ শেষ")
        } else Muted("ধাপ নেই, তাই অগ্রগতির হিসাব দেখানো হচ্ছে না")

        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (task.canStart) Button(onClick = { model.startTask(task.id) }, modifier = Modifier.testTag("task-start")) { Text("Start") }
            if (task.canPause) Button(onClick = { model.pauseTask(task.id) }, modifier = Modifier.testTag("task-pause")) { Text("Pause") }
            if (task.canResume) Button(onClick = { model.resumeTask(task.id) }, modifier = Modifier.testTag("task-resume")) { Text("Resume") }
            if (task.canComplete) Button(onClick = { model.completeTask(task.id) }) { Text("Complete") }
            if (task.canPause) OutlinedButton(onClick = { blocking = true }) { Text("Blocked") }
            if (task.canCancel) OutlinedButton(onClick = { confirm = "cancel" }) { Text("Stop / বাতিল") }
            if (!task.status.isTerminal) OutlinedButton(onClick = { model.saveCheckpoint(task.id) }) { Text("Checkpoint") }
            if (task.status.isTerminal) Button(onClick = { model.cloneTask(task.id) }) { Text("নতুন draft হিসেবে copy") }
            TextButton(onClick = { confirm = "delete" }) { Text("মুছুন", color = Red) }
        }
        Muted("এই version-এ task নিজে থেকে চলে না; ধাপ শেষ হলে আপনি tick দেন।")

        Heading("ধাপ")
        for (step in task.subtasks) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = step.done,
                    enabled = task.status == TaskStatus.RUNNING,
                    onCheckedChange = { model.toggleStep(task.id, step.id, it) },
                )
                Text(step.title)
            }
        }
        if (!task.status.isTerminal) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { adding = true }) { Text("ধাপ যোগ") }
                if (model.suggestingFor == task.id) OutlinedButton(onClick = model::stopSuggesting) { Text("AI থামান") }
                else OutlinedButton(enabled = model.suggestingFor == null, onClick = { model.suggestSteps(task) }) { Text("AI-এর কাছে ধাপ চান") }
            }
        }
        model.proposal?.takeIf { it.taskId == task.id }?.let { proposal ->
            Panel {
                Heading("AI-এর প্রস্তাব — আপনি অনুমতি দিলে যোগ হবে")
                if (proposal.steps.isEmpty()) Muted("কোনো ধাপ পাওয়া যায়নি")
                proposal.steps.forEach { Text("• $it") }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(enabled = proposal.steps.isNotEmpty(), onClick = { model.answerProposal(true) }) { Text("যোগ করুন") }
                    TextButton(onClick = { model.answerProposal(false) }) { Text("বাদ দিন") }
                }
            }
        }

        if (task.checkpoints.isNotEmpty()) {
            Heading("Checkpoints")
            for (point in task.checkpoints.asReversed()) {
                Muted("${formatTime(point.timestamp)}  ${point.note} — ${point.doneStepIds.size} ধাপ শেষ ছিল")
            }
        }
        Heading("ইতিহাস")
        for (event in task.events.asReversed()) Muted("#${event.sequence}  ${formatTime(event.timestamp)}  ${event.message}")
    }

    when (confirm) {
        "cancel" -> ConfirmDialog(
            "Task বাতিল করবেন?", "বাতিল করা task আর resume করা যায় না।", "বাতিল করুন",
            onConfirm = { model.cancelTask(task.id) }, onDismiss = { confirm = null },
        )
        "delete" -> ConfirmDialog(
            "Task মুছবেন?", "ইতিহাসসহ স্থায়ীভাবে মুছে যাবে।", "মুছুন",
            onConfirm = { model.deleteTask(task.id) }, onDismiss = { confirm = null },
        )
    }
    if (adding) InputDialog("ধাপ যোগ", "ধাপ", { model.addStep(task.id, it) }) { adding = false }
    if (blocking) InputDialog("কেন আটকে আছে?", "কারণ", { model.blockTask(task.id, it) }) { blocking = false }
}

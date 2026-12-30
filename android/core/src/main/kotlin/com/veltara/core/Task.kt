package com.veltara.core

import java.util.UUID

enum class TaskStatus {
    DRAFT, RUNNING, PAUSED, BLOCKED, COMPLETED, CANCELLED;

    val isTerminal: Boolean get() = this == COMPLETED || this == CANCELLED
}

enum class Priority { LOW, NORMAL, HIGH }

data class Subtask(val id: String, val title: String, val done: Boolean = false)

data class TaskEvent(val sequence: Long, val timestamp: Long, val message: String)

/** A saved record of which steps were done at a moment in time. */
data class Checkpoint(val id: String, val timestamp: Long, val note: String, val doneStepIds: List<String>)

data class Task(
    val id: String,
    val title: String,
    val description: String,
    val status: TaskStatus,
    val priority: Priority,
    val subtasks: List<Subtask>,
    val createdAt: Long,
    val updatedAt: Long,
    val checkpoints: List<Checkpoint>,
    val events: List<TaskEvent>,
    val projectId: String? = null,
) {
    val doneCount: Int get() = subtasks.count { it.done }

    /** Completed steps / all steps. Null means unmeasurable: no number is invented. */
    val progress: Float? get() = if (subtasks.isEmpty()) null else doneCount.toFloat() / subtasks.size

    val canStart: Boolean get() = status == TaskStatus.DRAFT
    val canPause: Boolean get() = status == TaskStatus.RUNNING
    val canResume: Boolean get() = status == TaskStatus.PAUSED || status == TaskStatus.BLOCKED
    val canCancel: Boolean get() = !status.isTerminal
    val canComplete: Boolean get() = status == TaskStatus.RUNNING && subtasks.all { it.done }
}

/** Pure state transitions. Each returns a new task, or throws [IllegalStateException] / [IllegalArgumentException]. */
class TaskMachine(
    private val clock: () -> Long = System::currentTimeMillis,
    private val ids: () -> String = { UUID.randomUUID().toString() },
) {
    fun create(
        title: String,
        description: String = "",
        priority: Priority = Priority.NORMAL,
        steps: List<String> = emptyList(),
        projectId: String? = null,
    ): Task {
        require(title.isNotBlank()) { "Task title is required" }
        val now = clock()
        return Task(
            id = ids(), title = title.trim(), description = description.trim(),
            status = TaskStatus.DRAFT, priority = priority,
            subtasks = steps.filter { it.isNotBlank() }.map { Subtask(ids(), it.trim()) },
            createdAt = now, updatedAt = now, checkpoints = emptyList(),
            events = listOf(TaskEvent(1, now, "Created")), projectId = projectId,
        )
    }

    fun start(task: Task): Task {
        check(task.canStart) { "Only a draft task can start" }
        return task.copy(status = TaskStatus.RUNNING).logged("Started")
    }

    fun pause(task: Task): Task {
        check(task.canPause) { "Only a running task can pause" }
        return checkpoint(task, "Paused").copy(status = TaskStatus.PAUSED).logged("Paused")
    }

    fun resume(task: Task): Task {
        check(task.canResume) { "Task is not paused or blocked" }
        return task.copy(status = TaskStatus.RUNNING).logged("Resumed")
    }

    fun block(task: Task, reason: String): Task {
        check(task.status == TaskStatus.RUNNING) { "Only a running task can be blocked" }
        require(reason.isNotBlank()) { "A blocker reason is required" }
        return task.copy(status = TaskStatus.BLOCKED).logged("Blocked: ${reason.trim()}")
    }

    fun cancel(task: Task): Task {
        check(task.canCancel) { "Task has already finished" }
        return checkpoint(task, "Cancelled").copy(status = TaskStatus.CANCELLED).logged("Cancelled")
    }

    fun complete(task: Task): Task {
        check(task.canComplete) { "Finish every step of a running task first" }
        return task.copy(status = TaskStatus.COMPLETED).logged("Completed (confirmed by user)")
    }

    fun setStepDone(task: Task, stepId: String, done: Boolean): Task {
        check(task.status == TaskStatus.RUNNING) { "Steps change only while the task is running" }
        val step = requireNotNull(task.subtasks.firstOrNull { it.id == stepId }) { "Unknown step" }
        return task.copy(subtasks = task.subtasks.map { if (it.id == stepId) it.copy(done = done) else it })
            .logged("${if (done) "Done" else "Reopened"}: ${step.title}")
    }

    fun addSteps(task: Task, titles: List<String>): Task {
        check(!task.status.isTerminal) { "A finished task cannot change" }
        val added = titles.filter { it.isNotBlank() }.map { Subtask(ids(), it.trim()) }
        if (added.isEmpty()) return task
        return task.copy(subtasks = task.subtasks + added).logged("Added ${added.size} step(s)")
    }

    fun checkpoint(task: Task, note: String): Task {
        val point = Checkpoint(ids(), clock(), note, task.subtasks.filter { it.done }.map { it.id })
        return task.copy(checkpoints = (task.checkpoints + point).takeLast(50), updatedAt = point.timestamp)
    }

    /** Finished tasks never restart silently; they are copied into a new draft. */
    fun cloneAsDraft(task: Task): Task =
        create(task.title, task.description, task.priority, task.subtasks.map { it.title }, task.projectId)

    private fun Task.logged(message: String): Task {
        val now = clock()
        val next = (events.lastOrNull()?.sequence ?: 0) + 1
        return copy(updatedAt = now, events = (events + TaskEvent(next, now, message)).takeLast(200))
    }
}

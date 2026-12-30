package com.veltara.core

import org.junit.Assert.*
import org.junit.Test

class TaskTest {
    private var now = 1000L
    private var id = 0
    private val machine = TaskMachine(clock = { now++ }, ids = { "id-${++id}" })

    @Test fun progressComesOnlyFromCompletedSteps() {
        assertNull(machine.create("no steps").progress)
        var task = machine.start(machine.create("site", steps = listOf("a", "b", "c", "d")))
        assertEquals(0f, task.progress!!, 0f)
        task = machine.setStepDone(task, task.subtasks[0].id, true)
        assertEquals(0.25f, task.progress!!, 0f)
    }

    @Test fun cannotCompleteWithOpenSteps() {
        var task = machine.start(machine.create("t", steps = listOf("a")))
        assertFalse(task.canComplete)
        assertThrows(IllegalStateException::class.java) { machine.complete(task) }
        task = machine.complete(machine.setStepDone(task, task.subtasks[0].id, true))
        assertEquals(TaskStatus.COMPLETED, task.status)
    }

    @Test fun pausedTaskAcceptsNoStepChangesAndSavesCheckpoint() {
        var task = machine.start(machine.create("t", steps = listOf("a", "b")))
        task = machine.setStepDone(task, task.subtasks[0].id, true)
        task = machine.pause(task)
        assertEquals(listOf(task.subtasks[0].id), task.checkpoints.last().doneStepIds)
        assertThrows(IllegalStateException::class.java) { machine.setStepDone(task, task.subtasks[1].id, true) }
        assertEquals(TaskStatus.RUNNING, machine.resume(task).status)
    }

    @Test fun cancelledTaskStaysCancelledButCanBeCloned() {
        val task = machine.cancel(machine.create("t", steps = listOf("a")))
        assertThrows(IllegalStateException::class.java) { machine.start(task) }
        assertThrows(IllegalStateException::class.java) { machine.resume(task) }
        assertThrows(IllegalStateException::class.java) { machine.addSteps(task, listOf("x")) }
        val copy = machine.cloneAsDraft(task)
        assertEquals(TaskStatus.DRAFT, copy.status)
        assertNotEquals(task.id, copy.id)
    }

    @Test fun eventsAreOrderedAndTimestamped() {
        val task = machine.pause(machine.start(machine.create("t")))
        assertEquals(listOf(1L, 2L, 3L), task.events.map { it.sequence })
        assertTrue(task.updatedAt > task.createdAt)
    }
}

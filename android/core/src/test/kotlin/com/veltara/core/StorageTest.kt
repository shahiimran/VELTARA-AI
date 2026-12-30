package com.veltara.core

import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.file.Files
import java.util.zip.ZipInputStream

class StorageTest {
    @get:Rule val temp = TemporaryFolder()

    @Test fun savedDataSurvivesReloadIncludingBangla() {
        val machine = TaskMachine()
        var task = machine.start(machine.create("ওয়েবসাইট বানাও", "বিবরণ \"quoted\"", Priority.HIGH, listOf("ধাপ ১"), "p1"))
        task = machine.pause(machine.setStepDone(task, task.subtasks[0].id, true))
        val data = AppData(
            tasks = listOf(task),
            messages = listOf(ChatMessage("m", ChatMessage.Role.ASSISTANT, "হ্যালো\nworld", 5)),
            projects = listOf(Project("p1", "আমার project", 1)),
            sources = listOf(SourceNote("s", "https://example.com", "Ex", "note", 2)),
            activity = listOf(ActivityEntry(3, "x")),
            settings = Settings("https://api.example.com/v1", "a", "b", ResponseMode.FAST, "en-US", false),
        )
        val store = AppStore(File(temp.root, "data.json"))
        store.save(data)
        store.save(data) // replacing an existing file works
        assertEquals(data, store.load().data)
    }

    @Test fun interruptedStreamingReplyLoadsAsStopped() {
        val data = AppData(messages = listOf(ChatMessage("m", ChatMessage.Role.ASSISTANT, "half", 1, ChatMessage.MessageState.STREAMING)))
        assertEquals(ChatMessage.MessageState.STOPPED, AppDataCodec.decode(AppDataCodec.encode(data)).messages[0].state)
    }

    @Test fun unreadableFileIsKeptAside() {
        val file = temp.newFile("data.json").apply { writeText("{broken") }
        val loaded = AppStore(file).load()
        assertEquals(AppData(), loaded.data)
        assertEquals("{broken", loaded.quarantined!!.readText())
    }

    @Test fun projectPathsCannotEscape() {
        val files = ProjectFiles(temp.newFolder("projects"))
        for (bad in listOf("../x", "a/../../x", "/etc/passwd", "a//b", "", "a\\b", ".", "a/.")) {
            assertThrows(bad, IllegalArgumentException::class.java) { files.write("p1", bad, "x") }
        }
        assertThrows(IllegalArgumentException::class.java) { files.write("..", "a", "x") }
        val outside = temp.newFolder("outside")
        files.write("p1", "ok.txt", "x")
        Files.createSymbolicLink(File(temp.root, "projects/p1/link").toPath(), outside.toPath())
        assertThrows(IllegalArgumentException::class.java) { files.write("p1", "link/x", "x") }
        assertEquals(listOf("ok.txt"), files.list("p1"))
    }

    @Test fun projectsAreIsolatedAndExportAsZip() {
        val files = ProjectFiles(temp.newFolder("projects"))
        files.write("p1", "web/index.html", "<h1>বাংলা</h1>")
        files.write("p2", "web/index.html", "other")
        assertEquals("<h1>বাংলা</h1>", files.read("p1", "web/index.html"))
        val out = ByteArrayOutputStream()
        files.exportZip("p1", out)
        ZipInputStream(out.toByteArray().inputStream()).use {
            assertEquals("web/index.html", it.nextEntry.name)
            assertEquals("<h1>বাংলা</h1>", it.readBytes().decodeToString())
        }
        files.deleteProject("p1")
        assertEquals(emptyList<String>(), files.list("p1"))
        assertEquals("other", files.read("p2", "web/index.html"))
    }
}

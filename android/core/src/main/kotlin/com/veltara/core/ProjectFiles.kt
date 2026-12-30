package com.veltara.core

import java.io.File
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** Text files scoped to one project directory. Paths that leave the directory are rejected. */
class ProjectFiles(private val base: File) {
    companion object {
        const val MAX_BYTES = 1_000_000
        private val ID = Regex("[A-Za-z0-9-]{1,64}")
    }

    private fun root(projectId: String): File {
        require(ID.matches(projectId)) { "Invalid project id" }
        return File(base, projectId).canonicalFile
    }

    fun resolve(projectId: String, path: String): File {
        val root = root(projectId)
        val parts = path.trim().split('/')
        require(path.isNotBlank() && !path.trim().startsWith("/") && '\\' !in path && '\u0000' !in path) { "Invalid file path" }
        require(parts.none { it.isBlank() || it == "." || it == ".." }) { "Invalid file path" }
        val file = File(root, parts.joinToString("/")).canonicalFile
        require(file.path.startsWith(root.path + File.separator)) { "Path leaves the project" }
        return file
    }

    fun list(projectId: String): List<String> {
        val root = root(projectId)
        if (!root.isDirectory) return emptyList()
        return root.walkTopDown()
            .filter { it.isFile && it.canonicalPath.startsWith(root.path + File.separator) }
            .map { it.relativeTo(root).invariantSeparatorsPath }
            .sorted().toList()
    }

    fun exists(projectId: String, path: String): Boolean = resolve(projectId, path).isFile

    fun read(projectId: String, path: String): String {
        val file = resolve(projectId, path)
        require(file.isFile) { "File not found" }
        require(file.length() <= MAX_BYTES) { "File is too large" }
        return file.readText()
    }

    fun write(projectId: String, path: String, content: String) {
        require(content.toByteArray().size <= MAX_BYTES) { "File is too large" }
        val file = resolve(projectId, path)
        file.parentFile?.mkdirs()
        file.writeText(content)
    }

    fun delete(projectId: String, path: String): Boolean = resolve(projectId, path).delete()

    fun deleteProject(projectId: String): Boolean = root(projectId).deleteRecursively()

    fun exportZip(projectId: String, out: OutputStream) {
        ZipOutputStream(out).use { zip ->
            for (path in list(projectId)) {
                zip.putNextEntry(ZipEntry(path))
                resolve(projectId, path).inputStream().use { it.copyTo(zip) }
                zip.closeEntry()
            }
        }
    }
}

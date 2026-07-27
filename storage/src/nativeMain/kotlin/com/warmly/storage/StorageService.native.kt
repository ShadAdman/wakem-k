package com.warmly.storage

import okio.FileSystem
import okio.Path.Companion.toPath

class FileStorageService : StorageService {
    override fun save(path: String, content: String) {
        val okioPath = path.toPath()
        okioPath.parent?.let { parent ->
            if (!FileSystem.SYSTEM.exists(parent)) {
                FileSystem.SYSTEM.createDirectories(parent)
            }
        }
        FileSystem.SYSTEM.write(okioPath) {
            writeUtf8(content)
        }
    }

    override fun load(path: String): String? {
        val okioPath = path.toPath()
        if (!FileSystem.SYSTEM.exists(okioPath)) return null
        return FileSystem.SYSTEM.read(okioPath) {
            readUtf8()
        }
    }

    override fun delete(path: String) {
        FileSystem.SYSTEM.delete(path.toPath())
    }

    override fun exists(path: String): Boolean {
        return FileSystem.SYSTEM.exists(path.toPath())
    }

    override fun list(path: String): List<String> {
        val okioPath = path.toPath()
        if (!FileSystem.SYSTEM.exists(okioPath)) return emptyList()
        return FileSystem.SYSTEM.list(okioPath).map { it.toString() }
    }

    override fun deleteDirectory(path: String) {
        FileSystem.SYSTEM.deleteRecursively(path.toPath())
    }
}

actual fun getStorageService(): StorageService = FileStorageService()

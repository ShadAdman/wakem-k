package com.warmly.storage

interface StorageService {
    fun save(path: String, content: String)
    fun load(path: String): String?
    fun delete(path: String)
    fun exists(path: String): Boolean
    fun list(path: String): List<String>
    fun deleteDirectory(path: String)
}

expect fun getStorageService(): StorageService

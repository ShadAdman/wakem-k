package com.warmly.storage

interface StorageService {
    fun save(path: String, content: String)
    fun load(path: String): String?
    fun delete(path: String)
    fun exists(path: String): Boolean
}

expect fun getStorageService(): StorageService

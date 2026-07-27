package com.warmly.storage

interface StorageService {
    fun save(key: String, content: String)
    fun load(key: String): String?
    fun delete(key: String)
}

package com.warmly.config

interface ConfigService {
    fun get(key: String): String?
    fun set(key: String, value: String)
}

package com.wakem.project

import com.wakem.core.Project
import com.wakem.storage.getStorageService
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ProjectManagerTest {
    private val testDir = "test-data/projects"
    private val manager = ProjectManagerImpl(testDir)
    private val storage = getStorageService()

    @Test
    fun testProjectLifecycle() {
        val projectName = "test-lifecycle"
        
        // 1. Create
        val created = manager.createProject(projectName, "Description")
        assertEquals(projectName, created.name)
        assertTrue(storage.exists("$testDir/$projectName/project.json"))
        
        // 2. Get
        val retrieved = manager.getProject(projectName)
        assertNotNull(retrieved)
        assertEquals(projectName, retrieved.name)
        
        // 3. Delete
        manager.deleteProject(projectName)
        assertTrue(!storage.exists("$testDir/$projectName/project.json"))
        
        // Cleanup test directory
        storage.deleteDirectory("test-data")
    }
}

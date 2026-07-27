package com.warmly.core

import kotlin.test.Test
import kotlin.test.assertEquals

class ProjectTest {
    @Test
    fun testProjectCreation() {
        val project = Project(id = "test", name = "Test Project")
        assertEquals("test", project.id)
        assertEquals("Test Project", project.name)
        assertEquals(false, project.enablePrediction)
    }
}

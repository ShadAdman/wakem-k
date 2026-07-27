package com.warmly.prediction

import com.warmly.core.Project
import com.warmly.core.ProjectContext
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PredictionEngineTest {
    private val engine = DefaultPredictionEngine()

    @Test
    fun testPredictionDisabledUsesTargetModels() {
        val project = Project(
            id = "test", 
            name = "Test", 
            targetModels = listOf("model-a"),
            enablePrediction = false
        )
        val context = ProjectContext(project, emptyList(), emptyList())
        
        val predictions = engine.predictModels(context)
        assertEquals(1, predictions.size)
        assertEquals("model-a", predictions[0].modelName)
        assertEquals(1.0f, predictions[0].confidence)
    }

    @Test
    fun testPredictionEnabledReturnsAffinityModels() {
        val project = Project(
            id = "test", 
            name = "Test", 
            targetModels = listOf("model-a"),
            enablePrediction = true
        )
        val context = ProjectContext(project, emptyList(), emptyList())
        
        val predictions = engine.predictModels(context)
        assertEquals(1, predictions.size)
        assertEquals("model-a", predictions[0].modelName)
        assertTrue(predictions[0].confidence < 1.0f)
    }
}

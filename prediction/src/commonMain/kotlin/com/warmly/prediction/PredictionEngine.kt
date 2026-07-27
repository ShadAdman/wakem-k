package com.warmly.prediction

import com.warmly.core.ModelPrediction
import com.warmly.core.ProjectContext

interface PredictionEngine {
    fun predictModels(context: ProjectContext): List<ModelPrediction>
}

class DefaultPredictionEngine : PredictionEngine {
    override fun predictModels(context: ProjectContext): List<ModelPrediction> {
        val project = context.project
        
        // 1. Check if prediction is enabled
        if (!project.enablePrediction) {
            return project.targetModels.map { modelName ->
                ModelPrediction(
                    modelName = modelName,
                    confidence = 1.0f,
                    rationale = "Manually configured in project target models."
                )
            }
        }

        // 2. Simple rule-based prediction
        // For now, if prediction is enabled but no logic is implemented, 
        // fallback to target models or a default model if empty.
        
        if (project.targetModels.isNotEmpty()) {
            return project.targetModels.map { modelName ->
                ModelPrediction(
                    modelName = modelName,
                    confidence = 0.9f,
                    rationale = "Predicted based on project affinity."
                )
            }
        }
        
        // Final fallback
        return listOf(
            ModelPrediction(
                modelName = "qwen2.5-coder",
                confidence = 0.5f,
                rationale = "Default fallback model for coding projects."
            )
        )
    }
}

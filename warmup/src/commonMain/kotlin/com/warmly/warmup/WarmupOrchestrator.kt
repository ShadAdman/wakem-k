package com.warmly.warmup

import com.warmly.core.WarmupPlan
import com.warmly.core.Prediction

interface WarmupOrchestrator {
    suspend fun executePlan(plan: WarmupPlan): List<Prediction>
}

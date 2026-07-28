package me.wakem.doc.sections

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun ArchitectureSection() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Architecture & Modules",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Wakem is built using Kotlin Multiplatform, ensuring a modular and cross-platform core. Here's how it's organized:",
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(modifier = Modifier.height(16.dp))

        ModuleInfo("cli", "The entry point for users, handling command parsing and orchestration.")
        ModuleInfo("core", "Contains the central domain models and business logic.")
        ModuleInfo("runtime", "Abstraction layer for AI engines like Ollama.")
        ModuleInfo("storage", "Local file-based persistence for all your settings.")
        ModuleInfo("terminal", "Reactive UI components for a modern terminal experience.")
        ModuleInfo("platform", "Handles OS-specific operations across macOS, Linux, and Windows.")
    }
}

@Composable
private fun ModuleInfo(name: String, description: String) {
    Row(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(
            text = "$name: ",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

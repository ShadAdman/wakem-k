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
fun CommandsSection() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Commands Guide",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(16.dp))

        CommandInfo(
            name = "project",
            description = "Manage your wakem projects. You can create, list, and switch between projects. Each project holds its own configuration, skills, and prompts."
        )

        CommandInfo(
            name = "runtime",
            description = "Configure and manage the AI runtime. Wakem currently supports Ollama, allowing you to specify which model to use for each project."
        )

        CommandInfo(
            name = "skills",
            description = "Load domain-specific knowledge. Skills are simple markdown files that define the expertise your AI needs for a specific task."
        )

        CommandInfo(
            name = "prompts",
            description = "Manage manual project prompts. These are specific instructions or context that you want to be part of the warmup process."
        )

        CommandInfo(
            name = "warmup",
            description = "The core action. Executes the warmup plan, priming the AI with the predicted or manual context so it's ready when you are."
        )
    }
}

@Composable
private fun CommandInfo(name: String, description: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

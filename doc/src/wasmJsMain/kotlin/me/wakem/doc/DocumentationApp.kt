package me.wakem.doc

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import me.wakem.doc.sections.ArchitectureSection
import me.wakem.doc.sections.CommandsSection
import me.wakem.doc.sections.OverviewSection

enum class DocTab(val title: String) {
    Overview("Overview"),
    Commands("Commands"),
    Architecture("Architecture")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentationApp(onBack: () -> Unit) {
    var selectedTab by remember { mutableStateOf(DocTab.Overview) }

    Column(modifier = Modifier.fillMaxSize()) {
        CenterAlignedTopAppBar(
            title = { Text("wakem Documentation") },
            navigationIcon = {
                TextButton(onClick = onBack) {
                    Text("← Back")
                }
            }
        )

        TabRow(selectedTabIndex = selectedTab.ordinal) {
            DocTab.entries.forEach { tab ->
                Tab(
                    selected = selectedTab == tab,
                    onClick = { selectedTab = tab },
                    text = { Text(tab.title) }
                )
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                DocTab.Overview -> OverviewSection()
                DocTab.Commands -> CommandsSection()
                DocTab.Architecture -> ArchitectureSection()
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Text(
                text = "API Reference: https://api.wakem.me", // Placeholder as requested
                modifier = Modifier.padding(16.dp).padding(bottom = 32.dp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

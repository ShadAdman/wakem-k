package com.warmly.terminal

import androidx.compose.runtime.Composable
import com.jakewharton.mosaic.ui.Color
import com.jakewharton.mosaic.ui.Row
import com.jakewharton.mosaic.ui.Text
import com.jakewharton.mosaic.ui.TextStyle

@Composable
fun Header(title: String, version: String = "") {
    Row {
        Text("=== $title ===", textStyle = TextStyle.Bold)
        if (version.isNotEmpty()) {
            Text(" $version", color = Color(128, 128, 128)) // Gray
        }
    }
}

@Composable
fun StatusLine(message: String, color: Color = Color.Unspecified) {
    Text("Status: $message", color = color)
}

@Composable
fun InfoRow(label: String, value: String, color: Color = Color.Unspecified) {
    Row {
        Text("$label: ", textStyle = TextStyle.Bold)
        Text(value, color = color)
    }
}

@Composable
fun MenuHint(keys: List<Pair<String, String>>) {
    Row {
        keys.forEachIndexed { index, (key, label) ->
            Text("[", color = Color(128, 128, 128))
            Text(key, color = Color.Cyan)
            Text("] $label", color = Color.White)
            if (index < keys.size - 1) {
                Text("   ")
            }
        }
    }
}

package com.warmly.terminal

import androidx.compose.runtime.Composable
import com.jakewharton.mosaic.text.Text

@Composable
fun Header(title: String) {
    Text("=== $title ===")
}

@Composable
fun StatusLine(message: String) {
    Text("Status: $message")
}

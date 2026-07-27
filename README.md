# Warmly

Warmly is a CLI tool for predictive AI warmup, built with Kotlin Multiplatform.

## Core Philosophy: The "Wakeup" Engine

Warmly is designed to prime and "wake up" your local AI model (e.g., Ollama) *before* you start working. By the time you open your IDE, the model is already in VRAM and has been "briefed" on your project's structure and goals.

## Features

- **Project Management**: Organize your AI warmup tasks into projects. Stored in `~/.warmly/`.
- **Skill Loading**: Import domain-specific skills from Markdown files or auto-discover them in `<sourcePath>/.warmly/skills`.
- **Ollama Integration**: Automatic connectivity to your local Ollama instance with CLI fallback.
- **Initial Prediction**: Rule-based engine to predict which models to warm up based on your project context.
- **Background Daemon**: Automatic periodic warmup to keep your models ready.
- **Interactive Dashboard**: Rich terminal UI powered by Mosaic.

## Getting Started

### Installation

#### macOS / Linux
```bash
# 1. Build the project
./gradlew :cli:linkDebugExecutableLinuxX64 # Or your platform equivalent

# 2. Run the installer
./install.sh
```

#### Windows
```powershell
# 1. Build the project
./gradlew :cli:linkDebugExecutableMingwX64

# 2. Run the installer
.\install.ps1
```

Once installed, you can run `warmly` from any directory.

### Quick Start

```bash
# 1. Create a project
warmly project create my-app /path/to/my-app

# 2. Use the project
warmly project use my-app

# 3. Add a warmup prompt
warmly prompt add "Review my current project structure and be prepared for development."

# 4. Trigger a manual warmup
warmly warm

# 5. Launch the interactive dashboard
warmly
```

## Advanced Usage

### Runtime Configuration
- Check status: `warmly runtime status`
- List models: `warmly runtime models`
- Set custom URL: `warmly runtime config-url http://localhost:11434`

### Background Daemon
- Start daemon: `warmly daemon`
- Configure daemon: `warmly config daemon-interval 10`

## Development

### Prerequisites
- JDK 21+
- Native toolchain (Xcode for macOS, GCC for Linux, etc.)

### Running Tests
```bash
./gradlew :core:linuxX64Test :prediction:linuxX64Test :warmup:linuxX64Test :project:linuxX64Test
```

## Project Structure

Refer to [warmly.md](warmly.md) for a detailed breakdown of the internal architecture and [roadmap.md](roadmap.md) for the implementation journey.

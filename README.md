# Warmly

Warmly is a CLI tool for predictive AI warmup, built with Kotlin Multiplatform.

## Features

- **Project Management**: Organize your AI warmup tasks into projects.
- **Skill Loading**: Import domain-specific skills from Markdown files.
- **Multi-Runtime Support**: Pluggable AI runtimes, starting with Ollama.
- **Interactive CLI**: Rich terminal experience powered by Mosaic.

## Getting Started

### Prerequisites

- Kotlin 2.0.0+
- Native toolchain for your platform (Xcode for macOS, GCC for Linux, etc.)

### Building

To build the project for your local machine:

```bash
./gradlew :cli:assemble
```

### Running

Navigate to the generated binary in `cli/build/bin/` and execute the `warmly` binary.

## Project Structure

Refer to [warmly.md](warmly.md) for a detailed breakdown of the internal architecture.

# Warmly

## Overview
Warmly is a personal **Predictive AI Warmup** CLI tool built with Kotlin Multiplatform. It helps developers and AI users ensure their local AI models (starting with Ollama) are primed and ready with the necessary context, skills, and prompts before they start their actual work.

## Product Goal
Provide a seamless, project-based CLI experience for managing AI model state, reducing latency and context-switching overhead by predicting and preparing the AI runtime environment.

## Architecture
Warmly follows a modular, project-centric architecture. It is designed to be local-first and cross-platform, keeping the core logic decoupled from specific AI runtimes (like Ollama) and UI frameworks (like Mosaic).

## Modules
- **cli**: User-facing entry point and command orchestration.
- **core**: Central domain models and application logic.
- **project**: Project lifecycle and management (create/list/delete/use).
- **runtime**: AI runtime abstraction (Initial implementation: Ollama).
- **skills**: Markdown-based skill loader.
- **prompts**: Manual project prompt management.
- **prediction**: Predictive intelligence engine (placeholder).
- **warmup**: Warmup orchestration and execution.
- **storage**: Local file-based persistence.
- **terminal**: Mosaic-based terminal UI components.
- **platform**: Platform-specific functionality (macOS, Linux, Windows).
- **config**: Global and project configuration management.

## Project Model
A Warmly project consists of:
- **Runtime/Model Configuration**: Settings for the AI engine.
- **Skills**: Markdown files (`.md`) providing domain expertise.
- **Manual Prompts**: User-defined prompts for warmup.
- **Context**: The combined state used for prediction and warmup plans.

## Technical Decisions
- **Kotlin Multiplatform / Native**: For high-performance, single-binary distribution across OSs.
- **Mosaic**: For building reactive, component-based terminal UIs in Kotlin.
- **Ollama**: The first supported runtime for local LLM interaction.
- **File-based Storage**: Simple, human-readable project configurations.

## Current Status
Initial project structure and module foundations are established. Basic interfaces for all core components are in place.

## Constraints
- Local-first: No cloud or server architecture.
- Manual Prompts: No external application prompt collection yet.
- Simple Prediction: Initial version uses rule-based or placeholder prediction.
- No Semantic Search: Embeddings and vector databases are out of scope for the initial version.

## Future Direction
- Integration with external tools (IDE, shell) for automatic prompt collection.
- Advanced prediction strategies (statistical models, local ML).
- Support for more runtimes (LocalAI, llama.cpp, etc.).
- Semantic search for skills.

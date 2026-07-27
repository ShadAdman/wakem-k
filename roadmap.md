# Warmly Implementation Roadmap

This document outlines the detailed journey from the current initial project structure to a fully functional Predictive AI Warmup CLI application.

---

## Warmly's Core Goal: The "Wakeup" Philosophy

**Warmly is NOT** for:
- Automatically generating context files.
- Making modifications to your source code.
- Performing actual developer tasks.

**Warmly IS** for:
Priming and "waking up" your local AI model (e.g., Ollama) *before* you start working. By the time you open your IDE, the model is already in VRAM and has been "briefed" on your project's structure and goals.

### Example Warmup Prompts:
- *"Read the source code in this project and be prepared to assist."*
- *"Load and read the project skills and file structure. Do not generate code yet."*
- *"Here are today's tasks for the 'androidapp' project. Be prepared, but don't do anything yet."*

---

## 1. Current State Assessment

### Existing Infrastructure
- **Module Structure**: 12 modules defined in `settings.gradle.kts` (`cli`, `core`, `project`, `runtime`, `skills`, `prompts`, `prediction`, `warmup`, `storage`, `terminal`, `platform`, `config`).
- **Build System**: Kotlin Multiplatform (KMP) configured for Native targets: `macosArm64`, `macosX64`, `linuxX64`, `mingwX64`.
- **Core Models**: Basic domain models (`Project`, `Skill`, `Prompt`, `Prediction`, `WarmupPlan`) exist in `core`.
- **Placeholder Logic**: 
    - `ProjectManager` interface in `project`.
    - `AIRuntime` interface and `OllamaRuntime` placeholder in `runtime`.
- **CLI State**: `cli` module is configured for an executable with entry point `com.warmly.cli.main`, but contains no source code yet.
- **Documentation**: `warmly.md` defines the architectural vision.

### Known Limitations
- The application currently does not compile due to the missing CLI entry point.
- Mosaic is included in dependencies but not yet integrated into the runtime lifecycle.
   here is a full documentation of mosaic:
  https://jakewharton.github.io/mosaic/docs/0.x/
- No persistence layer implemented.
- No CLI argument parsing logic.

---

## Phase 1: Working CLI and Native Terminal Execution [COMPLETED]

**Goal**: Achieve a working `warmly --version` command as a native executable running in a real terminal.

### Prerequisites
- [x] Fix `cli` module configuration.
- [x] Choose a versioning strategy.

### Implementation Steps
1. [x] **CLI Entry Point**: Create `src/commonMain/kotlin/com/warmly/cli/Main.kt` with a `main` function handling arguments.
2. [x] **Version Management**:
    - [x] Created `core/src/commonMain/kotlin/com/warmly/core/BuildInfo.kt` as a single source of truth for VERSION and APP_NAME.
3. [x] **Argument Parsing**:
    - [x] Implemented basic parsing for `--version` and `--help`.
    - [x] Support unknown command detection.
4. [x] **Native Executable Build**:
    - [x] Verified `linkDebugExecutableLinuxX64` task.
    - [x] Standardized output locations: `cli/build/bin/linuxX64/debugExecutable/warmly.kexe`.

### Direct Terminal Execution Workflow
- **Development Command**: Create a helper script (e.g., `./warmly-dev`) or a custom Gradle task to build and then print the path to the executable.
- **TTY Verification**: Implement a check to ensure the process is running in a real TTY before initializing any Mosaic components (for future phases).

### Acceptance Criteria
- Running `warmly --version` in macOS/Linux/Windows terminal returns the correct version string.
- Command-line help prints correctly.
- Exit codes are `0` for success and non-zero for unknown commands.

---

## Phase 2: Mosaic Terminal Foundation [COMPLETED]

**Goal**: Establish the lifecycle for interactive and non-interactive UI.

### Implementation Steps
1. [x] **Mosaic Integration**: 
    - [x] Applied `org.jetbrains.kotlin.plugin.compose` to `terminal` and `cli` modules.
    - [x] Upgraded Kotlin to `2.4.10` to maintain ABI compatibility with Mosaic `0.18.0`.
    - [x] Added `mosaic-runtime` dependency.
2. [x] **Lifecycle Management**:
    - [x] Distinguish between "static" commands (`--version`) and "interactive" commands (main UI).
    - [x] Verified that Mosaic only starts for interactive contexts.
3. [x] **Shared Components**:
    - [x] Restored `@Composable` `Header` and `StatusLine` in the `terminal` module.
4. [x] **Graceful Shutdown**: Mosaic handles standard signals and terminal restoration.

### Acceptance Criteria
- `warmly` (no args) launches a placeholder Mosaic screen.
- Ctrl+C exits cleanly and restores the terminal cursor/state.

---

## Phase 3: Global Configuration [COMPLETED]

**Goal**: Implement persistent global settings for Warmly using a local file-based strategy.

### Implementation Steps
1. [x] **Config Directory**: Defined platform-specific paths using `getenv` in the `platform` module (`~/.warmly`).
2. [x] **Settings Format**: Implemented JSON serialization for global configuration using `kotlinx-serialization`.
3. [x] **Primary Files**:
    - [x] `~/.warmly/config.json`: Global settings and active project ID.
4. [x] **Abstraction**: 
    - [x] Created `StorageService` interface in `storage` module.
    - [x] Implemented `FileStorageService` using Okio in `nativeMain`.
    - [x] Implemented `ConfigService` in `config` module.

---

## Phase 4: Project Lifecycle Management [COMPLETED]

**Goal**: Enable users to manage multiple AI warmup projects with file-based persistence.

### Implementation Steps
1. [x] **Project CRUD**: Implemented `ProjectManagerImpl` in the `project` module.
2. [x] **Filesystem Layout**:
    - [x] `~/.warmly/projects/<project-name>/`: Dedicated directory for each project.
    - [x] `~/.warmly/projects/<project-name>/project.json`: Project metadata and configuration.
3. [x] **Commands**:
    - [x] `warmly project create <name> [sourcePath]`: Creates project directory and `project.json`. Now optionally stores the local source code path for context initialization.
    - [x] `warmly project list`: Lists all projects by scanning the projects directory.
    - [x] `warmly project use <name>`: Updates `activeProjectId` in global `config.json`.
    - [x] `warmly project delete <name>`: Recursively deletes the project directory using Okio.

---

## Phase 5: Skill Loading [COMPLETED]

**Goal**: Load and validate Markdown-based skill files with auto-discovery.

### Implementation Steps
1. [x] **Skill Discovery**: Implemented logic in the `skills` module to scan directories for `.md` files.
2. [x] **Content Representation**: Load file content into `Skill` models.
3. [x] **Project Association & Internal Management**:
    - [x] Added `skillPath` to `Project` model for manual skill management.
    - [x] Implemented **Internal Skill Discovery**: Automatically scan for skills in `<sourcePath>/.warmly/skills` if a project source path is provided.
    - [x] Prioritize internally managed skills over explicit ones when loading by name.
4. [x] **CLI Subcommands**:
    - [x] `warmly skill path`: Manage explicit skill directory.
    - [x] `warmly skill list`: List skills from both explicit and internal project paths.
    - [x] `warmly skill show <name>`: Display skill content from any discovered path.

---

## Phase 6: Manual Prompt Management [COMPLETED]

**Goal**: Store and manage warmup prompts for a project using JSONL for efficient appending.

### Implementation Steps
1. [x] **Prompt Persistence**: 
    - [x] Store prompts in `~/.warmly/projects/<project-name>/prompts.jsonl`.
    - [x] Use JSONL (JSON Lines) for easy appending and parsing.
2. [x] **CLI Interface**:
    - [x] `warmly prompt add`: Support adding prompts with automatic ID generation.
    - [x] `warmly prompt list`: List all prompts associated with the active project.
    - [x] `warmly prompt delete <id>`: Remove a specific prompt by its ID.

---

## Phase 7: Local AI Runtime Integration (Ollama)

**Goal**: Connect Warmly to the user's existing local Ollama installation using its CLI/HTTP API and non-blocking Coroutines.

### Subphase 7.1: Runtime Abstraction & Project Models [COMPLETED]
- [x] **Core Model Update**: Updated the `Project` model in `core` to include `runtimeType` (e.g., "Ollama") and a list of `targetModels`.
- [x] **Runtime Interface**: Refined the `AIRuntime` interface in the `runtime` module to support common AI operations (health check, list available models, trigger warmup).
- [x] **CLI Configuration**: Added `warmly project config-runtime <models>` to manage project-specific AI settings.

### Subphase 7.2: Ollama Runtime Implementation [COMPLETED]
- [x] **Integration Logic**: Implemented `OllamaRuntime` using the local Ollama HTTP API with Ktor.
- [x] **CLI Fallback**: Implemented automatic fallback to the `ollama` CLI (e.g., `ollama list`, `ollama run`) if the HTTP server is unreachable.
- [x] **Configurable URL**: Added `ollamaUrl` to global `config.json` to allow custom addresses/ports.
- [x] **Functionality**:
    - [x] Connectivity check via `/api/version` (HTTP) or `ollama --version` (CLI).
    - [x] Model listing via `/api/tags` (HTTP) or `ollama list` (CLI).
    - [x] Predictive warmup via `/api/generate` (HTTP) or `ollama run` (CLI).
- [x] **CLI Commands**: Added `warmly runtime status|models|warmup|config-url`.

### Subphase 7.3: Warmup Logic (Model Loading) [COMPLETED]
- [x] **Predictive Loading**: Implemented specific calls to `/api/generate` with `keep_alive` parameter. Added support for "fire-and-forget" loading (`--no-wait`) to trigger VRAM allocation without blocking the CLI.
- [x] **Async Execution**: All runtime interactions use Kotlin Coroutines (`suspend` functions) and the non-blocking Ktor HTTP client.

### Subphase 7.4: CLI Runtime Management [COMPLETED]
- [x] **Commands**:
    - [x] `warmly runtime status`: Verify connectivity to the local Ollama daemon.
    - [x] `warmly runtime models`: Display available models from the local engine.
    - [x] `warmly project config-runtime <model-names>`: Associate specific models with the active project for future predictive warmup.
    - [x] `warmly runtime config-url`: Configure custom Ollama endpoints.
    - [x] `warmly runtime warmup <model> [keepAlive] [--no-wait]`: Manual warmup trigger with duration and wait control.

---

## Phase 8: Project Context Aggregation [COMPLETED]

**Goal**: Combine configuration, skills, and prompts into a single data structure.

### Implementation Steps
1. [x] **Context Builder**: Created `ProjectContext` data class in `core`.
2. [x] **Aggregation Logic**: Implemented in `ProjectCommand` (to be refactored into a dedicated service later) to gather:
    - [x] Project metadata and runtime configuration.
    - [x] Discovered skills (from both explicit and internal paths).
    - [x] Manual prompts from JSONL storage.
3. [x] **Verification**: Added `warmly project context` command to display the unified data structure in JSON format.

---

## Phase 9: Initial Prediction Engine [COMPLETED]

**Goal**: Predict the most likely model to warm up based on context. Users can toggle this setting to either use the prediction engine or fallback to their manually provided list of models.

### Implementation Steps
1. [x] **Configurable Selection**: Added `enablePrediction` to `Project` model.
2. [x] **Rule-based Logic**: Implemented `DefaultPredictionEngine` that:
    - [x] Returns `targetModels` if prediction is disabled.
    - [x] Uses context affinity to suggest models if enabled.
3. [x] **Prediction Rationale**: Included `Rationale` and `Confidence` in `ModelPrediction` results.
4. [x] **CLI Command**: Added `warmly predict` and `warmly project config-prediction`.

---

## Phase 10: Warmup Orchestration (Model Wakeup/warmup) [COMPLETED]

**Goal**: Execute the warmup plan using Coroutines for concurrency. The focus is on priming the model without performing actual project tasks.

### Implementation Steps
1. [x] **Warmup Task**: Created `WarmupOrchestratorImpl` that coordinates model loading and priming.
2. [x] **Priming Prompts**: Orchestrates the sequence of "wakeup" prompts (e.g., project structure overview, skills briefing).
3. [x] **Progress Reporting**: Implemented `WarmupEvent` flow to report status updates to the CLI.
4. [x] **CLI Integration**: Added `warmly warm` command to execute the full wakeup sequence for the active project.

---

## Phase 11: Main Interactive Mosaic UI [COMPLETED]

**Goal**: A polished, "dashboard" style interface for Warmly.

### Implementation Steps
1. [x] **Layout Design**:
    - [x] Header with version and status.
    - [x] Current project and model info.
    - [x] Prediction results with rationale.
    - [x] Action menu (Warm, Prompts, Skills, Settings).
2. [x] **Shared UI Components**: Created reusable Mosaic components in the `terminal` module (`Header`, `InfoRow`, `MenuHint`).
3. [x] **Reactive Dashboard**: Implemented the main dashboard in `InteractiveMode.kt` using Compose state to show real-time connectivity and context status.
4. [x] **Keyboard Interaction**: Added basic keyboard input handling for navigation and quit.

---

## Phase 12: Background Warmup [COMPLETED]

**Goal**: Automatic, non-intrusive warmup powered by Coroutine scheduling.

### Implementation Steps
1. [x] **Background Mode**: Implemented `warmly daemon` command that runs a persistent Coroutine loop.
2. [x] **Cooldown Logic**: Added `warmupCooldownMinutes` to global config and `lastWarmupTimestamp` to projects to prevent redundant warmups.
3. [x] **Scheduling**: Added `daemonIntervalMinutes` to control how often the daemon checks for warmup needs.
4. [x] **Global Config Management**: Added `warmly config` command to manage background warmup settings.

---

## Phase 13: Platform Integration & Installation [COMPLETED]

**Goal**: Make Warmly a first-class citizen on every OS.

### Implementation Steps
1. [x] **PATH Integration**: Created `install.sh` (macOS/Linux) and `install.ps1` (Windows) to install the binary to a location in the user's `PATH`.
2. [x] **Direct Access**: The application can now be accessed by simply calling `warmly` from any terminal, without pointing to a `.kexe` or `.exe` file.
3. [x] **Installation Scripts**:
    - `install.sh`: Installs to `~/.local/bin/warmly`.
    - `install.ps1`: Installs to `~/.warmly/bin/warmly.exe` and updates User PATH.

---

## Phase 14: Testing Strategy [COMPLETED]

### Unit Tests
- [x] `core`: Tested `Project` model creation and basic properties.
- [x] `prediction`: Tested `DefaultPredictionEngine` with both manual selection and rule-based prediction.
- [x] **Async Testing**: Implemented `WarmupOrchestratorTest` using `kotlinx-coroutines-test` (`runTest`) to verify the non-blocking event flow.

### Integration Tests
- [x] `project`: Implemented `ProjectManagerTest` to verify project lifecycle (Create, Get, Delete) with real file persistence in a test directory.
- [x] `storage`: Verified `FileStorageService` (Okio) as part of project integration tests.

### Manual Verification Resources (`test/` folder)
- [x] **Structure**:
    - [x] `test/skills/`: Markdown files for testing explicit skill loading.
    - [x] `test/projects/`: Mock project sources for testing internal skill discovery and structure analysis.
- [x] **Usage**: Verified that `warmly` can correctly load context from these test resources.

You can run the entire test suite using the following command:
```./gradlew :core:linuxX64Test :prediction:linuxX64Test :warmup:linuxX64Test :project:linuxX64Test```
---

## Phase 15: Release and Distribution [COMPLETED]

**Goal**: Distribute signed, platform-specific binaries.

### Implementation Steps
1. [x] **CI/CD Pipeline**: Created `.github/workflows/release.yml` to automatically build and release macOS, Linux, and Windows binaries on tag push.
2. [x] **Documentation**: Updated `README.md` with comprehensive installation and usage instructions.
3. [x] **Quick Start**: Provided a clear path for new users to get started with projects, prompts, and warmups.

---

## Storage Strategy & Evolution

### Initial Implementation: Local File-Based
- **Root**: `~/.warmly/`
- **Global**: `config.json`
- **Projects**: `projects/<project-name>/project.json`
- **Prompts**: `projects/<project-name>/prompts.jsonl`
- **Skills**: Remainder as `.md` files on the filesystem; only paths are stored in project config.
- **Format**: JSON for metadata, JSONL for append-heavy data (prompts).
- **No Database**: Realm or other embedded databases are strictly avoided in early phases to keep the binary small and the data human-readable.

### Future Evolution
- **SQLite**: Consider migrating to SQLite if prediction history, complex analytics, or advanced querying becomes a requirement.
- **Migration**: The storage layer must be abstracted to allow for a seamless transition from files to a database if needed.

---

## Mapping to `warmly.md`
This roadmap aligns with the architecture and vision defined in `warmly.md`. It respects the constraints of local-first, manual prompts, and rule-based prediction for the initial version.

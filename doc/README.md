# Doc Module

This module provides the landing page and detailed documentation for Wakem.

- **Technology**: Built with Kotlin Multiplatform (WasmJs) and Compose Multiplatform.
- **Organization**: Sections are separated into the `me.wakem.doc.sections` package.
- **Navigation**: Features a tabbed interface for easy exploration of different topics.

## Documentation Sections

1. **Overview**: General introduction to Wakem and its core benefits.
2. **Commands**: Detailed explanation of each available command (`project`, `runtime`, `skills`, etc.).
3. **Architecture**: Breakdown of the project's modular structure and technical decisions.

## Building the Documentation

Run the following command to build the WasmJs distribution:
```bash
./gradlew :doc:wasmJsBrowserDistribution
```
The output will be in `doc/build/dist/wasmJs/productionExecutable/`.

To run it locally in development mode:
```bash
./gradlew :doc:wasmJsBrowserRun
```

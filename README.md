# SmartStudy 2.0

[![Android CI](https://github.com/Rikkaampi1/SmartStudy/actions/workflows/android-ci.yml/badge.svg?branch=main)](https://github.com/Rikkaampi1/SmartStudy/actions/workflows/android-ci.yml)

**Less planning. More learning.**

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84)
![Language](https://img.shields.io/badge/Language-Kotlin-7F52FF)
![UI](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4)
![Architecture](https://img.shields.io/badge/Architecture-MVVM-blue)
![Version](https://img.shields.io/badge/Version-0.1.0--alpha-orange)

SmartStudy is an Android study planner designed to reduce the cognitive overhead of managing academic tasks, deadlines, and learning schedules.

The long-term goal is to combine intelligent task decomposition, adaptive scheduling, academic integrations, and learning analytics within a single mobile application.

## Motivation

Students often manage their academic workload across multiple applications: calendars, task managers, educational platforms, and messaging services.

This fragmentation creates unnecessary notifications, increases planning overhead, and makes it difficult to maintain a realistic study schedule.

SmartStudy aims to solve this problem by providing a unified, intelligent, and minimally distracting learning environment.

## Current Features

Version 0.1.0-alpha — Foundation Release

- Native Android application.
- Jetpack Compose user interface.
- Daily study dashboard.
- Interactive task completion tracking.
- Reactive progress calculation.
- MVVM architecture with ViewModel and StateFlow.
- Four-section application navigation.
- Centralized dark design system.
- Automated unit tests.

The current version uses demonstration data and does not yet provide persistent storage or intelligent scheduling.

## Planned Features

- Local task and project management.
- AI-powered task decomposition.
- Deadline-aware scheduling.
- Automatic schedule optimization.
- Personalized learning pace estimation.
- Google Calendar integration.
- School 21 integration.
- Spaced repetition.
- Learning analytics.
- Minimal, context-aware notifications.

## Technology Stack

| Component | Technology |
|---|---|
| Platform | Android |
| Language | Kotlin |
| UI | Jetpack Compose |
| Design | Material Design 3 |
| Architecture | MVVM |
| State Management | StateFlow |
| Testing | JUnit 4 |
| Build System | Gradle Kotlin DSL |
| Version Control | Git |

Planned technologies include Room, SQLite, WorkManager, and LLM API integrations.

## Architecture

SmartStudy separates presentation, application state, and data models.

The architecture is designed to evolve toward a local-first application with an independent scheduling engine and external integration adapters.

See [Architecture Documentation](docs/ARCHITECTURE.md) for additional details.

## Getting Started

### Requirements

- Android Studio.
- Android SDK configured according to the Gradle project.
- Android device or emulator running Android 7.0 (API 24) or later.

### Build

Clone the repository and open it in Android Studio.

On Windows:

```powershell
.\gradlew.bat assembleDebug
```

On Linux or macOS:

```bash
./gradlew assembleDebug
```

### Testing

```powershell
.\gradlew.bat testDebugUnitTest
```

### Static Analysis

```powershell
.\gradlew.bat lintDebug
```

## Project Documentation

- [Architecture](docs/ARCHITECTURE.md)
- [Development Roadmap](docs/ROADMAP.md)
- [Scheduling Engine Specification](docs/SCHEDULER.md)
- [Architecture Decision Records](docs/adr/)
- [Changelog](CHANGELOG.md)

## Project Status

SmartStudy is currently in active development.

The Foundation release establishes the technical basis for persistent data management, scheduling algorithms, and AI-powered planning.

## Development Background

SmartStudy 2.0 is a redesign of an earlier Google Apps Script prototype that combined academic event synchronization, AI-assisted task decomposition, and automatic calendar scheduling.

The new version focuses on a unified mobile experience, improved architecture, reliable scheduling, and reduced notification noise.

The project is developed through iterative implementation, testing, architectural review, and AI-assisted engineering.

## Author

Matvey — project design, architecture, development, and testing.

GitHub: [Rikkaampi1](https://github.com/Rikkaampi1)

## License

SmartStudy is licensed under the [MIT License](LICENSE).
# SmartStudy Architecture

## 1. Overview

SmartStudy is a native Android application built with Kotlin and Jetpack Compose.

The architecture prioritizes maintainability, testability, separation of concerns, and gradual evolution toward a local-first intelligent study planner.

## 2. Current Architecture

The Foundation release uses the Model-View-ViewModel pattern.

- Compose screens render application state.
- ViewModels manage state and handle user actions.
- StateFlow provides reactive state updates.
- Immutable data models represent study tasks.
- Navigation is separated from individual screens.
- Design tokens are centralized within the theme package.

## 3. Source Structure

```text
com.example.smartstudy/
├── core/
│   └── model/
├── feature/
│   ├── common/
│   └── today/
├── navigation/
├── ui/
│   └── theme/
└── MainActivity.kt
```

## 4. Data Flow

```mermaid
flowchart TD
    UI[Compose Screen] -->|User Action| VM[ViewModel]
    VM -->|Updates| State[StateFlow]
    State -->|UI State| UI
    VM --> Model[StudyTask]
```

The application follows unidirectional data flow.

User actions are processed by the ViewModel. The ViewModel updates its state, and the UI reacts to the new state.

## 5. Target Architecture

The planned architecture introduces three logical layers.

### Presentation Layer

- Compose screens.
- ViewModels.
- UI state models.
- Navigation.
- Design system.

### Domain Layer

- Scheduling engine.
- Task decomposition rules.
- Scheduling constraints.
- Priority calculation.
- Dependency management.
- Learning pace estimation.
- Application use cases.

### Data Layer

- Repository implementations.
- Room database.
- Local data sources.
- Remote API clients.
- Integration adapters.

```mermaid
flowchart TD
    P[Presentation] --> D[Domain]
    P --> R[Repository Interfaces]
    D --> R
    I[Repository Implementations] -.-> R
    I --> DB[(Room / SQLite)]
    I --> API[External APIs]
```

The target architecture is planned and has not yet been fully implemented.

## 6. Scheduling Engine

The scheduling engine will be designed as an independent Kotlin component.

It should not depend directly on Android UI, database implementations, or specific AI providers.

This separation will allow deterministic unit testing and future reuse.

## 7. AI Integration

AI models will interpret natural-language requests and propose structured task decompositions.

AI-generated results must be validated before they affect the schedule.

The scheduling engine remains responsible for constraint validation and time allocation.

## 8. Persistence

The planned persistence layer will use Room and SQLite.

Repositories will provide a consistent interface between application logic and storage.

Local storage will serve as the primary source of truth.

## 9. Testing Strategy

- Unit tests for models, ViewModels, and scheduling logic.
- Integration tests for repositories and database operations.
- UI tests for critical user workflows.
- Manual acceptance testing on physical Android devices.

## 10. Security Principles

- No hardcoded API credentials.
- No shared provider secrets embedded in public builds.
- Explicit user authorization for external integrations.
- Validation of external and AI-generated data.
- Minimal collection of personal information.

## 11. Architecture Decisions

Significant technical decisions are documented using Architecture Decision Records in the `docs/adr/` directory.
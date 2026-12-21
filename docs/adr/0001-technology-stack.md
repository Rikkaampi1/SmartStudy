# ADR-0001: Android Technology Stack

Date: 2026-12-21

Status: Accepted

## Context

The original SmartStudy prototype was implemented using Google Apps Script and external Google services.

Although the prototype demonstrated the feasibility of automated study planning, its user experience was fragmented across multiple applications and notification channels.

SmartStudy 2.0 requires a unified mobile application with improved maintainability, local data management, and testable scheduling logic.

The primary target platform is Android.

Development should remain within a zero-cost budget wherever possible.

## Alternatives Considered

### Google Apps Script

Advantages:

- Simple integration with Google services.
- Existing prototype implementation.

Disadvantages:

- Fragmented user experience.
- Limited control over the mobile interface.
- Execution and storage constraints.

### Flutter

Advantages:

- Cross-platform development.
- Consistent UI framework.

Disadvantages:

- Additional abstraction for an Android-only target.
- Requires learning Dart.

### Native Android

Advantages:

- Direct access to Android platform capabilities.
- Native application lifecycle management.
- Jetpack libraries.
- Strong Kotlin tooling.
- Local database and background processing support.

Disadvantages:

- Android-specific implementation.
- Requires learning Kotlin and Android development.

## Decision

Use native Android development with:

- Kotlin.
- Jetpack Compose.
- Material Design 3.
- MVVM.
- ViewModel and StateFlow.
- Gradle Kotlin DSL.
- JUnit.

Use Room and SQLite for the planned persistence layer.

Implement the scheduling engine as an independent Kotlin component.

## Consequences

Positive:

- Native Android user experience.
- Testable application logic.
- Clear separation of responsibilities.
- Access to Android ecosystem libraries.
- No mandatory backend infrastructure for the initial version.

Negative:

- No immediate iOS support.
- Android-specific development knowledge is required.
- Background execution is subject to Android platform restrictions.
- External AI services may impose usage limits.

## Review Criteria

This decision should be reconsidered if cross-platform support, multi-user synchronization, or mandatory server-side processing becomes a primary product requirement.
# Scheduling Engine Specification

Status: Proposed

## 1. Objective

The SmartStudy scheduling engine aims to transform academic tasks and deadlines into feasible, personalized study schedules.

The engine should reduce manual planning while preserving user control.

## 2. Input Data

- Tasks and subtasks.
- Estimated remaining effort.
- Deadlines.
- Task priorities.
- Task dependencies.
- Existing calendar events.
- Available study hours.
- User preferences.
- Historical learning pace.
- Existing schedule blocks.

## 3. Hard Constraints

A valid schedule must respect:

- User availability.
- Non-overlapping study blocks.
- Task dependencies.
- Maximum daily study limits.
- Locked schedule blocks.
- Required task completion before deadlines when feasible.

If a feasible schedule cannot be produced, the engine must report the conflict rather than silently generate an invalid plan.

## 4. Soft Constraints

The engine should attempt to:

- Reduce unnecessary schedule changes.
- Avoid excessive daily workload.
- Respect preferred study hours.
- Minimize deadline risk.
- Distribute demanding tasks appropriately.
- Preserve reasonable recovery periods.
- Include scheduling buffers.

## 5. Candidate Algorithms

The initial implementation will evaluate:

- Earliest Deadline First.
- Least Slack Time.
- Dependency-aware topological sorting.
- Greedy time-slot allocation.
- Stability penalties for schedule changes.
- Exponential moving averages for effort estimation.

The final algorithm will be selected through implementation and testing.

## 6. Scheduling Pipeline

1. Validate input data.
2. Identify missing information.
3. Calculate remaining task effort.
4. Resolve task dependencies.
5. Calculate available study intervals.
6. Evaluate schedule feasibility.
7. Prioritize eligible tasks.
8. Allocate study blocks.
9. Evaluate schedule quality.
10. Return the proposed schedule and detected risks.

## 7. Deadline Risk

A task should be considered at risk when its estimated remaining effort exceeds the available capacity before its deadline.

The engine should explain the reason for the risk and propose possible adjustments.

## 8. AI Responsibilities

AI may:

- Interpret natural-language tasks.
- Extract deadlines and requirements.
- Suggest subtasks.
- Estimate initial effort.
- Identify missing project information.

AI must not bypass scheduling constraints or silently overwrite the user's schedule.

## 9. Missing Information

When project requirements are unavailable, the system must explicitly request additional information.

It must not invent assignment requirements or present speculative task decompositions as verified facts.

## 10. Adaptive Scheduling

Future versions will use completed work sessions to improve effort estimates and personalize scheduling.

Planned effort and actual effort must be stored separately.

## 11. Evaluation Metrics

- Deadline compliance.
- Schedule feasibility.
- Unscheduled task effort.
- Daily workload distribution.
- Schedule stability.
- Effort estimation accuracy.
- User acceptance rate.

## 12. Testing Requirements

The scheduling engine must be tested against:

- Empty task lists.
- Conflicting deadlines.
- Insufficient available time.
- Overlapping calendar events.
- Circular dependencies.
- Completed and cancelled tasks.
- Locked study blocks.
- Changed task estimates.
- Schedule regeneration.

## 13. Implementation Status

The scheduling engine is currently a design specification.

No scheduling algorithm has been implemented in the Foundation release.
# Routine planner concept

The planner combines time constraints and user-entered activities to organize a day. The current Native implementation supports tasks, date navigation, recurring items and checklist state. The fully configurable chart-window optimizer and automatic schedule generator are not claimed as implemented; this document describes the planning model and current scope.

## Inputs

- Wake and sleep preferences
- Trading/chart windows entered by the user
- Free-time blocks
- Recurring routines and personal tasks
- One-off events and appointments
- Priority, estimated duration and reminder preference

## Conceptual flow

```mermaid
flowchart TD
  A[Wake / sleep preferences] --> G[Daily planning inputs]
  B[Chart / market windows] --> G
  C[Free-time blocks] --> G
  D[Recurring routines] --> G
  E[One-off events] --> G
  F[Priority and duration] --> G
  G --> H[Time-conflict review]
  H --> I[User-adjusted daily plan]
  I --> J[Checklist and reminders]
  J --> K[End-of-day review]
```

![Routine planner input/output diagram](../assets/diagram-routine-planner.svg)

## Safety and scope

- The plan is a personal organization aid, not a trade signal or a guarantee of market availability.
- The user remains responsible for confirming chart windows, appointments and conflicts.
- No live market feed or broker connection is required by this planning model.
- Automated chart-window optimization remains planned; the current app should not be described as generating an optimized trading schedule.

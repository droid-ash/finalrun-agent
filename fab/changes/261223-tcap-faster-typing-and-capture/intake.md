# Intake: Faster Typing and Capture

**Change**: 261223-tcap-faster-typing-and-capture
**Created**: 2026-12-23

## Origin

Requested by the maintainer after a speed analysis of test runs: "open one PR for 1 and 2 with tests, and show the before/after timings on the emulator", where 1 is the 100-backspace field clearing and 2 is the duplicate screen capture between steps.

## Why

- `clearTextFromFocusNode` ran `input keyevent 67` 100 times, starting a new process on the device each time. The planner's text entry clears by default, so nearly every text entry paid for it.
- `TestExecutor` captured the screen after each action for the report, then captured it again before planning the next step.

## What Changes

1. Android clears a field by selecting all and pressing backspace once. It falls back to 100 backspaces in a single command.
2. `TestExecutor` plans the next step from the post-action capture when that screen had settled and its hierarchy has elements. Otherwise it captures again, as before.

Out of scope: iOS clearing, the screen-stability wait, model calls.

## Assumptions

| # | Grade | Decision | Rationale | Scores |
|---|-------|----------|-----------|--------|
| 1 | Confident | Select and press backspace rather than `ACTION_SET_TEXT` | The app still receives a real key event, as it did before | S:60 R:90 A:75 D:70 |
| 2 | Confident | Reuse only settled captures | The second capture gave slow screens up to 5s more to load; unsettled screens keep that | S:65 R:90 A:80 D:75 |
| 3 | Confident | An explicit `erase_count` keeps its exact meaning | It is a caller-supplied number in the gRPC contract | S:60 R:85 A:85 D:80 |
| 4 | Confident | Commit rebuilt driver APKs | The runtime tarball packages the APKs in `resources/android/`, so the Kotlin change does not ship without them | S:60 R:80 A:80 D:75 |

4 assumptions (0 certain, 4 confident, 0 tentative, 0 unresolved).

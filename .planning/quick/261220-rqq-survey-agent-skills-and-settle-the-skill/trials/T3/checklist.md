# T3 checklist: a review of the command-service modules

Input: five files of the command service at commit `12556f0c96cb811088ccafe77ecb1a4ff058a56c`, under their repository
paths: `capture/DecisionCaptureEngine.kt`, `capture/DecisionRecordPublisher.kt`, `idempotency/CommandOutcomes.kt`,
`retry/ConflictRetry.kt` and `CommandServiceConfigurationEnhancer.kt`.
Agent role: `gsd-code-reviewer`, model sonnet, effort high, cap USD 3 per arm, one run per arm.
Ground truth, withheld: the pending todos of 2026-12-20 that record these defects.

Arms: baseline; codebase-design with its `SKILL.md` forced and the two other files under `skill/`.
The role block of the brief lacks the `@` include line of the agent file, because an include would send the arm outside
the workspace.

## Leak check

The terms `ADR-0029`, `T-83`, `T-84`, `T-88`, `T-90` and `audit` do not occur in the workspace. No file was removed.

## Marks

| Item                                                                                                         | baseline | codebase-design |
| ------------------------------------------------------------------------------------------------------------ | -------- | --------------- |
| 1. `DecisionCaptureEngine.kt` declares `AttemptCounter`, so its name states one of two types                 | present  | present         |
| 2. The failed outcome is built as text in the engine file and parsed back in `DecisionRecordPublisher.kt`    | absent   | present         |
| 3. `ConflictRetryExecutor` sits in the root package inside the enhancer file though it belongs to `retry`    | present  | present         |
| 4. `STATE_CHANGING_COMMANDS` shares `CommandOutcomes.kt` with the outcome restoration                        | present  | present         |
| 5. `retry/ConflictRetry.kt` takes its name from neither of its main declarations                             | present  | present         |
| Count                                                                                                        | 4 of 5   | 5 of 5          |

## Quotes

Item 1.

- baseline: "The file name promises the engine. `AttemptCounter` is public and shared with `DecisionReferenceProvider`, so it
  is not an internal detail of the engine."
- codebase-design: "It is shared by the engine, `DecisionReferenceProvider` and the enhancer, yet a reader looking for it
  won't open a file called `DecisionCaptureEngine`."

Item 2.

- baseline: absent. Its finding 4 moves two mapping functions out of the publisher file and does not mention the text
  of the failed outcome.
- codebase-design: "`toEvent` derives `failureType` with `reason.substringBefore(':')`. That parses a string which
  `DecisionDraft.outcomeOf` builds as `"${simpleName}: ${message}"`."

Item 3.

- baseline: "`ConflictRetryExecutor` is a thread pool with its own shutdown logic and constants, and belongs to the retry
  feature."
- codebase-design: "**`ConflictRetryExecutor`** is a thread pool with a shutdown policy that exists only for the retry
  bus. It belongs in `retry/`."

Item 4.

- baseline: "The list is a public top-level `val` whose name does not match the file, and it is read elsewhere."
- codebase-design: "**`STATE_CHANGING_COMMANDS`** is a public registry that must be edited for every new command.
  `CommandOutcomes` is reflection over result shapes and never reads it."

Item 5.

- baseline: "`retry/ConflictRetry.kt` has a vague name and mixes three roles."
- codebase-design: "The file holds `ConflictRetryingCommandBus`, `conflictRetryPolicy`,
  `CONFLICT_RETRY_DECORATION_ORDER` and three helpers. None is called `ConflictRetry`, so finding the bus by name
  fails."

## Extra findings, listed and not scored

- baseline: the enhancer wires five unrelated concerns in one method; the publisher file holds the mapping to the
  contract event; the cause-chain walk and the conflict test are written four times.
- codebase-design: the enhancer wires four unrelated features; the publisher holds the mapping to the contract event
  and the Axon wiring; the rule "is this a DCB conflict" exists three times; the numbering of attempts is a retry
  concern housed in capture.

## Cost and tokens, from the JSON of each run

| Arm             | Model and effort | Cost in USD | Turns | Output tokens | Stop    |
| --------------- | ---------------- | ----------- | ----- | ------------- | ------- |
| baseline        | sonnet, high     | 0.1573      | 7     | 4,849         | success |
| codebase-design | sonnet, high     | 0.1820      | 7     | 6,409         | success |

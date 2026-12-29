---
phase: quick-261229-kng
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
  - docs/adr/0051-vendored-claude-code-settings-schema.md
  - docs/adr/0052-rejection-code-as-a-regular-class.md
  - docs/adr/0053-bounded-pull-of-the-qodana-image.md
  - config/json-schemas/claude-code-settings.properties
  - scripts/qodana.sh
  - .claude/skills/update-dependencies/SKILL.md
  - docs/tooling.md
  - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Rejection.kt
  - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
  - .planning/todos/completed/2026-12-20-split-adr-0018-by-decision-the-settings-schema-into-its-own.md
files_deleted:
  - .planning/todos/pending/2026-12-20-split-adr-0018-by-decision-the-settings-schema-into-its-own.md
autonomous: true
requirements: [DOC-03]

estimate:
  tokens: 35000
  raw_tokens: 70000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "ADR-0018 decides only the Qodana profile, the entry points, the Axon Framework plugin and what guards them; Gradle version freshness stays in it, because its outcome is a deviation of that profile"
    - "The pinned Claude Code settings schema, the class of RejectionCode and the bounded pull of the Qodana image each stand in a record whose title names the decision: ADR-0051, ADR-0052 and ADR-0053"
    - "Every passage of the old ADR-0018 stands word for word in one of the four records, except the 14 passages that the plan lists with their new wording"
    - "Every living citation of a moved decision names its new record, and every citation of a decision that stays is unchanged"
    - "A reader of ADR-0018 learns from its More Information where each moved decision went and why Gradle version freshness stayed"
    - "The Qodana launcher and the schema pin behave as before: only comment lines of them changed"
    - "The todo of 2026-12-20 on this split lies in .planning/todos/completed with its outcome, and unit F1 of the work plan is marked done"
  artifacts:
    - path: "docs/adr/0051-vendored-claude-code-settings-schema.md"
      provides: "The decision on the settings schema, with its options, reasons, confirmation and revisit triggers"
      contains: "# ADR-0051: The Claude Code settings schema is a vendored copy with a pinned checksum"
    - path: "docs/adr/0052-rejection-code-as-a-regular-class.md"
      provides: "The decision that RejectionCode is no value class, with its cause"
      contains: "# ADR-0052: `RejectionCode` is a regular class, not a value class"
    - path: "docs/adr/0053-bounded-pull-of-the-qodana-image.md"
      provides: "The decision on the time limit and the retry of the image pull, with its measurements"
      contains: "# ADR-0053: The Qodana launcher pulls its image with a time limit and one retry"
    - path: "docs/adr/0018-qodana-profile-and-axon-framework-plugin.md"
      provides: "The decisions that change with the profile, and the note on what moved"
      contains: "Updated on 2026-12-29 (quick task 261229-kng)"
    - path: ".planning/todos/completed/2026-12-20-split-adr-0018-by-decision-the-settings-schema-into-its-own.md"
      provides: "The closed todo"
      contains: "status: completed"
    - path: ".planning/quick/261229-kng-split-adr-0018-by-decision-with-the-sett/261229-kng-SUMMARY.md"
      provides: "The lasting table from each old section of ADR-0018 to its new place, with the passages that got new wording"
      contains: "Old section to new place"
  key_links:
    - from: "docs/adr/0018-qodana-profile-and-axon-framework-plugin.md"
      to: "docs/adr/0051-vendored-claude-code-settings-schema.md"
      via: "the note of 2026-12-29 in More Information, which links all three new records"
      pattern: "0051-vendored-claude-code-settings-schema\\.md"
    - from: "config/json-schemas/claude-code-settings.properties"
      to: "docs/adr/0051-vendored-claude-code-settings-schema.md"
      via: "the header comment of the pin"
      pattern: "ADR-0051"
    - from: "backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Rejection.kt"
      to: "docs/adr/0052-rejection-code-as-a-regular-class.md"
      via: "the KDoc of RejectionCode"
      pattern: "ADR-0052"
    - from: "scripts/qodana.sh"
      to: "docs/adr/0053-bounded-pull-of-the-qodana-image.md"
      via: "the header comment on the pull"
      pattern: "ADR-0053"
---

<objective>
ADR-0018 is titled for the Qodana profile and the Axon Framework plugin, but it also decides three things that change for
other reasons. Move each of them into a record that is named for it, point every living citation at the new record, and
close the todo of 2026-12-20.

Purpose: whoever looks for a decision finds it by the title of a record, and a change of one decision no longer edits a
record about another (questions 1, 2 and 4 of ADR-0029).

Output: ADR-0051, ADR-0052 and ADR-0053, a shorter ADR-0018, five files with new citations, the closed todo and the done
mark of unit F1.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
@docs/templates/adr.md
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@.claude/skills/verify-before-commit/SKILL.md

Every path is relative to the root of the checkout, and every command runs from there. Line numbers mean commit
6b1d05f8, the base of this branch.

The texts below were written into a scratch clone of 6b1d05f8 before this plan was finished, and the edits of all three
tasks were then carried out from this plan in a second clone. `checkAdrs`, `checkClaudeGovernanceSettings`,
`checkToolingInventory`, `checkQodanaConfiguration`, `checkUpstreamRecords`, `spotlessCheck`, `:contracts-kernel:check`,
both architecture suites, `scripts/test-qodana.sh` (76 cases), the searches, the comparison with the old text and the
lint steps typos, vale, link-cycles, link-anchors, editorconfig, reuse, shellcheck, latin-script, eol,
claude-md-citations and shell-tests-and-isolation passed there. Qodana, the coverage rules and the other lint steps did
not run.

## Where each decision goes

| Decision | Place | Reason |
|---|---|---|
| Pinned Claude Code settings schema | New ADR-0051 | The author decided it on 2026-12-20. It changes when Claude Code or SchemaStore changes |
| `RejectionCode` is not a value class | New ADR-0052 | It changes when Qodana or Kotlin treats value-class constructors differently. ADR-0022 decides which command input is valid, and a rejection code is output. ADR-0038 decides which framework annotations the contracts may carry, and this class carries none. Either would get a second purpose. The KDoc of the class links the record, so it stands next to its subject |
| Gradle version freshness | Stays in ADR-0018 | Its outcome is a deviation of the committed profile (`LatestMinorVersion` is off), which `checkQodanaConfiguration` pins with the others, and both revisit triggers lead back to the profile |
| Bounded image pull | New ADR-0053 | It changes with Docker, the registry and the size of the image, not with the profile. No record fits: ADR-0016 decides the Gradle downloads of the CI jobs and the old text sets itself apart from it, ADR-0008 our own images, ADR-0011 the compose stack |

## Old section to new place

| Lines of the old ADR-0018 | Content | New place |
|---|---|---|
| 1-137, 147-172, 175-252, 255-272 | Profile, entry points, plugin, guard, their consequences, confirmation and notes | Stay. The date, one sentence in the first bullet of The profile and the note of 2026-12-29 are new |
| 138-146 | `RejectionCode` is not a value class | ADR-0052, Context and Decision Outcome |
| 173-174 | Consequence: `RejectionCode` loses the inline representation | ADR-0052, Consequences |
| 253-254 | Note of 2026-12-19 on the update procedure of the settings schema | ADR-0051, More Information |
| 273-332 | Gradle version freshness | Stays, word for word, with its heading |
| 334-404 | Pinned Claude Code settings schema: problem, options, outcome, consequences, confirmation, revisit | ADR-0051, the section of the same name |
| 406-480 | Bounded image pull: problem, options, outcome, consequences, confirmation, revisit | ADR-0053, the section of the same name |

Fourteen passages do not stand word for word in a new record. Nothing of their content is lost. The last row is new text
without an old passage:

| Old passage | New wording |
|---|---|
| The three headings of the moved sections | The titles of the three records |
| "Amendment of 2026-12-06 (author decision):" and "Amendment of 2026-12-19, at the author's request (quick task 261219-bpa):" | Front matter and the first note of More Information in ADR-0051 and ADR-0053 |
| "The outcome and the guard:", twice | The heading Decision Outcome |
| "Confirmation: two runs of" and "Confirmation: eight cases of" | The heading Confirmation, then the same sentence |
| "`JsonSchemaCompliance` validates `.claude/settings.json` against a vendored, checksum-pinned copy" | The chosen option of ADR-0051 and the sentence after it |
| "The copy is `config/json-schemas/claude-code-settings.json`, byte for byte the SchemaStore file at commit" | The first bullet of ADR-0051. It names the first commit as history and the pin file as the place of the current one |
| "No `highestModifier` value can tell it from a private method" | The same sentence in ADR-0052, with "such a constructor" for "it" |
| "The launcher pulls the image before the analysis." and "The pull belongs to the launcher that local runs share, so this ADR owns it, while ADR-0016" | The chosen option of ADR-0053 and the last sentence of that paragraph |
| None: the old text gave the `RejectionCode` decision no confirmation of its own | The whole section Confirmation of ADR-0052. It says what the gate and two tests check, and that the gate does not prove that the class stays a regular one |

New in the records are otherwise only the sentences that a reader needs once a section stands alone: the first paragraph
of each context, the question, the note on the origin, and in ADR-0052 the options with their results (they come from the
summary of quick task 261126-pf1) and one revisit trigger, which follows from the reason of the decision and adds no
duty.

## Citations that stay as they are

They cite a decision that ADR-0018 keeps: `.github/CONTRIBUTING.md`, `qodana.yaml`, `renovate.json5`, `.qodana/`,
`scripts/governance/check-pr.sh` and its test, the configuration check in `build-logic`,
`courses.governance.gradle.kts`, `docs/upstream/0016-*.md`, ADR-0004, ADR-0035, ADR-0041, ADR-0046, ADR-0048, the Key
Decisions in `.planning/PROJECT.md`, and in `docs/tooling.md` and the update-dependencies skill every citation that Task
1 and Task 2 do not name. For these two files, the pin and the launcher, a gate of each task compares the lines that
still cite ADR-0018 with the lines that may, so a citation left behind fails it, and so does one that was moved by
mistake. The edits keep the line numbers of both files. The other pending todos cite nothing that moves. The pin check
of `scripts/qodana.sh` cites no ADR and stays where it is, because unit F2 moves it.

## Follow-up after the rename lane merges

This split makes no line of the files of the two other lanes untrue, so there is nothing to apply. Checked:
`.claude/CLAUDE.md` and `.planning/codebase/CONVENTIONS.md` (Qodana reports zero problems, ADR-0018),
`.planning/codebase/STACK.md`, `STRUCTURE.md` and `ARCHITECTURE.md`, `governance/governed-paths.txt` (it names the schema
without an ADR), ADR-0035, ADR-0041, the convention plugins and `scripts/lint.sh`.

Two lines there were untrue before this split: `build-logic/build.gradle.kts:47` cites ADR-0018 for a decision that moved
to ADR-0035 on 2026-12-16, and `.planning/codebase/CONVENTIONS.md:88-89` calls the value class `CourseName` a regular
class. The rename lane corrects both, so this branch leaves them alone.

## Review questions of ADR-0029

- One purpose: each new record holds one decision and has one reason to change.
- One owner: the reason why `RejectionCode` is no value class stood in the ADR and in the KDoc. ADR-0052 owns it now, and
  the KDoc cites it. The pin value stays in the pin file only.
- One-way links: ADR-0018 links the three records to say where the decisions went. ADR-0051 and ADR-0052 link ADR-0018 as
  a reason. The lint step link-cycles accepts this for records and passed in the clone.
- Name: each file name and title says the decision.

## Capability checks at planning time

- security: enforcement is on (ASVS level 1, block on high), so the plan has a threat model.
- api-coverage: the detector ran on the scope and answered `detected: false`. No external API is integrated.
- ai-integration and schema-gate: the change builds no AI system and touches no database schema or ORM file.
- assumption-delta: skipped by the tool (`phase_unresolved`), because a quick task has no phase section.
</context>

<texts>

Each block between its fences is the exact text. Take the three files out of this plan instead of typing them, for
example for ADR-0051, with PLAN as the path of this file:
`awk '/^````$/{p=0} p; /^````markdown adr-0051$/{p=1}' "$PLAN" >docs/adr/0051-vendored-claude-code-settings-schema.md`

### ADR-0051: docs/adr/0051-vendored-claude-code-settings-schema.md

````markdown adr-0051
---
status: "accepted"
date: "2026-12-29"
decision-makers: ["repository author (amendment of ADR-0018 of 2026-12-06)"]
---

# ADR-0051: The Claude Code settings schema is a vendored copy with a pinned checksum

## Context and Problem Statement

`.claude/settings.json` holds the project settings of Claude Code, the governance hooks among them. The Qodana gate
([ADR-0018](0018-qodana-profile-and-axon-framework-plugin.md)) checks the file with the inspection
`JsonSchemaCompliance`, against the JSON schema that its `$schema` names, and so does IntelliJ IDEA.

The `$schema` of `.claude/settings.json` was the unpinned SchemaStore URL
`https://json.schemastore.org/claude-code-settings.json`. On 2026-11-30, CI run 46366645538 on `main` failed with eight
`JsonSchemaCompliance` problems on the two governance hooks, while the file and the image digest were unchanged.
SchemaStore had added `onFailure` to command hooks on 2026-11-28 (commit 95063e32), so the schema that the URL served
evidently still lacked the field. With `failThreshold: 0`, every Claude Code field that ships before SchemaStore catches
up breaks the gate again, and the failure comes from a document that this repository does not control.

The question is where the gate and the IDE take the schema from, so that a change outside the repository cannot fail the
gate.

## Considered Options

- A vendored copy of the schema, checked against a pinned checksum. Chosen.
- Excluding `JsonSchemaCompliance` for the file. Rejected: the gate and the IDE would lose the validation of a file that
  carries the governance hooks, and an exclusion hides a check that has no other owner.
- Accepting a re-run as a known flake. Rejected: a required gate would depend on an external document that changes
  without notice.

## Decision Outcome

Chosen option: "a vendored copy of the schema, checked against a pinned checksum", because the gate then no longer
depends on a document that changes without notice, and the file keeps its validation. `JsonSchemaCompliance` validates
`.claude/settings.json` against that copy, and no remote schema is read for that file.

- The copy is `config/json-schemas/claude-code-settings.json`, byte for byte the SchemaStore file at one commit. Its pin
  `config/json-schemas/claude-code-settings.properties` records the source URL with the full commit and the SHA-256. The
  first copy was the file at commit `5e3e9063eb6dc7aec2bbe2cbbf851533610af7b7`, which was older than the seven-day
  cooldown that Renovate applies.
- The `$schema` of `.claude/settings.json` is the relative path `../config/json-schemas/claude-code-settings.json`.
  IntelliJ IDEA 2026.3 ranks a user mapping first, then the `$schema` property, then the built-in providers, and resolves
  a `$schema` that is not an absolute URL against the file. The IDE therefore needs no configuration, and the Qodana
  image uses the same mechanism as the IDE. Two runs of the committed result proved it (see the confirmation).
- Claude Code declares `$schema` in its settings reader as an optional string, with the same factory as `apiKeyHelper`,
  and the binary of the tested release 2.1.337 contains no reference to the schema URL. So it accepts the relative value
  and never writes the URL back. A settings file that Claude Code rejects would switch off the governance hooks and ask
  rules, which is why the evidence was collected before the change.
- `scripts/qodana.sh` refuses to start Docker when the copy's SHA-256 differs from the pin, when the pin's source is not a
  SchemaStore raw URL at a full commit, when the copy or the pin is a symbolic link, when a pin key is missing or
  repeated, or when `.claude/settings.json` names any other `$schema`. `scripts/test-qodana.sh` proves each refusal and
  the intact case without Docker or the network.
- Spotless, editorconfig-checker and typos skip exactly that one file, and a functional test proves that Spotless leaves
  the copy unchanged while a sibling JSON file is still formatted. REUSE resolves the copy to Apache-2.0 with the
  SchemaStore copyright, and `NOTICE` carries the attribution that section 4(d) of that licence asks for.
- `config/json-schemas/**` is a governed path with exactly one ask rule, so a change to the copy needs the
  `governance-approved` label.
- No Renovate manager tracks the copy. The `git-refs` data source follows the head of a branch, so it would propose every
  SchemaStore commit, no data source follows the last commit that touched one file, and re-copying a file needs
  post-upgrade commands that the repository does not use. The update procedure of the update-dependencies skill replaces
  a manager.

### Consequences

- Good, because the gate is deterministic: it validates against the same bytes on every run.
- Good, because the IDE and the gate agree, with no mapping to set up.
- Good, because drift is visible and governed: a changed copy fails the launcher before Docker starts.
- Bad, because the copy lags new Claude Code settings until someone updates it. Until then the gate reports a field that
  Claude Code accepts, and the fix is the update procedure, never an exclusion.
- Bad, because updates are manual.

### Confirmation

Two runs of `scripts/qodana.sh` on exports of the commit that introduced the copy (`f4bd16b`) prove it. In run A, the
copy lacked `onFailure` in the command-hook branch. The run exited with 255 and reported eight problems, all
`JsonSchemaCompliance` in `.claude/settings.json`, which is the 2026-11-30 failure reproduced. The remote schema has the
field, so only the copy can produce those findings. In run B, the copy allowed an extra hook property that the remote
schema forbids, and the settings file used it. The run exited with 0 and reported no problem, and its effective profile
enables `JsonSchemaCompliance`, so the remote schema was not applied. The shell test, the functional test and the Qodana
run on the final committed result of this change (0 problems) complete the confirmation.

## More Information

- This decision was first recorded as an amendment of ADR-0018 on 2026-12-06 (quick task 261206-nzv). Quick task
  261229-kng moved it here on 2026-12-29, because it changes with the schema and not with the Qodana profile (ADR-0029,
  rule 1). This ADR supersedes that part of ADR-0018. No decision changed.
- Updated on 2026-12-19 (quick task 261219-p72): no decision changed. The update procedure of the settings schema moved
  from the tooling page into the update-dependencies skill (ADR-0048), and the page keeps a start line for people.

Revisit:

- when Claude Code publishes its own schema or SchemaStore versions the file;
- when the year.minor of the Qodana image changes: repeat the run A and run B check, because the precedence of the schema
  sources could change;
- when Renovate gains a data source that follows one file of a repository;
- when Claude Code's `$schema` becomes stricter than an optional string.
````

### ADR-0052: docs/adr/0052-rejection-code-as-a-regular-class.md

````markdown adr-0052
---
status: "accepted"
date: "2026-12-29"
decision-makers: ["repository author (decision of 2026-11-26, first recorded in ADR-0018)"]
---

# ADR-0052: `RejectionCode` is a regular class, not a value class

## Context and Problem Statement

A command that breaks a business rule answers with a rejection. The result type of every command has one case for it,
`Rejected(code)`, and the code is a `RejectionCode`, such as `course-full` (D-17). `RejectionCode` holds one string and
checks its format. It was a Kotlin value class, as the other one-value types of the contracts are.

On 2026-11-26 the Qodana gate reported two of these constructors, `RegisterStudentResult.Rejected(code)` and
`UnsubscribeResult.Rejected(code)` (`UnsubscribeStudentResult` today), as `SameParameterValue`: every call in the
project passed the same code. That says nothing about a public contract, so the inspection profile limits this
inspection to private methods, with `highestModifier` set to `PRIVATE`
([ADR-0018](0018-qodana-profile-and-axon-framework-plugin.md#the-profile)).

Even with `PRIVATE`, the two `Rejected(code)` constructors stayed reported. A probe with the same shape but an `Int`
parameter was not reported, so the cause is the parameter type: Kotlin compiles every constructor that takes a value
class to a private constructor with a mangled signature, and Qodana's reference graph sees that as a private method.

The question is how the gate reaches zero findings while every command keeps the same result shape.

## Considered Options

- Another value of `highestModifier` in the profile. Every value was tried, and the two findings stayed.
- A suppression or a baseline. Rejected by D-27.
- `RejectionCode` as a regular immutable class (chosen).

## Decision Outcome

Chosen option: "`RejectionCode` as a regular immutable class", because the parameter type is the cause. No
`highestModifier` value can tell such a constructor from a private method that is meant to be reported. The author
decided that `RejectionCode` becomes a regular immutable class (equality by value, `toString()` returns the value, the
same format rule and JSON form), which keeps the shared result shape of D-17 and the public API.

### Consequences

- Good, because the gate reports zero findings with no suppression and no baseline, and the profile stays strict for
  private methods.
- Bad, because `RejectionCode` loses the inline representation of a value class; it is a small immutable class used in a
  handful of result types.

### Confirmation

The Qodana gate reports zero problems with `RejectionCode` as a regular class. It does not prove that the class stays
one: `SameParameterValue` reports a constructor only while every call passes the same code, so a return to a value class
can leave the gate green. `KernelContractTest` pins the format rule, the equality by value and the text form, and
`JsonRoundTripTest` the JSON form.

## More Information

- This decision was first recorded in ADR-0018 on 2026-11-26 (quick task 261126-pf1). Quick task 261229-kng moved it
  here on 2026-12-29, because it decides a type of the contracts and not the profile (ADR-0029, rule 1). This ADR
  supersedes that part of ADR-0018. No decision changed.
- Revisit when Qodana judges a constructor that takes a value class by its Kotlin visibility, because the reason of this
  decision is gone then.
````

### ADR-0053: docs/adr/0053-bounded-pull-of-the-qodana-image.md

````markdown adr-0053
---
status: "accepted"
date: "2026-12-29"
decision-makers: ["repository author (amendment of ADR-0018 of 2026-12-19)"]
---

# ADR-0053: The Qodana launcher pulls its image with a time limit and one retry

## Context and Problem Statement

`scripts/qodana.sh` runs the Qodana gate, in CI and on a workstation alike, in the container image that `qodana.yaml`
pins.

`docker run` pulled the missing image on its own, and nothing bounded that pull short of the 60-minute timeout of the
`qodana` job. On 2026-12-19, attempt 1 of the Qodana job of run 50421535917 (pull request 209) spent its `Run Qodana`
step, 00:55:55 to 01:12:37 UTC, mostly in that pull and was cancelled after about 17 minutes. The rerun pulled the same
digest in 17 seconds, and run 50415107867 on `main` had pulled it in 18 seconds, 50 minutes before. A stalled download
is a fault of the registry that a second try removes, yet it cost the author most of an hour, and a lasting stall would
have ended as the job timeout, with no message that says what happened.

The question is who bounds the pull, and what happens when it stalls.

## Considered Options

- A step of the `qodana` job that pulls first, in a tested script. Rejected: it reads the `linter:` value a second time,
  and that value comes from pull request content, which the launcher already validates before Docker starts. Local runs,
  the post-merge gate of the GSD workflow among them, would also keep the unbounded pull.
- Rerunning the whole step on failure. Rejected: a stall is no failure exit, and a rerun repeats the analysis, which is
  why the `qodana` job already takes no step retry.
- A shorter timeout of the job. Rejected: it turns a stall into a failure and never into a retry.
- Relying on the download retries of Docker. Rejected: they did not end the stall of the incident.
- The launcher pulls the image before the analysis (chosen).

## Decision Outcome

Chosen option: "the launcher pulls the image before the analysis", because the pull belongs to the launcher that local
runs share. `scripts/qodana.sh` pulls the pinned image itself, with a time limit for each attempt and one retry, and the
analysis never starts a pull of its own. ADR-0016 decides the Gradle downloads of the CI jobs.

- The launcher pulls only when the engine does not hold the image, so a local run with the image works offline and sends
  no registry request, as the implicit pull of `docker run` did. A GitHub runner starts with no images, so CI always
  pulls.
- Each attempt runs `timeout --foreground <seconds> docker pull <reference>`. GNU `timeout` on the runner and the
  `timeout` of macOS take the same option and end with status 124 when the limit ends the command. `--foreground` signals
  the command directly and keeps it in the process group of the terminal, so Ctrl-C still reaches the pull, and the
  launcher starts no background process that could outlive it. A host without `timeout` is refused next to the check for
  Docker.
- The default limit is 300 seconds for one attempt, and `QODANA_PULL_TIMEOUT_SECONDS` sets another one. Basis: the
  healthy pulls took 17 and 18 seconds on a runner, the compressed layers of the pinned digest total 1,006,203,610 bytes
  for linux/amd64 and 1,002,128,112 for linux/arm64, and the image is 2,795,465,617 bytes on disk. So 300 seconds is
  more than 15 times a healthy runner pull, and the download alone fits it at about 27 Mbit/s (8 x 1,006,203,610 bits in
  300 seconds). A slower connection raises the variable, which the failure message names.
- A failed or timed-out attempt is followed at once by a second one, never by a third. A malformed or zero variable ends
  the launcher with status 2 before any work, and a message that names the variable and not its value. When both attempts
  fail, the launcher ends with status 1 and a message that names the reference and says that two attempts failed.
- The analysis runs with `--pull never`, so the bounded pull is the only pull.
- A successful pull prints one line with the elapsed seconds, so a CI log shows the pull time at a glance. A run whose
  image is present prints nothing about it.
- The reference comes from `qodana.yaml` only, through the `linter` value that the launcher validates already, so the
  pull, the presence check and the run use the same validated string. `qodana.yaml` and the workflow are unchanged.

### Consequences

- Good, because a stalled pull costs one time limit before the retry, and a lasting outage ends after two limits with a
  message instead of the job timeout.
- Good, because local runs share the bound, and a local run with the image still works offline.
- Good, because every CI log shows the pull time.
- Bad, because a first local pull on a connection slower than about 27 Mbit/s needs the variable.
- Bad, because `timeout` is a new prerequisite of the host that runs the launcher.
- Bad, because a CI run still pulls the image every time, since a runner starts without images.
- Bad, because an outage costs up to two time limits before the failure shows.

### Confirmation

Eight cases of `scripts/test-qodana.sh` run the launcher under `env -i` with a fake `docker` and the real `timeout`.
They prove that a present image is not pulled, that a first pull succeeds, that a stalled and a failed first pull are
followed by exactly one more, that two failed and two stalled pulls end with status 1 before any analysis, with the
stall cases far below the 30 seconds that the fake sleeps, and that a malformed and a zero variable end with status 2
before the fake is called. Every case that reaches the analysis checks `--pull never` and the reference. On the real
engine (Docker 29.10 on colima), with the local image removed, a run with a limit of 1 s ended after two attempts that
the limit cut, with status 1, the final message and no analysis, and the image was still absent. A run with the default
then pulled the image in 173 s of its 300 s limit, found it with `--pull never`, and the gate exited 0 with 0 problems
on the committed HEAD `1b7b2173`.

## More Information

- This decision was first recorded as an amendment of ADR-0018 on 2026-12-19, at the author's request (quick task
  261219-bpa). Quick task 261229-kng moved it here on 2026-12-29, because it changes with the download of the image and
  not with the Qodana profile (ADR-0029, rule 1). This ADR supersedes that part of ADR-0018. No decision changed.

Revisit:

- when Docker gains a time limit for a pull of its own;
- when the healthy pull time on a runner, or the compressed size of the image, changes by an order of magnitude;
- when the image moves to another registry, or a mirror serves it;
- when the year.minor of the image changes and the image grows.
````

### ADR-0018: the end of the first bullet of The profile

It replaces the line "for this code base `PRIVATE` is the same scope.":

````markdown adr-0018-profile
  for this code base `PRIVATE` is the same scope. The two `Rejected(code)` constructors named above stayed
  reported even so. [ADR-0052](0052-rejection-code-as-a-regular-class.md) gives the cause and the fix.
````

### ADR-0018: the new note in More Information

It follows the note "Updated on 2026-12-26 (quick task 261226-isz)" and stands before the paragraph "Amendment of
2026-11-28 (author decision)", with one empty line between:

````markdown adr-0018-note
- Updated on 2026-12-29 (quick task 261229-kng): no decision changed. Three decisions that this ADR also held moved to
  records of their own, because they do not change with the profile, the entry points or the plugin (ADR-0029, rule 1).
  Each new record supersedes its part of this ADR:
  - the pinned Claude Code settings schema, the amendment of 2026-12-06, to
    [ADR-0051](0051-vendored-claude-code-settings-schema.md);
  - the class of `RejectionCode`, decided on 2026-11-26, to [ADR-0052](0052-rejection-code-as-a-regular-class.md);
  - the bounded pull of the image, the amendment of 2026-12-19, to
    [ADR-0053](0053-bounded-pull-of-the-qodana-image.md).

  The section Gradle version freshness stays, because its decision is a deviation of the profile, and both of its revisit
  triggers lead back to the profile.
````

### Rejection.kt: the second paragraph of the KDoc of `RejectionCode`

It replaces the paragraph that begins "It is a regular immutable class, not a value class, on purpose.":

````text rejection-kdoc
 * It is a regular immutable class, not a value class, because the Qodana gate reported the public `Rejected(code)`
 * constructors of the command results while it was one (ADR-0052). Equality is by [value], and [toString] returns
 * [value], which the JSON form depends on.
````

### The update-dependencies skill: lines 160 to 162

````markdown skill-year-minor
3. List the ADR passages that a new year.minor triggers with `git grep -n 'year.minor' -- docs/adr` (ADR-0018,
   ADR-0035, ADR-0051 and ADR-0053 hold them today). Read each hit with its neighbours, carry out the check it names and
   report the results to the author.
````

### scripts/qodana.sh: lines 26 and 27

Two lines stay two lines, because the todos of unit F2 cite line numbers below them:

````text qodana-comment
# analysis then runs with `--pull never`. The bound needs `timeout` on the PATH.
# ADR-0053 gives the reasons.
````

### The outcome of the todo

````markdown todo-outcome
## Outcome

Closed in quick task 261229-kng on 2026-12-29.

- The pinned Claude Code settings schema is ADR-0051.
- The `RejectionCode` decision is ADR-0052, a record of its own. ADR-0022 decides which command input is valid and
  ADR-0038 which framework annotations the contracts carry, so neither changes for the same reason.
- The bounded image pull is ADR-0053, because it changes with Docker, the registry and the image size.
- Gradle version freshness stays in ADR-0018, because its outcome is a deviation of the Qodana profile.
- No decision changed. A comparison with the old text found every passage in the four records, except the 14 that the
  plan of the quick task lists with their new wording.
````

### Unit F1 of the work plan

It replaces the paragraph of unit F1, lines 415 to 418 of `.planning/notes/2026-12-20-full-work-plan-to-phase-4.md`:

````markdown unit-f1
**F1. Quick: Split ADR-0018 by decision, the settings schema into its own record** — done on 2026-12-29: quick task
261229-kng

- New ADR(s), `RejectionCode` decision next to ADR-0022/0038, citations in `scripts/qodana.sh`, `update-dependencies`,
  `config/json-schemas/claude-code-settings.properties`.
- Depends on E13 (qodana.sh). Size L. Label (qodana.sh, config/json-schemas). ~0.9M.
````

### The comparison with the old text

It reads the old ADR-0018 from commit 6b1d05f8 and exits with 0 when every passage stands word for word in one of the
four records or begins like one of the 14 listed ones. Otherwise it names each lost passage and exits with 1. Task 2 runs
it from this plan.

````python fidelity-check
# fidelity: start
import re, subprocess, sys

ADR = "docs/adr/"
OLD = ADR + "0018-qodana-profile-and-axon-framework-plugin.md"
NEW = [
    OLD,
    ADR + "0051-vendored-claude-code-settings-schema.md",
    ADR + "0052-rejection-code-as-a-regular-class.md",
    ADR + "0053-bounded-pull-of-the-qodana-image.md",
]
# The start of each passage of the old text that has no literal copy in the new records.
CHANGED = [
    "### `RejectionCode` is not a value class",
    "### Pinned Claude Code settings schema",
    "### Bounded image pull",
    "No `highestModifier` value can tell it from",
    "Amendment of 2026-12-06 (author decision):",
    "`JsonSchemaCompliance` validates `.claude/settings.json` against a vendored",
    "The outcome and the guard:",
    "The copy is `config/json-schemas/claude-code-settings.json`, byte for byte",
    "Confirmation: two runs of",
    "Amendment of 2026-12-19, at the author's request",
    "The launcher pulls the image before the analysis.",
    "The pull belongs to the launcher that local runs share",
    "The outcome and the guard:",
    "Confirmation: eight cases of",
]

def flat(text):
    return re.sub(r"\s+", " ", re.sub(r"(?m)^\s*- ", "", text)).strip()

old = subprocess.run(["git", "show", "6b1d05f8:" + OLD], capture_output=True, text=True, check=True).stdout
new = "\n".join(open(path, encoding="utf-8").read() for path in NEW)
new_flat, new_lines = flat(new), set(new.splitlines())
body = old.split("---\n", 2)[2]
passages = [line for line in body.splitlines() if re.match(r"#+ ", line) and line not in new_lines]
for block in re.split(r"\n\s*\n|\n(?=\s*- )", re.sub(r"(?m)^#+ .*$", "\n\n", body)):
    passages += [s for s in re.split(r"(?<=[.:;]) (?=[A-Z`*\[0-9])", flat(block)) if s not in new_flat]
rest = list(CHANGED)
lost = []
for passage in passages:
    start = next((c for c in rest if passage.startswith(c)), None)
    rest.remove(start) if start else lost.append(passage)
for passage in lost:
    print("lost or changed:", passage, file=sys.stderr)
print("fidelity: failed" if lost else "fidelity: ok")
sys.exit(1 if lost else 0)
# fidelity: end
````

</texts>

<tasks>

<task type="tracer">
  <name>Task 1: The settings schema has its own record, and every citation of it leads there</name>
  <files>docs/adr/0051-vendored-claude-code-settings-schema.md, docs/adr/0018-qodana-profile-and-axon-framework-plugin.md, config/json-schemas/claude-code-settings.properties, .claude/skills/update-dependencies/SKILL.md, docs/tooling.md</files>
  <read_first>docs/adr/0018-qodana-profile-and-axon-framework-plugin.md lines 226-260 and 330-480; docs/tooling.md lines 245-262; .claude/skills/update-dependencies/SKILL.md lines 250-262 and 350-367; the first ten lines of config/json-schemas/claude-code-settings.properties</read_first>
  <action>
    Create ADR-0051 from its text block. In ADR-0018 set the date of the front matter to 2026-12-29, remove the section
    Pinned Claude Code settings schema (lines 334 to 404 and the empty line after it) and remove the note of 2026-12-19
    of quick task 261219-p72 (lines 253 and 254). Leave the section Gradle version freshness and the section on the image
    pull as they are.

    Move the citations of this decision:
    In `config/json-schemas/claude-code-settings.properties` line 3, the ADR number in parentheses becomes ADR-0051. This
    path is governed: use the Edit tool, and when the prompt is declined, stop and report. Change nothing else in the
    file, neither `source` nor `sha256`.
    In `docs/tooling.md` line 251 the link becomes ADR-0051 with the target `adr/0051-vendored-claude-code-settings-schema.md`
    and no anchor; in lines 256 and 258 the number becomes ADR-0051.
    In the update-dependencies skill, line 254 says "and in ADR-0051 for the settings schema." without naming a section;
    in lines 356 and 367 the number becomes ADR-0051. Do not touch the front matter of the skill, because its
    description is generated into `.claude/CLAUDE.md`, a file of another lane.

    Run the verify commands on the content you commit, then commit as
    `docs(adr): give the Claude Code settings schema a record of its own`.
  </action>
  <verify>
    <automated>mise x -- ./gradlew checkAdrs checkClaudeGovernanceSettings checkToolingInventory spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain</automated>
    <automated>mise x -- bash scripts/test-qodana.sh</automated>
    <automated>mise x -- scripts/lint.sh link-anchors link-cycles vale typos editorconfig claude-md-citations</automated>
    <automated>git grep -nE 'pinned-claude-code-settings-schema|Pinned Claude Code settings schema' -- . ':!.planning'; test $? -eq 1 # matching lines [HEAD=3 EXPECT==0]</automated>
    <automated>files=$(git grep -l 'ADR-0051' -- config/json-schemas docs/tooling.md .claude/skills) && test "$(wc -l <<<"$files")" -eq 3 # files [HEAD=0 EXPECT==3]</automated>
    <automated>lines=$(git grep -nE 'ADR-0018|0018-qodana' -- .claude/skills/update-dependencies/SKILL.md config/json-schemas docs/tooling.md) && test "$(cut -d: -f2 <<<"$lines" | xargs)" = '130 142 145 153 159 160 69 71 234 238 248 263 271 276 303 934' # lines that still cite ADR-0018, the skill first, then the page [HEAD=23 EXPECT==16]</automated>
  </verify>
  <done>ADR-0051 exists and passes checkAdrs. ADR-0018 no longer holds the section or its note. The pin, the tooling page
  and the skill lead to ADR-0051, the launcher still accepts the pin (test-qodana passes), and every link resolves.</done>
</task>

<task type="auto">
  <name>Task 2: The RejectionCode decision and the image pull have their own records, and ADR-0018 says what moved</name>
  <files>docs/adr/0052-rejection-code-as-a-regular-class.md, docs/adr/0053-bounded-pull-of-the-qodana-image.md, docs/adr/0018-qodana-profile-and-axon-framework-plugin.md, backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Rejection.kt, scripts/qodana.sh, .claude/skills/update-dependencies/SKILL.md, docs/tooling.md</files>
  <read_first>docs/adr/0018-qodana-profile-and-axon-framework-plugin.md lines 48-70 and 130-176; Rejection.kt lines 14-32; scripts/qodana.sh lines 18-30; docs/tooling.md lines 298-306; .claude/skills/update-dependencies/SKILL.md lines 157-164</read_first>
  <action>
    Create ADR-0052 and ADR-0053 from their text blocks. In ADR-0018 remove the section on the class of `RejectionCode`
    (lines 138 to 146), the consequence on its inline representation (lines 173 and 174) and the section on the image pull
    to the end of the file, so that the file ends with the last revisit line of Gradle version freshness. Then put in the
    two text blocks for ADR-0018: the end of the first bullet of The profile, and the note of 2026-12-29.

    Move the citations of the two decisions:
    In `Rejection.kt` replace the second KDoc paragraph of `RejectionCode` with its text block, so that ADR-0052 is the
    one owner of the reason. Change no code.
    In `scripts/qodana.sh` replace lines 26 and 27 with their text block. This path is governed: use the Edit tool, and
    when the prompt is declined, stop and report. Leave the pin check and its comments alone, they belong to unit F2.
    In `docs/tooling.md` line 303 the link becomes ADR-0053 with the target `adr/0053-bounded-pull-of-the-qodana-image.md`
    and no anchor.
    In the update-dependencies skill, step 3 of the Qodana image section lists the records that hold a year.minor
    trigger: replace lines 160 to 162 with their text block, which names the two new records too.

    Run the verify commands on the content you commit, then commit as
    `docs(adr): give the RejectionCode class and the Qodana image pull records of their own`. The coverage command runs
    every suite and needs Docker; give it a timeout of 1800000 ms.
  </action>
  <verify>
    <automated>check=$(sed -n '/^# fidelity: start$/,/^# fidelity: end$/p' .planning/quick/261229-kng-split-adr-0018-by-decision-with-the-sett/261229-kng-PLAN.md) && test -n "$check" && python3 -I -c "$check"</automated>
    <automated>mise x -- ./gradlew :contracts-kernel:check :architecture-rules:architectureTest :code-rules:architectureTest checkAdrs checkToolingInventory checkQodanaConfiguration spotlessCheck --console=plain</automated>
    <automated>mise x -- ./gradlew :koverVerify :checkCoverageTiers --console=plain</automated>
    <automated>mise x -- bash scripts/test-qodana.sh</automated>
    <automated>git grep -nE 'pinned-claude-code-settings-schema|bounded-image-pull|Pinned Claude Code settings schema|Bounded image pull' -- . ':!.planning'; test $? -eq 1 # matching lines [HEAD=6 EXPECT==0]</automated>
    <automated>files=$(git grep -lE 'ADR-005[123]' -- . ':!docs/adr' ':!.planning') && test "$(wc -l <<<"$files")" -eq 5 # files [HEAD=0 EXPECT==5]</automated>
    <automated>lines=$(git grep -nE 'ADR-0018|0018-qodana' -- .claude/skills/update-dependencies/SKILL.md config/json-schemas docs/tooling.md scripts/qodana.sh) && test "$(cut -d: -f2 <<<"$lines" | xargs)" = '130 142 145 153 159 160 69 71 234 238 248 263 271 276 934' # lines that still cite ADR-0018, the skill first, then the page [HEAD=24 EXPECT==15]</automated>
    <automated>grep -qF 'ADR-0035, ADR-0051 and ADR-0053 hold them today)' .claude/skills/update-dependencies/SKILL.md # lines [HEAD=0 EXPECT==1]</automated>
    <automated>changes=$(git diff -U0 6b1d05f8 -- scripts/qodana.sh config/json-schemas) && test -n "$changes" && ! grep -E '^[-+]([^-+#]|$)' <<<"$changes" # lines of the diff [HEAD=0 EXPECT>0], and none of them outside a comment</automated>
  </verify>
  <done>ADR-0052 and ADR-0053 exist and pass checkAdrs. ADR-0018 holds the profile, the entry points, the plugin, their
  guard and Gradle version freshness, and its note says where the rest went. The comparison with the old text reports no
  lost passage. In the launcher and the pin only comment lines differ from 6b1d05f8.</done>
</task>

<task type="auto">
  <name>Task 3: The todo is closed, unit F1 is marked done, and the gates pass on the committed tree</name>
  <files>.planning/todos/completed/2026-12-20-split-adr-0018-by-decision-the-settings-schema-into-its-own.md, .planning/notes/2026-12-20-full-work-plan-to-phase-4.md</files>
  <read_first>.planning/notes/2026-12-20-full-work-plan-to-phase-4.md lines 403-426; the pending todo of this split</read_first>
  <action>
    Close the todo with the GSD verb from the root of the checkout:
    `node /Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/bin/gsd-tools.cjs query todo complete 2026-12-20-split-adr-0018-by-decision-the-settings-schema-into-its-own.md`.
    The verb moves the file and writes `completed` and `status`; do neither by hand. Append the text block of the outcome
    to the moved file. In the work plan note replace the paragraph of unit F1 with its text block and change nothing else.
    When the verb wrote another date than 2026-12-29, use that date in both texts. The verb stages nothing, so stage the
    deleted and the new path of the todo. The line of the todo in `.planning/STATE.md` belongs to the orchestrator.

    Commit as `docs(planning): close the todo on the split of ADR-0018`. Then run Qodana once and the full lint on the
    clean committed tree, each with a timeout of 1800000 ms or as section 4 of `verify-before-commit` says. Exit 0 of
    Qodana means zero problems. Two other lanes use this machine, so Qodana gets the work directory that the command
    names; delete that directory when the run has passed. Fix a finding at its cause, commit and repeat the command. Push
    nothing: the orchestrator ships the branch, and the pull request needs the author's `governance-approved` label for
    the two governed files.
  </action>
  <verify>
    <automated>grep -q '^status: completed$' .planning/todos/completed/2026-12-20-split-adr-0018-by-decision-the-settings-schema-into-its-own.md && grep -q '^## Outcome$' .planning/todos/completed/2026-12-20-split-adr-0018-by-decision-the-settings-schema-into-its-own.md && test ! -e .planning/todos/pending/2026-12-20-split-adr-0018-by-decision-the-settings-schema-into-its-own.md</automated>
    <automated>files=$(git diff --no-renames --name-only 6b1d05f8 HEAD -- . ':!.planning/quick' ':!.planning/STATE.md') && test "$(wc -l <<<"$files")" -eq 12 # changed files, before origin/main is merged into the branch [HEAD=0 EXPECT==12]</automated>
    <automated>QODANA_WORK_DIR="$HOME/.cache/axon5-dcb-courses/qodana-kng" scripts/qodana.sh</automated>
    <automated>mise x -- scripts/lint.sh</automated>
  </verify>
  <done>The todo lies in completed with its outcome, and unit F1 has the done mark in the form of the other units. The
  branch changes exactly the files of this plan. Qodana reports zero problems and the whole lint passes on the committed
  tree.</done>
</task>

</tasks>

<threat_model>
Security: ASVS level 1, blocking threshold high.

## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| pull request content -> Qodana launcher | The launcher checks the pin, the schema copy and the image reference before Docker starts |
| settings schema -> `.claude/settings.json` | The gate validates the file that holds the governance hooks against the pinned copy |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261229-kng-01 | Tampering | An edit of `scripts/qodana.sh` or of the schema pin weakens a refusal of the launcher | high | mitigate | Only comment lines change, which a gate of Task 2 checks against 6b1d05f8; `scripts/test-qodana.sh` proves each refusal in Tasks 1 and 2; both paths are governed, so Claude Code asks and the pull request needs the label |
| T-261229-kng-02 | Repudiation | The reason, the confirmation or a revisit trigger of a guard gets lost in the move, and a later change removes the guard | medium | mitigate | The comparison of Task 2 reads the old text from git and names every passage that is in no record and not on the list |
| T-261229-kng-03 | Repudiation | A comment, the skill or a page leads to a section that is gone | low | mitigate | The lint step link-anchors, the searches of Tasks 1 and 2 for the old headings and anchors, and their gates on the lines that still cite ADR-0018 |
| T-261229-kng-SC | Tampering | npm/pip/cargo installs | low | accept | The plan installs nothing |
</threat_model>

<verification>
- The comparison with the old ADR-0018 finds every passage or its listed new wording (Task 2).
- `checkAdrs`, `checkClaudeGovernanceSettings`, `checkToolingInventory` and `checkQodanaConfiguration` pass (Tasks 1 and 2).
- `scripts/test-qodana.sh` passes after each edit near the launcher and the pin (Tasks 1 and 2).
- `:contracts-kernel:check`, both architecture suites and the coverage rules pass, because a Kotlin source changed (Task 2).
- One Qodana run reports zero problems, and `scripts/lint.sh` passes every step on the committed tree (Task 3).
- No search finds the heading or the anchor of a moved section outside `.planning` (Task 2).
- In the skill, the tooling page, the pin and the launcher only the citations of decisions that stay name ADR-0018
  (Tasks 1 and 2).
</verification>

<success_criteria>
- From the title of a record a reader finds each of the four decisions.
- ADR-0018 changes only when the Qodana profile, the entry points, the plugin or their guard changes.
- No decision, reason, confirmation or revisit trigger is lost or means something else.
- Every living citation leads to the record that holds the decision, and no file of another lane changed.
- The todo is completed, and unit F2 can start from line numbers that still hold.
</success_criteria>

<output>
Create `.planning/quick/261229-kng-split-adr-0018-by-decision-with-the-sett/261229-kng-SUMMARY.md` when done. It has a
section "Old section to new place" with both tables of that section of this plan, corrected where the work differed from
them, so that the record of the move does not depend on the plan. It also holds the result of each verify command with
the commit it ran on, the governed paths that were edited, and every deviation from this plan. The orchestrator commits
it.
</output>

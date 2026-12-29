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
- The `settings-schema` step of `scripts/lint.sh` fails when the copy's SHA-256 differs from the pin, when the pin's
  source is not a SchemaStore raw URL at a full commit, when the copy, the pin or `.claude/settings.json` is missing or
  a symbolic link, when a pin key is missing or repeated, or when `.claude/settings.json` names any other `$schema`.
  `scripts/lint/test-settings-schema.sh` proves each of these and the intact case.
- `scripts/qodana.sh` runs the same check on the tree it analyses and refuses to start Docker when the check fails, so
  no analysis reads a schema that differs from the pinned one. `scripts/test-qodana.sh` proves it without Docker or the
  network.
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
- Good, because drift is visible and governed: a changed copy fails the Lint job, a local lint run, and the launcher
  before Docker starts.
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
run on the final commit of the change that introduced the copy (0 problems) complete the confirmation.

## More Information

- This decision was first recorded as an amendment of ADR-0018 on 2026-12-06 (quick task 261206-nzv). Quick task
  261229-kng moved it here on 2026-12-29, because it changes with the schema and not with the Qodana profile (ADR-0029,
  rule 1). This ADR supersedes that part of ADR-0018. No decision changed.
- Updated on 2026-12-19 (quick task 261219-p72): no decision changed. The update procedure of the settings schema moved
  from the tooling page into the update-dependencies skill (ADR-0048), and the page keeps a start line for people.
- Updated on 2026-12-29 (quick task 261229-sju): no decision changed. The check of the copy moved out of
  `scripts/qodana.sh` into `scripts/lint/settings-schema.sh`, a step of `scripts/lint.sh`, so it also runs without
  Qodana (ADR-0029, rule 1). The launcher runs that check and still refuses the same damage before Docker starts. The
  Decision Outcome and the Consequences say so.

Revisit:

- when Claude Code publishes its own schema or SchemaStore versions the file;
- when the year.minor of the Qodana image changes: repeat the run A and run B check, because the precedence of the schema
  sources could change;
- when Renovate gains a data source that follows one file of a repository;
- when Claude Code's `$schema` becomes stricter than an optional string.

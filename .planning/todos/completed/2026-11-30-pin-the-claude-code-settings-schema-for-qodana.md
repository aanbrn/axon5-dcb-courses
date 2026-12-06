---
created: 2026-11-30T07:30:00.000Z
title: Pin the Claude Code settings schema for the Qodana gate
area: tooling
severity: minor
files:
  - .claude/settings.json
  - qodana.yaml
  - .qodana/profiles/courses.xml
  - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
completed: 2026-12-06
status: completed
---

## Problem

The CI run on `main` after the merge of PR #34 (run 46366645538, 2026-11-30 06:29) failed the Qodana gate with eight
`JsonSchemaCompliance` problems in `.claude/settings.json` ("Property 'command' / 'args' / 'onFailure' is not allowed"
on the governance hooks). The file had not changed: `onFailure` and `args` have been on `main` since 2026-11-25, and the
image digest was the same as in the green run of 2026-11-29. Qodana validates the file against the schema it fetches at
run time from `$schema` (`https://json.schemastore.org/claude-code-settings.json`, unpinned). SchemaStore added
`onFailure` to command hooks on 2026-11-28 (commit 95063e32); the schema it served at 06:31 evidently lacked it, so the
`command` branch of `hookCommand.anyOf` failed and the validator reported the other branch's errors. Local Qodana runs on
HEAD and on an export of `main` at 06:52 and later reported 0 problems, and the failed job was re-run. A gate with
`failThreshold: 0` therefore depends on an external schema that changes without notice, and the next Claude Code hook
field that ships before SchemaStore catches up will break CI again.

## Solution

Decide in an ADR-0018 amendment, then implement as a quick task. Options:

- Vendor a copy of the schema in the repository and map `.claude/settings.json` to it for Qodana and the IDE (JSON
  schema mapping), updating the copy deliberately (Renovate or a doc'd procedure).
- Exclude `JsonSchemaCompliance` for `.claude/settings.json` in the Qodana profile, relying on Claude Code's own settings
  validation.
- Keep the remote schema and accept occasional re-runs (documented as a known flake).

---
created: 2026-12-23T07:59:08.035Z
title: Validate renovate.json5 as a repository config in the renovate lint step
area: ci
severity: minor
files:
  - scripts/lint.sh:238
  - scripts/test-lint.sh:169
  - scripts/lint/test-renovate-notes.sh:34
  - scripts/lint/test-renovate-notes.sh:60
  - scripts/lint/test-renovate-notes.sh:73
---

## Problem

The `renovate` step runs `renovate-config-validator --strict renovate.json5` (`scripts/lint.sh:238`). Its help says
that config files named on the command line are treated as global self-hosted configuration files, and that
`--no-global` turns this off. So the repository config is checked against the wrong scope.

Reproduced on 2026-12-23 with the pinned CLI: a file holding only `{ "platform": "github" }`, a global-only option,
passes the step's command ("as global config", exit 0) and fails with `--no-global` ("as repo config", exit 1). The
current `renovate.json5` passes with `--no-global` too.

The help also says that global configuration from environment variables or a `config.js` is detected. Whether the step
can pick one up on a workstation was not checked.

## Solution

End state: the step passes `--no-global`, so a global-only option in `renovate.json5` fails the lint. Proof: a planted
`"platform"` option fails `mise x -- scripts/lint.sh renovate`, the unchanged config passes, and the call patterns of
`scripts/test-lint.sh:169` and `scripts/lint/test-renovate-notes.sh:34,60,73` expect the flag. While there, check the
environment and `config.js` detection and isolate the call if it applies. Size S.

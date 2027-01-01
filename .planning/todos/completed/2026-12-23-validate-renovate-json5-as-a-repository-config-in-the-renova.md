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
completed: 2027-01-01
status: completed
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

## Outcome

Closed in quick task 270101-fvs on 2027-01-01.

- The `renovate` step passes `--no-global`. With `platform: "github"` planted in a copy of `renovate.json5` it fails and
  names the option, and the unchanged file passes.
- The validator does load the global config of a workstation, and that changed its verdict. A `config.js` in the current
  directory or `RENOVATE_ALLOWED_ENV` let an `env` option pass that fails without them. A `config.js` with a
  syntax error, a `RENOVATE_CONFIG_FILE` that does not exist, a bad value of a `RENOVATE_*` variable or a `LOG_LEVEL`
  that Renovate does not know failed the unchanged file. With
  `CODESPACES=true` and no input it exited 0 without having validated anything. So the step gives the validator an empty
  config file and none of these variables, and a case of `scripts/test-lint.sh` proves it.
- Confirmation of ADR-0046 says that the file is validated as a repository config. This todo did not name that place.

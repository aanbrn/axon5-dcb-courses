---
created: 2026-12-23T07:59:08.035Z
title: Give the shell tests one isolation harness and reject an inherited PATH
area: testing
severity: minor
files:
  - .claude/CLAUDE.md:486-494
  - scripts/lint/shell-tests-and-isolation.sh
  - scripts/lint/test-shell-tests-and-isolation.sh:68
  - scripts/lint/test-shell-tests-and-isolation.sh:126
  - scripts/governance/test-check-pr.sh:29
  - scripts/governance/test-list-pr-files.sh:90
  - scripts/ci/test-wait-for-wrapper-validation.sh:441-495
  - scripts/ci/test-wait-for-dependency-snapshots.sh:460-515
---

## Problem

The Build Rules (`.claude/CLAUDE.md:486-494`) say that a shell test starts every repository script with `env -i` and a
`PATH` of the fakes first and then a directory of links to the real tools. On 2026-12-23 these tests still put the
caller's `PATH` into that environment (`PATH="$PATH"` or `PATH="<fakes>:$PATH"`):

- `scripts/test-apply-github-settings.sh:127`, `scripts/test-qodana.sh:78,251`
- `scripts/adr/test-check-coming-from-aggregates.sh:121`
- `scripts/ci/test-dump-java-processes.sh:103,187`, `scripts/ci/test-functional-test-inputs.sh:159`,
  `scripts/ci/test-retry-on-rate-limit.sh:122,242,263`, `scripts/ci/test-wait-for-dependency-snapshots.sh:160`,
  `scripts/ci/test-wait-for-wrapper-validation.sh:155`
- `scripts/governance/test-ask-governed-edit.sh:117,289,297,309`,
  `scripts/governance/test-ask-governed-merge.sh:137,487,491`, `scripts/governance/test-check-pr.sh:29,714,796`,
  `scripts/governance/test-deny-claude-md-managed-edit.sh:169,323,333`,
  `scripts/governance/test-list-pr-files.sh:81,90`
- the fixture tests that `scripts/lint/test-shell-tests-and-isolation.sh:68,126` writes, one of them the positive case

The `shell-tests-and-isolation` step passes all of them: its hook (`BASH_ENV`) only notices a script that started
without a cleared environment, not what the test put back into it.

The two wait tests also carry the same harness code twice (the tool links, the fake `sleep`, `run_wait_isolated`, the
predicates: `test-wait-for-wrapper-validation.sh:441-495`, `test-wait-for-dependency-snapshots.sh:460-515`), a "no" to
question 2 of ADR-0029.

## Solution

End state: one sourced test harness owns the isolated launch (the linked tools, the order of `PATH`, the fake `sleep`
and the shared predicates), every shell test starts its scripts through it, and the `shell-tests-and-isolation` step
fails on a script that starts with the inherited `PATH`. Proof: a planted test that passes `PATH="$PATH"` under
`env -i` fails the step and is named, the positive fixture passes, and `mise x -- scripts/lint.sh` passes.
`scripts/lint/harness.sh` already builds a linked-tool directory for the lint tests and is the first candidate to
extend or split.

Related: "Make the shell tests pass under Homebrew bash" touches the same tests. Size L.

## Outcome

Closed in quick task 270101-ikl on 2027-01-01.

- `scripts/lib/tool-links.sh` holds `link_tools`, which links the real tools that a test names and fails on a missing
  one. Every shell test builds its directory of links with it and hands no `PATH` of its caller to a script.
- `scripts/ci/github-api-poll-harness.sh` holds what the two wait tests share: the fakes of `gh` and `sleep`, the
  assertions, the isolated start and the guard helpers. Every case of both tests now starts its script in the isolated
  environment.
- The `shell-tests-and-isolation` step reports `inherited PATH: <test> started <script>` and fails. It does not see
  `env` started by its path, system directories written into `PATH`, a removed `BASH_ENV`, `bash -c` commands,
  executables without a `.sh` name or a grandchild, and its header names them for a reviewer.
- `scripts/test-apply-github-settings.sh` of the list above is `scripts/test-github-settings.sh` today, and it was
  isolated already.
- "Every shell test starts its scripts through it" holds as: every test builds its directory of links with the library.
  The start stays in the test, because the variables behind `env -i` differ in every test and a reader looks for them
  there.
- `scripts/lint/harness.sh` is not extended or split. It builds the fixtures of the lint tests.

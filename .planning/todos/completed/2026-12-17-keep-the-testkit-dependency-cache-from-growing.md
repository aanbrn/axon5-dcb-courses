---
created: 2026-12-17T05:27:20.196Z
title: Keep the TestKit dependency cache from growing
area: ci
severity: minor
files:
  - .github/workflows/ci.yml (functional-test job, steps testkit-deps, "Delete the lock files of the TestKit dependency cache", "Save the TestKit dependency cache")
  - docs/adr/0033-execution-of-the-build-logic-testkit-suite.md
  - .planning/debug/testkit-429-after-dep-update.md
completed: 2026-12-30
status: completed
---

## Problem

The `testkit-deps` cache entry of the functional-test job grew from 389 MB to 600 MB (found in debug session
`testkit-429-after-dep-update` on 2026-12-17). The key hashes `gradle/libs.versions.toml` and the other build inputs, so
every dependency update gives a new key. The job then restores the previous entry by the `testkit-deps-Linux-` restore
prefix, the fixtures add the new versions, and main saves the result under the new key. Nothing removes the versions the
fixtures no longer resolve, so each update likely carries every older version forward, and the restore and save grow with
it. ADR-0033 keeps the cache to spare Maven Central about 400 MB per run, not for speed, so a growing entry costs
restore time and cache quota without a matching gain.

## Solution

Measure what the current entry holds first (versions per module in `caches/modules-2`, and how much of it the current
fixtures still resolve). Then choose the smallest fix: prune entries the fixtures did not touch in this run before the
save (for example by access time or Gradle's own cache cleanup in the TestKit home), or stop restoring by prefix. Keep
the download savings ADR-0033 keeps the cache for, and keep the lock and `gc.properties` cleanup before the save. Check
how the change interacts with the mirror for fixture builds (quick task after the debug session above), because that
changes which repository the cached entries are keyed under.

## Outcome

Closed in quick task 261230-oqs on 2026-12-30.

- An entry on GitHub took 686 MB. A local run of the four lanes from an empty home left 498 MB, packed the same way. A
  local run that started from an older home, as main did, left 676 MB, and 148 module versions in it were used by no
  fixture.
- A run on main no longer restores an older entry by prefix. It starts empty when the key changed and saves what its own
  fixtures resolved. Pull requests keep the prefix, because they never save.
- A second local run from the entry of the first passed the same tests, downloaded 0.4 MB and left the same versions, so
  the entry still spares the mirror the downloads.
- Pruning before the save was rejected: ADR-0033 says why (amendment of 2026-12-30).
- The keys got a new prefix, `testkit-modules-`, so no run restores one of the old entries.

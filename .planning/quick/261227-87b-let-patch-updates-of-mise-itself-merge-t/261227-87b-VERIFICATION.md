---
phase: quick-261227-87b
verified: 2026-12-26T23:54:33Z
status: passed
score: 7/7 must-haves verified
covered_files:
  - ".planning/quick/261227-87b-let-patch-updates-of-mise-itself-merge-t/261227-87b-PLAN.md"
  - ".planning/quick/261227-87b-let-patch-updates-of-mise-itself-merge-t/261227-87b-SUMMARY.md"
  - "docs/adr/0050-routine-renovate-updates-cost-little-review-and-ci-time.md"
  - "renovate.json5"
covered_digest: "v4:sha256:c83cbd43b5e854d4972197d04f62c65f1c395f2641005bf8d96a39262c6d6011"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 261227-87b Verification Report

**Goal:** a patch update of mise itself (`min_version` in `mise.toml`) merges without a person once the required checks
pass; every other dependency and update type behaves as before; ADR-0050 owns the list with reason, cost and dated note;
proven with the pinned Renovate before and after; no other text contradicts ADR-0050 and no rule is restated.

**Status:** passed
**Re-verification:** No, initial verification
**Tree verified:** `334d8e35`, with `origin/main` at `da4b18b1` merged in (still the head of `main` at verification time)

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | A patch update of mise resolves to automerge after the required checks, on the same branch, with the same seven-day cooldown | VERIFIED | Proof run: `automerge` false to true, `rebaseWhen` `conflicted` to `auto`, branch and `7 days` unchanged. Merge chain checked below |
| 2 | Minor and major updates of mise resolve to no automerge, and ADR-0050 names the one case in which a minor update can still merge | VERIFIED | Proof tables, plus a run of Renovate's `lookupUpdates` with made-up releases: a next-month release past the cooldown takes the same branch `renovate/jdx-mise-2026.x` as a minor update with `automerge` false; a new year takes its own branch. ADR-0050, Consequences, third "Bad" bullet |
| 3 | Every other dependency resolves to the same branch and settings for every update type | VERIFIED | 914 routine cases, the only changed one is `regex mise.toml jdx/mise patch` |
| 4 | No security pull request merges itself, as before | VERIFIED | 612 security pull request cases, all `automerge` false; the 914 security-run cases differ only in the mise patch case, which is not a security pull request |
| 5 | ADR-0050 lists the patch updates of mise itself with options, reason, cost and dated note, and no other text lists the self-merging updates | VERIFIED | ADR-0050 read in full: option line, reason paragraph, fifth list item, three consequences, Confirmation entry, update note, date and decision maker. A repository-wide search found no second list |
| 6 | Proven with the pinned Renovate over all dependencies and update types before and after | VERIFIED | Run by the verifier on the current tree against `308db642` and `origin/main`, both `ok`, exit 0. Control run against `HEAD` fails with `changed: []`, so the proof can fail |
| 7 | No other text contradicts ADR-0050 and no rule is restated | VERIFIED | Search of all tracked texts outside planning history and vendored files; `renovate.json5` comments, ADR-0014, ADR-0045, ADR-0046, `docs/tooling.md`, `INTEGRATIONS.md` and the update-dependencies skill agree or cite. One ambiguity, open point 2 |

**Score:** 7/7 truths verified (0 present, behavior-unverified)

### The ADR list against the resolved configuration

An enumeration of the changed configuration gives 72 cases with `automerge` true. Each falls under one of the five kinds
of ADR-0050: GitHub Actions `digest` and `pinDigest`, `patch` of 17 tools of `mise.toml` and of `npm:renovate`, `patch`
of `jdx/mise`, `patch` of the formatting and analysis tools, `minor` of `npm:renovate`. No MCP server, CodeRabbit CLI,
GSD pin or Axon Framework plugin is among them.

### The merge chain after the rule

| Link | Status | Evidence |
|------|--------|----------|
| Rule resolves automerge | VERIFIED | proof run |
| `platformAutomerge` and repository auto-merge | VERIFIED | `renovate.json5`; `allow_auto_merge: true`; Renovate has merged earlier pull requests of this repository this way |
| Ruleset `main` | VERIFIED | zero required approvals; required checks `ci-success` and `governance-success`, up-to-date branch |
| `governance-success` without the label | VERIFIED | `scripts/governance/check-pr.sh` run on the files of the open pull request 340 (2026.12.13 to 2026.12.14) as `renovate[bot]`: "version-only ... no label needed", exit 0; the same for 2026.12.20 and 2027.1.0 |
| Required checks run on the proposed mise | VERIFIED | the five mise jobs of `ci.yml` pass `min_version` to `jdx/mise-action` and all are needs of `ci-success` |
| ADR record of past runs | VERIFIED | eight merged mise patch pull requests from 2026-12-17 to 2026-12-26; 16 CI runs in that span, 15 passed and one cancelled |

### Required Artifacts and Key Links

| Item | Status | Details |
|------|--------|---------|
| `renovate.json5` | VERIFIED | rule `matchFileNames: ["mise.toml"]`, `patch`, placed above the MCP, `npm:renovate` and rebase rules |
| ADR-0050 | VERIFIED | contains the new kind |
| `renovate.json5` to `mise.toml` | WIRED | `verify.key-links`, and both managers are extracted from the file |
| `renovate.json5` to ADR-0050 | WIRED | the comment opening the automerge section names the ADR |

Data-flow trace: not applicable, no rendered data.

### Behavioral Spot-Checks and Gates

| Check | Result | Status |
|-------|--------|--------|
| Proof script of the plan, bases `308db642` and `origin/main` | `ok`, exit 0 | PASS |
| `mise x -- scripts/lint.sh renovate typos vale link-cycles link-anchors latin-script` | 6 passed, 0 failed, exit 0 | PASS |
| `mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest` | `BUILD SUCCESSFUL`, both architecture suites from the build cache, `checkAdrs` up to date | PASS |
| Cited mise page | says "mise versions are CalVer (`YYYY.M.PATCH`)" | PASS |

The full `scripts/lint.sh` was not run, as instructed. No probes are declared.

### Requirements Coverage

| Requirement | Status | Evidence |
|-------------|--------|----------|
| CICD-04 | SATISFIED | cooldown unchanged in every case, updates still tracked by Renovate |

### Review questions of ADR-0029, whole artifacts

| Artifact | 1 purpose | 2 one owner | 3 links | 4 name | Notes |
|----------|-----------|-------------|---------|--------|-------|
| `renovate.json5` | yes | no | no | yes | Both "no" answers predate the change: the seven days also stand in `mise.toml`, and the last rule's comment points back to `docs/tooling.md`. A pending todo covers each |
| ADR-0050 | yes | yes | yes | yes | The new cooldown consequence repeats "seven days" while citing ADR-0046, open point 6 |

### Anti-Patterns

No `TBD`, `FIXME`, `XXX`, `TODO`, `HACK` or `PLACEHOLDER` in the two changed files.

### Commit after the executor

`334d8e35` departs from Text B on purpose. The new paragraph no longer says that the first release of a month always
waits for a person, so it agrees with the consequence about the open patch pull request. Accepted: truth 2 holds, and
the lookup run confirms the wording.

## Open Points

None blocks the goal.

1. **MCP patch updates can merge unread (predates the change).** A patch of `@playwright/mcp` or `@upstash/context7-mcp`
   shares the branch `renovate/dev-tools`. If it joins a pull request whose auto-merge is already on, nothing in the
   pinned Renovate turns auto-merge off (`cancelPlatformAutomerge` has no caller). ADR-0050 says the MCP servers "still
   wait", and its exposure sentence names only minor updates of the other mise tools; ADR-0014 wants a review of each.
   The plan notes it for the author, and no pending todo records it.
2. **Two different "one exception" texts.** `docs/tooling.md` (Notes, the rebase bullet) says ADR-0050 lists the
   self-merging pull requests "and the one exception", meaning the `npm:renovate` window. ADR-0050 now uses "the one
   exception that Consequences names" for the minor update of mise. Not a contradiction, but a reader can take one for
   the other.
3. **First hosted run not observed.** The hosted Renovate reads the rules from `main`. After the merge, check that the
   next mise patch pull request (340 if still open) gets auto-merge and merges itself. `docs/tooling.md` notes that this
   shows only on a hosted run.
4. **The upstream advisory on a self-merged mise patch has no reader** (ADR-0031), and ADR-0050 does not list that cost.
   Related and older: UP-0019 is still `fixed-upstream` although `min_version` 2026.12.13 meets its removal criteria.
5. **`mise.upstream.toml` left the patch automerge rule.** The old manager match covered it. No current dependency
   changes (its one pin never automerges); a tool added there later would wait for a person, as the rule text and the
   ADR now say.
6. **The cooldown value in ADR-0050.** "at least seven days old" and "the next seven days" depend on the value that
   ADR-0046 owns. The pending cooldown todo does not list this place.
7. **A patch pull request that turns minor** also changes to `rebaseWhen: "conflicted"`. With auto-merge still on, it can
   then stay behind `main` without merging. ADR-0050 says "can still merge", which remains true.
8. **For the orchestrator:** the SUMMARY is still untracked; `renovate.json5` is governed, so the pull request needs
   `governance-approved`; run the full `scripts/lint.sh` before the push. Vale prints a non-failing `Google.Ranges`
   warning on the new "from 2026-12-17 to 2026-12-26" line, as the SUMMARY records.

## Gaps Summary

No gaps. The widened rule changes exactly the mise patch case, the path to an unattended merge is open (ruleset,
governance exemption and required jobs), and ADR-0050 records the decision.

---

_Verified: 2026-12-26T23:54:33Z_
_Verifier: Claude (gsd-verifier)_

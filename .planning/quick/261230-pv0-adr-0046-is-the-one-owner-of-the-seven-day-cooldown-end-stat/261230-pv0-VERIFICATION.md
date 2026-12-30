---
phase: quick-261230-pv0
verified: 2026-12-30T13:24:37Z
status: passed
score: 5/5 must-haves verified
covered_files:
  - ".claude/skills/update-dependencies/SKILL.md"
  - ".planning/codebase/INTEGRATIONS.md"
  - ".planning/quick/261230-pv0-adr-0046-is-the-one-owner-of-the-seven-day-cooldown-end-stat/261230-pv0-PLAN.md"
  - ".planning/quick/261230-pv0-adr-0046-is-the-one-owner-of-the-seven-day-cooldown-end-stat/261230-pv0-SUMMARY.md"
  - "docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md"
  - "docs/tooling.md"
  - "mise.toml"
  - "mise.upstream.toml"
  - "renovate.json5"
  - "scripts/lint.sh"
  - "scripts/lint/cooldown.sh"
  - "scripts/lint/harness.sh"
  - "scripts/lint/test-cooldown.sh"
  - "scripts/test-lint.sh"
covered_digest: "v4:sha256:855cc2903f061bc3d7782cb093f72c3cb754cbf342d90c512a64cc612f376c6b"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 261230-pv0: Verification Report

**Goal:** ADR-0046 is the one owner of the seven-day cooldown in the files the item names, and a lint step fails when
`mise.toml` and `renovate.json5` give different numbers of days.
**Verified:** 2026-12-30, change `72303aea..a44fa78f` at 09a4af7b, then the fixes 8823b418 and 49d9f47d, then the merge of main at 6f6b4752
**Status:** passed, with warnings
**Re-verification:** Yes, of 8823b418 for W1 and 49d9f47d for W4 and W5. No run had gaps

## Observable truths

| # | Truth | Status | Evidence |
|---|---|---|---|
| 1 | A change of the number in one place alone fails the run, which prints both values and names ADR-0046 | VERIFIED | Planted in a scratch clone: `mise.toml` 3d, the top level 3 days and 1 day, the npm rule 3 days, a new rule with 0 days, a number in place of `null`, a number before or after another on its line. Each exits 1 with both values |
| 2 | No number, or a missing file, fails | VERIFIED | The `mise.toml` line removed, `'7d'`, `"1w"`, both numbers of `renovate.json5` deleted, each file moved away: all exit 1 |
| 3 | The committed files pass, and a comment, `null` or the `statusCheckWhen` word is no value | VERIFIED | Exit 0 on the committed files, with `/bin/bash` 3.2 too. Holds for whole-line `//` comments, the only form in the file. See W2 |
| 4 | `mise.toml` cites ADR-0046 once at `minimum_release_age`, no other cooldown sentence, settings and pins unchanged | VERIFIED | Line 14. The diff of `mise.toml` and `mise.upstream.toml` has no changed line that is not a comment |
| 5 | Wherever the skill means the cooldown, the subsection names ADR-0046, and none names `renovate.json5` or CICD-04 as owner | VERIFIED | Read each subsection with a hit: lines 8, 32, 79, 106, 115, 213, 308, 336, 370. No `CICD-04` and no `renovate.json5` in the skill |

**Score:** 5/5.

## Artifacts, links and data flow

`verify.artifacts` passed 3/3 and `verify.key-links` 2/2. The Lint job runs `scripts/lint.sh --ci --skip zizmor`
(`.github/workflows/ci.yml:450` at 6f6b4752), so it runs `cooldown`. Both new scripts have mode 100755 in the index. The check reads
the two real files, so there is no static or mocked data.

## Behavioral checks

| Check | Result |
|---|---|
| `mise x -- bash scripts/lint/test-cooldown.sh`, at 8823b418 | 13 passed, 0 failed |
| `mise x -- bash scripts/test-lint.sh`, again at 8823b418 | 177 passed, 0 failed |
| `scripts/lint.sh` with `shellcheck editorconfig reuse typos vale latin-script claude-tracking skill-mapping claude-md claude-md-citations link-cycles link-anchors eol cooldown` | 14 passed, 0 failed. Vale: 0 errors, 5 warnings, none in a changed file |
| `lint.sh --ci cooldown` on the clone with 3d planted | the step fails |
| `lint.sh shellcheck editorconfig reuse typos latin-script cooldown`, at 8823b418 | 6 passed, 0 failed |
| At 49d9f47d: `test-cooldown.sh` | 13 passed. With `if` for `while`, and with the old greedy script, 11 passed, 2 failed |
| At 49d9f47d: `lint.sh shellcheck editorconfig reuse typos vale latin-script link-cycles link-anchors cooldown` | 9 passed, 0 failed |

## The merge of main at 6f6b4752

In the covered files, `git diff 54adfb15 6f6b4752` changes one pointer of the skill to `MISE_DISABLE_TOOLS` (the value
stands in `.github/actions/setup-mise/action.yml:17`), one cell of the tool table in `docs/tooling.md` and the Lint job
cases of `scripts/test-lint.sh`. None touches the cooldown or a truth above. At 6f6b4752, `test-cooldown.sh` gives 13
passed, `test-lint.sh` 178 passed, and `lint.sh cooldown typos link-cycles link-anchors` 4 passed.

## The removed comments

Every mechanic of the old `minimum_release_age` comment stands in ADR-0046, "Lock file maintenance of mise" (only the
example `26` of the Node.js request is gone). The per-pin notes "at least seven days old at pinning time" are history.
ADR-0019:52 holds it for Vale and typos, and ADR-0014:142-144 records the MCP approval. I found no ADR or upstream record
that says it for the ripgrep, renovate, jq, gh or CodeRabbit pins. The rule those notes applied is in ADR-0046, so no
decision is lost.

## The fix 8823b418

`scripts/lint/cooldown.sh:14-22` replaces the greedy `sed` of `renovate.json5` with an `awk` loop over every match of
a line. W1 of the first run, only the last number of a line read, is closed: with a different number first or in the
middle of a line, the new check exits 1 where the old one exited 0. The new case of the test fails against the old
script (11 passed, 2 failed). The word `never`, `null`, a whole-line comment, non-ASCII text, a line of 20,000
characters, a last line without a newline, an empty file and a missing file behave as they should.

| Planted differences, 18 cases | Result |
|---|---|
| macOS `awk` 20200816, `/bin/bash` 3.2 | as above |
| `mawk` 1.3.4, GNU sed, bash 5.2, in the local `node:24` image (Debian 12), no network | same exit codes and messages for all 18 |
| `test-cooldown.sh` in the same image, with `rg` and `jq` stubbed, which these cases do not call | 13 passed, 0 failed |

No construct differs between these and, by reading, `gawk`: `match` with `RSTART` and `RLENGTH`, `split` on the one
character `"`, bracket expressions, `\/` in a regex literal and the assignment to `$0` are all POSIX `awk`, with no
interval, `gensub` or character class. I did not run `gawk`, and did not check which of the two answers as `awk` on the
Ubuntu runner. One difference outside `awk`: GNU `sed` exits 2 for a missing `mise.toml` where macOS `sed` exits 1. The
step fails with either.

## Warnings

| # | Place | Finding |
|---|---|---|
| W2 | `scripts/lint/cooldown.sh:15` | Only lines that start with `//` are dropped. A trailing `//` or a `/* */` comment with a number fails the run (planted). Stays by the coordinator's decision: the failure is on the safe side and no committed line has one. Truth 3 holds for the committed forms |

49d9f47d closes W4 and W5 of the second run: the case of `test-cooldown.sh` now plants the wrong number between two
right ones, and `docs/tooling.md:443` names `awk`, `sed` and `sort`.

Known and accepted, confirmed by planting: with the top-level setting deleted, or the npm rule `null`, the step passes.
The new sentence of ADR-0046 ("hold different values", line 123) is wider than that limit.

## Citations of the cooldown in the files of the item

`mise.toml`, the skill, `INTEGRATIONS.md`, the lint scripts and the new passage of `docs/tooling.md` name ADR-0046.

| # | Place | Finding |
|---|---|---|
| W3 | `renovate.json5`, unchanged, named by the source todo | `:146` and `:160` cite CICD-04 only, `:46` and `:473-474` cite nothing, and `:6-10`, `:160-165`, `:175-182` retell the record. The plan keeps the comments by decision. The todo of 2026-12-30 on retold decisions covers comments in general, but its list names none of these |
| I1 | `docs/tooling.md:249`, `:567`, `:939-950` | Waiting for unit F10, as accepted. The trim todo's own file list does not name `:249` or `:939-950` |
| I2 | `docs/tooling.md:811` | A fourth place with no ADR ("a seven-day cooldown and ADRs (ADR-0027)"), not in the SUMMARY's list |

## ADR-0029 review questions, whole artifacts

`cooldown.sh`, `test-cooldown.sh`, `harness.sh`, `lint.sh`, `test-lint.sh` and the completed todo: no finding beyond W2.
All findings below are in text that was there before the change. The coordinator sends them and W3 to the todo of
2026-12-30 on retold decisions.

| Artifact | Question | Finding |
|---|---|---|
| `mise.toml` | 2 | `:51` "Renovate proposes updates without automerge" copies a rule of `renovate.json5` and ADR-0014. `:43-46` retells the record UP-0009. `:25-27` retells ADR-0019 |
| `mise.upstream.toml:7-8` | 3 | "Refreshed by hand (docs/tooling.md, ...)", while the steps are in the update-dependencies skill, as `docs/tooling.md:905-907` says |
| `SKILL.md` | 2 | The number of days stands at `:79`, `:110` (`7 * 86400`), `:212-216`, `:308-312`, and the new step guards none of them. `:212-219` retell ADR-0046. The plan keeps `:110` |
| ADR-0046 | 4 | The title says "Renovate holds every update", while the record also decides the hold of mise and names a check of both |
| `INTEGRATIONS.md:152-154` | 2 | The copied list of custom managers omits the one for `mise.upstream.toml` |
| `docs/tooling.md` | 1, 2, 4 | Owned by the trim todo. The change adds one more copy of the step list and of which tests run real tools |

## Requirements

CICD-04: satisfied for this task. No value, rule or decision changed.

## Anti-patterns

No debt marker in the changed files (the one `XXX` hit is the `mktemp` template at `scripts/lint.sh:87`).

## Human verification required

None.

## Not checked

The whole lint and the `shell-tests-and-isolation` step (running in another process), the other shell tests, Gradle
(`checkAdrs`, `spotlessCheck`, the architecture suites), Qodana, GitHub and the hosted Renovate run.

---

_Verifier: Claude (gsd-verifier)_

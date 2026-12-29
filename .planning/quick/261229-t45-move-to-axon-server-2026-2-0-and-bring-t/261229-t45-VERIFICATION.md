---
phase: quick-261229-t45
verified: 2026-12-29T16:37:43Z
status: passed
score: 7/7 must-haves verified
covered_files:
  - ".claude/skills/spike-findings-axon5-dcb-courses/references/axon-server-runtime.md"
  - ".env.example"
  - ".planning/codebase/CONCERNS.md"
  - ".planning/codebase/INTEGRATIONS.md"
  - ".planning/quick/261229-t45-move-to-axon-server-2026-2-0-and-bring-t/261229-t45-PLAN.md"
  - ".planning/quick/261229-t45-move-to-axon-server-2026-2-0-and-bring-t/261229-t45-SUMMARY.md"
  - "compose/infra.yaml"
  - "compose/versions.env"
  - "docs/adr/0005-axon-server-licence-and-platform-token.md"
  - "docs/adr/0011-local-runtime-and-doctor.md"
  - "docs/quick-start.md"
  - "docs/tooling.md"
  - "docs/upstream/0006-empty-platform-token.md"
  - "docs/upstream/0013-axon-server-dcb-context-flag.md"
  - "gradle/libs.versions.toml"
  - "scripts/doctor.sh"
  - "scripts/test-doctor.sh"
covered_digest: "v4:sha256:b0581cdbdcfff1af98bd8ed9609edec39d1abcb0b3b23fb5c57e904d2cb3ea83"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: gaps_found
  previous_score: 6/7
  gaps_closed:
    - "The repository's texts say what is true for Axon Server 2026.2.0 and agree with each other"
  gaps_remaining: []
  regressions: []
---

# Quick task 261229-t45: Move to Axon Server 2026.2.0, Verification Report

**Task goal:** the repository runs on Axon Server 2026.2.0, and its texts, checks and records say what is true for that
version.
**Verified:** 2026-12-29T16:37:43Z on HEAD d7dca383
**Status:** passed
**Re-verification:** Yes, after the fix of one gap

The first pass on 999f0935 found one false sentence in ADR-0005: it said the quick start names the token as a remedy
for an offline server. Commit d7dca383 fixes it.

## The fix commit

`git diff 999f0935..d7dca383` changes three files, one line or bullet each, and nothing else. The only untracked file is
this report.

| File | Change | Check |
| ---- | ------ | ----- |
| `docs/adr/0005-axon-server-licence-and-platform-token.md` lines 96-97 | only the restart is named as the remedy | agrees with `docs/quick-start.md` lines 60-61 |
| `.planning/codebase/CONCERNS.md` line 246 | the revisit trigger points to More Information of ADR-0005 | the triggers stand there, lines 159-160 |
| spike reference line 43 | `<pinned image>` instead of the old tag | no version copy in that instruction any more |

No other live text offers the token as a remedy (`git grep`).

## Observable Truths

Truths 1 to 6 are the plan's must-haves. Truth 7 is the text part of the task goal.

| #   | Truth | Status | Evidence |
| --- | ----- | ------ | -------- |
| 1 | A fresh stack on 2026.2.0 is healthy without a token and with an empty one | VERIFIED | Own run of the pinned image with an empty variable: healthy after about 22 s, `running exit=0`, licence received, no `IndexOutOfBoundsException`. Without a token: from the SUMMARY (compose command on aaa33203). Own `compose config` shows the variable unset (null) or empty as given. |
| 2 | ADR-0005 states the licence model, the request, its content, why it stays on, why the decision holds, and observed against release notes | VERIFIED | Lines 54-87 and 143-158. |
| 3 | The quick start says that Axon Server contacts Axoniq, stops after 24 hours when started offline, and how to get a new window | VERIFIED | `docs/quick-start.md` lines 57-61. |
| 4 | doctor reports set or not set as ok, never prints the value, and warns about an unreadable `.env` | VERIFIED | Own run of `scripts/test-doctor.sh`: 438 passed, 0 failed, the unreadable case ran. The awk program prints only the constants `set` and `absent`, it is the only reader of `.env` in the script, and its stderr is dropped. |
| 5 | UP-0006 is workaround-removed with no marker, UP-0013 is fixed-upstream, each with a measured result | VERIFIED | Both records read; own `checkUpstreamRecords` passed; own run returned `dcbContext: true` for `default` on v1 and v2. The three-run results come from planning. |
| 6 | No live text outside the map says 12 hours or warns about an empty value; dated measurements and published texts are unchanged | VERIFIED | `git grep`: "12 hours" only in the three history lines of ADR-0005. The published blocks of UP-0006 and UP-0013 are byte-identical to 479f5880. |
| 7 | The texts say what is true for 2026.2.0 and agree with each other | VERIFIED | The gap is closed, see above. |

**Score:** 7/7 truths verified (0 present, behaviour-unverified)

## Advisory (New Scope, Unevidenced)

None.

## Required Artifacts and Key Links

`verify.artifacts`: 5 of 5 passed. `verify.key-links`: 3 of 3 verified (on 999f0935; the fix touches none of the
patterns).

## Behavioral Spot-Checks and Checks

Own runs on 999f0935:

| Check | Result |
| ----- | ------ |
| Pinned image, plain `docker run`, empty token, DCB on | healthy; v1 `default` `dcbContext: true` (`_admin` false, it is no DCB context); v2 `true`; licence valid until 2027-01-01. Container and its volumes removed, no network created |
| `mise x -- bash scripts/test-doctor.sh` | 438 passed, 0 failed |
| `./gradlew checkUpstreamRecords checkComposeVersions checkImageReferences checkAdrs spotlessCheck` and both `architectureTest` suites | BUILD SUCCESSFUL; the two suites, `checkComposeVersions` and `checkImageReferences` came from the build cache |
| `scripts/lint.sh typos vale editorconfig link-anchors link-cycles claude-md` | 6 passed, 0 failed; 5 Vale warnings in files the task does not change |

Reported by the orchestrator for the content of d7dca383, not run here: `checkAdrs`, `spotlessCheck` and the lint steps
typos, vale, editorconfig, link-anchors and link-cycles, all green.

Taken from the SUMMARY: `./gradlew build`, the integration tests of `:command-service` (31 tests, run with `--rerun`) and
the whole lint on bb4cc6c8, and the compose command without a token on aaa33203. No Qodana run, no Kotlin code changed.

Not measured again here: the offline start, the restart, the content of the licence request and the four applications.
They stand in the evidence table of the plan.

## Requirements Coverage

| Requirement | Status | Evidence |
| ----------- | ------ | -------- |
| INFRA-05 | SATISFIED | ADR-0005 reviewed for 2026.2.0 and the quick start follows it |

## ADR-0029 Confirmation, whole artifacts

| Artifact | Finding |
| -------- | ------- |
| ADR-0005, ADR-0011, UP-0006, UP-0013, quick start, `compose/infra.yaml`, `.env.example`, `scripts/doctor.sh`, `scripts/test-doctor.sh`, `docs/tooling.md`, INTEGRATIONS map, CONCERNS map | none from this change |
| spike reference | remark 3, about lines the task did not touch |

## ADR-0013 Lifecycle

UP-0006: `reported` to `workaround-removed`, no marker left, Prior reports present, `updated` set. UP-0013: `reported` to
`fixed-upstream` with `workaround: false`, as UP-0019 and UP-0024 already stand.

## Anti-Patterns

No debt marker and no skipped test in the changed files. The only `XXX` match in `CONCERNS.md` is prose about markers.

## Remarks that need no action

1. Release-note facts are stated without the mark where they stand: ADR-0005 lines 65, 69 and 94 and quick start lines
   57-61 (hourly renewal, no time limit while connected, the stop itself). ADR-0005 lines 155-158 list them as release
   notes only, which is the rule the plan set.
2. The release notes say that a server which had a licence stops 24 hours after that licence expired. ADR-0005 lines
   71-72 report a measured new window after a restart. Both are in the ADR and not reconciled. The quick start says
   nothing about a running server that loses the connection after it got a licence.
3. The spike reference names `2026.1.8-nonroot` at line 15, in the block that says it is the one of the spike, and line
   58 gives `maxContexts` and `maxUsers` in the present tense, which were not measured again on 2026.2.0.
4. ADR-0005 line 45 lists the per-contributor switch through `.env` as considered; the Decision Outcome gives no reason
   against it, and `.env` alone would not reach the container without a compose entry.
5. doctor reports `KEY= # comment` and `KEY="   "` as set, although compose reads the first as empty and Axon Server
   treats a blank value as not set. Both answers are `ok`, so only the wording is off.
6. UP-0013 as `fixed-upstream` is not settled, so the advisory of ADR-0031 will list it at each update of the image.
7. d7dca383 changes a file under `docs/adr/`, and section 2 of `verify-before-commit` asks for the two architecture
   suites then. They are not among the gates reported for that commit. The suites passed on 999f0935.

## Human Verification

N/A. Infrastructure task; no truth depends on behaviour that only a person can observe. The stop at the deadline, the
renewal and a real token are not observed, and ADR-0005 says so.

---

_Verified: 2026-12-29T16:37:43Z_
_Verifier: Claude (gsd-verifier)_

---
phase: quick-261211-slz
plan: 01
subsystem: docs
tags: [upstream, axon-framework, annotation-based-tag-resolver, event-tag, kotlin, probe]

requires:
  - phase: quick-261211-axc
    provides: the static-members question as comment 7609591810 on AxonIQ/AxonFramework#5387
provides:
  - UP-0032, a probe matrix of 54 cases of the core AnnotationBasedTagResolver at a43b1e85c1 with the classification of 30 behaviours
  - the gray-zone questions of the contract proposal, with discuss.axoniq.io as the publication target
  - the amended contract todo (descriptive framing, forum target, outcome of steps 1 and 2)
affects: [upstream-records, todo-bound-the-contract-of-every-upstream-fix, AxonIQ/AxonFramework#5387]

actuals:
  tokens: 23300
  tasks: 3
  commits: 3
plan_head_before: cc2eb5580b7023613915b1631fe7506d4636cb85
plan_head_after: eb43faebc5f8da71e9633c7976b740f6d1b9358c

tech-stack:
  added: []
  patterns:
    - "Probe of upstream behaviour in a detached worktree of the local clone at a pinned SHA, with the clone fingerprinted before and after"
    - "Behaviour classification by ordered rules: documented or tested and meaningful (intended), documented but contradicted (undefined), undocumented and stable (incidental), undocumented and not meaningful (undefined)"

key-files:
  created:
    - docs/upstream/0032-tag-resolver-contract.md
  modified:
    - .planning/todos/pending/2026-12-11-analyse-the-full-contract-of-annotationbasedtagresolver-and.md

key-decisions:
  - "K5 uses @get:JvmExposeBoxed: the plain @JvmExposeBoxed on a constructor property does not compile in Kotlin 2.5 (not applicable to a value parameter)"
  - "A5 belongs to two behaviours: default-keys (get, getaway) is intended, acronym-getter-key (getURL gives uRL) is undefined because the Javadoc promises only that get is stripped"
  - "Behaviour slug kotlin-annotation-targets renamed to use-site-targets because Vale.Terms rejects lower-case kotlin in prose tables"
  - "interface-default-methods is intended on the evidence of the PersonEvent interface of the administration integration tests, which source events by its default-method tag"

patterns-established:
  - "Pattern: every 'no documentation sentence or core test' claim names its search terms, and the scan over the 45 core test sources is kept as evidence"

requirements-completed: [UPS-01, UPS-03]

duration: 26min
completed: 2026-12-11
status: complete
---

# Quick Task 261211-slz Plan 01: Probe Matrix of the AnnotationBasedTagResolver Gray Zones Summary

**UP-0032 records 54 probed cases of the core `AnnotationBasedTagResolver` at `a43b1e85c1` on Temurin 21. The matrix
comes from two identical Maven runs. It sorts 30 behaviours into 11 intended, 11 incidental and 8 undefined, and gives
one "is this intended?" question per gray zone for a descriptive discussion topic on discuss.axoniq.io.**

## Performance

- **Duration:** 26 min
- **Started:** 2026-12-11T14:15:00Z
- **Completed:** 2026-12-11T14:41:13Z
- **Tasks:** 3 of 3
- **Files modified:** 2 (1 created, 1 modified)

## Accomplishments

- One probe matrix row per case: A1 to G10 are Java and K1 to K15 are Kotlin 2.5.0 payloads. Each row has the payload
  in declared form, the observed tags or exception, and the tagged members from a mirror scan of `taggedMembersOf`.
  Runs 2 and 3 are identical byte for byte, including the identity hash codes of G1 and G10, and `same=false` shows
  that their tags vary between equal payloads within a run.
- Classification table with 30 behaviours, each with evidence at the full SHA: Javadoc and guide permalinks,
  core test permalinks, the causing code, the search terms of every "no documentation sentence or core test" claim, and
  the matching reports (#5328, #5372 with UP-0020, #5392, #4735, comment 7609591810). An `### Undefined behaviours`
  section explains each of the 8 undefined ones.
- `javap` evidence: the mangled getter `getId-X5oRauM()` (K4), the boxed getter `slz.SlzCourseId getId()` next to it
  with `@EventTag` on both (K5), the `ACC_BRIDGE` interface-default delegate (K12), the record-component annotation
  placement (K15) and `getUpper-impl(String)` (K10).
- An `## Upstream issue draft` section, which is last. It holds the forum target as `CONTRIBUTING.md` states it, the
  descriptive framing (document and test, nothing proposed for removal, narrowing only through a deprecation and a major
  version, the cementing risk of the `@JvmExposeBoxed` double tag, and written ground for the boundary rule), 19
  questions (one per gray zone, with `static-members` pointing to comment 7609591810) and the status "not drafted yet".
- The todo is amended and stays pending. It has the descriptive framing in Problem and Solution, discuss.axoniq.io as
  the target, the record in `files:` and an Outcome section.

## Task Commits

1. **Task 1: tracer probe of B1 and the record skeleton:** `5082a59` (docs). The tracer gate re-ran the verify end to
   end and passed, so the work expanded.
2. **Task 2: full matrix of 54 cases, two runs, javap evidence and classification:** `6b4eabe` (docs)
3. **Task 3: Upstream issue draft section, todo amendment, clone cleanup and final gates:** `eb43fae` (docs)

The SUMMARY is not committed here; the orchestrator commits it.

## Files Created/Modified

- `docs/upstream/0032-tag-resolver-contract.md`: record UP-0032 (status open, no workaround), with Symptom, Minimal
  reproduction, Root cause (probe matrix, classification, undefined behaviours, permalink definitions), Workaround,
  Removal criteria, How to verify removal, Prior reports and Upstream issue draft.
- `.planning/todos/pending/2026-12-11-analyse-the-full-contract-of-annotationbasedtagresolver-and.md`: descriptive
  framing, forum target, the record in `files:`, and the outcome of steps 1 and 2.

## Requests Sent Upstream (all read-only)

Every GitHub REST request was a GET (`gh api --method GET`, with query parameters in the URL and no `-f` or `-F`):

- `GET repos/AxonIQ/AxonFramework/commits?sha=main&path=<file>&per_page=5`, sent 5 times (drift check, one per file:
  `AnnotationBasedTagResolver.java`, `EventTag.java`, `EventTags.java`, `ReflectionUtils.java`, `AnnotationUtils.java`).
- `GET repos/AxonIQ/AxonFramework/issues/5387/comments?per_page=100` and
  `GET repos/AxonIQ/AxonFramework/issues/4735/comments?per_page=100`.
- `gh search issues --include-prs`, run 12 times. This is the GitHub search API, which uses GET.

GraphQL, which uses read-only queries only. GraphQL always goes as an HTTP POST to `/graphql`, so these requests were
POSTs at the transport level but did not change anything:

- One `gh api graphql` query: the Discussions enabled flag and count of `AxonIQ/AxonFramework`.
- `gh issue view` 3276, 4059, 4177, 4735 and 4766, and `gh pr view` 3277, 4064, 4538 and 4998, with `--json
  title,body,state`. The gh CLI sends these as read-only GraphQL queries.

Forum: `curl` GET to `https://discuss.axoniq.io/search.json?q=<term>`, 8 times, with a generic user agent and no
cookies.

Nothing was pushed or fetched. No issue, pull request, comment, reaction, discussion or post was created. No Maven
install or deploy ran.

## Worktrees and Exports Created in the Clone

- `git worktree add --detach` of the probe worktree `probe-slz` at `a43b1e85c1fc4683f4e9bf6423160c5e3d231847`, the
  only worktree the task created. It was removed in Task 3 with `git worktree remove --force`; no prune was needed. No
  archive export or tar file was created.
- The clone fingerprint after cleanup equals the baseline byte for byte (`cmp` exit 0, and a fresh fingerprint also
  equals it). `git status --porcelain` of the clone's main checkout prints nothing.

## Decisions Made

See `key-decisions` in the front matter. All of them stay inside the plan's scope.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] K5 annotation form**
- **Found during:** Task 2 (run 2)
- **Issue:** `@JvmExposeBoxed` on the constructor property did not compile in Kotlin 2.5.0: "not applicable to target
  'value parameter'".
- **Fix:** `@get:JvmExposeBoxed`. The plan allows changing the form until the boxed getter exists, and the record shows
  the compiled form and says that the form changed.
- **Verification:** `javap` shows exactly one `slz.SlzCourseId getId();`.

**2. [Rule 1 - Bug] Vale findings in the record**
- **Found during:** Tasks 1 to 3
- **Issue:** Vale.Spelling (`fieldsOf` and `methodsOf` as link text, `userId`, `accessor's`), Vale.Terms (the slug
  `kotlin-annotation-targets`) and Courses.Axoniq (the quoted "AxonIQ's discussion platform").
- **Fix:** Code-span link text, rephrased prose, the slug renamed to `use-site-targets`, and the CONTRIBUTING sentence
  paraphrased.
- **Verification:** Vale reports 0 alerts.

**3. [Rule 2 - Missing evidence] Extra evidence files**
- Besides the planned files, the task kept `javap-kotlin-verbose.txt` (`javap -v` of K5, K12 and K15, which shows the
  annotations on the getters, the bridge flag and the record component) and `core-test-scan.txt` (the search behind
  every "no documentation sentence or core test" claim). Both are in the evidence directory outside the repository.

**Total deviations:** 3 auto-fixed (one blocking, one bug, one missing evidence). **Impact on plan:** none on scope.

## Issues Encountered

None beyond the deviations.

## Verification

- Task 1: V1 to V4, `checkUpstreamRecords spotlessCheck`, typos and Vale all pass. The tracer gate passed.
- Task 2: the 54-case, determinism and javap gate shows 0 misses. The classification gate shows 0 misses. The clone
  gate exits 0. Gradle, typos and Vale pass.
- Task 3: the record draft gate and the todo gate both show 0 misses. The clone restoration gate exits 0. Clone status
  is empty. The code and governed path diff against `aedcffb1` is empty. Gradle, typos and Vale pass.
  `mise x -- scripts/lint.sh` gives 11 of 11 steps passed (0 failed, 0 skipped, 0 partial), and
  `git status --porcelain --untracked-files=all` is empty after the last commit.

## User Setup Required

None.

## Next Phase Readiness

Step 3 of the todo remains: the plain post draft for discuss.axoniq.io, the fresh-agent and Codex reviews, the author's
approval, a fresh run of the prior-report search, and entry by the author in the browser. The question in comment
7609591810 is still unanswered.

## Self-Check: PASSED

- FOUND: docs/upstream/0032-tag-resolver-contract.md
- FOUND: .planning/todos/pending/2026-12-11-analyse-the-full-contract-of-annotationbasedtagresolver-and.md
- FOUND: 5082a59, 6b4eabe and eb43fae, all ancestors of HEAD

---
*Quick task: 261211-slz*
*Completed: 2026-12-11*

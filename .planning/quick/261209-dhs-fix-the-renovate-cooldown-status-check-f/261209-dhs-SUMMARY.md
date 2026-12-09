---
phase: quick-261209-dhs
plan: 01
subsystem: ci-tooling
tags: [renovate, minimum-release-age, docker-digest, upstream-record]
requires: []
provides:
  - "renovate.json5 package rule that turns off only the renovate/stability-days status check for Docker digest and pin-digest updates"
  - "UP-0030 upstream record for renovatebot/renovate issue 45236 and pull request 46645"
  - "docs/tooling.md Notes bullet with the reason, the caveats and the removal condition"
affects: [renovate.json5, docs/tooling.md, docs/upstream]
tech-stack:
  added: []
  patterns: ["statusCheckWhen package rule scoped by datasource and update type", "workaround marker tied to an upstream record"]
key-files:
  created:
    - docs/upstream/0030-renovate-digest-stability-check-pending.md
  modified:
    - renovate.json5
    - docs/tooling.md
decisions:
  - "Turn off only the status check (statusCheckWhen.minimumReleaseAge never) and leave minimumReleaseAgeBehaviour at its default, so the lookup-stage seven-day hold is unchanged and no waiver is introduced"
  - "Track the defect as UP-0030 against the existing upstream issue and fix pull request, with nothing posted upstream"
metrics:
  duration: "about 25 minutes"
  completed: 2026-12-09
status: complete
commits: 3
plan_head_before: 9e4f846858e5dcae8ef7cd975ca0970137b0df46
plan_head_after: 968f18079603f39babc3f084356e9c567390c6e8
actuals:
  tokens: 5700
  tasks: 3
  commits: 3
---

# Phase quick-261209-dhs Plan 01: Renovate digest stability check Summary

A package rule stops the false `renovate/stability-days` pending status on Docker digest and pin-digest pull requests
without touching the seven-day cooldown, recorded as UP-0030 with a Notes entry in docs/tooling.md.

## What changed

- `renovate.json5`: a new package rule after the Gradle lock file maintenance rule. It matches the `docker` data source
  and the update types `digest` and `pinDigest`, sets `statusCheckWhen` to `{ minimumReleaseAge: "never" }` and adds a
  pull request body note. The top-level comment and the ordering comment name the rule, and the rule's comment block
  carries `UPSTREAM: UP-0030` (the only marker outside `docs/upstream`). The top-level `minimumReleaseAge`,
  `internalChecksFilter` and the single `minimumReleaseAgeBehaviour` (the JDK rule) are untouched. The diff against
  `main` adds 9 non-comment lines and removes none.
- `docs/upstream/0030-renovate-digest-stability-check-pending.md`: status `reported`, product `renovate`, product
  version `45.20.1`, upstream issue 45236 (opened 2026-08-12) and pull request 46645, workaround `true`.
- `docs/tooling.md`: a Notes bullet between the lock file maintenance bullet and the rebase bullet.

## Commits

| Task | Commit  | Subject                                                                     |
| ---- | ------- | --------------------------------------------------------------------------- |
| 1    | fcac5cd | ci(renovate): skip the stability status check on Docker digest updates      |
| 2    | 18a3ab6 | docs(upstream): record the Renovate digest stability check defect as UP-0030 |
| 3    | 968f180 | docs(tooling): note why Docker digest pull requests carry no stability check |

## Lookup evidence (Task 1)

Renovate 45.11.2 (the mise-pinned local install), `LOG_LEVEL=trace LOG_FORMAT=json renovate --platform=local
--dry-run=lookup --enabled-managers=custom.regex,docker-compose`, on a copy of the repository at the base commit and
on a copy with the edited `renovate.json5`. The lines below are the after run, `branch | dep updateType datasource
pending releaseTimestamp stability` (the base run is identical except that every `stability=` is `always`):

```text
renovate/docker.axoniq.io-axoniq-axonserver-2026.x | docker.axoniq.io/axoniq/axonserver patch docker pending=true releaseTimestamp=2026-12-07T14:35:55.608Z stability=always   (4 upgrades)
renovate/pin-dependencies | docker.axoniq.io/axoniq/axonserver pinDigest docker pending=false releaseTimestamp=none stability=never   (2 upgrades)
renovate/formatting-and-analysis | prettier patch npm pending=true releaseTimestamp=2026-12-03T08:35:33.572Z stability=always
renovate/coderabbit-0.x | coderabbit patch npm pending=true releaseTimestamp=2026-12-08T21:05:47.623Z stability=always
renovate/docker.axoniq.io-axoniq-axonserver-2026.1.8-nonroot | docker.axoniq.io/axoniq/axonserver digest docker pending=false releaseTimestamp=none stability=never   (2 upgrades)
renovate/postgres-18.7 | postgres digest docker pending=true releaseTimestamp=none stability=never   (2 upgrades)
```

- Gate (Docker digest and pin-digest upgrades have `never`, every other upgrade has a value other than `never`): base
  log exit 1, after log exit 0.
- Diagnosis check (no Docker digest or pin-digest upgrade carries a `releaseTimestamp`): exit 0. The only versioned
  Docker upgrade with a timestamp is the Axon Server patch release (2026-12-07T14:35:55Z).
- Mixed-branch query on the after log: `[]`. No branch mixes a Docker digest or pin-digest upgrade with another kind
  of upgrade. The run covered only the `custom.regex` and `docker-compose` managers, so the GitHub Actions group was not
  part of it; the record and the Notes state the triggers that would create a mixed branch (`pin` updates of another
  manager joining "Pin Dependencies", a workflow `container:` or `services:` image joining the GitHub Actions group).
- The scratch fixtures and logs are under the session scratchpad `261209-dhs/` (`base.log`, `after.log`,
  `digest-lookup.txt`, `digest-lookup-notes.txt`).

## Upstream search (Task 2, GET only, 2026-12-09)

Issues and pull requests in every state (`gh search issues <words> --repo renovatebot/renovate --include-prs`, limit 50;
the first attempt passed the words as one quoted phrase and returned 0 hits, so the words are passed as separate terms),
hits open / closed: `stability-days digest` 3 / 6; `minimumReleaseAge digest pending` 6 / 7;
`pinDigest minimumReleaseAge` 2 / 5; `releaseTimestamp digest` 15 / 47. Discussions (GraphQL `search`, type
`DISCUSSION`): `repo:renovatebot/renovate minimumReleaseAge digest` 23; `repo:renovatebot/renovate stability-days digest`
3. Issue 45236 (open, labels `minimumReleaseAge`, `audience:user`, `bucket:bug-fix`) and pull request 46645 (open, not a
draft, review required, opened 2026-10-01) are the defect and its unmerged fix. The newest release on the day is 45.24.0.
Nothing was posted, commented on or reacted to.

## Verification

Every command ran from the worktree root through `mise x --` where it needs a tool; no Kotlin or Gradle file changed, so
Qodana is not required (verify-touched-modules section 3).

| Command                                                                                                                | Result                                                                                       | Commit  |
| ---------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------- | ------- |
| `mise x -- renovate-config-validator --strict renovate.json5`                                                          | Config validated successfully                                                                | 968f180 |
| `mise x -- ./gradlew checkUpstreamRecords checkToolingInventory spotlessCheck --console=plain`                         | BUILD SUCCESSFUL                                                                             | 968f180 |
| `bash .../thx-work/ci-lint.sh` (all CI Lint steps)                                                                     | `rc=0`, REUSE compliant, `vale pipe status: 0`, 13 shell tests ok, renormalise clean         | 968f180 |
| Task 1 gates (one `statusCheckWhen`, rule keys, one `minimumReleaseAgeBehaviour`, top-level settings, order, diff 9/0) | all pass                                                                                     | fcac5cd |
| Task 2 gates (single marker in `renovate.json5`, front matter, URLs, eight headings)                                   | all pass                                                                                     | 18a3ab6 |
| `mise x -- vale --no-global --config .vale.ini docs/upstream/0030-...md`                                               | 0 errors, 0 warnings                                                                         | 18a3ab6 |
| `typos`, `editorconfig-checker`, `reuse lint`                                                                          | pass                                                                                         | 968f180 |
| `git diff --name-only main`                                                                                            | only the three planned files besides the orchestrator's `.planning/` files                   | 968f180 |

The first ci-lint.sh run, made before the Task 3 commit, ended with `rc=1` only because its renormalise step compares the
index with `HEAD` and the Notes bullet was still uncommitted. All other steps passed. The rerun on the committed HEAD
ended with `rc=0`.

## Deviations from Plan

None - plan executed as written. Two operational notes: the upstream search words are passed to `gh search issues` as
separate terms (a quoted phrase matches nothing), and the Vale spelling check rejects the word `datasource` in prose, so
the record uses "data source" outside code spans.

## Known Stubs

None.

## Threat Flags

None. The only new surface is a Renovate package rule that changes which status check Renovate posts.

## Notes for the author

- `renovate.json5` is a governed file, so the pull request needs the `governance-approved` label and the merge hook asks
  before the file reaches the main checkout.
- Post-merge check: the next Docker digest pull request shows no `renovate/stability-days` status. A pending status set
  before the merge stays on the head commit of an older pull request until Renovate pushes a new commit (ticking its
  rebase/retry checkbox replaces it).
- The hosted Renovate version is `updatedInVer` in the `renovate-debug` comment of a Renovate pull request; remove the
  rule and move UP-0030 to `workaround-removed` once it runs a release with the fix.

## Self-Check: PASSED

- FOUND: renovate.json5, docs/upstream/0030-renovate-digest-stability-check-pending.md, docs/tooling.md
- FOUND commits fcac5cd, 18a3ab6, 968f180 on the branch (3 commits since 9e4f846)

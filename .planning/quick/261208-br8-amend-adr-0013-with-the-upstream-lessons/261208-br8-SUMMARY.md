---
phase: quick-261208-br8
plan: 01
subsystem: docs
tags: [adr, upstream, coderabbit, tooling]
requires: []
provides:
  - "ADR-0013 amendment of 2026-12-08 with eight rules of the upstream procedure"
  - "UP-0024 with the true CodeRabbit CLI version of each run and a dated correction"
  - "docs/tooling.md CodeRabbit version check, restore and Upstream test suites"
affects: [docs/adr/0013, docs/upstream/0024, docs/tooling.md, docs/templates, generate-claude-md todo]
key-files:
  modified:
    - docs/adr/0013-upstream-records-and-workaround-markers.md
    - docs/upstream/0024-gsd-skill-description-folded-scalar.md
    - docs/tooling.md
    - docs/templates/upstream-issue.md
    - docs/templates/upstream-record.md
    - .planning/todos/pending/2026-12-05-report-gsd-generate-claude-md-defects-upstream.md
decisions:
  - "The lessons enter ADR-0013 as one dated amendment under Publication, in the shape of the earlier ones"
  - "UP-0024 is corrected in place with a dated correction paragraph, never silently"
  - "The generate-claude-md todo stays pending (orchestrator decision AD-5)"
status: complete
completed: 2026-12-08
commits: 3
plan_head_before: 06aaae496ccdf0bc81c1f6bfd891e8ab94911483
plan_head_after: 76830dadf3866999de6b2359d459d97e9bcf724f
actuals:
  tokens: 14000
  tasks: 3
  commits: 3
---

# Phase quick-261208-br8 Plan 01: Amend ADR-0013 with the upstream lessons Summary

ADR-0013 now carries the amendment of 2026-12-08 (eight rules, each with the record and thread that prompted it), UP-0024
states the CodeRabbit CLI version each run really used, and `docs/tooling.md` tells a maintainer how to keep the pinned
version and how to run an upstream suite without spurious base-ref failures. Docs only; nothing was posted upstream.

## What was done

- **Task 1 (tracer, commit 1acc802).** L7 end to end. Evidence captured, the pinned 0.9.7 binary restored, UP-0024
  corrected, `docs/tooling.md` and the record template given the version check, restore and record rule, and the ADR
  amendment opened with the CodeRabbit bullet, a pointer in the second amendment of 2026-12-06, the date and a More
  Information bullet.
- **Task 2 (commit e7ed01d).** Seven more rule bullets in the PD-2 order (issue texts, search right before each text,
  answer to an approach suggestion, scope of a fix, shared code first, stop and ask about scope, re-requested review),
  pointers appended to steps 2, 5 and 7 as new continuation lines (no existing word changed), the More Information bullet
  extended, the new `## Upstream test suites` section of `docs/tooling.md`, and both templates aligned.
- **Task 3 (commit 76830da).** The pending todo lists UP-0028 and gives the state of 2026-12-08 in its Solution; it stays
  in `pending/` with unchanged front matter and closing condition (AD-5).

## Deviations from Plan

### PF-1 differs from the task description (reported, as planned)

The task description dated the replacement "around 19:44Z" and named runs 5 to 7. The executor's own readings confirm
the planner's finding PF-1 instead (UTC):

- run 1 output created 2026-12-06T15:44:04Z, last written 15:46:19Z, with the banner `New update available! 0.9.7 -> 0.9.8`;
- the binary in the 0.9.7 install directory: birth 15:44:18Z, change time 15:46:19Z (the directory's modification time
  is also 15:46:19Z);
- runs 2 to 4 wrote their outputs between 16:07:39Z and 16:47:45Z, runs 5 to 7 between 2026-12-07T04:13:38Z and 04:26:58Z,
  none with the banner;
- installed binary SHA-256 before the restore `f808fd29...cbe45` equals the 0.9.8 release binary; the 0.9.7 release
  binary is `34c1a814...03dc`.

So run 1 ran 0.9.7, runs 2 to 7 ran 0.9.8 (not only 5 to 7), the update happened at 15:46Z (not 19:44Z), and the raw
outputs were not lost. UP-0024 now says exactly that, in the opening paragraph, in the run bullets and in a
`Correction of 2026-12-08:` paragraph at the end of the section. All of PF-1 was confirmed, so no stop was needed.

### Auto-fixed Issues

None. Two small corrections of my own during the work, no commit affected: a first `curl` with no output file (failed
harmlessly, wrote nothing), and one ADR pointer sentence reflowed so that `amendment of 2026-12-08` stays on one line
(the gate reads line by line).

### Facts that differ from the plan's table (worded from the GET reads)

- The maintainer's reply of 2026-12-07 on the approach (first "you can give it a try", later "leaning towards a
  Kotlin-specific `TagResolver`", "too many breaking behavior changes") is in the thread of AxonIQ/AxonFramework#5328,
  not on #5374, whose thread has no maintainer comment. The L4 bullet therefore cites #5328 (UP-0004) and names #5374 as
  the draft that was judged. The maintainer did not formally decline the draft, so the bullet says "judged ... and leaned
  towards".
- The #5328 proposal comment is stamped 2026-12-04T17:07Z (2026-12-05 in the +07:00 zone that UP-0004 uses); the ADR
  gives no date for it. UP-0004 was not edited.
- L6: the timeline shows the reply posted at 05:50:36Z and a separate `review_requested` event for trek-e at
  06:02:31Z on 2026-12-07, by the author's account. No quick-task plan names the re-request, so the bullet states only
  those two times and names no command.
- L8: `baseRefCandidates` at upstream `next` (`0fa6cf0d3c00691f1cd2a6124e99e5f56a30aa90`, read 2026-12-08) returns
  `GSD_EMITTED_BASE` first when set, else `upstream/next`, `origin/next`, `next`; `test.yml` pins `GSD_EMITTED_BASE` to
  `github.event.pull_request.base.sha`. The tooling section states exactly that.
- L2 (PF-2): confirmed in the installed GSD (`workflows/new-project.md` line 1150, no `--auto`) and at upstream `next`
  (`workflows/new-project.md` line 1156, no `--auto`; no `generate-claude-md ... --auto` match outside tests and the
  changelog).

### Commit trailer

The plan, its gates and the task prompt require `Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`, while the
session attribution reminder names a different model. The plan gate checks the exact Opus 5.5 line, so all three
commits carry it.

## Other discrepancies left unedited

- UP-0024's Local CodeRabbit review section still points at `cr5.log` to `cr7.log` "in the session's scratch
  directory"; the files exist outside the repository, so the statement is true, and the section now says the outputs are
  kept outside the repository.
- UP-0024 describes run 4's first attempt as "refused with Review limit reached"; the saved output of run 4 spans
  16:24:49Z to 16:47:45Z, consistent with the rerun after the reset. Not re-read in detail.

## Verification (verify-touched-modules section 7)

No Kotlin or Gradle file changed, so Qodana and the regression build do not apply. Results on the final HEAD
`76830da` unless noted; the Task 1 and Task 2 gates also passed on the content of `1acc802` and `e7ed01d`.

| Command | Result | Commit |
| ------- | ------ | ------ |
| `mise x -- ./gradlew checkAdrs checkUpstreamRecords checkToolingInventory spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain` | BUILD SUCCESSFUL | 1acc802 (content), e7ed01d (content), 76830da |
| `mise x -- editorconfig-checker` | exit 0 | 1acc802 and e7ed01d content |
| `mise x -- reuse lint` | compliant with REUSE 3.3 | 1acc802 and e7ed01d content |
| `mise x -- typos --isolated --config _typos.toml --force-exclude <changed docs>` | exit 0 | 1acc802 and e7ed01d content |
| `mise x -- vale --no-global --config .vale.ini <changed docs>` | 0 errors, 0 warnings, 0 suggestions | 1acc802 and e7ed01d content |
| `bash <scratch>/thx-work/ci-lint.sh` (every CI Lint step) | `rc=0`; no FAIL line; 13 shell tests ok; renovate config validated | 76830da |
| `git status --porcelain --untracked-files=all` after the last commit | no output | 76830da |
| Task 1 UP-0024 gate script (versions, correction paragraph, old claims gone) | miss=0 | 1acc802 |
| UP-0024 hunk guard: `git diff -U0 2f28aab -- docs/upstream/0024-...md` | hunks only at line 9 and inside the Local CodeRabbit review section (lines 197 to 248 at the base) plus the appended paragraph | 1acc802 |
| docs/tooling.md Upstream pull request review gate (restore, `--version` in block, update ban, record rule, UP-0025 link) | miss=0 | 1acc802 |
| ADR block gate for Task 1 and Task 2 (placement, keys, eight bullets, CodeRabbit last, no credited choice, step pointers) | miss=0 | 1acc802, e7ed01d |
| `git diff --numstat 2f28aab -- docs/adr/0013-...md` | 64 added, 1 removed (the date line); limit 5 | e7ed01d |
| `scripts/adr/shape-check.sh docs/adr/0013-...md \| tail -1` | `shape: FAIL (4)` (unchanged verdict) | 1acc802, e7ed01d |
| Upstream test suites section gate; template gate; no-local-path gate on all five documents | miss=0 | e7ed01d |
| Todo gate (pending, no completed copy, UP-0028 links, state sentence, closing paragraph, no completion field) | miss=0 | 76830da |
| Commit message gates (no issue number, cross-repository reference or URL; Co-Authored-By trailer) for all three messages | pass | before each commit |
| SHA-256 of the installed CodeRabbit binary | `34c1a814...03dc`, equal to the 0.9.7 release binary | after the restore and again at the end |

## Evidence log (Tasks 1 and 2)

Task 1, all times UTC, taken before the restore:

- `MISE_ENV=upstream mise which coderabbit` gave the 0.9.7 install directory binary; `TZ=UTC stat` readings as in PF-1
  above; `grep -c 'New update available'` is 1 for run 1 and 0 for the other six outputs.
- Downloads in a fresh `mktemp -d` folder, never executed: the 0.9.7 darwin-arm64 archive hashed to `3195debaf9c6...2520bd1`,
  equal to the `macos-arm64` checksum of `mise.upstream.lock`; the 0.9.8 archive hashed to `9181f0794...e5fa1e7`, equal to
  its `SHA256SUMS` line; unpacked binaries hashed to `34c1a814...03dc` (0.9.7) and `f808fd29...cbe45` (0.9.8).
- Restore: `MISE_ENV=upstream mise install --force http:coderabbit` once, output "installed 1 tool"; the installed binary
  then hashed to `34c1a814...03dc`. The CodeRabbit CLI itself was never run, `--version` included. `coderabbit update`
  was not run.
- Vendor CLI reference `https://docs.coderabbit.ai/cli/reference.md` read on 2026-12-08: only the `update` command
  (Homebrew note) and no setting that turns the self-update off.

Task 2, GET reads only, none written upstream:

- `gh issue view 5379 -R AxonIQ/AxonFramework`: created 2026-12-06T10:02:51Z; maintainer comments of 2026-12-07T09:27Z
  (asks for a user application example and a shorter text) and 10:03Z (only with a custom `CommandBus`, priority 4); the
  author's comment of 12:13Z states the narrower scenario found by an end-to-end check on 5.4.2.
- `gh pr view 5380 -R AxonIQ/AxonFramework`: created 2026-12-06T22:51:17Z by another contributor, open, title "Complete
  retries when the dispatcher throws" (issue #5379).
- `gh pr view 5374 -R AxonIQ/AxonFramework`: open, draft; only CodeRabbit comments and reviews and the author's draft
  conversion comment.
- `gh issue view 5328 -R AxonIQ/AxonFramework`: the author's proposal of 2026-12-04T17:07Z and the maintainer's replies of
  2026-12-07T08:57Z and 10:44Z described above.
- `gh pr view 7075 -R open-gsd/gsd-core` and `gh api repos/open-gsd/gsd-core/issues/7075/timeline`: CHANGES_REQUESTED review
  by trek-e at 2026-12-07T02:50:31Z, reply comment at 05:50:36Z, `review_requested` for trek-e at 06:02:31Z.
- `gh issue view 7038 -R open-gsd/gsd-core`: the author's scope comment of 2026-12-08T01:10:18Z (three review rounds, each
  finding a new case, and the write defect). `gh issue view 7119`: created 2026-12-08T01:10:05Z, open.
- `git -C <clone> rev-parse upstream/next`, `grep` and `show` for `generate-claude-md`, `baseRefCandidates` and
  `GSD_EMITTED_BASE` as listed under the L2 and L8 facts above. The clone was only read.
- UP-0023 lines 485 to 540, UP-0026 lines 474 to 500, UP-0028 Prior reports and UP-0025 lines 192 to 290 matched the
  claims of the bullets.

## Known Stubs

None.

## Threat Flags

None. Docs only; every GitHub access was a GET.

## Self-Check: PASSED

- Commits present: 1acc802, e7ed01d, 76830da (all ancestors of HEAD, `git rev-list --count 06aaae4..HEAD` is 3).
- Changed files exist: the five documents of the plan and the todo (pending, no copy in completed/).
- The SUMMARY is not committed; the orchestrator handles the docs commit.

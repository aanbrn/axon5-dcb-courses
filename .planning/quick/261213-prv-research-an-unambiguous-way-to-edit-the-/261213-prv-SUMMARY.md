---
phase: quick-261213-prv
plan: 01
subsystem: tooling
tags: [gsd, upstream, generate-claude-md, fingerprint, claude-md]
requires: []
provides:
  - "UP-0034: upstream record of the fingerprint proposal for the managed CLAUDE.md sections, with the evidence, the recommendation, six maintainer questions and an unpublished Enhancement Proposal text"
  - "the todo on an unambiguous way to edit the GSD-managed CLAUDE.md closed with an outcome"
affects: [docs/upstream, .planning/todos]
actuals:
  tokens: 11800
  tasks: 3
  commits: 3
plan_head_before: b26357de24aa7f7ebd8982652789381a308ec172
plan_head_after: 3e51af8de3971722de543e22c514910ab62368ce
tech-stack:
  added: []
  patterns: ["read-only probe of a built upstream worktree with a provenance check against the ref's sources", "CLI scenarios in mktemp -d projects under env -i with an explicit allowlist"]
key-files:
  created:
    - docs/upstream/0034-gsd-claude-md-section-fingerprint.md
    - .planning/todos/completed/2026-12-13-research-an-unambiguous-way-to-edit-the-gsd-managed-claude-md.md
  modified: []
  deleted:
    - .planning/todos/pending/2026-12-13-research-an-unambiguous-way-to-edit-the-gsd-managed-claude-md.md
key-decisions:
  - "Idea 1 in its narrow form: a fingerprint of the normalized section in the start marker, one explicit normalization, a verbatim write, stamped only on sections GSD replaced or judged unedited; the keep marker as an optional addition; the edit workflow as documentation only"
  - "Venue: the Enhancement Proposal form of open-gsd/gsd-core; the text asks one question, whether the fingerprint may live in the start marker or outside the file"
  - "Status open, not draft: the ADR-0013 lifecycle has no draft state and checkUpstreamRecords rejects it"
requirements-completed: [UPS-01, UPS-03]
duration: 75min
completed: 2026-12-13
status: complete
---

# Phase quick-261213-prv Plan 01: An unambiguous way to tell hand edits of the managed CLAUDE.md sections from GSD's output Summary

**A fingerprint of each managed section in its start marker, written verbatim after one normalization, is recorded as UP-0034 with the probe evidence of a build of `03712c37e` and an unpublished one-question enhancement text; the todo is closed. Nothing was published.**

## Performance

- Tasks: 3 of 3 (Task 1 is a tracer with no tracked change, Tasks 2 and 3 each have a commit).
- Commits: see the list below, measured from the ledger in the git directory.

## Accomplishments

- Task 1 (tracer, no commit): the build of `03712c37ea9824d5cc0677c5a31bb6621d4ff6ae` in the read-only worktree was proven
  equal to its sources, the A4 re-spacing probe ran, and three CLI scenarios ran. The tracer gate passed: the verify
  command of the task printed `13`, and the worktree status was empty before and after.
- Task 2: the live upstream state was read with GET only and UP-0034 was written with the evidence, the recommendation
  and the six maintainer questions.
- Task 3: the upstream text was drafted as one verbatim block that fills the ten fields of the Enhancement Proposal form,
  and the todo was moved to `completed/` with an outcome.

## Probe output (Task 1)

The scratch probe lives in the gitignored `build/261213-prv-probe/` and was not committed. Output of
`bash build/261213-prv-probe/run.sh <read-only worktree>`, lines of the CLI cases cut to the answer that matters:

```text
GUARD head=03712c37ea9824d5cc0677c5a31bb6621d4ff6ae
PROVENANCE markdown-line-diff EQUAL
PROVENANCE profile-output EQUAL
PROVENANCE shell-command-projection EQUAL
PROVENANCE-TOTAL equal=298 diff=0 missing=0
A4 n=20 pass1_keeps_hand=true pass2_changed=false pass2_keeps_hand=true
A4 n=120 pass1_keeps_hand=true pass2_changed=true pass2_keeps_hand=false
A4-BOUNDARY pass2_first_change=101 pass1_first_rewrite=200 max_scoped_edit_distance=400
MARKER changed_with_prior=false changed_without_prior=true
CRLF normalizes_back=false
CONTROL regular_hand marker_changed_without_prior=false crlf_normalizes_back=true
VERBATIM unchanged=true
CLI S1 message=Generated 3/6 sections. Fallback: project, skills. Skipped (manually edited): conventions. skipped=conventions kept=n/a path_inside=yes
CLI S2 message=Generated 4/6 sections. Fallback: project, skills. skipped=- kept=no path_inside=yes
CLI S3 message=Generated 3/6 sections. Fallback: project, skills. Skipped (manually edited): conventions. skipped=conventions kept=yes path_inside=yes
ENTRY gsd-core/workflows/new-project.md:1163 auto=no
WORKTREE-STATUS unchanged
```

- A4 holds on the ref: with 120 pairs pass 2 changes a document whose pass 1 kept the hand text, and it re-spaces the
  hand text. Boundaries: pass 2 first changes the document at 101 pairs, pass 1 first rewrites the hand text at 200.
- The `MARKER` and `CRLF` lines of the plan's construction are confounded: without a prior the normalizer re-spaces the
  irregular hand text of the probe. The added `CONTROL` line repeats both with regular hand text and both are unchanged,
  which agrees with the research. The record says so.
- Entry points at the ref: only `gsd-core/workflows/new-project.md` line 1163 (`gsd_run query generate-claude-md --output
  "$INSTRUCTION_FILE"`, no `--auto`). No workflow, command or agent file passes `--auto`; the ruling on #7107 is not yet
  shipped.

## Live upstream reads of 2026-12-13 (GET only)

Every `gh` call was `gh api --method GET`; every `curl` was `curl -sS --get`. No `gh issue`, `gh pr`, `gh api graphql`
or write verb ran.

| Read | Result |
| ---- | ------ |
| `gh api --method GET repos/open-gsd/gsd-core` | default branch `next`, `has_discussions` true |
| `.../contents/.github/ISSUE_TEMPLATE?ref=next` | `bug_report.yml`, `chore.yml`, `config.yml`, `docs_issue.yml`, `enhancement.yml` (`436ee9b3`), `feature_request.yml` |
| `.../contents/.github/DISCUSSION_TEMPLATE?ref=next` | 404, so no category has a form |
| `.../contents/.github/ISSUE_TEMPLATE/config.yml` | `blank_issues_enabled: false`; contact links to Discussions and Discord, and a banner link "v1.31.0 not on npm yet" |
| `.../contents/.github/ISSUE_TEMPLATE/enhancement.yml` | ten fields, in the order the draft follows; labels `enhancement`, `needs-review` |
| `.../contents/.github/ISSUE_TEMPLATE/feature_request.yml` | labels `feature-request`, `needs-review` |
| `.../contents/CONTRIBUTING.md?ref=next` | Enhancement: improves an existing feature, no new commands, workflows or concepts, waits for `approved-enhancement`; Feature: "Discuss first", waits for `approved-feature` |
| `curl --get .../discussions` and `.../discussions/categories/ideas` | categories announcements, eos-registry, general, ideas, polls, q-a, show-and-tell; latest Ideas topics 5385, 5264, 3837, 3759 have 0 comments, newest activity 2026-10-14 |
| `curl --get .../discussions?discussions_q=<term>` for `CLAUDE.md`, `generate-claude-md`, `fingerprint` | 3, 6 and 1 topics, none about section ownership |
| `.../issues/<n>` for 7103, 7037, 7038, 7040, 7107, 7119, 6159, 7129, 1098, 3689, 3828, 5036 | states and labels as the record gives them; #7129 is new since planning and unrelated |
| `.../pulls/7103`, `.../pulls/7103/reviews` | open, head `03712c37e`, merge state `blocked`; one review, CHANGES_REQUESTED, 2026-12-10, of an older head |
| `.../releases/latest`, `.../tags`, `.../contents/package.json?ref=next` | v1.25.0 (2026-12-12), `next` at `f39554d3` is 1.25.0 |
| `.../contents/src/profile-output.cts` at v1.25.0 and at `next` | `detectManualEdit`, no `classifyAutoSection`; the function exists only on the #7103 head |
| `search/issues` with `q=repo:open-gsd/gsd-core <term>` for fingerprint, checksum, sha256, "manually edited", hand-edited, "managed section", generate-claude-md, "keep marker", "do not edit" | totals 154, 25, 69, 5, 339, 11, 1702, 45, 156; no result proposes a hash, a keep marker or an edit workflow for `CLAUDE.md` |
| `.../issues/{7186,7154,7139,7135,7134}` and their `events` | `approved-enhancement` came within about an hour to three days |
| `.../contents/.out-of-scope?ref=next` | `claude-md-direct-edit-carve-out.md` present |

Where the live read differs from the plan: the latest release is still v1.25.0, but `config.yml` on `next` now carries a
banner link about v1.31.0 not being on npm, which does not match the tags (latest tag v1.25.0); it has no bearing on the
text and the record does not mention it. #7129 is a new open `confirmed-bug` about `--output` as a FIFO, unrelated and
listed in the record only for completeness.

## Venue and why

The Enhancement Proposal form (`enhancement.yml`, blob `436ee9b3`, unchanged since planning). CONTRIBUTING sends an
improvement of existing behavior straight to it and answers it with `approved-enhancement` or a close, blank issues are
off, and the Ideas category has no comment on its latest topics while five recent enhancement issues were approved within
about an hour to three days. The fallback rule did not apply.

## Reader line of the upstream text

A GSD maintainer who knows `generate-claude-md`, its markers and the review of #7103, has not seen this repository,
reads a proposal in the enhancement queue and asks first what goes wrong for a user today and what exactly would change
in the file and in the write.

The six questions of "Check before showing a draft" were answered on the text, all yes: the first paragraph of Current
behavior names the command and the message; the fingerprint arrives in Proposed behavior; the block holds one question
mark outside the labels; the analysis, the prior art and the other five questions stay in the record; the terms are
explained at first use (the canonical form of the #7103 contract is spelled out inline).

## Paths created or removed

- Created: `docs/upstream/0034-gsd-claude-md-section-fingerprint.md`,
  `.planning/todos/completed/2026-12-13-research-an-unambiguous-way-to-edit-the-gsd-managed-claude-md.md`.
- Removed: `.planning/todos/pending/2026-12-13-research-an-unambiguous-way-to-edit-the-gsd-managed-claude-md.md`.

Name-status of the commit that closes the todo, `72a28a59` (`git show --name-status --no-renames --format= 72a28a59`):

```text
A	.planning/todos/completed/2026-12-13-research-an-unambiguous-way-to-edit-the-gsd-managed-claude-md.md
D	.planning/todos/pending/2026-12-13-research-an-unambiguous-way-to-edit-the-gsd-managed-claude-md.md
M	docs/upstream/0034-gsd-claude-md-section-fingerprint.md
```

## Commits

- `a6b67a72`: docs(quick-261213-prv): record UP-0034, the fingerprint of managed CLAUDE.md sections (Task 2)
- `72a28a59`: docs(quick-261213-prv): draft the upstream text of UP-0034 and close the CLAUDE.md edit todo (Task 3)
- `3e51af8d`: docs(quick-261213-prv): keep the verbatim upstream block of UP-0034 in a four-backtick fence (fix of Task 3, see deviation 6)

Task 1 made no commit. `git rev-list --count` from the ledger base `b26357de` to HEAD prints 3.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] The provenance check covered the subdirectories of `src/`**
- **Found during:** Task 1
- **Issue:** the first run of the probe compared only the file name of each source and reported 29 files as missing,
  because the sources in `src/<subdirectory>/` build to `gsd-core/bin/lib/<subdirectory>/`.
- **Fix:** the probe maps the path below `src/` to the built path. The check now covers all 298 non-declaration
  `src/**/*.cts` files (the plan counted 269 top-level ones) and all are equal.
- **Files modified:** the scratch probe only, untracked.
- **Commit:** none.

**2. [Rule 2 - Missing critical] A control line for the marker and CRLF probes**
- **Found during:** Task 1
- **Issue:** `MARKER changed_without_prior` and `CRLF normalizes_back` came out `true` and `false`, but with irregular
  hand text the whole-document re-spacing of a no-prior normalization is the cause, not the attribute or the CRLF
  conversion. Reporting them as measured would have misstated the marker probe.
- **Fix:** the probe prints an extra `CONTROL` line with regular hand text; the record reports both.
- **Files modified:** the scratch probe only, untracked.
- **Commit:** none.

**3. [Rule 3 - Blocking] Vale spelling errors in the record**
- **Found during:** Task 2 commit (pre-commit hook)
- **Issue:** Vale rejected `gitignored`, `Bazel`, `dpkg`, `conffiles`, `JHipster`, `doctoc`, `reflows` and
  `unfingerprinted`. The first commit attempt was refused by the hook and nothing was committed.
- **Fix:** the words were rephrased or put into code spans, at their cause, with no vocabulary or rule change.
- **Files modified:** `docs/upstream/0034-gsd-claude-md-section-fingerprint.md`
- **Commit:** the Task 2 commit.

**6. [Rule 1 - Bug] Prettier collapsed the four-backtick fence of the upstream block**
- **Found during:** the final self-check after the Task 3 commit
- **Issue:** `spotlessApply` rewrote the fence of the verbatim block to three backticks, because the block had no inner
  fenced code, so the acceptance greps for the four-backtick block returned 0 and 0.
- **Fix:** the start-marker example in Proposed behavior is now a fenced `text` example, as the form's own placeholders
  use, so the block needs and keeps the four-backtick fence; the greps now print 1 and the 10 labels.
- **Files modified:** `docs/upstream/0034-gsd-claude-md-section-fingerprint.md`
- **Commit:** `3e51af8d`

**4. [Attribution] Commit trailer**
- The task constraints name `Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`; the attribution rule of this
  session names `Claude Sonnet 5.5`, which is the model that ran. The commits carry the Sonnet 5.5 line.

**5. [Status] The record has status `open`, not `draft`**
- As the plan states: the ADR-0013 lifecycle has no `draft` state.

## Hand-over to the orchestrator

Pending with the orchestrator, none done here: the independent reviews of the upstream text (a fresh agent and Codex,
each with a fact pass and a reader pass, `docs/tooling.md` "Reviews"), the repeated search right before the text goes to
the author, and the author's approval and choice of publication time. No `gh` command ran in Task 3 and nothing was
posted, commented, reacted to or labelled.

## Verification

- `bash build/261213-prv-probe/run.sh <read-only worktree>`: exit 0, the Task 1 verify count printed 13; before and after,
  `git status --porcelain` of this worktree and of the read-only worktree were empty and `git diff --name-only --
  .claude/CLAUDE.md` printed nothing.
- `mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain`: BUILD SUCCESSFUL, on the staged content of
  each of the two commits.
- `mise x -- scripts/lint.sh`: 12 steps, 12 passed, 0 failed, 0 skipped, 0 partial, run on `72a28a59` and run again after the last commit (`3e51af8d`): 12 steps, 12 passed, 0 failed, 0 skipped, 0 partial.
- Acceptance greps of Tasks 2 and 3 (front matter 6, sections 7, no Contract or CodeRabbit section or comment block, at
  least five subsections, block field labels 10, one question mark, one footer, no repository link or local path,
  `$HOME`, the user name and e-mail patterns 0) all printed the expected values.
- No Kotlin or Gradle file changed, so the module checks, `koverVerify` and Qodana do not apply to this unit.

## Known Stubs

None.

## Threat Flags

None.

## Self-Check: PASSED

## Reviews and publication (orchestrator, 2026-12-13)

Two review rounds of the upstream text (fact pass and reader pass, each by a fresh agent and by Codex; one fresh fact
pass was cut off by a network failure and rerun) changed the design rules and the limits; the record lists each
change. The author approved the text, and it was posted as open-gsd/gsd-core#7206; the record is `reported`.

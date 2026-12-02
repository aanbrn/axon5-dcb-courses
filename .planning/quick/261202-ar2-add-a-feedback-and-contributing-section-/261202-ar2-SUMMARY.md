---
phase: quick-261202-ar2
plan: 01
subsystem: docs
tags: [contributing, readme, openssf-best-practices, governance]
requires: []
provides:
  - ".github/CONTRIBUTING.md contributing guide recognised by GitHub"
  - "README Feedback and contributing section, clone sentence and quick-start link"
  - "Best Practices answers with final URLs (interact, contribution, contribution_requirements Met)"
affects: [docs/tooling.md, governance/governed-paths.txt, .github/labels.yml]
tech-stack:
  added: []
  patterns: ["absolute blob/main links in .github/ community files"]
key-files:
  created:
    - .github/CONTRIBUTING.md
  modified:
    - README.md
    - docs/tooling.md
    - governance/governed-paths.txt
    - .github/labels.yml
    - .planning/quick/261202-ar2-add-a-feedback-and-contributing-section-/CII-ANSWERS.md
decisions:
  - "The contributing guide lives at .github/CONTRIBUTING.md (GitHub reads .github/ first, Vale lints it, governed through .github/**)"
metrics:
  completed: 2026-12-02
status: complete
requirements: [GH-03]
actuals:
  tokens: 12000
  tasks: 3
  commits: 3
plan_head_before: 90248ff3989e1f529779a45e31c87868db787776
plan_head_after: fee0f7b6ed29fe1c46a408e94c5a69571f68c7aa
---

# Phase quick-261202-ar2 Plan 01: Contributing guide and README feedback section Summary

A contributing guide at `.github/CONTRIBUTING.md` and a "Feedback and contributing" section in the README close the
OpenSSF Best Practices criteria `interact`, `contribution` and `contribution_requirements`; the tooling notes, the
governance comments and the prepared answers are consistent with the result. Nothing was pushed and no badge was added.

## Commits

| Task | Commit | Message |
| ---- | ------ | ------- |
| 1 | 553e99e | docs(quick-261202-ar2): add the contributing guide and a feedback section to the README |
| 2 | 8e166a9 | docs(quick-261202-ar2): record the contributing guide in the tooling notes and governance comments |
| 3 | fee0f7b | docs(quick-261202-ar2): update the Best Practices answers for the contributing guide |

Base: `90248ff` (the plan commit, which descends from `39ecc93`). `git rev-list --count 90248ff..HEAD` is 3.

## What changed

- `.github/CONTRIBUTING.md` (new): six sections (bug and enhancement reports, vulnerability reports, environment,
  process, requirements, licence of contributions). Every link is an absolute `blob/main` or `tree/main` URL.
- `README.md`: a clone sentence and the `docs/quick-start.md` link in Quick start, and the new
  `## Feedback and contributing` section with the issue tracker, the security policy and the guide. No badge.
- `docs/tooling.md`: a `Contributing guide.` bullet at the end of Notes.
- `governance/governed-paths.txt` and `.github/labels.yml`: comment lines only (entry count of the governed list
  unchanged at 90; no label entry changed).
- `CII-ANSWERS.md`: final URLs, the three rows Met, Basics 13/13/0/0, Total 67/55/3/9, G-1 and G-2 marked addressed.

## Verification

Commit ids are those of this branch. Tasks 1 and 2 checks ran on the content that the named commit contains (the files
were staged unchanged between the check and the commit; the pre-commit hook of each commit also ran format, gitleaks,
reuse, typos and vale on the staged files).

| Command | Result | Commit |
| ------- | ------ | ------ |
| `mise x -- vale --no-global --config .vale.ini --output=line README.md .github/CONTRIBUTING.md` | no alert (first run flagged `ci` and `perf` as spellings; fixed by putting the commit types in code spans) | 553e99e |
| `mise x -- typos --isolated --config _typos.toml --force-exclude README.md .github/CONTRIBUTING.md` | exit 0 | 553e99e |
| `mise x -- ./gradlew spotlessCheck --console=plain` | BUILD SUCCESSFUL | 553e99e |
| `mise x -- editorconfig-checker` | exit 0 | 553e99e |
| `mise x -- reuse lint` | compliant, 956/956 files | 553e99e |
| Task 1 text gates (the plan's verify block, with `git ls-files` replaced by a precomputed tracked-file list) | ALL PASSED: single contributing file, headings, 20 required strings, no e-mail, no planning vocabulary, no relative link, no long line, every path and anchor resolves, README links and no badge | 553e99e |
| `mise x -- vale --no-global --config .vale.ini --output=line docs/tooling.md` | no alert | 8e166a9 |
| `mise x -- typos --isolated --config _typos.toml --force-exclude docs/tooling.md` and the same for `governance/governed-paths.txt` | exit 0 | 8e166a9 |
| `mise x -- ./gradlew checkClaudeAskRules checkToolingInventory spotlessCheck --console=plain` | BUILD SUCCESSFUL | 8e166a9 |
| `scripts/governance/test-*.sh` (4 scripts, each run with `bash`) | 65, 169, 176 and 25 passed, 0 failed | 8e166a9 |
| `mise x -- editorconfig-checker` | exit 0 | 8e166a9 |
| `git diff -U0 39ecc93 -- governance/governed-paths.txt` and `-- .github/labels.yml` | only `#` lines added or removed in both | 8e166a9 |
| `mise x -- actionlint` | exit 0 | fee0f7b |
| `mise x -- zizmor --no-progress --offline .github/workflows .github/actions` | no findings (5 ignored, 6 suppressed); see Deviations | fee0f7b |
| `git ls-files -z '*.sh' \| xargs -0 -r mise x -- shellcheck` | exit 0 | fee0f7b |
| `mise x -- editorconfig-checker` | exit 0 | fee0f7b |
| `mise x -- reuse lint` | compliant | fee0f7b |
| `git ls-files -z \| xargs -0 -r mise x -- typos --isolated --config _typos.toml --force-exclude` | exit 0 | fee0f7b |
| `git ls-files -z -- '*.md' \| xargs -0 -r mise x -- vale --no-global --config .vale.ini` | exit 0, no alert | fee0f7b |
| Renormalisation check (`git add --renormalize .` and `git diff --cached --exit-code --stat` on a copy of the index) | exit 0 | fee0f7b |
| `mise x -- renovate-config-validator --strict renovate.json5` | exit 0, "Config validated successfully" | fee0f7b |
| `docker compose config --quiet` | exit 0 | fee0f7b |
| `git ls-files -z -- 'scripts/test-*.sh' 'scripts/*/test-*.sh' \| xargs -0 -r -n1 bash` | exit 0, 11 scripts, every one `0 failed` | fee0f7b |
| `mise x -- ./gradlew checkToolingInventory checkClaudeAskRules spotlessCheck --console=plain` | BUILD SUCCESSFUL | fee0f7b |
| `mise x -- vale --no-global --config .vale.ini --output=line README.md .github/CONTRIBUTING.md docs/tooling.md` | exit 0, no alert | fee0f7b |
| Task 3 text gates (the plan's verify block, `git ls-files` replaced by a tracked-file list) | ALL PASSED: no root contributing URL, anchors and paths resolve, Basics and Total rows, no open verdict in the three rows | fee0f7b |
| `git diff --name-only 39ecc93..HEAD` | only README.md, `.github/CONTRIBUTING.md`, `docs/tooling.md`, `governance/governed-paths.txt`, `.github/labels.yml`, `261202-ar2-PLAN.md`, `CII-ANSWERS.md` | fee0f7b |
| protected-file diff (security policy, template, workflows, actions, rulesets, settings, `.vale.ini`, `_typos.toml`, `REUSE.toml`, `.planning/REQUIREMENTS.md`, `docs/adr`, `docs/event-model`, `docs/catalogues`, `tooling`) | empty | fee0f7b |

Not run, with reason: the architecture suite (no file it reads changed, shown by the empty protected-file diff) and
Qodana (no Kotlin or Gradle file changed; verify-touched-modules sections 2 and 3).

## Deviations from Plan

**1. [Environment] zizmor ran offline, not with `GH_TOKEN`.** The worktree sandbox refuses any command that runs
`gh auth token` together with another command, so the plan's
`GH_TOKEN="$(gh auth token)" mise x -- zizmor --no-progress .github/workflows .github/actions` could not run. The
offline run reports no findings, and `.github/workflows` and `.github/actions` are unchanged on this branch (empty
protected-file diff), so the online audits would see the same files that pass on `main`. Rerun the plan's command from
the main checkout after the merge if full parity is wanted.

**2. [Environment] Gate commands that mix `git` with other commands were split.** The same sandbox refused compound
`git` commands, so the plan's two text-gate blocks ran as scripts over a precomputed `git ls-files` list. The checks are
the plan's own checks. A single-file typos run on `.github/labels.yml` was also refused; the full-tree typos run and the
pre-commit hook of commit 8e166a9 covered that file.

No Rule 1-3 fixes were needed beyond the Vale wording fix described in the table.

## Governed files of the branch

`.github/CONTRIBUTING.md` (new), `.github/labels.yml` and `governance/governed-paths.txt` (comments only). The merge
hook asks the author, and the pull request needs the `governance-approved` label. The Labels workflow runs its dry run
on the pull request, and its sync on `main` changes nothing (no label entry changed).

## Choices for the author to review in the governed diff

- The location `.github/CONTRIBUTING.md`: GitHub reads `.github/` first and links the file from the new issue and pull
  request pages, the Contributing tab and the sidebar; it matches `.github/SECURITY.md`; Vale already lints
  `.github/**/*.md`; and `.github/**` is governed, so a pull request cannot misstate the merge rules or redirect
  vulnerability reports without the label.
- Absolute `blob/main` links throughout, because GitHub renders the file outside the blob view too.
- "Issue first" for anything beyond a small fix, and always for a new dependency, tool or change to the build, CI or
  checks.
- The statement that no contributor licence agreement and no sign-off line is required (inbound = outbound under MIT).
- The suppression rule for contributors: a suppression needs the maintainer's agreement and its reason next to it.
- The guide does not claim a CI check of commit messages (none exists); Conventional Commits are stated as the
  convention.
- The first Qodana run is described as "takes a while" (no duration), because the plan's "about half an hour" figure is
  not recorded in the repository.
- The reworded labels comment: community labels stay with the later issue-forms work.

## Observation without action

The pull request template's comments mention the internal requirements file and roadmap phases; an outside contributor
writes `n/a` there, as the guide says.

## Requirements

GH-03 stays pending (CODE_OF_CONDUCT, SUPPORT and CODEOWNERS remain); this task delivers its CONTRIBUTING clause only.
Nothing was pushed and no badge was added.

## STATE.md decision line for the orchestrator

`[Quick 261202-ar2]: the contributing guide lives at .github/CONTRIBUTING.md (GitHub reads .github/ first, Vale lints it, governed through .github/**), with absolute blob/main links like the security policy; the README links it, the issue tracker and the security policy.`

## Follow-ups for the author after the merge (not acted on)

- The repository page shows the Contributing tab and sidebar link, and
  `gh api repos/aanbrn/axon5-dcb-courses/community/profile --jq .files.contributing` is not null.
- Register the project on the OpenSSF Best Practices site and paste the answers from `CII-ANSWERS.md`, then add the
  badge in a separate change.

## Known Stubs

None.

## Threat Flags

None. The change adds documentation and comments only; no endpoint, auth path or schema changes.

## Self-Check: PASSED

- `.github/CONTRIBUTING.md`, `README.md`, `docs/tooling.md`, `governance/governed-paths.txt`, `.github/labels.yml` and
  `CII-ANSWERS.md` exist in the worktree.
- Commits 553e99e, 8e166a9 and fee0f7b are ancestors of HEAD.

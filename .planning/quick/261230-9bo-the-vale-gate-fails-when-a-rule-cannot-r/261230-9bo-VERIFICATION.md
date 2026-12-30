---
phase: quick-261230-9bo
verified: 2026-12-30T02:36:59Z
status: passed
score: 8/8 must-haves verified
covered_files:
  - .claude/skills/update-dependencies/SKILL.md
  - .planning/quick/261230-9bo-the-vale-gate-fails-when-a-rule-cannot-r/261230-9bo-PLAN.md
  - .planning/quick/261230-9bo-the-vale-gate-fails-when-a-rule-cannot-r/261230-9bo-SUMMARY.md
  - .vale.ini
  - NOTICE
  - REUSE.toml
  - config/vale/README.md
  - config/vale/styles/Google/AltText.yml
  - config/vale/styles/Google/AltTextLength.yml
  - config/vale/styles/Google/CodeLineLength.yml
  - config/vale/styles/Google/CodeOmissions.yml
  - config/vale/styles/Google/FileTypes.yml
  - config/vale/styles/Google/LinkText.yml
  - config/vale/styles/Google/ListCapitalization.yml
  - config/vale/styles/Google/Ordinal.yml
  - config/vale/styles/Google/PhoneNumbers.yml
  - config/vale/styles/Google/Placeholders.yml
  - config/vale/styles/Google/Slashes.yml
  - config/vale/styles/Google/Spelling.yml
  - config/vale/styles/Google/TableHeadingPunctuation.yml
  - config/vale/styles/Google/TableHeadings.yml
  - config/vale/styles/Google/UIElements.yml
  - config/vale/styles/Google/UILabels.yml
  - config/vale/styles/Google/We.yml
  - docs/adr/0019-prose-linting-and-spell-checking.md
  - docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md
  - docs/upstream/0029-gsd-claude-md-special-output-target.md
  - docs/upstream/0033-gsd-commit-drops-file-deletion.md
  - scripts/lint.sh
  - scripts/test-lint.sh
covered_digest: "v4:sha256:51f88bbe4ba8cb022d617a5bdc30931eb4ea2039ab08e893497688e8497aa9d7"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: gaps_found
  previous_score: 6/8
  gaps_closed:
    - ".vale.ini and the update-dependencies skill say what is true of Vale 3.33.1 about why no suggestion-level rule stays at its level"
    - "What ADR-0019 says about Vale and its gate is true"
  gaps_remaining: []
  regressions: []
---

# Quick Task 261230-9bo: Verification Report

**Goal:** The Vale step fails when a rule or a setting cannot run, the vendored Google style is release v0.8.0 byte for
byte, and each of its 14 new rules has a level with a true reason.
**Verified:** 2026-12-30T02:36:59Z, on `fbd153d9` (before that on `4064b8f6`) (first verification on `d824dbdb`; the task is `58ae0408..3d1f8947`)
**Status:** passed
**Re-verification:** Yes, after gap closure

Both gaps are closed. `2ebacb06` changes texts only: `.vale.ini` comments, step 5 of the skill, one paragraph of ADR-0019
and the SUMMARY. The settings of `.vale.ini`, without comments and order but with their sections, equal those of
`d824dbdb`, 41 lines, so the set of levels did not change. The second pass raised N10 to N12, which `4064b8f6` closes.

`d4bc72c3` only moves the line breaks of the header comment of `.vale.ini`, one line of which was longer than the line
width. Its words and the settings are the same, no line of the file is longer than 120 characters, and editorconfig,
typos, vale and claude-md pass on it.

`4064b8f6` changes the `Ordinal` comment of `.vale.ini`, step 5 of the skill and two places of the SUMMARY. The settings
are still equal and no line of `.vale.ini` is longer than 120 characters; editorconfig, reuse, typos, vale, claude-md
and link-cycles pass on its content.

**The merge of main, `fbd153d9`.** It brings #381 and #382. Both sides touched two files:

- The update-dependencies skill merged without a conflict and holds both changes: step 5 of this task, and #382's
  citation of ADR-0050 for the Renovate rebase rule.
- `.planning/STATE.md` had a conflict. Its resolution is the only difference from an automatic merge. The table keeps the
  rows of both sides; the fields that hold one value name this task.

No text that #381 or #382 changed speaks of Vale, the prose gate or the levels in a way that bears on this task. Vale on
the nine documents in its scope that the merge changed, `docs/local-runtime.md` included, reports one warning, the older
`Google.Ranges` one of ADR-0050, which moved from line 76 to line 98. The orchestrator ran typos, vale, editorconfig,
reuse, claude-md, link-cycles, link-anchors, `checkAdrs` and `spotlessCheck` on `fbd153d9`; they were not repeated.

## Observable Truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | The vale step fails on a timed-out rule and on a missing rule, for all files and with `--staged`; without `--no-skip` the same trees pass | VERIFIED | Scratch clone, real Vale 3.33.1, see Spot-Checks. `lint.sh` did not change since. ADR-0019 now states the limit of the hook |
| 2 | The 53 files have the blob ids of the tag commit of v0.8.0, and the README checksum is that of `Google.zip` | VERIFIED | SHA-256 `b30d78b6...`; index and working-tree blob ids equal the 53 of `ec1d265d`; the tag points at that commit; the file names equal those of the zip, so no file of v0.7.2 is left over |
| 3 | Only `config/vale/README.md` names the pinned release; ADR-0019 names a release only as history | VERIFIED | `git grep` finds `v0.7.2` outside planning only in ADR-0019, in the choice at adoption and the research record |
| 4 | The 14 new rules have levels (4 default warnings, 2 raised, 8 off), each raised or switched-off one has a comment, no suggestion-level rule runs unseen | VERIFIED | All 19 suggestion-level rules, older ones included, are `NO` or `warning`; the 14 comments were checked against the rule files and tried on the documents (notes N3, N4); the levels are unchanged on `2ebacb06` |
| 5 | The new warnings report nothing on the tracked files, and UP-0033 shows its commit message as one code span | VERIFIED | Vale over all files: 0 errors, the 5 older warnings (We, Ranges, FirstPerson), 115 files, the merge of main included, again on `2ebacb06`. The span stands on one line and no line starts with `<title>`; the GitHub rendering was not called |
| 6 | What ADR-0019 says about Vale is true of 3.33.1, and an open todo holds the review | VERIFIED | Probes confirm `IgnoredPaths`, front matter and `TokenIgnores`, code spans, the two-second skip and the failure above three files; the digest pin is in upstream commit `159a4a83`. The Confirmation now says that the `vale` step fails and that the hook runs Vale only for a staged Markdown file, which is what the clone showed. The todo exists and its facts hold |
| 7 | The full lint passes on the final commit | VERIFIED | Taken from the orchestrator for `84e4974d`, not repeated as a whole. On the content of `4064b8f6` the steps editorconfig, reuse, typos, vale, claude-md and link-cycles pass; the steps listed above for `fbd153d9` passed by the orchestrator; the whole lint on the final commit is the orchestrator's |
| 8 | The other statements the change makes about Vale are true (`.vale.ini`, the update skill) | VERIFIED | The header says that `MinAlertLevel` leaves a suggestion-level rule out without a word, which the measurement below shows; the skill points to the header and no longer says that the rule runs |

**Score:** 8/8

## Measured: a suggestion-level rule below MinAlertLevel does not run

A probe rule whose pattern runs into the time limit, with `--no-skip`:

| Level of the rule | MinAlertLevel | Result |
| --- | --- | --- |
| error or warning | warning | fails, `match timed out after 2s` |
| suggestion, or set to `suggestion` by name | warning | passes at once |
| suggestion | suggestion | fails |

The same result came for the scopes `raw`, `raw & doc(pre)`, `list`, `alt`, `table.header` and `text`, and for the types
existence, substitution, conditional and occurrence.

What the planning step saw is real but is something else. With `CodeLineLength` left at its hidden level, Vale reports
7 `Vale.Spelling` errors on UP-0033 as it was at `c3c22b3f`, and none with the rule off, while `CodeLineLength` itself
reports nothing. So a hidden rule with a code block selector can still change how Vale reads a file. That does not make
its pattern run, and it cannot time out. This was the ground of gap 1, closed on `2ebacb06`.

## Required Artifacts and Key Links

`verify.artifacts` passes 4 of 4 and `verify.key-links` 3 of 3. `lefthook.yml` runs
`scripts/lint.sh --staged typos vale`, which I also exercised through a real commit in the clone. Level 4 (data flow)
does not apply.

## Behavioral Spot-Checks

From the first verification; `lint.sh`, its test and the settings are unchanged since. All in a scratch clone of the lane, with the real hook installed by `lefthook install` and the format job excluded.

| Case | Entry point | Result | Status |
| --- | --- | --- | --- |
| Clean tree | `lint.sh typos vale` | exit 0 | PASS |
| `Google.Jargonn = NO` | `lint.sh vale` | exit 1, E201 | PASS |
| The same with a staged Markdown file | `--staged vale`, `git commit` | both fail, no commit | PASS |
| The same, only `.vale.ini` staged | `git commit` | passes, commit made | as ADR-0019 now says |
| Slow rule at level error | `lint.sh vale`, `--staged`, `git commit` | all fail, no commit | PASS |
| Slow rule without `--no-skip` | `lint.sh vale`, `--staged` | pass with W101 | PASS |
| Missing rule without `--no-skip` | `lint.sh vale` | passes with W101 | PASS |
| Unknown key, level, style, vocabulary, rule in a section | `vale --no-skip` | each exits 2 | PASS |
| `test-lint.sh` with `--no-skip` removed from `lint.sh` | `bash scripts/test-lint.sh` | 175 passed, 2 failed, the two vale cases | PASS |

Probes: no `scripts/*/tests/probe-*.sh` is declared for this task.

## Counts behind the level table

With every rule switched on, on the documents of `c3c22b3f`, the counts of the SUMMARY come out again: 1,218 (37),
157 (38), 48 (16), 3 (3), 1 (1), 3 (2) and zero for the rest; 202 code blocks, 148 of them `markdown` or `text`.

The table is understandable without the plan. "task 3" is gone and the example of a label stands as "Inspections".

## The other documents

| Artifact | Result |
| --- | --- |
| UP-0029 heading "Where `stdout` goes" | Same meaning: the rows are what the child's `stdout` is |
| ADR-0035 headings | Only first letters changed |
| UP-0033 | Same words, new line breaks |
| `NOTICE`, `REUSE.toml`, `config/vale/README.md` | True; 50 rules of the four types; `reuse` passes |
| New todo | True; STATE.md lists it |

## Review questions of ADR-0029

Asked about each whole artifact that the change creates or changes; the vendored style is upstream bytes and is left out.

| Artifact | 1 purpose | 2 one owner | 3 links | 4 name | 5 place |
| --- | --- | --- | --- | --- | --- |
| `scripts/lint.sh`, `scripts/test-lint.sh` | yes | yes | yes | yes | yes, beside the existing step and its cases |
| `.vale.ini` | yes | yes, ADR-0019 owns the severity rule | yes | yes | yes |
| update-dependencies skill | yes | yes, it points to the header | yes | yes | yes, among the steps of the same update |
| ADR-0019 | yes | **no**, N2 | yes | yes | yes |
| ADR-0035, UP-0029, UP-0033 | yes | yes | yes | yes | nothing moved |
| `config/vale/README.md`, `REUSE.toml`, `NOTICE` | yes | yes | yes | yes | the pin now stands in the README alone |
| New todo | yes | yes | yes | yes | yes, `.planning/todos/pending/` like its neighbours |

## Other findings

| ID | Severity | State | Finding |
|----|----------|-------|---------|
| N1 | Warning | Closed | The rule on suggestion levels stood in `.vale.ini` and in the skill with no owner named |
| N2 | Info | Declined: older than the task | The Severity list of ADR-0019 repeats the levels of `.vale.ini` |
| N3 | Info | Declined: advisory warning on a real place | `UIElements` reports any "toggle the" |
| N4 | Info | Declined: advisory warning on a real place | `Placeholders` reads code blocks and code spans |
| N5 | Info | Closed | The `CodeLineLength` comment left out the code samples |
| N6 | Info | Closed | `Timeless`, `ExcessiveClaims` and `Jargon` stood under another rule's comment |
| N7 | Info | Closed | The `Ordinal` comment spoke of capacity examples only |
| N8 | Info | Declined: older than the task. The other branch of `docs/tooling.md` has merged as #382 and kept the sentence | "Severity" of the page promises a reason for each warning |
| N9 | Info | Declined: older; ADR-0019 now says it | The hook runs no Vale for a commit without Markdown |
| N10 | Warning | Closed | The `Google.Ordinal` comment said that the documentation writes ordinals with numerals, while most stand in words. It now says that the rule wants every ordinal spelled out and that larger ones stand as numerals |
| N11 | Info | Closed | Step 5 of the skill named the severity rule of ADR-0019 for changed rules only. It now names it for new and changed rules, and the header for a suggestion-level one |
| N12 | Info | Closed | The SUMMARY table left out the code samples, and its new section counted `CodeLineLength` among the older comments |

No `TBD`, `FIXME` or `XXX` marker was added.

## Requirements Coverage

| Requirement | Status | Evidence |
| --- | --- | --- |
| CICD-08 | SATISFIED | The gate runs in the hook and in the Lint step with the vendored style and fails on a rule that cannot run |

## Human Verification

None. Whether each level fits the house style is the author's judgment at the pull request, which its
`governance-approved` label already asks for.

---

_Verifier: Claude (gsd-verifier)_

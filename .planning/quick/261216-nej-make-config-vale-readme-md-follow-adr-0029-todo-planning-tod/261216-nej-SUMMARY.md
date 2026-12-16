---
phase: quick-261216-nej
plan: 01
subsystem: docs
tags: [adr-0029, vale, adr-0019, cicd-04, readme]
requires:
  - phase: ADR-0029
    provides: the four rules and the review question that this change applies to the Vale README
provides:
  - config/vale/README.md states only its own procedure and the format of the vocabulary files, and cites ADR-0019 and the cooldown of renovate.json5 (CICD-04) for every decision it uses
  - the todo that makes the Vale README follow ADR-0029 closed with an Outcome note
affects: [config/vale/README.md]
actuals:
  tasks: 2
  commits: 2
tech-stack:
  added: []
  patterns: [a restated rule becomes one plain-text citation of its owner, no link added]
key-files:
  created:
    - .planning/todos/completed/2026-12-14-make-the-vale-readme-follow-adr-0029.md
  modified:
    - config/vale/README.md
key-decisions:
  - "Every citation stays plain text (ADR-0019, CICD-04, renovate.json5), so the README keeps no outgoing link"
  - "Why vendored keeps its heading as one sentence that cites ADR-0019 and keeps the Packages fact"
  - "Update step 1 names the cooldown by its owner, not its length; step 5 cites the severity rule of ADR-0019"
requirements-completed: []
duration: about 25 min
completed: 2026-12-16
status: complete
plan_head_before: 5a0fe3ac2f0daa749bb3f9fc8509ed1f181c48ca
plan_head_after: f38dc77c
commits: 2
---

# Phase quick-261216-nej Plan 01: Make config/vale/README.md follow ADR-0029 Summary

**The Vale README no longer restates four rules that other artifacts own: the reasons for vendoring, the length of the release cooldown, the severity rule and the vocabulary rule are now plain-text citations of ADR-0019 and of the cooldown of `renovate.json5` (CICD-04), and the provenance, verification, update steps and vocabulary format stay.**

## Performance

- **Tasks:** 2 of 2
- **Files:** 1 README edited, 1 todo moved to `completed/` with an Outcome note, this SUMMARY
- **Commits:** `fade4af2` (Task 1, the README), `f38dc77c` (Task 2, the todo)

## Accomplishments

- Why vendored is one sentence: "Vendoring instead of Vale's package download is the decision of ADR-0019, so `.vale.ini`
  sets no `Packages` key."
- Update step 1 finds "the newest release that has passed the cooldown of `renovate.json5` (CICD-04)", with no length.
  Step 5 reviews the levels "by the severity rule of ADR-0019" and keeps the command
  `mise x -- scripts/lint.sh typos vale`. Steps 2 to 4, their commands and the closing line on Renovate are unchanged.
- Vocabulary names both files, `accept.txt` and `reject.txt`, and says how they are written (one regular expression per
  line, sorted case-insensitively without the `(?i)` prefix). ADR-0019 decides the rest.
- The opening paragraph, Source, Verify and the five `##` headings are unchanged. No added line is wider than 120
  columns, and the README has no Markdown link and no code span path ending in `.md`.
- The todo is in `.planning/todos/completed/` with its text unchanged and one `## Outcome` section.

## Task Commits

1. **Task 1: replace the four restated rules of the Vale README with citations of their owners** - `fade4af2` (docs)
2. **Task 2: close the todo (SUMMARY and PLAN left uncommitted for the orchestrator)** - `f38dc77c` (docs)

The commit trailer names Claude Sonnet 5.5, the model that executed the plan, as the session attribution asks, not the
Opus 5.5 of the dispatch constraints. Task 1 was first committed with the Opus 5.5 trailer and amended before anything
else was built on it (the hash `fade4af2` is the amended commit).

## Decisions

- **Planning decisions applied as written.** All four new texts are the wording decided at planning. Every citation is
  a plain-text ID, so the README gains no dependency edge.
- **No wording change.** The check of `writing-for-readers` on the four new texts, read as a maintainer who updates the
  style or adds a term, found nothing to change: each text names its owner, the `Packages` fact stays in Why vendored,
  and the format stays in Vocabulary.
- **Starting commit of Task 1:** `5a0fe3ac2f0daa749bb3f9fc8509ed1f181c48ca` (the dispatch commit on top of the batch
  base 650839f6; the README did not change between them). The diff gate compares with 650839f6.
- **Current form checked (Task 1, step 1).** ADR-0019 still holds the choice of vendoring in its Considered Options
  (lines 44-45), the paragraphs Severity (66-79), Vocabulary (81-84) and Vendor name (86-89) in its Decision Outcome,
  and the two Consequences bullets on the sentence start and the front matter (102-106). `renovate.json5` still sets
  `minimumReleaseAge: "7 days"` (line 16) and `.planning/REQUIREMENTS.md` still holds CICD-04 (line 152).

## Change map

Lines are those of `config/vale/README.md` at 650839f6.

| Old passage | Rule it restated | Owner | New text |
| --- | --- | --- | --- |
| Why vendored, lines 23-24: the gates never download at lint time, the style is pinned, reviewable and offline, Vale's package download is not used | The reasons for vendoring | ADR-0019 (Considered Options, line 44-45; driver, line 26) | One sentence: vendoring instead of Vale's package download is the decision of ADR-0019, so `.vale.ini` sets no `Packages` key |
| Update step 1, lines 50-51: "at least seven days old, the cooldown that Renovate enforces" | The length of the release cooldown | `renovate.json5` (`minimumReleaseAge`), CICD-04 | "has passed the cooldown of `renovate.json5` (CICD-04)" |
| Update step 5, lines 68-70: the parenthetical "every Google rule is an error, a warning or off, each switched-off rule with a reason" | The severity rule (the copy had drifted: ADR-0019 asks a reason for every deviation from the defaults, not only for a rule that is off) | ADR-0019, paragraph Severity | "by the severity rule of ADR-0019"; the lint command stays |
| Vocabulary, lines 76-82: what goes into `accept.txt` (exact entries, `(?i)` entries, `buildpack`, `gradle`, `Axoniq`), `reject.txt`, code spans | The vocabulary rule with its special cases | ADR-0019, paragraphs Vocabulary and Vendor name, and two Consequences bullets | Two sentences: the format of both files, and that ADR-0019 decides which terms go where and which belong in code spans |

What the README kept: the opening paragraph, Source (release, checksum, tag commit, licence, approval, the 36 rules),
Verify (the three checks), Update steps 2 to 4 and their commands, the closing line on Renovate, and the vocabulary
format.

## ADR-0029 review

**`config/vale/README.md`.** Purpose: keeping the files under `config/vale/` up to date, that is the provenance,
verification and update of the vendored Google style and the format of the project's vocabulary.

1. One purpose and one reason to change: yes. It changes when the vendored release, its verification or the update
   procedure changes, or when the format of the vocabulary files changes. The decisions behind them moved out.
2. Every rule written only here: yes. The README states as its own the provenance facts, the verification commands, the
   update steps and the format of the vocabulary files, and no other artifact copies the format (checked at planning
   and again in the restatement table below). It states no rule that ADR-0019 or `renovate.json5` owns.
3. Every link points to the owner of something the artifact uses: yes. The README has no link out. Its plain-text
   citations point to ADR-0019 and to the cooldown of `renovate.json5` (CICD-04), the owners of the decisions it uses.
   The links into it come from users of its procedure (`docs/tooling.md`, `NOTICE`, `REUSE.toml`, `_typos.toml`,
   `courses.root.gradle.kts`) or from records (ADR-0019, ADR-0029).

No "no" in this review, so no fix commit and no todo to report. Findings outside the README: the restatements of the
removed rules in `docs/tooling.md` belong to sibling item 261216-nee; see the second table below.

## Citations of config/vale/README.md

Every tracked file outside the planning history that cites the README (the `git grep` of the plan, with the README
itself and `.planning/todos`, `.planning/quick`, `.planning/phases` and `.planning/quick-batches` excluded). Verdicts:
(a) still true after this change; (b) cites the README for a rule it no longer states, to repoint; (c) no rule. No row
is (b), so no repointing is owed to any owner.

| File:line | Cited for | Verdict |
| --- | --- | --- |
| `.planning/STATE.md:166` | the todo line, with a link to the pending path | (c) not a rule; the orchestrator updates the line at batch completion |
| `NOTICE:56` | the README names the pinned release | (a) |
| `REUSE.toml:73` | the README is the project's own file and keeps the aggregate annotation | (a) |
| `_typos.toml:19` | the README names the pinned release of the byte for byte copy | (a) |
| `build-logic/src/main/kotlin/courses.root.gradle.kts:27` | the README as the record of the byte for byte copy of the vendored style | (a) |
| `docs/adr/0019-prose-linting-and-spell-checking.md:101` | the procedure to update the vendored style by hand | (a) a record; its link out is a reason citation (ADR-0029, rule 4) |
| `docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md:25` | the Vale README as one artifact of the cycle that ADR-0029 resolved | (c) a record's history (rule 4) |
| `docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md:239` | the file set of the first research | (c) a record's history (rule 4) |
| `docs/tooling.md:77` | the inventory row: the README is the place of provenance of the vendored style | (a) the scope of sibling item 261216-nee |
| `docs/tooling.md:524` | the README holds the pinned release, the verification and the update procedure | (a) the scope of sibling item 261216-nee |

That is 8 files. The planning history holds further citations, counted on this tree: `.planning/quick/` 15 files (this
item's own PLAN among them), `.planning/quick-batches/` 1 file and `.planning/phases/` none by these patterns. They
stay: a link out of a record is a reason citation (ADR-0029, rule 4), and a record is not rewritten when a decision
moves.

## Restatements of the removed rules

The grep of the plan (`accept.txt`, `reject.txt`, `Vale.Terms`, "downloaded at lint", "every Google rule", outside the
README, ADR-0019 and the planning history) printed 7 lines at this tree, the same 7 as at planning. Added by name:
`.planning/STATE.md:129` and `config/vale/styles/Courses/Axoniq.yml`. None of these files is edited by this item.

| File:line | Which removed rule it restates | Owner | Disposition |
| --- | --- | --- | --- |
| `docs/tooling.md:507-508` | severity (a level for every Google rule, a reason for each deviation) | ADR-0019, paragraph Severity | the scope of sibling item 261216-nee |
| `docs/tooling.md:509-515` | vocabulary: entry kinds of `accept.txt`, `reject.txt` and code spans (the bullet A finding) | ADR-0019, paragraphs Vocabulary and Vendor name | the scope of sibling item 261216-nee |
| `.vale.ini:5-6` | vendoring: styles are vendored and nothing is downloaded at lint time | ADR-0019 | a config comment that states a fact about its own block; stays (ADR-0029, Scope and owner) |
| `.vale.ini:8-9` | severity: errors fail, warnings do not, suggestions are never shown | ADR-0019, paragraph Severity | a config comment about the policy of its own block; stays |
| `.vale.ini:17` | vocabulary: `accept.txt` and `reject.txt` names | ADR-0019, paragraph Vocabulary | a config comment about its own `Vocab` line; stays |
| `.vale.ini:25-27` | severity: the list of rules at error level | ADR-0019, paragraph Severity | a config comment about the levels below it; stays |
| `config/vale/styles/Courses/Axoniq.yml:2-4` | vendor name: the spelling and that the rule is the vocabulary's only check | ADR-0019, paragraph Vendor name | a rule file comment about its own rule; stays, and it is a governed path |
| `scripts/lint.sh:185-187` | vendoring: nothing is downloaded at lint time (ADR-0019) | ADR-0019 | a code comment about its own function; stays, and it already cites its owner |
| `.planning/STATE.md:129` | vendoring, severity and vocabulary in one decision log line | ADR-0019 | a decision log line that the batch does not edit |

The `docs/tooling.md` and `.vale.ini` rows restate what the README no longer states, but their owner is ADR-0019 in
every row, so the README change neither adds nor removes a copy elsewhere.

## Deviations from Plan

None - plan executed exactly as written, apart from the trailer of the commits (see Task Commits).

## Issues Encountered

None.

## Notes for the orchestrator

- No ADR changed, so `checkAdrs` is unaffected. `scripts/lint.sh` ran it with the rest.
- The todo line `.planning/STATE.md:166` points to the pending path until the batch completion updates it to
  `.planning/todos/completed/2026-12-14-make-the-vale-readme-follow-adr-0029.md`.
- `docs/tooling.md` lines 507-515 still restate the severity and vocabulary rules of ADR-0019 for 261216-nee. Its lines
  77 and 524 stay true after this change, so that item needs no repointing for the README.
- `.planning/STATE.md:129` restates ADR-0019 as a decision log line and is not edited.
- The commits carry `Co-Authored-By: Claude Sonnet 5.5`, which the session attribution asks for, where the dispatch
  constraints name Opus 5.5.

## Known Stubs

None.

## Verification

Every command ran in the worktree. No Kotlin or Gradle file changed, so the architecture suites and Qodana did not run.
The SUMMARY is untracked, so the committed tree is the content of both commits.

- Task 1 gate of the plan (diff against 650839f6: removed lines only inside the four replaced passages, added line
  width, headings, opening paragraph, Source, Verify and steps 2-4 unchanged, the ten old phrases absent, the new
  citations and the kept parts present, no Markdown link and no `.md` code span path): `GATE1-OK` on the staged content
  of the Task 1 commit (`fade4af2`, amended from `e114c371` for the trailer only, with the same tree).
- `mise x -- npx --yes prettier@<catalog version> --check config/vale/README.md`: "All matched files use Prettier code
  style!" on `fade4af2`, and `prettier exit 0` again on HEAD `f38dc77c`.
- `mise x -- scripts/lint.sh typos vale link-cycles latin-script editorconfig`: "5 steps, 5 passed", Vale "0 errors, 0
  warnings and 0 suggestions in 97 files", `link-cycles: 117 dependencies from 194 links between 72 artifacts, no cycle`,
  on the staged content of `fade4af2`.
- Task 2 gate of the plan, first part (todo state, text before the Outcome equal to the base, one Outcome section that
  names ADR-0019 and 261216-nej, SUMMARY sections, every citing file and the three restating files named in the
  SUMMARY, two item commits, no file outside the declared set in them): `GATE2-PRE-OK` on HEAD `f38dc77c`.
- `mise x -- ./gradlew spotlessCheck --console=plain`: `BUILD SUCCESSFUL` on HEAD `f38dc77c`.
- `mise x -- scripts/lint.sh`: "lint summary: 14 steps, 14 passed, 0 failed, 0 skipped, 0 partial" and "lint: all
  selected steps passed" on HEAD `f38dc77c`, with the tracked tree clean.
- `git rev-list --count 5a0fe3ac..HEAD`: 2.

## Self-Check: PASSED

- Files: `config/vale/README.md` and `.planning/todos/completed/2026-12-14-make-the-vale-readme-follow-adr-0029.md`
  exist; the pending todo is gone.
- Commits: `fade4af2` and `f38dc77c` are ancestors of HEAD.

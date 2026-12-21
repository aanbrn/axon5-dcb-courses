---
phase: quick-261221-hto
plan: 01
subsystem: tooling
tags: [independent-reviews, codex, gsd-config, adr-0029, adr-0004]
requires: []
provides:
  - Codex commands of the independent-reviews skill that read the model and the effort from the GSD configuration
  - ADR-0004 as the one owner of every limit of the Codex review lane
affects: [independent-reviews, orchestrate-gsd, ADR-0004, docs/tooling.md]
actuals:
  tokens: 3500
  tasks: 3
  commits: 2
  plan_head_before: f3886c02dcd2f7d87f45ba271ab88696efb99b17
  plan_head_after: 8c8e156e9417a176a7812dea84d6f3072d5dc566
commits: 2
plan_head_before: f3886c02dcd2f7d87f45ba271ab88696efb99b17
plan_head_after: 8c8e156e9417a176a7812dea84d6f3072d5dc566
tech-stack:
  added: []
  patterns:
    - "read a configured value with gsd_run query config-get and guard it with a ${VAR:?} expansion"
key-files:
  created: []
  modified:
    - .claude/skills/independent-reviews/SKILL.md
    - .claude/skills/orchestrate-gsd/SKILL.md
    - docs/adr/0004-gsd-configuration.md
    - docs/tooling.md
    - .planning/todos/completed/2026-12-20-drop-the-back-mention-and-stale-cli-stamps-from-independent.md
    - .planning/todos/completed/2026-12-20-make-planning-config-json-the-one-owner-of-the-codex-model-s.md
key-decisions:
  - "Both Codex commands read review.models.codex and review.effort.codex with gsd_run query config-get and stop on an empty read (D-A)"
  - "The skill carries no CLI version stamp and no back-mention of its user (D-B)"
  - "ADR-0004 owns every limit of the Codex lane, the tooling page and orchestrate-gsd cite it (D-C, D-D)"
requirements-completed: []
duration: 25min
completed: 2026-12-21
status: complete
---

# Phase quick-261221-hto Plan 01: Codex settings and lane limits to their owners Summary

**The Codex model and effort now come from `.planning/config.json` at run time in both commands of the independent-reviews skill, which no longer names its user or a CLI release, and ADR-0004 alone holds the lane limits that the tooling page and the orchestrate-gsd skill cite.**

## Performance

- **Duration:** about 25 min
- **Completed:** 2026-12-21T06:48:00Z
- **Tasks:** 3
- **Files modified:** 6 (plus this summary)

## Accomplishments

- Both Codex command blocks of `.claude/skills/independent-reviews/SKILL.md` read the model and the effort with
  `gsd_run query config-get ... --raw` and pass them through `${CODEX_MODEL:?}` and `${CODEX_EFFORT:?}`, so an empty
  read stops the command before Codex runs. The text names the checkout and the resolver for a shell without `gsd_run`.
- The back-mention of the skill for upstream contributions and all three CLI version stamps are gone from the skill.
  The proof that the commands run is the record under "Codex runs" below.
- ADR-0004 names the four `review` keys without their values, says how GSD passes the model and the effort without the
  values, holds the input limit of the Codex CLI in its window bullet and carries the update note of 261221-hto (front
  matter `date` equals the note's day).
- `docs/tooling.md` restates no lane limit and cites the ADR-0004 decision, in "What to expect from `/gsd-review`" and
  in the `.claude/settings.json` bullet. The orchestrate-gsd skill cites the same decision for the limits.
- Both todos are closed through `todo complete` with an Outcome section and are gone from `.planning/todos/pending/`.

## Task Commits

1. **Task 1: Codex commands read the configuration, drop the back-mention and the stamps, run end to end** -
   `4e9e9f0d` (docs)
2. **Task 2: leave the values and the lane limits to their owners, close both todos** - `8c8e156e` (docs)
3. **Task 3: citers, ADR-0029 review, this summary and the full verification** - no commit of its own: the SUMMARY stays
   uncommitted for the batch coordinator

## Codex runs

Run on 2026-12-21 with `codex-cli 0.179.0`, from the committed skill (`4e9e9f0d`), once per command block, each under
`zsh -f`. Only the comment lines (replaced by the one-sentence request "Reply with the single word OK.") and the
directory placeholder (a temporary git directory) of the blocks were changed, and the `claude -p` command of the reader
block was dropped. Both runs used empty temporary git directories, so no repository file went to OpenAI. `codex exec
--help` of this release still lists `-c` (marked deprecated) and has no dedicated option for the reasoning effort, so
the revisit trigger of ADR-0004 did not fire. `gsd_run` was on `PATH` in this linked worktree
(`.claude/gsd-core/bin/gsd_run` of the main checkout), so no `PATH` adjustment was needed; the two reads printed the
same values as `jq` on `.planning/config.json`.

| Block | `model:` | `reasoning effort:` | `sandbox:` | Reply |
| ----- | -------- | ------------------- | ---------- | ----- |
| Codex second opinion | `gpt-6.2-sol` | `high` | `read-only` | `OK` |
| Reader pass (Codex command) | `gpt-6.2-sol` | `high` | `read-only` | `OK` |

The values equal `review.models.codex` and `review.effort.codex` of `.planning/config.json`. The Task 1 gate ended with
`m=0`. The logs of the runs are in `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/tmp.WffuGqZoCY`.

## Citers

Search over `.claude/skills`, `docs`, `AGENTS.md`, `.github`, `scripts` and `.claude/CLAUDE.md` on the final commit
`8c8e156e`, for `independent-reviews`, `independent reviews`, `section "Reviews"`, `#reviews`, and for the model, the
`model_reasoning_effort` name and the limit values.

| Citer | Reads | Answer |
| ----- | ----- | ------ |
| `.claude/skills/upstream-contribution/SKILL.md:21`, `:58`, `:113`, `:118`, `:195` | the skill holds the steps of the fresh-agent and Codex reviews, the brief of the fact pass, the Codex second opinion | True: the skill keeps all of them and no longer names the citer back |
| `.claude/CLAUDE.md:434` (generated skills table) | the skill description | True: the description is unchanged, and the `claude-md` step passed |
| `docs/adr/0030-upstream-publication-after-reviews-and-approval.md:216`, `:272` | the steps of the fresh-agent and Codex reviews live in the skill | True |
| `docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md:30`, `:81`, `:173` | the admitted skill holds the steps and commands of the reviews and the model of the fresh agent | True: sibling 261221-htl rewrites this entry, in terms that stay true |
| `docs/adr/0004-gsd-configuration.md:500`, `:507`, `:543`, `:559` | setup in `docs/tooling.md` "Reviews"; the second-opinion command is in the skill | True: the section keeps the setup and the list of reviews |
| `docs/adr/0004-gsd-configuration.md:84` | a rejected option, which says that the window belongs to a model the repository does not name | True: it describes the option, not the current decision |
| `docs/adr/0004-gsd-configuration.md:611` | revisit when Codex adds a dedicated effort option or drops `-c` | True: Task 1 re-checked it against `codex exec --help` |
| `docs/tooling.md:26`, `:68`, `:944` | the Reviews section for the CLI setup and the list of reviews | True |
| `docs/tooling.md:630`, `:632`, `:637` | the skill holds the brief and the agent follows it | True |
| `docs/tooling.md` Setup paragraph | the project pins the model and the effort in the two keys, "both in ADR-0004" | True: ADR-0004 still decides the pinning and names the keys |
| `docs/tooling.md:875` | the `.claude/settings.json` bullet | Changed by D-D: it links the ADR-0004 decision for the Bash cap and restates no minutes |
| `.claude/skills/orchestrate-gsd/SKILL.md:55` | the limits of the lane | Changed by D-D: it names ADR-0004, decision "Codex is the default cross-AI reviewer", which holds the limits |
| `.claude/skills/independent-reviews/SKILL.md:18` | `docs/tooling.md` "Reviews" owns the CLI setup | True |
| `.claude/skills/independent-reviews/SKILL.md:64`, `:70`, `:108` | the `model_reasoning_effort` option name | The option name only, with the value read from the configuration: no value is restated |
| `docs/agent-skills-survey.md:67` | the survey row of the skill | Record of a survey: not a citer of the changed passages |
| `docs/upstream/*` (0004, 0018, 0022-0025, 0031, 0033, 0035) | the model name and "two independent reviews" as dated facts | Records (ADR-0029, rule 4): untouched |

No citer reads false. The dropped limits paragraph has no other citer than the two changed ones.

## ADR-0029 review

Each answer concerns the whole artifact on the final commit.

**`.claude/skills/independent-reviews/SKILL.md`.** Purpose: the steps and commands of the independent reviews of a text
or patch that GSD does not review.

1. Yes: one purpose, with one reason to change.
2. Yes: the model and the effort are read from the configuration, the model of the fresh agent is owned here and every
   other rule is cited to its owner (ADR-0030, ADR-0044, ADR-0004, `writing-for-readers`, `docs/tooling.md`).
3. Yes: every link points to an owner (the four ADRs and skills above, `.planning/config.json`, the resolver). None
   points back to a user.
4. Yes: the name states the purpose.

**`docs/adr/0004-gsd-configuration.md`.** Purpose: the decisions about the GSD configuration, one decision and one
reason each.

1. Yes: a decision record of one subject, the GSD configuration.
2. Yes: the Codex decision names the keys and owns every lane limit. The dated measurements recorded with a decision
   are reasons, not copies (rule 4). The rejected options and the update notes of More Information are records.
3. Yes: its links are citations of owners and of records.
4. Yes: the title states the subject.

**`docs/tooling.md`.** Purpose: how to install, set up and operate the tools of the repository.

1. Yes.
2. Yes for the Reviews section: it restates no limit, model or effort. I did not review the rest of the page for this
   question beyond the passages found by the searches above, and found no other restated value of the lane.
3. Yes for the two changed links, which point to the ADR-0004 owner. The Reviews anchor cited elsewhere on the page
   keeps its content (setup and the list of reviews).
4. Yes.

**`.claude/skills/orchestrate-gsd/SKILL.md`.** Purpose: the places where this project refines a GSD workflow for the
orchestrating session.

1. Yes.
2. Finding, not fixed (D-E): lines 54 and 55 state the 20 minutes of the lane and the 30 minutes of
   `BASH_MAX_TIMEOUT_MS` as the Bash timeout that an orchestrator must pass. Proposal: keep the instruction and the 1800000
   ms it passes, and let a later pass decide whether the two figures are a copy of the ADR-0004 bullet on the Bash cap.
3. Yes: line 55 now names the owner of the limits.
4. Yes.

## Notes for the orchestrator

- `.planning/STATE.md` still lists both todos at their pending paths under Pending Todos (lines 173 and 205 at
  `f3886c02`). Refresh them: the files are now in `.planning/todos/completed/`.
- No description changed (the skill `description` lines are byte-equal to the base), so `.claude/CLAUDE.md` needs no
  regeneration. The `claude-md` lint step confirmed that the seven sections equal what `generate-claude-md` writes.
- No governed path changed. `governance/gsd-config-policy.json` keeps the model value by the whole-file pin of ADR-0004,
  which `checkGsdConfigPolicy` compares with `.planning/config.json`, so the model name stays in that file by design.
- The lines that sibling 261221-htm relies on (the `writing-for-readers` bullet and the line that starts "request (the
  brief and the reader line)", and the sentence "Judge the findings of both passes by their meaning (ADR-0044) and list
  the reader-pass findings next to the fact-pass findings.") are unchanged in content. The Task 1 gate checks them.
- Sibling 261221-htl rewrites the admitted-skills entry of this skill in ADR-0043. The entry stays true after this
  item, so the two edits do not collide.
- Three Vale warnings (Google.FirstPerson) in `docs/agent-skills-survey.md:537-538` show in the lint output. They
  predate this item and are in no file of it. The Vale step passed (0 errors).
- The two architecture suites ran as `FROM-CACHE` in Gradle, so their result is the cached outcome of identical inputs.
- The plan was written at `21dac406`, the worktree base is `f3886c02`. The commits between them touch none of the six
  files, so the planned hunks applied word for word.

## Verification

All commands ran from the worktree root through `mise x --` (the Task 1 text part through `bash` and `zsh -f`).

| Command | Result | Commit |
| ------- | ------ | ------ |
| Task 1 verify (text gates and both Codex runs under `zsh -f`) | `m=0`, both headers equal the configuration | `4e9e9f0d` |
| Task 2 verify, text part | `m=0` | `8c8e156e` |
| `mise x -- ./gradlew checkAdrs checkGsdConfigPolicy checkToolingInventory spotlessCheck --console=plain` | `BUILD SUCCESSFUL` | `8c8e156e` |
| `mise x -- scripts/lint.sh typos vale latin-script claude-tracking claude-md link-cycles eol` | 7 steps, 7 passed | `8c8e156e` |
| `mise x -- ./gradlew checkAdrs checkGsdConfigPolicy checkToolingInventory spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain` | `BUILD SUCCESSFUL` (both suites `FROM-CACHE`) | `8c8e156e` |
| `mise x -- scripts/lint.sh` | 15 steps, 15 passed, 0 failed, 0 skipped, 0 partial (the `claude-md` step printed the notice that it used the GSD of the main checkout) | `8c8e156e` |
| `git status --short` | clean for tracked files, only this summary untracked | `8c8e156e` |

No Kotlin or Gradle file changed, so Qodana did not run. The pre-commit hook passed on both commits (format,
gitleaks, reuse, typos, vale, editorconfig).

## Deviations from Plan

None - plan executed exactly as written.

## Known Stubs

None.

## Threat Flags

None. No new endpoint, authentication path or file access appeared; the two Codex runs sent one fixed sentence from empty
temporary git directories (T-261221-hto-01).

## Self-Check: PASSED

- FOUND: `.claude/skills/independent-reviews/SKILL.md`, `.claude/skills/orchestrate-gsd/SKILL.md`,
  `docs/adr/0004-gsd-configuration.md`, `docs/tooling.md`
- FOUND: both completed todos under `.planning/todos/completed/`, none under `.planning/todos/pending/`
- FOUND: commits `4e9e9f0d` and `8c8e156e` are ancestors of HEAD

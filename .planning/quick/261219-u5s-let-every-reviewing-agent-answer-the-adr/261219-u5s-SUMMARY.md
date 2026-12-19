---
phase: quick-261219-u5s
plan: 01
subsystem: ai-dev-tooling
tags: [skills, review-questions, adr-0029, codex, fact-pass]
requires: []
provides:
  - "orchestrate-gsd rule: the brief of every checking GSD agent cites ADR-0029 (Confirmation) and asks about each whole artifact"
  - "independent-reviews: the fact pass reads each whole artifact of a diff, and the Codex request carries the ADR-0029 instruction"
affects: [orchestrate-gsd, independent-reviews, upstream-contribution, .claude/CLAUDE.md]
actuals:
  tokens: 3286
  tasks: 3
  commits: 2
plan_head_before: ce30254de900d1b8838db585972b57db1133f406
plan_head_after: 14c21d4ab68f884ce81fcf03288b8de842e65489
tech-stack:
  added: []
  patterns: []
key-files:
  created:
    - .planning/quick/261219-u5s-let-every-reviewing-agent-answer-the-adr/261219-u5s-SUMMARY.md
  modified:
    - .claude/skills/orchestrate-gsd/SKILL.md
    - .claude/CLAUDE.md
    - .claude/skills/independent-reviews/SKILL.md
    - .claude/skills/upstream-contribution/SKILL.md
key-decisions:
  - "The rule for checking agents lives only in orchestrate-gsd and cites the Confirmation section by path, copying and counting no question"
  - "The Codex request names the ADR by absolute path; one read-only probe proved that no sandbox-widening option is needed"
  - "Step 5 of upstream-contribution stops restating the fact-pass input, which independent-reviews alone owns"
requirements-completed: [AIDEV-02]
duration: 40min
completed: 2026-12-19
status: complete
---

# Quick Task 261219-u5s: Let every reviewing agent answer the ADR-0029 questions about whole artifacts Summary

**The brief of every GSD checking agent now cites the Confirmation section of ADR-0029 (rule and trigger in `orchestrate-gsd`), the fact pass reads each whole artifact of a diff, and the Codex request carries the ADR-0029 instruction by absolute path, all without any skill copying or counting a question.**

## Performance

- **Tasks:** 3 (Task 3 produced no commit: the review found nothing to fix in text this task wrote, and no record is contradicted)
- **Files modified:** 4 tracked files plus this SUMMARY (uncommitted)
- **Commits:** 2

## Task Commits

1. **Task 1 (tracer): brief every checking agent** - `f0a70eaf` (docs): new section "Briefs of checking agents", new description trigger (646 characters, bound 653), regenerated Project Skills row.
2. **Task 2: whole artifacts for the fact pass and the Codex review** - `14c21d4a` (docs): fact pass input, Codex bullet, step 5 of `upstream-contribution`.
3. **Task 3: review, owners, gates, SUMMARY** - no commit.

## Deviations from Plan

None - plan executed exactly as written. The tracer gate was met by re-running its verify block (all 9 numbered outputs and the lint steps matched their EXPECT) before Task 2.

## ADR-0029 review

Questions of ADR-0029 Confirmation asked about each whole artifact, names included. Models give findings only; no verdict on clarity (ADR-0044).

### `.claude/skills/orchestrate-gsd/SKILL.md`

Purpose: how the orchestrating session runs GSD workflows where the project refines them.

1. One purpose, one reason to change: no for the whole artifact. Besides refinements of GSD workflows (Plan checker,
   Cross-AI plan review, Briefs of checking agents, Executor dispatch context, Executor worktrees, Checkpoint returns,
   Post-merge gate, Code review dispositions, UAT, Next-step suggestions), it holds procedures that are not GSD workflow
   refinements: "CI failures" (Gradle wrapper validation and Scorecard re-runs), "Changes to GitHub or a third-party
   service", "Shipping a quick-task or docs branch" (pull request procedure with the `governance-approved` label rules)
   and "Leaving a worktree". The new section "Briefs of checking agents" adds no second purpose: it is a refinement of
   a GSD dispatch. See Findings for the audit, item 1.
2. Rules written only here: yes for the new section, which copies none of the questions and cites the Confirmation
   section by path. The section "Changing the GSD configuration" carries steps that moved here from ADR-0004 with a
   stated reason (ADR-0048), so they are not a copy.
3. Links point to owners: yes. The new section's one link is the code span path of ADR-0029, a record that owns the
   questions. `AGENTS.md` appears in a code span without a slash and is no link; it is the reason why the Codex lane
   needs no instruction. `link-cycles` reports no cycle.
4. Name states the purpose: partly. "orchestrate-gsd" states the orchestration of GSD, but the sections of item 1 that
   are about GitHub, CI and pull requests are not named by it (same finding). The new section name "Briefs of checking
   agents" states its own purpose.

### `.claude/skills/independent-reviews/SKILL.md`

Purpose: the steps and commands of the reviews that a text or patch gets before the author sees it, when GSD does not
review it.

1. One purpose, one reason to change: yes. Fact pass, Codex second opinion and reader pass are three steps of one
   procedure. The new Codex bullet and the fact-pass input belong to it.
2. Rules written only here: no in two places, both outside this change. (a) The model pin `gpt-6.2-sol` with
   `model_reasoning_effort=high` is written in both command blocks (Codex second opinion and Reader pass) and in
   `.planning/config.json`, and the text says "change them together with those keys" (ADR-0004 owns the pin). (b) The
   two sentences of the Codex request repeat the two rules of `AGENTS.md`; the text says why (a run in an upstream clone
   does not see `AGENTS.md`), which is a deliberate delivery copy. The new Codex bullet copies none of the questions and
   names the ADR by path. See Findings for the audit, items 2 and 3.
3. Links point to owners: yes. ADR-0030, ADR-0044, ADR-0004, ADR-0029, `writing-for-readers` and `docs/tooling.md` are
   all used. No link points back to a user.
4. Name states the purpose: yes. The section names "Fact pass", "Codex second opinion", "Reader pass" and "The
   reviewers" each state their content.

### `.claude/skills/upstream-contribution/SKILL.md`

Purpose: the working details of every text or patch that leaves this repository for an upstream project.

1. One purpose, one reason to change: yes. Search, writing, fix size, pull request steps, verification, CodeRabbit,
   approval and publication all serve an upstream contribution.
2. Rules written only here: yes after this change. Step 5 no longer restates what the fresh agent gets; the skill's
   own "Start here" says it never repeats the documents it names, and `independent-reviews` alone holds the input.
3. Links point to owners: yes. `independent-reviews`, `writing-for-readers`, ADR-0030, ADR-0044, ADR-0013, the templates
   and `docs/tooling.md` are used. `link-cycles` reports no cycle.
4. Name states the purpose: yes.

### `.claude/CLAUDE.md` (changed row, through the description that owns it)

Purpose: the instructions every Claude session loads; the generated sections are owned by their sources (ADR-0028).

1. One purpose: yes for the changed row. The Project Skills row of `orchestrate-gsd` is the only changed line and
   equals the new description (646 characters). The hand-written part was not read for this item beyond the Working
   Rules that this change cites.
2. Rules written only here: yes for the row, which `generate-claude-md` writes from the description.
3. Links: yes. No link was added or changed.
4. Name: yes. The file name is fixed by Claude Code.

## Owners and records checked

- ADR-0029: stays true. It owns the questions and the whole-artifact scope and names no skill that delivers them; adding
  the two skills would be an owner's pointer to where its rule is applied, which "Choosing the direction of a link"
  drops. Its note of 261219-bp9 (trigger through `.claude/CLAUDE.md` for Claude and `AGENTS.md` for Codex) is still
  true. Unchanged.
- ADR-0043: stays true. The entries of `orchestrate-gsd` (how the orchestrating session runs GSD workflows where the
  project refines them), `independent-reviews` and `upstream-contribution` match what the skills hold; the brief of a
  checking agent is a GSD refinement. Unchanged.
- ADR-0004: stays true. The bullet on `AGENTS.md` says the pointer applies to every review in this repository, and it
  does; the `agent_skills` table is unchanged. Unchanged.
- ADR-0030: stays true. Its update of 2026-12-19 (quick task 261219-gtn) says that what the fresh agent gets lives in
  `independent-reviews`, which is where the input changed. Unchanged.
- ADR-0048: stays true. The new rules are agent procedures in skills.
- `docs/tooling.md` (Reviews): stays true. Its sentence "Every review also answers the review questions in the
  Confirmation section of ADR-0029" points to the owner of the whole-artifact wording, and it holds no command or
  fact-pass input. Unchanged.
- `AGENTS.md`: stays true. It asks Codex to answer the questions "for each artifact that the reviewed work creates or
  changes" and points to Confirmation, which owns how much of the artifact. Unchanged.

Fixed: none.

## Codex reach probe

Command (run in an empty `git init` directory outside the checkout, with a request that asked for one read-only command
printing the first line that starts with "# " of the ADR at its absolute path in this worktree, plus the two sentences
every Codex request carries):

```text
codex exec --sandbox read-only --ephemeral --model gpt-6.2-sol -c model_reasoning_effort=low --cd "$EMPTY" \
  --output-last-message "$PD/probe.md" - <"$PD/probe-prompt.md"
```

`codex --version`: `codex-cli 0.179.0`.

Reply (the last message, file `$PD/probe.md`):

```text
# ADR-0029: Low coupling and high cohesion for every repository artifact
```

`grep -c -F 'ADR-0029: Low coupling and high cohesion for every repository artifact'` on the reply: 1. Codex ran
`rg --no-config -m 1 '^# ' <absolute path>` in the empty directory and it succeeded. Outcome: the read-only sandbox reads
the ADR by its absolute path, so the bullet of the Codex request names that path and no option, and no
sandbox-widening option was added.

## Findings for the audit

None of these is in text this task wrote or made wrong; they go to the second audit of ADR-0029 (Found violations).

1. `orchestrate-gsd`, question 1 and 4: it holds GSD refinements and also CI triage, GitHub-change approval, pull
   request shipping and worktree leaving. Proposal: move the pull request, CI and worktree procedures to a skill whose
   name states them, or rename and re-describe `orchestrate-gsd` to match its content.
2. `independent-reviews`, question 2: the model pin and the effort are written in two command blocks and in
   `.planning/config.json`. Proposal: write the pin once in the skill (for example as the `--model` and `-c` line of
   one shared block) or read it from the config in the command, with a check that the two agree.
3. `independent-reviews`, question 2: the two sentences of the Codex request repeat the two rules of `AGENTS.md` on
   purpose. Proposal: the audit decides whether the delivery copy stays, as the text's reason says, or a check ties it
   to `AGENTS.md`.
4. `independent-reviews`, stale fact: the command block says it was verified against codex-cli 0.175.0 (2026-12-10),
   while the installed CLI is 0.179.0 and the probe ran on it. Proposal: re-verify the command and update the note.
5. `.claude/CLAUDE.md`, generated table: the rows of `dynamic-consistency-boundaries` and `verify-touched-modules` begin
   with "> ", which comes from a folded YAML description that the generator takes literally. Proposal: write those
   descriptions as plain one-line values in their front matter.

## Notes for the orchestrator

- `.planning/STATE.md` quick-task row to add: `261219-u5s`, "Let every reviewing agent answer the ADR-0029 questions
  about whole artifacts", status complete, code commits `f0a70eaf` and `14c21d4a` on branch
  `worktree-agent-a716100ab0f0453d8`. Not edited here, as instructed.
- No changed file is a governed path: `governance/governed-paths.txt` lists no skill, no `.claude/CLAUDE.md` and no
  `docs/adr/` entry as a protected path (its only match is a comment), so the pull request needs no
  `governance-approved` label.
- `generate-claude-md` changed only the Project Skills row of `orchestrate-gsd` (2 changed lines in the diff: the old
  and the new row). It ran from the main checkout's generator with `--cwd "$PWD"` because the worktree has no
  `.claude/gsd-core`.
- The author reads the new section and the description of `orchestrate-gsd`, the fact pass and the Codex request of
  `independent-reviews`, and step 5 of `upstream-contribution` for clarity (ADR-0044); models give findings only.
- The Qodana gate did not run because no Kotlin or Gradle source changed.

## Verification

All on the final code commit `14c21d4a` (`HEAD`), with no tracked file differing from it.

- `mise x -- ./gradlew spotlessCheck checkAdrs :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`:
  BUILD SUCCESSFUL (the two architecture suites were served from the Gradle cache, because no Kotlin changed).
- `mise x -- scripts/lint.sh`: `lint summary: 14 steps, 14 passed, 0 failed, 0 skipped, 0 partial`, exit 0.
- Task 1 verify block (on `f0a70eaf`): description 646 characters; three agent names in the description; 11 earlier
  trigger terms kept; 19 sections; 6 terms in the new section; 0 counts and 0 phrases of the questions; the generated
  row equals the description (1); two changed lines in `.claude/CLAUDE.md`; `typos latin-script claude-md link-cycles`
  passed.
- Task 2 verify block (on `14c21d4a`): all numbered lines matched their EXPECT (the old input sentence gone, "whole"
  present, the five fact-pass anchors kept, ADR-0029 and "whole artifact" in the Codex section, the two sentences kept,
  no `--add-dir` or `--dangerously`, the Reader pass section unchanged and free of ADR-0029, no changed description, no
  count or copied question, the old step 5 clause gone, the rest of step 5 kept); `typos latin-script claude-md
  link-cycles` passed.
- Task 3 verify block: the SUMMARY structure checks hold by construction of this file; the diff against `dbc9fb27`
  touches only the four declared files outside `.planning`; `AGENTS.md`, `docs/tooling.md` and ADR-0029 are unchanged.

## Self-Check: PASSED

- FOUND: `.claude/skills/orchestrate-gsd/SKILL.md`, `.claude/skills/independent-reviews/SKILL.md`,
  `.claude/skills/upstream-contribution/SKILL.md`, `.claude/CLAUDE.md`
- FOUND commits: `f0a70eaf`, `14c21d4a`

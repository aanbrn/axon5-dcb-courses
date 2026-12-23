---
phase: quick-261221-hto
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .claude/skills/independent-reviews/SKILL.md
  - .claude/skills/orchestrate-gsd/SKILL.md
  - docs/adr/0004-gsd-configuration.md
  - docs/tooling.md
  - .planning/todos/pending/2026-12-20-drop-the-back-mention-and-stale-cli-stamps-from-independent.md
  - .planning/todos/pending/2026-12-20-make-planning-config-json-the-one-owner-of-the-codex-model-s.md
  - .planning/todos/completed/2026-12-20-drop-the-back-mention-and-stale-cli-stamps-from-independent.md
  - .planning/todos/completed/2026-12-20-make-planning-config-json-the-one-owner-of-the-codex-model-s.md
  - .planning/quick/261221-hto-drop-the-back-mention-and-stale-cli-stamps-from-independent/261221-hto-SUMMARY.md
files_deleted:
  - .planning/todos/pending/2026-12-20-drop-the-back-mention-and-stale-cli-stamps-from-independent.md
  - .planning/todos/pending/2026-12-20-make-planning-config-json-the-one-owner-of-the-codex-model-s.md
autonomous: true

must_haves:
  truths:
    - "Both Codex commands of the independent-reviews skill read the model and the effort from review.models.codex and review.effort.codex with gsd_run query config-get, and stop through a ${VAR:?} expansion when a read comes back empty (D-A)"
    - "Run once each as written, with the installed Codex CLI, both commands print a header whose model and reasoning effort lines equal the values in .planning/config.json, with the read-only sandbox, and write a reply (D-A)"
    - "The skill carries no back-mention of the skill that uses it and no CLI version stamp; its description and the lines that sibling 261221-htm relies on are unchanged (D-B, D-E)"
    - "Outside .planning/config.json, its policy copy governance/gsd-config-policy.json and the records (docs/upstream/, .planning/quick/, .planning/todos/), no tracked file holds the configured model or effort as a literal (D-A, D-C, D-E)"
    - "ADR-0004 names the review keys without their values, holds the input limit of the Codex CLI in its window bullet, and carries an update note of 261221-hto whose day equals its front matter date (D-C)"
    - "docs/tooling.md restates no limit of the review lane and cites the ADR-0004 decision for the limits and for the Bash cap; the orchestrate-gsd skill cites ADR-0004 for the limits (D-D)"
    - "Both todos are in .planning/todos/completed/ with status completed and an Outcome that names 261221-hto, and gone from .planning/todos/pending/ (D-F)"
    - "checkAdrs, checkGsdConfigPolicy, checkToolingInventory, spotlessCheck, the two architecture suites and the full mise x -- scripts/lint.sh pass, and the SUMMARY records the Codex runs, the citers and the ADR-0029 review of every changed artifact"
  artifacts:
    - path: ".claude/skills/independent-reviews/SKILL.md"
      provides: "The steps and commands of the independent reviews, with Codex commands that read the model and the effort from the GSD configuration"
      contains: "CODEX_MODEL=$(gsd_run query config-get review.models.codex --raw)"
    - path: "docs/adr/0004-gsd-configuration.md"
      provides: "The Codex decision that names the review keys, holds every limit of the lane and records the change in a dated note"
      contains: "(recorded by quick task 261221-hto)"
    - path: "docs/tooling.md"
      provides: "The Reviews section without restated limits, pointing to the ADR-0004 decision"
      contains: "A Codex review has a time limit and a size limit"
    - path: ".claude/skills/orchestrate-gsd/SKILL.md"
      provides: "The cross-AI plan review rule that cites ADR-0004 for the limits"
      contains: "the limits are in ADR-0004"
    - path: ".planning/todos/completed/2026-12-20-drop-the-back-mention-and-stale-cli-stamps-from-independent.md"
      provides: "The closed todo with its Outcome section"
      contains: "## Outcome"
    - path: ".planning/todos/completed/2026-12-20-make-planning-config-json-the-one-owner-of-the-codex-model-s.md"
      provides: "The closed todo with its Outcome section"
      contains: "## Outcome"
    - path: ".planning/quick/261221-hto-drop-the-back-mention-and-stale-cli-stamps-from-independent/261221-hto-SUMMARY.md"
      provides: "The Codex runs, the citer check, the ADR-0029 review and the verification of the item"
      contains: "## ADR-0029 review"
  key_links:
    - from: ".claude/skills/independent-reviews/SKILL.md"
      to: ".planning/config.json"
      via: "gsd_run query config-get review.models.codex and review.effort.codex in both command blocks"
    - from: "docs/tooling.md"
      to: "docs/adr/0004-gsd-configuration.md"
      via: "the Markdown link to #decision-codex-is-the-default-cross-ai-reviewer in What to expect from /gsd-review and in the .claude/settings.json bullet"
    - from: ".claude/skills/orchestrate-gsd/SKILL.md"
      to: "docs/adr/0004-gsd-configuration.md"
      via: "the plain-text ID ADR-0004 and the decision name in the Cross-AI plan review section"
    - from: "docs/adr/0004-gsd-configuration.md"
      to: ".planning/config.json"
      via: "the path code span that the Codex decision cites for the values of the four review keys"
---

<objective>
Do the two todos of ADR-0029 audit items T-07 and T-08 together, as both todos ask, because they change the same command
blocks:

- `.planning/todos/pending/2026-12-20-drop-the-back-mention-and-stale-cli-stamps-from-independent.md`: the
  independent-reviews skill mentions the skill that uses it (lines 12-13, against question 3 of ADR-0029) and carries
  CLI version stamps of old releases (lines 55 and 108-109).
- `.planning/todos/pending/2026-12-20-make-planning-config-json-the-one-owner-of-the-codex-model-s.md`: the Codex model
  and effort, set in `review.models.codex` and `review.effort.codex` of `.planning/config.json`, are restated in the
  skill (lines 60 and 101), in ADR-0004 (lines 453, 465-467 and 473 at the base) and in `docs/tooling.md`, whose
  paragraph at lines 651-657 also restates the lane limits and names a CLI release on a page that never names versions
  (question 2 of ADR-0029).

Decisions of this plan (the exact texts are the planned diff in the context block):

- D-A (the commands): both Codex commands of the skill read the model and the effort with
  `gsd_run query config-get review.models.codex --raw` and `... review.effort.codex --raw` and pass them as
  `--model "${CODEX_MODEL:?}" -c "model_reasoning_effort=${CODEX_EFFORT:?}"`. The todo proposed `jq`; this plan uses the
  GSD verb, because the project runs every step that a GSD verb covers through that verb (`.claude/CLAUDE.md`, "No
  deviation from GSD"), and `gsd_run` works in a linked worktree, where `.claude/gsd-core/` is missing but the launcher
  on `PATH` is not (measured 2026-12-21). The `:?` guard is needed: `config-get` printed an empty line with exit status
  0 when run outside the checkout (measured 2026-12-21), and the guard stopped the command before Codex ran, in bash
  and in zsh, both outside the checkout and with no `gsd_run` on `PATH`. The text says to run the commands in this
  repository's checkout and names the resolver `.claude/gsd-core/references/gsd-run-resolver.md` for a shell without
  `gsd_run`, as the reconcile-knowledge skill does.
- D-B (the back-mention and the stamps): the clause of the ADR-0030 bullet that says where the using skill names this
  skill goes, so the link runs one way, from the user to this skill (ADR-0029, rule 3). Every CLI version stamp goes and
  none is re-stamped: the installed CLI is a Homebrew host tool that mise does not pin and doctor checks for presence
  only, so a stamp goes stale with every upgrade. The proof that the commands run moves to a record: Task 1 runs each
  Codex command once as written, and the SUMMARY records the CLI version, the day and the header.
- D-C (ADR-0004): the Codex decision names the four `review` keys and cites `.planning/config.json` for their values;
  the bullet on pinning says how GSD passes the model and the effort without the values; the window bullet keeps its
  dated measurement of 2026-12-10 (the reason for `context_window_tokens.codex`, which this ADR owns) with "the pinned
  model" instead of the model name, and takes over the input limit of the Codex CLI from `docs/tooling.md` as a dated
  measurement of quick task 261215-fy2 with no CLI version, so the ADR owns every limit of the lane and the effective
  limit stays recorded. A note "Updated on <day> (recorded by quick task 261221-hto)" closes the update list of More
  Information, and the front matter `date` equals that day.
- D-D (the citers of the limits): the limits paragraph of `docs/tooling.md`, section "Reviews", becomes one sentence for
  people that points to the ADR-0004 decision. The `.claude/settings.json` bullet of "Tracked Claude Code files" (line
  875) linked to the Reviews section for the reason of the Bash cap, which that section no longer gives, so it links to
  the ADR-0004 decision and drops the restated 30 minutes. Line 55 of the orchestrate-gsd skill sent an orchestrator to
  the tooling page for the limits, so it names the ADR-0004 decision.
- D-E (nothing else changes): every other line of the four files stays as at the base, the skill's front matter and the
  lines that sibling 261221-htm relies on included (16-17, 90-92, and the sentence "Judge the findings of both passes
  ..." of lines 109-111, which only re-wraps). `.planning/config.json` and its policy `governance/gsd-config-policy.json`
  are governed paths and do not change; the policy keeps the values because it pins the whole configuration (ADR-0004,
  decision "the policy pins the whole file"), which `checkGsdConfigPolicy` compares. A "no" of the ADR-0029 review or a
  citer that reads false outside the planned hunks is reported with a one-line proposal, not fixed.
- D-F (closing): two commits, the skill first; both todos are closed through GSD with `todo complete` plus an Outcome
  section in the second commit, staged with plain git because the GSD commit helper can drop a deletion (UP-0033). The
  SUMMARY stays uncommitted for the batch coordinator. `.planning/STATE.md` is not edited: the coordinator owns it.

Sibling items of batch 261221-htk: none touches a file of this plan, so `depends_on` is empty. Sibling 261221-htm edits
`.claude/skills/writing-for-readers/SKILL.md` and relies on lines 16-17, 90-92 and 109-111 of the independent-reviews
skill, which D-E keeps; sibling 261221-htl rewrites the admitted-skills entries of ADR-0043, which describe this skill in
terms that stay true. No file of this plan is listed in `governance/governed-paths.txt`, so no governed-path prompt and
no label is involved.

Purpose: one owner per value (ADR-0029, rule 2): the Codex model and effort only in the configuration, every limit of the
lane only in ADR-0004, and links that point one way, from a user to its owner (rule 3).

Output: two commits (the skill; ADR-0004, the tooling page, the orchestrate-gsd skill and both todos closed), and the
uncommitted SUMMARY.
</objective>

<planner_contributions>
- API Coverage Decision Checkpoint (`workflow.api_coverage_gate` true): detected false. The detector
  (`.claude/gsd-core/bin/lib/api-coverage.cjs --json`) ran on this item's description and on this PLAN body and returned
  `{"detected":false}` with exit status 1 both times, a real negative. The item edits two skills, an ADR, a page and two
  todos, and integrates no external API or SDK; it calls the already-configured Codex CLI. No coverage matrix.
- Assumption-Delta Architecture Checkpoint (`workflow.assumption_delta` unset in the configuration): not evaluated.
  `gsd_run query assumption-delta scan 261221-hto --json` returned `{"skipped":true,"reason":"phase_unresolved"}`,
  because a quick-batch item has no ROADMAP phase section. Not raised.
- Schema Push Detection Gate (`workflow.schema_push_detection` unset): no ORM schema file is in scope. Skipped.
- Security (`workflow.security_enforcement` true, ASVS level 1, block on `high`): the threat model below has no open
  `high` threat.
- Gates, measured on 2026-12-21: the text parts of the Task 1 and Task 2 gates ran in bash and in zsh at 21dac406 in the
  main checkout, where they failed with one message per missing change, and on a simulated result in a scratch clone
  (the planned diff applied, both todos closed with `todo complete` plus an Outcome, two commits), where they passed.
  The command-run part of the Task 1 gate ran against the simulated skill with the installed codex-cli 0.179.0: both
  headers printed `model:`, `reasoning effort:` and `sandbox: read-only` lines equal to the configuration, and both
  replies were "OK". With a fake codex binary and the effort changed to `medium` in scratch copies of the
  configuration, the base skill failed the header check and the simulated skill passed it, so the commands follow the
  configuration. On the simulated result the seven targeted lint steps, `checkAdrs`, `checkGsdConfigPolicy`,
  `checkToolingInventory`, `spotlessCheck` and both architecture suites passed; the widest added line has 119 columns.
</planner_contributions>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/todos/pending/2026-12-20-drop-the-back-mention-and-stale-cli-stamps-from-independent.md
@.planning/todos/pending/2026-12-20-make-planning-config-json-the-one-owner-of-the-codex-model-s.md
@.claude/skills/independent-reviews/SKILL.md
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@.claude/skills/verify-before-commit/SKILL.md

Base commit of the plan: 21dac406 (`base_revision` of `.planning/quick-batches/261221-htk/BATCH.json`). Line numbers
below are those at 21dac406.

Places:

- `.claude/skills/independent-reviews/SKILL.md`: 12-13 the ADR-0030 bullet with the back-mention; 15 the ADR-0004
  bullet, which said ADR-0004 owns the pinned values; 34-36 how Codex gets its model; 55 the stamp line before the
  first command block; 57-62 the command block of the Codex second opinion; 64-68 the explanation of its options;
  94-103 the command block of the reader pass; 105-111 the paragraph after it, with the stamps at 108-109.
- `docs/adr/0004-gsd-configuration.md`: 453-456 the four review keys with their values; 463-468 the pinning bullet;
  469-474 the window bullet; 536-572 the update notes of More Information, the last of 2026-12-21 (261221-f3l); the
  front matter `date` is `"2026-12-21"`.
- `docs/tooling.md`: 651-657 "What to expect from `/gsd-review`."; 874-875 the end of the `.claude/settings.json`
  bullet of "Tracked Claude Code files".
- `.claude/skills/orchestrate-gsd/SKILL.md`: 55, in the section Cross-AI plan review.

The planned diff, made in a scratch clone at 21dac406 and checked there (the note's day is 2026-12-21; on a later day
use that day in the note and in the front matter `date`). Hunk numbers in the tasks count from the top of each file.

````diff
diff --git a/.claude/skills/independent-reviews/SKILL.md b/.claude/skills/independent-reviews/SKILL.md
--- a/.claude/skills/independent-reviews/SKILL.md
+++ b/.claude/skills/independent-reviews/SKILL.md
@@ -12,5 +12,5 @@ rules of these reviews stay with their owners, which this skill cites and does n
 - ADR-0030 (part Reviews) owns the decision that an upstream text or patch gets these reviews and that none replaces
-  another, and the steps of a pull request in the skill for upstream contributions say where they come.
+  another.
 - ADR-0044 owns how a finding counts, by its meaning, and says that the author alone confirms that a text is clear.
-- ADR-0004 owns the pinned Codex model and effort and the approval of what goes to OpenAI.
+- ADR-0004 owns the decision to pin the Codex model and effort, and the approval of what goes to OpenAI.
 - The `writing-for-readers` skill owns the brief, the reader line and the triage of the reader pass (section "Reader
@@ -35,3 +35,3 @@ This skill is the one place that names the model of the fresh agent, so a change
 with the model and the reasoning effort that `review.models.codex` and `review.effort.codex` of `.planning/config.json`
-pin (ADR-0004). The commands below name both, so they change together with those keys.
+pin (ADR-0004). The commands below read both from there, so a change of those keys needs no edit here.
 
@@ -54,3 +54,5 @@ How the findings of this pass count is decided by ADR-0044.
 
-Run it from any directory. The command is verified against `codex exec --help` of codex-cli 0.175.0 (2026-12-10):
+Run it in this repository's checkout, a linked worktree included, because it reads the model and the effort from
+`.planning/config.json` with `gsd_run`. When `gsd_run` is not on `PATH`, define it with the resolver in
+`.claude/gsd-core/references/gsd-run-resolver.md`.
 
@@ -58,5 +60,7 @@ Run it from any directory. The command is verified against `codex exec --help` o
 REVIEW_DIR=$(mktemp -d)
+CODEX_MODEL=$(gsd_run query config-get review.models.codex --raw)
+CODEX_EFFORT=$(gsd_run query config-get review.effort.codex --raw)
 # write the request to "$REVIEW_DIR/prompt.md"
-codex exec --sandbox read-only --ephemeral --model gpt-6.2-sol -c model_reasoning_effort=high --cd <directory> \
-  --output-last-message "$REVIEW_DIR/review.md" - <"$REVIEW_DIR/prompt.md"
+codex exec --sandbox read-only --ephemeral --model "${CODEX_MODEL:?}" -c "model_reasoning_effort=${CODEX_EFFORT:?}" \
+  --cd <directory> --output-last-message "$REVIEW_DIR/review.md" - <"$REVIEW_DIR/prompt.md"
 ```
@@ -66,4 +70,5 @@ the working directory (this repository's root for a draft, the upstream clone fo
 writes the review to a file, and `-` reads the request from standard input. `--model` and `-c model_reasoning_effort`
-match the GSD lane (`review.models.codex`, `review.effort.codex`); change them together with those keys. Pass no option
-that widens or bypasses the sandbox, the approvals or the project trust.
+get the values of the GSD lane from `review.models.codex` and `review.effort.codex`, and `:?` stops the command when a
+value comes back empty, as `config-get` returns it outside a GSD project. Pass no option that widens or bypasses the
+sandbox, the approvals or the project trust.
 
@@ -95,2 +100,4 @@ request (the brief and the reader line) and the triage rule. These are the comma
 REVIEW_DIR=$(mktemp -d); EMPTY=$(mktemp -d)
+CODEX_MODEL=$(gsd_run query config-get review.models.codex --raw)
+CODEX_EFFORT=$(gsd_run query config-get review.effort.codex --raw)
 git -C "$EMPTY" init -q
@@ -100,12 +107,11 @@ git -C "$EMPTY" init -q
   "$(cat "$REVIEW_DIR/reader-prompt.md")" </dev/null) >"$REVIEW_DIR/reader-claude.md"
-codex exec --sandbox read-only --ephemeral --model gpt-6.2-sol -c model_reasoning_effort=high --cd "$EMPTY" \
-  --output-last-message "$REVIEW_DIR/reader-codex.md" - <"$REVIEW_DIR/reader-prompt-codex.md"
+codex exec --sandbox read-only --ephemeral --model "${CODEX_MODEL:?}" -c "model_reasoning_effort=${CODEX_EFFORT:?}" \
+  --cd "$EMPTY" --output-last-message "$REVIEW_DIR/reader-codex.md" - <"$REVIEW_DIR/reader-prompt-codex.md"
 ```
 
-The fresh agent runs in print mode, with no tools, in safe mode (so no `CLAUDE.md`, skills, plugins, hooks or MCP
-servers), without session persistence and in an empty working directory. Codex gets an empty directory that `git init`
-makes a repository, so the repository under review is out of its reach and no option that bypasses a check is needed.
-Both commands were run with Claude Code 2.1.346 and codex-cli 0.177.1 on 2026-12-12, and the Claude command again with
-`--model opus` on Claude Code 2.1.346 on 2026-12-14. Judge the findings of both passes by their meaning (ADR-0044) and
-list the reader-pass findings next to the fact-pass findings. The author alone confirms the clarity of a text
-(ADR-0044).
+Run them in this repository's checkout, as the command above. The fresh agent runs in print mode, with no tools, in
+safe mode (so no `CLAUDE.md`, skills, plugins, hooks or MCP servers), without session persistence and in an empty
+working directory. Codex gets an empty directory that `git init` makes a repository, so the repository under review is
+out of its reach and no option that bypasses a check is needed. Judge the findings of both passes by their meaning
+(ADR-0044) and list the reader-pass findings next to the fact-pass findings. The author alone confirms the clarity of a
+text (ADR-0044).
diff --git a/.claude/skills/orchestrate-gsd/SKILL.md b/.claude/skills/orchestrate-gsd/SKILL.md
--- a/.claude/skills/orchestrate-gsd/SKILL.md
+++ b/.claude/skills/orchestrate-gsd/SKILL.md
@@ -54,3 +54,4 @@ decision of 2026-12-19.
   minutes, and the project settings let a Bash call run 30 minutes (`BASH_MAX_TIMEOUT_MS`, ADR-0004).
-- When the lane refuses a prompt as too large, the limits are in `docs/tooling.md`, section "Reviews".
+- When the lane refuses a prompt as too large, the limits are in ADR-0004, decision "Codex is the default cross-AI
+  reviewer".
 - Reason: quick task 261210-fuf, which made Codex the default reviewer on 2026-12-10.
diff --git a/docs/adr/0004-gsd-configuration.md b/docs/adr/0004-gsd-configuration.md
--- a/docs/adr/0004-gsd-configuration.md
+++ b/docs/adr/0004-gsd-configuration.md
@@ -452,4 +452,4 @@ Cost: a check costs more than on `haiku`. The author accepted this with the `--v
 
-Four keys under `review` are set: `default_reviewers` is `["codex"]`, `models.codex` is `"gpt-6.2-sol"`,
-`effort.codex` is `"high"` and `context_window_tokens.codex` is `500000`. `review.parallel_lanes` and
+Four keys under `review` are set: `default_reviewers`, `models.codex`, `effort.codex` and
+`context_window_tokens.codex`, and `.planning/config.json` holds their values. `review.parallel_lanes` and
 `review.timeouts.codex` stay unset. The author decided on 2026-12-10 that Codex is the default reviewer and approved
@@ -463,7 +463,7 @@ Why: an independent model family should review the plans in `/gsd-review --phase
 - The model and the effort are pinned (author decision, 2026-12-10), so a review does not depend on the configuration
-  of the machine that runs it, and the window below belongs to the model this file names. GSD passes
-  `--model gpt-6.2-sol` and `-c model_reasoning_effort=high`. `codex exec --help` of codex-cli 0.175.0 marks `-c` as
-  deprecated but has no dedicated effort option, so the lane uses it until Codex offers one. REVIEWS.md records the
-  model with a `(reasoning=high)` suffix. A new model is a manual change of `models.codex` and the window together;
-  Renovate does not track model names.
+  of the machine that runs it, and the window below belongs to the model that `models.codex` names. GSD passes the
+  model as `--model` and the effort as `-c model_reasoning_effort`. `codex exec --help` of codex-cli 0.175.0 marks
+  `-c` as deprecated but has no dedicated effort option, so the lane uses it until Codex offers one. REVIEWS.md
+  records the model with the effort as a `(reasoning=<effort>)` suffix. A new model is a manual change of
+  `models.codex` and the window together; Renovate does not track model names.
 - The window. The lane assumes 272,000 tokens and refuses a prompt above 65% of it, never trimming it. The prompt holds
@@ -472,4 +472,7 @@ Why: an independent model family should review the plans in `/gsd-review --phase
   divided by 4), which the default cap of 176,800 tokens would refuse. The model cache of the CLI
-  (`~/.codex/models_cache.json`, fetched on 2026-12-10) gives gpt-6.2-sol a `context_window` of 500000, so the cap
-  becomes 325,000 tokens.
+  (`~/.codex/models_cache.json`, fetched on 2026-12-10) gives the pinned model a `context_window` of 500000, so the
+  cap becomes 325,000 tokens. The CLI sets a lower limit: it refuses a turn whose input exceeds 1,048,576 characters
+  (`input_too_large`, quick task 261215-fy2), 262,144 tokens by the same estimate. A prompt between the two limits
+  passes GSD and fails in the CLI, so 262,144 tokens is the effective limit of the lane, and a phase of Phase 3's
+  size fits.
 - Parallel lanes and the timeout stay unset. One lane has nothing to run in parallel, and the lane floor of 20 minutes
@@ -572,2 +575,7 @@ Why: an independent model family should review the plans in `/gsd-review --phase
   `.planning/config.json` and `governance/gsd-config-policy.json` name its new directory. No decision changed.
+- Updated on 2026-12-21 (recorded by quick task 261221-hto): the Codex decision names the keys under `review` but no
+  longer their values, which `.planning/config.json` holds and `governance/gsd-config-policy.json` pins, so no other
+  text restates them (ADR-0029, rule 2). The limit that the Codex CLI sets on the input of a turn moved here from
+  `docs/tooling.md`, section "Reviews", which now cites this decision for the limits of the lane. No decision
+  changed.
 
diff --git a/docs/tooling.md b/docs/tooling.md
--- a/docs/tooling.md
+++ b/docs/tooling.md
@@ -650,9 +650,4 @@ so `~/.codex/config.toml` does not decide them (both in ADR-0004). Keep `sandbox
 
-**What to expect from `/gsd-review`.** The lane runs up to 20 minutes, and the project settings raise
-`BASH_MAX_TIMEOUT_MS` to 1800000, so that one Bash call can hold the whole lane. GSD refuses, and
-never trims, a prompt above 65% of the window in `review.context_window_tokens.codex` (500000, so 325,000 tokens by GSD's
-estimate, which is the prompt's length in characters divided by 4). The Codex CLI sets a lower limit: codex-cli 0.177.4
-refuses a turn whose input exceeds 1,048,576 characters (`input_too_large`, quick task 261215-fy2), which is 262,144
-tokens by the same estimate. A prompt between the two limits passes GSD and fails in the CLI, so 262,144 is the
-effective limit of the lane. A phase of Phase 3's size, about 221,000 tokens, fits.
+**What to expect from `/gsd-review`.** A Codex review has a time limit and a size limit, which
+[ADR-0004](adr/0004-gsd-configuration.md#decision-codex-is-the-default-cross-ai-reviewer) gives with their reasons.
 
@@ -874,3 +869,4 @@ Only these files under `.claude/` are tracked:
   settings schema in `config/json-schemas/` (see [Qodana](#qodana)). Its `env` block raises the Bash timeout cap
-  (`BASH_MAX_TIMEOUT_MS`) to 30 minutes for the Codex review lane ([Reviews](#reviews)).
+  (`BASH_MAX_TIMEOUT_MS`) for the Codex review lane
+  ([ADR-0004](adr/0004-gsd-configuration.md#decision-codex-is-the-default-cross-ai-reviewer)).
 - `.claude/CLAUDE.md`, the project instructions. The sections between the GSD markers are generated by
````

Formatting: Spotless and editorconfig-checker exclude `.claude/` and `.planning/`, and Vale lints `docs/` only, so the
skill lines stay exactly as written here; Prettier keeps line breaks (`proseWrap: preserve`). The `+` lines of the two
docs files passed Vale, typos and `spotlessCheck` in the scratch clone.

Texts that cite what this plan changes, with the planner's expected answers (Task 3 confirms each on the final commit):

- `.claude/skills/upstream-contribution/SKILL.md:21`, `:58`, `:113`, `:118`, `:195`: they send their user to the
  independent-reviews skill for the steps and the brief. True; the skill keeps both and no longer names them back.
- `.claude/skills/writing-for-readers/SKILL.md` (sibling 261221-htm) and the independent-reviews lines it relies on,
  16-17, 90-92 and the sentence "Judge the findings of both passes by their meaning (ADR-0044) ..." (109-111). True;
  unchanged in content (D-E).
- `docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md:81` (the admitted skill) and
  `docs/adr/0030-upstream-publication-after-reviews-and-approval.md:272`: the skill holds the steps of the fresh-agent and
  Codex reviews. True.
- `docs/adr/0004-gsd-configuration.md:503-504`: "the second-opinion command is in the project skill
  `independent-reviews`". True.
- `docs/tooling.md:632` and `:637`: the skill holds the brief and the agent follows it. True.
- `docs/tooling.md:645-649` (Setup): the project pins the model and the effort in the two keys, "both in ADR-0004".
  True: ADR-0004 still decides the pinning and names the keys.
- Citers of the Reviews section for the setup: `.claude/skills/independent-reviews/SKILL.md:18`,
  `docs/adr/0004-gsd-configuration.md:497` and `:540`, `docs/tooling.md:26`, `:68` and `:948`,
  `scripts/doctor.sh:861`. True: the section keeps the setup and the list of reviews.
- Citers of the dropped limits paragraph: `docs/tooling.md:875` and `.claude/skills/orchestrate-gsd/SKILL.md:55`, both
  changed by D-D. No other citer: `git grep` for the limits, `context_window`, "too large" and the Reviews anchor over
  `.claude/skills`, `docs`, `AGENTS.md`, `.github` and `scripts` found none on 2026-12-21.
- Records (`docs/upstream/0004-*.md:1789`, `docs/upstream/0031-*.md:113`, the completed todo of 2026-12-15 and the
  planning history) keep the model name and old versions as dated facts (ADR-0029, rule 4).

Found with `git grep -n -i -e 'independent-reviews' -e 'independent reviews' -e 'section "Reviews"' -e '#reviews'` and a
search for the model, the effort and the limit values over the tracked tree, records excluded.

Expected answers of the ADR-0029 review (the four questions of Confirmation, asked about each whole artifact):

- The independent-reviews skill. 1: yes, the steps and commands of the independent reviews of a text or patch that GSD
  does not review. 2: yes, the model and the effort come from the configuration, the fresh agent's model is owned here,
  every other rule is cited. 3: yes, its links point to owners (`writing-for-readers`, `docs/tooling.md`,
  `.planning/config.json`, the resolver) and none points back to a user. 4: yes.
- ADR-0004. 1: yes, the decisions about the GSD configuration. 2: yes for the Codex decision; dated measurements and
  approved values recorded with a decision are reasons, not copies (rule 4). 3: yes, a record whose links are citations.
  4: yes.
- `docs/tooling.md`. 1: yes, how to install, set up and operate the repository's tools. 2: the Reviews section restates
  no lane limit, model or effort. 3: yes for the two changed links. 4: yes. Report any "no" elsewhere on the page.
- The orchestrate-gsd skill. 1: yes. 2: line 54 states the 20 and 30 minutes as the Bash timeout an orchestrator must
  pass; report it if you judge it a copy, without editing it. 3: yes, line 55 now names the owner of the limits. 4: yes.
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Make both Codex commands of independent-reviews read the configuration, drop the back-mention and the stamps, and run them end to end</name>
  <files>.claude/skills/independent-reviews/SKILL.md</files>
  <read_first>
    - .claude/skills/independent-reviews/SKILL.md, whole
    - .planning/config.json, the `review` object (lines 153-166)
    - .claude/gsd-core/references/gsd-run-resolver.md (in the main checkout when the worktree lacks `.claude/gsd-core/`)
    - both todos named in the objective, whole
    - the context block of this plan: the places and the planned diff of `.claude/skills/independent-reviews/SKILL.md`
  </read_first>
  <action>
Apply the eight hunks of `.claude/skills/independent-reviews/SKILL.md` from the planned diff, prove that both Codex
commands run as written with the values of the configuration, and commit the skill alone.

1. Check the installed CLI first: run `codex --version` and `codex exec --help`. If the help lists a dedicated option
   for the reasoning effort or no longer lists `-c`, stop and report, because that is a revisit trigger of ADR-0004 and
   changes the commands of D-A. Record the version line for the SUMMARY.
2. Per D-B, apply hunk 1 (the ADR-0030 bullet ends after "none replaces another."), hunk 3 (the stamp line becomes the
   three lines on the checkout and the resolver, per D-A) and hunk 8 (the paragraph after the reader block loses its
   stamp sentence and starts with "Run them in this repository's checkout, as the command above."). Per D-A, apply hunk 2
   (the ADR-0004 bullet), hunk 4 (the two first lines after line 34), hunks 5 and 7 (the two command blocks: two
   `gsd_run query config-get` lines each and the guarded codex line) and hunk 6 (the explanation of the options). Use the
   Edit tool with the `-` lines as the old text and the `+` lines as the new text, word for word; do not run Prettier
   with write on `.claude/`. Lines 1-4, 16-17 and 90-92 stay byte-identical (D-E).
3. Make sure `gsd_run` resolves in your shell: `command -v gsd_run` prints a path. If it prints nothing, resolve the
   tool as `T=.claude/gsd-core/bin/gsd-tools.cjs; test -f "$T" || T="$(sed -n 's|^gitdir: \(.*\)/\.git/worktrees/.*$|\1|p' .git)/$T"`
   and run the verify command with `PATH="$(cd "$(dirname "$T")" && pwd):$PATH"`, and say so in the SUMMARY. Check that
   `gsd_run query config-get review.models.codex --raw` and `gsd_run query config-get review.effort.codex --raw` print
   the same values as `jq -r '.review.models.codex'` and `jq -r '.review.effort.codex'` on `.planning/config.json`.
4. Stage with plain git, one command per call: `git add -- .claude/skills/independent-reviews/SKILL.md`. Commit with the
   message `docs(quick-261221-hto): read the Codex model and effort from the GSD config in independent-reviews` and the
   Co-Authored-By trailer of your attribution instructions. Do not use `gsd-tools query commit` (UP-0033).
5. Run the verify command. It extracts both command blocks from the committed skill, replaces only the comment lines
   (with a one-sentence request, "Reply with the single word OK.") and the directory placeholder (with a temporary git
   directory), drops the `claude -p` command of the reader block, and runs each block once under `zsh -f` against the
   real Codex CLI. Both runs use empty temporary git directories, so no file of the repository goes to OpenAI; the lane
   and its egress are approved in ADR-0004. Keep the directory that the command prints after "codex logs:" and copy the
   `model:`, `reasoning effort:` and `sandbox:` header lines of both runs and both replies into the SUMMARY. A failed run
   is fixed at its root; if the fix would change the commands beyond the planned diff, stop and report.
  </action>
  <verify>
    <automated>K=.claude/skills/independent-reviews/SKILL.md; m=0; M=$(jq -er '.review.models.codex' .planning/config.json) || { echo "cannot read review.models.codex"; m=1; }; E=$(jq -er '.review.effort.codex' .planning/config.json) || { echo "cannot read review.effort.codex"; m=1; }; test -f "$K" || { echo "the skill is missing"; m=1; }; ! grep -n -F -e "$M" -e "model_reasoning_effort=$E" "$K" || { echo "the skill restates a value of the config"; m=1; }; ! grep -n -E 'codex-cli [0-9]|Claude Code [0-9]|verified against' "$K" || { echo "a CLI version stamp is left"; m=1; }; ! grep -n -i -E 'upstream contributions|upstream-contribution' "$K" || { echo "the back-mention is left"; m=1; }; for l in '- The `writing-for-readers` skill owns the brief, the reader line and the triage of the reader pass (section "Reader' 'request (the brief and the reader line) and the triage rule. These are the commands:'; do grep -q -x -F -- "$l" "$K" || { echo "a line that sibling 261221-htm relies on changed: $l"; m=1; }; done; N=$(tr '\n' ' ' <"$K") || m=1; case "$(printf '%s' "$N" | tr -s ' ')" in *'Judge the findings of both passes by their meaning (ADR-0044) and list the reader-pass findings next to the fact-pass findings.'*) ;; *) echo "the judging sentence of the reader pass is gone"; m=1 ;; esac; B=$(git show 21dac406:"$K") || { echo "reading the base skill failed"; m=1; }; test "$(sed -n 3p "$K")" = "$(printf '%s\n' "$B" | sed -n 3p)" || { echo "the description changed"; m=1; }; git diff --quiet HEAD -- "$K" || { echo "the skill has uncommitted changes"; m=1; }; L=$(git log -1 --format=%H -- "$K") && G=$(git show --name-only --no-renames --format= "$L") || { echo "listing the last commit of the skill failed"; m=1; }; test "$G" = "$K" || { echo "the last commit of the skill holds other paths: $G"; m=1; }; W=$(mktemp -d); awk -v req='printf "Reply with the single word OK.\\n" >"$REVIEW_DIR/prompt.md"; git -C "$REVIEW_DIR" init -q' '/^## Codex second opinion$/{s=1} s&&/^[`][`][`]bash$/{f=1;next} f&&/^[`][`][`]$/{exit} f&&/^#/{print req; next} f{gsub(/[<]directory[>]/,"\"$REVIEW_DIR\""); print} END{print "printf %s \"$REVIEW_DIR\" >&3"}' "$K" >"$W/fact.sh" || m=1; awk -v req='printf "Reply with the single word OK.\\n" >"$REVIEW_DIR/reader-prompt-codex.md"' '/^## Reader pass$/{s=1} s&&/^[`][`][`]bash$/{f=1;next} f&&/^[`][`][`]$/{exit} f&&/claude -p/{k=1;next} f&&k{k=0;next} f&&/^#/{if(!c++)print req; next} f{print} END{print "printf %s \"$REVIEW_DIR\" >&3"}' "$K" >"$W/reader.sh" || m=1; for b in fact reader; do for l in 'CODEX_MODEL=$(gsd_run query config-get review.models.codex --raw)' 'CODEX_EFFORT=$(gsd_run query config-get review.effort.codex --raw)'; do grep -q -x -F -- "$l" "$W/$b.sh" || { echo "the $b block lacks: $l"; m=1; }; done; grep -q -F -- '--model "${CODEX_MODEL:?}" -c "model_reasoning_effort=${CODEX_EFFORT:?}"' "$W/$b.sh" || { echo "the codex line of the $b block does not take both values from the reads"; m=1; }; d=$(zsh -f "$W/$b.sh" 3>&1 >"$W/$b.out" 2>"$W/$b.err") || { echo "the $b block failed:"; tail -n 5 "$W/$b.err"; m=1; continue; }; for l in "model: $M" "reasoning effort: $E" "sandbox: read-only"; do grep -q -x -F -- "$l" "$W/$b.err" || { echo "$b: the codex header lacks: $l"; m=1; }; done; o="$d/review.md"; test "$b" = reader && o="$d/reader-codex.md"; test -s "$o" || { echo "$b: no reply in $o"; m=1; }; done; echo "codex logs: $W"; test "$m" = 0</automated>
    Baselines, measured on 2026-12-21, in gate order; the text part ran in bash and zsh, at 21dac406 in the main checkout
    and on the simulated result in a scratch clone.
    - lines of the skill that hold the configured model, or `model_reasoning_effort=` with the configured effort: [HEAD=2 EXPECT==0]
    - lines with a CLI version stamp (`codex-cli` or Claude Code followed by a version, or "verified against"): [HEAD=3 EXPECT==0]
    - lines with the back-mention: [HEAD=1 EXPECT==0]
    - the two lines that sibling 261221-htm relies on, and the judging sentence: [HEAD=present EXPECT==present GUARD MUTATION: the reader-pass triage bullet widened to both passes; caught]
    - line 3, the description, equal to 21dac406: [HEAD=present EXPECT==present GUARD MUTATION: the description edited and committed with the skill; caught here and by the claude-md step]
    - a last commit of the skill that holds only the skill: [HEAD=absent EXPECT==present]
    - each block holding both `gsd_run query config-get` reads and the guarded `--model ... -c ...` pair: [HEAD=absent EXPECT==present]
    - failed header checks or missing replies when both blocks run as written: [HEAD=0 EXPECT==0 GUARD MUTATION: with a fake codex and the effort set to medium in scratch copies of the configuration, the base skill failed the header check of both blocks and the simulated skill passed; on the simulated result with codex-cli 0.179.0 both headers matched the configuration and both replies were "OK"]
  </verify>
  <done>Both command blocks read the model and the effort with `gsd_run query config-get` and pass them through `:?`
  guards (D-A); the back-mention and every CLI version stamp are gone (D-B); the description and the lines that sibling
  261221-htm relies on are unchanged (D-E); the skill is committed alone; each Codex command ran once as written with
  the installed CLI and printed the configured model and effort with the read-only sandbox.</done>
</task>

<task type="auto">
  <name>Task 2: Leave the values and the lane limits to their owners in ADR-0004, the tooling page and orchestrate-gsd, and close both todos</name>
  <files>docs/adr/0004-gsd-configuration.md, docs/tooling.md, .claude/skills/orchestrate-gsd/SKILL.md, .planning/todos/pending/2026-12-20-drop-the-back-mention-and-stale-cli-stamps-from-independent.md, .planning/todos/pending/2026-12-20-make-planning-config-json-the-one-owner-of-the-codex-model-s.md, .planning/todos/completed/2026-12-20-drop-the-back-mention-and-stale-cli-stamps-from-independent.md, .planning/todos/completed/2026-12-20-make-planning-config-json-the-one-owner-of-the-codex-model-s.md</files>
  <read_first>
    - docs/adr/0004-gsd-configuration.md, front matter, the decision "Codex is the default cross-AI reviewer" (lines
      451-504) and More Information (lines 534-572)
    - docs/tooling.md, section Reviews (lines 615-664) and section Tracked Claude Code files (lines 866-880)
    - .claude/skills/orchestrate-gsd/SKILL.md, section Cross-AI plan review (lines 51-56)
    - .planning/todos/completed/2026-12-20-rename-the-verify-touched-modules-skill-to-verify-before-com.md, section
      Outcome, as the form
    - the context block of this plan: the planned diff of the three files
  </read_first>
  <action>
Apply the planned hunks of the three files, close both todos through GSD and commit them together.

1. Run `date +%F`. Per D-C, apply the four hunks of `docs/adr/0004-gsd-configuration.md` with the Edit tool, word for
   word, with that day in the new update note. If the day is not 2026-12-21, also set the front matter `date` to it.
2. Per D-D, apply the two hunks of `docs/tooling.md` and the one hunk of `.claude/skills/orchestrate-gsd/SKILL.md` with
   the Edit tool, word for word. Do not run Prettier with write on `.claude/`; run `spotlessApply` only if
   `spotlessCheck` fails on a docs file, and then show the change it made in the SUMMARY.
3. Per D-F, close both todos through GSD. Resolve the tool first, because a linked worktree lacks `.claude/gsd-core/`:
   `T=.claude/gsd-core/bin/gsd-tools.cjs; test -f "$T" || T="$(sed -n 's|^gitdir: \(.*\)/\.git/worktrees/.*$|\1|p' .git)/$T"`.
   Then run `node "$T" todo complete 2026-12-20-drop-the-back-mention-and-stale-cli-stamps-from-independent.md --cwd "$PWD"`
   and `node "$T" todo complete 2026-12-20-make-planning-config-json-the-one-owner-of-the-codex-model-s.md --cwd "$PWD"`,
   one per call. Each writes the file to `.planning/todos/completed/` with `completed:` and `status: completed` and
   removes the pending copy. If a completed file does not appear under the current checkout, or a pending copy is still
   there, stop and report: the verb used another planning root.
4. Append, with the Edit tool, a section `## Outcome` at the end of each completed todo, in the form of the Outcome named
   in read_first, starting "Done in quick task 261221-hto (<day>)." with the day of step 1. For the todo on the
   back-mention and the stamps, say: done together with the todo on the Codex model settings; the skill no longer says
   which skill uses it, so the link runs one way (ADR-0029, rule 3); it carries no CLI version stamp, because each Codex
   command ran once on that day with the installed CLI and the summary records the version and the header. For the todo
   on the Codex model settings, say: both commands read the model and the effort with `gsd_run query config-get`,
   chosen over the `jq` of its Solution because the project runs every step that a GSD verb covers through that verb;
   ADR-0004 names the `review` keys without their values and carries an update note; the limits paragraph of the
   tooling page is gone, its CLI input limit moved into the window bullet of ADR-0004, and the page and the
   orchestrate-gsd skill cite the ADR-0004 decision for the limits; outside the records the model value stays only in
   `.planning/config.json` and in its policy copy `governance/gsd-config-policy.json`, which `checkGsdConfigPolicy`
   compares with it, so the check of its Verification finds that copy by design. Both end with the plan and summary
   directory `.planning/quick/261221-hto-drop-the-back-mention-and-stale-cli-stamps-from-independent/` as a code span.
   Do not run Prettier with write on `.planning/`.
5. Stage with plain git, one command per call and no `&&` chain: `git add -- docs/adr/0004-gsd-configuration.md`,
   `git add -- docs/tooling.md`, `git add -- .claude/skills/orchestrate-gsd/SKILL.md`, then `git add --` each completed
   todo and each pending todo path (this stages the deletions). Commit with the message
   `docs(quick-261221-hto): leave the Codex model, effort and lane limits to their owners` and the Co-Authored-By
   trailer of your attribution instructions. Do not use `gsd-tools query commit` (UP-0033). Then run the verify command.
  </action>
  <verify>
    <automated>``A=docs/adr/0004-gsd-configuration.md; T=docs/tooling.md; O=.claude/skills/orchestrate-gsd/SKILL.md; F1=2026-12-20-drop-the-back-mention-and-stale-cli-stamps-from-independent.md; F2=2026-12-20-make-planning-config-json-the-one-owner-of-the-codex-model-s.md; m=0; M=$(jq -er '.review.models.codex' .planning/config.json) || { echo "cannot read review.models.codex"; m=1; }; E=$(jq -er '.review.effort.codex' .planning/config.json) || { echo "cannot read review.effort.codex"; m=1; }; H=$(git grep -l -F -e "$M" -e "model_reasoning_effort=$E" -e "(reasoning=$E)" -- . ':!.planning/config.json' ':!governance/gsd-config-policy.json' ':!docs/upstream/' ':!.planning/quick/' ':!.planning/todos/'); r=$?; test "$r" -le 1 || { echo "git grep failed"; m=1; }; test -z "$H" || { echo "a value of the config is restated in: $H"; m=1; }; for f in "$A" "$T" "$O"; do test -f "$f" || { echo "missing: $f"; m=1; }; done; grep -q -F '1,048,576 characters' "$A" || { echo "the CLI input limit is not in ADR-0004"; m=1; }; ! grep -n -E 'codex-cli [0-9]|1,048,576|325,000' "$T" || { echo "the tooling page still restates the limits of the lane"; m=1; }; for l in '**What to expect from `/gsd-review`.** A Codex review has a time limit and a size limit, which' '[ADR-0004](adr/0004-gsd-configuration.md#decision-codex-is-the-default-cross-ai-reviewer) gives with their reasons.' '  ([ADR-0004](adr/0004-gsd-configuration.md#decision-codex-is-the-default-cross-ai-reviewer)).'; do grep -q -x -F -- "$l" "$T" || { echo "the tooling page lacks the line: $l"; m=1; }; done; ! grep -n -F 'review lane ([Reviews](#reviews))' "$T" || { echo "the Bash cap still points to the Reviews section"; m=1; }; grep -q -x -F -- '- When the lane refuses a prompt as too large, the limits are in ADR-0004, decision "Codex is the default cross-AI' "$O" || { echo "orchestrate-gsd does not cite ADR-0004 for the limits"; m=1; }; D=$(sed -n 's/^- Updated on \([0-9-]*\) (recorded by quick task 261221-hto):.*/\1/p' "$A"); test -n "$D" || { echo "ADR-0004 has no update note of 261221-hto"; m=1; }; grep -q -x "date: \"$D\"" "$A" || { echo "the front matter date of ADR-0004 is not the day of the note"; m=1; }; for f in "$F1" "$F2"; do C=".planning/todos/completed/$f"; test ! -e ".planning/todos/pending/$f" || { echo "still pending: $f"; m=1; }; for l in 'status: completed' '## Outcome'; do grep -q -x -F -- "$l" "$C" 2>/dev/null || { echo "$f lacks the line: $l"; m=1; }; done; U=$(sed -n '/^## Outcome$/,$p' "$C" 2>/dev/null) || U=''; case "$U" in *261221-hto*) ;; *) echo "$f: the Outcome does not name 261221-hto"; m=1 ;; esac; done; L=$(git log -1 --format=%H -- "$A") && G=$(git show --name-only --no-renames --format= "$L") || { echo "listing the commit of ADR-0004 failed"; m=1; }; P=$(printf '%s\n' "$G" | LC_ALL=C sort | tr '\n' ' '); test "$P" = "$O .planning/todos/completed/$F1 .planning/todos/completed/$F2 .planning/todos/pending/$F1 .planning/todos/pending/$F2 $A $T " || { echo "the commit of ADR-0004 is not the planned set: $P"; m=1; }; W=$(git status --porcelain -- "$A" "$T" "$O" .planning/todos) || { echo "listing the work tree status failed"; m=1; }; test -z "$W" || { echo "uncommitted changes: $W"; m=1; }; test "$m" = 0 && mise x -- ./gradlew checkAdrs checkGsdConfigPolicy checkToolingInventory spotlessCheck --console=plain && mise x -- scripts/lint.sh typos vale latin-script claude-tracking claude-md link-cycles eol``</automated>
    Baselines, measured on 2026-12-21, in gate order; the text part ran in bash and zsh, at 21dac406 in the main checkout
    and on the simulated result in a scratch clone.
    - tracked non-record files that hold the configured model, or `model_reasoning_effort=` or `(reasoning=` with the configured effort (the skill and ADR-0004 at the base): [HEAD=2 EXPECT==0]
    - the CLI input limit in ADR-0004: [HEAD=absent EXPECT==present]
    - lines of the tooling page with a limit value or a CLI version: [HEAD=3 EXPECT==0]
    - the three planned lines of the tooling page that cite the ADR-0004 decision: [HEAD=absent EXPECT==present]
    - the Bash-cap link to the Reviews anchor: [HEAD=present EXPECT==absent GUARD MUTATION: the link left on the Reviews anchor; caught]
    - the orchestrate-gsd line that cites ADR-0004 for the limits: [HEAD=absent EXPECT==present]
    - the update note of 261221-hto with a day equal to the front matter date: [HEAD=absent EXPECT==present]
    - each todo in pending: [HEAD=present EXPECT==absent]; `status: completed`, `## Outcome` and 261221-hto in its Outcome: [HEAD=absent EXPECT==present]
    - the paths of the last commit of ADR-0004 equal to the planned seven: [HEAD=absent EXPECT==present]
    - uncommitted changes to the four files and `.planning/todos`: [HEAD=0 EXPECT==0 GUARD MUTATION: an uncommitted edit of another pending todo; caught]
    - exit status of the Gradle checks and of the seven lint steps: [HEAD=0 EXPECT==0 GUARD MUTATION: the ADR-0004 front matter date set to 2026-13-01 failed checkAdrs; caught. On the simulated result all of them passed]
  </verify>
  <done>ADR-0004 names the review keys without their values, holds the CLI input limit and carries the dated note of
  261221-hto with a matching front matter date (D-C); the tooling page and the orchestrate-gsd skill cite the ADR-0004
  decision for the limits, and the tooling page restates none (D-D); no non-record file outside the configuration and
  its policy holds the model or the effort; both todos are closed with an Outcome in the same commit as the three files
  (D-F); `checkAdrs`, `checkGsdConfigPolicy`, `checkToolingInventory`, `spotlessCheck` and the seven lint steps pass.</done>
</task>

<task type="auto">
  <name>Task 3: Check the citers, review every changed artifact against ADR-0029, write the SUMMARY and run the full verification</name>
  <files>.planning/quick/261221-hto-drop-the-back-mention-and-stale-cli-stamps-from-independent/261221-hto-SUMMARY.md</files>
  <read_first>
    - the four changed files and both completed todos, as committed by Tasks 1 and 2
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md, sections The four rules and Confirmation
    - .claude/skills/verify-before-commit/SKILL.md, section 2 (the checks for `docs/adr/`, for a file outside every
      module and for every change) and section 7 (what to report)
    - the context block of this plan: the citers and the expected ADR-0029 answers
  </read_first>
  <action>
Confirm that every citer still reads true, review each changed artifact against ADR-0029, write the SUMMARY and prove
the final commit with every check that covers it.

1. Per D-E, re-run the citer search of the context over the final commit:
   `git grep -n -i -e 'independent-reviews' -e 'independent reviews' -e 'section "Reviews"' -e '#reviews' -- .claude/skills docs AGENTS.md .github scripts .claude/CLAUDE.md`,
   plus a search for the configured model, the configured effort as `model_reasoning_effort=` and the limit values over
   the same paths. Read each hit that cites a changed passage against the committed text and record it in the SUMMARY
   with its answer, true as written or a "no" with the reason. The context holds the expected answers (all true). Hits
   in records are listed as records. A citer that reads false is not edited: stop and report it with a one-line
   proposal.
2. Ask the four questions of ADR-0029, Confirmation, about each whole changed artifact, the independent-reviews skill,
   ADR-0004, `docs/tooling.md` and the orchestrate-gsd skill, not only about the changed lines, and record for each the
   purpose sentence and every answer with its reason. The context holds the expected answers. A "no" outside the planned
   hunks is reported with a one-line proposal, not fixed (D-E).
3. Write the SUMMARY with `status: complete` in its front matter and the sections of the output block. In Notes for the
   orchestrator, say that `.planning/STATE.md` still lists both todos at their pending paths under Pending Todos (lines
   173 and 205 at 21dac406) for the coordinator to refresh; that no description changed, so `.claude/CLAUDE.md` needs no
   regeneration; that no governed path changed and `governance/gsd-config-policy.json` keeps the model value by the
   whole-file pin of ADR-0004; that the lines sibling 261221-htm relies on are unchanged; and that sibling 261221-htl
   rewrites the ADR-0043 entry of this skill. Leave the SUMMARY uncommitted: the batch coordinator commits it.
4. Run the verify command and record each command with its result and the commit it ran on in the section
   Verification. The architecture suites run because `docs/adr/` changed. No Kotlin or Gradle file changed, so Qodana
   does not run. A step of `scripts/lint.sh` that a local fallback skips or runs partly (zizmor without a token) is
   reported with the notice it printed. Fix a failing check at its root, with no suppression, baseline or skipped step;
   if the fix would change a file outside the planned diff, stop and report instead (D-E).
  </action>
  <verify>
    <automated>S=.planning/quick/261221-hto-drop-the-back-mention-and-stale-cli-stamps-from-independent/261221-hto-SUMMARY.md; m=0; for s in '## Codex runs' '## Citers' '## ADR-0029 review' '## Notes for the orchestrator' '## Verification'; do grep -q -x -F -- "$s" "$S" 2>/dev/null || { echo "SUMMARY lacks section: $s"; m=1; }; done; grep -q -x 'status: complete' "$S" 2>/dev/null || { echo "SUMMARY lacks status: complete"; m=1; }; W=$(git status --porcelain --untracked-files=no) || { echo "listing the work tree status failed"; m=1; }; test -z "$W" || { echo "uncommitted changes to tracked files: $W"; m=1; }; test "$m" = 0 && mise x -- ./gradlew checkAdrs checkGsdConfigPolicy checkToolingInventory spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain && mise x -- scripts/lint.sh</automated>
    Baselines, measured on 2026-12-21 (no SUMMARY exists at 21dac406).
    - SUMMARY sections missing: [HEAD=5 EXPECT==0]; the `status: complete` line: [HEAD=absent EXPECT==present]
    - changes to tracked files in the work tree: [HEAD=0 EXPECT==0 GUARD MUTATION: an edit of .planning/STATE.md; caught]
    - exit status of the Gradle checks and of the full lint run: [HEAD=0 EXPECT==0 GUARD MUTATION: the skill description edited and committed failed the claude-md step; caught. On the simulated result the Gradle checks, both architecture suites and the seven targeted lint steps passed]
  </verify>
  <done>The SUMMARY records both Codex runs, every citer with its answer, the four ADR-0029 answers for each changed
  artifact, the notes for the orchestrator and the Verification list; the two item commits are the only changes to
  tracked files; the Gradle checks, both architecture suites and the full `scripts/lint.sh` pass on them.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| The agent's shell to the Codex CLI and OpenAI | The skill's commands, and Task 1's verify, send a request to OpenAI under the signed-in ChatGPT account |
| `.planning/config.json` to the skill's commands | The commands now take the model and the effort from the configuration at run time |
| The skill and the docs to the agents and people who read them | Agents run the commands as written; people read the tooling page for what to expect |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261221-hto-01 | Information disclosure | the two Codex runs of the Task 1 verify | low | mitigate | Each run sends one fixed sentence from an empty temporary git directory, so no repository file or secret leaves the machine; ADR-0004 records the author's approval of the lane and its egress |
| T-261221-hto-02 | Tampering | a review that silently runs on another model or effort | medium | mitigate | `config-get` prints an empty line with exit status 0 outside the checkout (measured), so each codex line expands both values with `:?`, which stopped the command before Codex ran in bash and zsh; Task 1 checks the header against the configuration |
| T-261221-hto-03 | Elevation of privilege | Codex options that widen the sandbox | low | mitigate | The commands keep `--sandbox read-only --ephemeral` and add no option; the Task 1 run requires the header line `sandbox: read-only` |
| T-261221-hto-04 | Tampering | governed configuration and its policy | low | mitigate | No governed path changes; `checkGsdConfigPolicy` passes on the final commit, and the Task 3 gate fails on any tracked change besides the two item commits |
| T-261221-hto-05 | Repudiation | readers of texts that cite the moved limits or the skill | low | mitigate | Task 3 checks every citer against the final commit and records each answer; the ADR-0004 note and both Outcomes say what moved and why |
| T-261221-hto-SC | Tampering | npm/pip/cargo installs | low | accept | No package is installed; the lint tools come from the pinned `mise.lock` |
</threat_model>

<verification>
- The Task 1 gate passes on the skill commit, with both Codex runs printing the configured model and effort; the Task 2
  gate passes on the second commit; the Task 3 gate passes on the same commit with only the SUMMARY untracked.
- `mise x -- ./gradlew checkAdrs checkGsdConfigPolicy checkToolingInventory spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`
  ends `BUILD SUCCESSFUL`, and `mise x -- scripts/lint.sh` passes with every step; a step that a local fallback skips or
  runs partly is reported with the notice it printed.
- No Kotlin or Gradle file changes, so Qodana does not run.
</verification>

<success_criteria>
- The Codex model and effort are written only in `review.models.codex` and `review.effort.codex` of
  `.planning/config.json` (and its whole-file policy copy); the skill reads them at run time, and ADR-0004 and the
  tooling page cite the keys or the decision instead of the values (ADR-0029, rule 2).
- The skill carries no back-mention of its user and no CLI version stamp; the proof that its commands run is a dated
  record in the SUMMARY.
- Every limit of the review lane is written only in ADR-0004, which carries a dated update note; every citer reads true.
- Both todos are closed with an Outcome; only the declared files changed; every gate passes.
</success_criteria>

<output>
Create `.planning/quick/261221-hto-drop-the-back-mention-and-stale-cli-stamps-from-independent/261221-hto-SUMMARY.md`
with `status: complete` in its front matter and the sections `## Codex runs` (the CLI version, the day, the `model:`,
`reasoning effort:` and `sandbox:` header lines and the reply of each run, and any PATH adjustment of Task 1 step 3),
`## Citers` (each citer with its answer), `## ADR-0029 review` (the purpose sentence and questions 1 to 4 for each
changed artifact, with findings), `## Notes for the orchestrator` (the STATE.md lines of both todos, no regeneration of
`.claude/CLAUDE.md`, no governed path, the policy copy of the model value, the siblings 261221-htm and 261221-htl) and
`## Verification` (each command with its result and commit).
</output>

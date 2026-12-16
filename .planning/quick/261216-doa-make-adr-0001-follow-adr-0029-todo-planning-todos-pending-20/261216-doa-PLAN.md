---
phase: quick-261216-doa
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/adr/0036-one-lint-script-for-local-and-ci-runs.md
  - docs/adr/0001-workflow-permissions-and-required-checks.md
  - .planning/todos/completed/2026-12-14-make-adr-0001-follow-adr-0029.md
  - .planning/todos/pending/2026-12-14-make-adr-0001-follow-adr-0029.md
  - .planning/quick/261216-doa-make-adr-0001-follow-adr-0029-todo-planning-todos-pending-20/261216-doa-SUMMARY.md
files_deleted:
  - .planning/todos/pending/2026-12-14-make-adr-0001-follow-adr-0029.md
autonomous: true

must_haves:
  truths:
    - "ADR-0036 states the lint decision of the amendment of 2026-12-10 of ADR-0001 once, in its current form, with only the decision and its reason: scripts/lint.sh is the one entry point of the lint checks locally and in the CI lint job, the job skips no check, a local run may fall back and is then not equivalent to the job, the job runs the script in two workflow steps (the zizmor step with the job token, every other check without it, ADR-0001 cited for the token rule), the second step names the one check it leaves out so a new check needs no workflow edit, and the job installs exactly the tools the script needs (D-01, D-02)"
    - "ADR-0036 cites the section Lint of docs/tooling.md for the list of local fallbacks and for the exact invocations, and restates neither (D-03)"
    - "ADR-0001 keeps the token permissions and the two required contexts unchanged, keeps the rule that the job token of the lint job reaches its zizmor step alone, and cites ADR-0036 by ID for how the job runs the lint checks; the rest of the amendment of 2026-12-10, the consequence on adding a lint check and the More Information note of 2026-12-10 are gone (D-04)"
    - "The ruleset consequence of ADR-0001 is one sentence that the two contexts bind administrators too because the main ruleset has no bypass actor, citing ADR-0037, the owner of the main ruleset settings once 261216-dob lands; the restated rule on how a context that cannot pass gets fixed is gone, and the governance-success residual bullet still links ADR-0003 (D-05)"
    - "Every other line of ADR-0001 is unchanged against base 639cfc95, the amendment of 2026-12-15 included; the date line and a dated update note naming 261216-doa are the only additions outside the replaced regions"
    - "docs/tooling.md, scripts/ and .github/ are untouched, and the SUMMARY lists every place that cites ADR-0001 for a moved rule (D-06)"
    - "The SUMMARY answers the three questions of ADR-0029's Confirmation for ADR-0036 and the changed ADR-0001 (D-07)"
    - "The todo is in .planning/todos/completed/ with an Outcome note naming 261216-doa, ADR-0036 and ADR-0037 (D-08)"
    - "checkAdrs, spotlessCheck, both architecture suites and the full scripts/lint.sh pass on the final commit"
  artifacts:
    - path: "docs/adr/0036-one-lint-script-for-local-and-ci-runs.md"
      provides: "The one owner of the decision that the lint checks run through one script locally and in the CI lint job"
      contains: "../tooling.md#lint"
    - path: "docs/adr/0001-workflow-permissions-and-required-checks.md"
      provides: "Token permissions and required contexts, with the zizmor-step token rule and citations of ADR-0036 and ADR-0037"
      contains: "ADR-0036"
    - path: ".planning/todos/completed/2026-12-14-make-adr-0001-follow-adr-0029.md"
      provides: "The closed todo with its Outcome note"
      contains: "## Outcome"
    - path: ".planning/quick/261216-doa-make-adr-0001-follow-adr-0029-todo-planning-todos-pending-20/261216-doa-SUMMARY.md"
      provides: "Moved-rules map, citation inventory, ADR-0029 review, notes for the orchestrator, verification"
      contains: "## Places that cite ADR-0001 for a moved rule"
  key_links:
    - from: "docs/adr/0036-one-lint-script-for-local-and-ci-runs.md"
      to: "docs/adr/0001-workflow-permissions-and-required-checks.md"
      via: "the two-step job uses the rule of ADR-0001 that the job token reaches the zizmor step alone (Markdown link)"
    - from: "docs/adr/0036-one-lint-script-for-local-and-ci-runs.md"
      to: "docs/tooling.md"
      via: "a Markdown link to the section Lint (#lint) for the local fallbacks and the invocations"
    - from: "docs/adr/0001-workflow-permissions-and-required-checks.md"
      to: "docs/adr/0036-one-lint-script-for-local-and-ci-runs.md"
      via: "a plain-text citation ADR-0036 in the kept token paragraph and in the update note, no Markdown link, so the link graph stays one-way"
    - from: ".planning/quick/261216-doa-make-adr-0001-follow-adr-0029-todo-planning-todos-pending-20/261216-doa-SUMMARY.md"
      to: "docs/tooling.md"
      via: "the citation inventory names docs/tooling.md, scripts/lint.sh and ADR-0019 as places that still cite ADR-0001 for the moved lint decision"
---

<objective>
Make ADR-0001 follow ADR-0029: move the lint decision of its amendment of 2026-12-10 (one script, `scripts/lint.sh`, as
the entry point of the lint checks locally and in the CI `lint` job, run there in two workflow steps) into the new
ADR-0036, stated once in its current form with only the decision and its reason, and replace ADR-0001's restatement of
the `main` ruleset consequence with a citation of its owner. ADR-0001 keeps the workflow token permissions and the two
required contexts, including the rule that the job token reaches the zizmor step alone (D-01 to D-05).

Purpose: ADR-0001 is titled after token permissions and required status checks, but its amendment of 2026-12-10 decides
how the lint checks run, which changes when the lint toolchain changes (ADR-0029, Rule 1). Two of its passages copy rules
that other artifacts own: the local fallbacks and invocations that the section Lint of `docs/tooling.md` owns, and the
ruleset consequence that ADR-0003 owns today and ADR-0037 will own after sibling item 261216-dob (ADR-0029, Rule 2).

Output: ADR-0036, the narrowed ADR-0001, the todo closed with an Outcome note, and the SUMMARY with the moved-rules map,
the inventory of places that cite ADR-0001 for a moved rule, the ADR-0029 review and the verification list.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@.planning/todos/pending/2026-12-14-make-adr-0001-follow-adr-0029.md
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@docs/templates/adr.md
@docs/adr/0001-workflow-permissions-and-required-checks.md
@.claude/skills/writing-for-readers/SKILL.md
@.claude/skills/verify-touched-modules/SKILL.md

Batch decisions (from the batch item text; D-NN numbers are this plan's labels):

- D-01: the new ADR is `docs/adr/0036-<slug>.md`, no other number, following `docs/templates/adr.md`.
- D-02: it holds the lint decision of the amendment of 2026-12-10 (one entry point locally and in CI, the two-step job),
  stated once in its current form with only the decision and its reason, and supersedes that amendment except the token
  rule.
- D-03: it cites the section Lint of `docs/tooling.md` for the list of local fallbacks and the invocation details instead
  of restating them.
- D-04: ADR-0001 keeps the token permissions and the required contexts, including that the job token reaches the zizmor
  step alone, and cites ADR-0036.
- D-05: ADR-0001's restatement of the ADR-0003 ruleset consequence becomes a citation.
- D-06: `docs/tooling.md`, scripts and workflows are not edited; the SUMMARY lists every place that cites ADR-0001 for a
  moved rule.
- D-07: the review question of ADR-0029 is applied to the result.
- D-08: the todo is closed with an Outcome note and moved to `.planning/todos/completed/`.

Planning decisions:

- Slug and title: `docs/adr/0036-one-lint-script-for-local-and-ci-runs.md`, title
  `# ADR-0036: One lint script for local and CI runs`. Status `accepted` (it restates the author decision of 2026-12-10),
  no `### Coming from aggregates` subsection (a tooling decision that an aggregate design would decide the same way), so
  `scripts/adr/shape-check.sh` does not apply. ADR-0001 stays `accepted`: `checkAdrs` knows only whole-ADR supersession,
  so the partial supersession is prose in ADR-0036's More Information and ADR-0001's update note, as in batch 1
  (ADR-0033 and ADR-0010).
- Decision versus details (D-03): ADR-0036 states that the job skips no check and that a local run may fall back and is
  then not equivalent to the job; that is the decision, because it is what makes the job the gate. The names of the
  fallback checks with their conditions, the flags and the exact workflow-step commands are details that the section
  Lint of `docs/tooling.md` owns; ADR-0036 links that section once and names none of them.
- Who owns the token rule: ADR-0001 owns "the job token reaches the zizmor step of the `lint` job alone" (a permission
  rule). ADR-0036 owns the two-step shape and uses that rule as its reason, so ADR-0036 links ADR-0001, and ADR-0001
  cites ADR-0036 by plain-text ID only. Links out of a record are reason citations (ADR-0029, Rule 4), but a one-way
  link also keeps question 3 of the review clean: ADR-0001 only mentions where the job's shape is decided.
- Ruleset citation (catalog note): ADR-0001 cites ADR-0037, not ADR-0003. Sibling item 261216-dob moves the settings of
  the `main` ruleset, the absence of a bypass actor included, out of ADR-0003 into ADR-0037, so ADR-0037 is the owner of
  the cited setting once both items land, and a citation of ADR-0003 would go stale the moment dob merges while dob may
  not edit ADR-0001. The citation is a plain-text ID, because the slug of ADR-0037 is unknown here and the file does not
  exist in this item's worktree; a plain-text ID matches no link form of the `link-cycles` step, and no check resolves
  ADR IDs in prose. No dependency on 261216-dob is declared: the two items share no file, and a dependency in this
  direction would leave dob's worktree holding ADR-0037 without ADR-0036, a gap that `checkAdrs` rejects. The SUMMARY
  tells the orchestrator to replace the ID with "ADR-0003, amendment of 2026-12-02" if dob does not land ADR-0037 as the
  owner of the no-bypass setting.
- Simplest first: text that stays in ADR-0001 is not reworded. Prettier is never run with `--write` on `.planning/` or
  `.claude/` (both are outside the Spotless formatting contract); `docs/` is formatted with `spotlessApply`.
- `.planning/STATE.md` is not edited by this item: the orchestrator updates its todo list and quick-task table.

ADR-0001 at base 639cfc95 (the batch base revision), and where each part goes:

| Base lines | Content | Goes to |
| ---------- | ------- | ------- |
| 1-41 | front matter, Context, Considered Options, the three Decision Outcome bullets | stays; only the `date` line changes |
| 42-44 | the amendment label, `lint` job runs the script in CI mode, developers run it before a push, the push of 2026-11-24 that failed on editorconfig-checker | ADR-0036 Decision Outcome and Context (reason) |
| 45-47 | the job never skips; a local run skips three named checks with a notice | ADR-0036 states the decision; the names and conditions are cited from `docs/tooling.md` (Lint) |
| 47-48 | the job installs exactly the script's tools; the test fails on drift | ADR-0036 Decision Outcome and Confirmation (the test named, its checks cited) |
| 48-49 | the script is a governed path (ADR-0015) | ADR-0036 Consequences |
| 49-52 | the token only in the zizmor step; the second step without a token; the test proves the two cover every step once | the token rule stays in ADR-0001; the two-step shape goes to ADR-0036; the commands are cited from `docs/tooling.md` |
| 52-53 | two steps replace eleven, log groups and a step summary instead of per-step timings | ADR-0036 Consequences |
| 55-67 | amendment of 2026-12-15 (zizmor personas, permission comments, concurrency, read-only reporting jobs, event values through `env`, untrusted log text) | stays unchanged |
| 69-81 | the five first Consequences, the ADR-0003 residual link included | stay unchanged |
| 82-86 | the ruleset bullet, restating the amendment of 2026-12-02 of ADR-0003 | one sentence citing ADR-0037 (Task 2) |
| 87-89 | how to add a lint check | ADR-0036 Consequences |
| 93-94 | update note of 2026-12-02 | stays |
| 95-96 | update note of 2026-12-10 with the link to the section Lint | dropped (history of the moved decision; ADR-0036 More Information names its origin) |
| 97-99 | update note of 2026-12-15 | stays |

Options weighed for the lint decision (sources: `.planning/quick/261210-jq8-*/261210-jq8-RESEARCH.md` Q2 item 2,
`261210-jq8-REVIEW.md` finding WR-01, `261210-jq8-SUMMARY.md` DD-3 and the WR-01 resolution):

1. One workflow step per check, as before 2026-12-10, with no shared local entry point. Rejected: no one command ran what
   the job ran, and the push of 2026-11-24 failed the job on editorconfig-checker, which no local step ran.
2. One workflow step per check, each running the shared script for that one check (offered to the author in the
   research). Rejected: a check added to the script but not to the workflow would be silently left out of CI, the drift
   the decision removes.
3. The shared script in one workflow step that holds the job token, with the script handing it to zizmor only (the first
   form of 2026-12-10). Rejected by review finding WR-01: the token stays readable in the process environment of that
   step for every later tool, so it would not reach the zizmor step alone.
4. The shared script in two workflow steps, the zizmor check with the token and every other check without it (chosen).

Places that cite ADR-0001 at base 639cfc95 (`git grep -n -F -e 'ADR-0001' -e '0001-workflow-permissions'` outside ADR-0001
itself; recheck on the final tree):

- Cite the moved lint decision: `docs/tooling.md:324` (ordinary; its pending todo
  `2026-12-14-make-docs-tooling-md-follow-adr-0029.md` covers the Lint section), `scripts/lint.sh:3` (ordinary, governed
  path, no todo), `docs/adr/0019-prose-linting-and-spell-checking.md:113` (record, cites "amendment of 2026-12-10").
- Restate the moved decision without citing ADR-0001: `docs/tooling.md:324-326`, `scripts/lint.sh:3-4`, the comment
  above the two lint steps in `.github/workflows/ci.yml` (about lines 476-480).
- Cite rules that stay in ADR-0001: `.github/workflows/ci.yml:5,202`, `.github/workflows/gradle-wrapper-validation.yml:12`,
  `scripts/ci/functional-test-inputs.sh:10`, `docs/tooling.md:1242,1254`, `.planning/PROJECT.md:148`,
  `docs/adr/0002-codeql-kotlin-analysis.md:41`, `docs/adr/0003-governance-gate-trust-boundary.md:93,110`,
  `docs/adr/0004-gsd-configuration.md:121`, `docs/adr/0010-test-levels-as-jvm-test-suites.md:152`,
  `docs/adr/0015-governance-hooks-for-worktrees-and-merges.md:196`, `docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md:37,376`.
- Mentions that are no rule citation: `.planning/codebase/STRUCTURE.md:32` (a range), `.planning/ROADMAP.md:152`,
  `.planning/STATE.md:154,431`, `.planning/RETROSPECTIVE.md:122`, `.planning/v1-phase-02-MILESTONE-AUDIT.md:21`, the
  fixture strings in `build-logic/src/functionalTest/.../AdrCheckFunctionalTest.kt` and `scripts/test-lint.sh:1431`.
- Planning-history records under `.planning/quick/`, `.planning/phases/`, `.planning/todos/`, `.planning/debug/` and
  `.planning/quick-batches/`: 59 files at base; records keep their citations (ADR-0029, Rule 4).

ADR numbering: ADR-0001 to ADR-0035 exist at base, so this item's worktree runs 0001 to 0036 without a gap and
`checkAdrs` passes in full. The siblings create 0037 to 0039 in their own worktrees.

Project skills configured for planners (`spike-findings-axon5-dcb-courses`, `dynamic-consistency-boundaries`,
`axoniq-app-dev`) were loaded; none applies, because this item changes Markdown decision records only and no Axon or DCB
code.
</context>

<checkpoint_detectors>
Planner contributions of plan:pre, run at planning time:

- API coverage (`workflow.api_coverage_gate` on): `api-coverage.cjs --json` over this plan body returned
  `{"detected": false, "signals": []}`; this item integrates no external API or SDK (Markdown decision records only), so
  no coverage matrix.
- Assumption delta: `gsd-tools query assumption-delta scan 261216-doa --json` returned
  `{"skipped": true, "reason": "phase_unresolved"}`, because a quick item has no ROADMAP phase section; the checkpoint
  does not fire.
- Schema push detection: no schema file of any ORM pattern is in scope (Markdown only), so no push task.
- Security (`security_asvs_level` 1, `security_block_on` high): the threat model below; no threat reaches high.
</checkpoint_detectors>

<!-- planner-discipline-allow: editorconfig-checker -->
<!-- planner-discipline-allow: test-lint.sh -->
<!-- planner-discipline-allow: 2026-11-24 -->
<!-- planner-discipline-allow: tooling.md#lint -->

<tasks>

<task type="tracer">
  <name>Task 1: Move the lint decision end to end: ADR-0036 complete, ADR-0001 keeping only the token rule and citing it</name>
  <files>docs/adr/0036-one-lint-script-for-local-and-ci-runs.md, docs/adr/0001-workflow-permissions-and-required-checks.md</files>
  <read_first>docs/adr/0001-workflow-permissions-and-required-checks.md (in full), docs/templates/adr.md, docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md (rules and Confirmation), docs/tooling.md section Lint (lines 322-488, to know what it owns), .github/workflows/ci.yml job lint (lines 424-490), the header of scripts/lint.sh, .planning/quick/261210-jq8-*/261210-jq8-REVIEW.md finding WR-01, the writing-for-readers skill</read_first>
  <action>
Prove the whole move in one pass: create ADR-0036 with every section, cut the lint decision out of ADR-0001 while keeping
its token rule, and run every gate the two files face (D-01 to D-04).

1. Invoke the `writing-for-readers` skill and follow it for ADR-0036. Write the reader line for yourself first: a
   contributor who runs the lint checks before a push and wants to know why that run and the CI `lint` job give the same
   result, and why the job has two lint steps. Then the detail tree: the top level of the decision first, the details
   below it.
2. Create `docs/adr/0036-one-lint-script-for-local-and-ci-runs.md` from `docs/templates/adr.md`. Delete the template
   comment. Front matter: `status: "accepted"`, `date:` the execution day (`date +%F`), `decision-makers:` one item naming
   the repository author, the decision of 2026-12-10 recorded by quick task 261210-jq8, and the move by quick task
   261216-doa (`spotlessApply` writes a long list in Prettier's multi-line form, which `checkAdrs` accepts). Title
   `# ADR-0036: One lint script for local and CI runs`. No aggregates subsection and no `### In this project` heading.
3. Context and Problem Statement: until 2026-12-10 the CI `lint` job held each check as a workflow step of its own, and a
   developer had no one command that ran the same checks; on 2026-11-24 a push failed the job on editorconfig-checker,
   which no local step ran. The question is how the local run and the job stay the same checks, given that the job token
   may reach the zizmor step alone.
4. Decision Drivers: the local run and the job run the same checks; a check added to the script runs in the job without a
   separate workflow edit; the job token reaches the zizmor step alone, linked as
   [ADR-0001](0001-workflow-permissions-and-required-checks.md).
5. Considered Options: the four options of the context list, named as their Pros and Cons headings will be, the fourth
   marked chosen. No other option.
6. Decision Outcome: "Chosen option:" line with the reason tied to the drivers, then the decision in its current form:
   `scripts/lint.sh` holds every check of the CI `lint` job; the job runs it in its CI mode, in which no check is
   skipped, and a developer runs the same script before a push; a local run may skip a check that needs what a
   workstation can lack, says so, and is then not equivalent to the job; the job runs the script in two workflow steps,
   the zizmor check in the only step that holds the job token and every other check in a second step without it, for
   the token rule of ADR-0001; the second step names the one check it leaves out and not the checks it runs, so a check
   added to the script runs in the job with no workflow edit; the job installs exactly the tools the script needs. Link
   the section Lint of the tooling page once, as `[docs/tooling.md](../tooling.md#lint)`, as the place that lists the
   checks that can fall back locally and the commands of both runs (D-03). Name no fallback check, no condition of one,
   no flag and no workflow-step command: those belong to that section.
7. `### Consequences`: Good, the local run and the job run the same checks. Good, adding a lint check means a step in the
   script and its tool in the script's tool list and in the job's tool installation, and no other workflow edit. Bad, two
   workflow steps replace eleven, so the per-check timings come from the log groups and the step summary. Bad, a local
   run with a fallback is not equivalent to the job. Bad, an edit of the script alone could drop a check while the job
   stays green, so the script is a governed path, linked as
   [ADR-0015](0015-governance-hooks-for-worktrees-and-merges.md) as ADR-0001 did.
8. `### Confirmation`: `scripts/test-lint.sh`, which the job runs among the shell tests, fails when the job's tool
   installation or its two invocations drift from the script; what it checks in detail is in the section Lint of the
   tooling page (cite it in words, without a second link). Note that no other check enforces the decision.
9. `## Pros and Cons of the Options`: two to three bullets per option, from the reasons of the context list.
10. `## More Information`: the author decision of 2026-12-10, recorded by quick task 261210-jq8, whose review finding
    WR-01 replaced the first single workflow step by the two steps; that this ADR supersedes the amendment of 2026-12-10
    of ADR-0001 except the token rule, which ADR-0001 keeps, moved by quick task 261216-doa so that each ADR has one
    reason to change (ADR-0029, plain-text ID); revisit when another lint check needs the job token or a secret, because
    the two steps assume that zizmor is the only one.
11. ADR-0001, Decision Outcome: replace the whole paragraph of the amendment of 2026-12-10 (base lines 42-53) with this
    paragraph, wrapped by hand at 120 columns like its neighbours: "Amendment of 2026-12-10 (author decision, recorded
    by quick task 261210-jq8): the job token of the `lint` job is in the environment of its zizmor workflow step only.
    No other step of the job has it, so no other tool, not even an npm package or a shell test, can read it. ADR-0036
    decides how the job runs the lint checks." Keep the label so the paragraph keeps its provenance; cite ADR-0036 as a
    plain-text ID, not a Markdown link (planning decisions).
12. ADR-0001, Consequences: delete the last bullet, the one on adding a lint check (base lines 87-89). Leave the ruleset
    bullet for Task 2.
13. ADR-0001, More Information: delete the bullet dated 2026-12-10 (base lines 95-96, the one that links the section
    Lint). Append as the last bullet, in the file's style: "Updated on <execution day> (quick task 261216-doa): no
    decision changed." followed by one or two sentences: the lint decision of the amendment of 2026-12-10, one script
    for the local run and the `lint` job, moved to ADR-0036, which supersedes it, because it changes with the lint
    toolchain and not with the token permissions or the required contexts (ADR-0029, Rule 1); the rule that the job
    token reaches the zizmor step alone stays here. Set the front matter `date:` to the execution day. Reword nothing
    else in ADR-0001.
14. Run `mise x -- ./gradlew spotlessApply --console=plain`, then the verify commands, each line on its own; fix every
    finding in the text, never with a suppression, an exclusion or a Vale or typos rule change. Commit the two ADR files
    in one commit whose subject contains `261216-doa`.
  </action>
  <verify>
    <automated>A=docs/adr/0001-workflow-permissions-and-required-checks.md; B=docs/adr/0036-one-lint-script-for-local-and-ci-runs.md; BASE=$(git show 639cfc95:"$A") || BASE='READ OF THE BASE FAILED'
for t in editorconfig-checker test-lint.sh 2026-11-24 tooling.md#lint; do a=$(grep -c -F -- "$t" "$A"); b=$(grep -c -F -- "$t" "$B" 2>/dev/null); [ "$a" = 0 ] && [ "${b:-0}" -ge 1 ] || echo "not moved: $t"; done | wc -l | tr -d ' ' # [HEAD=4 EXPECT==0 @639cfc95]
for t in '--skip' docker 'online audits' 'line-ending' install_args; do a=$(grep -c -F -- "$t" "$A"); b=$(grep -c -F -- "$t" "$B" 2>/dev/null); [ "$a" = 0 ] && [ "${b:-0}" = 0 ] || echo "restated: $t"; done | wc -l | tr -d ' ' # [HEAD=5 EXPECT==0 @639cfc95 GUARD MUTATION: name a fallback check or a workflow-step command in ADR-0036]
grep -c -F 'ADR-0036' "$A" # [HEAD=0 EXPECT>=2 @639cfc95]
grep -c -F '0001-workflow-permissions-and-required-checks.md' "$B" # [HEAD=error:2 EXPECT>=1 @639cfc95]
grep -c -F '261210-jq8' "$B" # [HEAD=error:2 EXPECT>=1 @639cfc95]
grep -c -i '^amendment of' "$B" # [HEAD=error:2 EXPECT==0 @639cfc95 GUARD MUTATION: carry an amendment paragraph into ADR-0036]
awk '/^## Decision Outcome/,/^### Consequences/' "$A" | grep -c -F 'job token' # [HEAD=1 EXPECT>=1 @639cfc95 GUARD MUTATION: drop the zizmor-step token rule from ADR-0001]
grep -c -F 'Amendment of 2026-12-15' "$A" # [HEAD=1 EXPECT==1 @639cfc95 GUARD MUTATION: delete or relabel the amendment of 2026-12-15 while cutting the one of 2026-12-10]
grep -c "^date: \"$(date +%F)\"$" "$A" # [HEAD=0 EXPECT==1 @639cfc95]
grep -c "^date: \"$(date +%F)\"$" "$B" # [HEAD=error:2 EXPECT==1 @639cfc95]
awk 'NR==FNR {b[$0]=1; next} /^date: /{next} (!NF || /^- / || /^#/) {r=0} /^Amendment of 2026-12-10/ || /^- The two contexts bind administrators/ || /^- Updated on [0-9-]+ \(quick task 261216-doa\)/ {r=1} !r && NF && !($0 in b) {print "new " FNR ": " $0}' <(printf '%s\n' "$BASE") "$A" | wc -l | tr -d ' ' # [HEAD=0 EXPECT==0 @639cfc95 GUARD MUTATION: reword a kept line of ADR-0001]
awk 'NR==FNR {a[$0]=1; next} /^date: /{next} (!NF || /^- / || /^#/) {s=0} /^Amendment of 2026-12-10/ || /^- The ruleset declares no bypass actor/ || /^- Adding a lint check means/ || /^- Updated on 2026-12-10/ {s=1} !s && NF && !($0 in a) {print "lost " FNR ": " $0}' "$A" <(printf '%s\n' "$BASE") | wc -l | tr -d ' ' # [HEAD=0 EXPECT==0 @639cfc95 GUARD MUTATION: delete a kept line of ADR-0001]
mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain # [EXPECT BUILD SUCCESSFUL]
mise x -- scripts/lint.sh editorconfig typos vale latin-script link-cycles # [EXPECT exit 0]</automated>
  </verify>
  <done>
ADR-0036 exists with front matter, title, Context, Decision Drivers, Considered Options, Decision Outcome with
Consequences and Confirmation, Pros and Cons and More Information; it links ADR-0001, ADR-0015 and the section Lint of the
tooling page, and names no fallback check and no workflow-step command. ADR-0001 holds the token paragraph of 2026-12-10
citing ADR-0036, no longer holds the rest of that amendment, the bullet on adding a lint check or the update note of
2026-12-10, carries the execution day and the update note, and is otherwise unchanged against 639cfc95. Every verify
line printed its expected value on the committed content; the commit holds exactly the two ADR files.
  </done>
</task>

<task type="auto">
  <name>Task 2: Replace the restated ruleset consequence of ADR-0001 with a citation of its owner</name>
  <files>docs/adr/0001-workflow-permissions-and-required-checks.md</files>
  <read_first>docs/adr/0001-workflow-permissions-and-required-checks.md (Consequences and More Information as committed by Task 1), docs/adr/0003-governance-gate-trust-boundary.md lines 83-106 (the amendment of 2026-12-02 that the bullet restates), the batch catalog entry of 261216-dob in the context</read_first>
  <action>
Turn the Rule 2 finding on the ruleset into a citation (D-05).

1. In ADR-0001's Consequences, replace the whole bullet that begins "The ruleset declares no bypass actor" (base lines
   82-86) with this one bullet on one line: "- The two contexts bind administrators too, because the `main` ruleset
   declares no bypass actor (ADR-0037)." ADR-0037 is a plain-text ID, not a Markdown link: sibling item 261216-dob moves
   the settings of the `main` ruleset into ADR-0037, whose slug is unknown here and which does not exist in this
   worktree (planning decisions). The sentences after the first clause of the old bullet, on how a context that cannot
   pass would be worked around and how it gets fixed, are dropped: they restate the owner.
2. Leave the bullet before it, the governance-success residual that links ADR-0003, exactly as it is: ADR-0003 keeps the
   trigger and checkout of the governance gate.
3. Extend the update note of Task 1 with one sentence: the consequence on the `main` ruleset cites ADR-0037, which owns
   the ruleset settings, instead of restating them (ADR-0029, Rule 2).
4. Run `mise x -- ./gradlew spotlessApply --console=plain`, then the verify commands, each line on its own; fix every
   finding in the text. Commit ADR-0001 alone in one commit whose subject contains `261216-doa`.
  </action>
  <verify>
    <automated>A=docs/adr/0001-workflow-permissions-and-required-checks.md; BASE=$(git show 639cfc95:"$A") || BASE='READ OF THE BASE FAILED'
grep -c -F 'ADR-0037' "$A" # [HEAD=0 EXPECT>=2 @639cfc95]
grep -c -F 'editing the ruleset' "$A" # [HEAD=1 EXPECT==0 @639cfc95]
grep -c -F 'repair' "$A" # [HEAD=2 EXPECT==0 @639cfc95]
grep -c -F '0003-governance-gate-trust-boundary.md' "$A" # [HEAD=2 EXPECT==1 @639cfc95 GUARD MUTATION: drop the ADR-0003 link of the governance-success residual bullet]
awk '/^### Consequences/,/^## More Information/' "$A" | grep -c -F 'bypass actor' # [HEAD=1 EXPECT==1 @639cfc95 GUARD MUTATION: delete the ruleset consequence instead of reducing it to a citation]
awk '/^- Updated on [0-9-]+ \(quick task 261216-doa\)/{f=1} f' "$A" | grep -c -F 'ADR-0037' # [HEAD=0 EXPECT>=1 @639cfc95]
awk 'NR==FNR {b[$0]=1; next} /^date: /{next} (!NF || /^- / || /^#/) {r=0} /^Amendment of 2026-12-10/ || /^- The two contexts bind administrators/ || /^- Updated on [0-9-]+ \(quick task 261216-doa\)/ {r=1} !r && NF && !($0 in b) {print "new " FNR ": " $0}' <(printf '%s\n' "$BASE") "$A" | wc -l | tr -d ' ' # [HEAD=0 EXPECT==0 @639cfc95 GUARD MUTATION: reword a kept line of ADR-0001]
awk 'NR==FNR {a[$0]=1; next} /^date: /{next} (!NF || /^- / || /^#/) {s=0} /^Amendment of 2026-12-10/ || /^- The ruleset declares no bypass actor/ || /^- Adding a lint check means/ || /^- Updated on 2026-12-10/ {s=1} !s && NF && !($0 in a) {print "lost " FNR ": " $0}' "$A" <(printf '%s\n' "$BASE") | wc -l | tr -d ' ' # [HEAD=0 EXPECT==0 @639cfc95 GUARD MUTATION: delete a kept line of ADR-0001]
mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain # [EXPECT BUILD SUCCESSFUL]
mise x -- scripts/lint.sh editorconfig typos vale latin-script link-cycles # [EXPECT exit 0]</automated>
  </verify>
  <done>
ADR-0001's ruleset consequence is one sentence citing ADR-0037, the dropped sentences restated nothing else that ADR-0001
owns, the governance-success residual bullet still links ADR-0003, the update note names the citation, and both kept-text
guards print 0; every verify line printed its expected value on the committed content and the commit holds ADR-0001 only.
  </done>
</task>

<task type="auto">
  <name>Task 3: Apply the ADR-0029 review, list every citation to repoint, close the todo and verify</name>
  <files>.planning/todos/pending/2026-12-14-make-adr-0001-follow-adr-0029.md, .planning/todos/completed/2026-12-14-make-adr-0001-follow-adr-0029.md, .planning/quick/261216-doa-make-adr-0001-follow-adr-0029-todo-planning-todos-pending-20/261216-doa-SUMMARY.md</files>
  <read_first>docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md (section Confirmation, the three questions), both ADRs as committed by Tasks 1 and 2, .planning/todos/pending/2026-12-14-make-adr-0001-follow-adr-0029.md (whole), .planning/todos/completed/2026-12-14-make-adr-0013-follow-adr-0029.md (the form of an Outcome note), the verify-touched-modules skill (section 7, what to report)</read_first>
  <action>
Close the item: the review, the citation inventory, the todo and the full verification (D-06, D-07, D-08).

1. Review (D-07): answer the three yes-or-no questions of ADR-0029's Confirmation for ADR-0036 and for the changed
   ADR-0001, each starting with the artifact's purpose in one sentence. A "no" on ADR-0036 that this item can fix inside
   ADR-0036 is fixed there in a new commit before this task ends, with the Task 1 verify lines run again. A "no" on
   ADR-0001 is a finding with a one-line proposal, not a fix: kept text is not reworded in this item. Expected findings
   to report, if the reading confirms them: question 1 for ADR-0001, whose purpose already joins token permissions and
   required contexts (D-21) and whose amendment of 2026-12-15 adds workflow hardening rules such as `concurrency` groups
   and escaped log text; question 2 for both ADRs, because the section Lint of the tooling page, the header of
   `scripts/lint.sh` and the comment above the lint steps in `ci.yml` restate the lint decision and the token rule. No
   verdict on whether a text is clear: the author alone confirms that.
2. Citation inventory (D-06): run
   `git grep -n -F -e 'ADR-0001' -e '0001-workflow-permissions' -- ':!docs/adr/0001-workflow-permissions-and-required-checks.md'`
   on the final tree and read every hit in its context. List every ordinary artifact and every ADR that cites ADR-0001
   for a moved rule by file and line, with the rule it cites, its new owner (ADR-0036 for the lint decision, ADR-0037
   for the ruleset settings) and the pending todo that will repoint it, or "none". The context list gives the expected
   hits (`docs/tooling.md`, `scripts/lint.sh`, `docs/adr/0019-prose-linting-and-spell-checking.md`); add any new one.
   Then list the lines that restate the moved lint decision without citing ADR-0001, then one line per record directory
   with its file count (records keep their citations, ADR-0029 Rule 4). Do not edit any of these files.
3. Todo (D-08): move it with `git mv` from `.planning/todos/pending/` to `.planning/todos/completed/`, keep its front
   matter, Problem and Solution, and append `## Outcome` with one dated paragraph in the form of the ADR-0013 example:
   quick task 261216-doa moved the lint decision of the amendment of 2026-12-10 to ADR-0036, which states it once and
   cites the section Lint of the tooling page for the fallbacks and invocations; ADR-0001 keeps the token permissions,
   the required contexts and the rule that the job token reaches the zizmor step alone, and cites ADR-0036; the
   restated ruleset consequence became a citation of ADR-0037; the review findings in one sentence each; the copies in
   the tooling page, the lint script and the workflow comment stay the subject of the pending tooling-page todo and the
   SUMMARY's inventory. Do not run Prettier with `--write` on it.
4. SUMMARY at the output path, in the summary template's form, with these sections in this order:
   `## Moved rules` (one row per region of the context table: base lines, content, destination, form),
   `## Places that cite ADR-0001 for a moved rule` (step 2), `## ADR-0029 review` (step 1),
   `## Notes for the orchestrator` (the ADR-0037 citation and its fallback "ADR-0003, amendment of 2026-12-02" if item
   261216-dob does not land ADR-0037 as the owner of the no-bypass setting; the STATE.md todo line 154 to close; the
   governed `scripts/lint.sh` and `.github/workflows/ci.yml` lines that a later labelled change repoints; any finding
   outside this item) and `## Verification` (every command of step 5 with its result, in the form of section 7 of the
   verify-touched-modules skill).
5. Run the verify commands, each line on its own, then commit the todo move and the SUMMARY in one commit whose subject
   contains `261216-doa`. The full `scripts/lint.sh` runs after that commit, because its `eol` step skips while
   tracked files differ from `HEAD`; record its summary line in the SUMMARY's Verification and amend nothing: a later
   SUMMARY edit is a new commit.
  </action>
  <verify>
    <automated>P=.planning/todos/pending/2026-12-14-make-adr-0001-follow-adr-0029.md; C=.planning/todos/completed/2026-12-14-make-adr-0001-follow-adr-0029.md; S=.planning/quick/261216-doa-make-adr-0001-follow-adr-0029-todo-planning-todos-pending-20/261216-doa-SUMMARY.md
test ! -e "$P" && test -f "$C"; echo $? # [HEAD=1 EXPECT==0 @639cfc95]
awk '/^## Outcome/{f=1} f' "$C" | grep -c -F '261216-doa' # [HEAD=error:2 EXPECT>=1 @639cfc95]
awk '/^## Outcome/{f=1} f' "$C" | grep -c -F 'ADR-0036' # [HEAD=error:2 EXPECT>=1 @639cfc95]
for h in '## Moved rules' '## Places that cite ADR-0001 for a moved rule' '## ADR-0029 review' '## Notes for the orchestrator' '## Verification'; do grep -q -x -F -- "$h" "$S" 2>/dev/null || echo "missing: $h"; done | wc -l | tr -d ' ' # [HEAD=5 EXPECT==0 @639cfc95]
for f in docs/tooling.md scripts/lint.sh docs/adr/0019-prose-linting-and-spell-checking.md ADR-0037; do grep -q -F -- "$f" "$S" 2>/dev/null || echo "missing: $f"; done | wc -l | tr -d ' ' # [HEAD=4 EXPECT==0 @639cfc95]
D=$(git diff --name-only 639cfc95 HEAD -- docs/tooling.md scripts .github) || D='READ OF THE DIFF FAILED'; printf '%s\n' "$D" | grep -c . # [HEAD=0 EXPECT==0 @639cfc95 GUARD MUTATION: edit docs/tooling.md, a script or a workflow in this item]
L=$(git log --format= --name-only --grep=261216-doa 639cfc95..HEAD) || L='READ OF THE LOG FAILED'; printf '%s\n' "$L" | sed '/^$/d' | sort -u | grep -v -x -E 'docs/adr/0001-workflow-permissions-and-required-checks\.md|docs/adr/0036-one-lint-script-for-local-and-ci-runs\.md|\.planning/todos/(pending|completed)/2026-12-14-make-adr-0001-follow-adr-0029\.md|\.planning/quick/261216-do[a-d]-[^/]+/261216-do[a-d]-(PLAN|SUMMARY)\.md|\.planning/quick-batches/261216-do9/.*|\.planning/\.quick-batch-task-list\.tmp' | wc -l | tr -d ' ' # [HEAD=0 EXPECT==0 @639cfc95 GUARD MUTATION: commit a file outside the planned files under a 261216-doa subject]
mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain # [EXPECT BUILD SUCCESSFUL]
mise x -- scripts/lint.sh # [EXPECT exit 0; a local fallback is reported in the SUMMARY with its notice]</automated>
  </verify>
  <done>
The todo is in `.planning/todos/completed/` with an Outcome note naming 261216-doa and ADR-0036; the SUMMARY has the five
sections, its inventory names every place that cites ADR-0001 for a moved rule (the tooling page, the lint script and
ADR-0019 at least) and the ADR-0037 fallback for the orchestrator, and its review answers three questions for each ADR;
`docs/tooling.md`, `scripts/` and `.github/` are unchanged; only planned files changed under 261216-doa subjects; the
Gradle gates ended `BUILD SUCCESSFUL` and the full `scripts/lint.sh` exited 0 on the final commit.
  </done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| ADR-0001 text to ADR-0036 | Restating an amendment in its current form can change the decision without anyone choosing it |
| ADR-0001 kept text | Narrowing an ADR can silently drop a security rule it still owns (the token rule) |
| executor worktree to sibling items | Four items of batch 261216-do9 edit ADRs in parallel; this item touches only its own files |
| documentation to the public repository | Both ADRs, the todo and the SUMMARY become public on merge |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261216-doa-01 | Tampering | ADR-0036 restatement | medium | mitigate | The moved-terms loop requires the reason, the test and the tooling-page link in ADR-0036 and none in ADR-0001; the restated-details loop forbids the fallback names and workflow-step commands in both; `## Moved rules` maps every base region to its destination for the author's review |
| T-261216-doa-02 | Tampering | ADR-0001 kept text | medium | mitigate | Two awk guards compare ADR-0001 with base 639cfc95: no line is added outside the token paragraph, the ruleset bullet, the date and the update note, and no base line outside the moved regions is lost; the amendment of 2026-12-15 counts 1 |
| T-261216-doa-03 | Information disclosure | the zizmor-step token rule | medium | mitigate | A region-scoped gate requires `job token` in ADR-0001's Decision Outcome after both tasks, so the narrowing cannot drop the rule that keeps the token away from every other lint tool |
| T-261216-doa-04 | Elevation of privilege | governed and out-of-scope files | low | mitigate | `git diff` of `docs/tooling.md`, `scripts/` and `.github/` against 639cfc95 is empty, and the scope gate accepts only the planned files and the batch's PLAN and BATCH files under 261216-doa subjects; governed citations are listed in the SUMMARY, not edited |
| T-261216-doa-05 | Repudiation | provenance of the moved decision | low | mitigate | The kept paragraph keeps the 2026-12-10 label, ADR-0036's More Information names 261210-jq8, WR-01 and the supersession, ADR-0001's update note says what moved, and git history keeps the full text |
| T-261216-doa-06 | Spoofing | the ADR-0037 citation | low | mitigate | Plain-text ID only, so no link breaks; the SUMMARY tells the orchestrator to fall back to "ADR-0003, amendment of 2026-12-02" if 261216-dob does not land ADR-0037 as the owner of the no-bypass setting |
| T-261216-doa-SC | Tampering | npm/pip/cargo installs | low | accept | No package-manager install is planned; every tool runs from the existing `mise.lock` pins |
</threat_model>

<verification>
- Moved: the moved-terms loop prints 0 (4 at base) and the restated-details loop prints 0 (5 at base).
- Linked: ADR-0036 links ADR-0001, ADR-0015 and `../tooling.md#lint`; ADR-0001 cites ADR-0036 and ADR-0037 as plain-text
  IDs; the governance-success residual still links ADR-0003 (1 link, 2 at base).
- Kept: both awk guards print 0; `job token` stays in ADR-0001's Decision Outcome; the amendment of 2026-12-15 counts 1.
- ADR numbering: `checkAdrs` passes in full, because 0001 to 0036 exist in this worktree.
- `mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`
  ends `BUILD SUCCESSFUL`, and `mise x -- scripts/lint.sh` exits 0 on the final commit (a local fallback is reported in
  the SUMMARY with the notice it printed).
- Scope: only the planned files changed in this item's commits; `docs/tooling.md`, `scripts/` and `.github/` unchanged.
- No Kotlin or Gradle file changes, so Qodana does not run.
</verification>

<success_criteria>
- ADR-0036 is the one owner of the decision that the lint checks run through one script locally and in the CI `lint`
  job, in two workflow steps, stated once in its current form and citing the section Lint of `docs/tooling.md` for the
  fallbacks and invocations.
- ADR-0001 keeps token permissions, the two required contexts and the zizmor-step token rule, cites ADR-0036 and
  ADR-0037, and records the move in a dated update note; no other line changed.
- The todo is closed with an Outcome note in `.planning/todos/completed/`.
- The SUMMARY lists every place that cites ADR-0001 for a moved rule, maps every moved region and answers the ADR-0029
  review question for both ADRs.
- Every gate above passes on the final commit.
</success_criteria>

<output>
Create `.planning/quick/261216-doa-make-adr-0001-follow-adr-0029-todo-planning-todos-pending-20/261216-doa-SUMMARY.md`
with the sections `## Moved rules`, `## Places that cite ADR-0001 for a moved rule`, `## ADR-0029 review`,
`## Notes for the orchestrator` and `## Verification`.
</output>

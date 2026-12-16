---
phase: quick-261216-dob
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/adr/0003-governance-gate-trust-boundary.md
  - docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md
  - .planning/todos/completed/2026-12-14-make-adr-0003-follow-adr-0029.md
  - .planning/quick/261216-dob-make-adr-0003-follow-adr-0029-todo-planning-todos-pending-20/261216-dob-SUMMARY.md
files_deleted:
  - .planning/todos/pending/2026-12-14-make-adr-0003-follow-adr-0029.md
autonomous: true

must_haves:
  truths:
    - "ADR-0037 states the settings of the main ruleset once, in their current form: no bypass actor, stale approvals dismissed on push, no required approval, no code-owner review and no approval of the last push, with the reason of each, the consequences (both required contexts bind administrators, a broken required check is repaired through a pull request, the Scorecard Branch-Protection score stays 4 and alert #1 stays open), how a change of the declared ruleset takes effect, its confirmation, GH-06 and the revisit criterion; it follows docs/templates/adr.md and carries no amendment history in its decision"
    - "ADR-0003 decides only the trigger and the checkout of the governance gate: its Context, Consequences and Considered Options outside option 3 are byte-identical to 639cfc95, its Decision Outcome and When to revisit are byte-identical to 39ecc939~1 (the text before the amendment of 2026-12-02), option 3 cites ADR-0037 by plain-text ID for the missing bypass, More Information holds a dated update note instead of the amendment bullet, and the front matter date is the day of execution"
    - "In this item's worktree `checkAdrs` reports nothing but the sibling gap ADR-0036, and spotlessCheck and the lint steps pass"
    - "No file outside the two ADRs, the todo and this item's SUMMARY changes; the SUMMARY lists every file outside the record class of ADR-0029 that cites ADR-0003, with the rule it cites, where that rule lives now and the pending work that repoints it"
    - "The SUMMARY answers the three review questions of ADR-0029 for ADR-0003 and ADR-0037"
    - "The todo is in .planning/todos/completed/ with an Outcome note and no longer in .planning/todos/pending/"
  artifacts:
    - path: "docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md"
      provides: "The bypass and review settings of the main ruleset, their reasons, consequences, confirmation and revisit criterion"
      contains: "# ADR-0037: The main ruleset binds administrators and requires no approval"
    - path: "docs/adr/0003-governance-gate-trust-boundary.md"
      provides: "The trigger and checkout of the governance gate, with option 3 citing ADR-0037"
      contains: "does not allow"
    - path: ".planning/quick/261216-dob-make-adr-0003-follow-adr-0029-todo-planning-todos-pending-20/261216-dob-SUMMARY.md"
      provides: "Decisions, move map, ADR-0029 review, citations to repoint, notes for the orchestrator, verification"
      contains: "## Citations of moved rules"
  key_links:
    - from: "docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md"
      to: "docs/adr/0001-workflow-permissions-and-required-checks.md"
      via: "a Markdown link where the two required contexts ci-success and governance-success bind administrators too"
    - from: "docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md"
      to: "docs/adr/0003-governance-gate-trust-boundary.md"
      via: "a Markdown link where a pull request that repairs a broken workflow runs from its own tree"
    - from: "docs/adr/0003-governance-gate-trust-boundary.md"
      to: "docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md"
      via: "plain-text citations of ADR-0037 in option 3 and in the update note, reason citations under rule 4 of ADR-0029, never a Markdown link"
---

<objective>
Make ADR-0003 follow ADR-0029 (todo `.planning/todos/pending/2026-12-14-make-adr-0003-follow-adr-0029.md`). The todo's
full-read audit found a second decision in ADR-0003: its title decides the trigger and checkout of the governance gate,
and the amendment of 2026-12-02 decides the settings of the `main` ruleset (bypass actors, stale review dismissal,
approval counts, the OpenSSF Scorecard Branch-Protection tiers), which change for ruleset and Scorecard reasons, not for
gate-trigger reasons. Move those settings into the new ADR-0037, stated once in their current form, and return ADR-0003
to its gate decision, with option 3 citing ADR-0037. No other document is edited; the SUMMARY lists every place that
cites ADR-0003, with the moved ones marked. The review question of ADR-0029 is applied, and the todo is closed.

Decisions that bind this plan:

- D-A (ADR number and file): the new ADR is ADR-0037, no other number, at
  `docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md`, title
  `# ADR-0037: The main ruleset binds administrators and requires no approval`.
- D-B (shape of the narrowed ADR-0003): the amendment of 2026-12-02 is undone exactly. The commit that added it,
  39ecc939, changed ADR-0003 in five places only (the date, the last sentence of option 3, three paragraphs in Decision
  Outcome, one More Information bullet, the closing paragraph of When to revisit), and no later commit touched the file.
  So Decision Outcome and When to revisit go back byte for byte to 39ecc939~1; Context, Consequences and the options other
  than option 3 stay byte for byte as they are at 639cfc95. Option 3 keeps its current argument, because its earlier form
  assumed an admin bypass that no longer exists, and cites ADR-0037 for the missing bypass. The Context bullet on the
  declared ruleset stays unchanged: it is the problem statement of the WR-06 decision, and the todo's full-read audit did
  not flag it.
- D-C (direction of the citations): ADR-0037 uses two facts that other ADRs own and links them with Markdown links:
  the two required contexts (ADR-0001) and that every `pull_request` workflow runs from the pull request's own tree
  (ADR-0003, Consequences). ADR-0003 cites ADR-0037 by plain-text ID only, in option 3 and in the update note, as a reason
  citation under rule 4 of ADR-0029, so no Markdown link runs both ways between the two. This follows batch 1, where the
  narrowed ADR-0013 cites ADR-0030 and ADR-0031 by plain-text ID.
- D-D (current form): ADR-0037 states no amendment history in its decision. The one-time step "the author applies the
  declared ruleset after the merge" becomes the general rule of how a change of the declared ruleset takes effect. The
  earlier admin bypass (`RepositoryRole` 5, bypass mode `pull_request`) is the situation in the Context, not a rule. The
  clause that the decision changed GH-06 becomes the requirement line under More Information. The part of ADR-0003's
  revisit paragraph that the amendment added (a required approval, approval of the most recent push and the Scorecard
  score) becomes ADR-0037's revisit criterion. ADR-0037 has no Pros and Cons section: the template makes it optional, and
  the reason against each rejected option is one sentence in the Decision Outcome.
- D-E (scope): `.github/rulesets/main.json`, the settings script and its tests, `docs/tooling.md`, `.planning/PROJECT.md`
  and every other ADR stay unchanged. ADR-0001 is the subject of sibling item 261216-doa; this item only lists its
  citation.

Sibling items: 261216-doa creates ADR-0036 and edits ADR-0001, 261216-doc creates ADR-0038 and 261216-dod creates
ADR-0039. They touch none of this item's files, so `depends_on` is empty. In this item's isolated worktree ADR-0036 does
not exist, so `checkAdrs` reports exactly one problem, `docs/adr: ADR-0036 is missing; numbering runs from 0001 without
gaps`; the gates accept that line and no other. The merged batch runs 0001 to 0039, and `checkAdrs` on it belongs to the
orchestrator.

Purpose: one ADR, one reason to change (ADR-0029 rule 1), and one owner per rule (rule 2), so that a change of the
ruleset or of the Scorecard reasoning no longer amends the ADR of the gate's trigger.

Output: ADR-0037, the narrowed ADR-0003, the todo in `completed/` with an Outcome note, and the SUMMARY.
</objective>

<planner_contributions>
- API Coverage Decision Checkpoint (`workflow.api_coverage_gate` true): the detector ran on this item's description and
  returned `{"detected":false}` with exit 1, a real negative. The item moves documentation and integrates no external
  API or SDK. No coverage matrix.
- Assumption-Delta Architecture Checkpoint: `gsd-tools query assumption-delta scan 261216-dob --json` returned
  `{"skipped":true,"reason":"phase_unresolved"}`, because a quick-batch item has no ROADMAP phase section. Not raised.
- Schema Push Detection Gate: no ORM schema file is in scope. Skipped.
- Security (`security_enforcement` true, ASVS level 1, block on `high`): the threat model below has no open `high`
  threat.
</planner_contributions>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/todos/pending/2026-12-14-make-adr-0003-follow-adr-0029.md
@docs/adr/0003-governance-gate-trust-boundary.md
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@docs/templates/adr.md
@.claude/skills/writing-for-readers/SKILL.md
@.claude/skills/verify-touched-modules/SKILL.md

Base commit of the plan: 639cfc95 (the batch base). Line numbers below are those of ADR-0003 at 639cfc95. The amendment
itself is commit 39ecc939; `git diff 39ecc939~1 39ecc939 -- docs/adr/0003-governance-gate-trust-boundary.md` shows
every line it added, and it is the whole move.

Facts for ADR-0037, all present at 639cfc95:

- `.github/rulesets/main.json` declares `"bypass_actors": []` and, in the `pull_request` rule,
  `required_approving_review_count` 0, `dismiss_stale_reviews_on_push` true, `require_code_owner_review` false and
  `require_last_push_approval` false, with `allowed_merge_methods` squash; the `required_status_checks` rule names
  `ci-success` and `governance-success`; `deletion`, `non_fast_forward` and `required_linear_history` complete it.
- `scripts/test-apply-github-settings.sh` has the cases "a bypass actor on the live ruleset is drift", "a live ruleset
  without the bypass_actors field is drift" and "stale review dismissal switched off is drift"; the shell-tests step of
  `scripts/lint.sh` runs every tracked shell test, in the Lint job and locally.
- `.github/workflows/settings-drift.yml` runs every Monday (`cron: "17 5 * * 1"`), on `workflow_dispatch` and on every
  push to `main` that touches `.github/rulesets/**`, `.github/repository-settings.json` or
  `scripts/apply-github-settings.sh`. It is deliberately not a required status check.
- GH-06 in `.planning/REQUIREMENTS.md` already names "no bypass actors so that the rules apply to administrators too,
  stale reviews dismissed on push" and 0 required approvals.
- Quick task 261202-9ls recorded the author decision of 2026-12-02. The Scorecard alert is code-scanning alert #1,
  check Branch-Protection, score 4, with five warnings at the time: the settings did not apply to administrators, stale
  review dismissal was off, no approvers were required, code-owner review was not required and last-push approval was
  off.

Move map (source at 639cfc95, destination):

- Line 3, the date: to the day of execution.
- Lines 53-57, option 3: stays. Its last sentence keeps its argument; the clause that says the ruleset does not allow a
  bypass now ends in the plain-text citation `(ADR-0037)` in present tense, with no amendment wording.
- Lines 83-90, amendment paragraph 1 (the settings and their reasons): ADR-0037 Decision Outcome; the earlier admin
  bypass goes to the ADR-0037 Context; the GH-06 clause goes to ADR-0037 More Information.
- Lines 92-97, amendment paragraph 2 (both contexts bind everyone; a broken required check is repaired through a pull
  request; an outage is waited out): ADR-0037 Consequences.
- Lines 99-106, amendment paragraph 3 (two of five Scorecard warnings answered, the tier rule, the score stays 4, the
  alert stays open; the apply step): ADR-0037 Consequences for the Scorecard part, ADR-0037 Decision Outcome for how a
  change takes effect (D-D).
- Lines 143-145, the More Information bullet on the amendment: replaced in ADR-0003 by the update note; its history
  becomes one More Information line of ADR-0037.
- Lines 154-157, the closing paragraph of When to revisit: ADR-0003 gets back its text of 39ecc939~1; the part on a
  required approval, approval of the most recent push and the Scorecard score goes to ADR-0037's revisit line.
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Create ADR-0037 with the ruleset settings and return ADR-0003 to its gate decision</name>
  <files>docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md, docs/adr/0003-governance-gate-trust-boundary.md</files>
  <read_first>
    - docs/templates/adr.md (every section, and the rule that a tooling decision has neither a Coming from aggregates
      subsection nor an In this project heading)
    - docs/adr/0003-governance-gate-trust-boundary.md, whole, and the output of
      `git diff 39ecc939~1 39ecc939 -- docs/adr/0003-governance-gate-trust-boundary.md`
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md, sections The four rules, Choosing the
      direction of a link and Confirmation
    - .claude/skills/writing-for-readers/SKILL.md, sections Before drafting, The pattern and Check before showing a
      draft
    - .github/rulesets/main.json, and the facts listed in the context of this plan
  </read_first>
  <action>
Move the settings per D-A to D-E, so that both ADRs pass the ADR checks in one commit.

1. ADR-0037, from docs/templates/adr.md with the template comment deleted. Front matter: status "accepted", date the
   day of execution (`date +%F`), decision-makers a one-item list of one quoted string that names the repository author,
   the decision of 2026-12-02 recorded in ADR-0003 by quick task 261202-9ls, and quick task 261216-dob as the move, with
   no parenthesised "amendment of" phrase. Title as fixed in D-A. No Coming from aggregates subsection and no In this
   project heading. Before writing, write the reader line of writing-for-readers for yourself: a contributor who wants
   to know why an administrator cannot merge past a red check and why no approval is required.
   - Context and Problem Statement, two short paragraphs: `main` is protected by the `main` ruleset, declared in
     `.github/rulesets/main.json` and applied with the settings script (GH-06); it requires a pull request, squash
     merging, linear history and the two required contexts. Until 2026-12-02 it declared one bypass actor, the
     repository admin role (`RepositoryRole` 5, bypass mode `pull_request`), so an administrator could merge a pull
     request whose required contexts had failed or never reported, and OpenSSF Scorecard's Branch-Protection check
     (code-scanning alert #1, score 4) warned about five settings: the rules did not apply to administrators, stale
     review dismissal was off, and no approval, code-owner review or approval of the last push was required. The
     repository has one maintainer, who opens and merges every pull request. Close with the question: which bypass and
     review settings the ruleset declares.
   - Decision Drivers: nobody merges a pull request whose required contexts failed or never reported, administrators
     included; the one maintainer can still merge every pull request; a Scorecard warning is answered where one
     maintainer can answer it.
   - Considered Options, in the "versus ... (chosen)" style of ADR-0030: the admin role keeps its pull-request bypass
     versus no bypass actor (chosen); a required approval with code-owner review and approval of the most recent push,
     as tier 2 of the Branch-Protection check asks, versus no required approval of any kind (chosen); approvals that
     stay valid after a new push versus stale approvals dismissed on push (chosen).
   - Decision Outcome: the chosen-option sentence (no bypass actor, stale approvals dismissed on push and no required
     approval of any kind, because nobody, administrators included, merges past a failed or missing required context,
     and the one maintainer can still merge). Then the settings with their keys as `main.json` declares them:
     `bypass_actors` is an empty list, so the rules and both required contexts apply to administrators too;
     `required_approving_review_count` is 0 and `require_code_owner_review` and `require_last_push_approval` are false,
     because GitHub does not accept an author's approval of their own pull request, and with no bypass any required
     approval would block every pull request of the one maintainer; `dismiss_stale_reviews_on_push` is true, which
     changes no merge while no approval is required and takes effect once approvals are. Last, how a change takes
     effect: a change of these settings is a change of `.github/rulesets/main.json`, which takes effect when the author
     applies it with `scripts/apply-github-settings.sh --apply --only ruleset` after the merge; until then the Settings
     drift workflow reports the difference.
   - Consequences: Good, `ci-success` and `governance-success` bind everyone, administrators included, with a Markdown
     link to ADR-0001 (`0001-workflow-permissions-and-required-checks.md`), the owner of the required contexts. Bad, a
     required context that cannot pass could be worked around only by an administrator editing the ruleset for the time
     being, and the project never bypasses a required check, so that edit is no way to merge; every `pull_request`
     workflow runs from the pull request's own tree, with a Markdown link to ADR-0003
     (`0003-governance-gate-trust-boundary.md`), so a pull request that repairs a broken workflow or gate script runs
     the repaired version and can turn its own contexts green, and an outage of an outside service is waited out. Bad,
     the Branch-Protection score stays 4 and alert #1 stays open and is not dismissed: the decision answers two of its
     five warnings, administrators and stale review dismissal; Scorecard scores its tiers in order and counts a tier only
     when every earlier tier is fully met (link the check page
     `https://github.com/ossf/scorecard/blob/main/docs/checks.md#branch-protection` as ADR-0003 does today); tier 2 asks
     for at least one required approval and for approval of the most recent push, which a single maintainer cannot give,
     and both settings this decision changed belong to tier 5.
   - Confirmation: `.github/rulesets/main.json` declares the settings; `scripts/test-apply-github-settings.sh`, which the
     shell-tests step of `scripts/lint.sh` runs in the Lint job, proves that a bypass actor on the live ruleset, a live
     ruleset without the `bypass_actors` field and switched-off stale review dismissal are each reported as drift; the
     Settings drift workflow compares the live ruleset with the declared one every Monday and on every push to `main`
     that touches the ruleset or the settings script.
   - More Information: the requirement GH-06, which listed a bypass for administrators until this decision; one line
     that the author decided these settings on 2026-12-02 (quick task 261202-9ls), that ADR-0003 recorded them until
     quick task 261216-dob moved them here on the day of execution so that each ADR has one reason to change (ADR-0029),
     and that this ADR supersedes that part of ADR-0003; the revisit criterion: when a second person gets merge rights, a
     required approval, code-owner review and approval of the most recent push become meaningful, and they are what
     raises the Branch-Protection score.
   - ADR-0037 links only ADR-0001, ADR-0003 and the Scorecard check page, and names no document, skill, template or
     planning file that applies or describes its rules (ADR-0029 question 3).
2. ADR-0003, per D-B, without rewording any sentence that stays: set the front matter date to the day of execution;
   in option 3 replace the clause that says the ruleset does not allow the bypass, with its parenthesised amendment date,
   by "which the `main` ruleset does not allow (ADR-0037)", in present tense; delete the three amendment paragraphs
   between the Reasons list and the heading Consequences; restore the closing paragraph of When to revisit to its text
   of 39ecc939~1; replace the More Information bullet on the amendment by one update note: "Update of <day> (quick task
   261216-dob):" the amendment of 2026-12-02 (author decision, quick task 261202-9ls), which set the `main` ruleset to
   no bypass actor and to dismissing stale approvals and kept its approvals off, moved to ADR-0037 together with the
   reasoning on the OpenSSF Scorecard Branch-Protection score, so that each ADR has one reason to change (ADR-0029).
   Plain-text IDs only; the note names no setting key, script or alert number.
3. Run the check before showing a draft of writing-for-readers on ADR-0037 and fix every no. Run
   `mise x -- ./gradlew spotlessApply --console=plain` if Spotless reports a Markdown difference (`.planning/` is outside
   Spotless, so this touches only `docs/`), then the verify command. Commit both files:
   `docs(adr): move the main ruleset settings out of ADR-0003 into ADR-0037`.
  </action>
  <verify>
    <automated>A=docs/adr/0003-governance-gate-trust-boundary.md; N=docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md; T=$(date +%F); P=$(git show 39ecc939~1:"$A") && H=$(git show 639cfc95:"$A") && sec(){ awk -v s="$1" -v e="$2" '$0 ~ s {f=1} $0 ~ e {f=0} f'; } && o3(){ awk '/^3\. /{s=1;next} /^$/{s=0} !s'; } && only3(){ awk '/^3\. /{s=1} /^$/{s=0} s'; } && flat(){ sed '/<!--/,/-->/d' "$1" 2>/dev/null | tr '\n' ' ' | tr -s ' '; } && cnt(){ flat "$2" | grep -o -F -- "$1" | wc -l | tr -d ' '; } && m=0 && { diff -q <(printf '%s\n' "$P" | sec '^## Decision Outcome' '^### Consequences') <(sec '^## Decision Outcome' '^### Consequences' <"$A") >/dev/null || { echo "Decision Outcome differs from 39ecc939~1"; m=1; }; } && { diff -q <(printf '%s\n' "$P" | awk '/^### When to revisit/{f=1} f') <(awk '/^### When to revisit/{f=1} f' "$A") >/dev/null || { echo "When to revisit differs from 39ecc939~1"; m=1; }; } && { diff -q <(printf '%s\n' "$H" | sec '^## Context and Problem Statement' '^## Considered Options') <(sec '^## Context and Problem Statement' '^## Considered Options' <"$A") >/dev/null || { echo "Context changed"; m=1; }; } && { diff -q <(printf '%s\n' "$H" | sec '^### Consequences' '^## More Information') <(sec '^### Consequences' '^## More Information' <"$A") >/dev/null || { echo "Consequences changed"; m=1; }; } && { diff -q <(printf '%s\n' "$H" | sec '^## Considered Options' '^## Decision Outcome' | o3) <(sec '^## Considered Options' '^## Decision Outcome' <"$A" | o3) >/dev/null || { echo "Considered Options changed outside option 3"; m=1; }; } && O3=$(sec '^## Considered Options' '^## Decision Outcome' <"$A" | only3 | tr '\n' ' ' | tr -s ' ') && { printf '%s' "$O3" | grep -q -F 'does not allow (ADR-0037)' || { echo "option 3 does not cite ADR-0037"; m=1; }; } && { printf '%s' "$O3" | grep -q -i -E 'amendment of|no longer|\]\(' && { echo "option 3 keeps amendment wording or a link"; m=1; } || true; } && MI=$(sec '^## More Information' '^### When to revisit' <"$A" | tr '\n' ' ' | tr -s ' ') && for l in 'ADR-0037' '261216-dob' '2026-12-02' '261202-9ls' 'ADR-0029'; do printf '%s' "$MI" | grep -q -F -- "$l" || { echo "update note lacks: $l"; m=1; }; done && for l in 'bypass_actors' 'dismiss_stale_reviews_on_push' 'required_approving_review_count' 'require_last_push_approval' 'RepositoryRole' 'checks.md#branch-protection' 'code-scanning alert' 'apply-github-settings' '(amendment of 2026-12-02)' 'turned on stale review dismissal' '](0037-'; do test "$(cnt "$l" "$A")" -eq 0 || { echo "still in ADR-0003: $l"; m=1; }; done && { test "$(grep -c -E '^Amendment of' "$A")" -eq 0 || { echo "amendment paragraph left in ADR-0003"; m=1; }; } && { test "$(grep -c -x "date: \"$T\"" "$A")" -eq 1 || { echo "ADR-0003 date is not $T"; m=1; }; } && { test -f "$N" || { echo "ADR-0037 missing"; m=1; }; } && { test "$(grep -c -x '# ADR-0037: The main ruleset binds administrators and requires no approval' "$N" 2>/dev/null)" = 1 || { echo "ADR-0037 title"; m=1; }; } && for h in 'status: "accepted"' "date: \"$T\"" '## Context and Problem Statement' '## Decision Drivers' '## Considered Options' '## Decision Outcome' '### Consequences' '### Confirmation' '## More Information'; do test "$(grep -c -x -F -- "$h" "$N" 2>/dev/null)" = 1 || { echo "ADR-0037 line not once: $h"; m=1; }; done && { grep -q -E '^### (Coming from aggregates|In this project)' "$N" 2>/dev/null && { echo "ADR-0037 has an aggregates subsection"; m=1; } || true; } && for l in 'bypass_actors' 'dismiss_stale_reviews_on_push' 'required_approving_review_count' 'require_code_owner_review' 'require_last_push_approval' 'RepositoryRole' '.github/rulesets/main.json' 'scripts/apply-github-settings.sh --apply --only ruleset' 'scripts/test-apply-github-settings.sh' 'https://github.com/ossf/scorecard/blob/main/docs/checks.md#branch-protection' 'GH-06' '261202-9ls' '261216-dob' 'ci-success' 'governance-success' 'merge rights' '](0001-workflow-permissions-and-required-checks.md' '](0003-governance-gate-trust-boundary.md'; do test "$(cnt "$l" "$N")" -ge 1 || { echo "missing in ADR-0037: $l"; m=1; }; done && { test "$(flat "$N" | grep -o -i -E '\(amendment of|docs/tooling|\.claude/skills/|docs/templates/|PROJECT\.md|REQUIREMENTS\.md|orchestrate-gsd' | wc -l | tr -d ' ')" -eq 0 || { echo "ADR-0037 has amendment wording or a pointer to an applying document"; m=1; }; } && { test "$(grep -o -E '\]\([^)]*\)' "$N" 2>/dev/null | grep -v -x -E '\]\((0001-workflow-permissions-and-required-checks|0003-governance-gate-trust-boundary)\.md(#[a-z0-9-]+)?\)|\]\(https://github\.com/ossf/scorecard/blob/main/docs/checks\.md#branch-protection\)' | grep -c .)" -eq 0 || { echo "ADR-0037 links outside ADR-0001, ADR-0003 and the Scorecard check page"; m=1; }; } && test "$m" = 0 && { rm -f build/reports/governance/adrs.txt; mise x -- ./gradlew checkAdrs --console=plain >/dev/null 2>&1; true; } && test -f build/reports/governance/adrs.txt && ! grep -v -x -F 'docs/adr: ADR-0036 is missing; numbering runs from 0001 without gaps' build/reports/governance/adrs.txt | grep -q . && mise x -- ./gradlew spotlessCheck --console=plain && mise x -- scripts/lint.sh editorconfig reuse typos vale latin-script link-cycles</automated>
    Baselines, measured at 639cfc95, in gate order. The text gates were also run on a simulated result (ADR-0003 edited
    as in step 2, a stub ADR-0037 with every required literal) and passed; a stub with a link to the tooling page or to
    ADR-0013, or with a parenthesised amendment phrase, failed them.
    - diff lines of Decision Outcome against 39ecc939~1: [HEAD=25 EXPECT==0]
    - diff lines of When to revisit against 39ecc939~1: [HEAD=5 EXPECT==0]
    - diff of Context against 639cfc95: [HEAD=0 EXPECT==0 GUARD MUTATION: any edit of lines 9-37]
    - diff of Consequences against 639cfc95: [HEAD=0 EXPECT==0 GUARD MUTATION: any edit of lines 108-139]
    - diff of Considered Options without option 3 against 639cfc95: [HEAD=0 EXPECT==0 GUARD MUTATION: an edit of options 1-2 or of the intro]
    - option 3 citing `(ADR-0037)` after "does not allow": [HEAD=0 EXPECT==1]
    - option 3 with amendment wording, "no longer" or a link: [HEAD=1 EXPECT==0]
    - each of the update note literals ADR-0037, 261216-dob and ADR-0029 in More Information: [HEAD=0 EXPECT>=1]
    - each of the update note literals 2026-12-02 and 261202-9ls in More Information: [HEAD=1 EXPECT>=1 GUARD MUTATION: an update note that drops the date or the task of the decision]
    - each of the ten moved literals in ADR-0003 other than the link prefix: [HEAD=1 EXPECT==0]
    - the Markdown link prefix of ADR-0037 in ADR-0003: [HEAD=0 EXPECT==0 GUARD MUTATION: option 3 or the update note citing ADR-0037 with a Markdown link instead of the plain-text ID of D-C]
    - lines starting with the amendment label in ADR-0003: [HEAD=1 EXPECT==0]
    - today's date in ADR-0003: [HEAD=0 EXPECT==1]
    - ADR-0037 file, title, and each of the nine front-matter and heading lines once: [HEAD=absent EXPECT==present]
    - aggregates subsection in ADR-0037: [HEAD=absent EXPECT==0]
    - each of the eighteen required literals in ADR-0037: [HEAD=absent EXPECT>=1]
    - amendment wording or pointers to applying documents in ADR-0037: [HEAD=absent EXPECT==0]
    - links of ADR-0037 outside the three allowed targets: [HEAD=absent EXPECT==0]
    - `checkAdrs` report lines other than the ADR-0036 gap: [HEAD=0 EXPECT==0 GUARD MUTATION: a front-matter key outside the template, a wrong title number or a missing required section in ADR-0037]
  </verify>
  <done>ADR-0037 states the ruleset settings, their reasons, consequences, confirmation, GH-06 and the revisit criterion
  once, in their current form, and links only ADR-0001, ADR-0003 and the Scorecard check page; ADR-0003 matches
  39ecc939~1 in Decision Outcome and When to revisit and 639cfc95 in Context, Consequences and the other options, cites
  ADR-0037 by plain-text ID in option 3 and the update note, and carries today's date; `checkAdrs` reports only the
  ADR-0036 gap; spotlessCheck and the lint steps pass; one commit.</done>
</task>

<task type="auto">
  <name>Task 2: Apply the ADR-0029 review question, list every citation of ADR-0003, close the todo and verify</name>
  <files>.planning/quick/261216-dob-make-adr-0003-follow-adr-0029-todo-planning-todos-pending-20/261216-dob-SUMMARY.md, .planning/todos/completed/2026-12-14-make-adr-0003-follow-adr-0029.md</files>
  <read_first>
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md, section Confirmation (the three questions) and
      the record class under What the check reads
    - the two ADRs as committed by Task 1
    - .planning/todos/pending/2026-12-14-make-adr-0003-follow-adr-0029.md, whole, and the completed todo
      .planning/todos/completed/2026-12-14-make-adr-0018-follow-adr-0029.md for the form of an Outcome note
    - .planning/quick/261216-ano-make-adr-0013-follow-adr-0029-todo-planning-todos-pending-20/261216-ano-SUMMARY.md for
      the form of the sections Move map, ADR-0029 review and Citations of moved rules
  </read_first>
  <action>
Close the item: the review, the citation list, the todo and the full verification.

1. Answer the three yes-or-no questions of ADR-0029's Confirmation for ADR-0003 and ADR-0037, each with its one-sentence
   purpose first. A "no" on ADR-0037 that this item can fix inside ADR-0037 is fixed with a new commit before this task
   ends, and the Task 1 verify command runs again on it. A "no" on ADR-0003 is reported as a finding with a one-line
   proposal and not fixed, because D-B keeps every other part of ADR-0003 unchanged. Read the whole of ADR-0003 for
   question 1, the Consequences bullets of 2026-11-24 on what the governed list covers included, and say plainly
   whether any of them is a second reason to change. Say in the answer to question 3 for both ADRs how D-C settles the
   direction of the two citations (ADR-0037 links its owners, ADR-0003 cites ADR-0037 as a reason).
2. Build the citation list with
   `git grep -n -F -e 'ADR-0003' -e '0003-governance-gate' -- ':!docs/adr/0003-governance-gate-trust-boundary.md'`.
   For every hit outside the record class of ADR-0029 (among them `.planning/PROJECT.md`, `.planning/STATE.md`,
   `.planning/codebase/INTEGRATIONS.md`, `docs/tooling.md`, `scripts/governance/check-pr.sh`, the build-logic
   functional test) and for every hit in another ADR, ADR-0037 included, write one row: `file:line`, the rule the line
   cites, where it lives now (ADR-0037 for a ruleset setting, its reason, the Scorecard score or the repair through a
   pull request; "stays in ADR-0003" for the trigger, the checkout, the label, the governed list, the maintainer's diff
   review or the revisit on a second maintainer; "not a citation" for a fixture file name), and the pending work that
   repoints it: the sibling item 261216-doa for ADR-0001, the pending todo for `docs/tooling.md` (say whether its
   finding list names the Branch protection bullet), or "none". Mark a governed path (`governance/governed-paths.txt`).
   Then add a short list of the places that state a moved setting without citing ADR-0003, found with
   `git grep -n -i -E 'bypass_actors|bypass actor|dismiss_stale|stale review|Branch-Protection|required_approving' -- ':!docs/adr/0003-governance-gate-trust-boundary.md' ':!docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md' ':!.planning/quick' ':!.planning/phases' ':!.planning/todos'`,
   each with one line on whether it is a copy of ADR-0037's rule, the declared setting itself or a different rule. For
   the record class write one line per class with the count of files and lines that cite ADR-0003 and why they stay:
   links out of a record are reason citations (ADR-0029 rule 4).
3. Write the SUMMARY with `status: complete` in its front matter and the sections of the output block, and leave it
   uncommitted: the batch orchestrator commits the SUMMARY at completion. In Decisions, state D-A to D-E as applied. In
   Move map, one row per unit of the context's move map, with its destination and whether it moved verbatim, merged into
   a current-form sentence or was dropped, and why. In Notes for the orchestrator, give the `checkAdrs` line seen in this
   worktree and say that the merged batch needs ADR-0036; say that ADR-0001 line 82 at 639cfc95 cites ADR-0003 for the
   missing bypass, which now lives in ADR-0037, so after 261216-doa and this item merge, its citation should name
   ADR-0037; list the STATE.md lines that cite ADR-0003 and the citations no pending todo covers.
4. Move the todo with `git mv .planning/todos/pending/2026-12-14-make-adr-0003-follow-adr-0029.md
   .planning/todos/completed/2026-12-14-make-adr-0003-follow-adr-0029.md` and append `## Outcome`: the day and quick
   task 261216-dob; what moved to ADR-0037 and what ADR-0003 keeps; the findings of step 1; that the SUMMARY lists every
   citation to repoint. Commit the move with plain git (the removal staged by `git mv`), not `gsd-tools query commit`,
   which can drop a file deletion (UP-0033): `docs: close the todo that makes ADR-0003 follow ADR-0029`. Do not edit
   `.planning/STATE.md`; the batch completion updates it. Do not run Prettier with write on `.planning/` files.
5. Run the verify command and record each command with its result in the SUMMARY section Verification. No Kotlin or
   Gradle file changes, so Qodana does not run; `scripts/adr/shape-check.sh` does not apply, because ADR-0037 has no
   Coming from aggregates subsection.
  </action>
  <verify>
    <automated>S=.planning/quick/261216-dob-make-adr-0003-follow-adr-0029-todo-planning-todos-pending-20/261216-dob-SUMMARY.md; C=.planning/todos/completed/2026-12-14-make-adr-0003-follow-adr-0029.md; m=0; G=$(git grep -l -F -e 'ADR-0003' -e '0003-governance-gate' -- ':!docs/adr/0003-governance-gate-trust-boundary.md' ':!docs/upstream' ':!docs/event-model' ':!.planning/quick' ':!.planning/quick-batches' ':!.planning/phases' ':!.planning/todos' ':!.planning/debug' ':!.planning/notes' ':!.planning/spikes' ':!.planning/seeds' ':!.planning/research' ':!.planning/RETROSPECTIVE.md' ':!.planning/*-MILESTONE-AUDIT.md' ':!.planning/knowledge-reconciliation.md' ':!.planning/REQUIREMENTS.md') && test -n "$G" && for f in $G; do grep -q -F -- "$f" "$S" 2>/dev/null || { echo "SUMMARY does not list: $f"; m=1; }; done; for s in '## Decisions' '## Move map' '## ADR-0029 review' '## Citations of moved rules' '## Notes for the orchestrator' '## Verification'; do grep -q -x -F -- "$s" "$S" 2>/dev/null || { echo "SUMMARY lacks section: $s"; m=1; }; done; test ! -e .planning/todos/pending/2026-12-14-make-adr-0003-follow-adr-0029.md || { echo "todo still pending"; m=1; }; test "$(grep -c -x '## Outcome' "$C" 2>/dev/null)" = 1 || { echo "completed todo lacks one Outcome heading"; m=1; }; for l in '261216-dob' 'ADR-0037'; do grep -q -F -- "$l" "$C" 2>/dev/null || { echo "Outcome lacks: $l"; m=1; }; done; BASE=$(git merge-base HEAD gsd/phase-4-adr-0029-owners-2) && D=$(git diff --name-only --no-renames "$BASE" HEAD) && X=$(printf '%s\n' "$D" | grep -v -E '^$|^\.planning/quick/261216-dob-' | grep -v -x -F -e docs/adr/0003-governance-gate-trust-boundary.md -e docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md -e .planning/todos/pending/2026-12-14-make-adr-0003-follow-adr-0029.md -e .planning/todos/completed/2026-12-14-make-adr-0003-follow-adr-0029.md) ; test -z "$X" || { echo "changed outside the plan: $X"; m=1; }; W=$(git status --porcelain -- docs .planning/todos); test -z "$W" || { echo "uncommitted besides the SUMMARY: $W"; m=1; }; test "$m" = 0 && { rm -f build/reports/governance/adrs.txt; mise x -- ./gradlew checkAdrs --console=plain >/dev/null 2>&1; true; } && test -f build/reports/governance/adrs.txt && ! grep -v -x -F 'docs/adr: ADR-0036 is missing; numbering runs from 0001 without gaps' build/reports/governance/adrs.txt | grep -q . && mise x -- ./gradlew spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain && mise x -- scripts/lint.sh</automated>
    Baselines, measured at 639cfc95 in the main checkout, in gate order (no SUMMARY exists there; after Task 1 ADR-0037
    also cites ADR-0003, so 12 files must be listed; if the batch runs on a branch other than
    gsd/phase-4-adr-0029-owners-2, set BASE to the dispatch commit that the orchestrator names):
    - files outside the record class that cite ADR-0003, missing from the SUMMARY: [HEAD=11 EXPECT==0]
    - SUMMARY sections missing: [HEAD=6 EXPECT==0]
    - the pending todo: [HEAD=present EXPECT==absent]
    - Outcome heading in the completed todo: [HEAD=absent EXPECT==1]; Outcome literals 261216-dob and ADR-0037: [HEAD=absent EXPECT>=1]
    - changed paths outside the plan's scope: [HEAD=0 EXPECT==0 GUARD MUTATION: an edit of any other file, such as .github/rulesets/main.json or ADR-0001]
    - uncommitted changes under docs/ and .planning/todos/: [HEAD=0 EXPECT==0 GUARD MUTATION: an ADR or the todo move left uncommitted]
    - `checkAdrs` report lines other than the ADR-0036 gap: [HEAD=0 EXPECT==0 GUARD MUTATION: a fix round of step 1 that breaks the front matter, title or sections of ADR-0037]
  </verify>
  <done>The SUMMARY holds D-A to D-E as applied, the move map, the ADR-0029 answers for both ADRs with every fixable "no"
  fixed and every other one reported with a proposal, the citation table covering every file outside the record class
  that cites ADR-0003, the list of uncited copies, the notes for the orchestrator and the Verification list; the todo is
  in `completed/` with its Outcome and gone from `pending/`; only the plan's files changed; `checkAdrs` reports only the
  ADR-0036 gap, and spotlessCheck, both architecture suites and the full `scripts/lint.sh` pass on the final
  commit.</done>
</task>

</tasks>

<!-- planner-discipline-allow: bypass_actors -->
<!-- planner-discipline-allow: dismiss_stale_reviews_on_push -->
<!-- planner-discipline-allow: required_approving_review_count -->
<!-- planner-discipline-allow: require_last_push_approval -->
<!-- planner-discipline-allow: RepositoryRole -->
<!-- planner-discipline-allow: checks.md#branch-protection -->
<!-- planner-discipline-allow: code-scanning alert -->
<!-- planner-discipline-allow: apply-github-settings -->
<!-- planner-discipline-allow: amendment of -->
<!-- planner-discipline-allow: docs/tooling -->
<!-- planner-discipline-allow: .claude/skills/ -->
<!-- planner-discipline-allow: docs/templates/ -->
<!-- planner-discipline-allow: PROJECT.md -->
<!-- planner-discipline-allow: REQUIREMENTS.md -->
<!-- planner-discipline-allow: orchestrate-gsd -->

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| author decision to ADR text | The ruleset settings the author decided on 2026-12-02 are rewritten into their current form; a lost or altered setting changes what binds every merge into `main` |
| documentation to the declared ruleset | ADR-0037 describes `.github/rulesets/main.json`; the file itself, the settings script and the live GitHub settings stay untouched |
| this item to the sibling items of batch 261216-do9 | The ADR numbering is shared, and sibling 261216-doa edits the ADR-0001 line that cites the moved rule |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261216-dob-01 | Tampering | ADR-0037 | medium | mitigate | Task 1 gates every setting key, the apply command, the test script, the Scorecard check page, GH-06 and both quick-task IDs into ADR-0037, and its links to exactly ADR-0001, ADR-0003 and the check page |
| T-261216-dob-02 | Tampering | the gate decision that stays in ADR-0003 | medium | mitigate | Decision Outcome and When to revisit are diffed byte for byte against 39ecc939~1, and Context, Consequences and the options outside option 3 against 639cfc95 |
| T-261216-dob-03 | Repudiation | readers following "ADR-0003, amendment of 2026-12-02" from ADR-0001 or the tooling page | low | mitigate | The update note in ADR-0003 names that date and ADR-0037; the SUMMARY lists every citation and tells the orchestrator about the ADR-0001 line that 261216-doa edits |
| T-261216-dob-04 | Denial of service | `checkAdrs` on the merged batch | medium | mitigate | The gates accept only the ADR-0036 gap line; ADR-0037 has the template's front matter, title and required sections, so the merged batch with 0036, 0038 and 0039 passes; the orchestrator runs `checkAdrs` after the merge |
| T-261216-dob-05 | Elevation of privilege | governed files and live GitHub settings | medium | mitigate | The scope gate of Task 2 fails on any changed path outside the declared files; no command writes to GitHub, and no apply mode of the settings script runs |
| T-261216-dob-06 | Information disclosure | public ADR text | low | accept | Every moved sentence, the alert number and the settings are already public in ADR-0003 and `.github/rulesets/main.json`; no secret, token or account detail is added |
| T-261216-dob-SC | Tampering | npm/pip/cargo installs | low | accept | No package is installed; Spotless, Vale, typos and the lint tools come from the pinned `mise.lock` |
</threat_model>

<verification>
- The Task 1 gate passes on its commit and again on the final commit; the Task 2 gate passes on the final commit.
- `checkAdrs` reports only `docs/adr: ADR-0036 is missing; numbering runs from 0001 without gaps` in this worktree; on
  the merged batch it covers 0001 to 0039.
- `mise x -- ./gradlew spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`
  ends `BUILD SUCCESSFUL`, and `mise x -- scripts/lint.sh` passes with every step; a step that a local fallback skips is
  reported in the SUMMARY with the notice it printed.
- No Kotlin or Gradle file changes, so Qodana does not run; `scripts/adr/shape-check.sh` does not apply.
</verification>

<success_criteria>
- ADR-0037 owns the settings of the `main` ruleset, stated once in their current form with their reasons, consequences,
  confirmation and revisit criterion.
- ADR-0003 decides only the trigger and checkout of the governance gate, its kept text is unchanged, and option 3 cites
  ADR-0037.
- The SUMMARY lists every citation of ADR-0003 with its owner now and the work that repoints it, and answers the ADR-0029
  review question for both ADRs.
- The todo is closed with an Outcome note; only the declared files changed; every gate passes.
</success_criteria>

<output>
Create `.planning/quick/261216-dob-make-adr-0003-follow-adr-0029-todo-planning-todos-pending-20/261216-dob-SUMMARY.md`
with the sections `## Decisions` (D-A to D-E as applied), `## Move map` (columns: Source in ADR-0003 at 639cfc95,
Destination, Form), `## ADR-0029 review` (per ADR: purpose sentence, questions 1 to 3, findings with proposals),
`## Citations of moved rules` (columns: File:line, Cited rule, Now in, Repointing work; then the uncited copies; then one
count line per record class), `## Notes for the orchestrator` (the `checkAdrs` line and ADR-0036, the ADR-0001 citation
after 261216-doa, the STATE.md lines that cite ADR-0003, governed paths among the citations, citations that no pending
todo covers) and `## Verification`.
</output>

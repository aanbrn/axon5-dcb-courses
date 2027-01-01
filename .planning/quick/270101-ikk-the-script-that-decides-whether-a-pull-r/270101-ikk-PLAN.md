---
phase: quick-270101-ikk
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - scripts/governance/check-governed-files.sh
  - scripts/governance/test-check-governed-files.sh
  - scripts/governance/test-governed-paths.sh
  - scripts/governance/test-list-pr-files.sh
  - .github/workflows/governance.yml
  - renovate.json5
  - .claude/skills/update-dependencies/SKILL.md
  - .planning/codebase/CONCERNS.md
  - .planning/codebase/CONVENTIONS.md
  - .planning/codebase/INTEGRATIONS.md
  - .planning/codebase/STRUCTURE.md
  - .planning/codebase/TESTING.md
  - .claude/CLAUDE.md
  - docs/adr/0015-governance-hooks-for-worktrees-and-merges.md
  - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
  - docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md
  - .planning/todos/completed/2026-12-23-rename-check-pr-sh-after-the-governed-file-rule-it-holds.md
files_deleted:
  - scripts/governance/check-pr.sh
  - scripts/governance/test-check-pr.sh
  - .planning/todos/pending/2026-12-23-rename-check-pr-sh-after-the-governed-file-rule-it-holds.md
autonomous: true
requirements: [AIDEV-06]

estimate:
  tokens: 6000
  raw_tokens: 12000
  tasks: 1
  confidence: high

must_haves:
  truths:
    - "A pull request that touches a governed file still fails without the governance-approved label and passes with it: the renamed test passes the same 172 cases, and the text of the script is the old one except for the name of its temporary file"
    - "The governance workflow runs scripts/governance/check-governed-files.sh, and every script that it names exists and is executable"
    - "A reader finds the script under its new name in every live text: the scripts, the workflow, renovate.json5, the update-dependencies skill, the codebase map, the generated .claude/CLAUDE.md and the decision text of ADR-0015, ADR-0018 and ADR-0041"
    - "The old name is left only in records: quick tasks, phases, debug sessions, notes and todos, the history lines of STATE.md, and dated notes of ADRs"
    - "ADR-0015, ADR-0018 and ADR-0041 each have a dated note on the new name and a new date, and ADR-0003 is unchanged"
    - "renovate.json5 differs in comment lines only, and Renovate extracts the same dependencies and proposes the same updates as before"
    - "The todo on the name of the script is closed with its Outcome, and no pending copy is left"
  artifacts:
    - path: "scripts/governance/check-governed-files.sh"
      provides: "The governed-file rule of the pull request gate, under a name that states it"
      contains: "check_governed_files() {"
    - path: "scripts/governance/test-check-governed-files.sh"
      provides: "The 172 cases of the rule"
      contains: "check-governed-files-records"
    - path: ".github/workflows/governance.yml"
      provides: "The step that runs the script on every pull request"
      contains: "run: scripts/governance/check-governed-files.sh"
    - path: ".planning/todos/completed/2026-12-23-rename-check-pr-sh-after-the-governed-file-rule-it-holds.md"
      provides: "The closed todo"
      contains: "## Outcome"
  key_links:
    - from: ".github/workflows/governance.yml"
      to: "scripts/governance/check-governed-files.sh"
      via: "the run line of the step Check the governed files, a path that no linter checks"
      pattern: "run: scripts/governance/check-governed-files\\.sh"
    - from: "scripts/governance/test-list-pr-files.sh"
      to: "scripts/governance/check-governed-files.sh"
      via: "its chain cases run the gate on the list that list-pr-files.sh wrote, as the workflow does"
      pattern: "check-governed-files\\.sh"
    - from: ".claude/CLAUDE.md"
      to: ".planning/codebase/CONVENTIONS.md"
      via: "generate-claude-md copies the first line of the bullet on shell tests"
      pattern: "test-check-governed-files\\.sh"
---

<!-- planner-discipline-allow: check-pr -->
<!-- planner-discipline-allow: check-pr.sh -->

<objective>
`scripts/governance/check-pr.sh` decides one thing: whether a pull request may change governed files. Its name says only
that it checks a pull request, and two scripts next to it do that too. The script gets the name
`check-governed-files.sh`, and its test the name `test-check-governed-files.sh`.

Purpose: the name of the script says what it decides (ADR-0029, question 4).

Output: the two renamed files, every live text on the new name, a dated note in three ADRs and the closed todo. The
rule, its messages, its exit codes and the cases of its test do not change.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/todos/pending/2026-12-23-rename-check-pr-sh-after-the-governed-file-rule-it-holds.md
@.claude/skills/verify-before-commit/SKILL.md
@.claude/skills/write-codebase-map/SKILL.md
@.github/workflows/governance.yml

Planning followed steps 1 to 7 in a scratch copy of 12855039, the patch and the todo included. There every verify command
except Gradle and the whole lint passed, and each check of a note, a date, the todo, the line count, ADR-0003 and
`renovate.json5` failed on a planted fault. These lint steps passed: actionlint, zizmor, shellcheck, editorconfig, typos,
vale, latin-script, skill-mapping, claude-md, claude-md-citations, link-cycles, link-anchors and renovate. Not run there:
Gradle and the other lint steps.

Renovate read 63 files with 185 dependencies before and after the change, and two lookups of the unchanged copy gave the
same answer. A lookup shows the group of a dependency only when an update for it is open. The comparison of
`renovate.json5` without its comments covers the others.
</context>

<planning_decisions>

**The name.** The scripts of the governance workflow are named after the steps that run them:

| Step of the workflow         | Script                                               |
| ---------------------------- | ---------------------------------------------------- |
| List changed files           | `list-pr-files.sh`                                   |
| Check the governed files     | `check-pr.sh`, from now on `check-governed-files.sh` |
| Check the branch name        | `check-branch-name.sh`                               |
| Check the pull request title | `check-pr-title.sh`, which keeps its name            |

The main function of the script is already `check_governed_files`. `check-governed-paths.sh` was the other candidate. It
would read as a check of the list `governance/governed-paths.txt`, and `governed-paths.sh`, which reads that list, already
has the test `test-governed-paths.sh`.

**Corrected in the todo.** Its list is of 2026-12-23. Four of its places no longer name the script: `governed-paths.sh`,
`governance/governed-paths.txt`, the merge-pull-request skill and `GovernedPathsFormatFunctionalTest.kt`. One is new:
`scripts/governance/test-governed-paths.sh`. No Kotlin or Gradle file names it, so no Qodana run is needed. The work
plan of 2026-12-20 has no row for this todo.

**Where the old name stays, on purpose:**

- `.planning/quick/`, `.planning/quick-batches/`, `.planning/phases/`, `.planning/debug/`, `.planning/notes/` and
  `.planning/todos/`: records of their day (the record class of ADR-0029, and the manifests of the batches). One of the
  todos is still pending, the one on the isolation harness of the shell tests, and quick task 270101-ikl closes it. This
  task merges first. 270101-ikl is executed after that merge, on the new names, and searches for the old name again.
- `.planning/STATE.md`: two decisions of Phase 1 and the row of quick task 261223-cbf. The orchestrator drops the line of
  this todo.
- ADR notes: the note of 2026-12-23 in ADR-0003, the note of 2026-12-20 in ADR-0041 and the three new notes.

The verify block searches everything else and fails on any hit. It reads each ADR only above its heading More Information,
because the notes stand below it. No new lint step: a wrong path in the workflow fails the required check at once, and a
wrong path in a text is found by this one search.

**The ADRs.** The repository gives an ADR a dated note and a new date when its text changes, for a renamed script too
(ADR-0037 for `github-settings.sh`).

| ADR  | Text that names the script                                                                | Result                     |
| ---- | ----------------------------------------------------------------------------------------- | -------------------------- |
| 0003 | None. Only its note of 2026-12-23 does                                                    | Unchanged                  |
| 0015 | The bullet Shared code, and the bullet on unapproved edits in an agent worktree           | Two sentences, note, date  |
| 0018 | The Renovate bullet on the plugin pin, and the first paragraph of Confirmation (the test) | Two sentences, note, date  |
| 0041 | The Context, the bullet on never-exempt pins (twice) and the Confirmation (twice)         | Five sentences, note, date |

The note of ADR-0041 says that the older notes keep the old name, so a search for the old name leads to the new one.

**Which version of the script judges a pull request.** ADR-0003 decides it: the workflow file, the scripts and the
governed list all come from the merge of the pull request into `main`, from one commit. So no run can look for a script
that its own tree does not have.

- *This pull request, before the merge.* Its runs already take the new workflow line and the new script. The first run
  fails, because governed files changed and the label is missing. After the maintainer adds the label, the run of the
  `labeled` event passes. That run is the live proof of the rename.
- *Other open pull requests, before the merge.* Nothing changes. They run the old workflow line with the old script.
- *Other open pull requests, after the merge.* Their green result stays on the head commit, but the ruleset wants a
  branch that is up to date with `main`, so each needs an update before it merges. Renovate rebases the ones that merge
  themselves (ADR-0050), and a person updates the others. The update starts a new run, and its merge commit holds the new
  line and the new script. A rerun of an older run keeps its old commit, where both old parts still exist. A pull request
  that itself edited the old file would get that edit in the new one or a conflict to solve. None of the three that
  are open on 2027-01-01 changes the script, its tests, the workflow or `renovate.json5`: #336 (the digest of the
  PostgreSQL image), #412 (upstream records) and #413 (Vale). #413 changes the update-dependencies skill in the
  section Vendored copies, which this task does not touch.

If the path in the workflow were wrong, the step would exit 127 and the job would fail. The gate never passes by mistake.

**How the governed files change.** The rule is: the file tools only, so that the hooks of ADR-0015 can ask. No file tool
renames or deletes a file, and Write would create the new script without its executable bit. So the two renames are one
`git mv` each, as in quick tasks 261229-knc and 261230-pv6. A `git mv` is a shell write that no edit hook sees, so it
needs the author's approval. The orchestrator reports that the author gave it on 2027-01-01, for exactly these two
renames. Every other change of a governed file is an Edit.
The merge hook then asks once at the merge back. It lists files without rename detection, so the prompt names the old and
the new paths:

- `.github/workflows/governance.yml`
- `renovate.json5`
- `scripts/governance/check-pr.sh` and `scripts/governance/check-governed-files.sh`
- `scripts/governance/test-check-pr.sh` and `scripts/governance/test-check-governed-files.sh`
- `scripts/governance/test-governed-paths.sh`
- `scripts/governance/test-list-pr-files.sh`

The pull request needs the label `governance-approved` for the same eight paths. `governance/governed-paths.txt` and
`.claude/settings.json` cover `scripts/governance/**` and stay as they are.

**Owners.** ADR-0041 owns which paths are governed and what is exempt, ADR-0015 the hooks, ADR-0003 where the gate runs
from, ADR-0028 the generated sections of `.claude/CLAUDE.md`, and ADR-0029 the rule on names. None of their rules
changes.

**The questions of ADR-0029.** The script and its test answer question 4 with "yes" after the rename. Their other
answers stay "yes": one rule, decided by ADR-0041, which the workflow and two tests use, next to the other scripts of the
gate. In every other file only the name changes. The change adds no class, no field and no helper.

**GSD detectors of plan:pre.** API coverage: ran on this plan, `detected: false`. Assumption delta: the phase query
answered `skipped: true, phase_unresolved`, because a quick task has no roadmap phase, and its detector, run on this
plan, answered `detected: false`. Schema gate: no path matches an ORM pattern. Security: the threat model below, ASVS
level 1, blocking on high.
</planning_decisions>

<texts>

**T1. Plain replacements with the Edit tool in governed files.** Replace `check-pr` by `check-governed-files` in:

- `scripts/governance/check-governed-files.sh`: the `mktemp` template `check-pr-records.XXXXXX` in `read_records`.
- `scripts/governance/test-check-governed-files.sh`: the first header line, `CHECK=`, the comment above `run_case`, and
  the `grep -c` pattern in `run_tmpdir_case`.
- `scripts/governance/test-list-pr-files.sh`: `CHECK=`.
- `.github/workflows/governance.yml`: the run line of the step Check the governed files. The line with
  `check-pr-title.sh` stays.
- `renovate.json5`: the comment above the rule of the GSD pin and the one above the rule of the Axon Framework plugin.

**T2. The header of `scripts/governance/test-governed-paths.sh`**, governed, with the Edit tool. The three lines that start
with `# test-check-pr.sh. Each case` become:

```text
# test-check-governed-files.sh. Each case runs the function in a shell of its own with a tr that misbehaves, started
# through env -i with an explicit allowlist (the Build Rules of .claude/CLAUDE.md): PATH with links to the real sleep
# and tr, and TMPDIR, where bash 3.2 keeps a here-string in a temporary file.
```

**T3. Patch for files that are not governed**, where a paragraph is wrapped anew or a note is added. Write it to a file
with
`awk '/^```diff$/{f=1;next} /^```$/{f=0} f' .planning/quick/270101-ikk-the-script-that-decides-whether-a-pull-r/270101-ikk-PLAN.md >"$IKK_TMP/t3.patch"`,
then run `git apply <that file>` from the root of your worktree, in a call of its own.
When the day of the run is not 2027-01-01, put that day into the three `date` lines and the three notes.

```diff
diff --git a/.claude/skills/update-dependencies/SKILL.md b/.claude/skills/update-dependencies/SKILL.md
--- a/.claude/skills/update-dependencies/SKILL.md
+++ b/.claude/skills/update-dependencies/SKILL.md
@@ -278,4 +278,5 @@
 The pull request of a new GSD release changes only `governance/gsd-version`, because the GSD installation is not
-committed. The pin never takes the governance exemption (`never_exempt_reason` in `scripts/governance/check-pr.sh`, for
-the reason that ADR-0041 gives), so the steps below review the release before it is installed.
+committed. The pin never takes the governance exemption (`never_exempt_reason` in
+`scripts/governance/check-governed-files.sh`, for the reason that ADR-0041 gives), so the steps below review the release
+before it is installed.
 
diff --git a/.planning/codebase/CONVENTIONS.md b/.planning/codebase/CONVENTIONS.md
--- a/.planning/codebase/CONVENTIONS.md
+++ b/.planning/codebase/CONVENTIONS.md
@@ -35,4 +35,4 @@
   `<kebab>.mmd`, `<kebab>-light.svg` and `<kebab>-dark.svg` (`EventModelPageArchitectureTest.kt`).
-- Name shell tests `test-<script>.sh` next to the script (`scripts/governance/test-check-pr.sh`). CI runs every
-  tracked `scripts/test-*.sh` and `scripts/*/test-*.sh` (`.github/workflows/ci.yml`).
+- Name shell tests `test-<script>.sh` next to the script (`scripts/governance/test-check-governed-files.sh`). CI runs
+  every tracked `scripts/test-*.sh` and `scripts/*/test-*.sh` (`.github/workflows/ci.yml`).
 
diff --git a/.planning/codebase/INTEGRATIONS.md b/.planning/codebase/INTEGRATIONS.md
--- a/.planning/codebase/INTEGRATIONS.md
+++ b/.planning/codebase/INTEGRATIONS.md
@@ -140,4 +140,4 @@
   `governance-approved` label and branch names must match `gsd/phase-<N>-<slug>` (or bot prefixes); scripts
-  `scripts/governance/list-pr-files.sh`, `scripts/governance/check-pr.sh` (ADR-0003; scope of the governed list,
-  ADR-0041).
+  `scripts/governance/list-pr-files.sh`, `scripts/governance/check-governed-files.sh` (ADR-0003; scope of the governed
+  list, ADR-0041).
 - `.github/workflows/gradle-wrapper-validation.yml`, `.github/workflows/labels.yml` (labels from `.github/labels.yml`),
diff --git a/.planning/codebase/TESTING.md b/.planning/codebase/TESTING.md
--- a/.planning/codebase/TESTING.md
+++ b/.planning/codebase/TESTING.md
@@ -54,3 +54,3 @@
 mise x -- ./gradlew integrationTest -Pcourses.axonserver.external=localhost:8124  # Use an Axon Server that already runs
-bash scripts/governance/test-check-pr.sh                       # One shell self-test
+bash scripts/governance/test-check-governed-files.sh           # One shell self-test
 scripts/qodana.sh                                              # Zero-problem gate on the committed HEAD (needs Docker)
@@ -612,4 +612,4 @@
   fixture, to prove which executable a build launched (`ExecutableOnPathFunctionalTest`), or breaks one call chosen by
-  a mode variable (`fake_jq` with `FAKE_JQ_MODE` in `scripts/governance/test-check-pr.sh`), so that each of several
-  independent guards is proven to fail on its own.
+  a mode variable (`fake_jq` with `FAKE_JQ_MODE` in `scripts/governance/test-check-governed-files.sh`), so that each of
+  several independent guards is proven to fail on its own.
 - Find the real binary through an oracle independent of the production resolver (`realNode()`), and keep wrappers and
diff --git a/docs/adr/0015-governance-hooks-for-worktrees-and-merges.md b/docs/adr/0015-governance-hooks-for-worktrees-and-merges.md
--- a/docs/adr/0015-governance-hooks-for-worktrees-and-merges.md
+++ b/docs/adr/0015-governance-hooks-for-worktrees-and-merges.md
@@ -2,3 +2,3 @@
 status: "accepted"
-date: "2026-12-29"
+date: "2027-01-01"
 decision-makers: ["repository author (debug session ask-rules-skip-worktree-agents)", "repository author (2026-11-24)"]
@@ -141,7 +141,7 @@
     out of the prompt.
-- **Shared code.** `governed-paths.sh` holds the grammar and the glob matcher and is also sourced by `check-pr.sh`.
-  Three files hold what the hooks share, each with one purpose: `hook-protocol.sh` the protocol below, which the
-  CLAUDE.md hook of [ADR-0028](0028-generated-claude-md-sections.md) uses too, with its own reason prefix and
-  confirmation sentence; `governed-hook.sh` the governed-path part of the two hooks of this decision, which reads
-  the governed list from the session's tree and matches a path in folded ASCII case; and `hook-paths.sh` the
+- **Shared code.** `governed-paths.sh` holds the grammar and the glob matcher and is also sourced by
+  `check-governed-files.sh`. Three files hold what the hooks share, each with one purpose: `hook-protocol.sh` the
+  protocol below, which the CLAUDE.md hook of [ADR-0028](0028-generated-claude-md-sections.md) uses too, with its own
+  reason prefix and confirmation sentence; `governed-hook.sh` the governed-path part of the two hooks of this decision,
+  which reads the governed list from the session's tree and matches a path in folded ASCII case; and `hook-paths.sh` the
   reading of a path as written and with its symbolic links followed, by one helper.
@@ -203,4 +203,4 @@
   (`governance-success`) and the maintainer's review stay the control there, as ADR-0003 records.
-- Unapproved governed edits can accumulate in an agent worktree. They are gated only at the merge prompt and at the
-  pull request, where `governance-success` (`check-pr.sh`) requires the `governance-approved` label (ADR-0001,
+- Unapproved governed edits can accumulate in an agent worktree. They are gated only at the merge prompt and at the pull
+  request, where `governance-success` (`check-governed-files.sh`) requires the `governance-approved` label (ADR-0001,
   ADR-0003).
@@ -288 +288,4 @@
   ([ADR-0029](0029-low-coupling-and-high-cohesion-for-every-artifact.md), question 2). It needs `bash` on the `PATH`.
+- Update of 2027-01-01 (quick task 270101-ikk): no decision changed. The gate script that also sources
+  `governed-paths.sh` is named `check-governed-files.sh` after the rule it holds
+  ([ADR-0029](0029-low-coupling-and-high-cohesion-for-every-artifact.md), question 4). Its name was `check-pr.sh`.
diff --git a/docs/adr/0018-qodana-profile-and-axon-framework-plugin.md b/docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
--- a/docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
+++ b/docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
@@ -2,3 +2,3 @@
 status: "accepted"
-date: "2026-12-31"
+date: "2027-01-01"
 decision-makers: ["repository author (decision D-27 of phase 03, as amended on 2026-11-26)"]
@@ -121,3 +121,4 @@
   person to ask Claude Code, and the update-dependencies skill holds the checksum steps. The pin never takes the
-  `renovate[bot]` governance exemption, so a bump needs the `governance-approved` label (`test-check-pr.sh` proves it).
+  `renovate[bot]` governance exemption, so a bump needs the `governance-approved` label (`test-check-governed-files.sh`
+  proves it).
 - **Sentry.** Version 0.10.1 of the plugin bundles a Sentry client. Static analysis of its jar (2026-11-26):
@@ -267,2 +268,4 @@
   261126-pf1.
+- Updated on 2027-01-01 (quick task 270101-ikk): no decision changed. The test that proves the label rule for the pin is
+  named `test-check-governed-files.sh`. Its name was `test-check-pr.sh`.
 
diff --git a/docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md b/docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md
--- a/docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md
+++ b/docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md
@@ -2,3 +2,3 @@
 status: "accepted"
-date: "2026-12-29"
+date: "2027-01-01"
 decision-makers:
@@ -15,4 +15,5 @@
 `governance-approved` label. That is the governance gate of [ADR-0003](0003-governance-gate-trust-boundary.md).
-`governance/governed-paths.txt` lists the governed paths. `scripts/governance/check-pr.sh` applies the label rule with
-one exemption: a `renovate[bot]` pull request whose governed diffs change only versions, as that script defines them.
+`governance/governed-paths.txt` lists the governed paths. `scripts/governance/check-governed-files.sh` applies the label
+rule with one exemption: a `renovate[bot]` pull request whose governed diffs change only versions, as that script
+defines them.
 
@@ -69,8 +70,8 @@
 - **A pin that `never_exempt_reason` names never takes the exemption.** The function sits in
-  `scripts/governance/check-pr.sh` and prints the reason of each pin it names, and a path it names needs the label
-  whatever its diff, so its bump waits for a human merge. `governance/gsd-version` is one of them because the pin
+  `scripts/governance/check-governed-files.sh` and prints the reason of each pin it names, and a path it names needs the
+  label whatever its diff, so its bump waits for a human merge. `governance/gsd-version` is one of them because the pin
   selects the GSD release whose hooks and agents run in the maintainer's Claude Code session, so the bump is adopted
   only after a human has reviewed the release. `.qodana/axon-plugin.properties` is the other, under the rule that
-  [ADR-0018](0018-qodana-profile-and-axon-framework-plugin.md#the-axon-framework-plugin) owns. Every other governed
-  path takes the exemption on a diff that `check-pr.sh` counts as version-only.
+  [ADR-0018](0018-qodana-profile-and-axon-framework-plugin.md#the-axon-framework-plugin) owns. Every other governed path
+  takes the exemption on a diff that `check-governed-files.sh` counts as version-only.
 
@@ -89,8 +90,8 @@
 
-`scripts/governance/test-check-pr.sh` pins these rules. The `shell-tests-and-isolation` step of `scripts/lint.sh` runs
-it in the Lint job and locally. Its boundary cases pin governed and ungoverned paths: nested configuration files and the
-module convention plugins that wire a gate are governed, `courses.architecture-tests` and a module build script are not.
-Its Renovate cases pin the exemption: a version-only bump passes, a human author with a version-only diff needs the
-label, and a bump of either pin is told that the pin is never exempt. The `governance-success` job runs `check-pr.sh` on
-every pull request.
+`scripts/governance/test-check-governed-files.sh` pins these rules. The `shell-tests-and-isolation` step of
+`scripts/lint.sh` runs it in the Lint job and locally. Its boundary cases pin governed and ungoverned paths: nested
+configuration files and the module convention plugins that wire a gate are governed, `courses.architecture-tests` and a
+module build script are not. Its Renovate cases pin the exemption: a version-only bump passes, a human author with a
+version-only diff needs the label, and a bump of either pin is told that the pin is never exempt. The
+`governance-success` job runs `check-governed-files.sh` on every pull request.
 
@@ -116 +117,4 @@
   cites this ADR, so that the boundary has one owner (ADR-0029).
+- Updated on 2027-01-01 (quick task 270101-ikk): no decision changed. The script that applies the label rule is named
+  `check-governed-files.sh` after the rule it holds (ADR-0029, question 4), and its test `test-check-governed-files.sh`.
+  Their names were `check-pr.sh` and `test-check-pr.sh`, and the older notes keep them.
```

**T4. Plain replacements in files that are not governed**, after T3. Replace `check-pr` by `check-governed-files` in every
line of these files that still names the script, and change nothing else but the number in the first row:

| File                                                        | Lines                                                                       |
| ----------------------------------------------------------- | --------------------------------------------------------------------------- |
| `.planning/codebase/CONCERNS.md`                            | 1. In it the 1056 lines of this test become 1029, as `wc -l` measures today |
| `.planning/codebase/CONVENTIONS.md`                         | 4, in the section on shell scripts                                          |
| `.planning/codebase/STRUCTURE.md`                           | 1                                                                           |
| `.planning/codebase/TESTING.md`                             | 3, in the section on shell self-tests                                       |
| `docs/adr/0018-qodana-profile-and-axon-framework-plugin.md` | 1, in Confirmation. The new note below keeps the old name                   |

**T5. Outcome of the todo:**

```markdown
## Outcome

Closed in quick task 270101-ikk on 2027-01-01.

- The script is `scripts/governance/check-governed-files.sh`, after its workflow step, and its test is
  `scripts/governance/test-check-governed-files.sh`. Both texts are unchanged except for the names, and the test passes
  the same 172 cases.
- Every live text follows. Four places of the list above no longer named the script: `governed-paths.sh`,
  `governance/governed-paths.txt`, the merge-pull-request skill and `GovernedPathsFormatFunctionalTest.kt`. One was new:
  `test-governed-paths.sh`.
- ADR-0015, ADR-0018 and ADR-0041 name the script in their text, so each got a dated note. ADR-0003 names it only in its
  note of 2026-12-23, which stays.
```
</texts>

<tasks>

<task type="tracer">
  <name>Task 1: Name the script after the rule it holds, with its test and every live text</name>
  <files>scripts/governance/check-pr.sh, scripts/governance/check-governed-files.sh, scripts/governance/test-check-pr.sh, scripts/governance/test-check-governed-files.sh, scripts/governance/test-governed-paths.sh, scripts/governance/test-list-pr-files.sh, .github/workflows/governance.yml, renovate.json5, .claude/skills/update-dependencies/SKILL.md, .planning/codebase/CONCERNS.md, .planning/codebase/CONVENTIONS.md, .planning/codebase/INTEGRATIONS.md, .planning/codebase/STRUCTURE.md, .planning/codebase/TESTING.md, .claude/CLAUDE.md, docs/adr/0015-governance-hooks-for-worktrees-and-merges.md, docs/adr/0018-qodana-profile-and-axon-framework-plugin.md, docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md, .planning/todos/pending/2026-12-23-rename-check-pr-sh-after-the-governed-file-rule-it-holds.md, .planning/todos/completed/2026-12-23-rename-check-pr-sh-after-the-governed-file-rule-it-holds.md</files>
  <precondition>The author approved on 2027-01-01 the two `git mv` commands of step 2, as the orchestrator reports, for exactly these two renames of governed files: `scripts/governance/check-pr.sh` to `check-governed-files.sh` and `scripts/governance/test-check-pr.sh` to `test-check-governed-files.sh`. Every other change of a governed file goes through the Edit tool.</precondition>
  <reversibility rating="reversible">Nothing outside the repository uses the path of the script. The ruleset names the check governance-success, which does not change.</reversibility>
  <read_first>
    - scripts/governance/check-pr.sh
    - .github/workflows/governance.yml
    - .planning/todos/completed/2026-12-20-rename-doctor-kt-to-testcontainersprobe-kt.md, for the form of a closed todo
  </read_first>
  <action>
Run every git command in a call of its own, without a pipe, a redirect or `&&`.

1. Before any change, create a directory with `mktemp -d` and copy `scripts/governance/check-pr.sh`,
   `scripts/governance/test-check-pr.sh` and `renovate.json5` into it with `cp`. The commands of this plan call it
   `$IKK_TMP`. A variable does not outlive a call, so start each call that uses it with `IKK_TMP=<the directory>;`. Then
   record what Renovate reads and proposes today:
   `env -u GITHUB_TOKEN -u GITHUB_COM_TOKEN -u GH_TOKEN -u RENOVATE_TOKEN LOG_LEVEL=debug LOG_FORMAT=json RENOVATE_CACHE_DIR="$IKK_TMP/cache" mise x -- renovate --platform=local --dry-run=lookup >"$IKK_TMP/before.log" 2>&1`.
2. Rename `scripts/governance/check-pr.sh` to `check-governed-files.sh` and `scripts/governance/test-check-pr.sh` to
   `test-check-governed-files.sh` in the same directory, with one `git mv` each. No other governed file is written by a
   shell command.
3. Make the edits of T1 and T2 with the Edit tool. When the author declines a prompt, stop and report.
4. Apply the patch T3, then make the replacements of T4.
5. Regenerate `.claude/CLAUDE.md` from the root of your worktree with the generator of the main checkout, which has the
   GSD installation:
   `node /Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/bin/gsd-tools.cjs generate-claude-md`. Expect one
   changed line, the bullet on shell tests. Stop and report any other difference.
6. Close the todo: move it with `git mv` from `.planning/todos/pending/` to `.planning/todos/completed/` under the same
   file name, add `completed: 2027-01-01` and `status: completed` as the last two lines of its front matter, leave Problem
   and Solution as they are, and append T5. Use the day of the run in both dates.
7. Stage the files of `files_modified` by name, because Renovate and the lint read only the files that git tracks. Then run
   the verify commands. After a fix, stage it and run the commands that read the fixed file again.
8. Commit everything together as `refactor(governance): name the check of the governed files after its rule`. The workflow
   line and the file name are only right together, and the verify commands ran on exactly this content.
9. Leave `.planning/STATE.md` to the orchestrator, and do not touch the todo on the isolation harness of the shell tests.
  </action>
  <verify>
    <automated>out=$(bash scripts/governance/test-check-governed-files.sh) && test "${out##*$'\n'}" = '172 passed, 0 failed'</automated>
    <fails_when>non-zero exit: a case failed, or the number of cases is not the 172 of the old test</fails_when>
    [VALIDATED: bash -n exit 0]
    <automated>diff <(sed 's/check-pr-records/check-governed-files-records/' "$IKK_TMP/check-pr.sh") scripts/governance/check-governed-files.sh && diff <(sed 's/check-pr/check-governed-files/' "$IKK_TMP/test-check-pr.sh") scripts/governance/test-check-governed-files.sh</automated>
    <fails_when>any output or a non-zero exit: the rule, a message, an exit code or a case of the test changed with the rename</fails_when>
    [VALIDATED: bash -n exit 0]
    <automated>bash scripts/governance/test-list-pr-files.sh && bash scripts/governance/test-governed-paths.sh</automated>
    <fails_when>non-zero exit: the listing and the gate no longer work together, or the reading of the list broke</fails_when>
    [VALIDATED: bash -n exit 0]
    <automated>grep -qx '        run: scripts/governance/check-governed-files.sh' .github/workflows/governance.yml && grep -oE 'run: scripts/[^ ]+' .github/workflows/governance.yml | cut -c6- | while read -r s; do test -x "$s" || { echo "not executable: $s"; exit 1; }; done # [HEAD=absent EXPECT==present @12855039]</automated>
    <fails_when>non-zero exit: the workflow does not run the script under its new name, or it names a script that is missing or not executable</fails_when>
    [VALIDATED: bash -n exit 0]
    <automated>for f in docs/adr/0015-*.md docs/adr/0018-*.md docs/adr/0041-*.md; do d=$(sed -n 's/^date: "\(.*\)"$/\1/p' "$f"); grep -qE "^- Updated? o[fn] $d \(quick task 270101-ikk\): " "$f" || { echo "no note with the day of its date field: $f"; exit 1; }; done # [HEAD=absent EXPECT==present @12855039]</automated>
    <fails_when>non-zero exit: one of the three ADRs has no dated note of this task, or its date field still has an older day</fails_when>
    [VALIDATED: bash -n exit 0]
    <automated>t=2026-12-23-rename-check-pr-sh-after-the-governed-file-rule-it-holds.md; c=.planning/todos/completed/$t; test ! -e ".planning/todos/pending/$t" && grep -qx 'status: completed' "$c" && grep -qE '^completed: [0-9]{4}-[0-9]{2}-[0-9]{2}$' "$c" && grep -qx '## Outcome' "$c" && grep -q '^Closed in quick task 270101-ikk on ' "$c" # [HEAD=absent EXPECT==present @12855039]</automated>
    <fails_when>non-zero exit: the todo is still pending, or the completed one lacks its status, its date or its Outcome</fails_when>
    [VALIDATED: bash -n exit 0]
    <automated>n=$(wc -l <scripts/governance/test-check-governed-files.sh) && grep -qF "test-check-governed-files.sh\` ($((n)))" .planning/codebase/CONCERNS.md # [HEAD=absent EXPECT==present @12855039]</automated>
    <fails_when>non-zero exit: the number of lines that CONCERNS.md gives for the test is not the one of the file</fails_when>
    [VALIDATED: bash -n exit 0]
    <automated>git grep -n -e 'check-pr$' -e 'check-pr[^-]' -e 'check-pr-[^t]' -- ':!.planning/quick' ':!.planning/quick-batches' ':!.planning/phases' ':!.planning/debug' ':!.planning/notes' ':!.planning/todos' ':!.planning/STATE.md' ':!docs/adr' # [HEAD=25 EXPECT==0 @12855039]</automated>
    <fails_when>any output or an exit status other than 1, the status of git grep when it finds nothing: a live line has the old name, or the search itself failed</fails_when>
    [VALIDATED: bash -n exit 0]
    <automated>awk 'FNR==1{m=0} /^## More Information/{m=1} !m && /check-pr($|[^-]|-[^t])/{print FILENAME":"FNR": "$0; n=1} END{exit n+0}' docs/adr/*.md # [HEAD=9 EXPECT==0 @12855039]</automated>
    <fails_when>any output or a non-zero exit: the text of an ADR above its notes still has the old name</fails_when>
    [VALIDATED: bash -n exit 0]
    <automated>git diff --quiet 12855039 -- docs/adr/0003-governance-gate-trust-boundary.md</automated>
    <fails_when>non-zero exit: ADR-0003 changed</fails_when>
    [VALIDATED: bash -n exit 0]
    <automated>diff <(grep -vE '^ *//' "$IKK_TMP/renovate.json5") <(grep -vE '^ *//' renovate.json5)</automated>
    <fails_when>any output or a non-zero exit: renovate.json5 changed outside its comments</fails_when>
    [VALIDATED: bash -n exit 0]
    <automated>env -u GITHUB_TOKEN -u GITHUB_COM_TOKEN -u GH_TOKEN -u RENOVATE_TOKEN LOG_LEVEL=debug LOG_FORMAT=json RENOVATE_CACHE_DIR="$IKK_TMP/cache" mise x -- renovate --platform=local --dry-run=extract >"$IKK_TMP/extract.log" 2>&1 && grep -q 'Dependency extraction complete' "$IKK_TMP/extract.log" && diff <(jq -c 'select(.msg == "Dependency extraction complete").stats' "$IKK_TMP/before.log") <(jq -c 'select(.msg == "Dependency extraction complete").stats' "$IKK_TMP/extract.log")</automated>
    <fails_when>any output or a non-zero exit: Renovate rejects the configuration, or a manager finds other files or dependencies than before the change</fails_when>
    [VALIDATED: bash -n exit 0]
    <automated>env -u GITHUB_TOKEN -u GITHUB_COM_TOKEN -u GH_TOKEN -u RENOVATE_TOKEN LOG_LEVEL=debug LOG_FORMAT=json RENOVATE_CACHE_DIR="$IKK_TMP/cache" mise x -- renovate --platform=local --dry-run=lookup >"$IKK_TMP/lookup.log" 2>&1 && grep -q 'packageFiles with updates' "$IKK_TMP/lookup.log" && diff <(jq -S 'select(.msg == "packageFiles with updates").config' "$IKK_TMP/before.log") <(jq -S 'select(.msg == "packageFiles with updates").config' "$IKK_TMP/lookup.log")</automated>
    <fails_when>any output or a non-zero exit: Renovate proposes other updates or groups them differently than before the change. When the output shows only a release published since step 1, it is no fault of the change: record it in the SUMMARY with the output. When the log shows a failed lookup (rate limit or network), run the command again later, and when it still differs for that reason alone, stop and report</fails_when>
    [VALIDATED: bash -n exit 0]
    <automated>mise x -- ./gradlew checkAdrs checkUpstreamRecords checkImageReferences checkClaudeGovernanceSettings architectureTest spotlessCheck --console=plain --no-watch-fs</automated>
    <fails_when>non-zero exit, or no "BUILD SUCCESSFUL" line</fails_when>
    [VALIDATED: bash -n exit 0] Syntax only: the command was not run while planning, because the machine was under load.
    <automated>env -u GH_TOKEN mise x -- scripts/lint.sh --skip shell-tests-and-isolation</automated>
    <fails_when>non-zero exit, with "lint: failed steps:" or "missing tool(s)" in the output</fails_when>
    [VALIDATED: bash -n exit 0] Syntax only: the command was not run while planning, because the machine was under load.
  </verify>
  <done>One commit holds the rename with every live text, the three notes and the closed todo. Every verify command passed on exactly that content, and no governed file was written by a shell command except by the two approved `git mv`.</done>
</task>

</tasks>

<threat_model>
Security: ASVS level 1, blocking threshold high.

## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| pull request to `main` | the required check `governance-success` runs this script on every pull request and decides whether governed changes may merge |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-ikk-01 | Tampering | a change of the rule hidden in the rename | high | mitigate | The verify block compares both files with the old ones, and only the names may differ. The maintainer reads the governed diff (ADR-0003) |
| T-ikk-02 | Denial of Service | a workflow line that names a missing script, which would block every pull request | medium | mitigate | The verify block checks that each script of the workflow exists and is executable, and this pull request runs the new line before it merges. A missing script fails the job and never passes it |
| T-ikk-03 | Elevation of Privilege | the two `git mv` of governed files, which no edit hook sees | medium | mitigate | The author approved exactly these two on 2027-01-01, every other governed change is an Edit, the merge back asks and lists the old and the new paths, and the pull request needs the label |
| T-ikk-SC | Tampering | npm/pip/cargo installs | low | accept | The plan installs no package and changes no dependency |
</threat_model>

<verification>
- Every command of the verify block passes on the content that is committed, and `git status --porcelain` is empty after
  the last commit except for the files of this quick task.
- The executor leaves `$IKK_TMP` in place and names it in its return message, so that the verifier can run the comparisons
  again. The orchestrator deletes it after the verification.
- The orchestrator names the deletions of the front matter in the worktree manifest (`--deletions`) and reads the governed
  diff before the author confirms the merge back.
- The orchestrator runs the whole `env -u GH_TOKEN mise x -- scripts/lint.sh`, every shell test included, after the last
  commit and before the push.
- On the pull request, the governance run after the label passes, and its step Check the governed files shows
  `governed files are touched and the pull request carries 'governance-approved'` from the renamed script.
</verification>

<success_criteria>
- The gate decides as before, under a name that says what it decides.
- No live text names the old script, and the records that do are the ones listed above.
- The todo is closed.
</success_criteria>

<output>
Create `.planning/quick/270101-ikk-the-script-that-decides-whether-a-pull-r/270101-ikk-SUMMARY.md` when done, with the
Verification list of the `verify-before-commit` skill, the two approved `git mv`, the governed files that were touched and
any prompt that was declined.
</output>

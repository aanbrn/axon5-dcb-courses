---
phase: quick-261223-cbc
plan: 01
type: execute
wave: 3
depends_on: [261223-cbd, 261223-cbf]
files_modified:
  - scripts/lib/gsd.sh
  - scripts/lib/main-checkout.sh
  - scripts/lint/claude-md.sh
  - scripts/lint/test-claude-md.sh
  - scripts/doctor.sh
  - scripts/test-doctor.sh
  - .github/workflows/ci.yml
  - scripts/test-lint.sh
  - scripts/governance/check-pr.sh
  - scripts/governance/deny-claude-md-managed-edit.sh
  - scripts/governance/test-deny-claude-md-managed-edit.sh
  - scripts/governance/ask-governed-edit.sh
  - scripts/governance/test-ask-governed-edit.sh
  - docs/tooling.md
  - .planning/todos/completed/2026-12-20-share-gsd-installation-facts-and-the-main-checkout-root-in-o.md
files_deleted:
  - .planning/todos/pending/2026-12-20-share-gsd-installation-facts-and-the-main-checkout-root-in-o.md
autonomous: true
requirements: [AIDEV-06, AIDEV-07, AIDEV-08, TOOL-03]

must_haves:
  truths:
    - "scripts/lib/gsd.sh is the one place among the repository's scripts and workflows that writes the GSD pin file, the shape of a valid pin, the GSD package name, the path of the GSD tools, the install command and the command line that runs the GSD tools; scripts/lint/claude-md.sh, scripts/doctor.sh, scripts/governance/deny-claude-md-managed-edit.sh, scripts/governance/check-pr.sh and the step `Fetch the pinned GSD for the claude-md check` of .github/workflows/ci.yml take them from it (planning decisions 1, 3, 11 and 12)"
    - "scripts/lib/main-checkout.sh is the one place that finds the root of the main checkout (main_checkout_root); scripts/lint/claude-md.sh, scripts/doctor.sh and scripts/governance/ask-governed-edit.sh call it, and none of them runs that git lookup itself (planning decision 1)"
    - "Every existing case still passes with its assertion unchanged: test-claude-md.sh (119 at the base), test-doctor.sh (435), test-deny-claude-md-managed-edit.sh (64), test-ask-governed-edit.sh (65) and test-check-pr.sh (its count as 261223-cbf leaves it, the four GSD pin cases included), and test-lint.sh passes with its fetch-step assertions rewritten for the library"
    - "A copy that lacks one of its libraries never goes on without it: the claude-md step and doctor exit 1 and print `cannot load scripts/lib/<name>`, the edit hook asks with its load-failure reason, the CLAUDE.md hook asks and names scripts/lib/gsd.sh, and the governance gate and the fetch step stop under `set -e` with bash's error, so they fail closed (planning decisions 6, 11 and 12)"
    - "doctor, the claude-md step and the fetch step accept the same pins: a pin file that holds two lines now fails the gsd check of doctor, as it already fails the claude-md step (planning decision 4)"
    - "A GSD_TOOLS, GSD_PACKAGE or GSD_PIN_FILE that the caller's environment exported reaches no child of a script that sources gsd.sh, neither with the caller's value nor with the library's; a case of test-doctor.sh proves it for the GSD tools that doctor starts (planning decision 5)"
    - "docs/tooling.md sends a person to the commands that doctor and the claude-md step print, instead of copying the install command, the regeneration command and the package; every copy of a GSD fact left outside gsd.sh has its reason in planning decision 3 and in the todo's Outcome; mise x -- scripts/lint.sh passes every step on the committed tree, spotlessCheck and checkUpstreamRecords pass, scripts/lint.sh is unchanged (planning decision 2), the todo is in .planning/todos/completed/ with an Outcome, and .planning/STATE.md is not edited"
  artifacts:
    - path: "scripts/lib/gsd.sh"
      provides: "The GSD installation facts: pin file, package, tools path, and the functions gsd_read_pin, gsd_install_command and gsd_tools_command"
      contains: "gsd_read_pin"
    - path: "scripts/lib/main-checkout.sh"
      provides: "main_checkout_root: the root of the main checkout of the repository that holds a directory"
      contains: "main_checkout_root"
    - path: "scripts/lint/claude-md.sh"
      provides: "The claude-md step, reading the GSD facts and the main checkout's root from the two libraries"
      contains: "main_checkout_root"
    - path: "scripts/doctor.sh"
      provides: "The gsd, gsd-capabilities and claude-plugins checks, reading the GSD facts and the main checkout's root from the two libraries"
      contains: "gsd_read_pin"
    - path: ".github/workflows/ci.yml"
      provides: "The Lint job's GSD fetch step, which takes the pin and the package from gsd.sh and the tarball name from npm"
      contains: "source scripts/lib/gsd.sh"
    - path: "scripts/governance/check-pr.sh"
      provides: "The governed-file rule, whose never-exempt entry for the GSD pin reads the pin file path from gsd.sh"
      contains: "\"$GSD_PIN_FILE\")"
    - path: "scripts/governance/deny-claude-md-managed-edit.sh"
      provides: "The CLAUDE.md hook, whose deny reason takes the regeneration command from gsd.sh"
      contains: "gsd_tools_command"
    - path: "scripts/governance/ask-governed-edit.sh"
      provides: "The edit hook, which takes the main worktree root from main-checkout.sh and asks when it cannot"
      contains: "main_checkout_root"
    - path: ".planning/todos/completed/2026-12-20-share-gsd-installation-facts-and-the-main-checkout-root-in-o.md"
      provides: "The closed todo with its Outcome"
      contains: "## Outcome"
  key_links:
    - from: "scripts/lint/claude-md.sh"
      to: "scripts/lib/gsd.sh"
      via: "a guarded source from beside the script's own directory, in the top-level load loop next to the two libraries it already loads"
      pattern: "gsd\\.sh"
    - from: "scripts/lint/claude-md.sh"
      to: "scripts/lib/main-checkout.sh"
      via: "the same guarded load; claude_md_find_gsd calls main_checkout_root"
      pattern: "main-checkout\\.sh"
    - from: "scripts/doctor.sh"
      to: "scripts/lib/gsd.sh"
      via: "a guarded top-level source from SCRIPT_DIR/lib, never from DOCTOR_ROOT; check_gsd calls gsd_read_pin and gsd_install_command"
      pattern: "gsd\\.sh"
    - from: "scripts/doctor.sh"
      to: "scripts/lib/main-checkout.sh"
      via: "the same guarded load; check_claude_plugins calls main_checkout_root"
      pattern: "main-checkout\\.sh"
    - from: ".github/workflows/ci.yml"
      to: "scripts/lib/gsd.sh"
      via: "the step `Fetch the pinned GSD for the claude-md check` sources it after the checkout and reads the pin with gsd_read_pin and the package from GSD_PACKAGE"
      pattern: "source scripts/lib/gsd\\.sh"
    - from: "scripts/governance/check-pr.sh"
      to: "scripts/lib/gsd.sh"
      via: "a second source next to governed-paths.sh; the never_exempt_reason arm of the GSD pin is the quoted GSD_PIN_FILE"
      pattern: "lib/gsd\\.sh"
    - from: "scripts/governance/ask-governed-edit.sh"
      to: "scripts/lib/main-checkout.sh"
      via: "a third source in the load condition that answers LOAD_FAILURE_ASK; MAIN_ROOT comes from main_checkout_root"
      pattern: "main-checkout\\.sh"
    - from: "scripts/governance/deny-claude-md-managed-edit.sh"
      to: "scripts/lib/gsd.sh"
      via: "loaded next to claude-md-sections.sh, only for a file named CLAUDE.md, with the same ask on failure"
      pattern: "gsd\\.sh"
---

<objective>
Share the GSD installation facts and the lookup of the main checkout's root, so each is written once (ADR-0029,
question 2; audit finding T-46 of the todo).

Today the pin file of GSD, the shape of a valid pin, the package name, the path of the GSD tools and the install command
are written in `scripts/lint/claude-md.sh` and again in `scripts/doctor.sh`; the pin file, the pin shape and the package
once more in the GSD fetch step of the Lint job in `.github/workflows/ci.yml`; the tools path in the deny reason of
`scripts/governance/deny-claude-md-managed-edit.sh`; and the pin file in the never-exempt list of
`scripts/governance/check-pr.sh`. The lookup of the main checkout's root (git's common directory without its `/.git`) is
written three times: in `scripts/lint/claude-md.sh:76-95`, `scripts/doctor.sh:820-825` and
`scripts/governance/ask-governed-edit.sh:185-189`. The copies of the pin rule even differ: doctor reads the first line of
the pin and drops white space, while the claude-md step and the fetch step require the whole file to be one plain
version.

When the work is done, `scripts/lib/gsd.sh` owns the GSD installation facts and `scripts/lib/main-checkout.sh` owns the
lookup. The scripts and the fetch step source them, every existing shell test passes unchanged, new cases prove that a
missing library is never skipped silently and that the constants reach no child process, every copy that stays outside
the library has a stated reason, and `mise x -- scripts/lint.sh` passes.

Purpose: a change of the GSD package, its install command, its tools path or the pin rule becomes one edit, and doctor
can no longer accept a pin that the claude-md step and CI reject.

Output: two new libraries; four scripts, the governance gate and the CI fetch step that use them; their shell tests with
new cases; `docs/tooling.md` pointing at the commands the scripts print; and the todo closed with an Outcome.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@.planning/todos/pending/2026-12-20-share-gsd-installation-facts-and-the-main-checkout-root-in-o.md
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@.claude/skills/verify-before-commit/SKILL.md
@scripts/lib/claude-files.sh
@scripts/lint/claude-md.sh

Measured at HEAD 7428d255 of the branch `gsd/phase-4-script-cohesion` (quick batch 261223-cbb). The CI fetch step, the
`check-pr.sh` change, the leak probe and the bash forms of planning decisions 5, 6 and 11 were built at planning on
scratch copies: actionlint with shellcheck found nothing in the new step, the step ran with a fake npm under /bin/bash
3.2 and Homebrew bash 5.3, `test-check-pr.sh` passed 178 of 178 with the new `check-pr.sh`, and a changed
`GSD_PIN_FILE` failed its GSD pin cases.
</context>

<planning_decisions>
1. **Two libraries, not one.** The item asks for one `scripts/lib/gsd.sh` that holds both the GSD facts and the main
   checkout's root. The lookup of the root is a git fact, and two of its three users need it for things that are not
   GSD: the claude-plugins check of doctor matches Claude Code's install records, and the edit hook guards the main
   worktree. A file named `gsd.sh` that also held the lookup would fail questions 1 and 4 of ADR-0029, and the edit hook
   would load GSD facts it never uses. So `scripts/lib/gsd.sh` holds the GSD installation facts (the name that unit E13
   of the work plan expects), and `scripts/lib/main-checkout.sh` holds `main_checkout_root`. The Working Rule "Simplest
   first" keeps such a split, because it gives each file one purpose. The plan checker agreed.
2. **lint.sh needs no change.** The todo's line numbers for `scripts/lint.sh` predate quick task 261222-n01, which moved
   the claude-md step into `scripts/lint/claude-md.sh`. `scripts/lint.sh` now holds none of the facts. It runs the
   step, and the step sources the libraries. The item's end state ("each fact is written once") holds without an edit
   of `scripts/lint.sh`, so the plan leaves it alone.
3. **Scope of "written once", and every copy that stays.** Every script and workflow step that finds, verifies,
   installs, fetches or runs the GSD installation, names its pin file, or finds the main checkout's root takes the fact
   from its library: `scripts/lint/claude-md.sh`, `scripts/doctor.sh`, `scripts/governance/ask-governed-edit.sh`,
   `scripts/governance/deny-claude-md-managed-edit.sh` (its deny reason prints the command that runs the GSD tools),
   `scripts/governance/check-pr.sh` (decision 12) and the GSD fetch step of `.github/workflows/ci.yml` (decision 11).
   The copies that stay, measured with `git grep` at 7428d255 outside `.planning/`, each for a reason:
   - Configuration that a tool other than bash reads, which cannot source a bash library: `lefthook.yml:24` lists the
     pin file among the files that the pre-commit formatter takes, by name because it has no extension;
     `build-logic/src/main/kotlin/courses.root.gradle.kts:200` lists it in the Spotless `misc` target for the same
     reason (Kotlin DSL, and `build-logic/**` belongs to lane E2); `renovate.json5:82-85` is the custom manager, which
     must name the pin file and the package for Renovate itself, and lines 380 and 383 are the Renovate rule of that
     package and its pull request text (sibling 261223-cbg edits the file in this batch).
   - `docs/tooling.md`, the reference page for people that ADR-0048 defines (which tools exist, where each is pinned,
     what each check does). Where a program prints a command at the moment a person needs it, the page now sends the
     person to that program instead of copying the command (Task 3 step 6): the installation cell of the GSD row of the
     tool table (line 66) names the command that the `gsd` step of doctor prints, as setup step 9 already does, and the
     claude-md paragraph (lines 374 and 378-379) names the regeneration command and the install command that the step
     prints and the GSD package of the pin, without writing them out. What stays, each for a reason: the pin file path
     where the page says where GSD is pinned and which file the checks and Renovate read (lines 27, 66, 377, 394,
     552-569), which is the "where each is pinned" reference that ADR-0048 gives the page; the npm package and the
     branch name in the GSD updates section (lines 555 and 558), which describe what Renovate reads and the pull request
     a person sees; doctor's message quoted at line 566; and the capability install and update commands at lines
     630-634, which a person types once per clone and once per worktree and which no program prints in a worktree
     (doctor skips its `gsd-capabilities` check there, because a worktree has no GSD installation), so the person needs
     the literal command on the page.
   - Agent instructions: the skills `update-dependencies`, `orchestrate-gsd`, `add-project-skill` and
     `write-codebase-map`, and the hand-written rule on generated sections in `.claude/CLAUDE.md` (line 541), which
     ADR-0048 makes the home of agent procedures and frequent agent rules. Each states its own procedure, which ADR-0029
     lets a project skill and the hand-written part of `.claude/CLAUDE.md` own, and the agent runs the command at the
     step that needs it; an instruction text cannot take a value from a bash library.
   - Records: the ADRs 0004, 0028, 0041 and 0045 state the facts of the decisions they record, and ADR-0041 owns the
     rule that the GSD pin never takes the Renovate exemption, which `check-pr.sh` implements. The upstream records under
     `docs/upstream/` describe reproductions as they were run.
   - Tests: the shell tests (`scripts/test-*.sh`, `scripts/*/test-*.sh`) and `scripts/lint/harness.sh` keep their
     literal expectations, because a test states the output it expects.
   - In the fetch step, the `.claude` target and the `package/gsd-core` member of the `tar` calls and the `VERSION` file
     are the layout of the npm tarball and of the GSD installer, which the step imitates and `scripts/test-lint.sh`
     asserts; doctor's manifest check owns the installed layout (`GSD_DIRECTORIES`).
4. **One pin rule.** `gsd_read_pin` reads the whole pin file the way the claude-md step does today, so a valid pin is a
   file whose content, apart from trailing newlines, is one plain version. That shape is the only one from which a
   command or a package spec is built, and the Renovate custom manager writes it. Doctor becomes as strict as the
   claude-md step and the fetch step: a pin of two lines, or with white space around the version, now fails doctor too.
   CI already fails on such a pin. The function prints the pin and exits 0. It exits 1 when the file is missing, 2 when
   it cannot be read and 3 for any other content. It never prints the content, because a pin file can hold anything a
   file can.
5. **Constants are read-only and never exported.** `GSD_PIN_FILE`, `GSD_PACKAGE` and `GSD_TOOLS` keep the names that
   `scripts/lint/claude-md.sh` uses today. Each is declared with `readonly` and then has its export attribute cleared
   with `export -n` on the next line. The reason is real: bash keeps the export attribute of a variable that came from
   the environment through a later assignment, so without `export -n` a GSD_TOOLS that the caller exported (GSD's own
   workflows use a shell variable of that name) would reach a child with the library's value; checked at planning under
   /bin/bash 3.2. The form `declare -r +x` is not used, because a library sourced inside a function would then make a
   local variable that vanishes when the function returns, also checked. `scripts/lib/claude-files.sh` exports its
   constants only so that shellcheck accepts them; here each constant is read by a function of the library itself,
   which satisfies shellcheck. The header of `gsd.sh` says why the constants are not exported.
6. **How a library is loaded.** Each consumer loads a library from beside its own directory, never from the tree it
   checks (`LINT_ROOT`, `DOCTOR_ROOT`, the edited file). The claude-md step and doctor test the file first and then
   source it, as `scripts/lint/claude-md.sh:27-43` does today, because bash 3.2 under `set -e` ends the script inside a
   failed `source` before the script's own message. A load failure prints `<prefix>: cannot load scripts/lib/<name>`
   and exits 1: the prefix is `lint` in the claude-md step, as today, and `doctor.sh` in doctor. The guarded load is
   written once in each script as a top-level `for` loop over the library names, never as a function: `claude-files.sh`
   and `claude-md-sections.sh` declare their constants with `declare`, which inside a function would make locals. The
   hooks keep failing closed: the edit hook adds the library to its existing load condition, which answers
   `LOAD_FAILURE_ASK`, and the CLAUDE.md hook loads `gsd.sh` where it loads `claude-md-sections.sh`, with the same kind
   of ask. The governance gate and the fetch step load `gsd.sh` with a plain `source` (decisions 11 and 12).
7. **Owners of the rules this plan touches.** `scripts/lib/gsd.sh` owns the pin file, the pin shape, the package, the
   tools path, the install command and the command line that runs the tools. `scripts/lib/main-checkout.sh` owns the
   main-checkout lookup. `GIT_MIN_VERSION` in `scripts/doctor.sh` owns the minimum git version (its comment now names
   the library for the `rev-parse` call). `LOAD_FAILURE_ASK` of the edit hook and the ask of the CLAUDE.md hook own
   their load-failure answers. ADR-0041 owns the rule that the GSD pin is never exempt, and `never_exempt_reason` of
   `check-pr.sh` implements it. The Build Rules of `.claude/CLAUDE.md` own the isolation rule of the shell tests.
   Neither new library lists the scripts that read it, because a list of users in the owner is a link back (ADR-0029,
   question 3). The existing libraries `scripts/lib/claude-files.sh` and `scripts/lib/claude-md-sections.sh` do list
   theirs. That is an ADR-0029 finding outside this item's files: the executor reports it in the SUMMARY and does not
   edit those files.
8. **Behaviour proof.** The existing cases are the regression proof: the linked-worktree case of the claude-md step,
   the linked-worktree case of the claude-plugins check, the main-checkout and not-a-repository cases of the edit hook,
   the four GSD pin cases of `test-check-pr.sh`, and every pin, identity and fix-line case. New cases cover what the
   change adds or makes stricter: a missing library for each consumer that can report it, the two-line pin in doctor,
   the environment of the GSD tools that doctor starts, and two messages that now come from a library and had no
   assertion (the create line of the claude-md step and the fix line of the capability list in doctor). Executed
   mutations show that the GSD pin cases of the gate and the leak probe would catch a regression.
9. **Worktree and records.** `$T` below is `.claude/gsd-core/bin/gsd-tools.cjs` of the checkout when it exists, else
   the same path under the main checkout, read from the `gitdir:` line of the worktree's `.git` file. Run each git
   command on its own, never in a loop, an `&&` chain or a redirect. Stage the todo move with plain `git add`, because
   the GSD commit helper drops deletions (UP-0033). Do not edit `.planning/STATE.md`: the coordinator of quick batch
   261223-cbb owns it. Every changed script and `.github/workflows/ci.yml` are governed paths, so edit them only with
   the Edit and Write tools, never with a shell write, and never run `spotlessApply` on them; when `spotlessCheck` or
   the pre-commit hook reports a format difference, apply it with the Edit tool. The pull request then needs the
   `governance-approved` label, which the orchestrator handles.
10. **Which bash runs the tests.** Run every shell test with `/bin/bash` (bash 3.2). The tests start their children
    with `command -v bash`, and Homebrew bash 5.3 crashes two cases of `scripts/test-lint.sh` (todo of 2026-12-22). So
    the precondition of Task 1 checks that `command -v bash` under `mise x` is `/bin/bash`.
11. **The GSD fetch step of the Lint job (checker finding, orchestrator decision 1).** The step `Fetch the pinned GSD for
    the claude-md check` runs after the checkout from the repository root, so it sources `scripts/lib/gsd.sh` with a
    plain `source` under its `set -euo pipefail`: a missing library stops the step with bash's error and fails the Lint
    job. It reads the pin with `gsd_read_pin` and, when that fails, prints that the pin file (named through
    `GSD_PIN_FILE`) must hold one plain version, without echoing the content as the old line did, and exits 1. It packs
    `${GSD_PACKAGE}@${pin}` with `npm pack --ignore-scripts` and takes the tarball's file name from npm's standard
    output, which npm documents as the file name it writes (`docs/content/commands/npm-pack.md` of the npm that mise
    installs), so the npm form of the package name is not copied either. The `tar` lines stay. The run block keeps no
    blank line, because `workflow_step` of `scripts/test-lint.sh` stops at one. The fetch-step assertions of
    `scripts/test-lint.sh` change with it (Task 2). The pull request of the batch runs the new step in its Lint job.
    Sibling 261223-cbd changes comment lines of the `dependency-review` job in the same file and gates its own diff
    against the base, so this item runs after it (`depends_on`).
12. **The never-exempt entry of the governance gate (checker finding, orchestrator decision 2).** `check-pr.sh` already
    sources `governed-paths.sh` from its own directory with a plain `source` under `set -euo pipefail`. It sources
    `../lib/gsd.sh` the same way, next to that line, and the `never_exempt_reason` arm of the GSD pin matches the quoted
    expansion of `GSD_PIN_FILE`, which bash compares literally, so the comment above the function ("compared byte for
    byte as whole paths") stays true. A missing library ends the gate with exit 1 and bash's message, so the gate fails
    closed. Sibling 261223-cbf restructures `check-pr.sh` and keeps both the `source` line and `never_exempt_reason`
    with its case arms, so this item runs after it and edits the file as 261223-cbf leaves it, found by those two
    places and not by line numbers.
13. **The comment of `governance/governed-paths.txt` (orchestrator decision 4).** The comment above the entry
    `scripts/lib/**` names each shared library and the scripts that load them. Lane E2 owns that file in this batch, so
    this item does not edit it. The SUMMARY records the follow-up for the deferred item 4 of work plan unit D4 (Task 3
    step 11).
</planning_decisions>

<detector_outcomes>
- API coverage (`workflow.api_coverage_gate` true): the detector `.claude/gsd-core/bin/lib/api-coverage.cjs`, run over
  this plan, returned `detected: false` (no signals). The item integrates no external API, so no `COVERAGE.md` is
  written.
- Assumption delta (active contribution): `query assumption-delta scan 261223-cbc --json` returned
  `skipped: true, reason: phase_unresolved`, because a quick item has no ROADMAP section. The checkpoint does not
  fire, and no decision is recorded.
- Schema push gate (active contribution): no Payload, Prisma, Drizzle, Supabase or TypeORM file is in scope, so it is
  skipped.
- Security (`workflow.security_enforcement` true, ASVS level 1, block on `high`): see the `<threat_model>` below. Its one
  high threat is mitigated by the gates of Task 2.
</detector_outcomes>

<tasks>

<task type="tracer">
  <name>Task 1: End-to-end "the claude-md step reads the GSD facts and the main checkout's root from scripts/lib": create both libraries, rewire scripts/lint/claude-md.sh, extend its test</name>
  <files>scripts/lib/gsd.sh, scripts/lib/main-checkout.sh, scripts/lint/claude-md.sh, scripts/lint/test-claude-md.sh</files>
  <precondition>`mise x -- sh -c 'command -v bash'` prints `/bin/bash`, and `mise x -- scripts/lint.sh claude-md` passes on the base of the item (from a worktree it uses the GSD of the main checkout).</precondition>
  <read_first>
    - scripts/lint/claude-md.sh (whole, 233 lines at 7428d255: the library loads at 24-43, the constants at 45-49, claude_md_read_inputs at 58-74, claude_md_find_gsd at 76-95, claude_md_verify_gsd at 97-112, the hint at 211)
    - scripts/lib/claude-files.sh (the header form of a library: SPDX line, shellcheck shell directive, purpose, "Source this file")
    - scripts/lint/test-claude-md.sh (the missing-file case near line 300, the empty-program and no-library sandboxes at 150-180, the worktree case at 304-320, the hint assertions at 71-74)
    - scripts/lint/harness.sh (make_env, run_lint, assert_out; the tools linked into SYSBIN at line 27)
    - the planning_decisions block of this plan, decisions 1 and 3 to 7
  </read_first>
  <action>
1. With the Write tool, create `scripts/lib/gsd.sh`. It is a sourced library in the form of `scripts/lib/claude-files.sh`:
   first the SPDX line, then the shellcheck shell directive for bash, then a header that states its one purpose (the
   facts that find, verify, install, fetch and run the GSD installation) and why the constants are read-only and never
   exported (planning decision 5). It does not list the scripts that read it (planning decision 7). It holds:
   - the three constants `GSD_PIN_FILE`, `GSD_PACKAGE` and `GSD_TOOLS`, moved from `scripts/lint/claude-md.sh:47-49`
     with the values they have there. Each is declared with `readonly` and followed by `export -n` of the same name
     (planning decision 5), each with a one-line comment (the pin file relative to a checkout root, which Renovate's
     custom manager updates; the npm package that runtime-identity reports and that the install fetches; the GSD tools
     relative to the checkout root they are installed in);
   - `gsd_read_pin <checkout root>`, with the contract of planning decision 4. It tests that the file exists (exit 1)
     and that it is readable (exit 2), reads the whole file with the builtin form that drops trailing newlines, and
     checks it against the pin pattern that `scripts/lint/claude-md.sh:70` uses today (exit 3 otherwise). On success it
     prints the pin. Its comment says why the shape is strict: a command or a package spec is built from it, and the
     Renovate custom manager writes exactly that shape;
   - `gsd_install_command <pin>`, which prints the install command that `scripts/lint/claude-md.sh:91` prints today,
     built from `GSD_PACKAGE` and the pin;
   - `gsd_tools_command <argument>...`, which prints, for a message, `node` and `GSD_TOOLS` followed by the arguments
     separated by single spaces.
   Use bash 3.2 only (no namerefs, no associative arrays) and no external program except what a function needs. The
   file keeps no other state.
2. With the Write tool, create `scripts/lib/main-checkout.sh` in the same form. Its header states its one purpose:
   finding the root of the main checkout (the main worktree) of a repository. It holds `main_checkout_root
   <directory>`. The function asks git, run in that directory, for the repository's common git directory in absolute
   form, as `scripts/lint/claude-md.sh:82` does today. When that directory's last component is `.git`, it prints the
   parent directory, which is the main checkout's root for the main checkout and for every linked worktree. Otherwise it
   prints nothing and exits 0, because a bare repository or a separate git directory has no main checkout. When git
   fails, the function fails and leaves git's message on standard error, so a caller can show it or drop it. Its
   comment names the git release the absolute path form needs (2.31) and says that `GIT_MIN_VERSION` of
   `scripts/doctor.sh` covers it.
3. With the Edit tool, change `scripts/lint/claude-md.sh`:
   - load the four libraries (`claude-md-sections.sh`, `claude-files.sh`, `gsd.sh`, `main-checkout.sh`) from
     `$SCRIPT_DIR/../lib/` with one guarded load written once as a top-level loop, not a function (planning decision 6).
     Keep the message text `lint: cannot load scripts/lib/<name>` and the comment on why the file is tested before
     `source`, and say in the comment why the loop is not a function;
   - delete the three constants at lines 45-49, which now come from `gsd.sh`, but keep `CLAUDE_MD_SKILL_DIRS`;
   - `claude_md_read_inputs`: read the pin with `gsd_read_pin "$PWD"`. Exit status 1 prints the missing-file message
     of today, and any other failure prints the plain-version message of today. Both still name `$GSD_PIN_FILE`. The
     create line for a missing `$CLAUDE_MD` prints `gsd_tools_command generate-claude-md`;
   - `claude_md_find_gsd`: when the checkout has no tools, take the root from `main_checkout_root "$PWD"`, with standard
     error dropped and a failure treated as no root, and use the tools there when that root is not empty and holds
     them. Keep the notice and both failure lines, and print the install line with `gsd_install_command "$pin"`;
   - `claude_md_verify_gsd`: compare with `$GSD_PACKAGE`, and print the reinstall line with `gsd_install_command
     "$pin"`;
   - the hint of `claude_md_compare` prints the command from `gsd_tools_command generate-claude-md`;
   - the header (lines 11-13): say that the step proves the installation is the package at the pinned version, both
     named in `scripts/lib/gsd.sh`, instead of writing the package and the pin file out. Each fact then stays written
     once, in prose too.
   Every message the step prints stays byte for byte as it is today.
4. With the Edit tool, extend `scripts/lint/test-claude-md.sh`:
   - the empty-program sandbox (lines 150-167) also copies `scripts/lib/gsd.sh` and `scripts/lib/main-checkout.sh`, so
     the case still fails on the empty splitter and not on a missing library;
   - two new cases in the form of the no-library case (lines 169-180), one for each new library. Each copies
     `scripts/lint.sh`, `scripts/lint/` and every library under `scripts/lib/` except the one under test, runs the
     claude-md step through `run_lint`, and asserts exit 1 and the output line `lint: cannot load scripts/lib/<name>`;
   - in the missing-`.claude/CLAUDE.md` case, assert that the output names the regeneration command, with the regex of
     the hint assertion at lines 73-74.
   Every case goes through the harness's `run_lint`, so it keeps the env -i allowlist of the Build Rules.
5. Run `mise x -- /bin/bash scripts/lint/test-claude-md.sh` and fix every failure at its cause. Then run
   `mise x -- shfmt -d scripts/lib/gsd.sh scripts/lib/main-checkout.sh scripts/lint/claude-md.sh scripts/lint/test-claude-md.sh`
   and apply the formatting it shows with the Edit tool. Stage the two new libraries and the two changed files with
   `git add`, each git command on its own, because the lint steps read tracked files only. Then run the verify block.
   Commit: `refactor(quick-261223-cbc): read the GSD facts and the main checkout root from scripts/lib in the claude-md
   step`. The pre-commit hook runs on the staged files. Never bypass it.
  </action>
  <verify>
    <automated>set -o pipefail; L=$(mktemp -d) || exit 1
mise x -- /bin/bash scripts/lint/test-claude-md.sh </dev/null >"$L/claude-md.log" 2>&1 || { grep -A6 '^FAIL - ' "$L/claude-md.log"; exit 1; } # exit status [HEAD=0 EXPECT==0 @7428d255 GUARD MUTATION: make main_checkout_root print nothing, and the linked-worktree case fails]
test "$(grep -c '^ok   - ' "$L/claude-md.log")" -gt 119 || exit 1 # passing assertions [HEAD=119 EXPECT>119 @7428d255]
test "$(grep -c 'cannot load scripts/lib/gsd' "$L/claude-md.log")" -ge 1 || exit 1 # the missing gsd.sh case [HEAD=0 EXPECT>=1 @7428d255]
test "$(grep -c 'cannot load scripts/lib/main-checkout' "$L/claude-md.log")" -ge 1 || exit 1 # the missing main-checkout.sh case [HEAD=0 EXPECT>=1 @7428d255]
mise x -- scripts/lint.sh claude-md shellcheck </dev/null >"$L/lint.log" 2>&1 || { cat "$L/lint.log"; exit 1; } # exit status [HEAD=0 EXPECT==0 @7428d255 GUARD MUTATION: a shellcheck finding in scripts/lib/gsd.sh, or a section that the claude-md step regenerates differently]
test "$(grep -c -F -e '@opengsd/gsd-core' -e '--claude --local' -e 'governance/gsd-version' -e '.claude/gsd-core/bin/gsd-tools.cjs' -e 'git-common-dir' scripts/lint/claude-md.sh)" -eq 0 || exit 1 # lines of claude-md.sh that write a GSD fact or the git lookup, comments included [HEAD=7 EXPECT==0 @7428d255]
test "$(grep -c -F '[0-9]+\.[0-9]+\.[0-9]+$' scripts/lint/claude-md.sh)" -eq 0 || exit 1 # the pin pattern in claude-md.sh [HEAD=1 EXPECT==0 @7428d255]
test "$(grep -c -F -e '@opengsd/gsd-core' -e '--claude --local' -e 'governance/gsd-version' -e '.claude/gsd-core/bin/gsd-tools.cjs' scripts/lib/gsd.sh)" -ge 4 || exit 1 # the four GSD facts in gsd.sh [HEAD=error:2 EXPECT>=4 @7428d255]
test "$(grep -c -F 'git-common-dir' scripts/lib/main-checkout.sh)" -ge 1 || exit 1 # the git lookup in main-checkout.sh [HEAD=error:2 EXPECT>=1 @7428d255]
test "$(env -i PROBE=1 GSD_TOOLS=leak GSD_PACKAGE=leak GSD_PIN_FILE=leak /bin/bash -c 'source scripts/lib/gsd.sh && exec /usr/bin/env' | grep -c -e '^GSD_' -e '^PROBE=')" -eq 1 || exit 1 # variables a child sees after the library ran over exported GSD ones: PROBE only, which also proves the library loaded [HEAD=0 EXPECT==1 @7428d255]
M=$(mktemp -d) && grep -v '^export -n ' scripts/lib/gsd.sh >"$M/gsd.sh" || exit 1
test "$(env -i PROBE=1 GSD_TOOLS=leak GSD_PACKAGE=leak GSD_PIN_FILE=leak /bin/bash -c "source '$M/gsd.sh' && exec /usr/bin/env" | grep -c -e '^GSD_' -e '^PROBE=')" -ge 2 || exit 1 # the same probe over a copy without the export -n lines [HEAD=0 EXPECT>=2 @7428d255 GUARD MUTATION: export -n removed, and the constants reach the child next to PROBE]
tail -n 1 "$L/claude-md.log"</automated>
  </verify>
  <done>Both libraries exist and pass shellcheck, and the constants of `gsd.sh` reach no child even when the caller
  exported them. The claude-md step sources the libraries in a top-level loop and holds no GSD fact and no git lookup of
  its own. Every existing case of `scripts/lint/test-claude-md.sh` passes unchanged, the new cases pass, the claude-md
  step passes on the real tree, and the task is committed.</done>
</task>

<task type="auto">
  <name>Task 2: doctor, the Lint job's GSD fetch step and the governance gate take the GSD facts from gsd.sh, and doctor takes the main checkout's root from main-checkout.sh</name>
  <files>scripts/doctor.sh, scripts/test-doctor.sh, .github/workflows/ci.yml, scripts/test-lint.sh, scripts/governance/check-pr.sh</files>
  <precondition>Task 1 is committed, and `scripts/governance/check-branch-name.sh` and `scripts/ci/github-api-poll.sh` exist in the checkout, so the commits of 261223-cbf and 261223-cbd are in the branch (depends_on, planning decisions 11 and 12).</precondition>
  <read_first>
    - scripts/lib/gsd.sh and scripts/lib/main-checkout.sh (as Task 1 wrote them)
    - scripts/doctor.sh lines 1-40 (header, exit codes, SCRIPT_DIR and ROOT), 370-485 (check_gsd), 512-610 (check_gsd_capabilities), 756-858 (check_claude_plugins), 898-930 (GIT_MIN_VERSION and check_git)
    - scripts/test-doctor.sh lines 36-45 (make_env copies doctor.sh), 120-140 (the fake node), 205-240 (add_capability and write_capability_list), 249-256 (run_doctor and EXTRA_ENV), 460-505 (the capability fix lines and the case "capability list fails"), 676-730 (the pin cases), 1088-1095 (the linked-worktree case)
    - .github/workflows/ci.yml, the Lint job: the comment above the step `Fetch the pinned GSD for the claude-md check` and the step itself
    - scripts/test-lint.sh lines 20-32 (lint_job and workflow_step) and the fetch-step block that starts at the comment "The claude-md step needs the GSD of" (lines 108-130 at 7428d255)
    - scripts/governance/check-pr.sh as 261223-cbf left it: the `source` of `governed-paths.sh` near the top, and `never_exempt_reason` with the comment above it
    - the planning_decisions block of this plan, decisions 3 to 8, 11 and 12
  </read_first>
  <action>
1. With the Edit tool, change `scripts/doctor.sh`:
   - after `ROOT`, load `gsd.sh` and `main-checkout.sh` from `$SCRIPT_DIR/lib/`, never from `ROOT`, with one guarded
     load written once as a top-level loop (planning decision 6). A failure prints
     `doctor.sh: cannot load scripts/lib/<name>` to standard error and exits 1. The header's exit-code line says that 1
     also means a library could not be loaded;
   - `check_gsd`: the pin file path is `$ROOT/$GSD_PIN_FILE`. The pin comes from `gsd_read_pin "$ROOT"`, whose exit
     statuses 1, 2 and 3 map to today's three failures (missing, cannot be read, not one version), with the same text
     and fix lines. Every message that names the pin file takes the name from `$GSD_PIN_FILE`, so the printed text stays
     the same. `install_fix` comes from `gsd_install_command "$pinned"`. The comment at lines 391-392 keeps only the
     reason the message does not repeat the pin. Why the shape is strict now lives in `gsd.sh`;
   - `check_gsd_capabilities`: the tools path is `$ROOT/$GSD_TOOLS`, and the four fix commands (list, install, update,
     enable) are built with `gsd_tools_command` and the same arguments as today;
   - `check_claude_plugins`: the main checkout's candidate comes from `main_checkout_root "$ROOT"`, with standard error
     dropped, and is added only when the call succeeds and prints a root, resolved through `resolve_dir` as today;
   - the comment above `GIT_MIN_VERSION`: the git calls that need the version are `git worktree list --porcelain -z`
     (git 2.36) in `scripts/governance/ask-governed-edit.sh` and the absolute-path `rev-parse` (git 2.31) in
     `scripts/lib/main-checkout.sh`, which the hook, doctor and the claude-md step source.
   The doctor-only facts stay in doctor: the manifest path, `GSD_DIRECTORIES`, `GSD_UNLISTED_ALLOWED`, the capability
   source directory, and the Docker version pattern of line 260.
2. With the Edit tool, extend `scripts/test-doctor.sh`:
   - `make_env` copies `scripts/lib/gsd.sh` and `scripts/lib/main-checkout.sh` to `$dir/repo/scripts/lib/` next to the
     copy of doctor.sh;
   - a case next to the pin cases: a pin file of two lines whose first line is the installed version fails with the
     not-one-version line of the gsd check (planning decision 4). At the base, doctor read only the first line and
     passed;
   - two cases, one for each library: remove the library from the copy, run doctor, and assert exit 1 and the line
     `doctor.sh: cannot load scripts/lib/<name>`;
   - in the case "capability list fails", assert the fix line in the form of `INSTALL_FIX` at line 468;
   - the fake node appends the names of its exported variables that start with `GSD_` to `$FAKE_DIR/node-env` with the
     builtin `compgen -e`, so the file exists after every call and lists any such variable. A new case "the GSD
     constants of scripts/lib/gsd.sh do not reach the GSD tools that doctor starts" sets up the capability state of
     `add_capability`, runs doctor with `EXTRA_ENV` naming GSD_TOOLS, GSD_PACKAGE and GSD_PIN_FILE with the value
     `leak`, and asserts that `$FAKE_DIR/node-env` exists (node ran) and holds no line (planning decision 5, orchestrator
     decision 5).
   Every case goes through `run_doctor`, so it keeps the env -i allowlist of the Build Rules.
3. With the Edit tool, change the Lint job of `.github/workflows/ci.yml` as planning decision 11 says. In the step
   `Fetch the pinned GSD for the claude-md check`, after `set -euo pipefail`, source `scripts/lib/gsd.sh`; read the pin
   into `pin` with `gsd_read_pin` over the repository root inside an `if !`, whose body prints, to standard error, that
   `${GSD_PIN_FILE}` must hold one plain version, and exits 1; run `npm pack` with `--ignore-scripts` and
   `--pack-destination "${RUNNER_TEMP}"` on `"${GSD_PACKAGE}@${pin}"`, capture its standard output into a variable
   named `file`, and build `tarball` from `RUNNER_TEMP` and `file`; leave the two `tar` lines as they are. Keep the run block free of
   blank lines and of `${{ }}` expressions. In the comment above the step, say that the check regenerates
   `.claude/CLAUDE.md` with the pinned GSD release and that the step takes the pin and the package from
   `scripts/lib/gsd.sh`, as the check itself does, and that npm prints the name of the tarball it writes; keep the rest
   of the comment. Change nothing else in the file.
4. With the Edit tool, change the fetch-step block of `scripts/test-lint.sh`. Its comment says that the step takes the
   pin and the package from `scripts/lib/gsd.sh`. The assertions "the GSD fetch step reads the pin" and "the GSD fetch
   step accepts only a plain version" give way to three: "the GSD fetch step loads scripts/lib/gsd.sh" (exactly one
   line that is the `source` of the library at the indentation of the run block), "the GSD fetch step reads the pin
   through gsd_read_pin" (one line), and "the GSD fetch step names no pin file, pin pattern or package of its own" (no
   line holding the pin file path, the scope of the package, or a digit character class). The assertion "the GSD fetch
   step packs the pinned release without lifecycle scripts" keeps its name and counts the one line that assigns `file`
   from `npm pack --ignore-scripts` on `"${GSD_PACKAGE}@${pin}"`. The other fetch-step assertions stay, so the block
   has ten instead of nine.
5. With the Edit tool, change `scripts/governance/check-pr.sh` as 261223-cbf left it (planning decision 12): right after
   the `source` of `governed-paths.sh`, add a `source` of `../lib/gsd.sh` from the same directory expression, with its
   own shellcheck source directive and a one-line comment that the path of the GSD pin, which `never_exempt_reason`
   names, comes from the library of the GSD installation facts; in `never_exempt_reason`, the pattern of the GSD pin's
   arm becomes `"$GSD_PIN_FILE"`. Change nothing else in the file.
6. Run `mise x -- /bin/bash scripts/test-doctor.sh`, `mise x -- /bin/bash scripts/test-lint.sh` and `/bin/bash
   scripts/governance/test-check-pr.sh`, and fix every failure at its cause. Run `mise x -- shfmt -d` on the four
   shell files and apply what it shows with the Edit tool. Stage the five files with `git add`, each git command on its
   own, then run the verify block. Commit: `refactor(quick-261223-cbc): read the GSD facts from scripts/lib in doctor,
   the Lint job's GSD fetch and the governance gate`.
  </action>
  <verify>
    <automated>set -o pipefail; L=$(mktemp -d) || exit 1
mise x -- /bin/bash scripts/test-doctor.sh </dev/null >"$L/doctor.log" 2>&1 || { grep -A6 '^FAIL - ' "$L/doctor.log"; exit 1; } # exit status [HEAD=0 EXPECT==0 @7428d255 GUARD MUTATION: read only the first line of the pin again, and the two-line pin case fails]
test "$(grep -c '^ok   - ' "$L/doctor.log")" -gt 435 || exit 1 # passing assertions [HEAD=435 EXPECT>435 @7428d255]
test "$(grep -c 'cannot load scripts/lib/gsd' "$L/doctor.log")" -ge 1 || exit 1 # the missing gsd.sh case of doctor [HEAD=0 EXPECT>=1 @7428d255]
test "$(grep -c 'cannot load scripts/lib/main-checkout' "$L/doctor.log")" -ge 1 || exit 1 # the missing main-checkout.sh case of doctor [HEAD=0 EXPECT>=1 @7428d255]
test "$(grep -c '^ok   - the GSD constants of scripts/lib/gsd.sh do not reach' "$L/doctor.log")" -ge 1 || exit 1 # the leak case [HEAD=0 EXPECT>=1 @7428d255 GUARD MUTATION: export -n removed from gsd.sh, and node-env lists the three names]
mise x -- /bin/bash scripts/test-lint.sh </dev/null >"$L/test-lint.log" 2>&1 || { grep -A6 '^FAIL - ' "$L/test-lint.log"; exit 1; } # exit status [HEAD=0 EXPECT==0 @7428d255 GUARD MUTATION: the fetch step keeps a pin pattern of its own, and "the GSD fetch step names no pin file, pin pattern or package of its own" fails]
test "$(grep -c '^ok   - the GSD fetch step' "$L/test-lint.log")" -ge 10 || exit 1 # fetch-step assertions [HEAD=9 EXPECT>=10 @7428d255]
test "$(grep -c -F -e 'governance/gsd-version' -e '@opengsd/gsd-core' -e 'opengsd-gsd-core' .github/workflows/ci.yml)" -eq 0 || exit 1 # lines of ci.yml with the pin file, the package or its tarball name [HEAD=5 EXPECT==0 @7428d255]
test "$(grep -c -x -F '          source scripts/lib/gsd.sh' .github/workflows/ci.yml)" -eq 1 || exit 1 # the fetch step loads the library [HEAD=0 EXPECT==1 @7428d255]
/bin/bash scripts/governance/test-check-pr.sh </dev/null >"$L/check-pr.log" 2>&1 || { grep -A6 '^FAIL - ' "$L/check-pr.log"; exit 1; } # exit status [HEAD=0 EXPECT==0 @7428d255 GUARD MUTATION: GSD_PIN_FILE changed in the copied library below, and the copied test fails]
test "$(grep -c '^ok   - .*GSD pin' "$L/check-pr.log")" -ge 4 || exit 1 # the four GSD pin cases of the gate [HEAD=4 EXPECT>=4 @7428d255 GUARD MUTATION: GSD_PIN_FILE changed in the copied library below, and three of them fail]
test "$(grep -c -F 'governance/gsd-version' scripts/governance/check-pr.sh)" -eq 0 || exit 1 # the pin path written in the gate [HEAD=1 EXPECT==0 @7428d255]
test "$(grep -c -F '"$GSD_PIN_FILE")' scripts/governance/check-pr.sh)" -eq 1 || exit 1 # the arm of the GSD pin reads the library [HEAD=0 EXPECT==1 @7428d255]
M=$(mktemp -d) && mkdir -p "$M/scripts/governance" "$M/scripts/lib" "$M/governance" || exit 1
cp scripts/governance/check-pr.sh scripts/governance/governed-paths.sh scripts/governance/test-check-pr.sh "$M/scripts/governance/" && cp governance/governed-paths.txt "$M/governance/" || exit 1
sed 's|^readonly GSD_PIN_FILE=.*$|readonly GSD_PIN_FILE=governance/not-the-pin|' scripts/lib/gsd.sh >"$M/scripts/lib/gsd.sh" || exit 1
test "$(grep -c '^readonly GSD_PIN_FILE=governance/not-the-pin$' "$M/scripts/lib/gsd.sh")" -eq 1 || exit 1 # the mutation applied
! /bin/bash "$M/scripts/governance/test-check-pr.sh" >"$M/out" 2>&1 || exit 1 # the copied test over a wrong GSD_PIN_FILE [HEAD=error:1 EXPECT==error:1 @7428d255 GUARD MUTATION: GSD_PIN_FILE changed in the copied library]
grep -q '^FAIL - renovate bumping the GSD pin is told the pin is never exempt' "$M/out" || exit 1
mise x -- scripts/lint.sh actionlint zizmor shellcheck </dev/null >"$L/lint.log" 2>&1 || { cat "$L/lint.log"; exit 1; } # exit status [HEAD=0 EXPECT==0 @7428d255 GUARD MUTATION: an unquoted expansion in the fetch step, which actionlint reports through shellcheck]
test "$(grep -c -F -e '@opengsd/gsd-core' -e '--claude --local' -e 'governance/gsd-version' -e '.claude/gsd-core/bin/gsd-tools.cjs' -e 'git-common-dir' scripts/doctor.sh)" -eq 0 || exit 1 # lines of doctor.sh that write a GSD fact or the git lookup [HEAD=13 EXPECT==0 @7428d255]
test "$(grep -c -F '[0-9]+\.[0-9]+\.[0-9]+$' scripts/doctor.sh)" -eq 1 || exit 1 # only the Docker version check keeps its own pattern [HEAD=2 EXPECT==1 @7428d255]
tail -n 1 "$L/doctor.log" "$L/test-lint.log" "$L/check-pr.log"</automated>
  </verify>
  <done>Doctor, the Lint job's GSD fetch step and the governance gate take the GSD facts from `gsd.sh`, and doctor takes
  the main checkout's root from `main-checkout.sh`. Doctor accepts the same pins as the claude-md step and the fetch
  step, and the GSD constants do not reach the GSD tools that doctor starts. Every existing case of the three tests
  passes unchanged, the new cases and the rewritten fetch-step assertions pass, a wrong `GSD_PIN_FILE` fails the gate's
  GSD pin cases, actionlint, zizmor and shellcheck pass, and the task is committed.</done>
</task>

<task type="auto">
  <name>Task 3: Both governance hooks take their facts from scripts/lib, and docs/tooling.md points at the printed commands; review against ADR-0029, close the todo and run every gate</name>
  <files>scripts/governance/deny-claude-md-managed-edit.sh, scripts/governance/test-deny-claude-md-managed-edit.sh, scripts/governance/ask-governed-edit.sh, scripts/governance/test-ask-governed-edit.sh, docs/tooling.md, .planning/todos/completed/2026-12-20-share-gsd-installation-facts-and-the-main-checkout-root-in-o.md</files>
  <precondition>Tasks 1 and 2 are committed.</precondition>
  <read_first>
    - scripts/lib/gsd.sh and scripts/lib/main-checkout.sh (as Task 1 wrote them)
    - scripts/governance/deny-claude-md-managed-edit.sh lines 1-30 (header), 196-210 (the library load) and 270-285 (the deny reason)
    - scripts/governance/test-deny-claude-md-managed-edit.sh lines 184-195 (the reason that names the regeneration command) and 325-366 (copy_case and the copy sandboxes)
    - scripts/governance/ask-governed-edit.sh lines 36-56 (LOAD_FAILURE_ASK and the load condition) and 180-197 (the main-root lookup and the worktree list)
    - scripts/governance/test-ask-governed-edit.sh lines 110-120 (run_case and its allowlist), 158-170 (the main-checkout cases), 248-256 (the not-a-repository case), 280-291 (the lonely-hook case)
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md, section Confirmation
    - .planning/todos/completed/2026-12-20-make-gitignore-the-one-list-of-tracked-project-skills.md, section Outcome (the form)
    - governance/governed-paths.txt, the comment above the entry `scripts/lib/**` (read only)
    - docs/tooling.md lines 27-29 (setup step 9), 66 (the GSD row of the tool table), 372-380 (the claude-md paragraph), 552-569 (GSD updates) and 628-634 (the capability commands)
    - the planning_decisions block of this plan, decisions 3, 6, 7, 9 and 13
  </read_first>
  <action>
1. With the Edit tool, change `scripts/governance/deny-claude-md-managed-edit.sh`:
   - where it loads `claude-md-sections.sh`, only for a file named CLAUDE.md, also load `../lib/gsd.sh`. When either
     library cannot be loaded, the hook asks as it does today, and the reason names the library that failed. The later
     reasons that say the hook "could not use" the section library keep naming `scripts/lib/claude-md-sections.sh`;
   - the deny reason prints the regeneration command from `gsd_tools_command generate-claude-md` instead of the written
     out tools path;
   - the header (around lines 24-28) says the hook also sources `scripts/lib/gsd.sh` there, for the command it names.
2. With the Edit tool, extend `scripts/governance/test-deny-claude-md-managed-edit.sh`:
   - the empty-lib and empty-program sandboxes also get a copy of `scripts/lib/gsd.sh` in their `lib/`, so each case
     still fails on the defect it names;
   - a new sandbox with the hook and a real `claude-md-sections.sh` but no `gsd.sh`. Through `copy_case`, it asks and
     names `scripts/lib/gsd.sh` for an edit inside a section, and it gives no decision for a file not named CLAUDE.md;
   - the existing case "the reason names the regeneration command and the claude-md lint step" (lines 190-192) stays
     as it is and proves that the reason now comes from `gsd.sh`.
3. With the Edit tool, change `scripts/governance/ask-governed-edit.sh`:
   - add `"$SCRIPT_DIR/../lib/main-checkout.sh"` as a third `source` to the existing load condition, so a missing or
     broken library answers `LOAD_FAILURE_ASK` like the two shared scripts;
   - replace the lookup at lines 185-189, which runs git for the common directory and strips `/.git`, with
     `main_checkout_root "$SESSION_ROOT"` and its standard error captured into the same variable. When the call fails,
     the hook asks with today's reason, `git cannot read the repository at $SESSION_ROOT:` followed by git's message.
     `MAIN_ROOT` keeps its name and meaning, and nothing else in the hook changes.
4. With the Edit tool, add a case to `scripts/governance/test-ask-governed-edit.sh`, next to the lonely-hook case: a
   directory `governance/` that holds copies of `ask-governed-edit.sh`, `hook-common.sh` and `governed-paths.sh`, and no
   `lib/` beside it. The copied hook asks with the reason `could not load its shared scripts`. Start it with `env -i`
   and the allowlist that `run_case` uses (PATH, HOME, the git isolation pair, CLAUDE_PROJECT_DIR). The existing cases
   "a session started inside a worktree still guards the main checkout" and "a session root that is not a git
   repository asks" stay as they are and prove the lookup and its failure.
5. Run `mise x -- /bin/bash scripts/governance/test-deny-claude-md-managed-edit.sh` and `mise x -- /bin/bash
   scripts/governance/test-ask-governed-edit.sh`, and fix every failure at its cause. Run `mise x -- shfmt -d` on the
   four files and apply what it shows with the Edit tool. Stage the four files with `git add`, each git command on its
   own, and commit: `refactor(quick-261223-cbc): read the GSD facts and the main checkout root from scripts/lib in the
   governance hooks`.
6. With the Edit tool (the file is not governed, and the plan edits every file with the file tools), change
   `docs/tooling.md` as planning decision 3 says, so it sends a person to the commands that the programs print:
   - in the GSD row of the tool table (line 66), the installation cell starts with "The command that the `gsd` step of
     `scripts/doctor.sh` prints" in place of the written-out install command and keeps the rest of the cell (Renovate
     proposes new releases ... (AIDEV-07)); the cell of the pin file stays;
   - in the claude-md paragraph, the sentence on fixing a failure (line 374) tells the reader to run the regeneration
     command that the step prints on the committed file; the item on a missing or different installation (lines
     378-379) says that `runtime-identity` does not report the GSD package at the version of the pin, and that the
     message then names the install command of the pinned release.
   Change nothing else in the page. Prettier pads every row of the tool table to the widest cell, and the GSD cell is
   the widest at the base (186 characters, the next 146), so the padding of the whole table changes: stage the file
   with `git add`, and the formatter of the pre-commit hook (`scripts/format-staged.sh`) re-pads it on commit. Commit:
   `docs(quick-261223-cbc): point docs/tooling.md at the GSD commands that doctor and the claude-md step print`.
7. ADR-0029 review: ask the four questions of Confirmation about each artifact that this item created or changed, the
   two libraries, the five scripts, the fetch step of the Lint job, the six tests and `docs/tooling.md`, each as a
   whole. Record every answer for the SUMMARY, with the finding about the reader lists of the two existing libraries
   from planning decision 7.
8. Close the todo through GSD. Resolve `$T` as planning decision 9 says, then run
   `node "$T" todo complete 2026-12-20-share-gsd-installation-facts-and-the-main-checkout-root-in-o.md`. With the Edit
   tool, append a section `## Outcome` in the form of the completed todo named in read_first. The section says:
   - the item was done in quick task 261223-cbc (2026-12-23), in quick batch 261223-cbb, on the branch
     `gsd/phase-4-script-cohesion`;
   - `scripts/lib/gsd.sh` holds the GSD installation facts, and `scripts/lib/main-checkout.sh` holds the lookup of the
     main checkout's root;
   - `scripts/lint/claude-md.sh`, `scripts/doctor.sh`, `scripts/governance/ask-governed-edit.sh`,
     `scripts/governance/deny-claude-md-managed-edit.sh`, `scripts/governance/check-pr.sh` and the GSD fetch step of
     the Lint job source them;
   - `scripts/lint.sh` needed no change;
   - doctor now accepts only the pins that the claude-md step and CI accept;
   - `docs/tooling.md` sends a person to the commands that doctor and the claude-md step print;
   - every copy that stays, with its reason, as planning decision 3 lists them.
   Name the plan and summary directory
   `.planning/quick/261223-cbc-share-gsd-installation-facts-and-the-main-checkout-root-in-o/` in a code span. Do not
   edit `.planning/STATE.md`.
9. Stage the deletion of the pending todo and the new completed todo with plain `git add` on the two paths, each git
   command on its own (UP-0033). Commit: `docs(quick-261223-cbc): close the todo on the shared GSD facts and main
   checkout root`.
10. Run the verify block: the two hook tests, the gates of the page and the repository-wide gates, the full
    `mise x -- scripts/lint.sh` (its shell-tests-and-isolation step runs every shell test, the changed ones included,
    and Vale and typos read the page) and the Gradle tasks that read `scripts/`, the workflow and the page
    (`spotlessCheck` for shfmt and Prettier, `checkUpstreamRecords` for the marker scan). Fix every finding at its root,
    with no suppression, baseline or skipped step, and commit each fix. Qodana does not run, because no Kotlin or
    Gradle file changed.
11. In the SUMMARY: list the ADR-0029 answers of step 7, the measured gate values, the base and final counts of passing
    assertions of the six tests, and every copy that stays with its reason (planning decision 3). Add a follow-up for
    the deferred item 4 of work plan unit D4 (the rename of `scripts/governance/apply-github-settings.sh`, which edits
    `governance/governed-paths.txt` after lane E2 merges): it adds to the comment above the entry `scripts/lib/**` one
    line for each new library, `scripts/lib/gsd.sh` with the GSD installation facts and `scripts/lib/main-checkout.sh`
    with the lookup of the main checkout's root, and widens the comment's list of what loads the libraries to doctor,
    the governance gate and the Lint job's GSD fetch step (planning decision 13).
  </action>
  <verify>
    <automated>set -o pipefail; L=$(mktemp -d) || exit 1
mise x -- /bin/bash scripts/governance/test-deny-claude-md-managed-edit.sh </dev/null >"$L/deny.log" 2>&1 || { grep -A6 '^FAIL - ' "$L/deny.log"; exit 1; } # exit status [HEAD=0 EXPECT==0 @7428d255 GUARD MUTATION: source gsd.sh outside the guarded condition, and the sandbox without gsd.sh stops asking]
test "$(grep -c '^ok   - ' "$L/deny.log")" -gt 64 || exit 1 # passing assertions [HEAD=64 EXPECT>64 @7428d255]
mise x -- /bin/bash scripts/governance/test-ask-governed-edit.sh </dev/null >"$L/edit.log" 2>&1 || { grep -A6 '^FAIL - ' "$L/edit.log"; exit 1; } # exit status [HEAD=0 EXPECT==0 @7428d255 GUARD MUTATION: leave MAIN_ROOT empty, and "a session started inside a worktree still guards the main checkout" fails]
test "$(grep -c '^ok   - ' "$L/edit.log")" -gt 65 || exit 1 # passing assertions [HEAD=65 EXPECT>65 @7428d255]
test "$(grep -c -F '.claude/gsd-core/bin/gsd-tools.cjs' scripts/governance/deny-claude-md-managed-edit.sh)" -eq 0 || exit 1 # the tools path in the CLAUDE.md hook [HEAD=1 EXPECT==0 @7428d255]
test "$(grep -c -E 'COMMON_DIR|git-common-dir' scripts/governance/ask-governed-edit.sh)" -eq 0 || exit 1 # the edit hook's own git lookup [HEAD=4 EXPECT==0 @7428d255]
G=$(git grep -l -F -e '@opengsd/gsd-core' -e '--claude --local' -e 'governance/gsd-version' -e 'gsd-core/bin/gsd-tools.cjs' -e 'git-common-dir' -e 'opengsd-gsd-core' -- . ':!.planning' ':!docs' ':!.claude' ':!lefthook.yml' ':!renovate.json5' ':!build-logic' ':!scripts/test-*.sh' ':!scripts/*/test-*.sh' ':!scripts/lint/harness.sh' ':!scripts/lib/gsd.sh' ':!scripts/lib/main-checkout.sh'); rc=$?
test "$rc" -eq 1 || { printf '%s\n' "$G"; exit 1; } # git grep status over tracked files outside the libraries and the boundary of decision 3 that write a GSD fact or the git lookup; 1 means no file matched [HEAD=0 EXPECT==1 @7428d255]
G=$(git grep -l -F '[0-9]+\.[0-9]+\.[0-9]+$' -- . ':!.planning' ':!docs' ':!.claude' ':!lefthook.yml' ':!renovate.json5' ':!build-logic' ':!scripts/test-*.sh' ':!scripts/*/test-*.sh' ':!scripts/lint/harness.sh' ':!scripts/lib/gsd.sh'); rc=$?
test "$rc" -le 1 || exit 1 # git grep ran: 0 found files, 1 found none, anything else is an error
test "$(printf '%s\n' "$G" | grep -c -v -x -F -e scripts/doctor.sh -e '')" -eq 0 || { printf '%s\n' "$G"; exit 1; } # files other than doctor.sh, which keeps it for the Docker version, that hold a pin pattern [HEAD=2 EXPECT==0 @7428d255]
test "$(grep -c -F -e '--claude --local' -e 'gsd-tools.cjs generate-claude-md' -e 'report `@opengsd/gsd-core`' docs/tooling.md)" -eq 0 || exit 1 # lines of the page that copy the install command, the regeneration command or the package the check reports [HEAD=4 EXPECT==0 @7428d255]
test "$(awk -F'|' '$2 ~ /^ GSD +$/' docs/tooling.md | grep -c 'scripts/doctor.sh')" -eq 1 || exit 1 # the GSD row of the tool table names doctor's command [HEAD=0 EXPECT==1 @7428d255]
TODO=2026-12-20-share-gsd-installation-facts-and-the-main-checkout-root-in-o.md; C=.planning/todos/completed/$TODO
test -f "$C" || exit 1 # the completed todo [HEAD=absent EXPECT==present @7428d255]
test ! -e ".planning/todos/pending/$TODO" || exit 1 # the pending todo [HEAD=present EXPECT==absent @7428d255]
test "$(awk '/^## Outcome$/{p=1;next} /^## /{p=0} p' "$C" | grep -c -F '261223-cbc')" -ge 1 || exit 1 # an Outcome that names the quick task [HEAD=error:2 EXPECT>=1 @7428d255]
test "$(awk '/^## Outcome$/{p=1;next} /^## /{p=0} p' "$C" | grep -o -F -e 'lefthook.yml' -e 'courses.root.gradle.kts' -e 'renovate.json5' -e 'docs/tooling.md' | sort -u | wc -l | tr -d ' ')" -eq 4 || exit 1 # distinct copies that stay, named in the Outcome [HEAD=0 EXPECT==4 @7428d255]
test "$(grep -c -F 'share-gsd-installation-facts' .planning/STATE.md)" -ge 1 || exit 1 # STATE.md still lists the todo, because the coordinator owns that edit [HEAD=1 EXPECT>=1 @7428d255 GUARD MUTATION: the executor refreshed Pending Todos itself]
mise x -- scripts/lint.sh </dev/null >"$L/lint.log" 2>&1 || { cat "$L/lint.log"; exit 1; } # exit status [HEAD=0 EXPECT==0 @7428d255 GUARD MUTATION: a failing assertion in any changed shell test]
mise x -- ./gradlew spotlessCheck checkUpstreamRecords --console=plain </dev/null >"$L/gradle.log" 2>&1 || { tail -n 40 "$L/gradle.log"; exit 1; }
tail -n 1 "$L/deny.log" "$L/edit.log"
S=$(git status --porcelain -- scripts .github docs/tooling.md .planning/todos) || exit 1
test "$(printf '%s' "$S" | grep -c .)" -eq 0 || { printf '%s\n' "$S"; exit 1; } # uncommitted entries under the item's paths [HEAD=0 EXPECT==0 @7428d255 GUARD MUTATION: a fix of a gate finding left uncommitted]</automated>
  </verify>
  <done>Both governance hooks source their libraries and ask when they cannot load them or when git fails.
  `docs/tooling.md` sends a person to the commands that doctor and the claude-md step print. No tracked file outside
  the two libraries and the boundary of planning decision 3 writes a GSD fact or the git lookup. The
  ADR-0029 answers are recorded. The todo is completed with an Outcome that lists every copy that stays, STATE.md is
  untouched, and the full lint run, `spotlessCheck` and `checkUpstreamRecords` pass on the committed tree.</done>
</task>

</tasks>

<source_audit>
| Source item (batch item 261223-cbc, its todo, work plan unit D4 item 1, the plan checker's findings with the orchestrator's decisions, constraints) | Plan coverage |
|---|---|
| A new `scripts/lib/gsd.sh` holds where the GSD installation is found | Task 1 step 1 (pin file, pin shape, package, tools path, install and tools commands) |
| ... and where the main checkout's root is found | Task 1 step 2, in `scripts/lib/main-checkout.sh` (planning decision 1: the split gives each library one purpose; the checker agreed) |
| `scripts/lint.sh` sources it instead of deriving the facts | Planning decision 2: lint.sh no longer holds any of them; the claude-md step it runs sources both libraries (Task 1) |
| `scripts/lint/claude-md.sh` sources it | Task 1 step 3 and its gates |
| `scripts/doctor.sh` sources it | Task 2 step 1 and its gates |
| `scripts/governance/ask-governed-edit.sh` sources it | Task 3 step 3 and its gates |
| Each fact is written once | Planning decision 3 (scope and every copy that stays), the per-file gates of Tasks 1-3, the repository-wide `git grep` gates of Task 3; the CLAUDE.md hook joins (Task 3 step 1) |
| Checker finding (blocker), orchestrator decision 1: the GSD fetch step of `ci.yml` sources `gsd.sh`, `test-lint.sh` follows, `depends_on` 261223-cbd | Planning decision 11; Task 2 steps 3 and 4 and their gates; `depends_on: [261223-cbd, 261223-cbf]`, wave 2 |
| Checker finding (warning), orchestrator decision 2: `check-pr.sh` uses `GSD_PIN_FILE`, no longer excluded from the gate, `depends_on` 261223-cbf, edit described by the case entry | Planning decision 12; Task 2 step 5, the four GSD pin cases and the executed mutation; Task 3's `git grep` gate excludes no script |
| Checker finding (info), orchestrator decision 3: every remaining copy with its reason, in the plan and the Outcome | Planning decision 3; Task 3 step 8 and the Outcome gate; Task 3 step 11 |
| Checker finding (info), orchestrator decision 4: the comment of `governed-paths.txt`, recorded for D4 item 4 | Planning decision 13; Task 3 step 11 |
| Checker finding (info), orchestrator decision 5: clear the export attribute while keeping the constants read-only, and a case that proves it | Planning decision 5; Task 1 step 1 with the probe and its mutation; Task 2 step 2 (the doctor case) |
| Checker round 2: a scoped status gate ends Task 3; the skills get their own reason; `docs/tooling.md` points at the printed commands where that reads well for a person and keeps a literal only where a person needs it; wave 3; a parseable baseline notation | Task 3 verify (last two lines); planning decision 3 (agent instructions, the page); Task 3 step 6 and the two page gates; frontmatter `wave: 3`; the pin-pattern gate of Task 3 counts files other than doctor.sh |
| Todo Solution: the hook keeps a copy only if it cannot source more, then a test keeps it equal | The hook can source more and does (Task 3 step 3), so no copy and no equality test are needed |
| Their shell tests (env -i) pass | Tasks 1-3 verify, every case through the tests' own env -i runners (Build Rules) |
| `mise x -- scripts/lint.sh` passes | Task 3 verify, plus the claude-md, shellcheck, actionlint and zizmor steps in Tasks 1-2 |
| Todo Verification: `scripts/test-lint.sh`, `scripts/test-doctor.sh`, the hook test, `mise x -- scripts/lint.sh` | Task 2 runs `scripts/test-lint.sh` and `scripts/test-doctor.sh`, Task 3 the hook tests and the full lint run |
| ADR-0029 question 2 (the reason of the todo, audit T-46), the review questions on every touched artifact | Planning decisions 1, 3 and 7; Task 3 step 7 |
| Work plan D4: E13 later reads `scripts/lib/gsd.sh` | The GSD facts keep the file name `gsd.sh` |
| Constraint: stay off `governance/governed-paths.txt`, `.claude/settings.json`, `.gitignore`, `build-logic/**` (lane E2) | None of them changes; `scripts/lib/**` and `.github/**` are already governed; planning decision 13 |
| Constraint: governed files with the Edit and Write tools only | Planning decision 9; every step names the tool |
| Constraint: shell tests run with `/bin/bash` | Planning decision 10, the precondition of Task 1, every verify command |
| Constraint: the todo is closed through GSD with an Outcome, STATE.md untouched | Task 3 steps 8-9 and its gates |
| REQ AIDEV-06, AIDEV-07, AIDEV-08, TOOL-03 | The never-exempt GSD pin of the governance gate (AIDEV-06), the GSD pin and install integrity checks and the CI fetch (AIDEV-07), the governance hooks (AIDEV-08) and doctor (TOOL-03) keep their behaviour; the requirement texts do not change |
</source_audit>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| Claude Code tool input to the governance hooks | The file path and cwd of an edit are untrusted, and the hooks must fail closed |
| shared libraries on disk to the scripts that source them | A missing or broken library must make a hook ask and a check or gate fail, never let it go silent or allow |
| `governance/gsd-version` to the fix commands that doctor and the claude-md step print and to the package spec that CI fetches | The pin is repository content that Renovate writes. A maintainer copies the printed command and runs it, and CI downloads the package it names |
| pull request files to the governance gate | A Renovate bump of the GSD pin must never take the exemption, whatever the pull request holds |
| doctor to the GSD tools it starts | Doctor's environment reaches the node process of the GSD tools |

## STRIDE Threat Register

Security level: ASVS 1, block on `high`. The one high threat is mitigated.

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261223-cbc-01 | Elevation of privilege | edit hook without `scripts/lib/main-checkout.sh`, which would skip the main worktree root and let a governed edit pass silently | medium | mitigate | The library joins the hook's existing load condition, which answers `LOAD_FAILURE_ASK`. The Task 3 copy case proves the ask |
| T-261223-cbc-02 | Tampering | edit hook when git fails, which could treat the failure as "no main root" | medium | mitigate | `main_checkout_root` fails when git fails, and the hook asks with git's message. The not-a-repository case proves it |
| T-261223-cbc-03 | Tampering | a malformed pin flowing into a printed install command | medium | mitigate | `gsd_read_pin` accepts only one plain version before any command is built, and no message echoes the content. The garbage-pin, two-line and empty-pin cases of doctor and the claude-md step prove it |
| T-261223-cbc-04 | Information disclosure | the GSD constants passed on to the GSD tools that doctor starts, also when the caller exported a variable of the same name | low | mitigate | The constants are `readonly` and have their export attribute cleared with `export -n` (planning decision 5). The Task 1 probe with its mutation and the Task 2 doctor case prove it |
| T-261223-cbc-05 | Denial of service | CLAUDE.md hook without `scripts/lib/gsd.sh` | low | mitigate | The hook asks and names the library (onFailure stays block). The Task 3 sandbox case proves it |
| T-261223-cbc-06 | Tampering | an agent weakening a library that hooks, the gate and CI source | low | accept | `scripts/lib/**` is a governed path (ADR-0015): edits ask the author outside agent worktrees, a merge from a worktree asks through the merge hook, and a pull request that changes it needs the `governance-approved` label |
| T-261223-cbc-07 | Tampering | `.planning/STATE.md` edited by the item while the coordinator owns it | low | mitigate | Planning decision 9 and the STATE.md guard of Task 3 |
| T-261223-cbc-08 | Elevation of privilege | the never-exempt arm of the GSD pin in `check-pr.sh` reading a wrong or missing `GSD_PIN_FILE`, which would let a Renovate GSD bump pass without the label | high | mitigate | The arm matches the quoted constant literally; the four GSD pin cases of `test-check-pr.sh` pass, the executed mutation of `GSD_PIN_FILE` fails them, and a missing library ends the gate with exit 1 under `set -e` (planning decision 12) |
| T-261223-cbc-09 | Tampering | the GSD fetch step building an npm package spec from the pin, or echoing it | medium | mitigate | The step reads the pin through `gsd_read_pin` before `npm pack`, keeps `--ignore-scripts`, and its failure message does not echo the content; `scripts/test-lint.sh` asserts each, and actionlint with shellcheck checks the run block (planning decision 11) |
| T-261223-cbc-SC | Tampering | npm, pip or cargo installs | low | accept | No package is installed. The gates run the tools pinned by `mise.toml` and `gradle/libs.versions.toml`, and the fetch step keeps fetching the one pinned GSD release with `--ignore-scripts` |
</threat_model>

<verification>
- Task 1 verify: the claude-md test with its new cases, the claude-md and shellcheck lint steps, the gates that
  claude-md.sh holds no GSD fact, no pin pattern and no git lookup while the libraries hold them, and the leak probe of
  `gsd.sh` with its mutation.
- Task 2 verify: the doctor test with its new cases (the leak case included), `scripts/test-lint.sh` with ten fetch-step
  assertions, `scripts/governance/test-check-pr.sh` with its four GSD pin cases and the executed `GSD_PIN_FILE`
  mutation, the actionlint, zizmor and shellcheck steps, and the per-file gates of doctor, `ci.yml` and `check-pr.sh`.
- Task 3 verify: both hook tests with their new cases, the per-file gates of the hooks, the two gates of
  `docs/tooling.md`, the repository-wide `git grep` gates, the todo move and its Outcome, STATE.md untouched, the full
  `mise x -- scripts/lint.sh`, `spotlessCheck`, `checkUpstreamRecords` and no uncommitted change under the item's
  paths.
- After the push, the Lint job of the batch pull request runs the new fetch step and the claude-md step on a clean
  runner; the orchestrator waits for the required checks as the `merge-pull-request` skill says.
</verification>

<success_criteria>
- A change of the GSD package, its install command, its tools path or the pin rule is one edit in
  `scripts/lib/gsd.sh`, for the scripts, the governance gate and the CI fetch step alike. A change of how the main
  checkout is found is one edit in `scripts/lib/main-checkout.sh`.
- Doctor, the claude-md step and the CI fetch step accept exactly the same pins, and the GSD constants reach no child.
- Every script prints the same text as before, every existing shell test passes unchanged, and a missing library is
  never skipped silently.
- Every copy that stays outside the libraries has its reason in the plan and in the todo's Outcome.
- The todo is completed with an Outcome, and every gate passes on the committed tree.
</success_criteria>

<output>
Create `.planning/quick/261223-cbc-share-gsd-installation-facts-and-the-main-checkout-root-in-o/261223-cbc-SUMMARY.md` when done
</output>

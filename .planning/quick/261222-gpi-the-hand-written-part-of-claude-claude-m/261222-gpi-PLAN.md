---
phase: quick-261222-gpi
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .claude/CLAUDE.md
  - .claude/skills/orchestrate-gsd/SKILL.md
  - .claude/skills/write-codebase-map/SKILL.md
  - .planning/codebase/ARCHITECTURE.md
  - .planning/codebase/CONVENTIONS.md
  - .planning/codebase/TESTING.md
  - .planning/codebase/STACK.md
  - .planning/codebase/INTEGRATIONS.md
  - .planning/codebase/CONCERNS.md
  - .planning/codebase/STRUCTURE.md
  - .planning/todos/completed/2026-12-20-drop-the-routing-line-and-restated-decisions-from-claude-cla.md
  - .planning/todos/completed/2026-12-20-name-catalog-keys-and-pin-files-instead-of-versions-in-map-d.md
files_deleted:
  - .planning/todos/pending/2026-12-20-drop-the-routing-line-and-restated-decisions-from-claude-cla.md
  - .planning/todos/pending/2026-12-20-name-catalog-keys-and-pin-files-instead-of-versions-in-map-d.md
autonomous: true
requirements: [AIDEV-02, AIDEV-03, INFRA-09]

estimate:
  tokens: 65000
  raw_tokens: 130000
  tasks: 2
  confidence: high

must_haves:
  truths:
    - "Working Rules of .claude/CLAUDE.md hold no Worktree procedures bullet, and nothing it held is lost: the dispatch and merge back of executor worktrees stay in section Executor worktrees of orchestrate-gsd, whose description now names merging an executor's worktree branch back, and leaving a worktree stays in section Leaving a worktree of ship-pull-request, whose description already names it (D-01)"
    - "Decision Precedence of .claude/CLAUDE.md holds only the precedence rule and the IDs CICD-02, GH-05, GH-07, INFRA-09, INFRA-10, INFRA-11 and TEST-18, wrapped within 120 columns, and restates no decision that .planning/PROJECT.md, .planning/REQUIREMENTS.md or an ADR owns (D-02)"
    - "The test fixtures rule is stated once, in Build Rules of .claude/CLAUDE.md; ARCHITECTURE.md, CONVENTIONS.md and TESTING.md of the codebase map cite it, and the regenerated Architectural Constraints line cites it too (D-03)"
    - "No map document copies a version: Gate A finds no three-part version in .planning/codebase/*.md except the addresses of port bindings and the quoted UPSTREAM markers, Gate B finds no major-only, two-part or image-tag copy, every catalog key the map names exists in gradle/libs.versions.toml, and STACK.md cites the Planned tools section of docs/tooling.md instead of copying its list (D-04, D-05)"
    - "No map document copies another owned value: no ADR or upstream record range, no coverage percentage and no licence identifier of the dependency policy remains in .planning/codebase/*.md; STACK.md and STRUCTURE.md name docs/adr/ and docs/upstream/, STACK.md and TESTING.md name the bound constants of CoverageTiers.kt, and STACK.md names governance/dependency-licences.json, each owner proven to exist (D-08)"
    - "Section 5 of the write-codebase-map skill says that a map document names the owner of a version or any other value instead of copying it, so the next map refresh keeps it (D-06, D-08)"
    - ".claude/CLAUDE.md equals what generate-claude-md writes (claude-md), no skill cites it (claude-md-citations), the links form no cycle (link-cycles), mise x -- scripts/lint.sh passes every step and mise x -- ./gradlew spotlessCheck passes"
    - "Both todos are in .planning/todos/completed/ with an Outcome, .planning/STATE.md is unchanged on the branch, and the branch changes no governed path (D-07)"
  artifacts:
    - path: ".claude/CLAUDE.md"
      provides: "Decision Precedence by ID, Build Rules as the one owner of the test fixtures rule, Working Rules without the routing bullet"
      contains: "sections do not state are CICD-02, GH-05, GH-07, INFRA-09, INFRA-10, INFRA-11 and TEST-18."
    - path: ".claude/skills/orchestrate-gsd/SKILL.md"
      provides: "The trigger for merging an executor's worktree branch back"
      contains: "when merging the branch of an executor's worktree back"
    - path: ".claude/skills/write-codebase-map/SKILL.md"
      provides: "The rule that a map document names the owner of a version or any other value"
      contains: "## 5. Name the owner of a version or a value"
    - path: ".planning/codebase/STACK.md"
      provides: "Catalog keys and pin files instead of version numbers"
      contains: "catalog key `spring-boot`"
    - path: ".planning/codebase/ARCHITECTURE.md"
      provides: "The citation of the test fixtures rule"
      contains: "the test fixtures rule of Build Rules in `.claude/CLAUDE.md`"
    - path: ".planning/todos/completed/2026-12-20-name-catalog-keys-and-pin-files-instead-of-versions-in-map-d.md"
      provides: "The closed todo with its Outcome"
      contains: "## Outcome"
  key_links:
    - from: ".planning/codebase/ARCHITECTURE.md"
      to: ".claude/CLAUDE.md"
      via: "generate-claude-md copies the first line of each Architectural Constraints bullet, so the generated fixture line cites Build Rules"
      pattern: "the test fixtures rule of Build Rules"
    - from: ".planning/codebase/STACK.md"
      to: ".claude/CLAUDE.md"
      via: "generate-claude-md copies the first line of each Technology Stack bullet"
      pattern: "catalog key `spring-boot`"
    - from: ".planning/codebase/STACK.md"
      to: "gradle/libs.versions.toml"
      via: "every catalog key the map names is a key of the catalog (Gate C)"
      pattern: "catalog (key|entry) `[a-z0-9-]+`"
    - from: ".claude/skills/write-codebase-map/SKILL.md"
      to: ".planning/codebase/STACK.md"
      via: "the mapper writes owners instead of numbers at the next map refresh"
      pattern: "## 5. Name the owner of a version or a value"
    - from: ".planning/codebase/TESTING.md"
      to: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt"
      via: "the map names the bound constants and HIGH_TIER_CLASSES instead of their values"
      pattern: "the bounds `HIGH_LINE` and `HIGH_BRANCH`"
    - from: ".planning/codebase/STACK.md"
      to: "governance/dependency-licences.json"
      via: "the map names the policy file instead of copying its allowed and forbidden lists"
      pattern: "holds the allowed and forbidden licences of dependencies"
    - from: ".claude/skills/orchestrate-gsd/SKILL.md"
      to: ".claude/CLAUDE.md"
      via: "the Project Skills row copies the description with the merge-back trigger, which replaces the routing bullet"
      pattern: "when merging the branch of an executor's worktree back"
---

<objective>
The hand-written part of `.claude/CLAUDE.md` and the codebase map hold no restated rule, routing line or copied
version (work plan unit C9; todos "Drop the routing line and restated decisions from .claude/CLAUDE.md" and "Name
catalog keys and pin files instead of versions in map documents"; ADR-0029 audit T-12 and T-35, questions 2 and 3).
The decision IDs D-01 to D-08 below are the planning decisions of this plan.

The end state:

- The Worktree procedures bullet of Working Rules is gone. It states no rule of its own and only routes to two skills
  whose descriptions route the agent, judged against the ADR-0029 amendment of 2026-12-21; nothing it held is lost
  (D-01).
- Decision Precedence keeps the precedence rule and names the decisions and requirements by ID only (D-02).
- The test fixtures rule lives once, in Build Rules; the line of `.planning/codebase/ARCHITECTURE.md` that fed the
  generated copy cites it, and so do the copies in `CONVENTIONS.md` and `TESTING.md` (D-03).
- The map documents name the catalog key or pin file instead of each version, and cite `docs/tooling.md` instead of
  copying its planned-tools list (D-04).
- The map documents name the owner of the other copied values too: the ADR and upstream record ranges, the coverage
  bounds and the licence lists of the dependency policy (D-08).
- The `write-codebase-map` skill records the rule, so a regeneration keeps it (D-06).
- `.claude/CLAUDE.md` is regenerated with `generate-claude-md` and edited by hand only outside the GSD markers; both
  todos are completed with an Outcome.

Owners of the rules this plan touches (ADR-0029, Working Rule "Coupling and cohesion"):

- The generated sections of `.claude/CLAUDE.md` and the ban on hand edits inside the markers: ADR-0028 and the
  Working Rule "Generated sections"; checked by the `claude-md` step of `scripts/lint.sh` and the deny hook.
- The direction of links, the routing-line ban and the amendment of 2026-12-21: ADR-0029; checked by the `link-cycles`
  and `claude-md-citations` steps.
- What a skill covers and when Claude Code loads it: the `description` in its `SKILL.md`.
- The precedence of Key Decisions and requirements: Decision Precedence of `.claude/CLAUDE.md`; the decisions
  themselves: `.planning/PROJECT.md` and `.planning/REQUIREMENTS.md`.
- The test fixtures rule: Build Rules of `.claude/CLAUDE.md` (ADR-0010); checked by `checkTestFixtures`.
- Every version: one place per ecosystem (INFRA-09), mostly `gradle/libs.versions.toml`; the pin files listed in D-04.
- Which ADRs and upstream records exist: the directories `docs/adr/` and `docs/upstream/`. The coverage bounds and the
  high tier: `CoverageTiers.kt` in `build-logic`. The allowed, forbidden and excepted licences of dependencies:
  `governance/dependency-licences.json` (ADR-0012).
- How a map document is written: the `write-codebase-map` skill.

Purpose: an agent that reads `.claude/CLAUDE.md` or the map gets each rule and version from its one owner, so neither
drifts when the owner changes.
Output: two commits on `gsd/phase-4-claude-md-and-map-owners`, one per task, each with its todo closed.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.claude/CLAUDE.md
@.planning/todos/pending/2026-12-20-drop-the-routing-line-and-restated-decisions-from-claude-cla.md
@.planning/todos/pending/2026-12-20-name-catalog-keys-and-pin-files-instead-of-versions-in-map-d.md
@.claude/skills/write-codebase-map/SKILL.md
@.claude/skills/verify-before-commit/SKILL.md
</context>

<planning_decisions>
1. **D-01 The Worktree procedures bullet goes, and its two triggers live in the skill descriptions.** The bullet holds
   two pointers and no rule: the dispatch and merge back of executor worktrees are the section "Executor worktrees" of
   `orchestrate-gsd` (dispatch with `isolation: "worktree"`, merge back with
   `gsd-tools query worktree.cleanup-wave --manifest <file>`), and leaving a worktree after a merge is the section
   "Leaving a worktree" of `ship-pull-request`. The ADR-0029 amendment of 2026-12-21 lets a rule of `.claude/CLAUDE.md`
   point to the skill that holds its procedure, but this bullet has no rule to carry a pointer, and the Working Rule
   "Generated sections" says that a skill gets no routing line, because Claude Code loads a skill by its description.
   So each trigger must be in its skill's description: `ship-pull-request` already names leaving the worktree after the
   merge; the description of `orchestrate-gsd` names dispatching an executor but not merging its branch back, so E1-03
   adds the clause "when merging the branch of an executor's worktree back". Task 1 confirms both sections before it
   deletes the bullet; if either is missing, stop and report.
2. **D-02 Decision Precedence wording (the planner's choice).** The new body is three wrapped lines (E1-02): "Where a
   section between the GSD markers above conflicts with the Key Decisions in `.planning/PROJECT.md` or with
   `.planning/REQUIREMENTS.md`, the decisions and requirements win. The Key Decisions and requirements that the
   generated sections do not state are CICD-02, GH-05, GH-07, INFRA-09, INFRA-10, INFRA-11 and TEST-18." It drops the
   sentence on who generates the sections (owned by ADR-0028 and the Working Rule "Generated sections") and the four
   bullets that restate the decisions (owned by `.planning/PROJECT.md`, `.planning/REQUIREMENTS.md` and ADR-0008). The
   IDs are the ones the old bullets cited, sorted, so the set does not change. The old body was one 380-column line.
3. **D-03 Build Rules owns the test fixtures rule.** Its bullet stays as it is. Every other statement of the rule in
   the hand-written file and the map becomes a citation: `ARCHITECTURE.md` (the line that feeds Architectural
   Constraints, E1-04), `CONVENTIONS.md` (E1-05) and `TESTING.md` (E1-06), each naming "the test fixtures rule of Build
   Rules in `.claude/CLAUDE.md`" with ADR-0010 and `checkTestFixtures`. The anti-pattern "Production code in
   testFixtures" of `ARCHITECTURE.md` only cites ADR-0010 and stays.
4. **D-04 The owner that replaces each version (E2-01 to E2-40).**
   - A library, BOM, plugin or container image: its catalog key in `gradle/libs.versions.toml` (`spring-boot`, `axon`,
     `jackson`, `junit`, `kotest`, `testcontainers`, `konsist`, `kover`, `cyclonedx`, `foojay`, `java-uuid-generator`,
     `ktfmt`, `detekt`, `image-mermaid-cli`, `image-postgres`, `image-ryuk`).
   - The JDK and Node.js: `.java-version` and `.nvmrc`; the Kotlin language and API version: ADR-0035, already cited.
   - The Qodana image: `qodana.yaml`; the Axon IntelliJ plugin: `.qodana/axon-plugin.properties`; gradle-profiler: its
     `github:gradle/gradle-profiler` entry in `mise.toml`.
   - A hold-back: the PostgreSQL major and the skipped Spring Boot release are rules of `renovate.json5`; the reason
     for the PostgreSQL volume path is the comment in `compose/infra.yaml`; the Boot and Axon compatibility facts are
     in the record `.planning/research/STACK.md`.
   - A release that a record is about: the record's ID (UP-0026, UP-0010, ADR-0027).
   - The planned tools: section "Planned tools" of `docs/tooling.md` (E2-20; E2-04 drops the copied pnpm note).
   - The Gradle wrapper, `governance/gsd-version` and the workflow action pins have no copy in the map at the merge
     base (quick task 261220-b9r removed them); section 5 of the skill names them for the next refresh.
   - Gate A and Gate B found the copies in `CONVENTIONS.md`, `CONCERNS.md` and `ARCHITECTURE.md` too, beyond the three
     documents the task names, so they are replaced the same way.
5. **D-05 The version gates and what they exclude.**
   - Gate A greps three-part versions (`[0-9]+\.[0-9]+\.[0-9]+`) over `.planning/codebase/`. It excludes the addresses
     127.0.0.1 and 0.0.0.0, because they name the interface of a port binding and are no version, and the lines with
     `UPSTREAM: UP-` in `CONVENTIONS.md`, because they quote code comments word for word and name the release an
     upstream record is about, which no update changes. Dates (YYYY-MM-DD), line references (`file:N`) and ports
     (8024/8124) cannot match a dotted three-part pattern, so they need no exclusion. A positive control counts every
     raw match: 44 at the merge base, 9 afterwards (7 addresses, 2 marker numbers), which also proves that `rg` ran.
   - Gate B greps the copies that Gate A cannot see: a major-only or two-part number after a tool name (JDK, Node.js,
     PostgreSQL, Kotlin, ktfmt, Spring Boot, Qodana Community, language level) and an image tag before a digest. It
     leaves out "Jackson 3" and "Axon Framework 5", which name the API generation the code is written against (their
     pinned versions are Gate A's), and "bash 3.2" in `CONVENTIONS.md`, the system bash of macOS that a rule is about,
     not a pin.
   - Gate C checks that every `catalog key` or `catalog entry` the map names is a key of `gradle/libs.versions.toml`,
     so a replaced number never points to a wrong owner.
6. **D-06 The skill rule (E2-41).** A new section 5 of `write-codebase-map`, "Name the owner of a version or a value",
   after section 4. The skill owns how a map document is written, and the mapper loads it at every refresh, so the rule
   survives a regeneration. It covers versions and, after D-08, any other owned value, with the coverage bound, the
   allowed licences and the existing ADRs as examples. Its description already triggers when a map document is written
   or regenerated, so it stays unchanged. The section cites INFRA-09 and ADR-0029 and no rule of `.claude/CLAUDE.md`.
7. **D-07 Execution rules.**
   - Edit every file with the Edit tool, never with a shell write. Apply each entry of the edit table below as one Edit:
     the first `text` block is `old_string`, the second is `new_string`; each old text occurs once in its file. The
     line numbers in the todos have moved, so locate text by content only.
   - No touched path is governed (`governance/governed-paths.txt` lists none of `.claude/CLAUDE.md`,
     `.claude/skills/**`, `.planning/codebase/**`, `.planning/todos/**`), so no `governance-approved` label is needed. If
     a hook asks anyway and the author declines, stop and report.
   - `.claude/CLAUDE.md` is edited by hand only in Decision Precedence and Working Rules, which are outside the GSD
     markers; every other change of it comes from one plain run of the generator per task, never `--auto` (ADR-0028).
   - Worktree: the executor runs in an agent worktree, where `.claude/gsd-core` is absent, so `$T` is the gsd-tools of
     the main checkout, whose path the `gitdir:` line of the worktree's `.git` file holds. Resolve it from the checkout
     root before the first `node "$T"` command with
     `T=.claude/gsd-core/bin/gsd-tools.cjs; test -f "$T" || T="$(sed -n 's|^gitdir: \(.*\)/\.git/worktrees/.*$|\1|p' .git)/$T"; test -f "$T"`,
     which also works in the main checkout. Regenerate with
     `env GSD_HOME="$(mktemp -d)" node "$T" generate-claude-md --output .claude/CLAUDE.md` from the checkout root.
   - Git: each git command runs on its own, never in a loop, an `&&` chain, a pipe or a redirect. Every diff compares
     with `git merge-base HEAD origin/main` through the three-dot form `origin/main...HEAD`, so a merge on `main`
     during the task changes nothing. `rg` runs as `mise x -- rg ... </dev/null`.
   - Verify blocks: each automated verify command is a script whose exit status is the verdict. Its first line chains every
     gate and lint run and ends with `|| exit 1`. The git lines follow, each on its own: the merge base is printed, and
     the last line is the allowlist check, `git diff --quiet origin/main...HEAD` over the whole tree with every path the
     plan may change excluded, so it exits 1 when the branch changes any other path, such as a governed path or
     `.planning/STATE.md`. Run the block as one script, or line by line where the sandbox asks for it; either way every
     line must exit 0.
   - `.claude/CLAUDE.md` as a whole: the `claude-md` step proves that every generated section equals what the generator
     writes, and the verify blocks prove the rest. The hand-written part, from Decision Precedence to the end, must
     hash to the planned text (SHA-256 `8fa7272feecd012c...`, measured in the dry run), and the line count must be 550
     after Task 1 and 544 after Task 2 (555 at the merge base). These are the checked form of the expected numstat:
     5 added and 10 deleted lines after Task 1, 28 and 39 after Task 2.
   - Todos: close each with `node "$T" todo complete <file name>`, append its Outcome from the edit table with the
     Edit tool, and stage the deletion and the new file with plain `git add` on both paths, because the GSD commit
     helper drops deletions (UP-0033).
   - `.planning/STATE.md` is neither edited nor committed, and the SUMMARY is written but not committed: the
     orchestrator records and commits both.
   - ADR-0029 review: ask the four questions of ADR-0029 Confirmation about every touched artifact as a whole. A "no"
     that this change causes, or a copy of the same kind in a touched document, is fixed here. A "no" stays unfixed only
     when a pending todo covers it, and then the SUMMARY names the todo. Two known ones stay out of scope:
     - the copy of the 120-column limit in `CONVENTIONS.md` and `STACK.md`, which the pending todo "Make maxLineWidth
       the one owner of the line width" covers;
     - the text of the fixture rule in the governed sources of `checkTestFixtures`
       (`build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts` and
       `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/TestFixturesCheck.kt`). It is the
       check's own message and description, which is the enforcement of the rule, not a restated rule, so it stays.
8. **D-08 The other copied values in the map (the coordinator's revision).** "No half measures" leaves a finding
   unfixed only when a pending todo covers it. No pending todo covers these copies: the todo "Make LicencePolicy the one
   reader of the licence policy" is about the build-logic readers of the policy file, not the map. They are the same
   kind of copy as the versions, in documents this task rewrites (ADR-0029 question 2), so Task 2 replaces each with
   its owner:
   - The ADR range `0001..0027` in `STACK.md` (E2-42) and the stale ranges of ADRs and upstream records in
     `STRUCTURE.md` (E2-45, E2-46): the owners are the directories `docs/adr/` and `docs/upstream/`, which have no index
     file, so `STACK.md` names `docs/adr/*.md` like its existing `docs/upstream/*.md`, and the tree of `STRUCTURE.md`
     keeps the directory names without a range. `STRUCTURE.md` is added because the range gate reads the whole map.
   - The coverage thresholds in `STACK.md` (E2-13) and `TESTING.md` (E2-44): the owner is
     `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt`, whose constants
     `ALL_LINE`, `ALL_BRANCH`, `HIGH_LINE` and `HIGH_BRANCH` hold the bounds and `HIGH_TIER_CLASSES` the high tier. The
     map names them instead of the percentages. The class list of the high tier in `TESTING.md` sits in the same
     sentence and is the same kind of copy, so it becomes `HIGH_TIER_CLASSES`. The next paragraph of `TESTING.md`
     already says that the bounds live only in that file.
   - The licence list in `STACK.md` (E2-43): the owner is `governance/dependency-licences.json` (ADR-0012), which the
     line names with what it holds. The repository's own licences in the tree of `STRUCTURE.md` (MIT code, Apache-2.0
     vendored) are owned by `REUSE.toml`, which the same line names, so the parenthesis goes (E2-47). `LICENSE (MIT)`
     in `STACK.md` stays: it names the file and the licence of the project itself.
   - Gates: no ADR or record range (`[0-9]{4}\.\.[0-9]{4}`), no percentage (`[0-9]+ ?%`) and no licence identifier of
     the policy (`Apache-2.0`, `MIT-0`, `BSD-`, `EPL-`, `MPL-`, `GPL-`) remains in `.planning/codebase/`. Each owner
     is proven to exist: the ADR files under `docs/adr/`, the five declarations in `CoverageTiers.kt` and the three
     keys of the policy file. Each new citation is proven present.
</planning_decisions>

<detector_outcomes>
- API coverage (`workflow.api_coverage_gate` true): the detector of `bin/lib/api-coverage.cjs` over this plan
  returned `detected: false`. The plan integrates no external API, so no `COVERAGE.md` is written.
- Assumption delta (`workflow.assumption_delta` unset): the query `assumption-delta scan 261222-gpi` returned
  `skipped: true, reason: phase_unresolved`, because a quick task has no ROADMAP section, so the checkpoint does not
  fire.
- Schema push gate (`workflow.schema_push_detection` unset): no schema-relevant file (Payload, Prisma, Drizzle,
  Supabase or TypeORM pattern) is in scope; skipped.
- Security (`workflow.security_enforcement` true, ASVS level 1, block on `high`): the `<threat_model>` below has no
  high threat.
- Dry run: both tasks were applied from the edit table of this plan, revised with D-08, to a scratch clone of the
  merge base `067ab21d` and regenerated. Every gate of both verify blocks passed there and failed at the merge base,
  and the full `scripts/lint.sh` passed 17 of 17 steps. Run as scripts, both verify blocks exit 0 there, exit 1 at
  the merge base, and exit 1 under each mutation that their comments record.
</detector_outcomes>

<edit_table>
Each entry names its file and gives the old text, then the new text. Task 1 applies E1-01 to E1-06 and O-1, Task 2
applies E2-01 to E2-47 and O-2.

E1-01 in `.claude/CLAUDE.md`, old text then new text:

```text
- **Worktree procedures.** The dispatch of isolated executors and their merge back are steps of the Orchestrate GSD
  skill. Leaving a worktree after a merge is a step of the Ship Pull Request skill.
- **No half measures.** When a gate fails or a check is flawed, fix the root cause (the check itself when it is wrong)
```

```text
- **No half measures.** When a gate fails or a check is flawed, fix the root cause (the check itself when it is wrong)
```

E1-02 in `.claude/CLAUDE.md`, old text then new text:

```text
The sections between the GSD markers above are generated by `generate-claude-md` from `.planning/` and the project skills. Where one of them conflicts with the Key Decisions in `.planning/PROJECT.md` or with `.planning/REQUIREMENTS.md`, the decisions and requirements win. Key Decisions and requirements that the generated sections do not state:

- Container images come from Cloud Native Buildpacks (CICD-02, ADR-0008).
- Every version has one source per ecosystem (INFRA-09), and the JVM dependencies align through `:platform` (INFRA-11).
- No mapping generators (TEST-18) and no kapt (INFRA-10).
- release-please owns tags and releases (GH-05), and GSD works on one branch per phase with squash merges (GH-07).
```

```text
Where a section between the GSD markers above conflicts with the Key Decisions in `.planning/PROJECT.md` or with
`.planning/REQUIREMENTS.md`, the decisions and requirements win. The Key Decisions and requirements that the generated
sections do not state are CICD-02, GH-05, GH-07, INFRA-09, INFRA-10, INFRA-11 and TEST-18.
```

E1-03 in `.claude/skills/orchestrate-gsd/SKILL.md` (inside the one-line `description`), old text then new text:

```text
such as the plan checker, verifier or code reviewer, when an executor returns at a checkpoint,
```

```text
such as the plan checker, verifier or code reviewer, when merging the branch of an executor's worktree back, when an executor returns at a checkpoint,
```

E1-04 in `.planning/codebase/ARCHITECTURE.md`, old text then new text:

```text
- **Test fixtures hold only test helpers (ADR-0010).** `checkTestFixtures` (`build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/TestFixturesCheck.kt`) fails the build otherwise.
```

```text
- **Test fixtures:** the test fixtures rule of Build Rules in `.claude/CLAUDE.md` (ADR-0010), checked by `checkTestFixtures` (`build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/TestFixturesCheck.kt`).
```

E1-05 in `.planning/codebase/CONVENTIONS.md`, old text then new text:

```text
**Test fixtures:** Java Test Fixtures hold only test helpers (ADR-0010, `checkTestFixtures` in
```

```text
**Test fixtures:** the test fixtures rule of Build Rules in `.claude/CLAUDE.md` (ADR-0010, `checkTestFixtures` in
```

E1-06 in `.planning/codebase/TESTING.md`, old text then new text:

```text
- Test fixtures hold only test helpers (ADR-0010, `checkTestFixtures`). Document fixtures with full KDoc: detekt does
  not exempt `testFixtures`.
```

```text
- What test fixtures may hold: the test fixtures rule of Build Rules in `.claude/CLAUDE.md` (ADR-0010,
  `checkTestFixtures`). Document fixtures with full KDoc: detekt does not exempt `testFixtures`.
```

O-1, appended after a blank line at the end of
`.planning/todos/completed/2026-12-20-drop-the-routing-line-and-restated-decisions-from-claude-cla.md` (write the day
of the edit instead of 2026-12-22 if it differs):

```text
## Outcome

Done in quick task 261222-gpi (2026-12-22) on the branch `gsd/phase-4-claude-md-and-map-owners`. The Worktree
procedures bullet is gone: it stated no rule of its own and only routed to two skills, judged against the ADR-0029
amendment of 2026-12-21. The description of `orchestrate-gsd` now names merging an executor's worktree branch back,
and the description of `ship-pull-request` already named leaving a worktree. Decision Precedence keeps the precedence
rule and names CICD-02, GH-05, GH-07, INFRA-09, INFRA-10, INFRA-11 and TEST-18 by ID. The test fixtures rule is stated
once, in Build Rules, and `ARCHITECTURE.md`, `CONVENTIONS.md` and `TESTING.md` of the codebase map cite it. The plan
and the summary are in `.planning/quick/261222-gpi-the-hand-written-part-of-claude-claude-m/`.
```

E2-01 in `.planning/codebase/STACK.md`, old text then new text:

```text
  language/API level 2.2 (ADR-0035).
```

```text
  language and API version (ADR-0035).
```

E2-02 in `.planning/codebase/STACK.md`, old text then new text:

```text
- JDK 25 - single source of truth `.java-version` (contents `25`). `courses.kotlin-library` reads it into
```

```text
- JDK - single source of truth `.java-version`. `courses.kotlin-library` reads it into
```

E2-03 in `.planning/codebase/STACK.md`, old text then new text:

```text
- Node.js 26 - single source `.nvmrc` (contents `26`). Used only to run Prettier inside Spotless; checked by the
```

```text
- Node.js - single source `.nvmrc`. Used only to run Prettier inside Spotless; checked by the
```

E2-04 in `.planning/codebase/STACK.md`, old text then new text:

```text
- pnpm: Not detected (no `package.json`; `docs/tooling.md` lists it as "not yet pinned (Phase 5)").
```

```text
- pnpm: Not detected (no `package.json`).
```

E2-05 in `.planning/codebase/STACK.md`, old text then new text:

```text
- Spring Boot 4.1.3 - application framework of `:command-service`
```

```text
- Spring Boot (catalog key `spring-boot`) - application framework of `:command-service`
```

E2-06 in `.planning/codebase/STACK.md`, old text then new text:

```text
- Axon Framework 5.4.3 (OSS, `org.axonframework:axon-framework-bom`) - `axon-messaging`, `axon-eventsourcing`,
  `axon-modelling`, `axon-kotlin` (`org.axonframework.extensions.kotlin`). DCB decision models, command handling, tags,
  `EventCriteria`, `ConfigurationEnhancer`.
```

```text
- Axon Framework (OSS, `org.axonframework:axon-framework-bom`, catalog key `axon`) - `axon-messaging`,
  `axon-eventsourcing`, `axon-modelling`, `axon-kotlin` (`org.axonframework.extensions.kotlin`). DCB decision models,
  command handling, tags, `EventCriteria`, `ConfigurationEnhancer`.
```

E2-07 in `.planning/codebase/STACK.md`, old text then new text:

```text
- Axoniq Framework 5.4.3 (`io.axoniq.framework:axoniq-framework-bom`, shares the `axon` version key) -
```

```text
- Axoniq Framework (`io.axoniq.framework:axoniq-framework-bom`, shares the `axon` version key) -
```

E2-08 in `.planning/codebase/STACK.md`, old text then new text:

```text
- Jackson 3.3.0 (`tools.jackson`), aligned through `jackson-bom` in `platform/build.gradle.kts` (INFRA-11, ADR-0045) -
  payload conversion; `jackson-databind`, `jackson-module-kotlin`, `jackson-dataformat-yaml` (kernel tests only);
  annotations stay `com.fasterxml.jackson.core:jackson-annotations`.
```

```text
- Jackson (`tools.jackson`, catalog key `jackson`), aligned through `jackson-bom` in `platform/build.gradle.kts`
  (INFRA-11, ADR-0045) - payload conversion; `jackson-databind`, `jackson-module-kotlin`, `jackson-dataformat-yaml`
  (kernel tests only); annotations stay `com.fasterxml.jackson.core:jackson-annotations`.
```

E2-09 in `.planning/codebase/STACK.md`, old text then new text:

```text
- JUnit 6.1.3 (`junit-bom`) - test platform for every suite, `useJUnitJupiter(libs.versions.junit)`.
```

```text
- JUnit (`junit-bom`, catalog key `junit`) - test platform for every suite, `useJUnitJupiter(libs.versions.junit)`.
```

E2-10 in `.planning/codebase/STACK.md`, old text then new text:

```text
- Kotest 6.2.7 - `kotest-assertions-core` and `kotest-property` only (no Kotest runner).
```

```text
- Kotest (catalog key `kotest`) - `kotest-assertions-core` and `kotest-property` only (no Kotest runner).
```

E2-11 in `.planning/codebase/STACK.md`, old text then new text:

```text
- Testcontainers 2.0.5 (`testcontainers`, `testcontainers-postgresql`) + `axoniq-testcontainer` - container singletons
  in `backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/`.
```

```text
- Testcontainers (catalog key `testcontainers`) + `axoniq-testcontainer` - container singletons in
  `backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/` (artifacts `testcontainers`,
  `testcontainers-postgresql`).
```

E2-12 in `.planning/codebase/STACK.md`, old text then new text:

```text
- Konsist 1.0.0-beta.1 - architecture rules in the `architectureTest` suites of `:architecture-rules`
```

```text
- Konsist (catalog key `konsist`) - architecture rules in the `architectureTest` suites of `:architecture-rules`
```

E2-13 in `.planning/codebase/STACK.md`, old text then new text:

```text
- Kover 0.9.11 - per-module coverage of every suite; root aggregation in `build.gradle.kts` and tier thresholds in
  `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt` (whole backend 80 %
  lines / 70 % branches, high tier 95 % / 90 %).
```

```text
- Kover (catalog key `kover`) - per-module coverage of every suite; root aggregation in `build.gradle.kts` and the
  tier thresholds `ALL_LINE`, `ALL_BRANCH`, `HIGH_LINE` and `HIGH_BRANCH` in
  `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt`.
```

E2-14 in `.planning/codebase/STACK.md`, old text then new text:

```text
- CycloneDX Gradle plugin 3.6.1 - per-module SBOM of runtime classpaths feeding `checkDependencyLicences`
  (`build-logic/src/main/kotlin/courses.licences.gradle.kts`).
```

```text
- CycloneDX Gradle plugin (catalog key `cyclonedx`) - per-module SBOM of runtime classpaths feeding
  `checkDependencyLicences` (`build-logic/src/main/kotlin/courses.licences.gradle.kts`).
```

E2-15 in `.planning/codebase/STACK.md`, old text then new text:

```text
- Foojay resolver 1.0.0 - JDK toolchain download.
```

```text
- Foojay resolver (catalog key `foojay`) - JDK toolchain download.
```

E2-16 in `.planning/codebase/STACK.md`, old text then new text:

```text
- Qodana JVM Community 2026.3 (`jetbrains/qodana-jvm-community:2026.3@sha256:...`, pinned only in `qodana.yaml`) with
  profile `.qodana/profiles/courses.xml`, entry points `.qodana/entry-points.xml` and the Axon IntelliJ plugin
  (`io.axoniq.ide.intellij` 0.10.1, sha256-pinned) in `.qodana/axon-plugin.properties`; run by `scripts/qodana.sh`
  (ADR-0018).
```

```text
- Qodana JVM Community (image `jetbrains/qodana-jvm-community`, tag and digest pinned only in `qodana.yaml`) with
  profile `.qodana/profiles/courses.xml`, entry points `.qodana/entry-points.xml` and the Axon IntelliJ plugin
  (`io.axoniq.ide.intellij`, version and sha256 pinned in `.qodana/axon-plugin.properties`); run by
  `scripts/qodana.sh` (ADR-0018).
```

E2-17 in `.planning/codebase/STACK.md`, old text then new text:

```text
- Mermaid CLI 12.0.1 container (`image-mermaid-cli` in the catalog) - `renderDiagrams` / `checkDiagrams` root tasks
```

```text
- Mermaid CLI container (catalog key `image-mermaid-cli`) - `renderDiagrams` / `checkDiagrams` root tasks
```

E2-18 in `.planning/codebase/STACK.md`, old text then new text:

```text
- gradle-profiler 0.26.0 - manual benchmark scenarios in `performance.scenarios`, results in `docs/performance.md`.
```

```text
- gradle-profiler (`github:gradle/gradle-profiler` in `mise.toml`) - manual benchmark scenarios in
  `performance.scenarios`, results in `docs/performance.md`.
```

E2-19 in `.planning/codebase/STACK.md`, old text then new text:

```text
- `com.fasterxml.uuid:java-uuid-generator` 5.2.0 - UUIDv7 generation behind TypeID entity IDs
```

```text
- `com.fasterxml.uuid:java-uuid-generator` (catalog key `java-uuid-generator`) - UUIDv7 generation behind TypeID
  entity IDs
```

E2-20 in `.planning/codebase/STACK.md`, old text then new text:

```text
`docs/tooling.md` lists pnpm, pack, trivy, grype, syft, cosign, Structurizr and act as "not yet pinned".
```

```text
The tools that are planned but not yet pinned are listed in `docs/tooling.md` (Planned tools).
```

E2-21 in `.planning/codebase/STACK.md`, old text then new text:

```text
- mise (`mise install` installs every pinned tool), JDK 25, Node 26, a Docker-compatible engine (colima, OrbStack or
  Docker Desktop) with Docker Compose, git. `scripts/doctor.sh` plus `./gradlew doctor` (`tooling/doctor`) diagnose the
  environment (ADR-0034).
```

```text
- mise (`mise install` installs every pinned tool), the JDK of `.java-version`, the Node.js of `.nvmrc`, a
  Docker-compatible engine (colima, OrbStack or Docker Desktop) with Docker Compose, git. `scripts/doctor.sh` plus
  `./gradlew doctor` (`tooling/doctor`) diagnose the environment (ADR-0034).
```

E2-22 in `.planning/codebase/INTEGRATIONS.md`, old text then new text:

```text
`io.axoniq.framework:axon-server-connector` 5.4.3 (gRPC,
```

```text
`io.axoniq.framework:axon-server-connector` (gRPC,
```

E2-23 in `.planning/codebase/INTEGRATIONS.md`, old text then new text:

```text
- PostgreSQL 18.7 (`postgres:18.7@sha256:eb63...`, catalog entry `image-postgres`; Renovate restricted to `18.x`) -
```

```text
- PostgreSQL (tag and digest in the catalog entry `image-postgres`; a rule of `renovate.json5` keeps its major) -
```

E2-24 in `.planning/codebase/INTEGRATIONS.md`, old text then new text:

```text
`pg-data` mounted at `/var/lib/postgresql` (PostgreSQL 18
  layout). `docker compose down -v` resets them and re-arms the init script.
```

```text
`pg-data` mounted at `/var/lib/postgresql` (the comment in
  `compose/infra.yaml` gives the reason). `docker compose down -v` resets them and re-arms the init script.
```

E2-25 in `.planning/codebase/INTEGRATIONS.md`, old text then new text:

```text
- Ryuk reaper `testcontainers/ryuk:0.14.0@sha256:...` (`image-ryuk`) pinned through
```

```text
- Ryuk reaper `testcontainers/ryuk` (tag and digest in the catalog entry `image-ryuk`) pinned through
```

E2-26 in `.planning/codebase/TESTING.md`, old text then new text:

```text
- JUnit 6.1.3 (Jupiter on the JUnit Platform),
```

```text
- JUnit (Jupiter on the JUnit Platform),
```

E2-27 in `.planning/codebase/TESTING.md`, old text then new text:

```text
(`org.axonframework:axon-test`, at the catalog's `axon` version, 5.4.3)
```

```text
(`org.axonframework:axon-test`, at the catalog's `axon` version)
```

E2-28 in `.planning/codebase/TESTING.md`, old text then new text:

```text
- Konsist 1.0.0-beta.1 for architecture tests
```

```text
- Konsist (catalog key `konsist`) for architecture tests
```

E2-29 in `.planning/codebase/TESTING.md`, old text then new text:

```text
- Testcontainers 2.0.5 with `axoniq-testcontainer` behind the shared environments of `:test-support`.
```

```text
- Testcontainers (catalog key `testcontainers`) with `axoniq-testcontainer` behind the shared environments of
  `:test-support`.
```

E2-30 in `.planning/codebase/TESTING.md`, old text then new text:

```text
- Kotest assertions 6.2.7 (`io.kotest.matchers.*`): `shouldBe`, `shouldHaveSize`, `shouldContain`, `shouldBeEmpty`,
  `shouldBeInstanceOf<T>()`, `shouldNotBeNull()`, `shouldBeIn`, `shouldBeTrue()`, `withClue`, `shouldThrow<T>`.
```

```text
- Kotest assertions (catalog key `kotest`, `io.kotest.matchers.*`): `shouldBe`, `shouldHaveSize`, `shouldContain`,
  `shouldBeEmpty`, `shouldBeInstanceOf<T>()`, `shouldNotBeNull()`, `shouldBeIn`, `shouldBeTrue()`, `withClue`,
  `shouldThrow<T>`.
```

E2-31 in `.planning/codebase/TESTING.md`, old text then new text:

```text
**Requirements:** Kover 0.9.11 instruments every test task of a module (`courses.test-suites.gradle.kts`). The root
project merges the reports of `:contracts-kernel`, `:contracts-events`, `:contracts-commands`, `:contracts-queries`,
`:serialization-jackson` and `:command-service` (`build.gradle.kts`) and enforces:
```

```text
**Requirements:** Kover (catalog key `kover`) instruments every test task of a module
(`courses.test-suites.gradle.kts`). The root project merges the reports of `:contracts-kernel`, `:contracts-events`,
`:contracts-commands`, `:contracts-queries`, `:serialization-jackson` and `:command-service` (`build.gradle.kts`) and
enforces:
```

E2-32 in `.planning/codebase/CONVENTIONS.md`, old text then new text:

```text
- Format Kotlin and `*.kts` with ktfmt 0.65 in kotlinlang style through Spotless: 4-space indent, 120-column limit.
  ktlint is not used (`build-logic/src/main/kotlin/courses.root.gradle.kts`, `.editorconfig`).
```

```text
- Format Kotlin and `*.kts` with ktfmt (catalog key `ktfmt`) in kotlinlang style through Spotless: 4-space indent,
  120-column limit. ktlint is not used (`build-logic/src/main/kotlin/courses.root.gradle.kts`, `.editorconfig`).
```

E2-33 in `.planning/codebase/CONVENTIONS.md`, old text then new text:

```text
  skips the broken version. ADR-0027 was the past case: the `axon` key stayed on 5.4.1 until 5.4.3, and the pin was
  lifted and the ADR deprecated on 2026-12-17.
```

```text
  skips the broken version. ADR-0027 records a past case.
```

E2-34 in `.planning/codebase/CONCERNS.md`, old text then new text:

```text
UP-0026 records it, and its fix #5380 is merged into `main` for 5.5.0 only: its milestone is "Release 5.5.0", and 5.4.3 does not contain it.
```

```text
UP-0026 records it and the release that brings its fix #5380.
```

E2-35 in `.planning/codebase/CONCERNS.md`, old text then new text:

```text
finds no sources in this Kotlin 2.4.21 build (UP-0010).
```

```text
finds no sources in this Kotlin build (UP-0010).
```

E2-36 in `.planning/codebase/CONCERNS.md`, old text then new text:

```text
Konsist 1.0.0-beta.1 has no call-expression model
```

```text
Konsist (catalog key `konsist`) has no call-expression model
```

E2-37 in `.planning/codebase/CONCERNS.md`, old text then new text:

```text
- Risk: detekt `2.0.0-alpha.6` and Konsist `1.0.0-beta.1` (`gradle/libs.versions.toml:8,26`) are pre-releases.
```

```text
- Risk: the catalog keys `detekt` and `konsist` (`gradle/libs.versions.toml`) pin pre-releases.
```

E2-38 in `.planning/codebase/CONCERNS.md`, old text then new text:

```text
**Axon Framework 5.4.x paired with Spring Boot 4.1.3:**
- Risk: Axon builds against Boot 3.5 and only tests against Boot 4. Boot 4.1.0 is known to break Axon handler registration.
```

```text
**Axon Framework paired with Spring Boot (catalog keys `axon` and `spring-boot`):**
- Risk: Axon builds against an older Spring Boot line than the catalog's and covers the newer lines only in its compatibility matrix, and one Boot release broke Axon handler registration (`.planning/research/STACK.md`).
```

E2-39 in `.planning/codebase/CONCERNS.md`, old text then new text:

```text
- Migration plan: Bump Boot and Axon only together with the full integration suite. Move to Boot 4.2.x only after 4.2.1 and an Axon compatibility check.
```

```text
- Migration plan: Bump Boot and Axon only together, with the full integration suite and an Axon compatibility check. The Spring Boot rules of `renovate.json5` hold back a release that the author decided to skip.
```

E2-40 in `.planning/codebase/ARCHITECTURE.md`, old text then new text:

```text
ports 8024/8124 on 127.0.0.1), PostgreSQL 18 with per-service databases
```

```text
ports 8024/8124 on 127.0.0.1), PostgreSQL (catalog entry `image-postgres`) with per-service databases
```

E2-41 in `.claude/skills/write-codebase-map/SKILL.md` (the end of section 4, the last line of the file), old text then
new text:

```text
any other owner.
```

```text
any other owner.

## 5. Name the owner of a version or a value

Name the owner of a version instead of the number: its catalog key in `gradle/libs.versions.toml`, or the file that
pins it (INFRA-09), such as `.java-version`, `gradle/wrapper/gradle-wrapper.properties`, `governance/gsd-version`,
`qodana.yaml` or the action pin of a workflow. Name the file and the setting that own any other value instead of
copying it, such as a coverage bound, the allowed licences or the ADRs that exist. A copied value goes stale with the
next change of its owner (ADR-0029, rule 2). A release that an upstream record or an ADR is about, such as the release
that fixed a defect, is cited by the record's ID. A quoted code comment stays word for word, its numbers included.
```

E2-42 in `.planning/codebase/STACK.md`, old text then new text:

```text
ADRs (`docs/adr/0001..0027-*.md`), upstream records
```

```text
ADRs (`docs/adr/*.md`), upstream records
```

E2-43 in `.planning/codebase/STACK.md`, old text then new text:

```text
- Licensing: `LICENSE` (MIT), `REUSE.toml`, `LICENSES/`, `NOTICE`, `governance/dependency-licences.json` (allowed:
  Apache-2.0, MIT, MIT-0, BSD-2-Clause, BSD-3-Clause, ISC, EPL-1.0, EPL-2.0, MPL-2.0; forbidden: GPL-*, AGPL-*; Axoniq
  artifacts as named exceptions). ADR-0012.
```

```text
- Licensing: `LICENSE` (MIT), `REUSE.toml`, `LICENSES/`, `NOTICE`, and `governance/dependency-licences.json`, which
  holds the allowed and forbidden licences of dependencies and the named exceptions (ADR-0012).
```

E2-44 in `.planning/codebase/TESTING.md`, old text then new text:

```text
- whole backend: at least 80 % of lines and 70 % of branches (`koverVerify`);
- high tier (`command.slice.*`, `command.capture.*`, `command.retry.*`, `command.idempotency.*`, `KotlinTagResolver`,
  and the kernel value types and IDs): at least 95 % of lines and 90 % of branches (`checkCoverageTiers`).
```

```text
- whole backend: the line and branch bounds `ALL_LINE` and `ALL_BRANCH` (`koverVerify`);
- high tier, the classes of `HIGH_TIER_CLASSES`: the bounds `HIGH_LINE` and `HIGH_BRANCH` (`checkCoverageTiers`).
```

E2-45 in `.planning/codebase/STRUCTURE.md` (a comment of the directory tree; the tree characters before it stay),
old text then new text:

```text
# ADR-0001..0027 (MADR)
```

```text
# ADRs (MADR)
```

E2-46 in `.planning/codebase/STRUCTURE.md` (a comment of the directory tree), old text then new text:

```text
# UP-0001..0021 upstream records (ADR-0013)
```

```text
# upstream records (ADR-0013)
```

E2-47 in `.planning/codebase/STRUCTURE.md` (a comment of the directory tree), old text then new text:

```text
# REUSE licensing (MIT code, Apache-2.0 vendored)
```

```text
# REUSE licensing
```

O-2, appended after a blank line at the end of
`.planning/todos/completed/2026-12-20-name-catalog-keys-and-pin-files-instead-of-versions-in-map-d.md` (write the day
of the edit instead of 2026-12-22 if it differs):

```text
## Outcome

Done in quick task 261222-gpi (2026-12-22) on the branch `gsd/phase-4-claude-md-and-map-owners`. `STACK.md`,
`INTEGRATIONS.md`, `TESTING.md`, `CONVENTIONS.md`, `CONCERNS.md` and `ARCHITECTURE.md` of the codebase map name the
catalog key or the pin file instead of each version, and `STACK.md` cites the Planned tools section of
`docs/tooling.md` instead of copying its list. The map also names the owners of the other copied values instead of
the values: `docs/adr/` and `docs/upstream/` instead of record ranges (`STACK.md`, `STRUCTURE.md`), the bound
constants of `CoverageTiers.kt` instead of the coverage percentages (`STACK.md`, `TESTING.md`), and
`governance/dependency-licences.json` instead of its licence lists (`STACK.md`). Section 5 of the `write-codebase-map`
skill records the rule, so the next map refresh keeps it. A grep for three-part versions over the map finds only the
addresses of port bindings and the quoted upstream markers of `CONVENTIONS.md`. The plan and the summary are in
`.planning/quick/261222-gpi-the-hand-written-part-of-claude-claude-m/`.
```
</edit_table>

<tasks>

<task type="tracer">
  <name>Task 1: End-to-end "CLAUDE.md names its owners": routing bullet, Decision Precedence and the fixture rule, through regeneration and lint, with todo 1 closed</name>
  <files>.claude/CLAUDE.md, .claude/skills/orchestrate-gsd/SKILL.md, .planning/codebase/ARCHITECTURE.md, .planning/codebase/CONVENTIONS.md, .planning/codebase/TESTING.md, .planning/todos/pending/2026-12-20-drop-the-routing-line-and-restated-decisions-from-claude-cla.md, .planning/todos/completed/2026-12-20-drop-the-routing-line-and-restated-decisions-from-claude-cla.md</files>
  <precondition>The plan commit is on the branch `gsd/phase-4-claude-md-and-map-owners`, `origin/main` is fetched, and `git merge-base HEAD origin/main` is `067ab21d7660ce757f8aad6945b6271a5f15246a`, the base that every count and hash of the verify blocks was measured at; if it differs, stop and report.</precondition>
  <read_first>
    - .claude/CLAUDE.md, sections "Decision Precedence", "Build Rules" and "Working Rules" (after the marker `GSD:profile-end`)
    - .claude/skills/orchestrate-gsd/SKILL.md, the `description` (line 3) and section "Executor worktrees"
    - .claude/skills/ship-pull-request/SKILL.md, the `description` (line 3) and section "Leaving a worktree"
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md, section "Confirmation" and the amendment of 2026-12-21
    - .planning/todos/completed/2026-12-20-split-shipping-ci-triage-and-outside-changes-out-of-orchestr.md (the form of an Outcome)
  </read_first>
  <action>
<!-- planner-discipline-allow: Worktree procedures -->
Make the hand-written part of `.claude/CLAUDE.md` name its owners instead of restating them (D-01, D-02, D-03, D-07).

1. Confirm the two homes of the routing bullet before it goes (D-01): section "Executor worktrees" of
   `orchestrate-gsd` holds the dispatch with `isolation: "worktree"` and the merge back through
   `worktree.cleanup-wave`, and section "Leaving a worktree" of `ship-pull-request` holds the steps after a merge,
   whose `description` names leaving the worktree after the merge. If either section or that description clause is
   missing, stop and report; do not keep the bullet.
2. Apply E1-01 to E1-06 of the edit table with the Edit tool, each as one Edit (D-07). E1-01 deletes the bullet; its
   old text carries the first line of the next bullet, so no blank line is left. E1-02 replaces the body of Decision
   Precedence with the wording of D-02. E1-03 adds the merge-back trigger inside the one-line `description` of
   `orchestrate-gsd`; the description stays one line. E1-04 to E1-06 turn the three copies of the fixture rule into
   citations of Build Rules (D-03); the Build Rules bullet itself stays unchanged.
3. Regenerate `.claude/CLAUDE.md` with one plain run of the generator, as D-07 says. Against the merge base the file
   must then show only the two hand edits, the Architectural Constraints line that now comes from E1-04, and the
   `orchestrate-gsd` row of Project Skills with the new description, 5 added and 10 deleted lines in all; the verify
   block checks it through the line count and the hash of the hand-written part (D-07). Anything else: stop and
   report the diff.
4. Close the todo with `node "$T" todo complete 2026-12-20-drop-the-routing-line-and-restated-decisions-from-claude-cla.md`,
   then append O-1 of the edit table with the Edit tool, leaving the todo's text as it is.
5. Stage the seven paths of `<files>` with plain `git add`, each git command on its own (the pending todo path stages
   its deletion, UP-0033), never `.planning/STATE.md`. Commit:
   `docs(quick-261222-gpi): drop the routing bullet and restated decisions from CLAUDE.md`.
6. Run the verify block. Fix each finding at its root with no suppression or skipped step, and commit each fix.
  </action>
  <verify>
    <automated>F=.claude/CLAUDE.md; O=.claude/skills/orchestrate-gsd/SKILL.md; P=.claude/skills/ship-pull-request/SKILL.md; TD=2026-12-20-drop-the-routing-line-and-restated-decisions-from-claude-cla.md; FX='the test fixtures rule of Build Rules in `.claude/CLAUDE.md`'; W='Where a section between the GSD markers above conflicts with the Key Decisions in `.planning/PROJECT.md` or with `.planning/REQUIREMENTS.md`, the decisions and requirements win. The Key Decisions and requirements that the generated sections do not state are CICD-02, GH-05, GH-07, INFRA-09, INFRA-10, INFRA-11 and TEST-18.'; D=$(awk '/^## Decision Precedence$/{f=1;next} /^## /{f=0} f && NF' "$F"); G=$(awk '/^## Decision Precedence$/{exit} {print}' "$F"); test "$(printf '%s\n' "$D" | wc -l | tr -d ' ')" = 3 && test "$(printf '%s\n' "$D" | tr '\n' ' ' | grep -c -F "$W")" -ge 1 && test "$(printf '%s\n' "$D" | awk 'length($0)>120' | wc -l | tr -d ' ')" = 0 && test "$(grep -c -F -- '- **Worktree procedures.**' "$F")" = 0 && test "$(sed -n 3p "$O" | grep -c -F 'when merging the branch of an executor')" -ge 1 && test "$(grep -c -F 'worktree.cleanup-wave' "$O")" -ge 1 && test "$(sed -n 3p "$P" | grep -c -F 'leaving the worktree after the merge')" -ge 1 && test "$(grep -c '^## Leaving a worktree$' "$P")" -ge 1 && test "$(printf '%s\n' "$G" | grep -c -i 'hold only test helpers')" = 0 && test "$(awk '/^## Build Rules$/{f=1;next} /^## /{f=0} f' "$F" | grep -c -i 'hold only test helpers')" -ge 1 && test "$(cat .planning/codebase/ARCHITECTURE.md .planning/codebase/CONVENTIONS.md .planning/codebase/TESTING.md | grep -c -i 'hold only test helpers')" = 0 && test "$(grep -c -F "$FX" .planning/codebase/ARCHITECTURE.md)" -ge 1 && test "$(grep -c -F "$FX" .planning/codebase/CONVENTIONS.md)" -ge 1 && test "$(grep -c -F "$FX" .planning/codebase/TESTING.md)" -ge 1 && test "$(printf '%s\n' "$G" | grep -c -F "$FX")" -ge 1 && test -f ".planning/todos/completed/$TD" && test ! -e ".planning/todos/pending/$TD" && test "$(grep -c '^## Outcome$' ".planning/todos/completed/$TD")" -ge 1 && test "$(wc -l < "$F" | tr -d ' ')" = 550 && test "$(awk '/^## Decision Precedence$/{f=1} f' "$F" | shasum -a 256 | grep -c '^8fa7272feecd012c2d7d75b762af9ad616591aab2af2f599eda16569969fe0f4 ')" -ge 1 && mise x -- scripts/lint.sh claude-md claude-md-citations link-cycles editorconfig typos latin-script eol || exit 1
git merge-base HEAD origin/main
git diff --quiet origin/main...HEAD -- . ':(exclude).planning/quick/261222-gpi-the-hand-written-part-of-claude-claude-m' ':(exclude).claude/CLAUDE.md' ':(exclude).claude/skills/orchestrate-gsd/SKILL.md' ':(exclude).planning/codebase/ARCHITECTURE.md' ':(exclude).planning/codebase/CONVENTIONS.md' ':(exclude).planning/codebase/TESTING.md' ':(exclude).planning/todos/pending/2026-12-20-drop-the-routing-line-and-restated-decisions-from-claude-cla.md' ':(exclude).planning/todos/completed/2026-12-20-drop-the-routing-line-and-restated-decisions-from-claude-cla.md'</automated>
    <!-- non-empty lines of Decision Precedence: [HEAD=5 EXPECT==3 @067ab21d]; the joined lines hold the D-02 wording: [HEAD=0 EXPECT>=1 @067ab21d]; its lines over 120 columns: [HEAD=1 EXPECT==0 @067ab21d] -->
    <!-- Worktree procedures bullet in CLAUDE.md: [HEAD=1 EXPECT==0 @067ab21d] -->
    <!-- orchestrate-gsd description, merge-back clause: [HEAD=0 EXPECT>=1 @067ab21d] -->
    <!-- cleanup-wave step of Executor worktrees: [HEAD=1 EXPECT>=1 @067ab21d GUARD MUTATION: delete the merge-back step of section Executor worktrees] -->
    <!-- ship-pull-request description clause: [HEAD=1 EXPECT>=1 @067ab21d GUARD MUTATION: drop the leaving-the-worktree clause from the ship-pull-request description] -->
    <!-- its Leaving a worktree heading: [HEAD=1 EXPECT>=1 @067ab21d GUARD MUTATION: delete section Leaving a worktree of ship-pull-request] -->
    <!-- fixture rule stated before Decision Precedence (the generated part): [HEAD=1 EXPECT==0 @067ab21d] -->
    <!-- fixture rule stated in Build Rules: [HEAD=1 EXPECT>=1 @067ab21d GUARD MUTATION: delete the fixture bullet of Build Rules] -->
    <!-- fixture rule stated in the three map documents: [HEAD=3 EXPECT==0 @067ab21d] -->
    <!-- citation in ARCHITECTURE.md: [HEAD=0 EXPECT>=1]; in CONVENTIONS.md: [HEAD=0 EXPECT>=1]; in TESTING.md: [HEAD=0 EXPECT>=1]; in the generated part of CLAUDE.md: [HEAD=0 EXPECT>=1] -->
    <!-- completed todo file: [HEAD=absent EXPECT==present]; pending todo file: [HEAD=present EXPECT==absent]; its Outcome heading: [HEAD=error:2 EXPECT>=1] -->
    <!-- lint steps: claude-md equal, claude-md-citations reports names 21 (22 at the merge base, the bullet's name is gone), link-cycles no cycle; eol needs the committed tree -->
    <!-- line count of .claude/CLAUDE.md: [HEAD=555 EXPECT==550 @067ab21d]; hash of its hand-written part equal to the planned text: [HEAD=0 EXPECT>=1 @067ab21d] -->
    <!-- allowlist check, exit status of the last line: [HEAD=0 EXPECT==0 @067ab21d GUARD MUTATION: commit a change to .planning/STATE.md on the branch]; a gate or lint failure exits 1 through the first line -->
    <!-- dry run, the block run as a script: exit 0 at the Task 1 state; exit 1 with a failing gate, with a failing lint run, with a stray hand edit of another Working Rule and with a committed change to .planning/STATE.md; exit 1 at the merge base -->
  </verify>
  <done>The Worktree procedures bullet is gone and both of its triggers are in the skill descriptions; Decision
  Precedence holds the precedence rule and seven IDs; the fixture rule is stated once, in Build Rules, and cited by
  the three map documents and the regenerated Architectural Constraints line; `.claude/CLAUDE.md` equals what the
  generator writes; todo 1 is completed with its Outcome; the seven lint steps pass; one commit holds the task.</done>
</task>

<task type="auto">
  <name>Task 2: Name the owner of every version and copied value in the codebase map and record the rule in write-codebase-map, with todo 2 closed</name>
  <files>.planning/codebase/STACK.md, .planning/codebase/INTEGRATIONS.md, .planning/codebase/TESTING.md, .planning/codebase/CONVENTIONS.md, .planning/codebase/CONCERNS.md, .planning/codebase/ARCHITECTURE.md, .planning/codebase/STRUCTURE.md, .claude/skills/write-codebase-map/SKILL.md, .claude/CLAUDE.md, .planning/todos/pending/2026-12-20-name-catalog-keys-and-pin-files-instead-of-versions-in-map-d.md, .planning/todos/completed/2026-12-20-name-catalog-keys-and-pin-files-instead-of-versions-in-map-d.md</files>
  <precondition>Task 1 is committed.</precondition>
  <read_first>
    - .claude/skills/write-codebase-map/SKILL.md (sections 1 to 4; section 5 is added after the last line)
    - gradle/libs.versions.toml (the keys that D-04 names)
    - docs/tooling.md, section "Planned tools"
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt lines 35-60 (the bound constants and `HIGH_TIER_CLASSES`)
    - governance/dependency-licences.json lines 1-5 (its keys)
    - .claude/skills/verify-before-commit/SKILL.md (how to wait for the full lint run and what to report)
  </read_first>
  <action>
Replace every copied version and every other copied value in the map with its owner and record the rule for the next
refresh (D-04, D-05, D-06, D-07, D-08).

1. Apply E2-01 to E2-47 of the edit table with the Edit tool, each as one Edit, locating each old text by content.
   E2-01 to E2-21 are `STACK.md`, E2-22 to E2-25 `INTEGRATIONS.md`, E2-26 to E2-31 `TESTING.md`, E2-32 and E2-33
   `CONVENTIONS.md`, E2-34 to E2-39 `CONCERNS.md`, E2-40 `ARCHITECTURE.md`, and E2-41 adds section 5 to
   `write-codebase-map` (D-06). E2-42 and E2-43 are `STACK.md`, E2-44 `TESTING.md`, and E2-45 to E2-47 `STRUCTURE.md`
   (D-08); E2-13 already names the coverage bounds instead of the percentages. Leave the quoted upstream marker lines
   of `CONVENTIONS.md` word for word (D-05), and the tree characters of `STRUCTURE.md` as they are.
2. Regenerate `.claude/CLAUDE.md` with one plain run of the generator, as D-07 says. The generated changes must be the
   first lines of the changed `STACK.md` bullets in Technology Stack (the Markdown, Kover and Licensing lines among
   them), the ktfmt line of Conventions and the PostgreSQL line of Architecture; the generator also drops six blank
   lines of the Technology Stack and Conventions sections, which is its own output. Since the merge base that is 28
   added and 39 deleted lines (23 and 29 of them from this task); the verify block checks it through the line count
   and the hash of the hand-written part (D-07). Anything else: stop and report the diff.
3. Close the todo with `node "$T" todo complete 2026-12-20-name-catalog-keys-and-pin-files-instead-of-versions-in-map-d.md`,
   then append O-2 of the edit table with the Edit tool, leaving the todo's text as it is.
4. Stage the eleven paths of `<files>` with plain `git add`, each git command on its own (the pending todo path stages
   its deletion, UP-0033), never `.planning/STATE.md`. Commit:
   `docs(quick-261222-gpi): name the owner of each version and copied value in the codebase map`.
5. Run the verify block on the committed tree. The full `scripts/lint.sh` takes about six minutes (its `shell-tests`
   step about five): wait for it as `verify-before-commit` says. Qodana does not run, because no Kotlin or Gradle file
   changes. Fix each finding at its root with no suppression, baseline or skipped step, and commit each fix.
6. Write the SUMMARY with the ADR-0029 findings of D-07 and the output of the verify block; do not commit it.
  </action>
  <verify>
    <automated>TD=2026-12-20-name-catalog-keys-and-pin-files-instead-of-versions-in-map-d.md; A=$(mise x -- rg -n --no-heading '[0-9]+\.[0-9]+\.[0-9]+' .planning/codebase/ </dev/null | awk '!/UPSTREAM: UP-/ { split($0, p, ":"); t = substr($0, length(p[1]) + length(p[2]) + 3); while (match(t, /[0-9]+\.[0-9]+\.[0-9]+[-.A-Za-z0-9]*/)) { v = substr(t, RSTART, RLENGTH); if (v != "127.0.0.1" && v != "0.0.0.0") print p[1] ":" p[2] ":" v; t = substr(t, RSTART + RLENGTH) } }'); printf 'Gate A: %s\n' "$A"; B=$(mise x -- rg -o -n --no-heading -i '\b(jdk|node(\.js)?|postgres(ql)?|kotlin|ktfmt|(spring )?boot|community|level)\s+v?[0-9]+(\.[0-9x]+)*\b|:[0-9]+(\.[0-9]+)*(-[a-z]+)?@sha256' .planning/codebase/ </dev/null); printf 'Gate B: %s\n' "$B"; K=$(mise x -- rg -o -N --no-filename 'catalog (key|entry) `[a-z0-9-]+`' .planning/codebase/ </dev/null | sed 's/.*`\(.*\)`/\1/' | sort -u); X=$(printf '%s\n' "$K" | while IFS= read -r k; do grep -q "^$k = " gradle/libs.versions.toml || echo "$k"; done); printf 'Gate C missing: %s\n' "$X"; test -z "$A" && test "$(mise x -- rg -o --no-heading '[0-9]+\.[0-9]+\.[0-9]+[-.A-Za-z0-9]*' .planning/codebase/ </dev/null | wc -l | tr -d ' ')" = 9 && test -z "$B" && test "$(printf '%s\n' "$K" | grep -c .)" -ge 19 && test -z "$X" && test "$(grep -c -F '## 5. Name the owner of a version or a value' .claude/skills/write-codebase-map/SKILL.md)" -ge 1 && test "$(mise x -- rg -n --no-heading '[0-9]{4}\.\.[0-9]{4}' .planning/codebase/ </dev/null | wc -l | tr -d ' ')" = 0 && test "$(mise x -- rg -n --no-heading '[0-9]+ ?%' .planning/codebase/ </dev/null | wc -l | tr -d ' ')" = 0 && test "$(mise x -- rg -n --no-heading 'Apache-2\.0|MIT-0|BSD-[0-9]|EPL-[0-9]|MPL-[0-9]|GPL-' .planning/codebase/ </dev/null | wc -l | tr -d ' ')" = 0 && test "$(grep -c -F 'ADRs (`docs/adr/*.md`)' .planning/codebase/STACK.md)" -ge 1 && test "$(find docs/adr -name '0*.md' | wc -l | tr -d ' ')" -ge 1 && test "$(grep -c -F 'thresholds `ALL_LINE`, `ALL_BRANCH`, `HIGH_LINE` and `HIGH_BRANCH`' .planning/codebase/STACK.md)" -ge 1 && test "$(grep -c -F 'the bounds `HIGH_LINE` and `HIGH_BRANCH`' .planning/codebase/TESTING.md)" -ge 1 && test "$(grep -c -E 'const val (ALL|HIGH)_(LINE|BRANCH) =|val HIGH_TIER_CLASSES' build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt)" -ge 5 && test "$(grep -c -F 'holds the allowed and forbidden licences of dependencies' .planning/codebase/STACK.md)" -ge 1 && test "$(grep -c -E '"(allowed|forbidden|exceptions)":' governance/dependency-licences.json)" -ge 3 && test "$(grep -c -F '`docs/tooling.md` (Planned tools)' .planning/codebase/STACK.md)" -ge 1 && test "$(grep -c '^## Planned tools$' docs/tooling.md)" -ge 1 && test "$(grep -c -F 'lists pnpm, pack, trivy' .planning/codebase/STACK.md)" = 0 && test "$(awk 'length($0)>120' .planning/codebase/STACK.md | wc -l | tr -d ' ')" = 3 && test "$(awk 'length($0)>120' .planning/codebase/INTEGRATIONS.md | wc -l | tr -d ' ')" = 5 && test "$(awk 'length($0)>120' .planning/codebase/TESTING.md | wc -l | tr -d ' ')" = 19 && test "$(awk 'length($0)>120' .planning/codebase/CONVENTIONS.md | wc -l | tr -d ' ')" = 20 && test "$(awk 'length($0)>120' .claude/skills/write-codebase-map/SKILL.md | wc -l | tr -d ' ')" = 2 && test -f ".planning/todos/completed/$TD" && test ! -e ".planning/todos/pending/$TD" && test "$(grep -c '^## Outcome$' ".planning/todos/completed/$TD")" -ge 1 && test "$(wc -l < .claude/CLAUDE.md | tr -d ' ')" = 544 && test "$(awk '/^## Decision Precedence$/{f=1} f' .claude/CLAUDE.md | shasum -a 256 | grep -c '^8fa7272feecd012c2d7d75b762af9ad616591aab2af2f599eda16569969fe0f4 ')" -ge 1 && mise x -- scripts/lint.sh && mise x -- ./gradlew spotlessCheck --console=plain || exit 1
git merge-base HEAD origin/main
git diff --quiet origin/main...HEAD -- . ':(exclude).planning/quick/261222-gpi-the-hand-written-part-of-claude-claude-m' ':(exclude).claude/CLAUDE.md' ':(exclude).claude/skills/orchestrate-gsd/SKILL.md' ':(exclude).claude/skills/write-codebase-map/SKILL.md' ':(exclude).planning/codebase/ARCHITECTURE.md' ':(exclude).planning/codebase/CONVENTIONS.md' ':(exclude).planning/codebase/TESTING.md' ':(exclude).planning/codebase/STACK.md' ':(exclude).planning/codebase/INTEGRATIONS.md' ':(exclude).planning/codebase/CONCERNS.md' ':(exclude).planning/codebase/STRUCTURE.md' ':(exclude).planning/todos/pending/2026-12-20-drop-the-routing-line-and-restated-decisions-from-claude-cla.md' ':(exclude).planning/todos/completed/2026-12-20-drop-the-routing-line-and-restated-decisions-from-claude-cla.md' ':(exclude).planning/todos/pending/2026-12-20-name-catalog-keys-and-pin-files-instead-of-versions-in-map-d.md' ':(exclude).planning/todos/completed/2026-12-20-name-catalog-keys-and-pin-files-instead-of-versions-in-map-d.md'</automated>
    <!-- Gate A, three-part versions outside addresses and quoted markers: [HEAD=35 EXPECT==0 @067ab21d] -->
    <!-- Gate A positive control, raw three-part matches: [HEAD=44 EXPECT==9 @067ab21d]; a failed rg gives 0 and fails the gate -->
    <!-- Gate B, major-only, two-part and image-tag copies: [HEAD=20 EXPECT==0 @067ab21d] -->
    <!-- Gate C, distinct catalog keys named: [HEAD=5 EXPECT>=19 @067ab21d] -->
    <!-- Gate C, named keys missing from the catalog: [HEAD=0 EXPECT==0 @067ab21d GUARD MUTATION: misspell one catalog key in a STACK.md bullet] -->
    <!-- section 5 heading of write-codebase-map: [HEAD=0 EXPECT>=1 @067ab21d]; the Planned tools citation in STACK.md: [HEAD=0 EXPECT>=1 @067ab21d]; the copied list: [HEAD=1 EXPECT==0 @067ab21d] -->
    <!-- D-08 ADR and upstream record ranges in the map: [HEAD=3 EXPECT==0 @067ab21d]; percentages: [HEAD=4 EXPECT==0 @067ab21d]; licence identifiers of the policy: [HEAD=2 EXPECT==0 @067ab21d]; the rg of these three is proven to run by the Gate A positive control -->
    <!-- D-08 citation of docs/adr in STACK.md: [HEAD=0 EXPECT>=1 @067ab21d] -->
    <!-- D-08 ADR files under docs/adr: [HEAD=48 EXPECT>=1 @067ab21d GUARD MUTATION: move the ADR files out of docs/adr] -->
    <!-- D-08 bound constants named in STACK.md: [HEAD=0 EXPECT>=1 @067ab21d]; in TESTING.md: [HEAD=0 EXPECT>=1 @067ab21d] -->
    <!-- D-08 the five declarations in CoverageTiers.kt: [HEAD=5 EXPECT>=5 @067ab21d GUARD MUTATION: rename the HIGH_LINE constant of CoverageTiers.kt] -->
    <!-- D-08 the policy file named with what it holds in STACK.md: [HEAD=0 EXPECT>=1 @067ab21d] -->
    <!-- D-08 the allowed, forbidden and exceptions keys of governance/dependency-licences.json: [HEAD=3 EXPECT>=3 @067ab21d GUARD MUTATION: rename the forbidden key of the policy file] -->
    <!-- the Planned tools heading of docs/tooling.md: [HEAD=1 EXPECT>=1 @067ab21d GUARD MUTATION: rename the Planned tools heading of docs/tooling.md] -->
    <!-- STACK.md lines over 120 columns: [HEAD=3 EXPECT==3 @067ab21d GUARD MUTATION: join two wrapped lines of an edited STACK.md bullet] -->
    <!-- INTEGRATIONS.md lines over 120 columns: [HEAD=5 EXPECT==5 @067ab21d GUARD MUTATION: join two wrapped lines of the PostgreSQL bullet] -->
    <!-- TESTING.md lines over 120 columns: [HEAD=19 EXPECT==19 @067ab21d GUARD MUTATION: join two wrapped lines of the Kotest bullet] -->
    <!-- CONVENTIONS.md lines over 120 columns: [HEAD=20 EXPECT==20 @067ab21d GUARD MUTATION: join two wrapped lines of the ktfmt bullet] -->
    <!-- write-codebase-map lines over 120 columns: [HEAD=2 EXPECT==2 @067ab21d GUARD MUTATION: join two lines of section 5] -->
    <!-- completed todo file: [HEAD=absent EXPECT==present]; pending todo file: [HEAD=present EXPECT==absent]; its Outcome heading: [HEAD=error:2 EXPECT>=1] -->
    <!-- full lint: 17 steps, 17 passed, 0 failed, 0 skipped, 0 partial, as in the dry run; spotlessCheck: BUILD SUCCESSFUL -->
    <!-- line count of .claude/CLAUDE.md: [HEAD=555 EXPECT==544 @067ab21d]; hash of its hand-written part equal to the planned text: [HEAD=0 EXPECT>=1 @067ab21d] -->
    <!-- allowlist check, exit status of the last line: [HEAD=0 EXPECT==0 @067ab21d GUARD MUTATION: commit a change to governance/gsd-version on the branch]; a gate, lint or spotlessCheck failure exits 1 through the first line -->
    <!-- dry run, the block run as a script: exit 0 at the Task 2 state; exit 1 with a failing gate, with a failing lint run and with a committed change to the governed governance/gsd-version; exit 1 at the merge base -->
  </verify>
  <done>No map document copies a version (Gates A, B and C pass) or another owned value (no record range, coverage
  percentage or policy licence identifier, each owner named and present), `STACK.md` cites the Planned tools section
  of `docs/tooling.md`, section 5 of `write-codebase-map` records the rule, `.claude/CLAUDE.md` equals what the generator
  writes, todo 2 is completed with its Outcome, the full `mise x -- scripts/lint.sh` and
  `mise x -- ./gradlew spotlessCheck` pass, and the SUMMARY lists the ADR-0029 findings.</done>
</task>

</tasks>

<source_audit>
| Source item (task description, the two todos and their notes, work plan unit C9, orchestrator context) | Plan coverage |
|---|---|
| GOAL: the Worktree procedures bullet is gone, judged against the ADR-0029 amendment of 2026-12-21, nothing lost | D-01; Task 1 steps 1-2 (E1-01, E1-03) |
| Confirm the dispatch and merge back in orchestrate-gsd "Executor worktrees" and leaving a worktree in ship-pull-request; add a missing trigger to the description instead of keeping the routing line | D-01; Task 1 step 1, E1-03; the cleanup-wave, description and heading gates |
| GOAL: Decision Precedence keeps the precedence rule and names decisions and requirements by ID only | D-02 (the planner's wording); E1-02; the exact-text gate |
| GOAL: the test fixtures rule lives once, in Build Rules; the ARCHITECTURE.md line that fed the generated copy cites it | D-03; E1-04 to E1-06; the restatement and citation gates |
| GOAL: STACK.md, INTEGRATIONS.md and TESTING.md name the catalog key or pin file instead of each version | D-04; E2-01 to E2-31; Gates A, B and C |
| Copies that the gates found beyond the three named documents (CONVENTIONS.md, CONCERNS.md, ARCHITECTURE.md) | D-04; E2-32 to E2-40 |
| GOAL: cite docs/tooling.md instead of copying its planned-tools list | E2-20 and E2-04; the citation and absence gates |
| GOAL: write-codebase-map records that a map document names the owner of a version | D-06; E2-41; the section gate |
| Coordinator's revision 1: the ADR range in STACK.md names its owner, no range | D-08; E2-42 (and E2-45, E2-46 for the ranges in STRUCTURE.md); the range gate and the `docs/adr` gates |
| Coordinator's revision 2: the coverage thresholds in STACK.md name the file and the setting that define them | D-08; E2-13 (and E2-44 for the copy in TESTING.md); the percentage gate and the `CoverageTiers.kt` gates |
| Coordinator's revision 3: the licence list in STACK.md cites `governance/dependency-licences.json` | D-08; E2-43 (and E2-47 for the licences in STRUCTURE.md); the licence gate and the policy-file gates |
| A pending todo that covers one of the three | None: "Make LicencePolicy the one reader of the licence policy" covers the build-logic readers only (D-08) |
| GOAL: `.claude/CLAUDE.md` regenerated with generate-claude-md, hand edits only outside the markers | D-07; Task 1 step 3, Task 2 step 2; the claude-md step, the line count and the hash of the hand-written part |
| GOAL: both todos completed with an Outcome | Task 1 step 4 (O-1), Task 2 step 3 (O-2); the todo gates |
| Proof: the version grep finds only ports, line numbers, dates and dated records | D-05 (exclusions with reasons); Gate A and its positive control |
| Proof: `mise x -- scripts/lint.sh` passes every step, claude-md, claude-md-citations and link-cycles included | Task 2 verify (full run); Task 1 runs the named steps |
| Proof: `mise x -- ./gradlew spotlessCheck` passes | Task 2 verify |
| Todo 1 notes of 2026-12-21 and 2026-12-22 (the amendment, ship-pull-request now holds leaving a worktree) | D-01 |
| Todo 2 owners: catalog, wrapper properties, `governance/gsd-version`, workflow action pins | D-04 (the last three have no copy left); E2-41 names them |
| Single plan, two tasks, one per todo, tracer first; sonnet executor in a worktree; STATE.md left to the orchestrator | Task 1 `type="tracer"`, Task 2; D-07 |
| Every gate's base from `git merge-base HEAD origin/main`; `rg` with `</dev/null`; locate text by content | D-07; the verify blocks |
| A version gate states what it excludes and why | D-05 |
| No touched path is governed | D-07; the allowlist check that ends both verify blocks |
| Plan checker round 1: a failed gate must fail the block; `$T` resolved in D-07; numstat and governed paths checked | D-07 (verify blocks, `$T`, CLAUDE.md as a whole); the first lines that exit 1 on any failed gate and the allowlist last lines, proven by the mutations recorded in the verify blocks |
| REQ AIDEV-02, AIDEV-03, INFRA-09 | AIDEV-02: the project skills `orchestrate-gsd` and `write-codebase-map`; AIDEV-03: the committed `.claude/CLAUDE.md`; INFRA-09: the one place of each version, which the map now cites |
| The copy of the 120-column limit | Out of scope: the pending todo "Make maxLineWidth the one owner of the line width" covers it; named in the SUMMARY (D-07) |
| The text of the fixture rule in the governed `checkTestFixtures` sources | Out of scope: the check's own message and description are the enforcement of the rule, not a restated rule (D-07) |
</source_audit>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| hand-written `.claude/CLAUDE.md` to every session | Its rules steer every agent; a deleted rule or a weakened precedence sentence changes what agents do |
| skill descriptions to Claude Code skill loading | A procedure whose trigger is not in its description is not loaded when it is needed |
| map documents and skills to the generated sections of `.claude/CLAUDE.md` | Every session reads the generated text; a hand edit inside the markers drifts from its source |
| map documents to planners and executors | A map that names a wrong owner sends an agent to the wrong file for a version |
| completed todos to readers of the history | An Outcome states what happened; a missing one hides it |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261222-gpi-01 | Denial of service | the merge-back and leave-worktree procedures, lost with the routing bullet | medium | mitigate | D-01; Task 1 step 1 confirms both sections first; the verify gates require the merge-back clause in the `orchestrate-gsd` description, its cleanup-wave step, the `ship-pull-request` clause and its section |
| T-261222-gpi-02 | Elevation of privilege | Decision Precedence: a rewording that lets the generated sections win over the Key Decisions or drops a decision ID | medium | mitigate | D-02; the exact-text gate over the whole section, which keeps "the decisions and requirements win" and all seven IDs |
| T-261222-gpi-03 | Tampering | the generated sections of `.claude/CLAUDE.md` edited by hand | medium | mitigate | D-07: one plain `generate-claude-md` run per task; the `claude-md` step; the line count and the hash of the hand-written part in both verify blocks; the deny hook of ADR-0028 |
| T-261222-gpi-04 | Tampering | a governed path changed without the author's label | low | mitigate | No touched path is governed (D-07); Edit tool only, so a hook could ask; the allowlist check that ends both verify blocks exits 1 when the branch changes any path outside the plan's list |
| T-261222-gpi-05 | Spoofing | a replaced version or value that names an owner which does not exist (a catalog key the catalog lacks, a constant `CoverageTiers.kt` lacks, a key the policy file lacks) | low | mitigate | Gate C fails on any named key that is not a key of `gradle/libs.versions.toml`; the D-08 guards require the ADR files, the five declarations of `CoverageTiers.kt` and the three keys of the policy file |
| T-261222-gpi-06 | Repudiation | a todo closed without its Outcome | low | mitigate | The todo gates of both tasks require the completed file and one `## Outcome` heading |
| T-261222-gpi-SC | Tampering | npm/pip/cargo installs | low | accept | The plan installs no package, so no legitimacy checkpoint is needed |
</threat_model>

<verification>
- Task 1: the routing bullet is gone and both triggers are in the skill descriptions, Decision Precedence equals the
  D-02 wording, the fixture rule is stated once and cited three times in the map, and the seven lint steps pass.
- Task 2: Gates A, B and C pass, no record range, coverage percentage or policy licence identifier remains and each
  owner exists, the skill has section 5, STACK.md cites the Planned tools section, the full lint run and
  `spotlessCheck` pass, and both todos are completed with an Outcome.
</verification>

<success_criteria>
- The hand-written part of `.claude/CLAUDE.md` holds no routing line and no restated decision, and the fixture rule
  has one statement.
- A grep for three-part versions over `.planning/codebase/*.md` finds only the addresses of port bindings and the quoted
  upstream markers, and the map holds no copied record range, coverage bound or licence list.
- `mise x -- scripts/lint.sh` passes every step and `mise x -- ./gradlew spotlessCheck` passes.
- Both todos are completed with an Outcome; `.planning/STATE.md` is unchanged on the branch.
</success_criteria>

<output>
Create `.planning/quick/261222-gpi-the-hand-written-part-of-claude-claude-m/261222-gpi-SUMMARY.md` when done
</output>

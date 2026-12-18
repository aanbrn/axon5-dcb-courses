---
phase: quick-261217-kez
plan: 01
subsystem: docs
tags: [adr-0029, adr-0014, claude-code-skills, spike-findings, vendored-skills]
requires:
  - phase: ADR-0029
    provides: rule 2 (one owner, no copy) and the review question applied to three skills
  - phase: ADR-0014
    provides: the rule that a vendored skill changes only in its marked project note, proved by the pinned blob
provides:
  - project notes of dependency-conflict-resolver and spring-context-di-reasoning that point at the owners of their rules and restate none
  - the spike-findings skill with requirements, index and four references that cite the owning ADRs instead of restating their decisions
  - the three todos closed with Outcome notes
affects: [.claude/skills/dependency-conflict-resolver, .claude/skills/spring-context-di-reasoning, .claude/skills/spike-findings-axon5-dcb-courses, docs/tooling.md]
actuals:
  tokens: 10300
  tasks: 3
  commits: 3
tech-stack:
  added: []
  patterns: [a rule is cited by its owner's ADR ID and section or bullet name, a spike fact stays word for word, a kept snippet that differs from its ADR carries a lead sentence saying the ADR wins]
key-files:
  created: []
  modified:
    - .claude/skills/dependency-conflict-resolver/SKILL.md
    - .claude/skills/spring-context-di-reasoning/SKILL.md
    - .claude/skills/spike-findings-axon5-dcb-courses/SKILL.md
    - .claude/skills/spike-findings-axon5-dcb-courses/references/decision-capture-and-retries.md
    - .claude/skills/spike-findings-axon5-dcb-courses/references/kotlin-ids-tags-serialization.md
    - .claude/skills/spike-findings-axon5-dcb-courses/references/axon-server-runtime.md
    - .claude/skills/spike-findings-axon5-dcb-courses/references/container-images.md
    - .planning/todos/completed/2026-12-14-make-the-dependency-conflict-resolver-skill-follow-adr-0029.md
    - .planning/todos/completed/2026-12-14-make-the-spike-findings-skill-follow-adr-0029.md
    - .planning/todos/completed/2026-12-14-make-the-spring-context-di-reasoning-skill-follow-adr-0029.md
key-decisions:
  - "The rule on proxyBeanMethods and the Kotlin Spring plugin has one owner, .planning/codebase/CONVENTIONS.md, with two pointers (the spring note and the What to Avoid bullet of the kotlin-ids-tags-serialization reference)"
  - "The spike-findings references point at the ADRs instead of becoming a dated snapshot; the four stale copies become citations of their current owners, never corrected copies"
  - "Edits go into the skill files only, never into .planning/spikes/ or sources/, which are records and code copies"
requirements-completed: []
duration: about 45 min
completed: 2026-12-17
status: complete
plan_head_before: 827f9df10e1ebaa86411f36bc9fa58e0f0c709a9
plan_head_after: bb065b37e470a8687a173eebc52403b5905dd9f2
commits: 3
---

# Phase quick-261217-kez Plan 01: Make three project skills follow ADR-0029 Summary

**The two vendored skills now carry a project note that names only where the skill yields and where it does not apply, and the spike-findings skill cites the ADRs that own the capture, retry, serialization, runtime and image decisions while every fact, error message, measurement and snippet the spikes proved stays word for word.**

## Performance

- **Duration:** about 45 min
- **Completed:** 2026-12-17
- **Tasks:** 3 of 3
- **Files modified:** 7 skill files and 3 todos (moved), plus this SUMMARY

## Accomplishments

- The dependency note names the Key Decisions of `.planning/PROJECT.md` as the owner of version ownership and drops the
  restated catalog rules, the roadmap fact about dependency locking and the mise command.
- The spring note names the rule on `proxyBeanMethods` and the Kotlin Spring plugin by its owner,
  `.planning/codebase/CONVENTIONS.md`, and drops the restated rule, the pointer to the spike reference and to a KDoc,
  and the restated verification steps.
- Each vendored file without its note still hashes to the pinned blob of
  `config/agent-skills/kotlin-backend-agent-skills.properties` (ADR-0014).
- The spike-findings `SKILL.md` and its four references replace every restated decision with a citation of its owner,
  and four stale copies (the classic image store, the retry in Axon's own chain, the Jackson mix-ins, the `env_file`
  token) became citations of what the owners say today.
- The three todos are in `.planning/todos/completed/` with one Outcome note each.

## Task Commits

1. **Task 1: project notes of the vendored skills** - `405f533a` (docs)
2. **Task 2: citations in the spike-findings skill** - `02a56015` (docs)
3. **Task 3: close the three todos** - `bb065b37` (docs)

The SUMMARY is not committed (the orchestrator commits it). No `fix(261217-kez)` commit was needed.

## Decisions Made

Plan decisions D-A to D-H applied as written. One executor choice: the commit trailer names the model that ran the
work, `Co-Authored-By: Claude Sonnet 5.5 <noreply@anthropic.com>`, as the attribution reminder of the session says,
where the dispatch text named another model.

## Citations and owners

Lines are those of the base revision `714f74af`. "Note" is the project note between the markers.

### dependency-conflict-resolver (`SKILL.md`, note)

| Base lines | Restated rule by subject | Owner and label cited | New text in short |
| --- | --- | --- | --- |
| 7-8 | the ADRs and the spike-findings skill win | kept: this is the yield point | adds the Key Decisions of `.planning/PROJECT.md` to the winners |
| 8-12 | the version authority: catalog through `:platform`, no version in a module script, a family or one library ahead of Spring Boot's BOM, one release train | Key Decisions of `.planning/PROJECT.md` (rows "Single source of truth for versions per ecosystem" and "Any dependency whose version a BOM manages ... may move ahead of that BOM") | "those Key Decisions say which layer owns a version and when a library may move ahead of a BOM" |
| 12-13 | locking and `verification-metadata.xml` arrive in Phase 6 | the roadmap | dropped, the skill needs it at no step |
| 13 | run Gradle through mise with `--console=plain` | `verify-touched-modules` skill | "Run Gradle and confirm a fix as the `verify-touched-modules` skill says" |
| 13-14 | a GSD agent's output format replaces the Output Contract | kept: this is where the skill does not apply | unchanged wording |

### spring-context-di-reasoning (`SKILL.md`, note)

| Base lines | Restated rule by subject | Owner and label cited | New text in short |
| --- | --- | --- | --- |
| 7 | the ADRs and the spike-findings skill win | kept: yield point | unchanged |
| 7-11 | the services set `proxyBeanMethods = false` and do not add the Kotlin Spring plugin, with a pointer to the spike reference and to a KDoc | `.planning/codebase/CONVENTIONS.md`, the rule on `proxyBeanMethods` and the Kotlin Spring plugin | named by owner and rule, never by line: "which every fix of a wiring failure keeps" |
| 11 | `project-context-ingestion` is not installed | kept: where the skill does not apply | unchanged |
| 11-14 | run Gradle through mise, the scoped checks, no suppression or baseline | `verify-touched-modules` skill | "Run Gradle and confirm a fix as the `verify-touched-modules` skill says" |
| 13-14 | a GSD agent's output format replaces the Output Contract | kept | unchanged |

### spike-findings (`SKILL.md`)

| Base lines | Restated rule by subject | Owner and label cited | New text in short |
| --- | --- | --- | --- |
| 24-25 | capture through the `EventStorageEngine` decorator, retries handling-side | ADR-0006 and ADR-0024 | "Decision-record capture follows ADR-0006, and conflict retries follow ADR-0024." |
| 26-27 | colima DNS and the classic image store (stale: the workaround was removed) | ADR-0008, section Local prerequisites | "The local Docker prerequisites follow ADR-0008 (section Local prerequisites)." |
| 36-39 | the four key findings of the index | ADR-0011 and ADR-0005, ADR-0006 and ADR-0024 and ADR-0026, ADR-0007, ADR-0008 | each row says what the reference holds and which ADR owns the decisions |

### spike-findings, `references/decision-capture-and-retries.md`

| Base lines | Restated rule by subject | Owner and label cited | New text in short |
| --- | --- | --- | --- |
| 5-6 | decorator choice and handling-side retry | ADR-0006, ADR-0024 | one citation bullet |
| 10-11 | decorator on `EventStorageEngine` | ADR-0006 (the chosen seam) | "the seam that ADR-0006 chose" |
| 17-20 | how often the engine reads the conflicting event, re-raise of the failure | ADR-0006, bullet The conflicting event | citation; the `source(...)` recipe stays |
| 23-24 | attempt numbering per command identifier | ADR-0006, bullet Retries | "follows ADR-0006 (bullet Retries)" |
| 25-26 and 39-49 | retry placement and policy, the own `ConflictRetryingCommandBus` (stale: the retry runs in the project's decorator, not in Axon's chain), UP-0026 and UP-0021 | ADR-0024 (Placement, policy and the decorator that runs the retry) and the Removal criteria of UP-0026 | "ADR-0024 owns its placement, its policy and the decorator that runs it"; the UP-0026 link stays; a lead sentence says the snippet is the placement the spike verified with Axon's chain |
| 50-51 | wiring through one enhancer bean | ADR-0006, bullet Capture | "follows ADR-0006 (bullet Capture)" |
| 52-54 | the permanent test | ADR-0006, Confirmation | citation; the 12-subscription observation (42 attempts, 30 conflicts, maximum 4) stays |
| 58-63 | Variant B and `ConflictDiagnosingEventStorageEngine` | ADR-0006, Pros and Cons of the Options and bullet The conflicting event | two citation bullets |
| 64-66 | Axon's default retry placement and the AXONIQ-4005 text | ADR-0024, Pros and Cons of the Options (UP-0003) | citation; `DECORATION_ORDER = MIN+1000` stays |
| 69-71 | what a creation slice sources | ADR-0026, bullet Creation slices | "says what a creation slice sources instead"; the `AppendCondition.none()` fact stays |

### spike-findings, `references/kotlin-ids-tags-serialization.md`

| Base lines | Restated rule by subject | Owner and label cited | New text in short |
| --- | --- | --- | --- |
| 5-6 | the D-03..D-10 decisions of `02-CONTEXT.md` | ADR-0007 | "ADR-0007 owns its decisions" |
| 10, 14-15 | own TypeID codec, UUIDv7 generation and clock | ADR-0007, ADR-0025 | "own implementation as ADR-0007 decides", "the one generator that ADR-0007 and ADR-0025 decide" |
| 16 | D-06/D-09 | ADR-0007 | heading cites ADR-0007 |
| 29 | `KotlinTagResolver` registered as the `TagResolver` | ADR-0007, bullet `KotlinTagResolver` | citation |
| 49-55 | message names and versions; one Jackson module and where `@JsonTypeInfo` sits (stale: a mix-in per sealed result) | ADR-0042, bullet Message names and versions; ADR-0007, section Serialization | citations; the `SimpleModule` recipe stays |
| 56, 65-66 | entities register with `UUID`, `axon-kotlin` on the classpath | ADR-0007, bullets Entities register with `UUID` and `axon-kotlin` | citation |
| 67-69 | the permanent tests | ADR-0007, Confirmation | "names them" |
| 73-84 | tag resolver, entity-ID, sealed-result and TypeID-library findings, the `proxyBeanMethods` rule | ADR-0007 (four bullets); `.planning/codebase/CONVENTIONS.md` (rule on `proxyBeanMethods` and the Kotlin Spring plugin) | citations; the observed error texts that the ADR bullets do not hold stay |
| 93 | `checkNotNull(x) { ... }` for a value that must be present | `.planning/codebase/CONVENTIONS.md`, rule on `!!` | "as the rule on `!!` ... says" |

### spike-findings, `references/axon-server-runtime.md`

| Base lines | Restated rule by subject | Owner and label cited | New text in short |
| --- | --- | --- | --- |
| 6 | colima DNS and the classic image store | ADR-0008, section Local prerequisites | one citation bullet |
| 10 | service definition and digest pin | ADR-0011 (section The runtime) and ADR-0005 | the YAML stays as the spike verified it; a lead sentence says the ADRs decide the project's service and win |
| 32 | clients need no hostname tricks | ADR-0011, bullet DCB context without an init container | citation |
| 39-41 | the 12-hour window, its reset on restart, the Platform token | ADR-0005 | "ADR-0005 owns" |
| 47-52, 57 | an empty token (stale: an `env_file` line), the init container, the random hostname | ADR-0005, bullet Absent, not empty; ADR-0011, bullet DCB context without an init container | citations; the failing line `AxoniqConsoleCoordinationService.kt:69` stays |
| 64-65 | token format and variable | ADR-0005, bullet The token | citation; the `@ConfigurationProperties` fact stays |

### spike-findings, `references/container-images.md`

| Base lines | Restated rule by subject | Owner and label cited | New text in short |
| --- | --- | --- | --- |
| 5 | colima DNS and the classic image store | ADR-0008, section Local prerequisites | one citation bullet |
| 10-11 | Boot image settings | ADR-0008, section Boot images | lead sentence: ADR-0008 owns the settings and wins where the snippet differs |
| 31-50 | frontend build, `nginx.conf`, health checks, env defaults, pins | ADR-0008, sections Frontend image and Boot images (INFRA-09, INFRA-17, RES-07) | one citation per step; the sample file path stays |
| 54-63, 65, 67 | `BPE_DEFAULT_JAVA_TOOL_OPTIONS`, the OOM flag, thc probes, generated nginx config, the tiny run image, the sample `mime.types`, the `pack` CLI | ADR-0008, sections Boot images and Frontend image, and Pros and Cons of the Options | citations; the "No buildpack groups passed detection" text and the 404 observation stay |
| 71-78 | colima DNS and the Docker 29 image store (stale: the workaround was removed) | ADR-0008, section Local prerequisites, UP-0011 and UP-0012, and the `doctor` checks | one citation bullet |
| 80-82 | the SSE guarantee | ADR-0008, section Frontend image | "says why `off` stays and what was not exercised" |

### The four stale copies and what the owners say today

| Copy | What the owner says today |
| --- | --- |
| classic image store with `containerd-snapshotter: false` (SKILL.md, two references) | ADR-0008 (Local prerequisites): both image stores are accepted, the containerd store needs Docker 29.9.0 or newer, the workaround was removed |
| retry in Axon's own chain at order `MIN+10` | ADR-0024 (update of 2026-12-17): the project's own decorator runs the retry until the Removal criteria of UP-0026 are met |
| a Jackson mix-in per sealed result | ADR-0007 (bullet Sealed results carry `@JsonTypeInfo`): the annotation sits on the sealed interface |
| the token through an optional `env_file` | ADR-0005 (bullet Absent, not empty): the variable is passed as a bare list entry and must be absent, not empty |

## Kept working knowledge

No other artifact holds these, because the spikes measured them and the ADRs do not state them (D-D).

- decision-capture-and-retries: the `source`/`appendEvents` recipe with `ConsistencyMarker.RESOURCE_KEY`, the
  per-`ProcessingContext` accumulator, the retry snippet with `ExponentialBackOffRetryPolicy(5)`, the plain retry policy
  trap, one-thread concurrency tests, the `APPEND_EVENTS` phase value, the decorator orders and the 12-subscription
  observation.
- kotlin-ids-tags-serialization: the TypeID prefix regex and vectors, the value class and `KotlinTagResolver` code, the
  observation that `@EventTag` lands on the field, `data object` deserialisation, the entity registration snippet, the
  error texts, the compiler-flag constraints, the value-class ABI note.
- axon-server-runtime: the YAML service definition, the update-checker variable, the health check, the `/dev/tcp` trap,
  the `dcbContext` report, qualifying `EventStorageEngine` by name, the unenforced application limit, the
  `TerminalEventMessage` entry and `withDcbContext(true)`.
- container-images: the `bootBuildImage` snippet and its measurements (350 MB, 1.5 s, `-Xmx302955K`), the traps of
  `uwsgi_temp_path`/`scgi_temp_path` and `builder-jammy-base`, the memory calculator, the build times and the
  `BPE_PREPEND_JAVA_TOOL_OPTIONS` form.
- The notes keep their two yield points: the winners over the skill and the places where it does not apply
  (`project-context-ingestion`, the Output Contract).

## Regeneration by the spike wrap-up

The spike wrap-up (`.claude/gsd-core/workflows/spike-wrap-up.md`) filters out the spikes that the skill's metadata lists
as processed (001 to 005, all of them), rewrites a reference only when a newly wrapped spike joins its feature area, and
scopes the requirements of `SKILL.md` to the idea keys of the spikes it wraps. So these edits survive a later wrap-up, as
the earlier hand edits of commits b34300d5, 84985292 and 3cd4b470 did. The edits are in the skill files only; the spike
records under `.planning/spikes/` and the copies under `sources/` are untouched (D-C). An agent that wraps a new spike
into one of these four areas keeps the citations of the owning ADRs and adds the new spike's facts, never a new copy of
a decision.

## ADR-0029 review

| Skill | 1. One purpose, one reason to change | 2. No rule written only here, copied by no other artifact | 3. Every link points to an owner, none back, none a mere mention |
| --- | --- | --- | --- |
| dependency-conflict-resolver | Yes: diagnose Gradle and Spring classpath conflicts; it changes with the upstream skill and the project note changes only with the owners it cites. | Yes: the note states no rule. The note's pointers name the owners. | Yes: the note points to the ADRs, the spike-findings skill, the Key Decisions of `.planning/PROJECT.md` and `verify-touched-modules`; none of them links back to this skill. |
| spring-context-di-reasoning | Yes: diagnose Spring context startup failures. | Yes: the `proxyBeanMethods` rule has one owner and this note and the spike reference are its two pointers. | Yes: pointers go to `.planning/codebase/CONVENTIONS.md`, the spike-findings skill and `verify-touched-modules`; no back link. |
| spike-findings-axon5-dcb-courses | Yes: the proven facts of five spikes for the builder; it changes when a spike is wrapped. | Yes: the reverse `git grep -n -F` of "AXONIQ_UPDATE_CHECKER_DISABLED", "forceReconnectThroughServers", "uwsgi_temp_path", "builder-jammy-base", "MissingEntityStrategy.FAIL", "Xmx302955K", "fake tokens", "plain retry policy" and "dispatch from one thread" outside the skills, the planning history, the spikes and `docs/upstream/` finds only `AXONIQ_UPDATE_CHECKER_DISABLED`: the compose file, the Axon Server test environment and `courses.test-suites.gradle.kts` apply it (a use, not a copy), `.planning/codebase/INTEGRATIONS.md:23` describes it (a finding for sibling 261217-key, not fixed here) and ADR-0025:226 mentions it as an example. | Yes: references point to ADR-0005, ADR-0006, ADR-0007, ADR-0008, ADR-0011, ADR-0024, ADR-0025, ADR-0026 and ADR-0042, to `.planning/codebase/CONVENTIONS.md` and to the UP-0026 record; none of those names a rule of this skill, and `link-cycles` reports no cycle. |

No answer was "no", so no fix commit was needed. A "no" would be a finding, never a verdict on clarity.

## Deviations from Plan

None - plan executed exactly as written.

The edit-map anchor of base lines 64-66 of the retry reference quotes the start of line 66 differently from the line
itself (it ends on the AXONIQ-4005 line); the replaced text was the three base lines the map lists, and the gate
confirms the result.

## Issues Encountered

None.

## Notes for the orchestrator

- No governed path changed. `.claude/CLAUDE.md` and `.planning/STATE.md` are unchanged. No skill description changed,
  so the Project Skills table is not regenerated.
- The pointers name `.planning/codebase/CONVENTIONS.md` by file and rule, never by line. Sibling 261217-key must keep
  the rule on `proxyBeanMethods` and the Kotlin Spring plugin, and the rule on `!!`, in that file, or repoint the two
  pointers (the spring note and the `kotlin-ids-tags-serialization` reference).
- The dependency note relies on the Key Decisions rows "Single source of truth for versions per ecosystem" and "Any
  dependency whose version a BOM manages ... may move ahead of that BOM" of `.planning/PROJECT.md`. Sibling 261217-kf2
  does not edit them.
- Findings with their owners, none edited here:
  - `docs/tooling.md` lines 920-921 (the verdict table) still say that the spring note keeps the services free of the
    Kotlin Spring plugin and `proxyBeanMethods = false`, and that the dependency note names the only version authority;
    the notes now point to their owners instead (for siblings 261217-kf1 or 261217-kf3, which edit that page).
  - `docs/adr/0014-claude-code-skills-and-mcp-servers.md` lines 114-119 give the reason for the project notes (the
    `proxyBeanMethods = false` trap, the Kotlin Spring plugin, versions set outside `:platform`). They state why the
    notes exist, not a rule the notes copy, so they are left as they are.
  - `.planning/codebase/INTEGRATIONS.md:23` describes the update-checker variable that the runtime reference keeps
    (for sibling 261217-key).
  - `.planning/STATE.md` lines 155-157 still list the three todos under `pending/`; the batch completion updates them.
- Every other citation of the three skills outside them is in the list of the plan and unchanged in meaning
  (`.claude/CLAUDE.md` rows, `.gitignore`, `REQUIREMENTS.md`, `config.json`, `governance/gsd-config-policy.json`,
  `NOTICE`, `REUSE.toml`, `_typos.toml`, the pin file, `renovate.json5`, ADR-0004, `scripts/doctor.sh`,
  `scripts/test-doctor.sh`, the DCB skill README, `docs/upstream/0034`). No file outside the skills cites a line or a
  step of the four references.
- The SUMMARY is not committed.

## Verification

Every command ran from the worktree root through `mise x --`. Gate scripts are in the private scratchpad of the run.

| Command | Result | Commit |
| --- | --- | --- |
| Task 1 gate: strip-and-hash of both vendored files against the pin file, one begin and one end marker with the begin marker on line 5, note lines with the quote prefix and at most 120 columns, the joined note equal to the planned text | `NOTE-GATE-OK` | `405f533a` |
| `mise x -- ./gradlew spotlessCheck --console=plain -q` and `mise x -- scripts/lint.sh link-cycles typos latin-script editorconfig` after Task 1 | exit 0; 4 lint steps passed; link-cycles "118 dependencies from 200 links between 78 artifacts, no cycle" | `405f533a` |
| Task 2 gate: every new citation phrase present, every kept fact present, every restated copy absent, headings and tags equal the base, no file with more long lines than the base, description unchanged, every cited ADR label present once | `CONTENT-GATE-OK` | `02a56015` |
| `mise x -- ./gradlew spotlessCheck --console=plain -q` and `mise x -- scripts/lint.sh link-cycles typos latin-script editorconfig` after Task 2 | exit 0; 4 lint steps passed; link-cycles "118 dependencies from 201 links between 78 artifacts, no cycle" | `02a56015` |
| Task 3 gate (each todo in `completed/` and gone from `pending/`, one Outcome note with the three names, one rename with no deleted line, at least 3 commits of the item, no file changed outside the plan, SUMMARY status and six headings) | `SCOPE-GATE-OK` | `bb065b37` |
| `mise x -- ./gradlew spotlessCheck --console=plain -q` and the full `mise x -- scripts/lint.sh` on the committed tree | exit 0; `lint summary: 14 steps, 14 passed, 0 failed, 0 skipped, 0 partial` (shell-tests 70 passed, 0 failed) | `bb065b37` |

No Kotlin or Gradle file changed, so `scripts/qodana.sh` and the module checks did not run (section 3 of
`verify-touched-modules`).

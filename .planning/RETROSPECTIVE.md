# Project Retrospective

_A living document updated after each milestone. Lessons feed forward into future planning._

## Milestone: v1.0 — Interim review after phases 1-3

**Shipped:** not yet; interim review dated 2026-12-14 | **Phases:** 3 of 13 | **Plans:** 84 | **Sessions:** not recorded

This section looks back at phases 1-3 before Phase 4 is planned, so that the planner can reuse what worked and avoid
what cost time. The author decides what changes because of it. At milestone end, GSD adds the final v1.0 section before
"Cross-Milestone Trends" and leaves this one in place.

Sources: 773 learnings extracted from every plan, summary, verification, UAT and review disposition of the three phases
(157 not yet recorded by any owner, 395 already recorded, 177 history, 44 superseded), the author's feedback memories,
`.planning/ROADMAP.md`, `.planning/STATE.md` and `git log` on `main`. The 155 unrecorded learnings that future plans
need stay in the phase `LEARNINGS.md` files, each with the owner it should move to.

### What Was Built

- **Phase 1, Repository, Build & CI Foundation** (21 plans, squash-merged 2026-11-22 as `2717e341`): `build-logic`
  convention plugins, the `:platform` module and the version catalog, formatting of every artifact type, detekt and
  Dokka, tools pinned through mise, CI with SHA-pinned actions, Renovate, the governance gate over governed paths and
  GitHub settings as code. Plans 01-15 to 01-21 were added after the first review and UAT.
- **Phase 2, Runtime Infrastructure & DCB Spikes** (31 plans, 8 of them UAT gap closures, squash-merged 2026-11-25 as
  `9ae2d94b`): Axon Server with DCB and PostgreSQL in compose from catalog images, three JVM test suites with
  Testcontainers singletons, contracts modules with TypeID IDs, the decision-capture decorator and conflict retry,
  Konsist architecture rules, the licence allowlist, `doctor`, upstream records UP-0001 to UP-0013 and ADR-0005 to
  ADR-0014.
- **Phase 3, Command Walking Skeleton** (32 plans, 7 of them UAT gap closures, squash-merged 2026-12-01 as `d1cfa670`):
  the command service with four slices (register student, create course, subscribe, unsubscribe), each with one narrow
  decision model, typed rejections, idempotency inside the decision, bounded conflict retry with a typed overload,
  decision records as diagnostic events, a 40-way last-seat race on Axon Server, the event catalogue with golden files,
  tiered Kover coverage, Event Modeling pages, ADR-0017 and ADR-0020 to ADR-0026.
- **Around the phases:** `main` has 164 commits from 2026-11-20 to 2026-12-14 (110 from project branches, 54 from
  Renovate). `.planning/STATE.md` lists 221 quick tasks from 2026-11-21 to 2026-12-14; 128 of them are dated 2026-12-02
  or later, after the Phase 3 merge. Among those: type-resolved identifier rules (#157), the `writing-for-readers` skill
  (#156), project memory turned into procedures with a knowledge reconciliation step (#132) and the codebase map for
  Phase 4 (#72).

### What Worked

Six causes made execution smooth:

1. **Thin end to end first.** Every phase opened with a tracer plan and most plans with a tracer task, then the rest was
   written test-first. A STOP rule in plan 01-21 made the executor stop on unexpected RED results three times, so the
   orchestrator corrected the plan instead of the executor improvising.
2. **Gates proven to bite, never silenced.** Negative TestKit tests per gate, guard-mutation acceptance criteria,
   recorded mutation runs and a temporary 99 % coverage bound showed each gate fails on a violation. Every detekt,
   Spotless and editorconfig finding in new code was fixed in code; 13 Phase 3 summaries list such fixes and none added
   a suppression.
3. **Proofs on the real infrastructure.** Races ran on Axon Server with barriers instead of timing (the 12-way name
   race, the 40-way capacity race, the same-key races), and the author accepted the concurrency prohibitions at UAT
   test 118. Running on the wire is also what showed that Axon Server delivers command payloads as bytes, which the
   planned object-based idempotency design missed.
4. **Upstream defects made visible.** Every Axon and tooling defect got a record and an `UPSTREAM:` marker that a build
   check keeps consistent (ADR-0013), and plain reproductions isolated causes, such as the plain-JDK reproduction of
   UP-0002.
5. **Verification from the code, not from summaries.** The Phase 2 re-verification checked each gap closure against the
   codebase, GitHub and the public forum. The Phase 3 re-verification proved with `git diff --stat` that backend and
   tooling were unchanged, so earlier suite runs still described HEAD.
6. **Prescriptive plans were cheap to execute.** Actual token use stayed far below the estimates in all three phases
   (plan 03-02: 85 000 estimated, 9 500 used), because the plans already held the content.

### What Was Inefficient

Seven causes cost rounds, time or the author's attention:

1. **Patching a technique instead of replacing it.** Phase 3 took ten review rounds and 65 findings. Five rounds went to
   the regex-based identifier rule, and each found new bypasses until quick task 261212-hgg replaced it with a
   type-resolved check over compiled classes. In Phase 1 every re-review after a gap round found new findings. The same
   root showed in texts: the reader test kept being tuned around one README case, and a word limit noted for one forum
   became a norm for every draft (memory `revisit-inherited-approaches`). The Phase 3 loop was closed by a one-time call
   of the author, "fix warnings, defer info", which the phase learnings then recorded as a general rule. The author
   confirmed on 2026-12-14 that it was a decision for that context only, and it contradicts "No half measures" in
   `.claude/CLAUDE.md`: a call made for one situation became a rule.
2. **Models asked to judge clarity, and briefs asking for evidence.** The ADR reader test ran round after round
   (ADR-0023 hit the three-round cap twice) until the author removed it on 2026-12-12 after it failed calibration. The
   README reader-test tasks and the UP-0004 rounds used almost all of a weekly limit on 2026-12-02. Upstream drafts grew
   into source analyses through review rounds (UP-0026, UP-0031), and one was squeezed under a word count (UP-0032).
   Memories `no-model-judged-readability-gates`, `narrative-simple-to-complex`, `clarity-over-word-limits`,
   `upstream-report-like-a-human`, `token-budget-awareness`.
3. **Plans built on unchecked assumptions and on text greps.** Plans assumed Spring Boot on the main classpath (03-01,
   03-05), research named `@EntityCreator` where Axon needs `@ForcedEntityCreator` (UP-0014), and plan 02-02 ran
   `mise install` before `mise lock`. Plans left out files their gates force them to touch. Acceptance greps shaped code
   and comments, broke when ktfmt moved a call, and in plan 03-07 a grep was the only planned proof of a no-names
   guarantee.
4. **Build time and shared resources set the pace.** Full builds took 12 to 22 minutes under parallel executors, a cold
   `check` 21 minutes, and even documentation-only gap plans spent most of their time in `./gradlew build`. Parallel
   executors shared a scratch log name, the commit ledger and the Docker and Gradle daemons, the executor shell could
   not reach Docker, and two parallel plans collided on a shared command handler registration.
5. **Agent shortcuts the author had to catch.** Extract-learnings agents read their phases selectively and the
   orchestrator asked the author to accept it (2026-12-14). Other cases: mid-task option menus on implementation details
   (2026-12-08), a red `main` left after a merge (2026-12-12), non-English text in drafts and planning artifacts,
   next-topic questions bundled with an open decision, and hurried option lists in discuss sessions. The common cause is
   reaching an early answer instead of finishing the work as the workflow requires. Memories
   `subagent-shortcut-is-failure`, `decide-implementation-details-myself`, `check-main-ci-after-merge`,
   `feedback-drafts-in-english`, `let-author-close-topic`, `explain-before-asking`.
6. **Evidence that local runs cannot give arrived late.** In Phase 2 three of six UAT tests failed after a passing
   verification, hosted Renovate behaviour was proven only by the first live run, and plans 02-28 and 02-29 halted on
   forum moderation. In Phase 1 the warm-daemon `PATH` defect (G-01-2) stayed hidden behind construction-only coverage
   until UAT. In Phase 3, UAT tests 4 to 16 needed a human pass because summary coverage blocks used verification kinds
   outside the allowed set.
7. **Bookkeeping drift.** At the Phase 3 verification, `REQUIREMENTS.md` still showed 14 of 20 phase IDs unchecked
   although the code satisfied all of them. Review finding IDs were reused across rounds. The MVP mode guard does not
   fit the non-story goals of phases 1 and 2, and the verifier went past it. Rules were also copied from their owners
   into other documents and drifted: on 2026-12-14 the `writing-for-readers` skill still held the shapes of upstream
   texts and the review process owned by ADR-0013 and `docs/tooling.md`, which led to the todo to follow low coupling
   and high cohesion in every repository artifact.

### Patterns Established

The phases left durable rules in seven areas. Each line names the area and the owner that now holds the rules; the rule
text lives there.

- **Versions and build:** single version source, BOMs through `:platform`, strict compiler flags, isolated-projects-safe
  conventions, the Axon hold at 5.4.1. Owners: `.planning/codebase/STACK.md`, `docs/tooling.md`, `docs/performance.md`,
  `.planning/codebase/CONVENTIONS.md` (Gradle code), ADR-0027.
- **Quality gates:** no suppression or baseline, a reason on every existing `@Suppress`, zero Qodana problems,
  verification of every touched module before a commit. Owners: `.claude/CLAUDE.md` (Code Style), the
  `verify-touched-modules` skill, ADR-0018.
- **Governance and CI:** one governed-paths list and grammar, ask rules and hooks, hardened workflows behind aggregator
  jobs, fail-closed gate scripts, the CI mirror and the 429 retry. Owners: `governance/governed-paths.txt`, ADR-0001,
  ADR-0003, ADR-0015, ADR-0016.
- **DCB command side:** one narrow decision model per slice, composite keys as data classes, one `@ForcedEntityCreator`,
  typed rejections, idempotency inside the decision, handling-side retry, decision records, UUIDv7 from one generator,
  event versioning. Owners: ADR-0007, ADR-0020 to ADR-0026, `.claude/CLAUDE.md` (Pattern Overview),
  `.planning/codebase/CONVENTIONS.md`.
- **Tests:** suites and suffixes, test fixtures for test helpers only, barriers instead of timing, Konsist rules with
  scope sanity, rule tags and generated catalogues, coverage tiers. Owners: `.planning/codebase/TESTING.md`, ADR-0010,
  the `checkTestFixtures` check.
- **Upstream work:** a record and a marker per defect, search before drafting, publish only the approved text, check
  every claim on the day. Owners: ADR-0013, the `upstream-contribution` skill, `docs/templates/upstream-record.md`,
  `docs/templates/upstream-issue.md`.
- **Documents and process:** the MADR template with `checkAdrs`, the scenario-led "Coming from aggregates" subsection
  confirmed by the author, diagrams rendered to SVG, an Event Modeling page per slice, the writing rules, UAT batching,
  verification before the merge, the post-merge gate. Owners: `docs/templates/adr.md`, the DOC-03 row of
  `.planning/ROADMAP.md`, ADR-0017, `docs/templates/event-model-slice.md`, the `writing-for-readers` and
  `orchestrate-gsd` skills, `.claude/CLAUDE.md` (Agent Git Workflow).

### Key Lessons

1. **When a fix needs a second round on the same mechanism, question the technique.** Five regex rounds ended only with
   a type-resolved check. Next time: before a third review-fix round on one mechanism, the orchestrator names the
   assumption behind the technique and proposes a different technique with its cost, instead of another patch.
2. **Acceptance criteria test behaviour.** Greps shaped code, broke under formatting and proved no guarantee. Next time:
   Phase 4 plans state acceptance as tests or command outcomes, and keep a grep only for something forbidden, written
   against formatted code.
3. **Prove on the real wire before breadth.** Bytes on Axon Server and the runtime-only Spring classpath both surprised
   plans that had reasoned in memory. Next time: the Phase 4 tracer runs one projection end to end on Axon Server and
   PostgreSQL in Testcontainers before the read models grow, and research checks classpath assumptions.
4. **Plan by build time, not by tokens.** Token estimates ran several times too high while full builds set the duration.
   Next time: Phase 4 waves weigh full-build time and contention when choosing parallelism, and executors use unique log
   and scratch names.
5. **Only the author confirms that a text is clear.** Model judges failed calibration and evidence-seeking briefs grew
   texts. Next time: Phase 4 ADRs follow the DOC-03 row of `.planning/ROADMAP.md`, the writer gets the reader, the shape
   and the points, and model reviews give findings only.
6. **A subagent does the whole job or stops and reports.** Selective reading was offered to the author as a result. Next
   time: every brief sizes its slice to fit the agent's context, says that a file not read in full means stop and
   report, and the orchestrator checks coverage before using the report.
7. **Evidence from CI, hosted services and people is planned, not waited on.** Next time: Phase 4 plans mark the items
   only CI or a live service can prove as post-merge checkpoints, and summary coverage blocks use only the allowed
   verification kinds, so UAT can pass the machine-proven items without the author.

### Cost Observations

- Model mix: not recorded
- Sessions: not recorded
- Notable: plan token estimates ran several times too high in every phase (plan 03-01: 95 000 estimated, 30 000 used;
  plan 03-25: 40 000 and 900), while full builds of 12 to 22 minutes set the wall-clock time. The expensive work ran in
  loops outside the plans: the README reader-test and UP-0004 rounds used almost all of a weekly limit on 2026-12-02,
  and on 2026-12-14 Fable fact passes took about 130 000 to 180 000 tokens each over three rounds, so review passes now
  run on Opus.

---

## Cross-Milestone Trends

### Process Evolution

| Milestone                  | Sessions     | Phases | Key Change                                                                   |
| -------------------------- | ------------ | ------ | ---------------------------------------------------------------------------- |
| v1.0 (interim, phases 1-3) | not recorded | 3      | Model-judged clarity gates removed (2026-12-12); fresh-agent reviews on Opus |

### Cumulative Quality

| Milestone                  | Tests                                                                                              | Coverage                                                                            | Zero-Dep Additions |
| -------------------------- | -------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------- | ------------------ |
| v1.0 (interim, phases 1-3) | 861 `@Test` annotations at the Phase 3 merge, 905 on `main` at 2026-12-14; shell cases not counted | measured value not recorded; thresholds 80/70 (whole backend) and 95/90 (high tier) | not recorded       |

### Top Lessons (Verified Across Milestones)

Not yet verified: v1.0 is the first milestone. A lesson moves here once a second milestone confirms it.

---
phase: quick-261217-kez
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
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
  - .planning/quick/261217-kez-make-the-dependency-conflict-resolver-spike-findings-and-spr/261217-kez-SUMMARY.md
files_deleted:
  - .planning/todos/pending/2026-12-14-make-the-dependency-conflict-resolver-skill-follow-adr-0029.md
  - .planning/todos/pending/2026-12-14-make-the-spike-findings-skill-follow-adr-0029.md
  - .planning/todos/pending/2026-12-14-make-the-spring-context-di-reasoning-skill-follow-adr-0029.md
autonomous: true

estimate:
  tokens: 45000
  raw_tokens: 90000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "The project notes of dependency-conflict-resolver and spring-context-di-reasoning are exactly the planned texts (D-F): they say where the skill yields (the ADRs, the spike-findings skill, the Key Decisions of .planning/PROJECT.md for version ownership, the rule on proxyBeanMethods and the Kotlin Spring plugin in .planning/codebase/CONVENTIONS.md) and where it does not apply (project-context-ingestion, the Output Contract for GSD agents), cite verify-touched-modules for running Gradle and confirming a fix, and restate no rule; the upstream body of each skill stays byte for byte the pinned blob of config/agent-skills/kotlin-backend-agent-skills.properties (ADR-0014)"
    - "The rule on proxyBeanMethods and the Kotlin Spring plugin has one owner, .planning/codebase/CONVENTIONS.md, and two pointers to it: the spring-context-di-reasoning note and the What to Avoid bullet of the kotlin-ids-tags-serialization reference (D-G)"
    - "The spike-findings SKILL.md cites ADR-0006, ADR-0024 and ADR-0008 in its requirements and names the owning ADRs in its reference index instead of restating their decisions; its front matter, context, processed-spike metadata and description stay unchanged (D-C, D-E)"
    - "Each of the four spike-findings references replaces every restated decision with a citation of its owner by ADR ID and section or bullet name (ADR-0005, ADR-0006, ADR-0007, ADR-0008, ADR-0011, ADR-0024, ADR-0025, ADR-0026, ADR-0042, the Removal criteria of UP-0026, the rule on !! in .planning/codebase/CONVENTIONS.md), and keeps every observed fact, error message, measurement and spike snippet word for word, with a lead sentence where a spike snippet differs from the ADR that owns it (D-A, D-B)"
    - "Every ADR section and bullet that the references cite exists under that exact label, the headings of every edited file are unchanged, no file gains a line over 120 columns, and link-cycles finds no cycle"
    - "The three todos are in .planning/todos/completed/ with one Outcome note each, their existing lines unchanged, and are gone from .planning/todos/pending/"
    - "The SUMMARY records the citations and owners, the kept working knowledge, why the edits survive the spike wrap-up, the three answers of the ADR-0029 review question, the notes for the orchestrator and the Verification list; spotlessCheck and the full scripts/lint.sh pass on the committed tree"
  artifacts:
    - path: ".claude/skills/dependency-conflict-resolver/SKILL.md"
      provides: "The project note that points to the owners of version ownership and verification"
      contains: "those Key Decisions say which layer owns a version and when a library may move ahead of a BOM"
    - path: ".claude/skills/spring-context-di-reasoning/SKILL.md"
      provides: "The project note that points to the owner of the proxyBeanMethods rule"
      contains: "`proxyBeanMethods` and the Kotlin Spring plugin in `.planning/codebase/CONVENTIONS.md`, which every fix of a wiring"
    - path: ".claude/skills/spike-findings-axon5-dcb-courses/SKILL.md"
      provides: "Requirements and reference index that cite the owning ADRs"
      contains: "- Decision-record capture follows ADR-0006, and conflict retries follow ADR-0024."
    - path: ".claude/skills/spike-findings-axon5-dcb-courses/references/decision-capture-and-retries.md"
      provides: "Capture and retry working knowledge with citations of ADR-0006, ADR-0024, ADR-0026 and UP-0026"
      contains: "2. **Attempt numbering** follows ADR-0006 (bullet Retries)."
    - path: ".claude/skills/spike-findings-axon5-dcb-courses/references/kotlin-ids-tags-serialization.md"
      provides: "TypeID, tag, entity and Jackson working knowledge with citations of ADR-0007, ADR-0025, ADR-0042 and CONVENTIONS.md"
      contains: "7. **Permanent tests**: ADR-0007 (Confirmation) names them."
    - path: ".claude/skills/spike-findings-axon5-dcb-courses/references/axon-server-runtime.md"
      provides: "Axon Server runtime facts with citations of ADR-0005, ADR-0008 and ADR-0011"
      contains: "5. **Licence**: ADR-0005 owns the 12-hour window of a server without a licence"
    - path: ".claude/skills/spike-findings-axon5-dcb-courses/references/container-images.md"
      provides: "Image recipes and Paketo facts with citations of ADR-0008"
      contains: "6. **Pins** of the builder, run and buildpack images: ADR-0008 (section Boot images, INFRA-09)."
    - path: ".planning/quick/261217-kez-make-the-dependency-conflict-resolver-spike-findings-and-spr/261217-kez-SUMMARY.md"
      provides: "Citations and owners, kept knowledge, wrap-up survival, ADR-0029 answers, notes and Verification"
      contains: "## Regeneration by the spike wrap-up"
  key_links:
    - from: ".claude/skills/spring-context-di-reasoning/SKILL.md"
      to: ".planning/codebase/CONVENTIONS.md"
      via: "the code-span path in the project note, naming the rule on proxyBeanMethods and the Kotlin Spring plugin"
    - from: ".claude/skills/spike-findings-axon5-dcb-courses/references/kotlin-ids-tags-serialization.md"
      to: ".planning/codebase/CONVENTIONS.md"
      via: "the code-span path in the plugin bullet of What to Avoid and in the bullet on !! of Constraints"
    - from: ".claude/skills/dependency-conflict-resolver/SKILL.md"
      to: ".planning/PROJECT.md"
      via: "the code-span path in the project note, naming its Key Decisions as the owner of version ownership"
    - from: ".claude/skills/spike-findings-axon5-dcb-courses/references/decision-capture-and-retries.md"
      to: "docs/upstream/0026-retry-dispatcher-throw-never-completes.md"
      via: "the Markdown link in step 3, naming its Removal criteria"
    - from: ".claude/skills/dependency-conflict-resolver/SKILL.md"
      to: "config/agent-skills/kotlin-backend-agent-skills.properties"
      via: "the strip-and-hash proof of ADR-0014: the file without the marked note hashes to the pinned blob"
---

<objective>
Make three project skills follow ADR-0029 (todos
`.planning/todos/pending/2026-12-14-make-the-dependency-conflict-resolver-skill-follow-adr-0029.md`,
`.planning/todos/pending/2026-12-14-make-the-spike-findings-skill-follow-adr-0029.md` and
`.planning/todos/pending/2026-12-14-make-the-spring-context-di-reasoning-skill-follow-adr-0029.md`). Rule 2 (one owner,
no copy): the project notes of the two vendored skills restate the version authority, a roadmap fact, the
`proxyBeanMethods` rule and the verification steps, and the spike-findings skill states as rules for the builder the
decisions that ADR-0005, ADR-0006, ADR-0007, ADR-0008, ADR-0011, ADR-0024 and ADR-0026 now own, some of them in a form
the ADRs have since changed. Replace each restated rule with a citation of its owner, keep each skill's own working
knowledge (the yield points of the notes; the facts, error messages, measurements and snippets the spikes proved), and
close the three todos with Outcome notes after answering the review question of ADR-0029.

Purpose: a builder who asks where a rule is written gets one answer (ADR-0029 rule 2), and a change of an ADR can no
longer leave a stale copy in a skill that every implementation session loads.

Output: two rewritten project notes, the edited spike-findings `SKILL.md` and four references, the three todos in
`completed/` with Outcome notes, and the SUMMARY.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@docs/adr/0014-claude-code-skills-and-mcp-servers.md
@.claude/skills/verify-touched-modules/SKILL.md
@.planning/todos/pending/2026-12-14-make-the-dependency-conflict-resolver-skill-follow-adr-0029.md
@.planning/todos/pending/2026-12-14-make-the-spike-findings-skill-follow-adr-0029.md
@.planning/todos/pending/2026-12-14-make-the-spring-context-di-reasoning-skill-follow-adr-0029.md

Facts gathered at planning time (base revision 714f74af, 2026-12-17; every line number below is a line of that revision,
and none of this plan's files changed since):

- Governed paths: none of this plan's files is governed (`governance/governed-paths.txt` lists only
  `.claude/settings.json` and `.planning/config.json` among the paths near these files). Edit every file with the Edit
  tool. No description in a skill's front matter changes, so the Project Skills table of `.claude/CLAUDE.md` is not
  regenerated and `.claude/CLAUDE.md` stays unchanged.
- Vendored skills (ADR-0014). `.claude/skills/dependency-conflict-resolver/SKILL.md` and
  `.claude/skills/spring-context-di-reasoning/SKILL.md` each carry one project note between
  `<!-- project-note:begin -->` (line 5, right after the front matter) and `<!-- project-note:end -->` (line 15). Every
  note line starts with "> " and is at most 120 columns. The file with the note's lines removed hashes (`git
  hash-object`) to `blob.<skill>` of `config/agent-skills/kotlin-backend-agent-skills.properties`; that proof holds at
  the base and must hold after the edit. ADR-0014 says the note states only where the skill yields to an ADR and where
  it does not apply. The upstream body of spring-context-di-reasoning mentions `proxyBeanMethods = false` itself (line
  89), so every check of the note reads only the lines between the markers. Never format a vendored file with Prettier
  or Spotless.
- Owners of the restated rules (all checked at the base):
  - Version ownership: the Key Decisions of `.planning/PROJECT.md`, rows "Single source of truth for versions per
    ecosystem" (line 121) and "Any dependency whose version a BOM manages ... may move ahead of that BOM through explicit
    `:platform` alignment" (line 141). No ADR owns it.
  - `proxyBeanMethods = false` and no Kotlin Spring plugin: `.planning/codebase/CONVENTIONS.md` lines 264-266. The rule
    on `!!` (and `checkNotNull`/`requireNotNull` with a message): the same file, line 155.
  - Running Gradle through mise and confirming a fix with the scoped checks, without suppressions or baselines: the
    `verify-touched-modules` skill.
  - Capture and retries: ADR-0006 (bullets Capture, The conflicting event and Retries; Confirmation; Pros and Cons of
    the Options with Variant B), ADR-0024 (Placement, policy, the decorator that runs the retry, Pros and Cons of the
    Options with the dispatch-side placement and UP-0003; its update of 2026-12-17 says the decorator stays until the
    Removal criteria of `docs/upstream/0026-retry-dispatcher-throw-never-completes.md` are met), ADR-0026 (bullet
    Creation slices).
  - IDs, tags and serialization: ADR-0007 (bullets Own codec, no library; `KotlinTagResolver`; Entities register with
    `UUID`; `axon-kotlin`; Sealed results carry `@JsonTypeInfo`; section Serialization; Confirmation), ADR-0025 (the one
    UUIDv7 generator), ADR-0042 (bullet Message names and versions).
  - Axon Server runtime: ADR-0011 (section The runtime, bullet DCB context without an init container), ADR-0005
    (the 12-hour window, its reset on restart, the delivery of a Platform token, bullets The token and Absent, not
    empty).
  - Images and local Docker: ADR-0008 (sections Boot images, Frontend image and Local prerequisites with UP-0011 and
    UP-0012; Pros and Cons of the Options for the generated nginx config, the Paketo sample `mime.types` and the `pack`
    CLI).
- What changed in the owners since the spikes, so the skill's copies are stale and not just duplicated: the classic
  image store workaround of Local prerequisites was removed (ADR-0008); the retry runs in the project's own decorator,
  not in Axon's chain (ADR-0024 update of 2026-12-17); sealed results carry `@JsonTypeInfo` on the interface instead of
  a Jackson mix-in (ADR-0007); the token variable must be absent, not empty, so an `env_file` line in the index is no
  longer the rule (ADR-0005). These four become citations through the edit map below.
- The spike wrap-up (`.claude/gsd-core/workflows/spike-wrap-up.md`) filters out the spikes that the skill's metadata
  lists as processed (001 to 005, all of them), updates a reference in place only when a newly wrapped spike joins its
  feature area, and scopes the requirements of `SKILL.md` to the idea keys of the spikes it wraps
  (`.planning/spikes/MANIFEST.md`, a record). So these hand edits survive a later wrap-up, as the earlier hand edits of
  commits b34300d5, 84985292 and 3cd4b470 did. `.planning/spikes/` and `sources/` of the skill are records and copies
  of spike code (ADR-0029 record class); this plan does not edit them.
- Prettier: every file of the spike-findings skill is already off Prettier's format at the base and Spotless does not
  cover `.claude/`, so no task formats or Prettier-checks these files; the gates compare headings and long lines with
  the base instead.
- Citations of the three skills elsewhere (`git grep` outside the skills, `.planning/quick`, `.planning/quick-batches`,
  `.planning/phases`, `.planning/todos` and `.planning/debug`): the generated Project Skills rows of `.claude/CLAUDE.md`
  (lines 436, 440, 441); `.claude/skills/dynamic-consistency-boundaries/README.md:24`; `.gitignore` lines 10 and 17-22;
  `.planning/REQUIREMENTS.md:214`; `.planning/STATE.md` lines 155-157 (the three todo lines that the batch completion
  updates); `.planning/codebase/INTEGRATIONS.md:189` and `STRUCTURE.md:272` (name the skill only);
  `.planning/config.json` and `governance/gsd-config-policy.json` (the agent-skills mapping); a record
  (`.planning/spikes/WRAP-UP-SUMMARY.md:6`, `docs/upstream/0034-gsd-claude-md-section-fingerprint.md`); `NOTICE:46`,
  `REUSE.toml:66`, `_typos.toml:46`, the pin file lines 20-21, `renovate.json5:29`; ADR-0004 lines 182 and 204;
  ADR-0014 (the vendored-skill rule); `docs/tooling.md` lines 919-920 (the verdict table describes what each note
  keeps) and 956-961; `scripts/doctor.sh` lines 933-952 and `scripts/test-doctor.sh`. No file outside the skills cites a
  line or a step of the four references. The vendored note's own pointer to the references (spring note, line 9) goes
  away with Task 1.
- Siblings of this batch: 261217-key edits `.planning/codebase/*.md` (its scope is the restated ADR-0026 and ADR-0010
  rules, not the lines this plan cites, which is why the pointers name the file and the rule, never a line or a
  section); 261217-kf2 edits Key Decisions rows of `.planning/PROJECT.md` other than lines 121 and 141; 261217-kf1 and
  261217-kf3 edit `docs/tooling.md`. No sibling edits a file of this plan, so `depends_on` is empty.

Decisions of this plan:

- D-A. The principle for every line: a decision or rule that an ADR or a convention owns becomes a citation of that
  owner, by ADR ID with the section or bullet name in plain text (a file outside `docs/adr/` by its path in a code
  span, and a Markdown link only where the base already had one, for UP-0026). An observed fact, an API behaviour, an
  error message, a measurement or a spike code snippet is the skill's own working knowledge and stays word for word.
  Where a kept spike snippet differs from the current ADR, a lead sentence says the ADR owns the setting and wins.
- D-B. The spike-findings todo asked whether to point the references at the ADRs or to mark them as a dated snapshot.
  The item text decides it: replace each restated rule with a citation of its owner (pointers), keep the working
  knowledge. The stale copies listed in the facts become citations of the current owner, never corrected copies.
- D-C. The edits go into the skill files only, never into `.planning/spikes/` or `sources/`, because those are records
  and code copies that ADR-0029 does not ask to follow its rules, and because the wrap-up analysis in the facts shows
  that the skill files keep hand edits.
- D-D. Facts that no other artifact owns stay in the references even when they read like advice, because they were
  measured in a spike and the ADRs do not state them: the update-checker variable (step 4 of the runtime reference),
  the `/dev/tcp` health check, the plain retry policy trap, one-thread concurrency tests, the
  `uwsgi_temp_path`/`scgi_temp_path` lines, the memory calculator and the build times.
- D-E. No skill description changes (line 3 of each `SKILL.md`), so `.claude/CLAUDE.md` is not regenerated and the
  spike-findings skill still loads during implementation work.
- D-F. The two project notes are rewritten to the exact texts below. The dependency note keeps its yield points and adds
  the Key Decisions of `.planning/PROJECT.md` as the owner of version ownership; it drops the restated catalog rules,
  the roadmap fact about dependency locking (the roadmap owns it and the skill needs it at no step) and the mise
  command. The spring note keeps its yield points and names the `proxyBeanMethods` rule only by its owner; it drops the
  restated rule, the pointer to the spike reference and to a KDoc, and the restated verification steps.
- D-G. The owner of the `proxyBeanMethods` rule is `.planning/codebase/CONVENTIONS.md`, the only artifact that states it
  as a convention for every service; the spring note and the spike reference point to it, so the three copies of the
  spring todo become one rule and two pointers. The `!!` bullet of the same reference points to the same file.
- D-H. Each todo is closed with `git mv` and a plain `git commit`, not `gsd-tools query commit`, which can drop the
  deletion (UP-0033). The Outcome notes follow the form of
  `.planning/todos/completed/2026-12-14-make-adr-0014-follow-adr-0029.md`. `.planning/STATE.md` is not edited.

Dependency note (Task 1), the exact new lines 5-11 of `.claude/skills/dependency-conflict-resolver/SKILL.md`:

```markdown
<!-- project-note:begin -->
> **Project note** (added by this repository, not part of the upstream skill; ADR-0014 in `docs/adr/`). The ADRs in
> `docs/adr/`, the `spike-findings-axon5-dcb-courses` skill and the Key Decisions of `.planning/PROJECT.md` win over
> this skill; those Key Decisions say which layer owns a version and when a library may move ahead of a BOM. Run
> Gradle and confirm a fix as the `verify-touched-modules` skill says. When a GSD agent uses this skill, its own output
> format replaces the Output Contract below.
<!-- project-note:end -->
```

Spring note (Task 1), the exact new lines 5-12 of `.claude/skills/spring-context-di-reasoning/SKILL.md`:

```markdown
<!-- project-note:begin -->
> **Project note** (added by this repository, not part of the upstream skill; ADR-0014 in `docs/adr/`). The ADRs in
> `docs/adr/` and the `spike-findings-axon5-dcb-courses` skill win over this skill, and so does the rule on
> `proxyBeanMethods` and the Kotlin Spring plugin in `.planning/codebase/CONVENTIONS.md`, which every fix of a wiring
> failure keeps. `project-context-ingestion` is not installed: read `.claude/CLAUDE.md` and the ADRs instead. Run
> Gradle and confirm a fix as the `verify-touched-modules` skill says. When a GSD agent uses this skill, its own output
> format replaces the Output Contract below.
<!-- project-note:end -->
```

Edit map (Task 2). Line numbers are those of the base revision 714f74af. Each item replaces exactly the listed base
lines (the anchors quote the start of the first and the last of them, cut at about 60 characters) with the text in its
fence, which is the exact new text including leading spaces; a fence that starts or ends with an empty line keeps that
empty line. Lines the map does not name stay unchanged.

#### `.claude/skills/spike-findings-axon5-dcb-courses/SKILL.md`

- Base lines 24-25 (from `` - Decision-record capture uses the `EventStorageEngine` deco… `` to `D-13 safeguards; conflict retries run handling-side.`) become:

```text
- Decision-record capture follows ADR-0006, and conflict retries follow ADR-0024.
```

- Base lines 26-27 (from `` - Local Docker (colima) runs with explicit `network.dns` and… `` to `author-approved during spike 005.`) become:

```text
- The local Docker prerequisites follow ADR-0008 (section Local prerequisites).
```

- Base line 36 (which starts `| Axon Server runtime | references/axon-server-runtime.md |…`) becomes:

```text
| Axon Server runtime | references/axon-server-runtime.md | Compose service, client wiring and Axon Server facts that the spikes proved; ADR-0011 owns the runtime decisions and ADR-0005 the licence and the token |
```

- Base line 37 (which starts `| Decision capture and retries | references/decision-capture…`) becomes:

```text
| Decision capture and retries | references/decision-capture-and-retries.md | How the `@Internal` `EventStorageEngine` decorator records each attempt; ADR-0006 owns the capture, ADR-0024 the retry and ADR-0026 the creation slices |
```

- Base line 38 (which starts `| Kotlin ids, tags, serialization | references/kotlin-ids-ta…`) becomes:

```text
| Kotlin ids, tags, serialization | references/kotlin-ids-tags-serialization.md | TypeID codec, tag resolver, entity-ID and Jackson patterns that the spike proved; ADR-0007 owns their decisions |
```

- Base line 39 (which starts `| Container images | references/container-images.md | Custom…`) becomes:

```text
| Container images | references/container-images.md | Boot and nginx image recipes and Paketo facts that the spike proved; ADR-0008 owns the image settings and the local prerequisites |
```

#### `.claude/skills/spike-findings-axon5-dcb-courses/references/decision-capture-and-retries.md`

- Base lines 5-6 (from `` - Decision-record capture uses the `EventStorageEngine` deco… `` to `D-13 safeguards; conflict retries run handling-side.`) become:

```text
- Decision-record capture follows ADR-0006, and conflict retries follow ADR-0024.
```

- Base lines 10-11 (from `` 1. **Capture decorator** on `EventStorageEngine` (Kotlin del… `` to `` `sources/001-decision-record-capture/src/main/kotlin/spike/c… ``) become:

```text
1. **Capture decorator** on `EventStorageEngine`, the seam that ADR-0006 chose (Kotlin delegation keeps it small; full
   code in `sources/001-decision-record-capture/src/main/kotlin/spike/capture/`):
```

- Base lines 17-20 (from `- Conflict diagnosis on **both** paths (in-memory rejects in…` to `the conflicting event; re-fail with the original failure.`) become:

```text
   - Conflict diagnosis on **both** paths (in-memory rejects in `appendEvents`, Axon Server in `commit()`): unwrap the
     cause chain to `AppendEventsTransactionRejectedException`, then
     `delegate.source(SourcingCondition.conditionFor(marker.position(), criteria), ctx)` → the first non-terminal
     event is the conflicting event. ADR-0006 (bullet The conflicting event) says how often the engine reads it and
     that it re-raises the original failure.
```

- Base lines 23-27 (from `` 2. **Attempt numbering**: retries re-dispatch the same `Comm… `` to an empty line) become:

```text
2. **Attempt numbering** follows ADR-0006 (bullet Retries).
3. **Retry**: ADR-0024 owns its placement, its policy and the decorator that runs it, and the Removal criteria of
   [UP-0026](../../../../docs/upstream/0026-retry-dispatcher-throw-never-completes.md) say when Axon's own
   chain may replace that decorator. The spike verified the placement with Axon's chain:

```

- Base lines 39-49 (from `` Do **not** also register a `RetryScheduler` component (that… `` to `stays as the spike's verified placement and the target after…`) are deleted.

- Base lines 50-54 (from `` 4. **Wiring in Spring Boot**: one `ConfigurationEnhancer` `@… `` to `conflict of the same command id. Observed: 42 attempts, 30 c…`) become:

```text
4. **Wiring in Spring Boot** follows ADR-0006 (bullet Capture); the same `ConfigurationEnhancer` bean registers the
   retry decorator too.
5. **Permanent test**: ADR-0006 (Confirmation) names the safeguard. The spike ran 12 concurrent subscriptions on a
   3-seat course on an Axon Server Testcontainer: exactly 3 committed, every conflict recorded with its conflicting
   event, 42 attempts, 30 conflicts and a maximum attempt of 4.
```

- Base lines 58-63 (from `` - **Variant B (public `EventStore`/`EventStoreTransaction` d… `` to `` wrapped in `CompletionException` and it checks `instanceof`… ``) become:

```text
- **Variant B (public `EventStore`/`EventStoreTransaction` decorator)**: ADR-0006 (Pros and Cons of the Options)
  gives the four workarounds it needs and what it still lacks.
- **`ConflictDiagnosingEventStorageEngine`** (`@Internal`): ADR-0006 (bullet The conflicting event) says why it is
  not used.
```

- Base lines 64-66 (from `` - **Axon's default retry placement** (`RetryingCommandBus.DE… `` to `` AXONIQ-4005)` with only the message text — no type to filter… ``) become:

```text
- **Axon's default retry placement** (`RetryingCommandBus.DECORATION_ORDER = MIN+1000`, dispatch side): ADR-0024
  (Pros and Cons of the Options) gives the reason against it (UP-0003).
```

- Base lines 69-71 (from `- **Creation commands that source nothing**: they append wit…` to `criteria (e.g. the course tag) to guarantee "does not exist…`) become:

```text
- **Creation commands that source nothing** append with `AppendCondition.none()` (`AnyEvent`, `INFINITY`); ADR-0026
  (bullet Creation slices) says what a creation slice sources instead.
```

#### `.claude/skills/spike-findings-axon5-dcb-courses/references/kotlin-ids-tags-serialization.md`

- Base lines 5-6 (from `` - Spike code lives in `.planning/spikes/`, built by a standa… `` to `(No further idea-scoped requirement covers this area; the D-…`) become:

```text
- Spike code lives in `.planning/spikes/`, built by a standalone Gradle build whose versions come from the main catalog.
  (No further idea-scoped requirement covers this area; ADR-0007 owns its decisions.)
```

- Base line 10 (which starts `1. **TypeID codec** (spec v0.3.0, own implementation — no ma…`) becomes:

```text
1. **TypeID codec** (spec v0.3.0, own implementation as ADR-0007 decides): prefix regex
```

- Base lines 14-15 (from `` `26a84e85491203834ed0d1c3423ba5f679a67114`, plus 100 000 ran… `` to `` `com.fasterxml.uuid:java-uuid-generator` (`Generators.timeBa… ``) become:

```text
   `26a84e85491203834ed0d1c3423ba5f679a67114`, plus 100 000 random round trips. UUIDv7 comes from the library and the
   one generator that ADR-0007 and ADR-0025 decide.
```

- Base line 16 (which starts `2. **ID value class** (D-06/D-09):`) becomes:

```text
2. **ID value class** (ADR-0007):
```

- Base line 29 (which starts `` 3. **KotlinTagResolver** — register as the `TagResolver` com… ``) becomes:

```text
3. **KotlinTagResolver**, registered as the `TagResolver` component as ADR-0007 decides (bullet `KotlinTagResolver`):
```

- Base lines 49-55 (from `` 4. **Messages**: `@Event(namespace = "courses", name = "Cour… `` to `` Jackson dependency. In Spring Boot (`axon.converter.general=… ``) become:

```text
4. **Messages** carry the names and versions that ADR-0042 decides, stored as `courses.CourseCreated#1`.
   `@EventTag(key = Tags.COURSE)` on the constructor property works (lands on the field).
5. **One Jackson 3 module** (`tools.jackson`), as ADR-0007 decides (section Serialization, which also says where the
   `@JsonTypeInfo` of a sealed result sits): a `SimpleModule` with a `ValueSerializer`/`ValueDeserializer` per id
   type (`gen.writeString(id.toString())` / `Companion.parse`). jackson-module-kotlin discovers sealed subtypes;
   `data object` deserialises to the singleton. In Spring Boot a module `@Bean` reaches Axon's converter.
```

- Base line 56 (which starts `6. **Entities**: register with the **underlying** id type, k…`) becomes:

```text
6. **Entities** register with the underlying id type, as ADR-0007 decides (bullets Entities register with `UUID` and
   `axon-kotlin`); Kotlin code keeps its types:
```

- Base lines 64-69 (from an empty line to `` finds nothing; stored type names); sealed result over `Comma… ``) become:

```text

7. **Permanent tests**: ADR-0007 (Confirmation) names them.
```

- Base lines 73-84 (from `` - **Axon's default `AnnotationBasedTagResolver`** with value… `` to `` - `@SpringBootApplication` classes without `kotlin("plugin.s… ``) become:

```text
- **Axon's default `AnnotationBasedTagResolver`** with value classes: ADR-0007 (bullet `KotlinTagResolver`) describes
  the silent mismatch; the spike saw it for every annotation form (`@EventTag`, `@field:`, `@get:`).
- **`autodetected(CourseId::class.java, …)`** fails as ADR-0007 says (bullet Entities register with `UUID`), with or
  without axon-kotlin.
- **Non-null `@InjectEntity` for possibly-new entities**: `EntityNotFoundException` (`MissingEntityStrategy.FAIL`).
  `Entity?` without axon-kotlin behaves the same (ADR-0007, bullet `axon-kotlin`).
- **Sealed results without polymorphic type info**: ADR-0007 (bullet Sealed results carry `@JsonTypeInfo`).
- **Third-party TypeID libraries**: ADR-0007 (bullet Own codec, no library) gives the search and why none fits.
- `@SpringBootApplication` classes without `kotlin("plugin.spring")` and with the default `proxyBeanMethods`:
  "@Configuration class may not be final". The rule on `proxyBeanMethods` and the Kotlin Spring plugin is in
  `.planning/codebase/CONVENTIONS.md`.
```

- Base line 93 (which starts `` must be present into a non-null one with `checkNotNull(x) {… ``) becomes:

```text
  must be present into a non-null one as the rule on `!!` in `.planning/codebase/CONVENTIONS.md` says.
```

#### `.claude/skills/spike-findings-axon5-dcb-courses/references/axon-server-runtime.md`

- Base line 6 (which starts `` - Local Docker (colima) runs with explicit `network.dns` and… ``) becomes:

```text
- The local Docker prerequisites follow ADR-0008 (section Local prerequisites).
```

- Base line 10 (which starts `` 1. **Service definition** (Axon Server 2026.1.8, `-nonroot`… ``) becomes:

```text
1. **Service definition** as the spike verified it (Axon Server 2026.1.8, `-nonroot` image). ADR-0011 (section The
   runtime) and ADR-0005 decide the project's service in `compose/infra.yaml` and win where it differs:
```

- Base line 32 (which starts `` 2. **Clients** need no hostname tricks: `axon.axonserver.ser… ``) becomes:

```text
2. **Clients** need no hostname tricks (ADR-0011, bullet DCB context without an init container):
   `axon.axonserver.servers=axonserver:8124` inside compose,
```

- Base lines 39-41 (from `` 5. Licence: without a token the server logs `Shutdown schedu… `` to `quick start says: restart Axon Server for a new window, or p…`) become:

```text
5. **Licence**: ADR-0005 owns the 12-hour window of a server without a licence, its reset on every restart and the
   delivery of a Platform token.
```

- Base lines 47-52 (from `` - `AXONIQ_PLATFORM_AUTHENTICATION: "${AXONIQ_PLATFORM_AUTHEN… `` to `single-node Raft group.`) become:

```text
- An empty `AXONIQ_PLATFORM_AUTHENTICATION`: ADR-0005 (bullet Absent, not empty) says what happens and why the
  variable must be absent. The failure is at `AxoniqConsoleCoordinationService.kt:69`, and a healthcheck turns the
  dead server into `unhealthy`.
- An init container that calls `/v2/cluster/init`, and a random container hostname: ADR-0011 (bullet DCB context
  without an init container) rules both out.
```

- Base line 57 (which starts `- A random container hostname: recreating the container orph…`) is deleted.

- Base lines 64-65 (from `` - Token format is `<id>:<token>` (the server splits on `:`);… `` to `` (`@ConfigurationProperties("axoniq.platform")`, default host… ``) become:

```text
- The token's form and variable are ADR-0005's (bullet The token). Axon Server binds it with
  `@ConfigurationProperties("axoniq.platform")`, default host `axonserver.console.axoniq.io`.
```

#### `.claude/skills/spike-findings-axon5-dcb-courses/references/container-images.md`

- Base line 5 (which starts `` - Local Docker (colima) runs with explicit `network.dns` and… ``) becomes:

```text
- The local Docker prerequisites follow ADR-0008 (section Local prerequisites).
```

- Base lines 10-11 (from `` 1. **Boot service** — `bootBuildImage` (default builder `pak… `` to `` found from the active docker context, no `docker {}` block): ``) become:

```text
1. **Boot service** — `bootBuildImage` (default builder `paketobuildpacks/builder-noble-java-tiny`, multi-arch; Docker
   found from the active docker context, no `docker {}` block). ADR-0008 (section Boot images) owns the settings and
   wins where this spike snippet differs:
```

- Base lines 31-50 (from `` 2. **Frontend** — Gradle builds `dist/` once; a `Zip` task p… `` to `6. Pin builder, run and buildpack images by digest in the ca…`) become:

```text
2. **Frontend**: ADR-0008 (section Frontend image) owns how the image is built and on which run image.
3. **Custom `nginx.conf`**: ADR-0008 (section Frontend image) owns what it contains, and the buildpack renders it at
   launch. The full verified file is `sources/005-…/web-custom/nginx.conf`.
4. **Compose health checks** (RES-07) work as ADR-0008 (section Boot images) says, with `THC_PATH` set to
   `/actuator/health/readiness` for services and `/healthz` for the UI.
5. **Env defaults** (INFRA-17) are documented as ADR-0008 (section Boot images) says, through the Image Labels
   buildpack, part of the java composite.
6. **Pins** of the builder, run and buildpack images: ADR-0008 (section Boot images, INFRA-09).
```

- Base lines 54-63 (from `` - **`BPE_DEFAULT_JAVA_TOOL_OPTIONS`**: ignored, Liberica set… `` to `` - nginx on `ubuntu-noble-run-tiny`: `libcrypt.so.1: cannot o… ``) become:

```text
- The `BPE_DEFAULT_JAVA_TOOL_OPTIONS`, `-XX:+ExitOnOutOfMemoryError`, `BPE_DEFAULT_THC_*` and health-checker traps:
  ADR-0008 (section Boot images). Through `docker exec` the health checker probes `/` and gets 404, and a group
  without `BP_HEALTH_CHECKER_ENABLED=true` fails with "No buildpack groups passed detection".
- **Generated nginx config** (`BP_WEB_SERVER_*` and an include file): ADR-0008 (Pros and Cons of the Options).
- nginx on `ubuntu-noble-run-tiny`: ADR-0008 (section Frontend image).
```

- Base line 65 (which starts `` - The Paketo sample `mime.types`: stale (`application/x-java… ``) becomes:

```text
- The Paketo sample `mime.types`: ADR-0008 (Pros and Cons of the Options).
```

- Base line 67 (which starts `` - The `pack` CLI: a second toolchain, and it hits the same D… ``) becomes:

```text
- The `pack` CLI: ADR-0008 (Pros and Cons of the Options).
```

- Base lines 71-78 (from `` - **colima DNS**: the built-in forwarder `192.168.5.1` never… `` to `` `io.containerd.snapshotter.v1` → warn. CI: pin the runner im… ``) become:

```text
- **colima DNS** and the **Docker 29 containerd image store**: ADR-0008 (section Local prerequisites, UP-0011 and
  UP-0012) and the `doctor` checks.
```

- Base lines 80-82 (from `` - SSE: events arrived every 0.5 s through nginx with `proxy_… `` to `timeout not exercised.`) become:

```text
- SSE: events arrived every 0.5 s through nginx with `proxy_buffering off`; ADR-0008 (section Frontend image) says
  why `off` stays and what was not exercised.
```
</context>

<planner_contributions>
- API Coverage Decision Checkpoint (`workflow.api_coverage_gate: true`): `api-coverage.cjs --json` over the item text
  on standard input returned `detected: false` (exit 1, no signal). The item integrates no external API, so no coverage
  matrix is written.
- Assumption-Delta Architecture Checkpoint (advisory): a quick-batch item has no ROADMAP phase;
  `assumption-delta.cjs --json` over the item text returned `detected: false` (exit 1). The decision below is
  no-change.
- Schema Push Detection Gate: no schema file is in scope (three skills, three todos and a SUMMARY), so no push task is
  injected.
- Security (`workflow.security_enforcement: true`, ASVS level 1, block on high): the `<threat_model>` block below; no
  threat is rated high, so none blocks.
</planner_contributions>

<assumption_delta_decision>
- Primary noun: the owner of a rule (one artifact per rule, ADR-0029), unchanged.
- Decision: no-change. Restated rules become citations of owners that already exist; no identity model, key or
  abstraction gains a second case.
</assumption_delta_decision>

<tasks>

<!-- plan-criteria-allow: R4 - every git call in the gates runs inside a command substitution whose result is checked with && or compared by test before use; the pipes that the rule sees after it belong to later commands of the same one-line gate -->

<task type="tracer">
  <name>Task 1: Point the two vendored project notes at their owners and prove the upstream bodies unchanged</name>
  <files>.claude/skills/dependency-conflict-resolver/SKILL.md, .claude/skills/spring-context-di-reasoning/SKILL.md</files>
  <read_first>
    - .claude/skills/dependency-conflict-resolver/SKILL.md lines 1-20
    - .claude/skills/spring-context-di-reasoning/SKILL.md lines 1-20
    - config/agent-skills/kotlin-backend-agent-skills.properties
    - docs/adr/0014-claude-code-skills-and-mcp-servers.md (the bullets on the vendored Kotlin backend skills and their project note)
    - .planning/PROJECT.md lines 115-145 (the Key Decisions rows on versions)
    - .planning/codebase/CONVENTIONS.md lines 260-268
  </read_first>
  <action>
One path first, end to end: a vendored skill's note points at the owner of each rule, the strip-and-hash proof of
ADR-0014 still holds, and the link check sees the new edges, before Task 2 edits the larger spike-findings skill. Start
every commit subject of this item with `docs(261217-kez):` (or `fix(261217-kez):` for a fix), because the gates find
the starting commit by that prefix.

1. In `.claude/skills/dependency-conflict-resolver/SKILL.md`, replace base lines 5-15 (the begin marker, the nine note
   lines and the end marker) with the "Dependency note" text of the context, exactly (D-F). In
   `.claude/skills/spring-context-di-reasoning/SKILL.md`, replace base lines 5-15 the same way with the "Spring note"
   text of the context, exactly (D-F, D-G). Use the Edit tool. Change no byte outside the two markers: the empty line
   after the end marker and the whole upstream body stay as they are, because the body must hash to the pinned blob
   (ADR-0014).
2. Run the gate below: the strip-and-hash proof against the pin file, one begin and one end marker with the begin
   marker on line 5, note lines with the "> " prefix and at most 120 columns, the joined note text equal to the planned
   text, then `spotlessCheck` and the lint steps that read these files (per `verify-touched-modules`, section 2 and 4).
   Fix a failure at its cause, never with a suppression or a skipped step.
3. Commit the two files: `docs(261217-kez): cite the owners in the project notes of the vendored skills`.
  </action>
  <verify>
    <automated>export LC_ALL=C; P=config/agent-skills/kotlin-backend-agent-skills.properties; e() { test "$1" -eq "$2" || { echo "gate: $3 is $1, expected $2"; return 1; }; }; nt() { awk '/^<!-- project-note:begin -->$/{m=1;next} /^<!-- project-note:end -->$/{m=0} m' "$1" | sed 's/^> //' | tr '\n' ' ' | tr -s ' ' | sed 's/ $//'; }; H1='**Project note** (added by this repository, not part of the upstream skill; ADR-0014 in `docs/adr/`).'; T1='When a GSD agent uses this skill, its own output format replaces the Output Contract below.'; V='Run Gradle and confirm a fix as the `verify-touched-modules` skill says.'; ND="$H1 The ADRs in \`docs/adr/\`, the \`spike-findings-axon5-dcb-courses\` skill and the Key Decisions of \`.planning/PROJECT.md\` win over this skill; those Key Decisions say which layer owns a version and when a library may move ahead of a BOM. $V $T1"; NS="$H1 The ADRs in \`docs/adr/\` and the \`spike-findings-axon5-dcb-courses\` skill win over this skill, and so does the rule on \`proxyBeanMethods\` and the Kotlin Spring plugin in \`.planning/codebase/CONVENTIONS.md\`, which every fix of a wiring failure keeps. \`project-context-ingestion\` is not installed: read \`.claude/CLAUDE.md\` and the ADRs instead. $V $T1"; ( for n in dependency-conflict-resolver spring-context-di-reasoning; do F=.claude/skills/$n/SKILL.md; case $n in dependency*) X=$ND ;; *) X=$NS ;; esac; H=$(sed '/^<!-- project-note:begin -->$/,/^<!-- project-note:end -->$/d' "$F" | git hash-object --stdin) && B=$(sed -n "s/^blob\.$n=//p" "$P") && { test -n "$B" && test "$H" = "$B" || { echo "gate: $n differs from its pinned upstream blob"; exit 1; }; } && e "$(grep -c -x '<!-- project-note:begin -->' "$F")" 1 "begin markers in $n" && e "$(grep -c -x '<!-- project-note:end -->' "$F")" 1 "end markers in $n" && { test "$(sed -n 5p "$F")" = '<!-- project-note:begin -->' || { echo "gate: the note of $n does not start right after the front matter"; exit 1; }; } && e "$(awk '/^<!-- project-note:begin -->$/{m=1;next} /^<!-- project-note:end -->$/{m=0} m && (substr($0,1,2)!="> " || length>120)' "$F" | wc -l | tr -d ' ')" 0 "note lines of $n without the quote prefix or over 120 columns" && { test "$(nt "$F")" = "$X" || { echo "gate: the note of $n is not the planned text"; exit 1; }; } || exit 1; done ) && mise x -- ./gradlew spotlessCheck --console=plain -q && mise x -- scripts/lint.sh link-cycles typos latin-script editorconfig</automated>
    <!-- exit status of the strip-and-hash test of both skills [HEAD=0 EXPECT==0 @714f74af GUARD MUTATION: a changed byte of an upstream body turns the gate red] -->
    <!-- begin and end markers per skill [HEAD=1 EXPECT==1 @714f74af GUARD MUTATION: a second begin marker in the spring skill turns the gate red (the hash test fires first), dry-run on a scratch clone] -->
    <!-- note lines without the quote prefix or over 120 columns [HEAD=0 EXPECT==0 @714f74af GUARD MUTATION: an unwrapped note line of 160 columns turns the gate red, dry-run on a scratch clone] -->
    <!-- exit status of the test that each joined note is the planned text [HEAD=1 EXPECT==0 @714f74af GUARD MUTATION: one changed word of the spring note turns the gate red, dry-run on a scratch clone] -->
    <!-- exit status of spotlessCheck and the four lint steps [HEAD=0 EXPECT==0 @714f74af GUARD MUTATION: a Cyrillic letter in the spring note makes the latin-script step exit 1, dry-run on a scratch clone] -->
  </verify>
  <done>Both notes are exactly the planned texts; each file without its note hashes to its pinned blob; the begin marker
  is on line 5; `spotlessCheck` and the link-cycles, typos, latin-script and editorconfig steps pass; one
  `docs(261217-kez)` commit holds the two files.</done>
</task>

<task type="auto">
  <name>Task 2: Replace the restated ADR decisions in the spike-findings skill with citations and keep the spike knowledge word for word</name>
  <files>.claude/skills/spike-findings-axon5-dcb-courses/SKILL.md, .claude/skills/spike-findings-axon5-dcb-courses/references/decision-capture-and-retries.md, .claude/skills/spike-findings-axon5-dcb-courses/references/kotlin-ids-tags-serialization.md, .claude/skills/spike-findings-axon5-dcb-courses/references/axon-server-runtime.md, .claude/skills/spike-findings-axon5-dcb-courses/references/container-images.md</files>
  <precondition>`git diff --quiet 714f74af HEAD -- .claude/skills/spike-findings-axon5-dcb-courses` exits 0, so the base line numbers of the edit map hold.</precondition>
  <read_first>
    - .claude/skills/spike-findings-axon5-dcb-courses/SKILL.md (55 lines)
    - .claude/skills/spike-findings-axon5-dcb-courses/references/decision-capture-and-retries.md (89 lines)
    - .claude/skills/spike-findings-axon5-dcb-courses/references/kotlin-ids-tags-serialization.md (102 lines)
    - .claude/skills/spike-findings-axon5-dcb-courses/references/axon-server-runtime.md (74 lines)
    - .claude/skills/spike-findings-axon5-dcb-courses/references/container-images.md (88 lines)
    - the cited sections and bullets of docs/adr/0005, 0006, 0007, 0008, 0011, 0024, 0026 and 0042 (find each label with grep before reading around it)
  </read_first>
  <action>
Apply the edit map of the context to the five files with the Edit tool (D-A, D-B, D-C). Work file by file, from the
highest base line of a file down to the lowest, so the base line numbers of the remaining items stay valid. Before each
replacement, confirm that the base lines start and end as the anchors say; if one does not, stop and report it as
blocked instead of guessing. Keep every line the map does not name exactly as it is, including the code snippets, the
Constraints and Origin sections and the YAML service definition of the runtime reference (D-D). Do not change line 3
(the description) or the context and metadata blocks of `SKILL.md` (D-E), and do not touch `sources/` or
`.planning/spikes/` (D-C).

Before committing, open each ADR the map cites and confirm that the cited section or bullet says what the new sentence
claims it says; the gate checks that every cited label exists exactly once. If a cited label does not say it, report the
mismatch as blocked with the file and line instead of rewording the citation on your own.

Run the gate below: the new citations present, the kept knowledge present, the restated copies gone, headings and tags
of every file equal to the base, no file with more lines over 120 columns than at the base, the description unchanged,
every cited ADR label present, then `spotlessCheck` and the lint steps that read these files. Fix a failure at its
cause, never with a suppression or a skipped step. Commit the five files:
`docs(261217-kez): cite the owners in the spike-findings skill`.
  </action>
  <verify>
    <automated>export LC_ALL=C; BASE=$(git log --format=%H -E --invert-grep --grep='^docs\(261217-kez\)' --grep='^fix\(261217-kez\)' -n 1); D=.claude/skills/spike-findings-axon5-dcb-courses; S=$D/SKILL.md; R=$D/references; j() { tr '\n' ' ' < "$2" | tr -s ' ' | grep -c -F -- "$1"; }; e() { test "$1" -eq "$2" || { echo "gate: $3 is $1, expected $2"; return 1; }; }; chk() { F=$1; X=$2; shift 2; for p in "$@"; do e "$(j "$p" "$F")" "$X" "presence in $F of: $p" || return 1; done; }; chk "$S" 1 '- Decision-record capture follows ADR-0006, and conflict retries follow ADR-0024.' '- The local Docker prerequisites follow ADR-0008 (section Local prerequisites).' 'ADR-0011 owns the runtime decisions and ADR-0005 the licence and the token' 'ADR-0006 owns the capture, ADR-0024 the retry and ADR-0026 the creation slices' 'ADR-0007 owns their decisions' 'ADR-0008 owns the image settings and the local prerequisites' 'Spikes run in the order 003' '- 005-paketo-web-and-boot-images' && chk "$S" 0 'classic image store' 'env_file' 'mix-ins' 'MIN+10' 'variant A' && chk "$R/decision-capture-and-retries.md" 1 '- Decision-record capture follows ADR-0006, and conflict retries follow ADR-0024.' 'the seam that ADR-0006 chose' 'ADR-0006 (bullet The conflicting event) says how often the engine reads it' '2. **Attempt numbering** follows ADR-0006 (bullet Retries).' 'ADR-0024 owns its placement, its policy and the decorator that runs it' 'Removal criteria of [UP-0026]' '4. **Wiring in Spring Boot** follows ADR-0006 (bullet Capture)' 'ADR-0006 (Confirmation) names the safeguard' '42 attempts, 30 conflicts and a maximum attempt of 4' 'ADR-0006 (Pros and Cons of the Options) gives the four workarounds' 'ADR-0024 (Pros and Cons of the Options) gives the reason against it (UP-0003)' 'ADR-0026 (bullet Creation slices)' '`ConsistencyMarker.RESOURCE_KEY`' 'Per-`ProcessingContext` accumulator' 'ExponentialBackOffRetryPolicy(5)' 'DECORATION_ORDER = MIN+1000' '**A plain retry policy**' '**Concurrency tests that dispatch from one thread**' '`APPEND_EVENTS` phase is 29000' && chk "$R/decision-capture-and-retries.md" 0 'Do **not** also register' 'Do not build this chain' '0021-stacked-message-stream' 'count records per' 'Creation slices must source' 'four workarounds and still lacks' 'without unwrapping' 'the target after that release' 'with only the message text' && chk "$R/kotlin-ids-tags-serialization.md" 1 'ADR-0007 owns its decisions.' 'own implementation as ADR-0007 decides' 'one generator that ADR-0007 and ADR-0025 decide' '2. **ID value class** (ADR-0007):' 'as ADR-0007 decides (bullet `KotlinTagResolver`)' 'names and versions that ADR-0042 decides' 'as ADR-0007 decides (section Serialization' '(bullets Entities register with `UUID` and `axon-kotlin`)' '7. **Permanent tests**: ADR-0007 (Confirmation) names them.' 'ADR-0007 (bullet `KotlinTagResolver`) describes the silent mismatch' '(ADR-0007, bullet `axon-kotlin`)' 'ADR-0007 (bullet Sealed results carry `@JsonTypeInfo`)' 'ADR-0007 (bullet Own codec, no library)' 'as the rule on `!!` in `.planning/codebase/CONVENTIONS.md` says.' '`0123456789abcdefghjkmnpqrstvwxyz`' '100 000 random round trips' 'lands on the field' '`data object` deserialises to the singleton' 'for every annotation form (`@EventTag`, `@field:`, `@get:`)' '`MissingEntityStrategy.FAIL`' 'Give explicit type arguments' 'value-class JVM ABI' '"@Configuration class may not be final". The rule on `proxyBeanMethods` and the Kotlin Spring plugin is in `.planning/codebase/CONVENTIONS.md`.' && chk "$R/kotlin-ids-tags-serialization.md" 0 'D-03..D-10' '02-CONTEXT' 'D-06/D-09' '(mandatory)' 'mix-in per sealed result' 'Contracts need no Jackson dependency' 'must be on the command service classpath' 'de.fxlae' 'Cannot construct instance' 'silently match nothing' 'requireNotNull(x)' 'no mature JVM library' '`kotlin("plugin.spring")`: "@Configuration' && chk "$R/axon-server-runtime.md" 1 '- The local Docker prerequisites follow ADR-0008 (section Local prerequisites).' 'ADR-0011 (section The runtime) and ADR-0005 decide' 'need no hostname tricks (ADR-0011, bullet DCB context without an init container)' '`axon.axonserver.servers=axonserver:8124` inside compose' '5. **Licence**: ADR-0005 owns' 'ADR-0005 (bullet Absent, not empty)' '`AxoniqConsoleCoordinationService.kt:69`' 'ADR-0011 (bullet DCB context without an init container) rules both out' '(bullet The token). Axon Server binds it' '`axonserver.console.axoniq.io`' 'AXONIQ_UPDATE_CHECKER_DISABLED=true' '`forceReconnectThroughServers=true`' '`/bin/sh` is dash' 'Prove DCB functionally' 'qualify by name' 'Probing licence enforcement with fake tokens' 'the application limit is not enforced' '`TerminalEventMessage`' 'withDcbContext(true)' && chk "$R/axon-server-runtime.md" 0 'classic image store' 'Every restart resets the window' 'a double init corrupts' 'orphans the stored contexts' 'Token format is' 'put a Platform token in' 'pin by digest in the real build' 'IndexOutOfBoundsException' && chk "$R/container-images.md" 1 '- The local Docker prerequisites follow ADR-0008 (section Local prerequisites).' 'ADR-0008 (section Boot images) owns the settings' '2. **Frontend**: ADR-0008 (section Frontend image)' 'The full verified file is `sources/005-' '`/actuator/health/readiness` for services and `/healthz` for the UI' '**Env defaults** (INFRA-17)' 'ADR-0008 (section Boot images, INFRA-09)' 'health-checker traps: ADR-0008 (section Boot images)' 'No buildpack groups passed detection' '**Generated nginx config** (`BP_WEB_SERVER_*` and an include file): ADR-0008' 'nginx on `ubuntu-noble-run-tiny`: ADR-0008' 'The Paketo sample `mime.types`: ADR-0008' 'The `pack` CLI: ADR-0008' 'ADR-0008 (section Local prerequisites, UP-0011 and UP-0012)' 'says why `off` stays' '`paketobuildpacks/builder-noble-java-tiny`' '`-Xmx302955K`' '`uwsgi_temp_path`/`scgi_temp_path`' '`builder-jammy-base`: amd64 only.' 'Memory calculator fails fast' 'Build times on colima' 'BPE_PREPEND_JAVA_TOOL_OPTIONS' && chk "$R/container-images.md" 0 'containerd-snapshotter' 'Fix: classic store' 'never answers AAAA' 'Liberica already adds it' 'Run image: full' '`listen {{port}};`' 'by digest in the catalog' 'never appear in `Config.Env`' 'rather than a demonstrated necessity' && ( for f in "$S" "$R/decision-capture-and-retries.md" "$R/kotlin-ids-tags-serialization.md" "$R/axon-server-runtime.md" "$R/container-images.md"; do B=$(git show "$BASE:$f") || exit 1; test "$(grep -E '^#{1,3} |^<' "$f")" = "$(printf '%s\n' "$B" | grep -E '^#{1,3} |^<')" || { echo "gate: headings or tags of $f changed"; exit 1; }; test "$(awk 'length>120' "$f" | wc -l)" -le "$(printf '%s\n' "$B" | awk 'length>120' | wc -l)" || { echo "gate: $f has more lines over 120 columns than at the base"; exit 1; }; done ) && { test "$(sed -n 3p "$S")" = "$(git show "$BASE:$S" | sed -n 3p)" || { echo 'gate: the description of the spike-findings skill changed'; false; }; } && ( for c in '0005|- **Absent, not empty.**' '0005|- **The token.**' '0006|- **Capture.**' '0006|- **Retries.**' '0006|- **The conflicting event.**' '0006|### Confirmation' '0006|## Pros and Cons of the Options' '0007|- **Own codec, no library.**' '0007|- **`KotlinTagResolver`.**' '0007|- **Entities register with `UUID`.**' '0007|- **`axon-kotlin`.**' '0007|- **Sealed results carry `@JsonTypeInfo`.**' '0007|### Serialization' '0007|### Confirmation' '0008|### Boot images' '0008|### Frontend image' '0008|### Local prerequisites' '0008|## Pros and Cons of the Options' '0011|### The runtime' '0011|- **DCB context without an init container.**' '0024|## Pros and Cons of the Options' '0026|- **Creation slices.**'; do a=${c%%|*}; l=${c#*|}; e "$(cat docs/adr/$a-*.md | grep -c -F -- "$l")" 1 "cited label $l in ADR-$a" || exit 1; done ) && mise x -- ./gradlew spotlessCheck --console=plain -q && mise x -- scripts/lint.sh link-cycles typos latin-script editorconfig</automated>
    <!-- new citation phrases, joined text, 6 in SKILL.md, 12 in decision-capture, 15 in kotlin, 7 in runtime, 14 in container-images [HEAD=0 EXPECT==1 @714f74af] -->
    <!-- kept knowledge phrases, joined text, 2 in SKILL.md, 7 in decision-capture, 8 in kotlin, 12 in runtime, 7 in container-images [HEAD=1 EXPECT==1 @714f74af GUARD MUTATION: deleting the uwsgi_temp_path line of container-images turns the gate red, dry-run on a scratch clone] -->
    <!-- restated copies, joined text, 5 in SKILL.md, 9 in decision-capture, 13 in kotlin, 8 in runtime, 9 in container-images [HEAD=1 EXPECT==0 @714f74af] -->
    <!-- exit status of the headings and tags comparison with the base [HEAD=0 EXPECT==0 @714f74af GUARD MUTATION: an added heading turns the gate red, dry-run on a scratch clone] -->
    <!-- exit status of the long-line comparison with the base [HEAD=0 EXPECT==0 @714f74af GUARD MUTATION: lengthening the Build times bullet of container-images past 120 columns turns the gate red, dry-run on a scratch clone] -->
    <!-- exit status of the description comparison with the base [HEAD=0 EXPECT==0 @714f74af GUARD MUTATION: one changed word of line 3 of SKILL.md turns the gate red, dry-run on a scratch clone] -->
    <!-- cited ADR labels, 22 labels in 8 ADRs [HEAD=1 EXPECT==1 @714f74af GUARD MUTATION: renaming the bullet Creation slices of ADR-0026 turns the gate red, dry-run on a scratch clone] -->
    <!-- exit status of spotlessCheck and the four lint steps [HEAD=0 EXPECT==0 @714f74af GUARD MUTATION: a Cyrillic letter in container-images makes the latin-script step exit 1, dry-run on a scratch clone] -->
  </verify>
  <done>Every item of the edit map is applied and no other line changed; the gate's citation, kept-knowledge, removed-copy,
  heading, long-line, description and ADR-label checks pass; `spotlessCheck` and the link-cycles, typos, latin-script
  and editorconfig steps pass; one `docs(261217-kez)` commit holds the five files.</done>
</task>

<task type="auto">
  <name>Task 3: Answer the ADR-0029 review question, close the three todos with Outcome notes, run every gate and write the SUMMARY</name>
  <files>.planning/todos/pending/2026-12-14-make-the-dependency-conflict-resolver-skill-follow-adr-0029.md, .planning/todos/pending/2026-12-14-make-the-spike-findings-skill-follow-adr-0029.md, .planning/todos/pending/2026-12-14-make-the-spring-context-di-reasoning-skill-follow-adr-0029.md, .planning/todos/completed/2026-12-14-make-the-dependency-conflict-resolver-skill-follow-adr-0029.md, .planning/todos/completed/2026-12-14-make-the-spike-findings-skill-follow-adr-0029.md, .planning/todos/completed/2026-12-14-make-the-spring-context-di-reasoning-skill-follow-adr-0029.md, .planning/quick/261217-kez-make-the-dependency-conflict-resolver-spike-findings-and-spr/261217-kez-SUMMARY.md</files>
  <read_first>
    - the three pending todos (the whole files)
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md (sections The four rules, Choosing the direction of a link, and Confirmation)
    - .planning/todos/completed/2026-12-14-make-adr-0014-follow-adr-0029.md (the form of an Outcome note)
    - .planning/quick/261216-nef-make-the-upstream-contribution-skill-follow-adr-0029-todo-pl/261216-nef-SUMMARY.md (the form of a SUMMARY of this series)
  </read_first>
  <action>
1. Re-check the citations: run `git grep -n -E 'spike-findings|spring-context-di-reasoning|dependency-conflict-resolver|references/(decision-capture|kotlin-ids|axon-server-runtime|container-images)' -- . ':!.claude/skills/spike-findings-axon5-dcb-courses' ':!.claude/skills/spring-context-di-reasoning' ':!.claude/skills/dependency-conflict-resolver' ':!.planning/quick' ':!.planning/quick-batches' ':!.planning/phases' ':!.planning/todos' ':!.planning/debug'`
   and classify every hit against the list in the context. A hit that cites one of the skills for a rule this plan now
   points elsewhere, or that describes a note in words the new note no longer supports, goes into the SUMMARY notes
   with its file, line and owner; do not edit it (`docs/tooling.md` lines 919-920 belong to the siblings that edit that
   page).
2. Answer the three review questions of ADR-0029 (its Confirmation) for each of the three skills, yes or no, each with
   one sentence: (1) purpose in one sentence with one reason to change; (2) every rule written only here, copied from no
   owner and copied by no other artifact: run `git grep -n -F` outside the skill, the planning history and
   `docs/upstream/` for these kept facts: "AXONIQ_UPDATE_CHECKER_DISABLED", "forceReconnectThroughServers",
   "uwsgi_temp_path", "builder-jammy-base", "MissingEntityStrategy.FAIL", "Xmx302955K", "fake tokens", "plain retry
   policy", "dispatch from one thread", and classify each hit (the compose file that applies a fact is a use, not a
   copy; a description in the codebase map is a finding for sibling 261217-key); (3) every link points to the owner of
   something the skill uses, none back to a user and none a mere mention, with the `link-cycles` result. A "no" that
   this plan caused (a copy left, a rule stated twice, a wrong owner, a link back) is fixed in a new
   `fix(261217-kez): <what it fixes>` commit before the SUMMARY, and the gates of Tasks 1 and 2 run again. A "no" that
   predates the plan is reported with its owner, unfixed. A "no" is a finding, never a verdict on clarity.
3. Close the three todos (D-H). For each, `git mv` it from `.planning/todos/pending/` to `.planning/todos/completed/`
   under the same file name. With the Edit tool, append to the front-matter `files:` list of each: for the
   dependency-conflict-resolver todo `  - .planning/PROJECT.md`; for the spring-context-di-reasoning todo
   `  - .planning/codebase/CONVENTIONS.md`; for the spike-findings todo the four reference files of Task 2, one item
   each. Then append one section `## Outcome` after the last section of each todo, in the form of the note of the
   ADR-0014 todo: the day and quick task 261217-kez; which restated rules became citations and of which owners (the
   dependency note: the Key Decisions of `.planning/PROJECT.md` and the `verify-touched-modules` skill; the spring note:
   the rule in `.planning/codebase/CONVENTIONS.md` and the `verify-touched-modules` skill; the spike-findings skill: the
   ADRs by reference, with the four stale copies of the context); what stayed as the skill's own knowledge or yield
   point; for the spike-findings todo, how D-B answered its open question and why the edits survive the spike-wrap-up
   workflow (D-C); for the spring todo, that the three copies became one rule and two pointers (D-G); the answers of
   step 2; and that the SUMMARY lists every citation. Change no existing line of a todo. Never run Prettier with
   `--write` on `.planning/`. Stage the six paths and commit with plain git (`git add`, then `git commit`), not
   `gsd-tools query commit`, which can drop the deletions (UP-0033):
   `docs(261217-kez): close the todos that make three skills follow ADR-0029`. Do not edit `.planning/STATE.md`; the
   batch completion updates its todo lines.
4. Write the SUMMARY in the form of the summaries of this series, with `status: complete` in its front matter and these
   sections, besides the usual ones of the summary template (step 5 fills in the Verification results):
   - `## Citations and owners`: one table per skill with one row per changed place (file, base lines, the restated rule
     by subject, the owner and the label cited, the new text in short), including the four stale copies and what the
     owner says today.
   - `## Kept working knowledge`: what stayed in each skill and why no other artifact holds it (D-D, the yield points
     of the notes).
   - `## Regeneration by the spike wrap-up`: why a later wrap-up keeps these edits (the facts of the context, D-C) and
     what an agent that wraps a new spike in one of these feature areas must keep (the citations, not new copies).
   - `## ADR-0029 review`: the answers of step 2 per skill.
   - `## Notes for the orchestrator`: no governed path changed; `.claude/CLAUDE.md` and `.planning/STATE.md` are
     unchanged; the pointers name `.planning/codebase/CONVENTIONS.md` by file and rule, so sibling 261217-key must keep
     the rule on `proxyBeanMethods` and the rule on `!!` in that file or repoint both pointers; the dependency note
     relies on Key Decisions rows 121 and 141 of `.planning/PROJECT.md`, which sibling 261217-kf2 does not edit; the
     findings of steps 1 and 2 with their owners (for example `docs/tooling.md` lines 919-920 for 261217-kf1 or
     261217-kf3).
   - `## Verification`: in the form of section 7 of `verify-touched-modules` (command, result, commit).
   Do not commit the SUMMARY: the orchestrator commits it.
5. Run the gate below on the committed tree (the `eol` step needs committed tracked files; the untracked SUMMARY does not
   stop it, and the gate checks its headings). The full `scripts/lint.sh` takes about ten minutes: give the call a tool
   timeout that covers it, up to 30 minutes, and send the output to a log in a directory of your own, as section 4 of
   `verify-touched-modules` says. No Kotlin or Gradle file changes, so Qodana does not run (section 3). A failure is
   fixed at its cause in a new `fix(261217-kez)` commit, never with a suppression, a baseline or a skipped step. Then
   write the results into the Verification section of the SUMMARY.
  </action>
  <verify>
    <automated>export LC_ALL=C; BASE=$(git log --format=%H -E --invert-grep --grep='^docs\(261217-kez\)' --grep='^fix\(261217-kez\)' -n 1); T=.planning/todos; Q=.planning/quick/261217-kez-make-the-dependency-conflict-resolver-spike-findings-and-spr; SM=$Q/261217-kez-SUMMARY.md; K=.claude/skills; R=$K/spike-findings-axon5-dcb-courses/references; e() { test "$1" -eq "$2" || { echo "gate: $3 is $1, expected $2"; return 1; }; }; ( for n in dependency-conflict-resolver spike-findings spring-context-di-reasoning; do TP=$T/pending/2026-12-14-make-the-$n-skill-follow-adr-0029.md; TC=$T/completed/2026-12-14-make-the-$n-skill-follow-adr-0029.md; case $n in dependency*) W='.planning/PROJECT.md' ;; spike*) W='spike-wrap-up' ;; *) W='.planning/codebase/CONVENTIONS.md' ;; esac; test ! -e "$TP" || { echo "gate: $TP is still pending"; exit 1; }; test -f "$TC" || { echo "gate: $TC is missing"; exit 1; }; e "$(grep -c -x '## Outcome' "$TC")" 1 "Outcome sections in $TC" || exit 1; O=$(awk '/^## Outcome$/{m=1} m' "$TC" | tr '\n' ' ' | tr -s ' '); for p in '261217-kez' 'SUMMARY' "$W"; do e "$(printf '%s\n' "$O" | grep -c -F -- "$p")" 1 "presence of $p in the Outcome of $TC" || exit 1; done; NS=$(git diff -M --numstat "$BASE" HEAD -- "$TP" "$TC") || exit 1; e "$(printf '%s\n' "$NS" | sed '/^$/d' | wc -l | tr -d ' ')" 1 "numstat lines of the move of the $n todo" || exit 1; e "$(printf '%s\n' "$NS" | awk '{print $2}')" 0 "deleted lines of the moved $n todo" || exit 1; done ) && LG=$(git log --format=%H -E --grep='^docs\(261217-kez\)' --grep='^fix\(261217-kez\)' "$BASE"..HEAD) && { test "$(printf '%s\n' "$LG" | sed '/^$/d' | wc -l | tr -d ' ')" -ge 3 || { echo 'gate: fewer than 3 commits of this item'; false; }; } && CH=$(git diff --name-only "$BASE") && UT=$(git ls-files --others --exclude-standard) && OUT=$(printf '%s\n%s\n' "$CH" "$UT" | sed '/^$/d' | sort -u | grep -v -x -F -e "$K/dependency-conflict-resolver/SKILL.md" -e "$K/spring-context-di-reasoning/SKILL.md" -e "$K/spike-findings-axon5-dcb-courses/SKILL.md" -e "$R/decision-capture-and-retries.md" -e "$R/kotlin-ids-tags-serialization.md" -e "$R/axon-server-runtime.md" -e "$R/container-images.md" -e "$T/pending/2026-12-14-make-the-dependency-conflict-resolver-skill-follow-adr-0029.md" -e "$T/pending/2026-12-14-make-the-spike-findings-skill-follow-adr-0029.md" -e "$T/pending/2026-12-14-make-the-spring-context-di-reasoning-skill-follow-adr-0029.md" -e "$T/completed/2026-12-14-make-the-dependency-conflict-resolver-skill-follow-adr-0029.md" -e "$T/completed/2026-12-14-make-the-spike-findings-skill-follow-adr-0029.md" -e "$T/completed/2026-12-14-make-the-spring-context-di-reasoning-skill-follow-adr-0029.md" -e "$SM" -e "$Q/261217-kez-PLAN.md" || true) && { test -z "$OUT" || { echo "gate: changed outside the plan: $OUT"; false; }; } && test -f "$SM" && e "$(grep -c -x 'status: complete' "$SM")" 1 'status line of the SUMMARY' && ( for h in '## Citations and owners' '## Kept working knowledge' '## Regeneration by the spike wrap-up' '## ADR-0029 review' '## Notes for the orchestrator' '## Verification'; do e "$(grep -c -x -F -- "$h" "$SM")" 1 "SUMMARY heading $h" || exit 1; done ) && mise x -- ./gradlew spotlessCheck --console=plain -q && mise x -- scripts/lint.sh</automated>
    <!-- the three todos in pending/ [HEAD=present EXPECT==absent @714f74af] -->
    <!-- Outcome sections per closed todo [HEAD=error:2 EXPECT==1 @714f74af] -->
    <!-- exit status of the loop over 261217-kez, SUMMARY and the owner in each Outcome note [HEAD=1 EXPECT==0 @714f74af] -->
    <!-- numstat lines per todo move [HEAD=0 EXPECT==1 @714f74af] -->
    <!-- deleted lines per moved todo [HEAD=absent EXPECT==0 @714f74af GUARD MUTATION: rewording an existing line of a todo makes it 1] -->
    <!-- commits of this item [HEAD=0 EXPECT>=3 @714f74af] -->
    <!-- exit status of the scope check [HEAD=0 EXPECT==0 @714f74af GUARD MUTATION: a stray file turns the gate red, dry-run on a scratch clone] -->
    <!-- status line of the SUMMARY [HEAD=error:2 EXPECT==1 @714f74af] -->
    <!-- exit status of the loop over the six SUMMARY headings [HEAD=1 EXPECT==0 @714f74af] -->
    <!-- exit status of spotlessCheck and the full lint [HEAD=0 EXPECT==0 @714f74af GUARD MUTATION: a Cyrillic letter in an Outcome note makes the latin-script step exit 1, dry-run on a scratch clone] -->
  </verify>
  <done>The three todos are in `completed/` with one Outcome note each, new `files:` entries and no changed line, and are
  gone from `pending/`; at least three `docs(261217-kez)` or `fix(261217-kez)` commits exist and nothing outside the
  plan's files changed; the SUMMARY holds the citations and owners, the kept knowledge, the wrap-up analysis, the
  ADR-0029 answers, the notes and the Verification list with `status: complete` and stays uncommitted; `spotlessCheck`
  and the full `scripts/lint.sh` pass on the committed tree.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| vendored upstream bytes to project note | ADR-0014 lets the project change only the marked note; any other byte breaks the pin of the upstream skill |
| skill to owner | An implementation agent follows a citation to the rule; a wrong label or a dropped fact sends it to build without a proven step |
| executor worktree to excluded paths | The item may not edit the ADRs, `.planning/codebase/*.md` (261217-key), `.planning/PROJECT.md` (261217-kf2), `docs/tooling.md` (261217-kf1, 261217-kf3), `.planning/spikes/`, `sources/` or STATE.md |
| repository to public | The skills and the todos become public on merge |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261217-kez-01 | Tampering | upstream bodies of the two vendored skills | medium | mitigate | Task 1's gate hashes each file without its note against the pinned blob of `config/agent-skills/kotlin-backend-agent-skills.properties` and checks the marker positions and the note line shape |
| T-261217-kez-02 | Tampering | working knowledge of the spike-findings skill | medium | mitigate | Task 2's gate requires the kept facts by phrase, the unchanged headings and tags, and the absence of every removed copy; the edit map gives each changed line its exact text and anchor |
| T-261217-kez-03 | Repudiation | citations of ADR sections and bullets | low | mitigate | Task 2's gate requires every cited label once in its ADR; the executor reads each cited place before committing and reports a mismatch instead of rewording |
| T-261217-kez-04 | Elevation of privilege | excluded paths | low | mitigate | Task 3's scope gate fails on any changed or untracked file outside `files_modified` and `files_deleted` |
| T-261217-kez-05 | Denial of service | link graph | low | mitigate | `link-cycles` runs in every task's gate and in the full lint |
| T-261217-kez-06 | Information disclosure | skill and todo texts | low | accept | The texts hold no secret; the runtime reference names only the variable of the Platform token, never a value; gitleaks runs in the pre-commit hook and in `scripts/lint.sh` |
| T-261217-kez-SC | Tampering | package installs | low | accept | Nothing is installed: the lint tools are the mise pins and Spotless runs at its catalog pins |
</threat_model>

<verification>
- Task gates: each task's automated verify passes on its commit; Task 3's on the final commit.
- Content: every restated rule in the two notes and the spike-findings skill is a citation of its owner; every observed
  fact, error message, measurement and snippet is unchanged; the vendored bodies hash to their pins; no description
  changed.
- Gates on the committed tree, per `verify-touched-modules`: `mise x -- ./gradlew spotlessCheck --console=plain` ends
  `BUILD SUCCESSFUL`, and `mise x -- scripts/lint.sh` passes every step (link-cycles and claude-md included).
- Scope: only the files of `files_modified` and `files_deleted` change.
</verification>

<success_criteria>
- A builder who asks where a rule of these skills is written is sent to one owner: an ADR, the Key Decisions of
  `.planning/PROJECT.md`, `.planning/codebase/CONVENTIONS.md` or the `verify-touched-modules` skill.
- The spikes' proven facts stay in the spike-findings skill, and a later spike wrap-up keeps the citations.
- The three todos are closed with Outcome notes, and the SUMMARY carries the citations, the kept knowledge and the
  ADR-0029 answers.
- Every gate passes on the committed tree.
</success_criteria>

<output>
Create `.planning/quick/261217-kez-make-the-dependency-conflict-resolver-spike-findings-and-spr/261217-kez-SUMMARY.md` when done
</output>

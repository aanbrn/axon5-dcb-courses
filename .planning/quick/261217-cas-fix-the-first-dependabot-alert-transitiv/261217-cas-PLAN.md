---
phase: quick-261217-cas
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - gradle/libs.versions.toml
  - platform/build.gradle.kts
  - docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md
  - .planning/quick/261217-cas-fix-the-first-dependabot-alert-transitiv/261217-cas-SUMMARY.md
autonomous: true
requirements: [INFRA-11, CICD-04]

estimate:
  tokens: 55000
  raw_tokens: 110000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "The runtime classpath of :command-service resolves com.google.guava:guava 33.8.0-android, a release outside the range of GHSA-xxph-c9ww-hj94 (>= 4.0, <= 33.7.1-jre), selected through an `api` constraint of :platform; Gradle still picks the jreRuntimeElements variant (the -jre jar) for it, and no other project's runtime classpath gains Guava"
    - "The version lives only in gradle/libs.versions.toml (a `guava` version key and a `guava` library alias), so Renovate maintains it like every other catalog entry, and renovate.json5 is unchanged because the `workarounds:guavaVariants` preset that config:best-practices pulls in already keeps the -android flavour"
    - "The comment above the constraint in platform/build.gradle.kts names the alert, the path that brings the vulnerable Guava (gRPC 1.84.1, which the Spring Boot BOM selects for the Axon Server connector) and the removal condition (the gRPC on the runtime classpath requests a Guava that no advisory covers; gRPC 1.86.0 is the first that requests 33.7.2-android), and cites ADR-0045"
    - "The command service still works against Axon Server on the new Guava: `:command-service:check`, which runs the integration suite through the gRPC connector, passes, and so does the full `build`"
    - "ADR-0045 holds the rule for alerts on transitive dependencies: fix with an `api` constraint in :platform on a catalog entry, with a comment that gives the reason and the removal condition; never dismiss an alert without the author's decision; practical exploitability is weighed in the pull request but does not decide whether to fix. The rule has its considered options, driver, consequences, confirmation and the first case in More Information; checkAdrs passes"
    - "spotlessCheck, checkBuildScripts, checkAdrs, both architecture suites, the full scripts/lint.sh and scripts/qodana.sh pass on the final commit"
  artifacts:
    - path: "gradle/libs.versions.toml"
      provides: "The single version source of the Guava constraint"
      contains: "guava = \"33.8.0-android\""
    - path: "platform/build.gradle.kts"
      provides: "The constraint that lifts Guava, with its reason and removal condition"
      contains: "api(libs.guava)"
    - path: "docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md"
      provides: "The owner of the rule for alerts on transitive dependencies"
      contains: "**Alerts on transitive dependencies.**"
  key_links:
    - from: "platform/build.gradle.kts"
      to: "gradle/libs.versions.toml"
      via: "`api(libs.guava)` in the `constraints` block resolves the `guava` library alias and its `version.ref`"
    - from: "platform/build.gradle.kts"
      to: "docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md"
      via: "the comment above the constraint cites ADR-0045, the owner of the rule it applies"
    - from: "build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts"
      to: "platform/build.gradle.kts"
      via: "every `implementation` and `*Implementation` configuration gets `platform(project(\":platform\"))`, so the constraint reaches the runtime classpath of :command-service (unchanged file, read only)"
---

<objective>
Close Dependabot alert #1, the first alert that the submitted Gradle graph raised, and record how an alert on a
transitive dependency is fixed. The alert is GHSA-xxph-c9ww-hj94 (CVE-2026-102554, severity high): deserializing
Guava's CompactHashMap, CompactHashSet or MapMakerInternalMap can allocate memory without bound. Guava
33.6.0-android is on the runtime classpath of `:command-service` only because gRPC brings it to the Axon Server
connector. No file of the repository names Guava, so Renovate cannot open a security pull request for it.

Purpose: the first alert ends in a fix, and every later alert on a transitive dependency follows a written rule
instead of an improvised one.
Output: a `guava` catalog entry and an `api` constraint in `:platform` (with its reason and removal condition), the
rule in ADR-0045, and the SUMMARY. `renovate.json5` and every governed path stay untouched (see F7).

Decisions taken in planning (the planner's discretion, reported to the author at final approval):

- P1, version 33.8.0-android. It is the newest Guava release (2026-11-02, past the seven-day cooldown), no advisory
  covers it (F2), and Renovate would propose it at once if the catalog started at the first patched 33.7.2. If
  `:command-service:check` fails on a linkage error from gRPC or the connector with it, Task 1 falls back to
  33.7.2-android, the first patched release and the one gRPC 1.86.0 itself requests, and the SUMMARY says why.
- P2, the -android flavour. gRPC requests the -android flavour, and GitHub names 33.7.2-android as the first patched
  version. For a JVM project, Guava's Gradle module metadata maps both flavours to the same -jre jar (F3), so the
  flavour only decides which coordinate the graph reports. Keeping the one that gRPC requests means the graph shows a
  single Guava flavour, and the removal check compares like with like.
- P3, a plain `api` constraint, not `strictly` and not `enforcedPlatform`. It is a lower bound: Gradle takes the
  highest requested version, so a later gRPC that requests a newer Guava wins without an edit. This is the form that
  INFRA-11 and the `dependency-conflict-resolver` project note give a single library.
- P4, no change to renovate.json5 (governed). Renovate's `workarounds:guavaVariants` preset keeps Guava on its
  flavour, and `config:best-practices` pulls it in through `config:recommended` and `workarounds:all` (F6). The catalog
  entry is not a direct dependency of any module, but Renovate's gradle manager reads every versioned catalog entry,
  so it updates the version and turns a later alert into a security pull request.
- P5, the reason and the removal condition sit above the constraint in `platform/build.gradle.kts`, where the override
  happens. The catalog comment says only what the entry is, where its reason is, and why it has the -android flavour,
  so neither file repeats the other (ADR-0029).
- P6, no UPSTREAM marker and no UP record. A dependency that has not yet adopted a patched release is not a defect of
  gRPC or the connector, and ADR-0045 gives the removal condition, not an upstream record.
- P7, the codebase map (`.planning/codebase/STACK.md`, `ARCHITECTURE.md`) lists the constraints of `:platform` as a
  dated snapshot. This task leaves it unchanged, as earlier quick tasks did, so the generated sections of
  `.claude/CLAUDE.md` stay unchanged too.

Planner checkpoints (2026-12-17): the assumption-delta scan returned `skipped: phase_unresolved` (a quick task has no
roadmap section; advisory, not raised). The schema push gate does not apply: no ORM or schema file is in scope. The
API coverage detector over this plan returned `detected: true` on one signal, "integration suite through the gRPC
connector", which names the existing test suite, not a new integration. The task integrates no external API, so
`COVERAGE.md` beside this plan holds the reasoned `No external API integration` declaration, which
`validateCoverageMatrix` accepts (`none_declared: true`, no errors). `check api-coverage.verify-pre` cannot resolve a
quick-task directory (`phase_lookup_failed`), as in quick task 261216-poq.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@platform/build.gradle.kts
@gradle/libs.versions.toml
@docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md
@docs/templates/adr.md
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@.claude/skills/verify-touched-modules/SKILL.md
@.claude/skills/writing-for-readers/SKILL.md

From `.claude/skills/dependency-conflict-resolver/SKILL.md`, read only the Project note (lines 6-14). Do not read
`renovate.json5` or `docs/tooling.md`: neither changes, and F6 and F7 give what the task needs from them.

<facts>
Researched by the planner on 2026-12-17; the executor relies on them and re-checks only where a step says so.

- F1. The advisory (`gh api /advisories/GHSA-xxph-c9ww-hj94`): CVE-2026-102554, severity high, package
  `com.google.guava:guava`, vulnerable range `>= 4.0, <= 33.7.1-jre`, first patched `33.7.2-android`.
- F2. Maven Central (`maven-metadata.xml` of `com.google.guava:guava`) lists 33.7.2-android and -jre (published
  2026-09-29) and 33.8.0-android and -jre (2026-11-02); 33.8.0-jre is the latest. The advisory database returns no
  advisory for `com.google.guava:guava@33.8.0-android`.
- F3. The Gradle module metadata of guava 33.8.0-android has a `jreRuntimeElements` variant (`org.gradle.jvm.environment`
  `standard-jvm`) whose file is `../33.8.0-jre/guava-33.8.0-jre.jar`, with dependencies failureaccess 1.0.3,
  listenablefuture 9999.0-empty-to-avoid-conflict-with-guava, jspecify 1.0.1, error_prone_annotations 2.52.0
  (published 2026-11-02) and j2objc-annotations 3.1. At HEAD, `dependencyInsight` of `:command-service` already
  selects `jreRuntimeElements` for 33.6.0-android.
- F4. Baseline at HEAD 3d5bcc20: `dependencyInsight --dependency com.google.guava:guava --configuration
  runtimeClasspath` over all ten projects finds Guava only in `:command-service` (33.6.0-android, two header lines)
  and prints "No dependencies matching given input were found" for the other nine. The path: `io.grpc:grpc-api`
  1.84.1, selected by `org.springframework.boot:spring-boot-dependencies:4.1.3` (which imports `grpc-bom`
  1.84.1) above the gRPC 1.79.0 that `io.axoniq:axonserver-connector-java:2026.1.1` requests, which
  `io.axoniq.framework:axon-server-connector:5.4.1` brings.
- F5. gRPC releases on Maven Central and the Guava each `grpc-api` POM requests: 1.84.1 and 1.85.1 request
  33.6.0-android; 1.86.0 requests 33.7.2-android.
- F6. Renovate 45.24.6 (the `npm:renovate` pin of `mise.toml`) defines `workarounds:guavaVariants`
  (`matchPackageNames: ["com.google.guava:guava"]`, `versionCompatibility: "^(?<version>.+)-(?<compatibility>jre|android)$"`,
  added by renovatebot/renovate#47554) inside `workarounds:all`, which `config:recommended` extends and
  `config:best-practices` (the repository's preset) extends in turn. Renovate's maven versioning has no flavour logic
  of its own, so without the preset it would propose `-jre`, which Maven ordering ranks above `-android`. A
  security pull request picks the lowest fixed version by default (`vulnerabilityFixStrategy=lowest`).
- F7. Governed paths (`governance/governed-paths.txt`): `renovate.json5`, `build.gradle.kts`, `settings.gradle.kts`,
  `gradle.properties`, `build-logic` plugins and `config/detekt/**` are governed. `gradle/libs.versions.toml`,
  module build scripts such as `platform/build.gradle.kts`, and `docs/adr/**` are not. This task touches no governed
  path.
- F8. The service deserializes no Java serialization stream: no `ObjectInputStream`, `readObject` or
  `java.io.Serializable` in any Kotlin source under `backend` or `tooling`, and Axon converts payloads with Jackson
  (`axon.converter.general: jackson` in `backend/command-service/src/main/resources/application.yml`), while
  Axon Server traffic is protobuf over gRPC. The vulnerable path needs Java deserialization of attacker data, so the
  practical risk is low. The fix is still required (ADR-0045, Task 2).
- F9. Every `implementation` and `*Implementation` configuration of a Kotlin module gets
  `platform(project(":platform"))` (`build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts`, lines 20-26),
  so an `api` constraint of `:platform` reaches every runtime and test classpath of the services.
- F10. Gate baselines measured at HEAD 3d5bcc20: catalog `guava` version line 0, catalog `guava` library line 0,
  non-comment `api(libs.guava)` in `platform/build.gradle.kts` 0, `GHSA-xxph-c9ww-hj94` in it 0; in ADR-0045: rule
  bullets between the "rules follow." sentence and `### Consequences` 8, lines matching `^[A-Z][a-z]+ rules follow\.$`
  1, `Nine rules follow.` 0, `**Alerts on transitive dependencies.**` 0, top-level bullets of Considered Options 4,
  of Decision Drivers 6, `261217-cas` 0, `GHSA-xxph-c9ww-hj94` 0.
</facts>
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Lift Guava through a catalog entry and a :platform constraint, and prove it wins end to end</name>
  <files>gradle/libs.versions.toml, platform/build.gradle.kts</files>
  <read_first>
    - platform/build.gradle.kts (the `constraints` block and the form of its comments)
    - gradle/libs.versions.toml (the `java-uuid-generator` and `konsist` entries in `[versions]` and `[libraries]`, the form to follow)
    - .claude/skills/verify-touched-modules/SKILL.md (sections 1, 2 and 4)
  </read_first>
  <action>
Catalog, per P1, P2 and P5. In `[versions]`, directly after the `konsist` key, add `guava = "33.8.0-android"` with a
`#` comment above it in the style of its neighbours, covering three points in this order: it is in no imported BOM and
no module depends on it directly; `:platform` constrains it, and the comment there gives the reason and the removal
condition; the -android flavour is the one gRPC requests, Guava's Gradle module metadata gives a JVM project the -jre
jar for either flavour, and Renovate keeps the flavour (`workarounds:guavaVariants`). In `[libraries]`, directly after
the `java-uuid-generator` entry, add `guava = { module = "com.google.guava:guava", version.ref = "guava" }`, with no
comment, like `java-uuid-generator`.

Platform, per P3 and P5. In the `constraints` block of `platform/build.gradle.kts`, after `api(libs.konsist)`, add
`api(libs.guava)` with a `//` comment paragraph above it that says, as a short story: Dependabot alert
GHSA-xxph-c9ww-hj94 (CVE-2026-102554) covers the Guava that gRPC 1.84.1 requests (33.6.0-android); the Spring Boot
BOM selects that gRPC for the Axon Server connector (F4); Gradle takes the higher catalog version, so this constraint
lifts Guava to a patched release; remove it once the gRPC on the runtime classpath requests a Guava that no advisory
covers by itself, which gRPC 1.86.0, requesting 33.7.2-android, is the first to do (F5); ADR-0045 owns the rule. Cite
`ADR-0045` in the comment. Write no slash-star sequence in a comment. Use `api(...)` without `strictly` or
`because`, as the other constraints do.

Prove the change end to end, each Gradle run in the foreground with its output in a log under `mktemp -d`:
1. Run `dependencyInsight` for `com.google.guava:guava` on `runtimeClasspath` of all ten projects in one invocation
   (the automated command below). Guava resolves to 33.8.0-android in `:command-service` through the constraint, the
   selected variant is still `jreRuntimeElements`, and the other nine projects still have no Guava (F4).
2. Run `mise x -- ./gradlew :command-service:check spotlessCheck checkBuildScripts --console=plain`. Docker is needed:
   the integration suite starts Axon Server and talks to it through the gRPC connector on the new Guava jar. Run
   `spotlessApply` on a formatting failure. If `:command-service:check` fails with a linkage error
   (`NoSuchMethodError`, `NoClassDefFoundError`, `IncompatibleClassChangeError`) raised from `io.grpc` or
   `io.axoniq` code, apply the fallback of P1: set the catalog version to 33.7.2-android, adapt the version in the
   gate below, rerun both steps and record the reason for the SUMMARY. Fix any other failure at its cause
   (verify-touched-modules section 5).

Commit both files with the subject `fix(261217-cas): lift Guava above the vulnerable release through :platform`.
  </action>
  <verify>
    <automated>d="$(mktemp -d)" && args=() && for p in contracts-kernel contracts-events contracts-commands contracts-queries serialization-jackson test-support architecture-rules command-service code-rules doctor; do args+=(":$p:dependencyInsight" --dependency com.google.guava:guava --configuration runtimeClasspath); done && mise x -- ./gradlew "${args[@]}" --console=plain >"$d/insight.log" 2>&1 && test "$(grep -c '^com.google.guava:guava:33.8.0-android$' "$d/insight.log")" -ge 1 && test "$(grep -c '^com.google.guava:guava:33.6.0-android$' "$d/insight.log")" -eq 0 && test "$(grep -c '^No dependencies matching given input were found' "$d/insight.log")" -ge 9 && grep -q 'Variant jreRuntimeElements' "$d/insight.log" && test "$(grep -c -E '^guava = "33\.8\.0-android"$' gradle/libs.versions.toml)" -ge 1 && test "$(grep -c -E '^guava = \{ module = "com\.google\.guava:guava", version\.ref = "guava" \}$' gradle/libs.versions.toml)" -ge 1 && test "$(grep -v '^ *//' platform/build.gradle.kts | grep -c -F 'api(libs.guava)')" -ge 1 && grep -q 'GHSA-xxph-c9ww-hj94' platform/build.gradle.kts && grep -q 'ADR-0045' platform/build.gradle.kts && mise x -- ./gradlew :command-service:check spotlessCheck checkBuildScripts --console=plain >"$d/check.log" 2>&1</automated>
    Gate baselines, measured on HEAD 3d5bcc20 (F4, F10):
    - header lines `com.google.guava:guava:33.8.0-android` in the insight log [HEAD=0 EXPECT>=1]
    - header lines `com.google.guava:guava:33.6.0-android` (exact line, so the `33.6.0-android -> 33.8.0-android` request lines do not count) [HEAD=2 EXPECT==0]
    - "No dependencies matching" lines, one per project without Guava; ten projects, and the 33.8.0 line proves one has it [HEAD=9 EXPECT>=9 GUARD MUTATION: a constraint that puts Guava on the runtime classpath of another project]
    - `Variant jreRuntimeElements` [HEAD=present EXPECT==present GUARD MUTATION: a version or flavour that moves the JVM consumer onto the android jar]
    - catalog version line [HEAD=0 EXPECT>=1]
    - catalog library line [HEAD=0 EXPECT>=1]
    - non-comment `api(libs.guava)` in platform/build.gradle.kts [HEAD=0 EXPECT>=1]
    - `GHSA-xxph-c9ww-hj94` in platform/build.gradle.kts [HEAD=absent EXPECT==present]
    - `ADR-0045` in platform/build.gradle.kts [HEAD=absent EXPECT==present]
  </verify>
  <done>
`:command-service` resolves Guava 33.8.0-android (or 33.7.2-android under the recorded fallback) through the
`:platform` constraint on the -jre jar, no other project gains Guava, the comment gives the alert, the path, the
removal condition and ADR-0045, `:command-service:check`, `spotlessCheck` and `checkBuildScripts` pass, and the change
is committed.
  </done>
  <reversibility rating="reversible">Removing one constraint line and one catalog entry restores the previous resolution.</reversibility>
</task>

<task type="auto">
  <name>Task 2: Write the rule for alerts on transitive dependencies into ADR-0045</name>
  <files>docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md</files>
  <read_first>
    - docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md (whole file)
    - docs/templates/adr.md (section order and the MADR form)
    - .claude/skills/writing-for-readers/SKILL.md (before drafting: the reader line and the detail tree)
  </read_first>
  <action>
Extend ADR-0045 so that it owns the rule the author set for this task: an alert on a transitive dependency is fixed by
a constraint in `:platform` that has a reason and a removal condition, never closed by dismissing it without the
author's decision; how exploitable the flaw is gets weighed in the pull request, and it does not decide whether the fix
is made. Follow writing-for-readers. The reader knows the alert chain of the ADR (graph, Dependabot alert, Renovate
security pull request) and learns where that chain stops for a transitive dependency and what closes it instead.
Write in the voice and line width of the existing text (120 columns, Prettier formats Markdown). Change nothing else
in the ADR.

The edits, in file order:
1. Front matter: keep `status` and `date`, and make `decision-makers` name both quick tasks:
   `["repository author (quick tasks 261216-poq and 261217-cas, decisions of 2026-12-16 and 2026-12-17)"]`.
2. Context and Problem Statement: before the closing question, add one short paragraph. The first submission raised
   an alert on 2026-12-17 on Guava, which no file of the repository names, because gRPC brings it to the Axon Server
   connector. Renovate changes only a version that a file of the repository declares, so no security pull request
   comes for it, and the alert stays open until the library that brings it moves or someone acts. Then widen the
   closing question so it also asks how an alert on such a dependency is closed.
3. Decision Drivers: add one bullet that an alert ends in a fix, also when the vulnerable dependency is transitive.
4. Considered Options: add a fifth group, how an alert on a transitive dependency is closed: waiting for a release of
   the library that brings it, versus dismissing the alert, versus a constraint in `:platform` (chosen).
5. Decision Outcome: add the constraint in `:platform` to the "Chosen options" sentence, change the count sentence to
   `Nine rules follow.`, and add the rule as the second bullet, right after **Alerts and security pull requests.**,
   headed `**Alerts on transitive dependencies.**`. The rule says: why no security pull request comes (the
   version is declared nowhere); the fix is an `api` constraint in `:platform` that references a catalog entry with a
   patched version (INFRA-11), so Gradle picks it in every module that the platform aligns and Renovate maintains it
   from then on, a later security pull request included; the comment above the constraint names the alert, the
   library that brings the vulnerable version and the removal condition, which is that this library requests a
   version that no advisory covers; an alert is dismissed only by the author's decision; the pull request weighs how
   exploitable the flaw is in the services, and that weighing does not decide whether the fix is made.
6. Consequences: one Good bullet (an alert on a transitive dependency closes with one reviewed pull request, without
   waiting for a release of the library that brings it) and one Bad bullet (a constraint stays until someone removes
   it, and until then Renovate keeps moving it, so it can hold the library above the version that the library that
   brings it requests).
7. Confirmation: one bullet: for each constraint of the rule, `dependencyInsight --dependency <group>:<name>
   --configuration runtimeClasspath` of every project that resolves the library shows the constrained version, and
   after the merge the alert closes once the next run of the submission workflow has posted the graph.
8. More Information: one bullet with the first case, from F1 to F8: alert #1 (GHSA-xxph-c9ww-hj94, CVE-2026-102554,
   the vulnerable range and first patched version), the path through gRPC 1.84.1 that the Spring Boot BOM selects
   above the connector's 1.79.0, gRPC 1.86.0 as the first gRPC that requests a patched Guava, the chosen version (the
   one Task 1 committed) and why the newest release past the cooldown, why the -android flavour (Guava's Gradle
   module metadata gives a JVM project the -jre jar either way; Renovate's `workarounds:guavaVariants` keeps the
   flavour), and the weighing: the services read no Java serialization from outside, so the practical risk was low,
   and the fix was made all the same.

Run the fast checks, then commit with the subject
`docs(261217-cas): add the rule for alerts on transitive dependencies to ADR-0045`. The full lint runs in Task 3
because its eol step needs a clean tree.
  </action>
  <verify>
    <automated>A=docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md && test "$(awk '/rules follow\.$/{f=1;next} /^### Consequences/{f=0} f && /^- \*\*/' "$A" | wc -l | tr -d ' ')" -eq 9 && test "$(grep -c -E '^[A-Z][a-z]+ rules follow\.$' "$A")" -le 1 && test "$(grep -c -F 'Nine rules follow.' "$A")" -ge 1 && test "$(grep -c -F '**Alerts on transitive dependencies.**' "$A")" -ge 1 && test "$(awk '/^## Considered Options/{f=1;next} /^## /{f=0} f && /^- /' "$A" | wc -l | tr -d ' ')" -eq 5 && test "$(awk '/^## Decision Drivers/{f=1;next} /^## /{f=0} f && /^- /' "$A" | wc -l | tr -d ' ')" -eq 7 && grep -q '261217-cas' "$A" && grep -q 'GHSA-xxph-c9ww-hj94' "$A" && mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain && mise x -- scripts/lint.sh typos vale latin-script link-cycles</automated>
    Gate baselines, measured on HEAD 3d5bcc20 (F10):
    - rule bullets of Decision Outcome [HEAD=8 EXPECT==9]
    - lines `^[A-Z][a-z]+ rules follow\.$` [HEAD=1 EXPECT<=1 GUARD MUTATION: a second count sentence left beside the new one]
    - `Nine rules follow.` [HEAD=0 EXPECT>=1]
    - `**Alerts on transitive dependencies.**` [HEAD=0 EXPECT>=1]
    - top-level bullets of Considered Options [HEAD=4 EXPECT==5]
    - top-level bullets of Decision Drivers [HEAD=6 EXPECT==7]
    - `261217-cas` in the ADR [HEAD=0 EXPECT>=1]
    - `GHSA-xxph-c9ww-hj94` in the ADR [HEAD=0 EXPECT>=1]
  </verify>
  <done>
ADR-0045 owns the rule for alerts on transitive dependencies with its driver, option, outcome, consequences,
confirmation and first case; checkAdrs, spotlessCheck, both architecture suites and the typos, vale, latin-script and
link-cycles lint steps pass; the change is committed.
  </done>
  <reversibility rating="reversible">An ADR text change; the author set the rule in the task description.</reversibility>
</task>

<task type="auto">
  <name>Task 3: Run the full gate and write the SUMMARY</name>
  <files>.planning/quick/261217-cas-fix-the-first-dependabot-alert-transitiv/261217-cas-SUMMARY.md</files>
  <read_first>
    - .claude/skills/verify-touched-modules/SKILL.md (sections 1, 3, 4, 6 and 7)
  </read_first>
  <action>
`platform/build.gradle.kts` and `gradle/libs.versions.toml` are files that every module reads, so the regression-gate
build is required (verify-touched-modules section 1). On the committed content of Tasks 1 and 2, run in the foreground,
each with its log under `mktemp -d`:
1. `mise x -- ./gradlew build --console=plain` (needs Docker; it reruns the TestKit lanes when the catalog is one of
   their inputs).
2. `mise x -- scripts/lint.sh`, all steps on a clean tree.
3. `scripts/qodana.sh` with no argument, once, because a Gradle file changed (section 3). Set `QODANA_WORK_DIR` to a
   directory of your own under `$HOME` in case another agent runs Qodana at the same time.
Fix any finding at its cause, commit the fix, and rerun the failing command with the others (sections 5 and 6).

Confirm that only the planned files changed: outside `.planning/`, `git diff --name-only a5e2aee8 HEAD` (a5e2aee8 is
the `main` commit the branch starts from) lists exactly the ADR-0045 file, `gradle/libs.versions.toml` and
`platform/build.gradle.kts`, so `renovate.json5` and every governed path are unchanged.

Write the SUMMARY with: the Verification list in the form of verify-touched-modules section 7 (every command of
Tasks 1 to 3 verbatim, its result and the commit); the Guava line of the insight log before and after; whether the
fallback of P1 was needed; the decisions P1 to P7 as taken; the answers to the review question of ADR-0029 for the
ADR change; a section "For the pull request" with two or three sentences that weigh the practical exploitability from
F8 and say that the weighing did not decide the fix; and a section "For the orchestrator after merge" that repeats the
post-merge checks of this plan's verification section. Commit it with a `docs(261217-cas): ...` subject.
  </action>
  <verify>
    <automated>test -f .planning/quick/261217-cas-fix-the-first-dependabot-alert-transitiv/261217-cas-SUMMARY.md && grep -q 'For the orchestrator after merge' .planning/quick/261217-cas-fix-the-first-dependabot-alert-transitiv/261217-cas-SUMMARY.md && changed="$(git diff --name-only a5e2aee8 HEAD)" && test "$(printf '%s\n' "$changed" | grep -v '^\.planning/' | sort | tr '\n' ' ')" = "docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md gradle/libs.versions.toml platform/build.gradle.kts " && mise x -- scripts/lint.sh</automated>
    Gate baselines, measured on HEAD 3d5bcc20:
    - the SUMMARY [HEAD=absent EXPECT==present]
    - the section heading in it [HEAD=absent EXPECT==present]
    - files changed outside `.planning/` since a5e2aee8 [HEAD=0 EXPECT==3]
    The diff over the pinned range a5e2aee8..HEAD runs first and its status is checked, so a failed read cannot look
    like an empty list. The build and Qodana runs are foreground commands of the action whose exit status the SUMMARY
    records.
  </verify>
  <done>
`build`, the full `scripts/lint.sh` and `scripts/qodana.sh` pass on the final code commit, only the three planned files
changed besides the SUMMARY, and the SUMMARY holds the verification list, the before and after resolution, the
decisions, the ADR-0029 answers, the exploitability paragraph for the pull request and the post-merge checks.
  </done>
</task>

</tasks>

<threat_model>
ASVS level 1. Block on: high (workflow.security_asvs_level = 1, workflow.security_block_on = high).

## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| Data from Axon Server and clients into the service | Any Java deserialization of outside data would reach the vulnerable Guava classes |
| Maven Central into the build and the service | A new Guava release and its new transitive versions enter every runtime classpath of the services |
| Dependency graph into Renovate and Dependabot | The catalog entry decides which version Renovate maintains and which alert a security pull request answers |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-cas-01 | Denial of service | Guava CompactHashMap, CompactHashSet and MapMakerInternalMap deserialization (GHSA-xxph-c9ww-hj94) in `:command-service` | high | mitigate | Task 1 lifts Guava to 33.8.0-android through the `:platform` constraint; the insight gate proves the resolved version, and the alert closes after the next submission run (post-merge check 2). The service reads no Java serialization from outside today (F8) |
| T-cas-02 | Denial of service | Compatibility of Guava 33.8.0 with gRPC 1.84.1 and the Axon Server connector | medium | mitigate | `:command-service:check` in Task 1 and the full `build` in Task 3 run the integration suite against Axon Server over gRPC on the new jar; P1 names the fallback to 33.7.2-android |
| T-cas-03 | Tampering | The Guava 33.8.0 artifacts and error_prone_annotations 2.52.0 from Maven Central | medium | accept | Both releases are 45 days old, past the seven-day cooldown (F2, F3); downloads use HTTPS from the repositories the settings declare; checksum verification arrives with Gradle dependency verification in Phase 6 |
| T-cas-04 | Repudiation | Alerts closed without a fix | low | mitigate | ADR-0045 rule (Task 2): an alert is dismissed only by the author's decision, and exploitability does not decide whether to fix |
| T-cas-05 | Tampering | A constraint that outlives its reason | low | accept | The comment states the removal condition and ADR-0045 records the cost; Renovate's updates of it are reviewed pull requests that run the full CI |
| T-cas-SC | Tampering | npm/pip/cargo installs | low | accept | No package-manager install is planned; the only new dependency version is the Maven artifact of T-cas-03, and every local tool runs from the `mise.lock` pins |
</threat_model>

<verification>
Before merge (executor): the verify commands of Tasks 1 to 3, the full `build`, `scripts/lint.sh` and
`scripts/qodana.sh` on the final code commit.

After merge (orchestrator, read-only GET calls; the merge push runs the submission workflow):
1. The `Dependency submission` run of the merge commit succeeded in both jobs:
   `gh run list --workflow dependency-submission.yml --branch main --limit 1 --json conclusion,headSha,databaseId`.
2. The graph reports the lifted Guava, and alert #1 is closed:
   `gh api --method GET repos/aanbrn/axon5-dcb-courses/dependency-graph/sbom --jq '[.sbom.packages[].externalRefs[]?.referenceLocator | select(startswith("pkg:maven/com.google.guava/guava@"))]'`
   lists `pkg:maven/com.google.guava/guava@33.8.0-android` (or the fallback version) and no 33.6.0-android, and
   `gh api repos/aanbrn/axon5-dcb-courses/dependabot/alerts/1 --jq '.state'` answers `fixed`.
3. The `main` CI run of the merge commit is green, as after every merge.
</verification>

<success_criteria>
- `:command-service` runs on a Guava outside the advisory's range, selected by a `:platform` constraint whose version
  lives only in the catalog, and the integration suite passes on it.
- The comment above the constraint gives the alert, the path, the removal condition and ADR-0045.
- ADR-0045 owns the rule for alerts on transitive dependencies.
- No governed path and no other file changed; every gate that verify-touched-modules requires passed.
- After merge, alert #1 is fixed and the graph reports the lifted Guava.
</success_criteria>

<output>
Create `.planning/quick/261217-cas-fix-the-first-dependabot-alert-transitiv/261217-cas-SUMMARY.md` when done.
</output>

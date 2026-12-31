---
phase: quick-261231-iig
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .claude/skills/update-dependencies/SKILL.md
  - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
  - .planning/todos/completed/2026-12-19-review-the-reference-appendices-of-adr-0035-0033-and-0018.md
  - .planning/todos/pending/2026-12-19-review-the-reference-appendices-of-adr-0035-0033-and-0018.md
  - .planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md
  - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
  - docs/adr/0033-execution-of-the-build-logic-testkit-suite.md
  - docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md
files_deleted:
  - .planning/todos/pending/2026-12-19-review-the-reference-appendices-of-adr-0035-0033-and-0018.md
autonomous: true
requirements: [DOC-03]

estimate:
  tokens: 25000
  raw_tokens: 50000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "An update of the Axon Framework plugin changes .qodana/axon-plugin.properties and makes no sentence of ADR-0018 wrong"
    - "A new input of the TestKit suite or a new test in the included mode changes the script or the test, and no sentence of ADR-0033"
    - "A new release of detekt or Qodana makes no sentence of ADR-0035 wrong: every measured number names its day, and no duty to measure the whole corpus again is left"
    - "ADR-0035 says which revisit ran when: that of 2026-12-20 for the Kotlin version, that of 2026-12-31 for the compiler-duplicate rules, and how far the second one went"
    - "A reader still finds the evidence of each decision: every table row of the three records stands unchanged"
    - "Every link to a section of the three records finds its heading"
  artifacts:
    - path: "docs/adr/0018-qodana-profile-and-axon-framework-plugin.md"
      provides: "The decision on the plugin, citing the file that holds its pin"
      contains: "### The Axon Framework plugin"
    - path: "docs/adr/0033-execution-of-the-build-logic-testkit-suite.md"
      provides: "The three input groups by principle, citing the script that lists them"
      contains: "### Which runs execute the suite"
    - path: "docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md"
      provides: "The overlap decision with its dated evidence and the new revisit trigger"
      contains: "Amendment of 2026-12-31"
    - path: ".planning/todos/completed/2026-12-19-review-the-reference-appendices-of-adr-0035-0033-and-0018.md"
      provides: "The closed todo with its outcome"
      contains: "## Outcome"
  key_links:
    - from: "docs/adr/0018-qodana-profile-and-axon-framework-plugin.md"
      to: ".qodana/axon-plugin.properties"
      via: "the first sentence of the section The Axon Framework plugin"
    - from: "docs/adr/0033-execution-of-the-build-logic-testkit-suite.md"
      to: "scripts/ci/functional-test-inputs.sh"
      via: "the sentence above the three input groups"
    - from: "docs/adr/0018-qodana-profile-and-axon-framework-plugin.md"
      to: "docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md"
      via: "the two sentences on when Renovate proposes an update"
---

<objective>
ADR-0035, ADR-0033 and ADR-0018 hold the decision and the evidence that it was made on. Data in them that changes on its
own, without a new decision, stands once at a place that owns it, and the ADR cites that place. Every passage that stays
has a reason to stay. A reader of an ADR still finds why it was decided so.

Purpose: a reader does not take an old value for the current one, and a change that decides nothing edits no ADR.
Output: three records without copies, one changed revisit trigger, the closed todo and the done line of unit F11. No new
page: every copy that goes already has its owner.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.claude/skills/verify-before-commit/SKILL.md
@.planning/todos/pending/2026-12-19-review-the-reference-appendices-of-adr-0035-0033-and-0018.md

## Decision of the author

ADR-0035 says today: "Run the probe corpus again when the detekt version or the year.minor of the Qodana image changes."
As long as that holds, its overlap tables are a living reference and not evidence.

Recommended by the agent: drop this duty and keep the tables as dated evidence. Both gates keep every rule, so a changed
verdict changes no configuration, and a contradiction between the tools that bites in the code fails one of the gates.
The new trigger is the wish to switch off a rule because of the overlap.

The alternative was to keep the duty. The tables would then need a page of their own, and the corpus of 178 files would
have to be written again and run for detekt 2.0.0-alpha.8, because its files are gone from this machine.

Answer: agreed on 2026-12-31

Tasks 2 and 3 depend on this answer: Task 2 drops the duty, and the outcome of the todo in Task 3 names the agreement.
Task 1 does not. The trigger of the compiler-duplicate rules is another one and stays as it is.

## What every passage is

"Copy" means that the same fact stands at an owner, and the history shows edits that no decision caused.

| Record, passage | Verdict | Reason |
|---|---|---|
| 0018, version and checksums of the plugin | goes; owner `.qodana/axon-plugin.properties` | A plugin update changes only that file. The checksum of the jar stays in the summary of quick task 261126-pf1 |
| 0018, line of `idea.log`, analysis of the Sentry client | stays, dated | Observed with version 0.10.1 on 2026-11-26 |
| 0018, seven days of the cooldown, in two sections | goes; owner ADR-0046 | ADR-0046 decides the length, and the two passages only need that there is a wait |
| 0018, "three cases in `test-check-pr.sh`" | the number goes; owner the script | The script proves the rule, whatever the number of cases |
| 0018, zero results in Confirmation, duration of a run | stays, dated to 2026-11-26 | The summary of 261126-pf1 has both for that day: `0f2e7e2`, 53 modules, about 2 minutes. The second mention of the duration goes |
| 0018, deviations of the profile, list of entry points, amendments | stays | Each entry is a decision, and each change so far came with an amendment |
| 0018, More Information with Gradle version freshness | stays | Dated measurements, rejected options and revisit triggers |
| 0033, contents of the three input groups | goes; owner `scripts/ci/functional-test-inputs.sh` | Edited on 2026-12-29 and 2026-12-30 with the script, and nothing was decided. The principle of each group stays |
| 0033, number and names of the tests in the included mode | goes; owner the parameter `includeBuildLogic` in the tests | Edited on 2026-12-27, because five tests became four. The reason for the mode and the lock stays |
| 0033, what is no input, and the rule for a new fixture | stays | A decision |
| 0033, lanes, caches, limits and all of More Information | stays | Dated measurements tied to runs. They are why there are four lanes and a cache, and ADR-0054 links to them |
| 0035, tables of duplicates, partial overlaps and detekt-only rules, Qodana-only inspections, corpus notes | stays, dated | Evidence that both gates are needed. No commit has changed them since the split of 2026-12-16 |
| 0035, one paragraph of the corpus notes ("Three of four expected twin pairs") | goes | It repeats rows of the tables and the bullets above it |
| 0035, "142 active rules, 51, 11, 80" | stays, dated to 2026-12-07 | It read as the state of today |
| 0035, findings of the three rules that stay inactive | stays, dated to 2026-12-07 | Counted for quick task 261207-d05, in whose plan the numbers stand |
| 0035, cost of the stale-suppression gate | stays, dated to 2026-11-28 | The summary of 261128-j6u has both durations |
| 0035, places of the corpus and the probe logs | goes | The directories under `~/.cache/axon5-dcb-courses/` are gone. The records of 261128-m4x, 261128-ol9 and 261207-d05 stay |
| 0035, "597 compiler errors in the eight script plugins", releases of the two limits | goes; owners UP-0016 and UP-0017 | Both records date their observations, and there are eleven script plugins today |
| 0035, duty to run the corpus again | goes | See the decision above |
| 0035, compiler matrix with its revisit trigger, compiler-error gate | stays | Decisions, or evidence with its day |
| `update-dependencies`, list of the records with a `year.minor` trigger | goes; owner the `git grep` in the same sentence | The list has to be edited whenever a record gains or loses the trigger, as it would be now |

Corrected in the todo: it looks for the reference data in More Information, but most of the copies stood in the decision
sections. Its fourth file, ADR-0053, needs nothing: the measurements that moved there are the evidence of its decision.

## The alpha.8 probe

The trigger of the compiler-duplicate rules was due for detekt 2.0.0-alpha.8, and ADR-0035 records its result. The
planner ran it on 2026-12-31 in a scratch clone of 44f735e0 with Gradle 9.9.4. The SUMMARY takes over this section.

The probe was one file, `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/Probe.kt`. It held first
`value!!.length`, `value?.length` and `value as Int` on a `String` parameter and the continuation form
`val x = 1 + 2`, then `+ 3 + 4` on the next line; afterwards only the standalone `+2`. Every command ran as
`mise x -- ./gradlew -p build-logic <tasks> --no-watch-fs --console=plain`.

| Tasks | File | Printed |
|---|---|---|
| `compileKotlin` | the four constructs | `BUILD SUCCESSFUL`, no diagnostic |
| `detektMain` | the four constructs | 5:40 `UnnecessaryNotNullOperator`, 8:42 `UnnecessarySafeCall`, 11:37 `UnsafeCast`, 16:5 `UnusedUnaryOperator`, twice `MagicNumber`, `BUILD FAILED` |
| `compileKotlin` | `+2` | `Probe.kt:7:5 Expression is unused.`, `warnings found and -Werror specified`, `BUILD FAILED` |
| `detektMain -x compileKotlin` | `+2` | 7:5 `This '+2' is not used [UnusedUnaryOperator]`, `BUILD FAILED` |

One run of the second command failed without a finding and left a heap dump of the Gradle process. Its repetition
printed the findings above.

The rule sets came from `default-detekt-config.yml` in the two `detekt-core` jars, compared by a script. alpha.7 has 237
rules and alpha.8 has 238. By default the same 129 are active in both, and with `config/detekt/detekt.yml` the same 142.
The new rule, `RedundantExplicitOperatorCall`, is inactive. The only rule with "Suppress" in its name is
`ForbiddenSuppress`, so there is still none for an unused suppression.

Only the matrix rows build-logic `compileKotlin` at its own language version and `detektMain` of build-logic were
repeated. The rows of the modules, of the precompiled script plugins, of the two other compilations of build-logic and
of the raised language versions were not, and neither was anything with Qodana. The conclusion does not need them: a
rule goes only when every compilation fails on what it reports, so one compilation that stays silent keeps the rule.

## Files of others

No file of this plan is listed in `governance/governed-paths.txt`. `docs/tooling.md`, `scripts/doctor.sh` and
`TestcontainersProbe.kt` belong to a parallel lane, and this plan does not touch them.

## Review questions of ADR-0029

The questions of its section Confirmation, answered for each whole artifact as it stands after this plan.

| Artifact | 1. One purpose | 2. One owner | 3. Links one way | 4. Name | 5. Place |
|---|---|---|---|---|---|
| ADR-0018 | Yes: what the Qodana gate inspects and which code it counts as used. It changes with the profile, the entry points or the plugin | It copies nothing any more. **No** for the other direction: a note in `renovate.json5` repeats the IDE parity rule | Yes: a record's links cite the reason or the file it decides about (rule 4) | Yes: the title names the three mechanisms | Yes: the pin stands where the launcher, Renovate and the update skill read it, and the cooldown in the record that all updates share |
| ADR-0033 | Yes: how the TestKit suite runs. It changes with the running time and the reliability of that suite | It copies nothing any more. **No** for the other direction: four comments repeat its reasons | Yes: it names the script for the list, and the script names it for the decision | Yes | Yes: the list stands in the script that applies it and that its test compares with the declared inputs |
| ADR-0035 | Yes: how detekt gates the Kotlin code. It changes when detekt changes | It copies nothing any more. **No** for the other direction: a comment in `build-logic/build.gradle.kts` repeats one reason | Yes, as for ADR-0018 | Yes with the new title, see below | Yes: the result of the probe stands next to the trigger that asks for it, like that of 2026-12-20. The commands stand in the SUMMARY, because only somebody who repeats the probe needs them |
| `update-dependencies` | Yes: how an agent takes in an update that is not merged automatically | **No**: it names the seven days of ADR-0046 four times | Yes: it cites the records that own the decisions | Yes | Yes: the changed step stays among the steps of the Qodana image |
| The two todos and the work plan | Yes: one piece of open or finished work each, and the order of the units | Yes: a todo names a place to fix and not the rule | Yes: they are records | Yes | Yes: `completed/`, the list that already collects retellings, and the row of the unit |

Every "no" is a retelling of a decision. The todo of 2026-12-30 owns that work, and its list already has the skill;
Task 3 adds the other three.

The title of ADR-0035 named three of its subjects and left out the Kotlin version of the analysis. "The rule set" covers
the first three decisions, because each of them asks which rules run, so one added part completes it: "The rule set, the
Kotlin version, the compiler-error gate and the stale-suppression gate of detekt". The file name stays. It names nothing
wrong, and a new one would change `docs/tooling.md`, which another lane edits, and the governed
`.github/CONTRIBUTING.md`.

## Patches

The three blocks were applied in this order to a copy of 44f735e0. The sandbox refuses git in a pipe, a chain, a loop, a
redirect or a command substitution, so first write each block to a file, with NAME as copies, trigger and records, and
then give git the file. `build/` is ignored by git.

`mkdir -p build/iig`

`awk '/^````$/{p=0} p; /^````[a-z]+ NAME$/{p=1}' .planning/quick/261231-iig-reference-data-of-three-records/261231-iig-PLAN.md > build/iig/NAME.patch`

````diff copies
diff --git a/docs/adr/0018-qodana-profile-and-axon-framework-plugin.md b/docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
index 867479a3..23dd19a5 100644
--- a/docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
+++ b/docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
@@ -1,6 +1,6 @@
 ---
 status: "accepted"
-date: "2026-12-29"
+date: "2026-12-31"
 decision-makers: ["repository author (decision D-27 of phase 03, as amended on 2026-11-26)"]
 ---
 
@@ -103,28 +103,28 @@ policy of `checkQodanaConfiguration`, rather than by rewriting test code around
   the Gradle sync, kept the cached project model and reported 93 false "Unresolved reference" findings in the precompiled
   script plugins of `build-logic` (53 modules either way). Qodana restores `.idea` settings from its analysis cache
   before it reads the project (QD-13987). The launcher therefore empties the analysis cache before every run and keeps
-  the shared Gradle home, which is what makes a run cheap: a run takes about two minutes. CI caches only
-  `cache/gradle`.
+  the shared Gradle home, which is what makes a run cheap: on 2026-11-26 a run took about two minutes. CI
+  caches only `cache/gradle`.
 
 ### The Axon Framework plugin
 
-`.qodana/axon-plugin.properties` pins `io.axoniq.ide.intellij` 0.10.1 (Marketplace id 18628) and the SHA-256 of its zip,
-`20836a04198db59ddb5e958076cb364d15ce85f6ca30055c839a47cd7ecb695f`; the plugin jar inside is
-`924cb8f1ba3c30e0d3970191d2adbbf2b2ab7e9d2012f355f100bdfa44181fef`, and both were verified. The launcher owns the
-endpoint and the one allowed id, validates the pin (one `id`, a dotted version, 64 lower-case hex digits), downloads
-exactly that version over HTTPS, verifies the zip before it unpacks anything, and mounts the unpacked directory read-only
-at `/opt/idea/plugins/IdeaPlugin`. A wrong checksum or a different id exits 1 before Docker starts (both probed). The
-plugin loads: `Axon Framework (io.axoniq.ide.intellij, 0.10.1)` appears in `idea.log`.
-
-- Renovate proposes new versions from the JetBrains Marketplace updates API with the 7-day cooldown and no automerge.
-  The pull request uses the repository's existing `deps` label, because the `deps:*` labels belong to
-  `.github/labels.yml`; its body note tells a person to ask Claude Code, and the update-dependencies skill holds the
-  checksum steps. The pin never takes the `renovate[bot]` governance exemption, so a bump needs the
-  `governance-approved` label (three cases in `test-check-pr.sh`).
-- **Sentry.** The plugin bundles a Sentry client. Static analysis of the jar: `ReportingService` initialises Sentry with a
-  hard-coded DSN, `sampleRate` 1.0 and `enableUncaughtExceptionHandler` false, and is referenced only by the `Report to AxonIQ`
-  button of the IDE error dialog and a Tools-menu action, both user actions. The inspections and the usage provider
-  never touch it, and the word "sentry" does not occur in the run log. The gate sends nothing without a user action.
+`.qodana/axon-plugin.properties` is the one place that names the pinned version of the plugin `io.axoniq.ide.intellij`
+and the SHA-256 of its zip. The launcher owns the endpoint and the one allowed id, validates the pin (one `id`, a dotted
+version, 64 lower-case hex digits), downloads exactly that version over HTTPS, verifies the zip before it unpacks
+anything, and mounts the unpacked directory read-only at `/opt/idea/plugins/IdeaPlugin`. A wrong checksum or a different
+id exits 1 before Docker starts (both probed). The plugin loads this way: on 2026-11-26
+`Axon Framework (io.axoniq.ide.intellij, 0.10.1)` appeared in `idea.log`.
+
+- Renovate proposes new versions from the JetBrains Marketplace updates API, after the cooldown of
+  [ADR-0046](0046-seven-day-renovate-cooldown-and-its-exceptions.md) and with no automerge. The pull request uses the
+  repository's existing `deps` label, because the `deps:*` labels belong to `.github/labels.yml`; its body note tells a
+  person to ask Claude Code, and the update-dependencies skill holds the checksum steps. The pin never takes the
+  `renovate[bot]` governance exemption, so a bump needs the `governance-approved` label (`test-check-pr.sh` proves it).
+- **Sentry.** The plugin bundles a Sentry client. Static analysis of the jar of version 0.10.1 (2026-11-26):
+  `ReportingService` initialises Sentry with a hard-coded DSN, `sampleRate` 1.0 and `enableUncaughtExceptionHandler`
+  false, and is referenced only by the `Report to AxonIQ` button of the IDE error dialog and a Tools-menu action, both
+  user actions. The inspections and the usage provider never touch it, and the word "sentry" does not occur in the run
+  log. The gate sends nothing without a user action.
 - Nine members were reported as unused before the plugin; the plugin clears the eight handlers. The ninth, the stored
   `@InjectEntityId` property of `EnrolmentDecision`, was real dead state (the model never reads the key), so the forced
   creator now takes no parameter, like `StudentRegistrationDecision`, and `UnsubscribeStudentTest` stays green.
@@ -161,14 +161,14 @@ own it.
   read-only and reviewed on every bump.
 - Good, because a mechanism that stops working fails the gate.
 - Bad, because the gate downloads the plugin on a cold work directory and needs `curl` and `unzip`.
-- Bad, because the analysis cache is rebuilt on every run (about two minutes) to avoid the stale project model.
+- Bad, because the analysis cache is rebuilt on every run to avoid the stale project model.
 
 ### Confirmation
 
-`scripts/qodana.sh` exits 0 with zero results on the final commit (53 modules, plugin loaded).
-`checkQodanaConfiguration` and its functional tests, the probes (a lookalike `Bean`, an unannotated unused function, a
-private same-value parameter, a bad checksum and a different plugin id) and `bash scripts/governance/test-check-pr.sh`
-pin the behaviour.
+On 2026-11-26 `scripts/qodana.sh` exited 0 with zero results on the final commit of the change that brought the profile,
+the entry point and the plugin (quick task 261126-pf1, 53 modules, plugin loaded). `checkQodanaConfiguration` and its
+functional tests, the probes (a lookalike `Bean`, an unannotated unused function, a private same-value parameter, a bad
+checksum and a different plugin id) and `bash scripts/governance/test-check-pr.sh` pin the behaviour.
 
 The phase-end confirmation of Phase 3 (plan 03-25, run on 2026-11-29 at commit `5cef6e0`, the final commit of the phase's
 sources) found the decision unchanged:
@@ -259,6 +259,9 @@ this ADR the way the entry for `DynamicPropertySource` did.
 
 - Updated on 2026-12-31 (quick task 261231-dwo): no decision changed. The steps of the import into the IDE are only in
   `docs/tooling.md` now (ADR-0048).
+- Updated on 2026-12-31 (quick task 261231-iig): no decision changed. The version and the checksum of the plugin, which
+  `.qodana/axon-plugin.properties` holds, and the length of the cooldown, which ADR-0046 decides, were copied here. The
+  copies are gone, and what was observed or measured names its day.
 
 Amendment of 2026-11-28 (author decision): the `exclude` list of `qodana.yaml` is now pinned like the profile and the
 entry-point list: `checkQodanaConfiguration` compares it with the policy in `courses.governance.gradle.kts` and fails on
@@ -281,10 +284,11 @@ The problem. `LatestMinorVersion` belongs to the plugin `com.intellij.gradle`, c
 level `WARNING` and Qodana severity High. It reports when a newer minor Gradle version is available in the
 `distributionUrl` property of `gradle-wrapper.properties`, or when a Gradle task is triggered. With `failThreshold: 0`,
 no baseline and no suppression, every pull request failed from the day of a Gradle release until the wrapper moved,
-while Renovate proposes the update only after its seven-day cooldown (CICD-04). Gradle 9.9.3, released on 2026-11-27,
-did exactly that: PR #41 failed, and the wrapper moved on 2026-12-01 as a one-off cooldown exception (quick task
-261201-s93, PR #42). The inspection duplicates Renovate's job with a zero-day threshold, and an external release breaks
-unrelated pull requests.
+while Renovate proposes the update only after its cooldown
+([ADR-0046](0046-seven-day-renovate-cooldown-and-its-exceptions.md)). Gradle 9.9.3, released on 2026-11-27, did exactly
+that: PR #41 failed, and the wrapper moved on 2026-12-01 as a one-off cooldown exception (quick task 261201-s93, PR
+#42). The inspection duplicates Renovate's job with a zero-day threshold, and an external release breaks unrelated pull
+requests.
 
 Options considered:
 
diff --git a/docs/adr/0033-execution-of-the-build-logic-testkit-suite.md b/docs/adr/0033-execution-of-the-build-logic-testkit-suite.md
index 1e26b588..c58533e2 100644
--- a/docs/adr/0033-execution-of-the-build-logic-testkit-suite.md
+++ b/docs/adr/0033-execution-of-the-build-logic-testkit-suite.md
@@ -1,6 +1,6 @@
 ---
 status: "accepted"
-date: "2026-12-30"
+date: "2026-12-31"
 decision-makers:
   ["repository author (decisions of 2026-12-01, 2026-12-02, 2026-12-17 and 2026-12-24, restated by 261216-anq)"]
 ---
@@ -123,21 +123,15 @@ The script prints why it decided and every changed file, and raises a notice ann
 it puts the file listing between `::stop-commands::` and a random token that resumes commands, because a changed file
 name could look like a workflow command.
 
-The inputs come from what the suite reads, in the three groups of the script:
+The inputs come from what the suite reads, in three groups. The script lists what is in each group, and its header
+gives the reason:
 
-- **The suite and the build that compiles and runs it.** `build-logic`, the settings, the properties, the version
-  catalog, the wrapper, the daemon JVM criteria and `.java-version`.
+- **The suite and the build that compiles and runs it.**
 - **The repository files the fixtures copy or read.** They are the files that the `functionalTest` tasks declare as
   inputs, plus `scripts/ci`.
-- **The environment of the job.** The workflow, the local actions and the mise locations that
-  `governance/governed-paths.txt` names. The job reads from `mise.toml` and `mise.lock` only `min_version`,
-  `[settings]`, `[env]` and the entries of the two tools it installs, `aqua:mvdan/sh` and `aqua:tamasfe/taplo` (the
-  `install_args` of its setup-mise step). So a change of either file counts only through that. The script compares the
-  base and head versions of each file with the standard library's `tomllib` under `python3 -I`, after dropping from the
-  top-level `tools` table every entry of a tool the job does not install, and counts the file only when the rest
-  differs. A change of `min_version`, of any other table, or of the shfmt and taplo entries and their lock entries
-  counts. The sidecar lock files under `.mise/locks` belong to npm and pipx tools that the job never installs and are no
-  input.
+- **The environment of the job.** The workflow, the local actions and the mise files. The job installs only two of the
+  tools that `mise.toml` and `mise.lock` name, so a change of either file counts only when it changes more than the
+  entries of the other tools. The script finds that out with the standard library's `tomllib` under `python3 -I`.
 
 The root build script, the module build scripts, the documentation and the other workflows are deliberately not inputs,
 because the fixtures never read them. The rule for a fixture that reads a new repository file is to declare the file as
@@ -170,7 +164,7 @@ A fixture loads `build-logic` in one of two modes, and no test may pass because
 - **Why the fixtures were serial.** Every fixture included the real directory through `includeBuild`, and those nested
   builds compile it into its own build directory.
 - **The default mode.** The fixture injects a frozen copy of the jar.
-- **The included mode.** Four tests still include the real directory, because their subject is the included build.
+- **The included mode.** A test still includes the real directory when its subject is the included build.
 - **The cross-fork lock.** Every included-mode run holds an exclusive file lock.
 - **The one mismatch test.** The JDK mismatch test runs in the default mode.
 - **The guard and the canary.** A fixture that loaded nothing cannot pass a test.
@@ -183,12 +177,11 @@ writes the copy, so fixtures in this mode run in parallel test forks. The Phase
 classpath cannot resolve the typed `libs` accessor no longer holds on Gradle 9.9.3: the runtime classpath of
 `build-logic` carries the accessor classes, and with them the accessor resolves.
 
-Four tests keep the included mode, because their subject is the included build itself: the four tests of
-`CiMavenMirrorFunctionalTest` that assert the repositories of the included `build-logic` build (its two tests of the
-mirror switch, added on 2026-12-17, run in the default mode). Every included-mode run holds an exclusive `FileChannel`
-lock on a file under `build-logic/build/tmp/functionalTest`, across forks. The lock must stay: two included builds in
-different forks would write the same build directory at the same time, and the configuration cache test holds it across
-both of its runs.
+A test keeps the included mode when its subject is the included build itself, for example the repositories that the
+included `build-logic` build resolves from. It says so with the parameter `includeBuildLogic` of `GradleFixture`. Every
+included-mode run holds an exclusive `FileChannel` lock on a file under `build-logic/build/tmp/functionalTest`, across
+forks. The lock must stay: two included builds in different forks would write the same build directory at the same time,
+and a test of the configuration cache holds it across both of its runs.
 
 The test `different majors fail and name the regeneration command` of `DaemonJvmCheckFunctionalTest` needs a mismatch
 between the build JDK and the JDK that `.java-version` names. It creates the mismatch through `.java-version`, with the
@@ -498,7 +491,7 @@ logs only then.
 ### The plugin classpath from a frozen jar, with an included mode
 
 - Good, because fixtures in the default mode never write what another one reads, so they run in parallel.
-- Bad, because the four tests of the included mode need a lock across forks, and a fixture could pass on a plugin that
+- Bad, because the tests of the included mode need a lock across forks, and a fixture could pass on a plugin that
   loaded differently, which the plugin-load guard and the canary close.
 
 ### A private copy of `build-logic` for the daemon-JVM test
@@ -631,3 +624,7 @@ logs only then.
   read-only cache, the time limit of a test and the arguments of the fixture daemons hold for every run. They now say
   how the suite runs. The file was named `0033-ci-execution-of-the-build-logic-testkit-suite.md` before, and the records
   of finished work still call it that. The commands of the job stand in `ci.yml` only.
+- Updated on 2026-12-31 (quick task 261231-iig): no decision changed. The contents of the input groups and the number of
+  tests in the included mode were copied here from the code. On 2026-12-27, 2026-12-29 and 2026-12-30 a change of the
+  code had to edit the copy, although nothing was decided about either. Only `scripts/ci/functional-test-inputs.sh` and
+  the tests hold them now.
diff --git a/docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md b/docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md
index 92ef5226..c05edcce 100644
--- a/docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md
+++ b/docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md
@@ -1,10 +1,10 @@
 ---
 status: "accepted"
-date: "2026-12-29"
+date: "2026-12-31"
 decision-makers: ["repository author (amendments of ADR-0018 of 2026-11-28 and 2026-12-07)"]
 ---
 
-# ADR-0035: The detekt rule set, the compiler-error gate and the stale-suppression gate
+# ADR-0035: The rule set, the Kotlin version, the compiler-error gate and the stale-suppression gate of detekt
 
 ## Context and Problem Statement
 
@@ -113,7 +113,7 @@ decisions of the author, taken on 2026-12-07 when the project moved to alpha.7,
 - **CD-4: no rule is deactivated or loosened, and no suppression, baseline or exclude is added**, when a release
   activates a rule. In the move to alpha.7, `config/detekt/detekt.yml` changed only by the seven entries of CD-3.
 
-Three rules that alpha.7 adds stay inactive:
+Three rules that alpha.7 adds stay inactive. Their findings were counted on 2026-12-07:
 
 - `ForbiddenSuperclass` has an empty default list, so it does nothing, and no decision names a forbidden superclass.
   With a probe list of `Thread`, `TimerTask` and `Error` it also reported 0.
@@ -184,7 +184,8 @@ the compiler failed on both. The test and `functionalTest` rows of build-logic u
 The two scratch rows were built without the flag, with a task-level override, in a copy of the unchanged base commit.
 The detekt row names the rules `UnnecessaryNotNullOperator`, `UnnecessarySafeCall`, `UnsafeCast` and
 `UnusedUnaryOperator`, one per construct, and `UnusedUnaryOperator` for the continuation form. The evidence is dated
-2026-11-28, and its logs are kept outside the repository (`~/.cache/axon5-dcb-courses/ol9-evidence/`).
+2026-11-28. Its logs were kept outside the repository and were gone by 2026-12-31, so this matrix and the planning
+record of quick task 261128-ol9 hold what was measured.
 
 The outcome for each rule follows from the rule that a detekt rule goes only if every compilation that detekt analyses
 fails on what it reports.
@@ -196,23 +197,23 @@ fails on what it reports.
 - `UnusedUnaryOperator` stays. Every compilation fails on a standalone `+2`, but the continuation form compiles without
   a diagnostic in build-logic and in a module, and detekt reports it.
 
-The reach of detekt in build-logic has two limits, both found on 2026-11-28 in detekt 2.0.0-alpha.6 and re-verified with
-alpha.7 on 2026-12-07 by the removal procedures of their records. detekt type-checks without the SAM-with-receiver
-compiler plugin of `kotlin-dsl`, so the hand-written `.kt` sources pass an anonymous function with an explicit receiver
-where a Gradle `Action` takes a lambda, and the rules see its body
-([UP-0016](../upstream/0016-detekt-compiler-plugins.md); `isDirectory` stays unresolved in a `visit` lambda). detekt
-also has no Gradle script definition, so in the precompiled script plugins it misses code that goes through the implicit
-`Project` receiver, a Gradle default import or a generated accessor
-([UP-0017](../upstream/0017-detekt-precompiled-script-plugins.md); 597 compiler errors in the eight precompiled script
-plugins). UP-0017 says how to list the remaining compiler errors.
+The reach of detekt in build-logic has two limits, both found on 2026-11-28. Their upstream records say in which
+releases of detekt they were observed since. detekt type-checks without the SAM-with-receiver compiler plugin of
+`kotlin-dsl`, so the hand-written `.kt` sources pass an anonymous function with an explicit receiver where a Gradle
+`Action` takes a lambda, and the rules see its body ([UP-0016](../upstream/0016-detekt-compiler-plugins.md);
+`isDirectory` stays unresolved in a `visit` lambda). detekt also has no Gradle script definition, so in the precompiled
+script plugins it misses code that goes through the implicit `Project` receiver, a Gradle default import or a generated
+accessor ([UP-0017](../upstream/0017-detekt-precompiled-script-plugins.md), which also says how to list the remaining
+compiler errors).
 
 ### Overlap with Qodana
 
-Both gates keep every overlapping defect class. Of the 142 active detekt rules, 51 have a Qodana inspection that reports
-the same defect, 11 overlap only in part and 80 are detekt-only; the tables under More Information give the verdict of
-each rule. Both gates stay because they answer different needs: detekt gives Gradle-level feedback in every local build
-without Docker, and Qodana is the safety net, with wider forms of the same defect and the build scripts that detekt does
-not analyse. No Qodana inspection is excluded and no detekt rule is switched off for overlap.
+Both gates keep every overlapping defect class. Of the 142 detekt rules that were active on 2026-12-07, 51 had a Qodana
+inspection that reported the same defect, 11 overlapped only in part and 80 were detekt-only; the tables under More
+Information give the verdict of each rule. Both gates stay because they answer different needs: detekt gives
+Gradle-level feedback in every local build without Docker, and Qodana is the safety net, with wider forms of the same
+defect and the build scripts that detekt does not analyse. No Qodana inspection is excluded and no detekt rule is
+switched off for overlap.
 
 A wholesale de-duplication was considered and rejected: switching off 20 detekt rules (the control-flow empty bodies,
 the `unused` family and the naming rules that Qodana reports more widely) and excluding 22 Qodana inspections for the
@@ -249,8 +250,8 @@ The verdicts come from a probe corpus, run through both tools:
   the adjusted probe of CD-2a. Every probe reproduced its detekt rule (positive control), except the adjusted one and
   the support file, which carries no rule. The `StringShouldBeRawString` probe has two literals with exactly two escapes
   that the rule must not report, and it reports only the literal with four.
-- The corpus, its scripts, the parsed results and the alpha.7 default config are kept outside the repository, in
-  `~/.cache/axon5-dcb-courses/m4x-evidence/` (2026-11-28) and `~/.cache/axon5-dcb-courses/d05-evidence/` (2026-12-07).
+- The corpus, its scripts and the raw results were kept outside the repository and were gone by 2026-12-31. The tables
+  under More Information and the planning records of quick tasks 261128-m4x and 261207-d05 hold what was measured.
 
 ### Stale suppressions
 
@@ -280,8 +281,8 @@ must silence a detekt finding where it stands. The build scripts of the modules
 by detekt, so a detekt id there never takes effect and no gate reports it. That gap is not gated: do not write one
 there.
 
-The gate costs little. A forced rerun of the two copies in the command service took about 8 seconds, and a warm run over
-the whole build about 2 seconds.
+The gate costs little. On 2026-11-28 a forced rerun of the two copies in the command service took about 8 seconds, and
+an unchanged rerun over the whole build about 2 seconds.
 
 ### The Kotlin version of the analysis
 
@@ -352,8 +353,8 @@ the stale-suppression copies. The comment at each one gives the reason.
 - Two probe suppressions of 2026-11-28, one in a module and one in build-logic, that each failed their gate and passed
   once removed, and the CI build step that names the task. The first run found a stale `SwallowedException` suppression
   in `TypedId.kt`, which was removed.
-- The compiler probe logs in `~/.cache/axon5-dcb-courses/ol9-evidence/` and the scratch copy in which each of the four
-  compilations of build-logic failed on an unused expression.
+- The compiler probe of 2026-11-28 (the matrix in Rules that repeat compiler warnings) and the scratch copy in which
+  each of the four compilations of build-logic failed on an unused expression.
 - The TestKit test `a compiler error in detekt's analysis fails detekt` (`QualityGatesFunctionalTest`) pins the gate
   that fails a detekt task whose analysis reports compiler errors, so a gap between detekt's Kotlin and the project's
   comes back as a red build and never as a printed line.
@@ -423,6 +424,15 @@ the stale-suppression copies. The comment at each one gives the reason.
 - Updated on 2026-12-31 (quick task 261231-dwo): no decision changed. The section The compiler-error gate and the cost of
   the stale-suppression gate moved here from `docs/tooling.md`, where no record owned them (ADR-0029, rule 2). The
   title of the record names the compiler-error gate since then.
+- Updated on 2026-12-31 (quick task 261231-iig): no decision changed. The numbers of the overlap and the costs name the
+  day they were measured, and the upstream records alone say in which releases the two limits of detekt in build-logic
+  were observed. The probe corpus and the probe logs are gone, and so is a paragraph of the corpus notes that repeated
+  the tables. The title names the Kotlin version of the analysis too.
+- The revisit of the compiler-duplicate rules ran for detekt 2.0.0-alpha.8 on 2026-12-31 with Gradle 9.9.4 (quick task
+  261231-iig), and all four stay. It was due since alpha.8 arrived on 2026-12-18; the revisit of 2026-12-20 covered only
+  the bridge flag and the version conventions. Only the main sources of build-logic were probed again. There the
+  compiler still reports nothing for the first three constructs of the matrix and for the continuation form, and detekt
+  reports all five. One such compilation is enough to keep a rule. alpha.8 has no rule for an unused suppression.
 
 ### Duplicates: the same defect in both tools (51 rules)
 
@@ -536,13 +546,6 @@ verdict stands:
   `RemoveRedundantQualifierName` and `SameReturnValue` also reported the probe, but they report other aspects of the
   same lines and are not twins.
 
-Three of four expected twin pairs of 2026-12-07 show in the corpus: `UnnecessaryCompanionObjectAccess` with
-`RedundantCompanionReference`, `UnnecessarySubjectlessWhen` with `IntroduceWhenSubject`, and
-`AvoidDollarLiteralInterpolation` with `CanUnescapeDollarLiteral` and `CanConvertToMultiDollarString`. The fourth,
-`IgnoredJavaDefaultMethod` with `JavaDefaultMethodsNotOverriddenByDelegation`, did not fire, and the partial overlap of
-`EqualsWithHashCodeUseSameFields` with `EqualsOrHashCode` is not shown either. Both rules stay in both gates, because
-their Qodana twins are active and may report other forms.
-
 On the re-run, no verdict of a retained rule changed, and none of the Qodana inspections that the tables cite changed
 its findings on the 96 probes that both corpora share. Four observations belong to the record:
 
````

````diff trigger
diff --git a/.claude/skills/update-dependencies/SKILL.md b/.claude/skills/update-dependencies/SKILL.md
index 86d0aec3..db587d81 100644
--- a/.claude/skills/update-dependencies/SKILL.md
+++ b/.claude/skills/update-dependencies/SKILL.md
@@ -162,9 +162,8 @@ can bring new inspections. A digest-only update needs only step 1 before the mer
 2. Run `scripts/qodana.sh` on the branch and fix every new finding in commits of your own. A finding that you would not
    fix goes to the author with its reason first, because ADR-0035 forbids suppressions and baselines, and a change of
    the profile is a decision of ADR-0018.
-3. List the ADR passages that a new year.minor triggers with `git grep -n 'year.minor' -- docs/adr` (ADR-0018,
-   ADR-0035, ADR-0051 and ADR-0053 hold them today). Read each hit with its neighbours, carry out the check it names and
-   report the results to the author.
+3. List the ADR passages that a new year.minor triggers with `git grep -n 'year.minor' -- docs/adr`. Read each hit with
+   its neighbours, carry out the check it names and report the results to the author.
 4. Before the merge, ask the author to confirm that IntelliJ IDEA runs the new release with its Axon Framework plugin
    still at the pinned version, then merge as steps 4 and 5 of the section above say.
 
diff --git a/docs/adr/0018-qodana-profile-and-axon-framework-plugin.md b/docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
index 23dd19a5..71dd791b 100644
--- a/docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
+++ b/docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
@@ -233,8 +233,7 @@ this ADR the way the entry for `DynamicPropertySource` did.
   [ADR-0035](0035-detekt-rule-set-and-stale-suppression-gate.md): the stale-suppression gate, the overlap with Qodana
   with its probe corpus, the compiler warnings in build-logic, and the rule set of detekt 2.0.0-alpha.7. They change
   when detekt changes, not when Qodana changes, which rule 1 of
-  [ADR-0029](0029-low-coupling-and-high-cohesion-for-every-artifact.md) keeps apart. A change of the year.minor of the
-  image also re-runs the probe corpus of ADR-0035.
+  [ADR-0029](0029-low-coupling-and-high-cohesion-for-every-artifact.md) keeps apart.
 - Updated on 2026-12-17 (quick task 261217-kf1): no decision changed. The IDE parity rule, which only the tooling page,
   `qodana.yaml` and `renovate.json5` stated, is now written in the section The guard and the IDE, and they cite it
   (ADR-0029, rule 2).
diff --git a/docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md b/docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md
index c05edcce..415af069 100644
--- a/docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md
+++ b/docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md
@@ -1,7 +1,11 @@
 ---
 status: "accepted"
 date: "2026-12-31"
-decision-makers: ["repository author (amendments of ADR-0018 of 2026-11-28 and 2026-12-07)"]
+decision-makers:
+  [
+    "repository author (amendments of ADR-0018 of 2026-11-28 and 2026-12-07)",
+    "repository author (agreement of 2026-12-31 to end the regular runs of the probe corpus, quick task 261231-iig)",
+  ]
 ---
 
 # ADR-0035: The rule set, the Kotlin version, the compiler-error gate and the stale-suppression gate of detekt
@@ -335,8 +339,8 @@ the stale-suppression copies. The comment at each one gives the reason.
   Qodana keeps the wider forms and the build scripts that detekt does not analyse.
 - Bad, because an overlapping defect is reported twice, and a suppression of a class that both tools report needs both
   ids.
-- Bad, because the probe corpus runs again on every detekt version change and every change of the year.minor of the
-  Qodana image.
+- Bad, because a new release of detekt or Qodana can make a verdict of the overlap tables outdated, and nothing shows it
+  until somebody probes the rule again.
 - Good, because a stale detekt suppression fails `check`, with no baseline and no exclusion.
 - Bad, because a detekt id in a module build script or in `scripts/**/*.kts` never takes effect, and no gate reports it.
 - Good, because detekt analyses at the version the compiler uses, so valid code no longer comes back as compiler errors,
@@ -398,7 +402,9 @@ the stale-suppression copies. The comment at each one gives the reason.
   261128-ol9) and on 2026-12-07 (quick task 261207-d05). They moved here on 2026-12-16 (quick task 261216-ans), because
   they change when detekt changes, not when Qodana changes, which rule 1 of
   [ADR-0029](0029-low-coupling-and-high-cohesion-for-every-artifact.md) keeps apart.
-- Run the probe corpus again when the detekt version or the year.minor of the Qodana image changes.
+- Revisit the overlap with Qodana when somebody wants to switch off a detekt rule or a Qodana inspection because the
+  other tool reports the same defect. Probe that rule with both tools first, because the tables below show the verdicts
+  of 2026-11-28 and 2026-12-07.
 - Revisit the compiler-duplicate rules when a Gradle upgrade raises the language version of the `kotlin-dsl` plugin to
   2.3 or later (read the compatibility page in the Renovate pull request) or when the detekt version changes, and run
   the probe again then. A detekt version change also asks whether detekt has gained a rule for an unused suppression.
@@ -424,18 +430,25 @@ the stale-suppression copies. The comment at each one gives the reason.
 - Updated on 2026-12-31 (quick task 261231-dwo): no decision changed. The section The compiler-error gate and the cost of
   the stale-suppression gate moved here from `docs/tooling.md`, where no record owned them (ADR-0029, rule 2). The
   title of the record names the compiler-error gate since then.
-- Updated on 2026-12-31 (quick task 261231-iig): no decision changed. The numbers of the overlap and the costs name the
-  day they were measured, and the upstream records alone say in which releases the two limits of detekt in build-logic
-  were observed. The probe corpus and the probe logs are gone, and so is a paragraph of the corpus notes that repeated
-  the tables. The title names the Kotlin version of the analysis too.
+- Updated on 2026-12-31 (quick task 261231-iig): the amendment below is the one decision that changed. The numbers of
+  the overlap and the costs name the day they were measured, and the upstream records alone say in which releases the
+  two limits of detekt in build-logic were observed. The probe corpus and the probe logs are gone, and so is a paragraph
+  of the corpus notes that repeated the tables. The title names the Kotlin version of the analysis too.
 - The revisit of the compiler-duplicate rules ran for detekt 2.0.0-alpha.8 on 2026-12-31 with Gradle 9.9.4 (quick task
   261231-iig), and all four stay. It was due since alpha.8 arrived on 2026-12-18; the revisit of 2026-12-20 covered only
   the bridge flag and the version conventions. Only the main sources of build-logic were probed again. There the
   compiler still reports nothing for the first three constructs of the matrix and for the continuation form, and detekt
   reports all five. One such compilation is enough to keep a rule. alpha.8 has no rule for an unused suppression.
+- Amendment of 2026-12-31 (quick task 261231-iig, recommended by the agent, agreed by the author): the probe corpus no
+  longer runs again for every new release of detekt or Qodana. Both gates keep every rule, so a changed verdict changes
+  no configuration, and a contradiction between the two tools that bites in the code fails one of the gates. The corpus
+  last ran on 2026-12-07, and its tables stay as the evidence of the decision.
 
 ### Duplicates: the same defect in both tools (51 rules)
 
+The tables of this and the next two sections are the evidence of 2026-11-28 and 2026-12-07, from detekt 2.0.0-alpha.6
+and 2.0.0-alpha.7 and the Qodana image 2026.3. They are not kept up to date.
+
 Verdicts: EXACT means the same defect on every probed form, D>Q means detekt reports forms that Qodana does not, and Q>D
 means Qodana reports forms that detekt does not or covers more source sets. Both gates keep every row. A row can name
 several rules, so 41 rows cover 51 rules.
````

````diff records
diff --git a/.planning/notes/2026-12-20-full-work-plan-to-phase-4.md b/.planning/notes/2026-12-20-full-work-plan-to-phase-4.md
index 6751a5b7..7d3317d8 100644
--- a/.planning/notes/2026-12-20-full-work-plan-to-phase-4.md
+++ b/.planning/notes/2026-12-20-full-work-plan-to-phase-4.md
@@ -492,8 +492,11 @@ on D4 (poll helper), F4. Size M. Label (ci.yml, scripts/ci). ~0.6M.
 - Depends on the six todos it names (C3, D3, F7) plus B1 and C6 (their tooling edits) and F8. Size L. Label
   (.github, `renovate.json5`, build-logic, `scripts/lint`). ~0.9M.
 
-**F11. Quick: Review the reference appendices of ADR-0035, ADR-0033 and ADR-0018** — the three ADRs and any reference
-page they cite. Depends on F1, F6 (the split records), F10. Size M. ~0.5M.
+**F11. Quick: Review the reference appendices of ADR-0035, ADR-0033 and ADR-0018** — done on 2026-12-31: quick task
+261231-iig
+
+- Files: the three ADRs and the `update-dependencies` skill. No reference page was needed.
+- Depends on F1, F6 (the split records), F10. Size M. ~0.5M.
 
 ### Stage G. Spring Boot update and command-service code
 
diff --git a/.planning/todos/completed/2026-12-19-review-the-reference-appendices-of-adr-0035-0033-and-0018.md b/.planning/todos/completed/2026-12-19-review-the-reference-appendices-of-adr-0035-0033-and-0018.md
index 64e0bf54..830bf628 100644
--- a/.planning/todos/completed/2026-12-19-review-the-reference-appendices-of-adr-0035-0033-and-0018.md
+++ b/.planning/todos/completed/2026-12-19-review-the-reference-appendices-of-adr-0035-0033-and-0018.md
@@ -26,3 +26,21 @@ Brings it back: the move of the agent procedures into skills is merged.
 
 Decide per appendix whether it is evidence of the decision (stays) or a reference that changes on its own (moves to a
 reference page that the ADR cites).
+
+## Outcome
+
+Closed in quick task 261231-iig on 2026-12-31.
+
+- No reference page was needed. Nearly all of the reference data is evidence of a decision and stays, with the day it
+  was measured. What did change on its own was a copy, and its owner already existed.
+- ADR-0018 no longer copies the version and the checksum of the plugin from `.qodana/axon-plugin.properties`, or the
+  length of the cooldown from ADR-0046.
+- ADR-0033 no longer lists the contents of the input groups, which `scripts/ci/functional-test-inputs.sh` holds, or the
+  number of tests in the included mode. Its measurements of the lanes and the caches stay.
+- ADR-0035 keeps the overlap tables as the evidence of 2026-11-28 and 2026-12-07. The duty to run the probe corpus again
+  for every release of detekt or Qodana is gone, as the agent recommended and the author agreed. The files of the
+  corpus are gone too, so the record no longer points to them. Its title now names all that it decides.
+- The revisit of the compiler-duplicate rules for detekt 2.0.0-alpha.8 was overdue and ran with this task. All four
+  rules stay.
+- Most of what moved stood in the decision sections and not in More Information, where this todo looked for it.
+- ADR-0053 needed nothing: it holds the dated measurements behind its own decision.
diff --git a/.planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md b/.planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md
index 96af9d93..f0e36791 100644
--- a/.planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md
+++ b/.planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md
@@ -32,9 +32,16 @@ The verifiers of quick batch 261230-puy named these places on the same day:
 - ADR-0046: comments of `renovate.json5`, `.qodana/profiles/courses.xml:4-5` and the `update-dependencies` skill, which
   copies the number of days four times
 
-In the other direction, `docs/adr/0018-qodana-profile-and-axon-framework-plugin.md:111-113` copies the version and the
-checksum that `.qodana/axon-plugin.properties` owns, and no step of a plugin update changes them there.
-The scenario table of `docs/build-performance.md` repeats the task lines and the comments of `build-performance.scenarios`.
+Quick task 261231-iig found these on 2026-12-31:
+
+- ADR-0018: the note on the Qodana image in `renovate.json5`, which repeats the IDE parity rule
+- ADR-0033: comments of `build-logic/build.gradle.kts` (the lanes and the caches) and of the `functional-test` job in
+  `.github/workflows/ci.yml`, the header of `scripts/ci/functional-test-inputs.sh` and the KDoc of
+  `FIXTURE_DAEMON_JVM_ARGUMENTS` in `GradleFixture.kt`
+- ADR-0035: the comment in `build-logic/build.gradle.kts` on why detekt is the only gate for three constructs there
+
+In the other direction, the scenario table of `docs/build-performance.md` repeats the task lines and the comments of
+`build-performance.scenarios`.
 
 This list is not complete: nobody has compared the rest of the repository with the ADRs yet.
 
````
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Take the copies out of the three records and date what was measured</name>
  <files>docs/adr/0018-qodana-profile-and-axon-framework-plugin.md, docs/adr/0033-execution-of-the-build-logic-testkit-suite.md, docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md</files>
  <precondition>`git diff --quiet 44f735e0 HEAD -- docs/adr .qodana scripts/ci .claude/skills/update-dependencies` succeeds. If it does not, read what changed and compare it with the table of verdicts before you go on.</precondition>
  <read_first>
    The three records in the sections that the block changes, `.qodana/axon-plugin.properties`, the header of `scripts/ci/functional-test-inputs.sh`, and `docs/templates/adr.md`.
  </read_first>
  <action>
    Write the three patch files as the section Patches says, then run `git apply build/iig/copies.patch`. In ADR-0018 the pin gives way to the name of its file and the length of the cooldown to ADR-0046, and what was observed or measured names its day. In ADR-0033 the three input groups keep their principle and the script keeps the list; the included mode is described by its reason and no longer by a number. In ADR-0035 the measured numbers get their day, UP-0016 and UP-0017 keep the releases and the count, the lost files of the corpus are no longer cited, the title names the Kotlin version, and the revisit of the compiler-duplicate rules for alpha.8 is recorded. Each record gets its update note and the new date in the front matter.

    Read each changed section as a whole afterwards, as a reader who does not know this plan. Compare each fact taken out of ADR-0033 with the header, `INPUTS` and `JOB_TOOLS` of the script. If one is missing there, stop and report it, because the script is a governed file.

    Commit with the type docs and the scope adr.
  </action>
  <verify>
    <automated>git apply -R --check build/iig/copies.patch</automated>
    <automated>grep -rqF -- "$(sed -n 's/^sha256=//p' .qodana/axon-plugin.properties)" docs; test $? -eq 1   # status of grep, 1 is no copy of the checksum [HEAD=0 EXPECT==1]</automated>
    <automated>git diff --quiet -G'^[|]' 44f735e0 -- docs/adr/0033-execution-of-the-build-logic-testkit-suite.md docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md</automated>
    <automated>mise x -- ./gradlew checkAdrs spotlessCheck --console=plain</automated>
  </verify>
  <done>The checksum of the plugin stands in no document, no table row changed, and `checkAdrs` accepts the three records.</done>
</task>

<task type="auto">
  <name>Task 2: End the regular runs of the probe corpus</name>
  <files>docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md, docs/adr/0018-qodana-profile-and-axon-framework-plugin.md, .claude/skills/update-dependencies/SKILL.md</files>
  <precondition>Task 1 is committed, and `git apply --check build/iig/trigger.patch` succeeds.</precondition>
  <read_first>
    The section Decision of the author in this plan, More Information of ADR-0035, and The Qodana image in the skill.
  </read_first>
  <action>
    Run `git apply build/iig/trigger.patch`. ADR-0035 gets the amendment, the agreement in decision-makers, the new trigger, the changed consequence and the sentence above the tables that dates them. The trigger of the compiler-duplicate rules stays word for word. ADR-0018 loses its sentence on the re-run, and step 3 of The Qodana image in the skill loses its list of records, because its command finds them.

    The skill's `description` does not change, so `.claude/CLAUDE.md` stays as it is.

    Commit with the type docs and the scope adr.
  </action>
  <verify>
    <automated>git apply -R --check build/iig/trigger.patch</automated>
    <automated>grep -q 'year.minor' docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md; test $? -eq 1   # status of grep, 1 is no year.minor trigger [HEAD=0 EXPECT==1]</automated>
    <automated>git diff --quiet -G'^[|]' 44f735e0 -- docs/adr/0033-execution-of-the-build-logic-testkit-suite.md docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md</automated>
    <automated>mise x -- ./gradlew checkAdrs spotlessCheck --console=plain</automated>
  </verify>
  <done>No text asks for a run of the whole corpus, the amendment names the recommendation and the agreement, and the command in the skill no longer finds ADR-0035.</done>
</task>

<task type="auto">
  <name>Task 3: Close the todo and run the gates</name>
  <files>.planning/todos/pending/2026-12-19-review-the-reference-appendices-of-adr-0035-0033-and-0018.md, .planning/todos/completed/2026-12-19-review-the-reference-appendices-of-adr-0035-0033-and-0018.md, .planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md, .planning/notes/2026-12-20-full-work-plan-to-phase-4.md</files>
  <precondition>Task 2 is committed, because the outcome of the todo names what it changed.</precondition>
  <read_first>
    The block records.
  </read_first>
  <action>
    In the root of the checkout, run `node /Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/bin/gsd-tools.cjs query todo complete 2026-12-19-review-the-reference-appendices-of-adr-0035-0033-and-0018.md`. It moves the todo and writes the two fields of its front matter. The old path is a declared deletion.

    Then run `git apply build/iig/records.patch`. It adds the outcome, gives unit F11 its done line, and changes the todo on retellings: the pin of the plugin leaves its list, because Task 1 did it, and the finds of this review join it. Do not work on those finds here.

    `.planning/STATE.md` stays with the orchestrator. Commit with the type docs, then run the gates on the committed tree. Qodana is not needed, because no Kotlin, Gradle or other analysed file changes. Remove `build/iig` when every check has passed.
  </action>
  <verify>
    <automated>git apply -R --check build/iig/records.patch</automated>
    <automated>test ! -e .planning/todos/pending/2026-12-19-review-the-reference-appendices-of-adr-0035-0033-and-0018.md</automated>
    <automated>mise x -- ./gradlew checkAdrs spotlessCheck architectureTest --console=plain</automated>
    <automated>mise x -- scripts/lint.sh</automated>
  </verify>
  <done>The todo is completed with its outcome, F11 is marked done, and the architecture suites and the whole lint pass, `link-anchors` and `link-cycles` included.</done>
</task>

</tasks>

<threat_model>
ASVS level 1, block on high. No high threat is open.

## Trust Boundaries

| Boundary | Description |
|---|---|
| Repository to agents | Agents follow the records and the skill as instructions |
| This plan to the checkout | Three patches from blocks of this plan are applied in the checkout |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|---|---|---|---|---|---|
| T-iig-01 | Repudiation | Evidence or a reason gets lost with a copy | medium | mitigate | The table gives every passage its verdict and owner, Task 1 compares the table rows with the old records and each cut input with the script |
| T-iig-02 | Repudiation | The record claims more than was decided or measured | medium | mitigate | The section Decision of the author holds the question, the recommendation and the answer of 2026-12-31, and the section The alpha.8 probe says what was repeated and what was not |
| T-iig-03 | Tampering | The pin of the plugin gets weaker | low | mitigate | `.qodana/axon-plugin.properties` and the launcher do not change; only the copy in the document goes |
| T-iig-04 | Tampering | A new detekt release drops a rule unnoticed, because the corpus no longer runs | low | accept | The corpus compared the verdicts of the two tools and never guarded the rule set. |
| T-iig-SC | Tampering | npm/pip/cargo installs | low | accept | The plan installs nothing |
</threat_model>

<detectors>
- api-coverage: the detector answered `detected: false`. The change integrates no API, so there is no coverage matrix.
- assumption-delta: skipped with `phase_unresolved`, because a quick task has no phase section in the roadmap.
- schema-gate: no ORM schema or migration file is touched, so no push task is needed.
- security: the threat model above.
- ai-integration: the change builds no AI system, so there is no AI-SPEC.md.
</detectors>

<source_audit>
| Source | Item | Covered by |
|---|---|---|
| GOAL | The three records hold the decision and its evidence | The table of verdicts, tasks 1 and 2 |
| GOAL | Data that changes on its own stands once at its owner, and the ADR cites it | Task 1; for the overlap tables task 2 |
| AUTHOR, 2026-12-31 | The duty to run the probe corpus again goes, and the trigger of the compiler-duplicate rules stays | Task 2 |
| GOAL | Every passage that stays has a reason | The table of verdicts |
| GOAL | The reader still finds why it was decided so | Task 1, the comparison of the table rows and the reading of each changed section |
| TODO | Decide for each appendix whether it stays or moves to a reference page | The table of verdicts; no page is needed |
| TODO | ADR-0053 | "Corrected in the todo" |
| REQ | DOC-03 | Tasks 1 and 2 |
| RESEARCH, CONTEXT | Neither exists for a quick task | - |
</source_audit>

<verification>
- Every verify command passes on the commit of its task. `git apply -R --check build/iig/copies.patch` holds on the
  commit of Task 1 only, because Task 2 changes the same lines of ADR-0035 again. All the others hold on the last commit
  too.
- `git diff --stat --no-renames b30e044b` lists the paths of `files_modified`, this plan and its SUMMARY only.
- `.claude/CLAUDE.md`, `.planning/STATE.md` and every governed file are unchanged.
</verification>

<success_criteria>
- The next update of the plugin, of detekt, of the Qodana image or of the suite inputs edits an ADR only when it changes
  a decision or when a revisit trigger asks for a result.
- A reader of each record finds the decision, its reasons and the measurements behind it, each with its day.
</success_criteria>

<output>
Create `.planning/quick/261231-iig-reference-data-of-three-records/261231-iig-SUMMARY.md` when done, in a commit of its
own. It holds the result of each verify command with the commit it ran on, the comparison of the cut inputs with the
script, the section The alpha.8 probe of this plan, which is the only record of that run, and every deviation from this
plan.
</output>

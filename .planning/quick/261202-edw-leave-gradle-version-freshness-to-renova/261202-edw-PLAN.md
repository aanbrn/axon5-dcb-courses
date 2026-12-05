---
phase: quick-261202-edw
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .qodana/profiles/courses.xml
  - build-logic/src/main/kotlin/courses.governance.gradle.kts
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/QodanaProfileCheck.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/QodanaProfileRules.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/QodanaProfileCheckFunctionalTest.kt
  - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
  - docs/tooling.md
  - .planning/PROJECT.md
autonomous: true
requirements: [CICD-04, CICD-01]

estimate:
  tokens: 60000
  raw_tokens: 60000
  tasks: 3
  confidence: low

must_haves:
  truths:
    - "The committed profile `.qodana/profiles/courses.xml` switches `LatestMinorVersion` off with exactly one element, `<inspection_tool class=\"LatestMinorVersion\" enabled=\"false\" level=\"WARNING\" enabled_by_default=\"false\" />`. It is the only switched-off tool. The `SameParameterValue` and `Annotator` elements are unchanged, and `qodana.yaml` (its `exclude` list included) and `renovate.json5` are byte-identical to `fedc2c2`"
    - "`checkQodanaProfile` passes on the committed files. It fails when `LatestMinorVersion` is switched back on, when it is enabled by default, or when its element is removed. It still fails when any other tool is switched off, as the existing `UnusedSymbol` fixture proves, so the gate can lose exactly this one inspection and no other. `QodanaProfileCheckFunctionalTest` has 33 tests, up from 30"
    - "`scripts/qodana.sh` on the final committed HEAD exits 0 with 0 problems and no baseline. Its effective profile enables no `LatestMinorVersion` and still enables the other 14 Gradle inspections. Its set of enabled tool classes equals the planning-time baseline (1134 classes, image and profile unchanged since `d1cfa67`) minus `LatestMinorVersion` alone"
    - "ADR-0018 records the change as an author decision of 2026-12-02: the front matter `date` is 2026-12-02, the profile section lists three deviations, and a closing `### Gradle version freshness` amendment gives the problem, the options considered, the outcome, the guard, the consequences, the confirmation and when to revisit"
    - "`docs/tooling.md` (Qodana section and Notes) and the `.planning/PROJECT.md` Key Decisions keep the Gradle 9.9.3 cooldown exception as history. Neither predicts that a later Gradle release fails the gate. A new Key Decisions row records that Renovate alone keeps the Gradle wrapper current"
    - "Every gate of the verify-touched-modules skill (`:build-logic:check` with the TestKit suite, the regression-gate build, `spotlessCheck`, the architecture suite, the root document checks and Qodana) and every step of the CI `lint` job pass on the committed content. Nothing is pushed"
  artifacts:
    - path: ".qodana/profiles/courses.xml"
      provides: "The committed profile with the IntelliJ Default plus three deviations, `LatestMinorVersion` switched off"
      contains: "class=\"LatestMinorVersion\" enabled=\"false\" level=\"WARNING\" enabled_by_default=\"false\""
    - path: "build-logic/src/main/kotlin/courses.governance.gradle.kts"
      provides: "The checkQodanaProfile policy that names `LatestMinorVersion` as the only switched-off tool"
      contains: "disabledTools.add(\"LatestMinorVersion\")"
    - path: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/QodanaProfileRules.kt"
      provides: "ProfilePolicy.disabled and the per-tool expectation of `enabled`/`enabled_by_default`"
      contains: "policy.disabled"
    - path: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/QodanaProfileCheck.kt"
      provides: "The `disabledTools` task input"
      contains: "disabledTools"
    - path: "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/QodanaProfileCheckFunctionalTest.kt"
      provides: "Fixtures that re-enable, enable by default and remove the switched-off tool"
      contains: "LatestMinorVersion"
    - path: "docs/adr/0018-qodana-profile-and-axon-framework-plugin.md"
      provides: "The 2026-12-02 amendment: Renovate owns Gradle version freshness"
      contains: "Amendment of 2026-12-02"
    - path: "docs/tooling.md"
      provides: "The Qodana section and Notes describing the switched-off inspection and the historical 9.9.3 exception"
      contains: "LatestMinorVersion"
    - path: ".planning/PROJECT.md"
      provides: "Key Decisions row of 2026-12-02 and the amended 9.9.3 row"
      contains: "LatestMinorVersion"
  key_links:
    - from: "build-logic/src/main/kotlin/courses.governance.gradle.kts"
      to: ".qodana/profiles/courses.xml"
      via: "checkQodanaProfile compares the profile with toolLevels, toolOptions and disabledTools; a second switched-off tool or a re-enabled LatestMinorVersion fails `check`"
      pattern: "disabledTools.add(\"LatestMinorVersion\")"
    - from: "qodana.yaml"
      to: ".qodana/profiles/courses.xml"
      via: "`profile.path` loads the committed profile into the required qodana gate, so the switched-off element reaches the effective profile"
      pattern: "path: .qodana/profiles/courses.xml"
    - from: "docs/tooling.md"
      to: "docs/adr/0018-qodana-profile-and-axon-framework-plugin.md"
      via: "the Notes bullet on the cooldown links the ADR amendment that records why the inspection is off"
      pattern: "adr/0018-qodana-profile-and-axon-framework-plugin.md"
---

<objective>
Carry out the author decision of 2026-12-02 (option C): Renovate alone keeps the Gradle wrapper current, and Qodana's
`LatestMinorVersion` inspection is switched off in the committed Qodana profile as a recorded policy, not as a hidden
finding.

Purpose: `LatestMinorVersion` reports the wrapper's `distributionUrl` as a HIGH problem on the day a newer Gradle patch
or minor release appears. The gate fails on any problem (`failThreshold: 0`, no baseline), so every pull request turns
red until the wrapper moves. Renovate proposes the bump only after its seven-day cooldown (CICD-04). That gap forced the
one-off cooldown exception for Gradle 9.9.3 (quick task 261201-s93, PR #42). The inspection does Renovate's job with a
zero-day threshold, and an external release breaks unrelated pull requests.

Output: one profile element plus the guard that pins it (`checkQodanaProfile` policy, rules and functional tests), the
ADR-0018 amendment, the `docs/tooling.md` and `.planning/PROJECT.md` updates, and a SUMMARY with the gate evidence.

Facts established at planning time (base `fedc2c2`, branch `gsd/phase-4-qodana-latest-version`):

- The inspection. The SARIF of the last local runs and their `log/effective.profile.xml` (image unchanged since
  `d1cfa67`) give its details. `LatestMinorVersion` belongs to plugin `com.intellij.gradle`, category
  `Gradle/Best practices`, with IDE level `WARNING` and Qodana severity High. Its description reads "Reports when a newer
  minor Gradle version is available in the 'distributionUrl' property of the 'gradle-wrapper.properties' file or when a
  Gradle task is triggered". The effective profile lists only enabled tools: 1134 unique classes, including
  `LatestMinorVersion` and 14 other enabled Gradle inspections. Those 14 are `AvoidApplyPluginMethod`,
  `AvoidDependencyNamedArgumentsNotation`, `AvoidDuplicateDependencies`, `AvoidDuplicateRepositories`,
  `BintrayPublishingPlugin`, `ConfigurationAvoidance`, `DependencyNotationArgument`, `DeprecatedConfigurations`,
  `ForeignDelegate`, `IncorrectPluginDslStructure`, `JCenterRepository`, `MultipleRepositoryUrls`,
  `RedundantKotlinStdLibDependency` and `TaskMissingDescription`. `AvoidRepositoriesInBuildGradle` is off in `Default`
  and stays off. The baseline file is
  `$HOME/.cache/axon5-dcb-courses/qodana-x4k/results/log/effective.profile.xml` (run of 2026-12-02 08:00).
- The guard. `checkQodanaProfile` (`QodanaProfileCheck`, rules in `QodanaProfileRules.kt`, policy in
  `courses.governance.gradle.kts`) allows only the tools in `toolLevels`. `toolProblems` expects `enabled` and
  `enabled_by_default` to be `true` for every allowed tool, so a switched-off tool cannot be expressed today and needs a
  policy input. The `exclude` reader of `qodana.yaml` forbids a name without paths, and only directory prefixes work
  (ADR-0018 amendment of 2026-11-28). `QodanaProfileCheckFunctionalTest` (30 tests) copies the three real files into a
  TestKit fixture that applies the real `courses.governance` plugin. Its `an extra inspection tool fails and names the
  tool` test already adds `UnusedSymbol` with `enabled="false"` and must keep failing.
- Why the profile and not `qodana.yaml`. The profile is what the IDE imports (docs/tooling.md, Qodana section).
  Switching the inspection off there keeps the IDE and the gate in agreement, a decision driver of ADR-0018. A path
  exclude in `qodana.yaml` would leave the IDE reporting what the gate ignores, and that list holds paths whose findings
  are expected, not a check that another tool owns.
- Untouched on purpose. `qodana.yaml` keeps the same `exclude` list. `renovate.json5` already says only that a release
  inside the cooldown is adopted by hand as an author-approved exception listed in `docs/tooling.md`, which implies no
  standing problem. `checkStaleSuppressions` checks detekt ids in Kotlin sources only. No suppression of
  `LatestMinorVersion` exists (`git grep LatestMinorVersion` outside `.planning/` finds only `docs/tooling.md`).
- Governed paths that this plan changes: `.qodana/profiles/courses.xml`,
  `build-logic/src/main/kotlin/courses.governance.gradle.kts`, and
  `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/QodanaProfileCheck.kt` and
  `QodanaProfileRules.kt` (`governance/governed-paths.txt`). The functional test, the ADR, `docs/tooling.md` and
  `.planning/PROJECT.md` are not governed.
- A concurrent quick task (261202-dsd) changes `build-logic/build.gradle.kts`,
  `build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt` and
  `.github/workflows/ci.yml` on another branch. This plan touches none of them, and it may run Qodana at the same time,
  so this plan uses its own Qodana work directory.
</objective>

<assumption_delta_decision>
The assumption-delta detector fired on this plan's text (pluralization: "second", "another", "also"; chosen:
"Chosen"). The one real transition is in the `checkQodanaProfile` policy. Until now every allowed tool was enabled; from
now on an allowed tool is either enabled or switched off.

- Primary noun: the allowed tool, keyed by inspection class in `toolLevels`, which keeps pinning every tool's level.
- Decision: `add-alongside`. A `disabledTools` set names the subset that must be switched off. It is the smallest
  faithful form for one switched-off tool, it leaves every existing rule and fixture of the enabled tools unchanged,
  and a name outside `toolLevels` can only make the gate stricter.
- Accepted debt: the per-tool state lives in two inputs. A promote, meaning one `tools` input whose value carries the
  level and the enabled state per tool, becomes the better form when a second per-tool attribute varies (for example
  scopes) or when several tools are switched off.
- Invariant test: the three new fixtures, together with the existing fixture that switches off `UnusedSymbol`, encode the
  generalized intent. Exactly the policy's switched-off set is off, and every other allowed tool stays on.
</assumption_delta_decision>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@.claude/skills/verify-touched-modules/SKILL.md
@.planning/quick/261201-s93-upgrade-the-gradle-wrapper-from-9-9-2-to/261201-s93-SUMMARY.md
@.qodana/profiles/courses.xml
@build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/QodanaProfileCheck.kt
@build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/QodanaProfileRules.kt
@docs/templates/adr.md

# Read by line range, not whole:
# - build-logic/src/main/kotlin/courses.governance.gradle.kts lines 188-242 (the checkQodanaProfile policy)
# - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/QodanaProfileCheckFunctionalTest.kt lines 1-130
# - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md lines 1-75 and 219-306 (front matter, The profile, the 2026-11-28 amendments); the file ends at line 477
# - docs/tooling.md lines 163-204 (Qodana) and 494-522 (Notes, the cooldown bullet)
# - .planning/PROJECT.md lines 107-152 (Key Decisions; the 9.9.3 row is line 147)
</context>

<!-- planner-discipline-allow: enabled="true" -->

<tasks>

<task type="tracer" tdd="true">
  <name>Task 1: Switch LatestMinorVersion off end to end (profile, policy, guard and its functional tests)</name>
  <files>.qodana/profiles/courses.xml, build-logic/src/main/kotlin/courses.governance.gradle.kts, build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/QodanaProfileCheck.kt, build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/QodanaProfileRules.kt, build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/QodanaProfileCheckFunctionalTest.kt</files>
  <precondition>The Docker engine (colima) is running, because the regression-gate build runs `:command-service:check` with Testcontainers.</precondition>
  <reversibility rating="reversible">The author settled this on 2026-12-02. Reverting the one profile element and the policy line turns the inspection back on.</reversibility>
  <behavior>
    - The committed files pass `checkQodanaProfile`, with `LatestMinorVersion` switched off.
    - Switching `LatestMinorVersion` back on (`enabled="true"`) fails, and the output names `LatestMinorVersion` and `enabled`.
    - Enabling `LatestMinorVersion` by default (`enabled_by_default="true"`) fails, and the output names `LatestMinorVersion` and `enabled_by_default`.
    - Removing the `LatestMinorVersion` element fails with "inspection tool `LatestMinorVersion` is missing".
    - The existing `UnusedSymbol` fixture (a second tool switched off) still fails, and so do switching `Annotator` off and every other existing case.
  </behavior>
  <action>
Use the file tools for every governed file (the ADR-0015 hooks govern them). Do not touch `qodana.yaml`,
`renovate.json5`, `build-logic/build.gradle.kts`, `GradleFixture.kt` or `.github/workflows/ci.yml`.

1. RED, in the profile and the tests first.
   - In `.qodana/profiles/courses.xml`, append one element as the last child of `<profile>`, after the `Annotator`
     element, indented two spaces like its siblings. The element is self-closing and has exactly these attributes in
     this order: `class="LatestMinorVersion" enabled="false" level="WARNING" enabled_by_default="false"`. That is the
     form IntelliJ exports for a switched-off `Default` inspection, and `level` keeps its `Default` value.
   - Extend the header comment by one sentence: `LatestMinorVersion` is off because Renovate keeps the Gradle wrapper
     current with its seven-day cooldown (ADR-0018, amendment of 2026-12-02). The comment must contain no element or
     attribute text (no `<inspection_tool`, no `enabled=`), so the element counts below count elements only.
   - In `QodanaProfileCheckFunctionalTest.kt`, add three tests next to the existing tool tests. Use the existing
     `committedFiles()`, `mutate(...)` and `failureOutput()` helpers and the prose backtick names of the file.
     - `switching LatestMinorVersion back on fails and names the tool and the attribute` mutates
       `class="LatestMinorVersion" enabled="false"` to `enabled="true"` and asserts that the output contains
       `LatestMinorVersion` and `enabled`.
     - `LatestMinorVersion enabled by default fails and names the attribute` mutates
       `level="WARNING" enabled_by_default="false"` (unique in the profile) to `enabled_by_default="true"` and asserts
       `LatestMinorVersion` and `enabled_by_default`.
     - `a removed LatestMinorVersion element fails and names the tool as missing` removes the whole element line,
       including its indentation and newline, and asserts "inspection tool `LatestMinorVersion` is missing".
   - Rename the existing test `a disabled tool fails and names the tool and the attribute` to
     `switching off a tool the policy keeps on fails and names the tool and the attribute`, and keep its body. One tool
     is now legitimately switched off, so the old name is no longer accurate. Leave the `UnusedSymbol` test unchanged:
     it is the proof that no second inspection can be switched off.
   - Run `mise x -- ./gradlew checkQodanaProfile --console=plain`. It must fail with "inspection tool
     `LatestMinorVersion` is not allowed". Record that output as the RED evidence.
2. GREEN, in the guard.
   - `QodanaProfileCheck.kt`: add `@get:Input abstract val disabledTools: SetProperty<String>`, with KDoc. It holds the
     allowed tools that the profile must switch off (`enabled` and `enabled_by_default` both `false`). Each name is also
     a key of `toolLevels`, which pins its level. A name that is not a key of `toolLevels` can never appear in the
     profile, so that inspection keeps its `Default` state, which only makes the gate stricter. Pass
     `disabledTools.get()` into `ProfilePolicy`. Extend the report line to name the switched-off count, for example
     `profile courses: 3 tools (1 switched off), 2 entry points, 2 excludes`. Update the class KDoc: the profile may
     differ from `Default` only in the listed tools, their options and the listed switched-off tools.
   - `QodanaProfileRules.kt`: add `val disabled: Set<String>` to `ProfilePolicy`, with a `@property` line. In
     `toolProblems`, the expected value of `enabled` and `enabled_by_default` is `"false"` for a name in
     `policy.disabled` and `"true"` otherwise. Every other rule stays as it is: the level, the attribute set, options,
     unknown or duplicate tools, missing tools and the `hasAttribute` behaviour. A disabled tool has no options in the
     policy, so any option on its element is reported by the existing option rule.
   - `courses.governance.gradle.kts`: add `"LatestMinorVersion" to "WARNING"` to the `toolLevels.putAll(mapOf(...))`
     call and `disabledTools.add("LatestMinorVersion")` after it. Rewrite the comment above `checkQodanaProfile` to
     say the following in prose, with no code literal. The profile is `Default` plus the `SameParameterValue` scope and
     the `Annotator` options, with `LatestMinorVersion` switched off because Renovate owns Gradle version freshness
     (ADR-0018, amendment of 2026-12-02). No other inspection may be switched off. The existing sentences about the two
     Spring entry points, Axon and the exclude list stay.
   - Run `mise x -- ./gradlew checkQodanaProfile --console=plain` (it must pass), then
     `mise x -- ./gradlew :build-logic:functionalTest --tests '*QodanaProfileCheckFunctionalTest' --console=plain` for
     fast iteration. That run is narrower evidence and never the final gate.
3. Gates, per verify-touched-modules sections 1, 2 and 4, run in the foreground on the content you commit.
   - First `mise x -- ./gradlew :build-logic:check --console=plain`, which includes the TestKit suite.
   - Then the regression-gate build `mise x -- ./gradlew build -x :build-logic:functionalTest --console=plain`, because
     the change is under `build-logic/src/main/kotlin/**`. It needs Docker.
   - Then `mise x -- ./gradlew spotlessCheck --console=plain`, and fix any failure with `spotlessApply`.
   - Then `mise x -- editorconfig-checker`, because the XML has `[*.xml]` rules.
   - Fix every finding at its cause. Add no suppression, no baseline and no relaxed rule.
4. Commit, without pushing, with the subject `ci(qodana): switch off LatestMinorVersion and leave Gradle version
   freshness to Renovate`. The body names the author decision of 2026-12-02, says that `checkQodanaProfile` pins it as
   the only switched-off inspection, and says that the ADR-0018 amendment follows in the next commit. End the body with
   the `Co-Authored-By` trailer from the session's attribution instructions.
  </action>
  <verify>
    <automated>mise x -- ./gradlew checkQodanaProfile :build-logic:check --console=plain && mise x -- ./gradlew build -x :build-logic:functionalTest --console=plain && mise x -- ./gradlew spotlessCheck --console=plain && mise x -- editorconfig-checker && test "$(grep -c 'class="LatestMinorVersion" enabled="false" level="WARNING" enabled_by_default="false"' .qodana/profiles/courses.xml)" = 1 && test "$(grep -o '<inspection_tool ' .qodana/profiles/courses.xml | wc -l | tr -d ' ')" = 3 && test "$(grep -c 'disabledTools.add("LatestMinorVersion")' build-logic/src/main/kotlin/courses.governance.gradle.kts)" = 1 && test "$(grep -o '@Test' build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/QodanaProfileCheckFunctionalTest.kt | wc -l | tr -d ' ')" = 33 && git diff --quiet fedc2c2 -- qodana.yaml renovate.json5</automated>
  </verify>
  <acceptance_criteria>
    - `grep -c 'class="LatestMinorVersion" enabled="false" level="WARNING" enabled_by_default="false"' .qodana/profiles/courses.xml` prints 1 [HEAD=0 EXPECT==1]
    - `grep -o '<inspection_tool ' .qodana/profiles/courses.xml | wc -l` prints 3 [HEAD=2 EXPECT==3]. The header comment holds no element text, so this counts elements only
    - `grep -c 'enabled="false"' .qodana/profiles/courses.xml` prints 1 [HEAD=0 EXPECT==1]: exactly one tool is switched off
    - `grep -c 'disabledTools.add("LatestMinorVersion")' build-logic/src/main/kotlin/courses.governance.gradle.kts` prints 1 [HEAD=0 EXPECT==1], and `grep -c '"LatestMinorVersion" to "WARNING"' build-logic/src/main/kotlin/courses.governance.gradle.kts` prints 1 [HEAD=0 EXPECT==1]
    - `grep -c 'policy.disabled' build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/QodanaProfileRules.kt` prints at least 1 [HEAD=0 EXPECT>=1]
    - `grep -c 'abstract val disabledTools: SetProperty<String>' build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/QodanaProfileCheck.kt` prints 1 [HEAD=0 EXPECT==1]
    - `grep -o '@Test' build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/QodanaProfileCheckFunctionalTest.kt | wc -l` prints 33 [HEAD=30 EXPECT==33]
    - `grep -c 'UnusedSymbol' build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/QodanaProfileCheckFunctionalTest.kt` prints at least 1 [HEAD=3 EXPECT>=1 @fedc2c2 GUARD MUTATION: deleting every test that names `UnusedSymbol` makes it print 0]. This is an invariant: the fixture that switches off a second tool stays and keeps failing
    - `git diff --quiet fedc2c2 -- qodana.yaml renovate.json5`, run on its own, exits 0 [HEAD=0 EXPECT==0 @fedc2c2 GUARD MUTATION: any edit of either file makes it exit 1]
    - The RED run of `checkQodanaProfile` printed "inspection tool `LatestMinorVersion` is not allowed", and after GREEN `:build-logic:check` (TestKit suite included), the regression-gate build, `spotlessCheck` and `editorconfig-checker` pass on the committed content
  </acceptance_criteria>
  <done>The profile switches `LatestMinorVersion` off, and the governed policy pins it as the only switched-off inspection. The guard fails on re-enabling it, enabling it by default, removing it or switching off any other tool. Every Gradle gate of the touched modules passes, and one commit holds the change, not pushed.</done>
</task>

<task type="auto">
  <name>Task 2: Record the policy in ADR-0018, docs/tooling.md and the PROJECT.md Key Decisions</name>
  <files>docs/adr/0018-qodana-profile-and-axon-framework-plugin.md, docs/tooling.md, .planning/PROJECT.md</files>
  <action>
Plain English, in the style of the surrounding text. Vale with the Google style and typos must pass. Use no fenced code
blocks.

1. ADR-0018. This amends the ADR that owns the Qodana profile and gate. No ADR owns CICD-04 or the Renovate cooldown
   (`git grep` finds none), and the ADR template asks for an update note plus a new date, not a new ADR.
   - Set the front matter `date` to `"2026-12-02"`. The template pairs a dated update note with a new date. Leave
     `status` and `decision-makers` unchanged.
   - In `### The profile` (Decision Outcome), change the deviation count in the sentence that introduces the bullet list
     from two to three. Add a third bullet after the `Annotator` bullet. In bold, it says that `LatestMinorVersion` is
     off (amendment of 2026-12-02). It names the Gradle best-practice inspection that reports a wrapper
     `distributionUrl` behind the newest Gradle release. It says the element sets `enabled` and `enabled_by_default` to
     `false` and keeps the `Default` level `WARNING`, because Renovate keeps the wrapper current, and that the reasons
     are in the amendment under More Information. Leave the rest of the Decision Outcome, Consequences and Confirmation
     as written. They describe the state of 2026-11-26.
   - Append a new level-3 section `### Gradle version freshness` at the very end of the file, after the build-logic
     compiler-warnings section. Open it with "Amendment of 2026-12-02 (author decision):" and cover these points in
     prose paragraphs, like the 2026-11-28 amendments:
     - The problem. Give the inspection's identity (plugin `com.intellij.gradle`, `Gradle/Best practices`, IDE level
       `WARNING`, Qodana severity High) and what it reports. Then the effect: with `failThreshold: 0`, no baseline and
       no suppression, every pull request failed from the day of a Gradle release until the wrapper moved, while
       Renovate proposes the update only after the seven-day cooldown (CICD-04). Gradle 9.9.3 (released 2026-11-27)
       did exactly that: PR #41 failed, and the wrapper moved on 2026-12-01 as a one-off cooldown exception (quick task
       261201-s93, PR #42). The inspection duplicates Renovate's job with a zero-day threshold, and an external release
       breaks unrelated pull requests.
     - The options considered, each with its verdict.
       - Keep the inspection and adopt every Gradle release inside its cooldown as an author exception. Rejected:
         every release turns every pull request red until someone acts, and each time the supply-chain cooldown is
         bypassed.
       - A Renovate rule with no cooldown for the wrapper. Rejected: it drops the cooldown for the tool that runs every
         build, and pull requests still fail between the release and the merge.
       - An exclude of `gradle/wrapper` in `qodana.yaml`. Rejected: the IDE that imports the profile would still report
         it, so the gate and the IDE would disagree (a decision driver of this ADR). The exclude list also holds paths
         whose findings are expected, not a check that another tool owns.
       - A baseline or a suppression. Rejected: D-27 forbids both.
       - Chosen: switch the inspection off in the committed profile.
     - The outcome and the guard. `checkQodanaProfile` gains a `disabledTools` input. The policy in
       `courses.governance.gradle.kts` names `LatestMinorVersion` as the only switched-off tool, with level `WARNING`.
       Re-enabling it, enabling it by default or removing its element fails `check`, and so does switching off any
       other tool (the existing `UnusedSymbol` fixture). The three new functional tests cover the first three cases.
       `qodana.yaml` and its exclude list are unchanged. No suppression or baseline exists. `checkStaleSuppressions`
       is unaffected, because it checks detekt ids only. The other 14 Gradle inspections that `Default` enables stay
       on. Name them as listed in this plan's objective. `AvoidRepositoriesInBuildGradle` stays off as in `Default`.
     - The consequences. Good: a Gradle release no longer turns unrelated pull requests red; Renovate is the one owner
       of version freshness, with the same cooldown for every dependency; the IDE and the gate still agree. Bad: an IDE
       with the imported profile no longer hints at a newer Gradle; the wrapper can lag a new release by the cooldown
       plus the time until the manual Renovate pull request (label `deps:gradle`) is merged; a Gradle security release
       waits out the cooldown unless the author adopts it as an exception.
     - The confirmation. List `checkQodanaProfile` and its functional tests. Add the Qodana run on the committed result:
       0 problems, an effective profile without `LatestMinorVersion` that still enables the 14 Gradle inspections, and
       a set of enabled classes equal to the run before the change minus that one inspection. Add the local Renovate
       lookup of 2026-12-01 (quick task 261201-s93), which listed the then-pending 9.9.3 update for the
       `gradle-wrapper` manager, showing that Renovate tracks the wrapper.
     - When to revisit:
       - when Renovate stops tracking the wrapper or the cooldown changes;
       - when the Qodana image's year.minor changes: check that the inspection id still exists, because an element that
         no longer matches switches nothing off and a renamed inspection would report again, visibly.
2. `docs/tooling.md`, `## Qodana`. In the bullet that describes the profile, change the deviation count from two to
   three. Add a sentence that `LatestMinorVersion` (Gradle best practices) is off, because Renovate keeps the Gradle
   wrapper current with its seven-day cooldown and the inspection failed every pull request on the day a newer Gradle
   appeared (see the Notes). Every other Gradle inspection stays on. In that bullet's last sentence, add a switched-off
   inspection to the list of things `checkQodanaProfile` fails on.
3. `docs/tooling.md`, `## Notes`, the bullet that begins "Renovate holds every release back for seven days (CICD-04)".
   - Keep its first three sentences, the Qodana 2026.3 exception and the 9.9.3 dates. Write the exceptions in the past
     tense ("There have been two such exceptions").
   - Replace the remainder. The 9.9.3 exception happened because `LatestMinorVersion`, then enabled by the committed
     profile, reported the older wrapper and the gate failed on every pull request.
   - Since 2026-12-02 the profile switches that inspection off
     ([ADR-0018](adr/0018-qodana-profile-and-axon-framework-plugin.md)). Keeping the wrapper current is Renovate's job
     alone. A new Gradle release waits out its cooldown like every other dependency and no longer fails unrelated pull
     requests. Renovate's `gradle-wrapper` manager proposes it, and a person merges that pull request.
   - Drop the sentence about the gate failing on later Gradle releases and the "never suppressed, excluded or hidden"
     sentence, which the policy now replaces.
4. `.planning/PROJECT.md`, `## Key Decisions`.
   - In the Gradle wrapper 9.9.3 row, replace its final rationale sentence, the prediction about later Gradle releases
     inside their cooldown, with this sentence: since 2026-12-02 the profile switches the inspection off, so this
     exception is not needed again (see the row of 2026-12-02 below).
   - Append one row at the end of the table, after the `main` ruleset row.
     - Decision column: Renovate alone keeps the Gradle wrapper current. The committed Qodana profile switches
       `LatestMinorVersion` off, and `checkQodanaProfile` pins it as the only switched-off inspection (ADR-0018
       amendment of 2026-12-02).
     - Rationale column: the problem and the 9.9.3 exception it forced, in one or two sentences, and why the profile
       and not a `qodana.yaml` exclude (IDE parity). Every other Gradle inspection stays on, and the 9.9.3 exception
       stays recorded as history.
     - Outcome column: `✓ 2026-12-02 (author decision)`.
5. `renovate.json5` stays unchanged. Its cooldown comment already says only that a release inside the cooldown is
   adopted by hand as an author-approved exception listed in `docs/tooling.md`, so it implies no standing problem.
6. Gates, per verify-touched-modules section 2, on the content you commit.
   - `mise x -- ./gradlew checkAdrs checkToolingInventory :tooling:architecture:architectureTest spotlessCheck --console=plain`.
     The architecture suite runs because `docs/adr/` changed. Fix Prettier differences with `spotlessApply`.
   - `mise x -- vale --no-global --config .vale.ini docs/adr/0018-qodana-profile-and-axon-framework-plugin.md docs/tooling.md`,
     with no errors.
   - `mise x -- typos --isolated --config _typos.toml --force-exclude docs/adr/0018-qodana-profile-and-axon-framework-plugin.md docs/tooling.md .planning/PROJECT.md`.
   - `mise x -- editorconfig-checker`.
   - `mise x -- reuse lint`.
7. Commit, without pushing, with the subject `docs: record that Renovate alone keeps the Gradle wrapper current`. The
   body names the ADR-0018 amendment and the author decision of 2026-12-02, and ends with the `Co-Authored-By`
   trailer.
  </action>
  <verify>
    <automated>mise x -- ./gradlew checkAdrs checkToolingInventory :tooling:architecture:architectureTest spotlessCheck --console=plain && mise x -- vale --no-global --config .vale.ini docs/adr/0018-qodana-profile-and-axon-framework-plugin.md docs/tooling.md && mise x -- typos --isolated --config _typos.toml --force-exclude docs/adr/0018-qodana-profile-and-axon-framework-plugin.md docs/tooling.md .planning/PROJECT.md && test "$(grep -c 'Amendment of 2026-12-02' docs/adr/0018-qodana-profile-and-axon-framework-plugin.md)" = 1 && test "$(grep -c '^date: "2026-12-02"' docs/adr/0018-qodana-profile-and-axon-framework-plugin.md)" = 1 && test "$(grep -c 'plus two deviations' docs/adr/0018-qodana-profile-and-axon-framework-plugin.md docs/tooling.md | awk -F: '{s+=$2} END {print s}')" = 0 && test "$(grep -c 'fails the gate the same way' docs/tooling.md .planning/PROJECT.md | awk -F: '{s+=$2} END {print s}')" = 0 && test "$(awk '/^## Qodana/,/^## Prose/' docs/tooling.md | grep -c 'LatestMinorVersion')" -ge 1 && test "$(awk '/^## Key Decisions/,/^## Evolution/' .planning/PROJECT.md | grep -c 'LatestMinorVersion')" -ge 2 && git diff --quiet fedc2c2 -- renovate.json5 qodana.yaml</automated>
  </verify>
  <acceptance_criteria>
    - `grep -c 'Amendment of 2026-12-02' docs/adr/0018-qodana-profile-and-axon-framework-plugin.md` prints 1 [HEAD=0 EXPECT==1], and `grep -c '^### Gradle version freshness$' docs/adr/0018-qodana-profile-and-axon-framework-plugin.md` prints 1 [HEAD=0 EXPECT==1]
    - `grep -c '^date: "2026-12-02"' docs/adr/0018-qodana-profile-and-axon-framework-plugin.md` prints 1 [HEAD=0 EXPECT==1]
    - `grep -c 'LatestMinorVersion' docs/adr/0018-qodana-profile-and-axon-framework-plugin.md` prints at least 3 [HEAD=0 EXPECT>=3]
    - `grep -c 'plus two deviations' docs/adr/0018-qodana-profile-and-axon-framework-plugin.md` prints 0 [HEAD=1 EXPECT==0], and `grep -c 'plus two deviations' docs/tooling.md` prints 0 [HEAD=1 EXPECT==0]
    - `grep -c 'fails the gate the same way' docs/tooling.md` prints 0 [HEAD=1 EXPECT==0], and `grep -c 'fails the gate the same way' .planning/PROJECT.md` prints 0 [HEAD=1 EXPECT==0]
    - `awk '/^## Qodana/,/^## Prose/' docs/tooling.md | grep -c 'LatestMinorVersion'` prints at least 1 [HEAD=0 EXPECT>=1], and `awk '/^## Notes/,0' docs/tooling.md | grep -c 'adr/0018-qodana-profile-and-axon-framework-plugin.md'` prints at least 1 [HEAD=0 EXPECT>=1]
    - `awk '/^## Notes/,0' docs/tooling.md | grep -c '9\.9\.3'` prints at least 1 [HEAD=1 EXPECT>=1 @fedc2c2 GUARD MUTATION: deleting the 9.9.3 sentences of the Notes bullet makes it print 0]. This is an invariant: the exception stays as history
    - `awk '/^## Key Decisions/,/^## Evolution/' .planning/PROJECT.md | grep -c 'LatestMinorVersion'` prints at least 2 [HEAD=1 EXPECT>=2], and `awk '/^## Key Decisions/,/^## Evolution/' .planning/PROJECT.md | grep -c '^|'` prints 43 [HEAD=42 EXPECT==43]
    - `git diff --quiet fedc2c2 -- renovate.json5 qodana.yaml`, run on its own, exits 0 [HEAD=0 EXPECT==0 GUARD MUTATION: any edit makes it exit 1]
    - `checkAdrs`, `checkToolingInventory`, the architecture suite, `spotlessCheck`, Vale (no errors), typos, `editorconfig-checker` and `reuse lint` pass on the committed content
  </acceptance_criteria>
  <done>A reader of ADR-0018, `docs/tooling.md` or the PROJECT.md Key Decisions learns that Renovate alone keeps the Gradle wrapper current, why `LatestMinorVersion` is off in the profile and not excluded in `qodana.yaml`, and that the 9.9.3 exception is history, not a standing need. Every check of the changed documents passes, and one commit holds the record, not pushed.</done>
</task>

<task type="auto">
  <name>Task 3: Prove the gate on the committed HEAD (Qodana 0, the effective profile, every CI lint step) and write the SUMMARY</name>
  <files>.planning/quick/261202-edw-leave-gradle-version-freshness-to-renova/261202-edw-SUMMARY.md</files>
  <precondition>Tasks 1 and 2 are committed, the working tree has no uncommitted change outside the SUMMARY, the Docker engine (colima) is running, and the network reaches services.gradle.org and the Qodana image registry.</precondition>
  <action>
1. The baseline. Before any Qodana run, write the enabled tool classes of the planning-time baseline to a list file
   outside the repository (the session scratchpad or a `mktemp` path). Source:
   `$HOME/.cache/axon5-dcb-courses/qodana-x4k/results/log/effective.profile.xml`. Extract with
   `grep -o '<inspection_tool class="[^"]*" enabled="true"' <file> | sed 's/.*class="//;s/".*//' | sort -u`, and expect
   1134 lines that include `LatestMinorVersion`. If that file no longer exists, record this, and use the planning-time
   facts of the objective (1134 classes, the 15 Gradle inspections) as the baseline.
2. Qodana, per verify-touched-modules sections 3 and 4. Task 2's commit is the last commit that changes files.
   - Set `QODANA_WORK_DIR="$HOME/.cache/axon5-dcb-courses/qodana-edw"`. Quick task 261202-dsd may run Qodana at the
     same time, and colima shares only `$HOME`. The first run in a fresh work directory downloads the Gradle home and
     can take about half an hour.
   - Run `scripts/qodana.sh` with no argument. It analyses the committed HEAD. Use the shell tool's `run_in_background`
     and take its completion notice as the wait, or a log that ends with `exit $?`. Never poll with a pattern that
     matches its own command line.
   - Exit 0 with "0 problem detected" is required.
   - Exit 255 means findings: fix each at its cause in a new commit, rerun that commit's section 2 checks (Task 1's
     gates for Kotlin or build-logic changes, Task 2's for documents), and run Qodana again.
   - Any other exit means no analysis ran: report `blocked` with the output.
   - Never add a suppression, baseline or exclusion, and never change the Qodana configuration beyond Task 1.
3. The effective profile. From `$QODANA_WORK_DIR/results/log/effective.profile.xml` of that run, extract the enabled
   classes the same way as the baseline.
   - The baseline list minus the new list (`comm -23`) must print exactly `LatestMinorVersion`.
   - The new list minus the baseline list (`comm -13`) must print nothing.
   - The new list has 1133 lines.
   - Each of the 14 Gradle inspections named in the objective is still enabled.
   - `grep 'class="LatestMinorVersion"' <new file> | grep -c 'enabled="true"'` prints 0.
   - Also confirm that `idea.log` names the `courses` profile and loads the Axon Framework plugin, as ADR-0018's
     confirmation does.
4. Renovate still tracks the wrapper. Run
   `LOG_LEVEL=debug LOG_FORMAT=json mise x -- renovate --platform=local --dry-run=lookup --enabled-managers=gradle-wrapper`,
   with its output in a log outside the repository. Filter it with
   `jq -r 'select(.msg=="packageFiles with updates") | .config["gradle-wrapper"][0].deps[0] | "\(.currentValue) \(.updates|length)"'`.
   - The line must start with `9.9.3 `. Record the update count, which is 0 or 1 depending on whether a newer Gradle
     exists.
   - If the lookup cannot run (network), record the error in the SUMMARY and continue. The ADR cites the 2026-12-01
     lookup as its evidence.
5. Every step of the CI `lint` job, locally, on the committed HEAD (`.github/workflows/ci.yml`, job `lint`). Use the
   same commands, through `mise x --`:
   - `actionlint`;
   - `zizmor --no-progress .github/workflows .github/actions`;
   - shellcheck over `git ls-files -z '*.sh'`;
   - `editorconfig-checker`;
   - `reuse lint`;
   - typos over `git ls-files -z` with `--isolated --config _typos.toml --force-exclude`;
   - Vale over `git ls-files -z -- '*.md'` with `--no-global --config .vale.ini`;
   - the renormalisation check on a copy of the index (`git add --renormalize .` then `git diff --cached --exit-code --stat`, both under `GIT_INDEX_FILE` pointing at the copy);
   - `renovate-config-validator --strict renovate.json5`;
   - `docker compose config --quiet`;
   - every shell test from `git ls-files -z -- 'scripts/test-*.sh' 'scripts/*/test-*.sh'`, each with `bash`.

   Also run the `upstream-records` job's `scripts/upstream/changed-dependencies.sh fedc2c2 HEAD`. It must report that
   no dependency version changed. If the sandbox refuses a pipeline that starts with a git command, run each git
   command on its own (CLAUDE.md, Agent Git Workflow), feed its file list to the tool in an accepted form, and record
   the form used.
6. Scope. `git diff --name-only fedc2c2..HEAD` must list exactly the eight files in `files_modified`, plus this quick
   task's planning files under `.planning/quick/261202-edw-leave-gradle-version-freshness-to-renova/` and
   `.planning/STATE.md` if the orchestrator committed them. No `git push` may have run.
7. Write `261202-edw-SUMMARY.md` in this quick task's directory from the summary template. Set `status: complete` only
   if every required check passed, otherwise `blocked` with the failing command. Do not commit it, because the
   orchestrator commits the docs. It contains:
   - the Verification list of skill section 7: every command of Tasks 1 to 3 verbatim, its result and the commit it ran
     on. For Qodana, give the exit status, the problem count, the HEAD it printed and the work directory;
   - the RED evidence of Task 1;
   - the effective-profile comparison: the baseline source, the two `comm` outputs, the line counts and the 14 Gradle
     inspections;
   - the Renovate lookup line;
   - the governed files this branch changes (`.qodana/profiles/courses.xml`,
     `build-logic/src/main/kotlin/courses.governance.gradle.kts`,
     `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/QodanaProfileCheck.kt`,
     `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/QodanaProfileRules.kt`). The merge
     hook asks the author about these, and the pull request needs the `governance-approved` label;
   - the files deliberately left unchanged (`qodana.yaml`, `renovate.json5`, `checkStaleSuppressions`) with the reason.
  </action>
  <verify>
    <automated>QODANA_WORK_DIR="$HOME/.cache/axon5-dcb-courses/qodana-edw" scripts/qodana.sh && ! grep -q 'class="LatestMinorVersion" enabled="true"' "$HOME/.cache/axon5-dcb-courses/qodana-edw/results/log/effective.profile.xml" && grep -q 'class="ConfigurationAvoidance" enabled="true"' "$HOME/.cache/axon5-dcb-courses/qodana-edw/results/log/effective.profile.xml" && test -f .planning/quick/261202-edw-leave-gradle-version-freshness-to-renova/261202-edw-SUMMARY.md</automated>
  </verify>
  <acceptance_criteria>
    - `scripts/qodana.sh` exits 0 with 0 problems on the final committed HEAD [HEAD=0 EXPECT==0 @fedc2c2 GUARD MUTATION: switching `LatestMinorVersion` back on while a Gradle newer than the wrapper exists makes it report 1 problem and exit 255]. This is an invariant: at `fedc2c2` it holds only while no Gradle newer than 9.9.3 exists, and after the change it holds whatever Gradle releases appear. The effective-profile gates below are the ones that discriminate
    - In the run's effective profile, no `LatestMinorVersion` element is enabled [HEAD=1 EXPECT==0], the unique enabled classes number 1133 [HEAD=1134 EXPECT==1133], and `comm -23` against the baseline prints exactly `LatestMinorVersion` while `comm -13` prints nothing
    - All 14 Gradle inspections named in the objective are still enabled [HEAD=14 EXPECT==14 @fedc2c2 GUARD MUTATION: switching any of them off in the profile drops the count to 13 and fails `checkQodanaProfile`]. This is an invariant: only `LatestMinorVersion` leaves the gate
    - Every CI `lint` step and `scripts/upstream/changed-dependencies.sh fedc2c2 HEAD` pass. The scope check lists only the planned files, and nothing was pushed
    - The SUMMARY exists and carries the Verification list, the RED evidence, the effective-profile comparison, the Renovate line, the governed-file list and the unchanged-file reasons, and its `status` matches the results
  </acceptance_criteria>
  <done>The required Qodana gate reports 0 problems on the committed HEAD. Its effective profile lost exactly `LatestMinorVersion` and kept every other Gradle and dependency inspection. Every CI lint step passes locally, and the SUMMARY gives the evidence the orchestrator and the author need for the merge and the pull request.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| committed Qodana profile and policy → required `qodana` gate | The profile decides which inspections the required gate runs. A broader switch-off would hide real findings while the gate stays green |
| agent worktree → main checkout and `main` | Governed files (`.qodana/**`, the `checkQodanaProfile` policy and rules under `build-logic/`) change in an agent worktree. They reach the main checkout only through the ADR-0015 merge hook, and `main` only through a reviewed pull request with the `governance-approved` label |
| Gradle releases → developer machines and CI | With the inspection off, Renovate's cooldown and a manual merge are the only route by which a new Gradle reaches the build |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-edw-01 | Tampering | `.qodana/profiles/courses.xml` and the `checkQodanaProfile` policy | high | mitigate | The policy names `LatestMinorVersion` as the only switched-off tool. The existing `UnusedSymbol` fixture proves that a second switched-off tool fails `check`, and the three new fixtures prove that the one exception cannot drift. In Task 3 the effective profile must differ from the baseline by exactly that class (`comm` both ways), and `qodana.yaml` stays byte-identical |
| T-edw-02 | Repudiation | An undocumented gate change, a hidden finding | medium | mitigate | Task 2 records the decision, the options and the revisit criteria in the ADR-0018 amendment (with its date), in the `docs/tooling.md` Qodana section and Notes, and in a PROJECT.md Key Decisions row. The commit bodies name the author decision of 2026-12-02 |
| T-edw-03 | Elevation of privilege | Governed paths changed by an agent | medium | mitigate | Edits are made with the file tools in the isolated agent worktree. The merge hook asks the author and lists the governed files. The pull request needs `governance-approved`, and the SUMMARY lists the four governed files |
| T-edw-04 | Denial of service | The wrapper falls behind a Gradle fix | low | accept | Renovate's `gradle-wrapper` manager still proposes every release after seven days (the Task 3 lookup shows it tracks 9.9.3), and the author can adopt a security release early as an exception. The ADR records this residual |
| T-edw-05 | Information disclosure | Local Renovate dry-run | low | accept | `--platform=local --dry-run=lookup` uses no token, reads the checkout and the Gradle services, and writes its log outside the repository. Its scope is the `gradle-wrapper` manager |
| T-edw-SC | Tampering | npm/pip/cargo installs | high | mitigate | No package-manager install is in scope, so the package-legitimacy gate has nothing to check. The tools run through mise come from the existing `mise.lock`, and the Qodana image stays pinned by digest in the unchanged `qodana.yaml` |
</threat_model>

<verification>
- Task 1. The RED run names `LatestMinorVersion` as not allowed. After GREEN, `checkQodanaProfile`,
  `:build-logic:check` (33 Qodana-profile functional tests), the regression-gate build, `spotlessCheck` and
  `editorconfig-checker` pass. The profile holds exactly one switched-off element, and `qodana.yaml` and
  `renovate.json5` are unchanged.
- Task 2. `checkAdrs`, `checkToolingInventory`, the architecture suite, `spotlessCheck`, Vale, typos,
  `editorconfig-checker` and `reuse lint` pass. The amendment, the dated front matter and the new Key Decisions row
  exist, and no text predicts that later Gradle releases fail the gate.
- Task 3. `scripts/qodana.sh` exits 0 with 0 problems on the committed HEAD. Its effective profile differs from the
  baseline by exactly `LatestMinorVersion`, and every CI lint step passes locally.
</verification>

<success_criteria>
- The branch carries two new commits on top of the plan commit:
  - `ci(qodana): switch off LatestMinorVersion and leave Gradle version freshness to Renovate`;
  - `docs: record that Renovate alone keeps the Gradle wrapper current`.
  Nothing is pushed.
- The required Qodana gate stays at 0 problems whatever Gradle releases appear. It still runs every other Gradle and
  dependency inspection, and the guard allows exactly this one switched-off inspection.
- The policy is recorded in ADR-0018, `docs/tooling.md` and `.planning/PROJECT.md`. The 9.9.3 exception remains as
  history, and the SUMMARY carries the full Verification list and the governed-file list.
</success_criteria>

<output>
Create `.planning/quick/261202-edw-leave-gradle-version-freshness-to-renova/261202-edw-SUMMARY.md` when done (not committed by the executor; the orchestrator commits the docs)
</output>

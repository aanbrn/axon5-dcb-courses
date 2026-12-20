---
title: Decisions on the one-time ADR-0029 audit
date: 2026-12-20
context: triage of the one-time ADR-0029 audit through /gsd-explore
---

# Decisions on the one-time ADR-0029 audit

## Why

The one-time audit of ADR-0029 (amendments of 2026-12-19 and 2026-12-20 under Found violations) read every artifact of
the repository against the four questions of its Confirmation: one purpose, one owner per rule, one-way links, a name
that states the purpose. It found twenty defects and 101 todos. The twenty defects were fixed by quick task 261220-b9r
(pull request 224). The author triaged the todos on 2026-12-20. This note records the decisions, the research behind
the one changed recommendation, and the todos filed in `.planning/todos/pending/`.

## Decisions of the author

The author accepted every recommendation of the audit except the Kotlin lexer, which was changed after research.

1. **orchestrate-gsd.** Split out three skills: shipping a pull request, CI triage, and changes to GitHub and outside
   services. The dependants already use the three parts separately; `orchestrate-gsd` keeps only the GSD refinements.
2. **reconcile-knowledge.** The steps of adding a project skill move to a new skill `add-project-skill`, because they
   are a procedure, and ADR-0048 puts procedures in skills.
3. **verify-touched-modules.** Rename to `verify-before-commit`, because the skill verifies any change before a commit,
   not only the touched modules.
4. **complete-hand-made-pull-request.** Rename to `handle-outside-pull-request`, the skill's own title.
5. **codebase-map-citations.** Rename to `write-codebase-map`, because citing is one of its three rules and writing a
   map document is its purpose.
6. **Waiting rule.** `.claude/CLAUDE.md` owns it ("wait with the tool's blocking command; else a loop with an upper
   bound") and the skill cites it, because waiting applies to every session and not only to gates.
7. **Lint before push.** The procedure lives only in the verification skill; CLAUDE.md keeps a one-line trigger that
   cites it, as the frequency rule of ADR-0032 allows.
8. **docs/tooling.md.** First trim it to one page of tool reference and person how-tos; split it into Getting started,
   Tool reference and Reviews only if kinds still mix after the trim.
9. **:architecture-rules.** Split into `:backend-rules` (the rules) and `:catalogues` (the generator), because the
   module has a backend scope and a second purpose that its name states neither of.
10. **courses.kotlin-library.** Rename to `courses.kotlin-jvm`, which states the target; applications and tools apply
    it too.
11. **Governed-paths grammar.** One implementation, the shell one; the Gradle check runs it, so twin tests no longer
    keep two parsers equal.
12. **Kotlin lexer (changed).** Replace both hand-written lexers and both regex `@Suppress` parsers with the Kotlin
    compiler front end at the catalog `kotlin` version: PSI for suppressions, `KotlinLexer` tokens for the masked view,
    and in build-logic an isolated Gradle worker, probed first, with a shared included build on `KotlinLexer` as the
    fallback. The audit had recommended a parity guard; the research below showed that both copies are blind to two
    annotation forms and that the compiler front end is already on the classpath of `:code-rules`.
13. **ADR-0004 and ADR-0018.** Split by reason to change: ADR-0004 into agent wiring, gates and review tooling;
    ADR-0018's pinned Claude Code settings schema into its own record.
14. **Renovate rebase rule.** An amendment of ADR-0046, next to the other Renovate rules, because no ADR owned it.
15. **Install steps.** `docs/tooling.md` owns them and the README links, because the tooling page is the reference for
    tools.
16. **subscribe and unsubscribe.** Rename to the full command noun: packages `slice.subscribestudent` and
    `slice.unsubscribestudent`, `SubscribeStudentResult` and `UnsubscribeStudentResult`, and `SubscriptionId` becomes
    `SubscriptionKey` (`EnrolmentKey` already follows the rule). The project is a teaching reference, so its names
    follow one rule.
17. **check-pr.sh.** Move the branch-name rule into its own script, because the two rules of the file are unrelated.
18. **Spike sources.** Keep `.planning/spikes/` and drop the skill's `sources/` copy, after checking that no GSD
    workflow regenerates `sources/`.
19. **apply-github-settings.sh.** Rename to `github-settings.sh`, because the script also checks and reports, not
    only applies.

## The Kotlin lexer research

Read-only research of 2026-12-20 against `main` at `ffd6b174`, with probes on `kotlin-compiler-embeddable` 2.5.0 (the
catalog `kotlin` key; detekt at the `detekt` key, 2.0.0-alpha.8; Konsist 1.0.0-beta.1). Findings from primary sources:

- **Konsist cannot do the job.** Its API has declarations only: no expression, statement or comment model, positions
  only as a "path:line:column" string with no offsets, and its parser knows `.kt` only. So annotated expressions, call
  shapes, `//` comments, exact literal offsets and `.kts` are out of reach. [admit: `javap` and the listing of the
  `api/declaration` package of the konsist-1.0.0-beta.1 jar; bytecode strings of `KotlinFileParser`]
- **The compiler front end is already there for the rule modules.** `:code-rules` and `:architecture-rules` get
  `kotlin-compiler-embeddable` through Konsist, aligned to 2.5.0 by the kotlin BOM of `:platform`; build-logic does not
  have it, since KGP brings only `kotlin-compiler-runner` and `kotlin-build-tools-api`. [admit: `./gradlew
  :code-rules:dependencies`, `:architecture-rules:dependencies` and `-p build-logic dependencies`, runtime classpaths]
- **`KotlinLexer` alone reproduces the masked view.** With no environment and no opt-in it masked comments, nested
  comments, string and character content and `$$"..."` templates, kept template code, and handled a backticked name
  with an apostrophe, token for token as the `KotlinCodeView` contract says. [admit: probe output]
- **PSI finds every suppression form, and the regex parsers miss two.** `KtAnnotationEntry` found `@file:Suppress`,
  local declarations, annotated expressions (also in `.kts`), `@param:` targets, type annotations and
  `@kotlin.Suppress(names = [...])`, with exact offsets and nothing inside comments or strings. The array forms
  `@[Suppress("X")]` and `@file:[Suppress("X")]` were found by PSI and missed by the shared regex, so the four
  suppression checks are blind to them. PSI set-up needs three opt-ins in 2.5.0 (`CoreEnvironmentDeprecation`,
  `CompilerConfiguration.Internals`, `ExperimentalCompilerApi`). [admit: probe output, a perl run of the exact regex,
  and the compiler errors and stack trace of the probe]
- **detekt reports no stale suppression, and its matching differs from ours.** detekt-core alpha.8 has no unused
  suppression report and drops suppressed findings before any extension sees them, so the variant approach of ADR-0035
  stays. Its `Suppressions.kt` honours a bare rule-set id such as `@Suppress("style")`, which
  `DetektRuleCatalogue.honours()` and its architecture-test twin do not, so such a stale suppression is never checked.
  [admit: class listing of the alpha.8 jars; `dev/detekt/core/Analyzer.kt:62-86` and
  `dev/detekt/core/suppressors/Suppressions.kt` of detekt-core-2.0.0-alpha.8-sources.jar]
- **The Kotlin compiler reports no redundant suppression.** With `-Werror`, an unused `@Suppress("UNCHECKED_CAST")`
  and a local `@Suppress("DEPRECATION")` compiled with exit 0, while a real unchecked cast failed; no `-X` flag reports
  redundancy. So the compiler-suppression ban stays. [admit: probe output, matching quick task 261127-va6]

Open for the first step of the todo: whether `compileOnly` on the compiler coexists with the `kotlin-dsl` compile
classpath of build-logic, and what the isolated worker costs per module.

## The todos

One todo per audit item, 100 in all; the audit item on the entity ID resolver test was not filed, because quick task
261220-b9r already stated its tag exemption in the KDoc of `RuleTagArchitectureTest`, one of its two fixes.

**Skills and agent configuration**

- Rename the verify-touched-modules skill to verify-before-commit
- Make the pre-commit verification skill the one owner of its rules
- Make .claude/CLAUDE.md the one owner of the waiting rule
- Split shipping, CI triage and outside changes out of orchestrate-gsd
- Move the steps of adding a project skill into add-project-skill
- Rename the complete-hand-made-pull-request skill to handle-outside-pull-request
- Drop the back-mention and stale CLI stamps from independent-reviews
- Make .planning/config.json the one owner of the Codex model settings
- Drop the copied spike sources from the spike-findings skill
- Rename the codebase-map-citations skill to write-codebase-map
- Limit the triage sentence of writing-for-readers to the reader pass
- Drop the routing line and restated decisions from .claude/CLAUDE.md
- Make .gitignore the one list of tracked project skills
- Stop restating the scope of each admitted skill in ADR-0043

**ADRs**

- Split ADR-0004 into agent wiring, gates and review tooling
- Split the tag and entity workarounds out of ADR-0007
- Move the two amendments of ADR-0010 to their owners
- Rename the file of ADR-0011 to its title
- Split ADR-0018 by decision, the settings schema into its own record
- Retitle or split ADR-0033 to the scope it decides
- Split the pull request review out of ADR-0045 or rename its file
- Leave the merge-time check list of ADR-0046 to update-dependencies
- Make ADR-0046 the one owner of the seven-day cooldown

**Documents for people and planning documents**

- Trim docs/tooling.md to tool reference and person how-tos
- Make an ADR-0046 amendment the owner of the Renovate rebase rule
- Make ADR-0029 Confirmation the only text of the review trigger
- Give the shell-test isolation rule one owner and a named step
- Make docs/tooling.md the one owner of the install-and-build steps
- Make .github/CONTRIBUTING.md cite owners instead of restating them
- Drop the link back to the README from .github/SECURITY.md
- Rename docs/quick-start.md to docs/local-runtime.md
- Rename docs/performance.md to docs/build-performance.md
- Link the generated catalogues from the Event Model pages
- Reduce the Key Decision rows of .planning/PROJECT.md to decision and ADR
- Name catalog keys and pin files instead of versions in map documents
- Make ADR-0035 the cited owner of the suppression rule

**Scripts, CI and repository configuration**

- Give the latin-script lint step one owner for its allowlist rules
- Write the CLAUDE.md section map and marker grammar in one sourced file
- Reduce scripts/lint.sh to a launcher of separate check scripts
- Split hook-common.sh into a hook protocol and the governed-path part
- Make the shell governed-paths grammar the only implementation
- Cite ADR-0041 in governance/governed-paths.txt and drop its consumer list
- Give the list of mise config locations one owner
- Reduce scripts/doctor.sh to environment checks without internal copies
- Make checkUpstreamRecords the one owner of the upstream marker rule
- Share GSD installation facts and the main-checkout root in one helper
- Move the settings-schema pin check out of scripts/qodana.sh
- Move the branch-name rule out of check-pr.sh into its own script
- Rename apply-github-settings.sh to github-settings.sh with one usage and section list
- Move the shell lexer out of ask-governed-merge.sh
- Wrap the worktree discovery of ask-governed-edit.sh in a function
- Rename scripts/adr/shape-check.sh to check-coming-from-aggregates.sh
- Share one poll helper between the two CI wait scripts
- Move the mise and Gradle cache setup of ci.yml into composite actions
- Make maxLineWidth the one owner of the line width
- Give the typos and Vale invocations and the format glob one owner
- Write the formatting-tools package list of renovate.json5 once
- Drop the pointer to docs/tooling.md from the Qodana profile
- Drop the page and skill pointers from the Kotlin backend skills pin
- Drop the skill pointer from the Claude Code settings schema pin
- Make update-dependencies the one owner of the Axon plugin checksum steps
- Derive the Qodana module directories from the settings project list

**Build**

- Split the build-logic packages by concern
- Replace the hand-written Kotlin lexers with the Kotlin compiler front end
- Split courses.root into one convention plugin per concern
- Rename courses.kotlin-library to courses.kotlin-jvm and move its gates out
- Give the excluded-directory list of the build one owner
- Reduce CoverageTiers.kt to the coverage policy
- Move parseSecurely into a shared secure-XML helper
- Share one numbered-record rule set between ADR and upstream checks
- Make PrTemplateCheck read headings through MarkdownOutline
- Share one helper file for build-logic task reports and file reads
- Make LicencePolicy the one reader of the licence policy
- Share one major-version rule and one binary-version probe in build-logic
- Share one manifest type between the stale-suppression tasks
- Guard the container-image property contract between build-logic and test-support
- Make DiagramVariant own its file-name form in its own file
- Guard the detekt wiring that build-logic/build.gradle.kts copies
- Declare one repositoryRoot extension for the convention plugins
- Rename checkClaudeAskRules and cut hook behaviour from GovernanceHooks KDoc
- Write the test source globs of config/detekt/detekt.yml once

**Program code**

- Give the DCB conflict test of a failure one owner
- Move AttemptCounter out of DecisionCaptureEngine.kt and type the failed outcome
- Move ConflictRetryExecutor into the command.retry package
- Share the capture decoration order with AppendBarrier as a constant
- Register the decision recorder through one function
- Make FullJitterRetryPolicy the one owner of the back-off validity rule
- Rename retry/ConflictRetry.kt after its main declaration
- Split the idempotency tag out of KotlinTagResolver
- Move STATE_CHANGING_COMMANDS into its own file
- Share one validity rule between CourseName and StudentName
- Rename the subscribe and unsubscribe results after their commands
- Rename the subscribe and unsubscribe slice packages after their commands
- Rename SubscriptionId to SubscriptionKey
- Make ArchitectureScopes the owner of the backend suites and relative paths
- Give each shared piece of the catalogue package one owner
- Move the backticked-production-function rule to :code-rules
- Split :architecture-rules into :backend-rules and :catalogues
- Rename Doctor.kt to TestcontainersProbe.kt
- Specify in one test class that a rejection code reaches the record

## Order

Run "Make .gitignore the one list of tracked project skills" before the skill renames and splits, "Write the CLAUDE.md
section map and marker grammar in one sourced file" before the lint and hook splits, "Split the build-logic packages
by concern" before the other build-logic todos, and "Remove the workarounds of UP-0018, UP-0021 and UP-0026" before
the retry todos, since it may change the retry types.

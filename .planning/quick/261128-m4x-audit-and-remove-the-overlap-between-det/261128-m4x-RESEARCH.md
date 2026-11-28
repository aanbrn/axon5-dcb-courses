# Quick Task 261128-m4x: detekt / Qodana overlap audit - Research

**Researched:** 2026-11-28
**Domain:** Kotlin static-analysis gate ownership (detekt 2.0.0-alpha.6 vs Qodana JVM Community 2026.3 / IntelliJ IDEA inspections)
**Confidence:** HIGH for every overlap verdict (each is backed by a probe run through both tools); MEDIUM for two rows marked in the Assumptions Log

<user_constraints>
## User Constraints (from the task statement; no CONTEXT.md exists for a quick task)

### Locked Decisions
- Audit every active detekt rule (detekt 2.0.0-alpha.6 defaults with `buildUponDefaultConfig` plus `config/detekt/detekt.yml`) against the inspections the committed Qodana profile runs (`.qodana/profiles/courses.xml` on the IDE Default profile, `qodana.yaml`, Qodana for JVM Community 2026.3, Kotlin plugin). Verify against inspection descriptions and probes, not name similarity.
- List exact duplicates, partial overlaps, detekt-only and Qodana-only coverage.
- De-duplicate so that every defect class is caught by exactly one gate, preferring detekt (Gradle task in every build, no Docker) unless Qodana is clearly stricter. KDoc, complexity and exception rules stay in detekt.
- Changes go to `config/detekt/detekt.yml` and/or the Qodana profile/config with a reason per decision; ADR-0018 (or the relevant ADR) gets an amendment with the decision and the overlap table; `docs/tooling.md` is updated.
- Every gate stays green (Qodana 0 problems, detekt, `checkStaleSuppressions`, `architectureTest`) with no new suppressions.
- If the audit shows no duplication worth removing, record that finding instead of changing configs.
- Removing a duplicate from one tool must not weaken coverage of build scripts or source sets the other tool does not analyse; suppression ids in code tie to the tool that owns the rule.

### Claude's Discretion
- Which tool owns each duplicated defect class, and the mechanism (detekt `active: false`, Qodana `exclude`, profile edit).

### Deferred Ideas (OUT OF SCOPE)
- None stated. (Out of scope by the task text: changing the Kotlin compiler flags, ktfmt, or the Qodana image.)
</user_constraints>

## Project Constraints (from CLAUDE.md)

- All repository artifacts in English; ktfmt (Spotless) formatting; no new suppressions (D-27); "highest professional class" docs.
- Decision precedence: `.planning/PROJECT.md` and `REQUIREMENTS.md` beat the generated stack section (buildpacks, ktfmt, TypeID, no kapt).
- Governed paths (hook asks the author before an Edit/Write in the main checkout, and the merge hook asks again): `config/detekt/**`, `qodana.yaml`, `.qodana/**`, `scripts/qodana.sh`, `build-logic/src/main/kotlin/courses.governance.gradle.kts`, `build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts`, `docs/adr/**` (via `checkAdrs`) [VERIFIED: `governance/governed-paths.txt` lines 194-195, 202, 255-263; `.claude/settings.json` ask list]. Use the file tools, not shell writes; when the author declines a prompt, stop and report.
- Executors run isolated (`isolation: "worktree"`); one branch per phase, squash merges; plain single git commands in a worktree.
- Gates the executor must keep green are those of ADR-0010: `./gradlew build checkDependencyLicences checkStaleSuppressions -x integrationTest -x :build-logic:functionalTest -x :koverVerify -x :checkCoverageTiers`, `./gradlew :build-logic:functionalTest`, and `scripts/qodana.sh` [VERIFIED: `docs/adr/0010-...md:57-60`, `.github/workflows/ci.yml:98,234`].

## Summary

The audit shows substantial duplication, so the configs should change. Of the 125 active detekt rules (6 comments, 7 complexity, 4 coroutines, 15 empty-blocks, 11 exceptions, 13 naming, 4 performance, 21 potential-bugs, 44 style), **42 have a Qodana inspection that reports the same defect** (22 at equal strictness or with detekt as the superset, 20 where Qodana's inspection is a superset or covers source sets detekt excludes). 11 more overlap only partially and cannot be separated at rule granularity. The other 72 are detekt-only; Qodana runs 393 inspections (238 Kotlin) of which the great majority are Qodana-only.

Recommended split, validated end to end on a probe corpus with the changed configs (every deduplicated defect class was then reported by exactly one gate):
- **Qodana owns 20 classes** (detekt rules set to `active: false`): the six control-flow empty-body rules, `InvalidRange`, `SleepInsteadOfDelay`, `OptionalAbstractKeyword`, `SafeCast`, `UseIsNullOrEmpty`, the `UnusedPrivate*` trio plus `UnusedParameter`, and the naming rules `ConstructorParameterNaming`, `EnumNaming`, `FunctionNaming`, `FunctionParameterNaming`, `VariableNaming`. In each, Qodana is strictly stricter or wider (details below).
- **detekt owns 22 classes**; the 22 Qodana inspections that duplicate them are switched off with `qodana.yaml` `exclude` entries scoped to the source directories detekt analyses, so module `build.gradle.kts`, `settings.gradle.kts`, `scripts/**/*.kts` and `build-logic/*.gradle.kts` keep full Qodana coverage.
- 11 partial overlaps stay on both gates and are recorded in the ADR table.

Two costs the planner must carry: (1) moving the `unused` family to Qodana removes the Gradle-level fast feedback for unused private members, and it breaks one existing fixture, `StaleSuppressionCheckFunctionalTest > every form of a needed detekt id passes ...` (failed in the probe run: `Forms.kt:36: @Suppress("unused") suppresses nothing`), which must be re-pointed at `UnusedVariable`; (2) the Qodana exclusion list is not policed by `checkQodanaProfile`, which only parses the XML profile.

**Primary recommendation:** apply the change set in "Recommended change set"; keep ADR-0018 as the home of the amendment (it already carries the 2026-11-28 detekt suppression amendment) and re-run the three gate commands.

## Evidence and method

Scratch copies of `git archive HEAD` (796da75) lived under `~/.cache/axon5-dcb-courses/m4x-probe` and were deleted; the repository was not touched (`git status` clean at the end). Retained evidence (scripts, parsed results, SARIF, logs, run configs): `~/.cache/axon5-dcb-courses/m4x-evidence/` (`scripts/probes.py` is the probe corpus, `scripts/gen.py` writes it, `results/*.sarif.json` and `results/detekt5-main.xml` are the raw reports, `configs/qodana.run5.yaml` and `configs/detekt.run5.yml` are the validated change set).

- **Active detekt set:** default-detekt-config.yml from the `detekt-core` 2.0.0-alpha.6 jar merged with `config/detekt/detekt.yml`: 227 rules in the catalogue, 119 active by default, plus the six comment rules the repository activates = 125 [VERIFIED: `configs/default-detekt-config.yml`, `results/active.tsv`].
- **Qodana baseline:** `scripts/qodana.sh <copy of HEAD>` reported "Analysis results: 0 problem detected" in about 2.5 minutes; 393 inspections performed, 238 of them Kotlin [VERIFIED: `results/qodana-baseline.log`, `results/baseline/qodana_inspections_summary.csv`]. The pre-existing results under `~/.cache/.../qodana/results` were NOT a clean baseline (84 problems from an earlier experiment), so they were not used.
- **Probes:** 160 one-file-per-case Kotlin files (one detekt rule per file, plus strictness variants with one construct per line) in `:contracts-kernel` main, run through `:contracts-kernel:detektMain` and `scripts/qodana.sh` (5 runs). Every detekt rule except `KDocReferencesNonPublicProperty` was reproduced (positive control). Inspection descriptions came from the `inspectionDescriptions/*.html` of the Kotlin and Java plugins inside the pinned image.
- **Counting rule:** Qodana counts notes too (`failThreshold: 0`); `Annotator` (with `runVisitors`) additionally emits a "X is never used" note beside every `UnusedSymbol` finding, an existing intra-Qodana duplicate that this task does not touch [VERIFIED: `results/qodana-probe2.sarif.json`].

## Overlap table

Verdicts: **EXACT** same defect on all probed forms; **D>Q** detekt reports forms Qodana does not; **Q>D** Qodana reports forms detekt does not (or wider source sets); **PART** overlap on some forms only. "Owner" is the gate after the change.

### Duplicates deduplicated (42)

| detekt rule | Qodana inspection | Verdict and probe evidence | Owner after | Reason |
|-------------|-------------------|----------------------------|-------------|--------|
| EmptyClassBlock | RemoveEmptyClassBody | D>Q: detekt also flags `enum class E { ; }`; Qodana does not | detekt | Single-purpose Qodana twin, detekt stricter |
| EmptyDefaultConstructor | RemoveEmptyPrimaryConstructor | EXACT (lines `class A()`, `class B constructor()` both; `private constructor()` neither) | detekt | Equal; detekt preferred |
| EmptyInitBlock | RedundantEmptyInitializerBlock | EXACT | detekt | Equal |
| EmptySecondaryConstructor | RemoveEmptySecondaryConstructorBody | EXACT | detekt | Equal |
| ReturnFromFinally | ReturnFromFinallyBlock | EXACT | detekt | Exception rules stay in detekt |
| ClassNaming | ClassName | EXACT (`lowerClass`, `Bad_Class`) | detekt | Equal |
| InvalidPackageDeclaration | PackageDirectoryMismatch | EXACT | detekt | Equal |
| ObjectPropertyNaming | ObjectPropertyName | EXACT (`_bad`) | detekt | Equal; top-level stays covered by detekt `TopLevelPropertyNaming` |
| AvoidReferentialEquality | StringReferentialEquality | EXACT (default forbidden type is `kotlin.String` only; `Any === Any` neither) | detekt | Equal |
| EqualsWithHashCodeExist | EqualsOrHashCode | EXACT both directions | detekt | Equal |
| HasPlatformType | HasPlatformType | EXACT (public property flagged, internal and private functions not, by both) | detekt | Equal |
| UnreachableCode | KotlinUnreachableCode | EXACT (after `throw`, after `while (true)`, after `break`) | detekt | Equal |
| WrongEqualsTypeParameter | KotlinCovariantEquals | EXACT | detekt | Equal |
| MayBeConstant | MayBeConstant | EXACT (3 of 3 companion forms) | detekt | Equal |
| ModifierOrder | SortModifiers | EXACT (`lateinit private`, `override final`); ktfmt does NOT sort modifiers (spotlessKotlinApply left `lateinit private var` unchanged) | detekt | Equal; no third gate covers it |
| ObjectLiteralToLambda | ObjectLiteralToLambda | EXACT (Runnable, Comparator) | detekt | Equal |
| ProtectedMemberInFinalClass | ProtectedInFinal | EXACT | detekt | Equal |
| UnusedVariable | UnusedVariable | EXACT except Qodana also flags `val ignored`, which detekt exempts via `allowedNames: ignored\|_` (noise, not strictness) | detekt | Keeps the `ignored` convention; also keeps the `unused` alias alive for the suppression gate |
| UselessCallOnNotNull | UselessCallOnNotNull | D>Q: detekt also flags `listOfNotNull(1)`; Qodana adds `filterNotNull` under a different inspection (`UselessCallOnCollection`, stays) | detekt | detekt superset on this rule |
| UseArrayLiteralsInAnnotations | ReplaceArrayOfWithLiteral | EXACT | detekt | Equal |
| VarCouldBeVal | CanBeVal | D>Q: detekt also flags `private var` class properties; Qodana only locals | detekt | detekt stricter |
| RedundantSuspendModifier | RedundantSuspendModifier | EXACT | detekt | Equal |
| EmptyIfBlock, EmptyElseBlock, EmptyWhileBlock, EmptyForBlock, EmptyDoWhileBlock, EmptyWhenBlock | ControlFlowWithEmptyBody | Q>D: one Qodana inspection covers all six; it also flags `while (x) ;` and `for (...) ;`, which detekt misses (detekt hit only `if (x) ;`, the `{ }` forms and do-while) | Qodana | Qodana is a superset and also covers build scripts |
| InvalidRange | EmptyRange | Q>D: Qodana also flags `5.rangeTo(1)`; detekt covers `2..1`, `1 until 1`, `1 downTo 2`, `3..<3` | Qodana | Superset |
| SleepInsteadOfDelay | BlockingMethodInNonBlockingContext | Q>D: Qodana flags `Thread.sleep` in a suspend function (no coroutines library needed) and every other blocking call | Qodana | Superset |
| OptionalAbstractKeyword | RedundantModalityModifier | Q>D: Qodana also reports redundant `final` and `open` | Qodana | Superset |
| SafeCast | IfThenToSafeAccess | Q>D: same form flagged; Qodana's inspection is the wider family | Qodana | Superset |
| UseIsNullOrEmpty | VerboseNullabilityAndEmptiness | Q>D: of 6 forms Qodana flags all (`!= null && isNotEmpty()`, the `List` form, `isBlank()` included), detekt 3 | Qodana | Superset |
| UnusedPrivateClass, UnusedPrivateFunction, UnusedPrivateProperty, UnusedParameter | UnusedSymbol / `unused` | Q>D: Qodana also reports public/internal/open members and the `ignored` names; detekt reports private members and parameters only | Qodana | Clearly stricter; `UnusedSymbol` cannot be narrowed to private members |
| ConstructorParameterNaming, FunctionParameterNaming, VariableNaming | PropertyName, PrivatePropertyName, LocalVariableName | Q>D: Qodana also flags lambda parameters, `for` variables, `catch` parameters and destructuring entries (4 of 4 forms), detekt flags none of them | Qodana | Strictly stricter; `LocalVariableName` is shared with the stricter forms so it cannot be excluded |
| FunctionNaming | FunctionName (+ TestFunctionName) | Q>D: equal strictness on `Bad_Name`, `_underscore`, local functions; Qodana also covers the test source sets that detekt excludes. HEAD passes Qodana with backticked prose test names | Qodana | Wider scope; lets `naming.FunctionNaming.excludes` go |
| EnumNaming | EnumEntryName | Q>D: Qodana also flags `Bad_Entry`, detekt's pattern allows underscores | Qodana | Stricter |

### Partial or disjoint overlaps, left on both gates (11)

| detekt rule | Qodana inspection | Why it is not separable |
|-------------|-------------------|--------------------------|
| EmptyFunctionBlock | EmptyMethod | Disjoint beyond the common case: detekt flags empty `override` bodies (`override fun run() { }`), Qodana flags empty `open`, interface and abstract-class bodies; both flag final/private/top-level |
| UnnecessaryFilter | SimplifiableCallChain | Qodana's inspection is a broad family (cannot be disabled for one chain); detekt additionally flags `.filter { }.size` |
| ExplicitItLambdaParameter | RedundantLambdaArrow | Qodana's inspection is broader; detekt additionally flags `{ it: Int -> }` |
| PackageNaming | PackageName | detekt stricter (rejects `bad_pkg` and digits in the first segment); IntelliJ accepts underscores; Qodana inspection cannot replace it |
| TopLevelPropertyNaming | ObjectPropertyName, ConstPropertyName | Disjoint: detekt flags top-level `const val Mixed_Case`; Qodana's `ConstPropertyName` flags `object { const val badConst }` only |
| EqualsNullCall | ReplaceCallWithBinaryOperator | Disjoint: detekt flags `x.equals(null)`, Qodana flags `x.equals(y)` |
| UselessPostfixExpression | `AssignedValueIsNeverRead`, `KotlinConstantConditions` | Qodana flags the probe only incidentally through data flow, with different messages |
| UnnecessaryNotNullOperator, UnnecessarySafeCall | `KotlinDeprecation` (carries compiler diagnostics under that ruleId) | Also reported by the Kotlin compiler as `w:` lines, which fail the build under `allWarningsAsErrors`; a triple overlap that cannot be reduced on the Qodana side without switching off real deprecation findings |
| UnsafeCast | none in Qodana | Compiler "This cast can never succeed." fails the build; detekt duplicates the compiler |
| UnusedUnaryOperator | UnusedUnaryOperator and UnusedExpression | Qodana reports the same site under two inspections, and the compiler reports "Expression is unused."; excluding one Qodana id would not remove the Qodana finding |

### detekt-only (72 rules, no Qodana report on any probe)

- comments (6): UndocumentedPublicClass/Function/Property, OutdatedDocumentation, KDocReferencesNonPublicProperty, EndOfSentenceFormat (Qodana only has `KDocUnresolvedReference`, a different defect).
- complexity (7): ComplexCondition, CyclomaticComplexMethod, LargeClass, LongMethod, LongParameterList, NestedBlockDepth, TooManyFunctions (no complexity inspection in the 393 performed).
- coroutines (2): InjectDispatcher, SuspendFunWithFlowReturnType (not probed: no module has kotlinx.coroutines; no Qodana twin exists in the performed list).
- empty-blocks (4): EmptyCatchBlock, EmptyFinallyBlock, EmptyKotlinFile, EmptyTryBlock.
- exceptions (10 of 11; ReturnFromFinally is in the duplicates): ExceptionRaisedInUnexpectedLocation, InstanceOfCheckForException, PrintStackTrace, RethrowCaughtException, SwallowedException, ThrowingExceptionFromFinally, ThrowingExceptionsWithoutMessageOrCause, ThrowingNewInstanceOfSameException, TooGenericExceptionCaught, TooGenericExceptionThrown.
- naming (3): MatchingDeclarationName, MemberNameEqualsClassName, NoNameShadowing (neither the compiler CLI nor Qodana reports shadowing in the probe).
- performance (4): ArrayPrimitive, ForEachOnRange, SpreadOperator, UnnecessaryTemporaryInstantiation.
- potential-bugs (10): DoubleMutabilityForCollection, EqualsAlwaysReturnsTrueOrFalse, ExplicitGarbageCollectionCall, IgnoredReturnValue, ImplicitDefaultLocale, IteratorHasNextCallsNextMethod, IteratorNotThrowingNoSuchElementException, MapGetWithNotNullAssertionOperator, UnreachableCatchBlock, UnsafeCallOnNullableType.
- style (26): AbstractClassCanBeConcreteClass, AbstractClassCanBeInterface, DestructuringDeclarationWithTooManyEntries, ExplicitItLambdaMultipleParameters, ForbiddenComment, ForbiddenVoid, FunctionOnlyReturningConstant, LoopWithTooManyJumpStatements, MagicNumber, MaxLineLength, NestedClassesVisibility, NewLineAtEndOfFile, RedundantHigherOrderMapUsage, ReturnCount, SerialVersionUIDInSerializableClass, ThrowsCount, UnnecessaryApply, UnnecessaryInheritance, UseAnyOrNoneInsteadOfFind, UseCheckNotNull, UseCheckOrError, UseOrEmpty, UseRequire, UseRequireNotNull, UtilityClassWithPublicConstructor, WildcardImport. (`SameReturnValue` and `JavaMapForEach` that Qodana printed on some probes are unrelated defects.)

### Qodana-only (summary)

Of the 238 Kotlin inspections that ran, about 190 have no detekt twin: Kotlin "Probable bugs" (58: `KotlinConstantConditions`, `KDocUnresolvedReference`, `VariableNeverRead`, `ThrowableNotThrown`, ...), "Redundant constructs" (60, `UnusedImport` among them), "Style issues" (66, `ConvertCallChainIntoSequence`, `TrailingComma`, ...), 15 coroutine inspections, Java-interop, migration and deprecation, the bulk of the JVM/UAST checks (`UnstableApiUsage`, `removal`, `JUnitMalformedDeclaration`, `Logging*`), Gradle best-practice inspections, `RedundantSuppression`, EditorConfig, XML, JSON, RegExp and properties inspections, and the 5 Axon inspections (no-ops for DCB code). All stay as they are [VERIFIED: `results/baseline/qodana_inspections_summary.csv`].

## Coverage of source sets and build scripts

| Files | detekt | Qodana | Evidence |
|-------|--------|--------|----------|
| `src/*/kotlin` of every Kotlin module (main, test, testFixtures, componentTest, integrationTest, architectureTest, functionalTest) | yes (`detekt<Compilation>` tasks) | yes | `courses.kotlin-library.gradle.kts:48-57`, `build-logic/build.gradle.kts:22-46` |
| `build-logic/src/main/kotlin/*.gradle.kts` precompiled script plugins | yes (`ClassNaming` fired at `courses.licences.gradle.kts:40` in the probe) | yes | probe `results/gradle-kts.log` |
| Module `build.gradle.kts` (13 to 61 lines each), root `build.gradle.kts`, `settings.gradle.kts`, `build-logic/build.gradle.kts` and `settings.gradle.kts`, `scripts/ci/*.init.gradle.kts` | **no** (probe class `lowerBuildScriptClass` in `contracts/kernel/build.gradle.kts` not reported) | yes | `results/gradle-kts.log`; Qodana reported 8 findings in the probe lines appended to that script |
| `.planning/spikes/**` Kotlin | no | no (not an imported module) | `qodana_directories_inspection_groups.csv` lists only `src/**/resources` there |

Consequence: a Qodana inspection may be excluded only for the source directories detekt analyses. Path-scoped excludes were verified to keep build scripts covered (see next section).

## Recommended change set

### 1. `config/detekt/detekt.yml` (governed): deactivate the 20 Qodana-owned rules

Add `active: false` for: `empty-blocks` EmptyIfBlock, EmptyElseBlock, EmptyWhileBlock, EmptyForBlock, EmptyDoWhileBlock, EmptyWhenBlock; `coroutines` SleepInsteadOfDelay; `naming` ConstructorParameterNaming, EnumNaming, FunctionParameterNaming, VariableNaming; `potential-bugs` InvalidRange; `style` OptionalAbstractKeyword, SafeCast, UnusedParameter, UnusedPrivateClass, UnusedPrivateFunction, UnusedPrivateProperty, UseIsNullOrEmpty. Replace the existing `naming.FunctionNaming` block (the `excludes` list at line 73) with `FunctionNaming: active: false` and update the header comment of the file (it explains the test excludes with "tests are named in backticked prose without KDoc"; FunctionNaming is no longer part of that sentence). The remaining test excludes (`UndocumentedPublicFunction`, `UndocumentedPublicProperty`, `TooManyFunctions`, `SpreadOperator`) stay: none of those rules has a Qodana twin. Validated: after the edit detekt reported none of these 20 on the probe corpus and still reported every other rule [VERIFIED: `results/detekt5_found.json`].

### 2. `qodana.yaml` (governed): exclude the 22 detekt-owned inspections for detekt's directories

Append to the existing `exclude:` list, using one YAML anchor for the directory list (anchors are accepted by the 2026.3 config loader; the file also needs the first alias to come after the anchor):

```yaml
  - name: RemoveEmptyPrimaryConstructor
    paths: &detekt_sources
      - backend/command-service/src
      - backend/contracts/kernel/src
      - backend/contracts/events/src
      - backend/contracts/commands/src
      - backend/contracts/queries/src
      - backend/serialization-jackson/src
      - tooling/test-support/src
      - tooling/architecture/src
      - tooling/doctor/src
      - build-logic/src
  - name: RemoveEmptySecondaryConstructorBody
    paths: *detekt_sources
  # ... the same two lines for each of the remaining 20 ids ...
```

The 22 ids: RemoveEmptyPrimaryConstructor, RemoveEmptySecondaryConstructorBody, RedundantEmptyInitializerBlock, RemoveEmptyClassBody, ReturnFromFinallyBlock, HasPlatformType, EqualsOrHashCode, KotlinUnreachableCode, KotlinCovariantEquals, StringReferentialEquality, MayBeConstant, SortModifiers, ObjectLiteralToLambda, ProtectedInFinal, RedundantSuspendModifier, UnusedVariable, UselessCallOnNotNull, ReplaceArrayOfWithLiteral, CanBeVal, PackageDirectoryMismatch, ClassName, ObjectPropertyName. Comment the block with its reason (a detekt rule owns the class for these paths, ADR-0018 table). A new module adds its `src` directory to the anchor list; forgetting it fails closed (Qodana then reports the duplicate).

Validated run (probe corpus plus real tree, 342 problems, all in probe files): none of the 22 inspections reported anything under the listed directories, and in `contracts/kernel/build.gradle.kts` the build-script probes were still reported by `ClassName`, `RemoveEmptyClassBody`, `RemoveEmptyPrimaryConstructor`, `CanBeVal`, `UnusedVariable` and `ReturnFromFinallyBlock` [VERIFIED: `results/qodana-probe5.sarif.json`, `configs/qodana.run5.yaml`].

### 3. Not changed

`.qodana/profiles/courses.xml` and `QodanaProfileCheck` policy need no edit: excluding by name in `qodana.yaml` leaves the IDE profile untouched, so the IDE keeps showing the twins live (quick fixes) while the gates stay exclusive. `courses.kotlin-library.gradle.kts`, the `qodana.sh` launcher and the compiler flags stay.

### 4. Fixture, ADR and docs follow-ups (all part of the same change)

- `build-logic/src/functionalTest/.../StaleSuppressionCheckFunctionalTest.kt:178-179` (`@Suppress("unused") private fun unusedHelper(value: Int)`) needs an *active* detekt rule with alias `unused`. After the change only `UnusedVariable` (aliases `UNUSED_VARIABLE`, `unused`) is left, so rewrite the fixture to a function holding an unused local (`@Suppress("unused")` on the function). Run the test class: it is the only one of 6 that failed [VERIFIED: `results/ft.log`, `results/TEST-...StaleSuppressionCheckFunctionalTest.xml`: `Forms.kt:36: @Suppress("unused") suppresses nothing`]. Not governed by the hook (only `.../buildlogic/governance/**` main sources are).
- `BuildLogicDetektSuppressionArchitectureTest.kt:146` (`catalogue.accepts("unused") shouldContain "UnusedPrivateFunction"`) reads the shipped catalogue, not the effective config, so it still passes.
- ADR-0018: append `Amendment of 2026-11-28 (author decision): ...` recording the ownership rule (one gate per defect class; detekt unless Qodana is stricter or wider; equal pairs go to detekt with a path-scoped Qodana exclude), the two lists, the partial-overlap table, the verified mechanics (name-only exclude disables everywhere, directory-prefix `paths` scope it, `**/src/**` globs match nothing, `inspections:` key aborts the run, anchors work), the build-script rule, and the suppression rule below. The ADR format is checked by `checkAdrs`; copy the existing amendment style at the file end.
- `docs/tooling.md`: detekt section (lines 91-96, 98-116: say which rules are active, that unused/naming/empty-control-flow moved to Qodana, and that `@Suppress("unused")` now only silences `UnusedVariable`); Qodana section (lines 136-195: the exclude block and how to add a module; the suppression-owner rule).
- Suppression rule to document: suppress with the id of the owning tool. No existing suppression names a deduplicated rule or inspection: the only suppressions in sources are `TooGenericExceptionCaught` (3), `MatchingDeclarationName` (1), `ConvertCallChainIntoSequence` (1) and `UnstableApiUsage` (12) [VERIFIED by `git grep` over `*.kt`, `*.kts` excluding `.planning`, `.claude` and the build-logic functional-test fixtures], none of them in the 42.

## Don't Hand-Roll

| Problem | Don't build | Use instead | Why |
|---------|-------------|-------------|-----|
| Deciding which gate reports a rule | Name-similarity tables | The probe corpus (`scripts/probes.py`) run through both tools | Several same-named pairs differ (EmptyFunctionBlock vs EmptyMethod, TopLevelPropertyNaming vs ConstPropertyName); several differently named pairs are exact (HasPlatformType aside, `ReturnFromFinally` vs `ReturnFromFinallyBlock`) |
| Per-directory Qodana scoping | Globs or new Gradle policy code | `qodana.yaml` `exclude: - name: <id>` plus `paths:` directory prefixes and one YAML anchor | Verified; `checkQodanaProfile` needs no new input |
| Stale-suppression handling for the moved rules | A new gate | The existing `checkStaleSuppressions` plus the fixture rewrite | Its catalogue comes from the shipped default config, independent of `active` |

## Common Pitfalls

1. **Globs in `exclude.paths` silently match nothing.** `"**/src/**"` excluded no file (ClassName still reported 2 probe files); directory prefixes did (CanBeVal in `.../probe` vanished, in the build script it stayed) [VERIFIED: `results/qodana-probe3.sarif.json`]. Use directory prefixes only.
2. **`inspections:` is not a valid key** in this CLI ("Unexpected keys in qodana.yaml: [inspections]", exit 1) although the current Qodana docs show it [VERIFIED: `results/qodana-probe3.log`]. Use `exclude`.
3. **Deactivating all `unused`-alias detekt rules makes `@Suppress("unused")` stale-by-construction**, because the stale gate treats `unused` as a detekt id and a rule that is inactive never reports (`docs/tooling.md:106-107`). Keep `UnusedVariable` active and fix the fixture.
4. **A Qodana inspection that is also the carrier of a stricter finding cannot be excluded.** `LocalVariableName` covers lambda, `for`, `catch` and destructuring names that detekt never flags; `RedundantModalityModifier`, `SimplifiableCallChain`, `RedundantLambdaArrow` and `UnusedExpression` are broader than their detekt twins. That is why those pairs go to Qodana or stay partial.
5. **detekt `excludes` shrink detekt's scope**: `FunctionNaming` excluded the test source sets, so keeping it in detekt and excluding Qodana's `FunctionName` would have dropped test naming entirely. Only that rule had a test exclude among the 42.
6. **ModifierOrder has no third gate**: ktfmt did not reorder `lateinit private var`, so exactly one of detekt `ModifierOrder` and Qodana `SortModifiers` must stay.
7. **`scripts/qodana.sh` with no argument analyses the committed HEAD**; commit before the final run or pass a clean directory (it refuses a directory that contains `.idea/`).
8. **Compiler overlap is real but out of scope**: detekt `UnnecessaryNotNullOperator`, `UnnecessarySafeCall`, `UnsafeCast`, `UnusedUnaryOperator` repeat K2 compiler warnings that already fail the build (`allWarningsAsErrors`); the extended checkers (unused variable, unreachable code) are not on in the CLI, which is why detekt and Qodana own those. Record in the ADR as a possible later cleanup.

## Validation Architecture

Config-only change; no new test framework. Existing gates are the validation.

| Property | Value |
|----------|-------|
| Framework | Gradle `check` (detekt type-resolved tasks, `checkStaleSuppressions`, Konsist `architectureTest`), TestKit `:build-logic:functionalTest`, Qodana via `scripts/qodana.sh` |
| Quick run | `./gradlew detektMain detektTest checkStaleSuppressions` (detekt tasks per compilation, per `docs/tooling.md`) |
| Full suite | `./gradlew build checkDependencyLicences checkStaleSuppressions -x integrationTest -x :build-logic:functionalTest -x :koverVerify -x :checkCoverageTiers`, then `./gradlew :build-logic:functionalTest`, then commit and `scripts/qodana.sh` (expect "0 problem detected") |

| Behavior | Test | Command | Exists |
|----------|------|---------|--------|
| 20 rules inactive, others unchanged | detekt gate green on the real tree | `./gradlew build ... checkStaleSuppressions` | yes |
| `@Suppress("unused")` still silences a detekt finding | fixture rewritten | `./gradlew :build-logic:functionalTest --tests '*StaleSuppressionCheckFunctionalTest*'` | needs fixture edit (Wave 0) |
| Qodana still 0 problems with 22 exclusions | gate | `scripts/qodana.sh` on the committed branch | yes |
| Exactly one gate per class | optional re-run of the corpus | `~/.cache/axon5-dcb-courses/m4x-evidence/scripts/gen.py` into a scratch copy plus both tools (do not commit probes) | evidence only |

Wave 0 gap: the StaleSuppression fixture edit.

## Environment Availability

| Dependency | Required by | Available | Version | Fallback |
|------------|-------------|-----------|---------|----------|
| Docker (colima) | `scripts/qodana.sh` | yes | Engine 29.10.1 | none needed |
| `jetbrains/qodana-jvm-community:2026.3@sha256:5420d961...` | Qodana run | yes (pulled) | 2026.3 | none |
| mise, JDK 25, Gradle wrapper 9.9.2 | detekt and functional tests | yes | JDK from `.java-version` (25) | none |

A warm Qodana run on a clean copy took about 2.5 minutes (clone the Gradle cache with `cp -cR` into a separate `QODANA_WORK_DIR` to avoid touching `~/.cache/axon5-dcb-courses/qodana`).

## Security Domain

Not applicable: the change edits analysis configuration and documentation, adds no dependency, and runs no new code. The one security-relevant property is the governance rule that a config edit must not silently switch checks off: both files are governed paths, the hook asks the author, and the exclusion list is reviewable in the ADR table. Optional follow-up (not part of this task): pin the exclusion list in `checkQodanaProfile` the way the XML profile is pinned.

## Assumptions Log

| # | Claim | Section | Risk if wrong |
|---|-------|---------|---------------|
| A1 | A suppression of the id of an excluded Qodana twin (for example `@Suppress("CanBeVal")` under `src/`) would be reported by `RedundantSuppression` or ignored; not probed | Recommended change set 4 | Low: the docs say to use the owner's id; no such suppression exists today |
| A2 | The 11 partial overlaps are not worth splitting; the author may want `EmptyFunctionBlock` or `UnnecessaryFilter` assigned to one gate anyway | Overlap table | Low: a one-line `active: false` per rule if chosen |
| A3 | Accepting Qodana-only (CI or `scripts/qodana.sh`, about 2.5 minutes) feedback for unused private members and the naming rules is acceptable to the author, despite the stated preference for Gradle-level feedback | Summary, Open Questions | Medium: the one decision with a real cost; the fallback is to keep the unused family in detekt as a documented intentional overlap (16 instead of 20 deactivations, no fixture change) |
| A4 | `SuspendFunWithFlowReturnType` and `InjectDispatcher` have no Qodana twin (not probed, no coroutines library on any classpath) | detekt-only list | Low |

## Open Questions

1. **Unused family ownership.**
   - Known: Qodana is clearly stricter, so the author's rule moves it to Qodana; that costs Gradle-level feedback for the most frequent finding class and forces the fixture rewrite.
   - Unclear: whether the author accepts the lost feedback.
   - Recommendation: apply as specified (it follows the stated rule); if the author objects, drop `UnusedParameter`, `UnusedPrivate*` from the deactivation list and record the overlap as intentional in the ADR.
2. **Compiler duplicates** (pitfall 8). Recommendation: record only; a follow-up task can deactivate the four detekt rules that repeat compiler warnings.
3. **Guarding the exclusion list.** Recommendation: record in the ADR now; a `QodanaProfileCheck` extension is a separate task.

## Sources

### Primary (HIGH)
- Probe runs through detekt 2.0.0-alpha.6 and Qodana 2026.3: `~/.cache/axon5-dcb-courses/m4x-evidence/results/` (raw SARIF, detekt XML, logs).
- Inspection descriptions extracted from `jetbrains/qodana-jvm-community:2026.3@sha256:5420d961a4f3a850adc47fc6565916eb6fe558f3205f511ac7bc75b98812c37e` (`inspectionDescriptions/*.html` of the Kotlin and Java plugins).
- Repository files read this session: `config/detekt/detekt.yml`, `config/detekt/stale-suppression-variants.yml`, `.qodana/profiles/courses.xml`, `qodana.yaml`, `scripts/qodana.sh`, `docs/adr/0018-...md`, `docs/tooling.md`, `build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts`, `build-logic/build.gradle.kts`, `build-logic/.../governance/DetektSuppressionSites.kt` and `QodanaProfileCheck.kt`, `courses.governance.gradle.kts`, `governance/governed-paths.txt`, `.planning/quick/261127-va6-*/261127-va6-SUMMARY.md`.
- detekt default catalogue from the `detekt-core` 2.0.0-alpha.6 jar (`default-detekt-config.yml`).

### Secondary (MEDIUM)
- JetBrains Qodana docs, `https://www.jetbrains.com/help/qodana/qodana-yaml.html`: documents `inspections:`/`ignore`, which this CLI rejects; the probe result takes precedence.

## Metadata

**Confidence breakdown:**
- Overlap verdicts: HIGH, probe evidence per row, five Qodana runs and four detekt runs.
- Mechanism (exclude, paths, anchors): HIGH, verified on a run.
- Cost/impact statements (fixture, docs, governed files): HIGH for the fixture (test run failed), MEDIUM for docs line references (they will shift).

**Research date:** 2026-11-28
**Valid until:** until the Qodana image year.minor or the detekt version changes (re-run the corpus then).

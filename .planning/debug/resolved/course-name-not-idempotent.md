---
status: resolved
trigger: "CourseNameTest property test \"normalisation is idempotent for every generated string\" fails intermittently in CI (contracts-kernel:test): normalizeCourseName(normalizeCourseName(x)) != normalizeCourseName(x) for some Kotest-generated string. Seen on PR #33 (job 142495187602, 2026-12-01 08:14) and on main after the #32 merge (run 46602715985). Neither change touched Kotlin code, so the defect is pre-existing in backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseName.kt. The counterexample is not in the CI log; reproduce locally. Constraint: normalizeCourseName is the course-name uniqueness key and its KDoc says changing it needs a migration once values are persisted."
created: 2026-12-01T09:00:00Z
updated: 2026-12-01T09:30:00Z (system clock)
---

## Current Focus

bug_class: Bohrbug (deterministic for a given input; intermittent only because the random generator rarely produces the input)
hypothesis: CONFIRMED - lowercase(Locale.ROOT) is the last step, and lower-casing NFKC text does not always give NFKC text, so pass 2's NFKC changes pass 1's output
next_action: none - session resolved and archived on branch gsd/phase-4-course-name-idempotence (not pushed); Qodana clean on b8f7636
after_confirmation: archive_session per the author decision below - git checkout -b gsd/phase-4-course-name-idempotence from current main in the main checkout; commit only CourseName.kt, CourseNameTest.kt, ADR-0022, docs/event-model/create-course.md, the resolved debug file and the knowledge-base entry (explicit paths, never git add -A, never push); then scripts/qodana.sh on the committed HEAD

reasoning_checkpoint:
  hypothesis: "normalizeCourseName is not idempotent because lowercase(Locale.ROOT) runs after the only NFKC step, and lower-casing NFKC text can produce text that is not NFKC: U+0130 lower-cases to i + U+0307, which lands before a combining mark of a lower canonical class (U+0316, ccc 220) and breaks canonical order; and some letter + mark pairs have a precomposed form only in lower case (H+U+0331 -> U+1E96, J+U+030C, T+U+0308, W/Y+U+030A, Greek capital with tonos + U+0345). Pass 2's NFKC then reorders or composes, so f(f(x)) != f(x)."
  confirming_evidence:
    - "Exhaustive harness: 0 failing single code points; 412 failing TRICKY pairs, 642 failing pairs over 10 412 cased/mark/white-space/compat/Cf code points, 29 175 failing white-space-heavy 4-tuples and 2 415 of 200 M random strings - every one of them a lower-case-after-NFKC shape, none involving the collapse, the trim or Cf"
    - "Direct values: f(\"\\u0130\\u0316\") = i U+0307 U+0316, f of that = i U+0316 U+0307; f(\"H\\u0331\") = h U+0331, f of that = U+1E96; f(\"\\u0386\\u0345\") = U+03AC U+0345, f of that = U+1FB4"
    - "The same defect breaks the uniqueness rule, not only idempotence: f(\"H\\u0331\") = h U+0331 while f(\"\\u1E96\") = U+1E96, so two spellings that differ only in case are different course names"
  falsification_test: "If the reordered pipeline (NFKC -> lowercase -> NFKC -> collapse -> trim) still had any failing input in the same exhaustive sets, or if removing only the second NFKC from it left all new tests green, the hypothesis would be wrong. Measured: 0 failures on all sets (singles, 60 M TRICKY pairs, 108 M interesting pairs, 7.9 M 4-tuples, 200 M random)."
  fix_rationale: "A second NFKC right after lower-casing restores NFKC text, which removes the cause (non-NFKC output of the case mapping) rather than special-casing U+0130 or Greek. The first NFKC must stay before lower-casing: variant C (lowercase first) fails on 655 single code points because NFKC turns compatibility capitals such as U+A7F2 into capitals after lower-casing. The collapse and trim move to the end so they act on the final text; they only replace or remove starters (ccc 0) and no canonical composition starts with or contains U+0020, so they keep the text NFKC and lower-case stable. No single-code-point key changes (checked over all 1 112 064)."
  blind_spots: "Unicode data is the JDK's (25.0.5.1 locally; CI uses the same .java-version major); a future JDK with a newer Unicode version could add new lower-case-only compositions, which the reordered pipeline handles by construction but which a pinned expected value would expose. Inputs longer than 4 code points with white space between interacting marks were covered only by the 200 M random run. Kotlin trim vs (?U)\\s disagreement (U+001C..U+001F) was covered by 4-tuples only."
  candidate_causes:
    - "code: lowercase(Locale.ROOT) after the last NFKC (CONFIRMED)"
    - "code: Kotlin trim() and the (?U)\\s+ collapse disagree on U+001C..U+001F (ELIMINATED - no failure in 7.9 M 4-tuples or 200 M random strings)"
    - "data/test: the ANY_TEXT generator rarely builds a capital + specific mark pair, which made the failure intermittent rather than causing it (contributing to detection, not to the defect)"
    - "environment: JDK Unicode version differences between local and CI (ELIMINATED as cause - the shapes are in Unicode data of every recent JDK; CI and local both use JDK 25)"
  and_gate: "no - one condition suffices (lower-casing after the last NFKC); the generator's rarity only explains the intermittency"

## Symptoms

expected: normalizeCourseName is idempotent: normalizeCourseName(normalizeCourseName(x)) == normalizeCourseName(x) for every string x.
actual: The Kotest property test `normalisation is idempotent for every generated string` in CourseNameTest fails for some generated string (org.opentest4j.AssertionFailedError at CourseNameTest.kt:73); other runs pass.
errors: AssertionFailedError at CourseNameTest.kt:73; the counterexample and seed are not in the CI log (`gh run view --job 142495187602 --log`, `gh run view 46602715985 --log-failed`).
reproduction: Intermittent; `./gradlew :contracts-kernel:test` (property test over the ANY_TEXT generator). Reproduce locally, for example with a fixed seed or many iterations.
started: Seen on 2026-12-01 on PR #33 (job 142495187602) and on main after the #32 merge (run 46602715985); neither change touched Kotlin code, so the defect predates them.

## Author Decisions

- timestamp: 2026-12-01T09:10:00Z
  decision: The system has never been deployed anywhere, so no persisted course-name tag values exist. The "changing normalizeCourseName needs a migration" constraint from the trigger does not apply now. Choose the correct fix for normalizeCourseName on its merits, with no migration step.
  keep: The KDoc warning that changing normalizeCourseName needs a migration stays as is; it becomes true once values are persisted.
  source: author, relayed by the /gsd-debug orchestrator

- timestamp: 2026-12-01T09:25:00Z (system clock)
  decision: Confirmed fixed. Add one short update note to ADR-0022 under More Information, following docs/templates/adr.md - the update of 2026-12-01 (debug session course-name-not-idempotent) changed the normalisation order to NFKC, Locale.ROOT lower case, NFKC again, collapse and trim, because lower-casing NFKC text is not always NFKC (non-idempotent key, case spellings with different keys). Run checkAdrs, scripts/adr/shape-check.sh, vale, typos and editorconfig-checker on it after the edit. Then archive per after_confirmation, with the trailer "Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>", and fix any Qodana finding in the touched files without suppressions.
  source: author, human-verify checkpoint response relayed by the /gsd-debug orchestrator

- timestamp: 2026-12-01T09:08:00Z (system clock)
  decision: Apply specialist follow-ups 1-3 now - the exhaustive test also asserts f(capital+mark) == f(capital.lowercase(ROOT)+mark) with U+03F9 excluded by name; fix the three stale ADR-0022 lines (67, 75, 174) that give the old order; extend the ADR-0022 "lower casing is not case folding" limit with the context-sensitive final sigma and U+03F9. Do NOT apply optional follow-ups 4 (wider mark filter) and 5 (KDoc wording of trim). Rerun the touched-module gates and return for confirmation again.
  source: author, human-verify checkpoint response relayed by the /gsd-debug orchestrator

- timestamp: 2026-12-01T09:08:00Z (system clock)
  decision: The default-ignorable code points that are not Cf (U+034F, U+FE00..U+FE0F, U+E0100.., U+180B..U+180D, U+17B4/U+17B5, Hangul fillers U+115F, U+1160, U+3164, U+FFA0) are NOT part of this fix. The orchestrator opens a separate /gsd-debug session for them after this one closes. Recorded here only; no source, test or doc change in this session.
  source: author, human-verify checkpoint response relayed by the /gsd-debug orchestrator

- timestamp: 2026-12-01T09:08:00Z (system clock)
  decision: Archive step (only after the author confirms again) - create branch gsd/phase-4-course-name-idempotence from the current main in the main checkout (git checkout -b); commit only the changed source, test and doc files, this debug file (moved to resolved/) and the knowledge-base entry; never git add -A; never push; run scripts/qodana.sh on the committed HEAD.
  source: author, human-verify checkpoint response relayed by the /gsd-debug orchestrator

## Eliminated

- hypothesis: (b) Kotlin trim() (Character.isWhitespace||isSpaceChar, includes U+001C..U+001F) and the (?U)\s+ collapse (Unicode White_Space) disagree and leave edge or doubled white space
  evidence: 0 failures attributable to white space in 7 890 481 4-tuples over 14 white-space/edge code points mixed with marks and case quirks, and in 200 M random strings; every failure of the current function is a lower-case shape
  timestamp: 2026-12-01T09:45:00Z

- hypothesis: (c) a white space character turned into U+0020 by the collapse enables a new composition on pass 2
  evidence: same sets, no such failure; no canonical composition starts with or contains U+0020, and white space characters are starters (ccc 0)
  timestamp: 2026-12-01T09:45:00Z

## Evidence

- timestamp: 2026-12-01T09:05:00Z
  checked: .planning/debug/knowledge-base.md (Phase 0, keyword match on normaliz/idempot/kotest/property/unicode/NFKC)
  found: no matching prior session
  implication: open-ended investigation

- timestamp: 2026-12-01T09:06:00Z
  checked: CourseName.kt normalizeCourseName and CourseNameTest ANY_TEXT generator
  found: pipeline is drop Cf -> NFKC -> replace (?U)\s+ with " " -> Kotlin trim() -> lowercase(Locale.ROOT). ANY_TEXT draws 0..20 code points from any non-surrogate code point (including unassigned), a TRICKY list (spaces, U+0085, U+001F, U+0130, sigma forms, U+0345, U+0307, U+0323, Cf chars, emoji) and printable ASCII. Last change to these files: d1cfa67 (Phase 03) and 9ae2d94 (Phase 2); JDK is 25 (.java-version), local 25.0.5.1
  implication: two steps run after NFKC (collapse/trim and lower-casing) can each produce text that NFKC or the collapse changes again on pass 2

- timestamp: 2026-12-01T09:20:00Z
  checked: JShell-style harness scratchpad/idem/Idem.java that replicates normalizeCourseName exactly (Cf drop, NFKC, (?U)\s+ collapse, Kotlin trim = Character.isWhitespace||isSpaceChar, toLowerCase(Locale.ROOT)), JDK 25.0.5.1, over every single code point
  found: 0 failures for single code points
  implication: the defect needs at least two code points (an interaction), which explains why the property test fails only intermittently

- timestamp: 2026-12-01T09:25:00Z
  checked: same harness over every [TRICKY, cp] and [cp, TRICKY] pair, all code points
  found: 412 failing pairs in two shapes. (1) U+0130 followed by a combining mark of canonical combining class 1..229 (402 pairs, e.g. U+0130 U+0316): NFKC keeps "U+0130U+0316" (U+0307 recomposes with I), lowercase(ROOT) expands U+0130 to "iU+0307", giving "iU+0307U+0316", which is not canonically ordered (ccc 230 before ccc 220); pass 2 NFKC reorders it to "iU+0316U+0307". (2) A Greek capital with tonos followed by U+0345 YPOGEGRAMMENI (9 pairs, e.g. U+0386 U+0345): NFKC has no precomposed capital, so the pair stays decomposed; lowercase gives "U+03ACU+0345", and pass 2 NFKC composes it to U+1FB4. U+2126 OHM gives 1 failure of the same kind (it NFKC-maps to U+03A9). Code point U+0130 is the only code point whose Locale.ROOT lower case has more than one code point.
  implication: hypothesis (a) confirmed - lowercase(Locale.ROOT) applied to NFKC text can leave text that is not NFKC (one expansion that breaks canonical order, and compositions that exist only in lower case). The ANY_TEXT generator hits it rarely: U+0130 is in TRICKY, but the next code point must be a combining mark with ccc 1..229 drawn from the whole range, or a Greek capital with tonos must precede U+0345

- timestamp: 2026-12-01T09:40:00Z
  checked: scratchpad/idem/Variants.java - every ordered pair over the 10 412 "interesting" code points (cased, combining marks, white space, NFKC-changing, Cf), 108 409 744 pairs; every 4-tuple over 53 white-space/edge/compat/case/mark code points (7 890 481); the 60 M TRICKY pairs
  found: current function - 642 failing interesting pairs and 29 175 failing 4-tuples, all of the lower-case-after-NFKC kind. A third shape appears: plain ASCII/compat capitals whose letter+mark composite exists only in lower case (H+U+0331 -> U+1E96, J+U+030C -> U+01F0, T+U+0308 -> U+1E97, W/Y+U+030A), e.g. "U+1F137U+0331" -> "hU+0331" -> "U+1E96". No failure involves the white space collapse, the trim or format characters
  implication: hypotheses (b) (trim/collapse disagreement) and (c) (white space enabling a composition) are not causes on JDK 25; the single cause is lower-casing after the last NFKC

- timestamp: 2026-12-01T09:45:00Z
  checked: candidate pipelines on singles, TRICKY pairs, interesting pairs, 4-tuples and 200 M generator-like random strings (seed 7): A = Cf drop -> NFKC -> lowercase(ROOT) -> NFKC -> collapse -> trim; B = Cf drop -> NFKC -> collapse -> trim -> lowercase(ROOT) -> NFKC; C = Cf drop -> lowercase(ROOT) -> NFKC -> collapse -> trim
  found: A and B have 0 failures on every set; C fails on single code points (NFKC turns compatibility capitals such as U+1D2C MODIFIER LETTER CAPITAL A into an upper-case letter after the lower-casing)
  implication: lower-casing must sit between two NFKC passes; A keeps the white space rules last, so their output is the final text and the idempotence argument does not depend on NFKC never producing white space after lower-casing

- timestamp: 2026-12-01T09:50:00Z
  checked: harness, variant C on all single code points; and current vs A on capital + mark pairs (1 460 code points whose Locale.ROOT lower case differs x 2 020 non-spacing marks)
  found: C fails on 655 single code points (e.g. U+A7F2 -> C -> c, U+03D2 -> U+03A5 -> U+03C5) and on 37 M of 200 M random strings. Current: 444 non-idempotent capital+mark pairs and 2 464 pairs where the capital spelling and the lower-case spelling give different keys. A: 0 non-idempotent pairs; the only capital-vs-lower differences left are U+03F9 (capital lunate sigma, lower case U+03F2 NFKC-maps to final sigma U+03C2), which is the accepted "lower casing is not case folding" limit of ADR-0022, not this defect. No single code point changes its key between current and A
  implication: fix A changes keys only for inputs the old function mishandled; the exhaustive capital x non-spacing-mark set is a deterministic class-level regression guard

- timestamp: 2026-12-01T10:10:00Z
  checked: red phase - CourseNameTest with the new tests against the unchanged function (./gradlew :contracts-kernel:test --tests CourseNameTest)
  found: 4 of 25 tests fail: the new example tests for lower-case-only composites and for U+0130 before marks of class 1/220, the new exhaustive capital x non-spacing-mark test (444 entries, first "U+0048 U+0331", "U+004A U+030C", ...), and the original property test, which now fails reliably with the added TRICKY code points: Kotest shrank to Arg 0 = U+0130 U+0316 (seed -3270849003055232453)
  implication: the tests reproduce the CI failure deterministically and name the minimal counterexample

- timestamp: 2026-12-01T10:20:00Z
  checked: green phase and mutants (scratchpad/idem/mutants.py swaps one mutant into CourseName.kt, runs CourseNameTest, restores)
  found: fixed source 26/26 pass (exhaustive test 2.2 s). M0 revert to HEAD: 4 fail (bug returns). M1 drop the second NFKC: 4 fail. M2 lower-case before the first NFKC: 2 fail (new compatibility-capital test and the property). M3 drop the first NFKC: 2 fail. Restored source: 0 fail
  implication: every mutant at the fix site is killed; revert-and-reconfirm passes

- timestamp: 2026-12-01T10:40:00Z
  checked: verify-touched-modules gate, first pass
  found: :contracts-kernel:detektTest flagged ImplicitDefaultLocale on the new "U+%04X".format(it) helper - fixed with format(Locale.ROOT, it); spotlessApply re-wrapped that line; Vale flagged "precomposed", "tonos", "ypogegrammeni" and the pronoun-like "I" in ADR-0022 - reworded (no vocabulary or config change). After the fixes: ./gradlew :contracts-kernel:check :contracts-events:check :tooling:architecture:architectureTest spotlessCheck checkAdrs BUILD SUCCESSFUL; vale, typos, reuse lint, editorconfig-checker and scripts/format-staged.sh clean on the changed files. Docker (colima) was stopped and was started for :command-service:check
  implication: module gates pass for the kernel and events modules; command-service and coverage gates are running

- timestamp: 2026-12-01T11:00:00Z
  checked: mise x -- ./gradlew :contracts-kernel:check :contracts-events:check :command-service:check :tooling:architecture:architectureTest checkAdrs spotlessCheck :koverVerify :checkCoverageTiers --console=plain (Docker up), then CourseNameTest 10 times with --rerun (fresh Kotest seeds)
  found: BUILD SUCCESSFUL in 1m 10s; command-service test 181/0 failures, componentTest 13/0, integrationTest 30/0; koverVerify and checkCoverageTiers pass; 10 of 10 reruns of CourseNameTest pass
  implication: no adjacent regression; the property test is stable with the fix

- timestamp: 2026-12-01T08:56:00Z (system clock; earlier entries in this file carry estimated times that run ahead of it)
  checked: scratchpad/verify.log task lines and the JUnit XML under build/test-results of every gated suite
  found: the final gate run executed :command-service:test, :componentTest, :integrationTest, :serialization-jackson:test, the command-service detekt tasks, spotlessPrettierCheck, checkAdrs, koverVerify (kernel, events, command-service, root) and checkCoverageTiers; :contracts-kernel:test and :tooling:architecture:architectureTest were UP-TO-DATE, so their results come from the first-pass run on the same inputs. XML totals, all with 0 failures, 0 errors and 0 skipped - contracts-kernel test 26, command-service test 181, componentTest 13, integrationTest 30, serialization-jackson test 38, architectureTest 118. The latest CourseNameTest XML (08:54:59Z) is newer than verify.log (08:53Z), which matches the later 10x --rerun
  implication: the recorded adjacent_tests pass is backed by the build outputs; guardrail_verdict accepted stands, with Qodana still due on the committed HEAD

- timestamp: 2026-12-01T09:10:00Z (system clock)
  checked: scratchpad/fu/Sigma.java (copy of the fixed pipeline, JDK 25.0.5.1) - the oracle f(capital+mark) == f(capital.lowercase(ROOT)+mark) over 1 460 capitals x 2 020 non-spacing marks, and the sigma examples for the ADR limit
  found: 0 non-idempotent pairs; mismatches against the lower-case spelling only for capital U+03F9 (all 2 020 marks), none for any other capital. f("ΑΣ") = "ας" (U+03B1 U+03C2), f("Ασ") = "ασ" (U+03B1 U+03C3), f("Ας") = "ας"; NFKC(U+03F9) = U+03A3 -> f = σ U+03C3, lowercase(U+03F9) = U+03F2 and NFKC(U+03F2) = ς U+03C2; f("Straße") = "straße", f("STRASSE") = "strasse"
  implication: the stated oracle holds with exactly one named exception (U+03F9), and the ADR examples for the "lower casing is not case folding" limit are correct on the pinned JDK

- timestamp: 2026-12-01T09:11:00Z (system clock)
  checked: follow-ups 1-3 applied - CourseNameTest exhaustive test renamed "every capital followed by every non-spacing mark is idempotent and the same name in lower case", now collects two lists in one pass (changedAgain, unlikeLowerCase) and excludes only CAPITAL_LUNATE_SIGMA_SYMBOL = 0x03F9 (KDoc names the ADR-0022 limit) from the lower-case oracle; helper Int.toText() added. ADR-0022: Considered Options bullet (old line 67), Decision Outcome "Chosen options" (old line 75) and the chosen-option heading (old line 174, now 179) give NFKC, Locale.ROOT lower case, NFKC again, collapse, trim; "No ICU4J" now states the limit and adds the final sigma (ΑΣ -> ας, Ασ -> ασ) and U+03F9; Confirmation names the new oracle and the U+03F9 exception. spotlessApply re-wrapped the new KDoc
  found: git grep finds no other description of the old order outside .planning/.claude (KDoc, create-course.md and ADR bullets already current)
  implication: tests and docs now state the stated oracle and the accepted limit consistently

- timestamp: 2026-12-01T09:13:00Z (system clock)
  checked: scratchpad/fu/oracle_mutants.py - runs only the exhaustive test with one mutant at a time, restores the file
  found: O1 (test without the U+03F9 exclusion) fails at the unlikeLowerCase assertion (line 239), every listed entry starts with U+03F9; O2 (function lower-cases with Locale "tr") passes idempotence and fails only at the unlikeLowerCase assertion (entries start with U+0049); O3 (function reverted to HEAD) fails at changedAgain (line 238), entries start with U+0048, U+004A, U+0054, U+0057, U+0059, U+0124, U+0130; restored source and test pass. Single-code-point check (scratchpad/fu/Single.java): of 1 460 capitals only U+03F9 has a key different from its lower-case spelling
  implication: the new assertion is load-bearing (it alone kills O2, which idempotence misses), and the exclusion is exact - it hides U+03F9 and nothing else

- timestamp: 2026-12-01T09:15:00Z (system clock)
  checked: touched-module gates on the final content - mise x -- ./gradlew :contracts-kernel:check :contracts-events:check :command-service:check :tooling:architecture:architectureTest checkAdrs spotlessCheck :koverVerify :checkCoverageTiers --console=plain (run 1 after the edits; run 2 after the mutant run, same content); CI lint steps editorconfig-checker, reuse lint, typos over git ls-files plus the debug file, vale over git ls-files '*.md'; scripts/adr/shape-check.sh on ADR-0022; CR check on the five files; :contracts-kernel:test --rerun x5
  found: run 1 BUILD SUCCESSFUL (executed :contracts-kernel:compileTestKotlin, detektTest, staleSuppressionVariantsTest, test 26/0 failures with the exhaustive test at 5.5 s, koverVerify, architectureTest, checkAdrs, spotlessKotlinCheck; command-service test/componentTest/integrationTest, serialization-jackson test, spotlessPrettierCheck and checkCoverageTiers UP-TO-DATE on inputs unchanged since the 08:5x passing run; spotlessPrettier ran in the preceding spotlessApply on the same ADR content). Run 2 BUILD SUCCESSFUL with :contracts-kernel:test FROM-CACHE, which shows the restored content is byte-identical to run 1. editorconfig-checker exit 0, reuse 929/929 compliant, typos exit 0, vale 0 errors/0 warnings in 61 files, shape-check PASS, no CR, 5 of 5 reruns 26 tests 0 failures 0 errors
  implication: every applicable gate of verify-touched-modules sections 2 passes on the content to be committed; Qodana (section 3) is still due on the committed HEAD in archive_session

- timestamp: 2026-12-01T09:16:00Z (system clock)
  checked: docs/templates/adr.md front-matter rules
  found: "date: ... the day the decision was last updated. An update note under More Information and a new date go together." ADR-0022 date is already 2026-12-01; the normalisation order is a decision detail this fix changes, and the existing update notes of 2026-11-30/2026-12-01 each say "changed no decision". No update note was added for this fix (outside the author's follow-ups 1-3)
  implication: open question for the author at the checkpoint - add an update note under More Information for this fix or not; not acted on

- timestamp: 2026-12-01T09:27:00Z (system clock)
  checked: ADR-0022 update note added as the last More Information bullet ("The update of 2026-12-01 (debug session course-name-not-idempotent) changed the normalisation order ..."); front-matter date already 2026-12-01, so no date change. Gates: mise x -- ./gradlew checkAdrs spotlessCheck (checkAdrs and spotlessPrettierCheck executed, BUILD SUCCESSFUL), scripts/adr/shape-check.sh on ADR-0022 (shape: PASS, all 6 checks), vale on ADR-0022 (0 errors, 0 warnings, 0 suggestions), typos on ADR-0022 and this file (exit 0), editorconfig-checker on ADR-0022 (exit 0); every line at most 120 characters
  found: all doc gates pass on the final ADR content
  implication: the author's ADR request is done; archive_session can commit

## Prevention

five_whys:
  - branch: code
    chain: "f(f(x)) != f(x) -> pass 2's NFKC changed pass 1's output -> pass 1 ended with a case mapping, whose output is not guaranteed NFKC -> the pipeline was designed against white space and Cf interactions (U+0085, U+200B), and the case-mapping-vs-normal-form interaction was never enumerated -> the design record cited no reference for the order of case mapping and normalisation (Unicode section 3.13 compatibility caseless match and RFC 8266 / RFC 8264 section 7 both address it)"
    actionable: "normalise on both sides of a case operation; KDoc and ADR-0022 now state why each step sits where it is"
  - branch: data/test
    chain: "CI failed only intermittently -> the property generator ANY_TEXT draws from the whole code point range, so a capital followed by one of the few affected marks is rare -> the TRICKY list held U+0130 but no mark of a lower canonical class and no Greek capital with tonos -> random property tests over a huge domain do not reliably hit two-code-point interactions"
    actionable: "a deterministic exhaustive test over the interacting class (every capital x every non-spacing mark) plus the minimal counterexamples in TRICKY"
why_not_caught: "the idempotence property test existed and was the right gate, but its generator sampled the interacting inputs too rarely to fail on the PR that introduced the order (Phase 2/3); no deterministic test covered capital + combining mark pairs, and the ADR-0022 design notes reasoned about the order only against white space (U+0085) and format characters"
recurrence_guard: "CourseNameTest (backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseNameTest.kt) - `every capital followed by every non-spacing mark is idempotent and the same name in lower case` (deterministic, 1 460 x 2 020 pairs, U+03F9 excluded by name), `the dotted capital I lower-cases to marks in canonical order, whatever the class of the mark after it`, `a capital spelling is the same name where only the lower case has a precomposed letter`, `a compatibility character that NFKC turns into a capital letter is lower-cased`, and U+0316, U+0331, U+0386 added to the TRICKY list of `normalisation is idempotent for every generated string`; all verified passing (26/26) and killing mutants M0-M3, O2, O3. KB pattern: any pipeline that mixes a case mapping with Unicode normalisation must normalise after the case mapping; test idempotence exhaustively over capital x combining mark, not only by random sampling"

## Resolution

root_cause: normalizeCourseName lower-cased with Locale.ROOT after its only NFKC step, and lower-casing NFKC text does not always give NFKC text - U+0130 expands to i + U+0307 ahead of a combining mark of a lower canonical class (breaking canonical order), and letters such as H+U+0331, J+U+030C, T+U+0308, W/Y+U+030A and Greek capitals with tonos + U+0345 have a precomposed form only in lower case. A second call's NFKC therefore reordered or composed the first result (not idempotent), and a capital spelling and its lower-case spelling produced different uniqueness keys. The CI property test caught it only intermittently because ANY_TEXT rarely generated a capital followed by one of the affected marks.
fix: normalizeCourseName now runs Cf drop -> NFKC -> lowercase(Locale.ROOT) -> NFKC -> white space collapse -> trim (a second NFKC after lower-casing; the white space rules moved last so they act on the final text). KDoc, ADR-0022 (normalisation order, a new "Lower casing sits between two NFKC passes" bullet, Confirmation) and docs/event-model/create-course.md describe the new order. CourseNameTest gains example tests for the lower-case-only composites, U+0130 before marks of class 1/220/230/240, compatibility characters that NFKC turns into capitals, an exhaustive test over every capital x every non-spacing mark that asserts idempotence and the stated oracle f(capital+mark) == f(capital.lowercase(ROOT)+mark) (U+03F9 excluded by name as the accepted ADR-0022 limit), and three TRICKY code points (U+0316, U+0331, U+0386) for the property generator. Specialist follow-ups 2-3: ADR-0022 Considered Options, Decision Outcome and the chosen-option heading give the new order, and "No ICU4J" names the final sigma and U+03F9 limits. Per the author decision, no migration (nothing persisted); optional follow-ups 4-5 not applied (author decision). Per the author's confirmation, ADR-0022 More Information gains the update note of 2026-12-01 (debug session course-name-not-idempotent) on the changed normalisation order.
oracle_type: specified (D-13/COURSE-02: a name differing only in case is the same name; expected key values from the Unicode data) plus metamorphic (idempotence f(f(x)) == f(x))
minimized_counterexample: U+0130 U+0316 (Kotest shrink, seed -3270849003055232453); original CI inputs not logged
verification:
  target_test: { result: pass, note: "26/26 after follow-ups; exhaustive test 5.5 s" }
  mutation_check: { result: pass, tool: manual mutants (no Stryker/PIT for Kotlin in this repo), mutant_killed: [M0 revert, M1 drop second NFKC, M2 lower-case first, M3 drop first NFKC, O2 Turkish lower casing (killed only by the new lower-case oracle), O3 revert (exhaustive test)], exclusion_check: "O1 test without the U+03F9 exclusion fails with U+03F9 entries only" }
  no_op_deletion: { result: pass, deletion_justified_by_rca: n/a - the diff adds a normalisation step and moves lower-casing; no behaviour deleted }
  adjacent_tests: { result: pass, suites_run: [":contracts-kernel:check", ":contracts-events:check", ":command-service:check (test 181, componentTest 13, integrationTest 30)", ":tooling:architecture:architectureTest", "checkAdrs", "spotlessCheck", ":koverVerify", ":checkCoverageTiers", "vale", "typos", "reuse lint", "editorconfig-checker", "scripts/adr/shape-check.sh ADR-0022"], rerun_after_follow_ups: "2026-12-01T09:15Z, BUILD SUCCESSFUL on the final content" }
  stability: { result: pass, runs: "CourseNameTest x10 with --rerun before the follow-ups and x5 after; harness 200 M random strings, 0 failures" }
  qodana: { result: pass, command: "mise x -- scripts/qodana.sh", head: b8f7636, exit: 0, problems: 0, note: "run on branch gsd/phase-4-course-name-idempotence after the fix commit f88e7da and the session/KB commits 5ed606b, b8f7636; no finding, so no fix" }
  head_gates: { result: pass, head: b8f7636, commands: ["mise x -- ./gradlew :contracts-kernel:check :contracts-events:check :command-service:check :tooling:architecture:architectureTest checkAdrs spotlessCheck :koverVerify :checkCoverageTiers --console=plain (BUILD SUCCESSFUL)", "mise x -- ./gradlew :tooling:architecture:architectureTest --rerun --console=plain (BUILD SUCCESSFUL, 118 tests, 0 failures)"] }
  human_verify: { result: confirmed, by: author, timestamp: "2026-12-01T09:25:00Z (system clock)" }
  revert_and_reconfirm: { result: pass, bug_returned_on_revert: true, fixed_on_reapply: true }
  guardrail_verdict: accepted
files_changed:
  - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseName.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseNameTest.kt
  - docs/adr/0022-valid-by-construction-command-values.md
  - docs/event-model/create-course.md

## Specialist Review

- timestamp: 2026-12-01T09:03:04Z (system clock)
  specialist_hint: general (engineering:debug guidance; read-only reviewer, scratch check in scratchpad/review/Review.java, JDK 25.0.5)
  verdict: SUGGEST_CHANGE - the normalizeCourseName change itself is correct; the follow-ups are a test oracle gap and stale ADR wording
  idempotence: confirmed by construction for the white space stage (every (?U)\s and Kotlin-trim character is ccc 0, NFKC_QC=Yes and in no canonical composition, so it is a normalisation boundary on both sides; a run always collapses to one U+0020, so no starter is removed between marks). Two premises rest on Unicode data, not structure - NFKC and lower-casing never yield a Cf code point (0 do), and NFKC(lowercase(NFKC x)) is lower-case stable (0 single code points fail) - so KDoc/ADR should say the full-range tests recheck them on every JDK/Unicode upgrade. Independent rerun: 1 460 capitals x 2 020 non-spacing marks and x 481 spacing/enclosing marks, 0 failures
  standards: the shape matches RFC 8266 (PRECIS Nickname: toLowerCase then NFKC, explicitly not idempotent; RFC 8264 section 7 says reapply until stable) and Unicode section 3.13 compatibility caseless match (normalise on both sides of the case operation); a fixed reasoned second pass beats reapply-until-stable; citing both in ADR-0022 would ground the double NFKC. Only ICU4J NFKC_Casefold is idempotent by definition; lower-casing without a new dependency is sound and is RFC 8266's choice
  suggested_changes:
    - "CourseNameTest.kt:219-232: the exhaustive loop checks only idempotence; also assert the stated oracle f(capital+mark) == f(capital.lowercase(ROOT)+mark), excluding U+03F9 by name as the documented limit (all 2 020 remaining mismatches come from U+03F9)"
    - "ADR-0022 lines 67, 75, 174 still name the chosen option 'NFKC, collapse, trim and Locale.ROOT lower case'; update to NFKC, lower case, NFKC, collapse, trim"
    - "ADR-0022 line 120 names only Strasse/STRASSE for 'lower casing is not case folding'; add the context-sensitive final sigma (f(\"ΑΣ\") = \"ας\" but f(\"Ασ\") = \"ασ\") and U+03F9"
    - "optional: widen the exhaustive mark filter to NON_SPACING_MARK + COMBINING_SPACING_MARK + ENCLOSING_MARK (about 25% more runtime; musical-symbol marks from U+1D165 have ccc 216/226); keep marks.toList()"
    - "optional: CourseName.kt:34 'surrounding white space is removed' - Kotlin trim() also strips U+001C..U+001F (harmless: inert starters, and CourseName refuses control characters)"
  separate_finding (outside this defect, decide before any value is persisted): default-ignorable code points that are not Cf pass both the type and the key - U+034F, variation selectors U+FE00..U+FE0F and U+E0100.., U+180B..U+180D, U+17B4/U+17B5, Hangul fillers U+115F, U+1160, U+3164, U+FFA0 - so f("Math" + U+FE0F) != f("Math") and CourseName.of(U+3164) is accepted as a blank-looking name, contradicting ADR-0022 line 111 ("invisible characters are dealt with")

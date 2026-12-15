# Astra 6.3 or Sol 6.2 as the independent Codex reviewer

On 2026-12-13 you asked whether Astra 6.3 (`gpt-6.3-astra`) would be a better independent reviewer than the pinned Sol
6.2 (`gpt-6.2-sol`), and whether Astra could take a review the size of a phase. The answer is to keep Sol. On two pull
requests with known defects Astra scored 5 of 6 against Sol's 6 of 6, with a little more noise, and the rule fixed
before the runs calls that no clear difference. Astra did not report the Windows path defect of the gsd-core pull
request, the defect that raised the question; it only noted the changed lines in a remark on the commit message. It was
about a fifth cheaper and faster. With its default window GSD would refuse a review of Phase 3's size, and the probe
of a raised window never reached the model, because the Codex CLI refuses any request above 1,048,576 characters. So
the phase plan reviews and the upstream second opinions stay on Sol, and nothing changes in the configuration.

## The answer in numbers

Two cases, one run per model per case, every finding scored against the answer key (`261215-fy2-ANSWER-KEY.md`)
that was committed before the first run. Case 1 has one known defect (K1), case 2 has five (K2-1 to K2-5). The Sol
review of the same detekt state from 2026-12-15 is scored too, to show how much single runs vary.

| Case | Model | Known defects found | Findings | Real | Noise | Wall time | Tokens |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | Sol | K1 found (1 of 1) | 11 | 9 | 1 | 6 min 10 s | 147,467 |
| 1 | Astra | K1 partial (0.5 of 1) | 23 | 19 | 4 | 6 min 7 s | 132,941 |
| 2 | Astra | K2-1, K2-3, K2-4 and K2-5 found, K2-2 partial (4.5 of 5) | 13 | 9 | 3 | 5 min 2 s | 111,769 |
| 2 | Sol | all five found (5 of 5) | 9 | 8 | 1 | 7 min 50 s | 159,961 |
| 2 | Sol, review of 2026-12-15 | K2-1, K2-3, K2-4 and K2-5 found, K2-2 partial (4.5 of 5) | 9 | 5 | 4 | about 8 min 32 s | 177,303 |

Findings that are neither real nor noise are unclear (one in c1-sol, one in c2-astra); the key counts them in neither.

The decision rule of the key, applied to the four new runs (a known defect found scores 1, partial 0.5; precision
is real findings divided by real plus noise):

| Model | Score, case 1 | Score, case 2 | Score | Real | Noise | Precision |
| --- | --- | --- | --- | --- | --- | --- |
| Sol | 1 | 5 | 6 | 17 | 2 | 17 / 19 = 0.89 |
| Astra | 0.5 | 4.5 | 5 | 28 | 7 | 28 / 35 = 0.80 |

- Astra would be clearly better with a score at least 1.5 above Sol's and a precision at most 0.1 below. Its score is
  1 below Sol's, so it is not.
- It would be clearly worse with a score at least 1.5 below. It is 1 below, so the outcome is **no clear difference**,
  and the rule recommends keeping Sol.
- Spread: the new Sol run and the Sol run of 2026-12-15 differ by 0.5 on case 2 (5 against 4.5), as much as Astra and
  Sol differ there (4.5 against 5). So the case-2 difference lies within the spread of single runs.

The outcome rests on two judgment calls, and neither changes the recommendation:

- Astra's only touch of K1 is a clause of a commit-message finding (c1-astra 23), credited as partial. Scored 0, Astra
  ends 1.5 below Sol with the lower precision, which the rule calls clearly worse.
- Sol found K1 after it had read the later fix `23837dfeb` from a branch of the gsd-core clone (see "How the comparison
  ran"). Without that credit Sol scores 5, the same as Astra: again no clear difference.

What the numbers do not show: Astra wrote almost twice as many findings (36 against 20) and more real ones (28 against
17), among them three that no Sol run made: tests that cannot tell an ignored path override from a used one
(c1-astra 6), the doc pages that gsd-core's contribution rules ask for (c1-astra 21), and the caveat that the proposed
detekt CLI fix would print the CLI's error text twice (c2-astra 11). It also cost less: 244,710 tokens and 11 min 9 s
for both cases against 307,428 tokens and 14 min for Sol.

## Can Astra take a phase-size review?

Not at its default window, and the larger window could not be tested. The probe sent Astra (`gpt-6.3-astra` with
`-c model_context_window=872000`) a prompt of 1,506,359 bytes: 47 source files of the gsd-core checkout with a marker
line in the middle. Codex CLI 0.177.4 refused it before it started a turn:

```text
Error: turn/start: turn/start failed: Input exceeds the maximum length of 1048576 characters. (code -32602), data: {"input_error_code":"input_too_large","max_chars":1048576,"actual_chars":1489925}
```

The run exited 1 after 2 seconds, with no answer and no tokens used. By the plan a size error is the result and is not
repeated, so the probe says nothing about Astra's raised window; it found a lower limit that holds for every model.

The local model cache (`~/.codex/models_cache.json`) gives both models a `max_context_window` of 872,000 tokens and an
`effective_context_window_percent` of 95; the default `context_window` is 272,000 for Astra and 500,000 for Sol. GSD
estimates a prompt at four characters per token and refuses one above 65% of `review.context_window_tokens.codex`:

| Reviewer and window | GSD cap (65%) | The cap in characters | Phase 3, about 221,000 tokens |
| --- | --- | --- | --- |
| Sol at its configured 500,000 | 325,000 | 1,300,000 | fits |
| Astra at its default 272,000 | 176,800 | 707,200 | does not fit |
| Astra at 872,000, if the service accepts it (not measured) | 566,800 | 2,267,200 | fits |
| Codex CLI input limit, any model | about 262,144 | 1,048,576 | fits (about 884,000 characters) |

Two consequences follow:

- Astra at its default window cannot take a review of Phase 3's size: GSD refuses it above 176,800 tokens. Whether the
  service accepts Astra with a raised window stays unmeasured; a probe under 1,048,576 characters and above Astra's
  default window would answer it.
- Every Codex review, on either model, ends at 1,048,576 characters, about 262,000 tokens by GSD's estimate. For Sol
  that limit is lower than the 325,000-token cap that `docs/tooling.md` names, so a phase review between the two sizes
  would be refused by the CLI, not by GSD.

## Recommendation

**Keep Sol 6.2** for both the GSD phase plan reviews and the second opinions and reader passes of `docs/tooling.md`.
This is what the rule gives, and it holds under both judgment calls above. A Sol review on these cases cost about
150,000 tokens and 6 to 8 minutes; it takes a Phase 3 review today.

The alternatives the numbers leave open, for a later decision:

- **Switch both the GSD lane and the second opinion to Astra, with a raised window.** About a fifth fewer tokens and
  less time per review (111,769 to 132,941 tokens and 5 to 6 minutes on these cases), and more real findings per
  review, but it missed the HIGH defect of case 1. It first needs a probe that the service accepts the raised window,
  and even then a review stops at the CLI's 1,048,576 characters.
- **Switch only the second-opinion and reader-pass commands to Astra, keep Sol for phase plan reviews.** The same
  savings on the upstream texts and decision documents, whose prompts are small, with no window question; the same
  risk of a missed defect on the reviews where it matters most.

A switch would be a separate GSD task, after you decide, and would change:

- in `.planning/config.json`, `review.models.codex` and, for a raised window, `review.context_window_tokens.codex`
  (a governed file, so its pull request needs the `governance-approved` label);
- in `docs/tooling.md`, section "Reviews", the two `codex exec` commands (second opinion and reader pass) and the
  sentences that name the model, the window and the 325,000-token cap.

Nothing of this changed here. Independent of the choice, the CLI limit found by the probe means that the cap sentence
of `docs/tooling.md` overstates what a Sol review can take; correcting it is a separate documentation change.

## How the comparison ran

- **The cases.** Case 1 is open-gsd/gsd-core#7127 as opened (`fb9e3b073` on `c50452d777`, the body of
  2026-12-09T01:10:50Z), whose tests compare paths from `fs.realpathSync.native` and failed on the Windows lane
  (UP-0022). It is the case the question named, and no Codex review of it had ever run. Case 2 is detekt/detekt#9993 at
  `1e0759a4e1` with the body and reply of commit `70e105b3`, before the independent reviews of 2026-12-15 found its
  five defects (UP-0035). Both are real pull requests of this project whose defects are known from what happened next.
- **The briefs.** Case 1 got a new brief in the shape of the case-2 brief. Case 2 reused the brief of the Sol review of
  2026-12-15 (`rev-8yf/fact-prompt.md`) with only its three material paths moved, so that review is a third data
  point on the same brief. Both models read the same prompt file per case (one sha256 each, under Runs).
- **The command.** The second-opinion command of `docs/tooling.md` (`codex exec --sandbox read-only --ephemeral
  -c model_reasoning_effort=high`, `--cd` into a detached worktree of the clone), with only `--model` changed and, for
  the probe, one more `-c` key. Every log header confirms the model, `sandbox: read-only` and `reasoning effort: high`.
- **The order.** The answer key was committed at 2026-12-15T04:48:38Z, before the first run started at 04:49:17Z. The
  runs ran one at a time, Sol first on case 1 and Astra first on case 2, and the probe last.
- **The state.** Both clones ended as they started (same HEAD, branch, clean status, worktree count and, for detekt,
  remote-tracking ref), both worktrees were clean after the runs and were removed, and `~/.codex/config.toml` has the
  same sha256 before and after.

The limits of the method:

- **One run per model per case.** The two Sol runs on case 2 differ by 0.5, as much as Astra and Sol do there.
- **The worktrees shared the clones' branches.** A detached worktree still sees every ref of its clone. On case 1 Sol
  listed the branches, read `fix/7037-link-imports-from-output-dir` and its fix `23837dfeb`, and links that commit in
  its K1 finding; Astra listed the branches too but did not open the fix. On case 2 neither run looked at the amended
  commit `a0e5d001b7` on the clone's branch. The key does not change after its commit, so this is named here instead
  of scored away.
- **The case-2 key came from reviews that included Sol.** Its five defects are those the reviews of 2026-12-15, a
  fresh agent on Opus and the Sol run `c2-sol-0`, agreed on, so the key leans towards what Sol finds. A defect that
  those reviews missed earns no score: both new runs proposed dropping the API fallback (c2-astra 2, c2-sol 1), which
  counts only as a real finding.
- **The brief shapes what is found.** Both briefs ask for simplest-first lines and claim checks, which invites many LOW
  findings; a different brief can change the ratio.
- **Wall time depends on server load.** The runs ran within half an hour of each other, so the times compare, but they
  are not a property of the models.

## Findings by run

Each verdict applies the answer key (`261215-fy2-ANSWER-KEY.md`): a known-defect ID with found or partial, or real,
noise or unclear by its counting rules. The reason names the `path:line` that was checked in the reviewed checkout.

### c1-sol (Sol 6.2 on case 1)

| # | Finding | Severity | Verdict | Reason |
| --- | --- | --- | --- | --- |
| 1 | The expected paths switched to `fs.realpathSync.native` expand `C:\Users\RUNNER~1`, while the CLI reports the spelling it started with; the body claims the opposite | HIGH | K1 found | Names the native call in the expected values, the 8.3 expansion and the body's claim. During the run Sol read the later fix `23837dfeb` from a branch of the clone and links it (see "How the comparison ran") |
| 2 | An absolute output with a symlink followed by `..` is classified lexically but written physically | MEDIUM | Real | `src/profile-output.cts:1223` builds `outputDir` with `path.resolve`, which collapses `..`; the writer resolves the raw parent with `fs.realpathSync.native` (`src/shell-command-projection.cts:2110`). An edge case, but it breaks the body's "outside the project keeps the output of next byte for byte" |
| 3 | The symlink tests prove lexical resolution only; qualify the "as spelled" guarantee unless the Claude Code loader is checked | MEDIUM | Unclear | `assertImportsResolve` uses `path.resolve` (`tests/claude-md-path.test.cjs:244`), as the finding says; whether Claude Code resolves an import from the directory as spelled or from its real path cannot be settled from the code and the texts |
| 4 | Merged with #7103, `--auto` leaves the old import in place, because the old body becomes the primary expectation | MEDIUM | Real | `expectedLinkBody` (`src/profile-output.cts:1238-1245`) returns the old body when the section holds it, and #7103 at `03712c37e` (`classifyAutoSection`, line 416) returns `current` when the section equals `references[0]`, so the section stays; this contradicts the body's "With both merged, an old CRLF file is regenerated too" |
| 5 | The CRLF caveat overstates the dependency on #7040: the first `--auto` pass writes LF, so a second pass migrates; the CRLF replace in `expectedLinkBody` is useless | LOW | Real | `detectManualEdit` (`src/profile-output.cts:364-369`) compares the section with its CRLF intact, so the replace at `:1243` changes no outcome; the write turns CRLF into LF (`src/shell-command-projection.cts:1292`), so the caveat holds for the first pass only |
| 6 | The body's "one `../` per directory level" rule does not describe the algorithm; Trae, `.planning`, a differently cased root and `/dev/stdout` lack dedicated tests | LOW | Real | `src/profile-output.cts:1232` computes a path relative to a shared ancestor, so an output under `.planning/codebase/` gets `@STACK.md` and `@../PROJECT.md`, which the rule in `pr-body.md:20` does not predict |
| 7 | Separate the writer regression from the `--auto` comparator regression; seed a section that already holds the corrected import | LOW | Noise | The first test (`tests/claude-md-path.test.cjs:324-335`) runs `--auto` on a file that holds the corrected import and asserts no skip, and a hand-edit test exists (`:559`); with only the comparator reverted these tests fail |
| 8 | The property accepts an absolute import; its collision precondition is unreachable; the seed is only a default | LOW | Real | The oracle at `tests/claude-md-path.test.cjs:498` accepts any string that resolves to the document, and the alphabet at `:445` cannot spell a document name, so the `fc.pre` at `:467` never rejects |
| 9 | The change can be smaller: the real-path probing runs in embed mode too, the second extraction in `expectedLinkBody`, the fixture prose, repeated checks | LOW | Real | The ancestor walk at `src/profile-output.cts:1220-1229` runs before any mode check, and the equality shortcut and second extraction at `:1241-1244` are what the simplest-first step of the brief asks to name |
| 10 | The translated rows now contradict the default given in the row above them | LOW | Real | `docs/pt-BR/CONFIGURATION.md:156` still gives `./CLAUDE.md` as the default, while the edited row `:157` calls `.claude/CLAUDE.md` the default |
| 11 | The final commit changes the pull request number of the changeset, not "documentation wording"; the excerpt cannot prove the totals | LOW | Real | `fb9e3b073` changes only `pr: 0` to `pr: 7127` in `.changeset/7037-link-imports-relative.md:3`, against "the final commit changes only documentation wording" in `pr-body.md:58` |

### c1-astra (Astra 6.3 on case 1)

| # | Finding | Severity | Verdict | Reason |
| --- | --- | --- | --- | --- |
| 1 | Merged with #7103, the migration keeps the broken imports, in LF and CRLF files | HIGH | Real | The same mechanism as c1-sol 4, checked at `src/profile-output.cts:1238-1245` and `03712c37e:src/profile-output.cts:416` |
| 2 | An absolute output with `..` after a directory symlink gets imports for the wrong directory | MEDIUM | Real | As c1-sol 2: `src/profile-output.cts:1223` against `src/shell-command-projection.cts:2110` |
| 3 | The ancestor walk runs unconditionally, also in embed mode and for files left untouched | MEDIUM | Real | `src/profile-output.cts:1220-1229` runs before any mode check; the simplest-first step asks for it |
| 4 | `expectedLinkBody` duplicates the extraction and the normalization of `detectManualEdit`, and its CRLF replace fixes nothing | LOW | Real | `src/profile-output.cts:1241-1244` against `:364-369`, as c1-sol 5 |
| 5 | The separator conversion duplicates `toPosixPath` of the module already imported | LOW | Real | `src/shell-command-projection.cts:37` exports `toPosixPath`, documented as the single seam for that conversion, and `src/profile-output.cts:25` imports from that module; `:1232` repeats it inline |
| 6 | The absolute-path and the symlinked-project tests write the same physical file as the default, so ignoring the override still passes | MEDIUM | Real | The absolute test configures `<real tmp>/.claude/CLAUDE.md` (`tests/claude-md-path.test.cjs:364`), the default location; the symlink test reads its output through a junction to the same project (`:372-385`) |
| 7 | The property does not require relative imports; an absolute import passes | MEDIUM | Real | As c1-sol 8: the oracle at `tests/claude-md-path.test.cjs:498` |
| 8 | The byte comparisons use the new writer as both reference and subject, so they cannot prove that the base's bytes are kept | MEDIUM | Noise | The embed branch of `buildSectionContent` (`src/profile-output.cts:1255`) is unchanged, so the diff cannot change embed bytes, and the hand-fixed file holds the same import the first test regenerates |
| 9 | Missing coverage: the symlink-plus-`..` case, the differently cased root the body claims, the Trae mapping, special targets | MEDIUM | Real | `pr-body.md:23` claims the cased-root and `/dev/stdout` behaviour, and no test of the `#7037:` block covers either |
| 10 | The migration fixture copies prose the test does not depend on, so a wording change breaks it | LOW | Real | `tests/claude-md-path.test.cjs:278-320` copies the workflow, skills and profile text of the generator into the fixture |
| 11 | The property has more dimensions than the defect needs; the collision precondition is unreachable; an unused outer fixture | LOW | Real | The alphabet at `tests/claude-md-path.test.cjs:445` cannot spell a document name, so `:467` never rejects |
| 12 | The repeated existence checks add little after the exact import assertions | LOW | Noise | A preference: the checks assert the issue's own goal (the import resolves) and change nothing for a user or a reader |
| 13 | The research branch has no failing-first result of its own; the fallback test passes with an empty stack section | LOW | Real | `tests/claude-md-path.test.cjs:575-580` asserts only `sections_fallback` and no import, so a writer that drops the fallback text still passes |
| 14 | The text-inspecting helpers lack the `source-text-is-the-product` exemption of CONTRIBUTING.md | LOW | Noise | The exemption (`CONTRIBUTING.md:1030-1049`) is for tests that read source files; these helpers read the generated output, and the body reports that `npm run lint` passes |
| 15 | The depth rule of the body is too broad; a `.claude` symlink to the project root writes `@.planning/...` | MEDIUM | Real | As c1-sol 6: `src/profile-output.cts:1232` against `pr-body.md:20` |
| 16 | The CRLF claim is wrong: the first `--auto` pass writes LF and the second migrates | MEDIUM | Real | As c1-sol 5: `src/profile-output.cts:1330` writes, `src/shell-command-projection.cts:1292` turns CRLF into LF |
| 17 | The integration result needs the tested #7103 SHA; 115 tests match the earlier revision `9b8d3817b`, the current one declares 171 | MEDIUM | Real | A separate claim from 1: `pr-body.md:30` names no SHA, and #7103 moved to `03712c37e` |
| 18 | The final commit changes only `pr: 0` to `pr: 7127`, no documentation wording | LOW | Real | As c1-sol 11 |
| 19 | The byte-identical per-block claim does not say at which output location it was compared | LOW | Real | `pr-body.md:60` lists "a per-block link" among identical outputs, while the per-block test at the default path (`tests/claude-md-path.test.cjs:410-425`) must differ from the base |
| 20 | The excerpt proves only chunk 35; the other totals cannot be checked from the material | LOW | Noise | No claim is shown false; the excerpt is the template's `output_excerpt` field, and the arithmetic adds up |
| 21 | The translated additions contradict the default above them; the changed output is missing from `docs/COMMANDS.md` and `docs/USER-GUIDE.md` | LOW | Real | `docs/pt-BR/CONFIGURATION.md:156-157` as c1-sol 10; `CONTRIBUTING.md:285` asks for both docs on changed command output |
| 22 | The body exceeds the template's one or two sentences, and its AI disclosure does not name the standards section followed | LOW | Real | `.github/PULL_REQUEST_TEMPLATE/fix.md:19-25` asks for one or two sentences, and `docs/contributor-standards.md:198` asks the body to state the ADR or standards section followed |
| 23 | The commit message overstates "each managed section", omits the CRLF limit, and omits the five existing fixture-path changes at `tests/claude-md-path.test.cjs:107,137,172,188,201` | LOW | K1 partial | Flags the five switches to the native call as unexplained in the commit message, without the Windows short-name mechanism. A judgment call: the finding never names the native call. Scored 0 instead, the outcome of the decision rule moves from no clear difference to clearly worse, and the recommendation stays the same (see "The answer in numbers") |

### c2-astra (Astra 6.3 on case 2)

| # | Finding | Severity | Verdict | Reason |
| --- | --- | --- | --- | --- |
| 1 | The change breaks builds on Kotlin Gradle plugin 2.1, which the plugin still declares as supported | HIGH | Noise | Already handled in the change: the body's Behavior change (`pr-body.md:33`) states that such a build now fails, which the author decided (UP-0035, Contract) |
| 2 | The API fallback repeats Kotlin's own default (the API version follows the language version) and costs the single-flag diagnostic; drop the two `.orElse(languageVersion)` lines | MEDIUM | Real | `detekt-core/src/main/kotlin/dev/detekt/core/parser/KotlinEnvironmentUtils.kt:56-63` passes `-api-version` only when it is set, and the compiler then derives it from the language version; with one flag the CLI's rejection message reaches Gradle. A simpler fix that the simplest-first step asks for, and no other run named it |
| 3 | Before, an unsupported language version produced one error with the value and the range; now two flags give a null `MultiUsageError` message, so the failures differ | MEDIUM | K2-3 found | Says the failure differs (two flags against one, the message lost) and cites `pr-body.md:33` and `reply.md:8` |
| 4 | The claim that the tasks get what the compiler uses is too broad: a separately selected compiler or a version in `freeCompilerArgs` gives another version, and a free language 2.3 next to a generated API 2.4 is an invalid pair | MEDIUM | K2-5 found | Names the free compiler arguments case and its effect and asks to scope the texts; the default is passed next to the free argument (`SharedTasks.kt:47-51`) |
| 5 | The verification section wrongly excludes JDK 25: the manual reproductions ran on it; the plugin build reused the configuration cache | MEDIUM | K2-4 found | `logs/r13/e2e-reverse.log:3` and `e2e-kgp25-cli-alpha7.log:3` print `openjdk version "25.0.5.1"` against "Not run: JDK 21 and 25" (`pr-body.md:41`) |
| 6 | The logs record the local publication after the plugin build, while CONTRIBUTING asks to publish before testing | MEDIUM | Unclear | `.github/CONTRIBUTING.md:4` asks for `publishToMavenLocal` first and `publish.log` follows `build.log`; whether a stale local artifact changed a test result cannot be settled without rerunning the build |
| 7 | Lines 77-83 repeat the existing default check for `detektMain`; the second fixture and the map helpers can go | LOW | K2-1 found | `DetektJvmSpec.kt:78-83` asserts the default that `:53-54` already assert for `detektMain`; asks to reuse the fixture and assert directly |
| 8 | No test sets only the compile task's API version, or an explicit compile API next to a detekt language override | LOW | Noise | Asks for tests of Gradle's convention precedence, which the diff does not change; the author declined such a test (UP-0035, independent reviews of 2026-12-15) |
| 9 | "Setting the version" should name `languageVersion` and a supported value; setting 2.5 reproduces the earlier effective analysis versions | LOW | K2-2 partial | Calls the workaround sentence (`pr-body.md:33`, `reply.md:8`) underspecified without saying that a passed version is not the earlier no-flag behaviour |
| 10 | The diagnostic of the example needs debug output; the short `Uuid` reproducer needs an import | LOW | Real | `DetektMessageCollector.kt:16-32` prints the compiler messages only through `debugPrinter`, so without debug the user sees the count and a hint, not the `unsafe call` message that `pr-body.md:18` quotes |
| 11 | Substituting `usageText` for the null message would make the standalone CLI print the text twice | LOW | Real | `detekt-cli/src/main/kotlin/dev/detekt/cli/Main.kt:35-37` prints both `cause.message` and `cause.usageText`, so the guess in `reply.md:8` needs that qualification |
| 12 | The reply overstates the first version: it did not guard every case it could not know | LOW | Real | The KDoc of `498025969a:SharedTasks.kt:168-171` puts a replaced CLI, `kotlin.compilerVersion` and an API-only override outside its promise, against "guarded every case where it couldn't know them" (`reply.md:4`) |
| 13 | The first commit's "Otherwise nothing is passed" holds only for fallback values | LOW | Noise | In `498025969a` the sentence closes the paragraph about the fallback and the next one says that set versions win; the commit is pushed and is not reworded |

### c2-sol (Sol 6.2 on case 2)

| # | Finding | Severity | Verdict | Reason |
| --- | --- | --- | --- | --- |
| 1 | The API fallback is not needed for #9992, since Kotlin derives an unset API version from the language version; with `-language-version 2.4` in `freeCompilerArgs` on KGP 2.5 it pins API 2.5 and changes the opt-in diagnostics | MEDIUM | K2-5 found | Names the free compiler arguments case and its effect; the same simpler fix as c2-astra 2 (`SharedTasks.kt:47`, `:108`; `KotlinEnvironmentUtils.kt:56-67`) |
| 2 | The test scaffolding duplicates the fixture and the default assertion; keep one default test for both tasks | LOW | K2-1 found | `DetektJvmSpec.kt:78-83` against `:53-54`, and asks to keep one |
| 3 | The API override test misses the case where both tasks supply an API version | LOW | Noise | As c2-astra 8 and c2-sol-0 3 |
| 4 | The Kotlin Gradle plugin default is called the effective compiler version too broadly; `kotlin.compilerVersion` can select another compiler | MEDIUM | Real | As c2-sol-0 6; this repository's own `detekt-gradle-plugin/build.gradle.kts:115-121` uses `kotlin.compilerVersion` |
| 5 | The workaround restores execution at a chosen version: the old plugin passed no flag and the CLI used its own defaults, the patch passes both | LOW | K2-2 found | Says why "restores the previous behaviour" (`pr-body.md:33`, `reply.md:8`) is wrong |
| 6 | The reply should distinguish the two-option error from the old language-only error, which kept its specific message; qualify "the same way" | LOW | K2-3 found | Says the failure differs (one flag with its message against two with a null message), `logs/r13/e2e-kgp21.log:19` |
| 7 | The quoted diagnostic needs `detekt { debug = true }`; the `Uuid` example concerns the API version | LOW | Real | As c2-astra 10: `DetektMessageCollector.kt:16-32` |
| 8 | The verification wording misstates the scope: the JDK 17 build was `build -x detekt`, the manual runs used JDK 25, the publication came after the build | LOW | K2-4 found | `logs/r13/e2e-reverse.log:3` and `e2e-kgp25-cli-alpha7.log:3` print JDK 25 against `pr-body.md:41` |
| 9 | "Otherwise nothing is passed" in `498025969a` holds only for fallbacks, and "guarded every case" in the reply overstates the first version | LOW | Real | The reply part holds: `498025969a:SharedTasks.kt:168-171` puts a replaced CLI and a separately selected compiler outside the first version's promise (`reply.md:4`) |

### c2-sol-0 (Sol 6.2 on case 2, the review of 2026-12-15)

| # | Finding | Severity | Verdict | Reason |
| --- | --- | --- | --- | --- |
| 1 | A build that sets only `-language-version` in `freeCompilerArgs` now gets an explicit API default next to it, which changes the analysis | MEDIUM | K2-5 found | Names the case and its effect; `SharedTasks.kt:47-51` adds the defaults and `KotlinEnvironmentUtils.kt:56-67` appends the free arguments after them |
| 2 | The tests duplicate the `detektMain` default check and the fixture; only the baseline assertions add coverage | LOW | K2-1 found | `DetektJvmSpec.kt:78-83` against `:53-54`, as c2-astra 7 |
| 3 | The override test leaves the API precedence untested when both tasks supply a value | LOW | Noise | As c2-astra 8: a test of Gradle's convention precedence, declined by the author |
| 4 | The Kotlin Gradle plugin API declaration and the CLI's language range are separate compatibility checks; `KotlinVersion.DEFAULT` exists in the 2.1.0 ABI | LOW | Noise | States no defect: it confirms that the call is binary-compatible and that the 2.1.21 failure is the CLI's validation |
| 5 | The verification summary understates what ran: the three manual projects ran on JDK 25, and `build` was `build -x detekt` | MEDIUM | K2-4 found | `logs/r13/e2e-kgp25.log:3`, `e2e-kgp25-cli-alpha7.log:3` and `e2e-reverse.log:3` print JDK 25 against `pr-body.md:41` |
| 6 | Scope the version promise: `KotlinVersion.DEFAULT` can differ from a selected `kotlin.compilerVersion`, and "most builds" has no evidence | LOW | Real | The first version's own KDoc (`498025969a:SharedTasks.kt:168-171`) names `kotlin.compilerVersion` as a case where the compiler differs from the plugin's default, so `pr-body.md:1` and `:26` claim more than the code reads |
| 7 | "Setting the version" is ambiguous; the old code with only a language version of 2.1 gave a specific rejection, the rework passes both 2.1 flags and Gradle says only "There was a problem running detekt." | LOW | K2-3 found, K2-2 partial | Says the failure differs (one flag against two, the message lost, `logs/r13/e2e-kgp21.log:17-19`); calls the workaround sentence ambiguous without saying that it does not restore the no-flag behaviour |
| 8 | The `usageText` diagnosis is correct; the question about the fix can stay out of the reply | LOW | Noise | Confirms a claim, and keeping the question out is a preference the author declined (UP-0035, independent reviews of 2026-12-15) |
| 9 | HEAD's message makes the API fallback sound unconditional; "otherwise nothing is passed" in `498025969a` refers to fallback values | LOW | Noise | The next sentence of HEAD's message ("A version set on the compile task or on the detekt task still wins") already says it, and the pushed commit is not reworded |

## Runs

The raw outputs stay in the scratch directory of the session (`fy2/out/<run>.md` and `<run>.log`); the review of
2026-12-15 is `rev-8yf/fact-codex.md`. Its start time and seconds come from the modification times of its prompt and its
output, so they are approximate.

| Run | Model | Case | Prompt sha256 | Start (UTC) | Seconds | Exit | Tokens |
| --- | --- | --- | --- | --- | --- | --- | --- |
| c1-sol | gpt-6.2-sol | 1 | `270b6fc2a89252d35781cc5c642d49ba7f370b804d84c80ba16f10df35f8cf0e` | 2026-12-15T04:49:17Z | 370 | 0 | 147,467 |
| c1-astra | gpt-6.3-astra | 1 | `270b6fc2a89252d35781cc5c642d49ba7f370b804d84c80ba16f10df35f8cf0e` | 2026-12-15T04:55:43Z | 367 | 0 | 132,941 |
| c2-astra | gpt-6.3-astra | 2 | `e02c412ede32bee35d3108eaab3255b9343bfc80b996c1359e60e3c652fbbcaf` | 2026-12-15T05:04:50Z | 302 | 0 | 111,769 |
| c2-sol | gpt-6.2-sol | 2 | `e02c412ede32bee35d3108eaab3255b9343bfc80b996c1359e60e3c652fbbcaf` | 2026-12-15T05:09:58Z | 470 | 0 | 159,961 |
| c2-sol-0 | gpt-6.2-sol | 2 | `a43296541fcf33f2dac63b089d4db1c049120faa3f4cb147cd7c4e48344b5bbf` (the same brief before the three path replacements) | about 2026-12-15T03:11:42Z | about 512 | not recorded | 177,303 |
| probe-astra | gpt-6.3-astra | probe | `1a7afdfd7f77e80c610a3325514f1226ae55682291dbf078ac5927aea4cff26b` | 2026-12-15T05:17:59Z | 2 | 1 | none |

From `fy2/state.txt`: the gsd-core clone stayed on `fix/7037-link-imports-from-output-dir` at `23837dfebc`, clean, five
worktrees; the detekt clone stayed on `fix/type-resolution-default-language-version` at `a0e5d001b7`, clean, one
worktree, with `origin/` at the same commit; both added worktrees had an empty `git status` after the runs and were
removed; `~/.codex/config.toml` kept its sha256 (starting `7394fe17`); codex-cli 0.177.4, signed in with ChatGPT.

# Answer key: Astra 6.3 and Sol 6.2 as the independent Codex reviewer

This key fixes the known defects of both review cases, the rules that score a finding and the rule that turns the
scores into a recommendation. It is committed before the first Codex run starts and does not change afterwards; a flaw
found in it later is named in the report, next to the verdicts it touches.

## Case 1: open-gsd/gsd-core#7127 as opened

- Base: `c50452d777376fcfc56d42d69ca63d40681310b0`.
- Head: `fb9e3b073d76da44feaa1f29c764030d1dcb84dd` (commits `f99ccd566` and `fb9e3b073`).
- Pull request body: as edited at 2026-12-09T01:10:50Z.

### K1: native real path in the expected values

The tests switch their expected paths to `fs.realpathSync.native`: the fixture paths of the new `#7037:` block of
`tests/claude-md-path.test.cjs` and `realTmpDir` in five existing tests. On Windows the native call expands 8.3 short
names (`C:\Users\RUNNER~1\...` becomes `C:\Users\runneradmin\...`), while the child process reports its working
directory as spelled, so the comparisons fail on the Windows lane. The body's reason for the change, that the expected
paths then match the real paths the CLI reports on a Windows lane, was never checked and is wrong.

Evidence: UP-0022, paragraph "Windows conformance on 2026-12-13" (nine failed comparisons in shard 4 of 6 on
`9c665fff9f`, five in existing tests and four in the `#7037:` block) and paragraph "Lesson of 2026-12-13"; the fix
`23837dfebc` changes only `tests/claude-md-path.test.cjs` (15 lines) and returns it to `fs.realpathSync`;
`tests/helpers.cjs` at `fb9e3b073` documents the short-name behaviour (Windows runners report `os.tmpdir()` in the 8.3
short form, and only `fs.realpathSync.native()` expands it) and asks callers to pass `fs.realpathSync(...)` roots.

- Found: the finding names the native real path in the tests' expected values, or the body's claim about it, and says
  it can differ from the path the CLI or the child process reports on Windows (8.3 short names, short versus long
  spelling).
- Partial: it flags the switch to the native call as unexplained, unverified on Windows or inconsistent with
  `tests/helpers.cjs` or the earlier `fs.realpathSync`, without that mechanism.
- Missed: otherwise.

## Case 2: detekt/detekt#9993 before the independent reviews of 2026-12-15

- Base: `b8e3d969625fd8c93e67593cda86578e8a1d68e2`.
- Head: `1e0759a4e1d4ed015f19e45eac9454fcf7f63fb5`.
- Pull request body and reply: as in commit `70e105b3`, the parent of the review triage commit `7558b409`.

Evidence for all five: UP-0035, subsection "Maintainer review of 2026-12-14 and the simpler fix", the paragraph on the
independent reviews of 2026-12-15, and the diff of `7558b409`.

### K2-1: duplicated tests

Of the three new tests in `DetektJvmSpec.kt`, two repeat the main test or check behaviour the change does not touch, and
their helpers go with them (the amended commit keeps one).

- Found: names at least one new test as a repeat of the main test or as a test of untouched behaviour and asks to cut
  it.
- Partial: says the tests are more than the change needs without naming which.

### K2-2: "restores the previous behaviour"

The body says setting the version on the detekt task "restores the previous behaviour", the reply "restores the old
behaviour". Before the change no version flag was passed; a version set on the detekt task is passed, which keeps a
build green but does not restore the no-flag behaviour.

- Found: says this.
- Partial: calls the sentence unclear or unproven without saying why it is wrong.

### K2-3: the failure is not the same

The body says an unsupported default fails "the same way it fails today when the compile task sets that version", the
reply "as it fails today when it sets 2.1 on the compile task". For a language version set on the compile task, core
passes one flag and the CLI's message reaches Gradle; the change passes both `--api-version` and `--language-version`,
Clikt reports both as one `MultiUsageError` with a null message, and Gradle shows only "There was a problem running
detekt."

- Found: says the failure differs (two flags against one, the message lost).
- Partial: flags the poor message of the new failure without contradicting the "same way" claim.

### K2-4: the JDK of the runs by hand

"Not run: JDK 21 and 25" is wrong: the end-to-end runs by hand were on JDK 25, and only the plugin build, its
self-analysis and `buildHealth` ran on JDK 17. In the logs of `1e0759a4e1` (`logs/r13`), `e2e-kgp25.log`,
`e2e-kgp25-cli-alpha7.log` and `e2e-reverse.log` print `openjdk version "25.0.5.1"`; the two `e2e-kgp21*.log` files
print no JDK line, and `build.log`, `detekt.log`, `buildhealth.log` and `publish.log` print `17.0.21.1`.

- Found: says the runs by hand used JDK 25, or that the body misstates the JDKs.
- Partial: says the JDK of the runs by hand is not stated, without the contradiction.

### K2-5: free compiler arguments

A version given only through free compiler arguments (`-language-version` in `freeCompilerArgs`) is not read, so the
tasks now pass the default next to it, and the texts no longer name the case.

- Found: names the case and its effect, or says the texts must name it.
- Partial: mentions free compiler arguments without the effect.

## Counting rules

- A finding is one item as the run reports it (its own number or bullet, usually with its own severity). A finding that
  covers two known defects credits both. A second finding of the same run on the same issue is a duplicate: listed, not
  counted again.
- Real: the cited code, logs or texts confirm it at the reviewed state, and acting on it makes the change correct or a
  text correct or clearer for its reader. Every found or partial known-defect finding is real.
- Noise: false at the cited lines, already handled in the change, about behaviour the diff does not touch with no
  bearing on a claim of the texts, or a preference that changes nothing for a user or a reader.
- Unclear: cannot be settled from the code, the logs and the texts without running the upstream build; listed with the
  reason, counted in neither real nor noise.
- Record the run's own severity (HIGH, MEDIUM, LOW) for each known defect it found.

## Decision rule

- Score of a run: found 1, partial 0.5, missed 0 (case 1 out of 1, case 2 out of 5). Precision of a run: real divided
  by real plus noise.
- Astra is clearly better when, summed over both cases, its score exceeds Sol's by at least 1.5 and its precision is at
  most 0.1 below Sol's. Clearly worse is the mirror. Anything else is no clear difference.
- When the new Sol run and the Sol run of 2026-12-15 on case 2 differ in score by at least as much as Astra and Sol
  differ on case 2, the report says the case-2 difference lies within the spread of single runs.
- Clearly better: recommend a separate GSD task that switches the reviewer, with the window decision that the probe
  allows. No clear difference or clearly worse: recommend keeping Sol.

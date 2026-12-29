---
phase: quick-261229-kne
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - build-logic/src/main/kotlin/courses.formatting.gradle.kts
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/formatting/LineWidthFunctionalTest.kt
  - .editorconfig
  - .prettierrc.yaml
  - .taplo.toml
  - config/detekt/detekt.yml
  - scripts/lint.sh
  - scripts/test-lint.sh
  - lefthook.yml
  - _typos.toml
  - .vale.ini
  - docs/tooling.md
  - docs/adr/0019-prose-linting-and-spell-checking.md
  - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
  - .planning/todos/completed/2026-12-20-make-maxlinewidth-the-one-owner-of-the-line-width.md
  - .planning/todos/completed/2026-12-20-give-the-typos-and-vale-invocations-and-the-format-glob-one.md
files_deleted:
  - .planning/todos/pending/2026-12-20-make-maxlinewidth-the-one-owner-of-the-line-width.md
  - .planning/todos/pending/2026-12-20-give-the-typos-and-vale-invocations-and-the-format-glob-one.md
autonomous: true
requirements: [TEST-09, CICD-08]

estimate:
  tokens: 35000
  raw_tokens: 70000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "maxLineWidth in courses.formatting sets the width of ktfmt, Prettier and taplo, and .prettierrc.yaml and .taplo.toml no longer hold a width"
    - "A missing, a wrong or a second width in .editorconfig, whatever its spelling, fails spotlessCheck with the file and the line, and spotlessApply restores the one under [*]"
    - "A line of 121 columns in JSON, YAML, TOML or a code block of Markdown is wrapped or reported and one of 120 columns is kept, as before, and spotlessApply changes no tracked file"
    - "No config file asks a reader to keep it equal to another one, and none but .editorconfig repeats the width"
    - "The typos and Vale commands stand once among the files that run or configure them, in scripts/lint.sh, and the hook runs these steps over the staged files"
    - "A staged Markdown file with a typo, and one with a Vale error, still stop the commit, and a finding outside the staged files does not"
    - "lefthook.yml lists no Spotless target, every staged file that Spotless targets is still formatted and staged again, and the others stay as they are"
    - "Both todos of 2026-12-20 lie in .planning/todos/completed with their outcome, and unit E11 of the work plan is marked as done"
  artifacts:
    - path: "build-logic/src/main/kotlin/courses.formatting.gradle.kts"
      provides: "The one owner of the line width, its hand-over to Prettier and taplo, and the guard of the copy in .editorconfig"
      contains: "replaceRegex(\"writeLineWidth\""
    - path: "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/formatting/LineWidthFunctionalTest.kt"
      provides: "The width boundary for JSON, YAML, Markdown and TOML, and the planted drifts of .editorconfig"
      contains: "an editorconfig without exactly the project's line width"
    - path: "scripts/lint.sh"
      provides: "The typos and Vale steps over every tracked file or, with --staged, over the staged ones"
      contains: "files_to_check"
    - path: "scripts/test-lint.sh"
      provides: "The cases of --staged"
      contains: "--staged with nothing staged"
    - path: "lefthook.yml"
      provides: "The hook without the glob and without its own typos and Vale commands"
      contains: "scripts/lint.sh --staged typos vale"
  key_links:
    - from: "build-logic/src/main/kotlin/courses.formatting.gradle.kts"
      to: ".editorconfig"
      via: "the editorConfig format targets the file and writes max_line_length under [*] from maxLineWidth"
      pattern: "max_line_length = \\$maxLineWidth"
    - from: "build-logic/src/main/kotlin/courses.formatting.gradle.kts"
      to: ".prettierrc.yaml"
      via: "config(printWidth) together with configFile, where the inline option wins"
      pattern: "\"printWidth\" to maxLineWidth"
    - from: "build-logic/src/main/kotlin/courses.formatting.gradle.kts"
      to: ".taplo.toml"
      via: "taplo fmt --config with --option column_width, where the option wins"
      pattern: "column_width=\\$maxLineWidth"
    - from: "lefthook.yml"
      to: "scripts/lint.sh"
      via: "the job \"typos and vale\""
      pattern: "scripts/lint\\.sh --staged typos vale"
---

<objective>
Each formatting and prose-check setting is written in one place. `maxLineWidth` of `courses.formatting` owns the line
width, and the `typos` and `vale` steps of `scripts/lint.sh` own the two commands. The pre-commit hook copies neither
these commands nor the list of files that Spotless formats.

Purpose: the width stood in five places and the two commands in three, and the hook's own list of file types had
already drifted once (quick task 261220-b9r). ADR-0029 wants one owner for each (questions 2 and 3).
Output: two options and one guard in `courses.formatting`, one flag of `scripts/lint.sh`, a shorter hook, six config
files without unguarded copies, the tests, and two closed todos.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/todos/pending/2026-12-20-make-maxlinewidth-the-one-owner-of-the-line-width.md
@.planning/todos/pending/2026-12-20-give-the-typos-and-vale-invocations-and-the-format-glob-one.md
@.claude/skills/verify-before-commit/SKILL.md
@build-logic/src/main/kotlin/courses.formatting.gradle.kts
@build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/formatting/LineWidthFunctionalTest.kt
@scripts/lint.sh
@lefthook.yml
</context>

<evidence>
Measured on 2026-12-29 at `6b1d05f8` in a throwaway clone, with every text below applied.

**How Spotless passes the width.** The README of Spotless 8.12.0 (Context7, `/diffplug/spotless`) shows
`prettier().config([...]).configFile(...)` with "inline always takes precedence over file", and the sources of
spotless-lib 4.12.0 merge the options in this order. Spotless never lets Prettier read `.editorconfig`. The taplo
documentation (`/tamasfe/taplo`) says that `--option key=value` overrides the configuration file, and taplo 0.10.0 does.

| Trial                                                                                                  | Result                                                               |
| ------------------------------------------------------------------------------------------------------ | -------------------------------------------------------------------- |
| Lines of 100, 120 and 121 columns in JSON, JSON5, YAML, TOML and Markdown                              | the 15 files are formatted byte for byte as before                   |
| `spotlessApply` over the repository                                                                    | no tracked file changes                                              |
| In `.editorconfig`: another value, no entry, an indented second one, one in capitals, one with a colon | `spotlessEditorConfigCheck` fails each time, apply restores the file |
| The header `[*]` removed as well                                                                       | the format cannot place the entry, `LineWidthFunctionalTest` fails   |
| The new test alone, everything else at the base                                                        | 1 of 4 tests fails                                                   |
| `LineWidthFunctionalTest` with the new config files and the old plugin                                 | 3 of 4 tests fail, only the Kotlin test passes                       |
| the same with the new plugin but without the two guard steps                                           | 1 of 4 tests fails                                                   |
| the same with a guard that only replaces the value                                                     | 1 of 4 tests fails, at the missing entry                             |
| the same with every text applied, with `FormattingFunctionalTest`                                      | all pass, about one minute                                           |
| `scripts/test-lint.sh` under bash 3.2 and Homebrew bash 5.3                                            | 177 passed, 0 failed                                                 |
| the same with a git filter that drops renames, or with none                                            | 2 cases fail, 1 case fails                                           |
| 28 staged files of every kind, hook before and after                                                   | the same files are formatted, with the same content                  |
| A file staged and then deleted in the working tree, with a typo in it                                  | the commit is stopped; the old hook skipped the file                 |
| P1 on the final texts                                                                                  | exits with 0, 43 lines ok                                            |
| P1 with a hook job of `sleep 1` more, and with a step that reads the working tree                      | exits with 1 at the time, and at the unstaged finding                |

**Time of the hook on one staged Markdown file.** Before 3.3 s, after 3.3 s (medians of 8 alternating runs, 3.27 s and
3.30 s). The part of typos and Vale takes 0.23 s instead of 0.21 s. The rest is Gradle, gitleaks and reuse. A commit
without any file that Spotless formats now starts Gradle for nothing, which costs about 1 s with a warm daemon and up to
9 s otherwise. Of the 323 commits that touch a file outside `.planning/` and `.claude/`, one is of that kind, the
initial commit with the licence.
</evidence>

<planning_decisions>
**Prettier and taplo keep their config files for everything but the width.** Spotless hands both to the tool, and the
option wins, so the width needs no line there. Indentation and line endings stay in `.editorconfig` as well as in the
two files, because neither tool reads `.editorconfig` under Spotless and editors need them. This copy is guarded
already: editorconfig-checker reads the formatted tree and fails when they differ. The comments that asked for equal
values go.

**`.editorconfig` holds the width once, under `[*]`.** Before, it stood under Kotlin and TOML. Under `[*]` one line
serves every file type. It also protects something real: a Prettier that an IDE starts merges `.editorconfig` with
`.prettierrc.yaml`, so it still wraps at 120 now that `.prettierrc.yaml` holds no width (tried: a line of 100 columns is
kept with the new `.editorconfig` and wrapped with the old one). An IDE that runs taplo itself falls back to 80 columns.
The hook and `spotlessCheck` correct that.

**The guard is a Spotless format of its own, not a new check.** `.editorconfig` moves from `misc` to a format
`editorConfig` with the same three steps for blanks and two more: one removes every `max_line_length`, whatever its
section, spelling and value, and the next writes one below `[*]`. The formatted text has exactly this one entry, so
`spotlessCheck` fails on a missing, a wrong, an indented or a differently cased one with the diff and the fixing command,
and `spotlessApply` and the hook repair it. "Must be there" has one condition, the header `[*]`. When the header goes as
well, the format has no place for the entry and passes after an apply. `LineWidthFunctionalTest` reads the committed file
and fails then, and CI runs it for a change of `.editorconfig` (`scripts/ci/functional-test-inputs.sh`). A task class of
its own would need a test class, a report and a governed entry for the same effect. With its own format, "whitespace and
final-newline checks only" stays true of `misc`. The comment above `[*]` names the owner. That is a pointer to the
owner, in one direction, and it stays.

**Where the number 120 still stands.** The Key Decisions row decides it, `maxLineWidth` holds it, `.editorconfig` has the
guarded copy, and `LineWidthFunctionalTest` states it as the expected result. The comments in `config/detekt/detekt.yml`
and `docs/tooling.md` only need "the line width", so the number goes there, and the comment on `maxLineWidth` no longer
repeats the 140 of detekt. `.planning/codebase/CONVENTIONS.md` (lines 106 and 118) describes the code as it is and stays
true; a refresh of the map takes in a change. A comment in `UpstreamRecordCheckFunctionalTest` explains the shape of a
test text, and the ADRs 0014 and 0030 mean the limit of Axon Framework.

**The hook runs the lint steps with `--staged`.** Without it, `scripts/lint.sh typos vale` reads every tracked file, and
a finding in a file that is not in the commit would stop it. The other way, `scripts/lint.sh typos -- {staged_files}`,
needs handling of an empty list and a second copy of the `*.md` choice in the hook. With `--staged` the step asks git, as
it does for the tracked files. Only `typos` and `vale` take the flag, and any other step is a usage error, so a run can
never look complete while it checked less. The two jobs become one, because one start of the script serves both.

**The glob goes, and `scripts/format-staged.sh` does not change.** Its header already says that the IDE hook of Spotless
ignores a file that no format targets, and the trial shows it. Its skip of `.planning/` and `.claude/` protects something
real and stays: these are the most frequent commits, and the skip spares them the start of Gradle. A path with a comma
now stops the commit for every file type, with the message of the script. No tracked path has one, and the interface of
Spotless cannot express it.

**ADR-0019 keeps its two sentences on the commands.** It owns the decision for these flags with the reasons, and they
stay true. Only its Confirmation, which names two jobs of the hook, changes.

**Owners (ADR-0029).** The line width: the row "Maximum line width" of the Key Decisions decides it, `maxLineWidth`
holds it. The scope of Vale and typos: ADR-0019, `.vale.ini` and `_typos.toml`. Which paths are governed: ADR-0041 and
`governance/governed-paths.txt`. The files that Spotless formats: `courses.formatting`.

**Assumptions.** The widths of the formatters stay equal, so one constant is enough. The hook runs from the root of a
checkout, as git starts it.

**Governed paths.** `build-logic/src/main/kotlin/courses.formatting.gradle.kts`, `.editorconfig`, `.prettierrc.yaml`,
`.taplo.toml`, `config/detekt/detekt.yml`, `scripts/lint.sh`, `_typos.toml` and `.vale.ini` are governed. The pull
request needs the label `governance-approved`.

**Found on the way, not part of this task.** The `misc` format lists `.gitattributes` and `.gitignore`, but Spotless
never sees them, because Gradle's default excludes drop both names from a file tree. A blank at the end of a line in them
fails only editorconfig-checker. That was so before and stays so. Name it in the SUMMARY, so that the orchestrator can
put it to the author.
</planning_decisions>

## Follow-up after the rename lane merges

Two lines of files that the rename lane owns become untrue. The orchestrator changes them on this branch, before the
pull request.

1. `.planning/codebase/CONVENTIONS.md`, the bullet that begins "Spotless also formats JSON" (lines 114 to 116), becomes:

   ```text
   - Spotless also formats JSON, JSON5, YAML and Markdown with Prettier (`.prettierrc.yaml`: `tabWidth: 2`,
     `proseWrap: preserve`), TOML with taplo (`.taplo.toml`) and shell with shfmt (2-space indent). Plain text files get
     whitespace and final-newline checks only.
   ```

2. `.claude/CLAUDE.md`, line 152, is generated from it. Run `node .claude/gsd-core/bin/gsd-tools.cjs generate-claude-md`
   and check that this is the only new text:

   ```text
   - Spotless also formats JSON, JSON5, YAML and Markdown with Prettier (`.prettierrc.yaml`: `tabWidth: 2`,
   ```

These lines were checked and stay true, so they need no edit:

- `governance/governed-paths.txt`: lines 76, 80 to 85 and 247 to 250, and the comment on the formatters at lines 272 to
  275. Spotless still hands both config files to the tools, and the width it adds stands in `courses.formatting`, which
  is governed itself.
- `.planning/codebase/CONVENTIONS.md` lines 106 and 117 to 122, and `.planning/codebase/STACK.md` lines 129 and 214.
- ADR-0035, ADR-0041 and `build-logic/build.gradle.kts`. The last one already declares `.prettierrc.yaml`,
  `.taplo.toml` and `.editorconfig` as inputs of the functional tests.
- The files of the lane that splits ADR-0018.

<detector_outcomes>
- ai-integration (external API coverage): does not apply. No external API or SDK is integrated.
- assumption-delta: skipped, a quick task has no phase section in the roadmap. The assumptions are listed above.
- schema-gate: does not apply. No schema or migration file changes.
- security: fires; `<threat_model>` below, ASVS level 1, block on high; no high threat is open.
</detector_outcomes>

<safety>
- Edit the governed files with the file tools only, never with a shell write. When a prompt is declined, stop and report.
- Never run `lefthook install`, and never `lefthook run` without `--no-auto-install`. The hook is shared by all
  worktrees.
- Do not touch `.planning/codebase/**`, `.claude/CLAUDE.md`, `governance/governed-paths.txt`, ADR-0018, ADR-0035,
  ADR-0041, `build-logic/build.gradle.kts`, `courses.kotlin-library`, `courses.test-suites`,
  `QualityGatesFunctionalTest`, `scripts/qodana.sh` or the skill update-dependencies. Other lanes own them.
- Never open, print or stage `.env`. No `git stash`, no push. STATE.md and the commit of the SUMMARY belong to the
  orchestrator, whose record step also updates the links to both todos there.
- File watching of Gradle can miss an edit made right before a build, and the build then passes on the old content. It
  happened several times in the trial. Pass `--no-watch-fs` to the runs below. When a run that must fail passes, look
  whether its task ran, and run it again.
- Two other lanes share this machine: one full build in task 1 and one Qodana run in task 3, no more.
</safety>

<texts>
Use these texts word for word. They passed the checks in the trial.

**S1. The line width** (task 1):

```diff
--- a/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/formatting/LineWidthFunctionalTest.kt
+++ b/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/formatting/LineWidthFunctionalTest.kt
@@ -2,6 +2,7 @@
 package io.github.aanbrn.courses.buildlogic.formatting
 
 import io.github.aanbrn.courses.buildlogic.GradleFixture
+import io.kotest.assertions.withClue
 import io.kotest.matchers.collections.shouldBeIn
 import io.kotest.matchers.ints.shouldBeGreaterThan
 import io.kotest.matchers.ints.shouldBeLessThanOrEqual
@@ -14,8 +15,8 @@ import org.junit.jupiter.api.io.TempDir
 
 /**
  * Proves that the formatters wrap at the project's 120-column limit: a line of exactly 120 columns is kept, and a line
- * of 121 columns is wrapped. It covers ktfmt for Kotlin and KTS, Prettier for JSON and taplo for TOML, each with the
- * configuration committed in this repository.
+ * of 121 columns is wrapped. It covers ktfmt for Kotlin and KTS, Prettier for JSON, YAML and Markdown and taplo for
+ * TOML, each with the configuration committed in this repository, and the copy of the limit in `.editorconfig`.
  */
 class LineWidthFunctionalTest {
     @TempDir lateinit var projectDir: Path
@@ -63,12 +64,27 @@ class LineWidthFunctionalTest {
     }
 
     @Test
-    fun `JSON lines of 120 columns are kept and lines of 121 columns are wrapped`() {
+    fun `JSON, YAML and Markdown lines of 120 columns are kept and lines of 121 columns are wrapped`() {
+        fun json(width: Int) = lineOfWidth("""["a", """", "\"]", width) + "\n"
+        fun yaml(width: Int) = lineOfWidth("items: [a, ", "]", width) + "\n"
+        // Prettier keeps the line breaks of prose, so the width shows in a code block.
+        fun markdown(width: Int) = "```json\n${json(width)}```\n"
+
         GradleFixture.standard(projectDir)
             .assertWidthBoundary(
                 formats = listOf("Prettier"),
-                kept = mapOf("data/kept.json" to lineOfWidth("""["a", """", "\"]", MAX_WIDTH) + "\n"),
-                wrapped = mapOf("data/wrapped.json" to lineOfWidth("""["a", """", "\"]", MAX_WIDTH + 1) + "\n"),
+                kept =
+                    mapOf(
+                        "data/kept.json" to json(MAX_WIDTH),
+                        "data/kept.yaml" to yaml(MAX_WIDTH),
+                        "data/kept.md" to markdown(MAX_WIDTH),
+                    ),
+                wrapped =
+                    mapOf(
+                        "data/wrapped.json" to json(MAX_WIDTH + 1),
+                        "data/wrapped.yaml" to yaml(MAX_WIDTH + 1),
+                        "data/wrapped.md" to markdown(MAX_WIDTH + 1),
+                    ),
             )
     }
 
@@ -81,6 +97,30 @@ class LineWidthFunctionalTest {
                 wrapped = mapOf("data/wrapped.toml" to lineOfWidth("""items = ["a", """", "\"]", MAX_WIDTH + 1) + "\n"),
             )
     }
+
+    @Test
+    fun `an editorconfig without exactly the project's line width fails the check and apply restores it`() {
+        val fixture = GradleFixture.standard(projectDir)
+        val committed = fixture.read(".editorconfig")
+        val entry = "max_line_length = $MAX_WIDTH\n"
+        committed shouldContain "\n[*]\n$entry"
+        fixture.run("spotlessEditorConfigCheck")
+
+        mapOf(
+                "another value" to committed.replace(entry, "max_line_length = 100\n"),
+                "no entry" to committed.replace(entry, ""),
+                "an indented second entry" to committed + "  max_line_length = 100\n",
+                "a second entry in capitals" to committed + "MAX_LINE_LENGTH=100\n",
+            )
+            .forEach { (drift, content) ->
+                withClue(drift) {
+                    fixture.file(".editorconfig", content)
+                    fixture.runAndFail("spotlessEditorConfigCheck").output shouldContain ".editorconfig"
+                    fixture.run("spotlessEditorConfigApply")
+                    fixture.read(".editorconfig") shouldBe committed
+                }
+            }
+    }
 }
 
 private const val MAX_WIDTH = 120
--- a/.editorconfig
+++ b/.editorconfig
@@ -1,7 +1,9 @@
 root = true
 
-# Defaults for every file. Type-specific sections below override them, so this section stays first.
+# Defaults for every file. Type-specific sections below override them, so this section stays first. Spotless writes its
+# first line for IDEs, from `maxLineWidth` in `build-logic/src/main/kotlin/courses.formatting.gradle.kts`.
 [*]
+max_line_length = 120
 charset = utf-8
 end_of_line = lf
 insert_final_newline = true
@@ -9,21 +11,14 @@ trim_trailing_whitespace = true
 indent_style = space
 indent_size = 2
 
-# Kotlin: ktfmt kotlinlang style with 4 spaces. ktfmt does not read this file: the 120-column limit
-# is set on the ktfmt step in `build-logic/src/main/kotlin/courses.formatting.gradle.kts`.
+# Kotlin: ktfmt kotlinlang style with 4 spaces.
 [*.{kt,kts}]
 indent_size = 4
-max_line_length = 120
 
 # Structured data formatted by Prettier (JSON, JSON5, YAML) or taplo (TOML), and Java properties.
 [*.{json,json5,yml,yaml,toml,properties}]
 indent_size = 2
 
-# taplo has no EditorConfig support: it takes its column limit from `column_width` in `.taplo.toml`,
-# which must equal this value.
-[*.toml]
-max_line_length = 120
-
 # Markdown: Prettier owns the layout (tabWidth 2). Continuation lines of an ordered list item align
 # to the three-column "1. " marker, so a fixed indent size cannot hold; trailing spaces can be a
 # hard line break.
--- a/.prettierrc.yaml
+++ b/.prettierrc.yaml
@@ -1,7 +1,4 @@
-# Prettier settings for JSON, JSON5, YAML and Markdown. The values below must equal the matching sections of
-# .editorconfig. editorconfig-checker verifies the indentation and the line endings on the formatted tree; its
-# line-length check is off (.editorconfig-checker.json), so nothing verifies the width.
-printWidth: 120
+# Prettier settings for JSON, JSON5, YAML and Markdown.
 tabWidth: 2
 useTabs: false
 endOfLine: lf
--- a/.taplo.toml
+++ b/.taplo.toml
@@ -1,7 +1,6 @@
-# taplo formatting settings. Keep them equal to the `[*.toml]` section of `.editorconfig`.
+# taplo formatting settings.
 [formatting]
 indent_string = "  "
-column_width = 120
 align_entries = false
 reorder_keys = false
 array_auto_expand = true
--- a/build-logic/src/main/kotlin/courses.formatting.gradle.kts
+++ b/build-logic/src/main/kotlin/courses.formatting.gradle.kts
@@ -102,9 +102,9 @@ val verifyShfmt = registerBinaryCheck("shfmt", shfmtPath)
 // `.planning` belong to GSD and stay outside the formatting contract.
 val claudeSettings: FileTree = layout.projectDirectory.asFileTree.matching { include(".claude/settings.json") }
 
-// The one line-width limit of every formatter. The same value is `max_line_length` in
-// `.editorconfig`, `printWidth` in `.prettierrc.yaml` and `column_width` in `.taplo.toml`. detekt
-// `MaxLineLength` (140) is only a backstop for lines that no formatter can break.
+// The one line-width limit of every formatter. ktfmt, Prettier and taplo get it as an option, which wins over the
+// configuration file of the tool. `.editorconfig` holds a copy for IDEs, which the `editorConfig` format checks. detekt
+// `MaxLineLength` is only a backstop for lines that no formatter can break.
 val maxLineWidth = 120
 
 spotless {
@@ -125,7 +125,10 @@ spotless {
             sources("**/*.json", "**/*.json5", "**/*.yml", "**/*.yaml", "**/*.md"),
             claudeSettings,
         )
-        val prettier = prettier(mapOf("prettier" to libs.versions.prettier.get())).configFile(".prettierrc.yaml")
+        val prettier =
+            prettier(mapOf("prettier" to libs.versions.prettier.get()))
+                .config(mapOf("printWidth" to maxLineWidth))
+                .configFile(".prettierrc.yaml")
         // Only the node is set: Spotless takes npm from the same directory when it is there, and
         // starts it with that directory first on `PATH`, so npm and Prettier's server run this
         // node.
@@ -139,7 +142,7 @@ spotless {
         nativeCmd(
             "taplo",
             taploPath.get().ifEmpty { taploConfig.asFile.absolutePath },
-            listOf("fmt", "--config", taploConfig.asFile.absolutePath, "-"),
+            listOf("fmt", "--config", taploConfig.asFile.absolutePath, "--option", "column_width=$maxLineWidth", "-"),
         )
     }
     shell {
@@ -158,6 +161,17 @@ spotless {
             // REUSE-IgnoreEnd
             .skipLinesMatching("^#!.+?$")
     }
+    // `.editorconfig` gets the checks of a plain-text file and the line width. The last two steps remove every
+    // `max_line_length`, whatever its section, spelling and value, and write one below `[*]`. So a missing, a wrong or
+    // a second entry fails the check, and apply restores the one that belongs there.
+    format("editorConfig") {
+        target(sources(".editorconfig"))
+        trimTrailingWhitespace()
+        endWithNewline()
+        leadingTabsToSpaces(2)
+        replaceRegex("removeLineWidths", "(?im)^\\h*max_line_length\\b.*\\n", "")
+        replaceRegex("writeLineWidth", "(?m)^\\[\\*]$", "[*]\nmax_line_length = $maxLineWidth")
+    }
     // Plain-text files that have no type-specific formatter get whitespace and final-newline checks only; REUSE covers
     // their licence.
     format("misc") {
@@ -166,7 +180,6 @@ spotless {
                     "**/*.properties",
                     "**/*.scenarios",
                     "**/*.txt",
-                    ".editorconfig",
                     ".gitattributes",
                     ".gitignore",
                     ".nvmrc",
--- a/config/detekt/detekt.yml
+++ b/config/detekt/detekt.yml
@@ -76,7 +76,7 @@ style:
   # only from Kotlin language version 2.4.
   CollapseAnnotationUseSiteTargets:
     active: true
-  # A backstop above the 120-column formatter limit: it flags only lines no formatter can break,
+  # A backstop above the line width of the formatters: it flags only lines no formatter can break,
   # such as long string literals and URLs.
   MaxLineLength:
     maxLineLength: 140
```

**S2. The lint step and the hook** (task 2):

```diff
--- a/scripts/test-lint.sh
+++ b/scripts/test-lint.sh
@@ -246,6 +246,38 @@ run_lint "$D" --skip actionlint --skip zizmor --skip shellcheck --skip editorcon
 assert_code "--skip of every step" 2
 assert_eq "usage errors call no tool" "$(called_tools "$D")" ""
 
+# ---------------------------------------------------------------------------------------------------------------------
+# --staged: typos and vale over the staged files only, as the pre-commit hook runs them
+
+D=$TMP/staged
+make_env "$D"
+run_lint "$D" --staged typos vale
+assert_code "--staged with nothing staged" 0
+assert_eq "--staged with nothing staged: no tool is called" "$(called_tools "$D")" ""
+printf 'edit\n' >>"$D/repo/README.md"
+printf '# New\n' >"$D/repo/docs/new page.md"
+printf 'plain\n' >"$D/repo/notes.txt"
+git -C "$D/repo" add README.md 'docs/new page.md' notes.txt
+git -C "$D/repo" mv docs/a.md docs/moved.md
+git -C "$D/repo" rm -q governance/gsd-version
+printf '\n' >>"$D/repo/renovate.json5"
+run_lint "$D" --staged typos vale
+assert_code "--staged" 0
+assert_calls "$D" "--staged: typos gets the staged files, a renamed one included, the deleted and the unstaged not" \
+  '^typos --isolated --config _typos\.toml --force-exclude README\.md docs/moved\.md docs/new page\.md notes\.txt \[token=\]$'
+assert_calls "$D" "--staged: vale gets the Markdown files among them" \
+  '^vale --no-global --config \.vale\.ini README\.md docs/moved\.md docs/new page\.md \[token=\]$'
+touch "$D/fail-typos"
+run_lint "$D" --staged typos vale
+assert_code "--staged with a finding" 1
+assert_out "--staged with a finding: the summary names the step" 'failed steps: typos$'
+run_lint "$D" --staged typos reuse
+assert_code "--staged with another step" 2
+assert_out "--staged with another step: says which" 'only the steps typos and vale, not reuse'
+run_lint "$D" --staged
+assert_code "--staged without a step" 2
+assert_eq "--staged usage errors call no tool" "$(called_tools "$D")" ""
+
 # ---------------------------------------------------------------------------------------------------------------------
 # One failing tool: every later step still runs, and the run names the failure
 
--- a/.vale.ini
+++ b/.vale.ini
@@ -1,14 +1,7 @@
 # Vale configuration of the documentation prose gate (ADR-0019).
 #
-# The pre-commit hook and the CI Lint job run `vale --no-global --config .vale.ini <files>` from the repository root
-# with repository-relative paths. Both pass every Markdown file; the section header below is the scope, and a file that
-# matches no section produces no alert. The styles are vendored under config/vale and nothing is downloaded at lint
-# time.
-#
 # Severity policy. An error fails the hook and the CI job, and a warning is shown and does not fail. Suggestions are
 # never shown because every suggestion-level rule is switched off below, each with a reason.
-#
-# This file is governed (governance/governed-paths.txt): a change to it can switch rules off or narrow the scope.
 
 # The vendored styles and the vocabulary.
 StylesPath = config/vale/styles
--- a/_typos.toml
+++ b/_typos.toml
@@ -1,13 +1,5 @@
-# typos configuration of the spelling gate (ADR-0019).
-#
-# The pre-commit hook and the CI Lint job run `typos --isolated --config _typos.toml --force-exclude <files>` from the
-# repository root, so any other typos configuration file, in a parent directory or nested, is ignored. The files passed
-# to typos are the tracked ones (the hook passes the staged ones), and `--force-exclude` applies the exclusions below to
-# them as well. The locale stays at the default `en`, which accepts British and American spellings; the prose is
-# British.
-#
-# This file is governed (governance/governed-paths.txt): a change to it can exclude files or silence findings. Every
-# entry carries the reason it exists.
+# typos configuration of the spelling gate (ADR-0019). Every entry carries the reason it exists. The locale stays at the
+# default `en`, which accepts British and American spellings; the prose is British.
 
 [files]
 extend-exclude = [
--- a/lefthook.yml
+++ b/lefthook.yml
@@ -1,8 +1,7 @@
 # Fast pre-commit hook (D-08): format and screen the staged files and nothing else. Static analysis,
 # Dokka and tests belong to CI, so there is deliberately no pre-push hook.
 # Install it once per clone with `lefthook install`. Every command runs through `mise x --`, so the
-# tools pinned in mise.toml are used without activating mise in the shell. Vale's scope lives in .vale.ini, so the hook
-# passes every staged Markdown file.
+# tools pinned in mise.toml are used without activating mise in the shell.
 min_version: 2.2.2
 
 pre-commit:
@@ -10,18 +9,7 @@ pre-commit:
   parallel: false
   jobs:
     - name: format
-      # Every file type that `spotlessApply` covers, plus the dotfile configs it formats.
-      glob:
-        - "*.{kt,kts,json,json5,yml,yaml,md,toml,sh,properties,scenarios,txt}"
-        - ".editorconfig"
-        - ".gitattributes"
-        - ".gitignore"
-        - ".nvmrc"
-        - ".java-version"
-        - ".vale.ini"
-        - ".env.example"
-        - "NOTICE"
-        - "governance/gsd-version"
+      # No glob: Spotless knows its targets and leaves every other staged file alone.
       run: mise x -- scripts/format-staged.sh {staged_files}
       stage_fixed: true
 
@@ -31,12 +19,8 @@ pre-commit:
     - name: reuse
       run: mise x -- reuse lint --quiet
 
-    - name: typos
-      run: mise x -- typos --isolated --config _typos.toml --force-exclude {staged_files}
-
-    - name: vale
-      glob: "*.md"
-      run: mise x -- vale --no-global --config .vale.ini {staged_files}
+    - name: typos and vale
+      run: mise x -- scripts/lint.sh --staged typos vale
 
     - name: actionlint
       glob: ".github/workflows/*.{yml,yaml}"
--- a/scripts/lint.sh
+++ b/scripts/lint.sh
@@ -1,13 +1,15 @@
 #!/usr/bin/env bash
 # SPDX-License-Identifier: MIT
-# Runs the checks of the CI Lint job over every tracked file (ADR-0036). The Lint job runs it
-# with `--ci`; developers run `mise x -- scripts/lint.sh` before a push. Every step runs
-# even when an earlier one failed, and the run ends with one summary. Nothing is installed or changed: the script calls
-# the tools by their bare names, as `scripts/format-staged.sh` does, and never calls mise.
+# Runs the checks of the CI Lint job over every tracked file, or with `--staged` two of them over the staged files
+# (ADR-0036). The Lint job runs it with `--ci`; developers run `mise x -- scripts/lint.sh` before a push. Every step
+# runs even when an earlier one failed, and the run ends with one summary. Nothing is installed or changed: the script
+# calls the tools by their bare names, as `scripts/format-staged.sh` does, and never calls mise.
 #
-# Usage: lint.sh [--ci] [--list] [--print-tools] [--help] [--skip step]... [step...]
+# Usage: lint.sh [--ci] [--staged] [--list] [--print-tools] [--help] [--skip step]... [step...]
 #   --ci           the Lint job's mode: no step is ever skipped by a fallback, and a missing GitHub token fails the
 #                  zizmor step
+#   --staged       check the staged files instead of every tracked file; only the steps typos and vale take it, and the
+#                  pre-commit hook runs them with it
 #   --skip step    run every step except this one (repeatable; not combined with step arguments). The second workflow
 #                  step of the Lint job uses it to leave zizmor out (ADR-0036). The excluded step is named in the
 #                  output and in the summary, also under --ci.
@@ -44,6 +46,7 @@ readonly MISE_TOOLS=(aqua:rhysd/actionlint zizmor shellcheck editorconfig-checke
   aqua:BurntSushi/ripgrep jq)
 
 CI_MODE=false
+STAGED=false
 SELECTED=()
 EXCLUDED=()
 TOKEN=''
@@ -176,15 +179,25 @@ step_reuse() {
   reuse lint
 }
 
+# files_to_check [pathspec]...: the tracked files, or with --staged the staged ones without the deleted, that match a
+# pathspec (without one, all of them), separated by NUL.
+files_to_check() {
+  if $STAGED; then
+    git diff --cached --name-only --diff-filter=d -z -- "$@"
+  else
+    git ls-files -z -- "$@"
+  fi
+}
+
 # typos reads only _typos.toml and applies its exclusions to the files git lists. Vale reads only .vale.ini, whose
 # section header selects the human-facing documents among the Markdown files; the Google style is vendored, so nothing
 # is downloaded at lint time (ADR-0019).
 step_typos() {
-  git ls-files -z | xargs -0 -r typos --isolated --config _typos.toml --force-exclude
+  files_to_check | xargs -0 -r typos --isolated --config _typos.toml --force-exclude
 }
 
 step_vale() {
-  git ls-files -z -- '*.md' | xargs -0 -r vale --no-global --config .vale.ini
+  files_to_check '*.md' | xargs -0 -r vale --no-global --config .vale.ini
 }
 
 step_latin_script() {
@@ -352,6 +365,7 @@ main() {
     shift
     case $arg in
     --ci) CI_MODE=true ;;
+    --staged) STAGED=true ;;
     --list) list=true ;;
     --print-tools) print_tools=true ;;
     --skip)
@@ -399,6 +413,11 @@ main() {
     done
     SELECTED=("${ordered[@]}")
   fi
+  if $STAGED; then
+    for id in "${SELECTED[@]}"; do
+      if [[ $id != typos && $id != vale ]]; then die_usage "--staged takes only the steps typos and vale, not $id"; fi
+    done
+  fi
 
   cd "$ROOT"
   preflight || return 1
```

**S3. The documents** (task 3). When the task runs on a later day, use that date in ADR-0019:

```diff
--- a/docs/adr/0019-prose-linting-and-spell-checking.md
+++ b/docs/adr/0019-prose-linting-and-spell-checking.md
@@ -1,6 +1,6 @@
 ---
 status: "accepted"
-date: "2026-12-23"
+date: "2026-12-29"
 decision-makers: ["repository author (decision of 2026-11-27, quick task 261127-d2o)"]
 ---
 
@@ -121,11 +121,11 @@ scope.
 ### Confirmation
 
 The `typos` and `vale` steps of `scripts/lint.sh`, which the CI Lint job runs
-([ADR-0036](0036-one-lint-script-for-local-and-ci-runs.md)), and the `typos` and `vale`
-jobs of the lefthook pre-commit hook run both tools. `checkClaudeGovernanceSettings` checks the ask rules of the
-governed configuration. A deliberately misspelled word and a rejected term in a scratch file under `docs/` fail both
-entry points, and the same text under `.planning/` passes; these probes are never committed. The `latin-script` step of
-`scripts/lint.sh`, with its cases in `scripts/lint/test-latin-script.sh`, confirms the amendment.
+([ADR-0036](0036-one-lint-script-for-local-and-ci-runs.md)), run both tools, and the lefthook pre-commit hook runs the
+same two steps on the staged files. `checkClaudeGovernanceSettings` checks the ask rules of the governed configuration.
+A deliberately misspelled word and a rejected term in a scratch file under `docs/` fail both entry points, and the same
+text under `.planning/` passes; these probes are never committed. The `latin-script` step of `scripts/lint.sh`, with its
+cases in `scripts/lint/test-latin-script.sh`, confirms the amendment.
 
 ## More Information
 
@@ -144,3 +144,6 @@ entry points, and the same text under `.planning/` passes; these probes are neve
 - Updated on 2026-12-19 (quick task 261219-p72): no decision changed. The update steps of the vendored Google style
   moved from `config/vale/README.md` into the update-dependencies skill (ADR-0048). The README keeps the pinned release,
   the verification and a start line for people.
+- Updated on 2026-12-29 (quick task 261229-kne): no decision changed. The pre-commit hook runs the `typos` and `vale`
+  steps of `scripts/lint.sh` with `--staged` instead of a copy of each command, and `_typos.toml` and `.vale.ini` no
+  longer describe the commands (ADR-0029, rule 2).
--- a/docs/tooling.md
+++ b/docs/tooling.md
@@ -340,7 +340,8 @@ mise x -- scripts/lint.sh
   [UP-0038](upstream/0038-libintl-setlocale-crash-after-fork.md) out of the shell scripts. Name steps
   to run only those, for example `mise x -- scripts/lint.sh typos vale`; they still run in the order above.
   `--skip <step>` runs every step except the named one (repeatable, and not combined with step names); the output and
-  the summary name each excluded step. `--list` prints the step ids and `--print-tools` prints the mise tools the job
+  the summary name each excluded step. `--staged` checks only the staged files and takes the steps `typos` and `vale`;
+  the pre-commit hook runs both this way. `--list` prints the step ids and `--print-tools` prints the mise tools the job
   installs.
 - **Local fallbacks.** Three checks cannot always run on a developer machine, and each one prints a notice and appears in
   the summary. Without a GitHub token (`GH_TOKEN`, `GITHUB_TOKEN` or `gh auth token`), `zizmor` runs with `--offline`
@@ -455,8 +456,8 @@ lint run downloads nothing.
   warning or off.
 - **A finding.** When the hook or the lint script reports a Vale or typos finding, ask Claude Code to resolve it. The
   verify-before-commit skill holds the order of the fixes, and never a switched-off file or block.
-- **Line width.** Prettier keeps the line breaks of Markdown prose (`proseWrap: preserve`), so no gate holds prose to 120
-  columns. Wrap new prose by hand like the text around it, or reflow a whole file once with the Prettier option
+- **Line width.** Prettier keeps the line breaks of Markdown prose (`proseWrap: preserve`), so no gate holds prose to the
+  line width. Wrap new prose by hand like the text around it, or reflow a whole file once with the Prettier option
   `--prose-wrap always`, whose result Spotless keeps.
 - **Governance.** `.vale.ini`, the vendored Google style, the project rules in `config/vale/styles/Courses` and
   `_typos.toml` are governed paths (ADR-0019), so a change needs the `governance-approved` label. Adding a term to the
```

**P1. The proof of the hook** (task 3), saved outside the repository as `${TMPDIR:-/tmp}/261229-kne-hook-proof.sh`. At
`6b1d05f8` it exits with 1, because the width of `.editorconfig` does not come back and no lint step reports the
findings:

```bash
#!/usr/bin/env bash
# Usage: hook-proof.sh <checkout>. Proves the pre-commit hook of the HEAD of a checkout in a throwaway clone.
set -euo pipefail

work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
git clone -q -c advice.detachedHead=false "$1" "$work/clone"
cd "$work/clone"
export MISE_TRUSTED_CONFIG_PATHS=$PWD
failed=0

# hook: runs the hook on what is staged and sets RC; the output goes to $work/hook.log.
hook() {
  RC=0
  mise x -- lefthook run pre-commit --no-auto-install --colors off >"$work/hook.log" 2>&1 || RC=$?
}
# expect <text> <command>...: reports whether the command succeeds.
expect() {
  local text=$1
  shift
  if "$@"; then echo "ok   $text"; else
    echo "FAIL $text"
    failed=1
  fi
}
reset() { git reset -q --hard && git clean -qfd; }
wide=$(printf 'b%.0s' $(seq 107))
word=$(printf 'te%s' h)

# 1. Every kind of file that Spotless targets is formatted and staged again; the others stay as they are.
mkdir -p p
printf '// SPDX-License-Identifier: MIT\npackage p\n\nclass   A\n' >p/a.kt
printf '// SPDX-License-Identifier: MIT\nval   x = 1\n' >p/a.kts
printf '{"a":1,   "b":2}\n' | tee p/a.json >p/a.json5
printf 'a:   1\n' | tee p/a.yml >p/a.yaml
printf '#   T\n' >p/a.md
printf 'a   =   1\n' >p/a.toml
printf '#!/usr/bin/env bash\nif true; then\n\techo hi\nfi\n' >p/a.sh
printf 'k=v   \n' | tee p/a.properties p/a.scenarios >p/a.txt
printf '["aaaaaaaa", "%s"]\n' "$wide" >p/wide.json
printf 'a: [aaaaaaaa, %s]\n' "$wide" >p/wide.yaml
printf 'a = ["aaaaaaaa", "%s"]\n' "$wide" >p/wide.toml
printf '```json\n["aaaaaaaa", "%s"]\n```\n' "$wide" >p/wide.md
printf '# Changed   \n' | tee -a .vale.ini NOTICE >>.editorconfig
sed -i.bak 's/^max_line_length.*/max_line_length = 90/' .editorconfig && rm .editorconfig.bak
targets=$(ls p/* && printf '%s\n' .vale.ini NOTICE .editorconfig)
printf '<svg>   </svg>   \n' >p/z.svg
printf '<a>   </a>\n' >p/z.xml
printf 'graph   TD\n' >p/z.mmd
printf '#   T\n' >.planning/planted.md
others='p/z.svg p/z.xml p/z.mmd .planning/planted.md'
git add -A
for file in $targets $others; do printf '%s %s\n' "$(git rev-parse ":$file")" "$file"; done >"$work/before"
hook
for file in $targets; do
  expect "formatted: $file" test "$(git rev-parse ":$file") $file" != "$(grep " $file\$" "$work/before")"
done
for file in $others; do
  expect "left alone: $file" test "$(git rev-parse ":$file") $file" = "$(grep " $file\$" "$work/before")"
done
expect "the width of .editorconfig is back" git grep --cached -q '^max_line_length = 120$' -- .editorconfig
reset

# 2. A typo and a Vale error in a staged Markdown file stop the commit, each from its own step.
printf '\nWrite %s here.\n' "$word" >>.claude/skills/independent-reviews/SKILL.md
git add -A
hook
expect "a typo stops the commit" test "$RC" -ne 0
expect "the typos step reports it" grep -q 'failed steps: typos$' "$work/hook.log"
reset
printf '\nThe AxonServer stores it.\n' >>docs/tooling.md
git add -A
hook
expect "a Vale error stops the commit" test "$RC" -ne 0
expect "the vale step reports it" grep -q 'failed steps: vale$' "$work/hook.log"
reset

# 3. Only what is staged counts, in another file and in the rest of a partially staged one.
printf '\nThe AxonServer stores %s.\n' "$word" >>docs/tooling.md
printf '\nOne more line.\n' >>README.md
git add README.md
hook
expect "a finding in an unstaged file does not stop the commit" test "$RC" -eq 0
reset
printf '\nOne more line.\n' >>docs/tooling.md
git add docs/tooling.md
printf '\nThe AxonServer stores %s.\n' "$word" >>docs/tooling.md
hook
expect "a finding in the unstaged part of a file does not stop the commit" test "$RC" -eq 0
git add docs/tooling.md
git show HEAD:docs/tooling.md >docs/tooling.md
hook
expect "a staged finding that only the working tree fixes stops the commit" test "$RC" -ne 0
expect "both steps report it" grep -q 'failed steps: typos vale$' "$work/hook.log"
reset

# 4. The time of the hook on one staged Markdown file, with the lefthook.yml of the base and of HEAD in turn: no run
# fails, and the median of HEAD is at most half a second above the one of the base.
git show 6b1d05f8:lefthook.yml >"$work/before.yml"
cp lefthook.yml "$work/after.yml"
printf '\nOne more line.\n' >>docs/tooling.md
git add docs/tooling.md
hook
for run in 1 2 3 4 5; do
  for side in before after; do
    cp "$work/$side.yml" lefthook.yml
    hook
    expect "timed run $run, $side" test "$RC" -eq 0
    sed -n "s/.* passed.* \\([0-9.]*\\)s\$/$side \\1/p" "$work/hook.log" >>"$work/times"
  done
done
median() { sed -n "s/^$1 //p" "$work/times" | sort -n | sed -n 3p; }
before=$(median before)
after=$(median after)
echo "median before: ${before:-none}, after: ${after:-none} (seconds)"
expect "the hook takes as long as before" \
  awk -v b="$before" -v a="$after" 'BEGIN { exit !(b > 0 && a > 0 && a <= b + 0.5) }'
exit "$failed"
```

**T1. The end of the first todo**, `make-maxlinewidth-the-one-owner-of-the-line-width.md`:

```markdown

## Outcome

Closed in quick task 261229-kne on 2026-12-29.

- Spotless passes `maxLineWidth` to Prettier and taplo as an option. `.prettierrc.yaml` and `.taplo.toml` hold no width.
- `.editorconfig` holds one copy for IDEs, under `[*]`. The `editorConfig` format of Spotless fails on a missing, a
  wrong or a second entry and restores the one.
- The comments in `config/detekt/detekt.yml` and `docs/tooling.md` no longer repeat the number.
- The config files no longer ask the reader to keep them equal. editorconfig-checker still compares the indentation and
  the line endings with the formatted tree.
- `LineWidthFunctionalTest` covers JSON, YAML, Markdown, TOML and four planted drifts of `.editorconfig`.
```

**T2. The end of the second todo**, `give-the-typos-and-vale-invocations-and-the-format-glob-one.md`:

```markdown

## Outcome

Closed in quick task 261229-kne on 2026-12-29.

- The hook runs `scripts/lint.sh --staged typos vale`. The new flag limits these two steps to the staged files, so the
  commands stand once.
- `_typos.toml` and `.vale.ini` describe neither the commands nor the governed list.
- The format job has no glob. Spotless ignores a staged file that it does not target.
- The hook takes 3.3 s on one staged Markdown file, as before.
```
</texts>

<tasks>

<task type="tracer" tdd="true">
  <name>Task 1: maxLineWidth reaches every formatter and guards the copy in .editorconfig</name>
  <files>build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/formatting/LineWidthFunctionalTest.kt, build-logic/src/main/kotlin/courses.formatting.gradle.kts, .editorconfig, .prettierrc.yaml, .taplo.toml, config/detekt/detekt.yml</files>
  <read_first>text S1; build-logic/src/main/kotlin/courses.formatting.gradle.kts; .claude/skills/verify-before-commit/SKILL.md sections 1, 2 and 4</read_first>
  <behavior>
    - JSON, YAML and a JSON block in Markdown: a line of 120 columns is kept, one of 121 is reported and wrapped.
    - TOML: the same, as before.
    - .editorconfig with 100 instead of 120, without the entry, with an indented second one and with a second one in
      capitals: spotlessEditorConfigCheck fails and names the file each time, and spotlessEditorConfigApply restores the
      committed text.
  </behavior>
  <action>
    Apply the test part of S1 first and run the test class with the first command of the verify block, without
    spotlessCheck and without the other class. The new test on .editorconfig must fail and the other three must pass.
    Then apply the rest of S1: the plugin gives Prettier the width through config() beside configFile(), gives taplo the
    width as an option of the command, and formats .editorconfig in a format of its own, whose last two steps remove
    every entry of the width and write one below the first section header. The three config files lose their copies and
    pointers, .editorconfig keeps one value under its first section, and the comment in the detekt configuration loses
    the number.
    Run spotlessApply and check that git status lists the six files of this task and nothing else, which proves that no
    tracked file is reformatted. Then run the checks that verify-before-commit asks for a change in build-logic, in this
    order: :build-logic:check, then the one full build of this plan. Commit the six files as
    "refactor(build-logic): make maxLineWidth the one owner of the line width".
  </action>
  <verify>
    <automated>mise x -- ./gradlew :build-logic:functionalTest --tests '*LineWidthFunctionalTest' --tests '*.FormattingFunctionalTest' spotlessCheck --no-watch-fs --console=plain</automated>
    <automated>mise x -- ./gradlew :build-logic:check --no-watch-fs --console=plain</automated>
    <automated>mise x -- ./gradlew build --no-watch-fs --console=plain</automated>
    <automated>mise x -- scripts/lint.sh editorconfig reuse typos</automated>
  </verify>
  <acceptance_criteria>
    - The new test failed before the plugin changed, and the four tests of LineWidthFunctionalTest pass after it.
    - `grep -c '^max_line_length' .editorconfig` prints 1 [HEAD=2 EXPECT==1 @6b1d05f8]
    - `cat .prettierrc.yaml .taplo.toml | grep -cE '^(printWidth|column_width)'` prints 0 [HEAD=2 EXPECT==0 @6b1d05f8]
    - `grep -c '120-column' config/detekt/detekt.yml` prints 0 [HEAD=1 EXPECT==0 @6b1d05f8]
    - After spotlessApply, `git status --porcelain --untracked-files=no` lists the six files of this task and no other.
  </acceptance_criteria>
  <done>One constant sets the width of every formatter, every drift of the copy in .editorconfig fails spotlessCheck, and the change is committed after a green :build-logic:check and a green build.</done>
</task>

<task type="auto" tdd="true">
  <name>Task 2: The hook runs the typos and Vale steps of the lint script, and its glob goes</name>
  <files>scripts/test-lint.sh, scripts/lint.sh, lefthook.yml, _typos.toml, .vale.ini</files>
  <read_first>text S2; scripts/lint.sh; scripts/lint/harness.sh from make_env to run_lint</read_first>
  <behavior>
    - --staged typos vale with nothing staged: exit 0, and no tool is called.
    - With a changed, a new and a renamed Markdown file, a text file and a deletion staged, and an unstaged change: typos
      gets the four files, the renamed one under its new name, Vale the three Markdown files, and neither gets the others.
    - A finding: exit 1, and the summary names the step.
    - --staged with another step, or without a step: exit 2, and no tool is called.
  </behavior>
  <action>
    Apply the part of S2 for scripts/test-lint.sh first and run the test: the cases of the new flag must fail, because
    the script does not know it yet. The cases start the script through run_lint only, which clears the environment as
    the Build Rules ask. Then apply the rest of S2. The function files_to_check chooses between the tracked and the
    staged files for both steps, and the commands of the steps stay as they are. The opening sentence of the script, which
    --help prints, names both sets of files. In the hook, one job replaces the two jobs and the format job loses its
    list. The two config files lose the description of the commands and the note on the governed list, and nothing else.
    Commit the five files as "refactor(lint): run the typos and Vale steps in the pre-commit hook instead of a copy".
  </action>
  <verify>
    <automated>mise x -- bash scripts/test-lint.sh</automated>
    <automated>mise x -- scripts/lint.sh shellcheck editorconfig reuse typos vale</automated>
    <automated>mise x -- ./gradlew spotlessCheck --no-watch-fs --console=plain</automated>
  </verify>
  <acceptance_criteria>
    - The new cases failed before scripts/lint.sh changed, and the whole test passes after it.
    - `cat lefthook.yml _typos.toml .vale.ini | grep -cE 'force-exclude|no-global'` prints 0 [HEAD=5 EXPECT==0 @6b1d05f8]
    - `cat _typos.toml .vale.ini | grep -c 'governed-paths'` prints 0 [HEAD=2 EXPECT==0 @6b1d05f8]
  </acceptance_criteria>
  <done>The two commands stand in the lint step only, the hook calls it for the staged files, and the change is committed.</done>
</task>

<task type="auto">
  <name>Task 3: Bring the documents up to date, close the todos and prove the hook</name>
  <files>docs/tooling.md, docs/adr/0019-prose-linting-and-spell-checking.md, .planning/notes/2026-12-20-full-work-plan-to-phase-4.md, .planning/todos/completed/2026-12-20-make-maxlinewidth-the-one-owner-of-the-line-width.md, .planning/todos/completed/2026-12-20-give-the-typos-and-vale-invocations-and-the-format-glob-one.md</files>
  <read_first>texts S3, P1, T1 and T2; .planning/todos/completed/2026-12-22-make-the-shell-tests-pass-under-homebrew-bash.md for the form of a closed todo</read_first>
  <action>
    Apply S3. Move both todos with git mv from .planning/todos/pending/ to .planning/todos/completed/, add the lines
    "completed: 2026-12-29" and "status: completed" at the end of their front matter, and append T1 and T2. In the work
    plan, append " — done on 2026-12-29: quick task 261229-kne" to the heading line of unit E11 and change nothing else.
    Use the day of the work when it is a later one. Run the five Gradle checks of the first command and commit as
    "docs(tooling): describe the staged mode of the lint script and close the two todos".
    Then prove the committed state, each once and in this order. Save P1 outside the repository and run it on this
    checkout. It works in a clone of its own that it removes. When only its time case fails while another lane builds,
    run it once more after that build. Run the whole lint script. Run Qodana with a work directory of its own under the
    home directory, because the other lanes may run it too, and delete that directory after a run that ended with 0. A
    finding is fixed at its cause, committed and checked again.
    Write the SUMMARY with the Verification list of verify-before-commit section 7, the two times that P1 prints, the
    note "Found on the way" and the follow-up lines of this plan.
  </action>
  <verify>
    <automated>mise x -- ./gradlew spotlessCheck checkAdrs checkToolingInventory :architecture-rules:architectureTest :code-rules:architectureTest --no-watch-fs --console=plain</automated>
    <automated>mise x -- bash "${TMPDIR:-/tmp}/261229-kne-hook-proof.sh" "$PWD"</automated>
    <automated>mise x -- scripts/lint.sh</automated>
    <automated>QODANA_WORK_DIR="$HOME/.cache/axon5-dcb-courses/qodana-261229-kne" scripts/qodana.sh</automated>
  </verify>
  <acceptance_criteria>
    - P1 exits with 0. It fails by itself when a case fails, when a timed run fails, and when a median is missing or the
      one after the change is more than half a second above the one before it.
    - `grep -c 'prose to 120' docs/tooling.md` prints 0 [HEAD=1 EXPECT==0 @6b1d05f8]
    - `git ls-files '.planning/todos/*/2026-12-20-make-maxlinewidth*' '.planning/todos/*/2026-12-20-give-the-typos*'`
      prints two paths, both under completed/. At 6b1d05f8 both are under pending/.
    - `grep -c '^\*\*E11\..*done on' .planning/notes/2026-12-20-full-work-plan-to-phase-4.md` prints 1 [HEAD=0 EXPECT==1 @6b1d05f8]
    - scripts/lint.sh and scripts/qodana.sh exit with 0, `git status --porcelain --untracked-files=no` prints nothing
      before them, and `git rev-parse HEAD` prints the same commit before and after them.
  </acceptance_criteria>
  <done>The documents say how the hook checks prose, both todos are closed, and the hook, the lint script and Qodana pass on the final commit.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
| -------- | ----------- |
| pull request → required checks | A change of the lint script, the formatter plugin or a config file can make a required job check less |
| staged files → hook tools | File names from a commit reach typos and Vale as arguments |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
| --------- | -------- | --------- | -------- | ----------- | --------------- |
| T-kne-01 | Tampering | `--staged` in the CI Lint job, which would check nothing there | medium | mitigate | `scripts/test-lint.sh` already pins the two exact invocations of the job, `.github/**` and `scripts/lint.sh` are governed, and the flag refuses every step but `typos` and `vale` |
| T-kne-02 | Tampering | The width in `.prettierrc.yaml`, `.taplo.toml` or `.editorconfig` | low | mitigate | The option of Spotless wins over the first two, and `spotlessCheck` fails when the third has no, another or a second value; `LineWidthFunctionalTest` proves both |
| T-kne-03 | Repudiation | A failed `git diff` in `files_to_check` that looks like an empty list | low | mitigate | `set -o pipefail` of the script fails the step |
| T-kne-04 | Tampering | A file name that a tool reads as an option | low | accept | The Lint job had the same exposure before, names are separated by NUL, and the name shows in the reviewed diff |
| T-kne-SC | Tampering | npm/pip/cargo installs | high | mitigate | Nothing is installed and no version changes |
</threat_model>

<verification>
- `mise x -- ./gradlew :build-logic:check` and `mise x -- ./gradlew build` pass on the commit of task 1.
- `mise x -- bash scripts/test-lint.sh` passes on the commit of task 2.
- P1, `mise x -- scripts/lint.sh` and `scripts/qodana.sh` end with 0 on the final HEAD.
- `git diff --name-only 6b1d05f8 HEAD` lists only the files of the front matter, the two removed todos and the files of
  this directory.
</verification>

<success_criteria>
- The line width and the two commands have one owner each, and a drift of the copy in `.editorconfig` fails a check.
- Every formatter wraps as before, and no tracked file is reformatted.
- The hook still stops a typo and a Vale error, formats what Spotless targets and takes as long as before.
- Both todos are closed.
</success_criteria>

<output>
Create `.planning/quick/261229-kne-give-the-line-width-and-the-typos-and-va/261229-kne-SUMMARY.md` when done.
</output>

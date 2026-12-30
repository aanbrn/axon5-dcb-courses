---
phase: quick-261230-9bo
plan: 01
subsystem: infra
tags: [vale, google-style, lint, prose-gate, adr-0019]

requires:
  - phase: quick-261127-d2o
    provides: the Vale gate of ADR-0019 with the vendored Google style
provides:
  - a vale step and commit hook that fail when a rule or a setting cannot run
  - the Google style v0.8.0 with a reasoned level for every new rule
  - an open todo for the review of IgnoredPaths and digest-pinned packages
affects: [documentation, ci, update-dependencies]

actuals:
  tokens: 9264
  tasks: 3
  commits: 3
commits: 3
plan_head_before: 58ae040818f5b6ae355188a8dec626de42304313
plan_head_after: 84e4974dd7cb6c9959aa9ccfc98df9657a0b0dc8

tech-stack:
  added: []
  patterns:
    - "A suggestion-level Vale rule is switched off by name or raised to a warning, never left running with hidden findings"

key-files:
  created:
    - .planning/todos/pending/2026-12-30-decide-on-vale-s-ignoredpaths-key-and-digest-pinned-packages.md
  modified:
    - scripts/lint.sh
    - scripts/test-lint.sh
    - .vale.ini
    - config/vale/README.md
    - config/vale/styles/Google/ (14 new rules, 3 changed)
    - REUSE.toml
    - NOTICE
    - .claude/skills/update-dependencies/SKILL.md
    - docs/adr/0019-prose-linting-and-spell-checking.md
    - docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md
    - docs/upstream/0029-gsd-claude-md-special-output-target.md
    - docs/upstream/0033-gsd-commit-drops-file-deletion.md

key-decisions:
  - "A Vale level follows from whether the advice is right in this repository, not from the number of findings"
  - "No suggestion-level rule keeps its level, because MinAlertLevel leaves such a rule out without a word"
  - "config/vale/README.md is the only file that names the pinned release of the Google style"

requirements-completed: [CICD-08]

coverage:
  - id: D1
    description: "The vale step, for all files and with --staged, passes --no-skip to Vale"
    requirement: "CICD-08"
    verification:
      - kind: unit
        ref: "mise x -- bash scripts/test-lint.sh (cases 'all pass: vale' and '--staged: vale gets the Markdown files among them')"
        status: pass
    human_judgment: false
  - id: D2
    description: "With the real Vale the step fails on a missing rule and on a timed-out rule, and passes the same trees without --no-skip"
    requirement: "CICD-08"
    verification:
      - kind: other
        ref: "five-case proof in temporary clones of 0133b43d, see Task 1 evidence"
        status: pass
    human_judgment: false
  - id: D3
    description: "config/vale/styles/Google equals release v0.8.0 byte for byte, and only its README names the pin"
    requirement: "CICD-08"
    verification:
      - kind: other
        ref: "53 blob ids against tag commit ec1d265d and SHA-256 of Google.zip against the README"
        status: pass
    human_judgment: false
  - id: D4
    description: "Each of the 19 suggestion-level rules is off by name or a warning, and the four other new rules have a level"
    requirement: "CICD-08"
    verification:
      - kind: other
        ref: "shell check of .vale.ini against the style, see Verification 5"
        status: pass
    human_judgment: false
  - id: D5
    description: "The levels of the new rules and the reasons in .vale.ini are the right ones for this documentation"
    requirement: "CICD-08"
    verification: []
    human_judgment: true
    rationale: "Whether the advice of a rule fits the house style is the author's judgment; see the table of levels"
  - id: D6
    description: "The six new warnings report nothing on the tracked files, and no line of UP-0033 starts with the tag that broke its code span"
    requirement: "CICD-08"
    verification:
      - kind: other
        ref: "mise x -- scripts/lint.sh typos vale, and grep -n '^<title>' on UP-0033"
        status: pass
    human_judgment: false
  - id: D7
    description: "What ADR-0019 says about Vale 3.33.1 is true, and the open todo holds the review its revisit condition asked for"
    requirement: "CICD-08"
    verification: []
    human_judgment: true
    rationale: "No test reads the statements; they rest on the probes of the planning step, which this execution did not repeat except for --no-skip"
  - id: D8
    description: "All 19 lint steps pass on the final commit"
    requirement: "CICD-08"
    verification:
      - kind: other
        ref: "scripts/lint.sh in two halves on 84e4974d, 18 steps and 1 step"
        status: pass
    human_judgment: false

duration: 23min
completed: 2026-12-30
status: complete
---

# Quick task 261230-9bo: The Vale gate fails when a rule cannot run Summary

**The vale step passes `--no-skip`, so a skipped rule or an unknown setting fails it, and the documentation is checked
with the Google style v0.8.0, where every new rule has a level with a reason.**

## Performance

- **Duration:** about 23 min, most of it the shell tests
- **Started:** 2026-12-30T00:53:30Z
- **Completed:** 2026-12-30T01:16Z
- **Tasks:** 3 of 3
- **Files modified:** 29

## Accomplishments

- A rule that runs out of its time limit, or a line of `.vale.ini` that names a missing rule, now fails the `vale` step
  and the commit hook.
- `config/vale/styles/Google` is release v0.8.0 byte for byte: 50 rules of the four types that run no code.
- Of the 14 new rules, four keep the level warning, two are raised to it and eight are off.
- ADR-0019 describes the gate and Vale 3.33.1, three table headings and one broken code span are fixed, and a todo holds
  the review of `IgnoredPaths` and digest-pinned packages.

## Task Commits

1. **Task 1: The vale step fails when a rule or a setting cannot run** - `0133b43d` (fix)
2. **Task 2: The Google style is v0.8.0, and every new rule has its level** - `7f52102c` (chore)
3. **Task 3: ADR-0019, the findings and the whole lint** - `84e4974d` (docs)

This SUMMARY is not committed: the plan leaves that commit to the orchestrator.

## Task 1 evidence

Red, with only the test edited (on `58ae0408`), `mise x -- bash scripts/test-lint.sh`, exit 1:

```text
FAIL - all pass: vale: no call matches ^vale --no-global --no-skip --config \.vale\.ini \.claude/CLAUDE\.md README\.md docs/a\.md \[token=\]$
FAIL - --staged: vale gets the Markdown files among them: no call matches ^vale --no-global --no-skip --config \.vale\.ini README\.md docs/moved\.md docs/new page\.md \[token=\]$
175 passed, 2 failed
```

Proof with the real Vale, in temporary clones of `0133b43d`, exit 0:

```text
--- 1 missing rule, with --no-skip: failed
  72* Google.Jargonn = NO
The rule 'Google.Jargonn' doesn't exist.
fail  vale (1s)
--- 2 timed-out rule, with --no-skip: failed
E100 [docs/probe.md] Runtime error
rule 'Courses.Slow': regexp2: match timed out after 2s
fail  vale (12s)
--- 3 the same, --staged: failed
rule 'Courses.Slow': regexp2: match timed out after 2s
fail  vale (2s)
--- 4 timed-out rule, without the option: passed
W101 Skipped Courses.Slow on docs/probe.md, where one of its patterns did not finish within 2s.
ok    vale (10s)
--- 5 missing rule, without the option: passed
W101 The rule 'Google.Jargonn' doesn't exist; Vale is ignoring its setting.
ok    vale (7s)
all five runs as expected
```

## Gap closure after the first verification

- `.vale.ini` and the update-dependencies skill said that a rule below `MinAlertLevel` still runs. The verifier measured
  that it does not. The levels stay, the header of `.vale.ini` gives the true reason, and the skill points to it.
- ADR-0019 said that a line naming a missing rule fails the hook too. The hook runs Vale only for a staged Markdown
  file, and the record says so now.
- Three comments of `.vale.ini` stand where they belong and say what the rules find here: the older ones of `Ordinal`
  and `Anthropomorphism`, and the new one of `CodeLineLength`.

## The levels of the new rules

The findings were counted with v0.8.0 and every rule switched on, on the documents of `c3c22b3f`, so before this
change fixed the three table headings. "Files" counts the 114 files in scope. The verifier counted again with the same
result.

| Rule                      | Level of the style | Findings (files) | What it reports, and why it has this level here                                                                                                                                       | Level here |
| ------------------------- | ------------------ | ---------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ---------- |
| `AltText`                 | warning            | 0                | An alternative text that starts with "image of". The default stays                                                                                                                    | warning    |
| `LinkText`                | warning            | 0                | A link text such as "here" or "this page". The default stays                                                                                                                          | warning    |
| `TableHeadingPunctuation` | warning            | 0                | A table heading that ends with punctuation. The default stays                                                                                                                         | warning    |
| `TableHeadings`           | warning            | 3 (2)            | A table heading in lower case. All three are true, beside headings with a capital letter, and this change fixes them. The default stays                                                   | warning    |
| `Placeholders`            | suggestion         | 0                | `MY_NAME` and `YOUR_NAME`. Our placeholder is `<name>`, so every finding in our own text would be right                                                                               | warning    |
| `UIElements`              | suggestion         | 0                | "hamburger menu", "navigation pane", "menu item", "toggle the". Our instructions name an element by its label, such as "Inspections", so a finding would be right     | warning    |
| `CodeLineLength`          | suggestion         | 1,218 (37)       | A line of a code block with more than 80 characters. The blocks hold commands, code samples, recorded output and drafts, which stay verbatim                                                        | off        |
| `CodeOmissions`           | suggestion         | 0                | A line of a code block that holds only an ellipsis; it wants a comment there. 148 of the 202 blocks hold recorded output or Markdown drafts, where the line belongs to the quoted text | off        |
| `ListCapitalization`      | suggestion         | 157 (38)         | A list item in lower case. That is the house style: 133 items, most of them continuing their introducing sentence, and 24 names                                                       | off        |
| `Slashes`                 | suggestion         | 48 (16)          | A slash between two words or numbers. All findings are wrong: 42 repository names such as `detekt/detekt`, two API paths, two quotations and "decide/evolve" twice                     | off        |
| `FileTypes`               | suggestion         | 3 (3)            | An extension where the type name could stand. `.env` is the name of one file, only `.mmd` files are rendered to SVG, and `.kt` leaves out `.kts`, so the type name would say less     | off        |
| `AltTextLength`           | suggestion         | 1 (1)            | An alternative text of more than 155 characters. It is the board of `docs/event-model/overview.md`, and `EventModelPageArchitectureTest` demands a name for every frame               | off        |
| `PhoneNumbers`            | suggestion         | 0                | A phone number without hyphens. The documentation has no phone numbers, so a finding would always be wrong                                                                            | off        |
| `UILabels`                | suggestion         | 0                | "select the **X** button" and a bold label that ends with an ellipsis. The second part contradicts the documentation, which quotes menu labels verbatim ("Import Profile...")         | off        |

The changed rules keep their level. `Ordinal` (now with a word boundary) and `Spelling` are off, and switched on they
give the same 5 and 21 findings as before. `We` is a warning and reports the same one place. Two older rules that are
off have no findings either, and v0.8.0 does not change them: `DateFormat` wants the American form of a date, and
`Jargon` lists "camel case" and "swim lane", which are ordinary terms of code and of Event Modeling.

## Decisions Made

None beyond the plan; its patches were applied word for word.

## Deviations from Plan

**1. [Rule 3 - Blocking] The proof command of task 1 was refused, and ran without any removal**

- **Found during:** Task 1
- **Issue:** A built-in safety check of Claude Code refused the plan's command, because it runs `rm -rf` on a shell
  variable inside `bash -c`. The command did not run.
- **Fix:** The same five cases ran without a removal. The last case uses a second fresh clone instead of deleting the
  planted rule, the clones stay in the session scratchpad, and each case prints the lines of Vale that decide it.
- **Committed in:** no file changed

**2. [Rule 3 - Blocking] The clean-up traps of two other verification commands were left out**

- **Found during:** Tasks 2 and 3
- **Issue:** The first command of each has the same `trap "rm ..." EXIT` inside `bash -c`. These two were not attempted
  in that form.
- **Fix:** Both ran without the trap, with their temporary files in the session scratchpad. Their checks are unchanged.
- **Committed in:** no file changed

**Total deviations:** 2, both about removing temporary files. No check was weakened.

Task 1 is marked `tdd="true"`, and its action asks for one commit, so the red test state has no commit of its own.
Every Gradle call got `--no-watch-fs`, and the lint ran in two halves, as the orchestrator asked.

## Verification

Qodana did not run: no Kotlin or Gradle file changed.

1. `mise x -- bash scripts/test-lint.sh`: 175 passed, 2 failed, as expected. On `58ae0408` with the test edit only.
2. `bash -c 'set -eu; mise x -- bash scripts/test-lint.sh; mise x -- scripts/lint.sh shellcheck editorconfig typos vale; mise x -- ./gradlew spotlessCheck --no-watch-fs --console=plain'`:
   177 passed, 4 steps passed (0 errors, 5 warnings), `BUILD SUCCESSFUL`. On the content of `0133b43d`.
3. The proof of task 1, on `0133b43d`: "all five runs as expected", exit 0.

```shell
bash -c 'set -eu; tree=$(mktemp -d /private/tmp/claude-501/s/981678287455/scratchpad/proof.XXXXXX); echo "clones kept in $tree"; export MISE_TRUSTED_CONFIG_PATHS="$tree"; git clone -q --local . "$tree/repo"; git clone -q --local . "$tree/repo2"; cd "$tree/repo"; try() { if mise x -- scripts/lint.sh "$@" >"$tree/log" 2>&1; then echo passed; else echo failed; fi; }; show() { echo "--- $1"; grep -E "$2" "$tree/log" | head -4; }; printf "Google.Jargonn = NO\n" >>.vale.ini; test "$(try vale)" = failed; grep -q "Google.Jargonn.* exist" "$tree/log"; show "1 missing rule, with --no-skip: failed" "Jargonn|W1|E1|exist|^fail|^ok"; git checkout -q .vale.ini; printf "extends: existence\nmessage: slow\nlevel: error\nscope: raw\nnonword: true\ntokens:\n  - \"(?:a|aa)+(?<=aaaaaaaa)[0-9]\"\n" >config/vale/styles/Courses/Slow.yml; printf "# Probe\n\n\140%060d\140\n" 0 | tr 0 a >docs/probe.md; git add docs/probe.md; test "$(try vale)" = failed; grep -q "match timed out" "$tree/log"; show "2 timed-out rule, with --no-skip: failed" "timed out|Skipped|W1|E1|^fail|^ok"; test "$(try --staged vale)" = failed; show "3 the same, --staged: failed" "timed out|Skipped|^fail|^ok"; sed "s/ --no-skip / /" scripts/lint.sh >"$tree/old"; cat "$tree/old" >scripts/lint.sh; test "$(try vale)" = passed; grep -q "Skipped Courses.Slow" "$tree/log"; show "4 timed-out rule, without the option: passed" "timed out|Skipped|W1|^fail|^ok"; cd "$tree/repo2"; sed "s/ --no-skip / /" scripts/lint.sh >"$tree/old"; cat "$tree/old" >scripts/lint.sh; printf "Google.Jargonn = NO\n" >>.vale.ini; test "$(try vale)" = passed; grep -q "Google.Jargonn.* exist" "$tree/log"; show "5 missing rule, without the option: passed" "Jargonn|W1|exist|^fail|^ok"; echo "all five runs as expected"'
```

4. The blob and checksum command of task 2, on the staged content of `7f52102c`: 53 blob ids equal, `Google.zip: OK`.
   The blob ids of `HEAD` were compared again after the commit and are equal.

```shell
bash -c 'set -euo pipefail; tag=ec1d265d724fc54803b90b88a7b62cfc08a2163e; work=$(mktemp -d /private/tmp/claude-501/s/981678287455/scratchpad/blobs.XXXXXX); echo "work dir $work"; git ls-files -s -- config/vale/styles/Google >"$work/index"; awk "{print \$2, \$4}" "$work/index" | sed "s#config/vale/styles/##" | sort >"$work/here"; gh api "repos/vale-cli/Google/git/trees/$tag?recursive=1" --jq ".tree[] | select(.type == \"blob\" and ((.path | startswith(\"Google/\")) or .path == \"LICENSE\")) | .sha + \" \" + (if .path == \"LICENSE\" then \"Google/LICENSE\" else .path end)" >"$work/tree"; sort "$work/tree" >"$work/tag"; test "$(wc -l <"$work/tag")" -eq 53; diff "$work/here" "$work/tag"; echo "53 blob ids equal"; gh release download v0.8.0 -R vale-cli/Google -p Google.zip -D "$work"; echo "$(sed -n "s/^  \`\([0-9a-f]\{64\}\)\`$/\1/p" config/vale/README.md)  $work/Google.zip" | shasum -a 256 -c -'
```

5. The level check of task 2, on the content of `7f52102c`: exit 0, 4 lint steps passed, 0 errors and 8 warnings (the 5
   of before and the 3 of `TableHeadings` that task 3 fixes).

```shell
bash -c 'set -eu; test "$(grep -l "^level: suggestion" config/vale/styles/Google/*.yml | wc -l)" -eq 19; for file in $(grep -l "^level: suggestion" config/vale/styles/Google/*.yml); do rule=$(basename "$file" .yml); grep -qxE "Google\.$rule = (NO|warning)" .vale.ini || { echo "runs unseen: $rule"; exit 1; }; done; for rule in AltText LinkText TableHeadings TableHeadingPunctuation; do grep -qw "Google.$rule" .vale.ini || { echo "without a level: $rule"; exit 1; }; done; if git grep -nE "v0\.7\.2|a52f6676|c1f61ae1" -- NOTICE REUSE.toml config .vale.ini; then exit 1; fi; mise x -- scripts/lint.sh editorconfig reuse typos vale'
```

6. `mise x -- ./gradlew spotlessCheck checkNotice --no-watch-fs --console=plain`: `BUILD SUCCESSFUL` (`checkNotice`
   from the build cache). On the content of `7f52102c`.
7. The text check of task 3, on the content of `84e4974d`: passed, 0 errors and the same 5 warnings as before the task.

```shell
bash -c 'set -euo pipefail; if grep -n "^<title>" docs/upstream/0033-gsd-commit-drops-file-deletion.md; then exit 1; fi; log=$(mktemp /private/tmp/claude-501/s/981678287455/scratchpad/t3.XXXXXX); echo "log $log"; mise x -- scripts/lint.sh typos vale | tee "$log"; if grep -E "Google\.(AltText|LinkText|TableHeading|Placeholders|UIElements)" "$log"; then exit 1; fi; title=$(sed -n "s/^title: //p" .planning/todos/pending/2026-12-30-decide-on-vale-s-ignoredpaths-key-and-digest-pinned-packages.md); test -n "$title"; grep -qF "\"$title\"" docs/adr/0019-prose-linting-and-spell-checking.md; echo "all checks of command 1 passed"'
```

8. `mise x -- ./gradlew spotlessCheck checkAdrs :architecture-rules:architectureTest :code-rules:architectureTest --no-watch-fs --console=plain`:
   `BUILD SUCCESSFUL` (both architecture suites from the build cache). On the content of `84e4974d`.
9. `mise x -- scripts/lint.sh --skip shell-tests-and-isolation`: 18 steps, 18 passed, exit 0. On `84e4974d`.
10. `mise x -- scripts/lint.sh shell-tests-and-isolation`: 1 step, 1 passed (765 s), exit 0. On `84e4974d`.
11. `git diff --name-only origin/main...HEAD` lists the 29 files of the plan and the PLAN.md;
    `git diff --diff-filter=D --name-only origin/main...HEAD` prints nothing. On `84e4974d`.

## Issues Encountered

- GitHub's rendering of the reflowed UP-0033 was not checked again. The commit message now stands in one code span on one
  line, and the pull request shows the rendered file.
- The five warnings that were there before this task stay. One lies in ADR-0030, which another lane owns.

## User Setup Required

None.

## Next Phase Readiness

The pull request changes governed paths (`.vale.ini`, `config/vale/styles/Google/**`, `REUSE.toml`, `scripts/lint.sh`),
so it needs the `governance-approved` label. The new todo still has to go into the list in STATE.md.

## Self-Check: PASSED

Commits `0133b43d`, `7f52102c` and `84e4974d` are ancestors of `HEAD`, the new todo and this file exist, and the tree
holds no other change.

---
*Quick task: 261230-9bo*
*Completed: 2026-12-30*

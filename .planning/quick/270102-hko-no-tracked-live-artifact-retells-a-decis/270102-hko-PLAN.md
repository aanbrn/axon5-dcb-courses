---
phase: quick-270102-hko
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .claude/skills/independent-reviews/SKILL.md
  - .claude/skills/orchestrate-gsd/SKILL.md
  - .github/workflows/ci.yml
  - .github/workflows/dependency-submission.yml
  - .planning/todos/pending/2026-12-07-re-enable-gradle-lock-file-maintenance-with-a-seven-day-cool.md
  - .planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md
  - .vale.ini
  - _typos.toml
  - build-logic/src/main/kotlin/courses.diagrams.gradle.kts
  - build-logic/src/main/kotlin/courses.governance.gradle.kts
  - build-logic/src/main/kotlin/courses.licences.gradle.kts
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheck.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/DependencyLicenceCheck.kt
  - config/vale/styles/Courses/Axoniq.yml
  - docs/adr/0002-codeql-kotlin-analysis.md
  - docs/adr/0016-ci-dependency-downloads.md
  - docs/adr/0019-prose-linting-and-spell-checking.md
  - docs/adr/0030-upstream-publication-after-reviews-and-approval.md
  - docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md
  - docs/adr/0048-documentation-for-people-and-skills-for-agents.md
  - docs/tooling.md
  - gradle/libs.versions.toml
  - scripts/ci/wait-for-dependency-snapshots.sh
  - scripts/lint.sh
  - scripts/lint/latin-script.sh
  - scripts/lint/link-cycles.sh
  - scripts/upstream/changed-dependencies.sh
files_deleted: []
autonomous: true
requirements: [DOC-03, CICD-08, UPS-04]

estimate:
  tokens: 20000
  raw_tokens: 40000
  tasks: 1
  confidence: high

must_haves:
  truths:
    - "No tracked live artifact retells a decision of ADR-0001, 0002, 0012, 0013, 0016, 0017, 0019, 0029, 0030, 0031, 0036, 0037, 0040, 0044 to 0050 or 0057: each place names its owner and keeps only what is its own, and the SUMMARY has the table of every place"
    - "Each reason or fact that left a place stands at its owner. Two stood at none and stand there now: that the prose writes \"for example\" (ADR-0019), and that the ruleset requires an up-to-date branch (ADR-0037)"
    - "The texts that contradicted an owner agree with it: the owner of the governed paths in orchestrate-gsd, the owner of the latin-script rule in docs/tooling.md, and what counts as a change in the header of changed-dependencies.sh"
    - "The facts that were out of date in ADR-0002, 0019, 0030 and 0048 are correct, no decision and no criterion changed, and ADR-0002 names UP-0010 as the record that follows the Kotlin retry up"
    - "The sixteen code and configuration files differ in their comments only"
    - "Whoever takes the todo next finds the comparison with the other ADRs and four places that wait for the author"
  artifacts:
    - path: "docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md"
      provides: "The up-to-date branch rule of the ruleset and the ADRs that rely on it"
      contains: "strict_required_status_checks_policy"
    - path: "docs/adr/0002-codeql-kotlin-analysis.md"
      provides: "The state at the time of the spike and the link to the record that follows the retry up"
      contains: "0010-codeql-kotlin-extractor.md"
    - path: "docs/adr/0019-prose-linting-and-spell-checking.md"
      provides: "The versions as those of the adoption"
      contains: "At adoption these were Vale 3.28.1"
    - path: "scripts/upstream/changed-dependencies.sh"
      provides: "How the script finds a change, with the owners of its rules"
      contains: "ADR-0031 decides which versions it compares"
    - path: ".planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md"
      provides: "What is left"
      contains: "Quick task 270102-hko made the comparison for"
  key_links:
    - from: "scripts/lint/link-cycles.sh"
      to: "docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md"
      via: "the header"
      pattern: "What the link check reads"
    - from: ".vale.ini"
      to: "docs/adr/0019-prose-linting-and-spell-checking.md"
      via: "the comment above the scope"
      pattern: "The scope that ADR-0019 decides"
    - from: "scripts/ci/wait-for-dependency-snapshots.sh"
      to: "docs/adr/0057-required-dependency-review-of-pull-requests.md"
      via: "the header"
      pattern: "gives the reason for its bound"
    - from: "docs/adr/0002-codeql-kotlin-analysis.md"
      to: "docs/upstream/0010-codeql-kotlin-extractor.md"
      via: "the last line of the re-enable criteria"
      pattern: "follows the retry up"
---

<objective>
The repository is compared with the 21 ADRs on CI, dependencies, upstream work, linting and documents, and no live text
retells one of their decisions any more.

Purpose: a copy of a decision goes wrong unnoticed when its owner changes. Three copies contradicted their owner
already, and four ADRs gave an old state as the present one.
Output: 27 changed files, no behaviour changed, and a todo that holds only what is left.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@.claude/skills/verify-before-commit/SKILL.md
</context>

<planning_decisions>
**Base.** This plan stands on main with the first part of the comparison, quick task 270102-hd5. The orchestrator merges
main into the branch of the lane after that part has merged and before the executor starts. Both parts change
`courses.governance.gradle.kts`, at different comments, and the todo. The patches have one line of context, so moved
lines do not matter. The checks compare with the merge base of `origin/main`.

**Owners of the rules this plan touches.** ADR-0029 owns one owner per rule and the review questions, ADR-0048 where a
text belongs, ADR-0041 the governed paths, and `docs/templates/adr.md` the update note of an ADR.

**How each place was decided.** Each was read with its owner open. A copy goes only when the owner holds the fact and
the fact is true today. What a reader needs at that line stays: what it does, an instruction, or a short reason.

**The places that change.** The SUMMARY repeats this table with what each place says now.

| Place | Owner | What happens |
| --- | --- | --- |
| `orchestrate-gsd`, "Both files are governed paths (ADR-0001)" | ADR-0041 | Corrected: ADR-0001 says nothing about governed paths |
| `courses.licences.gradle.kts`, header | ADR-0012 | Cut: why the plugin is applied per module, and the reuse in phase 6. Stays: what the plugin does, and the two instructions |
| `DependencyLicenceCheck.kt`, KDoc, "A second source, such as the npm dependencies" | ADR-0012 | Cut: how the npm half joins. Stays: that a further instance of the task can do it |
| `UpstreamRecordCheck.kt`, KDoc, "**Markers.**" | ADR-0013 | Cut: both directions of the rule, D-45 and the malformed markers |
| `courses.governance.gradle.kts`, comment above `checkUpstreamRecords` | ADR-0013 | Cut: the marker rule. Stays: where the syntax may stand as an example, which no ADR says |
| `courses.diagrams.gradle.kts`, "Documentation diagrams are Mermaid sources" | ADR-0017 | Cut: the pipeline, the pin and what the check compares. Stays: how `docker` is resolved. The ADR was not named before |
| `ci.yml`, job `lint`, "Every check lints all tracked files" | ADR-0036, and for that sentence the header of `scripts/lint.sh` | Cut: all but one line that names the ADR. `docs/tooling.md` tells a person the same about the tracked files |
| `dependency-submission.yml`, header, "A pull request from a fork gets no submission" | ADR-0057 | Cut: that sentence |
| `dependency-submission.yml`, "They are a list of what does not ship" | ADR-0045 | Cut: the reason |
| `dependency-submission.yml`, job `submit`, "The write token reaches only this step" | ADR-0045 | Cut: the description. Now an instruction to whoever edits the job |
| `wait-for-dependency-snapshots.sh`, header, "Why." and "The default bound" | ADR-0057 | Cut: both paragraphs. Both defaults still stand under Environment |
| `.vale.ini`, severity, scope and the two lists of rules | ADR-0019 | Cut: what an error and a warning do, the reason for the scope, and the lists, which set nothing. Moved to ADR-0019: the prose writes "for example". Stays: the sentence on `MinAlertLevel`, which `update-dependencies` refers to, and the reason of each rule that is set |
| `_typos.toml`, "The locale stays at the default" | ADR-0019 | Cut: what the locale accepts |
| `Axoniq.yml`, "The vendor writes its name" | ADR-0019 | Cut: the spelling, its source and the vocabulary. Stays: how the token matches, and that Vale never checks code spans |
| `scripts/lint.sh`, comment above `step_typos` | ADR-0019 | Cut: what both commands cover, the vendored style, and the reason for `--no-skip` |
| `latin-script.sh`, header | ADR-0019 | Cut: the scope. Stays: that a binary file is skipped, and how the script recognises one |
| `docs/tooling.md`, row `latin-script` | ADR-0019 | Corrected: it gave the header of the script as the owner, and that header cites the ADR |
| `link-cycles.sh`, header | ADR-0029, ADR-0028 | Cut: what an artifact, a link and a record are, and what is not read. Stays: how the script works |
| `changed-dependencies.sh`, header | ADR-0031, ADR-0013, ADR-0040 | Cut: what the advisory lists and where, the table of keys, and the products without a key. Corrected: a comment change counts for the wrapper, `.java-version` and `.nvmrc`. Stays: how a change is found, the escaping, why the output of Gradle is harmless, the skipped base and the exit codes |
| `libs.versions.toml`, comment of `guava` | ADR-0045 | Cut: the reason for the flavour. Stays: the instruction to keep it |
| `independent-reviews`, "Reason: on 2026-12-11" | ADR-0044 | Cut: that sentence. The instruction stays |
| ADR-0016, "The seven days of ADR-0046" | ADR-0046 | Cut: the number |
| The todo of 2026-12-07, "seven-day policy", twice | ADR-0046 | Cut: the number. The title and the file name stay, because ADR-0046 and `renovate.json5` name the file |
| ADR-0019, Decision Outcome, "Chosen: Vale 3.28.1" | `mise.toml`, `config/vale/README.md`, ADR-0046 | Corrected: these are the versions of the adoption. Cut: the number of days |
| ADR-0037, Decision Outcome | itself | Added: the ruleset requires an up-to-date branch. Until now only `.github/rulesets/main.json` said so, while ADR-0033 and ADR-0050 rely on it. No record gives a reason, so the ADR gives none |
| ADR-0002, Context and Decision Outcome | itself, UP-0010 | Corrected: the versions and the single Kotlin module are those of the spike, and the extractors cover Kotlin up to 2.4.2x. Added: UP-0010 follows the retry up. The criteria do not change, and the note says that the two records differ |
| ADR-0030, "The records of the fix pull requests that still lack it" and "AxonFramework/AxonFramework has the CodeRabbit bot" | itself | Corrected: UP-0001, UP-0020 and UP-0022 have a section Contract today, and the repository has another name |
| ADR-0048, first note of 2026-12-19, "the Bad consequence above says so" | itself | Corrected: that consequence is gone, and batch 261219-p70 closed the todo |

**The places that keep their text.**

| Place | Owner | Why it stays |
| --- | --- | --- |
| ADR-0015, ADR-0036 on the token, ADR-0003 on the own approval, ADR-0005 on dependency alerts, ADR-0018 and ADR-0033 on downloads and the wrapper, ADR-0043 on finding a skill | ADR-0001, ADR-0016, ADR-0037, ADR-0045, ADR-0046, ADR-0048 | Each uses the decision as a reason of its own and cites it, or is a dated note |
| ADR-0033 and ADR-0050, `update-dependencies`, `handle-incoming-pull-request` and `CONTRIBUTING.md` step 9, the up-to-date branch | ADR-0037 | They use the fact, and they name the ruleset or tell the reader what to do |
| ADR-0012, "Governed gate" | ADR-0041 | Its first sentence repeats the scope, but it says how ADR-0012 secures its own check |
| `LicencePolicy.kt`, KDoc | ADR-0012 | The contract of the class, which says more than the ADR: the order of alias, exception and expression |
| `NoticeCheck.kt`, `courses.governance.gradle.kts` on exceptions, `courses.licences.gradle.kts` on what ships, `NOTICE` | ADR-0012 | A short reason at its setting, and the disclosure that the ADR asks for |
| `CONCERNS.md` on Kotlin analysis and on cooldowns, `INTEGRATIONS.md` and `CONVENTIONS.md` of the codebase map, `SEED-261128-30k` | ADR-0002, ADR-0016, ADR-0040, ADR-0046 | They record a state or a risk in one clause and cite the owner |
| `CONTRIBUTING.md`, `SECURITY.md`, and `docs/tooling.md` on the lint, the reviews and the review of upstream pull requests | ADR-0001, ADR-0019, ADR-0030, ADR-0036, ADR-0044, ADR-0045, ADR-0048, ADR-0049 | Pages for people say what they meet and do (ADR-0048), and they link the ADR |
| `github-settings.sh`, `check-pr-title.sh`, `github-api-poll.sh`, `cooldown.sh`, `claude-md-citations.sh`, `scripts/lib/`, and the header of `lint.sh` with `resolve_token` | ADR-0029, ADR-0036, ADR-0037, ADR-0040, ADR-0046, ADR-0049 | The contract of each script and its output |
| `dependency-submission.yml`, every other comment, and `ci.yml` on `MISE_TOOLS` and `upstream-records` | ADR-0016, ADR-0031, ADR-0036, ADR-0045, ADR-0057 | Each explains the setting on the next line |
| `wait-for-dependency-snapshots.sh`, the rest of the header, and the tests of the changed scripts | ADR-0057 | ADR-0057 leaves the decision per poll to the script, and a test holds the values that it proves |
| `UpstreamRecordRules.kt`, `ExportUpstreamRecords.kt`, the other upstream tasks of `courses.governance.gradle.kts`, `CheckDiagrams.kt`, `RenderDiagrams.kt`, `DiagramStamp.kt`, `ComposeVersions.kt` on `mermaid_cli` | ADR-0013, ADR-0017, ADR-0031 | The contract of each class, and why a task is set up as it is |
| `PackageCycleArchitectureTest.kt`, `RuntimeClasspathArchitectureTest.kt`, `CiMavenMirrorFunctionalTest.kt`, `GradleFixtureRateLimitFunctionalTest.kt` | ADR-0016, ADR-0029, ADR-0045 | What each test proves and how it works |
| `docs/templates/adr.md`, `upstream-record.md`, `event-model-slice.md`, and the checks of `docs/event-model/overview.md` | ADR-0013, ADR-0017, ADR-0031, ADR-0044, ADR-0050 | Instructions to the writer, at the place that the ADRs name |
| `platform/build.gradle.kts` on GHSA-xxph-c9ww-hj94, `renovate.json5` on detekt, `governed-paths.txt`, `mise.upstream.toml`, `config/vale/README.md` | ADR-0019, ADR-0030, ADR-0031, ADR-0045, ADR-0050 | The reason of an entry, or the origin of the copy |
| The skills `merge-pull-request`, `update-dependencies`, `upstream-contribution`, the three `contribute-to-*`, `verify-before-commit`, `writing-for-readers`, `handle-incoming-pull-request`, and `AGENTS.md` | ADR-0019, ADR-0029, ADR-0030, ADR-0044, ADR-0048, ADR-0049, ADR-0050 | Steps that cite the ADR, with the values that the step needs |
| `PROJECT.md` and `ROADMAP.md` on upstream work, `REQUIREMENTS.md` UPS-01 to UPS-04 and GH-06, the decision log of `STATE.md` | ADR-0013, ADR-0019, ADR-0030, ADR-0037, ADR-0044, ADR-0046 | Delivery records, requirements and dated entries |

ADR-0047 has no place outside itself. What 270101-ofy and 270102-cdi settled is not repeated here.

**Open places, which stay unchanged.** The todo lists them, so they do not get lost.

- `select-agent-skills` (three times) and ADR-0014 cite ADR-0044 for the rule that the author confirms the verdict on a
  skill. ADR-0044 covers only texts that people read. Either its scope grows, which changes a decision, or ADR-0014
  states the rule itself.
- The header of `changed-dependencies.sh` says that the output of Gradle reaches the job log unchanged. The rule on log
  text in ADR-0040 names no such exception. Either the ADR names it, or the script is wrong.
- No record says why the ruleset requires an up-to-date branch.
- ADR-0002 asks for a new try of CodeQL on Kotlin when either of two criteria holds, and the first, a real Kotlin module
  in phase 2, has come true. UP-0010 calls its removal criteria the same ones "made observable", but it leaves that one
  out and asks for a supporting bundle and a run. Which record is right decides whether the retry is due.

**What a program prints.** Of the changed scripts only `scripts/lint.sh` prints its header, as its `--help`. The plan
leaves that header alone, and `check.py` compares the help text too.

**Governed files** (`governance/governed-paths.txt`): the 14 files of `governed.diff`. The pull request needs the label
`governance-approved` from the author.

**Not touched:** `.planning/STATE.md`, which stays with the orchestrator, and the sources of `.claude/CLAUDE.md`, so the
generator is not needed. The lint step `claude-md` would fail otherwise.

**Notes in the owners.** ADR-0002, ADR-0019, ADR-0030, ADR-0037 and ADR-0048 get an update note and a new date, because
each gained or corrected a fact. In ADR-0016 only a number became a citation, so it gets none.

**What proves what.** `git apply -R --check` proves once, right after the edits by hand, that they equal the patch. The
lasting check is `check.py`: each of the 16 code and configuration files differs from the base in its comments only, no
comment that a program reads changed, no cut line is back, and each fact of `facts.txt` stands at its owner.

**The long checks run once, at the end, on the commit.** Qodana, because Kotlin and Gradle files change. The step
`shell-tests-and-isolation`, because five shell scripts change. The other lint steps, because `eol` needs a tree without
changes.

**Detectors.** API coverage: nothing detected. Assumption delta: skipped with `phase_unresolved`, because a quick task
has no roadmap section. Schema gate: no schema or migration file changes. Security: the threat model is below.

**What ran while planning**, in a scratch clone of `6d0e5743` with the two patches of the first part on top:

- the three patches apply, and the first two also apply to `6d0e5743` alone
- `check.py` passes: 16 files compared, 149 cut lines, 14 facts. It failed at the base and for each of 24 planted
  changes: a changed value in each of the 16 files, a changed action version comment, an added shellcheck directive, a
  changed usage line, a cut line put back in a script and in the todo, and a fact taken from ADR-0019, from ADR-0057 and
  from the header of `scripts/lint.sh`
- the tests of the five changed scripts pass: 117, 167, 54, 68 and 181 cases
- `checkAdrs`, `checkUpstreamRecords`, `checkToolingInventory`, `checkDiagrams`, `checkClaudeGovernanceSettings`,
  `checkQodanaConfiguration`, `architectureTest`, `spotlessCheck` and `:build-logic:detektMain` pass
- 18 lint steps pass on a commit. `claude-md` needs the GSD installation of the main checkout, which a clone does not
  find
- GitHub reports `strict_required_status_checks_policy` as true for the ruleset `main`
- not run: `:build-logic:check`, the whole build, Qodana and the lint step of the shell tests. They wait for the
  executor
</planning_decisions>

<texts>
The first two blocks are checks for this task only. They live in the scratch directory and are not committed.

`````python check.py
"""Fails when a changed file does more than before, a cut text is back, or a fact is missing at its owner.

Usage: check.py <main> <facts> <patch>...

Everything is compared with the merge base with <main>. Each script, Gradle or configuration file of a patch may differ
in its comments only. A line that a patch removes may stand in its file only as often as before, less the removals and
plus the additions of the patch. A row of <facts> holds an owner and a regular expression for its text without comment
markers and line breaks, separated by " | ".
"""
import collections
import pathlib
import re
import subprocess
import sys
import tomllib

RUBY = "require 'yaml'; require 'json'; print JSON.generate(YAML.parse_stream(STDIN.read).to_ruby)"
USAGE = "scripts/lib/usage.sed"
KOTLIN_COMMENT = re.compile(r"^\s*(//|/\*\*|\*/|\*( |$)).*\n", re.M)
# Comments that a program reads.
READ_BY_PROGRAMS = re.compile(
    r"UPSTREAM: UP-\d{4}|SPDX-\S+ \S+|zizmor: ignore\S*|shellcheck \S+=\S+|# v\d[\w.]*|renovate: datasource.*|^#!.*", re.M
)
# What is left of a file without its comments. A script that prints its header as its help text keeps the header.
MEANING = {
    ".sh": lambda text: run(text, "shfmt", "-mn") + (run(text, "sed", "-n", "-f", USAGE) if "usage.sed" in text else ""),
    ".kt": lambda text: KOTLIN_COMMENT.sub("", text),
    ".kts": lambda text: KOTLIN_COMMENT.sub("", text),
    ".yml": lambda text: run(text, "ruby", "-e", RUBY),
    ".toml": lambda text: str(tomllib.loads(text)),
    ".ini": lambda text: [line for line in text.splitlines() if line and not line.startswith("#")],
    ".md": None,
}


def run(text, *command):
    return subprocess.run(command, input=text, capture_output=True, text=True, check=True).stdout


def patched(path):
    """Yields each file of a patch with its removed and its added lines."""
    for part in re.split(r"^diff --git .*\n", pathlib.Path(path).read_text(), flags=re.M)[1:]:
        header, *hunks = re.split(r"^@@ .*\n", part, flags=re.M)
        lines = [line for hunk in hunks for line in hunk.splitlines()]
        sides = (collections.Counter(line[1:] for line in lines if line.startswith(sign)) for sign in "-+")
        yield re.search(r"^\+\+\+ b/(.*)$", header, re.M)[1], *sides


main, facts, *patches = sys.argv[1:]
base = run(None, "git", "merge-base", main, "HEAD").strip()
problems = []
compared = cut = stands = 0
for path, removed, added in (entry for patch in patches for entry in patched(patch)):
    before = run(None, "git", "show", f"{base}:{path}")
    after = pathlib.Path(path).read_text()
    meaning = MEANING[pathlib.Path(path).suffix]
    if meaning:
        compared += 1
        if meaning(before) != meaning(after):
            problems.append(f"changed in more than its comments: {path}")
        if sorted(READ_BY_PROGRAMS.findall(before)) != sorted(READ_BY_PROGRAMS.findall(after)):
            problems.append(f"a comment that a program reads changed: {path}")
    was, now = (collections.Counter(text.splitlines()) for text in (before, after))
    for line in filter(re.compile("[A-Za-z]").search, removed):
        cut += 1
        if now[line] > was[line] - removed[line] + added[line]:
            problems.append(f"back: {path}: {line.strip()}")
for row in pathlib.Path(facts).read_text().splitlines():
    stands += 1
    owner, pattern = row.split(" | ", 1)
    text = re.sub(r"\s+", " ", re.sub(r"^\s*(#|//|\*)(\s|$)", "", pathlib.Path(owner).read_text(), flags=re.M))
    if not re.search(pattern, text):
        problems.append(f"missing at its owner: {owner}: {pattern}")
print(*problems, f"{compared} files compared, {cut} cut lines, {stands} facts, {len(problems)} problems", sep="\n")
sys.exit(bool(problems) or not (compared and cut and stands))
`````

`````text facts.txt
docs/adr/0002-codeql-kotlin-analysis.md | Phase 2 lands the first real Kotlin module.*must run on Linux x86-64.*UP-0010.*follows the retry up
docs/adr/0012-dependency-licence-policy.md | never from the root project or `allprojects`\. A root task cannot read the outputs of other projects.*A second source joins by producing a CycloneDX
docs/adr/0013-upstream-records-and-workaround-markers.md | Every marker must name an existing record\..*unless its status is `workaround-removed`.*The malformed `UP-00010` or `UP-0001x` are errors.*the workaround becomes permanent
docs/adr/0017-diagrams-rendered-to-svg.md | pinned by tag and multi-architecture index digest.*`\./gradlew checkDiagrams` is part of `check` and compares facts
docs/adr/0019-prose-linting-and-spell-checking.md | the agent files under `\.claude/` are never linted.*`\.vale\.ini` sets no `Packages`.*The locale stays at the default `en`.*a warning is shown and does not fail.*Errors, at the defaults: `Vale\.Spelling`.*Latin abbreviations \(the prose writes "for example"\).*Warnings: `Google\.Will`.*the spelling on the vendor's own website.*so that the rule is its only check.*every tracked file and file name.*one that holds a NUL byte
docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md | A link is one of three forms.*bare target may hold balanced parentheses.*several tracked files share one name.*matches no form.*their sources own them.*no reader sees a link there.*reads no link out of it, because its links cite reasons.*amends this ADR and the check together
docs/adr/0031-dependency-update-advisory-for-upstream-workarounds.md | `uses:` lines of the workflows and of the local actions.*not settled.*never fails on a match.*without a pinned key \(colima, GSD\)
docs/adr/0036-one-lint-script-for-local-and-ci-runs.md | a check of the repository's own is a script under `scripts/lint/`.*no check is skipped.*only step that holds the job token.*when its two invocations drift from the script
docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md | requires an up-to-date branch: `strict_required_status_checks_policy` is true
docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md | the issue draft of UP-0031 grew into a source analysis through two review rounds whose brief asked for evidence
docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md | a new service or library is covered with no edit.*checks nothing out, runs no Gradle and posts the graph that it downloads.*the -android flavour that gRPC requests.*the same -jre jar for either flavour.*`workarounds:guavaVariants`
docs/adr/0057-required-dependency-review-of-pull-requests.md | the action passes on whatever graph GitHub has once its own retry ends.*The retry input of the action is not used.*180 polls 10 seconds apart, 30 minutes.*took 70 to 160 seconds.*it gets no submission and no write token
.planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md | Quick task 270102-hko made the comparison for ADR-0001.*and ADR-0057\. It left four places for the author
scripts/lint.sh | Runs the checks of the CI Lint job over every tracked file \(ADR-0036\)
`````

The files that are not governed, without the todo of 2026-12-30:

`````diff docs.diff
diff --git a/.claude/skills/independent-reviews/SKILL.md b/.claude/skills/independent-reviews/SKILL.md
index 8684c015..5cb14903 100644
--- a/.claude/skills/independent-reviews/SKILL.md
+++ b/.claude/skills/independent-reviews/SKILL.md
@@ -49,4 +49,3 @@ to cut what a user who hit the problem would not write, and to add only what cou
 two sentences of that ADR (bullet Findings judged by their meaning) that say when a finding counts and what stays in the
-record. Reason: on 2026-12-11 two review rounds whose brief asked for evidence turned the issue draft of UP-0031 into a
-source analysis.
+record.
 
diff --git a/.claude/skills/orchestrate-gsd/SKILL.md b/.claude/skills/orchestrate-gsd/SKILL.md
index ac732339..548255e5 100644
--- a/.claude/skills/orchestrate-gsd/SKILL.md
+++ b/.claude/skills/orchestrate-gsd/SKILL.md
@@ -262,3 +262,3 @@ These steps carry out the policy decision of ADR-0004 for every change of `.plan
    decides for such keys.
-4. Ship the change in the pull request of its phase or quick task. Both files are governed paths (ADR-0001), so the
+4. Ship the change in the pull request of its phase or quick task. Both files are governed paths (ADR-0041), so the
    label rule of `merge-pull-request` applies to that pull request.
diff --git a/.planning/todos/pending/2026-12-07-re-enable-gradle-lock-file-maintenance-with-a-seven-day-cool.md b/.planning/todos/pending/2026-12-07-re-enable-gradle-lock-file-maintenance-with-a-seven-day-cool.md
index 1b784635..a2afdb5a 100644
--- a/.planning/todos/pending/2026-12-07-re-enable-gradle-lock-file-maintenance-with-a-seven-day-cool.md
+++ b/.planning/todos/pending/2026-12-07-re-enable-gradle-lock-file-maintenance-with-a-seven-day-cool.md
@@ -21,3 +21,3 @@ The same task moved the cooldown for mise lock file maintenance into mise itself
 `mise.toml`). Gradle has no release-age cooldown of its own, so lifting the minimum release age for Gradle lock file
-maintenance would drop the seven-day policy for its locked versions.
+maintenance would drop the cooldown of ADR-0046 for its locked versions.
 
@@ -26,3 +26,3 @@ maintenance would drop the seven-day policy for its locked versions.
 When Phase 6 introduces Gradle dependency locking (`gradle.lockfile`), decide how Gradle lock file maintenance keeps the
-seven-day policy before turning it back on. Options to weigh: a separate branch or schedule for Gradle lock file
+cooldown of ADR-0046 before turning it back on. Options to weigh: a separate branch or schedule for Gradle lock file
 maintenance with a manual age review, or Renovate's `minimumReleaseAgePackageManagerSync` if it gains Gradle support.
diff --git a/docs/adr/0002-codeql-kotlin-analysis.md b/docs/adr/0002-codeql-kotlin-analysis.md
index e403a57c..b3adc565 100644
--- a/docs/adr/0002-codeql-kotlin-analysis.md
+++ b/docs/adr/0002-codeql-kotlin-analysis.md
@@ -2,3 +2,3 @@
 status: "accepted"
-date: "2026-11-21"
+date: "2027-01-02"
 decision-makers: ["repository author (decision D-24)"]
@@ -15,5 +15,6 @@ without observing a compile: `build-mode: none` does not cover Kotlin, so the la
 
-The build uses Gradle 9.9.2 with Isolated Projects (which forces the configuration cache on), a Gradle
-daemon JVM pinned by criteria, Kotlin 2.4.21 and JDK 25. The CodeQL bundle that matches the pinned
-`github/codeql-action` release v4.39.4 is `codeql-bundle-v2.27.5`; its Kotlin extractors cover 1.8.0 to 2.4.20.
+At the time of the spike the build used Gradle 9.9.2 with Isolated Projects (which forces the configuration cache on), a
+Gradle daemon JVM pinned by criteria, Kotlin 2.4.21 and JDK 25. The CodeQL bundle that matched the pinned
+`github/codeql-action` release v4.39.4 was `codeql-bundle-v2.27.5`, whose documentation gives Kotlin 1.8.0 to 2.4.2x for
+its extractors (UP-0010).
 
@@ -32,3 +33,3 @@ single Kotlin file and a CodeQL leg that always fails or analyses nothing is noi
 The negative result is bounded: the spike ran on a macOS Apple Silicon machine, not on the Linux x86-64
-runner CI uses, and the repository contains a single Kotlin module (the convention sample), so a stronger
+runner CI uses, and the repository then contained a single Kotlin module (the convention sample), so a stronger
 conclusion about the Gradle setup in general is not justified.
@@ -44,2 +45,7 @@ conclusion about the Gradle setup in general is not justified.
 
+- Updated on 2027-01-02 (quick task 270102-hko): no decision and no criterion changed. The versions and the single
+  Kotlin module are those of the spike, and the range of the extractors is the one that UP-0010 found later. The
+  section Re-enable criteria names UP-0010, which follows the retry up. Its removal criteria leave the first re-enable
+  criterion out, and it is not decided which of the two records is right.
+
 ### Spike
@@ -77 +83,3 @@ Gradle flags that defeat caching must keep the configuration cache on (`--rerun-
 `--no-configuration-cache`), because Isolated Projects rejects the latter.
+
+[UP-0010](../upstream/0010-codeql-kotlin-extractor.md) follows the retry up.
diff --git a/docs/adr/0016-ci-dependency-downloads.md b/docs/adr/0016-ci-dependency-downloads.md
index 0083a231..d8fa9d75 100644
--- a/docs/adr/0016-ci-dependency-downloads.md
+++ b/docs/adr/0016-ci-dependency-downloads.md
@@ -179,3 +179,3 @@ Rejected, with one reason each:
   02:21:21 UTC on the mirror, and the `detekt-core` 2.0.0-alpha.8 POM showed 2026-12-11 01:20:01 UTC and 2026-12-12
-  01:56:35 UTC. The seven days of [ADR-0046](0046-seven-day-renovate-cooldown-and-its-exceptions.md) count from that
+  01:56:35 UTC. The cooldown of [ADR-0046](0046-seven-day-renovate-cooldown-and-its-exceptions.md) counts from that
   later time, never from an earlier one, and the mirror's operator decides these timestamps on the same trust basis as
diff --git a/docs/adr/0019-prose-linting-and-spell-checking.md b/docs/adr/0019-prose-linting-and-spell-checking.md
index 101f4628..3ed66e60 100644
--- a/docs/adr/0019-prose-linting-and-spell-checking.md
+++ b/docs/adr/0019-prose-linting-and-spell-checking.md
@@ -2,3 +2,3 @@
 status: "accepted"
-date: "2027-01-01"
+date: "2027-01-02"
 decision-makers: ["repository author (decision of 2026-11-27, quick task 261127-d2o)"]
@@ -51,5 +51,6 @@ in the documentation are a quality risk of their own. The constraints that apply
 
-Chosen: Vale 3.28.1 with Vale core and the Google style v0.7.2, and typos 1.52.2, both gating the pre-commit hook and
-the CI Lint job, from exact pins in `mise.toml` with checksums in `mise.lock`. Both were the newest releases at least
-seven days old at pinning time, the cooldown that Renovate enforces.
+Chosen: Vale with Vale core and the Google style, and typos, both gating the pre-commit hook and the CI Lint job, from
+exact pins in `mise.toml` with checksums in `mise.lock`. At adoption these were Vale 3.28.1, the style v0.7.2 and typos
+1.52.2, the newest releases that had passed the cooldown of
+[ADR-0046](0046-seven-day-renovate-cooldown-and-its-exceptions.md).
 
@@ -94,4 +95,4 @@ error, a warning or off, and the reason for each deviation from the defaults is
 - Errors, at the defaults: `Vale.Spelling`, `Vale.Terms`, `Vale.Avoid`, `Vale.Repetition` and the Google rules for
-  spacing, slang, exclamation marks, periods, optional plurals, times, Latin abbreviations, gender and gender bias.
-  `Courses.Axoniq` is an error as well.
+  spacing, slang, exclamation marks, periods, optional plurals, times, Latin abbreviations (the prose writes "for
+  example"), gender and gender bias. `Courses.Axoniq` is an error as well.
 - Warnings: `Google.Will`, `Google.We`, `Google.FirstPerson`, `Google.HeadingPunctuation`, `Google.Ranges`,
@@ -192 +193,5 @@ staged, so CI is the one that always notices such a line. These probes are never
     the pin of the style v0.9.0 beside the copy of v0.8.0, the lint run of a new checkout passed.
+- Updated on 2027-01-02 (quick task 270102-hko): no decision changed. The versions of the Decision Outcome are those of
+  the adoption, because `mise.toml` and `config/vale/README.md` hold the present ones. `.vale.ini`, `_typos.toml`, the
+  vendor name rule, `scripts/lint.sh` and `scripts/lint/latin-script.sh` cite this record and no longer repeat it. That
+  the rule on Latin abbreviations agrees with the prose stood only in `.vale.ini`, and it stands here now.
diff --git a/docs/adr/0030-upstream-publication-after-reviews-and-approval.md b/docs/adr/0030-upstream-publication-after-reviews-and-approval.md
index 0840bb93..73d18864 100644
--- a/docs/adr/0030-upstream-publication-after-reviews-and-approval.md
+++ b/docs/adr/0030-upstream-publication-after-reviews-and-approval.md
@@ -2,3 +2,3 @@
 status: "accepted"
-date: "2026-12-31"
+date: "2027-01-02"
 decision-makers:
@@ -256,5 +256,4 @@ parity with the IDE (author decisions of 2026-12-08 and 2026-12-09).
   adds where core would give a silent wrong result. `checkUpstreamRecords` does not check the section; the author
-  confirms it when approving the final diff and text, as for the section Local CodeRabbit review. The records of the
-  fix pull requests that still lack it (UP-0001, UP-0020 and UP-0022) get it, confirmed by the author, before the next
-  review finding on their pull request is triaged or the next text about it goes to the author. Why: the resolver of
+  confirms it when approving the final diff and text, as for the section Local CodeRabbit review. The three records that
+  lacked it at the time of this decision, UP-0001, UP-0020 and UP-0022, have it now. Why: the resolver of
   UP-0004 drifted. The author narrowed its contract on 2026-12-08; on 2026-12-10 the merit review of
@@ -329,4 +328,4 @@ reports once a record leaves `open` ([ADR-0013](0013-upstream-records-and-workar
     matched to an installed accessible repo, the CLI falls back to limited/free review behavior until CodeRabbit is
-    installed for that repo or org." (https://docs.coderabbit.ai/cli/index.md). AxonFramework/AxonFramework has the
-    CodeRabbit bot on every pull request, without a `.coderabbit.yaml`.
+    installed for that repo or org." (https://docs.coderabbit.ai/cli/index.md). AxonIQ/AxonFramework has the CodeRabbit
+    bot on every pull request, without a `.coderabbit.yaml`.
   - A local review reads `.coderabbit.yaml` (also `.yml`, `coderabbit.yaml` and `.coderabbit.config.ts`) from the
@@ -380 +379,3 @@ reports once a record leaves `open` ([ADR-0013](0013-upstream-records-and-workar
   would see why it exists at all. The comment was then rewritten to say that the class is a precaution.
+- Update of 2027-01-02 (quick task 270102-hko): no decision changed. The sentence on the three records without a section
+  Contract says that they have it now, and the repository of Axon Framework carries its present name.
diff --git a/docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md b/docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md
index be964ef0..d9af18bf 100644
--- a/docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md
+++ b/docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md
@@ -2,3 +2,3 @@
 status: "accepted"
-date: "2026-12-23"
+date: "2027-01-02"
 decision-makers:
@@ -74,2 +74,7 @@ and is decided here before the file declares it.
 
+The ruleset also requires an up-to-date branch: `strict_required_status_checks_policy` is true. So a pull request merges
+only when its required contexts ran on the newest `main`.
+[ADR-0033](0033-execution-of-the-build-logic-testkit-suite.md) and
+[ADR-0050](0050-routine-renovate-updates-cost-little-review-and-ci-time.md) rely on it.
+
 A change of these settings is a change of that file. It takes effect when the author applies it with
@@ -123,2 +128,4 @@ reports the difference.
   is `scripts/test-github-settings.sh`.
+- Updated on 2027-01-02 (quick task 270102-hko): no decision changed. The Decision Outcome names the up-to-date branch
+  that the ruleset has required since its first version, because other records rely on it and this one did not name it.
 - Revisit when a second person gets merge rights. A required approval, code-owner review and approval of the most recent
diff --git a/docs/adr/0048-documentation-for-people-and-skills-for-agents.md b/docs/adr/0048-documentation-for-people-and-skills-for-agents.md
index 1548715e..0956e3f2 100644
--- a/docs/adr/0048-documentation-for-people-and-skills-for-agents.md
+++ b/docs/adr/0048-documentation-for-people-and-skills-for-agents.md
@@ -2,3 +2,3 @@
 status: "accepted"
-date: "2026-12-19"
+date: "2027-01-02"
 decision-makers:
@@ -160,4 +160,4 @@ and the required checks of ADR-0001 run on every pull request.
 - Update of 2026-12-19 (quick batch 261219-gtj): no decision changed. The procedures of ADR-0004, ADR-0030, the Agent
-  Git Workflow of `.claude/CLAUDE.md` and most of the tooling page moved into skills. The remaining ones are listed in a
-  pending todo, and the Bad consequence above says so.
+  Git Workflow of `.claude/CLAUDE.md` and most of the tooling page moved into skills. The remaining ones went to a todo,
+  which quick batch 261219-p70 closed.
 - Update of 2026-12-19 (quick task 261219-kdq): the data rule of Contributions covers every pull request from outside
@@ -177,2 +177,4 @@ and the required checks of ADR-0001 run on every pull request.
   guide moved from its Notes to the section Contributions.
+- Update of 2027-01-02 (quick task 270102-hko): no decision changed. The first note above says what became of the
+  remaining procedures. It cited a consequence that is gone since they moved.
 - Revisit when Claude Code stops loading project skills by description, when a second agent has to prepare changes, or
diff --git a/docs/tooling.md b/docs/tooling.md
index 11fec533..20f1cfe6 100644
--- a/docs/tooling.md
+++ b/docs/tooling.md
@@ -184,3 +184,3 @@ check only what is particular to this repository:
 | --------------------------- | ------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------- |
-| `latin-script`              | No file holds a letter outside the Latin script                                             | The header of `scripts/lint/latin-script.sh`                                                               |
+| `latin-script`              | No file holds a letter outside the Latin script                                             | [ADR-0019](adr/0019-prose-linting-and-spell-checking.md#decision-outcome)                                  |
 | `claude-tracking`           | The tracked files under `.claude/` are the ones that `.gitignore` admits                    | [ADR-0014](adr/0014-claude-code-skills-and-mcp-servers.md#tracked-files-d-39-amending-aidev-03)            |
diff --git a/gradle/libs.versions.toml b/gradle/libs.versions.toml
index 99541ef4..a8697baa 100644
--- a/gradle/libs.versions.toml
+++ b/gradle/libs.versions.toml
@@ -26,4 +26,3 @@ konsist = "1.0.0-beta.1"
 # In no imported BOM, and no module depends on it directly. :platform constrains it, and the comment there gives the
-# reason and the removal condition. It is the -android flavour because gRPC requests that one. Guava's Gradle module
-# metadata gives a JVM project the -jre jar for either flavour, and Renovate keeps the flavour (workarounds:guavaVariants).
+# reason and the removal condition. Keep the -android flavour, for the reason that ADR-0045 gives.
 guava = "33.8.0-android"
diff --git a/scripts/upstream/changed-dependencies.sh b/scripts/upstream/changed-dependencies.sh
index 0c88544a..f44b1a04 100755
--- a/scripts/upstream/changed-dependencies.sh
+++ b/scripts/upstream/changed-dependencies.sh
@@ -2,5 +2,4 @@
 # SPDX-License-Identifier: MIT
-# Dependency-update advisory (UPS-04, D-32): when a change moves a pinned version, lists the upstream
-# records (docs/upstream/*.md) whose workaround that version might make removable, with their removal
-# criteria, in the job summary and as warning annotations. Advisory only: it never fails on a match.
+# The dependency-update advisory (UPS-04). ADR-0031 decides which versions it compares, which upstream records it names
+# and where it reports them, and ADR-0013 lists the keys.
 #
@@ -8,27 +7,17 @@
 #
-# Changed keys, each compared between the base revision and HEAD (so a moved line or a comment change is
-# not a change):
-#   <key>             a changed, added or removed key of [versions] in gradle/libs.versions.toml
-#   <key>             a changed, added or removed key of [tools] in mise.toml (quotes removed)
-#   mise              the top-level `min_version` of mise.toml differs, the mise version that CI installs
-#   gradle            gradle/wrapper/gradle-wrapper.properties differs
-#   java              .java-version differs
-#   node              .nvmrc differs
-#   action:<o>/<r>    the set of `uses: <o>/<r>@<ref>` lines under .github/workflows/ and .github/actions/ differs for
-#                     <o>/<r>
+# It compares the base revision with HEAD. A key of a TOML file or an action counts as changed when its value differs or
+# when it was added or removed, so a moved line or a changed comment is no change. The Gradle wrapper, .java-version and
+# .nvmrc count as changed with any change of their file.
 #
-# The records come from the Gradle task `exportUpstreamRecords`, which checks the records of the working
-# tree and exports those that are not settled. It runs only when a key changed and needs a Java runtime.
-# The report names a record of the export when its `product` equals a changed key. Products without a pinned
-# key (colima, GSD) never match.
+# When a key changed, the script runs the Gradle task `exportUpstreamRecords`, which needs a Java runtime.
 #
-# Record text is repository-controlled, so no line of it that this script writes may begin a workflow
-# command. In the Markdown summary every line carries a prefix (`### `, `- `, `> `). In the warning
-# annotation `%`, CR and LF are escaped (and `:` and `,` in the title property). What Gradle prints reaches
-# the job log unchanged, as in every Gradle job: the build runs code of the change, which could print
-# anything, and the job holds no secret and no write permission (ADR-0040).
+# No line of record text that this script writes may begin a workflow command (ADR-0040). In the Markdown summary every
+# line carries a prefix (`### `, `- `, `> `). In the warning annotation `%`, CR and LF are escaped (and `:` and `,` in
+# the title property). What Gradle prints reaches the job log unchanged, as in every Gradle job: the build runs code of
+# the change, which could print anything. That is harmless, because the job holds no secret and no write permission
+# (ADR-0040).
 #
-# A missing, empty or all-zero base (a new branch, workflow_dispatch) or a base that is not in the
-# checkout (a force push) skips the advisory with exit 0. Exit codes: 0 success or skipped, 2 usage
-# error, any other a failed git, Gradle or jq command.
+# A missing, empty or all-zero base (a new branch, workflow_dispatch) or a base that is not in the checkout (a force
+# push) skips the advisory with exit 0. Exit codes: 0 success or skipped, 2 usage error, any other a failed git, Gradle
+# or jq command.
 set -euo pipefail
`````

The todo of 2026-12-30:

`````diff todo.diff
diff --git a/.planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md b/.planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md
index c9f609c4..9e5c76aa 100644
--- a/.planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md
+++ b/.planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md
@@ -6,7 +6,10 @@ severity: minor
 files:
+  - .claude/skills/select-agent-skills/SKILL.md
   - .planning/REQUIREMENTS.md
   - build-logic/src/main/kotlin/courses.detekt.gradle.kts
-  - docs/adr/0019-prose-linting-and-spell-checking.md
+  - docs/adr/0002-codeql-kotlin-analysis.md
+  - docs/adr/0014-claude-code-skills-and-mcp-servers.md
+  - docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md
   - docs/tooling.md
-  - scripts/ci/wait-for-dependency-snapshots.sh
+  - docs/upstream/0010-codeql-kotlin-extractor.md
   - scripts/upstream/changed-dependencies.sh
@@ -23,8 +26,5 @@ ADR-0008, ADR-0011, ADR-0018, ADR-0034, ADR-0051 and ADR-0053 and for UP-0012. T
 also say which places keep their text and why. What is left is the comparison with the other ADRs. The planning of the
-second slice met these places, which are not checked against their owners:
+second slice met this place, which is not checked against its owner:
 
-- ADR-0031 and ADR-0040: the header of `scripts/upstream/changed-dependencies.sh`
 - ADR-0035: the comment above `checkStaleSuppressions` in `build-logic/src/main/kotlin/courses.detekt.gradle.kts`
-- ADR-0046: the number of days in ADR-0019
-- ADR-0057: the header of `scripts/ci/wait-for-dependency-snapshots.sh`
 
@@ -36,2 +36,15 @@ Two places contradict ADR-0008. An approved requirement stands behind each, so t
 
+Quick task 270102-hko made the comparison for ADR-0001, ADR-0002, ADR-0012, ADR-0013, ADR-0016, ADR-0017, ADR-0019,
+ADR-0029 to ADR-0031, ADR-0036, ADR-0037, ADR-0040, ADR-0044 to ADR-0050 and ADR-0057. It left four places for the
+author to decide:
+
+- ADR-0014 and the skill `select-agent-skills` cite ADR-0044 for the rule that the author alone confirms the verdict on
+  a skill. ADR-0044 covers only texts that people read.
+- The header of `scripts/upstream/changed-dependencies.sh` says that the output of Gradle reaches the job log unchanged.
+  The rule on log text in ADR-0040 names no such exception.
+- ADR-0037 says that the ruleset requires an up-to-date branch. No record gives the reason.
+- ADR-0002 asks for a new try of CodeQL on Kotlin when either of two criteria holds. The first, a real Kotlin module in
+  phase 2, has come true. UP-0010 calls its removal criteria the same ones, but it leaves that one out and asks for a
+  CodeQL bundle that supports the Kotlin version and for a run on Linux.
+
 ## Solution
`````

The governed files:

`````diff governed.diff
diff --git a/.github/workflows/ci.yml b/.github/workflows/ci.yml
index 99f9d260..ef20f3a7 100644
--- a/.github/workflows/ci.yml
+++ b/.github/workflows/ci.yml
@@ -381,6 +381,3 @@ jobs:
 
-      # Every check lints all tracked files, whatever the pull request changed. scripts/lint.sh, which developers run too,
-      # runs the checks, each repository check being a script under scripts/lint/, and `--ci` never skips one. Two steps
-      # run them, and a test keeps their union equal to the script's step list. Only the zizmor step gets the job token,
-      # as ADR-0036 decides.
+      # ADR-0036 decides the two steps and why only the zizmor step gets the job token.
       - name: Run the zizmor check
diff --git a/.github/workflows/dependency-submission.yml b/.github/workflows/dependency-submission.yml
index 95b551b0..b5df87d1 100644
--- a/.github/workflows/dependency-submission.yml
+++ b/.github/workflows/dependency-submission.yml
@@ -8,5 +8,4 @@ name: Dependency submission
 # The workflow also submits the graph of a pull request from a branch of this repository, so that the Dependency review
-# job of ci.yml can compare the graphs of both commits. A pull request from a fork gets no submission: both jobs are
-# skipped, and nothing here uses a trigger that would hand a fork a write token.
-# docs/adr/0057-required-dependency-review-of-pull-requests.md decides this part.
+# job of ci.yml can compare the graphs of both commits. docs/adr/0057-required-dependency-review-of-pull-requests.md
+# decides this part and says what happens to a pull request from a fork.
 on:
@@ -57,4 +56,3 @@ jobs:
           validate-wrappers: true
-          # ADR-0045 names the excluded projects. They are a list of what does not ship, so a new service or library
-          # is covered with no edit here.
+          # ADR-0045 names the excluded projects and says why this is a list of what to leave out.
           dependency-graph-include-configurations: runtimeClasspath
@@ -70,4 +68,3 @@ jobs:
     steps:
-      # The write token reaches only this step, which downloads the graph of this run and posts it. No repository code
-      # runs in this job: it checks nothing out and runs no Gradle.
+      # Add no checkout and no Gradle run to this job, because it holds the write token (ADR-0045).
       - uses: gradle/actions/dependency-submission@e8fca55a592a1b6a1217db26eec54c8faaf5aceb # v6.5.0
diff --git a/.vale.ini b/.vale.ini
index 5e64d7a0..90af86ca 100644
--- a/.vale.ini
+++ b/.vale.ini
@@ -2,5 +2,4 @@
 #
-# Severity policy. An error fails the hook and the CI job, and a warning is shown and does not fail. MinAlertLevel
-# leaves out every suggestion-level rule without a word, so each one is switched off by name or raised to a warning
-# below, with a reason.
+# MinAlertLevel leaves out every suggestion-level rule without a word, so each one is switched off by name or raised to
+# a warning below, with a reason.
 
@@ -13,4 +12,3 @@ Vocab = Courses
 
-# The scope: the human-facing documentation. Planning artifacts and agent files under .planning/ and .claude/ are never
-# linted.
+# The scope that ADR-0019 decides.
 [{README.md,docs/**/*.md,.github/**/*.md}]
@@ -18,8 +16,5 @@ BasedOnStyles = Vale, Google, Courses
 
-# Errors, at the defaults of the rules: Vale.Spelling, Vale.Terms, Vale.Avoid, Vale.Repetition and the Google rules
-# Spacing, Slang, Exclamation, Periods, OptionalPlurals, AMPM, Latin (matches the "for example" convention), Gender and
-# GenderBias. The Courses rule Axoniq is an error too.
+# The rules that keep their default level, errors and warnings, are listed in ADR-0019 (Severity).
 
-# Warnings. Google.Will, Google.We, Google.FirstPerson, Google.HeadingPunctuation, Google.Ranges, Google.AltText,
-# Google.LinkText, Google.TableHeadings and Google.TableHeadingPunctuation keep their default level.
+# Set to a warning, one reason each.
 # Spaced dashes are valid British usage, so a finding is advisory.
diff --git a/_typos.toml b/_typos.toml
index ce78090c..cb307fbb 100644
--- a/_typos.toml
+++ b/_typos.toml
@@ -1,3 +1,3 @@
-# typos configuration of the spelling gate (ADR-0019). Every entry carries the reason it exists. The locale stays at the
-# default `en`, which accepts British and American spellings; the prose is British.
+# typos configuration of the spelling gate. ADR-0019 decides what the gate covers and that the locale stays at its
+# default. Every entry carries the reason it exists.
 
diff --git a/build-logic/src/main/kotlin/courses.diagrams.gradle.kts b/build-logic/src/main/kotlin/courses.diagrams.gradle.kts
index 09edfc3d..0c5975ef 100644
--- a/build-logic/src/main/kotlin/courses.diagrams.gradle.kts
+++ b/build-logic/src/main/kotlin/courses.diagrams.gradle.kts
@@ -11,7 +11,4 @@ val libs = the<org.gradle.accessors.dm.LibrariesForLibs>()
 
-// Documentation diagrams are Mermaid sources (`.mmd`) rendered to a light and a dark SVG by the `mermaid-cli` image of
-// the catalog, pinned by tag and digest (D-36). `renderDiagrams` runs Docker on demand and is not part of `check`;
-// `checkDiagrams` needs no Docker and fails `check` when a source, an SVG or the pinned image no longer agree with the
-// stamp of the committed SVGs. `docker` is resolved from the build's `PATH` through `ExecutableOnPath`, like `node`,
-// and absent when Docker is not installed, which fails only `renderDiagrams`, with a hint.
+// The render task and the check of ADR-0017. `docker` is resolved from the build's `PATH` through `ExecutableOnPath`,
+// like `node`, and is absent when Docker is not installed, which fails only `renderDiagrams`, with a hint.
 val docsDirectory = layout.projectDirectory.dir("docs")
diff --git a/build-logic/src/main/kotlin/courses.governance.gradle.kts b/build-logic/src/main/kotlin/courses.governance.gradle.kts
index e2e48c1c..244f02ce 100644
--- a/build-logic/src/main/kotlin/courses.governance.gradle.kts
+++ b/build-logic/src/main/kotlin/courses.governance.gradle.kts
@@ -156,5 +156,4 @@ val generateUpstreamIndex =
 
-// Every workaround carries an `UPSTREAM` marker that names a record in docs/upstream/, and a record whose workaround is
-// gone leaves no marker behind (UPS-01, UPS-02). The records and the templates are the only places that may show the
-// marker syntax as an example.
+// The upstream records and the markers in the sources agree, as ADR-0013 decides (UPS-01, UPS-02). The records and the
+// templates are the only places that may show the marker syntax as an example.
 val checkUpstreamRecords =
diff --git a/build-logic/src/main/kotlin/courses.licences.gradle.kts b/build-logic/src/main/kotlin/courses.licences.gradle.kts
index 8fd2dbfc..155f7ab7 100644
--- a/build-logic/src/main/kotlin/courses.licences.gradle.kts
+++ b/build-logic/src/main/kotlin/courses.licences.gradle.kts
@@ -4,9 +4,6 @@ import io.github.aanbrn.courses.buildlogic.licences.LicencePolicy
 
-// Dependency licences (CICD-09, D-30, D-31). Every Kotlin module writes a CycloneDX SBOM of its runtime classpaths and
-// checks each component against the dependency licence policy from `check`.
-//
-// The SBOM plugin is applied per module here and never from the root project or `allprojects`: that is the combination
-// that works under the configuration cache and isolated projects, and a root task cannot read the outputs of other
-// projects under isolated projects. The check therefore runs per module, and every task writes only below its own
-// module's build directory. The SBOMs are also the input Phase 6 reuses for image SBOMs.
+// Dependency licences (CICD-09). Every Kotlin module writes a CycloneDX SBOM of its runtime classpaths and checks each
+// component against the dependency licence policy from `check`. ADR-0012 decides the policy and why both tasks run per
+// module. Never apply the SBOM plugin from the root project or `allprojects`, and let every task write only below the
+// build directory of its own module.
 
diff --git a/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheck.kt b/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheck.kt
index 08a0cf62..ee52f61d 100644
--- a/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheck.kt
+++ b/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheck.kt
@@ -24,6 +24,3 @@ import org.gradle.api.tasks.TaskAction
  *
- * **Markers.** A comment `UPSTREAM: UP-NNNN` next to a workaround must name an existing record, and a record whose
- * `workaround` is `true` has at least one marker unless its status is `workaround-removed`; a record with that status,
- * and a record with `workaround: false`, has none. A `wont-fix` record keeps its markers, because the workaround
- * becomes permanent (D-45). `UP-00010` and `UP-0001x` are malformed markers, not markers of another record.
+ * **Markers.** The markers in the sources and the records agree as the Markers rules of ADR-0013 say.
  */
diff --git a/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/DependencyLicenceCheck.kt b/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/DependencyLicenceCheck.kt
index 1a36a5f5..4dd2be42 100644
--- a/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/DependencyLicenceCheck.kt
+++ b/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/DependencyLicenceCheck.kt
@@ -20,4 +20,4 @@ import org.gradle.api.tasks.TaskAction
  *
- * The SBOM format is the only source-specific part. A second source, such as the npm dependencies of the frontend,
- * joins by producing a CycloneDX document and registering another instance of this task against the same policy.
+ * The SBOM format is the only source-specific part, so a further instance of this task can check the npm half of
+ * ADR-0012.
  */
diff --git a/config/vale/styles/Courses/Axoniq.yml b/config/vale/styles/Courses/Axoniq.yml
index 1a7fa7dc..f008e1f6 100644
--- a/config/vale/styles/Courses/Axoniq.yml
+++ b/config/vale/styles/Courses/Axoniq.yml
@@ -1,5 +1,4 @@
 ---
-# The vendor writes its name "Axoniq" (https://www.axoniq.io/); "AxonIQ" survives only in GitHub organisation paths such
-# as AxonIQ/AxonFramework. The token therefore matches "AxonIQ" only when no path or URL segment character follows it.
-# Code spans are never checked by Vale. The vocabulary accepts the name in any case, so this rule is its only check.
+# The vendor name rule of ADR-0019. The token matches "AxonIQ" only when no path or URL segment character follows it.
+# Code spans are never checked by Vale.
 extends: existence
diff --git a/scripts/ci/wait-for-dependency-snapshots.sh b/scripts/ci/wait-for-dependency-snapshots.sh
index 860ae6f6..0baa46fd 100755
--- a/scripts/ci/wait-for-dependency-snapshots.sh
+++ b/scripts/ci/wait-for-dependency-snapshots.sh
@@ -3,12 +3,4 @@
 # Waits, for a bounded time, until GitHub's dependency graph holds a snapshot of both commits that a pull request
-# compares, the base commit and the head commit.
-#
-# Why. The dependency review action compares the graphs of the two commits, and it passes on whatever graph GitHub has
-# once its own retry ends: a head commit without a snapshot lists no Maven change at all, so the review passes, and a
-# base commit without a snapshot lists every Maven package as added. Its input `retry-on-snapshot-warnings` waits as
-# well, but after its timeout the action logs that it proceeds and reviews what came back. This script waits first and
-# fails when the snapshots do not come, so the review never passes on a graph it did not see. The Dependency submission
-# workflow posts the snapshot of the head commit of a pull request from a branch of this repository, and the push to
-# main posts the one of the base commit. docs/adr/0057-required-dependency-review-of-pull-requests.md
-# decides the review.
+# compares, the base commit and the head commit. docs/adr/0057-required-dependency-review-of-pull-requests.md says why
+# the dependency review needs this wait and gives the reason for its bound.
 #
@@ -45,6 +37,2 @@
 #
-# The default bound is 180 polls 10 seconds apart, 30 minutes, which is at least the 20 + 10 minutes of the timeouts of
-# the two jobs of the submission workflow, so a submission that GitHub still lets run is never cut off. The runs of that
-# workflow on main took 70 to 160 seconds on 2026-12-17 and 2026-12-18.
-#
 # Exit codes: 0 both commits have a snapshot; 1 no complete graph within the attempts, or bash cannot load the helper;
diff --git a/scripts/lint.sh b/scripts/lint.sh
index 1a56727f..c5fccb28 100755
--- a/scripts/lint.sh
+++ b/scripts/lint.sh
@@ -192,6 +192,3 @@ files_to_check() {
 
-# typos reads only _typos.toml and applies its exclusions to the files git lists. Vale reads only .vale.ini, whose
-# section header selects the human-facing documents among the Markdown files; the Google style is vendored, so nothing
-# is downloaded at lint time (ADR-0019). --no-skip fails the step when a rule or a setting cannot run. Without it Vale
-# may only warn, so the step could pass without having checked.
+# ADR-0019 decides both commands, what they cover and why Vale runs with --no-skip.
 step_typos() {
diff --git a/scripts/lint/latin-script.sh b/scripts/lint/latin-script.sh
index 52699a5d..a762e52a 100755
--- a/scripts/lint/latin-script.sh
+++ b/scripts/lint/latin-script.sh
@@ -4,5 +4,4 @@
 # letter, in Unicode category L, whose Script is none of Latin, Common and Inherited: Latin letters with diacritics pass,
-# and so do the Common letters (the micro sign U+00B5), punctuation, symbols and combining marks. The scope is every
-# tracked file and file name, the planning artifacts and the agent files included; ADR-0019 gives the reasons. A tracked
-# file that holds a NUL byte is binary and skipped; that is ripgrep's own test, applied here by a first pass because
+# and so do the Common letters (the micro sign U+00B5), punctuation, symbols and combining marks. ADR-0019 decides the
+# scope and gives the reasons. A binary file, by ripgrep's own test (a NUL byte), is skipped by a first pass, because
 # ripgrep searches a file named on its command line even when it looks binary. ripgrep decides with the Unicode tables
diff --git a/scripts/lint/link-cycles.sh b/scripts/lint/link-cycles.sh
index daeb6ba8..e10539fb 100755
--- a/scripts/lint/link-cycles.sh
+++ b/scripts/lint/link-cycles.sh
@@ -2,25 +2,11 @@
 # SPDX-License-Identifier: MIT
-# The link-cycles step. Low coupling and high cohesion for every repository artifact (ADR-0029) need dependencies that
-# point one way, so the step builds the graph of links between the Markdown artifacts of the tracked tree and fails on a
-# cycle. An artifact is a tracked Markdown file, except that a skill directory (.claude/skills/<name>/ with a tracked
-# SKILL.md) is one artifact. A link is one of three forms, resolved to an artifact (self links dropped):
-#   1. a Markdown link target, inline `](target)` or a reference definition `[label]: target`, without its #anchor, URL
-#      schemes and anchor-only targets skipped, a leading / meaning the repository root. The target is read as in
-#      CommonMark: the <...> form may hold spaces, an unescaped ( ) pair is part of a bare target, a title may follow,
-#      and %XX escapes are decoded;
-#   2. a code span that is only a path with a / in it, ending in .md (and perhaps an #anchor), read from the repository
-#      root first and then from the directory of the source; a bare file name is no link, because several tracked files
-#      share one (README.md);
-#   3. a code span that is only the name of a skill, or any occurrence of .claude/skills/<name> in a line.
-# Plain-text citations (ADR-0013, D-16, a date) match no form. Fenced code blocks are not read, because no reader sees
-# a link there: a fence opens with three or more backticks or tildes, indented by up to three spaces, and closes with at
-# least as many of the same character, as in CommonMark. That Markdown reading, the fences, the destinations and the
-# paths, comes from scripts/lib/markdown-links.awk, which link-anchors shares. In .claude/CLAUDE.md the lines between GSD
-# markers are skipped, as the claude-md step delimits them: their sources own that text (ADR-0028); a start marker with
-# no end marker fails the step, because it would hide every later line. The step reads the whole tracked
-# tree. The only path list is the record class below: a record stays an artifact, so a link into it counts as a
-# dependency, and the step reads no link out of it, because a link out of a record is a citation of its reason. ADR-0029
-# owns the class; a change of it amends the ADR and this list together. A path with a newline fails the step, because the
-# lists below hold one path per line. The report prints paths and line numbers only, never file contents. Tarjan's
-# algorithm runs in POSIX awk: `tsort` differs between BSD and GNU, and neither names the link that closes a loop.
+# The link-cycles step fails when the links between the Markdown artifacts of the tracked tree form a cycle. ADR-0029
+# owns the contract of the check, section "What the link check reads": what an artifact and a link are, what is not read
+# and which files are records. A change of the record class amends the ADR and link_cycles_is_record below together.
+#
+# The Markdown reading, the fences, the destinations and the paths, comes from scripts/lib/markdown-links.awk, which
+# link-anchors shares. The GSD markers of .claude/CLAUDE.md are delimited as the claude-md step delimits them
+# (ADR-0028). A path with a newline fails the step, because the lists below hold one path per line. The report prints
+# paths and line numbers only, never file contents. Tarjan's algorithm runs in POSIX awk: `tsort` differs between BSD
+# and GNU, and neither names the link that closes a loop.
 # The step needs no tool from mise: it lists the tracked files with git and reads them with awk, sort and sed (POSIX awk,
`````
</texts>

<tasks>

<task type="tracer">
  <name>Task 1: Each place cites its owner, and each fact stands there</name>
  <files>.claude/skills/independent-reviews/SKILL.md, .claude/skills/orchestrate-gsd/SKILL.md, .github/workflows/ci.yml, .github/workflows/dependency-submission.yml, .planning/todos/pending/2026-12-07-re-enable-gradle-lock-file-maintenance-with-a-seven-day-cool.md, .planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md, .vale.ini, _typos.toml, build-logic/src/main/kotlin/courses.diagrams.gradle.kts, build-logic/src/main/kotlin/courses.governance.gradle.kts, build-logic/src/main/kotlin/courses.licences.gradle.kts, build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheck.kt, build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/DependencyLicenceCheck.kt, config/vale/styles/Courses/Axoniq.yml, docs/adr/0002-codeql-kotlin-analysis.md, docs/adr/0016-ci-dependency-downloads.md, docs/adr/0019-prose-linting-and-spell-checking.md, docs/adr/0030-upstream-publication-after-reviews-and-approval.md, docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md, docs/adr/0048-documentation-for-people-and-skills-for-agents.md, docs/tooling.md, gradle/libs.versions.toml, scripts/ci/wait-for-dependency-snapshots.sh, scripts/lint.sh, scripts/lint/latin-script.sh, scripts/lint/link-cycles.sh, scripts/upstream/changed-dependencies.sh</files>
  <precondition>The branch holds the first part of the comparison: the todo of 2026-12-30 names quick task 270102-hd5. When it does not, the orchestrator has not merged main yet: stop and report.</precondition>
  <read_first>
The tables above and the patches `docs.diff`, `todo.diff` and `governed.diff`.
  </read_first>
  <action>
Work from the root of the lane worktree, and run each git command alone, because the sandbox refuses git in a pipe, a
chain, a loop or with a redirect. `D` in this plan is `/private/tmp/claude-501/s/981678287455/scratchpad/hko-run`.

1. Run the first verify line, which writes the five blocks of this plan into `D`.
2. Run `git apply --index` on `docs.diff`, which brings the owners first. When it does not apply, stop and report, and
   do not retype it.
3. Run `git apply --index` on `todo.diff`. When it does not apply, because the first part added a place to the list,
   make the same changes with the Edit tool, keep the added place and stage the file.
4. Make the changes of `governed.diff` with the Edit tool only, because these 14 files are governed. When a prompt is
   declined, stop and report. Then run `git apply -R --check` on `governed.diff`, which passes only when the edits equal
   the patch. It proves the typing, so do not repeat it after a later fix. Stage the 14 files by name.
5. When you met another retelling while you worked, add it to the list of the todo and change nothing else for it. The
   todo stays in `pending/`.
6. Ask the review questions of ADR-0029 (section Confirmation) about the changed files and run the verify commands up to
   the build. Commit as `docs: cite the owner of each decision on CI, linting and documents (quick task 270102-hko)`.
7. On the commit, run Qodana and the last two lint commands, each into a log in `D`, as section 4 of
   `verify-before-commit` says. When one of them asks for a fix in a comment or a text, make it, run the verify commands
   up to the build again and commit it. Then repeat the lint, and Qodana too when it failed or when the fix changed a
   Kotlin or Gradle file.
8. Write the SUMMARY with the two tables of this plan (for a place that changed also what it says now), the open places,
   the corrections and the Verification list that `verify-before-commit` asks for. Leave it uncommitted, because the
   orchestrator commits it. Delete the directory `D`.

Change comments and texts only. When a check asks for more than that, stop and report.
  </action>
  <verify>
    <automated>P=.planning/quick/270102-hko-no-tracked-live-artifact-retells-a-decis/270102-hko-PLAN.md; D=/private/tmp/claude-501/s/981678287455/scratchpad/hko-run; mkdir -p "$D"; rc=0; for n in check.py facts.txt docs.diff todo.diff governed.diff; do awk -v n="$n" '/^`````/ { p = ($2 == n); next } p' "$P" > "$D/$n"; test -s "$D/$n" || { echo "empty: $n"; rc=1; }; done; (exit $rc)</automated>
    <fails_when>non-zero exit, with the name of a block that is missing from the plan</fails_when>
    [VALIDATED: exit 0, and the five files equal the ones that the scratch clone proved; exit 1 with a name that the plan lacks]
    <automated>D=/private/tmp/claude-501/s/981678287455/scratchpad/hko-run; mise x -- python3 -I "$D/check.py" origin/main "$D/facts.txt" "$D/docs.diff" "$D/todo.diff" "$D/governed.diff"  # exit status [HEAD=1 EXPECT==0]</automated>
    <fails_when>non-zero exit: a code or configuration file changed in more than its comments, a comment that a program reads changed, a cut line is back, or a fact is missing at its owner</fails_when>
    [VALIDATED: 16 files compared, 149 cut lines, 14 facts, 0 problems; exit 1 at the base and for each of 24 planted changes]
    <automated>rc=0; for t in scripts/upstream/test-changed-dependencies.sh scripts/ci/test-wait-for-dependency-snapshots.sh scripts/lint/test-latin-script.sh scripts/lint/test-link-cycles.sh scripts/test-lint.sh; do env -u GH_TOKEN mise x -- bash "$t" || rc=1; done; (exit $rc)</automated>
    <fails_when>non-zero exit, or a summary line does not say "0 failed"</fails_when>
    [VALIDATED: 117, 167, 54, 68 and 181 passed, 0 failed]
    <automated>env -u GH_TOKEN mise x -- scripts/lint.sh actionlint zizmor shellcheck editorconfig reuse typos vale latin-script link-cycles link-anchors skill-mapping claude-md claude-md-citations claude-tracking</automated>
    <fails_when>non-zero exit, or "lint: all selected steps passed" is absent</fails_when>
    [VALIDATED: every step but claude-md passes in the scratch clone; claude-md needs the GSD installation of the main checkout, which a clone does not find]
    <automated>mise x -- ./gradlew :build-logic:check --console=plain</automated>
    <fails_when>non-zero exit, or "BUILD SUCCESSFUL" is absent</fails_when>
    Not run while planning: no case of its TestKit suite reads a text of the changed comments. Its detektMain passes in the scratch clone.
    <automated>mise x -- ./gradlew build --console=plain</automated>
    <fails_when>non-zero exit, or "BUILD SUCCESSFUL" is absent</fails_when>
    [VALIDATED: the document checks, spotlessCheck and architectureTest, which it includes, pass in the scratch clone; the rest was not run while planning]
    <automated>scripts/qodana.sh</automated>
    <fails_when>non-zero exit: 255 means findings, any other status means that no analysis ran</fails_when>
    Not run while planning: it reads the commit of this task.
    <automated>env -u GH_TOKEN mise x -- scripts/lint.sh --skip shell-tests-and-isolation</automated>
    <fails_when>non-zero exit, or the last line names failed steps or a PARTIAL run</fails_when>
    [VALIDATED: every step but claude-md passes in the scratch clone, for the reason given above]
    <automated>env -u GH_TOKEN mise x -- scripts/lint.sh shell-tests-and-isolation</automated>
    <fails_when>non-zero exit, or "lint: all selected steps passed" is absent</fails_when>
    Not run while planning: it runs every shell test, once, on the commit of this task.
  </verify>
  <done>
Each of the 27 files cites its owners or holds the fact that belongs there, the 16 code and configuration files differ
in their comments only, the todo is pending with only what is left, the build, Qodana and the whole lint pass on the
commit, and the SUMMARY holds the tables.
  </done>
</task>

</tasks>

<for_the_orchestrator>
Before the executor starts: merge main, with the first part (270102-hd5) in it, into
`gsd/phase-4-adr-comparison-ci-and-docs`.

Afterwards:

- Add the row of this task to `.planning/STATE.md`, and in its entry "[Optional hardening]" replace
  ``decide on `minimumReleaseAgePackageManager: "7 days"` for the npm manager`` with
  ``decide on `minimumReleaseAgePackageManager` with the cooldown of ADR-0046 for the npm manager``.
- The author sets the label `governance-approved` on the pull request, because 14 changed files are governed.
</for_the_orchestrator>

<threat_model>
## Trust Boundaries

| Boundary | Description |
| --- | --- |
| Comments into the programs that read them | shellcheck, zizmor, Renovate, REUSE and `checkUpstreamRecords` read files whose comments change |
| Pull request content into CI | `wait-for-dependency-snapshots.sh`, `changed-dependencies.sh` and the two workflows handle it |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
| --- | --- | --- | --- | --- | --- |
| T-hko-01 | Tampering | A setting or a command of a governed file changes together with its comments, such as a permission, the wait before the dependency review or a lint rule | high | mitigate | `check.py` compares the 16 files without their comments with the base, the tests of the five scripts run, and the author's label covers the 14 governed files |
| T-hko-02 | Elevation of Privilege | A comment that a program reads gets lost or is added, such as a zizmor or shellcheck directive or the version behind an action pin | medium | mitigate | `check.py` compares them too, and zizmor, shellcheck, actionlint and REUSE run |
| T-hko-03 | Repudiation | The reason of a security rule goes with its copy, such as why the submitting job checks nothing out or why the review waits for the snapshots | medium | mitigate | `check.py` checks the fact at its owner, and the job keeps the instruction |
| T-hko-04 | Information disclosure | Private data in a new text | low | mitigate | The new texts name files, records and decisions only |
| T-hko-SC | Tampering | npm/pip/cargo installs | high | mitigate | Nothing is installed and no version changes |

ASVS level 1, block on high. No high threat is open.
</threat_model>

<verification>
- Every verify command passes on the final commit.
- `git diff --name-status --merge-base origin/main` lists the 27 files of `files_modified` with `M`, the files of this
  directory once the orchestrator has committed them, and nothing else.
- Qodana reports zero problems on the last commit that changes a Kotlin or Gradle file.
</verification>

<success_criteria>
- Whoever changes one of these decisions changes one text.
- Whoever reads a comment learns at its line what the line does and where its reason stands.
- No setting, script or task behaves differently.
- The todo is pending and says what is left.
</success_criteria>

<output>
Create `.planning/quick/270102-hko-no-tracked-live-artifact-retells-a-decis/270102-hko-SUMMARY.md` when done, and leave
it uncommitted.
</output>

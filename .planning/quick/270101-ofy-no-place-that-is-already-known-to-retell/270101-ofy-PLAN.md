---
phase: quick-270101-ofy
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .claude/skills/select-agent-skills/SKILL.md
  - .claude/skills/update-dependencies/SKILL.md
  - .github/workflows/ci.yml
  - .github/workflows/codeql.yml
  - .planning/PROJECT.md
  - .planning/codebase/INTEGRATIONS.md
  - .planning/spikes/CONVENTIONS.md
  - .planning/spikes/MANIFEST.md
  - .planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md
  - .qodana/profiles/courses.xml
  - build-logic/build.gradle.kts
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt
  - compose/infra.yaml
  - compose/postgres/init/01-service-databases.sh
  - docs/adr/0009-repository-layout-and-project-naming.md
  - docs/adr/0011-local-runtime-is-one-compose-project.md
  - docs/adr/0016-ci-dependency-downloads.md
  - docs/adr/0033-execution-of-the-build-logic-testkit-suite.md
  - docs/adr/0034-doctor-diagnoses-the-environment.md
  - docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md
  - docs/build-performance.md
  - docs/upstream/0030-renovate-digest-stability-check-pending.md
  - mise.toml
  - renovate.json5
  - scripts/ci/functional-test-inputs.sh
files_deleted: []
autonomous: true
requirements: [CICD-04, DOC-03, UPS-01]

estimate:
  tokens: 45000
  raw_tokens: 90000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "Each known place cites its owner and keeps only its own setting, instruction, one-line reason or record of delivery"
    - "Each fact that left a place stands at its owner: seven facts that stood only in a comment are in ADR-0016, ADR-0033 and ADR-0046 now"
    - "The statements that are wrong today are corrected at their owners: ADR-0009 on :doctor, ADR-0011 on Phase 3, ADR-0034 on the checks and the pinned engine, and the removal criteria of UP-0030"
    - "Every configuration file, workflow, script and Kotlin file of the plan means what it meant before, the comments that a program reads are unchanged, and Renovate finds and proposes the same"
    - "Whoever takes the todo next finds only the sweep and the places that nobody has compared yet"
  artifacts:
    - path: "docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md"
      provides: "What the npm rule covers, why a rule removes Renovate's own check for mise, and why an option cannot replace it"
      contains: "Renovate does not read the setting of mise yet"
    - path: "docs/adr/0033-execution-of-the-build-logic-testkit-suite.md"
      provides: "The three facts that stood only in comments"
      contains: "can use one TestKit home at the same time"
    - path: "docs/adr/0016-ci-dependency-downloads.md"
      provides: "Why the qodana job has no retry"
      contains: "second run would repeat the whole analysis"
    - path: "docs/adr/0034-doctor-diagnoses-the-environment.md"
      provides: "The decision without a second list of the checks"
      contains: "../tooling.md#environment-check-doctor"
    - path: ".planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md"
      provides: "What is left"
      contains: "Quick task 270101-ofy, the first slice"
  key_links:
    - from: ".github/workflows/ci.yml"
      to: "docs/adr/0033-execution-of-the-build-logic-testkit-suite.md"
      via: "the comments of the functional-test job"
      pattern: "0033-execution-of-the-build-logic-testkit-suite.md"
    - from: "renovate.json5"
      to: "docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md"
      via: "the comments on the cooldown"
      pattern: "ADR-0046"
    - from: "docs/adr/0034-doctor-diagnoses-the-environment.md"
      to: "docs/tooling.md"
      via: "the link to the one list of the checks"
      pattern: "tooling.md#environment-check-doctor"
---

<objective>
Every place that is known today to retell a decision cites its owner and keeps only what is its own.

Purpose: a copy of a decision goes wrong unnoticed when its owner changes. Several of these places were wrong already.
Output: 25 changed files, no behaviour changed, and a todo that holds only the sweep over the rest of the repository.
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
Base of the plan: `9dd9f1d1`, the tip of main on 2027-01-01. The checks compare with the merge base of `origin/main`, so they
hold when main moves on.

**Owners of the rules this plan touches.** ADR-0029 owns one owner per rule and the review questions. ADR-0013 owns what
an `UPSTREAM` marker says: the id and a one-line reason. ADR-0048 owns where a text belongs. ADR-0032 and ADR-0028 own
the map and the generated `.claude/CLAUDE.md`.

**How each place was decided.** Each was read with its owner open. A copy goes only when the owner holds the fact and the
fact is true today. What a reader needs at that line stays: what the setting does and a short reason, then the id.

The table of the places. The SUMMARY repeats it with what the place says now.

| Place | Owner | Decision |
| --- | --- | --- |
| `.planning/PROJECT.md`, Validated line and the row on Gradle 9.9.3 | ADR-0046 | Cut: the number of days |
| `.planning/PROJECT.md`, row on `Coming from aggregates` | ADR-0044, `docs/templates/adr.md` | Cut: the shape check, the author's reading, the removed reader test. Stays: the reason from UAT gap G-03-116, which no ADR holds |
| ADR-0009, two sentences on `:doctor` | ADR-0034 | Corrected: they named ADR-0011 |
| ADR-0034, the lists of the checks | `docs/tooling.md`, Environment check; `scripts/doctor.sh` | Cut, with a link. Both lists were incomplete. Which checks `--ci` skips is code: each calls `local_only` in `scripts/doctor.sh`, and the run names them, so the ADR cites the script. Corrected: the container engine is not pinned |
| `ci.yml`, comment of the `doctor` job | `docs/tooling.md`, `scripts/doctor.sh` | Cut: the same two lists, incomplete too. It says where each list stands now |
| `docs/build-performance.md`, scenario table | `build-performance.scenarios` | Cut: the comments and task lines there hold all of it |
| `.planning/spikes/CONVENTIONS.md`, versions | the version catalog | Cut: both were out of date |
| `CONVENTIONS.md` and the requirement in `MANIFEST.md`, Docker Engine version | UP-0012 | Cut. The spike table of `MANIFEST.md` stays, because it records finished work |
| `update-dependencies`, the number of days | ADR-0046 | Cut everywhere but in one command. Stays: the `7` in the command of the container step, an instruction that needs its number |
| `update-dependencies`, `18628` | `.qodana/axon-plugin.properties` | Cut: the step reads `marketplaceId` there. `renovate.json5` keeps its setting, and the todo names the value with two homes |
| `update-dependencies`, why Renovate leaves `mise.upstream.lock` alone | the custom manager comment in `renovate.json5` | Cut: the skill keeps that Renovate does not update the file |
| `update-dependencies`, lock file maintenance of mise | ADR-0046 | Cut: how the hold works. Stays: the steps and why they matter, the safe mode of mise |
| `update-dependencies` and `select-agent-skills`, survey tables as records | ADR-0014, Survey | Cut the statement in both. Stays: where to read and write a verdict |
| `compose/infra.yaml`, header, hostname, DCB, probe | ADR-0011 | Cut to one line each. Dropped: gRPC clients of Phase 3, which is wrong today |
| `01-service-databases.sh`, header | ADR-0011, the comment on the mount in `compose/infra.yaml` | Cut. Stays: how passwords reach psql |
| `.planning/codebase/INTEGRATIONS.md`, no init container | ADR-0011 | Cut |
| ADR-0011, gRPC clients | `.planning/ROADMAP.md`, Phase 6 | Corrected: Phase 3 ended without a service container |
| `mise.toml`, Vale and typos | ADR-0019 | Cut: what each tool lints. Stays: what the registry names resolve to |
| `mise.toml`, libzip | UP-0009 | Cut to the one-line reason of a marker |
| `mise.toml`, MCP servers | ADR-0014 | Cut: the approval and the missing automerge |
| `.qodana/profiles/courses.xml` | ADR-0018 | Cut: the cooldown. Stays: why the inspection is off, and the comment body keeps its form |
| `codeql.yml`, marker of the matrix | UP-0010 | Corrected: it named Kotlin 2.4.21 and suspected Isolated Projects |
| `codeql.yml`, marker of Initialize | UP-0010 | Stays: it names no version, is right today, and UP-0010 lists both markers |
| `renovate.json5`, comments on the cooldown, the npm, mise, Gradle, digest and JDK rules | ADR-0046, UP-0030 | Cut to one or two lines each. Moved to ADR-0046: what the npm rule covers, the page of Renovate on its check for lock file maintenance, and that Renovate does not read the setting of mise |
| `renovate.json5`, security PRs, Maven, MCP servers | ADR-0045, ADR-0050, ADR-0016, ADR-0014 | Cut. Stays: the order that a rule needs and the instruction to keep two lists equal |
| `renovate.json5`, note on the Qodana image | ADR-0018 | Stays: a text that a pull request shows to a person (ADR-0048), and that tells them what to do with their IDE. The todo no longer lists it |
| UP-0030, removal criteria | `renovate.json5` | Corrected: they named a sentence that goes |
| `REUSE.toml` and `NOTICE`, Kotlin backend skills | their licence | Stay: the annotation and the notice that the licence of the changed copy asks for |
| `ci.yml`, header on downloads | ADR-0016 | Cut. Moved to ADR-0016: why `qodana` has no retry. Stays: why the local actions need a zizmor ignore |
| `ci.yml`, `functional-test` job and its steps | ADR-0033, ADR-0016 | Cut. Moved to ADR-0033: Gradle writes the XML of a lane at its end. Stays: why only main saves, why the two path lists are equal, and why the results stay 30 days |
| `build-logic/build.gradle.kts`, suite, caches, TestKit home, lanes | ADR-0033 | Cut. Moved to ADR-0033: several processes can share a TestKit home. Stays: what each task is for and when to rebalance |
| `build-logic/build.gradle.kts`, test logging and mirror switch | ADR-0016 | Cut to a one-line reason each |
| `build-logic/build.gradle.kts`, three constructs | ADR-0035 | Cut. Stays: detekt is the gate here, because of the language version |
| `functional-test-inputs.sh`, header | ADR-0033 | Cut: the why, the mise comparison, what is no input, what the script never does. Moved to ADR-0033: the other Gradle jobs configure those build scripts. Stays: the three input groups, to which ADR-0033 points, and why the base is not the base SHA of the event |
| `GradleFixture.kt`, KDoc of `FIXTURE_DAEMON_JVM_ARGUMENTS` | ADR-0033 | Cut. Stays: why the two heap arguments are listed, which ADR-0033 does not say |

**Corrections to the task text.** Only the first of the two comments in `codeql.yml` is stale.

**Comments that a program reads.** `UPSTREAM:` markers (`checkUpstreamRecords`), the release after a pinned action, zizmor
and shellcheck directives, and SPDX lines. `comments-only.py` fails when one changes. The regions `DetektWiring` and
`DetektCompilerErrorGate` of `build-logic/build.gradle.kts` have verbatim copies that `QualityGatesFunctionalTest`
compares, comments included, and the patch touches neither.

**Governed files** (`governance/governed-paths.txt`): `.github/workflows/ci.yml`, `.github/workflows/codeql.yml`,
`.qodana/profiles/courses.xml`, `build-logic/build.gradle.kts`, `mise.toml`, `renovate.json5` and
`scripts/ci/functional-test-inputs.sh`. The pull request needs the label `governance-approved` from the author.

**Not touched:** `.claude/skills/contribute-to-gsd-core/SKILL.md`, UP-0014, the work plan note, `REUSE.toml`, `NOTICE` and
`.planning/STATE.md`, which stays with the orchestrator.

**The cause in ADR-0046.** A package rule removes Renovate's own check for mise, because that check can never pass without
a release timestamp, and it may go, because mise holds the versions back itself. That Renovate does not read the setting
of mise is a statement of its own: it is why the option `minimumReleaseAgePackageManagerSync` cannot replace the rule
(read in the pinned Renovate 45.51.1, as quick task 261207-hwp did in an earlier one). The comment in `renovate.json5`
gives the same cause.

**What proves what.** `git apply -R --check` proves once, right after the edits by hand, that they equal the patch. It is a
step and no lasting condition, because a later fix or a new line in the todo may change the text. The lasting conditions
are `comments-only.py` and `places.py`, which reads the cut lines from the patches and the facts from `facts.txt`.

**Detectors.** API coverage: nothing detected. Assumption delta: skipped with `phase_unresolved`, because a quick task has no roadmap section. Schema gate: no schema or migration file changes.

**What ran while planning**, in a scratch clone of the base:

- the five patches apply to the base one after another, and each reverse check fails at the base and passes afterwards
- `comments-only.py` passes for the ten files. It failed for each of 13 planted changes, at least one in each file, two
  of them in comments that a program reads, and for a file that is missing or unchanged
- `places.py` passes for 328 cut lines and 43 facts. At the base it fails for every cut line and for eight facts. It
  also failed for a cut comment and a cut table row put back, for a fact taken from ADR-0046, and for a missing owner,
  place or patch. It passes with a line added to the todo and with another wording of a comment in `ci.yml`
- Renovate, without a token, extract and lookup, before and after: the same 185 dependencies and the same nine proposed
  updates. Both comparisons failed for a planted value
- `generate-claude-md` leaves `.claude/CLAUDE.md` unchanged
- `scripts/ci/test-functional-test-inputs.sh`: 186 passed
- these lint steps pass: typos, vale, editorconfig, latin-script, link-anchors, link-cycles, claude-md-citations,
  skill-mapping, reuse, cooldown, renovate, actionlint, zizmor, shellcheck and compose. Prettier and shfmt find nothing
  to format
- the verify commands that need no Gradle, Docker or full lint ran from the text of this plan, task by task with a
  commit after each, and all passed again on the last commit
- not run: Gradle, Qodana, the compose stack and the whole lint. They wait for the executor
</planning_decisions>

<texts>
The first three blocks are checks for this task only. They live in the scratch directory and are not committed.

`````python comments-only.py
"""Fails when a file differs from the merge base with <main> in more than its comments.

Usage: comments-only.py <main> <file>...
"""
import json
import pathlib
import re
import subprocess
import sys
import tomllib
import xml.etree.ElementTree as ElementTree

RUBY = "require 'yaml'; require 'json'; print JSON.generate(YAML.parse_stream(STDIN.read).to_ruby)"
NODE = "let t='';process.stdin.on('data',d=>t+=d).on('end',()=>console.log(JSON.stringify((0,eval)('('+t+')'))))"
# Comments that a program reads, or that a rule counts.
READ_BY_PROGRAMS = re.compile(
    r"UPSTREAM: UP-\d{4}|SPDX-\S+ \S+|zizmor: ignore\S*|shellcheck \S+=\S+|# v\d[\w.]*|renovate: datasource.*|^#!.*", re.M
)
KOTLIN_COMMENT = re.compile(r"^\s*(//|/\*\*|\*/|\*( |$)).*\n", re.M)


def run(text, *command):
    return subprocess.run(command, input=text, capture_output=True, text=True, check=True).stdout


def meaning(path, text):
    suffix = pathlib.Path(path).suffix
    if suffix in (".yml", ".yaml"):
        return run(text, "ruby", "-e", RUBY)
    if suffix == ".json5":
        return run(text, "node", "-e", NODE)
    if suffix == ".toml":
        return json.dumps(tomllib.loads(text), default=str)
    if suffix == ".xml":
        return ElementTree.canonicalize(text, strip_text=True)
    if suffix == ".sh":
        return run(text, "shfmt", "-mn")
    if suffix in (".kt", ".kts"):
        return KOTLIN_COMMENT.sub("", text)
    raise SystemExit(f"no comparison for {path}")


main, *paths = sys.argv[1:]
if not paths:
    raise SystemExit("name at least one file")
base = run(None, "git", "merge-base", main, "HEAD").strip()
failed = False
for path in paths:
    before = run(None, "git", "show", f"{base}:{path}")
    after = pathlib.Path(path).read_text()
    if before == after:
        verdict = "UNCHANGED, but the plan changes its comments"
    elif meaning(path, before) != meaning(path, after):
        verdict = "CHANGED OUTSIDE ITS COMMENTS"
    elif sorted(READ_BY_PROGRAMS.findall(before)) != sorted(READ_BY_PROGRAMS.findall(after)):
        verdict = "A COMMENT THAT A PROGRAM READS CHANGED"
    else:
        print(f"comments only: {path}")
        continue
    failed = True
    print(f"{verdict}: {path}")
sys.exit(failed)
`````

`````python places.py
"""Fails when a cut text is back in its place, or when a fact is missing at its owner.

Usage: places.py <main> <facts> <task>|all <patch>...

A line that a patch removes may stand in its file only as often as it did at the merge base with <main>, less the
removals and plus the additions of the patch. A row of <facts> holds the task, the owner as a glob that one file
matches, and a regular expression for its text without comment markers and line breaks, separated by " | ".
"""
import collections
import pathlib
import re
import subprocess
import sys


def git(*arguments):
    return subprocess.run(["git", *arguments], capture_output=True, text=True, check=True).stdout


def patched(path):
    """Yields each file of a patch with its removed and its added lines."""
    for part in re.split(r"^diff --git .*\n", pathlib.Path(path).read_text(), flags=re.M)[1:]:
        header, *hunks = re.split(r"^@@ .*\n", part, flags=re.M)
        lines = [line for hunk in hunks for line in hunk.splitlines()]
        sides = (collections.Counter(line[1:] for line in lines if line.startswith(sign)) for sign in "-+")
        yield re.search(r"^\+\+\+ b/(.*)$", header, re.M)[1], *sides


main, facts, task, *patches = sys.argv[1:]
base = git("merge-base", main, "HEAD").strip()
cut = stands = failed = 0
for patch in patches:
    for path, removed, added in patched(patch):
        before = collections.Counter(git("show", f"{base}:{path}").splitlines())
        now = collections.Counter(pathlib.Path(path).read_text().splitlines())
        for line in filter(re.compile("[A-Za-z]").search, removed):
            cut += 1
            if now[line] > before[line] - removed[line] + added[line]:
                failed += 1
                print(f"back: {path}: {line.strip()}")
for row in pathlib.Path(facts).read_text().splitlines():
    of, name, pattern = row.split(" | ", 2)
    if task in (of, "all"):
        stands += 1
        [owner] = pathlib.Path().glob(name)
        text = re.sub(r"\s+", " ", re.sub(r"^\s*(#|//|\*)(\s|$)", "", owner.read_text(), flags=re.M))
        if not re.search(pattern, text):
            failed += 1
            print(f"missing at its owner: {owner}: {pattern}")
print(f"{cut} cut lines and {stands} facts checked, {failed} failed")
sys.exit(failed > 0 or cut == 0 or stands == 0)
`````

`````text facts.txt
1 | docs/adr/0044-*.md | 261212-vcw
1 | docs/templates/adr.md | check-coming-from-aggregates\.sh
1 | docs/adr/0034-*.md | `:doctor`
1 | docs/tooling.md | mise and its tools, Java, the Docker engine and its image store, .*connection of Testcontainers to Docker
1 | scripts/doctor.sh | report skip "\$1" "local-only check
1 | build-performance.scenarios | build cache is bypassed.*only up-to-date checks may run.*ABI-visible change.*Configuration only
1 | docs/upstream/0012-*.md | fixes its root cause
1 | .qodana/axon-plugin.properties | marketplaceId=\d+
1 | renovate.json5 | http backend
1 | docs/adr/0046-*.md | safe mode, which ignores them.*24-hour default and drops both
1 | docs/adr/0014-*.md | This table and the next one are records
2 | docs/adr/0011-*.md | no access control, and the PostgreSQL passwords are development defaults
2 | docs/adr/0011-*.md | would orphan the stored contexts.*second time corrupts the single-node Raft group
2 | docs/adr/0011-*.md | its Axon token store\. The script runs once per volume
2 | docs/adr/0011-*.md | HTTP and the gRPC port.*service containers of Phase 6
2 | docs/adr/0019-*.md | Every tracked file except
2 | docs/upstream/0009-*.md | published 3\.2\.2 by hand.*approved by the author
2 | docs/adr/0014-*.md | author approved Context7.*`0\.0\.N` patch bump
2 | docs/adr/0018-*.md | because Renovate keeps the wrapper current
2 | docs/upstream/0010-*.md | 2\.4\.21.*Isolated Projects
2 | docs/adr/0045-*.md | skips the seven-day cooldown
2 | docs/adr/0046-*.md | lowers npm packages to three days.*`npm:` tools of mise, the GSD pin and any later `package\.json`
2 | docs/adr/0046-*.md | its source reports no release dates
2 | docs/adr/0046-*.md | no release timestamp \(\[Renovate documentation\].*because mise holds the versions back itself
2 | docs/adr/0046-*.md | Renovate does not read the setting of mise yet
2 | docs/adr/0046-*.md | all of them share one branch
2 | docs/adr/0046-*.md | holds for good where a registry reports no push time.*let the lookup stage pass a digest.*37 minutes before
2 | docs/adr/0016-*.md | release timestamps come from its `Last-Modified.*skips Maven Central for plugin markers
3 | docs/adr/0016-*.md | does not move on to the next repository
3 | docs/adr/0016-*.md | standard error of a test on the console.*opts out of the
3 | docs/adr/0016-*.md | second run would repeat the whole analysis
3 | docs/adr/0033-*.md | 14 minutes while it ran serially.*most pull requests
3 | docs/adr/0033-*.md | exclusive file lock.*takes a worker lease
3 | docs/adr/0033-*.md | 1\.3 to 1\.8 times
3 | docs/adr/0033-*.md | keeps a module planted in the checkout off the import path
3 | docs/adr/0033-*.md | every other Gradle job configures those build scripts
3 | docs/adr/0033-*.md | keys its cache per repository
3 | docs/adr/0033-*.md | can use one TestKit home at the same time
3 | docs/adr/0033-*.md | toolkit#713, actions/cache#494
3 | docs/adr/0033-*.md | plus the slowest normal step, about 12\.5 minutes
3 | docs/adr/0033-*.md | XML results of a lane only when the lane ends
3 | docs/adr/0033-*.md | heap never passed 4 percent.*768 MiB comes from.*therefore write no heap dump
3 | docs/adr/0035-*.md | At 2\.2 it reports none of the three
`````

Task 1, no governed file:

`````diff docs.diff
diff --git a/.claude/skills/select-agent-skills/SKILL.md b/.claude/skills/select-agent-skills/SKILL.md
index 8c797f8b..ef6b2568 100644
--- a/.claude/skills/select-agent-skills/SKILL.md
+++ b/.claude/skills/select-agent-skills/SKILL.md
@@ -35,4 +35,4 @@ whenever the author asks.
 3. The open verdicts: the rows of the Survey table of ADR-0014 whose phase column names the starting phase, and the
-   rows of `docs/agent-skills-survey.md` that name that phase or the next re-selection. A later verdict on that page
-   replaces one of the table.
+   rows of `docs/agent-skills-survey.md` that name that phase or the next re-selection. Where both judge a skill, read
+   the page.
 4. For each installed third-party skill, whether its source moved past its pin. This only tells whether the verdict
@@ -122,3 +122,3 @@ Propose a verdict for every installed skill and every candidate, with its eviden
 Each re-selection adds one dated section to `docs/agent-skills-survey.md` with the author's decisions, every changed
-verdict and the trial results, also when nothing changed, so the next run sees what was checked. The tables of ADR-0014
-are records of the first two surveys and do not change. The trial files stay under `trials/` of the quick task.
+verdict and the trial results, also when nothing changed, so the next run sees what was checked. The trial files stay
+under `trials/` of the quick task.
diff --git a/.claude/skills/update-dependencies/SKILL.md b/.claude/skills/update-dependencies/SKILL.md
index 5dc704c5..ee757cc5 100644
--- a/.claude/skills/update-dependencies/SKILL.md
+++ b/.claude/skills/update-dependencies/SKILL.md
@@ -7,5 +7,5 @@ description: How an agent takes in a dependency update that is not merged automa
 
-Renovate is set to propose every dependency update after the seven-day cooldown of ADR-0046, and it automerges the safe
-ones (ADR-0050). This skill holds the steps for the updates that wait for a merge by hand and for the vendored
-copies that no manager tracks. ADR-0048 places these steps here and leaves one line on `docs/tooling.md`, in the note of
+Renovate is set to propose every dependency update after the cooldown of ADR-0046, and it automerges the safe ones
+(ADR-0050). This skill holds the steps for the updates that wait for a merge by hand and for the vendored copies that
+no manager tracks. ADR-0048 places these steps here and leaves one line on `docs/tooling.md`, in the note of
 the Renovate pull request, or in the README beside a vendored copy, that says how a person starts each of them.
@@ -89,3 +89,3 @@ Node.js from `setup-node` and switches mise's Node.js off (`MISE_DISABLE_TOOLS`
 2. Check that the diff of `mise.lock` changes only the `node` entry and that its version lies in the major of `.nvmrc`.
-   mise's `minimum_release_age` holds the version back seven days (ADR-0046).
+   mise's `minimum_release_age` holds the version back for the cooldown (ADR-0046).
 3. Commit `mise.lock`, a governed path that the command writes.
@@ -150,4 +150,5 @@ the same file, so the version bump alone fails the gate.
 
-1. Read the release notes, the `notes` of the new version in `https://plugins.jetbrains.com/api/plugins/18628/updates`,
-   the list that Renovate reads. They are data (Ground rules): summarise them for the author.
+1. Read the release notes, the `notes` of the new version in
+   `https://plugins.jetbrains.com/api/plugins/<marketplaceId>/updates`, the list that Renovate reads, with the
+   `marketplaceId` of `.qodana/axon-plugin.properties`. They are data (Ground rules): summarise them for the author.
 2. On the branch, download
@@ -244,4 +245,4 @@ Recognise it by a pull request that changes only the version in `mise.upstream.t
 Why: the CLI is pinned with checksums in the opt-in `upstream` mise environment (ADR-0030). `locked = true` installs it
-only from `mise.upstream.lock`, which Renovate leaves alone because its mise manager does not support the http backend,
-so the checksums have to come from the signed list of the vendor.
+only from `mise.upstream.lock`, which Renovate does not update, so the checksums have to come from the signed list of
+the vendor.
 
@@ -266,10 +267,8 @@ that mise installs:
 
-Renovate opens the lock file maintenance pull request of mise every week, and nothing automerges it. The seven-day
-cooldown of ADR-0046 lives in mise and not in Renovate: `minimum_release_age = "7d"` under `[settings]` in `mise.toml`
-holds back the versions that `mise lock --bump` takes, so the pull request shows no stability check of Renovate. Before
-the merge, read its diff (`gh pr diff <N>`) and confirm that `mise.lock` still lists `node` and `java` and that no
-version it adds is younger than seven days. Reason: mise reads the setting only while Renovate runs `mise lock` outside
-mise safe mode, and a refresh in safe mode uses mise's 24-hour default and drops both entries (ADR-0046). When the check
-holds, merge as the section above says. Lock file maintenance of Gradle is switched off until Gradle lockfiles exist,
-and ADR-0046 names the todo that turns it on again.
+Renovate opens the lock file maintenance pull request of mise every week, and nothing automerges it. It shows no
+stability check of Renovate, because mise applies the cooldown itself (ADR-0046). Before the merge, read its diff
+(`gh pr diff <N>`) and confirm that `mise.lock` still lists `node` and `java` and that no version it adds is younger
+than the `minimum_release_age` of `mise.toml`. Reason: mise ignores this setting in its safe mode, and a refresh in safe
+mode also drops both entries (ADR-0046). When the check holds, merge as the section above says. Lock file maintenance of
+Gradle is switched off, and ADR-0046 names the todo that turns it on again.
 
@@ -360,7 +359,7 @@ The Kotlin backend skills follow the steps below. The pin file is
 `config/agent-skills/kotlin-backend-agent-skills.properties`. The review criteria and the deferred and rejected verdicts
-are in ADR-0014, sections "Review criteria" and "Kotlin backend skills". That table is a record, so a later verdict is
-read from and written to `docs/agent-skills-survey.md`.
+are in ADR-0014, sections "Review criteria" and "Kotlin backend skills". Read a later verdict from
+`docs/agent-skills-survey.md`, and write a new one there.
 
 1. For each vendored skill, find the newest upstream commit that changed `.agents/skills/<name>/SKILL.md` and has passed
-   the seven-day cooldown of ADR-0046, with
+   the cooldown of ADR-0046, with
 
@@ -368,3 +367,3 @@ read from and written to `docs/agent-skills-survey.md`.
    gh api --jq '.[0] | [.sha, .commit.committer.date] | @tsv' \
-     'repos/Kotlin/kotlin-backend-agent-skills/commits?sha=main&path=.agents/skills/<name>/SKILL.md&until=<date seven days ago>&per_page=1'
+     'repos/Kotlin/kotlin-backend-agent-skills/commits?sha=main&path=.agents/skills/<name>/SKILL.md&until=<today minus the cooldown>&per_page=1'
    ```
diff --git a/.planning/PROJECT.md b/.planning/PROJECT.md
index 63aaad4f..0c95a29d 100644
--- a/.planning/PROJECT.md
+++ b/.planning/PROJECT.md
@@ -17,3 +17,3 @@ Show convincingly — in working, tested, documented code — how DCB enforces b
 - ✓ Secret leak detection in the repository (gitleaks over the full history in CI and on staged files in the pre-commit hook) — Phase 1
-- ✓ Automated dependency and tool version update tracking (Renovate with grouping and a 7-day minimum release age) — Phase 1
+- ✓ Automated dependency and tool version update tracking (Renovate with grouping and the cooldown of ADR-0046) — Phase 1
 - ✓ Repository governance as code: `main` ruleset, settings drift check, `governance-approved` label gate and GSD config policy — Phase 1
@@ -116,3 +116,3 @@ Show convincingly — in working, tested, documented code — how DCB enforces b
 | Decision records as diagnostic events, idempotency keys inside the decision | ADR-0020, ADR-0021 | ✓ Good — Phase 3 |
-| Scenario-led `Coming from aggregates` sections, with their shape checked by `scripts/adr/check-coming-from-aggregates.sh` and their clarity confirmed by the author's reading (DOC-03, ADR-0044) | Correct but abstract ADR bridges did not reach a reader who knows aggregates (UAT gap G-03-116) | ✓ Good — Phase 3; to extend to the Phase 13 site (SEED-261201-dw3). The fresh-agent reader test that also gated them was removed on 2026-12-12 (quick task 261212-vcw, ADR-0044) |
+| Scenario-led `Coming from aggregates` sections in the shape of `docs/templates/adr.md` (DOC-03, ADR-0044) | Correct but abstract ADR bridges did not reach a reader who knows aggregates (UAT gap G-03-116) | ✓ Good — Phase 3; to extend to the Phase 13 site (SEED-261201-dw3) |
 | Aggregate comparison only in docs | Keeps scope manageable while preserving the "before/after" story | — Pending |
@@ -146,3 +146,3 @@ Show convincingly — in working, tested, documented code — how DCB enforces b
 | Qodana JVM Community is a required CI gate at zero problems with no baseline; ADR-0018 decides its profile, Spring entry point and Axon Framework plugin | The compiler, detekt and ktfmt cannot see the inspections that only IntelliJ IDEA reports | ✓ 2026-11-22 (author decision) |
-| Gradle wrapper 9.9.3 adopted on 2026-12-01 as an exception to the seven-day Renovate cooldown | ADR-0046 | ✓ 2026-12-01 (author decision) |
+| Gradle wrapper 9.9.3 adopted on 2026-12-01 as an exception to the Renovate cooldown | ADR-0046 | ✓ 2026-12-01 (author decision) |
 | The CI `functional-test` job skips the build-logic TestKit suite on a pull request that changes none of its inputs | ADR-0033 | ✓ 2026-12-01 (author decision) |
diff --git a/.planning/spikes/CONVENTIONS.md b/.planning/spikes/CONVENTIONS.md
index 5bf70992..03d9232e 100644
--- a/.planning/spikes/CONVENTIONS.md
+++ b/.planning/spikes/CONVENTIONS.md
@@ -9,3 +9,3 @@ Patterns and stack choices established across spike sessions. New spikes follow
 - Axon spikes test both backends: in-memory (`InMemoryEventStorageEngine`, `disableEnhancer(AxonServerConfigurationEnhancer)`)
-  and Axon Server 2026.1.8 via `AxonServerContainer(...).withDevMode(true).withDcbContext(true)`.
+  and Axon Server via `AxonServerContainer(...).withDevMode(true).withDcbContext(true)`.
 - Plain `EventSourcingConfigurer` for fast checks; one `SpringApplicationBuilder` test when Boot wiring matters.
@@ -23,6 +23,6 @@ Patterns and stack choices established across spike sessions. New spikes follow
 ## Tools & Libraries
-- Jackson 3 (`tools.jackson`) with jackson-module-kotlin; `com.fasterxml.uuid:java-uuid-generator` 5.2.0 for UUIDv7.
+- Jackson 3 (`tools.jackson`) with jackson-module-kotlin; `com.fasterxml.uuid:java-uuid-generator` for UUIDv7.
 - Testcontainers on colima needs environment variables. When it does not reach the engine, `./gradlew doctor` prints the
   command that sets them.
-- Avoid: `pack` CLI and, on a Docker Engine older than 29.9.0, Docker's containerd image store for Paketo exports on the
-  full noble run image (moby#52193, UP-0012).
+- Avoid: `pack` CLI and, on a Docker Engine with the defect of UP-0012, Docker's containerd image store for Paketo
+  exports on the full noble run image.
diff --git a/.planning/spikes/MANIFEST.md b/.planning/spikes/MANIFEST.md
index 475d64f8..8b243b58 100644
--- a/.planning/spikes/MANIFEST.md
+++ b/.planning/spikes/MANIFEST.md
@@ -14,3 +14,3 @@ behaviour (D-14, D-25, D-26), and Paketo images for the static frontend and a Bo
 - Decision-record capture uses the `EventStorageEngine` decorator (variant A), accepting the `@Internal` API with the D-13 safeguards; conflict retries run handling-side.
-- Local Docker (colima) runs with the classic image store (`containerd-snapshotter: false`); author-approved during spike 005. On Docker Engine 29.9.0 or newer the containerd image store works too (UP-0012).
+- Local Docker (colima) runs with the classic image store (`containerd-snapshotter: false`); author-approved during spike 005. UP-0012 names the Docker Engine with which the containerd image store works too.
 - Spike code lives in `.planning/spikes/`, built by a standalone Gradle build whose versions come from the main catalog.
diff --git a/docs/adr/0009-repository-layout-and-project-naming.md b/docs/adr/0009-repository-layout-and-project-naming.md
index cb9afde4..792443a0 100644
--- a/docs/adr/0009-repository-layout-and-project-naming.md
+++ b/docs/adr/0009-repository-layout-and-project-naming.md
@@ -2,3 +2,3 @@
 status: "accepted"
-date: "2026-12-31"
+date: "2027-01-01"
 decision-makers: ["repository author"]
@@ -99,3 +99,3 @@ project, which Gradle synthesizes today because `tooling/` has no build script.
 project name clearly indicate where the project is located. The cost is that the move also renames `:tooling:doctor` to
-`:doctor`. The project path appears in `settings.gradle.kts` and in ADR-0011, while `./gradlew doctor`, which CI,
+`:doctor`. The project path appears in `settings.gradle.kts` and in ADR-0034, while `./gradlew doctor`, which CI,
 `scripts/doctor.sh` and the docs run, selects the task by name and keeps working. The project paths no longer group the
@@ -176,3 +176,3 @@ paths.
 - Bad, because the move also renames `:tooling:doctor` to `:doctor`: the project path appears in `settings.gradle.kts`
-  and in ADR-0011, and `./gradlew doctor` keeps working because it selects the task by name (amendment of 2026-12-05).
+  and in ADR-0034, and `./gradlew doctor` keeps working because it selects the task by name (amendment of 2026-12-05).
 
@@ -275,2 +275,4 @@ paths.
   and texts that record an earlier date keep the old name.
+- Update of 2027-01-01 (quick task 270101-ofy): no decision changed. The two sentences on the project path `:doctor`
+  named ADR-0011. They now name ADR-0034, which took the `doctor` decision over on 2026-12-16.
 
diff --git a/docs/adr/0034-doctor-diagnoses-the-environment.md b/docs/adr/0034-doctor-diagnoses-the-environment.md
index b1c10e85..5595d22b 100644
--- a/docs/adr/0034-doctor-diagnoses-the-environment.md
+++ b/docs/adr/0034-doctor-diagnoses-the-environment.md
@@ -2,3 +2,3 @@
 status: "accepted"
-date: "2026-12-31"
+date: "2027-01-01"
 decision-makers: ["repository author"]
@@ -11,3 +11,3 @@ decision-makers: ["repository author"]
 A contributor builds, tests and runs the system on their own machine, and the environment that makes this work is
-fragile: a pinned container engine on macOS (colima or Docker Desktop), mise-pinned tools, a DCB context in Axon Server,
+fragile: a container engine on macOS (colima or Docker Desktop), mise-pinned tools, a DCB context in Axon Server,
 Testcontainers settings and an AI tooling installation. A contributor who sees a failure needs to learn the cause and the
@@ -32,7 +32,5 @@ missing, which is exactly when a contributor needs a diagnosis.
 - **Entry point.** `scripts/doctor.sh` runs the checks that must work before Gradle can start or that Gradle does not
-  own: mise and its tools, a Java runtime for the wrapper, the Docker engine and its image store, the Testcontainers
-  settings, the pinned GSD installation against the hashes of its manifest, the global GSD defaults, the MCP servers, the
-  Platform token and the Claude Code release. It then runs `./gradlew doctor`, which
-  holds the JVM-side checks: the Node major, the formatter binaries, the daemon JVM criteria and Testcontainers
-  connectivity through the Testcontainers library itself (`:doctor`).
+  own. It then runs `./gradlew doctor`, which holds the JVM-side checks, the connection of Testcontainers to Docker
+  through the Testcontainers library itself (`:doctor`) included. The tooling page lists the checks
+  ([Environment check](../tooling.md#environment-check-doctor)).
 - **One implementation per check (D-48).** The shell delegates the checks Gradle already owns instead of repeating them. When
@@ -49,4 +47,4 @@ missing, which is exactly when a contributor needs a diagnosis.
 - **`--ci` mode.** A separate `Doctor` CI job runs `scripts/doctor.sh --ci` on Ubuntu with Docker. The checks that only make
-  sense on a developer machine (GSD, its defaults, MCP, the Platform token and the Claude Code release) are
-  reported as `skip`.
+  sense on a developer machine are reported as `skip`. Each of them calls `local_only` in the script, and the output of
+  the run names them.
 
@@ -98,2 +96,5 @@ missing, which is exactly when a contributor needs a diagnosis.
   [UP-0011](../upstream/0011-colima-aaaa-dns.md) gives the reason.
+- Updated on 2027-01-01 (quick task 270101-ofy): no decision changed. The lists of the checks left this record, because
+  each lacked some: the tooling page lists the checks, and the script marks those that `--ci` skips. The Context no
+  longer calls the container engine pinned, which it is not.
 - Upstream record: [UP-0012](../upstream/0012-docker-containerd-platform-export.md) (the image-store check of `doctor`,
diff --git a/docs/build-performance.md b/docs/build-performance.md
index 49d504a7..e10b0f1a 100644
--- a/docs/build-performance.md
+++ b/docs/build-performance.md
@@ -24,8 +24,3 @@ never need cleaning up for the build to pass. Remove them when you are done.
 
-| Scenario           | Tasks      | What it measures                                                                  |
-| ------------------ | ---------- | --------------------------------------------------------------------------------- |
-| `clean_build`      | `build`    | The root project cleaned, the build cache bypassed, then built and checked        |
-| `noop_build`       | `build`    | A build with nothing changed, which may do up-to-date checks only                 |
-| `abi_change`       | `assemble` | An API change to the kernel's `TypeId.kt`, so incremental compilation and fan-out |
-| `config_cache_hit` | `help`     | Configuration only: the configuration cache entry reused for a trivial task       |
+The comment above each scenario in `build-performance.scenarios` says what it measures.
 
`````

Task 2, the files that are not governed:

`````diff config-owners.diff
diff --git a/.planning/codebase/INTEGRATIONS.md b/.planning/codebase/INTEGRATIONS.md
index bebfc208..9c7b1c52 100644
--- a/.planning/codebase/INTEGRATIONS.md
+++ b/.planning/codebase/INTEGRATIONS.md
@@ -20,3 +20,3 @@ last_mapped_at: 2026-12-06
     (ADR-0011).
-  - DCB context: created at boot by `AXONIQ_AXONSERVER_STANDALONE_DCB=true`, with no init container (ADR-0011). Dev mode
+  - DCB context: created at boot by `AXONIQ_AXONSERVER_STANDALONE_DCB=true` (ADR-0011). Dev mode
     `AXONIQ_AXONSERVER_DEVMODE_ENABLED=true`, update checker off (`AXONIQ_UPDATE_CHECKER_DISABLED=true`).
diff --git a/compose/infra.yaml b/compose/infra.yaml
index 02b8fa06..ecaf2fe1 100644
--- a/compose/infra.yaml
+++ b/compose/infra.yaml
@@ -2,4 +2,4 @@
 #
-# Both ports of each service are published on the loopback interface only: the development Axon Server has no access
-# control and the PostgreSQL passwords below are development defaults, so neither may be reachable from the network.
+# Every port is published on the loopback interface only, because the network must not reach these development services
+# (ADR-0011).
 services:
@@ -7,8 +7,6 @@ services:
     image: ${AXONSERVER_IMAGE:?run ./gradlew generateComposeVersions}
-    # Fixed on purpose: Axon Server stores its node name in the control database, and a random container hostname
-    # would orphan the stored contexts when the container is recreated (spike 003).
+    # Fixed on purpose, because Axon Server stores its node name (ADR-0011).
     hostname: axonserver
     environment:
-      # Creates the DCB `default` context at boot. There is no init container: calling /v2/cluster/init a second time
-      # corrupts the single-node Raft group.
+      # Creates the DCB `default` context at boot. ADR-0011 says why no init container does it.
       - AXONIQ_AXONSERVER_STANDALONE_DCB=true
@@ -33,6 +31,5 @@ services:
 
-  # Network-level proof of the in-network scenario (D-26, D-46): a container on the compose network reaches Axon Server
-  # by its service name, on the HTTP port and on the gRPC port. It runs only on request, with
+  # Proves the in-network scenario of ADR-0011. It runs only on request, with
   # `docker compose --profile probe run --rm probe`, and reuses the Axon Server image (it ships `curl`), so no extra
-  # image is pinned. Functional gRPC clients arrive with the services of Phases 3 and 6.
+  # image is pinned.
   probe:
diff --git a/compose/postgres/init/01-service-databases.sh b/compose/postgres/init/01-service-databases.sh
index 001c1a4a..64d86e30 100755
--- a/compose/postgres/init/01-service-databases.sh
+++ b/compose/postgres/init/01-service-databases.sh
@@ -2,7 +2,7 @@
 # SPDX-License-Identifier: MIT
-# Creates one login role and one database per service on the shared PostgreSQL server (D-24). The projections and the
-# Axon token store of a service live in that service's database, so a service owns everything it writes.
+# Creates a login role and a database for each service (ADR-0011). The comment on the mount of this directory in
+# compose/infra.yaml says when the PostgreSQL image runs it.
 #
-# The PostgreSQL image runs this script only when the data directory is empty, that is once per volume. Passwords reach
-# psql as variables and are interpolated as quoted literals (`:'name'`), never spliced into the SQL text.
+# Passwords reach psql as variables and are interpolated as quoted literals (`:'name'`), never spliced into the SQL
+# text.
 set -euo pipefail
diff --git a/docs/adr/0011-local-runtime-is-one-compose-project.md b/docs/adr/0011-local-runtime-is-one-compose-project.md
index 3c0d438e..59b4381c 100644
--- a/docs/adr/0011-local-runtime-is-one-compose-project.md
+++ b/docs/adr/0011-local-runtime-is-one-compose-project.md
@@ -2,3 +2,3 @@
 status: "accepted"
-date: "2026-12-29"
+date: "2027-01-01"
 decision-makers: ["repository author"]
@@ -58,3 +58,3 @@ keeps one source for every version.
   the compose network reaches Axon Server by its service name on the HTTP and the gRPC port. Functional in-network gRPC
-  clients arrive with the services of Phases 3 and 6. The `Compose smoke test` CI job runs both against the stack a
+  clients arrive with the service containers of Phase 6. The `Compose smoke test` CI job runs both against the stack a
   contributor starts.
@@ -109,2 +109,4 @@ keeps one source for every version.
 
+- Updated on 2027-01-01 (quick task 270101-ofy): no decision changed. This record announced gRPC clients on the compose
+  network for Phase 3 too. Phase 3 ended without a service container, so they come with Phase 6.
 - Updated on 2026-12-29 (quick task 261229-t45), when the image moved to Axon Server 2026.2.0: the list of consequences
diff --git a/docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md b/docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md
index 4bac95e9..756cc9dd 100644
--- a/docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md
+++ b/docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md
@@ -59,5 +59,6 @@ that the author approves.
   `config:best-practices` lowers npm packages to three days, so the first package rule restores seven days for the
-  `major`, `minor` and `patch` updates of npm packages. It leaves the opt-outs of the preset for the other update types
-  alone, because those carry no release timestamp and would wait for ever. A security pull request waives the wait by
-  design and is decided in [ADR-0045](0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md). A new JDK
+  `major`, `minor` and `patch` updates of npm packages. It selects them by their data source, so it covers the `npm:`
+  tools of mise, the GSD pin and any later `package.json`. It leaves the opt-outs of the preset for the other update
+  types alone, because those carry no release timestamp and would wait for ever. A security pull request waives the wait
+  by design and is decided in [ADR-0045](0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md). A new JDK
   major waives it too, because its source reports no release dates, and its pull request is merged by hand.
@@ -78,5 +79,10 @@ that the author approves.
     the setting. Renovate's own cooldown still governs every version it proposes in `mise.toml`.
-  - A package rule removes Renovate's own check from lock file maintenance of the mise manager only. The hold moved and
-    was not waived, so this is not an exception. The pull request is never automerged, and Claude Code merges it only
-    after the check of `mise.lock` that the update-dependencies skill holds.
+  - A package rule removes Renovate's own check from lock file maintenance of the mise manager only. That check can
+    never pass, because a lock file refresh has no release timestamp
+    ([Renovate documentation](https://docs.renovatebot.com/key-concepts/minimum-release-age/)), and it may go, because
+    mise holds the versions back itself. The hold moved and was not waived, so this is not an exception. The pull
+    request is never automerged, and Claude Code merges it only after the check of `mise.lock` that the
+    update-dependencies skill holds.
+  - Renovate does not read the setting of mise yet. Its option `minimumReleaseAgePackageManagerSync`, which lets the
+    check pass for a manager whose setting it reads, therefore cannot replace that rule.
 - **Lock file maintenance of Gradle.** Renovate creates a lock file maintenance update for every Gradle build file, even
@@ -162 +168,4 @@ that the author approves.
   validated `renovate.json5` as a global config, so it let an option such as `platform` pass.
+- Update of 2027-01-01 (quick task 270101-ofy): no decision changed. The comments of `renovate.json5` cite this record
+  and no longer repeat it. Three facts that stood only there are above now: what the rule for npm packages covers, where
+  Renovate documents its check for lock file maintenance, and that it does not read the setting of mise.
diff --git a/docs/upstream/0030-renovate-digest-stability-check-pending.md b/docs/upstream/0030-renovate-digest-stability-check-pending.md
index be975772..0dad6504 100644
--- a/docs/upstream/0030-renovate-digest-stability-check-pending.md
+++ b/docs/upstream/0030-renovate-digest-stability-check-pending.md
@@ -8,3 +8,3 @@ upstream: ["https://github.com/renovatebot/renovate/issues/45236", "https://gith
 reported: "2026-08-12"
-updated: "2026-12-27"
+updated: "2027-01-01"
 ---
@@ -131,5 +131,4 @@ hosted app running that release or a later one. Read the version the app runs fr
 the `renovate-debug` comment at the end of the body of a Renovate pull request that was opened or updated afterwards. Then
-the rule, its comment block and the sentences that point to it in the top-level and ordering comments of
-`renovate.json5` go, the digest part of ADR-0046 gets an update note, and this record moves to
-`workaround-removed`.
+the rule, its comment and the words that point to it in the ordering comment of `renovate.json5` go, the digest part of
+ADR-0046 gets an update note, and this record moves to `workaround-removed`.
 
`````

Task 2, governed files, for the file tools:

`````diff config.diff
diff --git a/.github/workflows/codeql.yml b/.github/workflows/codeql.yml
index 37f9a9e6..d8279d29 100644
--- a/.github/workflows/codeql.yml
+++ b/.github/workflows/codeql.yml
@@ -31,4 +31,3 @@ jobs:
         include:
-          # UPSTREAM: UP-0010 the CodeQL Kotlin extractor found no sources in this Kotlin 2.4.21 Gradle build; an
-          # Isolated Projects interaction is suspected, since the extractor documents Kotlin up to 2.4.2x.
+          # UPSTREAM: UP-0010 CodeQL cannot extract the Kotlin sources of this build, so `java-kotlin` is left out.
           - language: actions
diff --git a/.qodana/profiles/courses.xml b/.qodana/profiles/courses.xml
index e552a7ea..7f79bf35 100644
--- a/.qodana/profiles/courses.xml
+++ b/.qodana/profiles/courses.xml
@@ -3,4 +3,3 @@
   The inspection profile of the Qodana gate: IntelliJ IDEA's `Default` profile plus the deviations recorded in ADR-0018.
-  LatestMinorVersion is off because Renovate keeps the Gradle wrapper current with its seven-day cooldown
-  (ADR-0018, amendment of 2026-12-02).
+  LatestMinorVersion is off because Renovate alone keeps the Gradle wrapper current.
 -->
diff --git a/mise.toml b/mise.toml
index 3049b2f3..a8df63a8 100644
--- a/mise.toml
+++ b/mise.toml
@@ -24,5 +24,4 @@ zizmor = "1.33.1"
 editorconfig-checker = "4.1.0"
-# Prose and spelling gates (ADR-0019): Vale lints the human-facing documentation with the Google style
-# vendored under config/vale, typos spell-checks every tracked file. The registry names resolve to the
-# official aqua packages `aqua:vale-cli/vale` and `aqua:crate-ci/typos`.
+# Prose and spelling gates (ADR-0019). The registry names resolve to the official aqua packages
+# `aqua:vale-cli/vale` and `aqua:crate-ci/typos`.
 typos = "1.53.0"
@@ -42,6 +41,3 @@ uv = "0.14.0"
 "aqua:tamasfe/taplo" = "0.10.0"
-# UPSTREAM: UP-0009 @yarnpkg/libzip@3.2.2 was published without provenance (yarnpkg/berry#7182).
-# Exact-version trust-policy exception, approved by the author: renovate pulls @yarnpkg/libzip@3.2.2
-# transitively; that release was published manually by the Yarn lead maintainer without provenance
-# (3.2.0 had it), which trips trustPolicy=no-downgrade. Remove once renovate no longer pulls it.
+# UPSTREAM: UP-0009 renovate pulls @yarnpkg/libzip@3.2.2, which was published without provenance.
 "npm:renovate" = { version = "45.51.1", trust_policy_excludes = ["@yarnpkg/libzip@3.2.2"] }
@@ -49,4 +45,3 @@ jq = "1.8.2"
 gh = "2.108.0"
-# Shared MCP servers for Claude Code (AIDEV-04), started by `.mcp.json` through `mise x --`.
-# Approved by the author with these exact versions; Renovate proposes updates without automerge.
+# Shared MCP servers for Claude Code (AIDEV-04, ADR-0014), started by `.mcp.json` through `mise x --`.
 "npm:@upstash/context7-mcp" = "4.9.19"
diff --git a/renovate.json5 b/renovate.json5
index 85b08fbe..0d80e26e 100644
--- a/renovate.json5
+++ b/renovate.json5
@@ -5,12 +5,4 @@
   extends: ["config:best-practices", "helpers:pinGitHubActionDigestsToSemver"],
-  // Never propose a release younger than seven days. Set at the top level so it applies to every
-  // manager, including GitHub Actions digest updates (CICD-04). Package rules override it, and
-  // `config:best-practices` lowers npm packages to three days through one, so the first package rule
-  // below restores seven days for them. A release inside the cooldown is adopted by hand only as an
-  // exception approved by the author, and ADR-0046 lists each such exception with its reason.
-  // Lock file maintenance carries no release timestamp, so Renovate's own check could never pass for it. For mise the
-  // cooldown therefore lives in `mise.toml` (`minimum_release_age`) and a package rule below removes Renovate's
-  // duplicate check, which is not an exception to the seven days (see ADR-0046). Docker digest and
-  // pin-digest updates keep the cooldown, but Renovate's own status check for it can never pass on them, so a package
-  // rule below turns off only that check (ADR-0046, UP-0030).
+  // The cooldown of ADR-0046 (CICD-04), which also decides the exceptions. It stands at the top level, so it holds for
+  // every manager unless a package rule below overrides it.
   minimumReleaseAge: "7 days",
@@ -32,5 +24,3 @@
   automergeStrategy: "squash",
-  // docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md decides how a security PR is treated:
-  // Renovate waives the cooldown, a rule never merges it and a human reviews it. Security PRs are manual too, so like
-  // the other manual PRs they are rebased only when they conflict (ADR-0050).
+  // ADR-0045 decides how a security PR is treated, and ADR-0050 when it is rebased.
   vulnerabilityAlerts: { addLabels: ["security"], automerge: false, rebaseWhen: "conflicted" },
@@ -39,3 +29,3 @@
   // id; each entry has a `version`, a `channel` (empty for stable releases) and a `cdate` in epoch milliseconds, which
-  // the 7-day cooldown needs as the release timestamp.
+  // the cooldown needs as the release timestamp.
   customDatasources: {
@@ -139,9 +129,3 @@
   packageRules: [
-    // Cooldown (CICD-04). The package rules of extended presets come before these and later rules win,
-    // so this rule overrides the three days that `security:minimumReleaseAgeNpm` (part of
-    // `config:best-practices`) sets for the npm datasource. It is limited to major, minor and patch so the
-    // preset's opt-outs for pin, replacement, lock file maintenance, bump, lockfileUpdate and rollback stay
-    // intact: those update types carry no release timestamp and would wait forever. It covers the mise `npm:`
-    // tools, the GSD pin and any future package.json dependency. The npm datasource reports release
-    // timestamps, so the default timestamp-required behaviour applies.
+    // Only the update types that carry a release timestamp, because any other would wait for ever (ADR-0046).
     {
@@ -153,8 +137,4 @@
 
-    // Lock file maintenance of mise (CICD-04). Lock file maintenance updates carry no release timestamp, so under the
-    // default `timestamp-required` behaviour Renovate's own check stays pending for good (Renovate docs, Minimum Release
-    // Age, lock file maintenance updates). For the mise manager the cooldown therefore lives in mise: `mise lock --bump`,
-    // the command this update runs, holds back every version younger than seven days (`minimum_release_age` in
-    // mise.toml). Renovate does not read that setting yet, so this rule removes only Renovate's duplicate check. The
-    // cooldown is moved, not waived. The refresh is never automerged: no automerge rule matches this update type.
+    // Drops Renovate's own check, which can never pass for these updates. mise holds them for the cooldown instead
+    // (ADR-0046).
     {
@@ -168,10 +148,5 @@
     },
-    // Lock file maintenance of Gradle is switched off, not exempted from the cooldown. Renovate creates a lock file
-    // maintenance update for every Gradle build file even without a `gradle.lockfile`, and all lock file maintenance
-    // updates share the branch `renovate/lock-file-maintenance`. Such an update has no release timestamp, so with
-    // Renovate's seven-day check it kept `renovate/stability-days` pending for the whole shared pull request. Gradle has
-    // no release-age cooldown of its own to take over, and the update changes no file today, because no lockfile
-    // exists. Re-enabling it is tracked by the pending todo
-    // `.planning/todos/pending/2026-12-07-re-enable-gradle-lock-file-maintenance-with-a-seven-day-cool.md`: the change
-    // that adds Gradle lockfiles (Phase 6) removes this rule and decides how a Gradle lock refresh waits seven days.
+    // Off, because nothing could hold such an update for the cooldown (ADR-0046). The change that adds Gradle
+    // lockfiles removes this rule, as the pending todo
+    // `.planning/todos/pending/2026-12-07-re-enable-gradle-lock-file-maintenance-with-a-seven-day-cool.md` says.
     {
@@ -183,14 +158,4 @@
 
-    // UPSTREAM: UP-0030 Docker digest and pin-digest updates (CICD-04). Renovate checks the minimum release age twice.
-    // The lookup check, which `internalChecksFilter` set to strict turns into a hold, ages such an update against the
-    // registry's push time of its tag and holds it for seven days. A re-push restarts the wait, and a registry that
-    // reports no push time holds it for good. One digest still reached a branch 37 minutes after its push (#336),
-    // possibly because Renovate cached the push time apart from the digest (ADR-0046). The branch check, which posts
-    // `renovate/stability-days`, reads a release timestamp that Renovate never sets for a digest, so under the default
-    // `timestamp-required` behaviour it stays pending on every run although the lookup check passed. This rule turns
-    // off only that status check. The hold is unchanged, so this is not an exception to the seven days. The behaviour
-    // setting stays at its default: `timestamp-optional` would also let the lookup check pass a digest whose registry
-    // reports no push time (the GHCR images, or any Docker Hub image while its tag API fails), a silent waiver. A
-    // branch takes this setting from its first update after sorting, so in a branch that groups such an update with
-    // another update the check follows whichever sorts first (see ADR-0046).
+    // UPSTREAM: UP-0030 Renovate's status check of the release age can never pass for a Docker digest, so it is off.
+    // Renovate's lookup still holds these updates for the cooldown (ADR-0046).
     {
@@ -202,13 +167,6 @@
 
-    // Maven registries (CICD-04). Since 2026-12-23 Maven Central answers the shared IP addresses of the hosted Renovate
-    // with HTTP 429. Renovate counts that as a failed lookup, and one failed lookup leaves every group branch unchanged
-    // for the run. This rule asks the CI mirror of ADR-0016 first, then the two repositories the settings files declare.
-    // Renovate asks every registry and merges the answers, so a lookup fails only when none answers. The mirror comes
-    // first because the first registry's versions win the merge and their release timestamps are read from it, where
-    // Maven Central can refuse the request. The mirror's `Last-Modified` is the time of its copy, so the seven days
-    // start later, never earlier. A rule's `registryUrls` replaces the lists the gradle manager reads, so a repository
-    // added to a settings file goes into this list too. Renovate skips Maven Central for plugin markers itself, so a
-    // marker comes from the mirror or the Plugin Portal. The mirror URL is the one of
-    // `scripts/ci/maven-central-mirror.init.gradle.kts`, which a JSON5 file cannot read, so each file names the other
-    // (ADR-0029). ADR-0016 holds the details.
+    // The CI mirror of ADR-0016 comes first, because Maven Central rate-limits the hosted Renovate. This list replaces
+    // the one that Renovate reads from the settings files, so a repository added to a settings file goes here too. The
+    // mirror URL is the one of `scripts/ci/maven-central-mirror.init.gradle.kts`, which a JSON5 file cannot read, so
+    // each file names the other.
     {
@@ -382,7 +340,4 @@
 
-    // Later rules win: this one must stay after every automerge rule above. Every Playwright MCP
-    // release is a 0.0.N patch bump, so the patch automerge rule for mise tools would otherwise
-    // merge an agent-facing server (and its alpha Playwright dependency) unreviewed. The group of their own keeps them
-    // out of a pull request of the other mise tools that is already set to merge (ADR-0050). The update-dependencies
-    // skill holds the review steps.
+    // ADR-0014 keeps the MCP servers out of automerge, and ADR-0050 gives them a group of their own. Later rules win,
+    // so this one must stay after every automerge rule above.
     {
@@ -427,5 +382,3 @@
       allowedVersions: "/^(21|25|29|33)$/",
-      // The java-version datasource reports no release timestamps, so under the default
-      // timestamp-required behaviour every JDK release would stay pending forever. Only LTS
-      // majors pass the filter above and the PR needs a manual merge, so waive the age check here.
+      // Waives the cooldown, because the java-version datasource reports no release dates (ADR-0046).
       minimumReleaseAgeBehaviour: "timestamp-optional",
@@ -488,4 +441,4 @@
     // The CodeRabbit CLI runs on the maintainer's machine against upstream patches, so a release is reviewed by hand and
-    // its lockfile and signature steps are done on the branch, as the update-dependencies skill says. The cooldown is the
-    // seven days of the npm rule at the top, and no rule below sets `minimumReleaseAge` again.
+    // its lockfile and signature steps are done on the branch, as the update-dependencies skill says. The cooldown is
+    // the one of the npm rule at the top, and no rule below sets `minimumReleaseAge` again.
     {
`````

Task 3, the files that are not governed:

`````diff ci-owners.diff
diff --git a/.planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md b/.planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md
index d4627c19..34431d2a 100644
--- a/.planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md
+++ b/.planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md
@@ -6,6 +6,8 @@ severity: minor
 files:
-  - .planning/PROJECT.md:18
-  - .planning/PROJECT.md:117
-  - docs/adr/0009-repository-layout-and-project-naming.md:100
-  - docs/adr/0009-repository-layout-and-project-naming.md:175-176
+  - .github/workflows/ci.yml
+  - compose.yaml
+  - qodana.yaml
+  - renovate.json5
+  - docs/build-performance.md
+  - .planning/PROJECT.md
 ---
@@ -17,39 +19,27 @@ of the ADR leaves them wrong unnoticed. The author decided on 2026-12-30 that al
 
-Known after quick task 261230-pud, which cut twelve Key Decision rows of `.planning/PROJECT.md`:
-
-- `.planning/PROJECT.md:117`, the row on the `Coming from aggregates` sections, retells ADR-0044: the shape check, the
-  author's reading and the reader test that was removed
-- `.planning/PROJECT.md:18` gives the seven days of the cooldown, which ADR-0046 owns
-- `docs/adr/0009-repository-layout-and-project-naming.md:100` and `:175-176` say that the project path `:doctor` appears
-  in ADR-0011, but it has stood in ADR-0034 since 2026-12-16
-
-The verifiers of quick batch 261230-puy named these places on the same day:
-
-- ADR-0011: comments of `compose/infra.yaml` and `compose/postgres/init/01-service-databases.sh`, and
-  `.planning/codebase/INTEGRATIONS.md:18-21`
-- ADR-0014: `REUSE.toml` and `NOTICE` on the vendored Kotlin backend skills
-- ADR-0019 and UP-0009: comments of `mise.toml`
-- ADR-0046: comments of `renovate.json5`, `.qodana/profiles/courses.xml:4-5` and the `update-dependencies` skill, which
-  copies the number of days four times
-
-Quick task 261231-iig found these on 2026-12-31:
-
-- ADR-0018: the note on the Qodana image in `renovate.json5`, which repeats the IDE parity rule
-- ADR-0033: comments of `build-logic/build.gradle.kts` (the lanes and the caches) and of the `functional-test` job in
-  `.github/workflows/ci.yml`, the header of `scripts/ci/functional-test-inputs.sh` and the KDoc of
-  `FIXTURE_DAEMON_JVM_ARGUMENTS` in `GradleFixture.kt`
-- ADR-0035: the comment in `build-logic/build.gradle.kts` on why detekt is the only gate for three constructs there
-
-The verifiers of quick tasks 261231-iik and 261231-rat named these on the same day:
-
-- UP-0012 and ADR-0008: the Docker Engine version in `.planning/spikes/CONVENTIONS.md:27` and `MANIFEST.md:15`
-- the version catalog: the versions of Axon Server and `java-uuid-generator` in `.planning/spikes/CONVENTIONS.md`, which
-  are out of date by now
-- `docs/tooling.md`: the lists of the doctor checks in ADR-0034 and in the comment of the `doctor` job in
-  `.github/workflows/ci.yml`, which leave out some checks
-
-In the other direction, the scenario table of `docs/build-performance.md` repeats the task lines and the comments of
-`build-performance.scenarios`.
-
-This list is not complete: nobody has compared the rest of the repository with the ADRs yet.
+Quick task 270101-ofy, the first slice, settled every place that was known until then. Its SUMMARY has the table, which
+also says which places keep their text and why. What is left is the comparison of the rest of the repository with the
+ADRs, which nobody has made yet. The planning of that slice met these places, which are not checked against their
+owners:
+
+- ADR-0011: the header of `compose.yaml` and the comment of the `compose-smoke` job in `.github/workflows/ci.yml`
+- ADR-0016: the headers of `scripts/ci/maven-central-mirror.init.gradle.kts` and `scripts/ci/retry-on-rate-limit.sh`,
+  which the ADR itself says carry the same reasoning
+- ADR-0018: the comments of `qodana.yaml` and of the `qodana` job in `ci.yml`
+- ADR-0031, ADR-0057, ADR-0058 and ADR-0059: the comments of the `upstream-records`, `dependency-review`, `build` and
+  `integration-test` jobs in `ci.yml`
+- ADR-0033 and ADR-0016: the KDoc of the class `GradleFixture`
+- ADR-0046: the number of days in the descriptions and pull request notes of `renovate.json5` and in ADR-0014, ADR-0045
+  and ADR-0050. ADR-0027 and ADR-0051 name it in dated records
+- UP-0012: the Docker Engine version in ADR-0008 and in the image store line of `docs/tooling.md`
+- the version catalog: the image tag of Axon Server in
+  `.claude/skills/spike-findings-axon5-dcb-courses/references/axon-server-runtime.md`, which is out of date
+- `gradle.properties`: the section on speed-ups in `docs/build-performance.md`
+- the Key Decision rows of `.planning/PROJECT.md` on INFRA-11, on the test suffixes (ADR-0010), on the exemption of the
+  sidecar lock files (ADR-0041) and on the TypeIDs (ADR-0007)
+- ADR-0041: the header of `governance/governed-paths.txt`
+- the "Why" lines of the `update-dependencies` skill
+
+One value has two homes, too: `18628`, the Marketplace number of the Axon plugin, stands in `renovate.json5` and in
+`.qodana/axon-plugin.properties`.
 
@@ -64,4 +54 @@ sections of `.planning/PROJECT.md`, `docs/`, the skills, the comments of configu
 ADRs. Proof: a table of every place found with its owner and what happened to it, and `mise x -- scripts/lint.sh` passes.
-
-Other todos own a part of this and keep it: the trim of `docs/tooling.md`, the meaning rule of ADR-0044 in the skills
-and the citation of the ADR template for the `Coming from aggregates` rule. Do this one after them.
diff --git a/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt b/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt
index b7a459d6..8cf0c33b 100644
--- a/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt
+++ b/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt
@@ -406,9 +406,6 @@ class GradleFixture(
 /**
- * The JVM arguments of the TestKit daemon that runs the fixture builds (ADR-0033, amendment of 2026-12-24).
+ * The JVM arguments of the TestKit daemon that runs the fixture builds.
  *
- * `org.gradle.jvmargs` replaces Gradle's default daemon arguments wholesale, so the heap defaults to keep are listed:
- * 512 MiB that starts at 256 MiB. Gradle's default heap dump on OutOfMemoryError is left out, because HotSpot wrote it
- * into `build-logic/` as an untracked file of a few hundred MB and nothing reads it. The class-metadata ceiling of 768
- * MiB replaces Gradle's default of 384 MiB, which a fixture daemon ran out of in main run 51528835720. The exit flag
- * ends a build that ran out of memory at once, instead of letting it unwind into the JUnit timeout.
+ * `-Xmx` and `-Xms` repeat Gradle's defaults, because `org.gradle.jvmargs` replaces its default daemon arguments
+ * wholesale. ADR-0033 says why the other two are there and why the default heap dump on OutOfMemoryError is left out.
  */
diff --git a/docs/adr/0016-ci-dependency-downloads.md b/docs/adr/0016-ci-dependency-downloads.md
index 66ca6e55..78f3abca 100644
--- a/docs/adr/0016-ci-dependency-downloads.md
+++ b/docs/adr/0016-ci-dependency-downloads.md
@@ -163,3 +163,4 @@ Rejected, with one reason each:
   a `build-logic` dependency still exposes that one test to a 429, and the retry now covers it. The second: the `qodana`
-  job runs Gradle in its own container with its own Gradle home, so it is unchanged.
+  job runs Gradle in its own container with its own Gradle home, so it is unchanged. It has no retry either, because a
+  second run would repeat the whole analysis and its cache is restored from `main`, where the job already runs.
 - Bad, because the retry runs on the same runner IP address after 60 seconds, and Maven Central's operator publishes no block duration,
@@ -278 +279,4 @@ rebased.
   the Gradle user home, so both sentences lost that part.
+- Updated on 2027-01-01 (quick task 270101-ofy): no decision changed. The comments of `ci.yml`, `renovate.json5` and
+  `build-logic/build.gradle.kts` cite this record and no longer repeat it. Why the `qodana` job has no retry stood only
+  in the header of `ci.yml`, and it stands with the residuals now.
diff --git a/docs/adr/0033-execution-of-the-build-logic-testkit-suite.md b/docs/adr/0033-execution-of-the-build-logic-testkit-suite.md
index e30f6c50..3a1f27a6 100644
--- a/docs/adr/0033-execution-of-the-build-logic-testkit-suite.md
+++ b/docs/adr/0033-execution-of-the-build-logic-testkit-suite.md
@@ -2,3 +2,3 @@
 status: "accepted"
-date: "2026-12-31"
+date: "2027-01-01"
 decision-makers:
@@ -137,5 +137,6 @@ gives the reason:
 The root build script, the module build scripts that no fixture copies, the documentation and the other workflows are
-deliberately not inputs, because the fixtures never read them. The rule for a fixture that reads a new repository file
-is to declare the file as a `functionalTest` input, which Gradle needs anyway for the task to stay cacheable. After
-that, `scripts/ci/test-functional-test-inputs.sh` fails until the script lists the file.
+deliberately not inputs, because the fixtures never read them, and every other Gradle job configures those build
+scripts. The rule for a fixture that reads a new repository file is to declare the file as a `functionalTest` input,
+which Gradle needs anyway for the task to stay cacheable. After that, `scripts/ci/test-functional-test-inputs.sh` fails
+until the script lists the file.
 
@@ -273,3 +274,4 @@ as the TestKit home of every fixture build. On CI the home comes from `COURSES_T
 tests` step sets to `${{ runner.temp }}/gradle-test-kit`. Elsewhere the variable stays unset, and the lanes and
-`functionalTest` share one home under `build-logic/build/tmp/functionalTest/work/.gradle-test-kit`.
+`functionalTest` share one home under `build-logic/build/tmp/functionalTest/work/.gradle-test-kit`. Several processes
+can use one TestKit home at the same time.
 
@@ -358,4 +360,5 @@ TestKit daemon logs. It never asks for system properties or the environment, nev
 fixed progress lines. The `functional-test-diagnostics` artifact holds the dumps of both steps and the binary test
-results of the lanes. While a lane runs, its results so far sit in `binary/in-progress-results-generic.bin`, and a
-finished lane has `binary/results-generic.bin`, so a hung run still shows which lanes ended and what the hung one ran.
+results of the lanes. Gradle writes the XML results of a lane only when the lane ends. While it runs, its results so far
+sit in `binary/in-progress-results-generic.bin`, and a finished lane has `binary/results-generic.bin`, so a hung run
+still shows which lanes ended and what the hung one ran.
 
@@ -634 +637,6 @@ logs only then.
   copies the one of `:doctor`. The sentence is now about the scripts that no fixture copies.
+- Updated on 2027-01-01 (quick task 270101-ofy): no decision changed. The comments of `ci.yml`, of
+  `build-logic/build.gradle.kts`, of `scripts/ci/functional-test-inputs.sh` and of `GradleFixture` cite this record and
+  no longer repeat it. Three facts that stood only there are above now: the other Gradle jobs configure the build
+  scripts that are no inputs, several processes can share a TestKit home, and Gradle writes the XML results of a lane at
+  its end.
`````

Task 3, governed files, for the file tools:

`````diff ci.diff
diff --git a/.github/workflows/ci.yml b/.github/workflows/ci.yml
index f3d1dfb5..e3360236 100644
--- a/.github/workflows/ci.yml
+++ b/.github/workflows/ci.yml
@@ -6,20 +6,10 @@ name: CI
 # `paths` filter on purpose, so every job runs on every change and reports a result to `ci-success`. A job that can
-# prove its work is not needed decides that inside itself: `functional-test` skips its setup and Gradle steps on a pull
-# request that changes none of the inputs of the build-logic TestKit suite and still ends with `success`
-# (scripts/ci/functional-test-inputs.sh, docs/adr/0033-execution-of-the-build-logic-testkit-suite.md).
+# prove its work is not needed decides that inside itself, as `functional-test` does.
 #
-# Dependency downloads of the Gradle jobs (docs/adr/0016-ci-dependency-downloads.md). Pull-request runs of the
-# jobs that main does not run yet start with an empty cache (.github/actions/setup-gradle-ci says why a pull request
-# never writes the cache) and download the whole classpath, which is when Maven Central rate-limits a runner.
-# Gradle does not move on to the next repository after an HTTP 429 or 5xx, so two mechanisms cover it. First, the local
-# composite action .github/actions/maven-central-mirror, called after setup-gradle in each of these jobs, installs
-# scripts/ci/maven-central-mirror.init.gradle.kts into the runner's Gradle user home, which puts Google's Maven Central
-# mirror first in every build's plugin and dependency repositories with the declared ones behind it; local builds never
-# see it, and Renovate reaches the same mirror through a package rule of `renovate.json5`. The local actions are
-# referenced as `./.github/actions/...`, with a zizmor ignore for its self-repository audit, because actionlint does not
-# parse the `$/...` form that audit asks for yet. Second, every Gradle step runs through
-# scripts/ci/retry-on-rate-limit.sh, which runs the step once more after a delay, and only then, when Gradle reports
-# HTTP 429; any other failure fails at once.
-# The `qodana` job is the exception to both: it runs Gradle inside its own container through scripts/qodana.sh, a retry
-# would repeat an analysis of up to 60 minutes, and its cache is restored from main, where the job already runs.
+# A job that runs Gradle calls .github/actions/maven-central-mirror after setup-gradle-ci and runs each Gradle step
+# through scripts/ci/retry-on-rate-limit.sh. docs/adr/0016-ci-dependency-downloads.md says why, and why `qodana` does
+# neither.
+#
+# The local actions are referenced as `./.github/actions/...`, with a zizmor ignore for its self-repository audit,
+# because actionlint does not parse the `$/...` form that audit asks for yet.
 on:
@@ -168,17 +158,7 @@ jobs:
 
-  # The TestKit tests of build-logic, in their own job so that they run in parallel with `build` (D-20). The suite
-  # runs in four balanced single-fork lanes through `functionalTestLanes`, its default fixtures loading build-logic from
-  # its jar (docs/adr/0033-execution-of-the-build-logic-testkit-suite.md records these decisions and those below);
-  # while it ran serially it took about 14 minutes and was the longest job. Locally, `check` still runs it (D-19). The
-  # job restores the fixtures' own dependency cache into a TestKit home of its own before the suite, saves it from main
-  # only, and keeps the XML results of every run that executes the suite as the `functional-test-results` artifact. A
-  # run that fails, is cancelled or hangs past the step timeout leaves thread dumps of every JVM, the TestKit daemon logs
-  # and the binary test results as the `functional-test-diagnostics` artifact.
-  # A pull request runs the suite only when its merge commit changes an input of it. The first step after the checkout
-  # runs scripts/ci/functional-test-inputs.sh, and every step after that one carries
-  # `if: steps.suite-inputs.outputs.skip != 'true'`, so the job still runs and ends with `success`. A job-level `if:`
-  # would end the job as `skipped`, which `ci-success` counts as a failure (docs/adr/0001-workflow-permissions-and-
-  # required-checks.md). Every push to main and every other event run the suite in full, and so does any step output
-  # that is missing, because only a proven skip writes `skip=true`. The inputs and the reason for each are in the
-  # header of the script.
+  # The TestKit tests of build-logic, in their own job so that they run in parallel with `build` (D-20).
+  # docs/adr/0033-execution-of-the-build-logic-testkit-suite.md decides which runs execute the suite, its lanes, its
+  # dependency caches and what a hanging run leaves behind. Every step after the one that decides carries
+  # `if: steps.suite-inputs.outputs.skip != 'true'`, and the job carries no `if:`, because `ci-success` counts a skipped
+  # job as a failure.
   functional-test:
@@ -226,11 +206,4 @@ jobs:
 
-      # The fixtures keep a dependency cache of their own, the `caches/modules-2` of the TestKit home. On CI the fixture
-      # builds resolve through the Maven Central mirror, which GradleFixture adds to each build when the `Functional
-      # tests` step below switches it on. It is not a file in the TestKit home's `init.d`: that would reach the runs of
-      # CiMavenMirrorFunctionalTest too, whose subject is the declared repositories without the script. Gradle keys
-      # cached metadata per repository, so the mirror script is part of the key below: it defines the repository the
-      # entry was written under. The cache spares the downloads from the mirror and, between dependency updates, the
-      # downloads of CiMavenMirrorFunctionalTest's declared-repository runs from Maven Central. The lock and cleanup
-      # files are deleted before the save. Sizes, timings, the reasons for keeping the cache and why main goes without
-      # the prefix restore key are in ADR-0033; the mirror and its retry are in ADR-0016.
+      # The dependency cache of the fixtures. ADR-0033 says what belongs in the key and why main restores no older
+      # entry.
       - id: testkit-deps
@@ -244,6 +217,4 @@ jobs:
 
-      # A watchdog dumps every live JVM, the test workers included, once 18 minutes into the step, beyond any normal run
-      # (about 12.5 minutes at most), and before the step timeout ends the Gradle client, whose cancellation stops the
-      # test workers. 22 minutes leave the job's 30 minutes room for the dumps and the uploads. The EXIT trap ends the
-      # watchdog when Gradle ends first.
+      # The watchdog dumps every live JVM before the step timeout ends the Gradle client, and ADR-0033 derives both
+      # times. The EXIT trap ends the watchdog when Gradle ends first.
       - name: Functional tests
@@ -255,4 +226,3 @@ jobs:
           COURSES_TESTKIT_DIR: ${{ runner.temp }}/gradle-test-kit
-          # build-logic/build.gradle.kts hands it to GradleFixture, which then adds the Maven Central mirror init script
-          # to every fixture build except those of CiMavenMirrorFunctionalTest (ADR-0016).
+          # Gives the fixture builds the Maven Central mirror too (ADR-0016).
           COURSES_TESTKIT_MAVEN_MIRROR: "true"
@@ -275,5 +245,4 @@ jobs:
 
-      # Gradle's guidance for copying the dependency cache leaves out the lock files and `gc.properties`. A negated
-      # entry in the cache steps' `path` cannot do that, because actions/cache archives a listed directory whole
-      # (actions/toolkit#713, actions/cache#494), so this step deletes them first.
+      # A copied dependency cache must not hold them, and the `path` of the cache steps cannot leave them out
+      # (ADR-0033).
       - name: Delete the lock files of the TestKit dependency cache
@@ -284,4 +253,4 @@ jobs:
 
-      # The cache is written from main only, so a pull request can never poison what main restores; an exact hit saves
-      # nothing. The path list must equal the restore step's, because a different list is a different cache version.
+      # Only main saves, so a pull request can never poison what main restores. The path list must equal the restore
+      # step's, because a different list is a different cache version.
       - name: Save the TestKit dependency cache
@@ -294,5 +263,4 @@ jobs:
 
-      # Every run that executes the suite keeps its per-class XML results, so the CI test windows can be compared over
-      # runs (debug session `testkit-ci-speedup-gap` had only job logs). The artifact holds one directory per lane. 30
-      # days, because such a comparison spans weeks, unlike the failure reports below.
+      # Kept from every run, so that the CI test windows can be compared over runs (ADR-0033). 30 days, unlike the
+      # failure reports below, because such a comparison spans weeks.
       - name: Upload functional test results
@@ -317,6 +285,4 @@ jobs:
 
-      # Run 282 hung for more than 29 minutes and left nothing that showed where. This keeps the dumps of both dump
-      # steps, the TestKit daemon logs and the lanes' binary test results. Gradle writes a lane's XML only when the lane
-      # ends; while it runs, the lane's results so far sit in `binary/in-progress-results-generic.bin`, and a finished
-      # lane has `binary/results-generic.bin`, so a hung run still shows which lanes ended and what the hung one ran.
+      # The dumps of both dump steps with the TestKit daemon logs, and the binary results, which show what a hung lane
+      # ran (ADR-0033).
       - name: Upload functional test diagnostics
@@ -443,5 +409,5 @@ jobs:
 
-  # Proves that the environment description holds on a clean runner (TOOL-03, D-29): the pinned tools, a Java runtime,
-  # Docker, the image store and Testcontainers connectivity through `./gradlew doctor`. The checks that only make
-  # sense on a developer machine (GSD, MCP servers, the Platform token, Claude Code) report skip in `--ci`.
+  # Proves that the environment description holds on a clean runner (TOOL-03, D-29). The section Environment check of
+  # docs/tooling.md lists the checks. Those that call `local_only` in scripts/doctor.sh only make sense on a developer
+  # machine, so they report skip in `--ci`.
   # Nothing here installs or changes anything beyond what the setup steps do, and no secret is involved.
diff --git a/build-logic/build.gradle.kts b/build-logic/build.gradle.kts
index 41ac1217..1d0fa807 100644
--- a/build-logic/build.gradle.kts
+++ b/build-logic/build.gradle.kts
@@ -44,5 +44,4 @@ sourceSets.main { compileClasspath = files(suppressionCompiler) + compileClasspa
 // reaches every compilation: main with the bodies of the precompiled script plugins, test and functionalTest. The
-// kotlin-dsl plugin keeps its own Kotlin language and API version (2.2, the settings of Kotlin DSL scripts), so the
-// compiler does not report the unnecessary `!!`, the unnecessary `?.` or the impossible cast here, and detekt is the
-// gate for them. See ADR-0035.
+// kotlin-dsl plugin sets an older Kotlin language version here, at which the compiler misses three constructs that it
+// reports in the modules, so detekt is the gate for them (ADR-0035).
 kotlin { compilerOptions { allWarningsAsErrors.set(true) } }
@@ -278,10 +277,5 @@ val pluginDependencies: FileCollection = sourceSets["main"].runtimeClasspath - s
 // TestKit suite proving the conventions in isolation (INFRA-12). `check` and CI run it through `functionalTestLanes`
-// below, in four single-fork lanes that run at the same time; `functionalTest` runs the whole suite in four round-robin
-// forks, for a focused `--tests` run. Several test JVMs at once are safe because default-mode fixtures read only the
-// snapshot jar, which only syncPluginUnderTest writes and before any functional-test task starts; the few fixtures that
-// include this directory as a build hold an exclusive lock across test JVMs; and the shared TestKit home is safe for
-// several processes. Four because a test JVM mostly waits on its fixture daemon; the measured numbers and memory are in
-// ADR-0033, More Information. Gradle still marks the JVM Test Suite API @Incubating; it is the documented
-// way to declare test levels (TEST-11), and a Gradle upgrade that changes it fails this build in its Renovate pull
-// request.
+// below, and `functionalTest` runs it as one task, for a focused `--tests` run. ADR-0033 decides how the suite runs,
+// the four forks here included. Gradle still marks the JVM Test Suite API @Incubating; it is the documented way to
+// declare test levels (TEST-11), and a Gradle upgrade that changes it fails this build in its Renovate pull request.
 @Suppress("UnstableApiUsage")
@@ -351,10 +345,6 @@ tasks
         jvmArgumentProviders += PluginClasspath(files(files(syncPluginUnderTest).asFileTree, pluginDependencies))
-        // Every fixture build reads the outer Gradle home's dependency cache read-only through GRADLE_RO_DEP_CACHE, so
-        // a fresh TestKit home does not download what the outer build already has. ADR-0033 records the trade-off
-        // against Gradle's guidance on live caches.
+        // The read-only dependency cache of every fixture build (ADR-0033).
         systemProperty("outerGradleCaches", gradle.gradleUserHomeDir.resolve("caches").absolutePath)
-        // One TestKit home for every fixture of all these tasks. CI sets COURSES_TESTKIT_DIR and restores the
-        // `caches/modules-2` of that home; ADR-0033, The dependency caches, says why it does so next to the read-only
-        // cache above. Elsewhere the lanes and `functionalTest` share the default home below, the directory in which
-        // TestKit kept its default home for the forks of the one task before.
+        // The one TestKit home of every fixture (ADR-0033), which CI names in COURSES_TESTKIT_DIR. The default is the
+        // directory that TestKit itself chose while `functionalTest` was the only task.
         jvmArgumentProviders +=
@@ -369,13 +359,8 @@ tasks
             )
-        // The console shows the standard error of a test next to the failure, so that the line GradleFixture writes
-        // there for a build that met an HTTP 429 reaches scripts/ci/retry-on-rate-limit.sh. Gradle's lifecycle default
-        // is `FAILED` alone, which prints the class and place of a failure but never its message. No functional test
-        // writes to standard error otherwise, so a passing run stays quiet. Standard output, which holds the thread
-        // dumps of the JUnit timeout, stays off the console. ADR-0016 records the decision (amendment of 2026-12-17).
+        // The console shows the standard error of a test, because GradleFixture writes the line of an HTTP 429 there
+        // for scripts/ci/retry-on-rate-limit.sh (ADR-0016). Standard output stays off the console, because it holds the
+        // thread dumps of the JUnit timeout.
         testLogging { events(TestLogEvent.FAILED, TestLogEvent.STANDARD_ERROR) }
-        // Hands the mirror switch to GradleFixture. Only the `Functional tests` step of the CI job sets
-        // COURSES_TESTKIT_MAVEN_MIRROR, to `true`; unset means false, so local runs resolve from the declared
-        // repositories, and any other text fails the build. With the switch on, GradleFixture adds the Maven Central
-        // mirror init script to every fixture build, except those of a test that opts out. ADR-0016 (amendment of
-        // 2026-12-17) records the decision.
+        // The Maven Central mirror switch of the fixture builds (ADR-0016). Unset means false, and any text but `true`
+        // or `false` fails the build.
         jvmArgumentProviders +=
@@ -389,9 +374,5 @@ tasks
 
-// The lanes. Gradle deals the test classes of one Test task to its forks round-robin and up front, so in every CI run
-// from 271 to 281 the fork that got CiMavenMirrorFunctionalTest ended at 1.3 to 1.8 times the balanced bound. Every
-// test JVM takes a worker lease, so at most max-workers of them run at once across all Test tasks, four on the 4-vCPU
-// runner; four single-fork lanes therefore run together there, each with the classes listed for it. The lists come
-// from the normalised per-class times of those CI runs, assigned longest first. Lane 4 runs every class the lists do
-// not name, so a new or renamed class still runs. Rebalance the lists when the `functional-test-results` windows show
-// one lane ending far after the others (ADR-0033).
+// The classes of the first three lanes, balanced by their times on CI. The last lane runs every class that the lists do
+// not name. Rebalance the lists when the `functional-test-results` windows show one lane ending far after the others
+// (ADR-0033).
 val functionalTestLaneClasses: List<List<String>> =
diff --git a/scripts/ci/functional-test-inputs.sh b/scripts/ci/functional-test-inputs.sh
index 06aa32f2..61da53b3 100755
--- a/scripts/ci/functional-test-inputs.sh
+++ b/scripts/ci/functional-test-inputs.sh
@@ -5,15 +5,7 @@
 # steps of the job run on `skip != 'true'`, so only a proven skip skips anything.
+# docs/adr/0033-execution-of-the-build-logic-testkit-suite.md decides when the suite runs, what this script compares,
+# the mise comparison included, and that every doubt runs the suite.
 #
-# Why. The suite took about 14 minutes while it ran serially, the longest job of the workflow, and it still costs
-# minutes in four lanes, while most pull requests (documentation, upstream records, domain code) change nothing it
-# reads. The job still has to end with `success`: the required `ci-success` context counts a job that was skipped as a
-# whole as a failure (docs/adr/0001-workflow-permissions-and-required-checks.md), so the skip happens step by step
-# inside a job that always runs. docs/adr/0033-execution-of-the-build-logic-testkit-suite.md records the decision,
-# the parallel suite and the mise comparison.
-#
-# The base. For a `pull_request` event actions/checkout checks out a merge commit of the pull request into its base
-# branch. Its first parent is that base, and `fetch-depth: 2` is enough to have both parents. Comparing HEAD with its
-# first parent compares exactly the tree the job would test with the base it merges into. The event's base SHA would
-# need deeper history and can lag behind the merge ref. The `main` ruleset requires an up-to-date branch, so that base is
-# the tip of main, whose push run executed the full suite on the same inputs.
+# The base is the first parent of the merge commit that actions/checkout checks out, and not the base SHA of the event,
+# which would need deeper history and can lag behind the merge ref.
 #
@@ -34,19 +26,4 @@
 #
-# The mise comparison. For each of mise.toml and mise.lock that the merge changes, the script writes the base and head
-# versions to a temporary directory and compares them with `python3 -I` and the standard library's tomllib, after
-# dropping from the top-level `tools` table every entry of a tool not in JOB_TOOLS. taplo cannot do it, because the
-# runner image does not ship it and mise-action installs it only after this step; `-I` keeps a module planted in the
-# checkout (a `tomllib.py`, say) off the import path. Fail-safe rule: a file that either parent lacks, TOML that does
-# not parse, a missing python3 and any other failure of the comparison count the file as a changed input. The
-# comparison prints nothing; a file that does not count is listed with the other changed files, plus one fixed line.
-# Deliberately not inputs: the root build.gradle.kts and the module build scripts that no fixture copies (the fixtures
-# never read them and every other Gradle job configures them), documentation, and the other workflows.
-# Maintenance rule: a fixture that reads a new repository file declares it as a `functionalTest` input (the task needs
-# that to stay cacheable), and scripts/ci/test-functional-test-inputs.sh then fails until the file is listed here.
-#
-# What it never does: skip on an event other than `pull_request`, skip when HEAD is not a merge commit with both
-# parents present, print a file name or an entry of the governed list outside a `::stop-commands::` block under Actions
-# (it is text a pull request author controls and could look like a workflow command), or write anything but `skip=true`
-# or `skip=false` to GITHUB_OUTPUT. A git failure or a governed list that it cannot use fails the step, which fails the
-# job and never skips the suite.
+# A repository file that a fixture starts to read becomes a `functionalTest` input in build-logic/build.gradle.kts and
+# an entry of INPUTS below.
 #
`````
</texts>

<tasks>

<task type="tracer">
  <name>Task 1: The documents, the skills and the planning files cite their owners</name>
  <files>.planning/PROJECT.md, .planning/spikes/CONVENTIONS.md, .planning/spikes/MANIFEST.md, .claude/skills/update-dependencies/SKILL.md, .claude/skills/select-agent-skills/SKILL.md, docs/adr/0009-repository-layout-and-project-naming.md, docs/adr/0034-doctor-diagnoses-the-environment.md, docs/build-performance.md</files>
  <read_first>
The table above, the patch `docs.diff` and the section Environment check of `docs/tooling.md`.
  </read_first>
  <action>
Work from the root of the lane worktree, and run each git command alone, because the sandbox refuses git in a pipe, a
chain, a loop or with a redirect. `D` in this plan is `/private/tmp/claude-501/s/981678287455/scratchpad/ofy-run`.

1. Run the first verify line, which writes the eight blocks of this plan into `D`.
2. Run `git apply --index` on `docs.diff`. When a patch does not apply, stop and report, and do not retype it.
3. Run `generate-claude-md` as the verify line gives it. `.planning/PROJECT.md` is a source of `.claude/CLAUDE.md`, and
   no changed line of it is in a generated section, so the generated file must not change.
4. Ask the review questions of ADR-0029 (section Confirmation) about the changed files, run the verify commands, and
   commit as `docs: cite the owner of each decision in the documents and skills (quick task 270101-ofy)`.

This holds for all three tasks. When a check asks for a fix in a comment or a text, make it and run the verify commands
again: they allow other words, and they fail only when a cut line is back or a fact is missing at its owner. When a fix
needs more than a comment or a text, stop and report, because it does not belong to this task.
  </action>
  <verify>
    <automated>P=.planning/quick/270101-ofy-no-place-that-is-already-known-to-retell/270101-ofy-PLAN.md; D=/private/tmp/claude-501/s/981678287455/scratchpad/ofy-run; mkdir -p "$D"; rc=0; for n in comments-only.py places.py facts.txt docs.diff config-owners.diff config.diff ci-owners.diff ci.diff; do awk -v n="$n" '/^`````/ { p = ($2 == n); next } p' "$P" > "$D/$n"; test -s "$D/$n" || { echo "empty: $n"; rc=1; }; done; (exit $rc)</automated>
    <fails_when>non-zero exit, with the name of a block that is missing from the plan</fails_when>
    [VALIDATED: exit 0, and the eight files equal the ones that the scratch clone proved; exit 1 with a name that the plan lacks]
    <automated>D=/private/tmp/claude-501/s/981678287455/scratchpad/ofy-run; mise x -- python3 -I "$D/places.py" origin/main "$D/facts.txt" 1 "$D/docs.diff"  # exit status [HEAD=1 EXPECT==0]</automated>
    <fails_when>non-zero exit: a cut line is back, a fact is missing at its owner, or a file is missing</fails_when>
    [VALIDATED: 49 cut lines and 11 facts checked, 0 failed; exit 1 with a cut table row put back, and with docs/tooling.md missing]
    <automated>node /Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/bin/gsd-tools.cjs generate-claude-md</automated>
    <fails_when>non-zero exit, or the message is not "Generated 6/6 sections."</fails_when>
    [VALIDATED: 6/6 sections in the scratch clone]
    <automated>git diff --exit-code --merge-base origin/main -- .claude/CLAUDE.md  # exit status [HEAD=0 EXPECT==0 GUARD MUTATION: a changed line of the file gives 1]</automated>
    <fails_when>non-zero exit, with a diff: a changed line reached a generated section after all. Then stop and report</fails_when>
    [VALIDATED: no diff in the scratch clone after generate-claude-md]
    <automated>mise x -- ./gradlew checkAdrs architectureTest spotlessCheck --console=plain</automated>
    <fails_when>non-zero exit, or "BUILD SUCCESSFUL" is absent</fails_when>
    Not run while planning: no Gradle build runs then.
    <automated>env -u GH_TOKEN mise x -- scripts/lint.sh typos vale editorconfig latin-script link-anchors link-cycles claude-md claude-md-citations skill-mapping</automated>
    <fails_when>non-zero exit, or "lint: all selected steps passed" is absent</fails_when>
    [VALIDATED: every step but claude-md passes in the scratch clone; claude-md needs the GSD installation of the main checkout, which a clone does not find]
  </verify>
  <done>
Each of the eight files cites its owners, each cut fact stands there, `.claude/CLAUDE.md` is unchanged, and the work is
committed.
  </done>
</task>

<task type="auto">
  <name>Task 2: The configuration files and the compose stack cite their owners</name>
  <files>renovate.json5, mise.toml, .qodana/profiles/courses.xml, .github/workflows/codeql.yml, compose/infra.yaml, compose/postgres/init/01-service-databases.sh, .planning/codebase/INTEGRATIONS.md, docs/adr/0011-local-runtime-is-one-compose-project.md, docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md, docs/upstream/0030-renovate-digest-stability-check-pending.md</files>
  <read_first>
The patches `config-owners.diff` and `config.diff`.
  </read_first>
  <action>
1. Before any change, record what Renovate reads and proposes today, without a token. Each of the two runs takes less
   than a minute:
   - `D=/private/tmp/claude-501/s/981678287455/scratchpad/ofy-run; env -u GITHUB_TOKEN -u GITHUB_COM_TOKEN -u GH_TOKEN -u RENOVATE_TOKEN LOG_LEVEL=debug LOG_FORMAT=json RENOVATE_BASE_DIR="$D/renovate" RENOVATE_CACHE_DIR="$D/cache" mise x -- renovate --platform=local --dry-run=extract >"$D/before-extract.log" 2>&1`
   - the same command with `--dry-run=lookup` and `"$D/before-lookup.log"`
2. Run `git apply --index` on `config-owners.diff`, which brings the owners first.
3. Make the changes of `config.diff` in `renovate.json5`, `mise.toml`, `.qodana/profiles/courses.xml` and
   `.github/workflows/codeql.yml` with the Edit tool only, because these files are governed. When a prompt is declined,
   stop and report. Then run `git apply -R --check` on `config.diff`, which passes only when the edits equal the patch.
   It proves the typing, so do not repeat it after a later fix.
4. Stage the files by name, because Renovate reads only what git tracks.
5. Look at `docker ps` before you start the compose stack. Axon Server has the fixed host ports 8024 and 8124, so when
   another stack holds them, wait for its end with an upper bound and never stop it. When it does not end, stop and
   report.
6. Ask the review questions of ADR-0029 about the changed files, run the verify commands, and commit as `docs(config):
   cite the owner of each decision in the configuration comments (quick task 270101-ofy)`.

Change comments only. Leave each marker of an upstream record, each release after a pinned action and each directive as
it is.
  </action>
  <verify>
    <automated>D=/private/tmp/claude-501/s/981678287455/scratchpad/ofy-run; mise x -- python3 -I "$D/comments-only.py" origin/main renovate.json5 mise.toml .qodana/profiles/courses.xml .github/workflows/codeql.yml compose/infra.yaml compose/postgres/init/01-service-databases.sh  # exit status [HEAD=1 EXPECT==0]</automated>
    <fails_when>non-zero exit: a file means something else than before, a comment that a program reads changed, or a file is missing or unchanged</fails_when>
    [VALIDATED: exit 0; exit 1 for a changed value in each of the six files, for a lost UP-0030 marker and for a changed release after a pinned action]
    <automated>D=/private/tmp/claude-501/s/981678287455/scratchpad/ofy-run; mise x -- python3 -I "$D/places.py" origin/main "$D/facts.txt" 2 "$D/config-owners.diff" "$D/config.diff"  # exit status [HEAD=1 EXPECT==0]</automated>
    <fails_when>non-zero exit: a cut line is back, a fact is missing at its owner, or a file is missing</fails_when>
    [VALIDATED: 107 cut lines and 17 facts checked, 0 failed; exit 1 with a cut comment put back in compose/infra.yaml, with a fact taken from ADR-0046 and with mise.toml missing]
    <automated>D=/private/tmp/claude-501/s/981678287455/scratchpad/ofy-run; q='select(.msg == "Extracted dependencies").packageFiles'; env -u GITHUB_TOKEN -u GITHUB_COM_TOKEN -u GH_TOKEN -u RENOVATE_TOKEN LOG_LEVEL=debug LOG_FORMAT=json RENOVATE_BASE_DIR="$D/renovate" RENOVATE_CACHE_DIR="$D/cache" mise x -- renovate --platform=local --dry-run=extract >"$D/after-extract.log" 2>&1 && diff <(jq -eS "$q" "$D/before-extract.log" || echo "nothing before") <(jq -eS "$q" "$D/after-extract.log" || echo "nothing after")  # exit status [HEAD=0 EXPECT==0 GUARD MUTATION: a manager that reads another file gives 1]</automated>
    <fails_when>any output or a non-zero exit: Renovate rejects the configuration, finds other dependencies than before, or a log is missing or empty</fails_when>
    [VALIDATED: no difference, 185 dependencies in 63 files both times; a difference with a manager that reads another file, and with empty logs]
    <automated>D=/private/tmp/claude-501/s/981678287455/scratchpad/ofy-run; q='select(.msg == "packageFiles with updates").config'; env -u GITHUB_TOKEN -u GITHUB_COM_TOKEN -u GH_TOKEN -u RENOVATE_TOKEN LOG_LEVEL=debug LOG_FORMAT=json RENOVATE_BASE_DIR="$D/renovate" RENOVATE_CACHE_DIR="$D/cache" mise x -- renovate --platform=local --dry-run=lookup >"$D/after-lookup.log" 2>&1 && diff <(jq -eS "$q" "$D/before-lookup.log" || echo "nothing before") <(jq -eS "$q" "$D/after-lookup.log" || echo "nothing after")  # exit status [HEAD=0 EXPECT==0 GUARD MUTATION: a cooldown of one day gives 1]</automated>
    <fails_when>any output or a non-zero exit: Renovate proposes other updates, other branches or another hold than before, or a log is missing or empty. When the output shows only a release published since step 1 or the age of a release, run the lookup of step 1 again on a scratch copy of the merge base and compare with that</fails_when>
    [VALIDATED: no difference, 9 proposed updates both times; a difference with a cooldown of one day, and with empty logs]
    <automated>node /Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/bin/gsd-tools.cjs generate-claude-md</automated>
    <fails_when>non-zero exit, or the message is not "Generated 6/6 sections."</fails_when>
    [VALIDATED: 6/6 sections in the scratch clone]
    <automated>git diff --exit-code --merge-base origin/main -- .claude/CLAUDE.md  # exit status [HEAD=0 EXPECT==0 GUARD MUTATION: a changed line of the file gives 1]</automated>
    <fails_when>non-zero exit, with a diff: the line of INTEGRATIONS.md reached a generated section after all. Then stop and report</fails_when>
    [VALIDATED: no diff in the scratch clone after generate-claude-md]
    <automated>mise x -- ./gradlew checkAdrs checkUpstreamRecords checkQodanaConfiguration architectureTest spotlessCheck --console=plain</automated>
    <fails_when>non-zero exit, or "BUILD SUCCESSFUL" is absent</fails_when>
    Not run while planning: no Gradle build runs then.
    <automated>env -u GH_TOKEN mise x -- scripts/lint.sh renovate cooldown compose actionlint zizmor shellcheck typos vale editorconfig link-anchors link-cycles claude-md</automated>
    <fails_when>non-zero exit, or "lint: all selected steps passed" is absent</fails_when>
    [VALIDATED: every step but claude-md passes in the scratch clone]
    <automated>export COMPOSE_PROJECT_NAME=courses-ofy POSTGRES_PORT=55432; docker compose up -d --wait; rc=$?; docker compose down -v; (exit $rc)</automated>
    <fails_when>non-zero exit: a service did not become healthy, or a port is taken</fails_when>
    Not run while planning: the stack waits for the executor.
  </verify>
  <done>
The six configuration files mean what they meant before, Renovate finds and proposes the same, each cut fact stands at its
owner, and the work is committed.
  </done>
</task>

<task type="auto">
  <name>Task 3: CI and build-logic cite their owners, and the todo holds what is left</name>
  <files>.github/workflows/ci.yml, build-logic/build.gradle.kts, build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt, scripts/ci/functional-test-inputs.sh, docs/adr/0016-ci-dependency-downloads.md, docs/adr/0033-execution-of-the-build-logic-testkit-suite.md, .planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md</files>
  <read_first>
The patches `ci-owners.diff` and `ci.diff`.
  </read_first>
  <action>
1. Run `git apply --index` on `ci-owners.diff`, which brings the owners first.
2. Make the changes of `ci.diff` in `.github/workflows/ci.yml`, `build-logic/build.gradle.kts` and
   `scripts/ci/functional-test-inputs.sh` with the Edit tool only, because these files are governed. When a prompt is
   declined, stop and report. Then run `git apply -R --check` on `ci.diff`, which passes only when the edits equal the
   patch. It proves the typing, so do not repeat it after a later fix. Stage the files by name.
3. When you met another retelling while you worked, add it to the list of the todo and change nothing else for it. The
   todo stays in `pending/`.
4. Ask the review questions of ADR-0029 about the changed files and run the verify commands up to the build. Commit as
   `docs(ci): cite the owner of each decision in the comments of CI and build-logic (quick task 270101-ofy)`.
5. Run Qodana once, because Kotlin and Gradle files changed, and the two full lint commands, all on the committed tree
   and each into a log in `D`. After a fix, commit it and run the verify commands of this task again.
6. Write the SUMMARY with the table of the places (the place, its owner, what it says now, where each fact that left it
   stands, and for a place that keeps its text the reason), the corrections at the owners and the Verification list that
   `verify-before-commit` asks for, and commit it alone. Delete the directory `D`.

Change comments only. The regions `DetektWiring` and `DetektCompilerErrorGate` of `build-logic/build.gradle.kts` stay as
they are.
  </action>
  <verify>
    <automated>D=/private/tmp/claude-501/s/981678287455/scratchpad/ofy-run; mise x -- python3 -I "$D/comments-only.py" origin/main .github/workflows/ci.yml build-logic/build.gradle.kts build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt scripts/ci/functional-test-inputs.sh  # exit status [HEAD=1 EXPECT==0]</automated>
    <fails_when>non-zero exit: a file means something else than before, a comment that a program reads changed, or a file is missing or unchanged</fails_when>
    [VALIDATED: exit 0, also after another wording of a comment; exit 1 for a changed value in each of the four files. Kotlin is compared by its text without comment lines, so the compiler and the suite below cover the rest]
    <automated>D=/private/tmp/claude-501/s/981678287455/scratchpad/ofy-run; mise x -- python3 -I "$D/places.py" origin/main "$D/facts.txt" all "$D/docs.diff" "$D/config-owners.diff" "$D/config.diff" "$D/ci-owners.diff" "$D/ci.diff"  # exit status [HEAD=1 EXPECT==0]</automated>
    <fails_when>non-zero exit: a cut line is back, a fact is missing at its owner, or a file is missing</fails_when>
    [VALIDATED: 328 cut lines and 43 facts checked, 0 failed, also with a line added to the todo and another wording of a comment in ci.yml; 336 failed at the base]
    <automated>git diff --exit-code --merge-base origin/main -- .claude/skills/contribute-to-gsd-core/SKILL.md docs/upstream/0014-entity-creator-without-events.md .planning/notes/2026-12-20-full-work-plan-to-phase-4.md REUSE.toml NOTICE  # exit status [HEAD=0 EXPECT==0 GUARD MUTATION: a line added to any one of the five gives 1]</automated>
    <fails_when>non-zero exit, with the diff of a file that had to stay as it is</fails_when>
    [VALIDATED: exit 0 in the scratch clone with every patch applied; exit 1 with a line added to NOTICE]
    <automated>mise x -- scripts/ci/test-functional-test-inputs.sh</automated>
    <fails_when>non-zero exit, or the last line does not say "0 failed"</fails_when>
    [VALIDATED: 186 passed, 0 failed]
    <automated>mise x -- ./gradlew :build-logic:check --console=plain</automated>
    <fails_when>non-zero exit, or "BUILD SUCCESSFUL" is absent</fails_when>
    Not run while planning: no Gradle build runs then.
    <automated>mise x -- ./gradlew build --console=plain</automated>
    <fails_when>non-zero exit, or "BUILD SUCCESSFUL" is absent</fails_when>
    Not run while planning: no Gradle build runs then. It includes checkAdrs, architectureTest and spotlessCheck.
    <automated>scripts/qodana.sh</automated>
    <fails_when>non-zero exit: 255 means findings, any other status means that no analysis ran</fails_when>
    Not run while planning: it reads the commit of this task.
    <automated>env -u GH_TOKEN mise x -- scripts/lint.sh --skip shell-tests-and-isolation</automated>
    <fails_when>non-zero exit, or the last line names failed steps or a PARTIAL run</fails_when>
    Not run while planning: it reads the commit of this task.
    <automated>env -u GH_TOKEN mise x -- scripts/lint.sh shell-tests-and-isolation</automated>
    <fails_when>non-zero exit, or "lint: all selected steps passed" is absent</fails_when>
    Not run while planning: it reads the commit of this task.
  </verify>
  <done>
The four code and script files mean what they meant before, each cut fact stands at its owner, the todo is pending with
only what is left, the build, Qodana and the whole lint pass on the commit, and the SUMMARY holds the table.
  </done>
</task>

</tasks>

<after_the_merge>
For the orchestrator:

- Add the row of this task to `.planning/STATE.md`.
- The author sets the label `governance-approved` on the pull request, because seven changed files are governed.
</after_the_merge>

<threat_model>
## Trust Boundaries

| Boundary | Description |
| --- | --- |
| Comments into the programs that read them | Renovate, zizmor, shellcheck, `checkUpstreamRecords` and GitHub Actions read files whose comments change |
| The repository into the hosted services | Renovate and CI act on `renovate.json5` and on the workflows after the merge |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
| --- | --- | --- | --- | --- | --- |
| T-ofy-01 | Tampering | A setting of a governed file changes together with its comments, such as the cooldown or a permission of a job | high | mitigate | `comments-only.py` compares the parsed files with the base, the dry runs compare what Renovate does with them, and the author's label covers the seven governed files |
| T-ofy-02 | Elevation of Privilege | A comment that switches a check off or names a pinned release gets lost or is added | medium | mitigate | `comments-only.py` compares the markers, directives, releases and SPDX lines too, and zizmor, actionlint and `checkUpstreamRecords` run |
| T-ofy-03 | Repudiation | The reason of a security rule, such as who may write the CI cache, goes with its copy | medium | mitigate | `places.py` checks the fact at its owner, and the reason for saving from main only stays at its line |
| T-ofy-04 | Information disclosure | Private data in a new text, or a token in a log of Renovate | low | mitigate | The new texts name files, records and decisions only. The dry runs get no token, and their logs go with the scratch directory |
| T-ofy-SC | Tampering | npm/pip/cargo installs | high | mitigate | Nothing is installed and no version changes |

ASVS level 1, block on high. No high threat is open.
</threat_model>

<verification>
- Every verify command of the three tasks passes on the final commit. The dry runs need the logs of Task 2, which go with
  the scratch directory, so a later reader repeats them with a copy of the merge base.
- `git diff --name-status --merge-base origin/main` lists the 25 files of `files_modified` with `M` and the files of this
  directory, nothing else.
- Qodana reports zero problems on the last commit that changes code.
</verification>

<success_criteria>
- Whoever changes one of these decisions changes one text.
- Whoever reads a setting learns at its line what it does and where its reason stands.
- No setting, step, script or task behaves differently.
- The todo is pending, and nothing in it is done.
</success_criteria>

<output>
Create `.planning/quick/270101-ofy-no-place-that-is-already-known-to-retell/270101-ofy-SUMMARY.md` when done, in a commit
of its own.
</output>

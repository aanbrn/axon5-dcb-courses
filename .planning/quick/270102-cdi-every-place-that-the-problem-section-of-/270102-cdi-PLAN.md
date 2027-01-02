---
phase: quick-270102-cdi
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .claude/skills/spike-findings-axon5-dcb-courses/references/axon-server-runtime.md
  - .github/workflows/ci.yml
  - .planning/PROJECT.md
  - .planning/ROADMAP.md
  - .planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt
  - compose.yaml
  - docs/adr/0007-kotlin-ids-tags-and-serialization.md
  - docs/adr/0008-container-images-with-buildpacks.md
  - docs/adr/0010-test-levels-as-jvm-test-suites.md
  - docs/adr/0014-claude-code-skills-and-mcp-servers.md
  - docs/adr/0016-ci-dependency-downloads.md
  - docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md
  - docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md
  - docs/adr/0050-routine-renovate-updates-cost-little-review-and-ci-time.md
  - docs/build-performance.md
  - governance/governed-paths.txt
  - qodana.yaml
  - renovate.json5
  - scripts/ci/maven-central-mirror.init.gradle.kts
  - scripts/ci/retry-on-rate-limit.sh
files_deleted: []
autonomous: true
requirements: [DOC-03, INFRA-09, CICD-04]

estimate:
  tokens: 40000
  raw_tokens: 80000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "Each place on the list of the todo cites its owner and keeps only its own setting, instruction, one-line reason or record, or the SUMMARY says why it keeps its text"
    - "Each fact that left a place stands at its owner: the facts that stood only in a copy are in ADR-0007, ADR-0010, ADR-0016 and ADR-0041 now"
    - "The statements that are wrong today are corrected: governed-paths.txt on the label of a sidecar move, build-performance.md on the Kotlin daemon, and the image tag in the runtime blueprint of the spike skill"
    - "Every configuration file, workflow, script and Kotlin file of the plan means what it meant before, the comments that a program reads are unchanged, and Renovate finds and proposes the same"
    - "Whoever takes the todo next finds only the sweep through the ADRs and six places that nobody has compared yet"
  artifacts:
    - path: "docs/adr/0007-kotlin-ids-tags-and-serialization.md"
      provides: "Why the IDs are TypeIDs"
      contains: "TypeID was chosen because"
    - path: "docs/adr/0010-test-levels-as-jvm-test-suites.md"
      provides: "Why a test class name ends with the suffix of its suite"
      contains: "One subject is tested at several levels"
    - path: "docs/adr/0016-ci-dependency-downloads.md"
      provides: "What Gradle does with an HTTP 429 by itself and why that is not enough"
      contains: "far shorter than the window of the rate limit"
    - path: "docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md"
      provides: "The exemption of a sidecar move and its reason"
      contains: "The move of a mise sidecar lock"
    - path: ".planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md"
      provides: "What is left"
      contains: "270102-cdi, the second"
  key_links:
    - from: "renovate.json5"
      to: "docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md"
      via: "the description of the npm rule"
      pattern: "restore the cooldown of ADR-0046"
    - from: "governance/governed-paths.txt"
      to: "docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md"
      via: "the comment above the mise lock files"
      pattern: "ADR-0041 says when"
    - from: ".github/workflows/ci.yml"
      to: "docs/adr/0057-required-dependency-review-of-pull-requests.md"
      via: "the comment of the dependency-review job"
      pattern: "0057-required-dependency-review-of-pull-requests.md"
    - from: "docs/build-performance.md"
      to: "docs/adr/0010-test-levels-as-jvm-test-suites.md"
      via: "the link in the bullet on parallel test forks"
      pattern: "adr/0010-test-levels-as-jvm-test-suites.md"
---

<objective>
Every place on the list of the todo is compared with its owner, and none retells a decision any more.

Purpose: a copy of a decision goes wrong unnoticed when its owner changes. Three of these places were wrong already.
Output: 21 changed files, no behaviour changed, and a todo that holds only the sweep over the rest of the repository.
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
Base of the plan: `1226de33`, the tip of main on 2027-01-02. The checks compare with the merge base of `origin/main`, so
they hold when main moves on.

**Owners of the rules this plan touches.** ADR-0029 owns one owner per rule and the review questions. ADR-0013 owns what
an `UPSTREAM` marker says. ADR-0048 owns where a text belongs. ADR-0028 owns the generated `.claude/CLAUDE.md`. ADR-0041
owns the governed paths.

**How each place was decided.** Each was read with its owner open. A copy goes only when the owner holds the fact and
the fact is true today. What a reader needs at that line stays: what the setting does, an instruction, or a short
reason.

The table of the places, and a second one for the comments inside the listed jobs of `ci.yml`. The SUMMARY repeats both
with what the place says now.

| Place | Owner | Decision |
| --- | --- | --- |
| `compose.yaml`, header | ADR-0011, ADR-0005 | Cut: the split into files, the profiles, where the images come from, that a fresh clone needs nothing. Stays: never list `.env` as an `env_file`, an instruction with its reasons |
| `ci.yml`, `compose-smoke` job | ADR-0011, ADR-0005, ADR-0059 | Cut: the two scenarios, no token, why the test re-runs |
| `maven-central-mirror.init.gradle.kts`, header | ADR-0016 | Cut: who applies it, why the mirror is first, how far it is trusted. Stays: what the script does, `beforeSettings`, the Plugin Portal, what it never does, and that a new URL goes into both files |
| `retry-on-rate-limit.sh`, header | ADR-0016 | Cut: the reason. Moved to ADR-0016: the three attempts of Gradle and their length, the Gradle classes, the message on the disabled repository, and that the user guide names the option insecure. Stays: what the script does and what it never does |
| ADR-0016, bullet on the two headers | itself | Corrected: the headers do not carry its reasoning any more |
| `qodana.yaml`, comments | ADR-0018 | Cut: that the gate and the IDE agree. Stays: why `qodana.recommended` is no substitute, and every other comment, because each explains its own line (the pinned image, the script behind `bootstrap`, the two excludes, the threshold) |
| `ci.yml`, `qodana` job | ADR-0018 | Cut: what the gate is and where the image is pinned. Stays: what the cache holds and what it leaves out |
| `ci.yml`, `upstream-records` job | ADR-0031, ADR-0040, ADR-0016 | Cut: what the advisory prints and never does, how the base reaches the script, the cache. Stays: why the job sets up Gradle. What an empty base means stands in the header of `scripts/upstream/changed-dependencies.sh` |
| `ci.yml`, `dependency-review` job | ADR-0057 | Cut: what the review compares, why it is required, the wait. Stays: why the steps carry the conditions, and why a fork skips the wait |
| `ci.yml`, `build` job | ADR-0010, ADR-0058, ADR-0012 | Cut: the parallel jobs, the long reason for the named checks, the Build Scans (`docs/build-performance.md`). Stays: what the step runs, and why the coverage verification is not in it |
| `ci.yml`, `integration-test` job | ADR-0010, ADR-0059, TEST-17 | Cut: the separate job, the anonymous pull (`.planning/codebase/INTEGRATIONS.md`), why the suite re-runs, no coverage service. Stays: why the coverage belongs here and the order of the tasks |
| `GradleFixture.kt`, KDoc of the class | ADR-0033, ADR-0016 | Cut: how the two modes load `build-logic`, the caches, the daemon arguments, the path of an HTTP 429. Stays: when a test picks the included mode, the home outside Gradle, and why no fixture build watches the file system, which no ADR says |
| `renovate.json5`, three descriptions and one note | ADR-0046 | Cut: the number of days. Stays: the setting `minimumReleaseAge`, which needs its number, and the file name of a todo |
| ADR-0014, ADR-0045, ADR-0050 | ADR-0046 | Cut: the number of days in the live sentences. Stays: the sentence of 2026-11-23 and the survey table in ADR-0014, and the paragraph on quick task 261217-cas in ADR-0045, because they are dated records |
| ADR-0027, ADR-0051 | ADR-0046 | Stay: dated records |
| ADR-0008, Docker Engine version | UP-0012 | Cut: the error, the release and the check of it. Stays: the decision that both image stores are accepted, and what CICD-02 needs |
| `docs/tooling.md`, image store line | UP-0012 | Stays: an instruction for people, and UP-0012 and `scripts/doctor.sh` send the reader to it |
| `axon-server-runtime.md` of the spike skill, image | the version catalog | Corrected: the tag was out of date. The example names the variable of the compose files. Stays: the release with which the spike ran, a record |
| `docs/build-performance.md`, speed-ups | `gradle.properties`, `courses.kotlin-jvm`, ADR-0010 | Cut: the property lines and values. Corrected: the Kotlin daemon does not run the parallel collector. Stays: the reasons, because `gradle.properties` has no comments |
| `PROJECT.md`, row on INFRA-11 | the row itself | Stays: no ADR says that a dependency may move ahead of its BOM and that one release train moves together. ADR-0045 owns only the constraint for an alert, and a skill and `.claude/CLAUDE.md` send the reader to this row |
| `PROJECT.md`, row on the test suffixes | ADR-0010 | Cut. Moved to ADR-0010: the reasons for the suffix and the conventions of the other test runners |
| `PROJECT.md`, row on the sidecar lock files | ADR-0041 | Cut. Moved to ADR-0041: what the exemption covers and why |
| `PROJECT.md`, row on the TypeIDs | ADR-0007 | Cut. Moved to ADR-0007: why TypeID and why so early. Stays: the record of delivery |
| `ROADMAP.md`, row TEST-11, TEST-12, TEST-14 | ADR-0010 | Follows: it cited the row on the suffixes for a rule that is in ADR-0010 |
| `governed-paths.txt`, header | ADR-0041, ADR-0019, ADR-0058 | Cut: why module build scripts and the Vale vocabulary are outside, what a module can still switch off, the three checks that CI names. Corrected: a sidecar move can be exempt from the label. Stays: every other reason, because ADR-0041 leaves them to this file |
| `update-dependencies` skill, the "Why" lines | the skill, ADR-0046 | Stay: each is the short reason of its own step or cites its ADR, and the steps refer to them |
| `18628` in `renovate.json5` and `.qodana/axon-plugin.properties` | each file for its own tool | Kept in both files: it is the constant Marketplace number of the plugin and does not change with a release, so the two copies cannot drift apart. One home would need a more complicated manager rule |

The rows on the jobs of `ci.yml` settle the comment above each job and the one above the Gradle command of `build`.
These are all the other comments inside the six jobs. The release after a pinned action and the zizmor ignores are not
listed, because a program reads them.

| Comment | Job | Decision |
| --- | --- | --- |
| "Spotless runs shfmt and taplo from PATH, ..." | `build` | Stays: why the step installs these two tools. No ADR says it |
| "See docs/adr/0016-ci-dependency-downloads.md." | `build`, `integration-test`, `compose-smoke`, `upstream-records` | Stays: it cites the owner and says nothing else |
| "On a failure and on a cancellation, which is how a job ends that hits its timeout, ..." | `build` | Stays: the reason for the `if` below it |
| "On a failure and on a cancellation (a timeout), like the build reports." | `integration-test`, `qodana` | Stays: the same reason in one line, for the `if` below it |
| "The JDK comes from .java-version; ... no mise tools." | `integration-test`, `compose-smoke` | Stays: why the job has no mise step |
| "Through the rate-limit wrapper like every Gradle step, see the header of this file." | `compose-smoke` | Stays: it points to the header of `ci.yml`, which says so today and cites ADR-0016 |
| "Only the wait script and the helper it sources, ..., are taken from the tree." | `dependency-review` | Stays: why the job checks the code out. ADR-0057 does not say it |
| "The wait of up to 30 minutes is at least the timeouts of the two submission jobs." | `dependency-review` | Cut: ADR-0057 holds the bound and its reason, and the setting is in the script, not at this step |
| "The runner image provides gh and jq, and the runner sets GITHUB_REPOSITORY." | `dependency-review` | Stays: why the step installs nothing and does not set the variable |
| "Every advisory, because Dependabot raises an alert for every one of them ..." | `dependency-review` | Stays: the one-line reason for `fail-on-severity` below it, and it cites ADR-0045 |
| "The Gradle version is submitted in the scope `development`, ..." | `dependency-review` | Stays: the one-line reason for `fail-on-scopes` below it |
| "ADR-0012 owns the licence policy, ..." | `dependency-review` | Stays: it cites the owner for `license-check` below it |
| "A lookup of a third-party service on every run, ..." | `dependency-review` | Stays: the one-line reason for `show-openssf-scorecard` below it |

The comment above `dependency-review` also pointed to the wait script for why the retry of the action is not enough.
That way stays open: ADR-0057, which the comment cites, explains it in the bullet on the wait, and the `run` line of the
step names the script.

**Only comments and texts change.** In `renovate.json5` these are three descriptions and one pull request note, and
`unchanged.py` names the four strings. Everything else in the parsed file is equal before and after.

**Comments that a program reads.** `UPSTREAM:` markers, the release after a pinned action, zizmor and shellcheck
directives, the datasource comments of Renovate and SPDX lines. `unchanged.py` fails when one changes.

**Governed files** (`governance/governed-paths.txt`): `.github/workflows/ci.yml`, `governance/governed-paths.txt`,
`qodana.yaml`, `renovate.json5`, `scripts/ci/maven-central-mirror.init.gradle.kts` and
`scripts/ci/retry-on-rate-limit.sh`. The pull request needs the label `governance-approved` from the author.

**Not touched:** `compose/versions.env` and `gradle/libs.versions.toml`, because a pull request of Renovate changes
them, `docs/upstream/0044-*.md`, the skills `upstream-contribution` and `contribute-to-axoniq`, and
`.planning/STATE.md`, which stays with the orchestrator.

**Notes in the ADRs.** ADR-0007, ADR-0008, ADR-0010, ADR-0016 and ADR-0041 get a new date and an update note, because
they gained or lost a fact. ADR-0014, ADR-0045 and ADR-0050 get none, because only a number became a citation.

**New suspects**, which the todo lists and this plan leaves alone: the headers of `scripts/qodana.sh`,
`scripts/upstream/changed-dependencies.sh` and `scripts/ci/wait-for-dependency-snapshots.sh`, the comment above
`checkStaleSuppressions` in `courses.detekt.gradle.kts`, the number of days in ADR-0019, and the comments of the image
store check in `scripts/doctor.sh`.

**What proves what.** `git apply -R --check` proves once, right after the edits by hand, that they equal the patch. It
is a step and no lasting condition, because a later fix may change a text. The lasting conditions are `unchanged.py` and
`places.py`, which reads the cut lines from the patches and the facts from `facts.txt`.

**Skills.** The plugin skill `axoniq-app-development:axoniq-app-dev` is of no use here, because no Axon code changes.

**Detectors.** API coverage: nothing detected. Assumption delta: skipped with `phase_unresolved`, because a quick task
has no roadmap section. Schema gate: no schema or migration file changes. Security: the threat model is below.

**What ran while planning**, in a scratch clone of the base:

- the five patches apply to the base one after another, and the result equals the edited clone
- `unchanged.py` passes for the eight files. It failed for each of 16 planted changes, at least one in each file, two of
  them in comments that a program reads, and for an unchanged file
- `places.py` passes for 221 cut lines and 47 facts. At the base it fails for every cut line and for the six facts
  that had no owner. It also failed for a cut comment put back and for a fact taken from ADR-0016
- Renovate, without a token, extract and lookup, before and after: the same 185 dependencies and the same nine proposed
  updates. Both comparisons failed for a planted value
- `generate-claude-md` leaves `.claude/CLAUDE.md` unchanged
- these tests pass: `test-retry-on-rate-limit.sh` (57), `test-wait-for-dependency-snapshots.sh` (167),
  `test-functional-test-inputs.sh` (186), `test-check-governed-files.sh` (172) and `test-governed-paths.sh` (2)
- these lint steps pass: typos, vale, editorconfig, latin-script, link-anchors, link-cycles, claude-md-citations,
  skill-mapping, renovate, cooldown, compose, actionlint, zizmor, shellcheck and reuse. Prettier and shfmt find nothing
  to format in the files that Spotless formats
- the verify commands that need no Gradle, Docker or full lint ran from the text of this plan, task by task with a
  commit after each, and passed again on the last commit
- not run: Gradle, Qodana, the compose stack and the whole lint. They wait for the executor
</planning_decisions>

<texts>
The first three blocks are checks for this task only. They live in the scratch directory and are not committed.

`````python unchanged.py
"""Fails when a file differs from the merge base with <main> in more than its comments.

Usage: unchanged.py <main> <file>...

In renovate.json5 the four strings of TEXTS differ too, and nothing else does.
"""
import json
import pathlib
import re
import subprocess
import sys

RUBY = "require 'yaml'; require 'json'; print JSON.generate(YAML.parse_stream(STDIN.read).to_ruby)"
NODE = "let t='';process.stdin.on('data',d=>t+=d).on('end',()=>console.log(JSON.stringify((0,eval)('('+t+')'))))"
# Comments that a program reads, or that a rule counts.
READ_BY_PROGRAMS = re.compile(
    r"UPSTREAM: UP-\d{4}|SPDX-\S+ \S+|zizmor: ignore\S*|shellcheck \S+=\S+|# v\d[\w.]*|renovate: datasource.*|^#!.*",
    re.M,
)
KOTLIN_COMMENT = re.compile(r"^\s*(//|/\*\*|\*/|\*( |$)).*\n", re.M)
# The three descriptions and the one pull request note that lose the number of days, as they are at the merge base.
TEXTS = [
    "npm packages: restore the seven-day cooldown that security:minimumReleaseAgeNpm lowers to three days",
    "mise lock file maintenance: the seven-day cooldown is enforced by mise (minimum_release_age in mise.toml)",
    "mise holds lock file maintenance to its own seven-day cooldown (`minimum_release_age` in `mise.toml`), so "
    "Renovate shows no stability check on this pull request (ADR-0046). Ask Claude Code to merge it: its "
    "update-dependencies skill checks `mise.lock` first.",
    "Gradle lock file maintenance: off until Gradle lockfiles exist and a seven-day cooldown can be enforced",
]


def run(text, *command):
    return subprocess.run(command, input=text, capture_output=True, text=True, check=True).stdout


def leaves(value, path=()):
    """Maps the path of every value that holds no other value to that value as JSON."""
    items = list(value.items() if isinstance(value, dict) else enumerate(value) if isinstance(value, list) else ())
    if not items:
        return {path: json.dumps(value)}
    return {key: leaf for name, item in items for key, leaf in leaves(item, (*path, name)).items()}


def only_texts_differ(before, after):
    before, after = (leaves(json.loads(run(text, "node", "-e", NODE))) for text in (before, after))
    changed = [before[path] for path in before if before[path] != after.get(path)]
    return before.keys() == after.keys() and sorted(changed) == sorted(map(json.dumps, TEXTS))


def meaning(path, text):
    suffix = pathlib.Path(path).suffix
    if suffix in (".yml", ".yaml"):
        return run(text, "ruby", "-e", RUBY)
    if suffix == ".txt":
        return [line for line in text.splitlines() if not line.startswith("#")]
    if suffix == ".sh":
        return run(text, "shfmt", "-mn")
    if suffix in (".kt", ".kts"):
        return KOTLIN_COMMENT.sub("", text)
    raise SystemExit(f"no comparison for {path}")


def same(path, before, after):
    if path == "renovate.json5":
        return only_texts_differ(before, after)
    return meaning(path, before) == meaning(path, after)


main, *paths = sys.argv[1:]
if not paths:
    raise SystemExit("name at least one file")
base = run(None, "git", "merge-base", main, "HEAD").strip()
failed = False
for path in paths:
    before = run(None, "git", "show", f"{base}:{path}")
    after = pathlib.Path(path).read_text()
    if before == after:
        verdict = "UNCHANGED, but the plan changes it"
    elif not same(path, before, after):
        verdict = "CHANGED IN WHAT IT MEANS"
    elif sorted(READ_BY_PROGRAMS.findall(before)) != sorted(READ_BY_PROGRAMS.findall(after)):
        verdict = "A COMMENT THAT A PROGRAM READS CHANGED"
    else:
        print(f"means the same: {path}")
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
1 | docs/adr/0007-*.md | a client can generate it, it sorts by time, a person can read it, .*event explorer and in the logs.*an ID in a stored event never changes
1 | docs/upstream/0012-*.md | no suitable export target found.*released in Docker 29\.9\.0.*used the classic image store.*containerd store on Docker 29\.9\.0 or newer.*Result \(2026-11-24, Docker 29\.10\.0
1 | docs/tooling.md | Either image store of the engine works\. The containerd store needs Docker Engine [\d.]+ or newer
1 | docs/adr/0010-*.md | One subject is tested at several levels.*unique across the suites.*IDE, the CI reports, Kover and stack traces.*full word.*`IT` is not needed.*`\*\.spec\.ts`.*`\*\.test\.ts\(x\)`.*`\*Simulation`
1 | docs/adr/0010-*.md | `componentTest` and `integrationTest` use one fork per module
1 | docs/adr/0041-*.md | mise sidecar lock file under `\.mise/locks/`.*`npm:renovate` or `pipx:reuse` bump.*label by hand, which also stopped the automerge of the mise patch updates
1 | docs/adr/0046-*.md | Seven days for every update
1 | gradle.properties | configuration-cache\.problems=fail.*caching=true.*parallel=true.*isolated-projects=true.*vfs\.watch=true.*jvmargs=.*kotlin\.daemon\.jvmargs=
1 | build-logic/src/main/kotlin/courses.kotlin-jvm.gradle.kts | maxParallelForks = \(Runtime\.getRuntime\(\)\.availableProcessors\(\) / 2\)
1 | gradle/libs.versions.toml | image-axonserver = "docker\.axoniq\.io/axoniq/axonserver:
2 | docs/adr/0011-*.md | works in a fresh clone, with no flag, no `\.env` and no Gradle run
2 | docs/adr/0011-*.md | `compose/infra\.yaml` through `include:`.*optional parts use profiles.*`compose/versions\.env` is generated by `\./gradlew generateComposeVersions` from the version catalog
2 | docs/adr/0005-*.md | compose reads the root `\.env` without any declaration
2 | docs/adr/0018-*.md | It is IntelliJ's `Default` plus three deviations
2 | docs/adr/0018-*.md | the gate and the IDE agree: an image older than the IDE misses inspections
2 | docs/adr/0046-*.md | lowers npm packages to three days
2 | docs/adr/0041-*.md | under isolated projects they cannot reach the root project's governance tasks
2 | docs/adr/0041-*.md | can still switch off that module's detekt task, licence task or compiler options\. Such a line shows only in the diff
2 | docs/adr/0019-*.md | not governed \(author decision of 2026-11-27\): adding a term needs no governance label, and a broad entry shows in the reviewed diff
2 | docs/adr/0058-*.md | same reason as the licence and stale-suppression checks: a build that lost the gate fails instead of skipping it
3 | docs/adr/0010-*.md | Parallel CI jobs \(D-20\)
3 | docs/adr/0058-*.md | Gradle stops when a task that the command names exists in no module
3 | docs/adr/0012-*.md | CI names `checkDependencyLicences` on the `build` job's Gradle step
3 | docs/build-performance.md | so it is never used in CI
3 | .planning/codebase/INTEGRATIONS.md | no registry login \(images are pulled anonymously\)
3 | .planning/REQUIREMENTS.md | no external coverage SaaS without the author's approval
3 | docs/adr/0059-*.md | race takes place only when the tests run.*running stack is no task input.*stay cacheable
3 | docs/adr/0011-*.md | conditional-append integration test runs against `localhost:8124`.*a `probe` service on the compose network reaches Axon Server
3 | docs/adr/0005-*.md | CI uses no token.*without a token and without a `\.env` file
3 | docs/adr/0031-*.md | prints the removal criteria in the job summary and as a warning annotation\. It has read-only permissions, never fails on a match and posts no comment.*`exportUpstreamRecords`
3 | docs/adr/0040-*.md | an event value reaches a `run:` script only through `env`
3 | scripts/upstream/changed-dependencies.sh | missing, empty or all-zero base \(a new branch, workflow_dispatch\)
3 | docs/adr/0016-*.md | never writes the cache, because what one task resolves must not be the entry that the build jobs restore
3 | docs/adr/0018-*.md | empties the analysis cache before every run
3 | docs/adr/0057-*.md | it is a need of `ci-success`.*an update that merges without a person.*on a push or a dispatch there is nothing to compare and the job ends with `success`.*The retry input of the action is not used.*the pins of the workflows
3 | docs/adr/0057-*.md | 30 minutes, which is at least the 20 \+ 10 minutes of the timeouts of the job that generates the graph and the job that submits it
3 | docs/adr/0016-*.md | for about three seconds only, which is far shorter than the window.*"Repository \.\.\. is disabled due to earlier error"
3 | docs/adr/0016-*.md | names the option insecure \(Graph resolution, Repository disabling\)
3 | docs/adr/0016-*.md | In Gradle 9\.9\.2 `NetworkingIssueVerifier` treats 408 and 429 as transient.*three attempts with a back-off that starts at one second and doubles
3 | docs/adr/0016-*.md | empty Gradle cache \(`cache-read-only` keeps a pull request from ever writing the cache\)
3 | docs/adr/0016-*.md | when Gradle reports HTTP 429 from whichever host answered
3 | docs/adr/0016-*.md | the root build and the included `build-logic` build alike.*A file the mirror lacks \(HTTP 404
3 | docs/adr/0016-*.md | Integrity rests on HTTPS and on the mirror's operator.*corruption, not tampering
3 | docs/adr/0016-*.md | names the exception class of a failed test and never its message.*Local fixture builds and fixtures in an IDE are unchanged
3 | docs/adr/0033-*.md | `syncPluginUnderTest` task writes the copy.*the runtime classpath of `build-logic` carries the accessor classes.*two included builds in different forks would write the same build directory
3 | docs/adr/0033-*.md | read-only dependency cache through `GRADLE_RO_DEP_CACHE`.*On CI the home comes from `COURSES_TESTKIT_DIR`.*share one home under `build-logic/build/tmp/functionalTest/work
3 | docs/adr/0033-*.md | on the command line, which outranks any `gradle\.properties` a test writes.*exits at its first OutOfMemoryError
`````

Task 1, the documents and the planning files:

`````diff docs.diff
diff --git a/.claude/skills/spike-findings-axon5-dcb-courses/references/axon-server-runtime.md b/.claude/skills/spike-findings-axon5-dcb-courses/references/axon-server-runtime.md
index 22edaea3..70214683 100644
--- a/.claude/skills/spike-findings-axon5-dcb-courses/references/axon-server-runtime.md
+++ b/.claude/skills/spike-findings-axon5-dcb-courses/references/axon-server-runtime.md
@@ -12,7 +12,7 @@
 
    ```yaml
    axonserver:
-     image: docker.axoniq.io/axoniq/axonserver:2026.1.8-nonroot
+     image: ${AXONSERVER_IMAGE}      # the catalog entry `image-axonserver`, through compose/versions.env
      hostname: axonserver            # fixed: the node name is persisted in the control DB
      environment:
        AXONIQ_AXONSERVER_STANDALONE_DCB: "true"   # creates the DCB `default` context at boot
diff --git a/.planning/PROJECT.md b/.planning/PROJECT.md
index 0c95a29d..601b112a 100644
--- a/.planning/PROJECT.md
+++ b/.planning/PROJECT.md
@@ -119,7 +119,7 @@ Show convincingly — in working, tested, documented code — how DCB enforces b
 | No auth in v1, demo role switcher | Keeps focus on DCB; auth deferred to v2 | — Pending |
 | AI-assisted process documented as part of the reference | Second learning goal of the author | — Pending |
 | Single source of truth for versions per ecosystem (INFRA-09) | No duplicated versions; native mechanisms per ecosystem keep Renovate working | ✓ Phase 1 for catalog, `.java-version`, `.nvmrc`, `mise.toml` and Action SHAs (`checkBuildScripts` rejects literals); Phase 2 for the compose and Testcontainers images (`checkComposeVersions`, `checkImageReferences`); pnpm and the Paketo images follow in Phases 5 and 6 |
-| TypeID for entity IDs (ADR-0007) | Client-generatable, time-ordered, readable and type-safe in event explorer/logs; immutable in events, so decided up front | ✓ Phase 2 (IDEM-04): the project's own Kotlin codec, checked against the official TypeID test vectors (`TypeIdVectorsTest`, ADR-0007); `typeid-js` for TypeScript follows with the frontend in Phase 5 |
+| TypeID for entity IDs | ADR-0007 | ✓ Phase 2 (IDEM-04): the project's own Kotlin codec, checked against the official TypeID test vectors (`TypeIdVectorsTest`, ADR-0007); `typeid-js` for TypeScript follows with the frontend in Phase 5 |
 | UI phasing: dedicated UI foundation phase, a UI slice in every feature phase (UI-07), a dedicated DCB teaching-UI phase, final UI review | Every feature is demonstrable end to end; showcase UI gets its own design contract | — Pending |
 | Storybook + WCAG 2.2 AA (UI-08, UI-09) | Component catalogue and accessibility are part of reference quality | — Pending |
 | Git workflow: branch per phase, squash merge only, `main` protected by ruleset (GH-06, GH-07) | Fits GSD ship (built around squash), clean `main`, PR as review point for a solo author | ✓ Live since Phase 1 (ruleset `main` applied 2026-11-22, squash-only merge settings) |
@@ -141,8 +141,8 @@ Show convincingly — in working, tested, documented code — how DCB enforces b
 | A dependency whose version a BOM manages may move ahead of that BOM through explicit `:platform` alignment (INFRA-11, ADR-0045); the modules of one release train move only together | Fixes and security releases often cannot wait for the next release of the BOM owner; CI, not the BOM owner's version, proves compatibility (from Phase 2 also by serialization round-trip tests). Replaces the planner-introduced "Jackson mirrors Spring Boot" rule | ✓ 2026-11-22 (author decision) |
 | Node.js 26 LTS instead of 24 | Node 26 became LTS (Lithium) in October 2026; switching before any frontend code exists is the cheapest point | ✓ 2026-11-22 (author decision) |
 | Maximum line width 120 for every formatted artifact, with detekt `MaxLineLength` 140 as a backstop for lines no formatter can break (`maxLineWidth` in `courses.formatting.gradle.kts`) | Long DCB and Axon type names and annotations wrap badly at 100 columns; 120 is the IntelliJ, Spring and Axon convention; switching before any domain code exists is the cheapest point. Trade-off: less room for side-by-side diffs and wider code blocks on the docs site | ✓ 2026-11-22 (author decision) |
-| The `renovate[bot]` version-only governance exemption covers the version moves of mise sidecar lockfiles (ADR-0041) | Every `npm:renovate` or `pipx:reuse` bump moved its sidecar lock to a new versioned directory and needed the label by hand, which also stopped the mise patch automerge | ✓ 2026-11-22 (author decision) |
-| A JVM test class name ends with the suffix of its Gradle test suite (ADR-0010); Playwright `*.spec.ts`, Vitest `*.test.ts(x)` and Gatling `*Simulation` keep their runners' conventions | One subject is tested at several levels (`SubscribeDecisionTest`, `SubscribeDecisionIntegrationTest`), so suffixes keep class names unique across suites and show the level in IDE, CI reports, Kover and stack traces; full words match the existing `*FunctionalTest` and need no decoding, and Gradle suites do not need an `IT` marker to select tests | ✓ 2026-11-22 (author decision; applied from Phase 2, TEST-11) |
+| The `renovate[bot]` version-only governance exemption covers the version moves of mise sidecar lockfiles | ADR-0041 | ✓ 2026-11-22 (author decision) |
+| A JVM test class name ends with the suffix of its Gradle test suite | ADR-0010 | ✓ 2026-11-22 (author decision; applied from Phase 2, TEST-11) |
 | Qodana JVM Community is a required CI gate at zero problems with no baseline; ADR-0018 decides its profile, Spring entry point and Axon Framework plugin | The compiler, detekt and ktfmt cannot see the inspections that only IntelliJ IDEA reports | ✓ 2026-11-22 (author decision) |
 | Gradle wrapper 9.9.3 adopted on 2026-12-01 as an exception to the Renovate cooldown | ADR-0046 | ✓ 2026-12-01 (author decision) |
 | The CI `functional-test` job skips the build-logic TestKit suite on a pull request that changes none of its inputs | ADR-0033 | ✓ 2026-12-01 (author decision) |
diff --git a/.planning/ROADMAP.md b/.planning/ROADMAP.md
index b0297752..91caa814 100644
--- a/.planning/ROADMAP.md
+++ b/.planning/ROADMAP.md
@@ -385,7 +385,7 @@ Some requirements are delivered and verified in one phase but set a standing rul
 | INFRA-16, TEST-09, TEST-10, TEST-13 | Phase 1 | Every new file carries an SPDX header and is auto-formatted. Public contracts and decision logic have KDoc. Biome lints TypeScript from the moment the frontend exists (Phase 5). |
 | CICD-01, CICD-08 | Phase 1 | Every new test level, analysis and report joins the CI workflow; coverage reporting joins in Phase 3 with Kover (TEST-08). Every new workflow, script and compose file is linted locally and in CI; `docker compose config` validation joins with the first compose file in Phase 2 (CICD-08). |
 | DOC-03, UPS-01..04 | Phase 2 | Every significant decision gets an ADR in the phase that makes it. The plan fixes the numbers and file names of the phase's ADRs in advance, so sibling plans of one wave can link them, and each ADR is written once its mechanism exists, so it records what was built and names in its Confirmation section the test or rule that confirms it. `docs/templates/adr.md` decides which ADRs get a `Coming from aggregates` subsection and what it holds. The plan that writes such an ADR puts the subsection into its must-haves, routes the template and the research rows that contrast aggregates (Don't Hand-Roll, State of the Art) into `read_first`, and gives the writer the points to convey but no drafted text. Every upstream defect gets a record, and every workaround gets a marker. |
-| TEST-11, TEST-12, TEST-14 | Phase 2 | New tests go into the right suite (TEST-11), shared helpers live in `testFixtures` (TEST-12, ADR-0010), and the toolchain of TEST-14 applies, the frontend one included. A JVM test class name ends with the suffix of its suite (ADR-0010, `TestNamingArchitectureTest`); Playwright, Vitest and Gatling keep their runners' naming conventions (the test class suffix row of the Key Decisions), with Playwright tests in `e2e/` and Vitest tests next to the code. Kover covers all three JVM suites of every module that applies `courses.test-suites` (ADR-0010). |
+| TEST-11, TEST-12, TEST-14 | Phase 2 | New tests go into the right suite (TEST-11), shared helpers live in `testFixtures` (TEST-12, ADR-0010), and the toolchain of TEST-14 applies, the frontend one included. A JVM test class name ends with the suffix of its suite (`TestNamingArchitectureTest`); Playwright, Vitest and Gatling keep their runners' naming conventions (ADR-0010), with Playwright tests in `e2e/` and Vitest tests next to the code. Kover covers all three JVM suites of every module that applies `courses.test-suites` (ADR-0010). |
 | CICD-09 (npm half), UPS-02 (index on the site) | Phase 5 | Phase 2 delivers the JVM half of the licence check and the generated upstream index. With `package.json` and `pnpm-lock.yaml` (Phase 5), npm dependencies join the same licence policy (D-30); the documentation-site skeleton publishes the generated upstream index with statuses. |
 | IDEM-04 | Phase 2 | TypeID everywhere. Read models store native `uuid`, and the API boundary rejects malformed or wrong-type IDs (Phase 5 onward). Project code generates identifiers only through the kernel's `UuidGenerator`, whose default is UUIDv7 (ADR-0025). Every JVM that builds Axon messages has exactly one registration of the project `IdentifierFactory` (`UuidGeneratorIdentifierFactory`) on its runtime classpath, and the phase that adds the second such JVM (the query service, Phase 4) moves the factory and its service file from the command service into a shared backend module that every service depends on. The frontend generates idempotency keys as UUIDv7 with unguessable random bits (Phase 5). Phase 6 proves both ServiceLoader lookups in the built images. |
 | IDEM-01, IDEM-02, DEMO-01 | Phase 3 | Every new state-changing command accepts an idempotency key, uses client-generated IDs and stamps its decision record. |
diff --git a/docs/adr/0007-kotlin-ids-tags-and-serialization.md b/docs/adr/0007-kotlin-ids-tags-and-serialization.md
index d9f9afea..0666d00b 100644
--- a/docs/adr/0007-kotlin-ids-tags-and-serialization.md
+++ b/docs/adr/0007-kotlin-ids-tags-and-serialization.md
@@ -1,6 +1,6 @@
 ---
 status: "accepted"
-date: "2026-12-29"
+date: "2027-01-02"
 decision-makers: ["repository author"]
 ---
 
@@ -9,8 +9,10 @@ decision-makers: ["repository author"]
 ## Context and Problem Statement
 
 Entity IDs must be the same string in DCB tags, events, the API and the UI (IDEM-04): a TypeID, that is a type prefix plus
-a UUIDv7 in Crockford base32, for example `course_01jdq8x6v2f3k9m4r7t5w0y1zb`. In Kotlin an ID is a value class that
-validates its prefix and format. Two questions follow:
+a UUIDv7 in Crockford base32, for example `course_01jdq8x6v2f3k9m4r7t5w0y1zb`. TypeID was chosen because a client can
+generate it, it sorts by time, a person can read it, and its prefix shows the type of the entity in the event explorer
+and in the logs. The choice was made before the first event, because an ID in a stored event never changes. In Kotlin an
+ID is a value class that validates its prefix and format. Two questions follow:
 
 - Which TypeID implementation do the JVM and the TypeScript frontend use? Decision D-07 asked for a mature library and
   allowed an own codec as the fallback.
@@ -142,3 +144,5 @@ Chosen options: the first of each pair above, for the reasons below.
   entities, with their consequences, confirmation and revisit criterion, moved to ADR-0056, which supersedes that part
   of this record. They change when Axon Framework fixes the defects, and the IDs and their JSON do not (ADR-0029,
   rule 1).
+- The update of 2027-01-02 (quick task 270102-cdi) changed no decision. Why the IDs are TypeIDs stood only in a Key
+  Decision row of `.planning/PROJECT.md`, and it stands in the Context now.
diff --git a/docs/adr/0008-container-images-with-buildpacks.md b/docs/adr/0008-container-images-with-buildpacks.md
index 0983e484..13967512 100644
--- a/docs/adr/0008-container-images-with-buildpacks.md
+++ b/docs/adr/0008-container-images-with-buildpacks.md
@@ -1,6 +1,6 @@
 ---
 status: "accepted"
-date: "2026-12-31"
+date: "2027-01-02"
 decision-makers: ["repository author"]
 ---
 
@@ -85,13 +85,10 @@ Two problems on the local machine broke the spike's first builds. Neither is par
 
 - **Slow name lookups.** The buildpacks timed out downloading the JRE. The cause was local to that machine, so the
   repository asks for no DNS servers (UP-0011).
-- **Docker 29 containerd image store.** Exporting an image onto `ubuntu-noble-run` fails with `no suitable export target
-found` on both `pack` and `BootBuildImage`. The fix is the classic image store (`overlay2`): in colima
-  `docker.features.containerd-snapshotter: false`. Tracked as UP-0012, which is fixed upstream in Docker 29.9.0. The
-  workaround was removed on 2026-11-24 after the export of the noble run image succeeded on a Docker 29.10.0 engine
-  with the containerd store: both image stores are accepted, and the containerd store needs Docker 29.9.0 or newer
-  (`docs/tooling.md`). The CI image job (CICD-02) needs such an engine when its runner uses the containerd store,
-  because the defect can hit CI runners too.
+- **Docker 29 containerd image store.** Neither `pack` nor `BootBuildImage` could export an image onto
+  `ubuntu-noble-run` with this store. UP-0012 holds the error, the Docker Engine release that fixes it and the check of
+  a fixed engine. Both image stores are accepted since then. The CI image job (CICD-02) needs a fixed engine when its
+  runner uses the containerd store, because the defect can hit CI runners too.
 
 ### Consequences
 
@@ -112,7 +109,7 @@ found` on both `pack` and `BootBuildImage`. The fix is the classic image store (
   (fallback, immutable assets, 404 for a missing asset, `/healthz`, the streaming proxy), the health check and the
   labels. Until then the spike is the evidence, and no test in this repository builds an image.
 - `scripts/doctor.sh` has the `image-store` check, which reports the active image store and warns when the containerd
-  store runs on an engine older than 29.9.0.
+  store runs on an engine without the fix of UP-0012.
 - A Konsist rule keeps image names out of source literals, so every image comes from the version catalog.
 
 ## Pros and Cons of the Options
@@ -150,5 +147,7 @@ found` on both `pack` and `BootBuildImage`. The fix is the classic image store (
   [UP-0012](../upstream/0012-docker-containerd-platform-export.md) (containerd image store, workaround removed).
 - Updated on 2026-12-31 (quick task 261231-rat): `doctor` no longer checks the DNS servers of colima or advises to set
   them. The agent proposed this and the closing of UP-0011, and the author approved it.
+- Updated on 2027-01-02 (quick task 270102-cdi): no decision changed. The error of the image store and the Docker Engine
+  versions were copied here, and they stand in UP-0012 only now.
 - Revisit the settings when Paketo changes the Liberica or health-checker buildpacks, and when a Spring Boot or Paketo
   release makes `BPE_DEFAULT_JAVA_TOOL_OPTIONS` work.
diff --git a/docs/adr/0010-test-levels-as-jvm-test-suites.md b/docs/adr/0010-test-levels-as-jvm-test-suites.md
index fa818d43..5c3b9420 100644
--- a/docs/adr/0010-test-levels-as-jvm-test-suites.md
+++ b/docs/adr/0010-test-levels-as-jvm-test-suites.md
@@ -1,6 +1,6 @@
 ---
 status: "accepted"
-date: "2026-12-30"
+date: "2027-01-02"
 decision-makers: ["repository author"]
 ---
 
@@ -84,8 +84,12 @@ settle the details:
   Awaitility. Awaitility joined every suite in Phase 3 with the first eventually consistent test, the publication of
   decision records. MockK and `AxonTestFixture` arrive in Phase 3 with the first decisions.
 - **Naming and style.** A test class ends with the suffix of its suite: `*Test`, `*ComponentTest`, `*IntegrationTest`,
-  `*ArchitectureTest`, `*FunctionalTest`. A test function has a block body, because an expression-bodied test that returns
-  a value is not run by JUnit and is skipped without a signal.
+  `*ArchitectureTest`, `*FunctionalTest`. One subject is tested at several levels, so the suffix keeps the class names
+  unique across the suites and shows the level in the IDE, the CI reports, Kover and stack traces. It is a full word,
+  which nobody has to decode, as in the `*FunctionalTest` that came first. A marker such as `IT` is not needed, because
+  Gradle selects tests by their suite. Playwright (`*.spec.ts`), Vitest (`*.test.ts(x)`) and Gatling (`*Simulation`)
+  keep the conventions of their runners. A test function has a block body, because an expression-bodied test that
+  returns a value is not run by JUnit and is skipped without a signal.
 - **Coverage (TEST-11).** Kover is applied inside `courses.test-suites` with no test task excluded and no class filter, so
   `test`, `componentTest` and `integrationTest` all feed the module's coverage report. Aggregation across modules,
   thresholds and the CI reporting are left to TEST-08 in Phase 3. Leaving Kover itself to Phase 3, as RESEARCH first
@@ -178,3 +182,6 @@ settle the details:
   fixtures may hold, to [ADR-0058](0058-test-fixtures-hold-only-test-helpers.md). The bullet on the parallel CI jobs no
   longer copies their commands, which `ci.yml` owns, and the one on the shared infrastructure names only test fixtures
   that exist.
+- The update of 2027-01-02 (quick task 270102-cdi) changed no decision. The reasons for the suffixes and the conventions
+  of the other test runners stood only in a Key Decision row of `.planning/PROJECT.md`, and they stand in the bullet on
+  naming now.
diff --git a/docs/adr/0014-claude-code-skills-and-mcp-servers.md b/docs/adr/0014-claude-code-skills-and-mcp-servers.md
index feb3e1c4..fe3a53b0 100644
--- a/docs/adr/0014-claude-code-skills-and-mcp-servers.md
+++ b/docs/adr/0014-claude-code-skills-and-mcp-servers.md
@@ -161,9 +161,9 @@ The output of a third-party skill can be wrong and still has to pass every quali
   files to MIT with the upstream and the project copyright, and `NOTICE` names them. `governance/unmapped-skills.txt`
   lists them as mapped to no agent, with the reason (ADR-0004).
 - **Updates.** No Renovate manager tracks the pin, for three reasons: the `git-refs` data source of Renovate has no
-  release timestamps, so the seven-day cooldown cannot apply; it would follow the head of a repository of 25 skills
-  although two are vendored; and it could change only the pin file, not the copies. The update is by hand, with a
-  seven-day cooldown, as the `update-dependencies` skill describes.
+  release timestamps, so the cooldown of ADR-0046 cannot apply; it would follow the head of a repository of 25 skills
+  although two are vendored; and it could change only the pin file, not the copies. The update is by hand, after the
+  same cooldown, as the `update-dependencies` skill describes.
 - **Deferred and rejected.** Three skills of the batch are deferred with triggers and four are rejected. Among them,
   `spring-kotlin-code-review` repeats what `gsd-code-reviewer` already applies, and
   `transaction-consistency-designer` gives advice that applies to neither the command side nor the read side. The
diff --git a/docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md b/docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md
index 990a3d9e..1f348f97 100644
--- a/docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md
+++ b/docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md
@@ -1,6 +1,6 @@
 ---
 status: "accepted"
-date: "2027-01-01"
+date: "2027-01-02"
 decision-makers:
   [
     "repository author (decisions of 2026-11-24 in quick tasks 261124-eum, 261124-gju and 261124-hbh, recorded in ADR-0003, moved by quick task 261216-k90, 2026-12-16)",
@@ -73,7 +73,10 @@ that CI runs them with. Three rules add to it, one for each option:
   selects the GSD release whose hooks and agents run in the maintainer's Claude Code session, so the bump is adopted
   only after a human has reviewed the release. `.qodana/axon-plugin.properties` is the other, under the rule that
   [ADR-0018](0018-qodana-profile-and-axon-framework-plugin.md#the-axon-framework-plugin) owns. Every other governed path
-  takes the exemption on a diff that `check-governed-files.sh` counts as version-only.
+  takes the exemption on a diff that `check-governed-files.sh` counts as version-only. The move of a mise sidecar lock
+  file under `.mise/locks/` to the directory of the new version counts too, when its lines are version-only as well.
+  Every `npm:renovate` or `pipx:reuse` bump makes such a move. Before this rule each one needed the label by hand, which
+  also stopped the automerge of the mise patch updates.
 
 ### Consequences
 
@@ -82,8 +85,7 @@ that CI runs them with. Three rules add to it, one for each option:
 - Good, because Renovate's version-only bumps of every governed path other than the two pins still need no label.
 - Bad, because every governed path makes each later edit of it ask the author and need the label.
 - Bad, because a module's own build script can still switch off that module's detekt task, licence task or compiler
-  options. Such a line shows only in the diff the maintainer reads, and `governance/governed-paths.txt` records that
-  residual.
+  options. Such a line shows only in the diff the maintainer reads.
 - Bad, because a bump of either pin waits for a human merge.
 
 ### Confirmation
@@ -118,3 +120,7 @@ version-only diff needs the label, and a bump of either pin is told that the pin
 - Updated on 2027-01-01 (quick task 270101-ikk): no decision changed. The script that applies the label rule is named
   `check-governed-files.sh` after the rule it holds (ADR-0029, question 4), and its test `test-check-governed-files.sh`.
   Their names were `check-pr.sh` and `test-check-pr.sh`, and the older notes keep them.
+- Updated on 2027-01-02 (quick task 270102-cdi): no decision changed. The author decided on 2026-11-22 that the
+  exemption covers the move of a sidecar lock file. That stood only in a Key Decision row of `.planning/PROJECT.md`, and
+  a comment of `governance/governed-paths.txt` still denied it. The header of that file also repeated the residual on
+  module build scripts, which stands in the Consequences only now.
diff --git a/docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md b/docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md
index 8545b421..6242478f 100644
--- a/docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md
+++ b/docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md
@@ -15,8 +15,8 @@ decision-makers:
 A maintainer wants to hear, and to get a fix pull request, when a published advisory affects a dependency that the
 services run with. The chain that does this has three links. GitHub keeps a dependency graph of the repository.
 Dependabot alerts compare that graph with the GitHub Advisory Database, and they are on. Renovate's
-`vulnerabilityAlerts` reads those alerts and opens a security pull request, which skips the seven-day cooldown that
-every other update waits for.
+`vulnerabilityAlerts` reads those alerts and opens a security pull request, which skips the cooldown of
+[ADR-0046](0046-seven-day-renovate-cooldown-and-its-exceptions.md) that every other update waits for.
 
 On 2026-12-16 the graph held 30 packages and none of them came from Maven: 14 GitHub Actions, 12 PyPI, 3 npm and one
 `github` entry. GitHub does not resolve this Gradle build on its own, so no alert can fire for Spring Boot, Axon
@@ -40,7 +40,7 @@ maintainer. How a pull request is kept from bringing a version that an advisory
 - No job that runs build code holds a write token (the job grants of
   [ADR-0001](0001-workflow-permissions-and-required-checks.md)).
 - The submission holds no secret.
-- The seven-day cooldown stays the defence against a compromised fresh release of code that runs in CI and on
+- The cooldown of ADR-0046 stays the defence against a compromised fresh release of code that runs in CI and on
   workstations.
 - Each dependency has one alert source.
 - An alert ends in a fix, also when the vulnerable dependency is transitive.
diff --git a/docs/adr/0050-routine-renovate-updates-cost-little-review-and-ci-time.md b/docs/adr/0050-routine-renovate-updates-cost-little-review-and-ci-time.md
index c1b0b7fd..0bd339f4 100644
--- a/docs/adr/0050-routine-renovate-updates-cost-little-review-and-ci-time.md
+++ b/docs/adr/0050-routine-renovate-updates-cost-little-review-and-ci-time.md
@@ -111,8 +111,8 @@ included, only when it conflicts with `main` (`rebaseWhen: "conflicted"`):
 - Good, because a patch update of mise needs no person: eight were merged by hand from 2026-12-17 to 2026-12-26, and
   none of their CI runs failed.
 - Bad, because `min_version` rises without notice, and an older local mise then runs no tool of the repository until it
-  is upgraded by hand. The cooldown of ADR-0046 softens this: `min_version` names a release that is at least seven days
-  old, so an upgrade to the newest release is enough for the next seven days.
+  is upgraded by hand. The cooldown of ADR-0046 softens this: `min_version` names a release that has passed it, so an
+  upgrade to the newest release is enough for as long as the cooldown lasts.
 - Bad, because a minor update of mise can still merge without a person: when the first release of a month passes the
   cooldown while a patch update is open, Renovate puts it on the same pull request, which is already set to merge. The
   required checks run on it too, which makes this acceptable. The minor updates of the other mise tools have the same
diff --git a/docs/build-performance.md b/docs/build-performance.md
index e10b0f1a..6fe013b6 100644
--- a/docs/build-performance.md
+++ b/docs/build-performance.md
@@ -26,26 +26,24 @@ The comment above each scenario in `build-performance.scenarios` says what it me
 
 ## Speed-ups in place
 
-Each of these is a deliberate choice.
-
-- **Configuration cache**, with problems failing the build (`org.gradle.configuration-cache.problems=fail`
-  in `gradle.properties`). Every build logic change has to stay cacheable.
-- **Build cache** (`org.gradle.caching=true`), so an unchanged task output is restored instead of
-  rebuilt.
-- **Parallel execution** (`org.gradle.parallel=true`) and **isolated projects**
-  (`org.gradle.isolated-projects=true`), which keeps projects independent of each other's
+Each of these is a deliberate choice. A setting stands in `gradle.properties` unless its bullet names
+another place.
+
+- **Configuration cache**, with problems failing the build, so every build logic change has to stay
+  cacheable.
+- **Build cache**, so an unchanged task output is restored instead of rebuilt.
+- **Parallel execution** and **isolated projects**, which keeps projects independent of each other's
   configuration.
-- **File-system watching** (`org.gradle.vfs.watch=true`), so a no-op build does not rescan the
-  tree.
+- **File-system watching**, so a no-op build does not rescan the tree.
 - **Daemon JVM criteria** in `gradle/gradle-daemon-jvm.properties`, generated from `.java-version`
   by `./gradlew updateDaemonJvm`, so every contributor's daemon runs the same JDK.
 - **Tuned JVM arguments** for the daemon and the Kotlin daemon (`org.gradle.jvmargs` and
-  `kotlin.daemon.jvmargs`: a 1 GiB heap and the parallel collector). Tune them against the baseline
-  below rather than by feel.
+  `kotlin.daemon.jvmargs`). Tune them against the baseline below rather than by feel.
 - **No `kapt`**: annotation processing would force a slow Java stub generation step on every Kotlin
   compile, so mapping and boilerplate are written in plain Kotlin.
-- **Parallel test forks**: the unit and architecture tests of the modules use half of the available
-  processors as forks. Their component and integration tests run in one fork.
+- **Parallel test forks**: `courses.kotlin-jvm` runs the unit and architecture tests of a module in
+  several forks. [ADR-0010](adr/0010-test-levels-as-jvm-test-suites.md) says why its component and
+  integration tests run in one.
 
 ## Build Scans
 
`````

Task 2, first the file that is not governed, then the governed ones:

`````diff compose.diff
diff --git a/compose.yaml b/compose.yaml
index 60826daa..b3639d49 100644
--- a/compose.yaml
+++ b/compose.yaml
@@ -1,13 +1,9 @@
-# Local runtime of the course system (INFRA-03). `docker compose up -d --wait` from the repository root starts it; no
-# flag, no `.env` and no Gradle run is needed in a fresh clone.
+# Local runtime of the course system (INFRA-03). `docker compose up -d --wait` from the repository root starts it.
+# docs/adr/0011-local-runtime-is-one-compose-project.md decides how it is split into files and where its images come
+# from.
 #
-# Per-concern files live under compose/ and are pulled in with `include:`. Optional parts use `profiles:`.
-# Image references come only from compose/versions.env, which `./gradlew generateComposeVersions` writes from the
-# version catalog, so a compose file never holds an image literal (D-23, INFRA-09).
-#
-# An untracked `.env` in this directory is read by Compose itself for the pass-through variables of the services. It
-# is never listed as an `env_file`: a listed file that is missing fails, and a listed `.env` would hand every variable
-# in it to a container.
+# Never list the untracked `.env` as an `env_file`: Compose reads it by itself (ADR-0005), a listed file that is missing
+# fails, and a listed `.env` would hand every variable in it to a container.
 name: courses
 
 include:
`````

`````diff config.diff
diff --git a/governance/governed-paths.txt b/governance/governed-paths.txt
index dd60bf27..4ddfda5b 100644
--- a/governance/governed-paths.txt
+++ b/governance/governed-paths.txt
@@ -6,20 +6,17 @@
 # package.json.
 #
 # Outside the boundary, on purpose:
-#   - module convention plugins that only add a test suite (courses.architecture-tests): under
-#     isolated projects they cannot reach the root project's tasks, and checkBuildScripts rejects
-#     allprojects, subprojects and afterEvaluate. The plugins that wire a required gate into every
-#     Kotlin module are governed below, and ADR-0041 names the gates of each. CI also names
-#     checkDependencyLicences, checkStaleSuppressions and checkTestFixtures on its command line, so
-#     a build in which no module registers one of them fails;
+#   - module convention plugins that only add a test suite (courses.architecture-tests): ADR-0041
+#     gives the reason, and checkBuildScripts rejects allprojects, subprojects and afterEvaluate.
+#     The plugins that wire a required gate into every Kotlin module are governed below;
 #   - functional tests: a deleted test cannot make a check pass;
 #   - the version catalog (gradle/libs.versions.toml): dependency integrity is CICD-05 in
 #     Phase 6, and the catalog carries the D-12 automerge updates;
 #   - gradlew.bat: CI runs on ubuntu only (D-10);
 #   - scripts/test-github-settings.sh: a test of the settings writer, not the writer;
-#   - module build scripts: they cannot reach the root project under isolated projects. The exception
-#     is tooling/doctor: its build script registers the `doctor` task that the required doctor job
-#     runs, so it is governed below with its probe;
+#   - module build scripts: ADR-0041 gives the reason. The exception is tooling/doctor: its build
+#     script registers the `doctor` task that the required doctor job runs, so it is governed below
+#     with its probe;
 #   - mise environment files (mise.<env>.toml, mise.<env>.local.toml) and their lockfiles
 #     (mise.<env>.lock, for example mise.upstream.lock): mise reads them only for a selected
 #     environment, and CI can select one only through a governed file, that is a workflow's
@@ -53,8 +50,7 @@
 #     the Prettier CLI), `_vale.ini`, `vale.ini`, `.config/vale.ini` and the global Vale configuration (the job passes
 #     `--no-global --config .vale.ini`), and `typos.toml`, `.typos.toml`, nested typos configuration files and the typos
 #     sections of `Cargo.toml` and `pyproject.toml` (the job passes `--isolated --config _typos.toml`);
-#   - the Vale vocabulary under `config/vale/styles/config/vocabularies`: adding a term needs no approval (author
-#     decision of 2026-11-27). Like a suppression marker, a broad entry shows in the reviewed diff, and a `Vale`
+#   - the Vale vocabulary under `config/vale/styles/config/vocabularies`: ADR-0019 gives the reason. A `Vale`
 #     directory in StylesPath does not override the built-in style;
 #   - .idea/: it is git-ignored, and scripts/qodana.sh refuses a project directory that contains it,
 #     so an inspection profile committed under `.idea/` fails the gate; the gate's own profile lives
@@ -66,12 +62,10 @@
 #
 # Accepted residual. Build code can always subvert in-build checks by other means, for example
 # through reflection or daemon-wide hooks. The list makes the direct routes visible changes, and
-# the maintainer's review covers the rest. A module's own build script can still switch off that
-# module's detekt task, licence task or compiler options, because module build scripts stay
-# outside the boundary; such a line shows in the reviewed diff. Suppression markers inside the files they suppress
-# (shellcheck directives, editorconfig-checker disable comments, `gitleaks:allow`, REUSE ignore
-# blocks, zizmor ignore comments) are not governed; they appear in the reviewed diff of the file
-# they suppress.
+# the maintainer's review covers the rest. ADR-0041 names what a module's own build script can
+# still switch off. Suppression markers inside the files they suppress (shellcheck directives,
+# editorconfig-checker disable comments, `gitleaks:allow`, REUSE ignore blocks, zizmor ignore
+# comments) are not governed; they appear in the reviewed diff of the file they suppress.
 
 # Project policy and agent settings. GitHub reads CODEOWNERS from the root, `.github/` and `docs/`.
 .planning/config.json
@@ -88,8 +82,7 @@ governance/**
 # are not locked) and set [env] entries such as `_.path`, which mise-action exports to later
 # steps. The rc files (.miserc.toml, .miserc.local.toml, .config/miserc.toml) decide which config
 # files mise reads at all. .mise/locks/** holds the sidecar lockfiles that mise.lock references
-# for the npm and pipx tools. A Renovate bump that rewrites a sidecar adds new files, which the
-# version-only exemption never covers, so that pull request needs the label.
+# for the npm and pipx tools. ADR-0041 says when a Renovate bump that moves one needs no label.
 # Source: the mise documentation (configuration, `mise trust`, mise.lock).
 mise.toml
 mise.lock
diff --git a/qodana.yaml b/qodana.yaml
index 585797ea..ccf6e85e 100644
--- a/qodana.yaml
+++ b/qodana.yaml
@@ -9,9 +9,8 @@ version: "1.0"
 # year.minor follows the IDE parity rule of ADR-0018.
 linter: jetbrains/qodana-jvm-community:2026.3@sha256:68b958e80146950bbd4b45972ac319a74f564a29cb9d46ce016d81e6613ef663
 
-# The committed profile: the IDE's own `Default` plus the deviations of ADR-0018, so Qodana reports what
-# the IDE shows (`qodana.recommended` would hide inspections that are enabled by default in the IDE) and
-# an IDE that imports the same file agrees with the gate. checkQodanaConfiguration pins it.
+# The committed profile of ADR-0018, which checkQodanaConfiguration pins. `qodana.recommended` is no substitute,
+# because it would hide inspections that are enabled by default in the IDE.
 profile:
   path: .qodana/profiles/courses.xml
 
diff --git a/renovate.json5 b/renovate.json5
index 0d80e26e..d4e03380 100644
--- a/renovate.json5
+++ b/renovate.json5
@@ -129,7 +129,7 @@
   packageRules: [
     // Only the update types that carry a release timestamp, because any other would wait for ever (ADR-0046).
     {
-      description: "npm packages: restore the seven-day cooldown that security:minimumReleaseAgeNpm lowers to three days",
+      description: "npm packages: restore the cooldown of ADR-0046, which security:minimumReleaseAgeNpm lowers",
       matchDatasources: ["npm"],
       matchUpdateTypes: ["major", "minor", "patch"],
       minimumReleaseAge: "7 days",
@@ -138,19 +138,19 @@
     // Drops Renovate's own check, which can never pass for these updates. mise holds them for the cooldown instead
     // (ADR-0046).
     {
-      description: "mise lock file maintenance: the seven-day cooldown is enforced by mise (minimum_release_age in mise.toml)",
+      description: "mise lock file maintenance: mise enforces the cooldown (minimum_release_age in mise.toml)",
       matchManagers: ["mise"],
       matchUpdateTypes: ["lockFileMaintenance"],
       minimumReleaseAge: null,
       prBodyNotes: [
-        "mise holds lock file maintenance to its own seven-day cooldown (`minimum_release_age` in `mise.toml`), so Renovate shows no stability check on this pull request (ADR-0046). Ask Claude Code to merge it: its update-dependencies skill checks `mise.lock` first.",
+        "mise holds lock file maintenance to its own cooldown (`minimum_release_age` in `mise.toml`), so Renovate shows no stability check on this pull request (ADR-0046). Ask Claude Code to merge it: its update-dependencies skill checks `mise.lock` first.",
       ],
     },
     // Off, because nothing could hold such an update for the cooldown (ADR-0046). The change that adds Gradle
     // lockfiles removes this rule, as the pending todo
     // `.planning/todos/pending/2026-12-07-re-enable-gradle-lock-file-maintenance-with-a-seven-day-cool.md` says.
     {
-      description: "Gradle lock file maintenance: off until Gradle lockfiles exist and a seven-day cooldown can be enforced",
+      description: "Gradle lock file maintenance: off until Gradle lockfiles exist and the cooldown can be enforced",
       matchManagers: ["gradle"],
       matchUpdateTypes: ["lockFileMaintenance"],
       enabled: false,
`````

Task 3, first the owner, the Kotlin file and the todo, then the governed files:

`````diff ci-owners.diff
diff --git a/.planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md b/.planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md
index 34431d2a..7c492578 100644
--- a/.planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md
+++ b/.planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md
@@ -4,12 +4,12 @@ title: Remove every retelling of a decision that an ADR owns
 area: docs
 severity: minor
 files:
-  - .github/workflows/ci.yml
-  - compose.yaml
-  - qodana.yaml
-  - renovate.json5
-  - docs/build-performance.md
-  - .planning/PROJECT.md
+  - build-logic/src/main/kotlin/courses.detekt.gradle.kts
+  - docs/adr/0019-prose-linting-and-spell-checking.md
+  - scripts/ci/wait-for-dependency-snapshots.sh
+  - scripts/doctor.sh
+  - scripts/qodana.sh
+  - scripts/upstream/changed-dependencies.sh
 ---
 
 ## Problem
@@ -17,31 +17,17 @@ files:
 A decision has one owner, its ADR (question 2 of ADR-0029). Other artifacts still tell some decisions again, so a change
 of the ADR leaves them wrong unnoticed. The author decided on 2026-12-30 that all of these retellings go.
 
-Quick task 270101-ofy, the first slice, settled every place that was known until then. Its SUMMARY has the table, which
-also says which places keep their text and why. What is left is the comparison of the rest of the repository with the
-ADRs, which nobody has made yet. The planning of that slice met these places, which are not checked against their
-owners:
-
-- ADR-0011: the header of `compose.yaml` and the comment of the `compose-smoke` job in `.github/workflows/ci.yml`
-- ADR-0016: the headers of `scripts/ci/maven-central-mirror.init.gradle.kts` and `scripts/ci/retry-on-rate-limit.sh`,
-  which the ADR itself says carry the same reasoning
-- ADR-0018: the comments of `qodana.yaml` and of the `qodana` job in `ci.yml`
-- ADR-0031, ADR-0057, ADR-0058 and ADR-0059: the comments of the `upstream-records`, `dependency-review`, `build` and
-  `integration-test` jobs in `ci.yml`
-- ADR-0033 and ADR-0016: the KDoc of the class `GradleFixture`
-- ADR-0046: the number of days in the descriptions and pull request notes of `renovate.json5` and in ADR-0014, ADR-0045
-  and ADR-0050. ADR-0027 and ADR-0051 name it in dated records
-- UP-0012: the Docker Engine version in ADR-0008 and in the image store line of `docs/tooling.md`
-- the version catalog: the image tag of Axon Server in
-  `.claude/skills/spike-findings-axon5-dcb-courses/references/axon-server-runtime.md`, which is out of date
-- `gradle.properties`: the section on speed-ups in `docs/build-performance.md`
-- the Key Decision rows of `.planning/PROJECT.md` on INFRA-11, on the test suffixes (ADR-0010), on the exemption of the
-  sidecar lock files (ADR-0041) and on the TypeIDs (ADR-0007)
-- ADR-0041: the header of `governance/governed-paths.txt`
-- the "Why" lines of the `update-dependencies` skill
-
-One value has two homes, too: `18628`, the Marketplace number of the Axon plugin, stands in `renovate.json5` and in
-`.qodana/axon-plugin.properties`.
+Two quick tasks settled every place that was known until then: 270101-ofy, the first slice, and 270102-cdi, the second.
+Their SUMMARY files have the tables, which also say which places keep their text and why. What is left is the comparison
+of the rest of the repository with the ADRs, which nobody has made yet. The planning of the second slice met these
+places, which are not checked against their owners:
+
+- ADR-0018 and ADR-0053: the header of `scripts/qodana.sh`
+- ADR-0031 and ADR-0040: the header of `scripts/upstream/changed-dependencies.sh`
+- ADR-0035: the comment above `checkStaleSuppressions` in `build-logic/src/main/kotlin/courses.detekt.gradle.kts`
+- ADR-0046: the number of days in ADR-0019
+- ADR-0057: the header of `scripts/ci/wait-for-dependency-snapshots.sh`
+- UP-0012: the comments of the image store check in `scripts/doctor.sh`
 
 ## Solution
 
diff --git a/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt b/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt
index 8cf0c33b..82900504 100644
--- a/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt
+++ b/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt
@@ -13,26 +13,16 @@ import org.gradle.testkit.runner.TaskOutcome
 import org.gradle.testkit.runner.UnexpectedBuildResultException
 
 /**
- * A throwaway Gradle build in [projectDir] that applies the real conventions from this repository, in one of two modes.
+ * A throwaway Gradle build in [projectDir] that applies the real conventions from this repository. ADR-0033 decides how
+ * it loads `build-logic`, which dependency caches and TestKit home it uses, and the JVM arguments of its daemon.
  *
- * By default the build-logic classes come from the frozen copy of the build-logic jar that the `syncPluginUnderTest`
- * task writes before the suite starts, followed by the runtime dependencies of build-logic, and the fixture injects
- * them with `GradleRunner.withPluginClasspath`. On Gradle 9.9.3 that resolves the typed `libs` accessor of the
- * precompiled script plugins too, because its classes are among those dependencies. No fixture build writes the copy,
- * so fixtures in this mode run in parallel test forks.
+ * By default it loads a frozen copy of the build-logic jar, so fixtures run in parallel test forks. A test opts into
+ * the included mode, which builds the actual `build-logic` directory and holds a lock across the forks (see
+ * [exclusively]), when it asserts something about the included build itself. A test about a JDK mismatch needs no
+ * included mode: it keeps the fixture daemon on the build JDK and creates the mismatch in the files it checks.
  *
- * A test opts into the included mode when it asserts something about the included build itself. The fixture then
- * includes the actual `build-logic` directory through `pluginManagement { includeBuild }`. Such builds compile that
- * directory into its own build directory, and two of them in different forks would write it at the same time, so every
- * included-mode run holds an exclusive lock across the test forks (see [exclusively]). A test about a JDK mismatch
- * needs no included mode: it keeps the fixture daemon on the build JDK and creates the mismatch in the files it checks.
- *
- * Every fixture build reads the outer Gradle user home's dependency cache read-only through `GRADLE_RO_DEP_CACHE`, so a
- * fresh TestKit home does not download what the outer build already has. Every fixture build uses the TestKit home that
- * the system property `testKitDir` names. The functional-test tasks always set it: on CI to `COURSES_TESTKIT_DIR`,
- * whose dependency cache the CI job restores, and otherwise to one default home under
- * `build-logic/build/tmp/functionalTest/work` that the lanes and `functionalTest` share. Without it, in a run outside
- * Gradle, TestKit keeps its own default home.
+ * The functional-test tasks always name the TestKit home in the system property `testKitDir`. Without it, in a run
+ * outside Gradle, TestKit keeps its own default home.
  *
  * No fixture build watches the file system (`--no-watch-fs`), so every build reads the files of its project anew. A
  * test writes or deletes a file and builds again within milliseconds, while a watching daemon keeps its snapshot of a
@@ -43,22 +33,15 @@ import org.gradle.testkit.runner.UnexpectedBuildResultException
  * add a dependency on when the operating system reports a change. The repository's own builds keep watching
  * (`gradle.properties`).
  *
- * Every fixture build runs in a TestKit daemon with the JVM arguments of [FIXTURE_DAEMON_JVM_ARGUMENTS], which raise
- * the class-metadata ceiling and end the daemon at its first OutOfMemoryError. The fixture passes them on the command
- * line, which outranks every `gradle.properties`, so a test that writes its own into the fixture cannot drop them;
- * ADR-0033 says why each one is there.
+ * The JVM arguments of [FIXTURE_DAEMON_JVM_ARGUMENTS] hold for every fixture build: a `gradle.properties` that a test
+ * writes into the fixture cannot drop them.
  *
- * On CI the functional-test job turns the Maven Central mirror switch on, so every fixture build puts the mirror in
- * front of the declared repositories, as every other Gradle build of the job does (ADR-0016). Locally and in an IDE the
- * switch is off and the fixtures resolve from exactly the repositories their settings declare. A test whose subject is
- * the declared repositories passes `mavenCentralMirror = false`.
+ * On CI every fixture build puts the Maven Central mirror in front of the declared repositories (ADR-0016). A test
+ * whose subject is the declared repositories passes `mavenCentralMirror = false`.
  *
- * A fixture build whose output carries Gradle's line for a request that a server answered with HTTP 429 always fails
- * its test, whether the build failed, was expected to fail or passed, because a rate-limited download proves nothing
- * about what the test asserts. The failure message names the line, and the line is also written to the standard error
- * of the test. The functional-test tasks print that standard error on the console, where
- * `scripts/ci/retry-on-rate-limit.sh` finds the line and reruns the CI step once (ADR-0016). Gradle's default console
- * format for a failed test prints no message, so without that echo the line would reach only the reports.
+ * A fixture build that met an HTTP 429 always fails its test, even when it passed or was expected to fail, because a
+ * rate-limited download proves nothing about what the test asserts. The fixture writes Gradle's line for it to the
+ * failure message and to the standard error of the test, where the retry of the CI step finds it (ADR-0016).
  *
  * @property projectDir the empty directory the fixture build is written to, normally a JUnit temporary directory.
  * @param includeBuildLogic whether the fixture includes the real `build-logic` directory as a build instead of loading
diff --git a/docs/adr/0016-ci-dependency-downloads.md b/docs/adr/0016-ci-dependency-downloads.md
index 78f3abca..0083a231 100644
--- a/docs/adr/0016-ci-dependency-downloads.md
+++ b/docs/adr/0016-ci-dependency-downloads.md
@@ -1,6 +1,6 @@
 ---
 status: "accepted"
-date: "2027-01-01"
+date: "2027-01-02"
 decision-makers: ["repository author (gap G-02-1 decision, 2026-11-25; amendment decisions, 2026-12-17 and 2026-12-24)"]
 ---
 
@@ -16,8 +16,10 @@ build.
 The cause is structural. Pull-request runs of the jobs that `main` does not run yet start with an empty Gradle cache
 (`cache-read-only` keeps a pull request from ever writing the cache), so each downloads the whole plugin and dependency
 classpath from a shared runner IP address, which is what Maven Central rate-limits. Gradle retries a failed download
-internally, but it disables a repository after an HTTP 429 or 5xx and does not move on to the next repository, so the
-declared repository order gives no protection against it; only a 404 moves on.
+internally, but for about three seconds only, which is far shorter than the window of the rate limit. After an HTTP 429
+or 5xx it then disables the repository for the rest of the build ("Repository ... is disabled due to earlier error") and
+does not move on to the next repository, so the declared repository order gives no protection against it; only a 404
+moves on.
 
 The five required Gradle jobs (`build`, `integration-test`, `functional-test`, `compose-smoke`, `doctor`) must fail for
 repository reasons no more often than the shared infrastructure forces them to.
@@ -228,13 +230,16 @@ rebased.
 
 - Good, because Gradle would continue to the next repository after a disabled one.
 - Bad, because the resolved artifacts then depend on which repository happened to answer, which breaks reproducibility.
-  Rejected, and the property is not used anywhere.
+  The Gradle user guide itself names the option insecure (Graph resolution, Repository disabling). Rejected, and the
+  property is not used anywhere.
 
 ### Gradle's internal `org.gradle.internal.network.retry.*` properties
 
 - Good, because they tune the retry inside Gradle.
 - Bad, because they are unsupported internals that Gradle has renamed before, and a retry inside one repository does not
-  solve a rate limit that lasts longer than the retry.
+  solve a rate limit that lasts longer than the retry. In Gradle 9.9.2 `NetworkingIssueVerifier` treats 408 and 429 as
+  transient, and `NetworkOperationBackOffAndRetry` makes three attempts with a back-off that starts at one second and
+  doubles.
 
 ### Writing the cache from pull requests, or the enhanced cache provider
 
@@ -251,9 +256,8 @@ rebased.
 ## More Information
 
 - Gap G-02-1 of phase 02, the failure analysis in `.planning/debug/compose-smoke-ci-failure.md`.
-- `scripts/ci/maven-central-mirror.init.gradle.kts` and `scripts/ci/retry-on-rate-limit.sh` carry the same reasoning in
-  their header comments. Both live under the governed path `scripts/ci/**`, so a pull request that changes one needs the
-  `governance-approved` label (ADR-0003, ADR-0015).
+- `scripts/ci/maven-central-mirror.init.gradle.kts` and `scripts/ci/retry-on-rate-limit.sh` live under the governed path
+  `scripts/ci/**`, so a pull request that changes one needs the `governance-approved` label (ADR-0003, ADR-0015).
 - The amendment of 2026-12-17 (author decision, recorded by quick task 261217-hbb) brought the mirror and the one retry
   to the TestKit fixture builds. The evidence is run 49977514630 (attempt 1 failed 28 tests, the rerun passed) and the
   debug session `.planning/debug/testkit-429-after-dep-update.md`. The growth of the TestKit cache is not part of it
@@ -280,3 +284,6 @@ rebased.
 - Updated on 2027-01-01 (quick task 270101-ofy): no decision changed. The comments of `ci.yml`, `renovate.json5` and
   `build-logic/build.gradle.kts` cite this record and no longer repeat it. Why the `qodana` job has no retry stood only
   in the header of `ci.yml`, and it stands with the residuals now.
+- Updated on 2027-01-02 (quick task 270102-cdi): no decision changed. The headers of the two scripts cite this record
+  and no longer repeat its reasons. How long Gradle retries by itself, and that its user guide names
+  `allowInsecureContinueWhenDisabled` insecure, stood only in the header of the wrapper, and both stand here now.
`````

`````diff ci.diff
diff --git a/.github/workflows/ci.yml b/.github/workflows/ci.yml
index e3360236..99f9d260 100644
--- a/.github/workflows/ci.yml
+++ b/.github/workflows/ci.yml
@@ -58,16 +58,8 @@ jobs:
         uses: ./.github/actions/maven-central-mirror # zizmor: ignore[self-repository]
 
       # Compile, unit and component tests (Testcontainers needs only the runner's Docker), Spotless, detekt,
-      # Dokka and the governance checks. The integration tests run in the parallel `integration-test` job and
-      # the TestKit tests of build-logic in the parallel `functional-test` job (D-20); locally, `check` still
-      # runs both (D-19). Build Scans are never published from CI.
-      # `checkDependencyLicences` is named although `check` already runs it in every module: Gradle fails
-      # with "Task 'checkDependencyLicences' not found" when no module registers it, so a build that lost
-      # the licence gate fails instead of skipping it. The check does not run a second time.
-      # `checkStaleSuppressions` is named for the same reason: no module registering it fails the build with
-      # task-not-found instead of skipping the gate, and it runs once, because `check` already depends on it.
-      # `checkTestFixtures` is named for the same reason, so a build that lost the test-fixtures gate of ADR-0058
-      # fails instead of skipping it, and it runs once.
+      # Dokka and the governance checks. ADR-0010 decides which suites run in the parallel jobs instead (D-20).
+      # Three checks are named although `check` runs them too, so that a build that lost one of them fails (ADR-0058).
       # The aggregated coverage verification (`:koverVerify` and `:checkCoverageTiers`, TEST-08) is excluded: it merges
       # every suite of every module and this job skips the integration suite, so it would measure an incomplete report.
       # It runs in the `integration-test` job, where all suites run.
@@ -88,16 +80,11 @@ jobs:
           retention-days: 7
           if-no-files-found: ignore
 
-  # The integration tests against a real Axon Server, in their own job so that they run in parallel with
-  # `build` (D-20). The image is pinned by tag and digest in gradle/libs.versions.toml and pulled
-  # anonymously, so the job needs no registry login, no token and no .env file. The same job computes the backend
-  # coverage (TEST-08, D-32): the aggregated Kover report needs the binary results of every suite of every module, so it
-  # belongs where all suites run, and Gradle runs the `test` and `componentTest` suites of each module here as well.
+  # The integration tests against a real Axon Server, in a job of their own (ADR-0010), and the backend coverage
+  # (TEST-08, D-32). The aggregated Kover report needs the binary results of every suite of every module, so it belongs
+  # where all suites run, and Gradle runs the `test` and `componentTest` suites of each module here as well.
   # The tasks name the report and the summary first and the two verifications last, so a failed bound still leaves the
-  # table and the HTML report behind. No external coverage service is involved: the table goes to the job summary and
-  # the HTML report is kept as an artifact. The command service's suite re-runs on every job run, because the job
-  # restores a build cache written from main, and a replayed pass of a suite that races a real Axon Server proves
-  # nothing. Every other task stays cacheable (ADR-0059).
+  # table and the HTML report behind. ADR-0059 says why the command service's suite re-runs on every job run.
   integration-test:
     name: Integration tests and coverage
     runs-on: ubuntu-latest
@@ -296,11 +283,8 @@ jobs:
           retention-days: 7
           if-no-files-found: ignore
 
-  # Proves both connection scenarios (D-26, D-46) against the compose stack exactly as a contributor starts it: the
-  # host scenario through the conditional-append integration test against localhost:8124, and the in-network scenario
-  # through the `probe` service on the compose network. No token, no .env file and no secret: an unregistered Axon
-  # Server is enough for a job that lives a few minutes. The test re-runs on every job run, because the running stack is
-  # no task input, so a replay from the restored build cache would skip the host scenario.
+  # Proves the two connection scenarios of ADR-0011 against the compose stack exactly as a contributor starts it.
+  # ADR-0005 says why the stack needs no token here, and ADR-0059 why the test re-runs on every job run.
   compose-smoke:
     name: Compose smoke test
     runs-on: ubuntu-latest
@@ -443,13 +427,8 @@ jobs:
       - name: Diagnose the environment
         run: scripts/ci/retry-on-rate-limit.sh scripts/doctor.sh --ci
 
-  # Advisory only (UPS-04, D-32): when a change moves a pinned version, lists the upstream records of that product
-  # (docs/upstream) with their removal criteria in the job summary and as warnings, so a reviewer can see which
-  # workarounds might now be removable. It never fails on a match, posts no comment and has no write permission or
-  # secret. The base commit reaches the script through the environment, never through the script text; an empty or
-  # all-zero base (workflow_dispatch, a new branch) makes the script skip. When a key changed, the script reads the
-  # records through the Gradle task `exportUpstreamRecords`, so the job sets up Java and Gradle. It never writes the
-  # cache, because a home that holds only what one task resolves must not be the entry that the build jobs restore.
+  # The advisory of ADR-0031 (UPS-04). Its script reads the records through a Gradle task, so the job sets up Java and
+  # Gradle, and ADR-0016 says why the job never writes the cache.
   upstream-records:
     name: Upstream records advisory
     runs-on: ubuntu-latest
@@ -500,10 +479,9 @@ jobs:
       - name: Scan the full history for secrets
         run: gitleaks git --redact --no-banner
 
-  # Runs the IntelliJ IDEA inspections of the committed profile of qodana.yaml over the whole tree; any problem
-  # fails the job. The image is pinned once, in qodana.yaml, and scripts/qodana.sh runs it exactly as a
-  # local run does. The cache holds the container's Gradle home and, like the Gradle cache, is written from main
-  # only; the launcher empties Qodana's own analysis cache before every run, so that one is not saved.
+  # The gate of ADR-0018, which scripts/qodana.sh runs exactly as a local run does. The cache holds the container's
+  # Gradle home and, like the Gradle cache, is written from main only. Qodana's own analysis cache is not saved, because
+  # the launcher empties it before every run.
   qodana:
     name: Qodana
     runs-on: ubuntu-latest
@@ -544,16 +522,9 @@ jobs:
           retention-days: 7
           if-no-files-found: ignore
 
-  # Fails a pull request that brings a version that an advisory covers, before the merge, instead of the Dependabot alert
-  # after it (docs/adr/0057-required-dependency-review-of-pull-requests.md decides the review). It is
-  # a need of `ci-success`, so it is required, and an automerged update cannot bring a vulnerable version either. The
-  # steps carry the conditions and the job does not, because a skipped job fails `ci-success`, as for `functional-test`:
-  # on a push or a dispatch there is nothing to compare and the job ends with `success`. The review compares the
-  # dependency graphs of the base and the head commit. A pull request from a branch of this repository has a snapshot of
-  # the head commit once the Dependency submission workflow has run, so the wait step holds the review back until
-  # GitHub has both snapshots and fails when they do not come (scripts/ci/wait-for-dependency-snapshots.sh says why the
-  # action's own retry is not enough). A fork pull request gets no submission, so waiting would never end: it skips the
-  # wait and is reviewed for what GitHub reads from the tree, the pins of the workflows.
+  # The required review of docs/adr/0057-required-dependency-review-of-pull-requests.md. The steps carry the conditions
+  # and the job does not, because a skipped job fails `ci-success`. A pull request from a fork skips the wait, because
+  # GitHub never gets the snapshot that the wait step waits for.
   dependency-review:
     name: Dependency review
     runs-on: ubuntu-latest
@@ -567,8 +538,7 @@ jobs:
         with:
           persist-credentials: false
 
-      # The wait of up to 30 minutes is at least the timeouts of the two submission jobs. The runner image provides gh
-      # and jq, and the runner sets GITHUB_REPOSITORY.
+      # The runner image provides gh and jq, and the runner sets GITHUB_REPOSITORY.
       - name: Wait for the dependency snapshots of both commits
         if: github.event_name == 'pull_request' && github.event.pull_request.head.repo.full_name == github.repository
         env:
diff --git a/scripts/ci/maven-central-mirror.init.gradle.kts b/scripts/ci/maven-central-mirror.init.gradle.kts
index 9d2e6fb6..01ab5719 100644
--- a/scripts/ci/maven-central-mirror.init.gradle.kts
+++ b/scripts/ci/maven-central-mirror.init.gradle.kts
@@ -3,28 +3,18 @@
 // Spotless takes every comment above the first statement for the licence header and rewrites it, so this explanation
 // sits below that statement's annotation.
 //
-// CI only. Local builds and local fixture builds never apply it, so they read exactly the repositories the settings
-// files declare. Renovate never applies it either: a package rule of renovate.json5 sends Renovate's Maven lookups to
-// the same mirror with the same URL, which a JSON5 file cannot read from this script, so each file names the other. See
-// docs/adr/0016-ci-dependency-downloads.md.
-//
-// It puts Google's Maven Central mirror first in the plugin repositories and the dependency repositories of every build
-// (the root build and the included build-logic build), so a Maven Central rate limit no longer reaches a job as long as
-// the mirror serves the file. Gradle disables a repository after an HTTP 429 or 5xx and does not move on to the next
-// one, so a mirror placed after `mavenCentral()` would not help; a 404 does move on, so a file the mirror lacks (a
-// Plugin Portal marker, for example) is still found in the repositories behind it.
+// CI only. It puts Google's Maven Central mirror first in the plugin repositories and the dependency repositories of
+// every build. docs/adr/0016-ci-dependency-downloads.md decides this order, who applies the script and how far the
+// mirror is trusted. renovate.json5 names the mirror URL too, because a JSON5 file cannot read it from this script, so
+// a new URL goes into both files.
 //
 // It runs in `beforeSettings`, so the mirror exists before the settings script's own blocks run and before any settings
 // plugin is resolved. Repositories the settings scripts declare are appended after it, so their order is kept. The
-// Gradle Plugin Portal is added back behind the mirror because it is Gradle's implicit default and disappears as soon
-// as the plugin repository list is not empty.
+// Gradle Plugin Portal is added back because Gradle drops this implicit default once the plugin repository list is not
+// empty.
 //
 // It never changes or drops a declared repository, reads no environment variable or system property, and touches no
 // project, so it is compatible with isolated projects and the configuration cache.
-//
-// Trust: the mirror is an additional, unverified download source until dependency verification arrives with Phase 6
-// (CICD-05). Integrity rests on HTTPS and on the mirror's operator, the same basis as Maven Central today; the .sha1
-// files Gradle checks come from the same host, so they catch corruption, not tampering.
 gradle.beforeSettings {
     // Gradle still marks the repositories API @Incubating (since 6.8), yet it is the documented way to declare
     // repositories centrally; a Gradle upgrade that changes it fails this build in its Renovate pull request.
diff --git a/scripts/ci/retry-on-rate-limit.sh b/scripts/ci/retry-on-rate-limit.sh
index c7c9cff4..d0befac5 100755
--- a/scripts/ci/retry-on-rate-limit.sh
+++ b/scripts/ci/retry-on-rate-limit.sh
@@ -1,21 +1,10 @@
 #!/usr/bin/env bash
 # SPDX-License-Identifier: MIT
 # Runs a command and, when it fails with Gradle's HTTP 429 message, waits and runs the same command exactly once
-# more. The result of the second run is the result of this script.
+# more. The result of the second run is the result of this script. ADR-0016 says why a CI step needs this although
+# Gradle retries a 429 by itself.
 #
-# Why. Maven Central answers 429 (Too Many Requests) to a runner's egress IP when the window of its consumption
-# limit is exhausted. Gradle 9.9.2 already retries a 429 inside the request (NetworkingIssueVerifier treats 408
-# and 429 as transient and NetworkOperationBackOffAndRetry makes three attempts, with a back-off that starts at
-# one second and doubles, about three seconds in all), which is far shorter than the window. Gradle then disables
-# the repository for the rest of the build ("Repository ... is disabled due to earlier error") and does not
-# continue with the next repository unless that repository sets allowInsecureContinueWhenDisabled, an option
-# the Gradle user guide names insecure (Graph resolution, Repository disabling). So a transient 429 fails the
-# job although nothing in the repository is wrong. A pull-request run of a job that main does not run yet starts
-# with an empty Gradle cache, because the cache is written from main only, and downloads the whole classpath.
-# A delayed rerun of the step is the smallest mechanism that turns that failure into a wait.
-#
-# Gradle prints the same message whichever host answered (Maven Central, the CI mirror that ADR-0016 puts in front
-# of it, or the Gradle Plugin Portal), so neither the match nor the announcement names a host.
+# Gradle prints the same message whichever host answered, so neither the match nor the announcement names a host.
 #
 # What it never does: retry a failure whose output lacks the 429 message, run the command a third time, change
 # a dependency source or an option of Gradle, change the command's environment (its locale included), or evaluate
`````
</texts>

<tasks>

<task type="tracer">
  <name>Task 1: The documents and the planning files cite their owners</name>
  <files>docs/adr/0007-kotlin-ids-tags-and-serialization.md, docs/adr/0008-container-images-with-buildpacks.md, docs/adr/0010-test-levels-as-jvm-test-suites.md, docs/adr/0014-claude-code-skills-and-mcp-servers.md, docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md, docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md, docs/adr/0050-routine-renovate-updates-cost-little-review-and-ci-time.md, docs/build-performance.md, .planning/PROJECT.md, .planning/ROADMAP.md, .claude/skills/spike-findings-axon5-dcb-courses/references/axon-server-runtime.md</files>
  <read_first>
The table above and the patch `docs.diff`.
  </read_first>
  <action>
Work from the root of the lane worktree, and run each git command alone, because the sandbox refuses git in a pipe, a
chain, a loop or with a redirect. `D` in this plan is `/private/tmp/claude-501/s/981678287455/scratchpad/cdi-run`.

1. Run the first verify line, which writes the eight blocks of this plan into `D`.
2. Run `git apply --index` on `docs.diff`. When a patch does not apply, stop and report, and do not retype it.
3. Run `generate-claude-md` as the verify line gives it. `.planning/PROJECT.md` is a source of `.claude/CLAUDE.md`, and
   no changed line of it is in a generated section, so the generated file must not change.
4. Ask the review questions of ADR-0029 (section Confirmation) about the changed files, run the verify commands, and
   commit as `docs: cite the owner of each decision in the documents (quick task 270102-cdi)`.

This holds for all three tasks. When a check asks for a fix in a comment or a text, make it and run the verify commands
again: they allow other words, and they fail only when a cut line is back or a fact is missing at its owner. When a fix
needs more than a comment or a text, stop and report, because it does not belong to this task.
  </action>
  <verify>
    <automated>P=.planning/quick/270102-cdi-every-place-that-the-problem-section-of-/270102-cdi-PLAN.md; D=/private/tmp/claude-501/s/981678287455/scratchpad/cdi-run; mkdir -p "$D"; rc=0; for n in unchanged.py places.py facts.txt docs.diff compose.diff config.diff ci-owners.diff ci.diff; do awk -v n="$n" '/^`````/ { p = ($2 == n); next } p' "$P" > "$D/$n"; test -s "$D/$n" || { echo "empty: $n"; rc=1; }; done; (exit $rc)</automated>
    <fails_when>non-zero exit, with the name of a block that is missing from the plan</fails_when>
    [VALIDATED: exit 0, and the eight files equal the ones that the scratch clone proved; exit 1 with a name that the plan lacks]
    <automated>D=/private/tmp/claude-501/s/981678287455/scratchpad/cdi-run; mise x -- python3 -I "$D/places.py" origin/main "$D/facts.txt" 1 "$D/docs.diff"  # exit status [HEAD=1 EXPECT==0]</automated>
    <fails_when>non-zero exit: a cut line is back, a fact is missing at its owner, or a file is missing</fails_when>
    [VALIDATED: 45 cut lines and 10 facts checked, 0 failed; 48 failed at the base]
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
Each of the eleven files cites its owners, each cut fact stands there, `.claude/CLAUDE.md` is unchanged, and the work is
committed.
  </done>
</task>

<task type="auto">
  <name>Task 2: The configuration files cite their owners</name>
  <files>compose.yaml, qodana.yaml, renovate.json5, governance/governed-paths.txt</files>
  <read_first>
The patches `compose.diff` and `config.diff`.
  </read_first>
  <action>
1. Before any change, record what Renovate reads and proposes today, without a token. Each of the two runs takes less
   than a minute:
   - `D=/private/tmp/claude-501/s/981678287455/scratchpad/cdi-run; env -u GITHUB_TOKEN -u GITHUB_COM_TOKEN -u GH_TOKEN -u RENOVATE_TOKEN LOG_LEVEL=debug LOG_FORMAT=json RENOVATE_BASE_DIR="$D/renovate" RENOVATE_CACHE_DIR="$D/cache" mise x -- renovate --platform=local --dry-run=extract >"$D/before-extract.log" 2>&1`
   - the same command with `--dry-run=lookup` and `"$D/before-lookup.log"`
2. Run `git apply --index` on `compose.diff`.
3. Make the changes of `config.diff` in `qodana.yaml`, `renovate.json5` and `governance/governed-paths.txt` with the
   Edit tool only, because these files are governed. When a prompt is declined, stop and report. Then run
   `git apply -R --check` on `config.diff`, which passes only when the edits equal the patch. It proves the typing, so
   do not repeat it after a later fix.
4. Stage the files by name, because Renovate reads only what git tracks.
5. Look at `docker ps` before you start the compose stack. Axon Server has the fixed host ports 8024 and 8124, so when
   another stack holds them, wait for its end with an upper bound and never stop it. When it does not end, stop and
   report.
6. Ask the review questions of ADR-0029 about the changed files, run the verify commands, and commit as `docs(config):
   cite the owner of each decision in the configuration comments (quick task 270102-cdi)`.

Change comments only, and in `renovate.json5` the four strings that `unchanged.py` names.
  </action>
  <verify>
    <automated>D=/private/tmp/claude-501/s/981678287455/scratchpad/cdi-run; mise x -- python3 -I "$D/unchanged.py" origin/main compose.yaml qodana.yaml renovate.json5 governance/governed-paths.txt  # exit status [HEAD=1 EXPECT==0]</automated>
    <fails_when>non-zero exit: a file means something else than before, a comment that a program reads changed, or a file is missing or unchanged</fails_when>
    [VALIDATED: exit 0; exit 1 for a changed value in each of the four files, for a lost path, for a lost UP-0030 marker, and in renovate.json5 also for a changed description outside the four strings, for one of the four put back and for an added empty list]
    <automated>D=/private/tmp/claude-501/s/981678287455/scratchpad/cdi-run; mise x -- python3 -I "$D/places.py" origin/main "$D/facts.txt" 2 "$D/compose.diff" "$D/config.diff"  # exit status [HEAD=1 EXPECT==0]</automated>
    <fails_when>non-zero exit: a cut line is back, a fact is missing at its owner, or a file is missing</fails_when>
    [VALIDATED: 34 cut lines and 10 facts checked, 0 failed; 34 failed at the base; exit 1 with a cut comment put back in compose.yaml]
    <automated>D=/private/tmp/claude-501/s/981678287455/scratchpad/cdi-run; q='select(.msg == "Extracted dependencies").packageFiles'; env -u GITHUB_TOKEN -u GITHUB_COM_TOKEN -u GH_TOKEN -u RENOVATE_TOKEN LOG_LEVEL=debug LOG_FORMAT=json RENOVATE_BASE_DIR="$D/renovate" RENOVATE_CACHE_DIR="$D/cache" mise x -- renovate --platform=local --dry-run=extract >"$D/after-extract.log" 2>&1 && diff <(jq -eS "$q" "$D/before-extract.log" || echo "nothing before") <(jq -eS "$q" "$D/after-extract.log" || echo "nothing after")  # exit status [HEAD=0 EXPECT==0 GUARD MUTATION: a manager that reads another file gives 1]</automated>
    <fails_when>any output or a non-zero exit: Renovate rejects the configuration, finds other dependencies than before, or a log is missing or empty</fails_when>
    [VALIDATED: no difference, 185 dependencies both times; a difference with a manager that reads another file]
    <automated>D=/private/tmp/claude-501/s/981678287455/scratchpad/cdi-run; q='select(.msg == "packageFiles with updates").config | walk(if type == "object" then del(.currentVersionAgeInDays, .newVersionAgeInDays) else . end)'; env -u GITHUB_TOKEN -u GITHUB_COM_TOKEN -u GH_TOKEN -u RENOVATE_TOKEN LOG_LEVEL=debug LOG_FORMAT=json RENOVATE_BASE_DIR="$D/renovate" RENOVATE_CACHE_DIR="$D/cache" mise x -- renovate --platform=local --dry-run=lookup >"$D/after-lookup.log" 2>&1 && diff <(jq -eS "$q" "$D/before-lookup.log" || echo "nothing before") <(jq -eS "$q" "$D/after-lookup.log" || echo "nothing after")  # exit status [HEAD=0 EXPECT==0 GUARD MUTATION: a cooldown of one day gives 1]</automated>
    <fails_when>any output or a non-zero exit: Renovate proposes other updates, other branches or another hold than before, or a log is missing or empty. The query leaves out the age of a release in days, which grows by itself. When the output shows only a release that was published or passed its cooldown since step 1, run the lookup of step 1 again on a scratch copy of the merge base and compare with that</fails_when>
    [VALIDATED: no difference, 9 proposed updates both times; a difference with a cooldown of one day. Without the filter the comparison failed once by itself, because a release got a day older between the runs]
    <automated>mise x -- ./gradlew checkQodanaConfiguration checkImageReferences checkClaudeGovernanceSettings spotlessCheck --console=plain</automated>
    <fails_when>non-zero exit, or "BUILD SUCCESSFUL" is absent</fails_when>
    Not run while planning: no Gradle build runs then.
    <automated>env -u GH_TOKEN mise x -- scripts/lint.sh renovate cooldown compose typos vale editorconfig link-cycles</automated>
    <fails_when>non-zero exit, or "lint: all selected steps passed" is absent</fails_when>
    [VALIDATED: all seven pass in the scratch clone]
    <automated>mise x -- scripts/governance/test-governed-paths.sh</automated>
    <fails_when>non-zero exit, or the last line does not say "0 failed"</fails_when>
    [VALIDATED: 2 passed, 0 failed]
    <automated>mise x -- scripts/governance/test-check-governed-files.sh</automated>
    <fails_when>non-zero exit, or the last line does not say "0 failed"</fails_when>
    [VALIDATED: 172 passed, 0 failed]
    <automated>export COMPOSE_PROJECT_NAME=courses-cdi POSTGRES_PORT=55432; docker compose up -d --wait; rc=$?; docker compose down -v; (exit $rc)</automated>
    <fails_when>non-zero exit: a service did not become healthy, or a port is taken</fails_when>
    Not run while planning: the stack waits for the executor.
  </verify>
  <done>
The four files mean what they meant before, Renovate finds and proposes the same, each cut fact stands at its owner, and
the work is committed.
  </done>
</task>

<task type="auto">
  <name>Task 3: CI, its scripts and the test fixture cite their owners, and the todo holds what is left</name>
  <files>docs/adr/0016-ci-dependency-downloads.md, build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt, .planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md, .github/workflows/ci.yml, scripts/ci/maven-central-mirror.init.gradle.kts, scripts/ci/retry-on-rate-limit.sh</files>
  <read_first>
The patches `ci-owners.diff` and `ci.diff`.
  </read_first>
  <action>
1. Run `git apply --index` on `ci-owners.diff`, which brings the owner first.
2. Make the changes of `ci.diff` in `.github/workflows/ci.yml`, `scripts/ci/maven-central-mirror.init.gradle.kts` and
   `scripts/ci/retry-on-rate-limit.sh` with the Edit tool only, because these files are governed. When a prompt is
   declined, stop and report. Then run `git apply -R --check` on `ci.diff`, which passes only when the edits equal the
   patch. It proves the typing, so do not repeat it after a later fix. Stage the files by name.
3. When you met another retelling while you worked, add it to the list of the todo and change nothing else for it. The
   todo stays in `pending/`.
4. Ask the review questions of ADR-0029 about the changed files and run the verify commands up to the build, the two
   Gradle commands one after the other. Commit as `docs(ci): cite the owner of each decision in the comments of CI and
   the test fixture (quick task 270102-cdi)`.
5. Run Qodana once, because Kotlin and Gradle files changed, and the two lint commands one after the other beside it,
   all on the committed tree and each into a log in `D`, as section 4 of `verify-before-commit` says. When one of them
   asks for a fix, make it, run the verify commands up to the build again, and only then commit it. Repeat the lint on
   the new commit, and Qodana too when it failed or when the fix changed a Kotlin or Gradle file.
6. Write the SUMMARY with the two tables (the place, its owner, what it says now, where each fact that left it stands,
   and for a place that keeps its text the reason), the corrections and the Verification list that
   `verify-before-commit` asks for. Leave it uncommitted, because the orchestrator commits it. Delete the directory `D`.

Change comments only.
  </action>
  <verify>
    <automated>D=/private/tmp/claude-501/s/981678287455/scratchpad/cdi-run; mise x -- python3 -I "$D/unchanged.py" origin/main compose.yaml qodana.yaml renovate.json5 governance/governed-paths.txt .github/workflows/ci.yml scripts/ci/maven-central-mirror.init.gradle.kts scripts/ci/retry-on-rate-limit.sh build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt  # exit status [HEAD=1 EXPECT==0]</automated>
    <fails_when>non-zero exit: a file means something else than before, a comment that a program reads changed, or a file is missing or unchanged</fails_when>
    [VALIDATED: exit 0; exit 1 for a changed value in each of the eight files and for a changed release after a pinned action. Kotlin is compared by its text without comment lines, so the compiler and the suite below cover the rest]
    <automated>D=/private/tmp/claude-501/s/981678287455/scratchpad/cdi-run; mise x -- python3 -I "$D/places.py" origin/main "$D/facts.txt" all "$D/docs.diff" "$D/compose.diff" "$D/config.diff" "$D/ci-owners.diff" "$D/ci.diff"  # exit status [HEAD=1 EXPECT==0]</automated>
    <fails_when>non-zero exit: a cut line is back, a fact is missing at its owner, or a file is missing</fails_when>
    [VALIDATED: 221 cut lines and 47 facts checked, 0 failed; 227 failed at the base; exit 1 with a fact taken from ADR-0016]
    <automated>git diff --exit-code --merge-base origin/main -- .claude/CLAUDE.md .claude/skills/contribute-to-axoniq .claude/skills/update-dependencies .claude/skills/upstream-contribution .qodana compose docs/adr/0027-axon-held-at-5-4-1-until-5-4-3.md docs/adr/0051-vendored-claude-code-settings-schema.md docs/tooling.md docs/upstream gradle/libs.versions.toml  # exit status [HEAD=0 EXPECT==0 GUARD MUTATION: a line added to any one of them gives 1]</automated>
    <fails_when>non-zero exit, with the diff of a file that had to stay as it is</fails_when>
    [VALIDATED: exit 0 in the scratch clone with every patch applied; exit 1 with a line added to docs/tooling.md]
    <automated>mise x -- scripts/ci/test-retry-on-rate-limit.sh</automated>
    <fails_when>non-zero exit, or the last line does not say "0 failed"</fails_when>
    [VALIDATED: 57 passed, 0 failed]
    <automated>mise x -- scripts/ci/test-wait-for-dependency-snapshots.sh</automated>
    <fails_when>non-zero exit, or the last line does not say "0 failed". It reads the wiring of the dependency-review job in ci.yml</fails_when>
    [VALIDATED: 167 passed, 0 failed]
    <automated>env -u GH_TOKEN mise x -- scripts/lint.sh actionlint zizmor shellcheck typos vale editorconfig link-anchors link-cycles</automated>
    <fails_when>non-zero exit, or "lint: all selected steps passed" is absent</fails_when>
    [VALIDATED: all eight pass in the scratch clone]
    <automated>mise x -- ./gradlew :build-logic:check --console=plain</automated>
    <fails_when>non-zero exit, or "BUILD SUCCESSFUL" is absent</fails_when>
    Not run while planning: no Gradle build runs then. It runs the TestKit suite with the mirror script.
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
The workflow, the two scripts and the Kotlin file mean what they meant before, each cut fact stands at its owner, the
todo is pending with only what is left, the build, Qodana and the whole lint pass on the commit, and the SUMMARY holds
the table.
  </done>
</task>

</tasks>

<after_the_merge>
For the orchestrator:

- Add the row of this task to `.planning/STATE.md`.
- The author sets the label `governance-approved` on the pull request, because six changed files are governed.
</after_the_merge>

<threat_model>
## Trust Boundaries

| Boundary | Description |
| --- | --- |
| Comments into the programs that read them | Renovate, zizmor, shellcheck, `checkUpstreamRecords` and GitHub Actions read files whose comments change |
| The repository into the hosted services | Renovate and CI act on `renovate.json5` and on the workflow after the merge |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
| --- | --- | --- | --- | --- | --- |
| T-cdi-01 | Tampering | A setting of a governed file changes together with its comments, such as the cooldown, a permission of a job or a governed path | high | mitigate | `unchanged.py` compares the parsed files with the base, the dry runs compare what Renovate does with them, and the author's label covers the six governed files |
| T-cdi-02 | Elevation of Privilege | A comment that switches a check off or names a pinned release gets lost or is added | medium | mitigate | `unchanged.py` compares the markers, directives, releases and SPDX lines too, and zizmor, actionlint and `checkUpstreamRecords` run |
| T-cdi-03 | Repudiation | The reason of a security rule, such as how far the mirror is trusted, goes with its copy | medium | mitigate | `places.py` checks the fact at its owner |
| T-cdi-04 | Information disclosure | Private data in a new text, or a token in a log of Renovate | low | mitigate | The new texts name files, records and decisions only. The dry runs get no token, and their logs go with the scratch directory |
| T-cdi-SC | Tampering | npm/pip/cargo installs | high | mitigate | Nothing is installed and no version changes |

ASVS level 1, block on high. No high threat is open.
</threat_model>

<verification>
- Every verify command of the three tasks passes on the final commit. The dry runs need the logs of Task 2, which go
  with the scratch directory, so a later reader repeats them with a copy of the merge base.
- `git diff --name-status --merge-base origin/main` lists the 21 files of `files_modified` with `M`, the files of this
  directory once the orchestrator has committed them, and nothing else.
- Qodana reports zero problems on the last commit that changes code.
</verification>

<success_criteria>
- Whoever changes one of these decisions changes one text.
- Whoever reads a setting learns at its line what it does and where its reason stands.
- No setting, step, script or task behaves differently.
- The todo is pending, and nothing in it is done.
</success_criteria>

<output>
Create `.planning/quick/270102-cdi-every-place-that-the-problem-section-of-/270102-cdi-SUMMARY.md` when done, and leave
it uncommitted.
</output>

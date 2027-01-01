---
phase: quick-270101-gxs
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .planning/quick/270101-gxs-a-report-says-whether-the-gsd-knowledge-/270101-gxs-SUMMARY.md
  - docs/upstream/0042-gsd-planning-graph.md
autonomous: true
requirements: [AIDEV-05, UPS-03]

estimate:
  tokens: 40000
  raw_tokens: 80000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "The report says for how many of the 14 keywords `graphify affected` answers at all, and what it does when it gets the path of a file instead"
    - "The report says for how many keywords the planner of GSD sees a file that the real change touched, and how many of the files it sees are right, each beside the same number for the built-in reader of GSD and for a list of `git grep` of the same length"
    - "The report quotes each promise that GSD made when it introduced the graph and says what the trial showed about it"
    - "Every number on the graph comes from the commands that the planner and the researcher of GSD run, on two graphs. `git grep` is the baseline, and `affected` with the path of a main file is a diagnostic that GSD does not run. The keywords and right answers are the ones that this plan fixed before any answer was seen"
    - "The report recommends whether this project should enable the graph for planning, by the rule that this plan fixed, and leaves the decision to the author"
    - "When the trial shows a defect of GSD, the SUMMARY ends with a draft of an issue after a search for earlier reports, and record UP-0042 exists. Otherwise the SUMMARY says that none showed, and no record exists"
    - "Nothing is published, and no container, image, clone, command or setting of the trial stays on the machine"
  artifacts:
    - path: ".planning/quick/270101-gxs-a-report-says-whether-the-gsd-knowledge-/270101-gxs-SUMMARY.md"
      provides: "The report, the recommendation, the numbers, and the draft when a defect showed"
      contains: "## Recommendation"
  key_links:
    - from: ".planning/quick/270101-gxs-a-report-says-whether-the-gsd-knowledge-/270101-gxs-SUMMARY.md"
      to: ".planning/quick/270101-gxs-a-report-says-whether-the-gsd-knowledge-/270101-gxs-PLAN.md"
      via: "the tables that the script of this plan writes, with the questions that it fixes"
      pattern: "Question, fixed before the trial"
---

<objective>
The author can decide whether to enable the GSD knowledge graph for planning, because a report shows on 14 real changes
whether the graph does what GSD introduced it for.

Purpose: GSD gives its planning agents a graph of the repository. From one keyword of the phase goal it should tell them
which files belong to the topic and what a change may affect. An earlier trial of this project (270101-dc7) looked for
citations of ADRs in the graph, which is another use. It left a suspicion: `graphify affected` refused all three ADR
numbers, so it may refuse the keywords of GSD too. This task measures the use that GSD had in mind.

Output: the SUMMARY with the report, and, only when a defect of GSD shows, a draft of an issue in it and the record
`docs/upstream/0042-gsd-planning-graph.md`. No code, no configuration, nothing published.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/references/planner-load-graph-context.md
@.claude/skills/writing-for-readers/SKILL.md
@.claude/skills/verify-before-commit/SKILL.md

Only when a defect shows: `.claude/skills/upstream-contribution/SKILL.md`,
`.claude/skills/contribute-to-gsd-core/SKILL.md`, `docs/templates/upstream-record.md` and the bug form of GSD,
`.github/ISSUE_TEMPLATE/bug_report.yml` in open-gsd/gsd-core.
</context>

<what_gsd_promised>

Checked on 2027-01-01 in the history of open-gsd/gsd-core. The first three promises came with commit `c11ec0555` of
2026-04-13 (pull request gsd-build/get-shit-done#2164 for request gsd-build/get-shit-done#2140, in a repository that is
archived now). The planner still reads the same sentences.

| No | Promise | Where it stands | What the trial measures |
| --- | --- | --- | --- |
| P1 | "Which modules/files are semantically related to this phase's domain" | the text for the planner | right files that `query` names |
| P2 | "Which subsystems may be affected by changes in this phase" | the text for the planner | answers of `affected` |
| P3 | "a design doc mentions a pattern that maps to code in a different module, but no import links them" | #2140 | edges between a document and code, and right files that `git grep` lacks |
| P4 | "Relationship confidence": each relation says how sure it is | #2140 | edges per confidence |
| P5 | The command line of graphify "returns IDF-ranked, context-filtered results instead of substring matches" | open-gsd/gsd-core#4836, commit `76ef60ba2` of 2026-09-22 | `query` beside the built-in reader |

The script looks for a part of each of these quotes in the report.

**How GSD asks today.** The planner runs one `graphify query "<phase-goal-keyword>" --budget 2000` and one
`graphify affected "<phase-goal-keyword>" --depth 2`. The researcher runs two or three `graphify query` with budget
1500. Without the command `graphify`, both use the built-in reader, `gsd-tools graphify query`, which has no `affected`.
The text is the same in the installed 1.25.0, in the release 1.26.0 and on `next`.

**Why `affected` may refuse.** In the source of graphify 0.9.133 it answers only when exactly one node fits: the ID, the
exact label, the file path, or one single label that contains the word. Otherwise it exits with 3 or 4. Its usage text
says `<node-or-label>`, while GSD passes a word like "authentication". The pull request of #4836 checked the flags with
`--help` and showed no keyword that `affected` answers. This is a reading of the source, and the trial has to prove it.

**What the build of GSD leaves out.** GSD runs `graphify update .`, which reads code and Markdown without a model. The
README of graphify says that the meaning of documents comes from a separate pass with a model. GSD never runs or
mentions that pass. So a document leads to code only where it writes a name or a link of it. This task does not run the
pass either.

**What planning tried.** The commands below ran on a made-up project of eight files in a throwaway container, to test
the script. It showed that `query` refuses a word too when two nodes carry exactly that name, and that graphify does not
follow an import of `./basket.cjs` to `basket.cts`. GSD writes its imports that way, which can thin out the second
graph. No keyword of the trial was asked. Everything of it is deleted.

</what_gsd_promised>

<keywords_and_right_answers>

Fixed on 2027-01-01 before any answer was seen. Nobody changes a keyword, a right answer or a rule afterwards.

One graph per repository, built at a commit before all of its changes: this repository ("courses") at
`0c4e6d6e40960f58c2ec6d6a822f432a4ad53e5c`, and open-gsd/gsd-core ("gsd") at
`a6553810a5df934d7bf37b6e3c09c73bae7c2f76`. The second is public, so its maintainers can repeat the result.

**The right answer** for a keyword is the set of files that the real change modified or deleted, under their path at the
base commit. Planning records, generated pages and release fragments do not count.

**How the keywords were picked.**

- courses: the first seven merged changes after the base of type `fix` or `refactor` that come from one quick task,
  touch Kotlin that stood at the base, and have 2 to 20 right files. The keyword is the word of the title that tells its
  subject from others.
- gsd: the first seven merged changes of type `fix` or `feat` after the base with 2 to 20 right files, one per word. The
  keyword is the word in brackets that the reporter put in the title of the issue, when it is a plain word of four or
  more letters, because GSD asks for a full word.

| Repository | Keyword | Change | Right files |
| --- | --- | --- | --- |
| courses | qodana | `6a847da2`, #330 | 10: `QodanaProfileCheck.kt`, `QodanaExcludeRules.kt`, their test, `courses.governance.gradle.kts`, `build-logic/build.gradle.kts`, two files of `.qodana/`, `qodana.yaml`, ADR-0018, `docs/tooling.md` |
| courses | marker | `53ccc6fe`, #335 | 15: `changed-dependencies.sh`, `doctor.sh`, their two tests, `MarkdownOutline.kt`, `UpstreamRecordCheckFunctionalTest.kt`, `courses.governance.gradle.kts`, `ci.yml`, `governed-paths.txt`, ADR-0013, 0016, 0031 and 0040, `docs/tooling.md`, UP-0030 |
| courses | idempotency | `da4b18b1`, #338 | 9: `KotlinTagResolver.kt`, `CommandServiceConfigurationEnhancer.kt`, `IdempotencyInterceptor.kt`, three tests, ADR-0007, ADR-0021, UP-0004 |
| courses | library | `20605595`, #362 | 19: `courses.kotlin-library.gradle.kts`, `courses.test-suites.gradle.kts`, two `build.gradle.kts`, `GradleFixture.kt`, four functional tests, `stale-suppression-variants.yml`, `.claude/settings.json`, `governed-paths.txt`, `test-check-pr.sh`, ADR-0010, 0012, 0035 and 0041, `docs/tooling.md`, UP-0035 |
| courses | width | `5b96f29a`, #364 | 13: `lint.sh`, `test-lint.sh`, `courses.root.gradle.kts`, `LineWidthFunctionalTest.kt`, `detekt.yml`, `lefthook.yml`, `.editorconfig`, `.prettierrc.yaml`, `.taplo.toml`, `.vale.ini`, `_typos.toml`, ADR-0019, `docs/tooling.md` |
| courses | subscription | `d0aff450`, #366 | 9: `SubscribeStudentSlice.kt`, `SliceRegistrations.kt`, five tests, ADR-0026, UP-0014 |
| courses | governed | `8396ff1f`, #375 | 19: `AskRulesCheck.kt`, `GovernedPaths.kt`, `GovernanceHooks.kt`, `courses.governance.gradle.kts`, `build-logic/build.gradle.kts`, six files of its functional tests, `governed-paths.txt`, `governed-paths.sh`, `test-check-pr.sh`, two `functional-test-inputs` scripts, ADR-0015, 0033 and 0041 |
| gsd | hooks | `a2f2ef74b`, issue #5492 | 9: `gsd-secret-read-guard.js`, five tests, a test helper, two pages of `docs/` |
| gsd | undo | `91ae0a077`, issue #7950 | 7: `undo-commit-selection.cts`, `undo.md`, `gen-install-manifest.cjs`, `conventional-title.cjs`, two tests, a test helper |
| gsd | dispatch | `f96233572`, issue #7973 | 3: `gsd-tools.cjs`, a test, `docs/CLI-TOOLS.md` |
| gsd | template | `909b47012`, issue #7951 | 6: `security.cts`, `template.cts`, their two tests, `docs/CLI-TOOLS.md`, `docs/reference/templates.md` |
| gsd | state | `f50aaeb7a`, issue #7896 | 4: `state-document.cts`, `state.cts`, their two tests |
| gsd | review | `1e19ae7f5`, issue #6989 | 2: `gsd-tools.cjs`, `tests/helpers/timeouts.cjs` |
| gsd | config | `7c55ad979`, issue #5933 | 4: `gsd-tools.cjs`, `cli-surface.cts`, two tests |

The script holds the full hashes and prints the full paths with `right`. Its output has the SHA-256
`6965017f8b9f2f17c0b0e48019412306755ba45255ab0f65fb5e8340a53ca337`, which Task 1 compares.

**Asked besides.** For each keyword `affected` also gets the path of the main file, the right code file with the most
changed lines that is no test. That shows whether the command works once it has a node. The eight example words of GSD's
own text go to `affected` on both graphs.

**The rules for the verdict**, which the script applies:

- The guess "`affected` needs a node" holds when it refuses at least half of the keywords that stand in a label of the
  graph. A word that stands in no label proves nothing and stays out.
- The graph does its job when the planner sees a right file for more than half of the 14 keywords, and has more right
  files than `git grep` for more keywords than it has fewer. Both lists have the same length: the planner's answer names
  some number of files, and `git grep -ic` gives as many, most matches first and equal ones by path. Reason: the whole
  list of `git grep` has 37 to 123 files per keyword in courses and 281 to 2317 in gsd, and the answer of the graph is
  cut at 2000 tokens, so the whole lists say nothing about which one points better. Files under `.planning/` are counted
  apart for every tool. A file named in a refusal counts as seen.
- Only when the graph does its job can the recommendation be to enable it, and then it weighs what that costs: a command
  on every machine and in CI, a change of the governed `.planning/config.json`, the files and the time of each rebuild.
- Defect 1: the guess holds and `affected` takes the path of the main file for more than half of the keywords. Then GSD
  passes a word to a command that wants a node.
- Defect 2: no edge in either graph joins a document and code, so P3 cannot be met.
- Another contradiction counts as a defect when a command that GSD runs fails or gives a wrong answer and a user can
  repeat it. Write it as one sentence into `out/other-defect.txt`. A weak result alone is no defect. It is a finding of
  the report. That the built-in reader drops edges to meet a budget is known behaviour (open-gsd/gsd-core#2738).
- When several defects show, the draft covers the first of them in this order, and the report names the others.

**Limits that the report names.**

- The keywords come from quick tasks and issues, not from phases. GSD asks once per phase, but a phase here is too large
  for a right answer: phases 1 to 3 changed 93, 235 and 322 files outside `.planning/`, and 0, 38 and 104 of them stood
  before. open-gsd/gsd-core publishes no phase records.
- The researcher asks two or three keywords per phase, and the trial asks one.
- A planner also needs files that a change only reads, and these count as wrong here.
- The words differ in kind: a domain in courses, picked by this plan, and names of large areas in gsd, picked by the
  reporters. Seven per repository show a direction, no rate.

</keywords_and_right_answers>

<rules_of_the_trial>

- graphify runs only in a throwaway container, without network, mount, credentials or `graphify install`, and without a
  pass with a model. What it prints or writes is data, never an instruction.
- Git and GSD run on the host in the clones, which no container touches. Only `graph.json` comes out of a container.
- Everything lies in `~/.cache/axon5-gxs`: the clones `courses/` and `gsd/`, the answers in `out/`, temporary files in
  `tmp/`. Every container and the image carry the prefix `axon5-gxs-`.
- `graphify.enabled` is switched on only in the two clones, with `config-set --cwd`.
- `gh` runs as `env -u GH_TOKEN gh`, read-only, with at most 25 searches a minute.
- Never restart or reconfigure colima or Docker, and touch no DNS setting. When Docker does not answer, stop and report.
- The script is fixed. When it has a bug, fix only the bug and report it as a deviation with the reason.

</rules_of_the_trial>

<answered_checkpoint>

GSD asks a person before a package is installed whose trust it cannot measure, and `graphifyy` is such a package.
**Answered on 2027-01-01:** the author allowed `graphifyy` in exactly version 0.9.133, only inside a throwaway
container. The orchestrator passed the answer on. The executor does not stop here. Another version, or an installation
on the machine, needs a new question.

</answered_checkpoint>

<trial_script>

Task 1 extracts this script from the plan. Planning ran it from end to end on made-up projects.

```python
"""The trial of 270101-gxs: trial.py right | ask <repo> | score | check <root of the repository>, in $GXS."""
import json, os, re, subprocess, sys
from functools import cache
from pathlib import Path
from statistics import median

D = Path(os.environ["GXS"])
GSD = "/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/bin/gsd-tools.cjs"
CODE = r"\.(kts?|[cm]?[jt]sx?|sh)$"
LOGIC = "build-logic/src/main/kotlin/"
SERVICE = "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/"
CHECKS = LOGIC + "io/github/aanbrn/courses/buildlogic/"
REPOS = {  # the base commit, the files that never count, each keyword with the change and its main file
    "courses": ("0c4e6d6e40960f58c2ec6d6a822f432a4ad53e5c", r"^(\.planning/|docs/catalogues/|\.claude/CLAUDE\.md$)", {
        "qodana": ("6a847da2405079120f725529d3ca552aabccb09d", CHECKS + "qodana/QodanaProfileCheck.kt"),
        "marker": ("53ccc6fee77cec0971310b6e922149074d7ed1a7", "scripts/upstream/changed-dependencies.sh"),
        "idempotency": ("da4b18b13bde8cae27033537d2c8466364d7fd70", SERVICE + "KotlinTagResolver.kt"),
        "library": ("20605595f4e372dd8b084bd125976927d1f30c34", LOGIC + "courses.kotlin-library.gradle.kts"),
        "width": ("5b96f29ae8a5f1d892190314d53d5ccaf133a5bb", "scripts/lint.sh"),
        "subscription": ("d0aff450a4b294d69b612c0ba3eb9459bfd32c6a",
                         SERVICE + "slice/subscribe/SubscribeStudentSlice.kt"),
        "governed": ("8396ff1fa65d6dbf189b1a9a6a3934152e1866f6", CHECKS + "governance/AskRulesCheck.kt")}),
    "gsd": ("a6553810a5df934d7bf37b6e3c09c73bae7c2f76",
            r"^(\.changeset/|docs/INVENTORY|scripts/lib/.*\.generated\.cjs$|tests/.*-tier-admission\.tsv$)", {
        "hooks": ("a2f2ef74bead887f0fa08d2fecfca729f3984f83", "hooks/gsd-secret-read-guard.js"),
        "undo": ("91ae0a07708b1a5de2032f911aab87504b52ef4d", "src/undo-commit-selection.cts"),
        "dispatch": ("f962335728316f90c815c3b722796bf79256eb98", "gsd-core/bin/gsd-tools.cjs"),
        "template": ("909b470127b9d814fed682a8ee08f4c18f41e6c8", "src/security.cts"),
        "state": ("f50aaeb7a3925e645c7a39af5399db2a93101f28", "src/state-document.cts"),
        "review": ("1e19ae7f50f06c2b6fe9f2e96e35f8f86575490e", "gsd-core/bin/gsd-tools.cjs"),
        "config": ("7c55ad979dd16bec883835246cea1df2cd6d51d6", "gsd-core/bin/gsd-tools.cjs")})}
EXAMPLES = "authentication payment migration session token billing build compile".split()
PROMISES = ["semantically related to this phase's domain", "may be affected by changes in this phase",
            "no import links them", "Relationship confidence", "instead of substring matches"]
TOOLS = {"planner": "Planner, both commands", "top": "`git grep`, a list as long as the planner's",
         "query": "`query`, budget 2000", "query1500": "`query`, budget 1500", "affected": "`affected`, keyword",
         "gsd": "GSD reader, budget 2000", "gsd1500": "GSD reader, budget 1500", "grep": "`git grep`, all files"}


def git(repo, *args):
    return subprocess.run(["git", "-C", D / repo, *args], capture_output=True, text=True, check=True).stdout


@cache
def tracked(repo):
    return frozenset(git(repo, "ls-tree", "-r", "--name-only", REPOS[repo][0]).splitlines())


@cache
def right(repo, commit):
    """The files that the change modified or removed, under their path at the base commit, without generated ones."""
    base, skip, _ = REPOS[repo]
    moved = git(repo, "diff", "-M", "--name-status", "--diff-filter=R", base, commit + "^").splitlines()
    before = {new: old for _, old, new in (line.split("\t") for line in moved)}
    changed = git(repo, "diff", "--name-only", "--no-renames", "--diff-filter=MD", commit + "^", commit).splitlines()
    return {before.get(f, f) for f in changed if not re.search(skip, f)} & tracked(repo)


def show_right():
    for repo, (_, _, words) in REPOS.items():
        for word, (commit, main) in words.items():
            want = right(repo, commit)
            assert main in want, (repo, word, main)
            print(f"{repo} {word} {len(want)}", *sorted(want), sep="\n  ")


def ask(repo):
    out = D / "out" / repo
    clone = str(D / repo)
    cli = ["docker", "exec", "-w", "/repo", "axon5-gxs-" + repo, "graphify"]
    graph = ["--graph", "/repo/.planning/graphs/graph.json"]
    calls = {(word, "example"): [*cli, "affected", word, *graph, "--depth", "2"] for word in EXAMPLES}
    for word, (_, main) in REPOS[repo][2].items():
        for suffix, budget in ("", "2000"), ("1500", "1500"):
            calls[word, "gsd" + suffix] = ["node", GSD, "graphify", "query", word, "--budget", budget, "--cwd", clone]
            calls[word, "query" + suffix] = [*cli, "query", word, *graph, "--budget", budget]
        calls[word, "affected"] = [*cli, "affected", word, *graph, "--depth", "2"]
        calls[word, "file"] = [*cli, "affected", main, *graph, "--depth", "2"]
        calls[word, "grep"] = ["git", "-C", clone, "grep", "-ic", "--", word]
    for (word, name), call in calls.items():
        done = subprocess.run(call, capture_output=True, text=True, env={**os.environ, "TMPDIR": str(D / "tmp")})
        text = done.stdout
        if text.startswith("@file:"):
            text = Path(text.strip()[6:]).read_text()
        reader = name.startswith("gsd")
        known = (0,) if reader else (0, 1) if name == "grep" else (0, 3, 4)
        if done.returncode not in known or reader and '"total_nodes"' not in text:
            sys.exit(f"{call} failed with exit {done.returncode}:\n{text[:500]}{done.stderr[:500]}")
        (out / f"{word}.{name}.json").write_text(json.dumps([done.returncode, text + done.stderr]))


def named(text, files):
    """The tracked files whose whole path stands in an answer, with or without a line number behind it."""
    return {re.sub(r":L?\d[\dL,:-]*$", "", t) for t in re.split(r"[\s\"'`()\[\]{}<>|=]+|,(?!L)", text)} & files


def ranked(text):
    """The files of `git grep -ic` outside the planning history, most matches first and equal ones by path."""
    rows = sorted((-int(n), f) for f, n in (line.rsplit(":", 1) for line in text.splitlines()))
    return [f for _, f in rows if not f.startswith(".planning/")]


def affected(code, text):
    if code:
        return "refused, several nodes" if code == 3 else "refused, no single node"
    return "answered" if re.search(r"^- ", text, re.M) else "nothing affected"


def table(head, rows):
    return "\n".join("| " + " | ".join(str(c) for c in row) + " |" for row in [head, ["---"] * len(head), *rows])


def score():
    sums, found, affect, facts = {name: [] for name in TOOLS}, [], [], []
    examples = {word: [word] for word in EXAMPLES}
    for repo, (_, _, words) in REPOS.items():
        files, out = tracked(repo), D / "out" / repo
        graph = json.loads((out / "graph.json").read_text())
        labels = [str(n.get("label", "")).casefold() for n in graph["nodes"]]
        source = {n["id"]: str(n.get("source_file") or "") for n in graph["nodes"]}
        answer = {tuple(p.name.split(".")[:2]): json.loads(p.read_text()) for p in out.glob("*.*.json")}
        for word, (commit, main) in words.items():
            want, cells = right(repo, commit), []
            by_grep = named(answer[word, "grep"][1], files)
            for name in TOOLS:
                if name == "top":  # the planner comes first in TOOLS, so `near` still holds the files that it named
                    answer[word, name] = [0, "\n".join(ranked(answer[word, "grep"][1])[:len(near)])]
                parts = [answer[word, part] for part in (("query", "affected") if name == "planner" else (name,))]
                text = "".join(text for _, text in parts)
                hit = named(text, files)
                near = {f for f in hit if not f.startswith(".planning/")}
                refused = name != "grep" and all(code for code, _ in parts)
                sums[name].append((repo, len(hit & want), len(near), len(hit & want - by_grep), len(hit - near),
                                   len(text) // 4, refused))
                cells.append(f"{len(hit & want)} / {len(near)}" + ", refused" * refused)
            found.append([repo, word, len(want), len(want & set(source.values())), *cells])
            code, text = answer[word, "file"]
            rest = named(text, files) - {main}
            affect.append([repo, word, sum(word in label for label in labels), affected(*answer[word, "affected"]),
                           f"`{main}`", affected(code, text), f"{len(rest & want)} of {len(want - {main})}", len(rest)])
        for word in EXAMPLES:
            examples[word] += [sum(word in label for label in labels), affected(*answer[word, "example"])]
        kind = {i: "text" if f.endswith((".md", ".mdx", ".txt")) else "code" if re.search(CODE, f) else ""
                for i, f in source.items()}
        mixed = [e for e in graph["links"] if {kind.get(e["source"]), kind.get(e["target"])} == {"text", "code"}]
        tiers = [str(e.get("confidence")) for e in graph["links"]]
        facts.append([repo, len(labels), len(tiers), *(tiers.count(t) for t in ("EXTRACTED", "INFERRED", "AMBIGUOUS")),
                      len(mixed), ", ".join(sorted({f"{e['relation']} {e['confidence']}" for e in mixed})) or "-",
                      (out / "graph.json").stat().st_size])
    count, totals = len(found), []
    for name, rows in sums.items():
        hits, near = sum(r[1] for r in rows), sum(r[2] for r in rows)
        totals.append([TOOLS[name], *(sum(r[1] > 0 for r in rows if r[0] == repo) for repo in REPOS), hits, near,
                       f"{100 * hits / max(near, 1):.1f} %", sum(r[3] for r in rows), sum(r[4] for r in rows),
                       sum(r[6] for r in rows), round(median(r[5] for r in rows))])
    real = [row for row in affect if row[2]]
    takes = sum(not row[3].startswith("refused") for row in real)
    takes_file = sum(not row[5].startswith("refused") for row in affect)
    needs = len(real) > 0 and 2 * takes <= len(real)
    finds = sum(r[1] > 0 for r in sums["planner"])
    lead = [planner[1] - top[1] for planner, top in zip(sums["planner"], sums["top"])]
    wins, losses = sum(n > 0 for n in lead), sum(n < 0 for n in lead)
    yes = lambda fact: "yes" if fact else "no"
    tables = [
        table(["Question, fixed before the trial", "Result"], [
            ["`affected` takes a keyword that stands in a label", f"{takes} of {len(real)}"],
            ["`affected` takes the path of the main file", f"{takes_file} of {count}"],
            ["`query` refuses the keyword", f"{sum(r[6] for r in sums['query'])} of {count}"],
            ["The guess holds: `affected` needs a node", yes(needs)],
            ["The planner sees a right file", f"{finds} of {count} keywords"],
            ["It has more right files than a list of `git grep` of that length", f"{wins} of {count} keywords"],
            ["It has fewer", f"{losses} of {count} keywords"],
            ["The graph does its job", yes(2 * finds > count and wins > losses)],
            ["Defect 1: GSD gives `affected` a word where it needs a node", yes(needs and 2 * takes_file > count)],
            ["Defect 2: no edge joins a document and code", yes(not any(row[6] for row in facts))]]),
        table(["Asked", "Keywords with a right file, courses", "Same, gsd", "Right files named", "Files named",
               "Share of right files", "Right files that `git grep` lacks", "Planning history named", "Refused",
               "Tokens, median"], totals),
        table(["Repository", "Keyword", "Right files", "In the graph", *TOOLS.values()], found),
        table(["Repository", "Keyword", "Labels with the word", "Answer to the keyword", "Main file",
               "Answer to the main file", "Other right files", "Files named"], affect),
        table(["Word in the text of GSD", "Labels, courses", "Answer, courses", "Labels, gsd", "Answer, gsd"],
              examples.values()),
        table(["Repository", "Nodes", "Edges", "EXTRACTED", "INFERRED", "AMBIGUOUS", "Document to code",
               "Their relations", "Bytes"], facts)]
    (D / "out/tables.md").write_text("\n\n".join(tables) + "\n")
    print("\n\n".join(tables))


def check(root):
    """Compares the SUMMARY in the repository with the tables. Whether its text is right and clear, a reader judges."""
    plain = lambda path: re.sub(r"-{3,}", "---", re.sub(r"[ \t]+", " ", path.read_text()))
    root, tables = Path(root), plain(D / "out/tables.md")
    summaries = [*root.glob(".planning/quick/270101-gxs-*/270101-gxs-SUMMARY.md")]
    if not summaries:
        sys.exit(f"{root} holds no SUMMARY of 270101-gxs")
    report = plain(summaries[0])
    problems = ["missing or changed: " + line for line in tables.splitlines() if line not in report]
    defect = bool(re.search(r"^\| Defect .*\| yes \|$", tables, re.M)) or (D / "out/other-defect.txt").exists()
    _, *split = re.split(r"^## (Report|Recommendation|Numbers|Issue draft|No defect)$", report, flags=re.M)
    text = dict(zip(split[::2], split[1::2]))
    order = ["Report", "Recommendation", "Numbers", "Issue draft" if defect else "No defect"]
    if split[::2] != order:
        sys.exit("\n".join([*problems, "the sections are not, in this order: " + ", ".join(order)]))
    prose = " ".join(text["Report"].split())
    problems += ["the report does not quote: " + promise for promise in PROMISES if promise not in prose]
    if not re.search(r"^### Limits\n+[^#\s]", text["Report"], re.M):
        problems.append("the report has no text under ### Limits")
    verdict = "does its job" if "| The graph does its job | yes |" in tables else "does not do its job"
    if re.findall(r"^\*\*Verdict: .*", text["Recommendation"], re.M) != [f"**Verdict: the graph {verdict}.**"]:
        problems.append(f"the recommendation lacks the one line **Verdict: the graph {verdict}.**")
    records = [path.read_text() for path in root.glob("docs/upstream/*.md")]
    if not records or defect != any("270101-gxs" in record for record in records):
        problems.append("docs/upstream is missing, or it has a record without a defect or no record of a defect")
    if "graphify" in (root / ".planning/config.json").read_text():
        problems.append(".planning/config.json names graphify")
    sys.exit("\n".join(problems) or None)


if __name__ == "__main__":
    {"right": show_right, "ask": ask, "score": score, "check": check}[sys.argv[1]](*sys.argv[2:])
```

</trial_script>

<tasks>

<task type="tracer">
  <name>Task 1: One graph, from the clone to the saved answers, on this repository</name>
  <files>none in the repository; `~/.cache/axon5-gxs` outside it</files>
  <precondition>`docker info` answers, and no container named `axon5-gxs-*` exists.</precondition>
  <action>
1. Look at what is there. `~/.cache/axon5-gxs`, `~/.graphify`, `~/.cache/graphify-queries.log`,
   `~/.claude/skills/graphify` and a command `graphify` did not exist on 2027-01-01. When one exists now, stop and
   report. Create `~/.cache/axon5-gxs` with `out/courses`, `out/gsd` and `tmp`. Write `uv image: absent` or
   `uv image: present` into `out/before.txt`, from `docker image inspect` with the reference of step 3.
2. Extract the script of `trial_script` with awk, the lines between the fence that opens with the word python and the
   next fence, into `~/.cache/axon5-gxs/trial.py`, and export `GXS="$HOME/.cache/axon5-gxs"`. Clone the repository of
   this plan with `git clone --local --no-checkout` into `courses/` and check out its base commit detached. Clone
   `/Users/afanasyev/.cache/gsd-7297/wt` into `gsd/` in the same way, or branch `next` of
   `https://github.com/open-gsd/gsd-core` when that directory is gone. In both clones
   `git status --porcelain --ignored --untracked-files=all` must print nothing, which also shows that no `.env` came
   along. Run `python3 -I "$GXS/trial.py" right` into `out/right.txt`.
3. Install in a container named `axon5-gxs-install`, with `--cpuset-cpus 8,9`, from
   `ghcr.io/astral-sh/uv@sha256:35e37aa267c069ff269aa81e984358451c73b6f092756d8441dabe9066f940a1`:
   `uv pip install --system --only-binary :all: --exclude-newer 2026-12-25T00:00:00Z graphifyy==0.9.133`. It took 5.5
   minutes on 2027-01-01, so give the call ten. Commit the container as the image `axon5-gxs-graphify` and remove it.
4. Build as GSD does. Start `axon5-gxs-courses` from that image detached, with `--network none`, `--cpuset-cpus 8,9`,
   `--memory 6g`, `HOME=/tmp`, `GIT_CONFIG_COUNT=1`, `GIT_CONFIG_KEY_0=safe.directory`, `GIT_CONFIG_VALUE_0=/repo`, no
   mount and `sleep infinity`. Copy the clone in with `docker cp "$GXS/courses/." axon5-gxs-courses:/repo`. In `/repo`
   run `git rev-parse HEAD`, which must print the base commit, and `graphify update .` under `time` with `bash -c`,
   because `sh` there has no `time`. Save the output as `out/courses/build.log` and give the call ten minutes. When the
   build fails, try once more with the cause removed (for example 10 GB after exit 137), then stop and report. Copy
   `graphify-out/graph.json` to `.planning/graphs/graph.json` in the container, as the build of GSD does.
5. Take the graph out with `docker cp` to `out/courses/graph.json`. Go on only when it is a regular file and no symbolic
   link. Copy it to `.planning/graphs/graph.json` of the clone, and run
   `node /Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/bin/gsd-tools.cjs config-set graphify.enabled true --cwd "$GXS/courses"`.
6. Ask everything with `python3 -I "$GXS/trial.py" ask courses`. It saves each exit code and answer as
   `out/courses/<word>.<name>.json`. Read the four answers of `idempotency` from `query`, `affected`, `gsd` and `grep`
   and make sure that they are answers to the question, not an error that the script took for one.
This task changes nothing in the repository, so it has no commit.
  </action>
  <verify>
    <automated>export GXS="$HOME/.cache/axon5-gxs"; echo "6965017f8b9f2f17c0b0e48019412306755ba45255ab0f65fb5e8340a53ca337  $GXS/out/right.txt" | shasum -a 256 -c - && test -f "$GXS/out/courses/graph.json" && test ! -L "$GXS/out/courses/graph.json" && test "$(find "$GXS/out/courses" -name '*.*.json' | wc -l | tr -d ' ')" = 57</automated>
    <fails_when>shasum prints "right.txt: FAILED", or exit 1: no regular graph.json, or not 57 answers</fails_when>
    57 is 7 answers for each of 7 keywords and one for each of 8 example words.
    [HEAD=0 EXPECT==57]
    [VALIDATED: bash -n exit 0]
  </verify>
  <done>The right answers are the ones of this plan, and one graph answered all questions of GSD, with each answer and
exit code saved.</done>
</task>

<task type="auto">
  <name>Task 2: The second graph and the tables</name>
  <files>none in the repository; `~/.cache/axon5-gxs` outside it</files>
  <action>
1. Repeat steps 4 to 6 of Task 1 for `gsd`, with the container `axon5-gxs-gsd`. It has about 5000 files.
2. Run `python3 -I "$GXS/trial.py" score`. It writes `out/tables.md` and prints it.
3. Check the script by hand on three answers of different kinds, one of them a refusal: read the saved answer, find the
   right files in it with the eye, and compare with the table. A difference is a bug of the script.
4. Look for what the tables cannot show, for the report: one keyword where the graph helped most and one where it
   failed, each with the lines of the answer, and for P3 two or three edges between a document and code with what makes
   them, a link or a written name. Decide by the rules of `keywords_and_right_answers` whether another contradiction
   counts as a defect, and only then write `out/other-defect.txt`. This task changes nothing in the repository, so it
   has no commit.
  </action>
  <verify>
    <automated>export GXS="$HOME/.cache/axon5-gxs"; test "$(find "$GXS/out/gsd" -name '*.*.json' | wc -l | tr -d ' ')" = 57 && python3 -I "$GXS/trial.py" score >/dev/null && grep -cE '^\| (courses|gsd) \| [a-z]+ \| ' "$GXS/out/tables.md" | grep -qx 28</automated>
    <fails_when>non-zero exit: not 57 answers, a traceback, or not 28 rows (two tables, 14 keywords)</fails_when>
    [HEAD=0 EXPECT==28]
    [VALIDATED: bash -n exit 0]
  </verify>
  <done>Both graphs are asked, and the tables answer every question that was fixed before the trial.</done>
</task>

<task type="auto">
  <name>Task 3: The report, the draft when a defect showed, and the clean-up</name>
  <files>.planning/quick/270101-gxs-a-report-says-whether-the-gsd-knowledge-/270101-gxs-SUMMARY.md, docs/upstream/0042-gsd-planning-graph.md (only when a defect showed)</files>
  <action>
1. Write the SUMMARY for the author, by the `writing-for-readers` skill. After the front matter of the template and the
   title come these sections, in this order, and the Self-Check of the executor last:
   - `## Report`: the answer in two or three sentences. Then why GSD introduced the graph, and for each of P1 to P5 the
     quoted promise and what the trial showed. Then one keyword as an example with what the planner would have read, and
     the limits under `### Limits`. Say what each number means, such as "a right file for 5 of 14 keywords", before a
     table is needed.
   - `## Recommendation`: as the tables say, the line `**Verdict: the graph does its job.**` or the line
     `**Verdict: the graph does not do its job.**`. Then whether to enable it for planning, by the fixed rule, with the
     reasons. The author decides.
   - `## Numbers`: the content of `out/tables.md` unchanged, then the build times, and the deviations.
   - `## Issue draft` when a row "Defect" of the tables says yes or `out/other-defect.txt` exists, otherwise
     `## No defect` with one paragraph that says so and why the weak results, if any, are no defect.
2. Only when a defect showed, search first: issues and pull requests of open-gsd/gsd-core in every state and its
   discussions, and the issues of Graphify-Labs/graphify, with the command, the message of the refusal and the words of
   the symptom. On 2027-01-01 no report of it was found; the nearest were open-gsd/gsd-core#4836, #4874, #2738 and
   #2990, and Graphify-Labs/graphify#4792 and #3177. When a report exists now, the draft becomes a comment for it. Then
   write the draft by the skills `upstream-contribution` and `contribute-to-gsd-core`, with the fields of the bug form:
   the problem in a sentence or two first, then what happened, what was expected, and steps that anybody can repeat on a
   public checkout of open-gsd/gsd-core at the base commit, with the real output. Check in the newest release and on
   `next` whether the text for the planner is still the same, and say so in one sentence. It names nothing of this
   project, no record, no count beyond what a reader needs, and at most one likely place.
3. Only when a defect showed, write the record `docs/upstream/0042-gsd-planning-graph.md` from
   `docs/templates/upstream-record.md`: `product` is `gsd`, `product-version` `1.25.0`, `status` `open`, `workaround`
   `false`, `upstream` empty, `reported` null. Number 0041 belongs to another task that runs now. It names the
   quick task 270101-gxs, holds the analysis and the search under Prior reports, and leaves out the optional draft
   section, because the draft stands in the SUMMARY until it is published.
4. Save the evidence for the verifier in `/private/tmp/claude-501/s/981678287455/scratchpad/gxs-evidence`: `trial.py`
   and `out/`, and two symbolic links, `courses` to
   `/Users/afanasyev/Development/axon5-dcb-courses/.claude/worktrees/lane-graph2` and `gsd` to
   `/Users/afanasyev/.cache/gsd-7297/wt`, so that the script can score again after the clones are gone. When that
   directory is gone, tell the orchestrator instead, and run `check` without `score`.
5. Clean up: remove the two containers and the image by name, the uv image when `before.txt` says it was absent, and
   `~/.cache/axon5-gxs`. Never use `docker prune`. Leave everything else of Docker alone, because other work runs there.
6. Export `ROOT` as the absolute path of your worktree and run the checks below. Fix what they find in the text, never
   in the tables. They cannot tell whether the report is right, complete and clear. That is for the verifier to read.
   Then `mise x -- ./gradlew spotlessCheck --console=plain` and `mise x -- env -u GH_TOKEN scripts/lint.sh`, and with a
   record also `mise x -- ./gradlew checkUpstreamRecords --console=plain`. No Kotlin or Gradle file changes, so Qodana
   does not run. Commit the record with the SUMMARY, or leave the SUMMARY to the orchestrator when its prompt says so.
  </action>
  <verify>
    <automated>export GXS=/private/tmp/claude-501/s/981678287455/scratchpad/gxs-evidence; python3 -I "$GXS/trial.py" score >/dev/null && python3 -I "$GXS/trial.py" check "${ROOT:?the absolute path of the worktree with the SUMMARY}"</automated>
    <fails_when>non-zero exit, with a line for each part that is missing or wrong, or a traceback</fails_when>
    [VALIDATED: bash -n exit 0]
    <automated>E=/private/tmp/claude-501/s/981678287455/scratchpad/gxs-evidence/out/before.txt; docker info >/dev/null && test -z "$(docker ps -aq --filter name=axon5-gxs)" && test -z "$(docker images -q axon5-gxs-graphify)" && { grep -q present "$E" || ! docker image inspect ghcr.io/astral-sh/uv@sha256:35e37aa267c069ff269aa81e984358451c73b6f092756d8441dabe9066f940a1 >/dev/null 2>&1; } && test ! -e ~/.cache/axon5-gxs && test ! -e ~/.graphify && test ! -e ~/.cache/graphify-queries.log && test ! -e ~/.claude/skills/graphify && ! command -v graphify</automated>
    <fails_when>non-zero exit: Docker does not answer, or something of the trial is still on the machine</fails_when>
    [VALIDATED: bash -n exit 0]
  </verify>
  <done>The author can decide from the report alone. A defect has a draft and a record, or the SUMMARY says that none
showed. Nothing of the trial is left but the evidence in the session scratchpad.</done>
</task>

</tasks>

<detectors>

- External API: none is integrated. `gh` reads GitHub for the search.
- Assumption delta: no change of a model or an identity.
- Schema push: no schema file.
- AI or UI work: none.
- Governed paths: none changes. `docs/upstream/` is not governed.
- Owners: GSD settings belong to ADR-0004 and stay as they are. ADR-0013 owns the record, ADR-0030 the draft.

</detectors>

<after_the_executor>

Steps of the orchestrator: when a draft exists, the reviews of the `independent-reviews` skill before the author sees
it. The author decides about the graph, about publishing the draft and about offering a fix. Then delete
`/private/tmp/claude-501/s/981678287455/scratchpad/gxs-evidence` after the verifier has passed, and update STATE.md.

</after_the_executor>

<threat_model>
Security: ASVS level 1, blocking threshold high.

## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| PyPI and the image registry -> container | Foreign code is downloaded and run |
| Container -> host | One file that foreign code wrote, `graph.json`, and the printed answers reach the host |
| This machine -> GitHub | Search words leave the machine, and a draft could be published by mistake |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-270101-gxs-01 | Information Disclosure | The package sends repository content or credentials out | high | mitigate | No network while its code runs, no mount, no keys, a clone without `.env`, no pass with a model |
| T-270101-gxs-02 | Elevation of Privilege | The host runs something that the package wrote, such as a git hook | high | mitigate | Git and GSD run only in the clones that no container touches. Only `graph.json` comes back |
| T-270101-gxs-03 | Tampering | A crafted `graph.json` or a text in an answer steers the host or the agent | low | mitigate | It must be a regular file, it is only parsed as JSON with `python3 -I`, and its text is data |
| T-270101-gxs-04 | Tampering | The package or the setting stays on the machine unnoticed | medium | mitigate | The commands of Task 3 check `.planning/config.json`, containers, images, directories and the command |
| T-270101-gxs-05 | Information Disclosure | A draft or a search names private details or is published without approval | medium | mitigate | `gh` only reads, the draft names nothing of this project, and only the author publishes |
| T-270101-gxs-06 | Denial of Service | The builds take the machine from other work | low | mitigate | CPUs 8 and 9 only, a memory limit, one build at a time |
| T-270101-gxs-SC | Tampering | pip installs | high | mitigate | Checkpoint answered by the author on 2027-01-01, a fixed version, wheels only, releases before 2026-12-25, no network afterwards |
</threat_model>

<verification>
On the last commit:

1. Both commands of Task 3 end with 0.
2. `git diff --name-status` against the merge base with `origin/main` shows nothing outside `.planning/` but
   `docs/upstream/0042-gsd-planning-graph.md`, and that one only when a defect showed.
3. The report answers every truth in its text, before the tables.
</verification>

<success_criteria>
- The author decides on the graph for planning from the report alone, without a further trial.
- Every number can be scored again from the saved answers.
- A defect of GSD has a draft that its maintainers can repeat, and nothing is published.
</success_criteria>

<output>
Create `.planning/quick/270101-gxs-a-report-says-whether-the-gsd-knowledge-/270101-gxs-SUMMARY.md` when done.
</output>

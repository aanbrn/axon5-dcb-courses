---
id: "UP-0042"
product: "gsd"
product-version: "1.25.0"
status: "reported"
workaround: false
upstream: ["https://github.com/open-gsd/gsd-core/issues/8167"]
reported: "2027-01-01"
updated: "2027-01-01"
---

# UP-0042: GSD asks the graph about a keyword, and `graphify` refuses a word that names several nodes

## Symptom

When the GSD knowledge graph is enabled and the `graphify` CLI is on `PATH`, the planner is told to run
`graphify query "<phase-goal-keyword>"` for what belongs to the topic of a phase, and
`graphify affected "<phase-goal-keyword>"` for what the phase may affect. For most keywords one of them or both return
no graph context. They exit 3 with `Ambiguous: '<word>' matches <n> nodes in different files.` and a list of those
files, or `affected` exits 4 with `No unique node match for <word>`.

Observed with GSD 1.25.0 and `graphifyy` 0.9.133 on 2027-01-01, in quick task 270101-gxs, which asked one keyword for
each of 14 real changes of two repositories (seven of this one, seven of open-gsd/gsd-core):

- `affected` refused 12 of the 14 keywords. Of the other two, one answer said `No affected nodes found.` and one listed a
  file that the change did not touch.
- The same command with the path of the main file of each change was answered all 14 times.
- `query` refused 8 of the 14, with the same kind of text.

The impact on this repository: the graph is not enabled here (`.planning/config.json` has no `graphify` key), and this
defect is one of the reasons not to enable it yet.

## Minimal reproduction

On a checkout of open-gsd/gsd-core at commit `a6553810a5df934d7bf37b6e3c09c73bae7c2f76`, with `graphifyy` 0.9.133:

```bash
graphify update .
graphify affected "config" --graph graphify-out/graph.json --depth 2                  # exit 3, three nodes
graphify affected "payment" --graph graphify-out/graph.json --depth 2                 # exit 4, no node
graphify affected "src/state-document.cts" --graph graphify-out/graph.json --depth 2  # exit 0, affected files
graphify query "config" --graph graphify-out/graph.json --budget 2000                 # exit 3, three nodes
```

## Root cause

GSD passes a topic word to two commands that both refuse a word when it is the name of several nodes.

- The [planner instructions](https://github.com/open-gsd/gsd-core/blob/v1.25.0/gsd-core/references/planner-load-graph-context.md#L25)
  pass `"<phase-goal-keyword>"` to `query` and to `affected`, and say nothing about a refusal. On `next` they also say,
  since open-gsd/gsd-core#8084 of 2027-01-01, to report the error and continue without graph context if the block
  stops. A refusal of the first command does not stop it. The phase researcher (`agents/gsd-phase-researcher.md`) passes a keyword to `query` in the same way.
- `affected` takes `<node-or-label>`. Its
  [`resolve_seed`](https://github.com/Graphify-Labs/graphify/blob/v0.9.133/graphify/affected.py#L208) accepts a node
  id, a file path, `path::symbol`, or a word that leads to one node only. It refuses a word that leads to several or to
  none by design, with the exit codes 3 and 4.
- `query` searches for a word that is a part of names, but refuses one that is the whole name of nodes in different
  files. `graphify` added this in 0.9.93
  (Graphify-Labs/graphify#4511, 2026-10-20), after GSD started to prefer the CLI (open-gsd/gsd-core#4874, merged on
  2026-09-22). So for such a word the CLI path returns no graph context, while the built-in reader of GSD, which runs
  only when `graphify` is not on `PATH`, would answer.

The pull request that wired the CLI in checked the flags of `affected` with `--help` and reports no run with a
keyword.

## Workaround

None in this repository: the graph is not enabled, and no file depends on the commands. By hand, `affected` answers when
it gets a file path.

## Removal criteria

A released GSD version whose planner gets graph context from both questions for a topic word that names several nodes,
either because GSD passes the commands something that they accept, or because its instructions say what to do after a
refusal.

## How to verify removal

Run the commands that the released
`gsd-core/references/planner-load-graph-context.md` gives for a keyword such as `config` on the checkout of Minimal
reproduction, and check that the planner gets what belongs to the word and the files that it affects.

## Prior reports

Searched on 2027-01-01, read only, before the issue draft was written and again before its publication. No report of this
defect was found.

- open-gsd/gsd-core issues and pull requests in every state: `"graphify affected"`, `"No unique node match"`,
  `graphify affected ambiguous`, `"nodes in different files"`, `graphify "phase-goal-keyword"`,
  `graphify planner keyword affected`, `graphify query "exit 3"`, `"graph context" graphify planner`, `graphify` in
  titles, and `graphify affected` in items created after 2026-09-22.
- open-gsd/gsd-core discussions: `graphify` and `knowledge graph affected`.
- Graphify-Labs/graphify issues and pull requests: `"affected" "No unique node match"`, `affected keyword`,
  `affected ambiguous label`, `query Ambiguous "matches" nodes in different files` and
  `single word query refused ambiguous`.

The nearest reports, and how each differs:

- [open-gsd/gsd-core#4836](https://github.com/open-gsd/gsd-core/issues/4836) and its pull request
  [#4874](https://github.com/open-gsd/gsd-core/pull/4874) added the two commands. Neither is about a refused word.
- [open-gsd/gsd-core#8084](https://github.com/open-gsd/gsd-core/pull/8084), merged on 2027-01-01, changes how the same
  commands get the path of the graph and not the keyword.
- [open-gsd/gsd-core#2738](https://github.com/open-gsd/gsd-core/issues/2738) is about the budget of the built-in reader,
  and [#2990](https://github.com/open-gsd/gsd-core/issues/2990) about a newer `graphify` breaking the build.
- [Graphify-Labs/graphify#4511](https://github.com/Graphify-Labs/graphify/issues/4511) asked for the refusal of `query`.
  `graphify` intends the refusal.
- [Graphify-Labs/graphify#4792](https://github.com/Graphify-Labs/graphify/issues/4792) reported that `affected` rejected
  the `path::symbol` form and exited 0 for an ambiguous word. It is closed and about neither GSD nor the refusal itself.
- [Graphify-Labs/graphify#3177](https://github.com/Graphify-Labs/graphify/issues/3177) and
  [#5902](https://github.com/Graphify-Labs/graphify/issues/5902) are about agents that do not call `affected` or cannot
  trust its answer, not about GSD.

## Upstream issue draft

Published on 2027-01-01 at 07:32:47Z as [open-gsd/gsd-core#8167](https://github.com/open-gsd/gsd-core/issues/8167), with
the author's approval and the fields of the Bug Report form as `### <label>` sections. The issue offers no fix: the
graph is not enabled here, and which way to fix it is for the maintainer to choose.

Opus, Codex and two reader passes reviewed four versions in turn. After the last round four wordings changed. The author
read the resulting text and waived another round for it. The summary of quick task 270101-gxs holds the findings of the
reviews.

Title: `bug(graphify): with the CLI installed, the planner's graph commands fail for a keyword that is the name of several nodes`

<!-- prettier-ignore -->
````markdown
### Pre-submission checklist

- [x] I have searched existing issues and this bug has not already been reported

### GSD Version

1.25.0 (the planner instructions are the same in 1.26.0)

### Runtime

Claude Code

### Operating System

macOS

### Node.js Version

v26.14.0

### Shell

/bin/zsh

### Installation Method

Updated from a previous version

### What happened?

I am thinking about turning on the knowledge graph for `/gsd-plan-phase`. So I ran by hand the two commands that the
planner runs with the keyword of the phase goal when the `graphify` CLI is installed: `graphify query "<keyword>"` for
what belongs to the topic, and `graphify affected "<keyword>"` for what the phase may affect.

When the keyword is the name of several nodes in the graph, both commands stop with an error instead of an answer. They
list these nodes and ask to retry with one of them. The
[planner instructions](https://github.com/open-gsd/gsd-core/blob/v1.25.0/gsd-core/references/planner-load-graph-context.md#L20-L47)
ask for a single query and do not say to retry. They only say to continue without graph context when nothing comes back.
I have not run `/gsd-plan-phase` with the graph, so I cannot say what a planner makes of the error.

This happens with ordinary topic words. On a graph of this repository I tried seven words from issue titles: `hooks`,
`undo`, `dispatch`, `template`, `state`, `review` and `config`. Six of them failed with both commands. `undo`, which is
only a part of several names, failed with `affected`.

### What did you expect?

For a word like `config`, the planner learns which files belong to it and what a change of them may affect.

### Steps to reproduce

I did this in a Debian 13 container. Build the graph of a commit of `next` from 2026-12-29:

1. `uv tool install graphifyy==0.9.133`
2. `git clone https://github.com/open-gsd/gsd-core.git && cd gsd-core`
3. `git checkout a6553810a5df934d7bf37b6e3c09c73bae7c2f76`
4. `graphify update .`, which `/gsd-graphify build` runs too

Ask it as the planner does. Both commands exit with status 3:

5. `graphify query "config" --graph graphify-out/graph.json --budget 2000`
6. `graphify affected "config" --graph graphify-out/graph.json --depth 2`

### Error output / logs

Both commands print the same:

```shell
Ambiguous: 'config' matches 3 nodes in different files.
  tests/gate-context-drift.unit.test.cjs
    id: tests_gate_context_drift_unit_test_config
  gsd-core/bin/gsd-tools.cjs
    id: gsd_core_bin_gsd_tools_config
  tests/config-get-default.test.cjs
    id: tests_config_get_default_test_config
Retry with path::symbol using one of the paths above (e.g. <path>::config()) or the full node id.
```

### How often does this happen?

Every time (100% reproducible)

### Impact

Moderate — Feature is broken but I have a workaround

### Workaround (if any)

By hand, outside the planner, both questions get an answer in another way:

- `graphify affected` accepts the path of a file, such as `gsd-core/bin/gsd-tools.cjs`.
- With the graph turned on, `/gsd-graphify query config` searches it without the CLI, but its answer is very long.

### Additional context

- **Also affected:** the phase researcher. `agents/gsd-phase-researcher.md` runs `graphify query` with a keyword too.
- **On `next`:** #8084 changed the instructions of both agents. They now say to report the error and continue without
  graph context if the block stops. They still do not say what to do when graphify refuses a word.
- **Why I report it here and not to graphify:** graphify refuses such a word on purpose, and its README says so.
  `affected` needs a word that leads to one node, and `query` has refused the name of several nodes since 0.9.93
  (Graphify-Labs/graphify#4511). GSD gives both of them a topic word, which often leads to several nodes.

### Privacy Checklist

- [x] I have reviewed all pasted output for PII (usernames, paths, API keys) and redacted where necessary

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

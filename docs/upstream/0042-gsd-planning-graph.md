---
id: "UP-0042"
product: "gsd"
product-version: "1.25.0"
status: "open"
workaround: false
upstream: []
reported: null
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
  since open-gsd/gsd-core#8084 of 2027-01-01, to report the error and continue without graph context when the commands
  stop. The phase researcher (`agents/gsd-phase-researcher.md`) passes a keyword to `query` in the same way.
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

Searched on 2027-01-01, read only, before the issue draft was written. No report of this defect was found.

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

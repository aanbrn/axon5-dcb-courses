---
created: 2026-12-16T11:00:00.000Z
title: Try the GSD knowledge graph against git grep
area: tooling
severity: minor
files:
  - .planning/config.json
  - .planning/quick/261216-l5e-repoint-the-citations-made-stale-by-the-/261216-l5e-SUMMARY.md
---

## Problem

The ADR-0029 batches find the places that cite a moved rule with `git grep` on ADR numbers, and the planners then read
each place to learn which rule it cites. GSD offers a knowledge graph (`graphify.enabled`, `/gsd-graphify build` and
`query`, stored in `.planning/graphs/`) that might record such links between documents, but nobody has checked what it
extracts from the ADRs and docs of this repository. `intel.enabled` indexes the code surface, not documentation.

## Solution

After the ADR-0029 batches, on a throwaway branch: enable graphify, build the graph, and compare `query ADR-0014` (and one
or two other moved rules) with the citation tables of quick tasks 261216-k8y and 261216-l5e. Report what the graph finds
that `git grep` missed, what it misses, and its cost (build time, tokens, files it adds). The author decides from that
whether to enable it for good; nothing is enabled before.

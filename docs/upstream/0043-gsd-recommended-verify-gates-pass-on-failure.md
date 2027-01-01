---
id: "UP-0043"
product: "gsd"
product-version: "1.25.0"
status: "open"
workaround: false
upstream: []
reported: null
updated: "2027-01-01"
---

# UP-0043: Verify gates that GSD recommends pass when the file they read is missing

## Symptom

The GSD planner writes shell commands into every plan, the verify gates, and a task counts as done when they pass. Now
the file that a gate reads is missing, because its path is wrong or the task did not write it. The gate should fail. Two
gates written as the guidance of GSD recommends pass instead:

- **Two counts that have to be equal.** The guidance shows this gate as a good example, under "let failure propagate".
  With both files missing, both counts are empty, so they are equal, and the gate prints `ok`.
- **A count that has to be zero.** Rule R5 recommends `test "$n" -eq 0` for a count from `wc`. With the file missing,
  `wc` gets no lines and counts 0, so the gate passes as if the file held no finding.

Both were found by running them for this record. What led to it was a batch of 2026-12-23 in this repository: the plan
checker sent five plans back, because their gates could pass although a command in them had failed.

The product `gsd` is pinned by no version key that the dependency-update advisory matches.

## Minimal reproduction

Run both gates in a directory without these files, with `bash` or with `zsh`. The first one needs `jq`.

The good example, copied from the guidance:

```sh
EN_KEYS=$(jq 'keys | length' src/i18n/en.json)
DE_KEYS=$(jq 'keys | length' src/i18n/de.json)
[ "$EN_KEYS" = "$DE_KEYS" ] && echo "ok"
```

A count compared as rule R5 recommends:

```sh
n=$(grep -v '^#' findings.txt | wc -l)
test "$n" -eq 0
```

Each prints an error about the missing file and exits with 0. Run on 2027-01-01 with zsh 5.9 and bash 3.2.57.

## Root cause

Only the last command of a block decides its exit status, and the guidance never says so. Here the command that fails
comes earlier, so the comparison runs on what is left. In the second gate the pipe hides the failure as well, so
`set -e` stops the first gate but not the second. At the v1.25.0 tag (`5365a9354b15c454167748b730aa17e7079d4d76`):

- [`planner-antipatterns.md` lines 218 to 223](https://github.com/open-gsd/gsd-core/blob/5365a9354b15c454167748b730aa17e7079d4d76/gsd-core/references/planner-antipatterns.md#L218-L223)
  hold the good example. Nothing in it stops the block when `jq` fails.
- [`planner-guidance.md` line 265](https://github.com/open-gsd/gsd-core/blob/5365a9354b15c454167748b730aa17e7079d4d76/gsd-core/references/planner-guidance.md#L265)
  holds R5. It is about the spaces that the `wc` of BSD prints, and says nothing about a missing file. Without a pipe,
  as in `n=$(wc -l <findings.txt)`, the count is empty. zsh takes it for 0 and passes too, while bash reports an error.

For the same reason a failed gate is lost when a command that only prints something follows it.

The guidance already has what helps. Right below the good example it shows a guard that tests with `test -f` whether the
files exist, and with such a guard in front both gates fail in both shells.

`next` had the same texts on 2027-01-01, at `65c90e122f9d89566aaa4320658e331ed4aada64`.

## Workaround

None. No gate of these two forms in the quick plans of this repository has passed falsely since 2026-12-24.

## Removal criteria

A GSD release whose recommended gates fail when a file they read is missing. There is no workaround to remove.

## How to verify removal

Write both gates as the guidance of the release recommends, and run them as in Minimal reproduction. Neither exits
with 0.

## Prior reports

Nothing is published for this record yet. All searches ran on 2027-01-01 in `open-gsd/gsd-core`.

- **Issues and pull requests** in every state, for `planner-antipatterns`, `planner-guidance`, `EN_KEYS`,
  `"let failure propagate"`, `"explicit guard"`, `"verify gate"`, `"verify block"`, `"missing file" gate`,
  `"wc -l" verify`, `"-eq 0" gate`, `"last command" verify`, `"exit status" gate`, `zsh`, `vacuous`, `pipefail verify`,
  `R5 wc` and `plan-structure R4`. None reports one of these gates. The closest are:
  - [#1479](https://github.com/open-gsd/gsd-core/issues/1479), closed: a gate passed because `|| echo "0"` hid that both
    files were missing. Its fix, [#1482](https://github.com/open-gsd/gsd-core/pull/1482), is the source of the example.
  - [#7276](https://github.com/open-gsd/gsd-core/issues/7276), closed: a count from `grep -rc` compared with 0 can never
    pass, the opposite of this defect.
  - [#7868](https://github.com/open-gsd/gsd-core/issues/7868), open since 2026-12-29: the maintainer plans to turn the
    rules about plans into checks of the command line tool. None of the 22 reports it takes in is about these gates.
- **Discussions**, for `verify`, `gate`, `zsh`, `"exit status"` and `planner-antipatterns`. The closest is
  [#7315](https://github.com/open-gsd/gsd-core/discussions/7315), a list of 13 problems of the planner, the executor and
  the checker, without one of these.

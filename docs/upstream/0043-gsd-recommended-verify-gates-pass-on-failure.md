---
id: "UP-0043"
product: "gsd"
product-version: "1.25.0"
status: "reported"
workaround: false
upstream: ["https://github.com/open-gsd/gsd-core/issues/8168"]
reported: "2027-01-01"
updated: "2027-01-01"
---

# UP-0043: Verify gates that follow the guidance of GSD pass when their files are missing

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

Each prints an error about the missing file and exits with 0. Run on 2027-01-01 with zsh 5.9, bash 3.2.57 and
bash 5.3.20.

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

1.26.0 has the same texts, and so had `next` on 2027-01-01, at `50f139fe4bb7a1568933830eefe8b51a7b75cb2c`.

## Workaround

None. No gate of these two forms in the quick plans of this repository has passed falsely since 2026-12-24.

## Removal criteria

A GSD release whose recommended gates fail when a file they read is missing. There is no workaround to remove.

## How to verify removal

Write both gates as the guidance of the release recommends, and run them as in Minimal reproduction. Neither exits
with 0.

## Prior reports

`open-gsd/gsd-core` was searched twice on 2027-01-01, for the record and for the issue draft. Right before the publication
#7868 and everything opened since were read again, with `"let failure propagate"`, `EN_KEYS`, `"missing input files"`,
`verify gate` and `wc`. Nothing there reported one of these gates, so the report is an issue of its own.

- **Issues and pull requests** in every state, both times for `planner-antipatterns`, `planner-guidance`, `EN_KEYS`,
  `"let failure propagate"`, `"explicit guard"`, `"verify gate"`, `"verify block"`, `"missing file" gate`,
  `"wc -l" verify`, `"-eq 0" gate`, `"last command" verify`, `"exit status" gate`, `zsh`, `vacuous`, `pipefail verify`,
  `R5 wc` and `plan-structure R4`. The second search added `"missing input files"`, `"false pass" planner`,
  `"passes vacuously"`, `"vacuous pass"`, `"false green" verify`, `"both empty" gate`, `"No such file" verify planner`,
  `jq verify planner`, `"set -e" verify planner`, `"test -f" verify planner`, `"BSD wc"`, `"Verify-gate hygiene"`
  and `"#1479"`. It read the titles of the first 30 results of each query and of everything opened since 2026-12-31. The
  closest are:
  - [#1479](https://github.com/open-gsd/gsd-core/issues/1479), closed: a gate passed because `|| echo "0"` hid that both
    files were missing. Its fix, [#1482](https://github.com/open-gsd/gsd-core/pull/1482), is the source of the example.
  - [#7276](https://github.com/open-gsd/gsd-core/issues/7276), closed: a count from `grep -rc` compared with 0 can never
    pass, the opposite of this defect. The epic [#7865](https://github.com/open-gsd/gsd-core/issues/7865) took it over,
    and asks that the gate recommended instead fails on a missing path.
  - [#7868](https://github.com/open-gsd/gsd-core/issues/7868), an open epic of 2026-12-29: the maintainer plans to turn
    the rules about plans into checks of the command line tool. None of the 22 reports it takes in is about these gates,
    it has no child issue yet, and its only comment approves it. A new bug still gets an issue of its own:
    [#7924](https://github.com/open-gsd/gsd-core/issues/7924) got one, and the maintainer then took it into #7865.
- **Discussions**, for `verify`, `gate`, `zsh`, `"exit status"` and `planner-antipatterns`, and the second time also for
  `planner verify`, `"missing file"` and `plan-checker`. The closest is
  [#7315](https://github.com/open-gsd/gsd-core/discussions/7315), a list of 13 problems of the planner, the executor and
  the checker, without one of these.

## Upstream issue draft

Published on 2027-01-01 at 09:11:30Z as [open-gsd/gsd-core#8168](https://github.com/open-gsd/gsd-core/issues/8168), with
the author's approval and the fields of the Bug Report form as `### <label>` sections. The issue offers no pull request:
the maintainer plans to change the rules about plans together in #7868, and the defect costs little here.

Opus, Codex and two reader passes reviewed the draft and then, after the changes, the text below. The summary of quick
task 270101-le3 holds their findings.

Title: `bug(planner): verify gates that follow the guidance pass when their files are missing`

<!-- prettier-ignore -->
````markdown
### Pre-submission checklist

- [x] I have searched existing issues and this bug has not already been reported

### GSD Version

1.25.0 (1.26.0 and `next` of 2027-01-01 recommend the same)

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

The planner writes verify gates into the tasks of a plan: shell commands that show whether a task is done. When the files
that a gate reads are missing, because a path is wrong or the task did not write them, the gate should fail. Two gates
pass instead, although they follow GSD's own guidance for the planner. I found this by running them by hand, and I have
not seen it happen in a real plan.

- **Two counts that must be equal.** The guidance shows this gate as a good example, under "Good — let failure
  propagate". When both files are missing, both counts are empty, so they are equal and the gate passes. In #1479 such a
  gate passed because a fallback turned both errors into "0". The good example has no fallback, but it passes too.
- **A count that must be zero.** Here the guidance recommends only the comparison: rule R5 says to compare a count from
  `wc` with `test "$n" -eq 0`. In my example below the count comes from `grep ... | wc -l`. When the file is missing,
  `grep` fails, but `wc` still runs and counts 0 lines, so the gate passes.

`gsd-tools verify plan-structure` does not catch them either. It accepts a plan with both gates, without an error or a
warning.

### What did you expect?

A gate that follows the guidance fails when the files that it reads are missing.

### Steps to reproduce

Run both gates in an empty folder, and `echo "exit $?"` after each. The result is the same in zsh 5.9, bash 3.2 and
bash 5.3.

The two counts, copied from `gsd-core/references/planner-antipatterns.md`. This gate needs `jq`:

```bash
EN_KEYS=$(jq 'keys | length' src/i18n/en.json)
DE_KEYS=$(jq 'keys | length' src/i18n/de.json)
[ "$EN_KEYS" = "$DE_KEYS" ] && echo "ok"
```

The count of zero. The first line is my own example, and the second is the comparison of rule R5 in
`gsd-core/references/planner-guidance.md`:

```bash
n=$(grep -v '^#' findings.txt | wc -l)
test "$n" -eq 0
```

### Error output / logs

```shell
jq: error: Could not open file src/i18n/en.json: No such file or directory
jq: error: Could not open file src/i18n/de.json: No such file or directory
ok
exit 0
grep: findings.txt: No such file or directory
exit 0
```

### How often does this happen?

Every time (100% reproducible)

### Impact

Minor — Cosmetic or edge case

### Workaround (if any)

Check first whether the files exist, and `exit 1` when one is missing. For the two counts the guidance shows such a line
right below the good example, under "Good — explicit guard". With a line like that for its own files in front, each of
the two gates fails.

### Additional context

#7868 plans to turn the rules about plans into checks. A better example in the guidance, or a check for such gates, may
belong there.

### Privacy Checklist

- [x] I have reviewed all pasted output for PII (usernames, paths, API keys) and redacted where necessary

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

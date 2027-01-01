---
phase: quick-270101-dc7
verified: 2027-01-01T05:34:18Z
status: passed
score: 9/9 must-haves verified
covered_files:
  - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
  - .planning/quick/270101-dc7-the-summary-of-this-task-reports-what-th/270101-dc7-PLAN.md
  - .planning/quick/270101-dc7-the-summary-of-this-task-reports-what-th/270101-dc7-SUMMARY.md
  - .planning/todos/completed/2026-12-16-try-the-gsd-knowledge-graph-against-git-grep.md
covered_digest: "v4:sha256:713279c7b099de5e7c336fac197ee3fe5b716659082aa204dc8a56597f92e7d1"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: passed
  previous_score: 9/9
  gaps_closed: []
  gaps_remaining: []
  regressions: []
---

# Quick Task 270101-dc7: Verification Report

**Goal:** the SUMMARY reports what the GSD knowledge graph finds, misses and costs for the citations of a moved ADR rule,
compared with `git grep` on two base commits whose citations are known, and gives one recommendation for the author to
decide. Nothing of the trial is left on the machine or enabled in the repository, and the todo and unit H3 are closed.

**Status:** passed, with no blocker and no warning. **Re-verification:** third run, after the SUMMARY took both warnings
and three info items of the second run.

## The changed passages

The SUMMARY was read after its formatting had ended (same hash before and after a wait, and again at the end).

| Passage                                                   | Result | Evidence |
| --------------------------------------------------------- | ------ | -------- |
| Definition of `listed`                                    | holds  | The saved ADR-0006 answer names ADR-0024 and holds no connection from it to ADR-0006 |
| What the GSD planner asks, in the limits                  | holds  | `planner-load-graph-context.md`: a keyword of the phase goal; related files, affected subsystems, cross-document relationships |
| The same in the last paragraph of the recommendation      | holds  | Agrees with the limits; says the trial did not test it |
| "three ADR numbers" for `affected`, in both places        | holds  | The trial asked `ADR-0014`, `ADR-0003` and `ADR-0006`; each `.err` file says `No unique node match` |
| "disabled for this search" in the recommendation          | holds  | Agrees with the bold lead and with the limits |
| The sentence on the saved outputs                         | holds  | I checked the report against them; it stays true whether or not they are deleted |

The whole prose, read once more, holds no statement that disagrees with another. `report_check` of the plan ends with 0,
so the rows and numbers of the tables still equal `rows.tsv`.

## Observable Truths

| #   | Truth (from the plan)                                       | Status         | Evidence |
| --- | ----------------------------------------------------------- | -------------- | -------- |
| 1   | Early end is reported                                       | not applicable | The trial did not end early; not counted in the score |
| 2   | A verdict for each of the 30 citations of 261216-k8y        | VERIFIED       | Rescored from the saved answer, 30 of 30 agree |
| 3   | The same for the citations of 261216-l5e                    | VERIFIED       | 12 of 12 agree |
| 4   | What the graph finds that `git grep` missed, and the copies | VERIFIED       | 0 unprinted edges in `links-into.txt`; none of the 14 copies has an edge on its lines |
| 5   | Whether the graph tells which rule a place cites            | VERIFIED       | Every edge into the three ADRs is page to page with `references` only |
| 6   | Build time, graph size, added files, query output size      | VERIFIED       | Recomputed from `build.log`, `*.time`, `files.added`, `gsd-files.txt` |
| 7   | One recommendation with reasons; the author decides         | VERIFIED       | Last section of the SUMMARY |
| 8   | Nothing of the trial left, `graphify` enabled nowhere       | VERIFIED       | See Clean-up |
| 9   | No live text names the trial as open except STATE.md        | VERIFIED       | `git grep` finds STATE.md, the done line of H3 and the completed todo |
| G   | Goal: counts, conclusion and reasons follow from evidence   | VERIFIED       | 13 moved rows: 1 `line`, 3 `file`, 1 `listed`, 8 `absent`; all 42: 4, 8, 1, 29 |

**Score:** 9/9 applicable must-haves (truths 2 to 9 and G).

## Findings

No blocker and no warning. Info only, none of which needs a change:

1. The todo says "nothing was enabled or installed", which holds for the repository and the machine, not for the clone
   and the container. The heading of unit H3 still says "throwaway branch". The plan prescribes both texts.
2. Two of the 14 places are not restatements by the source table itself: the ADR-0032 row is "the record that cites the
   owner, no copy", and the `.planning/config.json` row is a mapping drift.
3. The recommendation stands after the workflow sections, as the plan asks. The bold lead states it first. Whether the
   text is clear is for the author alone (ADR-0044).
4. The `zizmor` row of the SUMMARY rests on the orchestrator's own run; I did not run it.

## Advisory (New Scope, Unevidenced)

None.

## Verdicts and numbers

The first run of this verification rescored all 42 citation verdicts and 14 copy verdicts with an own script from the
saved answers and read the cited lines with `git show` at the base commits, with no mismatch. A sample of the lookups
(`found` has no case):

| Place                                      | Verdict | What the saved answer holds |
| ------------------------------------------ | ------- | --------------------------- |
| `docs/adr/0004-gsd-configuration.md:189`   | line    | edge from the page to ADR-0014 at L189 |
| `docs/adr/0028-...md:92`                   | line    | edge at L92 |
| `docs/tooling.md:928`                      | line    | edge at L928 |
| `docs/tooling.md:620-623`                  | line    | edge to ADR-0003 at L622 |
| `docs/tooling.md:1025`                     | file    | only edge of the page to ADR-0014 at L928 |
| `docs/adr/0004-gsd-configuration.md:200`   | file    | only edge to ADR-0014 at L189 |
| `docs/adr/0024-...md:3`                    | listed  | only edge to or from ADR-0006 is recorded in ADR-0006 at L56 |
| `scripts/doctor.sh:936`                    | absent  | file not in the answer |
| `.gitignore:13`                            | absent  | no node for `.gitignore` in the graph |
| `.planning/todos/pending/2026-11-30-...md` | absent  | file not in the answer |
| `.claude/CLAUDE.md:535`                    | missed  | file not in the answer |
| ADR-0004 `:520`                            | missed  | edges of the page to the ADRs at L189 and L122 only |

Also matching the evidence: the size table and its budget 2000 columns, the unrestricted search (352, 450, 607 and 265
lines; 91208 to 187073 bytes as measured with `git grep`), the link counts outside `.planning/`, the files without a
node, the installed command's 30 to 37 points and 1 of 12 lines, build times, load, added files, package count and size,
and GSD 1.25.0.

## Clean-up

| Check | Result |
| ----- | ------ |
| Containers `axon5-h3*`, image `axon5-h3-graphify` | none |
| uv image by its digest (`before.txt`: absent) | `No such image` at the first run today |
| `~/.cache/axon5-h3`, command `graphify` | absent |
| `~/.graphify`, query log, `~/.claude/skills/graphify`, `graphify-out/`, `.planning/graphs/` | absent at the first run today |
| `graphify` in `.planning/config.json` of the lane and the main checkout | not named |

The main checkout's `.claude/settings.local.json` (dated 2026-12-20, before the trial) names GSD's
`gsd-graphify-update.sh` hook. It is part of the GSD installation and acts only on an enabled feature. `h3-evidence/` in
the session scratchpad still exists; the plan leaves its deletion to the orchestrator, after this verification.

## Artifacts and Key Link

| Artifact | Status | Details |
| -------- | ------ | ------- |
| `270101-dc7-SUMMARY.md` | VERIFIED | Has `## Recommendation` as its last section; uncommitted by design |
| Completed todo | VERIFIED | `## Outcome`, `completed:`, `status: completed`; pending file gone |
| Work plan | VERIFIED | Done line of H3 in the form of H1 and H2; names 270101-dc7 |

Key link from the work plan to the SUMMARY through the task ID: wired. No tracked file changed since the first run. No
source file changed in the task, so no data-flow trace, probe or anti-pattern of code applies. Requirement AIDEV-05:
unaffected, no setting changed. The two prose lines of the SUMMARY over 120 characters break no check: `.planning/` is
outside the formatting contract.

## Review questions of ADR-0029

| Question | SUMMARY | Completed todo | Work plan |
| -------- | ------- | -------------- | --------- |
| 1. One purpose | yes, the report of the task | yes | yes |
| 2. No copied rule | yes | yes, leaves the result to the SUMMARY | yes, the done line does not repeat the result |
| 3. Links point to owners | yes, it has no link | yes | yes, names the task |
| 4. Name states the purpose | weak: the directory slug is cut to "the-summary-of-this-task-reports-what-th"; GSD derives it from the description | yes | yes |
| 5. Place | yes: a quick task reports in its SUMMARY, as 261216-k8y and 261216-l5e do; the reader is the author, sent there by H3; the table of the 42 rows stands in the section that defines the verdicts it counts | yes: `completed/`, beside the other closed todos | yes: the H3 entry, beside the done lines of H1 and H2 |

For the work plan I read the header, the summary and stage H, not every unit.

## Not run

No graph was built, nothing was installed, and no Gradle build or lint step ran.

---

_Verified: 2027-01-01T05:34:18Z_
_Verifier: Claude (gsd-verifier)_

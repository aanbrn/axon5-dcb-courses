---
phase: quick-261231-j7n
verified: 2026-12-31T10:53:30Z
status: human_needed
score: 8/8 must-haves verified
covered_files:
  - ".claude/skills/update-dependencies/SKILL.md"
  - ".planning/quick/261231-j7n-a-dependency-update-never-skips-a-check-/261231-j7n-PLAN.md"
  - ".planning/quick/261231-j7n-a-dependency-update-never-skips-a-check-/261231-j7n-SUMMARY.md"
  - "docs/adr/0018-qodana-profile-and-axon-framework-plugin.md"
  - "docs/adr/0050-routine-renovate-updates-cost-little-review-and-ci-time.md"
  - "docs/templates/adr.md"
  - "renovate.json5"
covered_digest: "v4:sha256:8ecd1b7b8f09e85ae517e7a226a69b721bf40c29b288989220623ea354378d65"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: gaps_found
  previous_score: 7/8
  gaps_closed:
    - "The diff command of the kind detekt no longer hides changed default excludes"
    - "The reason of the general trigger test says that no required check reads the triggers"
    - "ADR-0050 says that a new detekt version waits for a person, not that its check is enforced"
  gaps_remaining: []
  regressions: []
human_verification:
  - test: "After the merge, look at the next pull request that the hosted Renovate opens for detekt and for an MCP server"
    expected: "They come on renovate/detekt and renovate/mcp-servers, without auto-merge, with their notes"
    why_human: "The hosted app reads the rules from main; only the pinned Renovate could be run here"
  - test: "Read the diff of the pull request, with the three additions of the agent: the group of the MCP servers, the trigger of the Sentry finding and the sentence on the Google style of Vale"
    expected: "The author accepts or rejects each addition and the wording"
    why_human: "They are proposals of the agent, and the author alone judges whether a text is clear"
---

# Quick task 261231-j7n: Verification Report

**Goal:** a dependency update never skips a check that an ADR asks for.
**Status:** human_needed. All must-haves hold on `ff0a59bc`. What is left can only be seen after the merge or is for the
author to judge.
**Re-verification:** Yes. The first run on `f6defbfd` found three sentences that promised more than is true.

## Observable Truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | A detekt update waits for a person, on its own branch, and its note sends the reader to Claude Code and the skill | VERIFIED | Proof of the plan rerun in a scratch clone with Renovate 45.44.5 on `f6defbfd`: `renovate/detekt` and `renovate/major-detekt`, automerge false, note matches ADR-0035; printed `ok`. `renovate.json5` has not changed since |
| 2 | An MCP server update cannot join a pull request of other tools that is set to merge | VERIFIED | `renovate/mcp-servers`; a joint run with lefthook gives two branches. No open pull request held an MCP or detekt update (only #336) |
| 3 | Every other dependency settles as before; Spotless, ktfmt, Prettier and Dokka patches still merge themselves | VERIFIED | Only detekt and MCP cases changed against `75d0e528`, routine and security; no security case merges itself; every self-merging case was listed, and all four tools are in it. No later rule sets automerge |
| 4 | The kind detekt answers both questions of ADR-0035 with commands that run as written | VERIFIED | The corrected download and diff, taken from the skill, show every changed line between alpha.7 and alpha.8: the new rule and 15 changed `excludes`. The probe extracted from the skill: `compileKotlin` passed, `detektMain` failed with all four rules |
| 5 | One command finds the ADR triggers that name the dependency, wrapped ones included | VERIFIED | All 29 found by the script of the plan, run again on `b5747daa` |
| 6 | ADR-0050 holds the rule, who recommended and who agreed, and that no script checks it | VERIFIED | Outcome, More Information, decision-makers and Confirmation |
| 7 | The ADR template reminds the writer | VERIFIED | New paragraph after the one on revisit criteria |
| 8 | Every sentence added as a claim is true (the caller's criterion) | VERIFIED | The three false sentences are corrected, and the new sentences match their sources, see below |

**Score:** 8/8.

## The corrections of `b5747daa`

| New sentence | Source checked | Result |
|---|---|---|
| "because no required check reads them" (skill) | No build-logic, script, architecture rule or workflow reads the revisit triggers of the ADRs | true |
| "It shows every new rule and changed default" (now without `-I`) | Every changed line of the two default configurations is in the output | true |
| "When `compileKotlin` fails on the probe ... `detektMain` does not run" | Task graph: `detektMain` depends on `compileKotlin` | true |
| "When it fails on another file, build-logic does not compile with the new plugin of detekt" | On a detekt branch the plugin version is what changed; not tried | holds by reasoning |
| "now waits for a person, who can run its check first" (ADR-0050) | The package rule and the proof | true |
| "A digest update of a GitHub action stays in the list, although triggers name the workflows, because each action is pinned to an exact release" | All 51 external `uses:` lines carry a commit SHA with a `vX.Y.Z` comment; ADR-0040 and ADR-0045 name the workflow | true |

Nothing else changed since `f6defbfd`: the commit touches the skill, ADR-0050 and the SUMMARY, and the only other
entry of the lane is this report. The later `ff0a59bc` changes the SUMMARY alone: its list of corrections now names the
reason of the general trigger test, and that sentence matches the skill.

## Warnings and notes (not counted)

1. The digest sentence of ADR-0050 leaves its middle step unsaid: with an exact release, a digest update comes only
   when the release tag is moved, and such an update still merges itself. Whether that reads clearly is for the author.
2. The `description` of the skill keeps "or Vale update". The orchestrator's reason holds: it says when to load the
   skill, and a Vale patch that merges itself never loads it. The narrower cadence of the Google style stays one of the
   three additions for the author.

## Attribution of the three additions

The MCP group, the Sentry trigger and the Vale sentence are not attributed to the author anywhere. The decision-makers
line and More Information of ADR-0050 limit the author's agreement to the rule that an update with a check by hand
waits. The commit messages claim no agreement. The SUMMARY marks all three as proposals of the agent. The pull request
body still has to name them.

## Review questions of ADR-0029 (whole artifacts)

| Artifact | 1 purpose | 2 one owner | 3 links | 4 name | 5 place |
|---|---|---|---|---|---|
| `renovate.json5` | yes | no: comments and notes retell reasons of ADRs, as before; the new ones add to it | yes | yes | yes: the detekt rule follows every automerge rule, beside the MCP and GSD rules |
| `update-dependencies` | yes | no: "Why" of detekt retells the two questions of ADR-0035, the Vale sentence retells the patch automerge of ADR-0050 | yes | yes | yes: every manual Renovate merge passes the general step, the GSD and vendored sections point to it |
| ADR-0050 | yes | yes | no, minor: the link to ADR-0031 only mentions another artifact | yes | yes: it holds the list that the rule limits |
| ADR-0018 | yes | yes | yes | yes | yes: with the other revisit bullets |
| ADR template | yes | no, by design: one clause of the ADR-0050 rule, cited | yes | yes | yes: after the paragraph on revisit criteria |

The todo "Remove every retelling of a decision that an ADR owns" lists `renovate.json5` and the skill, for other
passages.

## Artifacts, key links and requirements

All five files of `files_modified` exist, hold the required strings and match the plan apart from the corrections above.
The three key links are wired: the pull request note passes `scripts/lint.sh renovate` (10 notes), the kind detekt cites
ADR-0035, the template cites ADR-0050. No debt marker was added. CICD-04 is satisfied; the seven-day cooldown is
unchanged in every compared row.

## Claims of the first run, still valid

#201 merged nine minutes after it was opened (01:33:27Z to 01:42:27Z on 2026-12-18); Renovate 45.44.5 exports
`cancelPlatformAutomerge` and nothing calls it; the Sentry finding was shown for plugin 0.10.1, and only the summary of
quick task 261126-pf1 asked for a later look.

## Not checked

- The lint halves and the Gradle checks on `b5747daa` (they run in the orchestrator's process). My `checkAdrs` run was on
  `f6defbfd`, before the edit of ADR-0050.
- The hosted Renovate, and the extract and lookup dry run that the SUMMARY reports.
- The red states that the SUMMARY reports, and its `git apply -R --check` runs.
- A digest update from a moved tag, and a `compileKotlin` failure in either form of step 3.

---

_Verified: 2026-12-31_
_Verifier: Claude (gsd-verifier)_

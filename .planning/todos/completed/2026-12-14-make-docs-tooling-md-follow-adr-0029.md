---
created: 2026-12-14T15:40:54.706Z
title: Make docs/tooling.md follow ADR-0029
area: docs
severity: minor
files:
  - docs/tooling.md
  - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
  - docs/adr/0036-one-lint-script-for-local-and-ci-runs.md
  - docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md
  - scripts/lint.sh
  - .github/workflows/ci.yml
---

## Problem

The audit of quick task 261214-ssv found that `docs/tooling.md` (about 1,260 lines) holds several procedures that other
artifacts own. The reading covered the headings of the whole file and lines 378-385, 626-716, 752-795 and 837-875.

Rule 2 (one owner, no copy):

- "The procedure in brief" (lines 778-791) restates the procedure of the skill `reconcile-knowledge`, and lines 785-786
  restate its frequency rule. The same rule sits in ADR-0004 lines 483-486.
- The Shell tests bullet of the Lint section (lines 381-385 and following) restates the Build Rule of
  `.claude/CLAUDE.md` (line 469).
- "Reviews" restates the review brief of an upstream issue draft (lines 640-645 and 696-712), owned by ADR-0013
  (amendment of 2026-12-12). Four other artifacts hold the same sentences.
- "Vendored skills" (lines 864-870) restates the update procedure of the README of `dynamic-consistency-boundaries`
  (check when Renovate proposes an Axon update, review the diff, copy the files, record the approval).

Rule 1 (one purpose): the file is the tooling inventory, and it also holds the procedures of the reviews, the knowledge
reconciliation, the skill admission and the upstream pull request review (headings at lines 626, 752, 796, 979 and
1018). They change when the process changes, not when a tool changes.

## Solution

After ADR-0029 merges, in its own change: keep in the file the tools, their versions, their commands and the check each
one has. Move each procedure to its owner (the skill, the ADR or the README) and leave a pointer, or move the procedure
sections into a page of their own when no other owner exists. Review the change with the review question of ADR-0029,
and read the whole file for that review, because this audit read parts of it.

## Full-read audit findings (2026-12-14)

The full read of the ADRs found more restatements in `docs/tooling.md` of rules that an ADR owns. Replace each with a
citation of the owner:

- lines 289-290 restate ADR-0018:303-304 (a new module adds its build directory to `qodana.yaml`);
- lines 308-310 restate ADR-0018:262-266 (a suppression uses the id of the reporting tool, both ids where both report);
- lines 861-874 restate ADR-0014:108-112 and 139-142 (no Renovate manager for vendored skills) and lines 865-870 the
  update steps that the DCB skill's README owns;
- lines 896-899 restate ADR-0014:115-117 (the spike findings skill and the ADRs win over a vendored skill);
- lines 905-916 hold the review criteria for third-party skills that ADR-0014:76-78 also lists; keep one owner;
- lines 541-566 restate the doctor rules of ADR-0011:70-83 without citing it (keep only the current check inventory and
  the usage);
- lines 491-505 restate the Vale scope, severity and governance of ADR-0019:53-94;
- lines 662-668 restate the Codex setup rules that ADR-0004:461-470 also states (choose one owner, see the ADR-0004
  todo);
- lines 705-709, 736-739 and 1077-1079 restate ADR-0013's meaning criterion, findings-only clarity rule and local
  CodeRabbit rule;
- lines 754-755 and 785-786 restate the knowledge-routing rule that ADR-0004:484-486 and the `reconcile-knowledge` skill
  also state.

## Restatements found by quick task 261216-gi1

The ADR-0029 splits of ADR-0001 and ADR-0003 left these copies of moved rules. The fix replaces each with a citation of
its owner:

- `docs/tooling.md:324-353`, the decision text of the section Lint (the script holds every check of the Lint job so the
  local run and the job cannot drift apart; the job runs it in two workflow steps, with the job token in the `zizmor`
  step alone). The owner is ADR-0036, and the token rule stays with ADR-0001. The step list, the fallbacks and the
  invocations stay on the page, because ADR-0036 cites the section for them.
- `docs/tooling.md:1276-1288`, the bullet Branch protection (the ruleset settings, the consequence for a required check
  that cannot pass, the Scorecard tier reasoning and the apply step). The owner is ADR-0037.
- `scripts/lint.sh:3-4` and `scripts/lint.sh:11-13`, the header (one script for the Lint job and the local run, the two
  workflow steps and the token). The owner is ADR-0036. It is a governed path, so the change needs the
  `governance-approved` label.
- `.github/workflows/ci.yml:476-480`, the comment above the two lint steps (the two steps, the test that keeps their
  union equal to the step list, the token in the `zizmor` step alone). The owner is ADR-0036. It is a governed path, so
  the change needs the `governance-approved` label.

## Outcome

2026-12-16, quick task 261216-nee: `docs/tooling.md` cites the owner of each decision it used to restate and keeps its
commands, inventories, tool-table rows, check descriptions and every heading. Owners now cited: ADR-0033 for the TestKit
suite runs; ADR-0035 for the overlap of detekt with Qodana, the four rules that repeat compiler warnings, the
SAM-with-receiver coding rule and the design of the stale-suppression gate; ADR-0018 for the Qodana profile, the one
mechanism per annotation, the settings schema, the IDE parity and import, the exclude list and the wrapper freshness;
ADR-0041 for the plugin pin, the GSD pin and the governed `scripts/lint.sh`; ADR-0036 for the one shared lint script and
the two workflow steps; ADR-0028 for the `claude-md` design; ADR-0029 for the direction of a link; the Build Rules of
`.claude/CLAUDE.md` for the shell-test rule; ADR-0019 for the scope, severity, governance and language of the prose
gates; ADR-0034 for the doctor rules; ADR-0014 for the MCP servers, the skills, the vendored skills and the tracked
files; ADR-0030 for the reviews, the issue-draft brief and the local CodeRabbit review; ADR-0004 for the Codex decision,
the AGENTS.md rules and what leaves the machine; ADR-0044, by its plain ID, for the meaning criterion and the
findings-only rule; ADR-0032 for the knowledge reconciliation; the Update section of the README of the DCB skill for
its update steps; ADR-0043 for the interim exception of the project skills; ADR-0037 for the ruleset settings. The three
anchors into ADR-0018 that went stale when its detekt sections moved to ADR-0035 now point at ADR-0035, and every
anchor of the page resolves. The header of `scripts/lint.sh` and the comment above the zizmor step of
`.github/workflows/ci.yml` cite ADR-0036 for the two-step shape and the token, in comment text only. The sections
Reviews, Knowledge reconciliation, Claude Code skills and Upstream pull request review stay on the page and no heading
changes, because after the citations they hold only tool usage, setup, checks and the lists that ADR-0004 and ADR-0014
assign to the page, and other artifacts cite the sections by name (D-A1, D-A8). Rules that no owner states stay on the
page as findings. The SUMMARY of the task lists every citation and every finding. Both governed files need the
`governance-approved` label.

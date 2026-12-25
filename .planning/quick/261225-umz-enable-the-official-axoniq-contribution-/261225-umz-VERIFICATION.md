---
phase: quick-261225-umz
verified: 2026-12-25T16:24:41Z
status: passed
score: 9/9 must-haves verified
covered_files:
  - ".claude/CLAUDE.md"
  - ".claude/settings.json"
  - ".claude/skills/contribute-to-axoniq/SKILL.md"
  - ".claude/skills/upstream-contribution/SKILL.md"
  - ".gitignore"
  - ".planning/codebase/INTEGRATIONS.md"
  - ".planning/notes/2026-12-20-full-work-plan-to-phase-4.md"
  - ".planning/quick/261225-umz-enable-the-official-axoniq-contribution-/261225-umz-PLAN.md"
  - ".planning/quick/261225-umz-enable-the-official-axoniq-contribution-/261225-umz-SUMMARY.md"
  - ".planning/todos/pending/2026-12-20-rename-docs-quick-start-md-to-docs-local-runtime-md.md"
  - ".planning/todos/pending/2026-12-24-write-down-the-qodana-procedure-for-upstream-clones.md"
  - "docs/adr/0014-claude-code-skills-and-mcp-servers.md"
  - "docs/adr/0030-upstream-publication-after-reviews-and-approval.md"
  - "docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md"
  - "docs/agent-skills-survey.md"
  - "docs/quick-start.md"
  - "docs/tooling.md"
  - "governance/unmapped-skills.txt"
  - "scripts/doctor.sh"
covered_digest: "v4:sha256:6388e2f42b64997b2ac0a7778ffeb27ac7b6befbfd382fc3fb0910bc7739f7c5"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: passed
  previous_score: 9/9
  gaps_closed: []
  gaps_remaining: []
  regressions: []
---

# Quick Task 261225-umz: Axoniq contribution plugin and skill, Verification Report

**Task goal:** an agent that prepares, reviews or answers work in an AxonIQ repository follows Axon's own contribution
rules.
**Verified:** 2026-12-25T16:24:41Z, at HEAD `4f39fa6b`
**Status:** passed
**Re-verification:** Yes, of the change `64e41795..4f39fa6b` only, which fixes the warnings and notes of the first pass

## Goal Achievement

### Observable Truths

| # | Truth (PLAN must_haves) | Status | Evidence |
| - | ----------------------- | ------ | -------- |
| 1 | Plugin enabled at the unchanged pin; a real install makes the doctor report 3 plugins | VERIFIED | `.claude/settings.json` has 3 `enabledPlugins`, `ref` is `59e7beb6...bdece`; the pinned marketplace lists the plugin (1.4.2, four skills); the doctor in L prints the one expected `claude-plugins` warning with the install command. The scratch install was not repeated; the SUMMARY shows its full doctor line |
| 2 | Tooling, quick start, survey, ADR-0014 and INTEGRATIONS agree; `axoniq-migration` stays rejected; no "two plugins" | VERIFIED | Diffs read; `git grep` finds no live "both/two plugins" text (only the debug record, `scripts/test-doctor.sh` test data and ADR-0014 "the first two plugins", which is historical) |
| 3 | ADR-0030 decides the skill comes first, with reason and scope; step 1 carries it out | VERIFIED | ADR-0030 "Pull requests", considered option, Confirmation and update note; `upstream-contribution` step 1. The reason matches the target: mocks rule in `AGENTS.md:100`, voice in `docs/AGENTS.md:352`, `max_line_length = 120` |
| 4 | `upstream-contribution` holds the shape once and nothing AxonIQ-only | VERIFIED | Section "The skill of an upstream project"; `axon_code_style`, `Project_Default`, `discuss.axoniq` and "CLA bot" are gone. The list now holds the inspection profile path that step 5 expects |
| 5 | An agent finds the tracked skill with its parts | VERIFIED | Tracked, in the generated CLAUDE.md table; holds rules of the target first, official skill table, CLA, checks, remarks, release notes |
| 6 | The line-length check reports every added line over the limit; at `4cb5d3e673` two Java and six AsciiDoc lines | VERIFIED | The `perl` block of `4f39fa6b`, extracted from the written skill and run in an own clone in bash and zsh: Java `:477: 123` and `:480: 121`, AsciiDoc 6 lines. Planted non-ASCII lines of 121 characters are reported in Java, Kotlin and AsciiDoc, those of 120 characters in Java and Kotlin are not, and a planted `++` line is reported |
| 7 | Every command block ran; every quote is real | VERIFIED | 8 of 8 quotes match `html_url` and body through `gh api`; setup and line-length blocks repeated; all seven blocks pass `bash -n` and `zsh -n`. Formatter, Javadoc, samples, tests and Antora are judged on the SUMMARY, whose output is specific |
| 8 | Work plan: U4 retargeted, UG9 added, UG2/UG6/UG7 depend on it, 79 units | VERIFIED | 79 unit headings (65 Quick, 6 Batch, 8 other); stage table sums to 79 units and 66.1M; three "Depends on" lines name UG9 |
| 9 | The seven steps of `add-project-skill` in one commit; full lint passes | VERIFIED | `78574c1f` holds `.gitignore`, ADR-0043, unmapped list, regenerated CLAUDE.md and the skill; lint 18 of 18 on `64e41795` |

**Score:** 9/9 truths verified (0 present, behavior-unverified)

### Required Artifacts and Key Links

`verify.artifacts`: 7 of 7 passed. `verify.key-links`: 4 of 4 verified. Data-flow trace: not applicable (no runtime
data).

### Behavioral Spot-Checks and Commands

| Command (in L unless said) | Commit | Result |
| -------------------------- | ------ | ------ |
| `mise x -- scripts/lint.sh` | `64e41795` | `lint summary: 18 steps, 18 passed, 0 failed, 0 skipped, 0 partial`, rc 0. The `claude-md` step printed "no GSD installation in this checkout, using the GSD of the main checkout" and passed (7 sections equal, GSD 1.25.0) |
| `scripts/test-doctor.sh` (beside the lint) | `64e41795` | `443 passed, 0 failed`, rc 0 |
| `./gradlew checkAdrs checkToolingInventory checkClaudeAskRules spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest` | `64e41795` | `BUILD SUCCESSFUL`, rc 0 (several tasks up to date or from cache) |
| `scripts/doctor.sh` | `64e41795` | one `claude-plugins` warning for the new plugin; summary 13 ok, 5 warn, 1 fail, 1 skip |
| Quote comparison through `gh api` | `64e41795` | 8 quotes, 8 links, all `true true` |
| `mise x -- scripts/lint.sh vale typos` | `4f39fa6b` | `2 steps, 2 passed`; Vale 0 errors, 3 `Google.FirstPerson` warnings at `docs/agent-skills-survey.md:559-560` |
| Line-length block, own clone at `4cb5d3e673` | `4f39fa6b` | two Java and six AsciiDoc lines; with planted non-ASCII lines only those over 120 characters are added |

`4f39fa6b` changes two skills and one todo, so the full lint and the Gradle checks were not repeated; the orchestrator
runs the full lint before the push. The quotes and the frontmatter description of the skill are unchanged.

The author's working copy `/Users/afanasyev/.cache/af-5326/wt` was only read: `HEAD` `4cb5d3e673` and the same six ` M`
lines. The own clones were removed. No probes are declared. Qodana belongs to the orchestrator.

### Requirements Coverage

| Requirement | Status | Evidence |
| ----------- | ------ | -------- |
| AIDEV-01 | SATISFIED | plugin approved, pinned, recorded in tooling, survey and ADR-0014 |
| AIDEV-03 | SATISFIED | project skill tracked, admitted in ADR-0043, listed as unmapped |
| UPS-03 | SATISFIED | ADR-0030 rule and the first pull request step |

### Anti-Patterns and Warnings

No `TBD`, `FIXME` or `XXX` marker is added. No blocker and no open warning.

Findings of the first pass at `64e41795`, all closed:

| # | Finding | Closed by |
| - | ------- | --------- |
| W1 | The line-length block counted bytes, so a non-ASCII line under the limit was reported | `4f39fa6b`: `perl -CS` counts characters; proven with planted lines |
| W2 | The list of what a project skill holds lacked the inspection profile path; step 4 presumed line-length and formatter checks | `4f39fa6b`: the path is in the list; step 4 says "style checks" |
| I1 | The skill's reading list did not name the skills of the target | `4f39fa6b`: the list names the covering skill in `.claude/skills/` |
| I2 | The Qodana todo did not name `contribute-to-axoniq` | `4f39fa6b`: step 1 of the todo sends what only concerns AxonIQ there |
| I3 | The SUMMARY described the CLA overlap as open | SUMMARY (uncommitted) says that `0e07de2e` removed it |

Left as information:

- `.claude/skills/upstream-contribution/SKILL.md` asks that the official agent guidance of a project be reviewed under
  ADR-0014 before it is used. The new reading bullet of `contribute-to-axoniq` sends the reader to a skill of the target
  and records no such review, as is also the case for its `AGENTS.md` files and rules.

### ADR-0029 review questions

`contribute-to-axoniq`, `upstream-contribution`, ADR-0030 and the changed todo answer yes to the four questions. The
link direction holds: nothing in the general skill names the AxonIQ skill; `link-cycles` found no cycle at `64e41795`,
and the change adds no link between artifacts in the skills (the todo is a record). No second copy of the
release-notes, CLA or line-limit rules was found outside the task's files.

### Human Verification Required

None for the must-haves. The clarity of the new texts is the author's to confirm (ADR-0044) at the approval of the pull
request; no model judged it here.

### Step after the merge (planned, not a gap)

In the main checkout run `claude plugin install axoniq-framework-contribution@axoniq --scope project`, reload the
plugins and see `scripts/doctor.sh` report 3 installed plugins.

---

_Verified: 2026-12-25T16:24:41Z_
_Verifier: Claude (gsd-verifier)_

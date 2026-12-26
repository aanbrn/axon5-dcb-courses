---
phase: quick-261226-c7m
verified: 2026-12-26T03:59:07Z
status: passed
score: 10/10 must-haves verified
covered_files:
  [
    ".claude/CLAUDE.md",
    ".claude/skills/contribute-to-axoniq/SKILL.md",
    ".claude/skills/contribute-to-gsd-core/SKILL.md",
    ".claude/skills/upstream-contribution/SKILL.md",
    ".gitignore",
    ".planning/notes/2026-12-20-full-work-plan-to-phase-4.md",
    ".planning/quick/261226-c7m-give-the-work-on-gsd-core-its-own-projec/261226-c7m-PLAN.md",
    ".planning/quick/261226-c7m-give-the-work-on-gsd-core-its-own-projec/261226-c7m-SUMMARY.md",
    "docs/adr/0030-upstream-publication-after-reviews-and-approval.md",
    "docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md",
    "governance/unmapped-skills.txt",
  ]
covered_digest: "v4:sha256:244f6eafb79af86a544005dd52f47a50a4fc4f8cb40c4a7a2e0df8dc9594e517"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: human_needed
  previous_score: 10/10
  gaps_closed: []
  gaps_remaining: []
  regressions: []
---

# Quick task 261226-c7m: Verification Report

**Task goal:** work on open-gsd/gsd-core starts from the project skill `contribute-to-gsd-core`, true against the target
and copying no rule of it; ADR-0030 decides the precedence of the target's rules and the refresh; both project skills
carry a refresh note; the skill is registered in full; the work plan follows.
**Verified:** 2026-12-26T03:59:07Z, at commit 6b1bacb2
**Status:** passed
**Re-verification:** Yes, after the fix commit 6b1bacb2. It had no gaps to close; it answers W1, W5, I2 and I6.

All must-haves hold in the tree. No blocker was found.

## Observable Truths

| #   | Truth                                                                          | Status   | Evidence |
| --- | ------------------------------------------------------------------------------ | -------- | -------- |
| 1   | Tracked skill whose first screen names the gates, each with a source           | VERIFIED | `git ls-files` lists it; five gates in the first 34 lines; quoted and cited text checked at f1a446b1f |
| 2   | Says where the target's rules are and that they win; names the agent guidance; copies no rule | VERIFIED | Section "Read the rules of the target first"; no passage of the target is copied; one-line restatements stay (W2) |
| 3   | ADR-0030 decides the precedence; both skills cite it; steps give way           | VERIFIED | ADR-0030 paragraph "In the repository of an upstream project"; "A step of this skill gives way to a rule of the target on the terms of ADR-0030" in "Start here" (I7) |
| 4   | Every command block ran at f1a446b1f; outputs in SUMMARY; full suite passed    | VERIFIED | SUMMARY table; `result` says `exit 0`; `suite.log` sums 81027 tests, 80561 pass, 0 fail, no `not ok` line (I3, I4) |
| 5   | Every quote stands behind its link; every cited section exists                 | VERIFIED | 24 quotes and 12 sections checked again at 6b1bacb2; all 16 gsd-core quotes read in context (I5) |
| 6   | The `GSD_EMITTED_BASE` paragraph stands in the new skill only                  | VERIFIED | `git grep -l` over `.claude/skills` returns that file only |
| 7   | ADR-0030 decides the refresh with reason and date; step 1 holds the procedure  | VERIFIED | ADR-0030 part Pull requests; step 1 of the pull request steps, which now names the clone |
| 8   | Both project skills carry a refresh note                                       | VERIFIED | Both notes present; `compare` gives `behind_by` 0 for both commits (I1) |
| 9   | The seven steps of `add-project-skill` are done; lint and `checkAdrs` pass     | VERIFIED | `.gitignore`, ADR-0043 (five places), unmapped list, generated row; lint 17/17 with shell tests skipped; `checkAdrs` passes |
| 10  | Work plan marks UG9 done, says what UG7 starts from and what U4 takes in       | VERIFIED | Heading of UG9, bullets of UG7 and U4; #7297 carries `approved-enhancement`; the study file exists; units stay 79 |

**Score:** 10/10 truths verified (0 behavior-unverified)

## Artifacts and Key Links

`verify.artifacts`: 7/7 passed. `verify.key-links`: 4/4 verified. No debt marker was added.

## The fix commit 6b1bacb2

| Finding | Fix | True | Complete |
| ------- | --- | ---- | -------- |
| W1 | "Start here" says only that a step gives way on the terms of ADR-0030; the list of what a skill holds says the target's rules "win on the terms of ADR-0030" | yes | yes; `contribute-to-axoniq` follows in U4 (W4) |
| W5 | "Never rewrite a pushed branch of this repository" in the Working Rules of `.claude/CLAUDE.md` | yes, it matches ADR-0030; the line is outside the generated sections and `claude-md` passes | yes; no other tracked rule or permission forbids the force-push upstream |
| I2 | Gate 4 says to rebase onto the `next` of the upstream, not of the fork | yes | yes |
| I6 | Step 1 says "In a clone outside this repository, fetch the default branch of the upstream" | yes | yes |

## Checks run by the verifier at 6b1bacb2

| Check | Result |
| ----- | ------ |
| Task 1 automated check (quotes, sections, gate literals, owner, 10 lint steps) | rc 0 |
| Task 2 greps, recorded suite, `behind_by` | all ok but one grep, whose sentence the W1 fix replaced (I7) |
| `mise x -- scripts/lint.sh --skip shell-tests-and-isolation` | 17 passed, 0 failed |
| `mise x -- ./gradlew spotlessCheck checkAdrs --console=plain` | BUILD SUCCESSFUL |

Carried over from the first run at 896f929c, on inputs the fix does not touch: both `architectureTest` suites, the
probe of the changeset and documentation lints in a throwaway clone (the lagging-`next` sentence included), the
skill's claims about the target, the files the AxonIQ skill names at 8f1497e83, and the clean state of
`/Users/afanasyev/.cache/gsd-7297/repo`.

Not run: the full suite (read from the record), the shell tests of the lint (the fix changes no script), and the blocks
`npm ci`, one test file, `lint:ci`, `regen:derived` and the pull request view.

## Requirements Coverage

| Requirement | Status    | Evidence |
| ----------- | --------- | -------- |
| AIDEV-03    | SATISFIED | the skill is tracked by name; `claude-tracking` passes |
| UPS-03      | SATISFIED | the approval gate is unchanged and stated to stand above the target's rules |

## Review questions of ADR-0029, whole artifacts

Questions: 1 one purpose, 2 one owner per rule, 3 one-way links, 4 name states the purpose.

| Artifact | 1 | 2 | 3 | 4 |
| -------- | - | - | - | - |
| `contribute-to-gsd-core` | yes | partly (W2) | yes | yes |
| `upstream-contribution` | yes | yes | yes | yes |
| `contribute-to-axoniq` | yes | partly (W4) | yes | yes |
| ADR-0030 | strained (W3) | yes | yes | partly (W3) |
| ADR-0043 | yes | yes (entry reasons are a record's citations) | yes | yes |
| `governance/unmapped-skills.txt` | yes | yes | yes | yes |
| `.gitignore` | yes | yes | yes | yes |
| `.claude/CLAUDE.md` | yes | yes | yes | yes |
| work plan note | yes | yes (planning record) | yes | yes |

## Findings

No blocker. The dispositions below are the orchestrator's; none is an override of a must-have.

### Warnings that stay

- **W2. `contribute-to-gsd-core` restates rules of the target** (the three labels, the rebase, the worktree rule, the
  full read of `CONTEXT.md`, "Never touch"). Disposition: stays. Each line is cited, the gates are what orders the work,
  and the refresh before every pull request keeps them current.
- **W3. ADR-0030 holds a rule that its title does not state** (the precedence of the target's rules, under part "Pull
  requests", with no considered option). Disposition: stays. The task goal names ADR-0030 as the owner of the rule, next
  to the approval gate that it limits.
- **W4. `contribute-to-axoniq` contradicts the new decision** in its release-notes section and its precedence sentence.
  Disposition: the next quick task, U4 of the work plan, which records both points.

### Closed by 6b1bacb2

W1, W5, I2 and I6 (table above).

### Info

- **I1.** `next` of the target was one commit past the noted f1a446b1f (2372d1702, 2026-12-26T02:43Z). The note is true
  as written, and the refresh before UG7 picks the commit up.
- **I3.** The recorded full suite ran on the unmodified base commit, so the attribution gate measured an empty range.
- **I4.** The runs of the other blocks rest on the SUMMARY's verdict table. `gh pr view` used GraphQL, a read.
- **I5.** Under "Renew the self-test report", the quote of #5550 carries the rule and the quote of #7211 its condition
  (a passing full suite). Disposition: stays.
- **I7.** The automated check of task 2 in the PLAN now fails on one literal, "gives way too when the target decides
  something differently", because the W1 fix replaced that sentence. Truth 3 still holds.
- **I8.** The SUMMARY predates 6b1bacb2: it lists two task commits and says the skill texts equal the PLAN's ("Texts:
  none"). Both skills and `.claude/CLAUDE.md` have changed since. It is a covered file of this report, so an edit of it
  makes the fingerprint stale until it is computed again.

## Advisory (New Scope, Unevidenced)

None.

## Human Verification

N/A. The task is tooling and documentation with no user-facing element, no behavior-dependent truth and no abstained
truth, so the infrastructure scoping of `verifier-phase-gates.md` (Step 8) applies. The first report said
`human_needed` for the author's reading of the texts; it had not applied that rule.

The author's reading of the new skill and of the two paragraphs of ADR-0030 (ADR-0043 Confirmation, ADR-0044) happens
at the approval of the pull request, which changes a governed path and cannot merge without the author's label. This
report does not judge clarity.

---

_Verified: 2026-12-26T03:59:07Z_
_Verifier: Claude (gsd-verifier)_

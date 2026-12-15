---
phase: quick-261215-fy2
plan: 01
subsystem: tooling
tags: [codex, review, gsd, model-comparison]

requires: []
provides:
  - "Answer key of two review cases with known defects, committed before any Codex run"
  - "Decision document comparing Astra 6.3 and Sol 6.2 as the independent Codex reviewer, with the pre-committed rule applied"
  - "Measured Codex CLI input limit of 1,048,576 characters per request"
affects: [docs/tooling.md Reviews, .planning/config.json review.models.codex, phase 4 plan reviews]

actuals:
  tokens: 10040
  tasks: 3
  commits: 4
plan_head_before: d6bb7192a33b0470dcf0b8f8f9bcee66df995ef5
plan_head_after: cbe0d1a2a150df6f2af4d1242f59965357e5384d

tech-stack:
  added: []
  patterns:
    - "Model comparison with an answer key committed before the runs, one prompt file per case, sequential runs"

key-files:
  created:
    - .planning/quick/261215-fy2-compare-astra-6-3-and-sol-6-2-as-the-ind/261215-fy2-ANSWER-KEY.md
    - .planning/quick/261215-fy2-compare-astra-6-3-and-sol-6-2-as-the-ind/261215-fy2-REPORT.md
  modified: []

key-decisions:
  - "Keep Sol 6.2 as the independent Codex reviewer: the pre-committed rule gives no clear difference (Sol 6 of 6, Astra 5 of 6; precision 0.89 against 0.80)"
  - "The Codex CLI refuses any request above 1,048,576 characters (about 262,000 tokens by GSD's chars/4 estimate), below the 325,000-token cap docs/tooling.md names for Sol"

patterns-established:
  - "Detached worktrees share the clone's refs: a review case must not live in a clone whose branches hold the fix"

requirements-completed: [AIDEV-05, UPS-03]

coverage:
  - id: D1
    description: "Answer key K1, K2-1 to K2-5, counting rules and decision rule, committed before the first run"
    requirement: AIDEV-05
    verification:
      - kind: other
        ref: "test $(git log --diff-filter=A -1 --format=%ct -- <key>) -lt <c1-sol start in runs.tsv> (1797310118 < 1797310157)"
        status: pass
    human_judgment: false
  - id: D2
    description: "Four review runs and one probe with the second-opinion command, only --model changed, scored against the key"
    requirement: AIDEV-05
    verification:
      - kind: other
        ref: "runs.tsv: c1-sol, c1-astra, c2-astra, c2-sol exit 0; log headers name model, sandbox read-only, effort high"
        status: pass
    human_judgment: true
    rationale: "The verdicts real, noise and unclear and two partial credits are the executor's judgment; the author reads the report"
  - id: D3
    description: "Report with the recommendation, the window result and the switch-task scope; no configuration changed"
    requirement: UPS-03
    verification:
      - kind: other
        ref: "git diff --quiet 77c6b7ac HEAD -- .planning/config.json docs/tooling.md AGENTS.md; codex config sha256 before = after; mise x -- scripts/lint.sh"
        status: pass
    human_judgment: true
    rationale: "A decision document: the review stage (fresh agent on Opus, Codex fact and reader pass) and the author's reading follow"

duration: 38min
completed: 2026-12-15
status: complete
---

# Quick Task 261215-fy2: Astra 6.3 against Sol 6.2 as the independent Codex reviewer Summary

**Keep Sol 6.2: on two pull requests with known defects Sol scored 6 of 6 and Astra 5 of 6 with lower precision (0.89 against 0.80), which the pre-committed rule calls no clear difference; the window probe hit the Codex CLI's 1,048,576-character input limit before it reached the model.**

## Performance

- **Duration:** about 38 min
- **Started:** 2026-12-15T04:47:51Z
- **Completed:** 2026-12-15T05:25:10Z
- **Tasks:** 3 of 3
- **Files modified:** 2 (both created)

## Accomplishments

- Answer key committed at 04:48:38Z, before the first run at 04:49:17Z.
- Five scored runs: c1-sol (K1 found), c1-astra (K1 partial), c2-astra (4.5 of 5), c2-sol (5 of 5), c2-sol-0, the Sol
  review of 2026-12-15 (4.5 of 5). Spread check: the two Sol runs on case 2 differ by 0.5, as much as Astra and Sol.
- Probe: `probe-astra` with `model_context_window=872000` on 1,506,359 bytes exited 1 in 2 s with
  `Input exceeds the maximum length of 1048576 characters` (`input_too_large`); no tokens used, not repeated (size error
  is the result by the plan).
- Report with the results table, the rule arithmetic, the cap table, options with costs and the scope of a separate
  switch task.

## Task Commits

1. **Task 1 (tracer): answer key** - `f4342210` (docs)
2. **Task 1: case 1 runs and scoring** - `fea39ff4` (docs)
3. **Task 2: case 2, the probe, cleanup** - `076f7025` (docs)
4. **Task 3: recommendation** - `cbe0d1a2` (docs)

## Outcome of the decision rule

- Score: Sol 6 (1 + 5), Astra 5 (0.5 + 4.5). Precision: Sol 17/19 = 0.89, Astra 28/35 = 0.80.
- No clear difference (Astra 1 below; the threshold is 1.5), so the rule recommends keeping Sol.
- Judgment calls named in the report: c1-astra 23 as K1 partial (scored 0, the outcome becomes clearly worse); Sol's K1
  came after it read the fix `23837dfeb` from a branch of the clone (without it, Sol 5 and Astra 5). The recommendation
  is the same in every variant.

## Review stage for the orchestrator

The report is a decision document that puts options to the author, so `docs/tooling.md` "Reviews" asks for the
fresh-agent review on Opus and the Codex second opinion, each with a fact pass and a reader pass (`<planning_gates>` of
the plan). The executor ran none of them. The author reads the report after that stage.

## Decisions Made

- Scoring consistency: a finding that asks only for a test of Gradle's convention precedence, or repeats a preference
  the author declined in the UP-0035 reviews, is noise in every run.
- c2-sol-0's metrics come from `rev-8yf/fact-codex.log` (tokens) and the modification times of its prompt and output
  (about 512 s), marked approximate; its exit status was not recorded.

## Deviations from Plan

### Corrections and findings

**1. [Rule 1 - Bug] Answer-key evidence pointer of K2-4 corrected while transcribing**
- **Found during:** Task 1, step 2
- **Issue:** The plan says `L/e2e-*.log` print `openjdk version "25.0.5.1"`. Only `e2e-kgp25.log`,
  `e2e-kgp25-cli-alpha7.log` and `e2e-reverse.log` do; the two `e2e-kgp21*.log` files print no JDK line.
- **Fix:** The key names the three files and says the two kgp21 logs print no JDK line. The defect and its rule are
  unchanged.
- **Committed in:** `f4342210`

**2. [Rule 1 - Method] Detached worktrees exposed the clones' branches to the reviewers**
- **Found during:** Task 1, scoring of c1-sol
- **Issue:** `git worktree add --detach` shares all refs of the clone. Sol listed the branches on case 1, read
  `fix/7037-link-imports-from-output-dir` and its fix `23837dfeb`, and links it in its K1 finding. Astra listed the
  branches but did not open the fix. On case 2 neither run looked at the amended commit `a0e5d001b7`.
- **Fix:** Kept the planned setup so both models saw the same environment and case 2 matched c2-sol-0's; checked every
  log for access to the later commits and named the effect next to the verdict and under "How the comparison ran"
  (without the K1 credit, Sol and Astra both score 5: still no clear difference).
- **Committed in:** `fea39ff4`, `cbe0d1a2`

**3. [Rule 3 - Result] The probe stopped at the CLI input limit, not at the model window**
- **Found during:** Task 2, step 6
- **Issue:** The Codex CLI refuses any request above 1,048,576 characters, so a 1.5 MB prompt cannot test a raised
  window; the plan's minimum of 1,500,000 bytes is above that limit.
- **Fix:** None by design: a size error is the result and is not repeated. The report gives the limit, its effect on
  the GSD caps of both models, and names a probe under 1,048,576 characters and above Astra's default window as the
  way to measure the raised window.

**4. [Report] Precision of a later claim corrected before the final commit**
- **Found during:** Task 2
- **Issue:** The Task 1 reason of c1-astra 23 said scoring it 0 would not change the outcome; with case 2 scored, it
  moves the outcome to clearly worse.
- **Fix:** The reason now says so, and the recommendation stays the same.
- **Committed in:** `076f7025`

---

**Total deviations:** 4 (1 key pointer correction, 1 method finding, 1 probe result, 1 report correction)
**Impact on plan:** None on the recommendation; the method finding and the probe result are named in the report.

State check (`fy2/state.txt`): both clones match their `before-` lines (HEAD, branch, clean, worktree count, detekt
remote-tracking ref), both worktrees had an empty status after the runs and were removed, and `~/.codex/config.toml`
has the same sha256 before and after. No deviation.

## Issues Encountered

- Long Bash waits move to the background after 180 s; the runs were started in the background one at a time and
  awaited before the next started.

## Known Stubs

None.

## Next Phase Readiness

- The author decides after the review stage; a switch, if chosen, is a separate GSD task (`review.models.codex`,
  `review.context_window_tokens.codex`, the two `codex exec` commands and the cap sentences of `docs/tooling.md`).
- Separate from the choice: the 325,000-token cap sentence of `docs/tooling.md` overstates what a Codex review can take,
  because the CLI refuses requests above 1,048,576 characters.

## Self-Check: PASSED

- FOUND: `261215-fy2-ANSWER-KEY.md`, `261215-fy2-REPORT.md`
- FOUND in history: `f4342210`, `fea39ff4`, `076f7025`, `cbe0d1a2`
- Plan verification: key-first gate, two successful runs per case, log headers (6), no widening option in the script
  (0), both sentences in the case-1 prompt, report row gates (c1: 2, c2 and probe: 4), clone guards unchanged, worktrees
  removed, six report sections, configuration unchanged, `scripts/lint.sh` 14 of 14 steps passed.

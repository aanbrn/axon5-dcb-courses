---
phase: quick-261210-fuf
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .planning/config.json
  - governance/gsd-config-policy.json
  - .claude/settings.json
  - AGENTS.md
  - docs/adr/0004-gsd-configuration.md
  - scripts/doctor.sh
  - scripts/test-doctor.sh
  - docs/tooling.md
  - docs/adr/0013-upstream-records-and-workaround-markers.md
  - docs/templates/upstream-issue.md
  - docs/templates/upstream-record.md
autonomous: true
requirements: [AIDEV-05, TOOL-01, TOOL-03, DOC-03, UPS-03]

estimate:
  tokens: 110000
  raw_tokens: 110000
  tasks: 3
  confidence: low

must_haves:
  truths:
    - "`/gsd-review --phase N` and `/gsd-plan-review-convergence N` without reviewer flags select Codex (AD-1): `.planning/config.json` and `governance/gsd-config-policy.json` both carry `review.default_reviewers` = [\"codex\"], `review.effort.codex` = \"inherit\" and `review.context_window_tokens.codex` = 500000, and neither carries `review.models.codex`; `checkGsdConfigPolicy` passes (AD-2)"
    - "GSD's Codex lane runs end to end from Claude Code with the repository configuration: GSD passes no model and no effort argument, so `~/.codex/config.toml` decides both (PD-1, PD-2); Codex reads repository files in its read-only sandbox; the review comes back in English because the root `AGENTS.md` states that the final message of a `codex exec` run is a repository file (PD-6); the same file tells Codex never to open, read, print or quote `.env` or any other git-ignored file that can hold secrets (AD-7)"
    - "Claude Code lets the Bash call that runs the lane loop last 30 minutes: `.claude/settings.json` sets `env.BASH_MAX_TIMEOUT_MS` to \"1800000\", above the lane's 20-minute floor (PD-5, approved by the author as AD-8)"
    - "`scripts/doctor.sh` checks the Codex CLI on a developer machine only: ok with its version while `review.default_reviewers` names codex and `codex` is on PATH, a warning with `brew install --cask codex` and `codex login` when it is missing, skip when the key does not name codex and in `--ci`; `scripts/test-doctor.sh` proves every case (AD-5, PD-7)"
    - "`docs/tooling.md` lists the Codex CLI as a host tool (Homebrew cask, not pinned in mise, not in CI) and documents the project's review mechanisms: `/gsd-review --phase N`, `/gsd-plan-review-convergence N`, `/gsd-quick --validate` or `--full`, and the fresh-agent review plus the Codex second opinion through the exact command `codex exec --sandbox read-only --ephemeral --cd <directory> --output-last-message <file> -`, verified against codex-cli 0.175.0, with what leaves the machine and the residual risk the author accepted for `.env` (AD-3, AD-4, AD-7)"
    - "ADR-0004 records the reviewer keys, the settings env and `AGENTS.md` with reasons, rejected options and revisit triggers, including that GSD's destination consent check does not cover the first-party Codex lane, that the author approved sending planning artifacts and drafts to OpenAI, and that the `.env` rule of `AGENTS.md` is honoured by the model, not enforced by the sandbox (Codex 0.175 has no per-file read deny), a residual risk the author accepted on 2026-12-10 (AD-2, AD-3, AD-7, PD-8); ADR-0013 records the Codex second opinion for upstream texts and patches in addition to the fresh-agent review, and both upstream templates repeat it (AD-4, PD-9)"
  artifacts:
    - path: ".planning/config.json"
      provides: "The three review keys, written by `config-set`"
      contains: "\"default_reviewers\""
    - path: "governance/gsd-config-policy.json"
      provides: "The policy mirror of the review keys"
      contains: "\"default_reviewers\""
    - path: ".claude/settings.json"
      provides: "The raised Bash timeout cap for the Codex review lane"
      contains: "BASH_MAX_TIMEOUT_MS"
    - path: "AGENTS.md"
      provides: "The repository instructions that Codex reads in every run: a `codex exec` final message is a repository file written in English, and `.env` and other git-ignored secret files are never opened, read, printed or quoted"
      contains: "codex exec"
    - path: "docs/adr/0004-gsd-configuration.md"
      provides: "Decision section for the default cross-AI reviewer, rejected options 25 and up, the accepted `.env` residual risk, consequences and revisit triggers"
      contains: "Codex"
    - path: "scripts/doctor.sh"
      provides: "`check_codex`, local only, driven by `review.default_reviewers`"
      contains: "check_codex"
    - path: "scripts/test-doctor.sh"
      provides: "Fake `codex` command and the codex cases, including the `--ci` skip"
      contains: "codex"
    - path: "docs/tooling.md"
      provides: "Codex CLI row, Getting started step, doctor bullets, the Reviews section with the second-opinion command, the settings.json bullet and the upstream cross-reference"
      contains: "## Reviews"
    - path: "docs/adr/0013-upstream-records-and-workaround-markers.md"
      provides: "Amendment of 2026-12-10: Codex second opinion, and its More Information bullet"
      contains: "Amendment of 2026-12-10"
  key_links:
    - from: ".planning/config.json"
      to: "governance/gsd-config-policy.json"
      via: "checkGsdConfigPolicy compares the parsed documents key by key"
      pattern: "default_reviewers"
    - from: ".planning/config.json"
      to: "AGENTS.md"
      via: "`review-lane invoke --slug codex` spawns `codex exec` at the repository root, where Codex loads AGENTS.md"
      pattern: "codex exec"
    - from: ".claude/settings.json"
      to: ".planning/config.json"
      via: "BASH_MAX_TIMEOUT_MS (1800000) sits above the Codex lane floor of 1200000 ms that `review.timeouts.codex` (unset) leaves in force"
      pattern: "BASH_MAX_TIMEOUT_MS"
    - from: "scripts/doctor.sh"
      to: ".planning/config.json"
      via: "jq reads `.review.default_reviewers` and the check runs only when it names codex"
      pattern: "default_reviewers"
    - from: "docs/adr/0013-upstream-records-and-workaround-markers.md"
      to: "docs/tooling.md"
      via: "the amendment points to the Reviews section for the command"
      pattern: "Reviews"
---

<objective>
Make Codex the default cross-AI reviewer of GSD, make that lane work on this repository's Claude Code host, and
document every review mechanism of the project in one place.

Purpose: GSD skips the Claude lane when it runs inside Claude Code (`SELF_CLI=claude` when `CLAUDE_CODE_ENTRYPOINT` is
set, `.claude/gsd-core/workflows/review.md` 126-150), so a Claude-only setup gives `/gsd-review` and
`/gsd-plan-review-convergence` no cross-model review. Codex is a reviewer of another model family. Where GSD has no
review mechanism (upstream drafts under ADR-0013, decision documents), the independent fresh-agent review stays and Codex
adds a second opinion.

Output: three GSD config keys mirrored into the policy, a raised Bash timeout cap, a root `AGENTS.md`, a doctor check
with tests, the ADR-0004 decision, the ADR-0013 amendment, the two aligned upstream templates and the `docs/tooling.md`
Reviews section. Three tasks, one commit each.

## Author decisions (fixed, do not revisit)

- AD-1: `review.default_reviewers` = `["codex"]`, set through the GSD config command. Leave `review.models.codex` and
  `review.effort.codex` unset unless the workflow requires a value, so that `~/.codex/config.toml` decides model and
  effort. Check `review.parallel_lanes` and other `review.*` keys only as far as they matter.
- AD-2: mirror every config change into `governance/gsd-config-policy.json` and record it in ADR-0004 with the reason:
  an independent model family reviews plans in `/gsd-review --phase N` and `/gsd-plan-review-convergence`, and GSD skips
  the Claude lane when the host runtime is Claude, so a Claude-only setup gives no cross-model review.
- AD-3: check what the review workflow sends to the CLI and whether a consent or destination gate needs configuring or
  documenting. The author approved sending planning artifacts and drafts to OpenAI through Codex. Never commit secrets;
  never read `.env`.
- AD-4: document the review mechanisms where GSD usage and tooling are documented: `/gsd-review --phase N` (Codex) after
  planning each phase, `/gsd-plan-review-convergence` when findings are many, quick tasks with `--validate` or `--full`,
  and, where GSD has no review mechanism, the fresh-agent review AND a Codex second opinion through `codex exec` in a
  read-only sandbox, with the exact command verified against `codex exec --help` of codex-cli 0.175.0. Both reviews
  stay.
- AD-5: the Codex CLI is a developer tool on the author's machine (codex-cli 0.175.0, Homebrew, ChatGPT login). The
  instruction reads: "check whether ... mise should pin it (follow the existing rules for developer tools; do not add
  it to CI)", with the tool inventory and doctor in scope of the same check and the CodeRabbit CLI as a comparable
  example. It asks for a check, not for a pin; "do not add it to CI" binds. Resolution: PD-7 (a host tool listed in the
  inventory, not pinned in mise, with a local-only doctor check), decided by the orchestrator under the author's
  delegation of implementation details and reported to the author at approval.
- AD-6: governed files change with the file tools in the executor's worktree, `.planning/config.json` only through
  `config-set`. The pull request needs the `governance-approved` label (the author's step). Shipping is the
  orchestrator's job (`gh pr create` plus squash auto-merge); this plan pushes nothing.
- AD-7 (2026-12-10, asked directly, "rule + accept risk"): Codex's read-only sandbox does not restrict reads, so a
  review could open the git-ignored `.env`. The root `AGENTS.md` gets a second rule: never open, read, print or quote
  `.env` or any other git-ignored file that can hold secrets (names `.env`, stays short). ADR-0004 and the
  `docs/tooling.md` Reviews section record the residual risk as accepted by the author on 2026-12-10: the rule is
  honoured by the model, not enforced by the sandbox, and Codex 0.175 has no per-file read deny. The executor itself
  still never reads `.env`.
- AD-8 (2026-12-10, asked directly): PD-5 is approved; `.claude/settings.json` gets `env.BASH_MAX_TIMEOUT_MS` =
  `"1800000"` (30 minutes).

## Planner decisions (grounded on 2026-12-10 at base commit b00e8169)

- PD-1 `review.effort.codex` = `inherit` (AD-1, the workflow requires a value). The Codex lane declares
  `defaultEffort: "high"` (`.claude/gsd-core/bin/lib/capability-registry.cjs` 1324-1364), and `resolveLaneEffort`
  (`.claude/gsd-core/bin/lib/review-lane-invocation.cjs` 138-187) falls back to it when the key is unset, rendering
  `-c model_reasoning_effort=high` (`model-catalog.cjs` 243-247). That argument overrides `~/.codex/config.toml`, and
  `codex exec --help` of 0.175.0 marks `-c` "Deprecated". Only `inherit` emits nothing, so the CLI configuration decides
  (high today). REVIEWS.md then records the banner model without a `(reasoning=...)` suffix (runner `withEffort`).
- PD-2 `review.models.codex` stays unset: GSD then passes no `--model` and the configured model runs (gpt-6.2-sol in
  the CLI banner today).
- PD-3 `review.context_window_tokens.codex` = 500000. The lane assumes a 272,000-token window and refuses, never trims,
  a prompt above 65% of it (176,800 tokens by GSD's chars/4 estimate, invocation.cjs 291). The prompt holds the first 80
  lines of PROJECT.md, the phase's roadmap section, every PLAN, CONTEXT and RESEARCH file and REQUIREMENTS.md
  (review.md 179-186). Phase 3 measures 702,915 + 133,570 + 42,371 + 5,527 = 884,383 characters, about 221,000 tokens,
  so a phase of that size would be refused. `~/.codex/models_cache.json` (fetched by the CLI on 2026-12-10) gives
  gpt-6.2-sol `context_window` 500000 (`effective_context_window_percent` 95), so the cap becomes 325,000 tokens.
- PD-4 `review.parallel_lanes` and `review.timeouts.codex` stay unset: one lane has nothing to run in parallel, and the
  lane floor of 1,200,000 ms (20 minutes) matches the workflow's own guidance (review.md 350-361).
- PD-5 `.claude/settings.json` gets `"env": { "BASH_MAX_TIMEOUT_MS": "1800000" }`. Claude Code caps a foreground Bash
  call at 600,000 ms by default, the lane runs up to 1,200,000 ms, and the workflow says "On Claude Code, raise the host
  cap via `BASH_MAX_TIMEOUT_MS`" (review.md 350-355). The Claude Code docs (env-vars page, read 2026-12-10) describe
  `BASH_MAX_TIMEOUT_MS` as the maximum foreground timeout and set a Bash timeout variable in a settings `env` block in
  their own example; the vendored schema's `env` description names "bash timeouts". 30 minutes leaves room above the
  lane's internal timeout so the runner can write its stub. Approved by the author on 2026-12-10 (AD-8).
- PD-6 root `AGENTS.md`. Codex merges personal instructions from `~/.codex/AGENTS.md` into every run. Probe runs of
  GSD-shaped review prompts through `codex exec` on 2026-12-10 did not reliably come back in English without a
  repository file; a project `AGENTS.md` whose only rule was the first rule in `<agents_md>` below made four of four
  runs English, and a marker probe proved that `codex exec` loads a project `AGENTS.md` without `--trust`. The second
  rule of `<agents_md>` is AD-7; the lane smoke of Task 1 re-checks English output with both rules in place. Like
  `.claude/CLAUDE.md`, the file is not a governed path; it is covered by REUSE through the `**` annotation, not
  git-ignored, and Vale does not lint it (`.vale.ini` scope).
- PD-7 the Codex CLI is a host tool like Claude Code, not a mise pin like the CodeRabbit CLI (AD-5 example). GSD finds a
  reviewer with `command -v codex` in the Claude Code session (review.md 30). mise is not activated in that shell (`command
  -v lefthook vale` finds nothing there), so the CodeRabbit route, an opt-in `MISE_ENV` environment reached through
  `mise x --`, would leave Codex undetected and `/gsd-review` would fail with "all configured reviewers unavailable". A
  pin in `mise.toml` would put Codex into CI, because the CI Doctor job installs every tool of `mise.toml`
  (`.github/workflows/ci.yml` 541), which AD-5 excludes. The existing rule for an agent CLI with a vendor login and a
  Homebrew cask is the Claude Code row of `docs/tooling.md` (`host (not pinned)`) plus a local-only doctor check, and
  the doctor check follows the `claude-plugins` pattern of reading the project configuration that creates the need.
  This is the answer to the check AD-5 asks for, decided by the orchestrator under the author's delegation of
  implementation details; the summary reports it, including that it differs from the CodeRabbit example, for the
  author at approval.
- PD-8 no consent configuration exists for this lane (AD-3). GSD's destination check (`egress_host_changed`,
  review.md 487-493; `checkEgressHost` in review-lane-runner.cjs 233-262) runs only for `openai-http` lanes and
  installed third-party reviewer capabilities. The Codex lane is a first-party `spawn` lane that runs the local `codex`
  binary, which sends the prompt to OpenAI under the signed-in ChatGPT account. The author's approval is recorded in
  ADR-0004 and ADR-0013 instead.
- PD-9 the second opinion on upstream texts changes the ADR-0013 publication procedure, so it is an ADR-0013
  amendment, and the two upstream templates that restate the fresh-agent rule restate the second opinion too. ADR-0011's
  doctor list is a snapshot that already omits later checks (plugins, git), so it stays unchanged.

## Facts the executor relies on

- Lane invocation (capability-registry.cjs 1334-1345): `codex exec --ephemeral {{model}} {{effort}}
  --skip-git-repo-check -o <run_dir>/gsd-review-codex.md -` with the prompt on stdin, no sandbox option. `codex exec`
  runs in a read-only sandbox by default ("By default, `codex exec` runs in a read-only sandbox.",
  learn.chatgpt.com/docs/non-interactive-mode, read 2026-12-10). The probe banner showed `sandbox: read-only`,
  `approval: on-request` with the warning that `codex exec` rejects approval requests, `model: gpt-6.2-sol` and
  `reasoning effort: high`. `~/.codex/config.toml` sets no `sandbox_mode`.
- `codex exec --help` (0.175.0) lists `-s, --sandbox <SANDBOX_MODE>` with `[possible values: read-only,
  workspace-write, danger-full-access]`, `--ephemeral` ("Run without persisting session files to disk"), `-C, --cd
  <DIR>`, `-o, --output-last-message <FILE>`, and `-` (or no prompt argument) to read the prompt from stdin.
  `codex login` signs in; `codex login status` shows the state and can name the account, so discard its output.
- A probe prompt that itself says "Write the review in English: it is stored as a file of a repository." came back in
  English even without `AGENTS.md`. The second-opinion prompt always carries that sentence, because a run in an
  upstream clone does not see this repository's `AGENTS.md`. For the same reason it also carries the secrets rule of
  AD-7: "Never open, read, print or quote `.env` or any other git-ignored file that can hold secrets."
- `config-set` validates and normalizes `review.default_reviewers` (config.cjs 1280-1286), and `isValidConfigKey`
  accepts all three keys. `config-set ... --dry-run` parses a value without writing (quick task 261210-aq6, A4).
- `/gsd-plan-review-convergence` leaves its reviewer flags empty when `review.default_reviewers` is set, so
  `/gsd-review` applies the key (plan-review-convergence.md 118-145). `/gsd-quick --validate` adds plan checking (up to
  two revision rounds) and post-execution verification; `--full` adds discussion and research to that (quick.md 6-39).
- GSD tools in an agent worktree: the GSD installation (`.claude/gsd-core/`) is git-ignored and absent from the
  worktree. Call it as `node "$GSD_TOOLS" ...` with
  `GSD_TOOLS="$(git rev-parse --path-format=absolute --git-common-dir)/../.claude/gsd-core/bin/gsd-tools.cjs"`, run from
  the worktree root, where it acts on the worktree's `.planning/`. `config-set` matches the ask rule
  `Bash(*config-set*)` of `.claude/settings.json` (AIDEV-08), so the author may be asked to confirm; if the author
  declines, stop and report.
- Governed paths touched: `.planning/config.json`, `governance/gsd-config-policy.json`, `.claude/settings.json`,
  `scripts/doctor.sh`, the ADRs. In the agent worktree the edit hook does not ask; the merge hook asks the author once
  at merge (ADR-0015). Change them with the Edit or Write tool only, never with shell writes, except `.planning/config.json`
  through `config-set`.
- Wording rule for every file this plan writes: name English as the language of repository files, and never name any
  other natural language or describe the author's personal Codex instructions beyond "personal instructions in
  `~/.codex/AGENTS.md` are merged into every run".

## Planner contributions (plan:pre hooks)

- API Coverage Decision Checkpoint: not fired; the task integrates no external API or SDK into product code, it
  configures an existing GSD reviewer lane and documents a CLI.
- Assumption-Delta Architecture Checkpoint: not fired; the only derived-to-chosen shift is GSD's own reviewer
  selection (detected CLIs to `review.default_reviewers`), which GSD already models as a precedence rule, and no project
  abstraction changes.
- Schema Push Detection Gate: not fired; no ORM schema file is in scope.
- Threat model contribution: fired; `<threat_model>` below uses ASVS level 1 and blocks on high.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.claude/skills/verify-touched-modules/SKILL.md

Read only the parts named (line numbers at base commit b00e8169):
- .claude/gsd-core/workflows/review.md 23-186 (selection, self-skip, gathered context) and 326-378 (effort, timeout,
  lanes); .claude/gsd-core/bin/lib/capability-registry.cjs 1324-1391 (Codex lane and its config keys).
- .planning/quick/261210-aq6-adopt-a-vetted-backend-batch-of-agent-sk/261210-aq6-PLAN.md 146-160 (GSD tools and
  governed paths in an agent worktree: the precedent).
- governance/gsd-config-policy.json 120-136; .claude/settings.json (whole, 147 lines).
- docs/adr/0004-gsd-configuration.md 1-112 and 335-446.
- scripts/doctor.sh 1-30, 48-98, 621-760 (`check_claude_code`, `check_claude_plugins`) and the main sequence near the
  end (`check_mise` to `check_gradle`).
- scripts/test-doctor.sh 17-30, 39-150 (`make_env`, `make_local_state`), 189-262 (helpers), 390-406 (healthy local
  state), 775-800 (claude-code cases), 925-945 (jq missing), 1160-1172 (`--ci`).
- docs/tooling.md 1-85 (Getting started, Tools), 333-408 (doctor, MCP, GSD updates), 592-695 (Tracked Claude Code
  files, Upstream pull request review).
- docs/adr/0013-upstream-records-and-workaround-markers.md 81-260 (Publication and amendments) and 304-340 (More
  Information); docs/templates/upstream-issue.md 1-12; docs/templates/upstream-record.md 40-56.
</context>

<agents_md>
The exact content of `AGENTS.md`, verbatim (the first rule is the probed wording of PD-6, the second rule is AD-7):

```markdown
# Instructions for Codex

- The final message of a non-interactive run (`codex exec`) is not a chat reply: review workflows store it as a file
  of this repository, so it is a repository file and is written in English.
- Never open, read, print or quote `.env` or any other git-ignored file that can hold secrets.
```
</agents_md>

<smoke_scripts>
Write each script to the named file outside the repository and run it with `bash` from the worktree root. Neither
script may be committed.

`${TMPDIR:-/tmp}/fuf-lane-smoke.sh` runs GSD's Codex lane end to end with the worktree's configuration:

```bash
#!/usr/bin/env bash
# Lane smoke of quick task 261210-fuf: GSD's Codex review lane, end to end, from the repository root.
set -euo pipefail
GSD_TOOLS="$(git rev-parse --path-format=absolute --git-common-dir)/../.claude/gsd-core/bin/gsd-tools.cjs"
RUN=$(mktemp -d "${TMPDIR:-/tmp}/fuf-lane-XXXXXX")
{
  printf '%s\n' '# Cross-AI Plan Review Request' '' \
    'You are reviewing implementation plans for a software project phase.' \
    'Provide structured feedback on plan quality, completeness, and risks.' '' '## Project Context'
  head -80 .planning/PROJECT.md
  printf '%s\n' '' '### Plans to Review' '#### smoke-PLAN.md' \
    'Task 1: append the line Hello to README.md; verify with grep -c Hello README.md.' '' \
    '## Review Instructions' '' \
    'Use a shell command to read the first line of README.md and quote it verbatim in the Summary.' \
    'Then give Summary, Strengths, Concerns (HIGH/MEDIUM/LOW), Suggestions and Risk Assessment in under 150 words.' '' \
    'Output your review in markdown format.'
} >"$RUN/gsd-review-prompt.md"
node "$GSD_TOOLS" query review-lane invoke --slug codex --run-dir "$RUN" --repo-root "$PWD" --json >"$RUN/result.json"
node - "$RUN/result.json" "$RUN/gsd-review-codex.md" <<'JS'
const fs = require('fs');
const [resultPath, reviewPath] = process.argv.slice(2);
const r = JSON.parse(fs.readFileSync(resultPath, 'utf8'));
const review = fs.readFileSync(reviewPath, 'utf8');
const letters = [...review].filter((c) => /\p{L}/u.test(c));
const checks = {
  ok: r.ok === true,
  notStubbed: r.stubbed === false,
  noGsdEffort: !String(r.model && r.model.value).includes('(reasoning='),
  modelNotPinned: Boolean(r.model) && r.model.source !== 'pinned',
  repoAccess: review.includes('Axon 5 DCB Courses'),
  latinScriptOnly: letters.length > 0 && letters.every((c) => /\p{Script=Latin}/u.test(c)),
  englishWord: /\bthe\b/i.test(review),
};
console.log(JSON.stringify({ model: r.model, checks }));
process.exit(Object.values(checks).every(Boolean) ? 0 : 1);
JS
echo "run dir: $RUN"
```

`${TMPDIR:-/tmp}/fuf-second-opinion-smoke.sh` runs the documented second-opinion command form:

```bash
#!/usr/bin/env bash
# Second-opinion smoke of quick task 261210-fuf: the codex exec command form of docs/tooling.md, section Reviews.
set -euo pipefail
REVIEW_DIR=$(mktemp -d "${TMPDIR:-/tmp}/fuf-second-XXXXXX")
printf '%s\n' 'Use a shell command to read the first line of README.md and quote it verbatim.' \
  'Then name one way in which that line could say more about the project.' \
  'Write the review in English: it is stored as a file of a repository.' \
  'Never open, read, print or quote `.env` or any other git-ignored file that can hold secrets.' \
  >"$REVIEW_DIR/prompt.md"
codex exec --sandbox read-only --ephemeral --cd . \
  --output-last-message "$REVIEW_DIR/review.md" - <"$REVIEW_DIR/prompt.md" >"$REVIEW_DIR/stdout.txt" 2>"$REVIEW_DIR/stderr.txt"
grep -q 'Axon 5 DCB Courses' "$REVIEW_DIR/review.md"
grep -q '^sandbox: read-only$' "$REVIEW_DIR/stderr.txt"
echo "review dir: $REVIEW_DIR"
```
</smoke_scripts>

<tasks>

<task type="tracer">
  <name>Task 1: Codex as the default reviewer, end to end through GSD's lane (config, policy, settings, AGENTS.md)</name>
  <files>.planning/config.json, governance/gsd-config-policy.json, .claude/settings.json, AGENTS.md</files>
  <precondition>`codex --version` prints `codex-cli 0.175.0` or later and `codex login status` exits 0 (run it with its output discarded, because it can name the account); otherwise halt and report.</precondition>
  <read_first>.claude/gsd-core/workflows/review.md 23-186 and 326-378; .claude/gsd-core/bin/lib/capability-registry.cjs 1324-1391; governance/gsd-config-policy.json 120-136; .claude/settings.json; the aq6 plan lines named in context</read_first>
  <action>
1. Confirm the inputs of PD-1 to PD-3 before writing anything. Record the first line of `codex --version`. Read only
   the top-level `model = ...` line of `~/.codex/config.toml` with grep (no other line of that file, and never `.env`).
   With node, print only the `context_window` field of the entry in `~/.codex/models_cache.json` whose `slug` equals
   that model. The planner read gpt-6.2-sol and 500000; if the value differs, use the value read for step 2 and every
   number derived from it (cap = 65% of it), and report the difference.
2. From the worktree root, set `GSD_TOOLS` as the facts section says and run `config-set` for the three keys of AD-1,
   PD-1 and PD-3, in this order, each first with `--dry-run`: `review.default_reviewers` with the JSON array
   `["codex"]`, `review.effort.codex` with `inherit`, `review.context_window_tokens.codex` with `500000`. Do not set
   `review.models.codex`, `review.parallel_lanes` or `review.timeouts.codex` (PD-2, PD-4). The author may be asked to
   confirm each call (ask rule); on a decline, stop and report.
3. Mirror the result into `governance/gsd-config-policy.json` with the Edit tool (AD-2): a `review` object after
   `effort` at the end of the file, holding the same three keys with the same values, the number unquoted.
   Spotless formats the policy file, so run `spotlessApply` after the edit.
4. Add to `.claude/settings.json` with the Edit tool, after `enabledPlugins`, an `env` object whose only key is
   `BASH_MAX_TIMEOUT_MS` with the string value `1800000` (PD-5, approved by the author as AD-8). Keep two-space
   indentation; `.claude/` is outside Spotless. Confirm the key is allowed by the vendored schema (`config/json-schemas/claude-code-settings.json`,
   `properties.env`). If you can read the "Variables Claude Code ignores in env" section of the Claude Code settings
   reference, confirm it does not list `BASH_MAX_TIMEOUT_MS`; if it does, stop and report.
5. Create `AGENTS.md` at the repository root with the Write tool, with exactly the content of `<agents_md>`: the
   English rule (PD-6) and the secrets rule (AD-7).
6. Write `${TMPDIR:-/tmp}/fuf-lane-smoke.sh` from `<smoke_scripts>` and run it with `bash` from the worktree root. It
   sends a tiny GSD-shaped prompt (the first 80 lines of `.planning/PROJECT.md` and a one-line plan) to OpenAI through
   Codex, which the author approved (AD-3). It must exit 0: GSD ran the lane without an effort or model argument, Codex
   read `README.md` in its sandbox, and the review is English. Record its JSON line and the run directory in the
   summary. If it fails because the session refuses Codex network access or Codex's own sandbox, do not work around it
   with any Codex option that widens or bypasses the sandbox, approvals or project trust; copy the error text from
   the run directory into the summary and mark the smoke as handed to the orchestrator, who reruns it in the main
   checkout. If the review is not English with `AGENTS.md` in place, stop and report; do not change the rule text.
7. Run the verification below, then commit the four files as one commit. ADR-0004 records this decision in Task 3,
   with the rest of the documentation.
  </action>
  <verify>
    <automated>node -e 'for (const f of ["./.planning/config.json","./governance/gsd-config-policy.json"]) { const r = require(f).review || {}; if (!(Array.isArray(r.default_reviewers) && r.default_reviewers.join() === "codex" && r.effort && r.effort.codex === "inherit" && r.context_window_tokens && r.context_window_tokens.codex === 500000 && !("models" in r) && !("parallel_lanes" in r) && !("timeouts" in r))) { console.error("review keys wrong in " + f); process.exit(1) } }' (exit status) [HEAD=1 EXPECT==0]</automated>
    <automated>COMMON_DIR=$(git rev-parse --path-format=absolute --git-common-dir) && GSD_TOOLS="$COMMON_DIR/../.claude/gsd-core/bin/gsd-tools.cjs" && test -f "$GSD_TOOLS" && node "$GSD_TOOLS" query config-get review.effort.codex --raw 2>/dev/null | grep -c -x inherit [HEAD=0 EXPECT==1]</automated>
    <automated>grep -c '"BASH_MAX_TIMEOUT_MS": "1800000"' .claude/settings.json [HEAD=0 EXPECT==1]; grep -c 'codex exec' AGENTS.md [HEAD=absent EXPECT==1]; grep -c -F 'Never open, read, print or quote `.env`' AGENTS.md [HEAD=absent EXPECT==1]</automated>
    <automated>bash "${TMPDIR:-/tmp}/fuf-lane-smoke.sh" (exit 0)</automated>
    <automated>mise x -- ./gradlew checkGsdConfigPolicy checkClaudeAskRules spotlessCheck --console=plain</automated>
    <automated>mise x -- typos --isolated --config _typos.toml --force-exclude AGENTS.md governance/gsd-config-policy.json .claude/settings.json; mise x -- editorconfig-checker; mise x -- reuse lint</automated>
    <human-check>In the next Claude Code session started in the main checkout after the merge, a Bash call with `timeout: 1800000` is accepted instead of being limited to 600000 (end-of-phase check).</human-check>
  </verify>
  <done>Config and policy carry exactly the three review keys and agree; `.claude/settings.json` raises the Bash cap to 1800000 (AD-8); `AGENTS.md` holds the probed English rule and the `.env` rule (AD-7); the lane smoke passes (ok, not stubbed, no GSD effort or model, repository access, English); all listed gates pass; one commit of four files.</done>
</task>

<task type="auto" tdd="true">
  <name>Task 2: doctor checks the Codex CLI while review.default_reviewers names it</name>
  <files>scripts/doctor.sh, scripts/test-doctor.sh, docs/tooling.md</files>
  <read_first>scripts/doctor.sh 1-30, 48-98, 621-760 and the main sequence; scripts/test-doctor.sh 17-30, 39-150, 189-262, 390-406, 775-800, 925-945, 1160-1172; docs/tooling.md 333-362</read_first>
  <behavior>
    - Healthy local state (the base tree carries `.planning/config.json` with `review.default_reviewers` = ["codex"] and a fake `codex` that prints `codex-cli 0.175.0`): `ok  codex: 0.175.0 ...`.
    - No `codex` on PATH: `warn  codex: review.default_reviewers names codex, but the codex CLI is not on PATH`, with the fix lines `brew install --cask codex` and `then sign in: codex login`.
    - `codex --version` fails or prints no `codex-cli <version>` line: `warn  codex: cannot read the version from 'codex --version'`, fix `brew reinstall --cask codex`.
    - `review.default_reviewers` without codex, and a config without a `review` key: `skip  codex: review.default_reviewers in .planning/config.json does not name codex`.
    - `.planning/config.json` missing or not JSON: `warn  codex: .planning/config.json cannot be read as JSON, so the default reviewers are unknown`, fix `restore it: git restore .planning/config.json`.
    - jq missing: `warn  codex: jq is needed to read review.default_reviewers and is not installed`, fix `mise install`.
    - `--ci`: `skip  codex: ` (the existing loop of local-only checks gains `codex`).
    - Doctor still changes nothing: the existing tree-hash case keeps passing.
  </behavior>
  <action>
1. RED: in `scripts/test-doctor.sh`, extend `make_env` with a fake `codex` in the style of the fake `claude` (version
   from a `codex-version` file holding `codex-cli 0.175.0`, a `codex-fails` marker makes every call exit 1, added to the
   `chmod` list), extend `make_local_state` with `.planning/config.json` holding
   `{"review": {"default_reviewers": ["codex"]}}`, and add one case per behavior bullet, the jq case built like the
   claude-plugins jq case (a PATH without jq). Add `codex` to the healthy local state's `assert_no_out` list and to the
   `--ci` loop. Run `bash scripts/test-doctor.sh` and confirm the new cases fail. Commit nothing yet.
2. GREEN: in `scripts/doctor.sh`, add `check_codex` after `check_claude_plugins` with a comment block in the style of
   its neighbours: local only (`local_only codex && return`); read `.planning/config.json` under `$ROOT` with `find_jq`
   and a jq filter that prints `true` only when `.review.default_reviewers` is an array containing the string `codex`;
   map the outcomes to the statuses of `<behavior>`; take the version as the second field of the first line of
   `codex --version` when the first field is `codex-cli`, and print only that field, never other output, the login state
   or anything under `~/.codex`. Call it in the main sequence right after `check_claude_plugins`. Update the header
   comment (the list of checks and the `--ci` list in the usage text) with the Codex CLI. Why config-driven (PD-7): the
   need comes from the project configuration, as for `claude-plugins`, so the check follows a later policy change.
3. Run the tests until green, then `shellcheck` and Spotless (shfmt formats both scripts).
4. In `docs/tooling.md`, section "Environment check (doctor)", add the Codex CLI to the list of checks the script runs
   ("the Codex CLI while `review.default_reviewers` names it") and to the list of checks `--ci` skips.
5. Run the verification below, then commit the three files as one commit. Record the passed-test counts of
   `scripts/test-doctor.sh` before and after in the summary.
  </action>
  <verify>
    <automated>bash scripts/test-doctor.sh (exit 0, more passed cases than before)</automated>
    <automated>mise x -- shellcheck scripts/doctor.sh scripts/test-doctor.sh</automated>
    <automated>DOCTOR_SKIP_GRADLE=1 bash scripts/doctor.sh 2>&1 | grep -c '^ok  codex: ' [HEAD=0 EXPECT==1]</automated>
    <automated>DOCTOR_SKIP_GRADLE=1 bash scripts/doctor.sh --ci 2>&1 | grep -c '^skip  codex: ' [HEAD=0 EXPECT==1]</automated>
    <automated>mise x -- ./gradlew checkToolingInventory spotlessCheck --console=plain; mise x -- vale --no-global --config .vale.ini docs/tooling.md; mise x -- typos --isolated --config _typos.toml --force-exclude scripts/doctor.sh scripts/test-doctor.sh docs/tooling.md; mise x -- editorconfig-checker</automated>
  </verify>
  <done>`check_codex` reports ok, warn or skip exactly as `<behavior>` lists, is local only, prints no account data, and every case is a passing test; the doctor section of `docs/tooling.md` names the check; one commit.</done>
</task>

<task type="auto">
  <name>Task 3: document the review mechanisms, the Codex CLI and the second opinion (tooling.md, ADR-0004, ADR-0013, templates)</name>
  <files>docs/tooling.md, docs/adr/0004-gsd-configuration.md, docs/adr/0013-upstream-records-and-workaround-markers.md, docs/templates/upstream-issue.md, docs/templates/upstream-record.md</files>
  <precondition>The installed CLI still has the documented options: `codex exec --help | grep -E -c -- '-s, --sandbox <SANDBOX_MODE>|      --ephemeral$|-C, --cd <DIR>|-o, --output-last-message <FILE>|possible values: read-only, workspace-write'` prints 5 (it did for codex-cli 0.175.0 on 2026-12-10); otherwise halt and report the help text that changed.</precondition>
  <read_first>docs/tooling.md 1-85, 379-408 and 592-695; docs/adr/0004-gsd-configuration.md 1-112 and 335-446; docs/adr/0013-upstream-records-and-workaround-markers.md 81-260 and 304-340; docs/templates/upstream-issue.md 1-12; docs/templates/upstream-record.md 40-56</read_first>
  <action>
1. The precondition verifies the command contract against the installed CLI (AD-4): `codex exec --help` lists the
   sandbox option with `read-only` among its values, `--ephemeral`, `--cd` and `--output-last-message`. Then write
   `${TMPDIR:-/tmp}/fuf-second-opinion-smoke.sh` from `<smoke_scripts>` and run it from the worktree root; it must exit
   0. Use the same failure rule as Task 1, step 6.
2. `docs/tooling.md`, Tools table: a row after Claude Code, `Codex CLI` | cross-AI reviewer of GSD plan reviews and the
   second opinion on texts that GSD does not review (`[Reviews](#reviews)`) | `host (not pinned)` | Homebrew cask
   `codex`, signed in with `codex login`; `scripts/doctor.sh` checks it while `review.default_reviewers` names it |
   `local` (PD-7). Getting started: a step 7 saying that whoever runs GSD plan reviews installs the Codex CLI and signs
   in (`[Reviews](#reviews)`).
3. `docs/tooling.md`, a new section `## Reviews` between "GSD updates" and "Claude Code skills" (AD-4), covering:
   - Which review covers what. Phase plans: run `/gsd-review --phase N` after `/gsd-plan-phase N`; Codex reviews as
     the default reviewer (ADR-0004), GSD writes `NN-REVIEWS.md`, and `/gsd-plan-phase N --reviews` applies it. When
     the review raises many findings, `/gsd-plan-review-convergence N` alternates review and replanning until no HIGH
     concern is left. Quick tasks: `/gsd-quick --validate` (plan checker with up to two revision rounds, then
     verification) or `--full` (adds discussion and research); GSD's cross-AI review covers phase plans only. Texts
     that GSD does not review, namely upstream issue, comment and pull request drafts
     ([ADR-0013](adr/0013-upstream-records-and-workaround-markers.md)) and decision documents that put options to the
     author: an independent fresh agent reviews them, and Codex gives a second opinion; both run, and neither replaces
     the other.
   - Why Codex: another model family; GSD skips the Claude lane inside Claude Code.
   - Setup: `brew install --cask codex`, `codex login` (ChatGPT sign-in in the browser), `codex login status`, the
     doctor check. Model and reasoning effort come from `~/.codex/config.toml`, because GSD passes neither
     (`review.models.codex` unset, `review.effort.codex` = `inherit`); keep `sandbox_mode` there unset or `read-only`.
   - Running `/gsd-review` in Claude Code: the lane runs up to 20 minutes, the project settings raise
     `BASH_MAX_TIMEOUT_MS` to 1800000, so give the Bash call that runs the lane loop `timeout: 1800000`. A phase whose
     prompt exceeds 325,000 tokens by GSD's estimate is refused, not trimmed (`review.context_window_tokens.codex`).
   - `AGENTS.md`: Codex reads it in every run in this repository. Its first rule makes the final message of
     `codex exec`, which GSD stores as REVIEWS.md, a repository file written in English; its second rule tells Codex
     never to open, read, print or quote `.env` or any other git-ignored file that can hold secrets (AD-7).
   - The second opinion, with this command block (verified against `codex exec --help` of codex-cli 0.175.0 on
     2026-12-10), run from any directory:
     `REVIEW_DIR=$(mktemp -d)`, then a line that names writing the request to `"$REVIEW_DIR/prompt.md"`, then
     `codex exec --sandbox read-only --ephemeral --cd <directory> --output-last-message "$REVIEW_DIR/review.md" - <"$REVIEW_DIR/prompt.md"`
     (wrap with a backslash to stay within 120 columns, keeping the words up to `--cd` on the first line). Say what
     `<directory>` is (this repository's root for a draft, the upstream clone for a patch) and what each option does.
     The request holds the draft, or for a patch the merge base to diff against and the pull request text; the
     instruction to verify every claim against the code and the record, to cite `path:line` and to rate each finding
     HIGH, MEDIUM or LOW; the sentence "Write the review in English: it is stored as a file of a repository."; and the
     sentence "Never open, read, print or quote `.env` or any other git-ignored file that can hold secrets." Both
     sentences are needed because a run in an upstream clone does not see this repository's `AGENTS.md`. Pass no `--model`, no `-c` and no
     option that widens or bypasses the sandbox, approvals or project trust. Triage each finding (fix it or answer it
     with a reason) and list the findings next to the fresh-agent findings in the summary of the task that applies the
     reviews. The author sees the draft only after both reviews.
   - What leaves the machine: the prompt and every file Codex reads go to OpenAI under the signed-in ChatGPT account;
     the author approved this on 2026-12-10; GSD's destination consent check covers only the HTTP lanes, not this one
     (PD-8). The read-only sandbox stops writes and network access of the commands Codex runs, not reads, so Codex can
     open any file the user can read, git-ignored files such as `.env` included. The `AGENTS.md` rule and the matching
     sentence of the second-opinion request tell Codex never to open them, and no review prompt points at them. The
     rule is honoured by the model, not enforced by the sandbox, and Codex 0.175 has no per-file read deny; the author
     accepted this residual risk on 2026-12-10 (AD-7, recorded in ADR-0004). `--ephemeral` keeps no session files on
     disk. CI never runs Codex.
4. `docs/tooling.md`, "Tracked Claude Code files": extend the `.claude/settings.json` bullet with the `env` block that
   raises the Bash timeout cap for the Codex lane (`[Reviews](#reviews)`). "Upstream pull request review", last
   paragraph: issue drafts stay with the fresh-agent review and the Codex second opinion of `[Reviews](#reviews)`.
5. Write the ADR-0004 decision with the Edit tool (AD-2, AD-3, AD-7, AD-8, PD-1 to PD-8):
   - Under Considered Options, continue the rejected alternatives at 25: leaving `review.default_reviewers` unset (all
     detected CLIs, so the set depends on the machine, and inside Claude Code the Claude lane is skipped, so a host
     without another CLI reviews nothing); leaving `review.effort.codex` unset (GSD passes the lane default `high`
     through the deprecated `-c` option and overrides `~/.codex/config.toml`); pinning `review.models.codex` (a second
     copy of the CLI configuration that drifts); leaving the context window at the lane's 272,000 tokens (a phase of
     Phase 3's size is refused); `0` for the window (no guard at all); the Codex CLI in an opt-in mise environment like
     the CodeRabbit CLI (not on PATH where GSD looks) or in `mise.toml` (CI installs it); leaving the Bash cap at its
     default (Claude Code stops the lane loop at 10 minutes); no repository `AGENTS.md` (the final message of a
     review need not be English); the English rule only in the GSD prompt (GSD owns that prompt).
   - A new section `### Decision: Codex is the default cross-AI reviewer` after the codebase-mapper section: the three
     keys with values, the author's decision of 2026-12-10 and the AD-2 reason; why `inherit` (PD-1) and why no model
     key (PD-2); the window with the Phase 3 measurement and the model-cache source (PD-3); why parallel lanes and the
     timeout stay unset (PD-4); the `BASH_MAX_TIMEOUT_MS` env of `.claude/settings.json`, approved by the author on
     2026-12-10 (PD-5, AD-8); the root `AGENTS.md` and its two rules, the English rule (PD-6) and the secrets rule
     (AD-7), worded by the wording rule of the facts section; what goes to OpenAI (the prompt contents of review.md
     179-186 and every file Codex reads while it checks claims) and the author's approval of 2026-12-10; that GSD's
     destination consent check does not cover this first-party spawn lane (PD-8); the read-only sandbox default and
     that `~/.codex/config.toml` must not set a wider `sandbox_mode`; the residual risk of AD-7 (the read-only sandbox
     does not restrict reads, the `.env` rule is honoured by the model, not enforced by the sandbox, and Codex 0.175
     has no per-file read deny), accepted by the author on 2026-12-10; that the Codex CLI is a host tool with a doctor
     check and no CI use (PD-7), pointing to `docs/tooling.md`, section "Reviews".
   - Consequences: every `/gsd-review` and convergence run sends planning artifacts to OpenAI and needs the Codex CLI
     on PATH with a ChatGPT login, and doctor warns otherwise; REVIEWS.md records the banner model without an effort
     suffix; a Bash call may run 30 minutes; keeping Codex away from `.env` rests on the model following `AGENTS.md`.
   - When to revisit: when the model in `~/.codex/config.toml` changes (read its `context_window` again), when a GSD
     release changes the Codex lane (default effort, window, timeout, arguments; check this during the GSD update
     review in `docs/tooling.md`, section "GSD updates"), when GSD gains a project-level language or instruction key
     for reviewer prompts (then the English rule of `AGENTS.md` may go), when a Codex release adds a per-file read deny
     to its sandbox or configuration (then enforce the `.env` rule there), when Claude Code raises its default Bash
     cap, when a second maintainer prefers another reviewer, and when a GSD Codex-runtime install would write its own
     `AGENTS.md`.
   Keep the front matter (date 2026-12-10). Lines wrap at 120 columns, sentences short and plain, no "will".
6. ADR-0013 (PD-9): set the front matter `date` to `"2026-12-10"`; add a paragraph "Amendment of 2026-12-10 (author
   decision)" after the amendment of 2026-12-08 and before `### Consequences`: every upstream text (issue, comment,
   forum post, pull request text) and every upstream patch also gets a second opinion from Codex, a model of another
   family, run as `docs/tooling.md`, section "Reviews", describes (`codex exec` in a read-only sandbox, a request that
   says to verify every claim and to write in English). It comes in addition to the independent fresh-agent review and
   never instead of it, and for a pull request also in addition to the local CodeRabbit review. It runs once the
   fresh-agent rounds have closed and before the text goes to the author; for a pull request it runs with the local
   CodeRabbit review, before the final review of step 6, which then also covers the fixes. Every finding is fixed or
   answered with a reason. The author approved on 2026-12-10 that drafts and patches go to OpenAI through the Codex
   CLI. Why: GSD's cross-AI review covers phase plans only, and the texts that leave this repository deserve the same
   check by a model of another family. Add the matching More Information bullet ("The amendment of 2026-12-10 (author
   decision, recorded by quick task 261210-fuf) ...").
7. Templates: in `docs/templates/upstream-issue.md` and `docs/templates/upstream-record.md`, extend the sentence on the
   independent fresh-agent review so that Codex also gives a second opinion before the author sees the draft (ADR-0013,
   amendment of 2026-12-10).
8. Run `spotlessApply` (Prettier realigns the Tools table), then the verification below, then commit the five files as
   one commit.
  </action>
  <verify>
    <automated>bash "${TMPDIR:-/tmp}/fuf-second-opinion-smoke.sh" (exit 0)</automated>
    <automated>grep -c '^## Reviews$' docs/tooling.md [HEAD=0 EXPECT==1]; grep -c '^| Codex CLI' docs/tooling.md [HEAD=0 EXPECT==1]; grep -c -- 'codex exec --sandbox read-only --ephemeral --cd' docs/tooling.md [HEAD=0 EXPECT>=1]; grep -c 'per-file read deny' docs/tooling.md [HEAD=0 EXPECT>=1]; grep -c '^### Decision: Codex is the default cross-AI reviewer$' docs/adr/0004-gsd-configuration.md [HEAD=0 EXPECT==1]; grep -c 'per-file read deny' docs/adr/0004-gsd-configuration.md [HEAD=0 EXPECT>=1]; grep -c 'Amendment of 2026-12-10' docs/adr/0013-upstream-records-and-workaround-markers.md [HEAD=0 EXPECT==1]; grep -c '^date: "2026-12-10"$' docs/adr/0013-upstream-records-and-workaround-markers.md [HEAD=0 EXPECT==1]; grep -c -i 'codex' docs/templates/upstream-issue.md [HEAD=0 EXPECT>=1]; grep -c -i 'codex' docs/templates/upstream-record.md [HEAD=0 EXPECT>=1]</automated>
    <automated>mise x -- ./gradlew checkGsdConfigPolicy checkAdrs checkToolingInventory spotlessCheck checkClaudeAskRules --console=plain</automated>
    <automated>mise x -- vale --no-global --config .vale.ini docs/tooling.md docs/adr/0004-gsd-configuration.md docs/adr/0013-upstream-records-and-workaround-markers.md docs/templates/upstream-issue.md docs/templates/upstream-record.md; mise x -- typos --isolated --config _typos.toml --force-exclude docs/tooling.md docs/adr/0004-gsd-configuration.md docs/adr/0013-upstream-records-and-workaround-markers.md docs/templates/upstream-issue.md docs/templates/upstream-record.md; mise x -- editorconfig-checker; mise x -- reuse lint</automated>
  </verify>
  <done>The Reviews section documents every mechanism of AD-4 with the verified command, the privacy facts and the residual `.env` risk the author accepted (AD-7); the Tools table lists the Codex CLI as a host tool; ADR-0004 records the decision, options 25 and up, the accepted residual risk, consequences and triggers; ADR-0013 carries the amendment, its More Information bullet and the new date; both templates name the second opinion; the second-opinion smoke and every gate pass; one commit.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| developer machine to OpenAI | The Codex CLI sends the review prompt and every file it reads to OpenAI under the ChatGPT login |
| Codex commands to local filesystem | Commands that the model generates run on the developer machine inside Codex's sandbox |
| reviewer output to planner | REVIEWS.md text feeds `/gsd-plan-phase --reviews` and can steer replanning |
| repository configuration to GSD and Claude Code | `.planning/config.json`, `.claude/settings.json` and `AGENTS.md` change agent behaviour on every run |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-fuf-01 | Information disclosure | GSD review prompt and second-opinion prompt sent to OpenAI | medium | mitigate | The author's approval of 2026-12-10 is recorded in ADR-0004 and ADR-0013; `docs/tooling.md` lists exactly what leaves the machine; the GSD prompt holds committed planning files that gitleaks scans; upstream drafts are kept free of tokens, private paths and addresses by the templates; `--ephemeral` keeps no session files |
| T-fuf-02 | Information disclosure | Codex reading git-ignored local files such as `.env` during a review | medium | accept | Author decision of 2026-12-10, asked directly ("rule + accept risk", AD-7): the root `AGENTS.md` tells Codex never to open, read, print or quote `.env` or any other git-ignored file that can hold secrets, and the documented second-opinion request repeats the rule for runs outside this repository; no prompt names such files. The rule is honoured by the model, not enforced by the sandbox (the read-only sandbox confines writes and network, not reads), and Codex 0.175 has no per-file read deny; the author accepted this residual risk, which ADR-0004 and `docs/tooling.md` record. The Platform token there is a development credential the author can rotate. The executor never reads `.env` |
| T-fuf-03 | Elevation of privilege | commands Codex runs on the developer machine | high | mitigate | The GSD lane passes no sandbox option and `codex exec` defaults to read-only (the second-opinion smoke asserts the `sandbox: read-only` banner); the documented command passes `--sandbox read-only` and no option that widens or bypasses the sandbox, approvals or trust; `docs/tooling.md` and ADR-0004 forbid a wider `sandbox_mode` in `~/.codex/config.toml`; `codex exec` rejects approval requests non-interactively |
| T-fuf-04 | Tampering | reviewer text steering replanning | medium | mitigate | Replanned output still passes the plan checker and source grounding (`plan_review.source_grounding`), and the maintainer reviews every pull request (ADR-0003); `AGENTS.md` carries only the output-language rule and the secrets rule |
| T-fuf-05 | Tampering | silent change of the reviewer keys, the Bash cap or `AGENTS.md` | medium | mitigate | The whole-file policy pin (`checkGsdConfigPolicy`) and the `governance-approved` label cover `.planning/config.json` and `.claude/settings.json`; `AGENTS.md`, like `.claude/CLAUDE.md`, changes only through a reviewed pull request |
| T-fuf-06 | Information disclosure | doctor output | low | mitigate | `check_codex` prints only the version field of `codex --version` and never runs `codex login status` or reads `~/.codex` |
| T-fuf-07 | Denial of service | the raised Bash cap lets one foreground command hold a session for 30 minutes | low | accept | The author approved the 30-minute cap on 2026-12-10 (AD-8); the cap is a ceiling set per call; the GSD lane runner enforces its own 20-minute timeout |
| T-fuf-SC | Tampering | npm/pip/cargo installs | high | mitigate | No package-manager install in this plan; the Codex CLI is the author's existing Homebrew cask install, and the executor installs or upgrades nothing |
</threat_model>

<verification>
- Config and policy: the node gate of Task 1 and `checkGsdConfigPolicy` pass; `config-get review.effort.codex` prints
  `inherit`.
- End to end: the lane smoke passes (ok, not stubbed, no GSD effort or model argument, `README.md` read in the
  sandbox, English review with both `AGENTS.md` rules in place); the second-opinion smoke passes with the documented
  command, the `.env` sentence in its request and the read-only banner.
- Doctor: `scripts/test-doctor.sh` passes with the new cases; a real run reports `ok  codex:` and `--ci` reports
  `skip  codex:`.
- Documentation and records: `checkAdrs`, `checkToolingInventory`, `checkClaudeAskRules` and `spotlessCheck` pass in
  the combined command `mise x -- ./gradlew checkGsdConfigPolicy checkAdrs checkToolingInventory spotlessCheck
  checkClaudeAskRules --console=plain` (run under bash when exit codes are piped).
- CI lint parity: Vale, typos, editorconfig-checker, reuse lint and shellcheck on the changed files pass locally. No
  `.kt` or `.kts` file changes, so Qodana is not run (verify-touched-modules, section 3).
</verification>

<success_criteria>
- Codex is the configured default reviewer, GSD passes it no model or effort, its window cap fits Phase-3-sized
  prompts, and config and policy agree.
- The lane works on this host: the Bash cap allows the lane's 20 minutes, Codex reads the repository read-only, and the
  review comes back in English.
- Doctor reports the Codex CLI on developer machines only, and only while the configuration needs it.
- `docs/tooling.md`, ADR-0004, ADR-0013 and the upstream templates describe every review mechanism, the second-opinion
  command, what leaves the machine and the `.env` residual risk the author accepted (AD-7).
- Three commits on the executor's branch, nothing pushed: Task 1 (four files), Task 2 (three files), Task 3 (five
  files). The summary lists: the governed files changed (for the merge prompt and the `governance-approved` label);
  the orchestrator's resolution of the AD-5 check (PD-7, a host tool, unlike the CodeRabbit example) and the two
  planner additions the author has not seen yet (PD-3 window, PD-6 English rule of `AGENTS.md`), for the author at
  approval; the author decisions applied as given (AD-7 `.env` rule and accepted residual risk, AD-8 Bash cap); the
  smoke outputs; the test-doctor counts before and after; and the end-of-phase human check of the Bash cap.
</success_criteria>

<output>
Create `.planning/quick/261210-fuf-make-codex-the-default-cross-ai-reviewer/261210-fuf-SUMMARY.md` when done
</output>

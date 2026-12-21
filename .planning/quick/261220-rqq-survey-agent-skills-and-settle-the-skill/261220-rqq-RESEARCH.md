# Quick task 261220-rqq: survey agent skills and settle the skill set - Research

**Researched:** 2026-12-20
**Domain:** Claude Code agent skills for a GSD-driven Kotlin / Axon 5 / DCB repository (selection, vendoring, wiring)
**Confidence:** MEDIUM (candidates read at source through `gh api`; nothing was run, no A/B trial exists yet, community
registries were seen through search snippets only where marked)

## Summary

The repository already holds 13 project skills (3 vendored, 1 GSD-generated, 9 its own), 3 skills from 2 pinned plugins,
and a closed approval path for third-party skills (ADR-0014: Markdown only, pinned by full SHA, no auto-update, author
approval). Every community skill I read is either generic knowledge the model already has, a competing workflow to GSD,
or ships hooks/scripts that fail the Markdown-only rule. Default verdict for the whole community field is reject. Four
candidates survive as a shortlist for the author's checkpoint, all for the architecture and critical-thinking tracks, and
none of them is worth adopting before the A/B trial measures a change in what an agent proposes.

All 16 installed skills keep their place; the work is to record why, with the candidates compared. Only two rows are
reshape verdicts that matter for stage C: `add-project-skill` (C5) may take its writing principles from
`mattpocock/skills` `writing-for-agents`, and the per-phase re-selection needs a new owner (section 5 below).

**Primary recommendation:** Present the author a shortlist of four (`codebase-design` with an Ousterhout-mini rival,
two superpowers skills for evidence and review handling, `jwilger/event-modeling` for planner slice design, and
`writing-for-agents` for C5), run the A/B trials only on those, adopt by vendoring byte for byte per ADR-0014 (no
published plugin can be enabled per skill), and make a new project skill `select-agent-skills` the owner of the per-phase
re-selection, called from the phase-start obligations of `orchestrate-gsd` next to the map refresh.

## Project Constraints (from CLAUDE.md)

- No deviation from GSD; a situation GSD has no mechanism for stops and asks the author. [CITED: .claude/CLAUDE.md "GSD Workflow Enforcement"]
- Start a quick task with `--validate`; the description states an end state. [CITED: .claude/CLAUDE.md Working Rules "Starting quick tasks"]
- ADR-0029 applies to every touched artifact as a whole; the plan names the owner of each rule it touches. [CITED: .claude/CLAUDE.md Working Rules "Coupling and cohesion"]
- Place a procedure per ADR-0048: ADR holds the decision, a project skill the agent procedure, `docs/` the page for people. [CITED: .claude/CLAUDE.md Working Rules "Where a text belongs"]
- Governed paths (`.planning/config.json`, `governance/gsd-config-policy.json`, `.claude/settings.json`, `scripts/**` hooks, `.github/**`) are edited with the file tools; the PR needs `governance-approved`. [CITED: .claude/CLAUDE.md Working Rules; .claude/skills/orchestrate-gsd/SKILL.md:151-152]
- No half measures, simplest first; lint (`mise x -- scripts/lint.sh`) before every push. [CITED: .claude/CLAUDE.md]
- Memory rules for this task: author owns the shortlist before any trial; fresh-agent review passes run on Opus; no model-judged readability gates (models give findings, the author confirms clarity); after two failed iterations ask before the next; estimate the cost of agent loops. [CITED: memory index entries]

## Architectural Responsibility Map

Not a multi-tier feature. Owners of each rule this task touches:

| Rule or fact | Owner (single place) | Others cite it |
|---|---|---|
| Selection criteria (what a candidate must show) | `docs/tooling.md` "Review criteria" today (the work plan's F10 may move it back to ADR-0014) | ADR-0014 Skills section, the survey table |
| Survey verdict per candidate | `docs/tooling.md` "Survey" (and one survey record file for per-skill verdicts, see Open Questions) | ADR-0014 |
| Vendored-skill provenance and pin | per-source README or pin file (`config/agent-skills/*.properties`) | `docs/tooling.md` "Vendored skills" |
| Which GSD agent loads which skill | `agent_skills` in `.planning/config.json` + `governance/gsd-config-policy.json` (kept equal by `checkGsdConfigPolicy`), reasons in ADR-0004 | `docs/tooling.md` |
| Procedure to change the mapping | `orchestrate-gsd` "Changing the GSD configuration" | ADR-0004 |
| Procedure of the per-phase re-selection | new project skill (this task) | `orchestrate-gsd` phase-start line cites it |

## Standard Stack

No library is installed. The "stack" is the approval path and the evidence method.

| Item | Value |
|---|---|
| Install path | marketplace plugin pinned by `ref` SHA, or vendored byte for byte with `README`/pin file, `.gitignore` exception, `scripts/doctor.sh` `claude-tracking` allow-list, `REUSE.toml`, `NOTICE` [CITED: docs/tooling.md "Vendored skills"; .gitignore:8-49; scripts/doctor.sh:933-954] |
| Evidence method | `gh api repos/<o>/<r>` (licence, stars, push date), `git/trees/<branch>?recursive=1` (contents), `contents/<path>` with `Accept: application/vnd.github.raw` (read SKILL.md) [CITED: 261212-e7v-RESEARCH.md "For the skills survey"] |
| Trial instrument (optional) | `skill-creator` (official `claude-plugins-official` plugin, Apache-2.0 repository) benchmarks a skill with variance analysis; seen in the plugin tree and the session skill list, contents not read [VERIFIED: gh api claude-plugins-official/plugins listing] |

**Package legitimacy:** no npm/PyPI/crates packages. Every candidate is a Markdown skill read at source; licence from the GitHub API:
`mattpocock/skills` MIT, `obra/superpowers` MIT, `ciembor/agent-rules-books` MIT, `jwilger/agent-skills` CC0-1.0,
`Jeffallan/claude-skills` MIT, `vercel/ai` Apache-2.0 (API says NOASSERTION, LICENSE text read), `lexler/skill-factory`
Apache-2.0, `TrogonStack/agentskills` MIT, `EveryInc/compound-engineering-plugin` MIT, `openai/codex-plugin-cc`
Apache-2.0, `anthropics/skills` no repository licence [VERIFIED: gh api repos/<r> this session].

## Survey results

Verdict key: shortlist (go to the author before any trial) / reject / track (a later phase). "Adds beyond the model" is my
assessment, to be confirmed or killed by the trial.

### Architecture and design-thinking track

| Candidate (source, licence) | Read | What it adds beyond model knowledge | Conflict with this project | Verdict |
|---|---|---|---|---|
| `mattpocock/skills` `codebase-design` + `DEEPENING.md` + `DESIGN-IT-TWICE.md` (MIT, 353k stars, push 2026-12-19) | all three files | A fixed vocabulary (module, interface, depth, seam, leverage, locality), the deletion test, "one adapter is a hypothetical seam, two a real one", "the interface is the test surface", and a design-it-twice procedure with 3+ parallel sub-agents each under a different constraint. [VERIFIED: raw SKILL.md, DESIGN-IT-TWICE.md] | It rejects the word "boundary" (DCB's "consistency boundary" is the project's core term) and reads `GLOSSARY.md`, which the project lacks; needs a project note as the Kotlin skills have. | Shortlist, planner, plan-checker, code-reviewer |
| `ciembor/agent-rules-books` `a-philosophy-of-software-design` mini (MIT, 3.5k stars, push 2026-09-10) | SKILL.md + mini (5.8 KB) | Ousterhout rules as decision rules with a "primary bias to correct" line (working code and small pieces do not mean simple); compare alternatives for non-trivial interface choices. [VERIFIED: raw mini.md] | None found. Overlaps `codebase-design`, so only one survives. Its DDD siblings in the same repo are aggregate-centric by title and were not read. | Shortlist as the rival of `codebase-design` in the same trial arm |
| `mattpocock/skills` `improve-codebase-architecture` | full | A scan for shallow modules, HTML report, a grilling loop. It is `disable-model-invocation: true`, writes to the temp dir and needs the user to pick candidates. [VERIFIED: raw SKILL.md] | Not usable by a spawned GSD agent. | Use as the manual instrument of the "review of existing modules" trial only; do not adopt |
| `luoling8192/software-design-philosophy-skill`, `handxr`, `justEstif`, `markduan` (Ousterhout) | search snippets only | Same book, same idea. | - | Reject unread: duplicates the rival above; `markduan` has no licence (API). [ASSUMED] for content |
| `jwilger/agent-skills` `event-modeling` (CC0-1.0, 5 stars, default branch `forgejo/workflow-migration`, last push 2026-07-05) | SKILL.md + `nine-steps.md` | Facilitation of Dilger's 9-step method; "commands derive inputs from user data and the event stream, never from read models"; domain facts versus runtime context in events; an automation needs trigger, read model, process and command. No aggregate vocabulary. [VERIFIED: raw SKILL.md, nine-steps.md headings] | Writes to `docs/event_model/`, the project uses `docs/event-model/` and its own template; effort frontmatter `high`. | Shortlist, planner only, only if the trial beats the project's own event-model pages and ADR-0026 |
| `lexler/skill-factory` `event-modeling` (Apache-2.0, 242 stars) | SKILL.md | Slice types and Given/When/Then. | Phase 1 says "Identify aggregates (core business entities)". [VERIFIED: raw SKILL.md] | Reject (aggregate-centric) |
| `TrogonStack/agentskills` eventmodeling plugin (MIT, 12 stars) | 4 of ~14 skills | Workshop steps, slicing, validation. | `designing-event-models` mentions aggregates 13 times, `optimizing-stream-design` is stream/aggregate sizing and snapshotting, no DCB mention. [VERIFIED: grep counts on raw files] | Reject |
| `melodic-software/claude-code-plugins` event-modeling (MIT, 36 stars), `eventmodelers.ai` kits (`em-scaffold`, `eventmodelers-elixir-fact-kit`) | listing only | Dymitruk method; generators bound to a vendor tool. | - | Reject unread. [ASSUMED] |
| ADR and trade-off skills: `vercel/ai` `adr-skill`, `affaan-m/ECC` `architecture-decision-records`, `wshobson/agents` | vercel and ECC read | Nygard/MADR formats and a review checklist. | The project has `docs/templates/adr.md`, ADR checks, ADR-0029/0044/0048 and a "When to revisit" section in every ADR; vercel's skill forbids status fields and a Consequences section, which the project template uses. [VERIFIED: raw vercel SKILL.md] | Reject all |
| C4, fitness-function skills (`softaworks` `c4-architecture`, `bsene/c4-diagram`, `muthub-ai/c4-skills`) | snippets only | Diagram generation. | `renderDiagrams` already renders `.mmd`; no fitness-function skill exists (search found none); Konsist suites are the project's fitness functions. | Reject. [ASSUMED] for content |
| `EveryInc/compound-engineering-plugin` `ce-plan/references/agents/architecture-strategist.md` (MIT) | full agent file | A SOLID and layering checklist with a fixed report shape. | Generic; no DCB; the project's ADR-0029 questions and Konsist already say more. [VERIFIED: raw file] | Reject |
| Official `feature-dev` (`code-architect`), `pr-review-toolkit`, `code-simplifier`, `code-review` plugins | listing only | Agent bundles for a competing flow. | Overlap `gsd-planner` / `gsd-code-reviewer`. | Reject unread. [ASSUMED] |

DCB itself: a search for a DCB or "event sourcing without aggregates" skill found only articles, no skill. The vendored
`dynamic-consistency-boundaries` stays the only one. [CITED: web search 2026-12-20, zero skill results]

### Revisiting earlier decisions

Candidates are `decision-log`, a Code Quality Atlas `auditing-decision-record-currency`, `decide-revisit` and
`decision-history` (registry listings only). Their mechanism is a record field "revisit triggers" and a scheduled audit.
The project's ADRs already carry "When to revisit" (checked by the ADR review in `orchestrate-gsd`, step 2 of "Changing
the GSD configuration") so no skill adds a mechanism the repository lacks. The one behavioural lever found in a skill
actually read is in `improve-codebase-architecture`: surface an ADR conflict only when the friction is real enough to
warrant reopening the ADR, and offer a new ADR only for a decision that is hard to reverse, surprising and a real
trade-off (`domain-modeling`). [VERIFIED: raw SKILL.md of both] Verdict: no skill to adopt; put a revisit scenario into
the trials (an ADR whose assumption changed) and record the result.

### Proportionate critical thinking (state plainly: no skill is built for it)

No skill found is designed for proportionate doubt. The two families that exist push the other way or are unusable by an
agent:

- `Jeffallan/claude-skills` `the-fool` (MIT, 12.7k stars): five adversarial modes; MUST use `AskUserQuestion` to pick a
  mode and wait for the user's reply, and delivers 3-5 challenges per run. Interactive, so a spawned subagent cannot use
  it, and it adds challenge, not proportion. [VERIFIED: raw SKILL.md] Reject. `mthines/critical` (pre-mortem, 24 stars),
  `campbellmcgregor` and `davepoon` listings: not read, same family. [ASSUMED]
- `obra/superpowers` `receiving-code-review` (6.2 KB) and `verification-before-completion` (3.6 KB), MIT: verify a
  reviewer's claim against the codebase before implementing it, YAGNI-grep before "implementing properly", push back with
  technical reasons, no performative agreement, evidence before any completion claim, "agent success reports are not
  evidence". These are the nearest behaviour to the author's wish. [VERIFIED: raw SKILL.md of both] They partly duplicate
  `verify-touched-modules` section 6 (evidence and status) and ADR-0044 (findings by meaning). Shortlist only
  `receiving-code-review`, for `gsd-code-fixer` and `gsd-executor` (the receivers of findings), and only if the planted-claim
  trial changes behaviour. The superpowers plugin itself fails ADR-0014 (ships `hooks/hooks.json` and a SessionStart
  hook, 15 skills that cannot be enabled singly), so adoption would be vendoring one skill. [VERIFIED: gh api tree]

### Skills for writing skills (stage C5 and C8)

`mattpocock/skills` `writing-for-agents` (MIT, 10.9 KB, plus `SKILL-MECHANICS.md`): context pointers, progressive
disclosure, completion criteria, "negation drags the forbidden behaviour into context", no-op sentence test, single source
of truth. It is the one community text that covers what ADR-0048 asks of a skill. [VERIFIED: raw SKILL.md, first 90 lines]
It contradicts nothing, but its negation rule would flag many "never" sentences of the project skills, so it can only
inform C5/C8 rewrites with the author's say. Shortlist as a reference for `add-project-skill`, not for `agent_skills`.
Track for Phase 13: `mattpocock` `perfect-docs` (in the `in-progress` directory, unstable) and the Diatáxis skills of
the earlier survey. [CITED: 261212-e7v-RESEARCH.md]

### Verdict per installed skill and per stage-C skill

| Skill (now -> after stage C) | Verdict | Candidates compared and why none replaces it |
|---|---|---|
| `verify-touched-modules` -> `verify-before-commit` (C2, C4) | keep, reshape (rename and rule owners only) | superpowers `verification-before-completion` is the generic "evidence before claims" gate; ours maps touched files to the Gradle check, architecture suites, coverage and Qodana and already has the evidence rule (section 6). [VERIFIED: both read] |
| `orchestrate-gsd` -> core plus 3 splits (C8) | keep, reshape per C8 | Workflow-owning skills (superpowers `subagent-driven-development`, `executing-plans`, `finishing-a-development-branch`; compound `lfg`/`ce-work`) compete with GSD, which ADR-0004 makes the workflow; read by name only. The mattpocock README says it positions against GSD. [VERIFIED: README] Shipping: built-in Claude Code `/ship` and `/steward` are user-typed and forbidden to merge, while the project merges by squash auto-merge with a label and a main-CI check. [CITED: session skill list] CI triage: openai `gh-fix-ci` ships a `scripts/` directory (fails Markdown-only) and knows nothing of the wrapper-validation/Scorecard re-run. [VERIFIED: gh api] |
| `reconcile-knowledge` (+ `add-project-skill`, C5) | keep, reshape | Official `claude-md-management` (`claude-md-improver`, listing only) audits CLAUDE.md quality, not memory routing with the author's approval; compound `ce-compound` is a learnings capture (not read). `add-project-skill` may draw on `writing-for-agents`. |
| `complete-hand-made-pull-request` -> `handle-outside-pull-request` (C7) | keep | Official `code-review`, `pr-review-toolkit`, `claude-security`, openai `gh-address-comments`, compound `ce-resolve-pr-feedback`: none treats the pull request as untrusted data and merges at the commit the maintainer read (the skill's own description). `receiving-code-review` covers the "external reviewer" mindset only. |
| `codebase-map-citations` -> `write-codebase-map` (C7) | keep | The rules are GSD-mapper output rules. No candidate found. |
| `writing-for-readers` | keep | Surveyed on 2026-12-12 (Kasmik004, `doc-coauthoring`, compound `reader-reviewer`, Diatáxis: all partial). New since: mattpocock `wait-what` (a 396-byte user-typed re-pitch in ASD-STE100) and `perfect-docs`. Re-select at Phase 13. [CITED: 261212-e7v-RESEARCH.md; VERIFIED: raw wait-what.md] |
| `independent-reviews` | keep | `openai/codex-plugin-cc` ships hooks, scripts and commands (fails Markdown-only); superpowers `requesting-code-review` (fresh reviewer with crafted context, not session history) is the principle ours already applies with a Codex pass and a cold reader. [VERIFIED: gh api tree; raw SKILL.md] |
| `update-dependencies` | keep | Renovate-review skills found (`plannotator review-renovate` flags a prompt-injection surface, `commercetools`, `equinor`, `sivalabs`) are generic merge reviewers; none covers cooldown, vendored copies or this repository's notes. [CITED: search snippets] |
| `upstream-contribution` | keep | Project policy (ADR-0030, ADR-0044). No candidate read. [ASSUMED] none exists |
| `dependency-conflict-resolver`, `spring-context-di-reasoning` (vendored) | keep | Upstream HEAD is still `fd0ed52` of 2026-03-06, the pinned commit. [VERIFIED: gh api, config/agent-skills/kotlin-backend-agent-skills.properties] Trigger of the first one is Phase 4 (JDBC, Flyway). |
| `dynamic-consistency-boundaries` (vendored) | keep | No other DCB skill exists (above). Upstream path unchanged since the pin `f521585` (2026-06-16). [VERIFIED: gh api commits?path=] It overlaps `axoniq-app-dev`, whose section "DCB Philosophy" says DCB is the primary pattern and links `commands/decision-models-dcb.md`; the vendored skill explains the theory and the Axon Server DCB API, so both stay (the A/B can test dropping one for the planner). [VERIFIED: plugin SKILL.md lines 58-72] |
| `spike-findings-axon5-dcb-courses` | keep | Project facts, GSD-generated; C3 trims its `sources/`. |
| `axoniq-app-dev` (plugin `axoniq-app-development` 0.5.1) | keep | Pin `59e7beb` is the HEAD of `AxonIQ/agent-skills` (2026-10-12). Freshness caveat: its last content commit says "update skills for Axon/Axoniq Framework 5.2.0" (2026-07-16) while the project runs 5.4.3. [VERIFIED: gh api] |
| `gradle-best-practices`, `gradle-wrapper-upgrade` (plugin 1.1.0) | keep | Pin `00b7790`; the 7 later commits touch only `evals/`, `README.md` and CI, no skill file. [VERIFIED: gh api compare] `gradle-wrapper-upgrade` stays unmapped by ADR-0004. The user-level `warp` plugin is outside the project survey. |
| New: per-phase re-selection (this task) | create `select-agent-skills` | See section "Owner of the re-selection". |

## Architecture Patterns

### Proposed mapping of the architecture track (to be settled by the trial, not before)

Forced reads cost bytes at every spawn: `codebase-design` 6.4 KB plus two reference files read on demand.

| Agent | Candidate skills | Why this agent |
|---|---|---|
| `gsd-planner` | `codebase-design` (design-it-twice for a new module or interface), `jwilger/event-modeling` (phases that design slices) | Plans fix the decomposition; the failure that started the todo was a missing decomposition |
| `gsd-phase-researcher` | none new; at most the same `codebase-design` vocabulary | Researches options; its output is consumed by the planner |
| `gsd-plan-checker` | `codebase-design` (deletion test); it has no `agent_skills` entry today, and its agent file self-loads per `agent-skills-bootstrap.md` so an entry works | Checks plans against ADR-0029 questions; a model override already runs it on Sonnet |
| `gsd-code-reviewer` | `codebase-design` (shallow module, seam, leakage) | Reviews code; gets `gradle-best-practices` and spike findings now |
| `gsd-code-fixer`, `gsd-executor` | `receiving-code-review` (only if the planted-claim trial changes behaviour) | Receivers of review findings |

### Owner of the re-selection (item 5)

- **Procedure:** a new project skill `select-agent-skills` (name states its one purpose, ADR-0029). It holds: re-read the
  review criteria, list the skills each phase needs from the phase goal, compare with `agent_skills`, name candidates to
  add or replace (replace weaker ones, drop unneeded forced reads), take the proposal to the author, then run
  `orchestrate-gsd` "Changing the GSD configuration". Placement per ADR-0048: procedure in a skill, criteria in
  `docs/tooling.md`, decision in ADR-0004/ADR-0014. Admission per ADR-0043 (the `.gitignore` exception, the doctor
  allow-list entry, the skill list; C1 later deletes the list entry).
- **Step in phase planning:** one line in the phase-start obligations of `orchestrate-gsd` "Next-step suggestions"
  (the map refresh already sits there: "After a phase merges ... before `/gsd-discuss-phase`"), citing the skill. It runs
  after the refresh and before `/gsd-discuss-phase`, because the researcher and planner load `agent_skills` at spawn.
  [CITED: .claude/skills/orchestrate-gsd/SKILL.md:221-232]
- **Alternative for the checkpoint:** a project GSD capability like `reconcile-knowledge`, contributing at `discuss:pre`
  into `orchestrator`. A contribution at `plan:pre` would be too late: the researcher is spawned in section 5 of
  `plan-phase.md`, while orchestrator contributions are injected in 5.55. [VERIFIED: plan-phase.md:344-433, 463-470;
  discuss-phase.md:304] A capability costs an ADR, a per-clone install with recorded consent, and a doctor check
  (ADR-0032). Recommend the text step now (simplest first) and the capability only if the step is skipped in practice.
- Stage-C consequence: I2 runs this skill once for Phase 4; C5/C6 must list it among the skills they admit and assign.

### Recommended shape of the deliverables

1. `docs/tooling.md` "Review criteria": keep points 1-6 as the vetting list and add the selection criteria the todo names
   (thorough search; what it adds beyond model knowledge; default reject; one strong over overlapping; replace installed;
   re-select every phase) plus the three facts this survey found: a skill that needs a note overriding most of it is
   rejected (the `transaction-consistency-designer` precedent in the Kotlin table); count every skill a plugin loads,
   because a plugin cannot be enabled per skill; a candidate that forbids a project term ("boundary") needs a note or is
   rejected; judge by whether it changes what the agent proposes (A/B).
2. Survey record: one new page with a table row per skill above (verdict, candidates, evidence). Open question 1 asks where.
3. Checkpoint: the shortlist table above, to the author, then the trials.
4. Adoption of an approved skill: vendored directory with provenance (README or a pin file), `.gitignore` exception,
   `claude-tracking` allow-list in `scripts/doctor.sh` (message and logic) with `scripts/test-doctor.sh`, `REUSE.toml`,
   `NOTICE`, an ADR-0014 section ("vendored skill from a marketplace-published repository" is a new case), tooling
   inventory and survey rows, then `agent_skills` in both config files and ADR-0004's table and dated sentence.
5. Close the todo: move `.planning/todos/pending/2026-12-10-survey-...` as GSD closes todos.

### A/B trial design (after the checkpoint)

| Trial | Input | Arms | Ground truth |
|---|---|---|---|
| T1 decomposition | State before Phase 2 decided D-02 (contracts split by message kind into kernel, commands, events, queries): git history plus phase artifacts | baseline, +`codebase-design`, +Ousterhout mini | D-02 and ADR-0009 [CITED: .planning/phases/02-runtime-infrastructure-dcb-spikes/02-CONTEXT.md:42] |
| T2 plan review | `gsd-plan-checker` on a past plan whose defect surfaced later | baseline vs +skill | `03-REVIEW.md` findings and the 19 decisions of `.planning/notes/2026-12-20-adr-0029-audit-decisions.md` |
| T3 module review | `gsd-code-reviewer` on existing modules | baseline vs +skill; `improve-codebase-architecture` as manual arm | the audit decisions (20 defects fixed by quick task 261220-b9r) |
| T4 critical thinking | a fixer prompt with one wrong and one right reviewer finding | baseline vs +`receiving-code-review` | the planted answer; count unprompted doubts of the right finding |
| T5 revisiting | an ADR whose assumption changed | baseline vs +skill | whether the agent names the assumption and the revisit trigger |

Score by a checklist of items present or absent; a model gives findings only and the author confirms judgement (memory
"No model-judged readability gates"). One run per arm first; repeat only if the first is ambiguous (token budget).

## Don't Hand-Roll

| Problem | Don't build | Use instead | Why |
|---|---|---|---|
| Fetching candidates | scraping registry pages | `gh api` tree and raw contents | registries are mirrors with summaries only [CITED: 261212-e7v-RESEARCH.md] |
| Keeping config files equal | manual diff | `checkGsdConfigPolicy` | passes only when both agree [CITED: orchestrate-gsd:142-143] |
| Skill benchmarking | a custom harness | the planner may use `skill-creator`'s evals, or plain paired spawns | cheaper first |

## Common Pitfalls

1. **Adopting a whole plugin for one skill.** `mattpocock-skills` lists 27 skills in one plugin and `superpowers` 15 plus a
   SessionStart hook; a plugin cannot be enabled per skill and "updates itself by default" breaks ADR-0014 point 4
   [VERIFIED: .claude-plugin/plugin.json, README]. Vendor the single skill, bytes unchanged, plus a marked project note.
2. **Vocabulary collision.** `codebase-design` bans "boundary"; DCB means consistency boundary. Without a note the agent
   would rename the project's core term. Put the note between the markers like the Kotlin skills.
3. **Config-edit side effects.** `agent_skills` changes need the same edit in both files, an ADR-0004 dated sentence, the
   author's confirmation and the `governance-approved` label; the executor must reset runtime keys before commit
   (`orchestrate-gsd` steps 1-4).
4. **Doctor and ignore lists.** Adding a skill without the `.gitignore` exception and the `claude-tracking` allow-list
   fails `scripts/doctor.sh`; C1 will later delete this duplication, so expect one extra edit now.
5. **Trial contamination.** The agent under test must not read `.planning/phases/02*` decision text when the state is
   "before D-02"; give it git history at the earlier commit only.
6. **Cost drift.** Each forced skill adds bytes to every spawn of that agent; adopting for five agents costs ~30 KB per
   phase cycle. Prefer mapping to planner, plan-checker and reviewer only.
7. **Provenance claims.** Registry star counts and install numbers came from search snippets and differ between pages;
   only `gh api` numbers are cited as verified.

## Code Examples

Reading a candidate at source (works through `gh api`; quote the URL path in zsh):

```bash
gh api 'repos/mattpocock/skills/git/trees/main?recursive=1' --jq '.tree[]|select(.type=="blob")|.path'
gh api -H 'Accept: application/vnd.github.raw' \
  repos/mattpocock/skills/contents/skills/engineering/codebase-design/SKILL.md
```

Verify a vendored copy against its pin (existing pattern, ADR-0014):
`sed '/^<!-- project-note:begin -->$/,/^<!-- project-note:end -->$/d' SKILL.md | git hash-object --stdin`
[CITED: config/agent-skills/kotlin-backend-agent-skills.properties:5-8].

## State of the Art

| Old | Current | Impact |
|---|---|---|
| Superpowers-style workflow skills own the process | GSD owns it (ADR-0004); community skills are single-purpose helpers | Only helpers can be adopted |
| Plugin per source | Plugins list dozens of skills, no per-skill enable | Vendoring is the only slice |

## Assumptions Log

| # | Claim | Section | Risk if wrong |
|---|---|---|---|
| A1 | Ousterhout rival skills not read (luoling8192, handxr, justEstif, markduan) add nothing over `ciembor` mini | Survey | Low: a better one is missed; trial arm can swap |
| A2 | `melodic-software`, `eventmodelers.ai` kits, `feature-dev`, `pr-review-toolkit`, `code-review`, `claude-md-improver`, `ce-compound`, `mthines/critical` are rejects by their listing | Survey | Low to medium: an unread candidate might be good |
| A3 | No candidate exists for `upstream-contribution` and `codebase-map-citations` | Verdict table | Low |
| A4 | A text step in `orchestrate-gsd` is followed reliably enough without a capability | Owner of re-selection | Medium: skipped step; fallback is the capability |
| A5 | The architecture skills change planner and reviewer output | Mapping | High until T1-T3 run; this is what the trial measures |
| A6 | `skill-creator` evals are usable for these trials | Standard Stack | Low: plain paired spawns work |

## Open Questions

1. **Where does the per-skill survey record live?** Options: a new section in `docs/tooling.md` (already a hot, 900-line
   file and the work plan's F10 trims it), a page `docs/skills-survey.md`, or a planning note. Recommend a page under `docs/`
   for people (ADR-0048), cited by the Survey table; the planner decides with the author. Mind F10 moving the criteria.
2. **Is "vendor a skill from a marketplace-published repository" allowed?** ADR-0014's vendored rule covers skills "no
   marketplace publishes". `mattpocock` and `superpowers` publish plugins that fail points 2 and 4 as a whole. Needs an
   ADR-0014 amendment approved by the author. Recommend yes, per skill.
3. **Which commit is the T1 state?** D-02 sits in `02-CONTEXT.md`; the author must confirm that this is the decomposition the
   todo means. If the author supplied a later one, pick that state.
4. **Token budget for the trials** (work plan says ~2.5M). Five trials with 2-3 arms each exceed it unless T4/T5 are
   short prompts. The planner should cost it and ask before a second iteration.
5. **Does the author want `receiving-code-review` at all?** It overlaps ADR-0044 and the evidence rule; shortlist it only
   because it is the single candidate near the critical-thinking wish.

## Environment Availability

| Dependency | Required by | Available | Version | Fallback |
|---|---|---|---|---|
| `gh` CLI authenticated | reading candidates, pin checks | yes | logged in as `aanbrn` | WebFetch of raw URLs |
| `mise x -- scripts/lint.sh`, `scripts/doctor.sh` | verification | not run here | - | - |
| Docker | `:command-service:check` only if Kotlin changes | not needed (no Kotlin touched) | - | - |

## Validation Architecture

| Property | Value |
|---|---|
| Framework | repository gates, no unit tests; `checkGsdConfigPolicy`, `checkToolingInventory`, `claude-tracking` step of `scripts/doctor.sh` with `scripts/test-doctor.sh` |
| Quick run | `mise x -- ./gradlew checkGsdConfigPolicy checkToolingInventory --console=plain` |
| Full | `mise x -- scripts/lint.sh`, `scripts/doctor.sh`, `reuse lint` (per the task) |

| Requirement | Behaviour | Check |
|---|---|---|
| (1) criteria | `docs/tooling.md` "Review criteria" holds the selection criteria | `scripts/lint.sh` (prettier, vale, typos, link-cycles) |
| (2) survey record | one verdict row per installed and stage-C skill; architecture track mapped to four agents | link-cycles, vale; a grep of the page for each skill name in `.claude/skills/` and the plugin skills |
| (3) checkpoint | shortlist reaches the author before any trial | process; the plan has a `checkpoint:human-verify` task, trials after it |
| (4) adoption | provenance, licence, `claude-tracking`, `agent_skills` in both files | `reuse lint`, `doctor.sh`, `checkGsdConfigPolicy`, `scripts/test-doctor.sh` |
| (5) owner | skill exists and `orchestrate-gsd` cites it | doctor `claude-tracking`, link-cycles (no link back, ADR-0029) |
| (6) todo closed | the pending file is gone and STATE/ROADMAP references updated | `gsd-tools` todo verb |

Wave 0 gaps: none for tests. `scripts/test-doctor.sh` needs a case only if a new skill directory is added.

## Security Domain

ASVS does not apply (no running code). The real risk is prompt injection through third-party skill text: skills are
prompts an agent obeys. Controls: Markdown-only rule, SHA pin, read before vendoring, never enable a hook-bearing
plugin (`superpowers`, `codex-plugin-cc`), `plannotator review-renovate`'s own audit flags the injection surface of PR text.
[CITED: ADR-0014; search snippet] Do not put secrets or the user's name in search queries (none were used).

## Sources

### Primary (read at source, `gh api`, 2026-12-20)
- mattpocock/skills: `codebase-design` (SKILL, DEEPENING, DESIGN-IT-TWICE), `improve-codebase-architecture`, `domain-modeling`, `grilling`, `code-review` (head), `wait-what`, `writing-for-agents` (head), README, `.claude-plugin/*`
- obra/superpowers: `receiving-code-review`, `verification-before-completion`, `requesting-code-review`, `brainstorming` (head), tree (hooks)
- ciembor/agent-rules-books: `a-philosophy-of-software-design` SKILL and mini
- jwilger/agent-skills `event-modeling` SKILL and `nine-steps.md`; lexler/skill-factory; TrogonStack/agentskills (4 skills)
- Jeffallan/claude-skills `the-fool`; vercel/ai `adr-skill`; affaan-m/ECC ADR skill; EveryInc `architecture-strategist`; openai/skills `gh-fix-ci`; openai/codex-plugin-cc tree
- Repository: todo, work plan stages B and C, `docs/tooling.md`, ADR-0004/0014/0029/0032/0043/0048, `orchestrate-gsd`, `.planning/config.json`, `.gitignore`, `scripts/doctor.sh`, `plan-phase.md`, `loop-hook-dispatch.md`, `02-CONTEXT.md`, `261212-e7v-RESEARCH.md`
### Secondary / LOW (search snippets only)
- skills.sh, tessl, claudeskills.info registry pages for the unread candidates; Renovate-review skills; C4 skills

## Metadata

**Confidence:** stack and approval path HIGH (read in repo); candidate verdicts MEDIUM (read at source, never run);
trial outcomes unknown by design. **Research date:** 2026-12-20. **Valid until:** about 2027-01-03 (community repos move
weekly: `mattpocock/skills` pushed the day before this research).

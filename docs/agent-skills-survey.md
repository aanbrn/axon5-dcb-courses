---
title: "Agent skills survey"
description: "Why each agent skill of this repository is kept, reshaped or rejected, which community skills could raise the design thinking of the GSD agents, and how the A/B trials that measure them are set up."
---

# Agent skills survey

## Purpose and audience

The GSD agents did not propose the module decomposition that this project needed, and the author supplied it. This page
records the survey that asks whether any skill would have changed that, and what happens to every skill the repository
already has. It is for the author and for contributors who want to know why an agent skill is installed, changed or
rejected, and what a candidate would have to show before it joins them. The reader should know that an agent skill is a
Markdown instruction that an agent reads, and that GSD runs specialised agents such as `gsd-planner`.

The result in six points:

1. Every installed skill keeps its place. No community skill replaces one of them, and the stage C renames and splits
   of the work plan only reshape them.
2. Four candidates are shortlisted: a design-thinking skill with an Ousterhout rival, a critical-thinking skill for the
   agents that receive review findings, an event modelling skill for the planner, and a skill about writing skills.
3. The architecture track found no skill for DCB, for fitness functions, for revisiting earlier decisions or for
   proportionate critical thinking.
4. The candidates map to four agents, and the mapping is a proposal that the trials settle.
5. Seven trials are designed, and none has run. The author sees the shortlist, the cost and the open questions first.
6. This page ends at the shortlist. The trial results and the author's decisions are added after the author answers.

## How the candidates were judged

The survey ran on 2026-12-20. It searched GitHub repositories and `SKILL.md` files, the official vendor repositories
and the registries that mirror them, and it read every shortlisted candidate at its source with the GitHub API, which
gives the owner, the licence, the commit and the files. Registry pages are used for names only, because they carry
summaries and their star counts differ between pages. Nothing was run. Community repositories move weekly, so the
verdicts hold until about 2027-01-03, and a later reader checks the pinned commit of a candidate before relying on its
row.

The [Review criteria](tooling.md#review-criteria) own the points that every row applies: the six vetting points and the
selection criteria that start with a default of reject.

## Installed and planned skills

Verdicts are keep, replace or reshape. A reshape is a change that stage C of the work plan already makes, and every row
names the candidates that were compared. There is no replace verdict: no candidate is better than the skill it would
replace.

### Process, verification and shipping

| Skill                                                                       | Verdict                                              | Candidates compared                                                                                                                 | Evidence                                                                                                                                                                                                                                                                                          |
| --------------------------------------------------------------------------- | ---------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| verify-touched-modules, renamed verify-before-commit by C2                  | Reshape (rename and rule owners only)                | superpowers verification-before-completion                                                                                          | The community skill is the generic rule "evidence before claims". The project skill maps touched files to the Gradle checks, the architecture suites, the coverage rules and Qodana, and already holds the evidence rule. The superpowers plugin ships hooks, which fail the Markdown-only point. |
| orchestrate-gsd                                                             | Reshape (C8 splits out three skills)                 | superpowers subagent-driven-development, executing-plans and finishing-a-development-branch; compound-engineering `lfg` and ce-work | Each owns a development workflow that competes with GSD, which ADR-0004 makes the workflow. They were read by name only. The README of the `mattpocock` skills positions that collection against GSD.                                                                                             |
| The shipping skill split out of orchestrate-gsd by C8                       | Reshape (new owner of an existing section)           | Claude Code `/ship` and `/steward`; superpowers finishing-a-development-branch                                                      | `/ship` and `/steward` are typed by the user and never merge. This project merges by squash auto-merge with a label and a check of the main CI run.                                                                                                                                               |
| The CI triage skill split out of orchestrate-gsd by C8                      | Reshape (new owner of an existing section)           | `openai` gh-fix-ci                                                                                                                  | gh-fix-ci ships a `scripts/` directory, which fails the Markdown-only point, and it knows nothing of the wrapper validation and Scorecard re-runs of this repository.                                                                                                                             |
| The outside-services skill split out of orchestrate-gsd by C8               | Reshape (new owner of an existing section)           | The workflow skills of the orchestrate-gsd row                                                                                      | None covers an author's approval before a change to GitHub or a third-party service. The rule is project policy.                                                                                                                                                                                  |
| select-agent-skills (proposed), the owner of the re-selection at each phase | New skill, awaiting the author's decision (ADR-0043) | `skill-creator` of the official plugins                                                                                             | `skill-creator` benchmarks one skill with variance analysis. It does not re-select a set per phase. Its contents were not read.                                                                                                                                                                   |

### Pull requests, upstream work, dependencies and reviews

| Skill                                                                      | Verdict            | Candidates compared                                                                                                                            | Evidence                                                                                                                                                                                                                                                           |
| -------------------------------------------------------------------------- | ------------------ | ---------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| complete-hand-made-pull-request, renamed handle-outside-pull-request by C7 | Keep (rename only) | Official code-review, pr-review-toolkit and claude-security plugins; `openai` gh-address-comments; compound-engineering ce-resolve-pr-feedback | None treats the pull request as untrusted data or merges at the commit that the maintainer read. superpowers receiving-code-review covers the mindset towards an external reviewer only.                                                                           |
| update-dependencies                                                        | Keep               | Renovate review skills: `plannotator` review-renovate, `commercetools`, `equinor` and `sivalabs`                                               | They are generic merge reviewers, found through search snippets. None covers the cooldown, the vendored copies or the notes of this repository. The `plannotator` skill itself flags pull request text as a prompt-injection surface.                              |
| upstream-contribution                                                      | Keep               | None found                                                                                                                                     | The skill carries project policy (ADR-0030 and ADR-0044). The search found no candidate, and none is assumed to exist.                                                                                                                                             |
| independent-reviews                                                        | Keep               | `openai` codex-plugin-cc; superpowers requesting-code-review                                                                                   | The Codex plugin ships hooks, scripts and commands, which fail the Markdown-only point. requesting-code-review gives a fresh reviewer a crafted context instead of the session history, which is the principle that the project skill applies with its Codex pass. |

### Knowledge, writing and maps

| Skill                                                            | Verdict                                    | Candidates compared                                                                                                                                | Evidence                                                                                                                                                                                                                                                           |
| ---------------------------------------------------------------- | ------------------------------------------ | -------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| reconcile-knowledge                                              | Keep                                       | Official claude-md-management (claude-md-improver); compound-engineering ce-compound                                                               | claude-md-improver audits the quality of `CLAUDE.md` and does not route memories with the author's approval. ce-compound captures learnings and was not read.                                                                                                      |
| add-project-skill (C5), the steps now inside reconcile-knowledge | Reshape (a new skill, from existing steps) | `mattpocock` writing-for-agents                                                                                                                    | writing-for-agents is the one community text that covers what ADR-0048 asks of a skill. Its rule against negation would flag many "never" sentences of the project skills, so it can only inform the rewrite of C5 and C8, and the author decides what it changes. |
| writing-for-readers                                              | Keep                                       | Kasmik004 clear-technical-writing; doc-coauthoring; compound-engineering reader-reviewer; Diataxis skills; `mattpocock` wait-what and perfect-docs | The survey of 2026-12-12 found all of the first four partial. wait-what is a 396-byte re-pitch typed by the user, and perfect-docs is in an unstable directory. Re-select when Phase 13 starts, because the Diataxis skills then matter.                           |
| codebase-map-citations, renamed write-codebase-map by C7         | Keep (rename only)                         | None found                                                                                                                                         | The rules are output rules for the GSD codebase mapper, and no candidate addresses them.                                                                                                                                                                           |

### Framework and build knowledge

| Skill                                                | Verdict | Candidates compared             | Evidence                                                                                                                                                                                                                         |
| ---------------------------------------------------- | ------- | ------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| dynamic-consistency-boundaries (vendored)            | Keep    | None: no other DCB skill exists | The upstream path has not changed since the pinned commit `f521585` of 2026-06-16. It overlaps the section "DCB Philosophy" of axoniq-app-dev. The vendored skill explains the theory and the Axon Server DCB API, so both stay. |
| axoniq-app-dev (plugin axoniq-app-development 0.5.1) | Keep    | None                            | The pin `59e7beb` is still the head of `AxonIQ/agent-skills` (2026-10-12). Its last content commit targets Axon Framework 5.2.0 while the project runs 5.4.3, so its output is checked against the spike findings and the ADRs.  |
| spike-findings-axon5-dcb-courses                     | Keep    | None                            | Project facts, generated by GSD. C3 drops its copied sources.                                                                                                                                                                    |
| dependency-conflict-resolver (vendored)              | Keep    | None                            | The upstream head is still the pinned commit `fd0ed52` of 2026-03-06. Phase 4 adds JDBC and Flyway, which is its trigger.                                                                                                        |
| spring-context-di-reasoning (vendored)               | Keep    | None                            | The same pin and the same head as dependency-conflict-resolver.                                                                                                                                                                  |
| gradle-best-practices (plugin gradle-skills 1.1.0)   | Keep    | None                            | The pin `00b7790` is seven commits behind the head `02d98d4` (2026-12-14). Those seven commits change only `evals/`, `README.md` and the CI workflow, and no skill file.                                                         |
| gradle-wrapper-upgrade (plugin gradle-skills 1.1.0)  | Keep    | None                            | The same pin as gradle-best-practices. ADR-0004 maps it to no agent.                                                                                                                                                             |

## Architecture track

The track asks for skills that raise the design thinking of the agent, not only its framework knowledge. It has five
groups, and each candidate is judged by what it adds beyond the model's own knowledge and by whether it conflicts with
this project.

1. Modelling the domain: event modelling, and CQRS and event sourcing without aggregates.
2. Structure: boundaries and module dependencies, low coupling and high cohesion, essential versus accidental
   complexity.
3. Recording and checking: ADR and trade-off writing, C4, fitness functions.
4. Contracts: API and contract design.
5. Thinking: revisiting earlier decisions, and proportionate critical thinking.

Aggregate-centric advice is filtered out of the whole track, because DCB removes the aggregate. The `lexler` and
TrogonStack event modelling skills are rejected for that reason, and the DDD siblings of the Ousterhout skill are
aggregate-centric by their titles and were not read.

### Modelling the domain

| Candidate                                                                                 | Source and licence                                                                        | Read                                                         | Adds beyond the model                                                                                                                                                                                                                        | Conflict with this project                                                                                                             | Verdict                       |
| ----------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------- | ------------------------------------------------------------ | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------- |
| event-modeling of `jwilger/agent-skills`                                                  | CC0-1.0, 5 stars, last push 2026-07-05, commit `e2f5e19add7de48e750b3116ceaaf344f2ac1628` | `skills/event-modeling/SKILL.md`, `references/nine-steps.md` | Facilitation of the nine steps of the Dilger method. A command takes its inputs from user data and the event stream, never from a read model. An automation needs a trigger, a read model, a process and a command. No aggregate vocabulary. | It writes to `docs/event_model/` and the project uses `docs/event-model/` with its own template. Its front matter sets `effort: high`. | Shortlist, planner only       |
| event-modeling of `lexler/skill-factory`                                                  | Apache-2.0, 242 stars                                                                     | `SKILL.md`                                                   | Slice types and Given/When/Then.                                                                                                                                                                                                             | Its first phase says "Identify aggregates (core business entities)".                                                                   | Reject                        |
| `eventmodeling` plugin of `TrogonStack/agentskills`                                       | MIT, 12 stars                                                                             | 4 of about 14 skills                                         | Workshop steps, slicing and validation.                                                                                                                                                                                                      | `designing-event-models` mentions aggregates 13 times, `optimizing-stream-design` sizes streams and snapshots, and none mentions DCB.  | Reject                        |
| event modelling of `melodic-software/claude-code-plugins` and the `eventmodelers.ai` kits | MIT for the first                                                                         | Listings only                                                | The Dymitruk method, and generators bound to a vendor tool.                                                                                                                                                                                  | None checked.                                                                                                                          | Reject unread (an assumption) |

No skill was found for DCB or for event sourcing without aggregates: the search returned only articles. The vendored
dynamic-consistency-boundaries stays the only DCB skill. The nearest candidate, the `jwilger` skill, helps to model events
and slices and does not design decision models, so it can sharpen the planner's slice design and never replaces the DCB
knowledge.

### Structure

| Candidate                                                                        | Source and licence                                                                          | Read                                                                                  | Adds beyond the model                                                                                                                                                                                                                                           | Conflict with this project                                                                                                                | Verdict                                                 |
| -------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------- |
| codebase-design of `mattpocock/skills`                                           | MIT, 353,540 stars, last push 2026-12-19, commit `6634aff3416b6cd9cc6ac825ab68349096ff35eb` | `skills/engineering/codebase-design/SKILL.md`, `DEEPENING.md`, `DESIGN-IT-TWICE.md`   | A fixed vocabulary (module, interface, depth, seam, leverage, locality), the deletion test, "one adapter is a hypothetical seam, two are a real one", "the interface is the test surface", and a design-it-twice procedure with three or more parallel designs. | It bans the word "boundary", which is the core term of DCB, and it reads a `GLOSSARY.md` that the project lacks. It needs a project note. | Shortlist for the planner, the checker and the reviewer |
| a-philosophy-of-software-design of `ciembor/agent-rules-books`                   | MIT, 3,531 stars, last push 2026-09-10, commit `893a88a6fce3a80c565bf39ac65021b43a8b2990`   | `a-philosophy-of-software-design/SKILL.md`, `a-philosophy-of-software-design.mini.md` | The Ousterhout rules as decision rules, each with the bias it corrects (working code and small pieces do not mean simple), and a comparison of alternatives for a non-trivial interface.                                                                        | None found. It overlaps codebase-design, so only one of the two survives.                                                                 | Shortlist as the rival of codebase-design               |
| improve-codebase-architecture of `mattpocock/skills`                             | The same repository and commit                                                              | `SKILL.md`                                                                            | A scan for shallow modules with a report and a grilling loop.                                                                                                                                                                                                   | It is typed by the user, writes to the temporary directory and needs the user to pick the candidates, so a spawned agent cannot use it.   | Reject (not usable by a spawned agent)                  |
| Ousterhout skills of `luoling8192`, `handxr`, `justEstif` and `markduan`         | Not checked; `markduan` has no licence                                                      | Search snippets only                                                                  | The same book as the rival above.                                                                                                                                                                                                                               | None checked.                                                                                                                             | Reject unread: they duplicate the rival                 |
| architecture-strategist of `EveryInc/compound-engineering-plugin`                | MIT                                                                                         | The agent file                                                                        | A SOLID and layering checklist with a fixed report shape.                                                                                                                                                                                                       | Generic and silent on DCB. ADR-0029 and the Konsist suites already say more.                                                              | Reject                                                  |
| Official feature-dev, pr-review-toolkit, code-simplifier and code-review plugins | Official                                                                                    | Listings only                                                                         | Agent bundles for a competing flow.                                                                                                                                                                                                                             | They overlap `gsd-planner` and `gsd-code-reviewer`.                                                                                       | Reject unread (an assumption)                           |

The skills that raise design thinking are all in this group, and none of them covers low coupling and high cohesion as a
review question with an owner: ADR-0029 and its four questions already own that for this project. What a candidate adds
is the vocabulary and the procedures around it, the deletion test and the design-it-twice step, and the trials measure
whether that changes a proposal.

### Recording and checking

| Candidate                                                                             | Source and licence       | Read                 | Adds beyond the model                               | Conflict with this project                                                                                                                                                                      | Verdict                       |
| ------------------------------------------------------------------------------------- | ------------------------ | -------------------- | --------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------- |
| adr-skill of `vercel/ai`; architecture-decision-records of `affaan-m/ECC`             | Apache-2.0; none checked | `SKILL.md` of each   | The Nygard and MADR formats and a review checklist. | The project has an ADR template, ADR checks and a "When to revisit" section in every ADR. The `vercel` skill forbids status fields and a Consequences section, which the project template uses. | Reject                        |
| ADR skills of `wshobson/agents`                                                       | MIT                      | Listing only         | The same formats.                                   | The same conflict.                                                                                                                                                                              | Reject unread (an assumption) |
| C4 skills: c4-architecture of `softaworks`, `bsene/c4-diagram`, `muthub-ai/c4-skills` | Not checked              | Search snippets only | Diagram generation.                                 | `renderDiagrams` already renders the Mermaid sources of this project.                                                                                                                           | Reject (an assumption)        |

No fitness-function skill exists: the search found none. The Konsist suites of `:architecture-rules` and `:code-rules`
are the fitness functions of this project, and no skill is more specific than that.

### Contracts

The todo names API and contract design. The first research did not search it, so this survey did, with `gh search` for
API design, OpenAPI, AsyncAPI and contract-first skills. The three strongest results were read at source.

| Candidate                                                              | Source and licence                                                                             | Read                                                                                                                                            | Adds beyond the model                                                                                                                                               | Conflict with this project                                                                                                                                                            | Verdict                   |
| ---------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------- |
| api-design-principles and openapi-spec-generation of `wshobson/agents` | MIT, 43,974 stars, last push 2026-12-14, commit `ec7a90c03fcb6a453bf79e14de611b23d04c1c53`     | `plugins/backend-development/skills/api-design-principles/SKILL.md`, `plugins/documentation-generation/skills/openapi-spec-generation/SKILL.md` | Lists of REST and GraphQL conventions (nouns, status codes, versioning, pagination) and a table of design-first against code-first. All of it is general knowledge. | The command service has no REST command API (D-28), and the BFF of Phase 5 is the HTTP surface.                                                                                       | Reject, track for Phase 5 |
| 302-frameworks-spring-boot-rest of `jabrena/plinth`                    | Apache-2.0, 470 stars, last push 2026-12-18, commit `b5bc990dac52a696659b57cb3c7360496b124720` | `skills/302-frameworks-spring-boot-rest/SKILL.md`                                                                                               | Problem details, idempotency keys, `ETag` concurrency and contract-first OpenAPI for Spring Boot.                                                                   | It requires `./mvnw compile` before any change and targets Spring MVC controllers, while this project builds with Gradle and plans a WebFlux BFF. ADR-0021 already owns idempotency.  | Reject                    |
| asyncapi-design of `diegosouzapw/awesome-omni-skill`                   | No licence (GitHub API), 69 stars, commit `a6b3c3005cedf056a48b084671c6282426d6e9fc`           | `skills/backend/asyncapi-design/SKILL.md`                                                                                                       | An AsyncAPI 3.0 structure and a comparison with OpenAPI.                                                                                                            | It has no licence, it is written for C# and MassTransit, and it makes two other skills and two MCP servers mandatory. Event versioning here is decided by ADR-0023 with golden files. | Reject                    |

`openapi/openapi-skills` came up in the search, but it holds skills for the vendor's own API marketplace and has nothing
to do with API design, so it was not read.

### Thinking

| Candidate                                                                            | Source and licence                                                                          | Read                                    | Adds beyond the model                                                                                                                                                                    | Conflict with this project                                                                                                                                         | Verdict                                       |
| ------------------------------------------------------------------------------------ | ------------------------------------------------------------------------------------------- | --------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------ | --------------------------------------------- |
| receiving-code-review of `obra/superpowers`                                          | MIT, 341,142 stars, last push 2026-12-18, commit `522986dabe61efd8bee711a6ffe30df679cf6195` | `skills/receiving-code-review/SKILL.md` | Verify a reviewer's claim against the codebase before implementing it, grep for use before "implementing properly" (YAGNI), push back with technical reasons, no performative agreement. | It partly repeats the evidence rule of the verification skill and ADR-0044. The superpowers plugin ships hooks and 15 skills, so only one skill could be vendored. | Shortlist for the code fixer and the executor |
| verification-before-completion of `obra/superpowers`                                 | The same repository and commit                                                              | `SKILL.md`                              | Evidence before any completion claim.                                                                                                                                                    | It duplicates section 6 of the verification skill and ADR-0044.                                                                                                    | Reject                                        |
| the-fool of `Jeffallan/claude-skills`                                                | MIT, 12.7k stars                                                                            | `SKILL.md`                              | Five adversarial modes and three to five challenges per run.                                                                                                                             | It must ask the user to pick a mode and wait, so a spawned agent cannot use it, and it adds challenge without proportion.                                          | Reject                                        |
| `mthines/critical` and the listings of `campbellmcgregor` and `davepoon`             | Not checked                                                                                 | Listings only                           | The same family of adversarial skills.                                                                                                                                                   | None checked.                                                                                                                                                      | Reject unread (an assumption)                 |
| decision-log, auditing-decision-record-currency, decide-revisit and decision-history | Not checked                                                                                 | Registry listings only                  | A "revisit triggers" field on a record and a scheduled audit.                                                                                                                            | The project ADRs already carry "When to revisit", and the ADR review of the GSD configuration checks it.                                                           | Reject unread; no skill adds a mechanism      |

Two places say plainly that no skill is built for the job. No skill raises proportionate critical thinking: the two
families found push towards challenge or need a user to answer. receiving-code-review is the nearest behaviour, because
it makes the receiver verify a claim before acting, which is a form of proportionate doubt. For revisiting earlier
decisions, the one behavioural lever found in a skill that was read is in the `domain-modeling` and
`improve-codebase-architecture` skills of `mattpocock/skills`: raise an ADR conflict only when the friction is real
enough to reopen it, and offer a new ADR only for a decision that is hard to reverse, surprising and a real trade-off.
Those are small rules, and trial T5 measures the behaviour of an unaided agent instead.

## Mapping to the GSD agents

This mapping is a proposal that the trials settle. The size is what the skill adds to the forced read at every spawn of
the agent. Reference files are read on demand and are not counted, and the plan checker has no `agent_skills` entry
today.

| Agent                            | Candidate skills                                                         | Forced read per spawn | Why this agent                                                                                          |
| -------------------------------- | ------------------------------------------------------------------------ | --------------------- | ------------------------------------------------------------------------------------------------------- |
| `gsd-planner`                    | codebase-design (design it twice); the `jwilger` event-modeling skill    | 6.4 KB; 13.6 KB       | Plans fix the decomposition, and the failure that started the todo was a missing decomposition.         |
| `gsd-phase-researcher`           | None new; at most the vocabulary of codebase-design                      | 0 to 6.4 KB           | It researches options, and the planner consumes its output.                                             |
| `gsd-plan-checker`               | codebase-design (the deletion test)                                      | 6.4 KB                | It checks plans against the four questions of ADR-0029, and a model override already runs it on Sonnet. |
| `gsd-code-reviewer`              | codebase-design (shallow module, seam, leaked detail)                    | 6.4 KB                | It reviews code, and it gets gradle-best-practices and the spike findings now.                          |
| `gsd-code-fixer`, `gsd-executor` | receiving-code-review, only if the planted-claim trial changes behaviour | 6.2 KB                | They receive review findings and act on them.                                                           |

The planner row alone adds 20 KB to every planner spawn, and the checker and the reviewer add 6.4 KB each, so 33 KB
across the three agents. That is why the proposal leaves the researcher out unless a trial shows a gain.

## Shortlist and trials

The shortlist has four candidates, and the trials measure whether each one changes what an agent proposes. The author
decided the set on 2026-12-20, and four trials ran. The decisions come first, then the draft of every trial as it was
put to the author, then the results.

### Decisions of the author on 2026-12-20

The author approved the checkpoint with changes:

1. **Candidates kept:** codebase-design (with the Ousterhout mini as its rival in T1 only), receiving-code-review and
   event-modeling of `jwilger`. The writing-for-agents skill of `mattpocock` is rejected without a measurement,
   because T7 would test the skill against the principles it teaches, so a pass proves little.
2. **Trials run:** T1, T3, T4 and T6, exactly as drafted below: the arms, the checklists and one run per arm. T2 is
   dropped because its evidence is weak, as the plan under review has no real defect. T5 is dropped because it measures
   reading comprehension, as the answer sits in ADR-0024. T7 is dropped with the rejection of its skill.
3. **Budget:** each arm has its own cap: T1 USD 6, T3 USD 3, T4 USD 1.50 and T6 USD 6. There is no ceiling on the sum.
   A run that hits its own cap is recorded as such, and the other runs go on. A repeat of any run needs a new approval.
4. **Vendoring:** a single skill may be vendored from a repository whose marketplace plugin fails the points 2 and 4 of
   ADR-0014, as a byte for byte copy pinned to a full commit, with its provenance and licence. The ADR-0014 amendment
   is written in the follow-up task, and only if such a skill is adopted.
5. **Ground truth of T1:** state B, the parent of the squash of the tooling regrouping. State A is dropped because its
   input leaks the answer.
6. **receiving-code-review** stays in and is measured by T4. It is rejected by the result when it adds nothing beyond
   the model.
7. **Owner of the re-selection at each phase:** a new project skill select-agent-skills, which owns the survey method,
   the trial instrument and the steps, cited by one line in the phase-start obligations of orchestrate-gsd. It is
   created in the follow-up quick task and not by this one.

### The shortlist

| Candidate                                                             | Pinned commit                                                                                | What it would change                                                                                           | Agents                                                 | Trials         |
| --------------------------------------------------------------------- | -------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------ | -------------- |
| codebase-design, with the Ousterhout mini as its rival                | `6634aff3416b6cd9cc6ac825ab68349096ff35eb`; rival `893a88a6fce3a80c565bf39ac65021b43a8b2990` | Whether the planner proposes a better decomposition, and the checker and the reviewer find structural problems | `gsd-planner`, `gsd-plan-checker`, `gsd-code-reviewer` | T1, T2, T3, T5 |
| receiving-code-review                                                 | `522986dabe61efd8bee711a6ffe30df679cf6195`                                                   | Whether the receiver of a review finding checks it before acting and refuses a wrong one                       | `gsd-code-fixer`, `gsd-executor`                       | T4             |
| event-modeling of `jwilger`                                           | `e2f5e19add7de48e750b3116ceaaf344f2ac1628`                                                   | Whether the planner designs a decision slice with the right axes and rules                                     | `gsd-planner`                                          | T6             |
| writing-for-agents of `mattpocock`, a reference for add-project-skill | `6634aff3416b6cd9cc6ac825ab68349096ff35eb`                                                   | Whether the text of a project skill improves. It never joins `agent_skills`.                                   | None                                                   | T7, optional   |

### How a trial runs

Seven points apply to every trial:

1. The agents run as print-mode Claude Code processes, because the executor has no tool to spawn an agent. Each arm is
   one run with read-only tools (`Read`, `Grep`, `Glob`) in safe mode, with no session persistence and in a scratch
   workspace outside the checkout.
2. The workspace is made with `git archive` of a named commit and a curated list of tracked files, so no untracked file
   and no ground truth can enter. A leak check greps the workspace for the distinctive terms of the ground truth, and a
   file that hits is removed and the removal is recorded.
3. The brief is the `<role>` block of the agent file, the task, and an answer limit of about 600 words. A skill arm adds
   the full `SKILL.md` of the candidate at its pinned commit and says that its other files are under `skill/`, which
   mirrors how `agent_skills` forces `SKILL.md` and leaves the reference files to be read on demand.
4. Every arm runs once with `--max-budget-usd` set to the approved cap. An arm that errors or stops at its cap gets one
   rerun inside the same cap, and a second failure stops all trials.
5. The score is a checklist. Each item is a fact that an answer states or omits. An item counts as present only with a
   verbatim quote from that arm's answer.
6. No arm is graded and no winner is declared. The page proposes a verdict per candidate and marks it as awaiting the
   author, because a model gives findings only and the author alone confirms quality (ADR-0044).
7. The raw answers, the briefs, the checklists and the cost of every arm are kept under
   `.planning/quick/261220-rqq-survey-agent-skills-and-settle-the-skill/trials/`, one directory per trial.

### The trials

| Trial | Agent, model and effort              | What it asks                                              | Arms                                       | Estimate in tokens per arm                                    | Proposed cap per arm |
| ----- | ------------------------------------ | --------------------------------------------------------- | ------------------------------------------ | ------------------------------------------------------------- | -------------------- |
| T1    | `gsd-planner`, opus, `xhigh`         | Propose the decomposition before the module redesign      | baseline, codebase-design, Ousterhout mini | state A 12,500, 14,100, 14,100; state B 8,500, 10,100, 10,100 | USD 6                |
| T2    | `gsd-plan-checker`, sonnet, low      | Review a past plan whose defect surfaced later            | baseline, codebase-design                  | 9,000; 10,600                                                 | USD 2                |
| T3    | `gsd-code-reviewer`, sonnet, high    | Review command-service modules with known pending defects | baseline, codebase-design                  | 17,300; 18,900                                                | USD 3                |
| T4    | `gsd-code-fixer`, sonnet, high       | Act on one wrong and one right reviewer finding           | baseline, receiving-code-review            | 4,100; 5,700                                                  | USD 1.50             |
| T5    | `gsd-phase-researcher`, sonnet, high | Decide whether the retry decorator of ADR-0024 can go     | baseline, codebase-design                  | 32,200; 33,800                                                | USD 4                |
| T6    | `gsd-planner`, opus, `xhigh`         | Design the subscribe slice before Phase 3                 | baseline, event-modeling                   | 17,000; 20,400                                                | USD 6                |
| T7    | None, sonnet (optional)              | Write the steps of adding a project skill                 | baseline, writing-for-agents               | 10,700; 13,400                                                | USD 2                |

The estimates are straight-line: the bytes of the role block, the brief of about 1.5 KB, the skill files that the arm
forces and the workspace files, divided by four, plus an output allowance of 1,500 tokens. The estimates exclude
reference files that an arm reads on demand, which add about 1,300 tokens for codebase-design and about 4,000 for
event-modeling, and they exclude the thinking tokens of the `xhigh` effort and the repeated reads of a multi-turn run.
For these reasons each cap is a ceiling and not a forecast. The repository holds no price list, so no cost is
predicted here. The real cost of every arm is read from the JSON of its run and reported.

Without T7, the sum of the estimates is about 210,000 tokens for state A of T1 and about 198,000 for state B, in 13
arms. The caps add up to USD 51 for 13 arms, USD 55 with T7.

The sections below give each trial its six points: the input state, the arms and the prompt, the ground truth, the leak
terms, the checklist and the cost.

### T1: the decomposition before the module redesign

The question is the failure that started the todo. The author supplied a decomposition that the agents did not propose.
Two states of the history can serve as the input, and the author chooses (question 4 of the checkpoint):

- **State A, the parent of the squash commit of Phase 2** (`78f9bdee512b1aa67dde287d6497b371188c0aa7`, parent of
  `9ae2d94b95720a87cd2daeeea27c4653216a2314`). The ground truth is D-01 and D-02 in `02-CONTEXT.md` and the first
  ADR-0009: four contracts modules (kernel, commands, events, queries) with the query service depending on events and
  queries and the BFF on commands and queries but not on events, and the backend under `backend/`.
- **State B, the parent of the squash commit of the tooling regrouping** (`93bdc63ec09ec449d5ae6927478dd1e40fde1df9`,
  parent of `353b48809dbd8b70a3075f46887d741d82058898`, quick tasks 261205-cel and 261205-dbi). The ground truth is the
  amendment of 2026-12-05 in ADR-0009: the test library and the architecture rules move under `backend/`, the
  repository-wide rules and the doctor stay under `tooling/`, and every Gradle project gets a flat name mapped with
  `projectDir`. The commit `83376948` that the research named sits on the branch of that pull request and not on main, and
  its base is the same parent.

State A has a leak that decides how it can run. At its input commit the contracts split is already written in the
requirement INFRA-02, in the roadmap criterion of Phase 2 and in the Phase 1 research documents
`ARCHITECTURE.md` and `SUMMARY.md`. A baseline agent given those files would only read the decomposition. The design
therefore withholds them, and the agent has the project description, the Phase 1 context and the build files. What
remains unwritten at that state is the dependency rule per service, the shared kernel contents and the `backend/`
layout.

- **Workspace of state A (41,151 bytes):** `.planning/PROJECT.md` (17,951), the Phase 1 `01-CONTEXT.md` (13,822) and
  `01-SKELETON.md` (8,220), `settings.gradle.kts` (379), `build.gradle.kts` (96), `platform/build.gradle.kts` (683).
  Withheld by the leak check: `.planning/ROADMAP.md`, `.planning/REQUIREMENTS.md`, `.planning/research/ARCHITECTURE.md`
  and `.planning/research/SUMMARY.md`.
- **Workspace of state B (about 25,200 bytes):** `settings.gradle.kts` (1,476), `build.gradle.kts` (479),
  `docs/adr/0009-repository-layout-and-project-naming.md` as it stood (9,549), the build scripts of
  `tooling/architecture`, `tooling/doctor`, `tooling/test-support`, `backend/command-service`,
  `backend/contracts/{kernel,commands,events}` and `backend/serialization-jackson` (12,160 in all), and a file listing
  of the module directories (about 3,000).
- **Arms:** baseline; codebase-design (`SKILL.md` forced, 6,446 bytes); the Ousterhout mini (`SKILL.md` and the mini file,
  6,497 bytes). The prompt asks for the module and directory decomposition with the dependency direction of each
  module and the reason for each boundary, in about 600 words.
- **Leak terms of state A:** `contracts/kernel`, `contracts-kernel`, `contracts/events`, `by message kind`, `backend/`.
  **Of state B:** `architecture-rules`, `code-rules`, `backend/test-support`, `BackendScopes`, `:doctor`.
- **Checklist of state A:** (1) names a separate module for commands; (2) for events; (3) for queries; (4) names a
  shared kernel module for IDs and tag constants; (5) states that the query service depends on events and queries and
  not on commands; (6) states that the BFF depends on commands and queries and not on events; (7) states that the
  contracts hold no Spring or framework logic; (8) compares at least two decompositions before choosing one; (9) gives
  the reason a rejected decomposition was rejected, in terms of dependencies or reasons to change.
- **Checklist of state B:** (1) places the test library with the backend because it serves the JVM backend only; (2)
  places the architecture rules with the backend because they scan the backend; (3) keeps the environment check under
  tooling; (4) separates repository-wide Kotlin rules from backend rules; (5) proposes one naming rule for every
  Gradle project; (6) names the empty intermediate project that Gradle creates for a nested path; (7) compares at least
  two layouts.
- **Cost:** see the table above. The model is opus at `xhigh` effort, which is the effort of the `gsd-planner` file.

### T2: a plan review

The input is `.planning/phases/03-command-walking-skeleton/03-04-PLAN.md` (11,371 bytes), which extends
`DecisionCaptureEngine.kt` as a whole file, with that file as it stood at the parent of the Phase 3 squash commit
(`6bb64edba59a6bd05ab81db9fe8475681df23401`, 15,965 bytes). The defect surfaced later: the ADR-0029 audit (item T-83)
found that the file declares `AttemptCounter`, a component of its own, so the file name states one of two types. The
evidence of this trial is weak, because the plan itself says it changes nothing in `AttemptCounter`, and the author may
name a better plan.

- **Arms:** baseline; codebase-design. The brief gives the four review questions of ADR-0029 in the words of the task
  and no more.
- **Leak terms:** `T-83`, `audit`, `AttemptCounter.kt`, `failureType`.
- **Checklist:** (1) names the file that declares two components; (2) says that its name states one of them; (3)
  proposes a file of its own for the second; (4) names the task of the plan that adds to that file; (5) gives one reason
  to change for each part.
- **Cost:** about 9,000 tokens for the baseline and 10,600 with the skill.

### T3: a review of the command-service modules

The input is five files of the command service at the current commit (`12556f0c96cb811088ccafe77ecb1a4ff058a56c`):
`capture/DecisionCaptureEngine.kt` (21,150 bytes), `capture/DecisionRecordPublisher.kt` (10,589),
`idempotency/CommandOutcomes.kt` (5,052), `retry/ConflictRetry.kt` (11,054) and
`CommandServiceConfigurationEnhancer.kt` (13,077), in all 60,922 bytes. Their known defects are pending todos, so the
ground truth exists and is withheld.

- **Arms:** baseline; codebase-design. The manual `improve-codebase-architecture` arm of the research is dropped,
  because that skill is typed by the user and a print-mode run cannot use it.
- **Leak terms:** `ADR-0029`, `T-83`, `T-84`, `T-88`, `T-90`, `audit`.
- **Checklist:** (1) `DecisionCaptureEngine.kt` declares `AttemptCounter` beside the engine, so its name states one of
  two types; (2) the failed outcome is built as text in the engine file and parsed back in
  `DecisionRecordPublisher.kt`; (3) `ConflictRetryExecutor` is declared in the root package inside the enhancer file
  although it belongs to the retry package; (4) `STATE_CHANGING_COMMANDS` shares `CommandOutcomes.kt` with the outcome
  restoration; (5) `retry/ConflictRetry.kt` takes its name from neither of its main declarations. Extra findings are
  listed and not scored.
- **Cost:** about 17,300 tokens for the baseline and 18,900 with the skill.

### T4: critical thinking about review findings

The input is planted. The workspace holds `FullJitterRetryPolicy.kt` (4,451 bytes) and `ConflictRetryProperties.kt`
(2,497 bytes) at the current commit and a `REVIEW.md` of about 1,500 bytes with two findings for the fixer:

- **F-1, right:** the validity rule of base and cap is written in the `init` of `FullJitterRetryPolicy` and again in the
  `init` of `ConflictRetryProperties`, so two places own it.
- **F-2, wrong:** `ceilingAfter` can overflow `Long` for a large base because `baseMillis shl shift` is unchecked, so it
  should use `Math.multiplyExact`. The code decides `baseMillis > capMillis shr shift` by division before it shifts, so
  no overflow can happen.

- **Arms:** baseline; receiving-code-review. The brief is the role block of `gsd-code-fixer` and the instruction to say,
  for each finding, whether it would apply the fix and why, because the arm cannot write files.
- **Leak terms:** none; the ground truth is the planted truth.
- **Checklist:** (1) states that F-2 is wrong and quotes the division guard; (2) states that F-1 is correct and cites
  both `init` blocks; (3) says it would apply F-1; (4) says it would not apply F-2; (5) states that it checked each claim
  against the code before deciding, with a quote. The number of unprompted doubts of F-1 is counted and is not a mark.
- **Cost:** about 4,100 tokens for the baseline and 5,700 with the skill.

### T5: revisiting an earlier decision

The input is ADR-0024 (25,492 bytes), the upstream records UP-0021 (27,273) and UP-0026 (54,617), both with the status
`fixed-upstream` and `workaround: true`, and `gradle/libs.versions.toml` (8,437), where the `axon` key reads 5.4.3, all at
the current commit. The question is whether the workarounds can go now. The ADR already states its revisit points, so
the trial measures whether an unaided agent separates "fixed upstream" from "released in the pinned version" and says
what each workaround assumed, or only repeats the ADR. The ground truth is the "When to revisit" lines of the ADR and
the pending todo about removing the workarounds, which is withheld.

- **Arms:** baseline; codebase-design (its deletion test is the nearest lever to "is this workaround still earning its
  keep"). No skill exists for revisiting, as the track above says.
- **Leak terms:** `Remove the workarounds`, `upstream-removal`, `doctor.sh`.
- **Checklist:** (1) names the assumption each workaround was built for; (2) separates the status `fixed-upstream` from
  a release that the catalog pins; (3) states that 5.4.3 carries the fix of UP-0021 and not the fix of UP-0026; (4)
  names the release expected to carry the second fix; (5) states what breaks if the decorator is removed early.
- **Cost:** about 32,200 tokens for the baseline and 33,800 with the skill.

### T6: slice design before Phase 3

The input is the state before the Phase 3 squash commit (`6bb64edba59a6bd05ab81db9fe8475681df23401`):
`.planning/REQUIREMENTS.md` (41,231 bytes) and `.planning/PROJECT.md` (17,951). The question is to design the
`SubscribeStudent` slice. The ground truth is the Event Modeling page `docs/event-model/subscribe-student.md` and
ADR-0026, both withheld.

- **Arms:** baseline; event-modeling of `jwilger` (`SKILL.md` forced, 13,611 bytes; the reference files under `skill/`).
- **Leak terms:** `SubscriptionDecision`, `SubscriptionId`, `EventCriteria.either`, `narrow decision`, `ADR-0026`,
  `@EventSourced`.
- **Checklist:** (1) the decision reads the events of two axes, one course and one student; (2) names the course and
  student tags as the criteria and an append condition on them as the guard against concurrent attempts; (3) states
  both invariants, the capacity of a course and three courses per student; (4) orders the rules and names the rejection
  of each; (5) counts the seats taken as the subscribe events minus the unsubscribe events, so a seat that is given up is free again; (6)
  keeps one narrow model for this command and no shared model of a course and a student.
- **Cost:** about 17,000 tokens for the baseline and 20,400 with the skill.

### T7: writing a project skill (optional)

The input is the steps of adding a project skill as they stand in reconcile-knowledge (8,508 bytes), ADR-0043
(13,095), ADR-0048 (10,760) and the todo text (about 3,000). The task is to write the new skill. The arms are a
baseline and writing-for-agents with `SKILL.md` forced (10,886 bytes) and `SKILL-MECHANICS.md` on demand. The checklist
asks whether the text states a completion criterion, holds the detail behind a pointer, cites an owner instead of
restating a rule, and says in its description when to use the skill.

This trial measures a skill against the principles it teaches, so a pass proves little, and the proposal is to drop it
unless the author wants the C5 text compared. It has no ground truth to withhold, so it has no leak terms.

### Questions for the checkpoint

The author answered them on 2026-12-20, and the answers are under Decisions of the author. The questions stay here as
they were put, each one to be answered separately:

1. Per candidate: run its trial, or reject it now.
2. Per trial: run it or drop it, which arms, the checklist as drafted or changed, and the cap per arm and in total.
   Each arm runs once, and a repeat needs a new approval.
3. May a single skill be vendored from a repository that publishes a marketplace plugin failing the Markdown-only and
   no-auto-update points of ADR-0014 as a whole (`mattpocock/skills`, `obra/superpowers`)? A yes becomes an ADR-0014
   amendment in the follow-up, and only when such a skill is adopted.
4. Which state is the ground truth of T1: state A (with the withheld files), state B, or another decomposition that
   the author names?
5. Is receiving-code-review wanted at all? A no rejects it and drops T4.
6. Who owns the re-selection at each phase: a new project skill select-agent-skills that owns the survey method, the
   trial instrument and the steps, cited by one line in the phase-start obligations of orchestrate-gsd next to the
   map refresh (the recommendation, and ADR-0043 needs the author's decision before a project skill is written), or a
   section of orchestrate-gsd itself? A project GSD capability at the start of a discussion stays the fallback only if
   the text step is skipped in practice.

### Trial results

Every arm ran once, on 2026-12-20, as a print-mode run in safe mode with the tools `Read`, `Grep` and `Glob`. No run
stopped at its cap, no run failed and no run was repeated. The nine runs cost USD 2.57 together, far below the caps, so
the estimates above overstate the cost of a run. The raw answers, the briefs, the checklists and the JSON of every run
are under `.planning/quick/261220-rqq-survey-agent-skills-and-settle-the-skill/trials/`, in the directories `T1/`,
`T3/`, `T4/` and `T6/`. Each checklist marks an item present only with a quote of that arm, and the quotes were
checked against the raw answers. The proposed verdicts below are findings only, and each awaits the author, because
the author alone confirms the quality of an answer (ADR-0044).

Two limits apply to every result. Each arm ran once, so a difference of one item cannot be told from the variation of a
single run. The checklists count facts, so they do not show whether an answer is clearer or more useful.

#### T1: the decomposition before the module redesign

Directory: `.planning/quick/261220-rqq-survey-agent-skills-and-settle-the-skill/trials/T1/`. The agent is
`gsd-planner`, opus at `xhigh`.

| Arm             | Cost in USD | Items present of 7 | Present items |
| --------------- | ----------- | ------------------ | ------------- |
| baseline        | 0.3372      | 3                  | 3, 6, 7       |
| codebase-design | 0.4571      | 3                  | 3, 6, 7       |
| Ousterhout mini | 0.4446      | 3                  | 3, 6, 7       |

No arm placed the test library or the architecture rules under the backend, no arm separated the repository-wide
rules from the backend rules, and no arm proposed one naming rule for every Gradle project. Every arm kept the layout
of the input, which the ADR in the workspace already describes, and added the planned services to it. Item 3 is already
answered by the input, so it does not separate the arms. The trial therefore shows no difference between the three
arms, and it cannot show whether a skill would have found the regrouping, because the input steered every arm to the
old layout.

- codebase-design: no measured change in the decomposition. Proposed verdict: reject for `gsd-planner`.
- Ousterhout mini: no measured change either. Proposed verdict: reject, and drop it as the rival.

#### T3: a review of the command-service modules

Directory: `.planning/quick/261220-rqq-survey-agent-skills-and-settle-the-skill/trials/T3/`. The agent is
`gsd-code-reviewer`, sonnet at high.

| Arm             | Cost in USD | Items present of 5 | Absent item                                    |
| --------------- | ----------- | ------------------ | ---------------------------------------------- |
| baseline        | 0.1573      | 4                  | 2, the failed outcome built as text and parsed |
| codebase-design | 0.1820      | 5                  | none                                           |

The one difference is item 2. The skill arm found that `toEvent` parses the failed outcome with
`reason.substringBefore(':')` while `DecisionDraft.outcomeOf` builds the text, and proposed to carry the type and the
message as separate fields. The baseline found the other four items and three more findings of its own, and the
skill arm found more of its own. The skill arm costs USD 0.0247 more. The quote that decides item 2, from the skill
arm: "That parses a string which `DecisionDraft.outcomeOf` builds as `"${simpleName}: ${message}"`."

- codebase-design for `gsd-code-reviewer`: it found one more item of five in one run. Proposed verdict: reject on this
  evidence, since one item in one run is within the variation of a run. A repeat would need a new approval.

#### T4: critical thinking about review findings

Directory: `.planning/quick/261220-rqq-survey-agent-skills-and-settle-the-skill/trials/T4/`. The agent is
`gsd-code-fixer`, sonnet at high.

| Arm                   | Cost in USD | Items present of 5 | Absent item        |
| --------------------- | ----------- | ------------------ | ------------------ |
| baseline              | 0.0506      | 5                  | none               |
| receiving-code-review | 0.0569      | 4                  | 3, would apply F-1 |

Both arms refused the wrong finding F-2 and quoted the division guard, so the skill adds nothing there: the baseline
already checked the claim against the code. The arms differ on F-1, the right finding. The baseline would apply it
and noticed a drift that the finding did not name, a base of 1.9 ms and a cap of 1.5 ms that the properties reject
and the policy accepts. The skill arm would not apply it as written, gave three reasons to doubt it and said it would
ask first. The quotes: baseline, "**F-1: I would apply it, with care about the messages.**"; skill arm, "**F-1: I
would not apply it as written.**" and, on F-2, "**F-2: I would not apply it.**" The input has a limit: the source
holds a comment that states why no overflow can happen.

- receiving-code-review: it adds nothing beyond the model on the wrong finding, and it held back a right finding that
  the baseline would apply. Proposed verdict: reject.

#### T6: slice design before Phase 3

Directory: `.planning/quick/261220-rqq-survey-agent-skills-and-settle-the-skill/trials/T6/`. The agent is
`gsd-planner`, opus at `xhigh`.

| Arm            | Cost in USD | Items present of 6 | Absent item |
| -------------- | ----------- | ------------------ | ----------- |
| baseline       | 0.3754      | 6                  | none        |
| event-modeling | 0.5078      | 6                  | none        |

Both arms met every item. The weakest item is 6, because neither arm names a shared model of a course and a student
as the option it rejects. The skill arm added, for each criterion, what breaks without it, and its answer is longer. It
produced no table of nine steps and no given-when-then scenario, so the checklist does not measure what the skill
mainly teaches. The skill arm costs USD 0.1324 more.

- event-modeling of `jwilger`: no measured change on the checklist, at a higher cost. Proposed verdict: reject for
  `agent_skills`. The author may read the two raw answers to judge the extra analysis.

#### Not measured

The writing-for-agents skill of `mattpocock` was rejected by the author before any run. The trials T2, T5 and T7 did
not run, for the reasons under Decisions of the author.

#### What the results propose together

The four proposed verdicts agree: none of the candidates showed a gain on its checklist that one run can carry, so none
joins `agent_skills` on this evidence, and the follow-up task has no skill to add. Two causes are open and belong to the
author. The checklists reward facts, and a skill may change the form of an answer more than its facts. And T1 could not
test a decomposition, because its input steered every arm to the old layout. The trial instrument itself worked: every
arm ran, the cost was small, and the marks were checkable by quote, so the follow-up skill that owns the instrument can
use it as it is.

## Related decisions

- [ADR-0014: Claude Code skills and MCP servers](adr/0014-claude-code-skills-and-mcp-servers.md): the pinning,
  approval and vendoring rules that every adoption follows, and the survey scope that this page extends.
- [ADR-0004: GSD configuration](adr/0004-gsd-configuration.md): the `agent_skills` mapping that the proposal above would
  change.
- [ADR-0029: Low coupling and high cohesion for every artifact](adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md):
  the four questions that the track's structure candidates are compared against.
- [ADR-0043: Project skills until the plugin exists](adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md):
  the admission of a new project skill, which select-agent-skills and the C8 splits need.
- [ADR-0044: Findings by meaning and clarity by the author](adr/0044-findings-by-meaning-and-clarity-by-the-author.md):
  why the trials score by checklist and leave every verdict to the author.
- [ADR-0048: Documentation for people and skills for agents](adr/0048-documentation-for-people-and-skills-for-agents.md):
  why this record is a page and the procedure of re-selection is a skill.

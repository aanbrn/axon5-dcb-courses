---
title: "Agent skills survey"
description: "Why each agent skill of this repository is kept, reshaped or rejected, which community skills could raise the design thinking of the GSD agents, and what the A/B trials that measured them found."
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
2. Four candidates were shortlisted: a design-thinking skill with an Ousterhout rival, a critical-thinking skill for the
   agents that receive review findings, an event modelling skill for the planner, and a skill about writing skills.
3. The architecture track found no skill for DCB, for fitness functions, for revisiting earlier decisions or for
   proportionate critical thinking. For essential versus accidental complexity and for trade-off writing it found
   candidates, and none passes the criteria.
4. The candidates were mapped to four agents, and the trials tested that mapping.
5. Four of the seven designed trials ran, in nine runs that cost USD 2.57 together. No candidate showed a gain that one
   run can carry.
6. The author confirmed on 2026-12-20 that the four measured candidates are rejected, so the follow-up adopts nothing.
   The decisions of the author are recorded under Shortlist and trials.

## How the candidates were judged

The survey ran on 2026-12-20. It searched GitHub repositories and `SKILL.md` files, the official vendor repositories
and the registries that mirror them, and it read every shortlisted candidate at its source with the GitHub API, which
gives the owner, the licence, the commit and the files. Registry pages are used for names only, because they carry
summaries and their star counts differ between pages. Nothing was run. Community repositories move weekly, so the
verdicts hold until about 2027-01-03, and a later reader checks the pinned commit of a candidate before relying on its
row.

The [Review criteria](adr/0014-claude-code-skills-and-mcp-servers.md#review-criteria) own the points that every row
applies: the six vetting points and the selection criteria that start with a default of reject.

## Installed and planned skills

Verdicts are keep, replace or reshape. A reshape is a change that stage C of the work plan already makes, and every row
names the candidates that were compared. There is no replace verdict: no candidate is better than the skill it would
replace.

### Process, verification and shipping

| Skill                                                            | Verdict                                                                                                                  | Candidates compared                                                                                                                 | Evidence                                                                                                                                                                                                                                                                                          |
| ---------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------ | ----------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| verify-before-commit (renamed from verify-touched-modules)       | Reshape (rename and rule owners only)                                                                                    | superpowers verification-before-completion                                                                                          | The community skill is the generic rule "evidence before claims". The project skill maps touched files to the Gradle checks, the architecture suites, the coverage rules and Qodana, and already holds the evidence rule. The superpowers plugin ships hooks, which fail the Markdown-only point. |
| orchestrate-gsd                                                  | Reshape (C8 splits out three skills)                                                                                     | superpowers subagent-driven-development, executing-plans and finishing-a-development-branch; compound-engineering `lfg` and ce-work | Each owns a development workflow that competes with GSD, which ADR-0004 makes the workflow. They were read by name only. The README of the `mattpocock` skills positions that collection against GSD.                                                                                             |
| The shipping skill split out of orchestrate-gsd by C8            | Reshape (new owner of an existing section)                                                                               | Claude Code `/ship` and `/steward`; superpowers finishing-a-development-branch                                                      | `/ship` and `/steward` are typed by the user and never merge. This project merges by squash auto-merge with a label and a check of the main CI run.                                                                                                                                               |
| The CI triage skill split out of orchestrate-gsd by C8           | Reshape (new owner of an existing section)                                                                               | `openai` gh-fix-ci                                                                                                                  | gh-fix-ci ships a `scripts/` directory, which fails the Markdown-only point, and it knows nothing of the wrapper validation and Scorecard re-runs of this repository.                                                                                                                             |
| The outside-services skill split out of orchestrate-gsd by C8    | Reshape (new owner of an existing section)                                                                               | The workflow skills of the orchestrate-gsd row                                                                                      | None covers an author's approval before a change to GitHub or a third-party service. The rule is project policy.                                                                                                                                                                                  |
| select-agent-skills, the owner of the re-selection at each phase | New skill, decided by the author on 2026-12-20 (decision 7, ADR-0043) and created by quick task 261221-9zi on 2026-12-21 | `skill-creator` of the official plugins                                                                                             | `skill-creator` benchmarks one skill with variance analysis. It does not re-select a set per phase. Its contents were not read.                                                                                                                                                                   |

### Pull requests, upstream work, dependencies and reviews

| Skill                                                                                                         | Verdict            | Candidates compared                                                                                                                            | Evidence                                                                                                                                                                                                                                                           |
| ------------------------------------------------------------------------------------------------------------- | ------------------ | ---------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| handle-incoming-pull-request (renamed from complete-hand-made-pull-request, then handle-outside-pull-request) | Keep (rename only) | Official code-review, pr-review-toolkit and claude-security plugins; `openai` gh-address-comments; compound-engineering ce-resolve-pr-feedback | None treats the pull request as untrusted data or merges at the commit that the maintainer read. superpowers receiving-code-review covers the mindset towards an external reviewer only.                                                                           |
| update-dependencies                                                                                           | Keep               | Renovate review skills: `plannotator` review-renovate, `commercetools`, `equinor` and `sivalabs`                                               | They are generic merge reviewers, found through search snippets. None covers the cooldown, the vendored copies or the notes of this repository. The `plannotator` skill itself flags pull request text as a prompt-injection surface.                              |
| upstream-contribution                                                                                         | Keep               | None found                                                                                                                                     | The skill carries project policy (ADR-0030 and ADR-0044). The search found no candidate, and none is assumed to exist.                                                                                                                                             |
| independent-reviews                                                                                           | Keep               | `openai` codex-plugin-cc; superpowers requesting-code-review                                                                                   | The Codex plugin ships hooks, scripts and commands, which fail the Markdown-only point. requesting-code-review gives a fresh reviewer a crafted context instead of the session history, which is the principle that the project skill applies with its Codex pass. |

### Knowledge, writing and maps

| Skill                                                         | Verdict                                                                                                                           | Candidates compared                                                                                                                                | Evidence                                                                                                                                                                                                                                                           |
| ------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| reconcile-knowledge                                           | Keep                                                                                                                              | Official claude-md-management (claude-md-improver); compound-engineering ce-compound                                                               | claude-md-improver audits the quality of `CLAUDE.md` and does not route memories with the author's approval. ce-compound captures learnings and was not read.                                                                                                      |
| add-project-skill, made from the steps of reconcile-knowledge | Reshape (a new skill from existing steps), decided by the author on 2026-12-20 and created by quick task 261221-q5e on 2026-12-21 | `mattpocock` writing-for-agents                                                                                                                    | writing-for-agents is the one community text that covers what ADR-0048 asks of a skill. Its rule against negation would flag many "never" sentences of the project skills, so it can only inform the rewrite of C5 and C8, and the author decides what it changes. |
| writing-for-readers                                           | Keep                                                                                                                              | Kasmik004 clear-technical-writing; doc-coauthoring; compound-engineering reader-reviewer; Diataxis skills; `mattpocock` wait-what and perfect-docs | The survey of 2026-12-12 found all of the first four partial. wait-what is a 396-byte re-pitch typed by the user, and perfect-docs is in an unstable directory. Re-select when Phase 13 starts, because the Diataxis skills then matter.                           |
| write-codebase-map (renamed from codebase-map-citations)      | Keep (rename only)                                                                                                                | None found                                                                                                                                         | The rules are output rules for the GSD codebase mapper, and no candidate addresses them.                                                                                                                                                                           |

### Framework and build knowledge

| Skill                                                | Verdict | Candidates compared             | Evidence                                                                                                                                                                                                                         |
| ---------------------------------------------------- | ------- | ------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| dynamic-consistency-boundaries (vendored)            | Keep    | None: no other DCB skill exists | The upstream path has not changed since the pinned commit `f521585` of 2026-06-16. It overlaps the section "DCB Philosophy" of axoniq-app-dev. The vendored skill explains the theory and the Axon Server DCB API, so both stay. |
| axoniq-app-dev (plugin axoniq-app-development 0.5.1) | Keep    | None                            | The pin `59e7beb` is still the head of `AxonIQ/agent-skills` (2026-10-12). Its last content commit targets Axon Framework 5.2.0 while the project runs 5.4.3, so its output is checked against the spike findings and the ADRs.  |
| spike-findings-axon5-dcb-courses                     | Keep    | None                            | Project facts, generated by GSD. C3 dropped its copied sources.                                                                                                                                                                  |
| dependency-conflict-resolver (vendored)              | Keep    | None                            | The upstream head is still the pinned commit `fd0ed52` of 2026-03-06. Phase 4 adds JDBC and Flyway, which is its trigger.                                                                                                        |
| spring-context-di-reasoning (vendored)               | Keep    | None                            | The same pin and the same head as dependency-conflict-resolver.                                                                                                                                                                  |
| gradle-best-practices (plugin gradle-skills 1.1.0)   | Keep    | None                            | The pin `00b7790` is seven commits behind the head `02d98d4` (2026-12-14). Those seven commits change only `evals/`, `README.md` and the CI workflow, and no skill file.                                                         |
| gradle-wrapper-upgrade (plugin gradle-skills 1.1.0)  | Keep    | None                            | The same pin as gradle-best-practices. ADR-0004 maps it to no agent.                                                                                                                                                             |

## The Axon Framework contribution plugin (2026-12-25)

The author approved the plugin `axoniq-framework-contribution` 1.4.2 on 2026-12-25, because this project now contributes
to Axon Framework. The survey of Phase 2 had rejected it before that was the case. It loads where its marketplace is
pinned in `.claude/settings.json`, and the reason for the change stands in
[ADR-0014](adr/0014-claude-code-skills-and-mcp-servers.md#more-information).

Each of its four skills adds knowledge of Axon Framework that the model does not have by itself:

- `axoniq-framework-contribute-code`: the design rules of framework components, such as `org.jspecify` null annotations
  instead of Jakarta ones and no builder pattern on infrastructure components.
- `axoniq-framework-contribute-docs`: the layout and writing rules of the reference guide, such as plain ASCII and samples
  for both Spring Boot and plain Java.
- `axoniq-framework-contribute-review`: the review checklist of the framework, with `@since` tags, the update of the
  reference guide and the tests of configuration classes.
- `axoniq-framework-contribute-pr-comments`: an order for working through the review comments of a pull request, one at a
  time.

Criterion 14 counts every skill of a plugin, because a plugin cannot be enabled for one of them. `claude plugin details`
estimates about 353 tokens that the listing of the four adds to every session, and about 2.7k to 5.9k tokens on each use
of one.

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

| Candidate                                                                                 | Source and licence                                                                        | Read                                                         | Adds beyond the model                                                                                                                                                                                                                        | Conflict with this project                                                                                                             | Verdict                                                                           |
| ----------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------- | ------------------------------------------------------------ | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------- |
| event-modeling of `jwilger/agent-skills`                                                  | CC0-1.0, 5 stars, last push 2026-07-05, commit `e2f5e19add7de48e750b3116ceaaf344f2ac1628` | `skills/event-modeling/SKILL.md`, `references/nine-steps.md` | Facilitation of the nine steps of the Dilger method. A command takes its inputs from user data and the event stream, never from a read model. An automation needs a trigger, a read model, a process and a command. No aggregate vocabulary. | It writes to `docs/event_model/` and the project uses `docs/event-model/` with its own template. Its front matter sets `effort: high`. | Shortlisted for the planner, rejected by the author after the trials (decision 8) |
| event-modeling of `lexler/skill-factory`                                                  | Apache-2.0, 242 stars                                                                     | `SKILL.md`                                                   | Slice types and Given/When/Then.                                                                                                                                                                                                             | Its first phase says "Identify aggregates (core business entities)".                                                                   | Reject                                                                            |
| `eventmodeling` plugin of `TrogonStack/agentskills`                                       | MIT, 12 stars                                                                             | 4 of about 14 skills                                         | Workshop steps, slicing and validation.                                                                                                                                                                                                      | `designing-event-models` mentions aggregates 13 times, `optimizing-stream-design` sizes streams and snapshots, and none mentions DCB.  | Reject                                                                            |
| event modelling of `melodic-software/claude-code-plugins` and the `eventmodelers.ai` kits | MIT for the first                                                                         | Listings only                                                | The Dymitruk method, and generators bound to a vendor tool.                                                                                                                                                                                  | None checked.                                                                                                                          | Reject unread (an assumption)                                                     |

No skill was found for DCB or for event sourcing without aggregates: the search returned only articles. The vendored
dynamic-consistency-boundaries stays the only DCB skill. The nearest candidate, the `jwilger` skill, helps to model events
and slices and does not design decision models, so it can sharpen the planner's slice design and never replaces the DCB
knowledge.

### Structure

| Candidate                                                                        | Source and licence                                                                                                                        | Read                                                                                  | Adds beyond the model                                                                                                                                                                                                                                           | Conflict with this project                                                                                                                                                                                                        | Verdict                                                                                                                                     |
| -------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------- |
| codebase-design of `mattpocock/skills`                                           | MIT, 353,540 stars, last push 2026-12-19, commit `6634aff3416b6cd9cc6ac825ab68349096ff35eb`                                               | `skills/engineering/codebase-design/SKILL.md`, `DEEPENING.md`, `DESIGN-IT-TWICE.md`   | A fixed vocabulary (module, interface, depth, seam, leverage, locality), the deletion test, "one adapter is a hypothetical seam, two are a real one", "the interface is the test surface", and a design-it-twice procedure with three or more parallel designs. | It bans the word "boundary", which is the core term of DCB, and it reads a `GLOSSARY.md` that the project lacks. It needs a project note.                                                                                         | Shortlisted for the planner, the checker and the reviewer, rejected by the author after the trials (decision 8)                             |
| a-philosophy-of-software-design of `ciembor/agent-rules-books`                   | MIT, 3,531 stars, last push 2026-09-10, commit `893a88a6fce3a80c565bf39ac65021b43a8b2990`                                                 | `a-philosophy-of-software-design/SKILL.md`, `a-philosophy-of-software-design.mini.md` | The Ousterhout rules as decision rules, each with the bias it corrects (working code and small pieces do not mean simple), and a comparison of alternatives for a non-trivial interface.                                                                        | None found. It overlaps codebase-design, so only one of the two survives.                                                                                                                                                         | Shortlisted as the rival of codebase-design, rejected by the author after T1 (decision 8)                                                   |
| improve-codebase-architecture of `mattpocock/skills`                             | The same repository and commit                                                                                                            | `SKILL.md`                                                                            | A scan for shallow modules with a report and a grilling loop.                                                                                                                                                                                                   | It is typed by the user, writes to the temporary directory and needs the user to pick the candidates, so a spawned agent cannot use it.                                                                                           | Reject (not usable by a spawned agent)                                                                                                      |
| Ousterhout skills of `luoling8192`, `handxr`, `justEstif` and `markduan`         | Not checked; `markduan` has no licence                                                                                                    | Search snippets only                                                                  | The same book as the rival above.                                                                                                                                                                                                                               | None checked.                                                                                                                                                                                                                     | Reject unread: they duplicate the rival                                                                                                     |
| architecture-strategist of `EveryInc/compound-engineering-plugin`                | MIT                                                                                                                                       | The agent file                                                                        | A SOLID and layering checklist with a fixed report shape.                                                                                                                                                                                                       | Generic and silent on DCB. ADR-0029 and the Konsist suites already say more.                                                                                                                                                      | Reject                                                                                                                                      |
| Official feature-dev, pr-review-toolkit, code-simplifier and code-review plugins | Official                                                                                                                                  | Listings only                                                                         | Agent bundles for a competing flow.                                                                                                                                                                                                                             | They overlap `gsd-planner` and `gsd-code-reviewer`.                                                                                                                                                                               | Reject unread (an assumption)                                                                                                               |
| hickey of `srid/emanote`                                                         | AGPL-3.0 in its `LICENSE` file (the API reports none), 968 stars, last push 2026-07-26, commit `9d0103737216e5f36f3642eadb31e39dcb9c95f1` | `.claude/skills/hickey/SKILL.md` (27,254 bytes)                                       | Rich Hickey's simple against easy as a review method: count the concerns braided together, and judge a change by its structure and not by passing tests.                                                                                                        | It is the skill of one project, tied to that project's `/do` flow and written to fork an Explore agent. Forced into an agent it adds 27 KB, four times codebase-design, and its licence is AGPL-3.0 where this repository is MIT. | Reject                                                                                                                                      |
| simplify-codebase of `tt-a1i/simplify-codebase`                                  | MIT, 534 stars, last push 2026-09-04, commit `5da55efcb52db690e7406f06f827a23b15da2706`                                                   | `SKILL.md` (8,790 bytes) and the file listing                                         | A read-only survey mode that ranks evidence for deleting dead code, duplicate state and abstractions with no owner, and a change mode with checks.                                                                                                              | Its subject is code that exists, not a decomposition that is still to be chosen, and the repository ships `agents/` and `visualization/` next to the skill. detekt, Qodana and the architecture suites already flag dead code.    | Reject; a candidate for the next re-selection, where a trial would ask whether its survey mode finds problems that the code reviewer misses |
| prune-complexity of `sorrycc/skills`                                             | MIT, 301 stars, last push 2026-12-19, commit `46dcafce7ec7a8a0ba3524a4647b370661a09465`                                                   | `skills/prune-complexity/SKILL.md` (1,694 bytes)                                      | An order to cut accidental complexity three to ten times, with exhaustive unions and characterisation tests, and to name what blocks the cut as essential complexity.                                                                                           | The user types it (`disable-model-invocation`), it orders the agent to change code, and its goal is fewer lines, a measure that this project does not use.                                                                        | Reject                                                                                                                                      |
| simplify-code of `ericrisco/rsc-harness`                                         | MIT, 745 stars, last push 2026-12-19, commit `6e6b4c193053dcb6b933a66c8b86327e55c3ffcc`                                                   | `skills/simplify-code/SKILL.md` (6,115 bytes)                                         | A loop of bound, characterise, baseline, reduce, verify and explain, for behaviour-preserving simplification of a bounded scope.                                                                                                                                | A refactoring procedure for code that works, not a way to judge a decomposition. The repository is a harness with `scripts/`, `package.json` and a `manifest.json` around its skills.                                             | Reject                                                                                                                                      |

The skills that raise design thinking are all in this group, and none of them covers low coupling and high cohesion as a
review question with an owner: ADR-0029 and its questions already own that for this project. What a candidate adds
is the vocabulary and the procedures around it, the deletion test and the design-it-twice step, and the trials measure
whether that changes a proposal.

No skill separates essential from accidental complexity as a design question. The search used `gh search code` for
`SKILL.md` files that contain "accidental complexity", "essential complexity" and "essential accidental", and
`gh search repos` for the same phrases with the word "skill" added. The four candidates above are the ones that treat
the subject. They treat accidental complexity as something to delete from code that exists, and prune-complexity names
essential complexity only as the limit of a cut. The nearest candidate already on the shortlist is the Ousterhout rival, whose
rules come from a book about managing complexity. The lean-thinking skill of `liza-mas/liza` (Apache-2.0, 435 stars) was
read to its head and measures waste in a flow of work, not complexity in a design, so it is not a candidate for this topic.

### Recording and checking

| Candidate                                                                                                                           | Source and licence                                                                                                                | Read                                          | Adds beyond the model                                                                                                                            | Conflict with this project                                                                                                                                                                      | Verdict                       |
| ----------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------ | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------- |
| adr-skill of `vercel/ai`; architecture-decision-records of `affaan-m/ECC`                                                           | Apache-2.0; none checked                                                                                                          | `SKILL.md` of each                            | The Nygard and MADR formats and a review checklist.                                                                                              | The project has an ADR template, ADR checks and a "When to revisit" section in every ADR. The `vercel` skill forbids status fields and a Consequences section, which the project template uses. | Reject                        |
| ADR skills of `wshobson/agents`                                                                                                     | MIT                                                                                                                               | Listing only                                  | The same formats.                                                                                                                                | The same conflict.                                                                                                                                                                              | Reject unread (an assumption) |
| C4 skills: c4-architecture of `softaworks`, `bsene/c4-diagram`, `muthub-ai/c4-skills`                                               | Not checked                                                                                                                       | Search snippets only                          | Diagram generation.                                                                                                                              | `renderDiagrams` already renders the Mermaid sources of this project.                                                                                                                           | Reject (an assumption)        |
| architecture-trade-off-skill of `deshpandetanmay`                                                                                   | MIT in its `LICENSE` file (the API reports none), 1 star, last push 2026-11-28, commit `5ca08ed6b053f3a09b8b3b73f3c9093434a9f70f` | `SKILL.md` (7,522 bytes)                      | Options scored against weighted characteristics in a matrix, with a recommendation.                                                              | It is the free preview of a paid skill and links to its sale page, and it asks the user three or four questions per turn, so a spawned agent cannot use it.                                     | Reject                        |
| assessing-software-architecture-quality of `moeedhy`                                                                                | No licence file, 0 stars, last push 2026-10-02, commit `2444579e228d5527b78e66444613159b4ee436f7`                                 | `SKILL.md` (8,669 bytes) and the file listing | An evidence-based architecture assessment that ends in the smallest reversible change, with the trade-offs stated and fitness functions defined. | It has no licence, and it ships Python scoring scripts, a CI workflow and about 40 files, which fail points 1 and 2 of the vetting.                                                             | Reject                        |
| mcaf-adr-writing of `managedcode/Storage`, adr-writer of `oxbshw/LLM-Agents-Ecosystem-Handbook`, decision of `sohaibt/product-mode` | Not checked                                                                                                                       | Search listings only                          | Decision and trade-off write-ups.                                                                                                                | None checked.                                                                                                                                                                                   | Reject unread (an assumption) |

Trade-off writing needs no skill of its own here. The project [ADR template](templates/adr.md) already asks every ADR for Decision Drivers, Considered Options and Pros
and Cons of the Options, so a skill would add only a method of weighing the options. The search used `gh search code` for
`SKILL.md` files that contain "trade-off analysis", "tradeoff", "architecture trade-offs", "ATAM" and "options
considered", and `gh search repos` for trade-off analysis skills. The two candidates that were read are rejected above.

No skill is built for fitness functions. The search found none whose subject they are, and the one skill that names them
is the `moeedhy` assessment above, which lists them as one step of a broad review and is rejected for its licence and
scripts. The Konsist suites of `:backend-rules` and `:code-rules` are the fitness functions of this project, and no
skill is more specific than that.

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

| Candidate                                                                            | Source and licence                                                                          | Read                                    | Adds beyond the model                                                                                                                                                                    | Conflict with this project                                                                                                                                         | Verdict                                                                                       |
| ------------------------------------------------------------------------------------ | ------------------------------------------------------------------------------------------- | --------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------ | --------------------------------------------------------------------------------------------- |
| receiving-code-review of `obra/superpowers`                                          | MIT, 341,142 stars, last push 2026-12-18, commit `522986dabe61efd8bee711a6ffe30df679cf6195` | `skills/receiving-code-review/SKILL.md` | Verify a reviewer's claim against the codebase before implementing it, grep for use before "implementing properly" (YAGNI), push back with technical reasons, no performative agreement. | It partly repeats the evidence rule of the verification skill and ADR-0044. The superpowers plugin ships hooks and 15 skills, so only one skill could be vendored. | Shortlisted for the code fixer and the executor, rejected by the author after T4 (decision 8) |
| verification-before-completion of `obra/superpowers`                                 | The same repository and commit                                                              | `SKILL.md`                              | Evidence before any completion claim.                                                                                                                                                    | It duplicates section 6 of the verification skill and ADR-0044.                                                                                                    | Reject                                                                                        |
| the-fool of `Jeffallan/claude-skills`                                                | MIT, 12.7k stars                                                                            | `SKILL.md`                              | Five adversarial modes and three to five challenges per run.                                                                                                                             | It must ask the user to pick a mode and wait, so a spawned agent cannot use it, and it adds challenge without proportion.                                          | Reject                                                                                        |
| `mthines/critical` and the listings of `campbellmcgregor` and `davepoon`             | Not checked                                                                                 | Listings only                           | The same family of adversarial skills.                                                                                                                                                   | None checked.                                                                                                                                                      | Reject unread (an assumption)                                                                 |
| decision-log, auditing-decision-record-currency, decide-revisit and decision-history | Not checked                                                                                 | Registry listings only                  | A "revisit triggers" field on a record and a scheduled audit.                                                                                                                            | The project ADRs already carry "When to revisit", and the ADR review of the GSD configuration checks it.                                                           | Reject unread; no skill adds a mechanism                                                      |

Two places say plainly that no skill is built for the job. No skill raises proportionate critical thinking: the two
families found push towards challenge or need a user to answer. receiving-code-review is the nearest behaviour, because
it makes the receiver verify a claim before acting, which is a form of proportionate doubt. For revisiting earlier
decisions, the one behavioural lever found in a skill that was read is in the `domain-modeling` and
`improve-codebase-architecture` skills of `mattpocock/skills`: raise an ADR conflict only when the friction is real
enough to reopen it, and offer a new ADR only for a decision that is hard to reverse, surprising and a real trade-off.
Those are small rules, and trial T5 measures the behaviour of an unaided agent instead.

## Mapping to the GSD agents

This mapping was the proposal that the trials tested, and the author rejected every candidate in it (decision 8), so no
row is wired. The size is what the skill adds to the forced read at every spawn of
the agent. Reference files are read on demand and are not counted, and the plan checker has no `agent_skills` entry
today.

| Agent                            | Candidate skills                                                         | Forced read per spawn | Why this agent                                                                                            |
| -------------------------------- | ------------------------------------------------------------------------ | --------------------- | --------------------------------------------------------------------------------------------------------- |
| `gsd-planner`                    | codebase-design (design it twice); the `jwilger` event-modeling skill    | 6.4 KB; 13.6 KB       | Plans fix the decomposition, and the failure that started the todo was a missing decomposition.           |
| `gsd-phase-researcher`           | None new; at most the vocabulary of codebase-design                      | 0 to 6.4 KB           | It researches options, and the planner consumes its output.                                               |
| `gsd-plan-checker`               | codebase-design (the deletion test)                                      | 6.4 KB                | It checks plans against the review questions of ADR-0029, and a model override already runs it on Sonnet. |
| `gsd-code-reviewer`              | codebase-design (shallow module, seam, leaked detail)                    | 6.4 KB                | It reviews code, and it gets gradle-best-practices and the spike findings now.                            |
| `gsd-code-fixer`, `gsd-executor` | receiving-code-review, only if the planted-claim trial changes behaviour | 6.2 KB                | They receive review findings and act on them.                                                             |

The planner row alone adds 20 KB to every planner spawn, and the checker and the reviewer add 6.4 KB each, so 33 KB
across the three agents. That is why the proposal leaves the researcher out unless a trial shows a gain.

## Shortlist and trials

The shortlist has four candidates, and the trials measure whether each one changes what an agent proposes. The author
decided the set on 2026-12-20, and four trials ran. After the results the author rejected the four measured candidates
(decision 8). The decisions come first, then the draft of every trial as it was put to the author, then the results.

### Decisions of the author on 2026-12-20

The author approved the checkpoint with changes (items 1 to 7) and confirmed the trial results afterwards (item 8):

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
8. **Verdicts of the trials:** codebase-design, the Ousterhout mini, receiving-code-review and event-modeling of
   `jwilger` are rejected. The reason is that no trial showed a gain that one run can carry. For codebase-design the
   design-it-twice lever could not run in print mode, because that arm had no way to spawn a sub-agent. The planner and
   the code reviewer of this project run without sub-agents too, so the trials measured the skill in the conditions it
   would have here. The consequence is that the follow-up adopts nothing: it creates select-agent-skills, adds its line
   to orchestrate-gsd and closes the todo, and no ADR-0014 amendment is needed, so the amendment of item 4 is not
   written.

### The shortlist

| Candidate                                                             | Pinned commit                                                                                | What it would change                                                                                           | Agents                                                 | Trials         |
| --------------------------------------------------------------------- | -------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------ | -------------- |
| codebase-design, with the Ousterhout mini as its rival                | `6634aff3416b6cd9cc6ac825ab68349096ff35eb`; rival `893a88a6fce3a80c565bf39ac65021b43a8b2990` | Whether the planner proposes a better decomposition, and the checker and the reviewer find structural problems | `gsd-planner`, `gsd-plan-checker`, `gsd-code-reviewer` | T1, T2, T3, T5 |
| receiving-code-review                                                 | `522986dabe61efd8bee711a6ffe30df679cf6195`                                                   | Whether the receiver of a review finding checks it before acting and refuses a wrong one                       | `gsd-code-fixer`, `gsd-executor`                       | T4             |
| event-modeling of `jwilger`                                           | `e2f5e19add7de48e750b3116ceaaf344f2ac1628`                                                   | Whether the planner designs a decision slice with the right axes and rules                                     | `gsd-planner`                                          | T6             |
| writing-for-agents of `mattpocock`, a reference for add-project-skill | `6634aff3416b6cd9cc6ac825ab68349096ff35eb`                                                   | Whether the text of a project skill improves. It never joins `agent_skills`.                                   | None                                                   | T7, optional   |

### How a trial runs

The trials of this page ran with the trial instrument that the select-agent-skills skill now holds for every later
re-selection, and the briefs in the trial directories show how each arm was set up. To re-select the agent skills, ask
Claude Code, which follows that skill, and the author confirms every verdict.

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

- **Arms:** baseline; codebase-design. The brief gives the review questions of ADR-0029 in the words of the task and
  no more.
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
checked against the raw answers. A trial gives findings only, because the author alone
confirms the quality of an answer (ADR-0044). The author read them and rejected all four candidates (decision 8).

Three limits apply to every result. Each arm ran once, so a difference of one item cannot be told from the variation of a
single run. The checklists count facts, so they do not show whether an answer is clearer or more useful. And the arms
had no `Agent` tool: the design-it-twice lever of codebase-design asks for three or more designs made in parallel by
sub-agents, so it could not run in T1 and T3, and those arms had the rest of the skill only. The limit changes no
score, and the author weighed it in decision 8.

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
old layout. The design-it-twice lever of codebase-design did not run here, because the arm had no `Agent` tool.

- codebase-design: no measured change in the decomposition. Verdict: rejected for `gsd-planner` (decision 8).
- Ousterhout mini: no measured change either. Verdict: rejected, and dropped as the rival (decision 8).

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

The design-it-twice lever did not run in this trial either, because the arm had no `Agent` tool.

- codebase-design for `gsd-code-reviewer`: it found one more item of five in one run. Verdict: rejected on this
  evidence, since one item in one run is within the variation of a run (decision 8).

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
  the baseline would apply. Verdict: rejected (decision 8).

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

- event-modeling of `jwilger`: no measured change on the checklist, at a higher cost. Verdict: rejected for
  `agent_skills` (decision 8).

#### Not measured

The writing-for-agents skill of `mattpocock` was rejected by the author before any run. The trials T2, T5 and T7 did
not run, for the reasons under Decisions of the author.

#### What the results show together

The four verdicts agree: none of the candidates showed a gain on its checklist that one run can carry, so none joins
`agent_skills`, and the follow-up task has no skill to add (decision 8). Three limits stay in view for the next
re-selection. The checklists reward facts, and a skill may change the form of an answer more than its facts. T1 could not
test a decomposition, because its input steered every arm to the old layout. And the arms could not spawn sub-agents,
which is the condition of the project's planner and code reviewer too. The trial instrument itself worked: every arm
ran, the cost was small, and the marks were checkable by quote, so the select-agent-skills skill, which now holds the
instrument, uses it as it is.

## Related decisions

- [ADR-0014: Claude Code skills and MCP servers](adr/0014-claude-code-skills-and-mcp-servers.md): the pinning,
  approval and vendoring rules that every adoption follows, and the survey scope that this page extends.
- [ADR-0004: One pinned configuration file wires the GSD agents](adr/0004-gsd-configuration.md): the `agent_skills`
  entries that the mapping above would have changed.
- [ADR-0029: Low coupling and high cohesion for every artifact](adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md):
  the review questions that the track's structure candidates are compared against.
- [ADR-0043: Project skills until the plugin exists](adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md):
  the admission of a new project skill, which select-agent-skills and the C8 splits need.
- [ADR-0044: Findings by meaning and clarity by the author](adr/0044-findings-by-meaning-and-clarity-by-the-author.md):
  why the trials score by checklist and leave every verdict to the author.
- [ADR-0048: Documentation for people and skills for agents](adr/0048-documentation-for-people-and-skills-for-agents.md):
  why this record is a page and the procedure of re-selection is a skill.

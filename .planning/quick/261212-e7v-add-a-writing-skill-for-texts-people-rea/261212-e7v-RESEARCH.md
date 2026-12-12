# Quick task 261212-e7v: writing skill and reader role - Research

**Researched:** 2026-12-12
**Domain:** agent writing discipline for human-read texts, review briefs, agent-skill ecosystem
**Confidence:** MEDIUM-HIGH (methods and skills read at the source; the effect of the proposed brief on LLM reviewers is untested)

## Summary

No existing skill covers the note's pattern as a whole, so the project writes its own and adapts ideas, not files. The
closest are `Kasmik004/clear-technical-writing` (concrete before abstract, "clear is not short", name the reader first)
and the Reader Testing stage of Anthropic's `doc-coauthoring` (a fresh instance reads only the document). Both cover
about two of the five points and miss the rest. The other community skills fight AI tells, Strunk-style brevity or
document types, which is a different problem and in part the opposite pressure (cut words).

Established methods agree with points 1 to 4 of the note and none states point 5 outright. The nearest are Tatham's
"be verbose, precise" and the line "a shorter document is not necessarily a clearer document" in one community skill.
Two genuine tensions exist: answer-first methods (BLUF, Minto, inverted pyramid) against "enter through what the reader
knows", and brevity rules (Strunk, Google paragraph lengths) against "no length norm". Both are resolvable by wording
(see "Gaps and conflicts").

For the reviews, the load-bearing finding is structural: run the reader pass as a separate cold read with the text only
and no repository access, and accept an addition only when the reviewer names the reader's open question. Reviewers that
are asked for findings produce findings, LLM judges favour longer and more agreeable text (Zheng et al., Sharma et al.),
and this project already saw the effect (UP-0031).

**Primary recommendation:** one new project skill `writing-for-readers` (single `SKILL.md`, about 100 lines), a
separate reader pass in the fresh-agent and Codex briefs whose text lives in the skill and is cited in
`docs/tooling.md` "Reviews", and a back-pointer from `upstream-contribution`. Write the text; do not vendor anything.

## Project Constraints (from CLAUDE.md)

- Adding a project skill: name without the `gsd-` prefix; change together the `.gitignore` exception, the `claude-tracking`
  allow-list in `scripts/doctor.sh` with a case in `scripts/test-doctor.sh`, the tracked-files list in `docs/tooling.md`,
  ADR-0014, and the AIDEV-02 and AIDEV-03 lines of `.planning/REQUIREMENTS.md`; description as one plain line; regenerate the
  Project Skills table of `.claude/CLAUDE.md` through a temporary copy, taking only the lines between `GSD:skills-start`
  and `GSD:skills-end` [CITED: docs/tooling.md:820-828, read this session].
- Third-party skills go through the review criteria (owner and licence, Markdown only, pinned SHA, author approval)
  [CITED: docs/tooling.md:718-727]. Adapting ideas into a project-written skill avoids vendoring.
- All repository text in English; a shell test uses `env -i`; GSD workflow only; one branch per phase or quick task.
- Reader gate `scripts/adr/reader-test.sh` runs agents with no tools and in safe mode (no skills), so the skill does not
  reach it; that gate is task (b), not this task [CITED: scripts/adr/reader-test.sh:1-30].

## 1. Skill survey (read at source this session; nothing installed)

Verdicts: adopt whole / adopt in part / not at all. Match is against the five points of the note.

| Candidate (source) | What it is | Match | Licence | Verdict |
|---|---|---|---|---|
| `anthropics/skills` `doc-coauthoring` [VERIFIED: raw SKILL.md fetched, github.com/anthropics/skills/skills/doc-coauthoring] | 3 stages: context dump, section-by-section drafting, Reader Testing with a fresh sub-agent that gets only the document plus 5-10 predicted reader questions, then an ambiguity pass. Three verbatim checks: "What in this doc might be ambiguous or unclear to readers?", "What knowledge or context does this doc assume readers already have?", "Are there any internal contradictions or inconsistencies?" | Review practice only (2 partly, 5 not); asks readers to find gaps, so it grows text | Directory has only `SKILL.md`, no `LICENSE.txt`; repo README says "many skills" are Apache 2.0, so unverified for this one [VERIFIED: repo tree and README] | Adopt in part: the cold-read mechanism and the "assumes what knowledge" question. Do not copy text |
| `anthropics/skills` `internal-comms` [VERIFIED: raw SKILL.md] | Templates for 3P updates, newsletters, FAQs | None (company formats) | LICENSE.txt present | Not at all |
| `Kasmik004/clear-technical-writing` [VERIFIED: README and `.skill` archive unpacked, SKILL.md read] | Name one reader and why they read; jargon triage (load-bearing / substitutable / decorative); "abstraction, not detail, loses readers": concrete before general; "Clear is not the same as short"; "Lead with the result, not the suspense"; "One new idea per paragraph"; gloss built from words the reader has; 6-question self-check | Points 1, 3, 5 strong, 2 partial, 4 no. Closest overall | MIT; 1 author, 0 stars, created 2026-08-23 | Adopt in part (ideas, paraphrased, credited): reader line, concrete-first, gloss rule, one idea per paragraph, clear is not short. Not vendored: single-author, age 3 months, it targets non-specialist reports, not issues |
| `forjd/better-writing` [VERIFIED: SKILL.md read] | Rewrite/review prose against AI tells, voice calibration, preflight; 6 reference files | Weak (about style and slop, not order). One useful line: conversational replies must not "re-establish what the thread already knows" | MIT; 67 stars, active (push 2026-12-10) | Not at all as a skill; borrow the thread-already-knows idea for maintainer replies |
| `MikeWinsGithub/writing-for-humans` (ARC) [VERIFIED: SKILL.md read] | 14 rules: know the reader, connect to what they know, lead with the main idea, define terms before use, "the agent that produces the final draft shouldn't have the context of the agent that solved the problem" (rule 13), read it back as the audience (rule 14) | Points 1, 2, 3 and the cause of the problem (agent writes from its own work). Rule 12 says write "less like a narrative and more like creating a wiki" for long papers: conflicts with the note for long documents only | No licence file; 0 stars | Adopt in part (idea of rule 13 as the cause and the cure); cite, do not copy |
| `SeverinAlexB/technical-writing-skill` [VERIFIED: SKILL.md read] | ISO 24495-1 plain-language plus Google developer style; "Lead with the purpose, outcome, or answer"; "A shorter document is not necessarily a clearer document"; doc patterns | Points 2, 5 | No licence file; 0 stars, created 2026-10-02 | Not at all (docs-task oriented, no reader review); one quotable line for point 5 |
| `Xamfonos/technical-writing-best-practices` [VERIFIED: SKILL.md head read] | 26 principles for developer blog posts: conviction, no hedging ("Avoid ... seems, appears, might"), evidence-first | Contradicts point 4 in spirit (more proof, assertive tone) | MIT | Not at all |
| `obra/the-elements-of-style`, `softaworks/agent-toolkit` `writing-clearly-and-concisely` [VERIFIED: softaworks SKILL.md head read; obra listing from search only] | Strunk's rules, "Omit needless words"; the guide file is about 12k tokens (listing, unverified) | Pushes toward cutting, a length norm; a sound line-edit tool, wrong lever | softaworks MIT; obra repo has no licence in API | Not at all |
| `EveryInc/compound-writing`: `reader-reviewer`, `mom-reviewer`, `cw-bluf` [VERIFIED: both agent files read; cw-bluf via registry summary only] | Cold-read reviewer: tracks "what the opening leads you to expect", "where you must reread", reaction types (do not understand / missing setup / why am I here / lost interest), "Do not demand explanations the intended audience would already possess", judge "based on what appears on the page" | Best model for the reader role of the reviews; essay and voice oriented otherwise | No licence file found in the tree | Adopt in part: the shape of the cold-read brief and the reaction taxonomy, rewritten; no copying |
| Diátaxis skills (`joshuadavidthomas/agent-skills` MIT, `keithpatton/diataxis-agent-skill` CC-BY-SA-4.0, `oxidecomputer`, `pproenca`) [VERIFIED: licences by gh api; contents NOT read, listed from search] | Document types by reader need | Relevant only to README, ADR and site pages | as stated | Not as a skill: two sentences of the method inside our skill suffice (section 2) |
| `AxonIQ/agent-skills` `axoniq-framework-contribute-docs`, `contribute-pr-comments` (installed marketplace, not enabled here) [VERIFIED: file names in the local marketplace clone; contents not read] | Axon-specific contribution helpers | Unknown | Apache-2.0 per docs/tooling.md | Out of scope (contributor-to-framework plugins are rejected in the survey) [CITED: docs/tooling.md:744] |

Installed here (read-only check): project skills `upstream-contribution`, `orchestrate-gsd`, `reconcile-knowledge`,
`verify-touched-modules` and the Kotlin, DCB and spike skills; user-level plugins `spring-tools`, `warp`, `axoniq`,
`gradle-skills`; the official marketplace clone holds no writing skill (nearest: `plugin-dev`, `claude-md-management`).
Nothing installed covers writing for people [VERIFIED: ls of `.claude/skills`, `~/.claude/plugins`, installed_plugins.json].
Registries (skills.sh, tessl, claudemarketplaces) mirror many more copies of the same Strunk and Diátaxis skills; they
were seen only through search snippets and were not read [unverified].

## 2. Methods that fit, mapped to the five points

| Method (primary source) | Rule an agent can apply | Point |
|---|---|---|
| Google tech writing, audience [VERIFIED: developers.google.com/tech-writing/one/audience] | Documentation covers what the audience needs minus "your audience's current knowledge and skills"; experts forget what novices do not know ("curse of knowledge"); assume you must explain more than you expect | 1, 5 |
| Google, paragraphs [VERIFIED: .../one/paragraphs] | "Good opening sentences establish the paragraph's central point"; one topic per paragraph, move off-topic sentences; answer what, why, how | 2, 3 |
| Google, large documents [VERIFIED: .../two/large-docs] | Introduction states what the document covers, what prior knowledge is expected and what it does not cover; "If readers ... can't find relevance in the subject, they are likely to ignore it"; explain why before asking the reader to act | 2 |
| Federal plain language, organize [VERIFIED: digital.gov/guides/plain-language/principles/organize] | "Start by stating your purpose and the bottom line"; "Put the most important information at the beginning. Include background information (when necessary) toward the end"; "General first. Exceptions, conditions, and specialized information later"; chronological order for processes | 2, 3 |
| Plain language, test [VERIFIED: digital.gov/guides/plain-language/test] | Paraphrase testing, usability testing, controlled comparisons; test at least twice. The paraphrase method is the basis of gate (b) (what the reader can retell) | measure |
| Inverted pyramid, archived federal guidelines [CITED: web.archive copy of plainlanguage.gov, seen in a search snippet] | "Begin with the shortest and clearest statement you can make about your topic" | 2 |
| Minto Pyramid, BLUF [CITED: secondary summaries only; primary book (1987) and minto.com not reached] | Answer first, group supporting ideas, each level summarises the level below; order by time, structure or degree | 2, 3 |
| Tatham, How to Report Bugs Effectively [VERIFIED: chiark.greenend.org.uk/~sgtatham/bugs.html] | "tell them exactly what you did"; "exactly what you expected to see"; separate facts from speculation; "always state the symptoms. The diagnosis is an optional extra, and not an alternative to giving the symptoms" | 1, 4 |
| Mozilla bug writing [VERIFIED: bugzilla.mozilla.org/page.cgi?id=bug-writing.html] | Summary of about 10 words that names the problem, not the fix; steps are "the most important part"; expected and actual stated separately; "Clearly separate facts ... from speculations"; one issue per report | 1, 2, 4 |
| web.dev, how to file a good bug [VERIFIED: web.dev/articles/how-to-file-a-good-bug] | One-sentence problem, reproduction steps, expected and actual, minimum reduced case; no "+1" comments | 4 |
| Diátaxis, explanation [VERIFIED: diataxis.fr/explanation/] | Explanation is "understanding-oriented": provide context, the why, connections, perspective; must not contain instruction or technical description ("interferes with the explanation itself"). The README lead is an explanation, so keep how-to and reference out of it | 3, 4 |
| Kasmik004 (skill, MIT) [VERIFIED] | "Lead with the result, not the suspense ... Do not make the reader walk your chronological path"; "Clear is not the same as short" | 4, 5 |
| Simon Tatham licence [VERIFIED: page states OpenContent Licence] | Text may be adapted with attribution if ever quoted | n/a |

### Gaps and conflicts with the note

- **Point 1 as a scene** (README opens with two students pressing Subscribe) has no source among the methods. They say
  "know your audience" and "concrete before general", not "open with a scene". Mark the scene opening as the project's
  own rule `[ASSUMED]`; the evidence for it is the maintainer feedback in the note (UP-0026), not literature.
- **Answer first vs enter through what the reader knows.** BLUF and Minto assume a reader who knows the context and wants
  a verdict. For a bug report the symptom is the answer, so the two agree. For the README lead they conflict. Resolve
  by wording the rule as "the first paragraph carries the reader's entry point (scene, symptom, own task) and tells
  them whether and how much this concerns them", never as "conclusion or fix first".
- **No length norm vs brevity rules.** Strunk ("omit needless words"), Google (paragraphs of 3 to 5 sentences, avoid
  more than about 7, avoid one-sentence paragraphs) are length norms. Do not import them. Keep Google's one-topic rule and
  drop the sentence counts. Point 5 itself is stated only by Kasmik ("clear is not short") and Tatham ("specific,
  verbose, and precise"); the second half of point 5 (an addition that only proves what the reader already accepts) is
  covered by Google's "minus what they already know" and Kasmik's "do not make the reader walk your path".
- **Writing for readers who skip** (writing-for-humans rule 12: "less like writing a narrative and more like creating
  a wiki") fits site pages and long ADRs, not issues, topics and replies, which are read in order. Say so in the skill.
- **Analysis out of the text (point 4)** is covered for issues by Tatham, Mozilla and web.dev, and for explanation docs by
  Diátaxis. For pull request bodies no primary source was found; the rule there is the project's own, in
  `upstream-contribution` ("the problem, the solution, the migration, one paragraph on the alternative and the
  verification") [CITED: .claude/skills/upstream-contribution/SKILL.md:67].

## 3. Review practice

**Briefing a reader.** Both sources that run a reader pass do it cold: Anthropic's `doc-coauthoring` gives a fresh
sub-agent only the document and the question; `writing-for-humans` rule 13 says the final draft should come from an agent
without the solving context, and rule 14 asks for a read-through "from the audience's perspective". The
`reader-reviewer` brief adds the useful moves: record what the opening leads the reader to expect, where they must
reread, where necessary context arrives late, and "Preserve the sequence. Later information does not erase an earlier
stumble" [VERIFIED: files read, see section 1].

**Pitfalls that push toward more evidence or hedging.**

- LLM judges show verbosity bias, position bias and self-enhancement bias [VERIFIED: abstract of Zheng et al. 2023,
  arXiv:2306.05685]. A later benchmark reports a length preference in all tested models [CITED: arXiv:2508.18240 via
  search snippet, not read]. Expect "add detail" findings to be over-supplied.
- Sycophancy: "both humans and preference models (PMs) prefer convincingly-written sycophantic responses over correct
  ones" [VERIFIED: abstract of Sharma et al. 2023, arXiv:2310.13548]. A reviewer that sees the author's draft and
  context tends to bless it or to mirror the stated concern.
- A reviewer asked for findings produces findings, and a fact-check brief rewards proof. The project's own record:
  UP-0031's draft "grew into a source analysis through two review rounds whose brief asked for evidence"
  [CITED: .claude/skills/upstream-contribution/SKILL.md:36-39].
- Over-correction: a study reports LLMs judging correct code as failing requirements [CITED: arXiv:2508.12358, search
  snippet only, not read]. Practitioner write-ups of AI review flooding PRs with nitpicks are vendor blogs
  [CITED: zenml.io, greptile.com, search snippets]; treat as LOW.

**Recommended reader-pass brief (the project's own construction, untested: `[ASSUMED]`, to be tried on the UP-0026 and
UP-0031 first drafts before it is relied on).**

1. A separate run from the fact check. Give it the text and one line naming the reader ("a maintainer who has not seen
   this problem", "a developer who knows Axon 4 aggregates"), nothing else. No repository, no records. For Codex use
   `--cd` on an empty temporary directory so the "read the code and cite `path:line`" instruction of the fact pass
   cannot leak in [CITED: docs/tooling.md:531-541 for the command shape].
2. Questions, answered in order of reading and quoting the text:
   - After the first paragraph, in your own words: what is this about, does it concern you, how much does it matter?
   - Where did you lose the thread? Quote the sentence and say what you lacked at that point (a term, a step, why you
     should care).
   - Which sentences or paragraphs could go without the reader missing anything?
   - Which term or reference did you have to guess?
3. Output: only those three kinds of finding (unclear, thread lost, can go), each tied to a quoted sentence. No fact
   checking, no "needs evidence", no style review in this pass.
4. Triage rule, applied by the author's agent: accept a finding that adds text only if it states the reader's open
   question that the text leaves unanswered. Decline one that proves what the reader already accepts or retells how the
   work was done. No length norm in either direction. This is the "does the change make the meaning fuller or clearer
   for the reader" test of the note.
5. Never tell the reviewer the text is long or short, and never include a target size.

## 4. Recommended shape

**Name:** `writing-for-readers` (gerund form that Anthropic recommends, lowercase and hyphens, no reserved words, no
`gsd-` prefix) [CITED: platform.claude.com/docs/en/agents-and-tools/agent-skills/best-practices, Naming conventions;
docs/tooling.md:820].

**Description (single plain line, third person, what and when, under 1024 characters):** "Writing discipline for every
text a person reads, as a story from what the reader knows to what is new instead of correct terms and analysis. Use it
before drafting, rewriting or reviewing an upstream issue, forum post, pull request body, maintainer reply, README,
documentation page or ADR section for readers, and when writing the reader role of a review brief." Anthropic: the
description decides triggering and must say both what the skill does and when to use it [CITED: same page, Writing
effective descriptions]. The GSD manifest shows only name and description to subagents, so name each text type in it.

**Sections of `SKILL.md`** (target under 120 lines; Anthropic's cap is 500 and "only add context Claude doesn't already
have"):

1. Start here: what the skill covers; points to `upstream-contribution` for upstream rules and facts (it never repeats
   them), `docs/templates/upstream-issue.md`, `docs/tooling.md` "Reviews".
2. Why: three sentences on the cause (the agent writes in the order it learned) and the two proof cases with a
   `Reason:` line each, as `upstream-contribution` does (UP-0026 maintainer reply, UP-0031).
3. Before drafting: one line, not shown: who reads, what they know, why they read, what they will ask first
   (Kasmik's reader line, Google's "minus what they already know").
4. The pattern: the five points of the note as imperatives, with the wording fix for point 2 above.
5. By kind of text: issue (symptom, what was run, expected, steps, one pointer), forum topic (why I needed the answer,
   root problem, cases grouped by meaning, one question), pull request body, reply in a running thread (answer first, do
   not retell the thread), README or doc page (Diátaxis type chosen first, explanation and how-to not mixed), ADR section.
6. Check before showing a draft (below).
7. Reviewing: the reader pass, its brief text and the triage rule, copied from section 3 so briefs can paste it.
8. Not this skill: no length norms; no AI-tell hunting; facts and publication rules stay in `upstream-contribution` and
   ADR-0013.

**Check before showing a draft** (yes or no, quoted from the todo and the note): after the first paragraph does a reader
know what this is about, whether it concerns them and how much? Is every new idea introduced when the story needs it?
Would a person who merely hit the problem write each sentence? Is every analysis, source link and history of our runs
either cut or reduced to one pointer? Is every addition one that makes the meaning fuller or clearer, and every cut one
the reader would not miss? Is every term either known to the reader or explained where it first appears?

**Integration edits (for the plan):**

- `upstream-contribution/SKILL.md`: one line under "Start here" and one in "Writing the text" that sends the draft
  through `writing-for-readers` first.
- `docs/tooling.md` "Reviews": the "Texts that GSD does not review" bullet and the second-opinion request list get the
  reader pass (a separate run, text only) next to the fact pass [CITED: docs/tooling.md:498-503, 541-549]; also the
  tracked-files list [CITED: docs/tooling.md:812-814].
- ADR-0014 and ADR-0013: ADR-0014 for the new tracked skill; consider an ADR-0013 amendment only if the reader pass
  becomes a publication step for upstream texts (author's call, see Open Questions).
- `.gitignore`, `scripts/doctor.sh` allow-list and `scripts/test-doctor.sh`, `.planning/REQUIREMENTS.md` AIDEV-02 and
  AIDEV-03 lines, `.claude/CLAUDE.md` Project Skills table (regeneration procedure above).

**External material to cite or adapt (no copying):** Google technical writing (audience, paragraphs), the federal plain
language guide (organize; paraphrase testing for gate (b)), Tatham (OpenContent licence, attribution if quoted), Mozilla
bug-writing, Diátaxis, and the ideas of Kasmik004 (MIT, credit in a one-line source list at the foot of the skill),
`doc-coauthoring` and `reader-reviewer` (licences unverified or absent: ideas only, paraphrased, with a source line).
Because nothing is copied, no `NOTICE` or `REUSE.toml` change is needed `[ASSUMED]`: confirm with `reuse lint` in the plan.

## Don't Hand-Roll

| Problem | Don't build | Use instead | Why |
|---|---|---|---|
| Measuring that a reader understands | A length or readability score in this task | Task (b): paraphrase-style reader gate extending `reader-test.sh` | Length and scores are the norm the note rejects; the method is paraphrase testing [CITED: plain language test page] |
| Skill discovery | A hook or trigger script | A precise `description` | Claude selects skills from the description [CITED: Anthropic best practices] |
| Facts, publication rules | Copies in the new skill | A pointer to `upstream-contribution` and ADR-0013 | The upstream skill says it never repeats the documents |

## Common Pitfalls

- **The reader pass drifts into a fact check.** Cause: the same brief and repository access. Avoid with a separate run on
  an empty directory and the three allowed finding kinds. Sign: findings that cite `path:line`.
- **The skill becomes another brevity rule.** Cause: importing Strunk or Google paragraph counts. Avoid: no counts, and the
  triage rule works in both directions. Sign: a reviewer finding that says "too long" without naming what the reader loses.
- **The skill never loads for subagents.** Cause: description names too few text types; agents map by description
  [CITED: docs/tooling.md:673-676]. Avoid: list the text kinds and the review-brief case. Sign: an upstream draft written
  without the skill read.
- **BLUF misread as "conclusion first".** Produces a fix-first issue, which UP-0031 and UP-0026 show maintainers dislike.
  Avoid with the rewording in section 2.
- **Examples that teach a style, not the pattern.** Keep the examples as before and after openings of the two bad texts,
  not as templates to imitate.
- **Skill description folded over several lines** is mangled by the GSD generator [CITED: docs/tooling.md:823-824].

## Assumptions Log

| # | Claim | Section | Risk if wrong |
|---|---|---|---|
| A1 | The five reader-pass questions and the triage rule will reduce evidence-seeking findings | 3 | Reviews still grow the text; needs the A/B on UP-0026 and UP-0031 first drafts before the rule is relied on |
| A2 | The scene-opening rule (README lead) is project-specific and has no literature backing | 2 | Low; it is the author's decision in the note |
| A3 | Writing the skill with paraphrased ideas needs no NOTICE or REUSE entry | 4 | `reuse lint` failure; trivial to fix |
| A4 | An empty `--cd` directory keeps Codex from reading the repository in the reader pass | 3 | Codex could still read other readable paths; mitigated by the "text only" prompt and by the sandbox note in `docs/tooling.md` |
| A5 | The licence of the Anthropic `doc-coauthoring` skill is Apache-2.0 | 1 | Only matters if text is copied; none is |

## Open Questions

1. **Should the reader pass be a required publication step in ADR-0013?** Known: the note scopes (a) to every text with
   the reader role in the reviews. Unclear: whether it becomes a numbered step. Recommend: put it in `docs/tooling.md`
   and the skill now, decide on the ADR amendment when task (b) lands.
2. **Where does the verification run?** The todo asks to apply the skill to the first drafts of UP-0026 and UP-0031.
   The first draft of UP-0026 is quoted in its record ("The body below is the text as first ..." at
   `docs/upstream/0026-retry-dispatcher-throw-never-completes.md:518`); UP-0031's first draft is in git history
   (commits `b17ab053`, `6f1ed3b0`, `a964a57a`) [VERIFIED: git log, headings read]. Recommend: the plan fixes the exact
   revision to feed in and checks the opening by the reader pass, not by eye.

## Environment Availability

Documentation and Markdown only; `reuse`, `scripts/lint.sh` and `scripts/doctor.sh` are the checks that apply and exist
in the repository [CITED: docs/tooling.md]. No external service needed. Package Legitimacy Audit: no packages installed.

## Validation Architecture

| Property | Value |
|---|---|
| Framework | existing shell and lint tooling; no new framework |
| Quick run | `mise x -- scripts/lint.sh`; `bash scripts/test-doctor.sh` (new allow-list case) |
| Phase gate | lint green; doctor `claude-tracking` accepts `writing-for-readers`; manual reader pass on the two first drafts |

Wave 0 gaps: none beyond the `test-doctor.sh` case. The behavioural check (opening of the rewritten UP-0026 and UP-0031
texts) is manual, using the reader-pass brief above.

## Security Domain

No code, credentials or network. Two points: the Codex reader pass sends the text to OpenAI like every Codex review
(approved 2026-12-10) [CITED: docs/tooling.md:556-563]; and fetched pages and third-party skill text are data, none was
followed as instruction.

## For the skills survey (reuse for the todo `2026-12-10-survey-agent-skills-with-an-architecture-track-and-a-b-trial.md`)

- Search method that worked: web search for skill topic names plus `SKILL.md`, then `gh api repos/<owner>/<repo>` for
  licence, stars and push date, `git/trees/<branch>?recursive=1` for contents, and `contents/<path>` with
  `Accept: application/vnd.github.raw` to read `SKILL.md`. Repos with a `.skill` archive need unpacking into an empty
  directory. Registry pages (tessl, skills.sh, mcpservers.org) are mirrors and give only summaries.
- Writing track, default verdict "reject, write our own": 1 strong partial match (Kasmik004), 1 official partial match
  (`doc-coauthoring`), the rest are style or brevity tools. What each adds beyond the model: only the reader-pass
  mechanism and the "clear is not short" calibration. Re-select when Phase 13 (docs site) starts, because Diátaxis skills
  then matter.
- Licence traps found: Anthropic `skills` repo has no repository licence and per-skill files vary (`doc-coauthoring` has
  none); several community writing skills have no licence file at all (`compound-writing`, `writing-for-humans`,
  `technical-writing-skill`), so adapt ideas only.
- A/B trial candidate for the survey: give an agent the UP-0026 and UP-0031 source material with and without
  `writing-for-readers` and compare the openings with the reader pass; this is the same trial this task needs.
- Candidates to track: `forjd/better-writing` (active, MIT) if AI-tell hygiene becomes a goal;
  `joshuadavidthomas/agent-skills` (MIT) Diátaxis for Phase 13.

## Sources

Primary, read this session: `github.com/anthropics/skills` (doc-coauthoring, internal-comms, README),
`github.com/Kasmik004/clear-technical-writing`, `github.com/forjd/better-writing`,
`github.com/MikeWinsGithub/writing-for-humans`, `github.com/SeverinAlexB/technical-writing-skill`,
`github.com/Xamfonos/technical-writing-best-practices`, `github.com/softaworks/agent-toolkit`,
`github.com/EveryInc/compound-writing` (reader-reviewer, mom-reviewer);
`developers.google.com/tech-writing/one/audience`, `.../one/paragraphs`, `.../two/large-docs`;
`digital.gov/guides/plain-language` (principles/organize, test); `diataxis.fr` and `/explanation/`;
`chiark.greenend.org.uk/~sgtatham/bugs.html`; `bugzilla.mozilla.org/page.cgi?id=bug-writing.html`;
`web.dev/articles/how-to-file-a-good-bug`; `platform.claude.com/docs/en/agents-and-tools/agent-skills/best-practices`;
`arxiv.org/abs/2306.05685`; `arxiv.org/abs/2310.13548`. Repository files: the note, the todo,
`.claude/skills/upstream-contribution/SKILL.md`, `docs/tooling.md`, `scripts/adr/reader-test.sh`.

Secondary or not read (LOW): Minto Pyramid summaries, the archived plainlanguage.gov inverted-pyramid wording,
arXiv 2508.18240 and 2508.12358, vendor blogs on AI review noise, registry listings of Diátaxis and Strunk skills,
`cw-bluf` (registry summary).

**Valid until:** about 2027-01-12 (community skills change weekly; methods are stable).

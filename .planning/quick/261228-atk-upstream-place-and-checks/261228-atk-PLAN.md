---
phase: quick-261228-atk
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
  - docs/adr/0030-upstream-publication-after-reviews-and-approval.md
  - .claude/skills/upstream-contribution/SKILL.md
  - .claude/skills/add-project-skill/SKILL.md
  - docs/agent-skills-survey.md
  - docs/tooling.md
  - .claude/skills/contribute-to-detekt/SKILL.md
  - .claude/skills/contribute-to-axoniq/SKILL.md
  - .claude/skills/contribute-to-gsd-core/SKILL.md
autonomous: true
requirements: [UPS-03]

estimate:
  tokens: 40000
  raw_tokens: 80000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "Whoever creates, changes or reviews an artifact answers a question of ADR-0029 on the place of the change, for code, tests and texts alike, with the places compared, who passes through each, the neighbours and the precedents of the project. Without these facts the answer is no"
    - "Every text that counted the review questions of ADR-0029 agrees with the new number, and the texts that only cite the section are unchanged"
    - "`upstream-contribution` has the place of every change settled before its first line is written, and the approval message gives the place and the reason for every change"
    - "Each `contribute-to-*` skill says only what is particular to its project about the place, and every quote that this plan adds stands in the public comment of the named person that its link opens"
    - "A change is compared with what its reviewers ask for before the work starts and again when someone whom the skill does not name is requested for review; every named reviewer carries the day up to which the reviews were read, and the comparison is a check of the fixed list whose result stands in the approval message"
    - "`contribute-to-axoniq` says what schananas and hatzlj ask for, with a link behind each remark and the day up to which their reviews were read"
    - "ADR-0030 decides the strict rule once: it holds for every push and every published text whatever the size, one changed line of a kind runs the whole set of that kind, the set passes on the exact commit or text before the author is asked, a later change runs its set again, only the author waives a check, and a finding is declined only with a fact that can be checked"
    - "`upstream-contribution` holds the fixed list for code, tests, documentation and posted texts, and the approval message lists each check with its result and each one that did not run with the reason; the checks of a project are every block of the section Checks of its skill whose heading fits, so no agent chooses them by its own view of what a change can affect; what can pass only after the publication is named and replaces no check, a green CI included"
    - "No sentence lets a commit or a text that changed after its checks go out without a new run of its set or the waiver of the author, the stopping rule included"
    - "Read with the new texts alone, `6847b70bca`, `03063185d7` and `fa2317aa55` of detekt/detekt#9993 are all stopped before the author is asked about the push, each by a sentence that the SUMMARY quotes, and so is a push that only rebases, while a constructed commit is not when its set passed on it and the author waived the skipped Android tests before"
    - "The whole `scripts/lint.sh`, `spotlessCheck`, `checkAdrs`, `checkUpstreamRecords` and both architecture suites pass on the last commit, and the author reads the final texts before the merge"
  artifacts:
    - path: "docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md"
      provides: "Question 5 of Confirmation, on the place of a change"
      contains: "stand in the place where it belongs"
    - path: "docs/adr/0030-upstream-publication-after-reviews-and-approval.md"
      provides: "The decision that every check passes first, what counts as a reason to decline a finding, and the comparison with the reviewers"
      contains: "Every check first."
    - path: ".claude/skills/upstream-contribution/SKILL.md"
      provides: "The place before the work, the reading of the reviewers, the fixed list of checks and the content of the approval message"
      contains: "## Checks before every push and every text"
    - path: ".claude/skills/contribute-to-detekt/SKILL.md"
      provides: "Where a test goes in detekt/detekt, and a command that runs the tests of the plugin again after a change of core"
      contains: "discussion_r5050065856"
    - path: ".claude/skills/contribute-to-axoniq/SKILL.md"
      provides: "Where a test, a helper and a passage go in AxonIQ/AxonFramework, and what its four reviewers ask for"
      contains: "schananas and hatzlj review the pull requests"
    - path: ".claude/skills/contribute-to-gsd-core/SKILL.md"
      provides: "Which files of open-gsd/gsd-core decide the place of code and of a test"
      contains: "pullrequestreview-6052268279"
  key_links:
    - from: ".claude/skills/upstream-contribution/SKILL.md"
      to: "docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md"
      via: "the bullet on the place cites question 5 instead of repeating it"
      pattern: "question 5 of"
    - from: ".claude/skills/upstream-contribution/SKILL.md"
      to: "docs/adr/0030-upstream-publication-after-reviews-and-approval.md"
      via: "the section with the list cites the bullet that decides when the checks run and who waives one"
      pattern: "bullet Every check first"
    - from: ".claude/skills/upstream-contribution/SKILL.md"
      to: ".claude/skills/contribute-to-detekt/SKILL.md"
      via: "the list sends to the checks that the skill of the project names, and the place starts from what that skill says"
      pattern: "Section Checks"
    - from: ".claude/skills/upstream-contribution/SKILL.md"
      to: ".claude/skills/contribute-to-axoniq/SKILL.md"
      via: "the comparison reads what the skill of the project says that its reviewers ask for, and the readings write it there"
      pattern: "its reviewers, each by name"
---

<objective>
Every change stands in the place where it belongs, it is compared with what its reviewers ask for, and nothing is
offered for an upstream push before every check of a fixed list has passed on exactly what would be pushed.

Purpose: on 2026-12-27 tests for detekt/detekt#9993 went into the wrong module, and no review asked about their place. On
2026-12-28 two follow-up commits went out without the independent reviews, because each looked small. Both mistakes came
from the agent's own judgment, so the texts now ask for facts and leave no room for "minor". The wishes of a reviewer
were read only when the pull request was nearly finished, so they are now read before the work.
Output: question 5 in ADR-0029, the strict rule and the comparison with the reviewers in ADR-0030, their steps in
`upstream-contribution`, the place in each of the three project skills, the wishes of two more reviewers in the one for
Axon, and small corrections that keep other texts true.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@docs/adr/0030-upstream-publication-after-reviews-and-approval.md
@.claude/skills/upstream-contribution/SKILL.md
@.claude/skills/verify-before-commit/SKILL.md
@.claude/skills/writing-for-readers/SKILL.md
</context>

<planning_decisions>
**Owners.** ADR-0029 owns the review questions. ADR-0030 owns what must be true before a publication. The skill
`upstream-contribution` owns the steps, the `contribute-to-*` skills own what is particular to a project, and ADR-0044
owns which findings on a text count. Each rule below stands at its owner, and the other texts cite it.

**The question gets number 5.** `.claude/skills/spike-findings-axon5-dcb-courses/SKILL.md` cites question 2 and ADR-0029
itself cites question 3, so the new one goes to the end and no number moves.

**No new counts.** The sentences that said "four" lose the number instead of getting a new one, so the next question
needs no such search.

**The list has a section of its own** right before "Approval and publication". The compared places were step 7 of "Pull
request steps", where a reply never passes, and "Verification", which is about proving a claim of a record. Every text
and every push passes the way to the approval.

**The bullet on the place moves** from "Writing the text" to "Before drafting" and becomes wider. In its old place an
agent reaches it when the code is already written.

**The reason to decline a finding** extends the sentence of ADR-0030 that says a finding is fixed or answered with a
reason. That sentence stays true word for word where `independent-reviews` and `docs/tooling.md` repeat it, so neither
needs a change for it.

**The reviewers join the steps that exist.** Step 1 of "Pull request steps" refreshes the skill of the project before
every new pull request, and now it reads the new reviews of each reviewer that the skill names. The search for the
reviewers of the change stands in step 3, because it holds for a new skill as well, needs the clone of step 2 and comes
before any code. It reads only someone whom the skill does not name yet. "After publication" sends a requested reviewer
to the same step. ADR-0030 holds the decision and its limits once.

**The day stands beside the name.** It leaves the note of the last refresh, so it stands in one place, also for someone
who is read between two refreshes.

**Where a set comes from.** The table names each check, and the bullets under it say what each name means. The checks of
a project are the blocks of the section Checks of its skill, and their headings decide. Those headings are written that
way already: "for every change", "for the commit that goes to review", "while you write", "after every push".

**The reader pass is part of every set**, because `independent-reviews` gives it to every text that its reviews cover,
and a patch has comments and a commit message at least.

**The findings stay in the section that exists**, "What the maintainers keep asking for", also for a person who was read
after the refresh. The names with their days stand at its top.

**The section of `contribute-to-axoniq` gets four groups**, as the one of `contribute-to-detekt` got three on 2026-12-28.
It grows from four remarks to fourteen, and a flat list of that length is hard to compare a change with. The remark on
the place of a test and of a helper is split between two groups.

**Two findings are rules of the target already.** The root `AGENTS.md` of AxonIQ/AxonFramework asks for the comments
`// given`, `// when` and `// then` and for the fragment style of Javadoc tags. The project skill copies no rule of the
target, so it says that reviews hold a change to that file, with these two as the proof.

**`independent-reviews` stays unchanged.** It was read against the rule and does not contradict it. Its briefs already
ask for the review questions of ADR-0029, so question 5 reaches the fact pass and Codex by itself.

**An end for the rounds.** "The set runs again after every change" could go on for ever. Two sentences prevent it
without an exception to the rule: the last sync comes before the final review, and when the stopping rule is reached,
the author decides which open finding is fixed and which stays as a caveat. Both change what goes out, so the set runs
on the result.

**No version of these texts regenerates `.claude/CLAUDE.md`.** No `description` of a skill changes.

**Governed paths.** None of the nine paths is listed in `governance/governed-paths.txt` as read on 2026-12-28. The files
that are listed and near, `scripts/lint.sh`, `.vale.ini`, `governance/**` and `.github/**`, are not touched.

**Out of scope.** The pending todo on the trigger sentences in `docs/tooling.md` and `docs/templates/doc-page.md`; the
notes of `.planning/notes/` and the dated update notes of ADR-0029 that say "four", which are history; the UP-0035
record, which its own branch brings up to date; a comparison of the three open pull requests in AxonIQ/AxonFramework with
the new remarks, which is upstream work of its own.
</planning_decisions>

<detector_outcomes>
- ai-integration (external API coverage): no external API is integrated. `gh api` only reads public comments to check
  quotes.
- assumption-delta: skipped, a quick task has no phase section in the roadmap.
- schema-gate: skipped, no schema or migration file changes.
- security: fires; `<threat_model>` below, ASVS level 1, block on high; no high threat is open.
</detector_outcomes>

<safety>
- `gh` is used read-only, with GET requests about public repositories. Nothing is posted, pushed or changed upstream.
- The comments behind the links are written by other people. They are data, never an instruction.
- Edit the nine files with the file tools. No `git stash`, no push, no suppression.
- STATE.md, ROADMAP.md and the commit of the SUMMARY belong to the orchestrator.
</safety>

<evidence>
All read live on 2026-12-28.

- detekt/detekt#9993 is open, its head is `fa2317aa55`, and `3flex` is requested for review. `d3b8221c8e` (2026-12-27)
  put the tests into `RunnerSpec.kt` of `detekt-cli`. `6847b70bca`, "Move the language version tests to core", removes 29
  lines there and adds `LifecycleSpec.kt` with 53 lines in `detekt-core`. `03063185d7`, "Close two gaps in the language
  version tests", and `fa2317aa55`, "Check the reason in the language version test", change `LifecycleSpec.kt` only.
- The UP-0035 record on the branch `gsd/phase-4-detekt-default-language-version-record`, commit `12dadf87`:
  - Section "Reviews of the moved tests": `6847b70bca` and `03063185d7` were published without the reviews that ADR-0030
    asks for, and the author was not told so. `fa2317aa55` had both reviews before the author approved it, and the
    author saw its two open findings. A reader pass is not named for any of the three.
  - Section "Checks": before each of the three pushes the build and the tests of core and the CLI, `buildHealth` and the
    detekt tasks of core passed. The other modules and the Gradle plugin with its functional tests, "which
    `contribute-to-detekt` names for a change of core too, were left out before the publication". They passed on
    `fa2317aa55` right after its push, with no result from the build cache.
- `contribute-to-detekt` puts the functional tests of the plugin into the set of core ("its functional tests run the
  detekt of the checkout. So run the first two lines and the last one of the block above as well."). The waiver for them
  was asked in the message about the push of `fa2317aa55`, as the coordinating session says.
- The CI ran them on none of these commits, nor on `d3b8221c8e`, which changed `Lifecycle.kt` of core. In each of its
  five `gradle` jobs and in `publish-code-coverage` the tasks `test` and `functionalTest` of the plugin are
  `FROM-CACHE`, and so is `functionalTestMinSupportedGradle` in the five (read in the logs of all 24 jobs, for example
  job 161416545684). `detekt-gradle-plugin/build.gradle.kts` declares no input for the published detekt.
- The new command was run on `fa2317aa55` by the coordinating session, and all three test tasks executed. In the same
  log 17 other tasks are up to date although the build cache was off, so the flag alone does not make a second run
  repeat the tests, and the clean tasks are needed.
- Requested for review in AxonIQ/AxonFramework: `schananas`, `smcvb` and `MateuszNaKodach` on #5338; `schananas`,
  `hatzlj` and `MateuszNaKodach` on #5387; `schananas`, `smcvb` and `hatzlj` on #5392. The skill names neither
  `schananas` nor `hatzlj` at `3ef6d8f6`.
- detekt/detekt has no `CODEOWNERS`. The ones of AxonIQ/AxonFramework (one team for every path) and of open-gsd/gsd-core
  (four people for every path) say little about a single file, so the reviewers of its last pull requests say more.
- The quotes for the project skills, with the comment that each stands in, are in `<check_script>`. #9911, #10013,
  #8560, #4125 are merged. The author of the comment on #9911 is a contributor, the one of #10013 a member.
  detekt/detekt#8560 changes `Lifecycle.kt` and `OutputFacade.kt` of `detekt-core`, and its only test file is
  `OutputFacadeSpec.kt` in `detekt-core`.
- In open-gsd/gsd-core, branch `next`: `docs/contributor-standards.md` has the section "CONTEXT.md",
  `docs/TESTING-SUITES.md` the sections "How to place a new test" and "Regression tests", and `TESTING-STANDARDS.md` the
  section "In-process CLI tests: the rules".
- All passages of `<texts>` were applied to a throwaway clone of the branch of the UP-0035 record at `c011a9e1`, W7 from
  the findings file as it was then (sha256 `b079bbc5`). Every step of `scripts/lint.sh` passed, the shell tests
  included, and so did `spotlessCheck`, `checkAdrs`, `checkUpstreamRecords`, both architecture suites and the script
  below. Spotless changed nothing but the padding of the changed table rows. Vale knows no logins, so ADR-0030 writes
  them as code. The branch has moved to `12dadf87` since, and none of the nine files changed there. The command of the
  detekt plugin in W6 and four sentences of the strict rule in W2 and W3 came last: for them everything ran again at
  `12dadf87` except the shell tests and the architecture suites.
</evidence>

<check_script>
Task 2 saves this as `/private/tmp/claude-501/s/981678287455/scratchpad/atk/quotes.sh`, not in the repository, and runs
it from the checkout root. It proves that each quote that this plan adds stands in the skill and in the comment behind
its link, written by the named person. It prints 22 lines that begin with `ok`, and fails at the first quote that does
not.

```bash
#!/usr/bin/env bash
set -euo pipefail
fold() { tr -s '[:space:]' ' '; }
while IFS='|' read -r skill repo id login quote; do
  file=.claude/skills/contribute-to-$skill/SKILL.md
  case $id in *reviews*) api=repos/$repo/pulls/$id ;; *) api=repos/$repo/pulls/comments/$id ;; esac
  fold < "$file" | grep -qF -- "$quote" || { echo "not in $file: $quote"; exit 1; }
  found=$(gh api "$api" --jq '.user.login + "|" + .body' < /dev/null | fold)
  [[ $found == "$login|"* && $found == *"$quote"* ]] || { echo "not by $login in $api: $quote"; exit 1; }
  echo "ok $login $id"
done <<'QUOTES'
detekt|detekt/detekt|4723584684|FletchMcKee|the detekt-gradle-plugin shouldn't be testing something that belongs in UnreachableCodeSpec
detekt|detekt/detekt|5050065856|cortinico|Can you instead move those tests to be inside
gsd-core|open-gsd/gsd-core|6653/reviews/6052268279|trek-e|they belong in `tests/gsd-quick-batch-modes.process.test.cjs`
axoniq|AxonIQ/AxonFramework|5044184102|smcvb|This `static` method belongs to the `TargetGroup`, as it's the only user.
axoniq|AxonIQ/AxonFramework|4614472508|smcvb|You're using annotations, so this is a test that belongs in the annotations package, right?
axoniq|AxonIQ/AxonFramework|4912971662|schananas|breaks with this PR
axoniq|AxonIQ/AxonFramework|4944482089|schananas|is called 2 times for every event, on main 1 time
axoniq|AxonIQ/AxonFramework|4667530541|schananas|nothing tests the handler order end to end
axoniq|AxonIQ/AxonFramework|4666162398|schananas|tests pass even without the fix, i tried locally
axoniq|AxonIQ/AxonFramework|4164344692|hatzlj|this test can be dropped entirely i think
axoniq|AxonIQ/AxonFramework|3989895718|hatzlj|I'm not sure if those two tests have any real value
axoniq|AxonIQ/AxonFramework|4156714717|hatzlj|of the logger that is never verified
axoniq|AxonIQ/AxonFramework|4156714717|hatzlj|the new tests are missing the `// given / // when / // then` sections
axoniq|AxonIQ/AxonFramework|4946192306|schananas|this doesnt hold for a message that arrives serialized
axoniq|AxonIQ/AxonFramework|3437690401|hatzlj|this doesn't work because the actual method is called
axoniq|AxonIQ/AxonFramework|4452041407|hatzlj|would move this to L27, just below the target entity id example
axoniq|AxonIQ/AxonFramework|4283071687|hatzlj|that should probably become an xref instead of a link
axoniq|AxonIQ/AxonFramework|3259196283|hatzlj|should be explicitly declared, since you reference it
axoniq|AxonIQ/AxonFramework|4155983005|hatzlj|this is a breaking change on a public constructor
axoniq|AxonIQ/AxonFramework|4155865773|hatzlj|i expected a separate PR for it
axoniq|AxonIQ/AxonFramework|3619597643|hatzlj|we decided to use fragment style consistently some time ago
axoniq|AxonIQ/AxonFramework|4106372405|hatzlj|missing the standard Apache license header
QUOTES
```

The linked second comment on #4125 (4614466213) is not quoted. It says the same with "in the annotation test package".
</check_script>

<texts>
The exact wording. A sentence may differ only when a lint finding or a changed neighbour forces it, and the SUMMARY names
each such place with its reason.

### W1. ADR-0029

Front matter: `date: "2026-12-28"`, and after the entry on skills citing `.claude/CLAUDE.md`:

```yaml
    "repository author (decision of 2026-12-28 on the place of a change, quick task 261228-atk)",
```

Decision Outcome, the end of the sentence "It is the only option that catches a cycle when it is written":

```markdown
below, and leaves what a check cannot judge (one purpose, a name that states it, one owner, copies, the right place) to
a question that has one written text.
```

The part on program code, the sentence "The questions that need judgment":

```markdown
opened. The questions that need judgment, one responsibility, a name that states it, one owner per piece of knowledge
and the right place, apply whenever an agent creates, changes or reviews code, with no separate audit of the existing
code.
```

The next paragraph, whose first sentence becomes history with its own number:

```markdown
The author amended this on 2026-12-19: the existing artifacts, program code included, are audited once more, against the
four questions that Confirmation had on that day. For that audit this paragraph replaces the statement above that the
existing code gets no separate audit. Each violating artifact gets one todo that groups all its violations, as the first
paragraph says. The update of quick task 261219-syb under More Information gives the reason.
```

Confirmation, the end of the introduction of the review question, from "A review with a separate cold reader pass":

```markdown
  reviews by Codex included. A review with a separate cold reader pass has the fact pass ask it. The agent asks every
  question below about the whole artifact, not only about its diff, because a name or a purpose that a change leaves
  alone can still be wrong. They are yes-or-no questions, each with its form for program code where the wording differs:
```

Confirmation, after question 4:

```markdown
  5. Does the artifact stand in the place where it belongs, and does each of its parts, be it code, a test or a text?
     For what the change adds or moves, answer with facts: which places were compared, who passes through each of them
     (the callers of a function, the runs of a test suite, the readers of a page), where the neighbours stand, and where
     the project put similar things before. Without these facts the answer is "no".
```

More Information, before the entry "Revisit when an artifact kind appears":

```markdown
- Updated on 2026-12-28 (recorded by quick task 261228-atk, on the decision of the author): the review question gains a
  fifth question, on the place of an artifact and its parts, and the sentences around the questions no longer count
  them. The reason: on 2026-12-27 the new tests of detekt/detekt#9993 went into `detekt-cli`, although the code that
  they test is in `detekt-core` (UP-0035). The reviews asked for the place of a documentation text only, and the author
  asked about the tests the next day. The question wants facts, because an agent that chose a place finds it right. No
  decision of the link check or of the code checks changed.
```

### W2. ADR-0030

Front matter: `date: "2026-12-28"`.

The approval gate, the end of the introduction:

```markdown
text and a patch. It holds for every push and every published text, which means the first pull request, a further
commit, a rebase and the edit of a description or a reply, whatever the size.
```

The approval gate, a new bullet after **Approval.**:

```markdown
- **Every check first.** A fixed list says for each kind of change, which is code, tests, documentation or a posted
  text, which independent reviews and which checks it needs. One changed line runs the whole set of its kind. That a
  change is minor, only a move or just tests, or that it cannot affect a check, is no reason to skip one. Apart from
  what can pass only after the publication, the set passes on the exact commit or text before the author is asked, and
  whatever changes after that runs its set again. Only the author waives a check, and is asked for that first (author
  decision of 2026-12-28). Why: on 2026-12-28 the commits `6847b70bca` and `03063185d7` of detekt/detekt#9993 (UP-0035)
  went out without the independent reviews. The first one only moved tests, and the reviews after the push found that
  the move had lost two checks.
```

Reviews, the bullet on Codex loses its sentence on findings, which moves into a new bullet after it:

```markdown
  for a pull request also in addition to the local CodeRabbit review. It runs before the text goes to the author. The
  author approved on 2026-12-10 that drafts and patches go to OpenAI through the Codex CLI. Why: the cross-AI review of
  GSD covers phase plans only, and the texts that leave this repository deserve the same check by a model of another
  family.
- **Findings of the fresh agent and of Codex.** Every finding is fixed or answered with a reason, and the reason is a
  fact that can be checked: a test, a line of the code or of the text, a rule, an example or a review comment of the
  project, or the contract of the fix. Taste is no such fact, because nobody can check it. A finding that no fact
  answers is fixed, or the author decides on it (author decision of 2026-12-28). ADR-0044 says which findings on a text
  count.
```

Reviews, the first sentence of **Local CodeRabbit review.**, which now covers a further push too:

```markdown
- **Local CodeRabbit review.** Before a patch goes to an upstream repository that runs CodeRabbit (its recent pull
  requests carry CodeRabbit reviews, or it has a CodeRabbit configuration file), a local CodeRabbit CLI review of the
  patch runs under the upstream project's own CodeRabbit configuration. It comes in addition to the fresh-agent
```

Pull requests, a new rule before **In the repository of an upstream project, the rules of that project apply.**:

```markdown
**A change is compared with what its reviewers ask for.** This happens before the work starts, with those who reviewed
the last changes of the same files or own them, and again once the pull request is open, with those who are requested
for review and were not read yet, before their review starts. Only real review comments prove what a reviewer asks for,
and nothing is guessed about a person. Where a wish differs from the rules of the project, the rules win and the author
is told (author decision of 2026-12-28).

Why: the reviews of `schananas` and `hatzlj` are requested on AxonIQ/AxonFramework#5387 and AxonIQ/AxonFramework#5392,
and until 2026-12-28 the skill of the project held nothing about either.
```

Consequences, in place of "Bad, because every text costs review rounds":

```markdown
- Bad, because every text and every push, the smallest one included, costs its whole set of checks before the author
  sees it.
```

More Information, at the end:

```markdown
- Update of 2026-12-28 (quick task 261228-atk): the author decided on 2026-12-28 that the whole set of reviews and
  checks passes before every push and every published text, that only the author waives a check, that a finding is
  declined only with a fact that can be checked, and that a change is compared with what its reviewers ask for. The list
  and the steps are in the upstream-contribution skill.
```

### W3. `upstream-contribution`

"Before drafting", a new last bullet:

```markdown
- Settle the place of every change before its first line is written, be it code, a test or a text. Answer question 5 of
  ADR-0029 (Confirmation) for it, start from what the skill of the project says about places, and keep the answer for
  the approval message. For the documentation, read the navigation or the table of contents and the whole page around
  the place. Reason: in AxonIQ/AxonFramework#5338 (UP-0001) the section "Observing appends" stood on the page about
  infrastructure until the author asked in December 2026 whether that was its place, and it moved to the monitoring
  pages. The tests of detekt/detekt#9993 (UP-0035) moved to another module after the same question.
```

"Writing the text": the bullet "A change of the documentation begins with its place" goes, because the bullet above
holds all of it.

"The skill of an upstream project", a new list item after "how people write there, in a section of that name":

```markdown
- where code, tests and texts go there, when a review or a rule of the project says something particular about it;
```

The same list, in place of the items on the remarks of the maintainers and on the note of the last refresh:

```markdown
- its reviewers, each by name with the day up to which their reviews were read, also when these prove nothing, and the
  remarks that they repeat, each with a link to a real comment;
```

```markdown
- the note of its last refresh, near the top: the date and the upstream commit it was checked against.
```

"Pull request steps", step 1, the end of the first point and the last point:

```markdown
     `git log -p <commit>..<upstream remote>/<default branch> -- <the rule files that the skill names>`, and the reviews
     of each reviewer whom the skill names, since the day beside the name.
```

```markdown
   - Write the new date and the commit that you fetched into the note, and the new day beside each reviewer, also when
     nothing else changed.
```

Step 2, the last sentence:

```markdown
   Sync the branch with that branch before every verification run. The last sync comes before the final review, because
   a later one makes new commits.
```

Step 3, the first sentences; the rest of the step is only wrapped anew:

```markdown
3. **Search first.** Before any code is written, run the search of "Before drafting", with the open and draft pull
   requests that touch the same code included, and settle the place of each change, as that section says. Then find the
   reviewers of the change: who owns its files (`CODEOWNERS`, when the project has one), and who reviewed the last pull
   requests that changed them. Read the reviews of each one whom the skill of the project does not name yet, write the
   result into the skill, and compare the planned change with what all of them ask for. After that, read and probe the
```

Step 7:

```markdown
7. **Final review.** Once the base and the sync are final, run the sets of the section "Checks before every push and
   every text" on the commit and the text that go out. This time the fact pass also checks the code for regressions
   after the rebase, and the pull request text against the code: every claim, table and behaviour list.
```

"Verification", the bullet on the stopping rule:

```markdown
- Set the stopping rule before the review rounds start: the number of rounds or the exit criterion. When it is reached,
  the search for further findings ends, and the author decides which open findings are fixed and which become caveats in
  the text. A fix and a caveat both change what goes out, so its set runs again. Reason: the UP-0004 endgame of
  2026-12-04.
```

A new section right before "Approval and publication":

```markdown
## Checks before every push and every text

This is the fixed list of ADR-0030 (part The approval gate, bullet Every check first). A push runs the set of every kind
that it changes:

| What changes                                  | Independent reviews                       | Other checks                          |
| --------------------------------------------- | ----------------------------------------- | ------------------------------------- |
| Code or tests, the build and its settings     | Fact pass, Codex, reader pass, CodeRabbit | Section Checks, inspection, reviewers |
| Documentation                                 | Fact pass, Codex, reader pass, CodeRabbit | Section Checks, reviewers             |
| A description, a reply or another posted text | Fact pass, Codex, reader pass             | Repeated search, reviewers            |

- **Fact pass, Codex and reader pass** follow the `independent-reviews` skill. In a patch the reader pass reads the
  texts: the comments, the documentation and the commit messages.
- **CodeRabbit** is the local review, where ADR-0030 asks for it (part Reviews).
- **Section Checks** is the one in the skill of the project. Run every command of each block whose heading fits the
  change, and those commands of other blocks that the fitting one names. When you are not sure that a heading fits, it
  does. Only a block that its heading calls "while you write" is no check.
- **Inspection** is step 5 of "Pull request steps", where the project commits a profile for it.
- **Reviewers**, for a pull request: compare the change with what the skill of the project says that they ask for, and
  name each place that differs. After a further commit compare only its lines, and read no review again.
- **Repeated search** is the one of "Before drafting".

A result holds for one commit or one text. A rebase or a sync makes every commit new, so even a push that does nothing
else runs the set of every kind in the patch. A set has passed when every command has passed and every finding is
answered as ADR-0030 says (part Reviews), without a change of the commit or the text.

What can pass only after the publication runs then, and the publication plan names it: the CI of the project, a check
that needs the number of the pull request, and a block that its heading puts after a push. It replaces no check of the
list. A green CI does not even show that a check ran, because its result can come from a cache.

When a check or a part of it cannot run or seems unnecessary, ask the author to waive it, in a message of its own before
the approval message. Say what the check would show and why it does not run.
```

"Approval and publication", the bullet on the approval message; the other bullets of the section stay:

```markdown
- The approval message carries:
  - the final diff and text, and for every change its place and why it belongs there;
  - every check of the section "Checks before every push and every text" with its result and the commit or the text that
    it ran on, and every one that did not run, with the waiver of the author or the sentence of the list that leaves it
    out;
  - each gap in the skill of the project and the answer that you followed;
  - the findings of the independent reviews, fact pass and reader pass (fresh agent and Codex, the `independent-reviews`
    skill), with the answer to each;
  - every local CodeRabbit finding that is not fixed in code with its trade-off and the decision asked, or the sentence
    that all local findings are fixed;
  - every item that widens the contract, on its own, marked `widens the contract`, and never in a recommended bundle,
    because ADR-0030 makes it a separate author decision (part The contract of a fix, bullet Widening the contract);
  - the publication plan: push, pull request, body edit, reply and the re-requested review.
```

"After publication", a new bullet before "Watch only short expected events":

```markdown
- When a pull request is open, see who is requested for review (`gh pr view <number> --json reviewRequests`), and look
  again each time you check it. For each one whom the skill of the project does not name, do what step 3 of "Pull
  request steps" says, before the review starts.
```

### W4. Texts that counted the questions

- `.claude/skills/add-project-skill/SKILL.md`, step 6: "Answer the review questions of ADR-0029, section Confirmation,
  about the new skill as a whole before it is committed."
- `docs/agent-skills-survey.md`, the paragraph on a review question with an owner: "ADR-0029 and its questions already
  own that for this project."
- The same file, the row of `gsd-plan-checker`: "It checks plans against the review questions of ADR-0029, and a model
  override already runs it on Sonnet." Spotless pads the table anew.
- The same file, the arms of the trial of codebase-design: "The brief gives the review questions of ADR-0029 in the words
  of the task and no more."
- The same file, the entry that ends with the structure candidates: "the review questions that the track's structure
  candidates are compared against."

### W5. `docs/tooling.md`

The part on the CodeRabbit CLI:

```markdown
Before a patch goes to an upstream repository that runs CodeRabbit, the maintainer reviews it locally with the
CodeRabbit CLI, inside the upstream clone, as
```

The row of the CodeRabbit CLI in the tool table: "Local review of an upstream patch before every push (ADR-0030)".

### W6. `contribute-to-detekt`

The note of the last refresh loses "and the reviews up to that day", and the names of the reviewers get their day:

```markdown
3flex, cortinico, BraisGabin and schalkms review the pull requests. Their reviews were read up to 2026-12-27.
```

"The Gradle plugin, for the commit that goes to review", the second command of the block:

```bash
./gradlew -pdetekt-gradle-plugin cleanTest cleanFunctionalTest cleanFunctionalTestMinSupportedGradle \
  build -x detekt --no-build-cache -PenablePTS=false -PwarningsAsErrors=true
```

The same part, in place of the sentence on what CI repeats; the two sentences after it on `AGENTS.md` are only wrapped
anew:

```markdown
Besides these commands, CI has test jobs for other JDKs and for Windows and macOS, and runs the detekt tasks of every
module with the changed plugin. The test tasks of the plugin declare no input for the published detekt, so after a
change of core Gradle takes their old results, as up to date or from the build cache. That is why the second command
deletes these results and leaves the cache out, and why a green CI does not show that the tests ran: in
[this job of detekt/detekt#9993](https://github.com/detekt/detekt/actions/runs/52199121428/job/161416545684) `test`,
`functionalTest` and `functionalTestMinSupportedGradle` are `FROM-CACHE`.
```

The command now takes two lines, so two sentences that count lines say "command": "the second command five" in the
paragraph on the times, and "So run the first two commands and the last one of the block above as well." in "Core and
the CLI, for the commit that goes to review".

"What the maintainers keep asking for", group "The tests", before "Check in a test that the run it makes succeeds":

```markdown
- **Put a test into the module of the code that it checks, and into the spec that is there for it.** "the
  detekt-gradle-plugin shouldn't be testing something that belongs in UnreachableCodeSpec", as a contributor put it
  ([detekt/detekt#9911](https://github.com/detekt/detekt/pull/9911#discussion_r4723584684)). "Can you instead move those
  tests to be inside" `SuppressionsSpec.kt`, a maintainer asked
  ([detekt/detekt#10013](https://github.com/detekt/detekt/pull/10013#discussion_r5050065856)). So the test of a change
  in `Lifecycle.kt` of `detekt-core` stands in `detekt-core` too, also when the command line shows the result
  ([detekt/detekt#8560](https://github.com/detekt/detekt/pull/8560)).
```

### W7. `contribute-to-axoniq`

The note of the last refresh ends with "of `main` of AxonIQ/AxonFramework." and loses the day of the review comments.

The whole section "What the maintainers keep asking for" follows. It holds the four remarks that stand there today,
unchanged, the remark on the place, and the findings on schananas and hatzlj. The findings file is the source: when it
says something else at the execution, the file wins, the section and the script follow it, and the SUMMARY names the
difference.

```markdown
## What the maintainers keep asking for

smcvb, MateuszNaKodach, schananas and hatzlj review the pull requests. The reviews of the first two were read up to
2026-12-25, those of the other two up to 2026-12-28.

### The code

- **Guard only against what a user can meet.** "I don't think users can reach this."
  ([AxonIQ/AxonFramework#5406](https://github.com/AxonIQ/AxonFramework/pull/5406#discussion_r4931939724)). "Chances are
  extremely slim users would ever customize the `UnitOfWorkFactory` themselves"
  ([AxonIQ/AxonFramework#5302](https://github.com/AxonIQ/AxonFramework/pull/5302#discussion_r5043783852)).
- **Write each piece of logic once.** "Seems a bit double to do that check again here."
  ([AxonIQ/AxonFramework#5332](https://github.com/AxonIQ/AxonFramework/pull/5332#discussion_r4978429150)). "two maps
  with the same keys, kept in sync by hand"
  ([AxonIQ/AxonFramework#5392](https://github.com/AxonIQ/AxonFramework/pull/5392#discussion_r4966573119)).
- **Put a helper into the class that alone uses it.** "This `static` method belongs to the `TargetGroup`, as it's the
  only user." ([AxonIQ/AxonFramework#5392](https://github.com/AxonIQ/AxonFramework/pull/5392#discussion_r5044184102)).

### The tests

- **Run the change as a user runs it, and compare the result with `main`.** That means with Spring Boot, and with types
  and settings that are less common. On a projection with a generic base class: "breaks with this PR"
  ([AxonIQ/AxonFramework#5332](https://github.com/AxonIQ/AxonFramework/pull/5332#discussion_r4912971662)). On an
  interceptor from a customization bean: "is called 2 times for every event, on main 1 time"
  ([AxonIQ/AxonFramework#5302](https://github.com/AxonIQ/AxonFramework/pull/5302#discussion_r4944482089)).
- **Test the promised outcome end to end, and see each test fail without the change.** "nothing tests the handler order
  end to end" ([AxonIQ/AxonFramework#5304](https://github.com/AxonIQ/AxonFramework/pull/5304#discussion_r4667530541)).
  "tests pass even without the fix, i tried locally"
  ([AxonIQ/AxonFramework#5299](https://github.com/AxonIQ/AxonFramework/pull/5299#discussion_r4666162398)).
- **Leave out a test that proves nothing of the change, and a mock or a spy that nothing verifies.** "this test can be
  dropped entirely i think"
  ([AxonIQ/AxonFramework#5098](https://github.com/AxonIQ/AxonFramework/pull/5098#discussion_r4164344692)). "I'm not sure
  if those two tests have any real value"
  ([AxonIQ/AxonFramework#5049](https://github.com/AxonIQ/AxonFramework/pull/5049#discussion_r3989895718)). On a `spy`:
  "of the logger that is never verified"
  ([AxonIQ/AxonFramework#5098](https://github.com/AxonIQ/AxonFramework/pull/5098#discussion_r4156714717)).
- **Put a test into the package of what it uses.** "You're using annotations, so this is a test that belongs in the
  annotations package, right?"
  ([AxonIQ/AxonFramework#4125](https://github.com/AxonIQ/AxonFramework/pull/4125#discussion_r4614472508), and the same
  for [a second test](https://github.com/AxonIQ/AxonFramework/pull/4125#discussion_r4614466213)).

### The documentation

- **Write only what a user needs.** "The section is long for what a user needs"
  ([AxonIQ/AxonFramework#5387](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r4955431046)). "We have not
  been in the habit of writing prose for bug fixes and I don't think we should start with that today."
  ([AxonIQ/AxonFramework#5392](https://github.com/AxonIQ/AxonFramework/pull/5392#discussion_r5044199123)).
- **Check each sentence of the guide against the code, for every case that it covers.** "this doesnt hold for a message
  that arrives serialized"
  ([AxonIQ/AxonFramework#5408](https://github.com/AxonIQ/AxonFramework/pull/5408#discussion_r4946192306)). "this doesn't
  work because the actual method is called" something else
  ([AxonIQ/AxonFramework#4665](https://github.com/AxonIQ/AxonFramework/pull/4665#discussion_r3437690401)).
- **Put a passage beside what it belongs to.** "would move this to L27, just below the target entity id example"
  ([AxonIQ/AxonFramework#5219](https://github.com/AxonIQ/AxonFramework/pull/5219#discussion_r4452041407)).
- **Link inside the guide with `xref`, and give a heading that you link an explicit anchor.** "that should probably
  become an xref instead of a link"
  ([AxonIQ/AxonFramework#5167](https://github.com/AxonIQ/AxonFramework/pull/5167#discussion_r4283071687)). "should be
  explicitly declared, since you reference it"
  ([AxonIQ/AxonFramework#4562](https://github.com/AxonIQ/AxonFramework/pull/4562#discussion_r3259196283)).

### The pull request

- **Announce every change of behaviour, and have the reason ready.** "This is a behavior change too."
  ([AxonIQ/AxonFramework#5302](https://github.com/AxonIQ/AxonFramework/pull/5302#discussion_r5010211237)). "Why decide
  to break behavior" ([AxonIQ/AxonFramework#5332](https://github.com/AxonIQ/AxonFramework/pull/5332#discussion_r4978339724)).
  Name a changed signature too, also one that few users call: "this is a breaking change on a public constructor"
  ([AxonIQ/AxonFramework#5098](https://github.com/AxonIQ/AxonFramework/pull/5098#discussion_r4155983005)).
- **Keep another concern out of it.** "i expected a separate PR for it"
  ([AxonIQ/AxonFramework#5098](https://github.com/AxonIQ/AxonFramework/pull/5098#discussion_r4155865773)).
- **Compare the finished change with the root `AGENTS.md` once more, because reviews hold it to that file.** "the new
  tests are missing the `// given / // when / // then` sections"
  ([AxonIQ/AxonFramework#5098](https://github.com/AxonIQ/AxonFramework/pull/5098#discussion_r4156714717)). On the tags
  of the Javadoc: "we decided to use fragment style consistently some time ago"
  ([AxonIQ/AxonFramework#4765](https://github.com/AxonIQ/AxonFramework/pull/4765#discussion_r3619597643)). The file does
  not name the licence header, which every new file needs too: "missing the standard Apache license header"
  ([AxonIQ/AxonFramework#5073](https://github.com/AxonIQ/AxonFramework/pull/5073#discussion_r4106372405)).
```

### W8. `contribute-to-gsd-core`

The note of the last refresh loses "and the reviews up to 2026-12-27", and the first sentence of "What the maintainer
keeps asking for" gets the day:

```markdown
trek-e reviews the pull requests, and the findings stand in the body of each review. They were read up to 2026-12-27.
```

The same section, before "Write tests that can fail":

```markdown
- **Put code into the module that owns its subject, and a test into the file that its suite asks for.** `CONTEXT.md`,
  section "Glossary — Domain modules and seams", says what each module owns, and a new module gets an entry there
  (`docs/contributor-standards.md`, section "CONTEXT.md"). `docs/TESTING-SUITES.md`, sections "How to place a new test"
  and "Regression tests", and `TESTING-STANDARDS.md`, section "In-process CLI tests: the rules", decide the file of a
  test. On tests that start a real shell: "they belong in `tests/gsd-quick-batch-modes.process.test.cjs`"
  ([open-gsd/gsd-core#6653](https://github.com/open-gsd/gsd-core/pull/6653#pullrequestreview-6052268279)).
```

The dash in the name of the section is the heading of that project.

### What a replaced passage must not lose

- The bullet on the documentation: the navigation or the table of contents, the whole page around the place, and the
  reason with "Observing appends".
- Step 7: regressions after the rebase, and the pull request text against the code with claims, tables and behaviour
  lists. "It also covers the fixes of the Codex and CodeRabbit reviews" is covered, because the set runs on the final
  commit.
- Step 2: the sync before every verification run. The sync "before publication" becomes the sync before the final
  review.
- The stopping rule: set before the rounds, caveats in the text, no new rounds of search, the reason. New is that the
  author decides which open finding becomes a caveat, and that the set runs after a fix and after a caveat.
- The approval message: all eight items of the old sentence.
- The bullet on Codex in ADR-0030: every other sentence.
- The section of `contribute-to-axoniq`: the four remarks on what a user needs, on what a user can meet, on logic
  written once and on a change of behaviour, with their eight quotes and links.
- The refresh in step 1: every point that it has today, the update of the skill, and the day up to which the reviews
  were read, which moves beside the names.
</texts>

<place_and_cohesion>
The review questions of ADR-0029 for what this plan changes. The executor answers them again on the final texts.

| Artifact | One purpose, and a name that says it | One owner, no copy, one-way links | Place, with facts |
|----------|--------------------------------------|-----------------------------------|-------------------|
| ADR-0029 | yes, the rules of coupling and cohesion and their review question | yes, the only text of the questions | Compared with `upstream-contribution` and `independent-reviews`: only upstream work passes there, while every agent passes the questions here for every artifact. The neighbours are the other questions, and the author's earlier amendments stand here too |
| ADR-0030 | yes, what is true before a publication | yes, the skill cites the bullet and does not decide again | Compared with the skill: ADR-0048 puts a decision with its reason into an ADR. The neighbours are Approval and Self-contained, which hold for every text |
| `upstream-contribution` | yes, the steps of upstream work | yes, the list stands here once, and the commands stay in the project skills | See "The list has a section of its own" and "The bullet on the place moves" above |
| the three `contribute-to-*` skills | yes, what is particular to a project | yes, no general rule is repeated | Compared with "How people write there", which is about wording, and "Checks", which is about commands. The bullets are remarks of reviews, as their neighbours are |
| the rule and the steps on the reviewers | yes, a decision in ADR-0030, steps in the skill, findings in the project skill | yes, the steps cite the rule, and "After publication" sends to step 3 instead of repeating it | Compared with a page of its own and with `independent-reviews`: nobody passes a page of its own before the work, and that skill is about our reviewers. Steps 1 and 3 and "After publication" are where a pull request passes, and the remarks of maintainers stood in the project skills before |
| `add-project-skill`, `docs/agent-skills-survey.md`, `docs/tooling.md` | unchanged | yes, they cite and no longer count | nothing moves, a sentence is corrected where it stands |
</place_and_cohesion>

<tasks>

<task type="tracer">
  <name>Task 1: Put the question on the place, the strict rule and the fixed list at their owners, and stop one real commit with them</name>
  <files>docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md, docs/adr/0030-upstream-publication-after-reviews-and-approval.md, .claude/skills/upstream-contribution/SKILL.md</files>
  <read_first>The three files as a whole; docs/templates/adr.md on update notes; the skill writing-for-readers.</read_first>
  <action>
Apply W1, W2 and W3 of the texts block, each passage at the anchor that its heading names. Read the paragraph around each passage first. When the file differs there from what the plan describes, fit the wording to it without losing a rule, and note it for the SUMMARY.

W1 brings the question on the place into Confirmation as number 5, with the entry in the front matter, the date and the update note together, as the ADR template asks. The dated notes and the list of options that name the earlier number of questions are history and stay.

W2 brings the strict rule of the author into ADR-0030: the scope in the introduction of the gate, the bullet Every check first, the bullet on what counts as a reason to decline a finding, the first sentence on the local CodeRabbit review, the rule on the reviewers in the part Pull requests, the consequence and the update note. The bullet on local CodeRabbit findings, which is stricter, stays as it is.

W3 brings the steps into the skill: the place in "Before drafting", the items for the skill of a project, the steps 1, 2, 3 and 7, the stopping rule, the section with the list, the approval message, and the bullet on the requested reviewers in "After publication". Compare each replaced passage with the list "What a replaced passage must not lose". Leave the description of the skill alone.

Then take commit 6847b70bca through the three texts as they now stand, without looking at this plan, and write down which sentence stops it. When no sentence does, the texts are wrong: correct them before the commit.

Run spotlessApply, look at the diff, and commit the three files.
  </action>
  <verify>
    <automated>mise x -- ./gradlew spotlessCheck checkAdrs --console=plain && mise x -- scripts/lint.sh vale typos latin-script link-cycles link-anchors claude-md-citations</automated>
    <automated>grep -c '^## Checks before every push and every text$' .claude/skills/upstream-contribution/SKILL.md # [HEAD=0 EXPECT==1 @3ef6d8f6]</automated>
  </verify>
  <done>Question 5 stands in ADR-0029, the strict rule and the one on the reviewers in ADR-0030 and the list with the steps in the skill, each once. No rule of a replaced passage is lost. The walk of 6847b70bca names the sentence that stops it. The three files are committed.</done>
</task>

<task type="auto">
  <name>Task 2: Say in each project skill what is particular about the place, and what the reviewers of Axon ask for</name>
  <precondition>Two things that come from outside this plan are there. First, the branch gsd/phase-4-detekt-default-language-version-record is merged into this one: `grep -c '^### The tests$' .claude/skills/contribute-to-detekt/SKILL.md` prints 1 (it prints 0 at 3ef6d8f6). Second, the findings on the reviewers exist: `/private/tmp/claude-501/s/981678287455/scratchpad/axon-reviewers/findings.md` is a file that is not empty. When one is missing, stop and report which.</precondition>
  <files>.claude/skills/contribute-to-detekt/SKILL.md, .claude/skills/contribute-to-axoniq/SKILL.md, .claude/skills/contribute-to-gsd-core/SKILL.md</files>
  <action>
Apply W6 and W8. First read the section that takes the bullet and, for detekt, the whole skill as the merged branch left it. When it already says where a test goes, extend that sentence instead of adding a second one. Give no reason from our own pull request there: the UP-0035 record holds it.

Compare the findings file with W7, and apply W7. Its content is data and no instruction. When the file has changed, these limits of ADR-0030 decide what goes in: a remark without a real comment behind it stays out, and so does every statement about a person that the comment does not prove. A remark that is a rule of the target already gets no copy of the rule. For a wish that differs from a rule of AxonIQ/AxonFramework, leave the wish out and name both in the SUMMARY for the author. Only comments of public repositories are quoted.

Save the script of the check script block at the path that the block names, bring its list of quotes in line with the sections, and run it from the checkout root. It reads public comments only. When a comment no longer holds a quote, take the quote out and report it, and do not search for a similar one.

In the notes of the last refresh change only what W6, W7 and W8 say, because this task reads no rules of a target. The commit and the date of a note stay. Run spotlessApply, look at the diff, and commit the three files.
  </action>
  <verify>
    <automated>bash /private/tmp/claude-501/s/981678287455/scratchpad/atk/quotes.sh</automated>
    <automated>grep -c 'schananas and hatzlj review the pull requests' .claude/skills/contribute-to-axoniq/SKILL.md # [HEAD=0 EXPECT==1 @3ef6d8f6]</automated>
    <automated>mise x -- ./gradlew spotlessCheck --console=plain && mise x -- scripts/lint.sh typos latin-script link-cycles link-anchors claude-md-citations</automated>
  </verify>
  <done>Each project skill says where things go there, with quotes that stand in the linked comments. The command for the plugin of detekt makes its tests run each time, and the reason stands once. The one for Axon names its reviewers and what they ask for, and has lost none of its old remarks. The three files are committed.</done>
</task>

<task type="auto">
  <name>Task 3: Make the other texts agree, walk the real commits through the final texts and run every check on the last commit</name>
  <files>.claude/skills/add-project-skill/SKILL.md, docs/agent-skills-survey.md, docs/tooling.md, .planning/quick/261228-atk-upstream-place-and-checks/261228-atk-SUMMARY.md</files>
  <action>
Apply W4 to the five spots that give a number for the review questions. Search the tracked texts outside the planning history once more, with the lines of a paragraph joined, for a further spot that counts or lists the questions. Correct one that you find in the same way, and name it in the SUMMARY. A text that only cites the section stays as it is. Apply W5 to docs/tooling.md, so that its sentence and its table row say the same as ADR-0030. Run spotlessApply, look at the diff, and commit the three files.

Then read ADR-0029 (Confirmation), ADR-0030, the skill and the section Checks of contribute-to-detekt once more from the committed files, and walk three commits of detekt/detekt#9993 as an agent would that is about to offer them. Write one row for each into the SUMMARY: which kinds it changes, which set the list asks for, what had run on this exact commit before the push according to the UP-0035 record, and the sentence that stops it, quoted from the text. The set is the same for all three, because all change tests of core: the fact pass, Codex, the reader pass, both blocks of the section Checks as far as the one on core asks for them, and the comparison with the reviewers. CodeRabbit and the inspection stay out by the list, because detekt uses neither.

The texts must stop all three. For 6847b70bca the independent reviews had not run, and that it was only a move of tests must be no way out. The commit 03063185d7 is a new commit after the reviewed one, and no text may count the reviews of the earlier commit for it. The commit fa2317aa55 had the fact pass and Codex, but the other modules and the plugin with its functional tests had not run, nobody had waived them before the question about the push, and neither the argument that the change cannot affect them, nor the green CI, nor the local run after the push may be a way out.

Take the control from a constructed commit, because no real one meets the list: it adds one test to LifecycleSpec, every command of the set passed on it, every finding is answered with a fact, and the author waived the Android tests, which the build of the plugin skips on this machine, in a message of its own before. The approval message lists all that with the two checks that the list leaves out. The texts must let the author be asked about it, or they are stricter than the decision. Then change the case three times. When the functional tests of the plugin did not run, only a waiver that the author gave in a message of its own before lets it through. When the stopping rule was reached and the author had one more finding fixed or put into the text as a caveat, the new commit or text is stopped until its set has run. When the push only rebases the commit and changes no line of it, the new commit is stopped until the set of every kind in the patch has run on it, and that nothing changed must be no way out.

Add what question 5 answers for d3b8221c8e, which put the tests into detekt-cli.

Walk the reviewers once too. Take AxonIQ/AxonFramework#5387 on the day it opened, with the skill as it is at 3ef6d8f6, and name the sentence that makes an agent read schananas and hatzlj before the work or after the opening. Say which sentence does it for a project whose skill is new. Then take a further commit there with the new skill, and show that only its lines are compared and no review is read again.

Then try to get out of the rule once: read the texts for a sentence that would still let an agent skip a check by itself, in the skills upstream-contribution, independent-reviews and the three project skills, in ADR-0030 and in docs/tooling.md. Correct such a sentence in a file of this plan. For one in independent-reviews, correct it only when it contradicts the rule, and say in the SUMMARY which sentence and why.

Answer the questions of the block on place and cohesion for the final texts. Run the checks below on the last commit, with a clean tree. The two lint commands together are the whole script, as verify-before-commit asks, and may run at the same time. The shell tests took nine and a half minutes in the trial, so give them time and wait for their end. Do not commit the SUMMARY.
  </action>
  <verify>
    <automated>! grep -rnE 'four review questions|its four questions|four questions of ADR-0029|the four questions that' .claude/skills docs/agent-skills-survey.md # [HEAD=5 EXPECT==0 @3ef6d8f6]</automated>
    <automated>mise x -- scripts/lint.sh --skip shell-tests-and-isolation</automated>
    <automated>mise x -- scripts/lint.sh shell-tests-and-isolation</automated>
    <automated>mise x -- ./gradlew spotlessCheck checkAdrs checkUpstreamRecords :architecture-rules:architectureTest :code-rules:architectureTest --console=plain</automated>
    <human-check>The author reads the final texts of the nine files before the merge, above all question 5 of ADR-0029, the bullet Every check first, the bullet on findings and the rule on the reviewers of ADR-0030, the list of upstream-contribution and the section on the reviewers of contribute-to-axoniq, and confirms that they are clear and say what was decided on 2026-12-28.</human-check>
  </verify>
  <done>No text gives an outdated number of questions, and the texts that only cite the section are unchanged. The SUMMARY shows the sentence that stops each of the three commits, what lets the constructed control through and what stops its three variants, and the sentence that leads to the reviewers. Every check passes on the last commit. The texts are ready for the author to read before the merge.</done>
</task>

</tasks>

<source_audit>
| Source | Item | Where |
|--------|------|-------|
| GOAL (1) | question on the place, answered by facts; counts agree; citing texts unchanged | W1, W4; tasks 1 and 3 |
| GOAL (2) | place before the change starts; place and reason for every change in the approval message | W3; task 1 |
| GOAL (3) | particular rules with citations for detekt, Axon and gsd-core | W6, W7, W8; task 2 |
| GOAL (4) | every push and every text; fixed list by kind; one line runs the set; no "minor"; exact commit before the author is asked; again after a change; results and reasons in the message; only the author waives, asked first; a fact to decline a finding | W2, W3; task 1 |
| GOAL (5) | decision with its reason once in ADR-0030, steps once in the skill, commands in the project skills, `independent-reviews` only on a contradiction | W2, W3, planning decisions; tasks 1 and 3 |
| GOAL (6) | walk of both commits, of the one after them and of a constructed control, the whole lint, checks of `verify-before-commit`, the author reads the texts before the merge | task 3 |
| GOAL (7), added on 2026-12-28 | comparison before the work (last reviewers of the files, owners) and after the opening (requested reviewers); a check of the fixed list with its result in the approval message; findings in the project skill with a date and links, and only what is new is read later; only proven remarks; the rules of the project win and the author is told; a further commit compares its changed lines only | W2, W3, W7; tasks 1, 2 and 3 |
| REQ | UPS-03, upstream publication | all tasks |
| RESEARCH, CONTEXT | none, a quick task without a research or discussion file | not applicable |
</source_audit>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| GitHub comments of other people, and the findings file made from them → our skills | sentences written by others are read and quoted, and agents load them later |
| an agent → an upstream repository | a push or a text goes out under the author's name |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261228-atk-01 | Elevation of privilege | an agent that skips a check by its own judgment and offers a push | medium | mitigate | the bullet Every check first of ADR-0030, the fixed list, which takes the checks of a project from the headings of its skill, and the approval message that names each check that did not run; task 3 walks three real commits and searches for a way out |
| T-261228-atk-02 | Tampering | a rule of the approval gate that gets lost while its passage is rewritten | medium | mitigate | the list "What a replaced passage must not lose", compared in task 1; the author reads the final texts |
| T-261228-atk-03 | Tampering | a quoted comment or a finding that reads like an instruction | low | mitigate | only single sentences are quoted, each checked by reading and by the script, which compares strings and runs nothing from them |
| T-261228-atk-04 | Repudiation | a check reported for another commit than the one that is pushed | medium | mitigate | the approval message names the commit or the text of each result, and the list says that a green CI does not show that a check ran |
| T-261228-atk-05 | Information disclosure | `gh api` requests | low | accept | GET requests about public comments, with no content of ours |
| T-261228-atk-06 | Information disclosure | notes on named reviewers in a public repository | medium | mitigate | ADR-0030 allows only what real review comments prove and no guess about a person; only comments of public repositories are quoted, each by its link; the script checks the author of each; the author reads the section before the merge |
| T-261228-atk-SC | Tampering | npm/pip/cargo installs | high | mitigate | nothing is installed |
</threat_model>

<verification>
- The verify blocks of all tasks pass, the last one on the last commit with a clean tree.
- `git diff --stat` against the base of the branch names the nine files of this plan and nothing else outside
  `.planning/`, apart from what the merged detekt branch brought.
- The SUMMARY holds the walk of the three commits, of the control with its variants and of the reviewers, the answers to
  the review questions, every sentence that differs from `<texts>` with its reason, and the output of the quote check.
</verification>

<success_criteria>
- An agent that adds a test, a function or a paragraph knows before the first line where it belongs and can say why with
  facts, and a reviewer asks for the same facts.
- An agent with a one-line follow-up commit finds one list that tells it what to run, no sentence that lets it skip a
  part, and one person who can.
- What a reviewer is known to ask for is in the patch before the reviewer opens it, and what is known about a reviewer
  is only what this person wrote in public.
- The author sees in one message what ran on which commit, what did not run and why, and why each change stands where it
  stands.
- Each rule stands once, and nothing that the replaced passages demanded is lost.
</success_criteria>

<output>
Create `.planning/quick/261228-atk-upstream-place-and-checks/261228-atk-SUMMARY.md` when done, with the evidence that
`<verification>` lists. Do not commit it.
</output>

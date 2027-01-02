---
status: "accepted"
date: "2027-01-02"
decision-makers:
  [
    "repository author (decisions of 2026-11-25 to 2026-12-12 in the section Publication (UPS-03) of ADR-0013 and its amendments, moved by quick task 261216-ano, 2026-12-16)",
  ]
---

# ADR-0030: Upstream texts and patches are published only after reviews and the author's approval

## Context and Problem Statement

The project builds on Axon Framework 5, Axon Server and a recent toolchain, and it finds defects and gaps in them. The
upstream-first policy (UPS-03) says to report each one to its product with a minimal reproduction, and sometimes to send
the fix. The AI prepares the drafts, and nothing is published before the author explicitly approves it.

A text that leaves under the author's name is read in public by maintainers who do not know this repository, and it
cannot be taken back. Two cases show what a thin process costs. A maintainer's reply of 2026-11-23 on
AxonIQ/axoniq-framework#811 (UP-0003) got its answer on 2026-11-28. On 2026-12-07 the maintainer of
AxonIQ/AxonFramework#5379 (UP-0026) answered that the first text explained the problem in very technical terms, not
from the parts of Axon Framework that a user touches, and that its length made it hard to tell whether the problem was
big or small.

The question is which steps a text or a patch goes through before it leaves the repository, and who decides at each one.

## Decision Drivers

- Nothing is published to a third party without the author's approval.
- A text stands on its own for maintainers who do not know this repository, and every statement in it is verified.
- No duplicate report and no competing pull request reaches an upstream project.
- A finding that a public reviewer would post is settled before publication.
- A fix promises nothing beyond what the upstream code does, unless the maintainers ask for more.

## Considered Options

- The approval of a draft as the only rule, as first decided for UPS-03, versus an approval gate with a search, reviews,
  recorded triage and pull request steps (chosen).
- The CodeRabbit CLI alone, with each finding triaged (chosen), versus the Claude Code plugin with an automatic fix loop.
- The inspection profile that the upstream project commits for IntelliJ IDEA (chosen), versus the recommended profile of
  Qodana.
- An issue as a plain user report, with the analysis kept in the record (chosen), versus an issue with its analysis in a
  collapsed details block.
- The prepared pull request as the answer to an approach suggestion (chosen), versus a comment that accepts, promises or
  designs a fix ahead of it.
- A project skill for each upstream project before the first patch (chosen), versus reading the rules of the target
  anew for each contribution.

## Decision Outcome

Chosen option: "an approval gate with a search, reviews, recorded triage and pull request steps", because each part
closes a failure that a maintainer or a public reviewer met, and each rule below carries the dated event that prompted
it.

The decision has six parts: the approval gate, the search that comes first, the texts that maintainers read, the
reviews, pull requests and the contract of a fix.

The steps that carry these decisions out are a procedure of Claude Code, kept in the upstream-contribution skill. The
author starts the work with a GSD quick task, for example one that drafts the issue of an upstream record or prepares
its fix, and approves every text and patch before it leaves.

### The approval gate

The gate holds for every upstream text: an issue, a comment, an answer, an acknowledgment, a forum post, a pull request
text and a patch. It holds for every push and every published text, which means the first pull request, a further
commit, a rebase and the edit of a description or a reply, whatever the size.

- **Approval.** Nothing is published, commented on or reacted to before the author has approved the final text, and for
  a pull request the final diff. The draft stays in the record ([ADR-0013](0013-upstream-records-and-workaround-markers.md)),
  in a verbatim publishable block, until then. The author's reading before the approval is where the clarity of an
  upstream text is confirmed (ADR-0044).
- **Every check first.** A fixed list says for each kind of change, which is code, tests, documentation or a posted
  text, which independent reviews and which checks it needs. One changed line runs the whole set of its kind. That a
  change is minor, only a move or just tests, or that it cannot affect a check, is no reason to skip one. Apart from
  what runs only after the publication, the set passes on the exact commit or text before the author is asked, and
  whatever changes after that runs its set again. Only the author waives a check, and is asked for that first (author
  decision of 2026-12-28). Why: on 2026-12-28 the commits `6847b70bca` and `03063185d7` of detekt/detekt#9993 (UP-0035)
  went out without the independent reviews. The first one only moved tests, and the reviews after the push found that
  the move had lost two checks.
- **What stays with the CI.** The list holds the checks that find a mistake in what the change touches. The rest of
  the CI of the project, such as other JDK versions and systems and the jobs for areas that the change leaves alone,
  is not repeated here (author decision of 2026-12-28). Why: on that day most of the CI of three projects ran here and
  took hours, a test of an untouched example of Axon Framework hung for more than two of them, and no run found a
  mistake in our changes.
- **Manual review before the last run.** The author reviews a patch and its texts after the review rounds and before the
  set runs on the final commit, and the set starts only when the author says that this review is finished (author
  decision of 2026-12-28). Why: on AxonIQ/AxonFramework#5338 (UP-0001) every remark of the author led to a new commit
  and a new run of the whole set, and the author had to wait for each of them.
- **Self-contained.** Every text is self-contained for maintainers who do not know this repository, so it points at none
  of its internal documents, such as its records, ADRs or planning files.
- **Verified.** Every statement in a text, whether an issue, a pull request, a comment or a forum post, is verified
  against the facts (the code, the records, the linked pull request) before it is posted.
- **Disclosure.** Every post ends with the AI-assistance disclosure, in the form that the already published texts use.

### Search first

Before any issue, discussion, forum post, comment or pull request goes to an upstream project, and before any code of a
fix is written, that project is searched for an existing report of the same problem. The search runs again right before
each text goes to the author for approval. It is recorded in the section Prior reports of the record, whose content and
required statuses [ADR-0013](0013-upstream-records-and-workaround-markers.md) defines. When a report exists, it is
joined and never duplicated by a new issue or a competing pull request, and its link counts for `reported`, as the
Lifecycle bullet of [ADR-0013](0013-upstream-records-and-workaround-markers.md) says.

Why: AxonIQ/AxonFramework#4995, a maintainer's draft that fixes the same `NullPointerException`, surfaced only during
the review of the pull request for AxonIQ/AxonFramework#5328 (UP-0004); until 2026-12-06 only a pull request had a search
rule. The 18 records that had left `open` on 2026-12-06 got the section Prior reports that day. The repeat before each
text comes from AxonIQ/AxonFramework#5380, a pull request of another contributor for the same fix as
AxonIQ/AxonFramework#5379 (UP-0026): it was opened on 2026-12-06, after that issue was posted, and the texts of
2026-12-07 had to take it into account. UP-0023 and UP-0028 repeated their searches of 2026-12-08 right before their
texts went to the author.

### Texts for maintainers

- **Plain issue texts.** An issue reads as a user who hit the problem would write it: the command or API, what happened,
  what was expected, the steps and the output, and at most one pointer to the likely place. The analysis, code reads,
  further permalinks and long evidence stay in the record. Why: on AxonIQ/AxonFramework#5379 (UP-0026) the maintainer
  asked for an example of where an application hits the problem instead of a unit-level reproduction, and for a shorter
  text. On 2026-12-11 the draft of open-gsd/gsd-core#7162 (UP-0031) had grown into a source analysis, and a plain user
  report replaced it.
- **The Discourse forum.** A draft for a Discourse forum, such as the Axoniq forum at `discuss.axoniq.io`, is never
  filled into the composer in one automated action. Discourse sends a post from an account at trust level 0 to the
  moderation queue when its composer was filled faster than the forum's minimum first-post typing time
  (`min_first_post_typing_time`, about 3 seconds by default), and while that post is pending the account cannot open
  another topic. So the author enters the approved text in the browser, in parts or with a pause before submitting, or
  it is typed character by character. Why: on 2026-11-25 the UP-0006 topic was held as pending post 70, and opening
  the UP-0013 topic was then refused with "Access Denied"; the author's assessment is that the text had been entered
  too fast for a person, which matches that setting. An answer on the forum is posted the same way.
- **Answers to maintainer responses.** A maintainer response on an upstream issue, pull request or forum topic gets an
  answer there, not only an update of the record, when it contains a question, a request (for example "please give X
  a try") or a decision that awaits the author's confirmation. A response with none of these needs no answer. When the
  outcome takes noticeable time, a short acknowledgment follows soon after the response, thanking the maintainer and
  naming the next step, and the outcome, such as an experiment result or a decision, follows in a later comment;
  otherwise the response gets one answer. A thought that comes after the answer may follow in a further reply (author
  decision of 2026-12-29). No answer states the obvious: a thank-you without content is not posted, and neither is what
  a cross-reference already shows in the issue, such as a pull request that says "Resolves #N". Why: on
  AxonIQ/axoniq-framework#811 (UP-0003) a maintainer's reply of 2026-11-23 asked the author to try a suggestion and
  invited a pull request; the record was updated on 2026-11-24, but the issue stayed unanswered until 2026-11-28, when
  the experiment the reply waited for was done.
- **Answer to an approach suggestion.** When a maintainer suggests how to build a fix, the answer is the prepared pull
  request, and not a comment that accepts, promises or designs ahead of it. For this
  case it replaces the short acknowledgment. Why: on AxonIQ/AxonFramework#5328 (UP-0004) a comment proposed a narrower
  design in prose and promised a new pull request if the maintainer agreed; the maintainer's reply of 2026-12-07 first
  said that the author could try it and then, after a closer look, leaned towards a different design.

### Reviews

- **Fresh agent.** An independent fresh agent, which sees no earlier conclusions and works read-only, reviews every
  draft before the author sees it.
- **Codex second opinion.** Every upstream text and every upstream patch also gets a second opinion from Codex, a model
  of another family, reviewing read-only. It comes in addition to the fresh-agent review and never instead of it, and
  for a pull request also in addition to the local CodeRabbit review. It runs before the text goes to the author. The
  author approved on 2026-12-10 that drafts and patches go to OpenAI through the Codex CLI. Why: the cross-AI review of
  GSD covers phase plans only, and the texts that leave this repository deserve the same check by a model of another
  family.
- **Findings of the fresh agent and of Codex.** Every finding is fixed or answered with a reason, and the reason is a
  fact that can be checked: a test, a line of the code or of the text, a rule, an example or a review comment of the
  project, or the contract of the fix. Taste is no such fact, because nobody can check it. A finding that no fact
  answers is fixed, or the author decides on it (author decision of 2026-12-28). ADR-0044 says which findings on a text
  count.
- **Local CodeRabbit review.** Before a patch goes to an upstream repository that runs CodeRabbit (its recent pull
  requests carry CodeRabbit reviews, or it has a CodeRabbit configuration file), a local CodeRabbit CLI review of the
  patch runs under the upstream project's own CodeRabbit configuration. It comes in addition to the fresh-agent
  review and never instead of it, and it runs again after the fixes until no finding is left unresolved. Each run is recorded in the record section
  `Local CodeRabbit review`, and the author confirms that the section is present when approving the final diff and
  text. Issue drafts stay with the fresh-agent review, and CodeRabbit on this repository's own pull requests is a
  separate decision. Why: the CodeRabbit review of AxonIQ/AxonFramework#5374 (UP-0004, 2026-12-06) found problems that
  the fresh-agent review rounds had missed.
- **The CodeRabbit CLI and its version.** The CLI alone is used, without the Claude Code plugin and without an
  automatic fix loop, because each finding is triaged and its resolution recorded. The CLI is pinned, with checksums,
  in the opt-in mise environment `upstream` (`mise.upstream.toml`, selected with `MISE_ENV=upstream`), which CI and
  other contributors never select, and its login stays in the home directory, never in the repository. The pin alone
  fixes what is installed and not what runs, because the CLI by default replaces itself in place during a review. So
  every call of the CLI for a local review sets `CODERABBIT_CLI_DISABLE_AUTO_UPDATE=true`, which turns this update off
  (decided on 2026-12-28). Only the exact value `true` works, and `1` is ignored. CodeRabbit does not document the
  variable, so a later release can drop it without notice. The version check therefore stays: `coderabbit --version` is
  compared with the pin before each local review, and on a mismatch the review waits until the pin is restored.
  `coderabbit update` is never run. Why: UP-0025 found that `coderabbit --version` printed 0.9.8 under the 0.9.7 pin on
  2026-12-07, and UP-0024 had recorded 0.9.7 for all seven of its runs, although the 0.9.8 binary was put in place at
  15:46Z on 2026-12-06, as its run 1 ended, so its runs 2 to 7 ran 0.9.8 (corrected on 2026-12-08). On 2026-12-28 a
  review without the variable replaced 1.0.0 with 1.20261221.1, and a later one with it left 1.0.0 in place, although
  1.20261221.1 was available. `coderabbit doctor` shows the difference: it prints "Auto-update is disabled" with the
  variable and "Auto-update is eligible" without it.
- **Local CodeRabbit findings.** Every finding of a local run is treated as a comment that CodeRabbit posts publicly.
  No finding is declined on the agent's own judgment ("by design", "out of scope", "per maintainer guidance" or an
  earlier decision). Each finding is fixed, or shown to the author with its trade-off before publication, and the
  author decides. Why: a finding declined locally was posted by the bot on AxonIQ/AxonFramework#5387 for UP-0004 on
  2026-12-08, and again on AxonIQ/AxonFramework#5338 for UP-0001 on 2026-12-09, with a second face of it on the
  rollback side.

### Pull requests

**The skill of the project comes first.** A project skill for an upstream project exists before work on a patch or
pull request for it starts: before the first patch or pull request to a project, and before the next one for a project
that already got pull requests from this repository. A lone issue, comment or forum post needs none. An existing skill
is loaded, and it is refreshed before every new pull request to its project: the rules of the target and the reviews of
its maintainers are read again from the point where the last refresh stopped (author decision of 2026-12-26). The author
still admits each skill ([ADR-0043](0043-project-skills-in-claude-skills-until-the-plugin-exists.md)).

Why: on 2026-12-25 four misses were found in AxonIQ/AxonFramework#5338: a section on the wrong page, a text out of the
tone of the guide, a mock in a test and lines over 120 columns. The `AGENTS.md` files of that repository hold the rule
on mocks and the tone of the guide, its `.editorconfig` holds the line limit, and the guide itself shows which page a
subject belongs to, and nobody had read them before the work. The refresh keeps a skill from going the same way, because
the rules move on while the skill stands still: in the month up to 2026-12-25, eleven commits changed `CONTRIBUTING.md`
or `TESTING-STANDARDS.md` of open-gsd/gsd-core.

**A change is compared with what its reviewers ask for.** This happens before the work starts, with those who reviewed
the last changes of the same files or own them, and again once the pull request is open, with those who are requested
for review and were not read yet, before their review starts. Only real review comments prove what a reviewer asks for,
and nothing is guessed about a person. Where a wish differs from the rules of the project, the rules win and the author
is told (author decision of 2026-12-28).

Why: the reviews of `schananas` and `hatzlj` are requested on AxonIQ/AxonFramework#5387 and AxonIQ/AxonFramework#5392,
and until 2026-12-28 the skill of the project held nothing about either.

**In the repository of an upstream project, the rules of that project apply.** The working rules of this repository,
those of `.claude/CLAUDE.md` on branches and formatting included, stop at its border. A habit of this repository may
still be used there when it contradicts neither the rules nor the style of the target. Only the approval gate stands
above the rules of the target, because it is about who approves what is published under the author's name (author
decision of 2026-12-26).

Why: these are two different projects, each with its own rules. On 2026-12-26 an agent had called the rebase with a
force-push that open-gsd/gsd-core asks for on a merge conflict forbidden, because this repository never rewrites a
pushed branch.

**A gap is reported to the author and decided together.** When the skill of the project does not say how something is
written there, where it belongs or which step comes next, the agent does not fill the gap quietly. It always reports the
gap, and the author and the agent decide together (author decision of 2026-12-27). This holds for everything that the
skill of a project covers, a lone issue or comment included.

A clear answer in the rules or the precedents of the target does not stop the work, as long as the gap is reported at
the approval (confirmed by the author on 2026-12-27). The agent follows that answer, and the author decides on the gap
before anything leaves this repository. Without a clear answer, the part that depends on it waits for the decision. How
a patch is built inside stays with the agent, as long as no reader of the target would see a convention in it. This last
point is derived and not decided by the author.

Why: the skill of the project did not say how people write in detekt/detekt, and the author learned that only from the
finished texts for detekt/detekt#9993 (UP-0035).

A pull request to an upstream project passes the same approval gate as an issue. It is prepared in a fork cloned outside
this repository. It is judged against the upstream project's own code style and against the inspection profile that the
upstream project commits for IntelliJ IDEA. It goes through independent review rounds and, once the base and the sync
are final, a last review. It is published only after the author has approved the final diff and text, and the text ends
with the AI-assistance disclosure.

Why: the first upstream code contribution, the fix for AxonIQ/AxonFramework#5328 (2026-11-27), showed each of these
to be necessary. The inspection profile of the upstream project is the one that counts because the `qodana.recommended`
profile disables its inspections for test sources, so a gate on it says nothing about test code. A planted unused
function in a test was not reported during the work on AxonIQ/AxonFramework#5328 on 2026-12-08, and the author chose
parity with the IDE (author decisions of 2026-12-08 and 2026-12-09).

### The contract of a fix

- **The section Contract.** Every record of an upstream fix that this repository prepares has a section Contract from
  the first draft of the fix on. It states what the fix does differently from core, meaning the upstream code that the
  fix builds on or replaces, the boundary rule that everything else behaves as core, and every rejection that the fix
  adds where core would give a silent wrong result. `checkUpstreamRecords` does not check the section; the author
  confirms it when approving the final diff and text, as for the section Local CodeRabbit review. The three records that
  lacked it at the time of this decision, UP-0001, UP-0020 and UP-0022, have it now. Why: the resolver of
  UP-0004 drifted. The author narrowed its contract on 2026-12-08; on 2026-12-10 the merit review of
  AxonIQ/AxonFramework#5387 triaged F-05 as "keep the rejection, it is the contract", yet the recommended bundle carried
  its option b (support companion object members) without saying that it widened the contract, and the author accepted
  the bundle; on 2026-12-11 a local CodeRabbit question about payloads that are themselves value classes (run 18)
  reopened the stream of Kotlin edge cases.
- **Scope of a fix.** A fix pull request changes no existing behaviour unless the maintainers ask for it. Additive,
  contained options are preferred, and a concern stays in the module it belongs to: a Kotlin concern in the Kotlin
  extension, and no broad change of a class hierarchy in core. Why: on AxonIQ/AxonFramework#5328 (UP-0004) the
  maintainer judged on 2026-12-07 that the draft AxonIQ/AxonFramework#5374 brought too many breaking behaviour changes
  for users of `AnnotationBasedTagResolver`, and leaned towards a Kotlin-specific `TagResolver` in the Kotlin module.
- **Stop and ask about scope.** When independent review rounds of a fix keep finding new layers of the same root
  problem, the rounds stop, and the maintainers are asked in the issue which scope they want before the pull request is
  opened. Why: on open-gsd/gsd-core#7038 (UP-0023) three review rounds of the prepared fix each found a new input on
  which its block reader and CommonMark disagree; the fix was paused on 2026-12-08 and the scope question was posted as
  a comment on the issue.
- **Triage against the contract.** Every review finding on an upstream fix (the fresh-agent rounds, Codex, local
  CodeRabbit and the public reviews) is triaged against the contract first. A silent wrong output is a defect, so an
  input on the own code path of the fix is inside the contract, and a silent wrong result there is a defect. An input
  that behaves as core is outside, and it is answered by documentation under the boundary rule, never by code. A local
  CodeRabbit finding outside the boundary still goes to the author with that answer. Why: run 18 of 2026-12-11 on
  AxonIQ/AxonFramework#5387 (UP-0004) was answered by closing the contract, not by new behaviour.
- **Widening the contract.** Widening the contract is a separate author decision, and it never goes into a recommended
  bundle. Why: option b of F-05 in the merit review of AxonIQ/AxonFramework#5387 on 2026-12-10 widened the contract
  inside a recommended bundle.
- **Behaves as core.** The boundary rule means that the fix promises nothing beyond core, not that it copies every
  behaviour of core. Where the fix has its own code path, a behaviour of core is first checked for intent: its
  documentation, its tests and whether its result makes sense. Intended behaviour is matched; incidental behaviour is
  neither copied nor counted as a missing parity. Such a questionable behaviour of core is raised with the maintainers
  as a question, once the author has approved it, instead of being copied silently, since they may not know about it.
  Why: the boundary of AxonIQ/AxonFramework#5387 first said that other cases behave as core, also in what core rejects,
  which review round 2 of 2026-12-11 showed false; the boxed getter that core tags twice was documented instead of
  copied; static members, which core reads without a test that covers them, went to the maintainer as comment 7609591810.

### Consequences

- Good, because every text that leaves the repository has passed a search, independent reviews and the author's reading,
  and the reason for each rule stands with it.
- Good, because publication has one visible gate: no text or patch reaches an upstream project without the author's
  approval.
- Bad, because every text and every push, the smallest one included, costs its whole set of checks before the author
  is asked to approve it.
- Bad, because the CI can still fail on what did not run here, which costs a further commit.
- Bad, because drafts and diffs go to OpenAI through the Codex CLI and to CodeRabbit, which uses no code for training.
- Bad, because the variable that keeps the CodeRabbit CLI from replacing itself is undocumented, so the version check
  before each run stays a manual step.
- Bad, because publication needs the author, so a defect can wait unreported.

### Confirmation

The author's approval of every text and patch is the review duty that enforces the gate. The author also confirms the
record sections Contract and Local CodeRabbit review at that approval. No build check enforces the gate, and neither
does one check that the skill of a project comes first and is refreshed, which the first pull request step sees to. No
check finds a gap that an agent filled quietly either, so the briefs of the reviews of a pull request text, a comment or
a patch ask for such a place. The only check near the gate is `checkUpstreamRecords`, which requires the section Prior
reports once a record leaves `open` ([ADR-0013](0013-upstream-records-and-workaround-markers.md)).

## More Information

- Requirement: UPS-03.
- This ADR supersedes the section Publication (UPS-03) of ADR-0013 and all its amendments. Quick task 261216-ano moved
  it here on 2026-12-16, so that each ADR has one reason to change (ADR-0029).
- The free-only gate for the local CodeRabbit review passed on 2026-12-06, so the review costs nothing beyond the
  maintainer's time:
  - The Free plan does not expire. A new organisation gets a 14-day Advanced trial and then reverts to Free. The Free
    CLI allows 3 reviews per hour and 150 files per review, with login through the browser (`coderabbit auth login`) or
    `--api-key` (https://docs.coderabbit.ai/management/plans.md).
  - A Free CLI review is basic static analysis unless CodeRabbit is installed on the target public repository, and
    then the CLI uses the OSS behaviour. The CLI documentation says: "If the repository matches an installed public
    repo but you do not have access to the owning org, the review uses OSS behavior." and "If the repository cannot be
    matched to an installed accessible repo, the CLI falls back to limited/free review behavior until CodeRabbit is
    installed for that repo or org." (https://docs.coderabbit.ai/cli/index.md). AxonIQ/AxonFramework has the CodeRabbit
    bot on every pull request, without a `.coderabbit.yaml`.
  - A local review reads `.coderabbit.yaml` (also `.yml`, `coderabbit.yaml` and `.coderabbit.config.ts`) from the
    working tree, the review directory before the repository root, and `--config` adds files
    (https://docs.coderabbit.ai/cli/reference.md), so a review inside the upstream clone honours the upstream
    configuration. Whether organisation settings from the CodeRabbit dashboard apply to an outside contributor is
    unconfirmed.
  - Only the diff of the selected comparison is sent, and code is not used for training
    (https://docs.coderabbit.ai/ide/privacy, https://www.coderabbit.ai/legal/msa).
- Revisit the publication gate when a second maintainer joins.
- Update of 2026-12-16 (quick batch 261216-nec): the two rules of 2026-12-12 that cover every text people read, that
  review findings count by their meaning and that the author alone confirms clarity, moved to ADR-0044 with their
  driver, their two considered options and their reasons, because they also cover texts that never leave the repository
  (ADR-0029, rule 1). ADR-0044 supersedes that part of this record. This record keeps the brief of a fact pass on an
  upstream issue draft and the author's reading before the approval, and cites ADR-0044 for both rules. No decision
  changed.
- Update of 2026-12-19 (quick task 261219-gtn): no decision changed. ADR-0048 decides that an ADR holds the decision and
  a skill holds the procedure that carries it out, so the seven steps of a pull request (fork, search, code style,
  inspection, review rounds, final review and publication) with every command option, the bullet Re-requested review and
  the bullet Shared code first moved to the upstream-contribution skill, and the sentences that ordered the Codex
  second opinion and the local CodeRabbit review against those steps moved with them. The pull request part is now
  called Pull requests and keeps the decision with its reasons. The other steps moved too: where the search runs and
  how an existing report is joined, the end-to-end check of an issue scenario, what the answer to a maintainer says
  and logs, what the fresh agent gets, the command of the Codex review, the place and base of a local CodeRabbit run,
  the mechanics of a finding's disposition, the findings table of the triage, the mark of a widening and the brief of
  a fact pass on an upstream issue draft, which the update of 2026-12-16 kept here. The brief and the steps of the
  fresh-agent and Codex reviews live in the independent-reviews skill, and the rest in the upstream-contribution
  skill. The Prior reports content (ADR-0013) and the fields of a local CodeRabbit run entry (the record template)
  are cited, no longer restated.
- Update of 2026-12-25 (quick task 261225-umz): the author decided on 2026-12-25 that the skill of an upstream project
  comes before its first patch or pull request. The steps are in the upstream-contribution skill.
- Update of 2026-12-26 (quick task 261226-c7m): the author decided on 2026-12-26 that the rules of an upstream project
  apply in its repository, and that the skill of the project is refreshed before every new pull request to it. The steps
  are in the upstream-contribution skill.
- Update of 2026-12-27 (quick task 261227-m9k): the author decided on 2026-12-27 that a gap in the skill of a project is
  always reported and decided together with the author, and that a clear answer in the project does not stop the work
  meanwhile. The steps are in the upstream-contribution skill.
- Update of 2026-12-28 (quick task 261228-atk): the author decided on 2026-12-28 that the whole set of reviews and
  checks passes before every push and every published text, that only the author waives a check, that a finding is
  declined only with a fact that can be checked, that a change is compared with what its reviewers ask for, that the
  author reviews a patch by hand before the last run of the set, and that the rest of the CI of a project is not
  repeated here. The list and the steps are in the upstream-contribution skill.
- Update of 2026-12-28 (quick task 261228-v78): a local review runs with the automatic update of the CodeRabbit CLI
  turned off, and the version check stays. The command is in the upstream-contribution skill.
- Update of 2026-12-29 (quick task 261229-wde): the author decided on 2026-12-29 that a thought that comes after the
  answer to a maintainer may follow in a further reply. How such a reply reads is in the upstream-contribution skill.
- Update of 2026-12-31 (quick task 261231-sgs): the author said on 2026-12-31 that some rules of this repository may be
  used in other projects when they do not contradict the rules there. That the style of the target counts too comes from
  the agent. The occasion was the comment of the Java test fixture `WithoutBoxMethod` in the patch for
  AxonIQ/AxonFramework#5387 (UP-0004). It first said only what the class is, and the author asked whether a maintainer
  would see why it exists at all. The comment was then rewritten to say that the class is a precaution.
- Update of 2027-01-02 (quick task 270102-hko): no decision changed. The sentence on the three records without a section
  Contract says that they have it now, and the repository of Axon Framework carries its present name.

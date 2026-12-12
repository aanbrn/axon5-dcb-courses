---
status: "accepted"
date: "2026-12-12"
decision-makers: ["repository author"]
---

# ADR-0013: Upstream defects are records with two-way workaround markers, checked by `check`

## Context and Problem Statement

Building on Axon Framework 5, Axon Server and a recent toolchain exposes defects that the project works around: an Axon
tag resolver that ignores Kotlin value classes, a retry that cannot classify a remote conflict, an empty token that leaves
Axon Server running with dead endpoints, a container engine that cannot export an image. The project follows an
upstream-first policy: a workaround is temporary, so it must be findable, justified and removable when upstream fixes the
defect (UPS-01 to UPS-04).

Without a system a workaround is a comment that nobody removes, or a record that nobody can tie to code. The questions are
how records and code stay consistent, how a dependency update reminds the author of removable workarounds, and when a
defect is published to an upstream tracker.

## Decision Drivers

- Every workaround in the code points to a record, and every open record points to its workaround.
- The consistency is enforced by `check`, so it cannot rot.
- A dependency update surfaces the workarounds it might make removable, without noise and without write access.
- Nothing is published to a third party without the author's approval.
- The records feed the documentation site.

## Considered Options

- A record per defect under `docs/upstream/` with `UPSTREAM: UP-NNNN` markers in the workaround sites, checked by a Gradle
  task in `build-logic` (chosen).
- A targeted CI check on pull requests that prints the affected records in the job summary and as a warning annotation
  (chosen), versus a pull request comment, versus a static note in the Renovate pull request body.
- The check logic as a Gradle task with TestKit (chosen), shared with the ADR check, versus separate parsers.

## Decision Outcome

Chosen option: "records, two-way markers and a read-only advisory", because it turns the policy into checks that fail
the build at the introducing commit and into a reminder at the moment a dependency moves.

### Records and markers (UPS-01, UPS-02, D-33, D-45)

- **Records.** `docs/upstream/NNNN-<slug>.md`, from `docs/templates/upstream-record.md`, has front matter with the eight keys
  `id`, `product`, `product-version`, `status`, `workaround`, `upstream`, `reported` and `updated`, a `# UP-NNNN: <title>`
  heading and the sections Symptom, Minimal reproduction, Root cause, Workaround, Removal criteria and How to verify removal
  and, once the status leaves `open`, Prior reports. The `product` names a version key of the catalog, a tool key of
  `mise.toml`, or `mise` (the mise version, the top-level `min_version` of `mise.toml`), `gradle`, `java`, `node` or
  `action:<owner>/<repo>`, which is what the advisory matches.
- **Lifecycle.** `open`, then `reported`, then `fixed-upstream`, then `workaround-removed`, or `wont-fix`. A `reported` record
  needs a non-empty `upstream` list with the issue or pull request URL and the `reported` date; a link to an existing
  upstream issue counts, with that issue's opening date. Every status but `open` also needs the section Prior reports,
  which says where and with which queries the search for an existing upstream report ran, on which day and what it found
  (amendment of 2026-12-06).
- **Markers.** A comment `UPSTREAM: UP-NNNN` sits on its own line next to the workaround. Every marker must name an existing
  record. A record with `workaround: true` needs at least one marker unless its status is `workaround-removed`, and a record
  with `workaround: false` or the status `workaround-removed` has none. The malformed `UP-00010` or `UP-0001x` are errors, not
  markers of another record.
- **`wont-fix` keeps its markers.** If upstream declines, the workaround becomes permanent, so its markers stay (D-45); only a
  record whose workaround has been removed forbids markers. This clarifies UPS-02.
- **One task, one parser.** `checkUpstreamRecords` is a cacheable Gradle task in `build-logic` with TestKit tests, part of
  `check` (carried forward from the Phase 1 decision on governance checks). It shares its front-matter parser with
  `checkAdrs` (D-33 and D-38), so the two cannot drift. It writes a generated status index, a
  Markdown table sorted by `id`, that the documentation site publishes from its Phase 5 skeleton on. The owner of that half
  is recorded in the REQUIREMENTS.md traceability row
  `UPS-02 | Phase 2 (markers, check, index), Phase 5 (index on the documentation site)` and in the ROADMAP Cross-Cutting row
  `CICD-09 (npm half), UPS-02 (index on the site) | Phase 5`.

### The dependency-update advisory (UPS-04, D-32)

`scripts/upstream/changed-dependencies.sh`, run by the `Upstream records advisory` job of `ci.yml`, compares the pinned
versions between the base and the head revision: the keys of the catalog and of the `[tools]` table of `mise.toml`, the
mise version (`min_version` of `mise.toml`, reported as the key `mise`), the Gradle wrapper, `.java-version`,
`.nvmrc` and the `uses:` lines of the workflows. For each record whose `status` is `open`, `reported` or `fixed-upstream` and
whose `product` equals a changed key, it prints the removal criteria in the job summary and as a warning annotation. It
has read-only permissions, never fails on a match and posts no comment. Records are read from the head revision, so a
record added in the same change is judged as merged, and record text is escaped so that it cannot inject a workflow
command. A base that is not in the checkout, as after a force push, skips the advisory with exit 0, because the job
sits under the required `ci-success`.

### Publication (UPS-03)

An issue is published, commented on or reacted to only after the author has approved the draft. The draft stays in the
record, in a verbatim publishable block, until then. Publication of the first batch followed this rule: the author approved
UP-0001, UP-0002, UP-0003, UP-0004 and UP-0007, which became AxonIQ/AxonFramework#5326, #5327 and #5328 and
AxonIQ/axoniq-framework#811 and #812, and the records moved to `reported` with those links. UP-0005 is `reported` through an
existing upstream issue (AxonIQ/AxonFramework#3761). UP-0006 and UP-0013 are `reported` through topics that the author posted to
the Axoniq forum on 2026-11-25 (UP-0006 after moderation released the account, UP-0013 afterwards). UP-0010 and UP-0011 are withheld until their reproductions are re-verified on a clean setup, and UP-0008,
UP-0009 and UP-0012 link upstream issues that already exist.

A draft for a Discourse forum, such as the Axoniq forum at `discuss.axoniq.io`, is never filled into the composer in one
automated action. Discourse sends a post from an account at trust level 0 to the moderation queue when its composer was
filled faster than the forum's minimum first-post typing time (`min_first_post_typing_time`, about 3 seconds by
default), and while that post is pending the account cannot open another topic. On 2026-11-25 the UP-0006 topic was held
as pending post 70 and opening the UP-0013 topic was then refused with "Access Denied"; the author's assessment is that
the text had been entered too fast for a person, which matches that setting. So the author enters the approved text in
the browser, in parts or with a pause before submitting, or it is typed character by character.

Amendment of 2026-11-27 (author decision): a pull request to an upstream project passes the same approval gate as an
issue and follows these steps, which the first upstream code contribution (the fix for AxonIQ/AxonFramework#5328) showed
to be necessary.

1. **Fork.** The work happens in a fork cloned outside this repository, on a branch freshly based on the upstream default
   branch, and the branch is kept in sync with that branch before every verification run and before publication.
2. **Search first.** Before any code is written, the search that the amendment of 2026-12-06 below requires runs, with
   open and draft pull requests that touch the same code included.
   The shared code that the output of the fix passes through is read first, as the amendment of 2026-12-08 says.
3. **Code style.** The IntelliJ command-line formatter runs with the upstream scheme (`axon_code_style.xml` for Axon
   Framework) in dry-run mode, with a separate IDE configuration directory so that a running IDE does not interfere. Only
   the lines the change adds are judged, and untouched legacy formatting is not reformatted.
4. **Inspection.** Qodana JVM Community runs in diff mode (`--diff-start=<merge base>`) with the inspection profile that
   the upstream project commits for IntelliJ IDEA (for Axon Framework `.idea/inspectionProfiles/Project_Default.xml`,
   passed with `--profile-path`), on a separate `git worktree` of the fork, because diff mode checks out the base commit,
   and the git directory of the repository is mounted into the container so that the worktree resolves. A planted probe
   (an unused private function in a test class) must be reported before the result counts, as the second amendment of
   2026-12-10 says.
5. **Review rounds.** Each round is independent: a fresh agent gets the diff and the issue but no earlier conclusions,
   works read-only and verifies its findings with probes. Rounds repeat until none finds a major defect, and a control
   review of the whole branch closes them. While the branch is unpublished, each fix is folded into the commit that
   introduced the code, with a test that fails without the fix.
   When the rounds keep finding new layers of the same root problem, they stop and the maintainers are asked about
   scope, as the amendment of 2026-12-08 says.
6. **Final review.** Once the base and the sync are final, a last review checks the code for regressions after the rebase
   and checks the pull request text against the code: every claim, table and behaviour list.
7. **Publication.** The push, the pull request and the comments follow only after the author has approved the final diff
   and text, and the text ends with the AI-assistance disclosure in the form that the already published texts use.
   A response to a CHANGES_REQUESTED review also re-requests that review, as the amendment of 2026-12-08 says.

Amendment of 2026-11-28 (author decision): a maintainer response on an upstream GitHub issue or pull request, or on an
Axoniq forum topic, gets an answer in that issue, pull request or topic, not only an update of the record, when it
contains a question, a request (for example "please give X a try") or a decision that awaits the author's confirmation.
A response with none of these needs no answer. The answer says what was tried or decided and answers every question,
request or pending decision in the response.

When the outcome takes noticeable time, as on AxonIQ/axoniq-framework#811 (the case below), a short acknowledgment
follows soon after the response, thanking the maintainer and naming the next step, and the outcome, such as an
experiment result or a decision, follows in a later comment; otherwise the response gets one answer. No answer states
the obvious: a thank-you without content is not posted, and neither is what a cross-reference already shows in the
issue, such as a pull request that says "Resolves #N" or a comment elsewhere that GitHub links into the issue.

Each answer and acknowledgment follows the rules of this section: it is published only after the author has approved its
final text, and it ends with the AI-assistance disclosure in the form that the already published texts use. Each is
self-contained for maintainers who do not know this repository, so it does not point at this repository's internal
documents, such as its records, ADRs or planning files. Every statement in an upstream text, whether an issue, a pull
request, a comment or a forum post, is verified against the facts (the code, the records, the linked pull request) before
it is posted. An answer on the forum is also posted as the Discourse paragraph above prescribes. The record logs the
response and each answer with their dates and links, as UP-0003 does. The case in point is AxonIQ/axoniq-framework#811
(UP-0003): a maintainer's reply of 2026-11-23 asked the author to try a suggestion and invited a pull request; the record
was updated on 2026-11-24, but the issue stayed unanswered until 2026-11-28, when the experiment the reply waited for was
done.

Amendment of 2026-12-06 (author decision): before any issue, discussion, forum post, comment or pull request goes to an
upstream project, that project's issues, pull requests (open, draft, merged and closed), discussions and forum are
searched for an existing report of the same problem, and before a pull request also for open and draft pull requests
that touch the same code. The search is recorded in the section Prior reports of the record, with where and with which
queries it ran, on which day and what it found, and `checkUpstreamRecords` requires that section in every record whose
status is not `open`. When a report exists, the record links it and the author adds to it, with a comment on the issue
or a comment that joins an existing draft pull request, instead of opening a duplicate issue or a competing pull
request; such a link counts for `reported`, as the Lifecycle bullet says.

The rest of the checklist holds for every upstream text. Each draft is self-contained for maintainers who do not know this
repository, an independent fresh agent reviews every draft before the author sees it, every post ends with the
AI-assistance footer in the form that the already published texts use, and replies to maintainers go into the issue, pull
request or topic itself, as the amendment of 2026-11-28 says.

The case in point is AxonIQ/AxonFramework#4995, a maintainer's draft that fixes the same `NullPointerException` and
surfaced only during the review of the pull request for AxonIQ/AxonFramework#5328 (UP-0004); until this amendment only a
pull request had a search rule. The 18 records that had left `open` on 2026-12-06 got the section that day, stating the
search where the record, its history or its upstream thread shows one and saying plainly otherwise.

Second amendment of 2026-12-06 (author decision): before a pull request goes to an upstream repository that runs
CodeRabbit (its recent pull requests carry CodeRabbit reviews, or it has a CodeRabbit configuration file), a local
CodeRabbit CLI review of the patch runs inside the upstream clone, so that the upstream `.coderabbit.yaml` applies, against
the merge base with the upstream default branch. It comes in addition to the independent fresh-agent review and never
instead of it. It runs once the review rounds of step 5 have closed and the branch is synced, before the final review of
step 6, which then also covers the fixes. Every finding is fixed (folded into the commit that introduced the code, with a
test for a defect, as step 5 says) or answered with a reason (for local CodeRabbit findings the second amendment of
2026-12-10 below narrows this), and the review runs again after the fixes until no finding is left unresolved. Each run is recorded in the record section `Local CodeRabbit review` of `docs/templates/upstream-record.md`,
and the author confirms that the section is present when approving the final diff and text in step 7.

The CLI alone is used, without the Claude Code plugin and without an automatic fix loop, because each finding is triaged and its
resolution recorded. The CLI is pinned, with checksums, in the opt-in mise environment `upstream` (`mise.upstream.toml`,
selected with `MISE_ENV=upstream`), which CI and other contributors never select, and its login stays in the home
directory, never in the repository (`docs/tooling.md`, "Upstream pull request review"). Issue drafts stay with the
fresh-agent review, and CodeRabbit on this repository's own pull requests is a separate decision.
The pin fixes what is installed and not what runs, because the CLI replaces itself during a run; the
amendment of 2026-12-08 below adds the version check.

The free-only gate passed on 2026-12-06, so the review costs nothing beyond the maintainer's time:

- The Free plan does not expire. A new organisation gets a 14-day Advanced trial and then reverts to Free. The Free CLI
  allows 3 reviews per hour and 150 files per review, with login through the browser (`coderabbit auth login`) or
  `--api-key` (https://docs.coderabbit.ai/management/plans.md).
- A Free CLI review is basic static analysis unless CodeRabbit is installed on the target public repository, and then the
  CLI uses the OSS behaviour. The CLI documentation says: "If the repository matches an installed public repo but you do not
  have access to the owning org, the review uses OSS behavior." and "If the repository cannot be matched to an installed
  accessible repo, the CLI falls back to limited/free review behavior until CodeRabbit is installed for that repo or org."
  (https://docs.coderabbit.ai/cli/index.md). AxonFramework/AxonFramework has the CodeRabbit bot on every pull request,
  without a `.coderabbit.yaml`.
- A local review reads `.coderabbit.yaml` (also `.yml`, `coderabbit.yaml` and `.coderabbit.config.ts`) from the working
  tree, the review directory before the repository root, and `--config` adds files
  (https://docs.coderabbit.ai/cli/reference.md), so a review inside the upstream clone honours the upstream configuration.
  Whether organisation settings from the CodeRabbit dashboard apply to an outside contributor is unconfirmed.
- Only the diff of the selected comparison is sent, and code is not used for training
  (https://docs.coderabbit.ai/ide/privacy, https://www.coderabbit.ai/legal/msa).

The case in point is the CodeRabbit review of AxonIQ/AxonFramework#5374 (UP-0004, quick task 261204-t8e), which found
problems that the fresh-agent review rounds had missed.

Amendment of 2026-12-08 (author decision): the upstream work of 2026-12-04 to 2026-12-08 showed gaps in the rules above.
The rules below apply to every upstream text and pull request, each with the reason that prompted it.

- **Issue texts.** An issue opens with where a user hits the problem, through which public API or command and in which
  setup, in a few sentences. Analysis, code reads, permalinks and long evidence follow in a `<details>` block or are
  left out (the amendment of 2026-12-11 below keeps them in the record). The scenario is verified end to end through the public API in the default configuration, and the entry point
  that a user takes is checked in the code, not assumed. This extends the checklist of the amendment of 2026-12-06 and
  the verification rule of the amendment of 2026-11-28. Why: on AxonIQ/AxonFramework#5379 (UP-0026) the maintainer asked
  for an example of where an application hits the problem instead of a unit-level reproduction, and for a shorter text;
  the end-to-end check then showed the scenario to be narrower than the first text said, and the body became a short
  scenario with the analysis folded below it. On open-gsd/gsd-core#7040 (UP-0025) no GSD workflow passes `--auto` to
  `generate-claude-md`, because the only workflow call omits it, so only a direct call with `--auto` reaches the code that
  the issue describes.
- **Search right before each text.** The search of the amendment of 2026-12-06 runs again right before each text goes to
  the author for approval, for every issue, comment and pull request, with competing open and draft pull requests
  included, even when an earlier search for the same record exists. Why: AxonIQ/AxonFramework#5380, a pull request of
  another contributor for the same fix as AxonIQ/AxonFramework#5379 (UP-0026), was opened on 2026-12-06, after that
  issue was posted, and the texts of 2026-12-07 had to take it into account. UP-0023 and UP-0028 repeated their searches
  of 2026-12-08 right before their texts went to the author.
- **Answer to an approach suggestion.** When a maintainer suggests how to build a fix, the answer is the prepared pull
  request, opened through the steps of the amendment of 2026-11-27, and not a comment that accepts, promises or designs
  ahead of it. For this case it replaces the short acknowledgment that the amendment of 2026-11-28 allows. Why: on
  AxonIQ/AxonFramework#5328 (UP-0004) a comment proposed a narrower design in prose and promised a new pull request if the
  maintainer agreed; the maintainer's reply of 2026-12-07 first said that the author could try it and then, after a
  closer look, leaned towards a different design.
- **Scope of a fix.** A fix pull request changes no existing behaviour unless the maintainers ask for it. Additive,
  contained options are preferred, and a concern stays in the module it belongs to: a Kotlin concern in the Kotlin
  extension, and no broad change of a class hierarchy in core. Why: on AxonIQ/AxonFramework#5328 (UP-0004) the
  maintainer judged on 2026-12-07 that the draft AxonIQ/AxonFramework#5374 brought too many breaking behaviour changes
  for users of `AnnotationBasedTagResolver`, and leaned towards a Kotlin-specific `TagResolver` in the Kotlin module.
- **Shared code first.** Before a fix is designed, the shared code that its output passes through is read and probed, so
  that a defect there shows before the design and not in a review round. Why: the shared Markdown write changed the
  fenced blocks that the fix for UP-0023 keeps whole, and review round 1 found it only after the design; it is reported
  separately as UP-0028 (open-gsd/gsd-core#7119).
- **Stop and ask about scope.** When independent review rounds of a fix keep finding new layers of the same root
  problem, the rounds stop, and the maintainers are asked in the issue which scope they want before the pull request is
  opened. Why: on open-gsd/gsd-core#7038 (UP-0023) three review rounds of the prepared fix each found a new input on
  which its block reader and CommonMark disagree; the fix was paused on 2026-12-08 and the scope question was posted as a
  comment on the issue.
- **Re-requested review.** The publication plan of a response to a CHANGES_REQUESTED review lists the re-request of that
  review after the push, the body edit and the reply, because the re-request is a separate action from the reply. Why:
  on open-gsd/gsd-core#7075 (UP-0024) the reply to the CHANGES_REQUESTED review of 2026-12-07 was posted at 05:50Z and
  the review was requested again separately at 06:02Z.
- **CodeRabbit version.** The CodeRabbit CLI replaces itself in place during a run, so the pin in `mise.upstream.toml`
  fixes the install and not the version that runs. Before each local review, `coderabbit --version` is compared with the
  pin; on a mismatch the review waits until the pin is restored as `docs/tooling.md`, "Upstream pull request review",
  describes; the record logs the version printed right before each run; and `coderabbit update` is never run. Why: UP-0025
  found that `coderabbit --version` printed 0.9.8 under the 0.9.7 pin on 2026-12-07, and UP-0024 had recorded 0.9.7 for
  all seven of its runs, although the 0.9.8 binary was put in place at 15:46Z on 2026-12-06, as its run 1 ended, so its
  runs 2 to 7 ran 0.9.8 (corrected on 2026-12-08).

Amendment of 2026-12-10 (author decision): every upstream text (issue, comment, forum post and pull request text) and
every upstream patch also gets a second opinion from Codex, a model of another family. It runs as `docs/tooling.md`,
section "Reviews", describes: `codex exec` in a read-only sandbox, with a request that says to verify every claim and to
write in English. It comes in addition to the independent fresh-agent review and never instead of it, and for a pull
request also in addition to the local CodeRabbit review. It runs once the fresh-agent rounds have closed and before the
text goes to the author. For a pull request it runs together with the local CodeRabbit review, before the final review of
step 6, which then also covers the fixes. Every finding is fixed or answered with a reason. The author approved on
2026-12-10 that drafts and patches go to OpenAI through the Codex CLI. Why: GSD's cross-AI review covers phase plans
only, and the texts that leave this repository deserve the same check by a model of another family.

Second amendment of 2026-12-10 (author decisions of 2026-12-08 and 2026-12-09, recorded by quick task 261210-jq8): two
rules of the earlier amendments are tightened, each with the reason that prompted it.

- **Inspection profile.** The `qodana.recommended` profile disables its inspections for test sources, so a gate on it
  says nothing about test code: a planted unused function in a test was not reported during the work on
  AxonIQ/AxonFramework#5328 on 2026-12-08, and the author chose parity with the IDE. Step 4 therefore uses the profile
  that the upstream project commits for IntelliJ IDEA, and a planted probe must be reported before a result counts. Test
  fixtures that only reflection reads are accepted only by the author's decision.
- **Local CodeRabbit findings.** Every finding of a local run is treated as a comment that CodeRabbit posts publicly.
  No finding is declined on the agent's own judgment ("by design", "out of scope", "per maintainer guidance" or an
  earlier decision). Each finding is fixed, or shown to the author with its trade-off before publication, and the author
  decides. Code that stays gets its answer in the pull request body or in a prepared reply. Before a finding is called
  out of scope, the code is checked for what it does with that input, because silent wrong output is a defect. A triage
  entry such as "answered" or "by design" is never a disposition by itself. Why: a finding declined locally was posted by
  the bot on AxonIQ/AxonFramework#5387 for UP-0004 on 2026-12-08, and again on AxonIQ/AxonFramework#5338 for UP-0001 on
  2026-12-09, with a second face of it on the rollback side.

Amendment of 2026-12-11 (author decisions of 2026-12-11, recorded by quick task 261211-q1r): the upstream work of
2026-12-08 to 2026-12-11 showed gaps in the rules above. The rules below apply to every upstream fix and issue text, each
with the reason that prompted it.

- **Contract of a fix.** Every record of an upstream fix that this repository prepares has a section Contract
  (`docs/templates/upstream-record.md`) from the first draft of the fix on. It states what the fix does differently from
  core, meaning the upstream code that the fix builds on or replaces, the boundary rule that everything else behaves as
  core, and every rejection that the fix adds where core would give a silent wrong result. `checkUpstreamRecords` does
  not check the section; the author confirms it when approving the final diff and text, as for the section Local
  CodeRabbit review. The records of the other fix pull requests of this repository that were open on 2026-12-11
  (UP-0001, UP-0020, UP-0022 and UP-0025) get the section, confirmed by the author, before the next review finding on
  their pull request is triaged or the next text about it goes to the author; UP-0004 got it on 2026-12-11. Why: the
  resolver of UP-0004 drifted. The author narrowed its contract on 2026-12-08; on 2026-12-10 the merit review of
  AxonIQ/AxonFramework#5387 triaged F-05 as "keep the rejection, it is the contract", yet the recommended bundle carried
  its option b (support companion object members) without saying that it widened the contract, and the author accepted
  the bundle; on 2026-12-11 a local CodeRabbit question about payloads that are themselves value classes (run 18)
  reopened the stream of Kotlin edge cases. The skill already said to prefer parity and documented limitations, but
  nothing forced its use.
- **Triage against the contract.** Every review finding on an upstream fix (the fresh-agent rounds, Codex, local
  CodeRabbit and the public reviews) is triaged against the contract first, in a findings table with the column
  `Inside contract?`. Whether a finding is inside is decided by what the code does with that input, as the second
  amendment of 2026-12-10 requires before anything is called out of scope: an input on the own code path of the fix is
  inside, and a silent wrong result there is a defect; an input that behaves as core is outside, and it is answered by
  documentation under the boundary rule, never by code. A local CodeRabbit finding outside the boundary still goes to
  the author with that answer. Why: run 18 of 2026-12-11 on AxonIQ/AxonFramework#5387 (UP-0004) was answered by closing
  the contract, not by new behaviour.
- **Widening the contract.** Widening the contract is a separate author decision: the approval message lists such an
  item on its own, marked `widens the contract`, and never puts it in a recommended bundle. Why: option b of F-05 in the
  merit review of AxonIQ/AxonFramework#5387 on 2026-12-10 widened the contract inside a recommended bundle.
- **Behaves as core.** The boundary rule means that the fix promises nothing beyond core, not that it copies every
  behaviour of core. Where the fix has its own code path, a behaviour of core is first checked for intent: its
  documentation, its tests and whether its result makes sense. Intended behaviour is matched; incidental behaviour is
  neither copied nor counted as a missing parity. Such a questionable behaviour of core is raised with the maintainers
  as a question, once the author has approved it, instead of being copied silently, since they may not know about it.
  Why: the boundary of AxonIQ/AxonFramework#5387 first said that other cases behave as core, also in what core rejects,
  which review round 2 of 2026-12-11 showed false; the boxed getter that core tags twice was documented instead of
  copied; static members, which core reads without a test that covers them, went to the maintainer as comment 7609591810.
- **Plain issue texts.** An issue reads as a user who hit the problem would write it: the command or API, what
  happened, what was expected, the steps and the output, and at most one pointer to the likely place. The analysis, code
  reads, further permalinks and long evidence stay in the record. This replaces the `<details>` block that the Issue
  texts bullet of the amendment of 2026-12-08 allowed; its end-to-end check of the scenario stays. Why: UP-0031
  (open-gsd/gsd-core#7162) on 2026-12-11.
- **Review brief for an issue draft.** The brief of the fresh agent and of Codex for an upstream issue draft asks them
  to check the facts, to cut what such a user would not write, and to add only what makes the meaning fuller or clearer
  for the reader, never analysis or evidence chains, which stay in the record; review findings correct facts and do not
  grow the text (replaced by the amendment of 2026-12-12 below). Why: on 2026-12-11 the issue draft of UP-0031 grew into
  a source analysis through two review rounds whose brief asked for evidence, and the author asked for a plain problem
  description.

Amendment of 2026-12-12 (author decision of 2026-12-12, recorded by quick task 261212-e7v): one rule judges every review
finding on a text that people read, an upstream issue draft included. A finding counts when the change makes the meaning
fuller or clearer for the reader, with no length norm in either direction. This replaces the clause "review findings
correct facts and do not grow the text" of the bullet Review brief for an issue draft of the amendment of 2026-12-11,
and the brief wording "never to add evidence" of the same bullet. The brief now asks the reviewers to check the facts, to
cut what such a user would not write, and to add only what makes the meaning fuller or clearer for the reader, never
analysis or evidence chains. The analysis, the evidence chains and the history of the work stay in the record, as the
bullet Plain issue texts says. Why: the earlier clause targeted reviews whose brief asked for evidence and grew a report
into an analysis (UP-0031 on 2026-12-11). The meaning criterion covers that case, because an evidence chain does not make
the meaning clearer for a user who hit the problem. It also keeps an addition that a reader needs, such as the scope of a
problem (UP-0032 on 2026-12-11, whose forum topic named every gray zone so that the maintainers saw the full scope). The
project skill `writing-for-readers` states the same criterion for every text a person reads. No other rule of this ADR
changes.

Second amendment of 2026-12-12 (author decision of 2026-12-12, recorded by quick task 261212-vcw): no check, review or
gate lets a model decide whether a text is clear. The reader-role reviews by Claude (the fresh agent) and Codex, that is
the reader pass of the project skill `writing-for-readers`, give findings only, never a verdict, on every text they cover
(upstream issue, comment, forum post and pull request drafts, decision documents, ADR sections for readers and
documentation pages). The clarity of a text is confirmed by the author alone, when the author reads it; for an upstream
text that is the reading before the approval under Publication, unchanged. The author's agent still judges each finding
by the meaning criterion of the amendment above. Why: a gate in which model readers and judges decided whether a text
tells its story was calibrated on four texts. Two the author holds as good: the README lead and forum topic 6865
(UP-0032). Two are bad: the first-posted body of AxonIQ/AxonFramework#5379 (UP-0026) and the long draft of
open-gsd/gsd-core#7162 (UP-0031). In both calibration rounds the readers counted one to six lost-thread quotes per
invocation on the good texts and none on the bad ones, so the gate failed all four. Its opening judge, the one condition
that told a bad text apart, failed only the #5379 body and passed the #7162 draft, which is too little to rely on. The
same decision removed the ADR reader test of DOC-03 (`scripts/adr/reader-test.sh` and its shell test), whose readers and
judges also decided clarity. `scripts/adr/shape-check.sh` stays, because it checks by fixed rules and no model judges
anything there. No other rule of this ADR changes.

### Consequences

- Good, because a workaround without a record, or an open record without a workaround, fails the build.
- Good, because a Renovate or hand-made version bump shows which workarounds to re-test, with their removal criteria, in the
  pull request.
- Good, because the same data feeds the documentation site, and publication has one visible gate.
- Bad, because the advisory matches version keys, so a record about a product without a pinned key (colima, GSD) never matches,
  and the record says so itself.
- Good, because `scripts/doctor.sh` lists every fixed-upstream record whose markers remain, with its removal criteria,
  whatever its product, which covers the records the advisory cannot match.
- Bad, because markers are text conventions: a workaround that is not marked is invisible to the check. Reviewing new
  workarounds for a marker is a review duty.
- Bad, because publication needs the author, so a defect can wait unreported.

### Confirmation

- `checkUpstreamRecords` runs in `check`, with TestKit tests in `build-logic`; it fails on a missing record, a missing or
  surplus marker, a malformed marker, a `reported` record without link and date and a record whose status is not `open`
  without a non-empty Prior reports section.
- `scripts/upstream/test-changed-dependencies.sh` runs with the other shell tests in CI, and the `Upstream records advisory`
  job runs the script on every pull request.
- Each published record carries the issue link, the date and the Prior reports section, which the check requires.

## Pros and Cons of the Options

### Records and two-way markers

- Good, because consistency in both directions is machine-checked.
- Bad, because every workaround costs a record and a marker.

### A targeted CI check with job summary and annotation

- Good, because it needs read-only permission, posts nothing and shows only the records that the change touches.
- Bad, because it is visible only to someone who opens the job or the pull request checks.

### A pull request comment

- Good, because it sits in the conversation of the pull request.
- Bad, because it needs write permission on pull requests, which the workflows avoid, and a comment from a job is one more
  thing to maintain.

### A static note in the Renovate pull request body

- Good, because it needs no job.
- Bad, because it is not tied to what the change touches, so it cannot name the records that the update affects.

## More Information

- Decisions: D-32, D-33 and D-45 (clarifying UPS-02), and UPS-01 to UPS-04.
- The templates are `docs/templates/upstream-record.md` and `docs/templates/upstream-issue.md`.
- Revisit the advisory when records matching a product without a pinned key become common (then a key for it is needed), and
  the publication gate when a second maintainer joins.
- The amendment of 2026-11-27 (author decision, recorded by quick task 261127-iih) added the pull request steps under
  Publication. UP-0004 records the overlap with AxonIQ/AxonFramework#4995 that the search rule of the amendment of
  2026-12-06, to which step 2 now refers, guards against.
- The amendment of 2026-11-28 (author decision, recorded by quick task 261128-cl6 and refined the same day by quick task
  261128-dm9) added under Publication when a maintainer response on an issue, pull request or forum topic is answered
  there, when a short acknowledgment comes first, that no answer states the obvious, and that every statement in an
  upstream text is verified against the facts before it is posted. UP-0003 logs the reply on
  AxonIQ/axoniq-framework#811 that prompted it.
- The amendment of 2026-12-01 (author decision, recorded by debug session ci-tool-download-checksum) made the advisory
  report a changed top-level `min_version` of `mise.toml` as the key `mise`. Before it, the advisory compared only the
  `[tools]` table of `mise.toml`, so a pull request that bumps mise changed no key and a record about mise itself, such
  as UP-0019, never showed.
- The amendment of 2026-12-06 (author decision, recorded by quick task 261206-d7h) made the search for an existing report
  the rule before every upstream publication, recorded in the Prior reports section that `checkUpstreamRecords` requires
  past `open`, folded step 2 into it, wrote down the rest of the publication checklist, and backfilled the 18 records
  past `open`. UP-0004 records the overlap that prompted it.
- The second amendment of 2026-12-06 (author decision, recorded by quick task 261206-qr3) added the local CodeRabbit
  review under Publication, its record section `Local CodeRabbit review` and its tooling in `docs/tooling.md`.
- The amendment of 2026-12-08 (author decision, recorded by quick task 261208-br8) added under Publication the rules for
  issue texts, the search right before each text, the answer to an approach suggestion, the scope of a fix, the check of
  shared code first, the stop to ask about scope, the re-requested review and the CodeRabbit version check, with a
  pointer from steps 2, 5 and 7 and from the second amendment of 2026-12-06. UP-0024 got a dated correction of its CLI
  versions. `docs/tooling.md` got the version check, the restore and the section `Upstream test suites`, and the two
  upstream templates were aligned with the new rules.
- The amendment of 2026-12-10 (author decision, recorded by quick task 261210-fuf) added the Codex second opinion on
  upstream texts and patches, in addition to the fresh-agent review. `docs/tooling.md` got the section "Reviews" with the
  command, and both upstream templates repeat the rule.
- Second amendment of 2026-12-10 (author decisions of 2026-12-08 and 2026-12-09, recorded by quick task 261210-jq8)
  changed step 4 to the committed IDE profile with a planted probe and made every local CodeRabbit finding a fix or a
  decision of the author. `docs/tooling.md` and the record template repeat the CodeRabbit rule.
- The amendment of 2026-12-11 (author decisions of 2026-12-11, recorded by quick task 261211-q1r) added under
  Publication the contract of an upstream fix, with its record section Contract in `docs/templates/upstream-record.md`,
  the triage of every review finding against it, the widening as a separate author decision, the meaning of "behaves as
  core", plain issue texts and the review brief for an issue draft. UP-0004 got its section that day, and
  `docs/tooling.md` "Reviews", both upstream templates and the skill `upstream-contribution` follow these rules.
- The amendment of 2026-12-12 (author decision, recorded by quick task 261212-e7v) replaced the clause on review findings
  of the amendment of 2026-12-11 with the meaning criterion. `docs/tooling.md` "Reviews" and the skill
  `upstream-contribution` follow it, and the project skill `writing-for-readers` holds the reader pass.
- The second amendment of 2026-12-12 (author decision, recorded by quick task 261212-vcw) made every reader-role review
  a source of findings only and left the confirmation of clarity to the author. `docs/tooling.md` "Reviews" and the
  skills `writing-for-readers` and `upstream-contribution` follow it.
- The project skill `upstream-contribution` (`.claude/skills/upstream-contribution/SKILL.md`) holds the working details
  that this ADR does not.

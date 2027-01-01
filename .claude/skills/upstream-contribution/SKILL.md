---
name: upstream-contribution
description: Working details for every text or patch that leaves this repository for an upstream project, on top of ADR-0030. Use it when drafting, reviewing or publishing an upstream issue, comment, forum post or pull request, when answering a maintainer, when planning, sizing or verifying an upstream fix, when triaging local CodeRabbit findings, or when reporting upstream status.
---

# Upstream contribution

Every text or patch that leaves this repository for an upstream project follows this skill, on top of the rules of
ADR-0030. Follow it from the first draft to the status report after publication. The reason after each rule names the
record or the issue that prompted it.

## Start here

- Draft and check every text with the `writing-for-readers` skill first: the pattern of a text for people, the check
  before a draft is shown and the reader pass of the reviews. This skill adds the upstream rules on top of it.
- ADR-0030 (`docs/adr/0030-upstream-publication-after-reviews-and-approval.md`) holds the decisions and their reasons:
  the approval gate, the search that comes first, the texts that maintainers read, the reviews, pull requests and the
  contract of a fix. This skill holds the steps that carry them out and restates none of the decisions. ADR-0044 holds
  the rules for every text people read: findings judged by their meaning, and clarity confirmed by the author alone.
  ADR-0013 holds the upstream records and their workaround markers.
- A step of this skill gives way to a rule of the target on the terms of ADR-0030 (part Pull requests).
- The `independent-reviews` skill holds the steps of the fresh-agent and Codex reviews, and the section Local CodeRabbit
  review of this skill holds the CodeRabbit run. The shapes are `docs/templates/upstream-record.md` and
  `docs/templates/upstream-issue.md`.
- This skill holds the working details that those documents do not. It never repeats them.

## Before drafting

- Search the upstream project for an existing report of the same problem before any issue, discussion, forum post,
  comment or pull request is drafted, as ADR-0030 decides (part Search first). Search its issues, its pull requests in
  every state (open, draft, merged and closed), its discussions and its forum. Before a pull request, also search the
  open and draft pull requests that touch the same code.
- Repeat the search right before each text goes to the author for approval, for every issue, comment and pull request,
  competing open and draft pull requests included, even when an earlier search for the same record exists.
- Record each search in the section Prior reports of the record, as ADR-0013 says (Lifecycle).
- Open every hit that names the same class or the same error, and read its comments too, before you call it unrelated. A
  title does not show what the comments hold. Reason: UP-0044, where AxonIQ/AxonFramework#4575 and #3771 stood in the
  results, were judged by their titles and were read only after the issues had been published.
- When a report exists, join it. The record links it, and the author adds a comment on the issue, or a comment that
  joins the existing draft pull request, instead of opening a duplicate issue or a competing pull request.
- A series of GitHub searches is paced below the limits of the GitHub search API, which allows 30 requests a minute for
  issues and pull requests and 10 requests a minute for code, so that no result is lost. Reason: plan 02-16, where the
  limit ran out once.
- When a defect might be intentional and nothing proves either way, the issue goes first, framed as a question with the
  verified inconsistencies. The fix pull request waits for the maintainers' answer, and the record's pull request plan
  opens with that gate. Reason: UP-0018 on 2026-11-29.
- Load the skill of the project, `contribute-to-<project>`, when there is one, for a lone issue or comment too. It says
  what the project expects.
- CLA or DCO: find out whether the project requires a Contributor License Agreement (CLA) or a DCO sign-off and include
  that step in the plan of every pull request. The skill of the project holds the answer.
- Settle the place of every change before its first line is written, be it code, a test or a text. Answer question 5 of
  ADR-0029 (Confirmation) for it, start from what the skill of the project says about places, and keep the answer for
  the approval message. For the documentation, read the navigation or the table of contents and the whole page around
  the place. Reason: in AxonIQ/AxonFramework#5338 (UP-0001) the section "Observing appends" stood on the page about
  infrastructure until the author asked in December 2026 whether that was its place, and it moved to the monitoring
  pages. The tests of detekt/detekt#9993 (UP-0035) moved to another module after the same question.

## Writing the text

- Write everything that people of the project read as one of them would: a pull request description, a comment, an
  answer to a review, and in a patch the comments and the API documentation in the code, the names of tests, the commit
  messages and the pages of the documentation. Start the draft from the section "How people write there" of the skill of
  the project, and from the template of the target when there is one, on the terms of ADR-0030 (part Pull requests).
  What a text says about verification follows them too. The rest of the log of our checks, its commands and its tables
  of manual runs, stays in the record (`writing-for-readers`, point 4 of the pattern). Before the author sees the text
  or the patch, compare it with the examples that the section links: how it opens, how it tells the problem, its form,
  its voice and what it leaves out. Rewrite what people there would not write. Reason: on 2026-12-27 the texts prepared
  for detekt/detekt#9993 read unlike what people write there. The description had headings, a table of manual runs and
  caveats. The reply held a list, repeated an earlier comment and explained to the reviewer what the reviewer had
  written. In the patch the KDoc of a private function repeated the name of the function, an example of the guide was
  laid out unlike the others, and the commit message had three explaining paragraphs.
- An issue text is a plain user report, as ADR-0030 decides (part Texts for maintainers, bullet Plain issue texts).
  Verify its scenario end to end through the public API in the default configuration, and check in the code the entry
  point that a user takes, instead of assuming it. Reason: on AxonIQ/AxonFramework#5379 (UP-0026) the end-to-end check
  showed the scenario to be narrower than the first text said, and on open-gsd/gsd-core#7040 (UP-0025) no GSD workflow
  passes `--auto` to `generate-claude-md`, because the only workflow call omits it, so only a direct call with `--auto`
  reaches the code that the issue describes.
- An issue opens with an introduction: what came before, if anything, such as an earlier issue or a remark in a review,
  then why it comes up now, and the problem in a sentence or two. The sections of the template then show the problem.
  For the pattern and the checks of `writing-for-readers` the introduction counts as the first paragraph, and each part
  of it is needed. Reason: AxonIQ/AxonFramework#5446, whose draft was correct after its reviews on 2026-12-30, but
  opened with the versions.
- An issue with several cases names all of them together in the steps, in the order in which they happen in the life of
  an application, and keeps that order in every section. Each case is one that an application really has: an account
  opened twice, and not an event published by hand to an account that already has events. Reason: the draft of
  AxonIQ/AxonFramework#5446 announced one case and brought the second one, with `EventGateway.publish`, only in its last
  paragraphs.
- A defect is reported in any case. Whether the issue also offers a pull request with the fix is a separate question:
  offer one when the defect is critical for this repository or interesting to it, and otherwise ask the author, because
  only the author can judge that. Reason: author decision of 2026-12-30.
- A forum topic says why the answer is needed, gives the problem underneath in one paragraph, groups the cases by
  meaning with the mechanism first and then the effect, and ends with one clear question. Reason: forum topic 6865 of
  UP-0032 on 2026-12-11, a text the author holds as good.
- The fact pass and the reader pass of the fresh agent and Codex follow the `independent-reviews` skill, which also
  holds the brief of the fact pass on an upstream issue draft, and ADR-0044, which says how their findings are judged
  and who confirms that a text is clear.
- Self-containment, verification and the AI-assistance disclosure are parts of the approval gate of ADR-0030. The
  disclosure is the footer `_Prepared with an AI coding agent; I reviewed and approved the text before posting._`, the
  only AI line. It is shown in the draft that the author approves. No "Generated with Claude Code" line goes upstream.
  Reason: it was removed from AxonIQ/AxonFramework#5338 and #5359 on 2026-12-01 as repetition. Pull requests of this
  repository keep that line.
- A comment that asks a maintainer to decide starts with an intentional `@login` mention of that maintainer, raised at
  draft stage. Reason: a mention added by a later edit does not notify. Annotation names such as `@EventTag` stay in
  code spans, so that they never mention a user.
- A comment that gives the cause of an issue opens with what was done and found. It names the exact place where things go
  wrong, says where the present code misses its own intention, why the change helps and what it does not fix. It openly
  corrects an earlier statement of ours. Reason: the comment on AxonIQ/AxonFramework#5461 (UP-0044), whose first drafts
  read like an interim result.

## Replying in a thread

Answer a maintainer response as ADR-0030 decides (part Texts for maintainers, bullets Answers to maintainer responses
and Answer to an approach suggestion). The answer says what was tried or decided and answers every question, request or
pending decision in the response. A reply reads like one of a person who went on thinking:

- **Say what you did since.** When you come back after your answer with something new, do not start with the summary of
  an analysis. Say that you looked further or thought again, and what you found: "I did some more digging on `box-impl`
  and learned two new things"
  ([AxonIQ/AxonFramework#5387](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r5084410954)).
- **Post a later thought as a new reply.** Good ideas often come after the answer is posted. The
  [second reply in a thread of #5338](https://github.com/AxonIQ/AxonFramework/pull/5338#discussion_r5087733955) came 25
  minutes after the first, which stayed as it was. Edit a published reply to correct a wrong statement or to
  credit a person whom it forgot, while nobody has answered it, and never for a new thought.
- **Do not be categorical when you change your opinion.** Write "I gave the extra read too much weight", as that second
  reply does, and not "my earlier answer was wrong".
- **Explain enough to follow without the links.** A link supports what you say and never replaces it. The reply on
  `box-impl` says what this method does, with an example, before it links the design document that lists it.
- **Leave the decision with the other person.** When you propose something, ask. The second reply on #5338 suggests one
  sentence for the Javadoc and ends with "What do you think?" Never press, and never mention that somebody has not
  answered. Offer nothing that nobody needs, and no follow-up work before somebody asks for it.
- **Keep apart who said what.** Name the people who took part, and never let your own conclusion read as theirs. A
  [reply on #5437](https://github.com/AxonIQ/AxonFramework/pull/5437#discussion_r5084534236) says that Mateusz confirmed
  the behaviour on the forum, and draws its own conclusion in the next sentence.

## Size and scope of a fix pull request

One human maintainer reviews the pull request, so the measure is how fast that person understands it. Every line either
explains or verifies promised behaviour.

- A budget of diff lines, tests and body words set before implementing is rough guidance, not a gate. It is never traded
  against a test of a promised outcome, and the author is never asked to choose between a number and coverage.
- Write the section Contract that ADR-0030 requires (part The contract of a fix) from the brief, in the shape of
  `docs/templates/upstream-record.md`, and keep it current with every author decision that changes it. Prefer a
  documented limitation under its boundary rule over support for an exotic case.
- Before the fix's own code path matches a behaviour of core, check that behaviour as ADR-0030 says (part The contract
  of a fix, bullet Behaves as core).
- Ask the author before adding behaviour that the brief did not ask for.
- Passing trials prove the cause, not that a change is ready to be proposed. Compare several changes and propose the
  smallest one that uses what the framework offers for this purpose. When a change needs tricks or a growing list of
  exceptions, it is not finished: look further, or give the cause alone. Reason: UP-0044, where the first change passed
  every trial but looked like a trick.
- Collapse characterisation tests into compact table-driven ones.
- The body starts from the form that people use there, as the first point of "Writing the text" says. Within that form
  its first paragraph says what a user of the project gains. Where the form leaves it open, the detail tree of
  `writing-for-readers` says how deep the body goes and when it gets sections. Reason: author decision of 2026-12-26.
- The scope of a fix follows ADR-0030 (part The contract of a fix, bullet Scope of a fix).

Reason: the UP-0004 resolver grew to about 1900 lines, 47 tests and a body of 1100 words by 2026-12-08, mostly through
scope added along the way.

## The skill of an upstream project

The skill of a project is named `contribute-to-<project>`, after the project, or after the organisation whose
repositories share their rules and maintainers. Add it with the `add-project-skill` skill. It holds:

- where the rules of the target are, its CLA or DCO included, and that they win on the terms of ADR-0030;
- the official agent guidance of the project, if there is any, reviewed under ADR-0014 before it is used;
- the commands of the checks of the project, each run once before it is written down, the coverage included if the
  project measures it. ADR-0030 (bullet What stays with the CI) decides which checks belong here, and the section names
  the ones that stay with the CI. A long check runs on one JDK or one version, and a check of a special area gets a
  block whose heading names that area. What a command leaves outside the worktree stands beside it;
- the path of the inspection profile that the project commits for IntelliJ IDEA, if there is one;
- how people write there, in a section of that name;
- where code, tests and texts go there, when a review or a rule of the project says something particular about it;
- its reviewers, each by name with the day up to which their reviews were read, also when these prove nothing, and the
  remarks that they repeat, each with a link to a real comment;
- what this project never touches there;
- the note of its last refresh, near the top: the date and the upstream commit it was checked against.

The skill copies no rule of the target, because a copy goes stale.

The section "How people write there" has a group for each kind of text. It is read from recent work of people, not of
bots or of ours, and for the last two groups also from the files near the areas that we touch. A statement that people
there do something rests on a count of their recent texts, and one example shows only a good way to do it. Each group
says what a writer has to imitate and what is left out:

- **The description of a pull request, and a comment or an answer to a review:** how the text opens, how it tells the
  problem and the cause, how much code and evidence stands in it, when a list or a heading appears, the voice, and how
  tests, limits, open points and disagreement are said.
- **What a patch writes into the files:** when people comment at all and what a comment says, what the documentation of
  a class holds and what private members get, how a test is named, how a commit message looks, and whether the merge
  replaces it.
- **A text of the documentation:** how a page and a section open, how examples, notes, tables and versions appear, which
  parts there are and what each is for, when a text extends a section and when it gets a page, and what has to change
  together with it.

Where a rule file of the target already decides something, the section names the file and says only what practice adds.
Each statement links an example that is worth following, a file by a permalink with its commit. When the authors differ,
the section says whom to follow and why. Where a project has no human style to imitate, the section says so and what a
text follows instead, and that then holds wherever this skill asks how people there write. What the reading did not
settle stands there as open. The section describes how the project writes and sets no length (ADR-0044), and it names
the day of the reading.

## When the project gives no clear answer

ADR-0030 decides that a gap is always reported to the author (part Pull requests). When the skill of the project has no
exact answer for a text, a comment in the code, the place of a page or a step of the process, take these steps:

1. Read the rule files of the target and look for precedents in the project. When they answer clearly, follow them, go
   on, and report the gap in the approval message: what the skill does not say, and which rule or precedent you
   followed.
2. When they give no clear answer or contradict each other, stop before the text or the patch goes on. Tell the author
   what the situation is, what you looked at and found, and one recommendation. Until the decision, go on only with what
   does not depend on it.
3. Write the outcome, in either case, into the skill of the project, so that nobody asks the same question twice.

A subagent cannot ask the author. It names every gap in its result, with the rule or the precedent that it followed, and
leaves a gap without a clear answer open. The orchestrating session takes both kinds to the author.

## Pull request steps

A pull request passes the approval gate of ADR-0030 (part Pull requests) and goes through these steps in order.

1. **The skill of the project.** Load `contribute-to-<project>`, as ADR-0030 decides (part Pull requests). When there
   is none, stop and create it (section "The skill of an upstream project") before any code. When there is one, refresh
   it before the work on a new pull request starts, from the point that the note of its last refresh names:
   - In a clone outside this repository, fetch the default branch of the upstream. Then read what changed in the rules
     of the target since that commit, with
     `git log -p <commit>..<upstream remote>/<default branch> -- <the rule files that the skill names>`, and the reviews
     of the maintainers since that refresh. For a reviewer whom the skill names, start from the day beside the name.
   - Read what people merged since the day that the section "How people write there" names: the descriptions, the
     conversations, and what they wrote into the code, the commit messages and the documentation.
   - Update the skill to what you read, that section and its day included. Run a command again when the target changed
     it, and add a remark that the maintainers now repeat.
   - Write the new date and the commit that you fetched into the note, and the new day beside each reviewer, also when
     nothing else changed.
2. **Fork.** Work in a fork cloned outside this repository, on a branch freshly based on the upstream default branch.
   Sync the branch with that branch before every verification run. The last sync comes before the final review, because
   a later one makes new commits. GitHub refuses a push that brings in changed workflow files of the upstream while the
   token of `gh` lacks the scope `workflow`. Then ask the author to run `gh auth refresh -h github.com -s workflow`.
   Reason: the merge of `next` for open-gsd/gsd-core#7675 on 2027-01-01.
3. **Search first.** Before any code is written, run the search of "Before drafting", with the open and draft pull
   requests that touch the same code included, and settle the place of each change, as that section says. Then find the
   reviewers of the change: who owns its files (`CODEOWNERS`, when the project has one), and who reviewed the last pull
   requests that changed them. Read the reviews of each one whom the skill of the project does not name yet, write the
   result into the skill, and compare the planned change with what all of them ask for. After that, read and probe the
   shared code that the output of the fix passes through, before the fix is designed, so that a defect there shows
   before the design and not in a review round. Reason: the shared Markdown write changed the fenced blocks that the fix
   for UP-0023 keeps whole, and review round 1 found it only after the design; it is reported separately as UP-0028
   (open-gsd/gsd-core#7119).
4. **Code style.** Run the style checks of the skill of the project on the changed files. Judge only the lines the
   change adds, and never reformat untouched legacy formatting. Then compare what the patch writes into the files with
   the examples, as the first point of "Writing the text" says.
5. **Inspection.** Run Qodana as the section "Inspection of a patch" says. Test fixtures that only reflection reads are
   accepted only by the author's decision. Reason: ADR-0030 (part Pull requests).
6. **Review rounds.** Each round is the fresh-agent review of the `independent-reviews` skill. Repeat the rounds until
   none finds a major defect, and close them with a control review of the whole branch. While the branch is unpublished,
   fold each fix into the commit that introduced the code, with a test that fails without the fix. When the rounds keep
   finding new layers of the same root problem, stop and ask the maintainers about scope, as ADR-0030 says (part The
   contract of a fix, bullet Stop and ask about scope). Once the rounds have closed and the branch is synced, run the
   local CodeRabbit review (section "Local CodeRabbit review") and the Codex second opinion (the `independent-reviews`
   skill) together, and run CodeRabbit again after the fixes.
7. **Manual review.** Stop here and hand the change to the author, before anything that takes long runs again. Open the
   whole diff in IntelliJ IDEA, with the pull request text and the commit messages beside the files, and say in the
   message what changed, which findings you declined and what is still open. Collect the remarks of the author in the
   working copy. After each one run only the quick checks that it touches, such as the tests of the class, the formatter
   and the line length, and start no review and no full build. Go on only when the author says that the review is
   finished. For a further commit to an open pull request this step comes in the same place.
8. **Final review.** Once the author has finished, and the base and the sync are final, run the sets of the section
   "Checks before every push and every text" on the commit and the text that go out. This time the fact pass also checks
   the code for regressions after the rebase, and the pull request text against the code: every claim, table and
   behaviour list. Collect all findings of the run before you change anything. When they change the commit or the text,
   show the author only that difference, and run the set again after the answer.
9. **Publication.** Push, open the pull request and comment only after the author approved the final diff and text, and
   end the text with the disclosure footer. The publication plan of "Approval and publication" lists the re-request of a
   review.

## Verification

- When a record claims a root cause that can be isolated from the framework, prove the mechanism with a plain
  reproduction outside it and keep it in the record. Reason: UP-0002, whose plain JDK 25 reproduction shows that a stage
  after a composed failure sees a `CompletionException` caused by the original exception, while a direct failed future
  shows the bare one.
- Before the full test suite of an upstream project runs in its clone, align the refs that the suite treats as the base
  with the upstream default branch that the pull request targets, or pin the base the way upstream CI pins it, because
  otherwise a base-relative test fails for a reason that has nothing to do with the change. The skill of the project
  says which refs or variables those are.
- An experiment on the author's shared tooling (a colima VM, for example) runs on a throwaway resource. Register its
  deletion in a `trap` first, pass the throwaway name to every command, start it from no template, and confirm at the
  end that only the author's own resources remain. Reason: plan 02-26.
- Triage every finding on an upstream fix, from any review, against the contract first, as ADR-0030 decides (part The
  contract of a fix, bullet Triage against the contract). Keep the findings in a table with the column
  `Inside contract?`. Before calling a finding outside the contract, check what the code does with that input.
- Set the stopping rule before the review rounds start: the number of rounds or the exit criterion. When it is reached,
  no new round starts, and the author decides which open findings are fixed and which become caveats in the text. A fix
  and a caveat both change what goes out, so its set runs once more, the reviews included, and the author decides on
  what they still find. Reason: the UP-0004 endgame of 2026-12-04.

## Inspection of a patch

Qodana JVM Community inspects only what the patch changes, with the inspection profile that the upstream project commits
for IntelliJ IDEA. The skill of the project names the path of the profile and what the project needs besides. Look there
and into the records before you change anything about a run that fails.

Prepare a copy of the clone. It lies under the home directory, because colima shares only that with the containers:

```bash
IMAGE=$(sed -n 's/^linter: //p' qodana.yaml) # in this repository
cd <clone>
RUN=<directory under the home directory>
GIT_DIR_OF_CLONE=$(git rev-parse --path-format=absolute --git-common-dir)
BASE=$(git merge-base HEAD <upstream remote>/<default branch>)
mkdir -p "$RUN/cache" "$RUN/results"
git worktree add --detach "$RUN/project" HEAD
```

Commit a probe in the copy, an unused private function in a test class that the patch changes. Then run:

```bash
docker run --rm --user "$(id -u):$(id -g)" \
  --volume "$RUN/project:/data/project" --volume "$GIT_DIR_OF_CLONE:$GIT_DIR_OF_CLONE" \
  --volume "$RUN/cache:/data/cache" --volume "$RUN/results:/data/results" \
  "$IMAGE" scan --profile-path "/data/project/<profile>" --diff-start="$BASE" --print-problems \
  --property=idea.headless.enable.statistics=false >"$RUN/qodana.log" 2>&1
```

- The run counts only when it reports the probe. "Nothing to analyse" with exit status 0 is no result.
- Qodana checks out the base in the copy. So before another run check out the commit with the probe again, and never take
  the `HEAD` of the copy for the patch.
- The first run finds the JDK of the project and keeps it in the cache, so keep the cache for the next run.
- Never stop a run on its way, because that breaks the cache and the next import hangs. When it happened, move `263`,
  `config`, `idea` and `.idea` out of `$RUN/cache` and keep `.m2`. `263` is the build of the IDE, so the number changes
  with the image. Reason: UP-0020, 2026-12-24, and the runs for AxonIQ/AxonFramework#5338 on 2026-12-28.

## Local CodeRabbit review

ADR-0030 (part Reviews) decides when the review runs, that the CLI version is checked before each run and that every
finding is treated as public. The maintainer installs the CLI and signs in as `docs/tooling.md`, section "Upstream pull request
review", says. When the CLI is missing or not signed in, stop and ask the author.

Resolve the pinned binary in this repository, then run it in the upstream clone, because the CLI has no option for the
working directory and reads the upstream `.coderabbit.yaml` from the clone:

```bash
CODERABBIT=$(MISE_ENV=upstream mise which coderabbit)
CODERABBIT_CLI_DISABLE_AUTO_UPDATE=true "$CODERABBIT" --version
cd <upstream clone>
git fetch <upstream remote>
MERGE_BASE=$(git merge-base HEAD <upstream remote>/<default branch>)
CODERABBIT_CLI_DISABLE_AUTO_UPDATE=true "$CODERABBIT" review --committed --base-commit "$MERGE_BASE" --plain
```

- Compare the version that the second command prints with the one in `mise.upstream.toml` before each run. On a
  mismatch, the review does not run: `MISE_ENV=upstream mise install --force http:coderabbit` reinstalls the pin from
  the checksum in `mise.upstream.lock`, and the check repeats. Check again after each run, because a release that ignores
  the variable replaces itself during a run, which takes effect on the next one. ADR-0030 (bullet The CodeRabbit CLI and
  its version) owns the rule and its reason, including why every call sets the variable and that the update command is
  never run.
- Sync the branch with the upstream default branch first, and pass no `--config` from this repository, so that the
  upstream configuration applies.
- The command names the comparison point with `--base-commit`, because `--base` saves its branch as the
  `coderabbit.baseBranch` Git preference of the clone.
- Add `--fresh` to review the whole patch instead of continuing from the previous local checkpoint of the clone. The
  `--plain` option makes the output non-interactive, so it can be recorded.
- The Free limit is 3 reviews per hour, which allows a few rounds. When it is reached, the CLI refuses the review with
  "Review limit reached", as it did for the fourth review within an hour on 2026-12-06, and the next review waits for
  the next hour.
- Record each run in the section `Local CodeRabbit review` of the record, in the shape of
  `docs/templates/upstream-record.md`. Read the mode line that the CLI prints and record it; never assume OSS. Reason:
  UP-0024 on 2026-12-06, where a clone whose `origin` was the fork made the CLI name the fork and use the free
  allowance.
- Dispose of every finding as ADR-0030 decides (part Reviews, bullet Local CodeRabbit findings). A fix is folded into
  the commit that introduced the code, with a test for a defect. Code that stays gets its answer in the pull request
  body or in a prepared reply. A triage entry such as "answered" or "by design" is never a disposition by itself.

## Checks before every push and every text

This is the fixed list of ADR-0030 (part The approval gate, bullet Every check first). A push runs the set of every kind
that it changes:

| What changes                                  | Independent reviews                       | Other checks                                    |
| --------------------------------------------- | ----------------------------------------- | ----------------------------------------------- |
| Code or tests, the build and its settings     | Fact pass, Codex, reader pass, CodeRabbit | Section Checks, coverage, inspection, reviewers |
| Documentation                                 | Fact pass, Codex, reader pass, CodeRabbit | Section Checks, reviewers                       |
| A description, a reply or another posted text | Fact pass, Codex, reader pass             | Repeated search, reviewers                      |

- **Fact pass, Codex and reader pass** follow the `independent-reviews` skill. In a patch the reader pass reads the
  texts: the comments, the documentation and the commit messages.
- **CodeRabbit** is the local review, where ADR-0030 asks for it (part Reviews).
- **Section Checks** is the one in the skill of the project. Run every command of each block whose heading fits the
  change, and those commands of other blocks that the fitting one names. When you are not sure that a heading fits, it
  does. Only a block that its heading calls "while you write" is no check.
- **Coverage** runs where the project measures it, with the commands of its skill. Every added line of code that no test
  runs, or only in part, gets a test, or the approval message names it with the reason. The percentage that the project
  asks for is not enough, because it can hide the one line that matters. A covered line is only a line that ran: whether
  a test fails without it is a question of its own.
- **Inspection** is the section "Inspection of a patch", where the project commits a profile for it.
- **Reviewers**, for a pull request: compare the change with what the skill of the project says that they ask for, and
  name each place that differs. After a further commit compare only its lines, and read no review again.
- **Repeated search** is the one of "Before drafting".

For a project that measures with JaCoCo, this script, `uncovered.py`, prints the added lines that no test runs in full
and the changed sources that no report holds. Its arguments are the merge base and the XML reports:

```python
import re, subprocess, sys
import xml.etree.ElementTree as ET

added, reported, seen, covered, file = {}, set(), set(), set(), ""
for line in subprocess.check_output(["git", "diff", "--no-prefix", "-U0", sys.argv[1]], text=True).splitlines():
    if line.startswith("+++ "):
        file = line[4:]
    elif hunk := re.match(r"@@ \S+ \+(\d+)(?:,(\d+))?", line):
        added.setdefault(file, set()).update(range(int(hunk[1]), int(hunk[1]) + int(hunk[2] or 1)))
for report in sys.argv[2:]:
    for package in ET.parse(report).iter("package"):
        for source in package.iter("sourcefile"):
            for path in added:
                if path.endswith(f"/{package.get('name')}/{source.get('name')}"):
                    reported.add(path)
                    for row in source.iter("line"):
                        at = (path, int(row.get("nr")))
                        if at[1] in added[path]:
                            seen.add(at)
                            if row.get("mi") == "0" and row.get("mb") == "0":
                                covered.add(at)
print(len(seen), "added lines measured")
for path in sorted(added.keys() - reported):
    if "/src/main/" in path and path.endswith((".java", ".kt")):
        print(f"{path}: in no report")
for path, number in sorted(seen - covered):
    print(f"{path}:{number}")
```

A source in no report means that the report of its module is missing, or that the file holds nothing to run.

A result holds for one commit or one text. A rebase or a sync makes every commit new, so even a push that does nothing
else runs the set of every kind in the patch. A set has passed when every command has passed and every finding is
answered as ADR-0030 says (part Reviews), without a change of the commit or the text.

Some checks run only after the publication, and the publication plan names them: those that the skill of the project
leaves to the CI, a check that needs the number of the pull request, and a block that its heading puts after a push.
They replace no check of the list. A green CI does not even show that a check ran, because its result can come from a
cache.

When a check or a part of it cannot run or seems unnecessary, ask the author to waive it, in a message of its own before
the approval message. Say what the check would show and why it does not run. A waiver holds for the one commit or text
that it was asked for.

## Approval and publication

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
- The publication plan of a response to a CHANGES_REQUESTED review lists the re-request of that review after the push,
  the body edit and the reply, because the re-request is a separate action from the reply. Reason: on
  open-gsd/gsd-core#7075 (UP-0024) the reply to the CHANGES_REQUESTED review of 2026-12-07 was posted at 05:50Z and the
  review was requested again separately at 06:02Z.
- Before `gh issue create`, `gh issue comment` or `gh pr create`, join every hand-wrapped paragraph and list item into
  one line. Leave code blocks untouched and check that the words are unchanged. Reason: GitHub renders a single newline
  as a line break, and AxonIQ/AxonFramework#5372 had to be edited on 2026-12-04.
- Forum posts are entered as ADR-0030 says (part Texts for maintainers, bullet The Discourse forum).

## After publication

- After a forum post is published, fetch `https://<forum host>/raw/<topic id>/1` and compare it,
  whitespace-insensitively, with the approved draft in the record. When the substance differs, replace the draft of the
  record with the published text; editor normalisations are not substance. Check that the topic URL answers HTTP 200
  without a login. Reason: plans 02-28 and 02-29.
- In an upstream status report, list the author's own open pull requests that are still drafts first. When their work is
  complete, recommend `gh pr ready` unprompted and confirm with the author before running it. Reason: maintainers do not
  review drafts and fork CI does not run, and AxonIQ/AxonFramework#5338 sat in draft for a day.
- When a pull request is open, see who is requested for review (`gh pr view <number> --json reviewRequests`), and look
  again each time you check it. For each one whom the skill of the project does not name, do what step 3 of "Pull
  request steps" says, before the review starts.
- Watch only short expected events: the own pull request's CI and merge, or a bot review right after a push. Stop
  watching a pull request that only awaits maintainers, and check it when the author mentions it or asks for a status.
- The record logs each maintainer response and each answer to it with their dates and links, as UP-0003 does.
- When a pull request is merged or closed, or the author gives up its patch before that, delete what it left on the
  disk: its worktree, the copies of the patch for reviews and inspections with the probe commits planted in them, the
  clones, caches, results and logs made for it alone, the formatter copies and unpacked archives, and what the skill of
  the project names beside its commands. Until then its worktree and the cache of its inspections stay, also while the
  patch waits to be published. A clone or a cache that another pull request shares stays after that, too. Reason: on
  2026-12-30 a sweep nearly deleted a worktree through which the Qodana script of an open pull request works.

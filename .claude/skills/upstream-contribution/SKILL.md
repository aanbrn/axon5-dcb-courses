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
- ADR-0030 (`docs/adr/0030-upstream-publication-after-reviews-and-approval.md`) is the rule: the approval gate, the
  search that comes first, the texts that maintainers read, the reviews, the pull request steps 1 to 7 and the contract
  of a fix. ADR-0044 holds the rules for every text people read: findings judged by their meaning, and clarity confirmed
  by the author alone. ADR-0013 holds the upstream records and their workaround markers.
- `docs/tooling.md`, sections "Reviews" and "Upstream pull request review", hold the commands. The shapes are
  `docs/templates/upstream-record.md` and `docs/templates/upstream-issue.md`.
- This skill holds the working details that those documents do not. It never repeats them.

## Before drafting

- Search first (ADR-0013, amendments of 2026-12-06 and 2026-12-08). When a report of the same problem exists, add to it
  instead of drafting a new one. The GitHub search API allows 30 requests a minute for issues and pull requests and 10
  requests a minute for code, so pace a series of searches below that and lose no result. Reason: plan 02-16, where the
  limit ran out once.
- When a defect might be intentional and nothing proves either way, the issue goes first, framed as a question with the
  verified inconsistencies. The fix pull request waits for the maintainers' answer, and the record's pull request plan
  opens with that gate. Reason: UP-0018 on 2026-11-29.
- CLA or DCO: AxonIQ projects require a signed Contributor License Agreement (CLA) before a pull request can be merged,
  so the plan of every AxonIQ pull request includes the CLA check (the CLA bot comments on the pull request). For any
  other project, find out whether it requires a CLA or a DCO sign-off and include that step in the plan.

## Writing the text

- An issue reads as a user who hit the problem would write it: the command or API, what happened, what was expected, the
  steps and the output, and at most one pointer to the likely place (ADR-0013, amendment of 2026-12-11). Test each
  sentence by asking whether such a user would write it. The analysis stays in the UP record.
- A forum topic says why the answer is needed, gives the problem underneath in one paragraph, groups the cases by
  meaning with the mechanism first and then the effect, and ends with one clear question. Reason: forum topic 6865 of
  UP-0032 on 2026-12-11, a text the author holds as good.
- The brief for an upstream issue draft (fresh agent and Codex, `docs/tooling.md` "Reviews") asks the reviewers to check
  the facts, to cut what such a user would not write, and to add only what makes the meaning fuller or clearer for the
  reader, never analysis or evidence chains, which stay in the record. A finding counts when the change makes the
  meaning fuller or clearer for the reader, with no length norm; the analysis, the evidence chains and the history of
  our work stay in the record (ADR-0013, amendment of 2026-12-12). Reason: UP-0031 on 2026-12-11
  (open-gsd/gsd-core#7162), whose draft grew into a source analysis through two review rounds whose brief asked for
  evidence, until the author asked for a plain problem description, and UP-0032 on 2026-12-11, whose forum topic 6865
  named every gray zone so that the maintainers saw the full scope, an addition the reader needed.
- Both reviewers also run the reader pass of `writing-for-readers`, as a separate run with the text only
  (`docs/tooling.md`, "Reviews"); its findings are judged by the same criterion. It gives findings only, never a
  verdict, and the author alone confirms that the text is clear (ADR-0013, second amendment of 2026-12-12).
- An upstream text is self-contained. It has no links to this repository's ADRs, records or internal documents.
- The footer `_Prepared with an AI coding agent; I reviewed and approved the text before posting._` is the only AI line.
  It is shown in the draft that the author approves. No "Generated with Claude Code" line goes upstream. Reason: it was
  removed from AxonIQ/AxonFramework#5338 and #5359 on 2026-12-01 as repetition. Pull requests of this repository keep
  that line.
- A comment that asks a maintainer to decide starts with an intentional `@login` mention of that maintainer, raised at
  draft stage. Reason: a mention added by a later edit does not notify. Annotation names such as `@EventTag` stay in
  code spans, so that they never mention a user.
- No obvious answers and no unverified statements (ADR-0013, amendment of 2026-11-28).

## Size and scope of a fix pull request

One human maintainer reviews the pull request, so the measure is how fast that person understands it. Every line either
explains or verifies promised behaviour.

- A budget of diff lines, tests and body words set before implementing is rough guidance, not a gate. It is never traded
  against a test of a promised outcome, and the author is never asked to choose between a number and coverage.
- Write the record's Contract section from the brief, before the first line of the fix, in the shape of
  `docs/templates/upstream-record.md` (ADR-0013, amendment of 2026-12-11). Keep it current with every author decision
  that changes it. Prefer a documented limitation under its boundary rule over support for an exotic case.
- Before the fix's own code path matches a behaviour of core, read core's documentation and tests and judge whether its
  result makes sense (ADR-0013, amendment of 2026-12-11). Match intended behaviour. Neither copy an incidental one nor
  list it as a missing parity. Draft a question about a questionable one as its own comment to the maintainers, and
  publish it only after the author approves. Reason: UP-0004 on 2026-12-11 (the boxed getter that core tags twice was
  documented, and the static members question went to the maintainer as its own comment).
- Ask the author before adding behaviour that the brief did not ask for.
- Collapse characterisation tests into compact table-driven ones.
- The body holds the problem, the solution, the migration, one paragraph on the alternative and the verification, and
  every part makes the meaning fuller or clearer for the maintainer (ADR-0013, amendment of 2026-12-12). Its first
  paragraph says what a user of the project gains. Each part opens with its top level before its details, the detail
  tree of `writing-for-readers`. Reason: UP-0035 on 2026-12-14, whose Solution, Behavior change and Verification
  sections read clearly only after that rewrite.
- The scope of a fix follows ADR-0013, amendment of 2026-12-08.

Reason: the UP-0004 resolver grew to about 1900 lines, 47 tests and a body of 1100 words by 2026-12-08, mostly through
scope added along the way.

## Verification

- Qodana runs per ADR-0013 step 4: the inspection profile that the upstream project commits for IntelliJ IDEA, and a
  planted probe that must be reported before the result counts. Test fixtures that only reflection reads are accepted
  only by the author's decision.
- When a record claims a root cause that can be isolated from the framework, prove the mechanism with a plain
  reproduction outside it and keep it in the record. Reason: UP-0002, whose plain JDK 25 reproduction shows that a stage
  after a composed failure sees a `CompletionException` caused by the original exception, while a direct failed future
  shows the bare one.
- An experiment on the author's shared tooling (a colima VM, for example) runs on a throwaway resource. Register its
  deletion in a `trap` first, pass the throwaway name to every command, start it from no template, and confirm at the
  end that only the author's own resources remain. Reason: plan 02-26.
- Local CodeRabbit follows the second amendment of 2026-12-10. Every finding of a local run is a near-certain public
  comment. No finding is declined on the agent's own judgment, whether the argument is "by design", "out of scope", "per
  maintainer guidance" or an earlier decision. Each finding is fixed, or shown to the author with its trade-off. Code
  that stays gets its answer in the pull request body or in a prepared reply before publication.
- Before calling a finding out of scope, check what the code does with that input, because silent wrong output is a
  defect. A triage entry such as "answered" or "by design" is never a disposition by itself. Reason: UP-0004 on
  2026-12-08 and UP-0001 on 2026-12-09.
- Every finding on an upstream fix, from any review, goes into a findings table with the column `Inside contract?`
  (ADR-0013, amendment of 2026-12-11). Decide it by what the code does with the input: on the fix's own code path it is
  inside, and where it behaves as core it is outside. A finding outside the boundary is answered by the boundary rule,
  in the documentation or in a reply that points at it, never by code, and it still goes to the author when it comes
  from local CodeRabbit. Reason: UP-0004 run 18 on 2026-12-11, answered by closing the contract.
- Set the stopping rule of an endgame before the review rounds start: the number of rounds or the exit criterion, and
  that later minor findings become caveats in the text, with no new measurement rounds. Reason: the UP-0004 endgame of
  2026-12-04.

## Approval and publication

- The approval message carries the final diff and text, the findings of the independent reviews, fact pass and reader
  pass (fresh agent and Codex, `docs/tooling.md` "Reviews"), every local CodeRabbit finding that is not fixed in code
  with its trade-off and the decision asked (or the sentence that all local findings are fixed), and the publication
  plan: push, pull request, body edit, reply and the re-requested review (ADR-0013, amendment of 2026-12-08).
- An item that widens the contract stands on its own in the approval message, marked `widens the contract`, with what it
  adds and why, and never inside a recommended bundle (ADR-0013, amendment of 2026-12-11). Reason: option b of F-05 in
  the merit review of #5387 on 2026-12-10.
- Before `gh issue create`, `gh issue comment` or `gh pr create`, join every hand-wrapped paragraph and list item into
  one line. Leave code blocks untouched and check that the words are unchanged. Reason: GitHub renders a single newline
  as a line break, and AxonIQ/AxonFramework#5372 had to be edited on 2026-12-04.
- Forum posts follow the Discourse paragraph of ADR-0013.
- An approach suggestion from a maintainer is answered with the prepared pull request (ADR-0013, amendment of
  2026-12-08).

## After publication

- After a forum post is published, fetch `https://discuss.axoniq.io/raw/<topic id>/1` and compare it,
  whitespace-insensitively, with the approved draft in the record. When the substance differs, replace the draft of the
  record with the published text; editor normalisations are not substance. Check that the topic URL answers HTTP 200
  without a login. Reason: plans 02-28 and 02-29.
- In an upstream status report, list the author's own open pull requests that are still drafts first. When their work is
  complete, recommend `gh pr ready` unprompted and confirm with the author before running it. Reason: maintainers do not
  review drafts and fork CI does not run, and AxonIQ/AxonFramework#5338 sat in draft for a day.
- Watch only short expected events: the own pull request's CI and merge, or a bot review right after a push. Stop
  watching a pull request that only awaits maintainers, and check it when the author mentions it or asks for a status.
- Answer maintainer responses in the thread itself and update the record (ADR-0013, amendment of 2026-11-28).

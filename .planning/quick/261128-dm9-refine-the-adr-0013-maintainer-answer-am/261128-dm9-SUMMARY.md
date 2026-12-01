---
phase: quick-261128-dm9
plan: 01
subsystem: docs
tags: [adr, upstream, publication, templates]
requires: []
provides:
  - "Refined ADR-0013 amendment of 2026-11-28: answer only on question, request or pending decision; acknowledgment first only for a slow outcome; no obvious answers; facts verified before posting"
  - "Matching reminder in the record template"
affects: [docs/adr/0013-upstream-records-and-workaround-markers.md, docs/templates/upstream-record.md]
key-files:
  modified:
    - docs/adr/0013-upstream-records-and-workaround-markers.md
    - docs/templates/upstream-record.md
decisions:
  - "An answer upstream is required only when a maintainer response contains a question, a request or a decision awaiting the author's confirmation"
  - "A short acknowledgment comes first only when the outcome takes noticeable time; otherwise one answer"
  - "No obvious answers: no content-free thanks, nothing a cross-reference already shows"
  - "Every statement in an upstream text is verified against the facts before posting"
metrics:
  completed: 2026-11-28
  tasks: 2
status: complete
actuals:
  tokens: 3000
  tasks: 2
  commits: 2
plan_head_before: a2ef151abd880351e9350b59afc04f7cf466bd4f
plan_head_after: ab391adcb467afa889b6979b91aeaf4f88516b62
commits: 2
---

# Quick Task 261128-dm9: Refine the ADR-0013 maintainer-answer amendment Summary

The single 2026-11-28 amendment of ADR-0013 (Publication, UPS-03) now narrows the answer rule to the four points of the author's decision, and the record template carries the same rule.

## Commits

- `e40f463` docs(quick-261128-dm9): refine when ADR-0013 requires an answer to a maintainer response
- `ab391ad` docs(quick-261128-dm9): refine the maintainer answer reminder in the record template

## Final text

### ADR-0013 amendment (three paragraphs, edited in place)

```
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
```

### More Information bullet

```
- The amendment of 2026-11-28 (author decision, recorded by quick task 261128-cl6 and refined the same day by quick task
  261128-dm9) added under Publication when a maintainer response on an issue, pull request or forum topic is answered
  there, when a short acknowledgment comes first, that no answer states the obvious, and that every statement in an
  upstream text is verified against the facts before it is posted. UP-0003 logs the reply on
  AxonIQ/axoniq-framework#811 that prompted it.
```

### Record template reminder (comment, Publication paragraph)

```
A maintainer's response in the upstream issue, pull request or forum topic that contains a question, a request or a
decision awaiting the author's confirmation is answered there, not only logged in this record. One answer says what
was tried or decided and answers each of them; when the outcome takes noticeable time, a short acknowledgment comes
first and the outcome follows in a later comment. No answer states only thanks or what a cross-reference already
shows. Every statement is verified against the facts before posting, and each comment passes the same approval, as
ADR-0013 prescribes under "Publication (UPS-03)".
```

## Gate results

Task 1 (ADR): typos exit 0; `spotlessCheck checkAdrs checkUpstreamRecords` BUILD SUCCESSFUL; `reuse lint` and editorconfig-checker exit 0; Vale `0 errors, 0 warnings` (1 file). Count gates, all at their EXPECT value: single "Amendment of 2026-11-28 (author decision):" 1; `^Amendment of ` 2; pre-amendment diff 0; Consequences-to-bullet diff 0; "every maintainer response" 0; "awaits the author's confirmation" 1; "please give X a try" 1; "needs no answer" 1; "noticeable time" 1; "one answer" 1; "in a later comment" 1; "Acknowledge first" 0; "thank-you" 1; "Resolves #N" 1; "GitHub links into the issue" 1; "upstream text" 1; full verification phrase 1; approval, disclosure, self-containment, Discourse, record-logging and full #811 case sentence 1 each; "forum" 3; lines above 125 columns 0; numbered Publication steps 7; `axoniq-framework#811` 4 in the file; "verified against the facts" 2; `261128-cl6` 1; `261128-dm9` 1.

Task 2 (template): typos exit 0; Vale `0 errors, 0 warnings` over the ADR and both templates (3 files); `spotlessCheck checkAdrs checkUpstreamRecords` BUILD SUCCESSFUL; `reuse lint` and editorconfig-checker exit 0. Count gates: lines before the reminder diff 0; lines from the closing comment line diff 0; reminder start lines 1; "ADR-0013" 1; old phrase 0; "the author's confirmation" 1; "noticeable time" 1; "one answer" 1; "cross-reference" 1; "verified against the facts" 1; "forum topic" 1; pointer inside the comment 1; lines above 120 columns 0; `docs/templates/upstream-issue.md` unchanged against `cce0ad2`.

Both commits also passed the lefthook pre-commit hook (format, gitleaks, reuse, typos, Vale); `--no-verify` was not used.

## Deviations from Plan

None. The reference wording was used unchanged; Vale and typos raised no findings, so no rewording was needed.

The `gh` GET re-check was not made (the plan declared it unnecessary). No push, pull request, comment, reaction or other upstream write was made.

## Known Stubs

None.

## Self-Check: PASSED

- docs/adr/0013-upstream-records-and-workaround-markers.md: FOUND (modified in `e40f463`)
- docs/templates/upstream-record.md: FOUND (modified in `ab391ad`)
- Commits `e40f463` and `ab391ad`: reachable from HEAD; `git rev-list --count` from the plan base is 2
- Working tree clean after the second commit; `.planning/STATE.md` untouched

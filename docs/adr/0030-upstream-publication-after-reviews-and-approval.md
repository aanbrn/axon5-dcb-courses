---
status: "accepted"
date: "2026-12-16"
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
- No model decides whether a text is clear.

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
- Review findings on a text that count when they make the meaning fuller or clearer (chosen), versus findings that only
  correct facts and never grow the text.
- Reviews that give findings only, with the author confirming that a text is clear (chosen), versus a gate in which
  model readers and judges decide whether a text is clear.

## Decision Outcome

Chosen option: "an approval gate with a search, reviews, recorded triage and pull request steps", because each part
closes a failure that a maintainer or a public reviewer met, and each rule below carries the dated event that prompted
it.

The decision has six parts: the approval gate, the search that comes first, the texts that maintainers read, the
reviews, the steps of a pull request and the contract of a fix.

### The approval gate

The gate holds for every upstream text: an issue, a comment, an answer, an acknowledgment, a forum post, a pull request
text and a patch.

- **Approval.** Nothing is published, commented on or reacted to before the author has approved the final text, and for
  a pull request the final diff. The draft stays in the record ([ADR-0013](0013-upstream-records-and-workaround-markers.md)),
  in a verbatim publishable block, until then. The author's reading before the approval is where the clarity of an
  upstream text is confirmed (part Reviews).
- **Self-contained.** Every text is self-contained for maintainers who do not know this repository, so it points at none
  of its internal documents, such as its records, ADRs or planning files.
- **Verified.** Every statement in a text, whether an issue, a pull request, a comment or a forum post, is verified
  against the facts (the code, the records, the linked pull request) before it is posted.
- **Disclosure.** Every post ends with the AI-assistance disclosure, in the form that the already published texts use.

### Consequences

- Good, because every text that leaves the repository has passed a search, independent reviews and the author's reading,
  and the reason for each rule stands with it.
- Good, because publication has one visible gate: no text or patch reaches an upstream project without the author's
  approval.
- Bad, because every text costs review rounds before the author sees it.
- Bad, because drafts and diffs go to OpenAI through the Codex CLI and to CodeRabbit, which uses no code for training.
- Bad, because the CodeRabbit CLI replaces itself, so the version check before each run is a manual step.
- Bad, because publication needs the author, so a defect can wait unreported.

### Confirmation

The author's approval of every text and patch is the review duty that enforces the gate. The author also confirms the
record sections Contract and Local CodeRabbit review at that approval. No build check enforces the gate; the only check
near it is `checkUpstreamRecords`, which requires the section Prior reports once a record leaves `open`
([ADR-0013](0013-upstream-records-and-workaround-markers.md)).

## More Information

- Requirement: UPS-03.
- This ADR supersedes the section Publication (UPS-03) of ADR-0013 and all its amendments. Quick task 261216-ano moved
  it here on 2026-12-16, so that each ADR has one reason to change (ADR-0029).
- Revisit the publication gate when a second maintainer joins.

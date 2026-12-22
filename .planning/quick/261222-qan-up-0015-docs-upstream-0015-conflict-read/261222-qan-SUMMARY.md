---
phase: quick-261222-qan
plan: 01
subsystem: docs
tags: [upstream, axon-server, dcb, axonserver-connector-java, reproduction, UP-0015]

requires:
  - phase: debug session up0015-standalone-repro
    provides: the connector-only reproduction program, the server log evidence and the knobs
provides:
  - the standalone reproduction and the observed root cause in UP-0015
  - a reviewed upstream issue draft that waits for the author's approval
  - work plan unit H2 closed
affects: [UP-0015, work plan Waits]

actuals:
  tokens: 11895
  tasks: 4
  commits: 6

commits: 6
plan_head_before: 9ff674ee0ac457a1a3f9fc2e4f94daf1d70d50ff
plan_head_after: 5804cd60b2acc7a112ec663ffbee4853ba92411e

tech-stack:
  added: []
  patterns: []

key-files:
  created:
    - .planning/debug/resolved/up0015-standalone-repro.md
    - .planning/todos/completed/2026-11-28-find-a-minimal-reproduction-for-up-0015.md
  modified:
    - docs/upstream/0015-conflict-read-before-visibility.md
    - .planning/debug/knowledge-base.md
    - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md

key-decisions:
  - "The publication target of the UP-0015 issue is an open question for the author: AxonIQ/axonserver-issues is proposed, the forum category Axon Server is the other choice"
  - "Nothing was published; the record stays open with an empty upstream list and no reported date"

requirements-completed: [UPS-01, UPS-03]

duration: 54min
completed: 2026-12-22
status: complete
---

# Quick task 261222-qan: UP-0015 standalone reproduction and issue draft Summary

UP-0015 now holds a program on the official Java connector alone that shows a read missing the events behind a DCB
append rejection on Axon Server 2026.1.9, the order the server itself logged, and an issue draft that has passed four
reviews and waits for the author's approval. Nothing was published.

## Open for the author

1. **Publication target.** `AxonIQ/axonserver-issues` is a public repository with issues switched on, so the plan's
   condition for keeping the forum (D-05) no longer holds. It is proposed. Against it: all its 27 issues come from one
   contributor and are dependency vulnerability entries. The other choice is the forum, category Axon Server. The draft
   fits both, and the record says the question is open.
2. **Approval of the text** (ADR-0030).

## Follow-ups (not done here, out of scope)

- `docs/upstream/0006-*.md` and `docs/upstream/0013-*.md` say that Axon Server has no public issue tracker, which
  `AxonIQ/axonserver-issues` contradicts. Neither was edited.

## Commits

| Commit | Task | Subject |
| --- | --- | --- |
| 05bc40d8 | 1 | record the standalone reproduction of UP-0015 |
| 5a321f35 | 1 | say when the Axon Server context of UP-0015 is ready |
| 3d55105a | 2 | draft the Axon Server issue of UP-0015 |
| 77233c68 | 2 | open the UP-0015 draft with where a user hits it |
| a5620eaf | 2 | apply the Codex and reader reviews of the UP-0015 draft |
| 5804cd60 | 4 | apply the Opus review of the UP-0015 draft and close unit H2 |

Task 3 was the checkpoint at which the orchestrating session ran the Opus fact pass on a5620eaf.

## Decisions

- **D-01** The program lives in the record; the draft carries a byte-identical copy. Its client name is `minimal-repro`.
- **D-02** The classpath comes from a `build.gradle.kts` with a `printClasspath` task.
- **D-03** The server start is the compose-style `docker run`; the run of record used the digest-pinned catalog image.
- **D-04** `product-version` is 2026.1.9; Root cause owns the observed order; removal is verified with the program first.
- **D-05** Target and search: see below.
- **D-06** The draft follows `docs/templates/upstream-issue.md`.
- **D-07** Four review passes, the findings below. No HIGH finding, so no further Opus round.
- **D-08** Only GET requests left the machine for the searches; the Codex passes sent the draft to OpenAI as approved.
- **D-09** The session is archived, the todo completed, unit H2 marked done; `STATE.md` is untouched.
- **D-10** Each gate ran on the committed tree.

## Target and searches

- **Target:** proposed `AxonIQ/axonserver-issues`, open until approval.
- **First search** (13:09 to 13:15 UTC): issues, pull requests, discussions, forum and tracker check; no report of this
  problem.
- **Second search** (13:47 to 13:51 UTC): the same queries; the same issues and pull requests in the same states, the
  same forum topic counts, 0 discussions (a control query on another organisation returned results), 27 tracker issues.

## Run of the final program

The program did not change after the run of record (on 5a321f35), so that run stands.

Program sha256: d4a46c2ff3080937c41fe086507980e7bd523ffb32e0df1bbbff89914eafd2b4
Image: docker.axoniq.io/axoniq/axonserver:2026.1.9-nonroot@sha256:efe34067df5d9c0b205cf58fe43f2645b7142e0d9498a7247bc76bbaca3b355b
Reproduction result: 3 of 3 rejected appends could not read the events that caused the rejection

```text
round 1: A rejected, B appended; nothing to check
round 2: B rejected; read beyond marker 1 right after the rejection: 0 events (marker 1); 10 ms later: 5000 events (marker 5001)
round 3: A rejected, B appended; nothing to check
round 4: A rejected, B appended; nothing to check
round 5: A rejected, B appended; nothing to check
round 6: B rejected; read beyond marker 5004 right after the rejection: 0 events (marker 5004); 10 ms later: 5000 events (marker 10004)
round 7: A rejected, B appended; nothing to check
round 8: B rejected; read beyond marker 10005 right after the rejection: 0 events (marker 10005); 10 ms later: 5000 events (marker 15005)
round 9: A rejected, B appended; nothing to check
round 10: A rejected, B appended; nothing to check
3 of 3 rejected appends could not read the events that caused the rejection
```

## Review findings

| Pass | Severity | Finding | Disposition |
| --- | --- | --- | --- |
| Codex fact | MEDIUM | Make the forum the target; cut the claim about who has filed reports | Answered: the D-05 condition for the forum no longer holds; the forum stays named; the author needs that claim to choose |
| Codex fact | MEDIUM | "No wrong append gets through" is broader than observed; a second read can be empty too; reword Expected behavior and cut the documentation aside | Fixed: "an append with that marker is still rejected" (probed), "a little later". Aside kept: it shows that the expectation is not a documented guarantee |
| Codex fact | MEDIUM | Steps do not run as copied; use the digest, the Gradle step and the copyable command | Fixed: build file, copyable command, wait hint. The digest, declined then, was added after the Opus pass |
| Codex fact | MEDIUM | Say what the two delays measure; trim the program header | Fixed in draft and record. Header kept: a program change needs a new run and adds no meaning |
| Codex fact | MEDIUM | Explain the denominator; cut the five-run sentence; keep the single-event observation | Fixed: 3 of 10 rounds, and 39 of 44 over five runs, kept because frequency matters |
| Codex fact | LOW | Reword the `isRejection` comment | Answered: the comment states how the server rejects, which the method matches |
| Codex fact | MEDIUM | Cut "Likely place" | Answered: one pointer is allowed, the source is closed, and the sentence is hedged with "suggests" |
| Codex fact | LOW | The record restates the ADR-0006 requirement and the retry schedule | Schedule fixed (points to `CONFLICT_READ_DELAYS`); the ADR-0006 line cites its owner to say why the impact matters |
| Claude reader | - | The step behind "so no wrong append gets through" is missing | Fixed |
| Claude reader | - | Why B can win is missing | Fixed |
| Claude reader | - | Rejections and empty reads are mixed in the five-run sentence | Fixed |
| Claude reader | - | No reason or frequency for the first-append case | Fixed |
| Claude reader | - | "This concerns clients..." repeats the first paragraph | Fixed: merged |
| Claude reader | - | Program header and callback comment repeat the text | Declined: program unchanged, no change in meaning |
| Claude reader | - | "The first read returns no event and the old marker" repeats | Fixed: merged into the denominator sentence |
| Claude reader | - | "Reads beyond its marker", "new store" and the handler names are guessed | Fixed: Source request from the marker, freshly started server, "stage" |
| Claude reader | - | The round paragraph gives many parts before the main idea | Fixed: opens with the intent of the round |
| Claude reader | - | Only one consequence is named, so the weight for an application is unclear | Declined: no other consequence is verified (D-06) |
| Codex reader | - | How the shared marker is obtained | Fixed |
| Codex reader | - | When the 10 ms starts | Fixed |
| Codex reader | - | Imports come before the sequence | Answered: the paragraph before the code gives the whole sequence |
| Codex reader | - | Program header repeats the opening | Declined: program unchanged |
| Codex reader | - | The name `rejectedWhileAPending` had to be guessed | Declined: program unchanged; the printed summary says what is counted |
| Codex reader | - | Unclear where the expectation comes from | Fixed |
| Codex reader | - | First line of Actual behavior repeats the output | Fixed |
| Codex reader | - | Five-run sentence is confusing | Fixed |
| Codex reader | - | The footer could go | Declined: disclosure required by ADR-0030 |
| Opus fact | MEDIUM | Before the gRPC port is up the program fails with UNAVAILABLE, which the text does not explain | Fixed in draft and record. A probe confirmed it and showed that the program then does not exit, so both now say to stop it with Ctrl+C |
| Opus fact | MEDIUM | "12 of 14 fresh servers" came from a different client than the program | Fixed: the draft says a second gRPC client sent 2 or 12 conflicting appends at once |
| Opus fact | MEDIUM | "No event in 3 of 3 rounds" mixes the program and the harness | Fixed: names the harness run, whose second read did not wait for the acknowledgement (checked in its source) |
| Opus fact | MEDIUM | Program, build file and `docker run` are kept twice in the record | Answered: the published text must stand on its own (ADR-0030) and Minimal reproduction is required (ADR-0013), per D-01. The record now says to change both copies together |
| Opus fact | LOW | Say that the rejection does not carry the conflicting event | Fixed in draft and record; a probe showed a `CANCELLED` status with a message and an error code only |
| Opus fact | LOW | Environment omits 2026.1.8 and the image digest | Fixed: both added |
| Opus fact | LOW | Two of the five runs used a Testcontainers-style container | Fixed |
| Opus fact | LOW | The documentation search predates 2026.1.9 | Fixed: keyword search of the 64 reference pages of 2026.1, release notes included, on 2026-12-22; no statement found |
| Opus fact | LOW | The third-append probe is one round | Fixed in the record |
| Opus fact | LOW | Tag key, event name and payload come from the course domain | Answered: the course example is the usual DCB teaching domain and names nothing of this repository; a rename needs a new run and gives a maintainer nothing |
| Opus fact | LOW | The round is described in the prose and in the program header | Answered: the program is saved and run apart from the issue, so its header has to explain itself |
| Opus fact | LOW | "4 of 5 runs" against "three or four of five" | Fixed: both observations stated once (4 of 5; 3 of 5 with the workaround reverted) |
| Opus fact | LOW | "Command of Minimal reproduction, In this repository" reads as a typo | Fixed with a link |
| Opus fact | LOW | "12 of 14" is only partly traceable, and the 2,000-event rounds have no kept log | Answered: both numbers are in the archived debug session; 12 of 14 is 11 of 13 kept round-1 logs plus run a1, whose log was not kept; the record says the harness is not kept |
| Opus fact | LOW | The `wont-fix` sentence restates the ADR-0013 rule | Fixed: cites ADR-0013 |
| Opus fact | - | ADR-0029: the product-key sentence could cite ADR-0031 | Fixed |
| Opus fact | - | ADR-0029: UP-0002, ADR-0006 and ADR-0030 are named but not linked | Answered: the ID names the owner |

## Deviations from Plan

1. **[Rule 1] The server readiness signal of Task 1 was not enough.** `/v1/public/context` lists `default` before a DCB
   read works. The record and draft say so (5a321f35). The saved copy of the Task 1 verify block runs the program again
   only when it stopped on `Unknown Context default` before any round; PLAN.md is unchanged.
2. **[Rule 1] The wait hint of Task 2 was incomplete.** It did not cover `UNAVAILABLE` or that the program then keeps
   running (Opus finding, fixed in 5804cd60).
3. **[Rule 1] The draft lacked `## Where a user hits this`.** The first Task 2 gate failed on it; fixed in 77233c68.
4. **Target changed** from the forum to an open choice with `AxonIQ/axonserver-issues` proposed.
5. **Record edits beyond the plan text:** the run of record and the old-marker probe under Results, the Workaround
   schedule sentence, and the Opus fixes in Symptom, Root cause, Removal criteria and How to verify removal.

No auth gates. No stubs.

## Extra probes (not reproduction runs)

- The two TRACE environment variables produce the server log lines the record quotes.
- A scratch variant appended with the old marker after an empty read, before A was acknowledged: rejected, one round.
- On a fresh container: `UNAVAILABLE` at the start (the program still running after 25 s), a normal run 27 s after the
  start; a rejection with 5,000 events in A carried status `CANCELLED` and the error code `AXONIQ-0001`, and 2 of 2
  rejected appends read nothing.

## Verification

| Command | Result | Commit |
| --- | --- | --- |
| Task 1 verify block (saved copy, deviation 1) | exit 0 | 5a321f35 |
| `mise x -- scripts/lint.sh` | 17 of 17 steps passed | 77233c68 |
| Task 2 verify block | exit 0 | a5620eaf |
| `checkUpstreamRecords spotlessCheck` and five lint steps before the commit (`eol` skipped on an uncommitted tree) | passed | tree of 5804cd60 |
| Task 4 verify block, with the full `mise x -- scripts/lint.sh` | exit 0; 17 of 17 lint steps passed | 5804cd60 |

Qodana does not apply: no Kotlin or Gradle file of the repository changed.

The duration is wall-clock from the plan start at 13:05 UTC, the wait for the Opus pass included.

## Orchestrator changes after execution

- On 2026-12-22 the author chose the Axoniq forum, category Axon Server, as the publication target, because every
  issue of `AxonIQ/axonserver-issues` is a dependency vulnerability entry and users report Axon Server problems on the
  forum. The Target paragraph of the draft in UP-0015 now says so and that the author enters the text in the browser
  (ADR-0030, The Discourse forum). Item 1 of "Open for the author" is settled by this; item 2 stays open.
- From the verifier's notes: the environment line of the draft names the build tool (Gradle 9.9.4), as the template
  asks; the Symptom says the read returns the event after a few milliseconds and up to more than 100 ms for a large
  winning transaction, as Root cause shows; the H2 entry of the work plan ends with the draft waiting for the author's
  approval instead of the old task text.
- The follow-up on UP-0006 and UP-0013 is captured as a pending todo.

## Second draft: the short forum post (2026-12-22)

The author rejected the first draft, an issue-shaped text with the 143-line program and its output inline, as too long
to be read. The orchestrator replaced it with a short forum post, reviewed with the author sentence by sentence before
the reviews: why the client reads after a rejection (the author asked for it), that `ConflictDiagnosingEventStorageEngine`
is built on the same read (worded so that it does not claim the engine runs on Axon Server today, because of UP-0002),
and without the one-event case, which the program does not reproduce. Before the questions were kept, a read-only
search (an Opus agent) looked for answers in `dcb.proto` and its history, the Axon Framework and Axoniq Framework
sources and documentation, the Axon Server reference and release notes, the DCB specification and the forum and
GitHub of `AxonIQ`; it found none, so the questions rest on the two `dcb.proto` sentences. Axon Server 2026.2.0 was
released the same day, so the program ran on three fresh 2026.2.0 containers: 18 of 18 rejected appends missed.

Findings of the four passes on the second draft:

| Pass | Severity | Finding | Disposition |
|---|---|---|---|
| Opus fact, Codex fact | HIGH | "10 ms later it returned all 5,000 events" hides that the second read waits for A's acknowledgement | Fixed: "After the 5,000-event append was acknowledged, the same read returned all 5,000 events" |
| Opus fact, Codex fact | LOW, MEDIUM | "one client … another" but the program has one client and two transactions | Fixed |
| Opus fact, Codex fact | MEDIUM | "Consistency is not affected" rests on one probe round on 2026.1.9 | Narrowed: the sentence says it was checked once, on 2026.1.9 |
| Codex fact | MEDIUM | The first `dcb.proto` quotation is not verbatim | Fixed: the whole sentence is quoted |
| Opus fact, Codex fact | LOW | 2026.1.8 was seen through Axon Framework 5.4, not through the connector 2026.1.2 | Fixed in the first paragraph |
| Codex fact | MEDIUM | Cut the `ConflictDiagnosingEventStorageEngine` sentence as a second issue | Answered: the author asked for the reason of the read, and the sentence claims only how the engine is built |
| Codex fact | MEDIUM | Cut both `dcb.proto` quotations | Answered: the question rests on them; the Claude reader would miss them |
| Codex fact | MEDIUM | Drop "easiest to hit" | Fixed: the sentence is gone with the one-event case |
| Opus fact | LOW | Quote the Javadoc "always identifies a genuine conflicting event" | Answered: it adds evidence, not meaning, for the reader |
| Claude reader, Codex reader | finding | The first paragraph gave only versions, so the reader could not tell what the problem was or how much it matters | Fixed: the first paragraph states the symptom and that the events show up later |
| Claude reader, Codex reader | finding | Unclear whether the read uses the same criteria | Fixed: "with the same criteria, starting from the consistency marker of the rejected append" |
| Claude reader, Codex reader | finding | "Only the read lags behind" repeats the sentences before it | Fixed: cut |
| Claude reader | finding | "15 ms later" counted from where; "18 of 18" counts what | Fixed: the test sentence counts rounds in which the second append was rejected |
| Codex reader | finding | The AI footer could go | Answered: ADR-0030 requires it |
| Opus fact, Codex fact | MEDIUM | Record: "Unlike on 2026.1.9, the misses were not limited to the early rounds" contradicts the 2026.1.9 runs | Fixed: removed |
| Opus fact | LOW | Record: the stale-append probe does not name its version; `AxonServerEventStorageEngine` belongs to Axoniq Framework | Fixed |
| Opus fact, Codex fact | LOW | Record: Workaround restates the capture behaviour that ADR-0006 and the code own | Fixed: it cites ADR-0006 and the code |

From the verifier's warnings on the second draft: the Status paragraph says the reviews ran; Root cause states what
the Javadoc of `ConflictDiagnosingEventStorageEngine` says about this read and why it answers neither question; Prior
reports records the third search, for answers to the post's questions.

## Publication (2026-12-22)

The author approved the post and asked the agent to publish it. The author signed in to the Axoniq forum in the
Playwright browser; the agent typed the title and body key by key (ADR-0030), checked the composer against the approved
text byte for byte, and posted after the author's confirmation: topic 6872 in the Axon Server category at 16:00:45Z,
read back from `/raw/6872/1` identical to the record. UP-0015 moved to `reported` with the topic link, the draft
section records the posting, Prior reports records a search with explicit queries run right after posting, and the work
plan lists the wait for Axoniq's answer.

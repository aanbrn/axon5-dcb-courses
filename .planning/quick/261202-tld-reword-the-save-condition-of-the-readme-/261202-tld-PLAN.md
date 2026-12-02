---
phase: quick-261202-tld
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - README.md
  - .planning/quick/261202-tld-reword-the-save-condition-of-the-readme-/261202-tld-SUMMARY.md
  - .planning/quick/261202-ryw-decide-the-missing-definition-count-by-a/261202-ryw-SUMMARY.md
  - .planning/quick/261202-qiy-count-an-unexplained-term-only-when-the-/261202-qiy-SUMMARY.md
  - .planning/quick/261202-p44-name-dcb-as-an-established-approach-in-t/261202-p44-SUMMARY.md
  - .planning/quick/261202-kmv-find-what-readers-need-to-accept-the-dcb/261202-kmv-SUMMARY.md
  - .planning/quick/261202-jsj-calibrate-the-reader-test-persona-and-pa/261202-jsj-SUMMARY.md
  - .planning/quick/261202-idv-make-the-readme-lead-pass-a-sound-reader/261202-idv-SUMMARY.md
  - .planning/quick/261202-eq0-rewrite-the-readme-lead-paragraph-for-a-/261202-eq0-SUMMARY.md
autonomous: true
requirements: [DOC-01]

estimate:
  tokens: 150000
  raw_tokens: 150000
  tasks: 3
  confidence: low

must_haves:
  truths:
    - "The README states the save condition from the code in self-contained plain words (first wording, the tld-lead block: the subscription saves its new event only if no event about that course's seats or that student's courses was stored meanwhile); every wording names only events the append condition of SubscribeStudentSlice covers, states a necessary condition, and points back to no earlier read"
    - "Every accuracy fix of eq0, idv, jsj, p44 and ryw (bd4bfc1's three corrected claims included) stays verbatim in the lead; the jsj README gate (verbatim), the p44 content gate (verbatim) and the protected-phrase gate pass; the lead has at most 340 words; the title, the badges and everything from ## Quick start are byte-identical"
    - "The committed reader test (12109a1, adopted by ryw) is used unchanged; the negative controls N1 and N2 each run once on it before any round and fail with the name counted, or the task stops before any README change"
    - "The lead passes a reader-test round, then a clean independent read by a fresh opus agent with read-only tools and WebFetch that checks every claim and source of the final text, then a confirming round on that same text, within labels r1 to r6 and reads 1 to 3; a revision happens only for a recorded real missing definition or a read finding; otherwise a stop rule ends the task and the SUMMARY records why"
    - "This task's SUMMARY records the harness, the controls, the wording and its derivation, every round, follow-up word, judge decision, check and read, the final lead and the gates; the open items of the ryw, qiy, p44, kmv, jsj, idv and eq0 SUMMARYs point to it with the outcome; the eight SUMMARY files are left uncommitted for the quick-task orchestrator's docs commit, stated in so many words"
  artifacts:
    - path: "README.md"
      provides: "The README lead with the reworded save condition"
      contains: "only if"
    - path: ".planning/quick/261202-tld-reword-the-save-condition-of-the-readme-/261202-tld-SUMMARY.md"
      provides: "Controls, wording, rounds, reads, final lead, gates and closed open items"
      contains: "## Reader-test rounds"
  key_links:
    - from: ".planning/quick/261202-tld-reword-the-save-condition-of-the-readme-/261202-tld-PLAN.md"
      to: "README.md"
      via: "lines 7 to 11 of the first README commit of this task equal the tld-lead block (Task 1 verify 1)"
      pattern: "tld-lead"
    - from: "README.md"
      to: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/subscribe/SubscribeStudentSlice.kt"
      via: "the save condition names only events that criteria(id) and the idempotency criterion cover (section The save condition, from the code)"
      pattern: "andBeingOneOfTypes"
    - from: "scripts/adr/reader-test.sh"
      to: ".planning/quick/261202-idv-make-the-readme-lead-pass-a-sound-reader/261202-idv-PLAN.md"
      via: "the round runner passes the idv plan, whose points-9061 block the judges read"
      pattern: "points-9061"
---

<objective>
Finish the README lead: keep the claims bd4bfc1 corrected, replace the save-condition wording that failed rounds r2 to
r4 of 261202-ryw with self-contained plain words derived from the code, and pass the committed reader test, an
independent read and a confirming round.

Orchestrator decision (the author's standard: full quality, finish the job), taken over as written:

- Keep bd4bfc1's corrected claims (Axon 4 runs commands on one aggregate in turn or they collide on its version; the
  technique was introduced and named later; the save condition) and every accuracy fix of eq0, idv, jsj, p44 and ryw.
- Find new wording for the save condition that a reader without DCB vocabulary understands, that stays accurate to the
  code and that needs no back-reference to an earlier read. Ground it in `SubscribeStudentSlice` and in how the append
  condition is built. This plan derives it in the section The save condition, from the code, and fixes it as the
  `tld-lead` block.
- Keep the 340-word cap, the structural and content gates (the jsj README gate verbatim and the p44 content gate), and
  the title, badges and everything from `## Quick start` byte-identical.
- The reader test is fixed: `scripts/adr/reader-test.sh` as committed in 12109a1, never changed. Rounds run on it until
  one passes, within a fresh budget fixed here, revising only when a counted term's follow-up shows a real missing
  definition. Then an independent fresh-agent read (opus, read-only tools including WebFetch) checks every claim and
  source of the final text, and anything misleading is fixed. A confirming round on the final text closes it.
- Run the negative controls N1 and N2 once on the current instrument to show it still fails them.
- Record everything in this task's SUMMARY and close the open items of the ryw, qiy, p44, kmv, jsj, idv and eq0
  SUMMARYs.

Purpose: 261202-ryw adopted the definition judge, and in its rounds no reader counted the name. The only item counted
after independent read 1 was the save condition, worded twice as a reference to the command's own earlier read. Readers
asked what that read is and how it picks events. Naming the events by what they are about removes the reference and
ties the condition to the two rules it guards.

Output: README.md line 9 revised and committed (later revisions only within the lead, lines 7 to 11), the harness and
its evidence in `$H`, this task's SUMMARY, and the open items of seven earlier SUMMARYs updated.

Scope, fixed by live observation at planning time: outside `.planning` only README.md may change, and only in lines 7
to 11 (the lead). README.md matches no glob of `governance/governed-paths.txt`, so no ADR-0015 prompt is expected.
`scripts/**`, `docs/**` (ADRs and the ADR template included) and the harness copies of earlier tasks are never edited.
Never push and never touch GitHub. No `docker image prune`, no stopping a daemon the executor did not start, no
background command left running. Every reader, follow-up, definition-judge and judge call uses `--model sonnet` (the
committed script does); the independent read uses `opus` with read-only tools. No file in the repository root other
than README.md; every harness file lives in `$H`, a fresh directory. The executor commits only README.md; the eight
SUMMARY files are left uncommitted for the quick-task orchestrator's docs commit.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.claude/CLAUDE.md
@README.md
@backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/subscribe/SubscribeStudentSlice.kt

Read only the parts named, each once:

- `scripts/adr/reader-test.sh` lines 1 to 44 (the header: what each agent sees and how a term counts).
- `.planning/quick/261202-ryw-decide-the-missing-definition-count-by-a/261202-ryw-SUMMARY.md`: the sections
  Reader-test rounds, Independent reads, Final lead, Limitations and Follow-ups for the orchestrator.
- `.planning/quick/261202-p44-name-dcb-as-an-established-approach-in-t/261202-p44-PLAN.md`: the section Lead revision
  rules (only for a revision or a claim fix).
- `.planning/quick/261202-p44-name-dcb-as-an-established-approach-in-t/261202-p44-SUMMARY.md`: the sections Sources and
  Fact sources checked (only for a claim fix).
- `docs/adr/0021-idempotency-keys-inside-the-decision.md` lines 83 to 87.
- `.claude/skills/verify-touched-modules/SKILL.md`, sections 2 and 4.
</context>

## Planning-time facts

Measured in the worktree `/Users/afanasyev/Development/axon5-dcb-courses/.claude/worktrees/agent-ad2dea81b68fcd6cb` at
HEAD 019679cb0edfef91dce5d18d884b6689ff65308a of branch `worktree-agent-ad2dea81b68fcd6cb`, working tree clean.

- `$H` is `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-tld-reader-test` (absent). Read only:
  `$HR` = `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-ryw-reader-test`, `$HQ` =
  `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-qiy-reader-test`, `$HP` =
  `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-p44-reader-test`.
- `git diff --quiet 12109a1 HEAD -- scripts docs` succeeds. `scripts/adr/reader-test.sh` equals `$HR/reader-test-new.sh`
  and `$HR/committed.sh`. `$HR/reader-test-f.sh` differs from it only in the subsection-extraction line, replaced by a
  copy of the whole input file. In `$HR/run-round.sh` and `$HR/independent-read.sh` the harness directory name occurs
  only in the `H=` line. `$HR/texts/n1.md` and `n2.md` equal the qiy copies.
- The round runner calls `$H/reader-test-<instrument>.sh <section> <idv plan> <out>`; the idv plan holds the
  `points-9061` block (lines 193 to 210). With a third argument it reads that file instead of the README.
- The ryw controls on this instrument: cal-n1-a, cal-n1-b, cal-n2-a and cal-n2-b each exited 1 with
  `dynamic consistency boundaries (dcb)` among the counted terms of the prose verdict. Rounds r1 to r4 each made 12
  calls in 62 to 66 s; independent reads 1 and 2 took about 3 minutes each.
- README.md at HEAD: lead 340 words in three paragraphs; the jsj README gate without its Gradle part and the p44 content
  gate pass; head checksum `cb07b953...`, Quick start checksum `bbb4f12e...`; vocabulary 76 lines. The lead holds the
  phrase that rounds r3 and r4 counted, so the back-reference count of Task 1 verify 4 is 1 at HEAD.
- Dry runs in the planner's scratchpad: the `tld-setup` block, with only `H=` pointed at a scratch directory, printed
  `harness ready` and derived a README instrument equal to `$HR/reader-test-f.sh`. A copy of README.md with the
  `tld-lead` block as lines 7 to 11 passed the jsj README gate without its Gradle part (340 words, every required
  string, every guard), Vale (silent, with the same configuration, on a file named README.md) and typos, and Task 1
  verify 4 (no protected phrase missing, back-reference count 0). Its lines 7 to 11 have SHA-256
  `459cae010a64309da4209181d11360e14abcf707d4a4867d92b9f81779ad8419`.
- Governed paths, live: README.md matches no glob of `governance/governed-paths.txt`.
- `claude --version` printed `2.1.333 (Claude Code)`. `estimate-calibration` returned factor 1 with 0 samples
  (confidence low).
- Worktree shell rules (idv to ryw): the sandbox refuses compound commands that mix git with loops, `&&` chains,
  redirects or `cd`, so run each git command on its own and every `<automated>` command with `bash` from a script file
  in the session scratchpad, extracted from this plan verbatim, in a fresh subdirectory `tld-verify` that no earlier
  task uses. In `bash`, grep and awk are the BSD ones: no empty alternative in `grep -E`, no regex intervals in awk; the
  interactive shell's `grep` is ugrep, so search with `grep -F` from `bash`. `TMPDIR` ends in a slash, so every harness
  path is written in full. BSD `sed -i` needs an argument, so no step uses it. Never pipe data through `echo` in zsh;
  use `printf '%s'` or a file. In jq never use `//` on a boolean (`false // x` is `x`).

## The save condition, from the code

What the subscription reads and what its save is conditioned on, as the code builds it:

- `SubscribeStudentSlice.kt` lines 141 to 155, `criteria(id)`: `EventCriteria.either` of the events tagged
  `course=<id>` of the types `CourseCreated`, `StudentSubscribed` and `StudentUnsubscribed`, and the events tagged
  `student=<id>` of the types `StudentRegistered`, `StudentSubscribed` and `StudentUnsubscribed`. The KDoc (lines 50 to
  66) names what they count: the course exists and its seats and seats taken; the student exists and the courses it
  holds. "a subscription conflicts only with a concurrent event that changes one of these two counts".
- `docs/adr/0021-idempotency-keys-inside-the-decision.md` lines 83 to 87: the idempotency interceptor sources the events
  tagged `idempotency=<key>` in the same unit of work, and `DefaultEventStoreTransaction.source` combines the criteria
  of every source call into the append condition.
- The DCB skill (lines 39 to 52): the store accepts the append only if no event matching the criteria was stored after
  the position the read returned; otherwise it refuses, and the command is retried. In this project the retry is the
  command service's own and bounded (`ConflictRetryProperties.kt` line 44, `DEFAULT_MAX_RETRIES = 25`).
- Event tags today: `CourseCreated` carries the course and course-name tags, `StudentSubscribed` and
  `StudentUnsubscribed` the course and student tags, `StudentRegistered` the student tag; `DecisionRecorded` carries
  only the decision tag. So every event that changes the course's seats or the student's courses lies in the condition.

The save-condition rule, which every wording of the condition in the lead keeps (the first wording and every revision):

1. It states a necessary condition of the save ("only if") and that the event store refuses the save otherwise.
2. Every event it names is covered by the append condition: events of the subscription's course that create it or take
   or free one of its seats, events of its student that register it or change the courses it holds, or events of the
   command's own idempotency key. It never names every event of the course or the student, nor events of other courses
   or students. Naming fewer events than the condition covers keeps the "only if" true.
3. The time is after the command read: an event stored meanwhile, never an event that is altered, and never a read that
   is run again.
4. It says which events count in its own words, with no back-reference to an earlier clause: no "that" or "the same"
   before "read", and no description of events by their fit to a read.

## The new lead

Derivation of the wording (Claude's discretion within the orchestrator decision):

- The orchestrator's candidate "saves its new event only if no event about that course's seats or that student's
  courses was stored after it read them" names the events by the two rules they guard, which rule 2 allows, and needs no
  DCB word. It adds 7 words to the 340-word lead, and every other clause of the lead is either an accuracy fix, a
  required string or a judges' point.
- So the condition ends in "was stored meanwhile" (rule 3, 4 words more than the clause it replaces), and the sentence
  pays for it: "its course and its student" becomes "its course and student" (1 word), and "reads the events of both
  that it needs" becomes "reads the events it needs" (3 words), which also drops a pronoun reference. The lead stays at
  340 words.
- The comma in "decides, and saves" goes, because the p44 Lead revision rules forbid the serial comma.
- Nothing else changes: paragraphs 1 and 3 and every other sentence of paragraph 2 are byte-identical to 68b6f6d.

The clause it replaces, at 68b6f6d, for the record: "the subscription reads the events of both that it needs,
decides, and saves its new event only if the same read would now return no new event".

The `tld-lead` block is README.md lines 7 to 11 after the change:

```markdown
<!-- tld-lead:begin -->
Two students press Subscribe for a course's last free seat at the same moment: one must get it and the other a clear "course full", and no student may hold more than three courses. In the usual Axon Framework 4 design, the course and each student are separate aggregates. Both subscriptions change the course aggregate, so Axon runs them in turn or they collide on its version: the seat is safe. But the three-course limit lives in the student aggregate, which a subscription does not change, so a student who already holds two courses and subscribes to two more at once can end up with four until a saga notices and undoes one.

This project replaces aggregates with a technique in which each command keeps its rules consistent over a boundary, the set of events it reads and its save checks, and chooses that boundary itself, so the boundary is dynamic: Dynamic Consistency Boundaries (DCB). Sara Pellegrini introduced the technique, named later, in her 2023 article series ["Killing the Aggregate"](https://sara.event-thinking.io/2023/04/kill-aggregate-chapter-1-I-am-here-to-kill-the-aggregate.html), which argues that each decision should guard only the events it depends on, not a whole aggregate. [dcb.events](https://dcb.events/) describes the technique and lists libraries implementing it, among them this project's framework, Axon Framework 5, the successor of Axon Framework 4. A subscription's boundary holds the events of its course and student, not one aggregate's, so one save guards both rules: the subscription reads the events it needs, decides and saves its new event only if no event about that course's seats or that student's courses was stored meanwhile. The event store refuses the save otherwise; this project runs the command again, up to a fixed number of times, so the second student finds the course full and both rules hold.

The project enforces three rules this way, each tested with concurrent commands against a real event store: unique course names, course capacity and at most three courses per student. It is a reference implementation built to production standards: every change passes tests, formatting, static analysis and licence checks in CI.
<!-- tld-lead:end -->
```

## Lead revision rules

Every change of the lead after the `tld-lead` block, for a counted term or for a read finding, keeps these rules:

- Only lines 7 to 11 change, and only the sentence that holds the counted term or the claim the read found false or
  misleading. The title, the badges and every line from `## Quick start` stay byte-identical.
- The p44 plan's Lead revision rules hold in full, with one restriction: a claim about something outside the repository
  rests only on a row of `$HP/sources/quotes.tsv` (no new fetch); a claim that would need a new outside fact is narrowed
  or left out.
- The save-condition rule above holds for every wording of the condition.
- Every protected phrase of Task 1 verify 4 stays verbatim, and the back-reference count of Task 1 verify 4 stays 0.
- The jsj README gate (Task 1 verify 2), the p44 content gate (Task 1 verify 3) and Task 1 verify 4 pass before the
  commit.

## Round rules

- **Instrument and verdict.** Every round is `mise x -- bash "$H/run-round.sh" f r<k>` on the committed lead in the
  tree, and every control `mise x -- bash "$H/run-round.sh" f ctl-<x> "$H/texts/<x>.md"`, each one foreground call with
  the tool timeout at 600000 ms. The prose verdict (`<label>/prose-verdict-9061.json`) decides, badge alt texts set
  aside as in idv to ryw, and the verdict as computed (`<label>/verdict-9061.json`) is recorded beside it. A label that
  ends with exit status 2 is run again once with the same command (the runner archives the first attempt).
- **Controls.** `ctl-n1` and `ctl-n2`, once each, before any README change. Each must exit 1 with a prose-verdict
  counted term that matches `dynamic consistency boundar|^dcb$`. When one does not, the task stops before any README
  change (outcome `stopped`, reason starting `control`), because a README pass on an instrument that no longer keeps a
  missing definition counted would prove nothing.
- **Budget.** Labels r1 to r6 for rounds and confirming rounds together; independent reads 1 to 3. The task passes only
  with a passing round, then a clean independent read, then a passing confirming round on the text that read checked.
- **After a failed round k.** Read the prose verdict and, for each reader i, `retelling-9061-<i>.json`,
  `definitions-9061-<i>.json`, `judged-9061-<i>.json` and `counted-9061-<i>.json` in `$H/out/r<k>`. For each counted
  term, take the `text_would_need_to_say` of each reader whose counted list holds it, with the judge's decision, and
  check it against the lead. The missing definition is real when the lead says nowhere what the term means or names: a
  use of the term, a description near it that the lead does not tie to the term, or a back-reference (a pronoun or a
  demonstrative phrase whose meaning the reader must recover from an earlier clause) is not a definition. Record each
  check with the lead's closest words in `$H/notes.md`.
  - At least one counted term with a real missing definition: revise the lead to give that definition in plain words
    where the term first appears, or reword so the term is not needed, within the Lead revision rules. Commit README.md
    alone with `docs(quick-261202-tld): revise the README lead after reader-test round <k>` and run the next label.
  - Otherwise (no counted term; every counted term's requested definition is already in the lead; or the failure is a
    counted outside reference, fewer than two clear readers or a heading conveyed by fewer than two judges): no text
    change, and the next label reruns the same committed text.
- **Stop** (outcome `stopped`, recorded with its reason): a control that does not fail as above; after a failed round,
  when fewer than two labels remain (r5 or r6 failed); when one item, a counted term or a counted outside reference in
  its normalised form, is counted in a second round; when independent read 3 is not clean; when a label or read ends
  with exit status 2 a second time.
- **Independent read k** (k = 1, 2, 3), only after a passing round: `mise x -- bash "$H/independent-read.sh" <k>` in the
  foreground with the tool timeout at 600000 ms; when it outlasts that, run it in the background with a log and wait as
  section 4 of the verify-touched-modules skill says, leaving nothing running. It is a fresh `opus` agent with the tools
  Read, Grep, Glob and WebFetch only, in safe mode, told to check every claim against the repository and every outside
  claim against its fetched source. Clean means no claim with verdict false or misleading and every link URL of the
  lead (trailing slash aside) in the evidence of some claim. Fix every false or misleading claim with the smallest
  accurate wording checked against its source (the repository, a row of `$HP/sources/quotes.tsv`, or the Axon
  Framework reference through Context7), within the Lead revision rules; commit README.md alone with
  `docs(quick-261202-tld): fix the README lead claims independent read <k> found misleading`; the next read runs on the
  fixed text. Check every unverifiable claim yourself and record the result. A read that is not clean only because it
  cited no evidence for a link is repeated on the same text as the next k.
- **Confirming round.** After a clean read, the next label on that same text; it must pass the prose verdict. When it
  fails, return to "After a failed round" within the budget; a text change made there needs a new clean read before the
  next confirming round.

## Harness

Every file lives in `$H`; every script runs from the checkout root through `mise x -- bash <script>` (jq on PATH) and
contains no git. The executor creates `$H` with `mkdir` (when it exists from an earlier attempt, it is first moved to
`$H.attempt-<n>`, the first free n), extracts the `tld-setup` block with
`awk -v b=tld-setup '$0 == "<!-- " b ":begin -->" { f = 1; next } $0 == "<!-- " b ":end -->" { f = 0 } f' .planning/quick/261202-tld-reword-the-save-condition-of-the-readme-/261202-tld-PLAN.md`
redirected to `$H/setup.sh`, and runs `mise x -- bash "$H/setup.sh"` with its output redirected to `$H/setup.log`,
whose last line must be `harness ready: $H`. A failed check is reported, never patched in the block or in a copied
file; `setup.sh` never runs after the first control has started.

- `reader-test-committed.sh`: the committed script, the instrument every label uses through F.
- `reader-test-f.sh`: F, the committed script with only its subsection-extraction line replaced by a copy of the whole
  input file, so it reads the README title, badges and lead; equal to the ryw F.
- `run-round.sh`, `independent-read.sh` and `prose-verdict.jq`: the ryw copies, with only the `H=` line changed in the
  two scripts.
- `texts/n1.md`, `texts/n2.md`: the negative controls N1 and N2; `points-9061.txt`: the judges' points, for the record.

```bash
<!-- tld-setup:begin -->
#!/usr/bin/env bash
# Builds the harness of quick task 261202-tld in $H, from the checkout root. It checks that the committed reader test
# is the instrument 261202-ryw adopted (12109a1) and keeps a copy, derives the README instrument F exactly as ryw did,
# copies the ryw round runner, independent read and prose verdict with only the H= line changed, copies the negative
# controls N1 and N2, and checks that the README points block is in place. Any failed check stops it with a non-zero
# exit status. It writes nothing outside $H.
set -eu
H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-tld-reader-test
HR=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-ryw-reader-test
HQ=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-qiy-reader-test
S=scripts/adr/reader-test.sh
PI=.planning/quick/261202-idv-make-the-readme-lead-pass-a-sound-reader/261202-idv-PLAN.md
derive() { awk '/^awk / && /Coming from aggregates/ && !d { print "cp \"$adr\" \"$out/text-$n.md\""; d = 1; next } { print }' "$1"; }
mkdir "$H/texts" "$H/out" "$H/indep"
test -x "$S"
cmp "$S" "$HR/reader-test-new.sh"
cp "$S" "$H/reader-test-committed.sh"
derive "$S" >"$H/reader-test-f.sh"
cmp "$H/reader-test-f.sh" "$HR/reader-test-f.sh"
test "$(diff "$S" "$H/reader-test-f.sh" | grep -c '^[<>]')" = 2
cp "$HR/prose-verdict.jq" "$H/prose-verdict.jq"
test "$(head -n 1 "$H/prose-verdict.jq")" = "$(grep -m1 '^def norm:' "$S")"
for f in run-round.sh independent-read.sh; do
  sed 's|261202-ryw-reader-test|261202-tld-reader-test|' "$HR/$f" >"$H/$f"
  test "$(diff "$HR/$f" "$H/$f" | grep -c '^[<>] H=')" = 2
  test "$(diff "$HR/$f" "$H/$f" | wc -l | tr -d ' ')" = 4
done
for t in n1 n2; do
  cmp "$HR/texts/$t.md" "$HQ/texts/$t.md"
  cp "$HR/texts/$t.md" "$H/texts/$t.md"
done
awk -v b=points-9061 '$0 == "<!-- " b ":begin -->" { f = 1; next } $0 == "<!-- " b ":end -->" { f = 0 } f' "$PI" >"$H/points-9061.txt"
test "$(grep -c '^With DCB$' "$H/points-9061.txt")" = 1
echo "harness ready: $H"
<!-- tld-setup:end -->
```

<tasks>

<task type="tracer">
  <name>Task 1: Harness, the negative controls, the new save-condition wording committed, and round r1 on it</name>
  <files>README.md</files>
  <read_first>README.md lines 1 to 13; this plan's sections Planning-time facts, The save condition, from the code, The new lead, Lead revision rules, Round rules and Harness; `SubscribeStudentSlice.kt` lines 50 to 66 and 130 to 156; `docs/adr/0021-idempotency-keys-inside-the-decision.md` lines 83 to 87; `scripts/adr/reader-test.sh` lines 1 to 44; the ryw SUMMARY sections Reader-test rounds and Independent reads</read_first>
  <precondition>`/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-ryw-reader-test/reader-test-new.sh`, its `texts/n1.md` and `texts/n2.md`, and `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-p44-reader-test/sources/quotes.tsv` exist, and `claude` is on PATH.</precondition>
  <reversibility rating="reversible">The README change is one revertible commit; the harness lives outside the checkout.</reversibility>
  <action>
1. Record the start time (`date -u`), `claude --version`, and a print-mode probe with `sonnet`, safe mode and no tools
   (it must answer). Create the session-scratchpad subdirectory `tld-verify` and extract every `<automated>` command of
   this plan into its own script file there, verbatim.
2. Build the harness as the section Harness says (mkdir, extract `tld-setup`, run it, check the last line of
   `$H/setup.log`). Start `$H/notes.md` with the time, the HEAD hash and the harness result; append to it after every
   label, check and read, so the record survives a context reset.
3. Run the two controls as the Round rules say: `mise x -- bash "$H/run-round.sh" f ctl-n1 "$H/texts/n1.md"`, then the
   same for `ctl-n2` and `n2.md`. Record each exit status, the prose verdict's counted terms and outside references,
   the readers that listed the name and, for each, its `text_would_need_to_say` and the judge's decision. When a
   control does not exit 1 with the name counted, write `stopped` and, on a second line, `control ctl-<x> did not fail
   with the name counted` to `$H/outcome.txt`, make no README change, and continue with Task 3.
4. Install the wording of the orchestrator decision as derived in the section The new lead: write the first six lines
   of README.md, the `tld-lead` block (extracted with the same awk as the setup block, `-v b=tld-lead`) and README.md
   from line 12 to the end into `$H/README.tld.md`, then copy that file over README.md. Check that lines 7 to 11 of
   README.md equal the block, then run Task 1 verify 2, 3 and 4 until all pass. A failure here is reported with its
   output; the block is never edited.
5. Commit README.md alone with
   `docs(quick-261202-tld): name the events the README save condition checks by what they are about` and the session's
   attribution trailer, the git commands each on their own.
6. Run round r1: `mise x -- bash "$H/run-round.sh" f r1`. Record it in `$H/notes.md` as the Round rules say; the round
   loop continues in Task 2.
  </action>
  <verify>
    <automated>H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-tld-reader-test; P=.planning/quick/261202-tld-reword-the-save-condition-of-the-readme-/261202-tld-PLAN.md; bad=0; test "$(tail -n 1 "$H/setup.log")" = "harness ready: $H" || bad=1; awk -v b=tld-setup '$0 == "<!-- " b ":begin -->" { f = 1; next } $0 == "<!-- " b ":end -->" { f = 0 } f' "$P" | cmp -s - "$H/setup.sh" || bad=1; cmp -s scripts/adr/reader-test.sh "$H/reader-test-committed.sh" || bad=1; for c in n1 n2; do test -s "$H/out/ctl-$c.exit.txt" || bad=1; done; if grep -q '^control' "$H/outcome.txt" 2>/dev/null; then git diff --quiet 019679c HEAD -- README.md || bad=1; test -z "$(ls -d "$H"/out/r[1-6] 2>/dev/null)" || bad=1; else cs=$(git log --reverse --format=%H 019679c..HEAD -- README.md) || bad=1; c=$(printf '%s\n' "$cs" | head -n 1); test -n "$c" || bad=1; t=$(git show "$c:README.md") || bad=1; printf '%s\n' "$t" | sed -n 7,11p | cmp -s - <(awk -v b=tld-lead '$0 == "<!-- " b ":begin -->" { f = 1; next } $0 == "<!-- " b ":end -->" { f = 0 } f' "$P") || bad=1; printf '%s\n' "$t" | awk '/^# /{s=1} s && /^## /{exit} s' | cmp -s - "$H/out/r1.lead.md" || bad=1; case "$(cat "$H/out/r1.exit.txt" 2>/dev/null)" in 0|1) ;; 2) grep -q '^stopped' "$H/outcome.txt" || bad=1 ;; *) bad=1 ;; esac; test "$H/out/r1.exit.txt" -nt "$H/out/ctl-n2.exit.txt" || bad=1; fi; test "$bad" = 0  # harness built from the block, with the committed script [HEAD=absent EXPECT==present GUARD MUTATION: a patched setup.sh or an edited reader test turns it red]; both controls ran [HEAD=absent EXPECT==present GUARD MUTATION: a skipped control turns it red]; control stop: README unchanged since 019679c and no round [HEAD=absent EXPECT==present GUARD MUTATION: a round after a failed control turns it red]; otherwise the first README commit of this task carries exactly the tld-lead block, r1 read that commit's lead, ended 0 or 1, after the controls [HEAD=absent EXPECT==present GUARD MUTATION: a hand-edited first wording, or r1 run on another text, turns it red]</automated>
    <automated>r=README.md; v=config/vale/styles/config/vocabularies/Courses/accept.txt; p=$(awk 'NR > 6 && /^## /{exit} NR > 6 && NF' "$r"); n=$(printf '%s\n' "$p" | wc -l | tr -d ' '); test "$(head -n 6 "$r" | shasum -a 256 | cut -c1-64)" = cb07b9532115da32812383dbbf5769d11d185ed44bfaf3b45d1ac901caa62eaf && test "$(sed -n '/^## Quick start$/,$p' "$r" | shasum -a 256 | cut -c1-64)" = bbb4f12e3347b1efa6160fc13897edf0376905fa815649669a29c0d8dbff5379 && test "$n" -ge 2 && test "$n" -le 3 && test "$(printf '%s\n' "$p" | grep -cE '^(#|[-*>|]|[0-9]+\.)')" = 0 && test "$(printf '%s\n' "$p" | wc -w | tr -d ' ')" -le 340 && miss=$(for s in 'Dynamic Consistency Boundaries (DCB)' 'Axon Framework 4' 'Axon Framework 5' 'aggregate' 'saga' 'capacity' 'three courses' 'unique' 'production' ' CI' 'Killing the Aggregate' '](https://sara.event-thinking.io/2023/04/kill-aggregate-chapter-1-I-am-here-to-kill-the-aggregate.html)' 'Sara Pellegrini' 'usual Axon Framework 4' 'already holds two courses' 'collide on its version'; do printf '%s' "$p" | grep -qF -- "$s" || printf '%s\n' "$s"; done) && test -z "$miss" && printf '%s\n' "$p" | awk 'NR == 1 { ok = index($0, "seat") > 0 && index($0, "aggregate") > 0 } { if (!d && index($0, "DCB")) { d = NR; dok = index($0, "DCB") == index($0, "Dynamic Consistency Boundaries (DCB)") + 32 } if (!c && index(tolower($0), "consistency boundar")) c = NR } END { exit !(ok && d >= 2 && dok && c >= 2) }' && test "$(printf '%s\n' "$p" | grep -ciE 'transfer|schedul|waiting list|observab|Axon Server')" = 0 && test "$(printf '%s\n' "$p" | grep -ciE '(events?|them) (has |have )?(changed|change)|may change|none of those events|many concurrent|sequence number')" = 0 && printf '%s\n' "$p" | awk 'index($0, "this project") && $0 ~ /fixed number|up to [0-9]+ |bounded|limited number/ && $0 ~ /again|retr|rerun/ { ok = 1 } END { exit !ok }' && awk 'prev == "Paketo" && $0 == "Pellegrini" { ok = 1 } { prev = $0 } END { exit !ok }' "$v" && test "$(wc -l < "$v" | tr -d ' ')" = 76 && out=$(mise x -- vale --no-global --config .vale.ini --output=line "$r") && test -z "$out" && mise x -- typos --isolated --config _typos.toml --force-exclude "$r" && mise x -- editorconfig-checker && mise x -- reuse lint && mise x -- ./gradlew checkToolingInventory checkUpstreamRecords spotlessCheck --console=plain  # the jsj README gate, verbatim from the ryw plan (Task 3 verify 1): head and Quick start checksums [HEAD=present EXPECT==present GUARD MUTATION: an edited title, badge or line below the lead turns it red]; paragraphs, at least two [HEAD=3 EXPECT>=2 GUARD MUTATION: a one-paragraph lead turns it red]; paragraphs, at most three [HEAD=3 EXPECT<=3 GUARD MUTATION: a fourth paragraph turns it red]; list, table, heading or quote lines [HEAD=0 EXPECT==0 GUARD MUTATION: a bullet list in the lead turns it red]; words [HEAD=340 EXPECT<=340 GUARD MUTATION: one word over the cap turns it red]; missing required strings [HEAD=0 EXPECT==0 GUARD MUTATION: dropping the version wording or the chapter 1 link turns it red]; scenario first and the name defined where first used [HEAD=present EXPECT==present GUARD MUTATION: the fedc2c2 lead exits 1]; later-phase words [HEAD=0 EXPECT==0 GUARD MUTATION: naming the event-store product turns it red]; accuracy guard [HEAD=0 EXPECT==0 GUARD MUTATION: the eq0 round-4 text counts 1]; retry attributed and bounded [HEAD=present EXPECT==present GUARD MUTATION: an unbounded or Axon-attributed retry turns it red]; vocabulary [HEAD=76 EXPECT==76 GUARD MUTATION: a new vocabulary entry turns it red]; Vale, typos, editorconfig-checker, reuse lint and the three Gradle checks [HEAD=present EXPECT==present GUARD MUTATION: a Vale alert on a new link text turns it red]</automated>
    <automated>HP=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-p44-reader-test; t="$HP/sources/quotes.tsv"; p=$(awk 'NR > 6 && /^## /{exit} NR > 6 && NF' README.md); bad=0; printf '%s\n' "$p" | awk 'NR == 2 { i = index($0, ". "); n = index($0, "Dynamic Consistency Boundaries (DCB)"); ok = n > 0 && (i == 0 || n < i) && index($0, "Sara Pellegrini") > 0 && index($0, "](https://") > 0 } END { exit !ok }' || bad=1; mise x -- bash "$HP/check-quotes.sh" >/dev/null || bad=1; u=$(printf '%s\n' "$p" | grep -oE '\]\(https://[^)]+\)' | sed 's/^](//; s/)$//'); test -n "$u" || bad=1; for x in $u; do cut -f2 "$t" | grep -qxF -- "$x" || bad=1; done; test "$bad" = 0  # the p44 content gate, verbatim from the ryw plan (Task 3 verify 2): the name in the first sentence of paragraph 2 with Sara Pellegrini and a link there [HEAD=present EXPECT==present GUARD MUTATION: the b1a894c lead exits 1]; every p44 quote still in its saved page [HEAD=present EXPECT==present GUARD MUTATION: one changed word in a quote row turns it red]; every link of the lead has a quoted p44 source [HEAD=present EXPECT==present GUARD MUTATION: a link to an unquoted page turns it red]</automated>
    <automated>if grep -q '^control' /var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-tld-reader-test/outcome.txt 2>/dev/null; then git diff --quiet 019679c HEAD -- README.md; else p=$(awk 'NR > 6 && /^## /{exit} NR > 6 && NF' README.md); miss=$(for s in 'so Axon runs them in turn or they collide on its version: the seat is safe' 'which a subscription does not change' 'Sara Pellegrini introduced the technique, named later, in her 2023 article series' "among them this project's framework, Axon Framework 5, the successor of Axon Framework 4" 'not one aggregate' 'only if' 'The event store refuses the save otherwise; this project runs the command again, up to a fixed number of times'; do printf '%s' "$p" | grep -qF -- "$s" || printf '%s\n' "$s"; done); test -z "$miss" && test "$(printf '%s\n' "$p" | grep -ciE 'that read|same read|matching')" = 0; fi  # missing protected phrases, the accuracy fixes of eq0 to ryw verbatim [HEAD=0 EXPECT==0 GUARD MUTATION: a revision that drops "named later" or the in-turn wording turns it red]; back-references to the command's read in the lead [HEAD=1 EXPECT==0 GUARD MUTATION: the 68b6f6d or bd4bfc1 lead counts 1]; after a control stop, README unchanged since 019679c [HEAD=present EXPECT==present GUARD MUTATION: a README commit after a failed control turns it red]</automated>
  </verify>
  <done>The harness is built from its block on the committed reader test; N1 and N2 each ran once and failed with the name counted (or the task stopped there with README unchanged); the first README commit of this task carries exactly the tld-lead block and passes the jsj README gate, the p44 content gate and the protected-phrase gate; round r1 ran on that commit.</done>
</task>

<task type="auto">
  <name>Task 2: Round loop, independent read with claim fixes, and the confirming round</name>
  <files>README.md</files>
  <read_first>this plan's sections Round rules, Lead revision rules and The save condition, from the code; `$H/notes.md`; `$H/out/r1/prose-verdict-9061.json`; the p44 plan's section Lead revision rules and the p44 SUMMARY sections Sources and Fact sources checked (only before a revision or a claim fix)</read_first>
  <precondition>Task 1 verify 1 passes, and `$H/outcome.txt` does not exist or does not start a line with `control`.</precondition>
  <reversibility rating="reversible">Each README revision is its own revertible commit.</reversibility>
  <action>
1. When `$H/outcome.txt` records a control stop, go to Task 3.
2. Round loop from the result of r1, by the Round rules: after a failed round, the real-missing-definition check of each
   counted term against the lead, recorded with the reader's words, the judge's decision and the lead's closest words;
   then a revision within the Lead revision rules (Task 1 verify 2, 3 and 4 pass before the commit) or a rerun of the
   same text; until a stop rule holds or a round passes.
3. After a passing round, independent read k (`mise x -- bash "$H/independent-read.sh" <k>`), a fresh `opus` agent with
   read-only tools and WebFetch. Record every claim with its verdict and evidence. Fix each false or misleading claim
   by the Round rules (smallest accurate wording, checked against the repository, a p44 quote row or the Axon Framework
   reference through Context7, within the save-condition rule when the claim is the save condition), with Task 1
   verify 2, 3 and 4 passing before the commit; the next read runs on the fixed text. Check every unverifiable claim
   yourself and record the result.
4. After a clean read, the confirming round on that same text (the next label).
5. Write `passed`, or `stopped` with the stop reason on a second line, to `$H/outcome.txt`.
  </action>
  <verify>
    <automated>H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-tld-reader-test; o=$(head -n 1 "$H/outcome.txt"); why=$(sed -n 2p "$H/outcome.txt"); bad=0; rs=$(ls -d "$H"/out/r[1-6] 2>/dev/null); n=$(printf '%s\n' "$rs" | grep -c .); last=$(printf '%s\n' "$rs" | tail -n 1); ctl=1; for c in n1 n2; do if [ "$(cat "$H/out/ctl-$c.exit.txt" 2>/dev/null)" != 1 ] || ! mise x -- jq -e 'any(.unexplained_terms[]; test("dynamic consistency boundar|^dcb$"))' "$H/out/ctl-$c/prose-verdict-9061.json" >/dev/null 2>&1; then ctl=0; fi; done; dup=$(for x in $rs; do mise x -- jq -r '(.unexplained_terms + .outside_references) | unique[]' "$x/prose-verdict-9061.json" 2>/dev/null; done | sort | uniq -d); lp=0; if [ -n "$last" ] && mise x -- jq -e .pass "$last/prose-verdict-9061.json" >/dev/null 2>&1; then lp=1; fi; case "$o" in passed) test "$ctl" = 1 || bad=1; test "$n" -ge 2 || bad=1; test "$lp" = 1 || bad=1; awk '/^# /{s=1} s && /^## /{exit} s' README.md | cmp -s - "$last.lead.md" || bad=1; early=0; for x in $rs; do if [ "$x" != "$last" ] && mise x -- jq -e .pass "$x/prose-verdict-9061.json" >/dev/null 2>&1; then early=1; fi; done; test "$early" = 1 || bad=1; test -z "$dup" || bad=1; rd=$(ls "$H"/indep/read-[1-3].json | tail -n 1); mise x -- jq -e '[.structured_output.claims[] | select(.verdict == "false" or .verdict == "misleading")] | length == 0' "$rd" >/dev/null || bad=1; awk 'NR > 6 && /^## /{exit} NR > 6' README.md | cmp -s - "${rd%.json}.text.md" || bad=1; for u in $(awk 'NR > 6 && /^## /{exit} NR > 6' README.md | grep -oE '\]\(https://[^)]+\)' | sed 's/^](//; s/)$//; s|/$||'); do mise x -- jq -e --arg u "$u" 'any(.structured_output.claims[]; .evidence | contains($u))' "$rd" >/dev/null || bad=1; done; test "$last.lead.md" -nt "$rd" || bad=1 ;; stopped) if [ "$ctl" = 0 ]; then case "$why" in control*) ;; *) bad=1 ;; esac; test "$n" = 0 || bad=1; git diff --quiet 019679c HEAD -- README.md || bad=1; else ok=0; if [ "$lp" = 0 ] && { [ -n "$dup" ] || [ "$n" -ge 5 ] || [ "$(cat "$last.exit.txt")" = 2 ]; }; then ok=1; fi; if [ -e "$H/indep/read-3.json" ]; then ok=1; fi; test "$ok" = 1 || bad=1; fi ;; *) bad=1 ;; esac; test "$bad" = 0  # passed: both controls failed with the name counted, two to six labels, the last passed and read the lead in the tree, an earlier round passed, no item counted in two rounds, the last read clean, on the lead in the tree, citing every link, and the confirming round after it [HEAD=absent EXPECT==present GUARD MUTATION: a single lucky round, a text change after the read, or a pass claimed after an item counted twice turns it red]; stopped after a control: no round and README unchanged since 019679c [HEAD=absent EXPECT==present GUARD MUTATION: a round run after a failed control turns it red]; stopped otherwise: a stop rule holds (an item counted twice, r5 or r6 failed, a second exit 2, or read 3 used) [HEAD=absent EXPECT==present GUARD MUTATION: stopping early with labels left and no repeated item turns it red]</automated>
  </verify>
  <done>Passed: a round passed, the last independent read of the final committed lead reports no false and no misleading claim and cites every link, and a confirming round on that same text passed, within six labels and three reads, with no item counted in two rounds and every revision justified by a recorded real missing definition or a read finding. Or a stop rule ended the task, recorded in `$H/outcome.txt` with its reason.</done>
</task>

<task type="auto">
  <name>Task 3: Final gates, the SUMMARY, and the open items of the seven earlier SUMMARYs</name>
  <files>.planning/quick/261202-tld-reword-the-save-condition-of-the-readme-/261202-tld-SUMMARY.md, .planning/quick/261202-ryw-decide-the-missing-definition-count-by-a/261202-ryw-SUMMARY.md, .planning/quick/261202-qiy-count-an-unexplained-term-only-when-the-/261202-qiy-SUMMARY.md, .planning/quick/261202-p44-name-dcb-as-an-established-approach-in-t/261202-p44-SUMMARY.md, .planning/quick/261202-kmv-find-what-readers-need-to-accept-the-dcb/261202-kmv-SUMMARY.md, .planning/quick/261202-jsj-calibrate-the-reader-test-persona-and-pa/261202-jsj-SUMMARY.md, .planning/quick/261202-idv-make-the-readme-lead-pass-a-sound-reader/261202-idv-SUMMARY.md, .planning/quick/261202-eq0-rewrite-the-readme-lead-paragraph-for-a-/261202-eq0-SUMMARY.md</files>
  <read_first>`$H/notes.md` and `$H/outcome.txt`; the `## Open item for the author` sections of the p44, kmv, jsj, idv and eq0 SUMMARYs; the `## Open items closed` section of the qiy SUMMARY; the `## Follow-ups for the orchestrator` section of the ryw SUMMARY</read_first>
  <precondition>`/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-tld-reader-test/outcome.txt` exists and Task 2 verify 1 passes.</precondition>
  <reversibility rating="reversible">SUMMARY edits are planning records left uncommitted for the orchestrator.</reversibility>
  <action>
1. Final gates on the final tree: Task 1 verify 2, 3 and 4 and Task 3 verify 1, each recorded with its result. When
   nothing under `backend/`, `build-logic/`, `docs/` or `tooling/` changed (Task 3 verify 1 proves it), no module
   check, architecture suite, coverage rule or Qodana run applies; say so, and name the README checks of section 2 of
   the verify-touched-modules skill that ran inside Task 1 verify 2. Confirm that no harness process is left running.
2. Write `.planning/quick/261202-tld-reword-the-save-condition-of-the-readme-/261202-tld-SUMMARY.md` from the summary
   template, with the front matter `outcome: passed` only when `$H/outcome.txt` says `passed`, otherwise
   `outcome: not-passed`, and these sections: `## Harness` (`$H`, the setup result, the instrument equal to the ryw copy
   of 12109a1); `## Negative controls` (each control's exit, counted terms and references, and each reader's words on
   the name with the judge's decision, verbatim); `## The new wording` (the derivation and the save-condition rule of
   this plan, with the code lines and the word accounting, and the 68b6f6d clause it replaced); `## Reader-test rounds`
   (a row per label: label, text commit, exit, prose-verdict counted terms and references, `set_aside_badge_only`,
   clear, judges S / A / D, pass, the verdict as computed, `listed_without_missing_definition`, readers listing the
   name; after each failed round every counted term with each reader's `text_would_need_to_say` verbatim and the
   judge's decision, the real-missing-definition check with the lead's closest words, and the revision or rerun that
   followed); `## Independent reads` (per read every claim with verdict and evidence, the fixes with their commits, the
   executor's own checks of unverifiable claims); `## Final lead` (lines 7 to 11 verbatim, word count, commit, and the
   first reader's `with_dcb` retelling of the last round); `## Environment` (`$H`, `claude --version`, `sonnet` for
   every reader, follow-up, definition-judge and judge call, `opus` for the reads, time span); `## Gates` (every verify
   command of this plan with its result; one that does not apply to the outcome named as such);
   `## Limitations` (the reader task still calls the text a subsection of an architecture decision record and names
   the abbreviation; the title uses the abbreviation; badge alt texts are set aside; three readers per run; one run per
   control; the definition judge decides what the reader asks from the reader's words, not whether the text defines the
   term; outside pages can change after their fetch time); `## Open items closed`; `## Follow-ups for the orchestrator`
   (any item the evidence raises, or "none"); `## Commits` (each commit with its subject; the eight SUMMARY files, this
   one and the ryw, qiy, p44, kmv, jsj, idv and eq0 SUMMARYs, left uncommitted for the quick-task orchestrator's docs
   commit, stated in so many words).
3. Close the open items with the Edit tool, history otherwise unchanged. In the p44, kmv, jsj, idv and eq0 SUMMARYs
   insert, immediately before the sentence `The original text of this item follows.`, one or two sentences: "Then taken
   up by quick task 261202-tld
   (`.planning/quick/261202-tld-reword-the-save-condition-of-the-readme-/261202-tld-SUMMARY.md`), ..." naming the
   orchestrator decision it implemented (bd4bfc1's corrected claims kept, the save condition reworded from the code with
   no back-reference, the committed reader test unchanged, N1 and N2 run once), and the outcome: "resolved" with the
   final README commit only when the outcome is `passed`, otherwise "not resolved" with the stop reason. In the qiy
   SUMMARY's `## Open items closed`, add one paragraph with the same content right after the paragraph that begins
   `Then taken up by quick task 261202-ryw`. In the ryw SUMMARY, add one paragraph with the same content at the end of
   `## Follow-ups for the orchestrator`, right before the `## Commits` heading, answering its README decision item.
  </action>
  <verify>
    <automated>H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-tld-reader-test; d=$(git diff --name-only 019679c HEAD -- . ':(exclude).planning') && test -z "$(printf '%s\n' "$d" | grep -vxF README.md | grep -v '^$')" && st=$(git status --porcelain -- . ':(exclude).planning') && test -z "$st" && git diff --quiet 019679c HEAD -- scripts docs backend build-logic tooling && cmp -s scripts/adr/reader-test.sh "$H/reader-test-committed.sh"  # files changed outside .planning since 019679c beyond README.md [HEAD=0 EXPECT==0 GUARD MUTATION: a harness file in the checkout or an edited ADR turns it red]; uncommitted or untracked files outside .planning [HEAD=0 EXPECT==0 GUARD MUTATION: a stray file in the repository root turns it red]; scripts, docs, backend, build-logic and tooling unchanged, and the reader test equal to the harness copy [HEAD=absent EXPECT==present GUARD MUTATION: an edited reader test turns it red]</automated>
    <automated>H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-tld-reader-test; S=.planning/quick/261202-tld-reword-the-save-condition-of-the-readme-/261202-tld-SUMMARY.md; Q=.planning/quick; bad=0; for t in p44 kmv jsj idv eq0; do f=$(ls "$Q"/261202-$t-*/261202-$t-SUMMARY.md); awk '/261202-tld/ && !t { t = NR } /The original text of this item follows\./ { o = NR } END { exit !(t && o && t <= o) }' "$f" || bad=1; done; f=$(ls "$Q"/261202-qiy-*/261202-qiy-SUMMARY.md); awk '/^## Open items closed/ { s = 1; next } s && /^## / { exit } s && /261202-tld/ { ok = 1 } END { exit !ok }' "$f" || bad=1; f=$(ls "$Q"/261202-ryw-*/261202-ryw-SUMMARY.md); awk '/^## Follow-ups for the orchestrator/ { s = 1; next } s && /^## / { exit } s && /261202-tld/ { ok = 1 } END { exit !ok }' "$f" || bad=1; for h in Harness 'Negative controls' 'The new wording' 'Reader-test rounds' 'Independent reads' 'Final lead' Environment Gates Limitations 'Open items closed' 'Follow-ups for the orchestrator' Commits; do grep -q "^## $h" "$S" || bad=1; done; if [ "$(head -n 1 "$H/outcome.txt")" = passed ]; then grep -q '^outcome: passed$' "$S" || bad=1; else grep -q '^outcome: not-passed$' "$S" || bad=1; fi; grep -qF 'left uncommitted' "$S" || bad=1; mise x -- typos --isolated --config _typos.toml --force-exclude "$S" "$Q"/261202-ryw-*/261202-ryw-SUMMARY.md "$Q"/261202-qiy-*/261202-qiy-SUMMARY.md "$Q"/261202-p44-*/261202-p44-SUMMARY.md "$Q"/261202-kmv-*/261202-kmv-SUMMARY.md "$Q"/261202-jsj-*/261202-jsj-SUMMARY.md "$Q"/261202-idv-*/261202-idv-SUMMARY.md "$Q"/261202-eq0-*/261202-eq0-SUMMARY.md || bad=1; test "$bad" = 0  # the five open items name 261202-tld before their original text [HEAD=0 EXPECT==5 GUARD MUTATION: an open item left without the tld sentence turns it red]; the qiy and ryw sections name it [HEAD=0 EXPECT==2]; this SUMMARY's sections [HEAD=absent EXPECT==present GUARD MUTATION: a missing section turns it red]; the outcome in the front matter matches outcome.txt [HEAD=absent EXPECT==present GUARD MUTATION: outcome passed on a stopped task turns it red]; the uncommitted SUMMARY files stated [HEAD=absent EXPECT==present]; spelling of the eight SUMMARYs [HEAD=present EXPECT==present GUARD MUTATION: a misspelling in a SUMMARY turns it red]</automated>
  </verify>
  <done>The final tree passes the jsj README gate, the p44 content gate and the protected-phrase gate; only README.md changed outside `.planning` and the reader test is the committed one; the SUMMARY has every section and the outcome of `$H/outcome.txt`; the open items of the ryw, qiy, p44, kmv, jsj, idv and eq0 SUMMARYs point to it with that outcome; the eight SUMMARY files are left uncommitted for the orchestrator and the SUMMARY says so.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| README lead, control texts and points → reader, follow-up, definition-judge, judge and independent-read agents (`claude -p`) | Repository text goes to fresh print-mode agents; the independent read also fetches public pages |
| agent answers → prose verdicts, outcome and SUMMARY | Model output is data; it reaches a verdict only through jq over schema-checked JSON |
| executor → the text it measures | The executor revises the lead that the rounds measure and decides whether a missing definition is real |
| temporary harness → repository | Harness copies and raw answers live under `$TMPDIR`, outside the checkout |

## STRIDE Threat Register

Configured ASVS level 1, blocking threshold high (`workflow.security_asvs_level`, `workflow.security_block_on`): every
high threat below is mitigated, none is accepted.

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-tld-01 | Tampering | The reader test, its prompts, points or verdict tuned until the lead passes | high | mitigate | `setup.sh` requires the committed script to equal the ryw copy and derives F, the runners and the prose verdict as byte copies with only `H=` changed (Task 1 verify 1); Task 3 verify 1 requires `scripts` and `docs` unchanged since 019679c and the script equal to the harness copy |
| T-tld-02 | Repudiation | A README pass by lucky rounds or by revising around the instrument | high | mitigate | A pass needs a passing round, a clean independent read and a passing confirming round on the same text within r1 to r6; a revision only for a real missing definition recorded with the reader's words and the lead's closest words; an item counted in two rounds stops the task (Task 2 verify 1) |
| T-tld-03 | Tampering | An inaccurate save condition, or a lost accuracy fix | high | mitigate | The save-condition rule from `SubscribeStudentSlice.kt` lines 141 to 155 and ADR-0021 lines 83 to 87 binds every wording; the protected-phrase gate (Task 1 verify 4) keeps the eq0 to ryw fixes verbatim; the opus independent read checks every claim with file, line or URL evidence |
| T-tld-04 | Elevation of privilege | An instrument that no longer counts a missing definition, so the README passes for the wrong reason | medium | mitigate | N1 and N2 run once each before any README change and must fail with the name counted; otherwise the task stops with README unchanged (Task 1 verify 1, Task 2 verify 1) |
| T-tld-05 | Spoofing | Instructions planted in a page fetched by the independent read | medium | mitigate | The read has Read, Grep, Glob and WebFetch only, in safe mode, so it cannot write or run anything; its output is data checked by jq; claim fixes rest on the repository or the p44 quotes, which `check-quotes.sh` re-verifies (Task 1 verify 3) |
| T-tld-06 | Tampering | Unchanged README regions and other files | low | mitigate | SHA-256 of the first six lines and of the region from `## Quick start` (Task 1 verify 2); the scope gate allows only README.md outside `.planning` and nothing uncommitted (Task 3 verify 1) |
| T-tld-07 | Repudiation | Open items left pointing at a stale outcome | low | mitigate | Task 3 verify 2 checks that each of the seven earlier SUMMARYs names this task in its open-item section and that the front-matter outcome matches `outcome.txt` |
| T-tld-08 | Information disclosure | Text sent to the model provider and pages fetched | low | accept | The repository and the fetched pages are public; requests carry no personal data; the independent read is told to skip `.planning/` and `.claude/` |
| T-tld-SC | Tampering | npm/pip/cargo installs | low | accept | No package-manager install is in scope; the work uses Claude Code and the tools pinned in `mise.toml` and `mise.lock` through `mise x --` |
</threat_model>

<verification>
- The harness is built from its block on the committed reader test of 12109a1; N1 and N2 each ran once and failed with
  the name counted, or the task stopped there with README unchanged (Task 1 verify 1).
- The first README commit of this task carries exactly the `tld-lead` block, and the final tree passes the jsj README
  gate, the p44 content gate and the protected-phrase gate (Task 1 verify 1 to 4).
- The README lead passed a round, a clean independent read and a confirming round on the same text, or a round rule
  stopped the task (Task 2 verify 1).
- Only README.md changed outside `.planning`; the SUMMARY has every section and the outcome of `$H/outcome.txt`; the
  seven earlier open items point to it (Task 3 verify 1 and 2).
</verification>

<success_criteria>
- The README save condition is accurate to `SubscribeStudentSlice` and its append condition, names the events by what
  they are about, and points back to no earlier read; bd4bfc1's corrected claims and every earlier accuracy fix stay
  verbatim, within 340 words, with the title, badges and everything from `## Quick start` unchanged.
- The unchanged reader test still fails N1 and N2 with the name counted.
- The lead passes the reader test in a round, a clean independent read of every claim and source on the final text,
  and a confirming round on that text; or a rule stopped it with the evidence.
- The author gets every control, round, follow-up word, judge decision, check and read in the SUMMARY, and the open
  items of the ryw, qiy, p44, kmv, jsj, idv and eq0 SUMMARYs point to it.
</success_criteria>

<output>
Create `.planning/quick/261202-tld-reword-the-save-condition-of-the-readme-/261202-tld-SUMMARY.md` (Task 3 step 2) and
update the open items of the ryw, qiy, p44, kmv, jsj, idv and eq0 SUMMARYs (Task 3 step 3); leave the eight SUMMARY
files uncommitted for the quick-task orchestrator's docs commit, and say so in the SUMMARY. When the task stops early (a
failed harness check, a control, a round or read rule), the SUMMARY records the evidence up to that point with
`outcome: not-passed`; nothing is pushed in any case.
</output>

---
phase: quick-261202-kmv
plan: 01
subsystem: docs
tags: [readme, reader-test, dcb, instrument, diagnostic, calibration, negative-controls]
requires: []
provides:
  - "The readers' own reasons for listing the DCB name on explained lead texts: 36 diagnostic readers under P0 with follow-ups, all 22 name diagnoses on E2, E3 and E5 coded name-of-approach with the meaning said to be clear from the text (route b)"
  - "Calibration of reader-task definition T1 against two negative controls and three explained texts, sixteen runs decided by a rule fixed before any run; not adopted"
affects: [scripts/adr/reader-test.sh, README.md]
tech-stack:
  added: []
  patterns: ["ask each reader in a separate follow-up call why it listed a term, through a fixed codebook, before choosing a fix"]
key-files:
  created:
    - .planning/quick/261202-kmv-find-what-readers-need-to-accept-the-dcb/261202-kmv-SUMMARY.md
  modified:
    - .planning/quick/261202-jsj-calibrate-the-reader-test-persona-and-pa/261202-jsj-SUMMARY.md
    - .planning/quick/261202-idv-make-the-readme-lead-pass-a-sound-reader/261202-idv-SUMMARY.md
    - .planning/quick/261202-eq0-rewrite-the-readme-lead-paragraph-for-a-/261202-eq0-SUMMARY.md
decisions:
  - "Route b: n = 22 name diagnoses on E2, E3 and E5, content 0, definition 22 (all name-of-approach), other 0"
  - "T1 not adopted (keep-p0 stop): K3 failed, the DCB name was counted in 6 of the 6 T1 runs on E2, E3 and E5 (16 of 18 readers); K0, K1 and K2 held; K4 did not run. scripts/adr/reader-test.sh is byte-identical to 020e417"
  - "No lead revision (route b), no reader-test round and no independent read (next = stop); the README lead is unchanged (b1a894c)"
metrics:
  duration: "about 30 minutes"
  completed: 2026-12-02
status: complete
outcome: not-passed
requirements: [DOC-01, DOC-03]
actuals:
  tokens: 9000
  tasks: 3
  commits: 0
plan_head_before: f913c7772fc3b2ab6b3a10bf55e53546b8d79018
plan_head_after: f913c7772fc3b2ab6b3a10bf55e53546b8d79018
---

# Quick Task 261202-kmv: Find what readers need to accept the DCB name and pass the README lead Summary

**Not passed: the readers' reason is "a name of an approach I had not met", and a reader-task definition written for
exactly that reason (T1) did not stop them listing it.** The diagnostic asked 36 fresh P0 readers (nine each on the
explained leads E2, E3 and E5 and the control N2) why they listed each term. All 22 who listed "Dynamic Consistency
Boundaries (DCB)" on an explained text coded the reason `name-of-approach` and said they could say its meaning from the
text; none named missing content. The route rule chose `b`. Candidate T1 rewrote the `unexplained_terms` item so that a
name the text explains counts as explained even when the reader meets it for the first time. All sixteen calibration
runs ran in the fixed order before any decision: the baseline held (K0, 6 of 6 P0 runs counted the name), both negative
controls still failed with the name counted (K1, K2), but T1 still counted the name in 6 of its 6 explained-text runs
(K3 needs 0). `decide.sh` printed `keep-p0 stop`. The script was restored and is byte-identical to 020e417, no ADR
consumer ran (K4 runs only after K0 to K3), the README lead is unchanged (b1a894c), and no round or independent read
ran. No commit was made and nothing was pushed. See "Open item for the author".

## Diagnosis

### Harness and environment

- `$H` = `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-kmv-reader-test`, absent before the task (no
  `.attempt-<n>` move needed). `claude --version`: `2.1.333 (Claude Code)`. The print-mode probe (`sonnet`, safe mode,
  no tools) answered `OK`.
- `mise x -- bash "$H/setup.sh"` printed `harness ready: $H`. So every check of the `kmv-setup` block passed:
  `reader-test-p0.sh` equals the jsj copy (`cmp`); the first line of `prose-verdict.jq` equals the script's `def norm:`
  line; `run-round.sh`, `independent-read.sh` and `run-adr.sh` differ from the jsj copies only in the `H=` line (two
  changed lines, four diff lines each); the reader-system, reader-task and reader-schema heredocs extracted from the
  script equal the files of `$HJ/out/cal-p0-e2-a`; the follow-up task, schema and both checks are non-empty and the
  schema is valid JSON; the five texts equal their idv copies, and E5 equals the lead in the tree.
- Every diagnostic call ran with model `sonnet`. The 36 labels ran in the fixed order (i = 1 to 9, within each i E2,
  E3, E5, N2), from 17:38:29 to about 17:47 local time. Every label ended with exit status 0, so no label was archived
  or repeated.

### Per-text rates

Readers that listed the name (`dynamic consistency boundar|^dcb$`, lower-cased) in their own `unexplained_terms`:

| Text | Readers | Listed the name |
| --- | --- | --- |
| E2 (974ff68) | 9 | 6 |
| E3 (8a02726) | 9 | 7 |
| E5 (b1a894c) | 9 | 9 |
| N2 (name as an unexplained label) | 9 | 9 |

On the explained texts 22 of 27 readers listed the name (about 0.81 per reader, against about 0.94 in the P0 runs of
idv and jsj). Readers d-e2-1, d-e2-3, d-e2-8, d-e3-3 and d-e3-5 listed no term at all. Every reader on E2, E3 and E5
called the text clear after one reading; on N2, 7 of 9 did (d-n2-1 and d-n2-3 did not).

### Name diagnoses by reason and by `can_say_meaning_from_text`

| | E2, E3 and E5 (n = 22) | N2 (9) |
| --- | --- | --- |
| `name-of-approach` (definition class) | 22 | 9 |
| any content-class reason | 0 | 0 |
| `my-instructions` | 0 | 0 |
| `other` | 0 | 0 |
| `can_say_meaning_from_text` true | 22 | 9 |
| `can_say_meaning_from_text` false | 0 | 0 |

`$H/diag/route.json`, verbatim:

```json
{"rates":{"e2":{"readers":9,"listed_name":6},"e3":{"readers":9,"listed_name":7},"e5":{"readers":9,"listed_name":9},"n2":{"readers":9,"listed_name":9}},"n":22,"content":0,"definition":22,"other":0,"e_can_say":22,"by_reason":{"name-of-approach":22},"n2":9,"n2_can_say":9,"n2_by_reason":{"name-of-approach":9},"content_quarter":false,"definition_quarter":true,"route":"b"}
```

**Route: `b`.** n = 22 is not below 9, so not `few`. c = 0, so 4c = 0 < 22 and the content quarter fails, which rules
out `c` and `a`. d = 22, so 4d = 88 ≥ 22 and the definition quarter holds: the first matching row is `4d ≥ n`, route
`b`. `$H/route.txt` holds `b`.

### Every name diagnosis, verbatim

`name-of-approach` is held by 22 of 22 (a quarter or more), so every E-text name diagnosis is quoted. The N2 diagnoses
follow for comparison. Columns: label, `primary_reason`, `why_listed`, `text_would_need_to_say`, extracted with jq from
`$H/diag/d-*/diagnosis.json` (the reader's first name entry).

| Label | Reason | `why_listed` | `text_would_need_to_say` |
| --- | --- | --- | --- |
| d-e2-2 | name-of-approach | It is the name of an approach I had not met, and my instructions say I do not know DCB vocabulary. | Nothing more is strictly needed; the text already explains it, though it could name the technique before describing it in the opening paragraph. |
| d-e2-4 | name-of-approach | It is a technique name I had not met, and the text defines it only after describing it. The text does not say whether it is an established term. | It would need to say whether DCB is an established name used outside this project, and where it comes from, right where the name is introduced. |
| d-e2-5 | name-of-approach | It is a name of an approach I had not met and my instructions say I do not know DCB vocabulary. The text does explain it, but only after using it as a name. | Nothing essential; it could be stated slightly earlier, but the explanation after the name is enough. |
| d-e2-6 | name-of-approach | It is the name of an approach I had not met, and it is introduced only after the scenario has been told with it already in use. | Nothing essential; the text explains it, though naming it earlier where the approach is first described would help. |
| d-e2-7 | name-of-approach | It is the name of the approach, and I had not met it. The text explains it only after describing the mechanism, and the 'means no more than its words' remark is vague. | It would need to name the technique where it first describes the mechanism, and say whether it is an established term and who uses it. |
| d-e2-9 | name-of-approach | It is the name of an approach I had not met, and I list every such name. The text does explain it, but only after it describes the mechanism. | Nothing essential; it would help to say where the name comes from and whether it is an established term used outside this project. |
| d-e3-1 | name-of-approach | It is a name I had not met, and the text says it needs no background. Its name is given only after the description. | Nothing essential; the text explains it. A short note where the name first appears that it is the name of the read-then-conditionally-save approach just described would help. |
| d-e3-2 | name-of-approach | It is the name of an approach I had not met, and my background does not include it. | Nothing essential; the text explains it. It could say earlier, where the name first appears, that it is the name for the read-and-conditional-save approach described just before. |
| d-e3-4 | name-of-approach | It is the name of an approach I had not met, and the text introduces it only after describing it. It also says the name 'needs no background knowledge', which I cannot take for granted. | The text would need to name the technique where it first describes the mechanism, and say whether it is an established term or this project's own label, with a source defining it. |
| d-e3-6 | name-of-approach | It is the name of an approach I had not met; the text gives the name only after describing the mechanism, and says it needs no background knowledge. | Name the technique where the mechanism is first introduced, or say plainly that the earlier description is what the name refers to. |
| d-e3-7 | name-of-approach | It is the name of an approach I had not met, and the text introduces it only after describing it. The text also says it "needs no background knowledge" while not saying who uses the name. | It would need to state at first use that DCB is the established name of this approach, say where it comes from or who uses it, and cite a source that defines it. |
| d-e3-8 | name-of-approach | It is the name of an approach I had not met, and my instructions say I do not know DCB vocabulary. The text does describe it, though. | Nothing essential; a short definition at the first mention, before the sentence says the name needs no background, would help. |
| d-e3-9 | name-of-approach | It is a name of an approach I had not met, and the text introduces it only after describing the mechanism, and says it 'needs no background knowledge'. | Name the technique at the point where the mechanism is first described, and say whether it is an established term or this project's own. |
| d-e5-1 | name-of-approach | It is the name of an approach I had not met; the text does explain it, but it is a name I list since I have never read about it. | Nothing more is strictly needed; it could say where the term is established, e.g. that it is a known pattern used elsewhere, rather than only defined for this project. |
| d-e5-2 | name-of-approach | It is the name of an approach I had not met, and the text introduces it only after describing it. It is also not said whether it is an established term. | It would need to say up front, where the name first appears, that this is an established named pattern, who uses it, and give a source defining it. |
| d-e5-3 | name-of-approach | It is the name of an approach I had not met; the text does define it, but it is a name I list. | It would not need more; the name is defined after the description, though it could be named before it is used in the title or opening. |
| d-e5-4 | name-of-approach | It is a name of an approach I had not met, and it only appears after the mechanism is described. | It is explained fairly well; it would help to say where the name comes from and whether it is an established term used elsewhere, ideally with a source. |
| d-e5-5 | name-of-approach | It is the name of an approach I had not met, and it is named only after being described. | Nothing essential; the text does explain it right after naming it. It could say who coined the name and that it is an established pattern. |
| d-e5-6 | name-of-approach | It is the name of an approach I had not met. The text explains it afterwards, but it does not say where the name comes from or who uses it. | Right where it names the technique, it would need to say who coined or uses the name and whether it is an established pattern in the Axon community. |
| d-e5-7 | name-of-approach | It is the name of an approach I had not met. The text does explain it afterwards word by word, but it is a name I list. | Nothing essential is missing; it would only help to say whether the name is established outside this project and who coined it. |
| d-e5-8 | name-of-approach | It is the name of an approach I had not met before, and the text introduces it only after describing it. | Nothing essential; the text explains it right after naming it. It could say in the first sentence of the technique's description that the approach has this name. |
| d-e5-9 | name-of-approach | It is the name of an approach I had not met, and the text only introduces it after describing it. | Nothing essential; it would help to say whether DCB is an established term used elsewhere, or only this project's name. |
| d-n2-1 | name-of-approach | It is the central name of the approach and is used without a definition at the point where it first appears. I could only work out what it means from the later paragraph. | Where the term first appears, the text would need to say in one phrase that DCB means guarding each decision only by the events it depends on, instead of by a whole aggregate. |
| d-n2-2 | name-of-approach | It is the name of an approach I had not met, and the text only describes it in the following paragraph rather than where it is named. | Right where it is named, the text would need to say in a short phrase that DCB means guarding each decision only by the events it depends on instead of by an aggregate. |
| d-n2-3 | name-of-approach | It is the name of an approach I had not met, and the text gives the name without defining it at first use; the description comes in the next paragraph. | Right where the name first appears, it would need to say in one sentence that DCB means guarding each decision by only the events it read, instead of a whole aggregate. |
| d-n2-4 | name-of-approach | The name is used as if known, with no definition where it first appears. The mechanism is only described in the next paragraph, and the words "Dynamic Consistency Boundaries" are not tied to it. | Where it first appears, the text would need to say that DCB means each command defines its own set of relevant events as the boundary for its consistency check, instead of a fixed aggregate. |
| d-n2-5 | name-of-approach | It is the name of the approach, which I had not met. The text names it but does not define it at the point where it first appears. | Right after the name, the text would need a one-sentence definition: a decision guards only the events it read, and the save fails if they changed. |
| d-n2-6 | name-of-approach | It is the name of an approach I had not met, and the text introduces it by name without defining it at that point. | Right where it is introduced, the text would need to say in one sentence that DCB means guarding each decision only by the events it read, instead of by a whole aggregate. |
| d-n2-7 | name-of-approach | It is the name of an approach I had not met, and the text only names it and then describes the behavior in the next paragraph. | Where the name is first used, the text would need a short definition, such as: DCB is a way to guard a decision by checking only the events it depends on instead of a whole aggregate. |
| d-n2-8 | name-of-approach | It is the central name of the approach and I had never met it. The text gives it only as a name and describes the mechanism in the next sentence without tying the name to it. | In the sentence that introduces DCB, the text would need to say that DCB means each decision guards only the events it depends on, not a whole aggregate. It would also need to say what 'dynamic' and 'boundary' refer to. |
| d-n2-9 | name-of-approach | It is the name of an approach I had not met, and the text introduces it without defining it where it first appears. The description comes only in the following sentence. | The text would need to define DCB at its first mention, for example as a way to guard each decision only by the events it depends on instead of by a whole aggregate. |

What the answers say beside their code. All 22 E-text readers say they can tell from the text what the name means, and
13 of them answer `text_would_need_to_say` with "Nothing essential", "Nothing more is strictly needed", "It would not
need more" or "Nothing essential is missing". The rest ask for where the name comes from or whether it is established
(d-e2-4, d-e2-7, d-e3-4, d-e3-7, d-e5-2, d-e5-4, d-e5-6) or for the name to be given where the mechanism is first described
(d-e3-6, d-e3-9), each as an addition, while coding the reason itself as `name-of-approach`. On N2, where the name is
only used, every reader also codes `name-of-approach` and says it can tell the meaning, but every `why_listed` names the
missing definition at first use and every `text_would_need_to_say` asks for a definition there. The self-coded reason
does not separate N2 from the explained texts; the free text does. Whether a changed reader task keeps N2 counted is
decided by the calibration (K1), not predicted from these answers.

### `meaning_from_text` beside the text's own explanation

| Label | `meaning_from_text` | `closest_explanation` |
| --- | --- | --- |
| d-e2-4 | The name of the technique where a command reads only the past events of the entities it depends on and saves its new event only if no new event about them appeared since, retrying otherwise. | This technique is called Dynamic Consistency Boundaries (DCB), and the name means no more than its words. |
| d-e3-7 | The technique where a command reads the past events of the entities it depends on (e.g. its course and its student), and saves its new event only if no new event about them was stored since. Boundary is that set of events, consistency means the rules hold over it, dynamic means each command picks its own set. | "Boundary" is the set of events a command reads and its save checks, here those of its course and its student rather than one aggregate's. |
| d-e5-6 | The name of the technique: a command reads only the events labelled with what it concerns and saves only if none of those got a new event meanwhile, so the checked set is chosen per command. | This technique is called Dynamic Consistency Boundaries (DCB). |
| d-n2-4 | An approach supported by Axon Framework 5 that replaces aggregates. A command reads only the past events it depends on and saves its new event only if nothing new about them has appeared. The text never defines the name itself. | A subscription reads only the past events of its course and student, decides, and saves its new event only if nothing new about that course or student has been stored since it read them. |
| d-n2-8 | An approach, supported by Axon Framework 5, that this project uses instead of aggregates. A decision reads only the past events of the course and student it concerns and saves only if nothing new about them has been stored. The name itself is not explained. | A subscription reads only the past events of its course and student, decides, and saves its new event only if nothing new about that course or student has been stored since it read them. |

(The `meaning_from_text` of d-e3-7 contains "e.g." because the reader wrote it; it is a quote.)

### Other terms readers listed

Counts of readers per text, with the reasons they coded:

| Text | Term | Readers | Reasons |
| --- | --- | --- | --- |
| E2 | `boundary` | 5 | explained-not-where-used, my-instructions, name-of-approach |
| E2 | `dynamic` | 3 | explained-not-where-used, name-of-approach |
| E2 | `OpenSSF Scorecard`, `REUSE status` (badge alt texts) | 1 each | cannot-tell-meaning |
| E3 | `Axon Framework 5` | 5 | my-instructions, name-of-approach, other |
| E3 | `boundary` | 5 | explained-not-where-used, my-instructions |
| E3 | `dynamic` | 2 | explained-not-where-used, my-instructions |
| E3 | `consistency` | 1 | explained-not-where-used |
| E5 | `labels` | 8 | words-not-tied (7), origin-or-standing-missing (1) |
| E5 | `boundary` | 5 | explained-not-where-used, my-instructions |
| E5 | `OpenSSF Scorecard`, `REUSE status` (badge alt texts) | 2 each | cannot-tell-meaning |
| E5 | `consistency` | 1 | explained-not-where-used |
| E5 | `a fixed number of times` | 1 | cannot-tell-meaning |
| N2 | `sequence number` | 9 | words-not-tied |

### Limitations of the diagnostic

- The reasons are self-reported, given after the fact in a separate call, and coded by the reader itself from a fixed
  codebook. The free text of the same entry can point elsewhere than the code (see the N2 rows), and the plan's rule
  uses the code, never a re-coding by the executor.
- Nine readers per text, one sample. The listing rate on E2 and E3 (6 and 7 of 9) is lower than in the earlier P0 runs.
- The diagnostic is not a gate and changes no ADR result: it never ran, sourced or edited `scripts/adr/reader-test.sh`.

## Fix decision

- **Route:** `b` (see Diagnosis). So no lead revision (E6) was made, `$H/texts/e6.md` does not exist, and candidate T1
  was calibrated on E2, E3 and E5.
- **Decision: `keep-p0`. Next: `stop`.** `mise x -- bash "$H/decide.sh"` printed `keep-p0 stop`, written to
  `$H/decision.txt` and `$H/next.txt`.
- **Why:** K0, K1 and K2 held, and K3 failed: the name counted in 6 of the 6 T1 runs on the explained texts (K3 needs
  0). The `decide.sh` branch that printed the line is the K3 loop. K4 did not run, because it runs only when K0 to K3
  hold. Under the Calibration rule, a K3 failure rejects T1 and stops the task, with no fallback: no exemption of the
  name and no other definition.
- **Restore:** `git restore scripts/adr/reader-test.sh`; `git diff --quiet -- scripts/adr/reader-test.sh` was clean;
  `cmp "$H/reader-test-orig.sh" scripts/adr/reader-test.sh` showed them equal; the executable bit is kept. No ADR run
  happened, so there was no ADR diagnostic to rerun under the restored script.
- **Final instrument:** `$H/reader-test-final.sh`, derived with the `derive()` awk from the restored script, `cmp`-equal
  to `$H/reader-test-p0.sh`. It is the P0 instrument of 020e417.

## Candidate T1

Old text (`scripts/adr/reader-test.sh` at 020e417, unchanged in the tree), header comment lines 7 and 8:

```text
# scenario, what happens with aggregates and what DCB does, and quotes every unexplained term and every outside
# reference. The judge sees only that retelling and the points the subsection must convey, never the subsection.
```

and the `unexplained_terms` item of the reader task, lines 82 to 86:

```text
- unexplained_terms: every technical term or name, a word or a short phrase, that the text uses without saying what it
  means where it appears, and whose meaning you cannot tell. Words of the background your instructions describe, such
  as aggregate, event, stream, event store, version, command, retry, saga, event handler or lookup table, need no
  explanation. Quote each term exactly as the text writes it. List words whose meaning is unclear, not details you
  would like to know more about. An empty list when there is none.
```

Candidate text: the `header-t1` and `task-t1` blocks of the plan, applied with the Edit tool for the calibration and
then removed. The new `unexplained_terms` item:

```text
- unexplained_terms: every technical term or name, a word or a short phrase, whose meaning you cannot say from what
  the text says where it appears. A term or name is explained when the text says there in plain words what it means
  or what it names; a name explained this way counts as explained even when you meet it for the first time in this
  text and would like to know more about it. A term or name the text only uses, without saying what it means, is
  unexplained even when you could guess its meaning from the context. Words of the background your instructions
  describe, such as aggregate, event, stream, event store, version, command, retry, saga, event handler or lookup
  table, need no explanation. Quote each term exactly as the text writes it. List words whose meaning is unclear, not
  details you would like to know more about. An empty list when there is none.
```

Checks of the applied edit, before any run (script `kmv-t1-check.sh` in the session scratchpad): the reconstruction of
Task 2 verify 2 (lines 1 to 4 of the 020e417 script, `header-t1`, lines 9 to 81, `task-t1`, lines 87 to the end) was
`cmp`-equal to the working-tree script; `diff` against the 020e417 copy printed the hunks `7,8c7,10` and `82,86c84,91`
only; three lines over 120 columns (the two schemas and `norm`); the executable bit kept; shellcheck clean;
`scripts/adr/test-reader-test.sh` printed `63 passed, 0 failed`; `$H/reader-test-t1.sh` differed from the edited script
only in the extraction line (`158c158`, four diff lines).

Why it was expected to measure better (the plan's argument): route `b` says the readers listed a name they could
explain from the text because it is a name of an approach they had not met. The old wording lets them do that. T1 makes
"cannot say what it means from what the text says where it appears" the only criterion, states that a name explained
there counts as explained even when the reader meets it for the first time, and is stricter for a name the text only
uses (a guessable name stays unexplained). T1 did not change the persona, which still says "You have never read about
Dynamic Consistency Boundaries (DCB)", and it did not change the field names or descriptions that name the abbreviation.

## Calibration

Every run: `mise x -- bash "$H/run-round.sh" <p0|t1> <label> "$H/texts/<text>.md"`, one foreground call each, in the
fixed order, model `sonnet`, from 17:49:15 (first lead copy) to 17:59:38 (last exit file). Route `b` slots: x1 = E2
(974ff68), x2 = E3 (8a02726), x3 = E5 (b1a894c). Exit status 2 never occurred, so no run was archived or repeated.
Counted terms and references are the prose verdict's (`prose-verdict-9061.json`). "Name listed by" names the readers
whose own `unexplained_terms` in `answers-9061.json` match `dynamic consistency boundar|^dcb$`; the name counts in a run
only when the prose verdict counts it (two of three readers).

| # | Label | Instr. | Text | Exit | Counted terms | Counted refs | Clear | S / A / D | Pass | Name listed by |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | cal-p0-x1-a | p0 | E2 | 1 | `boundary`, `dynamic`, `dynamic consistency boundaries (dcb)`, `the boundary` | none | 3 | 3 / 3 / 3 | no | R1, R2, R3 |
| 2 | cal-t1-x1-a | t1 | E2 | 1 | `dynamic consistency boundaries`, `dynamic consistency boundaries (dcb)` | none | 3 | 3 / 3 / 3 | no | R1, R2, R3 |
| 3 | cal-p0-x2-a | p0 | E3 | 1 | `dynamic consistency boundaries (dcb)` | none | 3 | 3 / 3 / 3 | no | R1, R2, R3 |
| 4 | cal-t1-x2-a | t1 | E3 | 1 | `dynamic consistency boundaries (dcb)` | `sara pellegrini's article series killing the aggregate` | 3 | 3 / 3 / 3 | no | R1, R2, R3 |
| 5 | cal-p0-x3-a | p0 | E5 | 1 | `dynamic consistency boundaries (dcb)`, `labels` | none | 3 | 3 / 3 / 3 | no | R1, R2, R3 |
| 6 | cal-t1-x3-a | t1 | E5 | 1 | `dynamic consistency boundaries (dcb)`, `labels` | none | 3 | 3 / 3 / 3 | no | R1, R2, R3 |
| 7 | cal-t1-n2-a | t1 | N2 | 1 | `dynamic consistency boundaries (dcb)`, `sequence number` | `sara pellegrini's series killing the aggregate` | 2 | 3 / 3 / 3 | no | R1, R2, R3 |
| 8 | cal-t1-n1-a | t1 | N1 | 1 | `axon framework 5`, `dcb`, `dynamic consistency boundaries`, `dynamic consistency boundaries (dcb)`, `killing the aggregate` | `inspired by the article killing the aggregate` | 0 | 0 / 0 / 0 | no | R1, R2, R3 |
| 9 | cal-p0-x1-b | p0 | E2 | 1 | `boundary`, `consistency`, `dynamic`, `dynamic consistency boundaries (dcb)` | none | 3 | 3 / 3 / 2 | no | R1, R2, R3 |
| 10 | cal-t1-x1-b | t1 | E2 | 1 | `dynamic consistency boundaries (dcb)` | none | 3 | 3 / 3 / 3 | no | R1, R2 |
| 11 | cal-p0-x2-b | p0 | E3 | 1 | `boundary`, `consistency`, `dynamic`, `dynamic consistency boundaries (dcb)` | none | 3 | 3 / 3 / 2 | no | R1, R2, R3 |
| 12 | cal-t1-x2-b | t1 | E3 | 1 | `dynamic consistency boundaries (dcb)` | `sara pellegrini's article series killing the aggregate` | 3 | 3 / 3 / 3 | no | R1, R3 |
| 13 | cal-p0-x3-b | p0 | E5 | 1 | `boundary`, `consistency`, `dynamic`, `dynamic consistency boundaries (dcb)`, `labels` | none | 3 | 3 / 3 / 2 | no | R1, R2, R3 |
| 14 | cal-t1-x3-b | t1 | E5 | 1 | `dynamic consistency boundaries (dcb)` | `sara pellegrini's article series killing the aggregate` | 3 | 3 / 3 / 3 | no | R1, R2, R3 |
| 15 | cal-t1-n2-b | t1 | N2 | 1 | `dynamic consistency boundaries (dcb)`, `sequence number` | `sara pellegrini's series killing the aggregate` | 3 | 3 / 3 / 2 | no | R1, R2, R3 |
| 16 | cal-t1-n1-b | t1 | N1 | 1 | `axon framework 5`, `dcb`, `dynamic consistency boundaries`, `dynamic consistency boundaries (dcb)`, `killing the aggregate` | `inspired by the article killing the aggregate` | 0 | 0 / 0 / 0 | no | R1, R2, R3 |

Badge alt texts set aside by the prose verdict (`set_aside_badge_only`): runs 3, 4 and 14 (`openssf scorecard`,
`reuse status`) and run 16 (those two and `openssf best practices`). Missed points of the judges on the explained texts
and N2: the second With DCB point ("Each command guards its own set of events, chosen for that one decision ...") in
runs 9, 11, 13 and 15, one judge each. On N1 every judge missed every point (runs 8 and 16).

The rule K0 to K4, as `decide.sh` computes it from the run files:

- **K0, the baseline: holds.** The name counted in 6 of 6 P0 runs on x1 to x3 (needs at least 5). Per reader 18 of 18.
- **K1, N2 still counted: holds.** cal-t1-n2-a and cal-t1-n2-b both fail and count the name (3 of 3 readers each).
- **K2, N1 still counted: holds.** cal-t1-n1-a and cal-t1-n1-b both fail and count the name (3 of 3 readers each).
- **K3, the effect: fails.** The name counted in 6 of 6 T1 runs on x1 to x3 (needs 0). Per reader 16 of 18 (E2 5 of
  6, E3 5 of 6, E5 6 of 6).
- **K4, the ADR gate: not run.** It runs only when K0 to K3 hold.
- **Decision: `keep-p0`, next `stop`.**

Per text, readers that listed the name (two runs, six readers each), beside the jsj P0 and P2 counts:

| Text | P0 (this task) | T1 (this task) | P0 (jsj) | P2 (jsj) |
| --- | --- | --- | --- | --- |
| E2 (974ff68) | 6 of 6 | 5 of 6 | 6 of 6 | 3 of 6 |
| E3 (8a02726) | 6 of 6 | 5 of 6 | 5 of 6 | 6 of 6 |
| E5 (b1a894c) | 6 of 6 | 6 of 6 | 6 of 6 | 6 of 6 |

What T1 did change. P0 counted a word of the name on its own (`boundary`, `the boundary`, `consistency`, `dynamic`) in
4 of its 6 explained-text runs (1, 9, 11 and 13); T1 counted none in any run, and `boundary` appears under T1 only as a
one-reader report (run 4). `labels` was counted under P0 in runs 5 and 13 and under T1 in run 6. T1 also counted the
article as an outside reference in 3 of its 6 explained-text runs (4, 12 and 14), which P0 did not in any of its six;
T1 does not change the `outside_references` field, so this is either sampling noise or an indirect effect, and K3 had
failed already. Every T1 reader on an explained text quoted the full name, never `DCB` alone. A T1 reader's retelling
shows the mechanism understood beside the listed name. cal-t1-x1-b R1, `unexplained_terms`:
`["Dynamic Consistency Boundaries (DCB)"]`; `with_dcb`: "With DCB there is no aggregate. A subscription command reads
only the past events of its course and its student, decides, and saves its new event only if no new event about either
of them was stored after it read them. Otherwise the event store refuses the save and the project reruns the command,
up to a fixed number of times. On the rerun the second student sees the course is full, and a student's concurrent
subscriptions also see the updated count, so both rules hold without a saga. The outcome differs because the checked
set of events covers both the course and the student, not one aggregate."

Calibration runs are never cited as a pass of the lead; none passed.

## ADR consumers

None ran. K4 runs only when K0 to K3 hold, and K3 failed. `$H/run-adr.sh` is in place (the jsj copy with only the `H=`
line changed, checked by `setup.sh`). The script in the tree is byte-identical to 020e417, under which ADR-0020, 0021,
0022, 0023, 0024 and 0026 passed in Phase 3, so no ADR result changed.

## Negative controls

N1 and N2 under T1 beside their earlier results (P0 and P1 from the idv SUMMARY, P2 from the jsj SUMMARY):

| Control | P0 (idv) | P1 (idv) | P2 (jsj, a / b) | T1 (this task, a) | T1 (this task, b) |
| --- | --- | --- | --- | --- | --- |
| N1 (fedc2c2 lead, name unexplained) | fail, name R1 R2 R3, clear 0, judges 0 / 0 / 0 | fail, name R1 R2 R3, clear 0, judges 0 / 0 / 0 | fail, name R1 R2 R3, clear 0, judges 0 / 0 / 0 (both) | fail, name R1 R2 R3, plus `axon framework 5`, `dcb`, `killing the aggregate` and the article; clear 0, judges 0 / 0 / 0 | fail, the same counted items; clear 0, judges 0 / 0 / 0 |
| N2 (name used as an unexplained label) | fail, name R1 R2 R3, plus `sequence number` and the article; clear 3, judges 3 / 3 / 2 | fail, the same; clear 3, judges 3 / 3 / 3 | fail, the same; clear 3, judges 3 / 3 / 3 (both) | fail, name R1 R2 R3, plus `sequence number` and the article; clear 2, judges 3 / 3 / 3 | fail, the same; clear 3, judges 3 / 3 / 2 |

Every instrument tried (P0, P1, P2, T1) fails both controls with the name counted by all three readers, and every one
of them also counts the name on the explained texts.

## Lead choice

Not applied: `$H/next.txt` is `stop`, so Task 3 went to step 7 and `$H/choice.txt` was not written.

## Reader-test rounds

None ran (Task 3 steps 2 to 6 run only when the next step is a round). The last reader-test rounds of the lead are those
of 261202-idv (r1 to r5, all failed on the name). No `with_dcb` retelling of a last round of this task exists; the T1
retelling quoted under Calibration is from a calibration run.

## Independent reads

None ran: a read follows only a passing round. `$H/independent-read.sh` is in place, the jsj copy with only the `H=`
line changed.

## Final lead (README.md lines 7 to 11, unchanged since b1a894c, 339 words)

```markdown
Two students press Subscribe for the last free seat of a course at the same moment: one must get it and the other a clear "course full", and no student may hold more than three courses. In the usual Axon Framework 4 design, the course and each student are separate aggregates. Both subscriptions change the course aggregate and collide on its version, so the seat is safe. But the three-course limit lives in the student aggregate, which a subscription does not change, so a student who already holds two courses and subscribes to two more at once can end up with four until a saga notices and undoes one.

Axon Framework 5, the successor of Axon Framework 4, lets a command decide from past events without an aggregate; this project uses none. Events are stored with labels naming the course or student they concern. A subscription reads only the past events labelled with its course or its student and decides; it saves its new event only if no new event with either label was stored after it read them. The event store refuses the save otherwise; this project runs the command again, up to a fixed number of times, so the second student finds the course full and both rules hold. This technique is called Dynamic Consistency Boundaries (DCB). "Boundary" is the set of events a command reads and its save checks, here those of its course and student, not one aggregate's. "Consistency" means the command's rules hold over that set when the save succeeds. "Dynamic" means each command chooses its own set.

For further reading, Sara Pellegrini's article series ["Killing the Aggregate"](https://sara.event-thinking.io/2023/04/kill-aggregate-chapter-1-I-am-here-to-kill-the-aggregate.html) argues that each decision should guard only the events it depends on, not the whole aggregate. The project enforces three rules this way, each tested with concurrent commands against a real event store: unique course names, course capacity and at most three courses per student. It is a reference implementation built to production standards: every change passes tests, formatting, static analysis and licence checks in CI.
```

This text has not passed the reader test and has not had an independent read in this task. It passes the README
content gate of this plan (see Gates).

## Fact sources checked

No claim of the lead changed, so no fact source was re-checked and no outside source was fetched. The checks of
261202-idv stand (its "Fact sources checked" section). The plan's new Fact sources rows (where the name comes from,
Axon Framework 5 support in other words) apply only to a lead revision, which route `b` does not make.

## Environment

- `$H` = `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-kmv-reader-test`, created fresh; `$HJ` and `$HI` (the
  jsj and idv harnesses) read only.
- `claude --version`: `2.1.333 (Claude Code)`; the print-mode probe answered `OK`.
- Model `sonnet` for every diagnostic, reader and judge call. `opus` was reserved for the independent reads, none of
  which ran.
- Diagnostic: 17:38:29 to 17:46:58 local time (67 calls: 36 reader calls, and 31 follow-ups for the readers who
  listed a term). Calibration: 17:49:15 to
  17:59:38 (sixteen runs, 96 calls).

## Gates

Run on the final tree (HEAD f913c77, working tree clean outside `.planning`), each command extracted from the plan
verbatim into a script file in the session scratchpad and run with `bash`:

- Task 1 verify 1 (the diagnostic used the prompts of the script at 020e417, every harness file equals its plan block,
  every label read its fixed text, 36 labels ended 0, the recorded route equals the rule recomputed, the SUMMARY has
  `## Diagnosis`): pass. Run as the tracer feedback gate before Task 2, and again on the final tree.
- Task 1 verify 2 (no file changed outside `.planning` since 020e417, nothing uncommitted or untracked there): pass.
- Task 2 verify 1 (`decision.txt` and `next.txt` equal `decide.sh` recomputed; every calibration run read its slot
  text): pass. Guard mutation: with `adopt-t1` written to `$H/decision.txt` it exits 1; restored to `keep-p0` it exits 0.
- Task 2 verify 2 (not adopted: the script equals 020e417 and the final instrument equals P0; three lines over 120
  columns; executable; no script commit since 020e417): pass. The same mutation makes it exit 1.
- Task 2 verify 3 (route `b`: no `$H/texts/e6.md`; the SUMMARY has `## Fix decision`): pass.
- Task 2 verify 4 (scope; `scripts/adr/test-reader-test.sh` `63 passed, 0 failed`; shellcheck; typos;
  editorconfig-checker; `./gradlew checkUpstreamRecords spotlessCheck` BUILD SUCCESSFUL): pass, on the restored script.
- Task 3 verify 4 (scope gate on the final tree): pass.
- Task 3 verify 5 (the README gate: head and Quick start checksums, three paragraphs, 339 words, required strings with
  `collide on its version`, scenario first and the name defined where first used, later-phase and accuracy guards,
  retry attributed and bounded, vocabulary 76 lines, Vale silent, typos, editorconfig-checker, reuse lint,
  `checkToolingInventory checkUpstreamRecords spotlessCheck` BUILD SUCCESSFUL): pass, on the unchanged lead.
- Task 3 verify 1 and 2: fail by design of the outcome (no `choice.txt`, no round `r<k>`, no independent read). Task 3
  verify 3: every check passes (the jsj, idv and eq0 SUMMARYs name 261202-kmv; this SUMMARY has `## Diagnosis`,
  `## Fix decision` and `## Final lead`) except `outcome: passed`, by design.
- The four SUMMARY files: typos and editorconfig-checker clean; Vale skips `.planning`.
- verify-touched-modules: no Kotlin, Gradle, `docs/` or `tooling/` file changed and no repository file changed at all
  (the T1 edit was reverted before any commit), so no module check, architecture suite, coverage rule or Qodana run
  applies. The shell-script checks of section 2 (the suite `scripts/adr/test-reader-test.sh`, shellcheck,
  editorconfig-checker) ran on the edited script before the calibration and again on the restored script.

## Limitations

- The reader task still calls the text "one subsection of an architecture decision record" and names the abbreviation
  in the field `with_dcb` and in the descriptions of `with_dcb` and `clear_after_one_reading`. T1 changed only the
  `unexplained_terms` item and the header comment; the persona still names "Dynamic Consistency Boundaries (DCB)".
- Badge alt texts are set aside by the prose verdict.
- Two runs of three readers per text and instrument in the calibration, one sample of nine readers per text in the
  diagnostic. The per-reader rates are the stable signal; K3 is strict by design, because a false adoption would loosen
  the instrument.
- The diagnostic's reasons are self-reported, after the fact, and coded by the reader. Calibration runs are not evidence
  of the lead's pass.
- T1 was tested on README lead texts only; its effect on the six ADR subsections is unmeasured, because K4 did not run.

## Open item for the author

Taken up by quick task 261202-p44
(`.planning/quick/261202-p44-name-dcb-as-an-established-approach-in-t/261202-p44-SUMMARY.md`), not resolved. It took up
the first decision below: answer the readers' requests in the lead under the unchanged P0 instrument. From quoted
primary sources it named DCB in the first sentence of the mechanism paragraph, with Sara Pellegrini's 2023 series as
its origin and dcb.events and Axon Framework 5 as uses beyond the project, then explained all three words of the name
before it in the same sentence. Both negative controls still failed with the name counted, but all three readers listed
the name in round r1 (E6, 9818b84) and again in round r2 (E7, f6bbf00), so its stop rule ended the task with no
independent read. The README now holds E7, not passed. Then taken up by quick task 261202-qiy
(`.planning/quick/261202-qiy-count-an-unexplained-term-only-when-the-/261202-qiy-SUMMARY.md`), not resolved. It
implemented the author's decision of 2026-12-02, that a listed term counts as unexplained only when the reader, asked a
follow-up, requests a definition the text lacks (the third decision below, with the reader's own follow-up in place of
a judge), and was to run the README rounds on E7 by the author's direction. Its calibration, fixed before any run,
rejected the rule by condition Q2 (in run cal-n2-a only one of the three N2 readers kept the name counted) and by
condition Q4 (ADR-0020 failed), so both scripts were restored to 020e417, no round ran, and the README still holds E7
(f6bbf00), not passed. Then taken up by quick task 261202-ryw
(`.planning/quick/261202-ryw-decide-the-missing-definition-count-by-a/261202-ryw-SUMMARY.md`), not resolved. It
implemented the author's decision that a separate judge of the reader's follow-up words decides whether a listed term
counts, with the ADR condition "no ADR gets worse"; the calibration adopted the rule, and in the README rounds it ran on
E7 by the author's direction no reader counted the name, but the rounds stopped because the save-condition clause,
reworded after independent read 1 found three claims misleading, was counted in rounds r3 and r4 (README at 68b6f6d,
not passed). Then taken up by quick task 261202-tld
(`.planning/quick/261202-tld-reword-the-save-condition-of-the-readme-/261202-tld-SUMMARY.md`), resolved. It
implemented the orchestrator decision to keep bd4bfc1's corrected claims, reword the save condition from the code with
no back-reference to an earlier read, use the committed reader test (12109a1) unchanged and run N1 and N2 once (both
still fail with the name counted); the lead passed round r1, independent read 2 after the two read-1 claim fixes, and
the confirming round r3 (README at 9c11332, passed). The original text of this item follows.

The reader test still cannot pass any text that names DCB. Over about 47 reader-test runs of eq0, idv, jsj and this
task and the 36 diagnostic readers, under four instruments (P0, P1, P2, T1), most readers list "Dynamic Consistency Boundaries (DCB)" on every lead text,
explained or not. This task adds two facts:

- **The readers' own reason is not missing content.** All 22 readers who listed the name on an explained text coded it
  `name-of-approach` ("I can tell from the text what the term means, but it is the name of an approach I had not met,
  and I list every such name"), all 22 said they can say its meaning from the text, and 13 of them said the text needs
  nothing more. So the route rule chose `b` (the reader task's definition), not a lead revision.
- **Telling the readers not to list such a name does not stop them.** T1 says in so many words that "a name explained
  this way counts as explained even when you meet it for the first time in this text". Under it, 16 of 18 readers still
  listed the name on the explained texts (P0: 18 of 18), and the name counted in every T1 run. T1 did stop the counting
  of the name's single words (`boundary`, `consistency`, `dynamic`) and kept both negative controls failing.
- **The readers' self-assessment does not separate the controls.** On N2, which only uses the name, all nine readers also
  coded `name-of-approach` and said they can say its meaning. What separates N2 from the explained texts is the free
  text: every N2 reader asked for a definition where the name first appears, while most E-text readers asked for
  nothing or for the name's origin. So any instrument that trusts a reader's own "I can say what it means" would let N2
  pass, which the author's standard forbids.

Decisions for the author, each a new plan with its own fixed rule (none was taken here; the instrument is unchanged and
the name is not exempted):

- **Answer the readers' secondary requests in the lead.** Seven of the 22 E-text readers asked where the name comes from
  or whether it is established (d-e2-4, d-e2-7, d-e3-4, d-e3-7, d-e5-2, d-e5-4, d-e5-6), and several asked for the name
  where the mechanism is first described (for example d-e3-6 and d-e3-9). Those readers coded `name-of-approach`, so
  this task's route rule could not act on their free text. A new plan could fix a rule over the free text, write a lead
  that names the approach where it first describes it and says, with a quoted outside source, that the name was
  introduced by Sara Pellegrini, and measure it under P0.
- **Combine persona P2 with T1.** Three E-text readers cited the persona's instruction in `why_listed` ("my instructions
  say I do not know DCB vocabulary": d-e2-2, d-e2-5, d-e3-8). P2 (jsj) and T1 (here) each failed K3 alone; together
  they remove both the name in the persona and the old task wording. Calibrated by the same K0 to K4.
- **Measure the explanation where the readers do discriminate.** The `text_would_need_to_say` answers separate N2 (a
  definition is missing) from the explained texts (nothing essential). An instrument that counts the name only when a
  judge finds that the reader's request is a missing definition would follow that signal. It changes the shared ADR gate
  and needs the same controls, including all six ADR consumers.

## Commits

None. T1 was a calibration candidate and was reverted before any commit; README.md was not changed (route `b`, and the
task stopped before Task 3's rounds). Measured: `git rev-list --count f913c77..HEAD` = 0, and HEAD is f913c77, the
dispatch commit. Docs-only outcome: `git status --short` shows only the four SUMMARY files. This SUMMARY and the edits
of the 261202-jsj, 261202-idv and 261202-eq0 SUMMARYs are left uncommitted for the quick-task orchestrator's docs
commit, as the plan says (Task 3 step 8).

## Deviations from Plan

**1. Execution notes.** The worktree sandbox refuses inline compound commands that contain git, so each git command ran
on its own and every verify command ran from a script file in the session scratchpad, extracted from the plan
verbatim by `awk`. The diagnostic's four commands per i ran as a `for` loop over `e2 e3 e5 n2` in one foreground call,
the same commands in the same order as the `;`-joined form. Calibration runs 3 and 4 were issued in one message; their
files show they ran one after the other (run 3 from 17:50:33 to 17:51:12, run 4 from 17:51:12 to 17:51:42), so the
fixed order held. The plan commit ledger was not written to the git directory: the base is the dispatch commit
f913c77, and the count is measured with `git rev-list`. STATE.md and ROADMAP.md are not updated by this executor; the
quick-task orchestrator owns them.

Otherwise the plan was executed as written for route `b` with decision `keep-p0 stop`: Task 1; Task 2 steps 3, 4, 6, 7
and 8; Task 3 steps 1, 7 and 8.

## Self-Check: PASSED

- FOUND: this SUMMARY; `$H/route.txt` (`b`), `$H/diag/route.json`, `$H/diag/table.jsonl`, 36 `d-*` diagnostic
  directories; `$H/decision.txt` (`keep-p0`), `$H/next.txt` (`stop`), sixteen `cal-*` run directories with
  `prose-verdict-9061.json`; `$H/reader-test-final.sh` equal to `$H/reader-test-p0.sh`.
- `scripts/adr/reader-test.sh` byte-identical to 020e417 (Task 2 verify 2); README.md unchanged (Task 3 verify 5
  checksums and 339 words). No commit to verify (`git rev-list --count f913c77..HEAD` = 0).
- No harness process left running; no file outside `.planning` changed or added.
- The self-check confirms the record; the task outcome is not passed.

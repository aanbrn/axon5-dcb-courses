---
phase: quick-261204-njn
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/upstream/0020-record-component-tag-resolved-twice.md
  - config/vale/styles/config/vocabularies/Courses/accept.txt
autonomous: true
requirements: [UPS-01, UPS-03]

estimate:
  tokens: 50000
  raw_tokens: 50000
  tasks: 1
  confidence: low

must_haves:
  truths:
    - "The Wanted Behaviour section of the UP-0020 issue draft proposes one approach, resolving a tagged record component as one unit, and no longer lists three alternatives (author decision 2026-12-04)"
    - "AD-1: it proposes adding RECORD_COMPONENT to the targets of @EventTag and @EventTags so the annotation is present where it is written and reflection over record components sees it"
    - "AD-2: for a record payload the resolver walks Class.getRecordComponents() once, cached per payload type; per component it collects the tag keys from the component itself, its field and its accessor and stops adding that field and accessor as separate tagged members; a custom annotation meta-annotated with @EventTag that lacks RECORD_COMPONENT keeps working through the field and the accessor; other tagged methods of a record and every non-record class resolve as today"
    - "AD-3 and AD-4: the value is read once through the accessor (the public contract of a record component) and a failing read is reported as `record component: courseId` instead of `field: courseId` or `method: courseId`"
    - "AD-5: the section names the behaviour change for UpperCased (both values `c-1` and `C-1` today, only `C-1` under the proposal), argues briefly that it is a correction, says that RECORD_COMPONENT alone does not remove the duplicate because FIELD and METHOD must stay, keeps the probe fact on the local annotation, and asks the maintainers whether they agree; it carries no figure, no claim that the approach was built or timed and no code-contribution offer"
    - "The Kotlin @JvmRecord line and 'This came up while working on #5328, which touches the same resolver.' stay in the section; every other issue section, the Title and the record outside the two aligned places are byte-identical to commit 4fdda96"
    - "The record's longer-probe lead-in refers to the proposal instead of the old alternatives, and a paragraph starting 'Revised again on 2026-12-04' after the 2026-12-04 review paragraph records the author's decision"
    - "Kept: plain ASCII Title and block, four template headings, no at-sign word outside code, no internal reference, the exact AI-assistance footer last, no tool attribution, block prose lines at most 120 columns; checkUpstreamRecords, spotlessCheck, Vale 0/0, typos and editorconfig-checker pass; no GitHub write, the upstream clone and the scratch checkout unchanged, nothing written to the local Maven repository"
  artifacts:
    - path: "docs/upstream/0020-record-component-tag-resolved-twice.md"
      provides: "The UP-0020 record whose issue draft proposes one coherent approach in Wanted Behaviour"
      contains: "Revised again on 2026-12-04"
  key_links:
    - from: "docs/upstream/0020-record-component-tag-resolved-twice.md"
      to: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/UpstreamRecordCheck.kt"
      via: "checkUpstreamRecords reads docs/upstream/*.md (front matter keys, status values, required sections)"
      pattern: "status: \"open\""
    - from: "docs/upstream/0020-record-component-tag-resolved-twice.md"
      to: "docs/upstream/0004-tag-resolver-value-classes.md"
      via: "relative Markdown links in the Symptom, Root cause and relation paragraphs (unchanged)"
      pattern: "0004-tag-resolver-value-classes.md"
---

<objective>
Rewrite the "### Wanted Behaviour" section of the UP-0020 issue draft (the four-backtick `markdown` block in
`docs/upstream/0020-record-component-tag-resolved-twice.md`, section "Upstream issue draft") so that it proposes ONE
coherent approach, "resolve a record component as one unit", in place of the current list of three alternatives, and
align the two record places that refer to those alternatives. The author locked the content on 2026-12-04 (AD-1..AD-5
below).

Purpose: the author reads the final text next and decides on posting (ADR-0013 Publication, UPS-03). No new review
round runs, no probe or benchmark runs, nothing is posted.

Output: the revised record in one commit; scripts and gate output in the session scratchpad directory
`/private/tmp/claude-501/s/966244388832/scratchpad/njn/` (outside the repository).
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@.planning/quick/261204-mdx-close-the-independent-review-findings-on/261204-mdx-SUMMARY.md
@docs/upstream/0020-record-component-tag-resolved-twice.md

Author decision (2026-12-04, locked), "resolve a record component as one unit":

- AD-1: add `RECORD_COMPONENT` to the targets of `@EventTag` and `@EventTags`, so the annotation is present where it is
  written and reflection over record components sees it.
- AD-2: for a record payload the resolver walks `Class.getRecordComponents()` once (cached per payload type, as the
  members are cached today). For each component it collects the tag keys from the component itself, its field and its
  accessor (so custom annotations meta-annotated with `@EventTag` that lack the RECORD_COMPONENT target keep working
  through the field and the accessor), and it no longer adds that component's field and accessor as separate tagged
  members. Other tagged methods of a record and all non-record classes behave as today.
- AD-3: the value is read once, through the accessor, which is the public contract of a record component.
- AD-4: a failing read is reported as a record component (for example `record component: courseId`) instead of
  `field:` / `method:`.
- AD-5: state the behaviour change honestly: a record whose explicitly declared accessor returns something other than
  the stored field (`UpperCased` in the reproducer) yields today both values (`c-1` and `C-1`) and would yield only the
  value of the accessor (`C-1`); argue briefly that the value of the accessor is the value of a record component, so
  this is a correction, but name it so maintainers can judge. Mention that adding RECORD_COMPONENT alone (without the
  resolver change) does not remove the duplicate, because the FIELD and METHOD targets must stay for ordinary classes;
  keep the probe fact that a local annotation of that shape with that target was present on the field, the accessor
  and the record component.
- Keep in the section the one-line Kotlin `@JvmRecord` note and "This came up while working on #5328, which touches the
  same resolver." Ask the maintainers whether they agree with the approach; the record says the issue does not offer
  a code contribution ("as drafted it does not"), so the section offers none. No claim that the approach was built or
  timed; no figures in the section. Do not touch Enhancement Description, Current Behaviour (with reproducer and
  output) or Possible Workarounds; none of their sentences refers to the alternatives (checked at planning).

Keep list (from 261204-lnm and 261204-mdx): plain ASCII in Title and block; the four template headings; no at-sign
mention outside backticks; no internal references; the exact footer
`_Prepared with an AI coding agent; I reviewed and approved the text before posting._` last; no tool attribution line;
block prose lines at most 120 columns (a longer line only for a URL); the dated record paragraph for this change.
Hard limits: no GitHub write; no change to the upstream clone `/Users/afanasyev/Development/AxonFramework`, its
worktrees, or `/Users/afanasyev/.cache/af-5328` (read-only); no Maven; no benchmark; no probe run; no new review round.

Planning-time observations (2026-12-04, live, read-only; HEAD `8082ac2`, branch `gsd/phase-4-up-0004-pr`, tree clean):

- The record has 393 lines and is byte-identical to its last change `4fdda9602084196400d780246979c84f8e3de82a` (the
  commit on which 261204-mdx passed every gate, verify `ALL OK`). Touch points at HEAD: the longer-probe paragraph
  lines 113-114 (its lead-in sentence names the old alternatives; its second sentence on `ExplicitAccessor` and
  `AccessorOnly` stays); the "Revised on 2026-12-04 after an independent fresh-agent review" paragraph lines 219-225
  (a dated log that mentions the old third alternative; it stays as history), blank line 226, "Duplicate search"
  paragraph from line 227; open questions lines 245-247 (no reference to the alternatives; unchanged); Wanted Behaviour
  in the block lines 360-383 (heading 360, lead-in 362-363, three numbered items 365-379, Kotlin line 381, #5328 line
  383), Possible Workarounds heading line 385. A case-insensitive search for the word "option" in the record finds
  only lines 113 and 223; the block uses no such word. Removal criteria and How to verify removal name no alternative
  (the latter already leaves the `UpperCased` outcome to the maintainers) and stay unchanged.
- Upstream at 1f080bdd91, read with git show in the clone: `EventTag.java` line 99 and `EventTags.java` line 30 are
  `@Target({ElementType.METHOD, ElementType.FIELD, ElementType.ANNOTATION_TYPE})`; `AnnotationBasedTagResolver.java`
  line 156 builds the failure message as "Failed to resolve tag from " plus `(member instanceof Field ? "field: " :
  "method: ")` plus the member name, and keys come from `AnnotationUtils.findAllAnnotationAttributes` (meta-annotations
  included). So the current message for the example component is `field: courseId` or `method: courseId`.
- `lnm/snap.sh` output equals `mdx/clone-after.txt` (clone and scratch checkout unchanged since 261204-mdx); the
  author's issues and pull requests in AxonIQ/AxonFramework created since 2026-12-04 (read-only `gh search`): 0.
- `mdx/Repro.java`, `mdx/repro-stdout.txt` (8 lines) and `mdx/java-version.txt` (Temurin 25.0.5.1) exist; the record's
  and the block's reproducer and output blocks equal them byte for byte. This task reuses them and runs nothing.
- The planned section text below was dry-run on a scratch copy of the record: every gate of the verify passes on it,
  Vale reports 0 errors and 0 warnings, typos and editorconfig-checker pass, and no block prose line exceeds 120
  columns. Vale does not lint the four-backtick block (fenced code); it lints the two changed record places.
- Verify plumbing from 261204-lnm and 261204-mdx: the worktree sandbox refuses compound commands that mix git with
  `&&` chains, so the verify runs as a script with bash; macOS awk rejects `[/]` in a regex; the non-ASCII guard needs
  `chomp`. The mdx gates are reused; the gate that pinned the old third alternative now pins AD-1, and the GitHub gate
  compares with a count taken at Step A instead of a fixed 0.
- `config/vale/styles/config/vocabularies/Courses/accept.txt` is listed in files_modified only as a fallback (see Step
  D); the dry run needed no vocabulary entry.
</context>

<planner_gates>
- API coverage checkpoint: the detector (`api-coverage.cjs --json`) run on this plan body at planning time returned
  `detected: false`; skipped, no `COVERAGE.md`.
- Assumption-delta checkpoint: `assumption-delta scan 261204-njn` returned `{"skipped":true,"reason":"phase_unresolved"}`
  (a quick task has no ROADMAP phase section); not raised.
- Schema push gate: no ORM or schema file in scope (Markdown only); skipped.
- Security: `<threat_model>` below, ASVS level 1, block on high.
- Skills: `axoniq-app-dev` and `gradle-best-practices` were loaded; neither changes this Markdown-only task (no Axon
  code, no Gradle file). Per `verify-touched-modules`, a file outside every module is verified by the root task that
  reads it (`checkUpstreamRecords`), `spotlessCheck` and the CI lint steps; no Kotlin or Gradle file changes, so no
  Qodana run.
</planner_gates>

<tasks>

<task type="tracer">
  <name>Task 1: Rewrite Wanted Behaviour of the UP-0020 issue draft as one coherent proposal and align the record</name>
  <files>docs/upstream/0020-record-component-tag-resolved-twice.md, config/vale/styles/config/vocabularies/Courses/accept.txt (only if Vale reports a genuine technical term that cannot be rephrased or put in backticks)</files>
  <precondition>The upstream clone /Users/afanasyev/Development/AxonFramework holds commit 1f080bdd91 and tag axon-5.4.2 peeling to 22acd58b9f59ee39d2c4efd32ca987efee420bcd; the scratch checkout /Users/afanasyev/.cache/af-5328/scratch-wt exists; /private/tmp/claude-501/s/966244388832/scratchpad/lnm/snap.sh and mdx/Repro.java, mdx/repro-stdout.txt and mdx/java-version.txt exist; commit 4fdda9602084196400d780246979c84f8e3de82a is reachable; gh is authenticated (all observed at planning on 2026-12-04).</precondition>
  <read_first>
    - docs/upstream/0020-record-component-tag-resolved-twice.md (the whole record, once)
    - .planning/quick/261204-mdx-close-the-independent-review-findings-on/261204-mdx-SUMMARY.md (gates, deviations)
    - /private/tmp/claude-501/s/966244388832/scratchpad/mdx/verify.sh (the reused gates)
  </read_first>
  <action>
Rules for the whole task: outside this repository use only read-only commands; in the upstream clone run git show and
git rev-parse only, with the global no-optional-locks option; never checkout, fetch, build, run Maven or write a file
there or in the scratch checkout. Call gh only for the read-only search of Step A and of the verify. Write every
script and output under M = /private/tmp/claude-501/s/966244388832/scratchpad/njn (create it first). Run no probe,
reproducer, benchmark or timing. Use the Edit tool for every change to the record. Never break an inline code span
across two lines.

Step A, guards. Run the lnm snap.sh script with bash and write its output to M/clone-before.txt (the verify compares
against it and uses its modification time as the no-write marker). Run the read-only search the verify uses (gh search
issues in AxonIQ/AxonFramework, author yourself, include pull requests, created on or after 2026-12-04, JSON field
number, jq length) and write its single number to M/gh-before.txt.

Step B, the Wanted Behaviour section of the issue block (HEAD lines 360-383). Keep the heading line. Replace everything
between the heading and the Possible Workarounds heading with the parts (a) to (j) below, in this order. The four
numbered items (b) to (e) form one list with no blank line between them; the lead-in, the list and each later part are
separated by one blank line, with one blank line before the next heading (the layout of the old list, which also had
no blank line between its items). Use these words exactly; only the line breaks are yours:
hand-wrap prose at 120 columns, numbered items with a three-space continuation indent, plain ASCII, every
annotation, class, method, target and message in backticks as written here.

(a) Lead-in (AD-1..AD-4 follow as a numbered list): Resolve a tagged record component as one unit:
(b) Item 1 (AD-1): 1. Add `RECORD_COMPONENT` to the targets of `@EventTag` and `@EventTags`, so that the annotation is
   present where it is written and reflection over the record components sees it.
(c) Item 2 (AD-2): 2. For a record payload, walk `Class.getRecordComponents()` once and cache the result per payload
   type, as the tagged members are cached today. For each component, collect the tag keys from the component itself,
   its field and its accessor, and no longer add that field and that accessor as separate tagged members. A custom
   annotation that is meta-annotated with `@EventTag` but lacks the `RECORD_COMPONENT` target keeps working, because
   `javac` still places it on the field and on the accessor. Other tagged methods of a record, and all classes that are
   not records, are resolved as today.
(d) Item 3 (AD-3): 3. Read the value of each component once, through the accessor, which is the public contract of a
   record component.
(e) Item 4 (AD-4): 4. Report a failing read as a record component, for example `record component: courseId`, instead of
   `field: courseId` or `method: courseId` in `TagResolutionException`.
(f) Paragraph (AD-5, the target alone): Adding `RECORD_COMPONENT` alone does not remove the duplicate. `@EventTag` must
   keep its `FIELD` and `METHOD` targets for classes that are not records, so `javac` still places the annotation on
   the field and on the accessor as well: a local annotation with the shape of `@EventTag` and that target was present
   on the field, on the accessor and on the record component.
(g) Paragraph (AD-5, the behaviour change): This changes the result for one kind of record. A record whose explicitly
   declared accessor returns something other than the stored field, such as `UpperCased` above, yields both values
   today (`c-1` and `C-1`) and would yield only the value of the accessor (`C-1`). I see this as a correction, because
   the value of the accessor is the value of the record component, but it is a behaviour change, so I name it here for
   you to judge.
(h) Paragraph (the question): Do you agree with this approach, including that change?
(i) The existing line, unchanged: Kotlin `@JvmRecord` classes may need the same treatment.
(j) The existing line, unchanged: This came up while working on #5328, which touches the same resolver.

Everything else in the block stays byte for byte: Title, the other three sections, the reproducer and its output, the
links, the prettier-ignore comment before the fence and the footer as the last line.

Step C, the record outside the block (two places only; every other line stays byte for byte, including the Symptom,
Root cause, Workaround, Removal criteria, How to verify removal, Target, Status, the existing 2026-12-04 review
paragraph, Duplicate search, the relation paragraph, the open questions and the front matter).
- The longer-probe paragraph (HEAD lines 113-114): its first sentence becomes exactly "A longer probe with the same
  jars, run earlier the same day, printed facts that the proposal of the issue draft relies on." Its second sentence,
  on the cases of `ExplicitAccessor` and `AccessorOnly`, stays word for word. Rewrap the paragraph at 120 columns.
- Insert one new paragraph directly after the paragraph that starts "Revised on 2026-12-04 after an independent" (HEAD
  lines 219-225) and before the paragraph that starts "Duplicate search on", separated by blank lines, wrapped at 120
  columns, with these words: Revised again on 2026-12-04 by the author's decision: the Wanted Behaviour section of the
  issue now proposes one coherent approach, to resolve a tagged record component as one unit, in place of the three
  alternatives it listed before. The approach adds `RECORD_COMPONENT` to the targets of `@EventTag` and `@EventTags`,
  walks `Class.getRecordComponents()` once per payload type, takes the tag keys from the component, its field and its
  accessor, reads the value once through the accessor and reports a failing read as a record component. The section
  names the behaviour change for a record like `UpperCased`, which would yield only the value of its accessor, and
  asks the maintainers whether they agree. The approach was neither built nor run, the section gives no figures, and
  the other sections of the issue are unchanged.

Step D, gates. Run mise x -- ./gradlew spotlessApply --console=plain and re-read only the changed regions. Fix every
Vale or typos finding by rephrasing or by putting a code identifier in backticks; add a word to the Courses vocabulary
(config/vale/styles/config/vocabularies/Courses/accept.txt) only for a genuine technical term that cannot be written
otherwise, and name it in the SUMMARY. If a rephrase is needed inside the block, keep every phrase the verify pins.

Step E, commit and verify. Commit the record (and the vocabulary file if it changed) on the worktree branch with the
subject "docs(quick-261204-njn): propose one approach in the UP-0020 Wanted Behaviour section", ending with the
Co-Authored-By trailer of the session's attribution; the pre-commit hook (format, gitleaks, reuse, typos, vale) must
pass and is never bypassed. Copy the verify command of this task verbatim into M/verify.sh (a bash shebang line plus
the command) and run it with bash from the worktree root, writing its output to M/verify-out.txt (the sandbox refuses
the chain as one compound command; this is the 261204-lnm and 261204-mdx precedent, not a change of the gates). If a
gate fails, fix the cause, commit again with the same subject prefix and rerun. The SUMMARY quotes the new Wanted
Behaviour section, maps AD-1..AD-5 to its sentences, names the two aligned record places, lists the gate results and
says that nothing was posted and that the author reads the final text next.
  </action>
  <verify>
    <automated>M=/private/tmp/claude-501/s/966244388832/scratchpad/njn && MD=/private/tmp/claude-501/s/966244388832/scratchpad/mdx && L5=/private/tmp/claude-501/s/966244388832/scratchpad/lnm && AF=/Users/afanasyev/Development/AxonFramework && C=1f080bdd915bd2744cbe486dd46a9f7e64fcf9a0 && R=docs/upstream/0020-record-component-tag-resolved-twice.md && B="$(awk '/^````markdown$/{f=1;next} /^````$/{f=0} f' $R)" && T="$(grep '^Title: ' $R)" && W="$(printf '%s\n' "$B" | awk '/^### Wanted Behaviour$/{f=1;next} /^### /{f=0} f')" && JB="$(printf '%s\n' "$B" | tr '\n' ' ' | tr -s ' ')" && JW="$(printf '%s\n' "$W" | tr '\n' ' ' | tr -s ' ')" && JR="$(tr '\n' ' ' < $R | tr -s ' ')" && P="$(awk '/^Revised again on 2026-12-04/{f=1} f && /^$/{exit} f' $R | tr '\n' ' ' | tr -s ' ')" && fr() { awk -v t="$1" '$0 == "```" t {n++; if (n == 1) {f = 1; next}} f && /^```$/ {exit} f' $R; } && fb() { printf '%s\n' "$B" | awk -v t="$1" '$0 == "```" t {n++; if (n == 1) {f = 1; next}} f && /^```$/ {exit} f'; } && n() { printf '%s' "$1" | grep -o -F -- "$2" | wc -l | tr -d ' '; } && nw() { awk '/^````markdown$/{f=1;next} /^````$/{f=0} f' | awk '/^### Wanted Behaviour$/{s=1;next} /^### /{s=0} !s'; } && pre() { awk '/^## Upstream issue draft$/{exit} 1' | awk '/^A longer probe/{s=1} s && /^$/{s=0} !s'; } && mid() { awk '/^## Upstream issue draft$/{f=1} /^Title: /{f=0} f'; } && bash $L5/snap.sh > $M/clone-after.txt && cmp -s $M/clone-before.txt $M/clone-after.txt && test "$(find /Users/afanasyev/.cache/af-5328/scratch-wt /Users/afanasyev/.m2/repository/org/axonframework -newer $M/clone-before.txt -type f | wc -l | tr -d ' ')" -eq 0 && test "$(git --no-optional-locks -C $AF rev-parse 'axon-5.4.2^{commit}')" = 22acd58b9f59ee39d2c4efd32ca987efee420bcd && test "$(git --no-optional-locks -C $AF show $C:eventsourcing/src/main/java/org/axonframework/eventsourcing/annotation/EventTags.java | grep -c -F '@Target({ElementType.METHOD, ElementType.FIELD, ElementType.ANNOTATION_TYPE})')" -eq 1 && test "$(git --no-optional-locks -C $AF show $C:eventsourcing/src/main/java/org/axonframework/eventsourcing/annotation/EventTag.java | sed -n 99p)" = '@Target({ElementType.METHOD, ElementType.FIELD, ElementType.ANNOTATION_TYPE})' && test "$(git --no-optional-locks -C $AF show $C:eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java | grep -c -F '(member instanceof Field ? "field: " : "method: ")')" -eq 1 && test "$(gh search issues --repo AxonIQ/AxonFramework --author '@me' --include-prs --created '>=2026-12-04' --json number --jq length)" = "$(cat $M/gh-before.txt)" && test "$(wc -l < $MD/repro-stdout.txt | tr -d ' ')" -eq 8 && fr java > $M/g-r-java.txt && fb java > $M/g-b-java.txt && fr text > $M/g-r-text.txt && fb text > $M/g-b-text.txt && cmp -s $M/g-r-java.txt $MD/Repro.java && cmp -s $M/g-b-java.txt $MD/Repro.java && cmp -s $M/g-r-text.txt $MD/repro-stdout.txt && cmp -s $M/g-b-text.txt $MD/repro-stdout.txt && V="$(sed -n 's/.*Temurin-\([0-9][0-9.]*\)+.*/\1/p' $MD/java-version.txt | head -1)" && test -n "$V" && test "$(n "$JR" "Temurin $V against")" -ge 2 && test "$(printf '%s\n' "$B" | grep -c '^```java$')" -eq 1 && git show 4fdda9602084196400d780246979c84f8e3de82a:docs/upstream/0020-record-component-tag-resolved-twice.md > $M/base.md && cmp -s <(nw < $M/base.md) <(nw < $R) && cmp -s <(pre < $M/base.md) <(pre < $R) && test "$T" = "$(grep '^Title: ' $M/base.md)" && D="$(diff <(mid < $M/base.md) <(mid < $R) || true)" && test "$(printf '%s\n' "$D" | grep -c '^<')" -eq 0 && test "$(printf '%s\n' "$D" | grep -c '^>')" -ge 1 && test "$(n "$JR" 'options of the issue draft')" -eq 0 && test "$(n "$JR" 'printed facts that the proposal of the issue draft relies on')" -eq 1 && test "$(n "$JR" 'The cases of `ExplicitAccessor` and `AccessorOnly`, which it also covered, are in the reproducer output above.')" -eq 1 && test "$(grep -c '^Revised again on 2026-12-04' $R)" -eq 1 && test "$(grep -n '^Revised on 2026-12-04 after an independent' $R | cut -d: -f1)" -lt "$(grep -n '^Revised again on 2026-12-04' $R | cut -d: -f1)" && test "$(grep -n '^Revised again on 2026-12-04' $R | cut -d: -f1)" -lt "$(grep -n '^Duplicate search on' $R | cut -d: -f1)" && test "$(n "$P" 'Wanted Behaviour')" -ge 1 && test "$(n "$P" 'one coherent approach')" -ge 1 && test "$(n "$P" 'decision')" -ge 1 && test "$(n "$P" '`UpperCased`')" -ge 1 && test "$(n "$JW" 'Add `RECORD_COMPONENT` to the targets of `@EventTag` and `@EventTags`')" -eq 1 && test "$(n "$JB" '(and to `@EventTags` for repeated tags)')" -eq 0 && test "$(n "$JW" 'walk `Class.getRecordComponents()` once')" -eq 1 && test "$(n "$JW" 'per payload type')" -ge 1 && test "$(n "$JW" 'tag keys from the component itself, its field and its accessor')" -eq 1 && test "$(n "$JW" 'separate tagged members')" -ge 1 && test "$(n "$JW" 'meta-annotated with `@EventTag` but lacks the `RECORD_COMPONENT` target keeps working')" -eq 1 && test "$(n "$JW" 'as today')" -ge 1 && test "$(n "$JW" 'through the accessor, which is the public contract of a record component')" -eq 1 && test "$(n "$JW" '`record component: courseId`')" -ge 1 && test "$(n "$JW" '`field: courseId`')" -ge 1 && test "$(n "$JW" 'alone does not remove the duplicate')" -eq 1 && test "$(n "$JW" 'must keep its `FIELD` and `METHOD` targets')" -eq 1 && test "$(n "$JW" 'was present on the field, on the accessor and on the record component')" -eq 1 && test "$(n "$JW" '(`c-1` and `C-1`)')" -eq 1 && test "$(n "$JW" '(`C-1`)')" -ge 1 && test "$(n "$JW" 'behaviour change')" -ge 1 && test "$(n "$JW" 'correction')" -ge 1 && test "$(n "$JW" 'Do you agree with this approach')" -eq 1 && test "$(printf '%s\n' "$W" | grep -c -x -F 'Kotlin `@JvmRecord` classes may need the same treatment.')" -eq 1 && test "$(n "$JW" 'This came up while working on #5328, which touches the same resolver.')" -eq 1 && test "$(printf '%s' "$JB" | grep -o -E 'I see three ways|without a preference|which one you would accept|Skip the field of a record component|separate path for records' | wc -l | tr -d ' ')" -eq 0 && test "$(printf '%s\n' "$JW" | perl -pe 's/`[^`]*`//g; s/#5328//g; s/(^| )[0-9][.] / /g' | grep -c '[0-9]')" -eq 0 && test "$(printf '%s\n' "$JW" | grep -c -i -E 'JMH|benchmark|measur|implemented|prototype|faster|slower|nanosecond|allocat|Temurin')" -eq 0 && test "$(printf '%s\n' "$JB" | grep -c -i -E 'pull request|happy to|I can open|I could open|I would open|contribute')" -eq 0 && test "$(n "$JB" 'Axon Framework 5.4.2 (by source) and `main` at commit 1f080bdd915bd2744cbe486dd46a9f7e64fcf9a0 (reproduced)')" -eq 1 && test "$(n "$JB" 'Because `@EventTag` applies to fields and methods, `javac` propagates the annotation of a record component to the private field and to the implicitly declared accessor')" -eq 1 && test "$(n "$JR" 'Because `@EventTag` applies to fields and methods, `javac` propagates the annotation of a record component to the private field and to the implicitly declared accessor')" -ge 2 && test "$(printf '%s' "$JR" | grep -o -i -E 'without (a|the) `RECORD_COMPONENT` target' | wc -l | tr -d ' ')" -eq 0 && test "$(n "$JB" 'the only cost is that the per-member work is done twice: two reflective reads and two tag sets per `resolve` call')" -eq 1 && test "$(n "$JR" 'per-member work is done twice')" -ge 4 && test "$(grep -c -F 'doubled' $R)" -eq 0 && test "$(n "$JB" '128.4 +/- 3.7 ns and 968 bytes')" -eq 1 && test "$(n "$JB" '(JMH, Temurin 25)')" -eq 1 && test "$(printf '%s\n' "$B" | grep -c -E '87[.]1|176[.]4|714|41[.]3|48[.]0|89[.]3|fork|C2|Spliterator|speed mode|axon-kotlin|warm-up|Student|was not measured|reference this issue|will reference|have not checked|blob/axon-5[.]4[.]2/|only the work|doubled')" -eq 0 && test "$(grep -c -F 'blob/axon-5.4.2/' $R)" -eq 0 && test "$(grep -c -F '56c761d3' $R)" -eq 0 && test "$(grep -c -F 'blob/22acd58b9f59ee39d2c4efd32ca987efee420bcd/' $R)" -ge 3 && test "$(printf '%s\n' "$B" | grep -c -F 'blob/22acd58b9f59ee39d2c4efd32ca987efee420bcd/')" -ge 1 && test "$(printf '%s\n' "$B" | grep -c -F 'Kotlin')" -eq 1 && test "$(awk '/^Open question/{f=1} f && /^$/{exit} f' $R | grep -c -F 'JvmRecord')" -ge 1 && test "$(n "$JR" 'one Java file with four records')" -eq 1 && test "$(grep -c '^Revised on 2026-12-04 after an independent' $R)" -eq 1 && test "$(n "$JR" 'waits for an independent')" -eq 0 && test "$(grep -c '^````markdown$' $R)" -eq 1 && test "$(awk '/^````markdown$/ {print prev; exit} {prev = $0}' $R)" = '<!-- prettier-ignore -->' && test "$(grep -c '^Title: ' $R)" -eq 1 && test "$(grep -c -F 'Target: `AxonIQ/AxonFramework`' $R)" -eq 1 && test "$(printf '%s\n' "$B" | grep '^### ' | paste -sd'|' -)" = '### Enhancement Description|### Current Behaviour|### Wanted Behaviour|### Possible Workarounds' && test "$(printf '%s\n' "$B" | grep -v '^[[:space:]]*$' | tail -1)" = '_Prepared with an AI coding agent; I reviewed and approved the text before posting._' && test "$(printf '%s\n%s\n' "$T" "$B" | grep -c -E 'UP-[0-9]{4}|ADR-[0-9]|docs/(upstream|adr|templates)|[.]planning|axon5-dcb|aanbrn|261204|/Users/|[.]cache/|af-5328|r60bench|probe-|mise x|gsd|claude-501')" -eq 0 && test "$(printf '%s\n%s\n' "$T" "$B" | perl -ne 'chomp; $n++ if /[^\x20-\x7E]/; END { print $n+0, "\n" }')" -eq 0 && test "$(printf '%s\n' "$B" | grep -c -i -E 'generated with|happy to contribute')" -eq 0 && test "$(printf '%s\n' "$B" | awk '/^```/{c=!c; next} !c' | perl -pe 's/`[^`]*`//g' | grep -c '[@]')" -eq 0 && test "$(printf '%s\n' "$B" | grep -v -E 'https?://' | awk 'length > 120' | wc -l | tr -d ' ')" -eq 0 && test "$(printf '%s\n' "$B" | grep -c -F 'github.com/AxonIQ/AxonFramework/blob/1f080bdd915bd2744cbe486dd46a9f7e64fcf9a0/')" -ge 3 && test "$(grep -c -F '/Users/' $R)" -eq 0 && test "$(grep -c -F '.cache/' $R)" -eq 0 && test "$(grep -c 'UPSTREAM: UP-' $R)" -eq 0 && test "$(grep -c -F 'status: "open"' $R)" -eq 1 && test "$(grep -c -F 'updated: "2026-12-04"' $R)" -eq 1 && echo CONTENT OK && mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain && mise x -- vale --no-global --config .vale.ini $R | grep -Eq '(^|[^0-9])0 errors, 0 warnings' && mise x -- typos --isolated --config _typos.toml --force-exclude $R && mise x -- editorconfig-checker $R && L="$(git log -1 --format=%s)" && printf '%s\n' "$L" | grep -q '^docs(quick-261204-njn): .*UP-0020' && S="$(git status --short)" && test -z "$S" && echo ALL OK  # baselines @8082ac2 (record identical to 4fdda96); every content gate also passed on a scratch copy carrying the planned text: snapshot cmp exit [HEAD=0 EXPECT==0 @8082ac2 GUARD MUTATION: checkout, fetch or build in the clone or the scratch checkout]; files newer than the Step A marker [HEAD=0 EXPECT==0 @8082ac2 GUARD MUTATION: a Maven run or install]; peeled tag [HEAD=present EXPECT==present @8082ac2 GUARD MUTATION: a moved or re-created tag]; EventTags target line [HEAD=1 EXPECT==1 @8082ac2 GUARD MUTATION: an upstream commit whose EventTags already lists RECORD_COMPONENT]; EventTag line 99 [HEAD=present EXPECT==present @8082ac2 GUARD MUTATION: a different upstream commit]; field or method message expression [HEAD=1 EXPECT==1 @8082ac2 GUARD MUTATION: AD-4 wording without its source]; own upstream items since 2026-12-04, equal to the Step A count [HEAD=0 EXPECT==0 @8082ac2 GUARD MUTATION: any GitHub write]; reproducer stdout lines [HEAD=8 EXPECT==8 @8082ac2 GUARD MUTATION: a deleted or rewritten mdx output file]; four block cmp exits [HEAD=0 EXPECT==0 @8082ac2 GUARD MUTATION: an edit to the reproducer or output blocks]; Temurin run sentences [HEAD=2 EXPECT>=2 @8082ac2 GUARD MUTATION: rewording the run sentences]; java fences in block [HEAD=1 EXPECT==1 @8082ac2 GUARD MUTATION: a code block added to Wanted Behaviour]; block without Wanted Behaviour vs 4fdda96, cmp exit [HEAD=0 EXPECT==0 @8082ac2 GUARD MUTATION: an edit to Enhancement Description, Current Behaviour or Possible Workarounds]; record before the draft section without the longer-probe paragraph, cmp exit [HEAD=0 EXPECT==0 @8082ac2 GUARD MUTATION: an edit to Symptom, Root cause, Workaround, Removal criteria or How to verify removal]; Title vs 4fdda96 [HEAD=present EXPECT==present @8082ac2 GUARD MUTATION: a changed Title]; deleted lines between the draft heading and the Title [HEAD=0 EXPECT==0 @8082ac2 GUARD MUTATION: rewording Target, Status, the review log, Duplicate search, relation or open questions]; added lines there [HEAD=0 EXPECT>=1 @8082ac2]; old lead-in phrase [HEAD=1 EXPECT==0 @8082ac2]; new lead-in phrase [HEAD=0 EXPECT==1 @8082ac2]; probe second sentence [HEAD=1 EXPECT==1 @8082ac2 GUARD MUTATION: rewording the second sentence of the longer-probe paragraph]; Revised-again line [HEAD=0 EXPECT==1 @8082ac2]; position after the review paragraph, test exit [HEAD=error:2 EXPECT==0 @8082ac2]; position before Duplicate search, test exit [HEAD=error:2 EXPECT==0 @8082ac2]; new paragraph phrase Wanted Behaviour [HEAD=0 EXPECT>=1 @8082ac2]; new paragraph phrase one coherent approach [HEAD=0 EXPECT>=1 @8082ac2]; new paragraph word decision [HEAD=0 EXPECT>=1 @8082ac2]; new paragraph name UpperCased [HEAD=0 EXPECT>=1 @8082ac2]; AD-1 phrase [HEAD=0 EXPECT==1 @8082ac2]; old third-alternative parenthesis [HEAD=1 EXPECT==0 @8082ac2]; AD-2 walk [HEAD=0 EXPECT==1 @8082ac2]; per payload type [HEAD=0 EXPECT>=1 @8082ac2]; keys phrase [HEAD=0 EXPECT==1 @8082ac2]; separate tagged members [HEAD=0 EXPECT>=1 @8082ac2]; meta-annotation sentence [HEAD=0 EXPECT==1 @8082ac2]; as today [HEAD=0 EXPECT>=1 @8082ac2]; accessor contract [HEAD=0 EXPECT==1 @8082ac2]; record component message [HEAD=0 EXPECT>=1 @8082ac2]; field message [HEAD=0 EXPECT>=1 @8082ac2]; alone phrase [HEAD=0 EXPECT==1 @8082ac2]; FIELD and METHOD stay [HEAD=0 EXPECT==1 @8082ac2]; probe fact [HEAD=1 EXPECT==1 @8082ac2 GUARD MUTATION: dropping the local-annotation fact]; both values [HEAD=0 EXPECT==1 @8082ac2]; accessor value [HEAD=0 EXPECT>=1 @8082ac2]; behaviour change [HEAD=0 EXPECT>=1 @8082ac2]; correction [HEAD=0 EXPECT>=1 @8082ac2]; question [HEAD=0 EXPECT==1 @8082ac2]; Kotlin line in Wanted Behaviour [HEAD=1 EXPECT==1 @8082ac2 GUARD MUTATION: moving or rewording the Kotlin line]; came-up line in Wanted Behaviour [HEAD=1 EXPECT==1 @8082ac2 GUARD MUTATION: moving or rewording the #5328 line]; old alternative phrases in block [HEAD=5 EXPECT==0 @8082ac2]; digits in Wanted Behaviour outside code, the issue number and list markers [HEAD=0 EXPECT==0 @8082ac2 GUARD MUTATION: a figure in the section]; build or timing claims in Wanted Behaviour [HEAD=0 EXPECT==0 @8082ac2 GUARD MUTATION: a claim that the approach was built or timed]; contribution offers in block [HEAD=0 EXPECT==0 @8082ac2 GUARD MUTATION: an offer to send a change]; versions sentence [HEAD=1 EXPECT==1 @8082ac2 GUARD MUTATION: an edit to Current Behaviour]; propagation sentence in block [HEAD=1 EXPECT==1 @8082ac2 GUARD MUTATION: an edit to Current Behaviour]; propagation sentence record-wide [HEAD=2 EXPECT>=2 @8082ac2 GUARD MUTATION: an edit to Root cause]; target-attributed propagation record-wide [HEAD=0 EXPECT==0 @8082ac2 GUARD MUTATION: the AD-2 sentence phrased as missing the target]; per-member cost sentence in block [HEAD=1 EXPECT==1 @8082ac2 GUARD MUTATION: an edit to Current Behaviour]; per-member phrase record-wide [HEAD=4 EXPECT>=4 @8082ac2 GUARD MUTATION: an edit to Symptom, Workaround or Target]; old cost word [HEAD=0 EXPECT==0 @8082ac2 GUARD MUTATION: reintroducing the old cost wording]; main figure [HEAD=1 EXPECT==1 @8082ac2 GUARD MUTATION: an edit to Current Behaviour]; JMH parenthesis [HEAD=1 EXPECT==1 @8082ac2 GUARD MUTATION: an edit to Current Behaviour]; removed measurement terms in block [HEAD=0 EXPECT==0 @8082ac2 GUARD MUTATION: a figure or JVM-mode remark in the block]; tag-name 5.4.2 links [HEAD=0 EXPECT==0 @8082ac2 GUARD MUTATION: a tag-name permalink]; tag object id [HEAD=0 EXPECT==0 @8082ac2 GUARD MUTATION: an annotated-tag permalink]; commit-form 5.4.2 links record-wide [HEAD=3 EXPECT>=3 @8082ac2 GUARD MUTATION: a dropped 5.4.2 link]; commit-form 5.4.2 links in block [HEAD=1 EXPECT>=1 @8082ac2 GUARD MUTATION: a dropped 5.4.2 link]; Kotlin lines in block [HEAD=1 EXPECT==1 @8082ac2 GUARD MUTATION: a second Kotlin remark]; JvmRecord in open questions [HEAD=1 EXPECT>=1 @8082ac2 GUARD MUTATION: an edit to the open questions]; four-records phrase [HEAD=1 EXPECT==1 @8082ac2 GUARD MUTATION: an edit to Minimal reproduction]; review Revised line [HEAD=1 EXPECT==1 @8082ac2 GUARD MUTATION: rewriting the review log]; pending-review phrase [HEAD=0 EXPECT==0 @8082ac2 GUARD MUTATION: an edit to Status]; markdown fence [HEAD=1 EXPECT==1 @8082ac2 GUARD MUTATION: a broken fence]; prettier-ignore before the fence [HEAD=present EXPECT==present @8082ac2 GUARD MUTATION: a removed prettier-ignore]; Title count [HEAD=1 EXPECT==1 @8082ac2 GUARD MUTATION: a duplicated Title]; Target line [HEAD=1 EXPECT==1 @8082ac2 GUARD MUTATION: an edit to Target]; four headings in order [HEAD=present EXPECT==present @8082ac2 GUARD MUTATION: a renamed or reordered heading]; footer last [HEAD=present EXPECT==present @8082ac2 GUARD MUTATION: text after the footer]; internal references [HEAD=0 EXPECT==0 @8082ac2 GUARD MUTATION: a record id, path or tool name in the issue]; non-ASCII lines [HEAD=0 EXPECT==0 @8082ac2 GUARD MUTATION: a typographic quote or dash]; attribution or offer lines [HEAD=0 EXPECT==0 @8082ac2 GUARD MUTATION: a tool attribution line]; at-sign outside code [HEAD=0 EXPECT==0 @8082ac2 GUARD MUTATION: an annotation name outside backticks or a code span broken across lines]; overlong non-URL block lines [HEAD=0 EXPECT==0 @8082ac2 GUARD MUTATION: a line over 120 columns]; main permalinks in block [HEAD=5 EXPECT>=3 @8082ac2 GUARD MUTATION: an edit to the Current Behaviour links]; home paths [HEAD=0 EXPECT==0 @8082ac2 GUARD MUTATION: a local path]; cache paths [HEAD=0 EXPECT==0 @8082ac2 GUARD MUTATION: a local path]; marker lines [HEAD=0 EXPECT==0 @8082ac2 GUARD MUTATION: a workaround marker]; status open [HEAD=1 EXPECT==1 @8082ac2 GUARD MUTATION: a status change]; updated date [HEAD=1 EXPECT==1 @8082ac2 GUARD MUTATION: a front matter change]; checkUpstreamRecords and spotlessCheck exit, passed on 4fdda96 [HEAD=0 EXPECT==0 @8082ac2 GUARD MUTATION: broken front matter or formatting]; Vale, typos and editorconfig-checker exits, passed on the scratch copy [HEAD=0 EXPECT==0 @8082ac2 GUARD MUTATION: a lint finding in the changed text]; commit subject grep exit [HEAD=error:1 EXPECT==0 @8082ac2]; git status lines after the commit [HEAD=0 EXPECT==0 @8082ac2 GUARD MUTATION: uncommitted edits left in the worktree]</automated>
  </verify>
  <done>
The Wanted Behaviour section of the issue block carries the proposal of Step B word for word (AD-1..AD-5, the Kotlin
line, the #5328 line, the question to the maintainers), with no figure, no build or timing claim and no contribution
offer; every other part of the block, the Title and the record outside the two aligned places are byte-identical to
4fdda96; the longer-probe lead-in refers to the proposal; a "Revised again on 2026-12-04" paragraph after the review
paragraph records the author's decision; all gates pass and print ALL OK; one docs(quick-261204-njn) commit; no GitHub
write, the clone snapshot is unchanged and nothing was written to the scratch checkout or the local Maven repository.
  </done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| agent -> GitHub (AxonIQ/AxonFramework) | Only the read-only searches of Step A and the verify cross here; any write would publish without the author's approval (UPS-03) |
| agent -> upstream clone, scratch checkout, local Maven repository | The author's #5328 work and the main jars live there; the plan may only read |
| record and draft -> public | The record is pushed with this repository and the draft is posted later; private data must stay out |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261204-njn-01 | Elevation of privilege | gh use | high | mitigate | gh only for the read-only search; the verify requires the count of the author's upstream issues and pull requests since 2026-12-04 to equal the Step A count |
| T-261204-njn-02 | Tampering | upstream clone, its worktrees, scratch checkout, local Maven axonframework group | high | mitigate | Read-only git with the no-optional-locks option; scripts and outputs under the session scratchpad; the verify compares the snap.sh snapshot with the one taken at Step A and requires no file newer than it under the scratch checkout and the Maven axonframework group |
| T-261204-njn-03 | Information disclosure | the record and the issue block | medium | mitigate | The verify greps home and cache paths and marker lines in the record and internal references (record ids, ADRs, repository and scratch paths, quick ids, tooling) in the Title and block; gitleaks runs in the pre-commit hook |
| T-261204-njn-04 | Spoofing | issue prose | medium | mitigate | Annotation names stay in backticks; the verify strips code and counts at-signs (0) |
| T-261204-njn-05 | Repudiation | claims in the proposal | medium | mitigate | The section carries no figure and no build or timing claim (verify gates); the behaviour change for `UpperCased` is named and left to the maintainers; AD-4 is grounded in the read-only check of the message expression at 1f080bdd91; the footer discloses AI assistance; posting waits for the author |
| T-261204-njn-SC | Tampering | npm/pip/cargo installs | low | accept | No package is installed and nothing is compiled or run |
</threat_model>

<verification>
- The task verify command exits 0 and prints ALL OK when run with bash from the worktree root (as M/verify.sh).
- `mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain` passes and UP-0020 stays `open`.
- The clone snapshot is unchanged, nothing new under the scratch checkout or the local Maven axonframework group, and
  no upstream issue, pull request or comment was created.
</verification>

<success_criteria>
- Wanted Behaviour proposes one coherent approach (AD-1..AD-5), keeps the Kotlin and #5328 lines and asks the
  maintainers whether they agree; the three alternatives are gone.
- The record's longer-probe lead-in and the new dated paragraph are the only record changes outside the block; every
  other section and the other issue sections are byte-identical to 4fdda96.
- Every Keep item holds; all gates pass; one commit; no GitHub write, no probe or benchmark, no change outside this
  repository except the session scratchpad.
</success_criteria>

<output>
Create `.planning/quick/261204-njn-rewrite-the-wanted-behaviour-section-of-/261204-njn-SUMMARY.md` when done
</output>

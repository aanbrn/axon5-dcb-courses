---
phase: quick-261127-iih
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/upstream/0004-tag-resolver-value-classes.md
  - docs/adr/0013-upstream-records-and-workaround-markers.md
autonomous: true
requirements: [UPS-03, UPS-01, DOC-03]

estimate:
  tokens: 45000
  raw_tokens: 45000
  tasks: 2
  confidence: low

must_haves:
  truths:
    - "UP-0004 records, after its 2026-11-26 maintainer-answer paragraph and before the issue draft heading, that the option 1 implementation sits in an unpublished local branch of the author's fork, that independent review rounds and Qodana found no remaining correctness defect, that the overlapping maintainer draft AxonIQ/AxonFramework#4995 (draft since 2026-09-01, milestone Release 5.5.0) was found during review, that the author commented there on 2026-11-27 (issuecomment-7207641226) offering four related fixes and asking how to proceed, and that the pull request for #5328 builds on #4995 or on a separate base fix, opens only after that answer, and leads its description with the tag-value change for new events"
    - "UP-0004 keeps `status: \"reported\"`, `workaround: true`, `updated: \"2026-11-27\"`, its upstream link and its Workaround, Removal criteria and How to verify removal sections unchanged; the edit is insertion-only"
    - "ADR-0013's Publication (UPS-03) section ends with an amendment of 2026-11-27 (author decision) that lists seven ordered steps for an upstream pull request: fork and sync, search issues and open or draft pull requests first, upstream code style through the IntelliJ formatter dry run, Qodana JVM Community in diff mode on a separate worktree, independent review rounds, a final pre-publication review, and publication only after the author's approval with the AI-assistance disclosure"
    - "ADR-0013's issue paragraph and Discourse paragraph are unchanged and not duplicated; its front-matter `date` is 2026-11-27 and More Information names the amendment and quick task 261127-iih"
    - "Both files pass Vale with 0 errors and 0 warnings, typos, Spotless Prettier, `checkAdrs`, `checkUpstreamRecords`, `reuse lint` and editorconfig-checker"
    - "Nothing is published upstream: no push, pull request, comment or reaction is made by the executor"
  artifacts:
    - path: "docs/upstream/0004-tag-resolver-value-classes.md"
      provides: "Status narrative of 2026-11-27: unpublished option 1 branch, review result, the AxonIQ/AxonFramework#4995 overlap, the coordination comment and the next step"
      contains: "issuecomment-7207641226"
    - path: "docs/adr/0013-upstream-records-and-workaround-markers.md"
      provides: "Amendment of 2026-11-27: the upstream pull request contribution process under Publication (UPS-03)"
      contains: "Amendment of 2026-11-27"
  key_links:
    - from: "docs/adr/0013-upstream-records-and-workaround-markers.md"
      to: "docs/upstream/0004-tag-resolver-value-classes.md"
      via: "Step 2 of the amendment names AxonIQ/AxonFramework#4995 and UP-0004 as the case that motivates searching open and draft pull requests first"
---

<objective>
Record two decisions the author took on 2026-11-27: the process for contributing a pull request to an upstream project,
as an amendment of ADR-0013's Publication (UPS-03) section, and the coordination with the overlapping maintainer draft
AxonIQ/AxonFramework#4995 in the status narrative of UP-0004.

Purpose: the upstream-first policy (UPS-03) so far only describes issues and forum posts. The first upstream code
contribution (the fix for AxonIQ/AxonFramework#5328) showed which steps a pull request needs, and that an existing draft
must be found before writing code. The record and the ADR keep both facts in the repository, checked by the same gates as
every other document.

Output: an insertion-only update of `docs/upstream/0004-tag-resolver-value-classes.md` and an amended
`docs/adr/0013-upstream-records-and-workaround-markers.md`, each committed atomically, with every documentation gate
green.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@docs/adr/0013-upstream-records-and-workaround-markers.md
@docs/upstream/0004-tag-resolver-value-classes.md
@docs/adr/0019-prose-linting-and-spell-checking.md

Facts verified by the planner on 2026-11-27 with read-only `gh` queries (re-check them in Task 1 step 1):

- `gh pr view 4995 --repo AxonIQ/AxonFramework --json title,isDraft,createdAt,milestone,state,url`: title "Fix
  KotlinReflectPropertyAccessStrategy to yield instead of throwing NPE", state OPEN, draft, created 2026-09-01, milestone
  "Release 5.5.0" (due 2027-01-14), opened by an Axon Framework maintainer.
- `gh api repos/AxonIQ/AxonFramework/issues/comments/7207641226`: the author's comment on #4995, created
  2026-11-27T01:52:09Z, URL `https://github.com/AxonIQ/AxonFramework/pull/4995#issuecomment-7207641226`.

House style observed in both files (it wins over any other style description, because consistency inside a file comes
first): British English; paragraphs hard-wrapped near 120 columns, not one sentence per line (Prettier runs with
`proseWrap: preserve`, so the breaks stay as written; a long URL may run past the limit, as several do at HEAD);
identifiers, file names, flags and exception names in code spans; upstream references written as
`AxonIQ/AxonFramework#NNNN` or `AxonFramework#NNNN` in prose, never the bare vendor form without a following `/`
(the `Courses.Axoniq` rule of ADR-0019). Status paragraphs of a record open with "<Kind> on YYYY-MM-DD" and link GitHub
comments as `([comment](URL))`, as the 2026-11-25 and 2026-11-26 paragraphs of UP-0004 do.

Prose rules that keep Vale at 0 errors and 0 warnings (the HEAD baseline of both files): no Latin abbreviations such as
"e.g." or "i.e."; no "will", "we", "our", "us", "I", "me" or "my" (Google.Will, Google.We, Google.FirstPerson
warnings); no spaced em dash (use a comma, colon, semicolon or parentheses); no "(s)" plurals; no exclamation marks;
product names in their vocabulary case (`IntelliJ`, `Qodana`, `Kotlin`, `Axon Framework`, `Axoniq`).

Gate baselines at HEAD (measured by the planner): Vale on both files prints `0 errors, 0 warnings and 0 suggestions in 2
files`; typos exits 0; `mise x -- ./gradlew spotlessPrettierCheck checkAdrs checkUpstreamRecords --console=plain` is
BUILD SUCCESSFUL; `mise x -- reuse lint --quiet` and `mise x -- editorconfig-checker` exit 0; the working tree is clean.
Neither `docs/adr/**` nor `docs/upstream/**` is a governed path (`governance/governed-paths.txt`), so no ask rule fires.
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Record the AxonFramework#4995 coordination in UP-0004 and prove the full gate chain on it</name>
  <files>docs/upstream/0004-tag-resolver-value-classes.md</files>
  <read_first>docs/upstream/0004-tag-resolver-value-classes.md (lines 87-123: the status narrative and the heading that follows it), docs/upstream/0001-decision-capture-extension-point.md (lines 118-136: the "Pull request on" and "Status on" paragraph style)</read_first>
  <action>
Thinnest end-to-end slice: one inserted narrative block in the record, run through every gate that CI applies to it
(Vale, typos, Prettier, `checkUpstreamRecords`, REUSE, editorconfig-checker) and committed, before the larger ADR edit.

1. Re-verify the facts listed in the plan context with the two read-only `gh` commands shown there (`gh pr view` and
   `gh api` with the default GET method). Use only read-only queries: this plan publishes nothing (UPS-03). If `gh` is
   unavailable or unauthenticated, use the planner-verified values from the context and say so in the SUMMARY. If a value
   differs (for example #4995 is no longer a draft or its milestone changed), record the value `gh` shows today and
   report the difference.

2. Insert one or two paragraphs directly after the paragraph that starts "Maintainer answer on 2026-11-26" (it ends with
   "...before it is opened.") and before the heading "### AnnotationBasedTagResolver tags the unboxed value of a Kotlin
   value-class property", separated by blank lines. Open the block with "Progress on 2026-11-27:" (a second paragraph,
   if used, opens with "Coordination on 2026-11-27"). The block states, in this order:
   - The implementation follows option 1 in a local branch of the author's fork that is not yet published. Do not name
     the branch, the fork URL or any local path.
   - Independent review rounds and a Qodana run found no remaining correctness defect.
   - During that review the overlapping maintainer draft
     [AxonIQ/AxonFramework#4995](https://github.com/AxonIQ/AxonFramework/pull/4995) came to light: it changes
     `KotlinReflectPropertyAccessStrategy` to return `null` instead of throwing a `NullPointerException`, has been a
     draft since 2026-09-01 and sits on milestone "Release 5.5.0".
   - On 2026-11-27 the author commented on that draft
     ([comment](https://github.com/AxonIQ/AxonFramework/pull/4995#issuecomment-7207641226)), offering the related fixes
     from the branch (property values that are `null`, `null` in a nullable value-class property, `@Nullable` on
     `AbstractMethodPropertyAccessStrategy#propertyFor`, and a `PropertySequencingPolicy` regression test) and asking
     how to proceed.
   - The pull request for #5328 builds on #4995 or on a separate base fix, as the answer decides, and is opened only
     after that answer; the author waits about two days for it.
   - Its description calls out first that the tag values of new events can change for some payloads, while stored
     events keep the tags they were appended with.
   Phrase the future plans without "will" (for example "is opened only after", "builds on"). Keep the block to roughly
   six to ten wrapped lines.

3. Change nothing else in the file: `status: "reported"`, `workaround: true`, the `upstream` list, `reported`, the
   Workaround, Removal criteria and How to verify removal sections and the issue draft stay byte for byte. `updated` is
   already `"2026-11-27"` at HEAD, which satisfies the requested bump; leave it. Do not touch the stale "5.7.0" sentence
   in Removal criteria (outside this task's scope; the planner reports it to the orchestrator).

4. Run the verify chain below, fix any finding by rewording (never by adding vocabulary entries or Vale comments), then
   commit only this file with the message `docs(quick-261127-iih): record the AxonFramework#4995 coordination in
   UP-0004`, ending with the attribution line from the session's system reminder. Let the lefthook pre-commit hook run;
   never pass `--no-verify`. Do not push.
  </action>
  <verify>
    <automated>
mise x -- typos --isolated --config _typos.toml --force-exclude docs/upstream/0004-tag-resolver-value-classes.md
mise x -- ./gradlew spotlessPrettierCheck checkUpstreamRecords --console=plain
mise x -- reuse lint --quiet
mise x -- editorconfig-checker
git diff --numstat c3caabb -- docs/upstream/0004-tag-resolver-value-classes.md
mise x -- vale --no-global --config .vale.ini docs/upstream/0004-tag-resolver-value-classes.md | grep -c "0 errors, 0 warnings" # [HEAD=1 EXPECT==1 @c3caabb GUARD MUTATION: add a sentence with "will" or a misspelled word to the new block and the count drops to 0]
grep -c '^status: "reported"$\|^workaround: true$\|^updated: "2026-11-27"$' docs/upstream/0004-tag-resolver-value-classes.md # [HEAD=3 EXPECT==3 @c3caabb GUARD MUTATION: set status to fixed-upstream and the count drops to 2]
grep -c "issuecomment-7207641226" docs/upstream/0004-tag-resolver-value-classes.md # [HEAD=0 EXPECT==1 @c3caabb]
grep -c "pull/4995)" docs/upstream/0004-tag-resolver-value-classes.md # [HEAD=0 EXPECT>=1 @c3caabb]
grep -c "PropertySequencingPolicy" docs/upstream/0004-tag-resolver-value-classes.md # [HEAD=0 EXPECT>=1 @c3caabb]
grep -c "propertyFor" docs/upstream/0004-tag-resolver-value-classes.md # [HEAD=0 EXPECT>=1 @c3caabb]
awk '/issuecomment-7197075967/{a=NR} /issuecomment-7207641226/{b=NR} /^### AnnotationBasedTagResolver tags the unboxed/{c=NR} END{print (a&&b&&c&&a<b&&b<c)?1:0}' docs/upstream/0004-tag-resolver-value-classes.md # [HEAD=0 EXPECT==1 @c3caabb]
    </automated>
    Every command exits 0. The `git diff --numstat` line compares the file with the planning base `c3caabb` (an
    ancestor of the executor's base, and the file is untouched in between), before or after the commit: it prints one
    line whose second column (deleted lines) is `0`, which proves the edit is insertion-only.
  </verify>
  <done>UP-0004 carries the 2026-11-27 narrative in the required position with both GitHub links and all four offered fixes; status, workaround flag, upstream link and the Workaround section are unchanged; every gate of the verify chain passes; the change is one commit on the current branch, not pushed.</done>
</task>

<task type="auto">
  <name>Task 2: Amend ADR-0013's Publication section with the upstream pull request process</name>
  <files>docs/adr/0013-upstream-records-and-workaround-markers.md</files>
  <read_first>docs/adr/0013-upstream-records-and-workaround-markers.md (front matter, "### Publication (UPS-03)" lines 77-93, "## More Information" lines 140-146), docs/adr/0015-governance-hooks-for-worktrees-and-merges.md (lines 74-80 and 252-256: the "Amendment of YYYY-MM-DD (author decision):" paragraph and its More Information note), docs/adr/0014-claude-code-skills-and-mcp-servers.md (lines 1-5 and 76-86: the amendment bumped the front-matter `date`, kept `decision-makers`, and uses bold lead-ins in its list)</read_first>
  <action>
Amendment conventions of this repository (from ADR-0014 and ADR-0015): the amendment is a dated paragraph that starts
"Amendment of 2026-11-27 (author decision):", the front-matter `date` moves to the amendment date, `decision-makers`
stays `["repository author"]` (same author, as in ADR-0014), and More Information names the quick task that recorded it.

1. Front matter: change `date: "2026-11-23"` to `date: "2026-11-27"`. Nothing else in the front matter changes.

2. In "### Publication (UPS-03)", after the Discourse paragraph (which ends "...or it is typed character by
   character.") and before "### Consequences", add one paragraph and an ordered list. The paragraph starts
   "Amendment of 2026-11-27 (author decision):" and says, in one or two sentences, that a pull request to an upstream
   project passes the same approval gate as an issue and follows these steps. Then a numbered list of exactly seven
   items, each opening with a bold lead-in in the style of the ADR's other lists (for example "1. **Fork.**"), with
   continuation lines indented three spaces under the "1. " marker. Content per item, concise (one to three wrapped
   lines each):
   1. Fork: the work happens in a fork cloned outside this repository, on a branch freshly based on the upstream default
      branch, kept in sync with that branch before every verification run and before publication.
   2. Search first: before any code is written, the upstream repository is searched for existing issues and for open
      and draft pull requests that touch the same code; an existing draft is joined by a comment instead of a competing
      pull request. Name the case: AxonIQ/AxonFramework#4995, a maintainer's draft fixing the same
      `NullPointerException`, surfaced only during the review of the pull request for AxonIQ/AxonFramework#5328 (UP-0004).
   3. Code style: the IntelliJ command-line formatter runs with the upstream scheme (`axon_code_style.xml` for Axon
      Framework) in dry-run mode, with a separate IDE configuration directory so that a running IDE does not interfere;
      only the lines the change adds are judged, and untouched legacy formatting is not reformatted.
   4. Inspection: Qodana JVM Community runs with the `qodana.recommended` profile in diff mode
      (`--diff-start=<merge base>`) on a separate `git worktree` of the fork, because diff mode checks out the base
      commit; the repository's git directory is mounted into the container so that the worktree resolves.
   5. Review rounds: independent rounds, each by a fresh agent that gets the diff and the issue but no earlier
      conclusions, works read-only and verifies its findings with probes; rounds repeat until none finds a major defect,
      and a control review of the whole branch closes them. While the branch is unpublished, each fix is folded into the
      commit that introduced the code, with a test that fails without the fix.
   6. Final review: once the base and the sync are final, a last review checks the code for regressions after the rebase
      and the pull request text against the code: every claim, table and behaviour list.
   7. Publication: push, pull request and comments follow only after the author has approved the final diff and text,
      and the text ends with the AI-assistance disclosure in the form the already published texts use.
   Do not repeat or reword the Discourse paragraph and do not move the existing issue paragraph. Do not reference
   ADR-0019 in the amendment: its gates check this repository's documents, not texts published upstream (planner's
   choice under the "if relevant" latitude of the request).

3. "## More Information": append one bullet stating that the amendment of 2026-11-27 (author decision, recorded by
   quick task 261127-iih) added the pull request steps under Publication, and that UP-0004 records the overlap with
   AxonIQ/AxonFramework#4995 that step 2 guards against.

4. Leave every other section untouched, including the first Publication paragraph and its list of records. Run the
   verify chain below, fix findings by rewording, then commit only this file with the message
   `docs(quick-261127-iih): record the upstream pull request process in ADR-0013`, ending with the attribution line
   from the session's system reminder. Let the pre-commit hook run; do not push. Do not edit `.planning/STATE.md`.
  </action>
  <verify>
    <automated>
mise x -- typos --isolated --config _typos.toml --force-exclude docs/adr/0013-upstream-records-and-workaround-markers.md docs/upstream/0004-tag-resolver-value-classes.md
mise x -- ./gradlew spotlessPrettierCheck checkAdrs checkUpstreamRecords --console=plain
mise x -- reuse lint --quiet
mise x -- editorconfig-checker
mise x -- vale --no-global --config .vale.ini docs/adr/0013-upstream-records-and-workaround-markers.md docs/upstream/0004-tag-resolver-value-classes.md | grep -c "0 errors, 0 warnings" # [HEAD=1 EXPECT==1 @c3caabb GUARD MUTATION: write "e.g." or "will" into a new list item and the count drops to 0]
grep -c "min_first_post_typing_time" docs/adr/0013-upstream-records-and-workaround-markers.md # [HEAD=1 EXPECT==1 @c3caabb GUARD MUTATION: copy the Discourse paragraph into the amendment and the count rises to 2]
grep -c '^decision-makers: \["repository author"\]$' docs/adr/0013-upstream-records-and-workaround-markers.md # [HEAD=1 EXPECT==1 @c3caabb GUARD MUTATION: add a dated decision-makers entry and the count drops to 0]
grep -c "Amendment of 2026-11-27 (author decision):" docs/adr/0013-upstream-records-and-workaround-markers.md # [HEAD=0 EXPECT==1 @c3caabb]
grep -c '^date: "2026-11-27"$' docs/adr/0013-upstream-records-and-workaround-markers.md # [HEAD=0 EXPECT==1 @c3caabb]
awk '/^### Publication \(UPS-03\)/{f=1;next} /^### Consequences/{f=0} f && /^[1-7]\. /{c++} END{print c+0}' docs/adr/0013-upstream-records-and-workaround-markers.md # [HEAD=0 EXPECT==7 @c3caabb]
grep -c "AxonIQ/AxonFramework#4995" docs/adr/0013-upstream-records-and-workaround-markers.md # [HEAD=0 EXPECT>=2 @c3caabb]
grep -c "qodana.recommended" docs/adr/0013-upstream-records-and-workaround-markers.md # [HEAD=0 EXPECT==1 @c3caabb]
grep -c -- "--diff-start=" docs/adr/0013-upstream-records-and-workaround-markers.md # [HEAD=0 EXPECT==1 @c3caabb]
grep -c "axon_code_style.xml" docs/adr/0013-upstream-records-and-workaround-markers.md # [HEAD=0 EXPECT==1 @c3caabb]
grep -c "git worktree" docs/adr/0013-upstream-records-and-workaround-markers.md # [HEAD=0 EXPECT==1 @c3caabb]
grep -c "AI-assistance" docs/adr/0013-upstream-records-and-workaround-markers.md # [HEAD=0 EXPECT==1 @c3caabb]
grep -c "261127-iih" docs/adr/0013-upstream-records-and-workaround-markers.md # [HEAD=0 EXPECT==1 @c3caabb]
    </automated>
    Every command exits 0; the counts match their EXPECT values.
  </verify>
  <done>ADR-0013 carries the dated amendment with seven ordered steps covering every item the author decided, its date is 2026-11-27, More Information names the amendment and the quick task, the issue and Discourse paragraphs are unchanged, all gates pass, and the change is one commit, not pushed.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| Repository documents to the public | ADR-0013 and UP-0004 are public and feed the documentation site; whatever they state about upstream activity is read as fact |
| Executor to upstream GitHub | The executor reads `AxonIQ/AxonFramework` through `gh`; any write there would be a publication on the author's behalf |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-iih-01 | Elevation of Privilege | Upstream publication gate (UPS-03) | high | mitigate | Task 1 step 1 allows only `gh pr view` and `gh api` with the default GET method; the actions forbid push, pull request creation, comments and reactions; both commits stay local and unpushed |
| T-iih-02 | Tampering | Facts about AxonIQ/AxonFramework#4995 and the 2026-11-27 comment in UP-0004 | medium | mitigate | Planner verified title, draft state, creation date, milestone and comment URL with read-only `gh` queries; Task 1 re-checks them and records any drift in the SUMMARY; the verify chain greps the exact comment anchor |
| T-iih-03 | Information Disclosure | UP-0004 narrative about an unpublished branch | low | mitigate | The narrative names no fork URL, branch name, local path or unpublished code; it lists only the fixes the public comment already offers |
| T-iih-04 | Denial of Service | Documentation gates (Vale, typos, Prettier, `checkAdrs`, `checkUpstreamRecords`) | low | mitigate | Every gate runs before each commit with HEAD baselines recorded; findings are fixed by rewording, never by vocabulary entries or suppression comments |
| T-iih-SC | Tampering | npm/pip/cargo installs | high | accept | The plan installs no package; it edits two Markdown files with already pinned tools, so the package-legitimacy gate has nothing to audit |
</threat_model>

<verification>
- Both verify chains pass; the final Vale run over both files prints `0 errors, 0 warnings`.
- `mise x -- ./gradlew spotlessPrettierCheck checkAdrs checkUpstreamRecords --console=plain`, `mise x -- reuse lint
  --quiet` and `mise x -- editorconfig-checker` pass (lefthook does not run editorconfig-checker, so run it by hand).
- `git log --oneline -2` shows the two `docs(quick-261127-iih): ...` commits; `git status --short` is clean; nothing is
  pushed.
- `.planning/STATE.md` is unchanged by the executor.
</verification>

<success_criteria>
- ADR-0013 documents the seven-step upstream pull request process as a dated amendment of its Publication section, in
  the repository's amendment style, without duplicating the issue or Discourse rules.
- UP-0004 records the 2026-11-27 coordination on AxonIQ/AxonFramework#4995 and the next step for the #5328 pull request,
  with status `reported` and the workaround unchanged.
- Every documentation gate is green on both files.
</success_criteria>

<output>
Create `.planning/quick/261127-iih-record-the-upstream-pull-request-contrib/261127-iih-SUMMARY.md`. Record: the `gh`
values seen in Task 1 step 1 (or that the planner values were used and why); any difference from the planner-verified
facts; the gate outputs of both tasks; any rewording forced by a Vale or typos finding; and the two commit hashes.
</output>

## Orchestrator amendment (2026-11-27)

Also correct two stale facts in the same files (the "only adds lines" gate of Task 1 and the untouched-paragraph guard
of Task 2 are relaxed exactly for these two edits):
- UP-0004 "Removal criteria" (line ~78): upstream now plans the fix for Axon Framework 5.5.0 (milestone moved on
  2026-11-26, the author is assigned), earlier if a pull request lands first. Keep the historical status paragraphs
  that mention 5.7.0 unchanged.
- ADR-0013 first Publication paragraph (line ~83): UP-0006 and UP-0013 are no longer drafts; both were posted to the
  Axoniq forum on 2026-11-25 (UP-0006 after moderation released the account, UP-0013 afterwards; see the records'
  publication status). Rephrase that sentence accordingly without changing the rest of the paragraph.

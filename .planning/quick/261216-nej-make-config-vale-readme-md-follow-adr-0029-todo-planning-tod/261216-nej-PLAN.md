---
phase: quick-261216-nej
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - config/vale/README.md
  - .planning/todos/completed/2026-12-14-make-the-vale-readme-follow-adr-0029.md
  - .planning/quick/261216-nej-make-config-vale-readme-md-follow-adr-0029-todo-planning-tod/261216-nej-SUMMARY.md
files_deleted:
  - .planning/todos/pending/2026-12-14-make-the-vale-readme-follow-adr-0029.md
autonomous: true

must_haves:
  truths:
    - "The section Why vendored of `config/vale/README.md` is one sentence that cites ADR-0019 by plain-text ID for the choice of vendoring over Vale's package download and keeps the fact that `.vale.ini` sets no `Packages` key; it states none of ADR-0019's reasons for that choice"
    - "Step 1 of the section Update names the release cooldown by its owner (`renovate.json5`, CICD-04) and not by its length; step 5 cites the severity rule of ADR-0019 in place of its old parenthetical and keeps the command `mise x -- scripts/lint.sh typos vale`; steps 2 to 4, their commands and the closing line on Renovate are unchanged"
    - "The section Vocabulary keeps only how the two vocabulary files are written (one regular expression per line, sorted case-insensitively without the `(?i)` prefix) and cites ADR-0019 for which terms go into which file, in which form and which belong in code spans instead; it restates no part of the Vocabulary or Vendor name paragraphs or the Consequences of ADR-0019"
    - "The opening paragraph and the sections Source and Verify are unchanged, the five `##` headings are unchanged, no added line is wider than 120 columns, and the README gains no Markdown link and no code span path ending in `.md`"
    - "The todo is in `.planning/todos/completed/` with its text unchanged and one `## Outcome` section naming 261216-nej and ADR-0019, and is gone from `.planning/todos/pending/`"
    - "The SUMMARY lists every live citation of `config/vale/README.md` with what it cites the README for, every restatement elsewhere of the rules the README no longer states with its owner and the item that owns its change, and answers the three review questions of ADR-0029 for the README"
    - "Only the files of `files_modified` and `files_deleted` (and this plan) change in the item commits, and the Prettier check, `spotlessCheck` and the full `scripts/lint.sh` pass on the committed tree"
  artifacts:
    - path: "config/vale/README.md"
      provides: "The provenance, verification and update procedure of the vendored Google style and the format of the project's vocabulary, with every decision it uses cited to its owner"
      contains: "CICD-04"
    - path: ".planning/todos/completed/2026-12-14-make-the-vale-readme-follow-adr-0029.md"
      provides: "The closed todo with its Outcome note"
      contains: "## Outcome"
    - path: ".planning/quick/261216-nej-make-config-vale-readme-md-follow-adr-0029-todo-planning-tod/261216-nej-SUMMARY.md"
      provides: "The change map, the citation inventory, the restatement inventory, the ADR-0029 answers, the notes for the orchestrator and the Verification list"
      contains: "## Citations of config/vale/README.md"
  key_links:
    - from: "config/vale/README.md"
      to: "docs/adr/0019-prose-linting-and-spell-checking.md"
      via: "plain-text ADR-0019 citations in Why vendored, Update step 5 and Vocabulary name the owner of the vendoring choice, the severity rule and the vocabulary rule"
    - from: "config/vale/README.md"
      to: "renovate.json5"
      via: "Update step 1 names the cooldown of `renovate.json5` (CICD-04) instead of its length"
    - from: ".planning/todos/completed/2026-12-14-make-the-vale-readme-follow-adr-0029.md"
      to: "config/vale/README.md"
      via: "the Outcome note says what replaced each restated rule and that the SUMMARY lists every citation and restatement"
---

<objective>
Make `config/vale/README.md` follow rule 2 of ADR-0029 (one owner per rule). The README is the provenance record and
update procedure of the vendored Google style for Vale; ADR-0019 names it as the owner of that procedure. Besides its
own procedure, it restates four rules that other artifacts own: the reasons for vendoring (ADR-0019), the length of the
release cooldown (CICD-04, `renovate.json5`), the severity rule of `.vale.ini` (ADR-0019, and the copy has drifted: it
asks a reason only for a rule that is off, while ADR-0019 asks one for every deviation from the defaults) and the
vocabulary rule with its special cases (ADR-0019; the finding of the todo, line 81). Replace each with a citation of
its owner and keep what the README owns: the provenance, the verification, the update steps and the format of the
vocabulary files. Apply the review question of ADR-0029 and close the todo
`.planning/todos/pending/2026-12-14-make-the-vale-readme-follow-adr-0029.md` with an Outcome note.

Purpose: a maintainer who updates the vendored style or adds a vocabulary term follows one procedure in the README and
finds every decision behind it in its owner, so a change of ADR-0019 or of the cooldown no longer leaves a stale copy
in the README.

Output: the edited README, the todo in `completed/` with its Outcome note, and the SUMMARY with the change map, both
inventories, the ADR-0029 answers and the Verification list.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@.planning/todos/pending/2026-12-14-make-the-vale-readme-follow-adr-0029.md
@config/vale/README.md
@docs/adr/0019-prose-linting-and-spell-checking.md
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@.claude/skills/writing-for-readers/SKILL.md
@.claude/skills/verify-touched-modules/SKILL.md

Facts gathered at planning time (HEAD 650839f6, the batch base, 2026-12-16):

- Line map of `config/vale/README.md` (82 lines, ends with a newline). Title line 1; the opening paragraph lines 3-6
  (it names ADR-0019 in plain text). `## Source` line 8, its list and the paragraph on the 36 rules end at line 19.
  `## Why vendored` line 21, its paragraph lines 23-24: it gives ADR-0019's reasons for vendoring (pinned, reviewable,
  no download at lint time) and the fact about the `Packages` key. `## Verify` line 26 to line 46. `## Update` line
  48: step 1 lines 50-51 (it names the cooldown by its length), its code block 53-55, steps 2-4 lines 57-67, step 5
  lines 68-70 (its parenthetical on lines 68-69 restates the severity rule), and line 72, the closing line on Renovate.
  `## Vocabulary` line 74, its one paragraph lines 76-82; line 81 is 174 columns wide and line 45 is 157 (a command),
  so the width gate checks only the added lines.
- The owners in ADR-0019 (`docs/adr/0019-prose-linting-and-spell-checking.md`, 128 lines): the choice of vendoring over
  Vale's package download (Considered Options, lines 44-45; the offline driver, line 26); the paragraph Severity of the
  Decision Outcome (lines 66-79); the paragraph Vocabulary (lines 81-84: exact entries for product names, `(?i)`
  entries for generic words, `reject.txt` for wrong forms, commands and paths in code spans); the paragraph Vendor
  name (lines 86-89: the `(?i)` entry for the vendor name and its own rule); and two Consequences bullets (lines
  102-106: the case at a sentence start, and the front matter case). Line 101 names the README as the place of the
  update procedure, so the README owns the procedure and ADR-0019 owns the decisions.
- The owner of the cooldown: requirement CICD-04 (`.planning/REQUIREMENTS.md` line 152, "minimum release age") and the
  value `minimumReleaseAge` in `renovate.json5` line 16. `docs/tooling.md` line 922 already cites it in the same form
  for the vendored skills ("the cooldown of `renovate.json5` (CICD-04)").
- What the README owns and keeps: the provenance facts (release, checksum, tag commit, licence, approval date), the
  statement that the copy is never edited, the 36 rules of four types (36 `.yml` files under `styles/Google/` at HEAD),
  the verification commands, the update steps with the author's approval and the archive check of step 3, the trigger
  line on Renovate, and the vocabulary format. No other artifact states the format; both vocabulary files are sorted
  that way at HEAD (checked with the `(?i)` prefix stripped, `LC_ALL=C sort -f`). Step 2's approval is the README's own
  procedure step, like the separate one of `docs/tooling.md` for vendored skills, and stays.
- Lint scope: Vale does not lint the README (the section glob of `.vale.ini` matches the root `README.md` only; a probe
  of 2026-12-16 confirmed it). typos, Prettier through Spotless (`**/*.md` outside `.planning` and `.claude`),
  editorconfig-checker (line length disabled), REUSE, latin-script, eol and link-cycles do read it.
- link-cycles: the README holds no Markdown link and no code span path ending in `.md` (both counts 0 at HEAD), so it
  has no outgoing dependency. `docs/tooling.md` lines 77 and 524 point to it, and ADR-0019 line 101 cites it from a
  record. The plan keeps every citation in plain text, so no new edge appears. At HEAD,
  `mise x -- scripts/lint.sh typos vale link-cycles latin-script editorconfig` passes 5 of 5 ("117 dependencies from 194
  links between 72 artifacts, no cycle"), the Prettier check at the catalog version (3.10.2) passes on the README, and
  `spotlessCheck` ends `BUILD SUCCESSFUL`.
- Citations of the README outside the planning history
  (`git grep -l -e 'config/vale/README' -e 'Vale README' -e 'README.md in config/vale' -- . ':!config/vale/README.md' ':!.planning/todos' ':!.planning/quick' ':!.planning/phases' ':!.planning/quick-batches'`):
  8 files. `.planning/STATE.md:166` (the todo line), `NOTICE:56`, `REUSE.toml:73`, `_typos.toml:19`,
  `build-logic/src/main/kotlin/courses.root.gradle.kts:27`, `docs/adr/0019-prose-linting-and-spell-checking.md:101`,
  `docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md:25` and `:239`, `docs/tooling.md:77` and `:524`.
  Each cites the README for its provenance record, the pinned release or the update procedure, which all stay. The
  planning history holds 12 more files under `.planning/quick`, `.planning/phases` and `.planning/quick-batches`.
- Restatements elsewhere of the rules the README drops (none to edit here): `docs/tooling.md:507-508` (severity) and
  `:509-515` (the bullet A finding: entry kinds and code spans), owned by sibling item 261216-nee; `.vale.ini:5-6`,
  `:8-9`, `:17` and `:25-27`, `config/vale/styles/Courses/Axoniq.yml:2-4` and `scripts/lint.sh:187`, config and code
  comments that state a fact about their own line or block (ADR-0029, Scope and owner) and stay; `.planning/STATE.md:129`,
  a decision log line that the batch does not edit. A grep for them:
  `git grep -n -i -e 'accept\.txt' -e 'reject\.txt' -e 'Vale\.Terms' -e 'downloaded at lint' -e 'every Google rule' -- . ':!config/vale/README.md' ':!docs/adr/0019-prose-linting-and-spell-checking.md' ':!.planning/quick' ':!.planning/phases' ':!.planning/quick-batches' ':!.planning/todos' ':!.planning/debug' ':!config/vale/styles/Google'`
  printed 7 lines at HEAD; the STATE line and the Axoniq rule are found by name.
- The README states no rule on texts that people read, so ADR-0044 (created by sibling item 261216-ned) is not cited.
- Governed paths: none in scope. `config/vale/README.md` is outside `governance/governed-paths.txt` (which lists
  `config/vale/styles/Google/**` and `config/vale/styles/Courses/**`), and so are the todo and the SUMMARY.
- Sibling overlap: no other item of batch 261216-nec edits the README or this todo. 261216-nee edits `docs/tooling.md`,
  whose lines 77 and 524 stay true after this change. 261216-nel repoints ADR-0013 citations, and the README has none.
- Formatting: Prettier writes Markdown with `proseWrap: preserve`, so new prose is wrapped by hand at 120 columns, list
  continuation lines indented three spaces as in the file.

Decisions taken at planning (Claude's discretion, each with its reason):

- Every citation stays in plain text (ADR-0019, CICD-04, `renovate.json5`), as the README already cites ADR-0019. A
  Markdown link would add a dependency edge for no reader gain over the ID, and the file has no link today.
- Why vendored keeps its heading and becomes one sentence, as worded at planning: "Vendoring instead of Vale's package
  download is the decision of ADR-0019, so `.vale.ini` sets no `Packages` key." The heading keeps the section map of
  the README; the `Packages` fact is how the decision shows in this directory's configuration and warns a maintainer
  off Vale's package mechanism.
- Step 1, as worded at planning: "Find the newest release that has passed the cooldown of `renovate.json5` (CICD-04).
  If it is `v0.7.2`, there is nothing to do." It drops the length, the copy that would drift.
- Step 5, as worded at planning: "Review the levels in `.vale.ini` against changed and new rules by the severity rule
  of ADR-0019, then run both gates over every tracked file with `mise x -- scripts/lint.sh typos vale`." The
  parenthetical goes, because it had drifted from its owner.
- Vocabulary, as worded at planning: "`styles/config/vocabularies/Courses/accept.txt` and `reject.txt` hold one regular
  expression per line, sorted case-insensitively without the `(?i)` prefix. ADR-0019 decides which terms go into each
  file, in which form, and which belong in code spans instead: the Vocabulary and Vendor name paragraphs of its
  Decision Outcome and its Consequences." The format now names both files; both are sorted that way at HEAD, and Vale
  reads both as one expression per line.
- The opening paragraph stays: its title and first two sentences already name the vendored style and the project's
  own rules and vocabulary, so the purpose (keeping `config/vale/` up to date) is unchanged. Task 2 answers question 1
  of the review on that basis.
- The todo is closed with `git mv` and committed with plain git, not `gsd-tools query commit`, which can drop a file
  deletion (UP-0033). Its `files:` list stays as it is, because the item creates no file.
</context>

<planner_contributions>
- API Coverage Decision Checkpoint (`workflow.api_coverage_gate: true`): `api-coverage.cjs --json` over the item
  description returned `detected: false` (exit 1, no signal). The item integrates no external API, so no coverage
  matrix is written.
- Assumption-Delta Architecture Checkpoint (`workflow.assumption_delta` unset, advisory): a quick-batch item has no
  ROADMAP phase, so `assumption-delta.cjs --json` ran over the item description (`detected: false`). Decision recorded
  below.
- Schema Push Detection Gate (`workflow.schema_push_detection` unset): no schema file is in scope (one Markdown page, a
  todo and a SUMMARY), so no push task is injected.
- Security (`workflow.security_enforcement: true`, ASVS level 1, block on high): the `<threat_model>` block below; no
  threat is rated high, so none blocks.
</planner_contributions>

<assumption_delta_decision>
- Primary noun: the maintenance page of `config/vale/`, unchanged.
- Decision: no-change. Four restated rules become citations of their owners; no identity model, key or abstraction
  gains a second case, and no invariant test applies to a documentation edit.
</assumption_delta_decision>

<tasks>

<task type="tracer">
  <name>Task 1: Replace the four restated rules of the Vale README with citations of their owners, end to end</name>
  <files>config/vale/README.md</files>
  <read_first>
    - config/vale/README.md (the whole file, once)
    - docs/adr/0019-prose-linting-and-spell-checking.md lines 23-45, 66-89 and 96-108
    - renovate.json5 lines 1-20
    - .claude/skills/writing-for-readers/SKILL.md section "Check before showing a draft"
  </read_first>
  <action>
The one change goes the whole way first: the edit of the page, its gates and its commit. Line numbers are those of the
batch base 650839f6.

0. Record the starting commit for the SUMMARY: `git rev-parse HEAD`.
1. Check the current form. ADR-0019 must still hold the choice of vendoring in its Considered Options, the paragraphs
   Severity, Vocabulary and Vendor name in its Decision Outcome and the two Consequences bullets on the sentence start
   and the front matter (lines 44-45, 66-89 and 102-106 at the base); `renovate.json5` must still set
   `minimumReleaseAge`; `.planning/REQUIREMENTS.md` must still hold CICD-04. If ADR-0019 no longer states one of these,
   stop and report it: the citation would point to no owner.
2. Edit the README and change nothing else:
   a. Why vendored: replace the paragraph of lines 23-24 with the one sentence decided at planning, "Vendoring instead
      of Vale's package download is the decision of ADR-0019, so `.vale.ini` sets no `Packages` key." The heading and
      the blank lines around it stay.
   b. Update step 1: replace lines 50-51 with "1. Find the newest release that has passed the cooldown of
      `renovate.json5` (CICD-04). If it is `v0.7.2`, there is nothing to do.", wrapped at 120 columns with the
      three-space continuation indent. The code block below it stays.
   c. Update step 5: replace lines 68-70 with "5. Review the levels in `.vale.ini` against changed and new rules by the
      severity rule of ADR-0019, then run both gates over every tracked file with
      `mise x -- scripts/lint.sh typos vale`.", wrapped the same way. Steps 2 to 4 and line 72 stay as they are.
   d. Vocabulary: replace the paragraph of lines 76-82 with the two sentences decided at planning:
      "`styles/config/vocabularies/Courses/accept.txt` and `reject.txt` hold one regular expression per line, sorted
      case-insensitively without the `(?i)` prefix. ADR-0019 decides which terms go into each file, in which form, and
      which belong in code spans instead: the Vocabulary and Vendor name paragraphs of its Decision Outcome and its
      Consequences." Wrap at 120 columns.
   Every citation is a plain-text ID: no Markdown link and no code span path ending in `.md`. Keep no example entry,
   no Vale rule name and none of the special cases of the old paragraph: ADR-0019 owns them.
3. Read the four new texts once as a reader of the README would (a maintainer who updates the style or adds a term)
   and apply the check of `writing-for-readers` to them only. A wording change keeps every constraint: the citation of
   its owner, none of the owner's content restated, the `Packages` fact, the vocabulary format, the step numbers and
   the lint command. Report any change of wording in the SUMMARY.
4. Stage the file (`git add`). Run the gate below. If the Prettier check fails, run
   `mise x -- ./gradlew spotlessApply --console=plain` (Spotless formats `config/` and excludes `.planning` and
   `.claude`), confirm with `git status --short` that only the README changed, and stage it again. If the sandbox
   refuses a gate chain because it mixes git with other commands, run the git command on its own and the rest
   unchanged.
5. Commit the file: `docs(261216-nej): cite ADR-0019 and CICD-04 in the Vale README instead of restating them`.
  </action>
  <verify>
    <automated>F=config/vale/README.md; B=650839f6; BASE=$(git show "$B:$F") && DF=$(git diff -U0 "$B" -- "$F") && test -n "$DF" && A=$(printf '%s\n' "$BASE" | sed -n '23,24p;50,51p;68,70p;76,82p') && test "$(printf '%s\n' "$DF" | grep '^-' | grep -v '^--- ' | sed 's/^-//' | grep -v -x -F -e "$A" | wc -l | tr -d ' ')" -eq 0 && ! printf '%s\n' "$DF" | grep '^+' | grep -v '^+++ ' | awk 'length > 121' | grep -q . && test "$(grep '^## ' "$F")" = "$(printf '%s\n' "$BASE" | grep '^## ')" && ( for h in Source Verify; do test "$(awk -v h="## $h" '$0 == h {f=1; next} /^## /{f=0} f' "$F")" = "$(printf '%s\n' "$BASE" | awk -v h="## $h" '$0 == h {f=1; next} /^## /{f=0} f')" || { echo "section changed: $h"; exit 1; }; done ) && test "$(awk '/^## /{exit} 1' "$F")" = "$(printf '%s\n' "$BASE" | awk '/^## /{exit} 1')" && test "$(awk '/^2\. /{f=1} /^5\. /{f=0} f' "$F")" = "$(printf '%s\n' "$BASE" | awk '/^2\. /{f=1} /^5\. /{f=0} f')" && J=$(tr '\n' ' ' < "$F" | tr -s ' ') && ( for p in 'flags and identifiers belong in code spans' 'enforce its case everywhere' 'whose only check is' 'TokenIgnores' 'which `Vale.Avoid` reports' 'seven days' 'switched-off rule with a reason' 'available offline' 'never download anything' 'canonical spellings of product names'; do printf '%s' "$J" | grep -q -F -- "$p" && { echo "README keeps: $p"; exit 1; }; done; exit 0 ) && WV=$(awk '/^## Why vendored$/{f=1; next} /^## /{f=0} f' "$F") && printf '%s' "$WV" | grep -q 'ADR-0019' && printf '%s' "$WV" | grep -q -F '`Packages`' && UP=$(awk '/^## Update$/{f=1; next} /^## /{f=0} f' "$F" | tr '\n' ' ' | tr -s ' ') && ( for p in 'CICD-04' '`renovate.json5`' 'ADR-0019' 'mise x -- scripts/lint.sh typos vale' 'Check whenever Renovate proposes a Vale update. No Renovate manager tracks the style.'; do printf '%s' "$UP" | grep -q -F -- "$p" || { echo "Update lacks: $p"; exit 1; }; done ) && VO=$(awk '/^## Vocabulary$/{f=1; next} /^## /{f=0} f' "$F" | tr '\n' ' ' | tr -s ' ') && ( for p in 'one regular expression per line' 'sorted case-insensitively without the `(?i)` prefix' '`reject.txt`' 'ADR-0019' 'code span'; do printf '%s' "$VO" | grep -q -F -- "$p" || { echo "Vocabulary lacks: $p"; exit 1; }; done ) && ! grep -q -F '](' "$F" && ! grep -q -E '`[^`]*/[^`]*\.md(#[^`]*)?`' "$F" && mise x -- npx --yes "prettier@$(sed -n 's/^prettier = "\(.*\)"$/\1/p' gradle/libs.versions.toml)" --check "$F" && mise x -- scripts/lint.sh typos vale link-cycles latin-script editorconfig</automated>
    <!-- diff of the README against the base: [HEAD=absent EXPECT==present @650839f6]; removed lines outside base lines 23-24, 50-51, 68-70 and 76-82: [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: an edited Source line turns the gate red] -->
    <!-- added lines wider than 120 columns (121 with the diff marker): [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: a 125-column added line turns the gate red] -->
    <!-- regions that differ from the base among the headings, opening paragraph, Source, Verify and steps 2-4: [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: a paragraph added under Verify turns the gate red] -->
    <!-- the ten phrases of the restated rules, on the text joined across line breaks: [HEAD=present EXPECT==absent @650839f6 GUARD MUTATION: the old code-span sentence kept turns the gate red] -->
    <!-- the new citations (CICD-04 and renovate.json5 in Update, ADR-0019 in Update and Vocabulary): [HEAD=absent EXPECT==present @650839f6 GUARD MUTATION: CICD-04 dropped turns the gate red] -->
    <!-- the kept parts (ADR-0019 and the Packages fact in Why vendored, the lint command and the closing line in Update, the format, reject.txt and code span in Vocabulary): [HEAD=present EXPECT==present @650839f6 GUARD MUTATION: the sort format dropped turns the gate red] -->
    <!-- Markdown links and .md path code spans in the README: [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: a Markdown link to ADR-0019 turns the gate red] -->
    <!-- Prettier 3.10.2 check and the five lint steps pass at HEAD -->
    <!-- grounded on 2026-12-16 against a simulated edit with the planned wording (pass, also under zsh) and seven mutations (each fails) -->
  </verify>
  <done>The README's Why vendored is one sentence that cites ADR-0019 and keeps the `Packages` fact; Update step 1 cites
  the cooldown of `renovate.json5` (CICD-04) and step 5 the severity rule of ADR-0019; Vocabulary keeps only the format
  of the two files and cites ADR-0019; no other line changed and no link was added; Prettier, typos, Vale, link-cycles,
  latin-script and editorconfig pass; one commit holds the file.</done>
</task>

<task type="auto">
  <name>Task 2: Close the todo, inventory the citations and restatements, answer the ADR-0029 review and verify</name>
  <files>.planning/todos/completed/2026-12-14-make-the-vale-readme-follow-adr-0029.md, .planning/quick/261216-nej-make-config-vale-readme-md-follow-adr-0029-todo-planning-tod/261216-nej-SUMMARY.md</files>
  <read_first>
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md lines 65-98 and 165-179 (owners, the four rules, the direction of a link and the review question)
    - .planning/todos/completed/2026-12-14-make-adr-0020-follow-adr-0029.md section Outcome (the form of an Outcome note)
    - .planning/quick/261216-k8x-make-adr-0020-follow-adr-0029-todo-planning-todos-pending-20/261216-k8x-SUMMARY.md (the form of the SUMMARY sections and the citation table)
  </read_first>
  <action>
1. Citations: run
   `git grep -n -e 'config/vale/README' -e 'Vale README' -e 'README.md in config/vale' -- . ':!config/vale/README.md' ':!.planning/todos' ':!.planning/quick' ':!.planning/phases' ':!.planning/quick-batches'`
   and read each hit in its context. In the SUMMARY section `## Citations of config/vale/README.md`, give a table with
   file and line (the full repository-relative path as `git grep` prints it, because the gate looks for that path),
   what it cites the README for, and one verdict: (a) still true after this change; (b) cites the README for a rule it
   no longer states, to repoint, naming the item or todo that owns the change (none expected at planning); (c) no rule
   (the todo line, a record's history). Mark ADR-0019 and ADR-0029 as records whose links are reason citations
   (ADR-0029, rule 4), and the `docs/tooling.md` lines as the scope of sibling item 261216-nee. Add one sentence that
   counts the planning-history files that cite the README and leaves them as they are.
2. Restatements: run the restatement grep of the planning facts, add `.planning/STATE.md` line 129 and
   `config/vale/styles/Courses/Axoniq.yml`, and in the SUMMARY section `## Restatements of the removed rules` give a
   table: file and line, which removed rule it restates (vendoring, cooldown length, severity, vocabulary), its owner,
   and its disposition: the scope of 261216-nee for `docs/tooling.md`; a config or code comment that owns a fact about
   its own line or block and stays (ADR-0029, Scope and owner) for `.vale.ini`, the Axoniq rule and `scripts/lint.sh`;
   a decision log line the batch does not edit for `.planning/STATE.md`. If a grep finds a hit the planning facts do
   not list, classify it the same way. Edit none of these files.
3. Answer the three review questions of ADR-0029 (Confirmation) with yes or no for the README in the SUMMARY section
   `## ADR-0029 review`, each with one sentence: for question 1 the purpose sentence (keeping the files under
   `config/vale/` up to date: the provenance, verification and update of the vendored style and the format of the
   vocabulary); for question 2 which rules the README now states as its own and that no other artifact copies them;
   for question 3 that the README has no link out, that its plain-text citations point to the owners it uses (ADR-0019,
   CICD-04 and `renovate.json5`), and that the links into it come from users of its procedure or from records. A "no"
   that this plan caused (a restated rule left, a link added) is fixed in a new commit
   `docs(261216-nej): <what it fixes>` before the SUMMARY; a "no" that predates it and lies outside the README is
   reported with the item or todo that owns it, unfixed. A "no" is a finding, never a verdict on clarity.
4. Close the todo: `git mv .planning/todos/pending/2026-12-14-make-the-vale-readme-follow-adr-0029.md
   .planning/todos/completed/2026-12-14-make-the-vale-readme-follow-adr-0029.md`, then append one section `## Outcome`
   after Solution, in the form of the Outcome note of the ADR-0020 todo: the day and quick task 261216-nej; that the
   vocabulary paragraph now keeps only the format of the two files and cites ADR-0019 for the rule, the code-span rule
   included; that the reasons for vendoring, the cooldown length and the severity parenthetical were restated too and
   now cite ADR-0019 and the cooldown of `renovate.json5` (CICD-04); the findings of step 3; and that the SUMMARY lists
   every citation of the README and every restatement of the removed rules with its owner. Change no other line of the
   todo. Stage it and commit with plain git (`git add`, then `git commit`), not `gsd-tools query commit`, which can
   drop the deletion (UP-0033): `docs(261216-nej): close the todo that makes the Vale README follow ADR-0029`. Do not
   edit `.planning/STATE.md`; the batch completion updates its todo line. Never run Prettier with `--write` on
   `.planning/` or `.claude/` files.
5. Write the rest of the SUMMARY: `## Decisions` (the planning decisions applied, any wording change of Task 1 step 3,
   and the starting commit of Task 1); `## Change map` (each replaced passage by its lines at 650839f6, the rule it
   restated, its owner and the new text, plus what the README kept); `## Notes for the orchestrator` (that no ADR
   changed, so `checkAdrs` is unaffected; that the todo line `.planning/STATE.md:166` points to the pending path until
   the batch completion updates it; that `docs/tooling.md` lines 507-515 still restate the severity and vocabulary rules
   of ADR-0019 for 261216-nee, and that its lines 77 and 524 stay true; that `.planning/STATE.md:129` restates
   ADR-0019 as a decision log line); and `## Verification`.
6. Verify on the committed tree (the `eol` step needs a clean tree), per `verify-touched-modules`: the gate below, which
   runs the Prettier check of the README, `mise x -- ./gradlew spotlessCheck --console=plain` (`BUILD SUCCESSFUL`) and
   `mise x -- scripts/lint.sh` with every step (report a local fallback that skips a step with the notice it printed).
   No Kotlin or Gradle file and no document that the architecture rules read changes, so neither the architecture
   suites nor Qodana run. Fix a failure at its cause in a new commit, with no suppression and no relaxed check.
7. Write the SUMMARY with `status: complete` in its front matter and the Verification list of `verify-touched-modules`
   section 7 (command, result, commit). Do not commit it: in a quick batch the orchestrator commits the SUMMARY and the
   PLAN after the merge. The untracked SUMMARY does not stop the `eol` step, which compares tracked files only.
  </action>
  <verify>
    <automated>F=config/vale/README.md; B=650839f6; P0=.planning/todos/pending/2026-12-14-make-the-vale-readme-follow-adr-0029.md; T=.planning/todos/completed/2026-12-14-make-the-vale-readme-follow-adr-0029.md; S=.planning/quick/261216-nej-make-config-vale-readme-md-follow-adr-0029-todo-planning-tod/261216-nej-SUMMARY.md; test ! -e "$P0" && test -f "$T" && test "$(awk '$0 == "## Outcome" {n++} END {print n + 0}' "$T")" -eq 1 && BT=$(git show "$B:$P0") && diff -B <(printf '%s\n' "$BT") <(awk '/^## Outcome$/{exit} 1' "$T") >/dev/null && O=$(awk '/^## Outcome$/{m=1} m' "$T") && printf '%s' "$O" | grep -q 'ADR-0019' && printf '%s' "$O" | grep -q '261216-nej' && ( for s in '## Decisions' '## Change map' '## ADR-0029 review' '## Citations of config/vale/README.md' '## Restatements of the removed rules' '## Notes for the orchestrator' '## Verification'; do grep -q -x -F -- "$s" "$S" || { echo "SUMMARY lacks section: $s"; exit 1; }; done ) && L=$(git grep -l -e 'config/vale/README' -e 'Vale README' -e 'README.md in config/vale' -- . ':!config/vale/README.md' ':!.planning/todos' ':!.planning/quick' ':!.planning/phases' ':!.planning/quick-batches') && test -n "$L" && printf '%s\n' "$L" .vale.ini config/vale/styles/Courses/Axoniq.yml scripts/lint.sh | ( ok=0; while IFS= read -r p; do grep -q -F -- "$p" "$S" || { echo "SUMMARY misses $p"; ok=1; }; done; exit $ok ) && H=$(git log --format=%H -E --grep='^docs\(261216-nej\)' --grep='^fix\(261216-nej\)') && test "$(printf '%s\n' "$H" | sed '/^$/d' | wc -l | tr -d ' ')" -ge 2 && G=$(git log --format= --name-only -E --grep='^docs\(261216-nej\)' --grep='^fix\(261216-nej\)') && ! printf '%s\n' "$G" | sed '/^$/d' | sort -u | grep -v -x -E 'config/vale/README\.md|\.planning/todos/(pending|completed)/2026-12-14-make-the-vale-readme-follow-adr-0029\.md|\.planning/quick/261216-nej-[^/]+/261216-nej-(PLAN|SUMMARY)\.md' && mise x -- npx --yes "prettier@$(sed -n 's/^prettier = "\(.*\)"$/\1/p' gradle/libs.versions.toml)" --check "$F" && mise x -- ./gradlew spotlessCheck --console=plain && mise x -- scripts/lint.sh</automated>
    <!-- todo in pending/: [HEAD=present EXPECT==absent @650839f6]; todo in completed/ with its text unchanged before one Outcome section naming 261216-nej and ADR-0019: [HEAD=absent EXPECT==present @650839f6 GUARD MUTATION: an edit of the todo text above the Outcome turns the gate red] -->
    <!-- SUMMARY sections, every live file citing the README (8 at HEAD) and the three restating config and script files: [HEAD=absent EXPECT==present @650839f6] -->
    <!-- item commits (Task 1 and the todo; the orchestrator commits the SUMMARY and the PLAN): [HEAD=0 EXPECT>=2 @650839f6] -->
    <!-- files of item commits outside the declared set (docs/tooling.md, an ADR, .vale.ini, the vocabulary, STATE.md or any other file): [HEAD=absent EXPECT==absent @650839f6 GUARD MUTATION: any such edit turns the gate red] -->
    <!-- Prettier and spotlessCheck pass at HEAD; the full lint passed 14 of 14 steps at HEAD on 2026-12-16 (shell-tests about 400 s) -->
    <!-- the todo, SUMMARY and citation parts were grounded on 2026-12-16 against a simulated completed todo and SUMMARY under zsh (pass) -->
  </verify>
  <done>The todo is in `completed/` with its text unchanged and an Outcome note, and gone from `pending/`; the SUMMARY
  maps every replaced passage to its owner, lists and classifies every citation of the README and every restatement of
  the removed rules, answers the ADR-0029 review question for the README, records the decisions and the notes for the
  orchestrator, and holds the Verification list; every gate passes on the committed tree.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| maintenance page to binding rules | The README is what a maintainer follows to update the vendored style and the vocabulary; it must keep its own procedure whole and point to the owners of the decisions it uses |
| executor worktree to excluded paths | The item may edit only the README, its todo and its SUMMARY; no ADR, no `docs/tooling.md`, no `.vale.ini`, no vocabulary file, no style and no planning state |
| documentation to the public repository | The README, the todo and the SUMMARY become public on merge |
| executor shell to the npm registry | The Prettier check downloads one package through `npx` |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261216-nej-01 | Tampering | the update and verification procedure | medium | mitigate | Task 1's gate fails unless every removed line comes from the four restated passages and the opening paragraph, Source, Verify, steps 2-4, the closing line and the headings equal the base, so no provenance fact, checksum, command or procedure step can change |
| T-261216-nej-02 | Repudiation | the cited owners | low | mitigate | Task 1 step 1 stops the item if ADR-0019 no longer states a rule the README cites or the cooldown owner is gone, so every citation names a live owner |
| T-261216-nej-03 | Repudiation | citations and restatements | low | mitigate | The SUMMARY lists every live citation of the README and every restatement of the removed rules with its owner and disposition, checked by Task 2's gate, so a copy left in a sibling's file is handed over and not lost |
| T-261216-nej-04 | Elevation of privilege | governed and sibling paths | low | mitigate | `files_modified` names no governed path (the README lies outside `config/vale/styles/Google/**` and `config/vale/styles/Courses/**`); Task 2's scope gate fails on any file of an item commit outside the declared set |
| T-261216-nej-05 | Information disclosure | README and SUMMARY | low | accept | The text names ADR IDs, requirement IDs, file paths and commands only, and no command output with environment values goes into the SUMMARY; gitleaks runs in the pre-commit hook and `scripts/lint.sh` |
| T-261216-nej-SC | Tampering | npx Prettier | low | mitigate | `npx` runs the exact Prettier version of the catalog (3.10.2 at HEAD), the package Spotless already installs for every build; no new dependency enters the toolchain |
</threat_model>

<verification>
- Task gates: each task's automated verify passes on its commit; Task 2's on the final commit.
- Content: the README keeps its provenance, verification, update procedure and vocabulary format, and states no rule
  that ADR-0019 or the cooldown owner holds: Why vendored, Update steps 1 and 5 and Vocabulary cite them in plain text.
- Gates on the committed tree: the Prettier check at the catalog version passes on the README;
  `mise x -- ./gradlew spotlessCheck --console=plain` ends `BUILD SUCCESSFUL`; `mise x -- scripts/lint.sh` passes with
  every step.
- Scope: only the declared files change; no governed path is touched.
- No Kotlin or Gradle file changes, so Qodana does not run.
</verification>

<success_criteria>
- A maintainer who updates the vendored style or adds a vocabulary term finds the whole procedure in the README and
  every decision behind it in ADR-0019 or in the cooldown of `renovate.json5`, and the README no longer goes stale when
  one of those changes.
- No procedure step, provenance fact or command of the README is lost or reworded.
- The todo is closed with an Outcome note.
- The SUMMARY lists every citation of the README and every restatement of the removed rules with its owner, and
  answers the ADR-0029 review question for the README.
- Every gate passes on the committed tree.
</success_criteria>

<output>
Create `.planning/quick/261216-nej-make-config-vale-readme-md-follow-adr-0029-todo-planning-tod/261216-nej-SUMMARY.md`
when done
</output>

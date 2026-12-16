---
phase: quick-261216-nel
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .github/SECURITY.md
  - renovate.json5
  - mise.upstream.toml
  - docs/adr/0004-gsd-configuration.md
  - docs/adr/0027-axon-held-at-5-4-1-until-5-4-3.md
  - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
  - docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md
  - .planning/todos/pending/2026-11-28-find-a-minimal-reproduction-for-up-0015.md
  - .planning/todos/pending/2026-11-30-check-spike-wrap-up-output-path-when-adopting-the-skills-plugin.md
  - .planning/todos/pending/2026-12-09-adopt-the-feature-sliced-design-skill-and-frontend-skills.md
  - .planning/todos/pending/2026-12-11-analyse-the-full-contract-of-annotationbasedtagresolver-and.md
  - .planning/quick/261216-nel-repoint-the-remaining-citations-of-adr-0013-for-rules-that-b/261216-nel-SUMMARY.md
autonomous: true

must_haves:
  truths:
    - "A reader who follows the citation in the upstream-defect paragraph of .github/SECURITY.md, in the CodeRabbit CLI custom manager of renovate.json5 or in the header of mise.upstream.toml lands on ADR-0030 for the publication of upstream texts and patches; SECURITY.md keeps its ADR-0013 link for the records and markers"
    - "ADR-0004 (the Codex approval) and ADR-0043 (the upstream-contribution skill) cite ADR-0030, ADR-0027 links ADR-0031 for the dependency-update advisory, ADR-0029 cites ADR-0044 as plain text for the rule that the author alone confirms clarity, and the four pending todos that plan an upstream publication cite ADR-0030"
    - "Only citations changed: for every edited file, the text of the starting commit with the planned old-to-new pairs applied equals the new text once whitespace is normalised, so no rule text around a citation changed"
    - "After the edits, the only files in scope that still cite ADR-0013 are the eight that cite it for records, markers, the Prior reports section, the record need of ADR-0025 or as an example, with the planned count per file"
    - "Sibling files, the generated .claude/CLAUDE.md, .planning/codebase/, STATE.md, the planning history (with .planning/notes/) and the upstream records in docs/upstream/ are untouched, and the SUMMARY lists every citation of a moved rule left there with the owner that handles it"
    - "spotlessCheck, checkAdrs (empty report), :architecture-rules:architectureTest, :code-rules:architectureTest and the full scripts/lint.sh pass on the committed tree"
  artifacts:
    - path: ".github/SECURITY.md"
      provides: "The upstream-defect paragraph cites ADR-0030 for publication after the author's approval and keeps ADR-0013 for records and markers"
      contains: "0030-upstream-publication-after-reviews-and-approval.md"
    - path: "renovate.json5"
      provides: "The description of the CodeRabbit CLI custom manager cites ADR-0030"
      contains: "opt-in upstream mise environment, ADR-0030"
    - path: "mise.upstream.toml"
      provides: "The header comment cites ADR-0030"
      contains: "repositories (ADR-0030)"
    - path: "docs/adr/0027-axon-held-at-5-4-1-until-5-4-3.md"
      provides: "The Confirmation bullet links ADR-0031 for the dependency-update advisory"
      contains: "[ADR-0031](0031-dependency-update-advisory-for-upstream-workarounds.md)"
    - path: "docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md"
      provides: "The Decision Driver on clarity cites ADR-0044"
      contains: "a text is clear (ADR-0044)"
    - path: ".planning/quick/261216-nel-repoint-the-remaining-citations-of-adr-0013-for-rules-that-b/261216-nel-SUMMARY.md"
      provides: "Every repointed citation, every citation left for another owner, every citation that stays with ADR-0013, the ADR-0029 review, the notes for the orchestrator and the Verification list"
      contains: "## Citations left for another owner"
  key_links:
    - from: ".github/SECURITY.md"
      to: "docs/adr/0030-upstream-publication-after-reviews-and-approval.md"
      via: "the absolute GitHub link after \"published upstream after the author's approval\""
    - from: "docs/adr/0027-axon-held-at-5-4-1-until-5-4-3.md"
      to: "docs/adr/0031-dependency-update-advisory-for-upstream-workarounds.md"
      via: "the Markdown link of the Confirmation bullet on the dependency-update advisory"
    - from: "renovate.json5"
      to: "docs/adr/0030-upstream-publication-after-reviews-and-approval.md"
      via: "the plain-text ID in the description of the CodeRabbit CLI custom manager"
---

<objective>
Repoint the remaining citations of ADR-0013 for rules that quick task 261216-ano (batch 1 of the ADR-0029 series) moved
out of it: the publication of upstream texts and patches now lives in ADR-0030, the dependency-update advisory in
ADR-0031. The two rules of 2026-12-12 on review findings and on who confirms clarity moved into ADR-0030 too, and
sibling item 261216-ned moves them on into the new ADR-0044, so a citation of those two rules names ADR-0044.

Scope: the three places the task names (`.github/SECURITY.md:84`, `renovate.json5:114`, `mise.upstream.toml:2`) plus
every other such citation that `git grep` finds outside the files of the sibling items, the generated
`.claude/CLAUDE.md` sections, `.planning/codebase/`, the planning history and STATE.md. The planning-time grep found
eight more: ADR-0004, ADR-0027, ADR-0029, ADR-0043 and four pending todos. Each place changes only its citation (ID,
link target, link text, and the amendment or section locator that pointed into ADR-0013), never the rule text around
it.

Purpose: a reader who follows a citation lands on the record that owns the rule today (ADR-0029 rule 2).

Output: two commits over eleven files, and the SUMMARY with the citation inventory, the ADR-0029 review and the
Verification list. The item has no todo, so it closes none and deletes no file.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@.claude/skills/verify-touched-modules/SKILL.md
@.claude/skills/writing-for-readers/SKILL.md
@.planning/quick/261216-ano-make-adr-0013-follow-adr-0029-todo-planning-todos-pending-20/261216-ano-SUMMARY.md

Facts gathered at planning time (HEAD 650839f6, 2026-12-16; line numbers are those of that commit; measure each line
with `grep -n` before its Edit).

- Owners. `docs/adr/0013-upstream-records-and-workaround-markers.md` keeps records, two-way markers, the lifecycle with
  the section Prior reports, and `checkUpstreamRecords`; its sections Publication (UPS-03) and The dependency-update
  advisory are one-line pointers. `docs/adr/0030-upstream-publication-after-reviews-and-approval.md` owns the approval
  gate, search first, the texts for maintainers, the reviews (the Codex second opinion with the author's approval of
  2026-12-10 that drafts go to OpenAI, lines 147-154; the CodeRabbit CLI and its pin in `mise.upstream.toml`, lines
  165-170), the pull request steps and the contract of a fix. `docs/adr/0031-dependency-update-advisory-for-upstream-workarounds.md`
  owns the advisory. The bullets "Findings judged by their meaning" (ADR-0030:183) and "Clarity confirmed by the author
  alone" (ADR-0030:194) move to ADR-0044 in sibling item 261216-ned.
- ADR-0044 is reserved for 261216-ned and does not exist in this worktree. Cite it by plain-text ID only, never as a
  Markdown link (batch rule). Items merge in catalog order, ned first and this item last, so the citation is correct
  once the batch lands; no file of this item needs ADR-0044 to exist, so `depends_on` stays empty.
- Governed paths (`governance/governed-paths.txt`): `.github/SECURITY.md` (through `.github/**`) and `renovate.json5`.
  `mise.upstream.toml` is not governed: the list keeps mise environment files outside the boundary on purpose. Edit all
  eleven files with the Edit tool only, never with `sed -i`, `perl -i` or a shell write. No file is under `.claude/`.
  If a permission prompt for a governed path is declined, stop and report; do not work around it.
- Exact places at HEAD:
  - `.github/SECURITY.md` lines 83-86: "Defects in upstream projects that are not vulnerabilities follow" /
    "[ADR-0013](https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/adr/0013-upstream-records-and-workaround-markers.md):"
    (123 columns, one unbreakable link) / "an upstream record under `docs/upstream/` with markers at the workaround,
    published upstream after the author's" (111 columns) / "approval. An upstream security defect gets a public record
    here only after the upstream project has disclosed it." The ADR-0013 link stays: records and markers are its rule.
    The file links ADRs with absolute GitHub URLs, because it is also shown in the Security tab.
  - `renovate.json5:114`: `description: "CodeRabbit CLI version in mise.upstream.toml (opt-in upstream mise environment, ADR-0013)",`
  - `mise.upstream.toml:2`: "# repositories (ADR-0013, Publication). mise reads this file only with `MISE_ENV=upstream`,
    so CI and"
  - ADR-0004:450 (subsection Decision: Codex is the default cross-AI reviewer, bullet What goes to OpenAI): "This ADR
    and ADR-0013 record the approval".
  - ADR-0027:95-96 (Confirmation): "- The dependency-update advisory of
    [ADR-0013](0013-upstream-records-and-workaround-markers.md) lists UP-0021 with its" / "  removal criteria on every
    change of the `axon` key, so the pull request that lifts the pin shows them." (line 95 is 118 columns; the new link
    is 12 characters longer).
  - ADR-0029:36-37 (Decision Drivers): "- Models give findings only, never a verdict on clarity; the author alone confirms
    that a text is clear" (103 columns) / "  ([ADR-0013](0013-upstream-records-and-workaround-markers.md), second amendment of
    2026-12-12)."
  - ADR-0043:62 (The admitted skills): "patch that goes upstream, on top of ADR-0013. `orchestrate-gsd` holds".
  - `.planning/todos/pending/2026-11-28-find-a-minimal-reproduction-for-up-0015.md:27`: "publish the draft per ADR-0013
    (author approval, AI-assistance disclosure, self-contained text)."
  - `.planning/todos/pending/2026-11-30-check-spike-wrap-up-output-path-when-adopting-the-skills-plugin.md:29`: "propose
    a configurable output location upstream (ADR-0013" with "process: search first, ..." on line 30.
  - `.planning/todos/pending/2026-12-09-adopt-the-feature-sliced-design-skill-and-frontend-skills.md:30`: "through the
    ADR-0013 upstream steps (search for".
  - `.planning/todos/pending/2026-12-11-analyse-the-full-contract-of-annotationbasedtagresolver-and.md:43`: "Search
    existing issues and forum threads first (ADR-0013), then draft".
  None of the four todos lists ADR-0013 in `files:`, so their front matter stays.
- Citations that stay with ADR-0013, because they cite what it still owns or are no citation of a rule:
  `.github/SECURITY.md:84` (records and markers), `UpstreamRecordCheck.kt:32` (Prior reports past `open`), the title of
  ADR-0013, ADR-0025:40 (an upstream record is needed), ADR-0026:86 and :174 (markers), ADR-0029:19 (the events of
  2026-12-14) and :117 (an example of a plain-text citation), ADR-0031 lines 6, 15, 38 and 90 (its origin and the record
  format), `scripts/lint.sh:620` (an example).
- Out of scope, recorded in the SUMMARY with the owner that handles each:
  - sibling files: `.claude/skills/writing-for-readers/SKILL.md` and ADR-0030 (261216-ned); `docs/tooling.md` and the
    todo `2026-12-14-make-docs-tooling-md-follow-adr-0029.md` (261216-nee); `.claude/skills/upstream-contribution/SKILL.md`
    and its todo (261216-nef); `docs/templates/upstream-issue.md`, `docs/templates/upstream-record.md` and their two
    todos (261216-neh); the hand-written `.claude/CLAUDE.md` (261216-nei); also `.claude/skills/reconcile-knowledge`
    (261216-neg), `config/vale/README.md` (261216-nej), `.planning/PROJECT.md` and `docs/event-model/create-course.md`
    (261216-nek), which hold no ADR-0013 citation at HEAD;
  - the generated `.claude/CLAUDE.md`: line 443 is the description of the upstream-contribution skill (source owned by
    261216-nef), line 299 cites ADR-0013 for markers (source `.planning/codebase/ARCHITECTURE.md:88`);
  - `.planning/codebase/` (four hits, all markers and records), STATE.md (lines 134, 229, 246, 253, 254, 337, 361 and
    436);
  - the planning history, which ADR-0029 lists as records: `.planning/quick`, `.planning/quick-batches`,
    `.planning/phases`, `.planning/todos/completed`, `.planning/debug`, `.planning/spikes`, `.planning/notes` and
    `.planning/RETROSPECTIVE.md`. The one hit in `.planning/notes/explain-from-simple-to-complex.md:84` sits in its
    dated section "Update of 2026-12-12" and stays;
  - the upstream records in `docs/upstream/` (68 hits at HEAD): dated log entries of what was done under ADR-0013 at the
    time; links out of a record are reason citations (ADR-0029 rule 4), as the 261216-ano SUMMARY records.
- Conventions of the repointing tasks 261216-gi1 and 261216-l5e: a citation-only edit of an ADR gets no `date` change
  and no update note; a link stays a link and plain text stays plain text, except that ADR-0044 is cited as plain text
  (batch rule above).
- Formatting: Prettier keeps Markdown line breaks (`proseWrap: preserve`), so rewrap a changed Markdown paragraph by
  hand to at most 120 columns, moving line breaks only. A line that is one unbreakable link may exceed 120 columns, as
  `.github/SECURITY.md:84` already does. Never run Prettier with `--write` on `.planning/` or `.claude/`;
  `spotlessApply` leaves `.planning/` alone.
- The gates find the starting commit as the newest commit whose message has no line starting with `docs(261216-nel)` or
  `fix(261216-nel)`, so every commit of this plan uses one of those two prefixes. The planned-text guard compares, per
  file, the starting text with the planned old-to-new pairs applied against the new text, both with whitespace
  collapsed, so a rewrap passes and any other word change fails. A planning dry run on a scratch clone of 650839f6, in
  zsh and in bash, showed: each guard fails at HEAD and passes after the planned edits, a rewrap of the ADR-0027 bullet
  passes, one other changed word fails, an unwrapped ADR-0027 bullet fails the width check, an added ADR-0013 citation
  in an unplanned file fails the inventory, and a stray file fails the scope check.
</context>

<planner_contributions>
- API Coverage Decision Checkpoint (`workflow.api_coverage_gate: true`): `api-coverage.cjs --json` over the task
  description returned `detected: false` (exit 1). The task integrates no external API, so no coverage matrix is
  written.
- Schema Push Detection: no schema file is in scope (Markdown, one JSON5 string, one TOML comment), so no push task.
- Security (`workflow.security_enforcement: true`, ASVS level 1, block on high): the `<threat_model>` block below; no
  threat is rated high.
- Reversibility: every edit is a reversible citation change; no decision changes, so no checkpoint.
- Qodana: the unit changes no Kotlin or Gradle file, so section 3 of `verify-touched-modules` requires no Qodana run.
</planner_contributions>

<tasks>

<task type="tracer">
  <name>Task 1: Cite ADR-0030 for the upstream publication in .github/SECURITY.md, renovate.json5 and mise.upstream.toml</name>
  <files>.github/SECURITY.md, renovate.json5, mise.upstream.toml</files>
  <read_first>
    - .github/SECURITY.md lines 66-87
    - renovate.json5 lines 106-118
    - mise.upstream.toml lines 1-9
    - docs/adr/0030-upstream-publication-after-reviews-and-approval.md lines 1-12 and 160-172
    - governance/governed-paths.txt (the entries `.github/**` and `renovate.json5`, and the mise environment files under
      "Outside the boundary")
  </read_first>
  <action>
One path goes the whole way first: two governed configuration files and one ungoverned TOML file, through Spotless
(Markdown, JSON5 and TOML), the Renovate validator and the prose lint, before the ADRs and todos follow in Task 2. Use
the Edit tool for every file. Write the new text exactly as given (line breaks are free where stated; the guard compares
words), and change no other word.

1. `.github/SECURITY.md` (governed). Keep the ADR-0013 link of line 84, which cites the records and markers. Give the
   clause "published upstream after the author's approval." the citation of ADR-0030, its owner, so lines 85-86 become
   four lines: "an upstream record under `docs/upstream/` with markers at the workaround, published upstream after the
   author's" (unchanged), "approval", then the link alone on its own line,
   "([ADR-0030](https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/adr/0030-upstream-publication-after-reviews-and-approval.md)).",
   then "An upstream security defect gets a public record here only after the upstream project has disclosed it." The
   link is absolute like the ADR-0013 link above it, because the policy is also shown in the Security tab; the link
   line is one unbreakable token of 133 columns.
2. `renovate.json5:114` (governed): in the description of the CodeRabbit CLI custom manager, "(opt-in upstream mise
   environment, ADR-0013)" becomes "(opt-in upstream mise environment, ADR-0030)". ADR-0030 owns the CLI and its pin.
3. `mise.upstream.toml:2` (not governed): "(ADR-0013, Publication)" becomes "(ADR-0030)". The section locator goes,
   because the whole of ADR-0030 is about publication. Leave the line breaks of the comment as they are.
4. Run `mise x -- ./gradlew spotlessApply --console=plain` only if `spotlessCheck` fails, then `git status --short`:
   exactly the three files of this task changed.
5. Run the gate below (per `verify-touched-modules`: root files outside every module, read by Spotless, the Renovate
   validator and the lint steps). Fix a failure at its cause, never with a suppression, an exclusion or a skipped step.
   Commit the three files:
   `docs(261216-nel): cite ADR-0030 for the upstream publication in SECURITY.md, renovate.json5 and mise.upstream.toml`.
  </action>
  <verify>
    <automated>export LC_ALL=C; nel_norm() { perl -0777 -pe 's/\s+/ /g; s/^ //; s/ $//'; }; nel_sub() { P=$1 perl -0777 -pe 'for my $l (split /\n/, $ENV{P}) { my ($o, $n) = split /\t/, $l, 2; $n = "" unless defined $n; s/\Q$o\E/$n/g or die "guard: planned old text not found: $o\n"; }'; }; nel_guard() { O=$(git show "$BASE:$1") || return 1; test "$(printf '%s\n' "$O" | nel_norm | nel_sub "$2")" = "$(nel_norm < "$1")" || { echo "guard: $1 differs from the starting commit beyond its planned citation"; return 1; }; }; nel_width() { D=$(git diff -U0 "$BASE" -- "$@") || return 1; printf '%s\n' "$D" | awk '/^[+]/ && !/^[+][+][+] / && length > 121 && index(substr($0, 2), " ") { print "line over 120 columns: " substr($0, 2); bad = 1 } END { exit bad }'; }; BASE=$(git log --format=%H -E --invert-grep --grep='^docs\(261216-nel\)' --grep='^fix\(261216-nel\)' -n 1) && test -n "$BASE" && nel_guard .github/SECURITY.md $'published upstream after the author\'s approval.\tpublished upstream after the author\'s approval ([ADR-0030](https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/adr/0030-upstream-publication-after-reviews-and-approval.md)).' && nel_guard renovate.json5 $'(opt-in upstream mise environment, ADR-0013)\t(opt-in upstream mise environment, ADR-0030)' && nel_guard mise.upstream.toml $'repositories (ADR-0013, Publication). mise reads\trepositories (ADR-0030). mise reads' && nel_width .github/SECURITY.md renovate.json5 mise.upstream.toml && mise x -- ./gradlew spotlessCheck --console=plain && mise x -- scripts/lint.sh editorconfig reuse typos vale latin-script link-cycles renovate</automated>
    <!-- planned-text guard over the three files, as the exit status [HEAD=1 EXPECT==0 @650839f6]; dry run on a scratch clone: fails at HEAD on .github/SECURITY.md, passes after the planned edits in zsh and in bash -->
    <!-- added lines over 120 columns that contain a space [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: "approval" joined with the link line by a space reports it]; the 133-column link line has no space and passes, like line 84 -->
  </verify>
  <done>SECURITY.md cites ADR-0030 for publication after the author's approval and keeps ADR-0013 for records and
  markers; renovate.json5 and mise.upstream.toml cite ADR-0030; the guard, the width check, `spotlessCheck` and the
  seven lint steps pass; one `docs(261216-nel)` commit holds the three files.</done>
</task>

<task type="auto">
  <name>Task 2: Cite ADR-0030, ADR-0031 and ADR-0044 in ADR-0004, ADR-0027, ADR-0029, ADR-0043 and four pending todos</name>
  <files>docs/adr/0004-gsd-configuration.md, docs/adr/0027-axon-held-at-5-4-1-until-5-4-3.md, docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md, docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md, .planning/todos/pending/2026-11-28-find-a-minimal-reproduction-for-up-0015.md, .planning/todos/pending/2026-11-30-check-spike-wrap-up-output-path-when-adopting-the-skills-plugin.md, .planning/todos/pending/2026-12-09-adopt-the-feature-sliced-design-skill-and-frontend-skills.md, .planning/todos/pending/2026-12-11-analyse-the-full-contract-of-annotationbasedtagresolver-and.md</files>
  <read_first>
    - docs/adr/0004-gsd-configuration.md lines 445-452
    - docs/adr/0027-axon-held-at-5-4-1-until-5-4-3.md lines 89-97
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md lines 31-39
    - docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md lines 60-66
    - docs/adr/0031-dependency-update-advisory-for-upstream-workarounds.md lines 1-12 and 36-50
    - docs/adr/0030-upstream-publication-after-reviews-and-approval.md lines 143-154 and 183-206
    - the four pending todos named in files, each in full
  </read_first>
  <action>
Change only the citation in each place. Use the Edit tool for every file. These are citation-only edits of ADRs, so no
`date` changes and no update note is added (conventions of 261216-gi1 and 261216-l5e).

1. ADR-0004:450: "This ADR and ADR-0013 record the approval" becomes "This ADR and ADR-0030 record the approval".
   ADR-0030 records, in its bullet Codex second opinion, the author's approval of 2026-12-10 that drafts and patches go
   to OpenAI through the Codex CLI.
2. ADR-0027, Confirmation bullet on the dependency-update advisory: the link
   [ADR-0013](0013-upstream-records-and-workaround-markers.md) becomes
   [ADR-0031](0031-dependency-update-advisory-for-upstream-workarounds.md). Rewrap the bullet to at most 120 columns
   with a two-space continuation indent, moving line breaks only; for example, end the first line after "lists" and
   the second after "the pin".
3. ADR-0029, the Decision Driver on clarity: "([ADR-0013](0013-upstream-records-and-workaround-markers.md), second
   amendment of 2026-12-12)" becomes "(ADR-0044)", plain text per the batch rule, because ADR-0044 owns "Clarity
   confirmed by the author alone" once 261216-ned lands. The amendment locator goes with the old link: ADR-0044 has no
   amendments. Join the bullet into one line, which is then 115 columns: "- Models give findings only, never a verdict
   on clarity; the author alone confirms that a text is clear (ADR-0044)."
4. ADR-0043:62: "on top of ADR-0013." becomes "on top of ADR-0030." (the skill holds the working details of the
   publication process that ADR-0030 owns).
5. The four pending todos, each an instruction for future work that follows the publication process (ADR-0030 owns
   search first, the reviews, the approval and the disclosure):
   a. `2026-11-28-find-a-minimal-reproduction-for-up-0015.md`: "per ADR-0013 (author approval" becomes "per ADR-0030
      (author approval";
   b. `2026-11-30-check-spike-wrap-up-output-path-when-adopting-the-skills-plugin.md`: "upstream (ADR-0013" becomes
      "upstream (ADR-0030" (the next line "process: search first, ..." stays);
   c. `2026-12-09-adopt-the-feature-sliced-design-skill-and-frontend-skills.md`: "through the ADR-0013 upstream steps"
      becomes "through the ADR-0030 upstream steps";
   d. `2026-12-11-analyse-the-full-contract-of-annotationbasedtagresolver-and.md`: "forum threads first (ADR-0013)"
      becomes "forum threads first (ADR-0030)".
   Their front matter, `files:` included, stays; none lists ADR-0013.
6. `git status --short`: exactly the eight files of this task changed. Run the gate below (per
   `verify-touched-modules`: ADRs, which `checkAdrs` and both architecture suites read; the todos sit in `.planning/`,
   which no module reads). Fix a failure at its cause. Commit the eight files:
   `docs(261216-nel): cite ADR-0030, ADR-0031 and ADR-0044 in four ADRs and four pending todos`.
  </action>
  <verify>
    <automated>export LC_ALL=C; nel_norm() { perl -0777 -pe 's/\s+/ /g; s/^ //; s/ $//'; }; nel_sub() { P=$1 perl -0777 -pe 'for my $l (split /\n/, $ENV{P}) { my ($o, $n) = split /\t/, $l, 2; $n = "" unless defined $n; s/\Q$o\E/$n/g or die "guard: planned old text not found: $o\n"; }'; }; nel_guard() { O=$(git show "$BASE:$1") || return 1; test "$(printf '%s\n' "$O" | nel_norm | nel_sub "$2")" = "$(nel_norm < "$1")" || { echo "guard: $1 differs from the starting commit beyond its planned citation"; return 1; }; }; nel_width() { D=$(git diff -U0 "$BASE" -- "$@") || return 1; printf '%s\n' "$D" | awk '/^[+]/ && !/^[+][+][+] / && length > 121 && index(substr($0, 2), " ") { print "line over 120 columns: " substr($0, 2); bad = 1 } END { exit bad }'; }; BASE=$(git log --format=%H -E --invert-grep --grep='^docs\(261216-nel\)' --grep='^fix\(261216-nel\)' -n 1) && test -n "$BASE" && nel_guard docs/adr/0004-gsd-configuration.md $'This ADR and ADR-0013 record the approval\tThis ADR and ADR-0030 record the approval' && nel_guard docs/adr/0027-axon-held-at-5-4-1-until-5-4-3.md $'The dependency-update advisory of [ADR-0013](0013-upstream-records-and-workaround-markers.md) lists\tThe dependency-update advisory of [ADR-0031](0031-dependency-update-advisory-for-upstream-workarounds.md) lists' && nel_guard docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md $'confirms that a text is clear ([ADR-0013](0013-upstream-records-and-workaround-markers.md), second amendment of 2026-12-12).\tconfirms that a text is clear (ADR-0044).' && nel_guard docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md $'patch that goes upstream, on top of ADR-0013.\tpatch that goes upstream, on top of ADR-0030.' && nel_guard .planning/todos/pending/2026-11-28-find-a-minimal-reproduction-for-up-0015.md $'publish the draft per ADR-0013 (author approval\tpublish the draft per ADR-0030 (author approval' && nel_guard .planning/todos/pending/2026-11-30-check-spike-wrap-up-output-path-when-adopting-the-skills-plugin.md $'output location upstream (ADR-0013 process:\toutput location upstream (ADR-0030 process:' && nel_guard .planning/todos/pending/2026-12-09-adopt-the-feature-sliced-design-skill-and-frontend-skills.md $'through the ADR-0013 upstream steps\tthrough the ADR-0030 upstream steps' && nel_guard .planning/todos/pending/2026-12-11-analyse-the-full-contract-of-annotationbasedtagresolver-and.md $'forum threads first (ADR-0013), then\tforum threads first (ADR-0030), then' && nel_width docs/adr/0004-gsd-configuration.md docs/adr/0027-axon-held-at-5-4-1-until-5-4-3.md docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md .planning/todos/pending/2026-11-28-find-a-minimal-reproduction-for-up-0015.md .planning/todos/pending/2026-11-30-check-spike-wrap-up-output-path-when-adopting-the-skills-plugin.md .planning/todos/pending/2026-12-09-adopt-the-feature-sliced-design-skill-and-frontend-skills.md .planning/todos/pending/2026-12-11-analyse-the-full-contract-of-annotationbasedtagresolver-and.md && mise x -- ./gradlew spotlessCheck checkAdrs :architecture-rules:architectureTest :code-rules:architectureTest --console=plain && test ! -s build/reports/governance/adrs.txt && mise x -- scripts/lint.sh editorconfig typos vale latin-script link-cycles</automated>
    <!-- planned-text guard over the eight files, as the exit status [HEAD=1 EXPECT==0 @650839f6]; dry run on a scratch clone: fails at HEAD (ADR-0029 restored alone fails it), passes after the planned edits and after a different rewrap of the ADR-0027 bullet, fails after one other changed word in ADR-0027 -->
    <!-- added lines over 120 columns that contain a space [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: the ADR-0027 bullet left with "lists UP-0021 with its" on its first line reports it, dry run] -->
    <!-- checkAdrs report size in bytes [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: an ADR front matter without date fills the report]; main is green at 650839f6, as 9e75a1cf was for 261216-l5e -->
  </verify>
  <done>ADR-0004 and ADR-0043 cite ADR-0030, ADR-0027 links ADR-0031, ADR-0029 cites ADR-0044 as plain text, and the
  four todos cite ADR-0030, each edit only a citation and no ADR date changed; the guard, the width check,
  `spotlessCheck`, `checkAdrs` (empty report), both architecture suites and the five lint steps pass; one
  `docs(261216-nel)` commit holds the eight files.</done>
</task>

<task type="auto">
  <name>Task 3: Prove no in-scope citation of a moved rule is left, run every gate and write the SUMMARY with the citation inventory</name>
  <files>.planning/quick/261216-nel-repoint-the-remaining-citations-of-adr-0013-for-rules-that-b/261216-nel-SUMMARY.md</files>
  <read_first>
    - .planning/quick/261216-ano-make-adr-0013-follow-adr-0029-todo-planning-todos-pending-20/261216-ano-SUMMARY.md, section Citations of moved rules
    - .planning/quick/261216-l5e-repoint-the-citations-made-stale-by-the-/261216-l5e-SUMMARY.md, sections Citations repointed and Citations checked and left (the model of the inventory)
  </read_first>
  <action>
1. Re-check the tree: run
   `git grep -n -F -e ADR-0013 -e 0013-upstream-records -- . ':!.planning/quick' ':!.planning/quick-batches' ':!.planning/phases' ':!.planning/todos/completed' ':!.planning/debug' ':!.planning/spikes' ':!.planning/notes' ':!.planning/codebase' ':!.planning/RETROSPECTIVE.md' ':!.planning/STATE.md' ':!docs/upstream' ':!.claude/CLAUDE.md'`
   and also `git grep -n -i -e 'Publication (UPS-03)' -e 'dependency-update advisory'` over the same scope. Classify
   every hit against the planning facts: repointed by this plan, stays with ADR-0013 with its reason, or in a sibling
   file. If a hit names ADR-0013 for a moved rule and is in none of these groups, stop and report it as blocked with
   the file, the line and the owner, because the inventory gate below is calibrated to the planned set.
2. Run the gate below on the committed tree. It re-runs the guards of Tasks 1 and 2 over all eleven files and the width
   check, compares the files in scope that still cite ADR-0013 with the planned list of eight, checks that no file
   outside `files_modified` changed or appeared and that this plan made at least two commits, then runs the
   `verify-touched-modules` set for this change: `spotlessCheck`, `checkAdrs` with an empty report, both architecture
   suites and the full `scripts/lint.sh` with every step. Give each long command a tool timeout that covers it and send
   its output to a log in a directory of your own (section 4 of the skill). No Kotlin or Gradle file changed, so no
   Qodana run is due. A failure is fixed at its cause in a new `fix(261216-nel)` commit, never with a suppression, a
   baseline or a skipped step, and the gate runs again. A lint step that reports skipped or partial for lack of Docker
   or a token is recorded as such in the Verification list.
3. Write the SUMMARY (follow `writing-for-readers`: plain sentences, from what the reader knows to what is new) with
   `status: complete` in its front matter and these sections:
   - `## Citations repointed`: a table with the file and line, the old citation, the new citation, and the owner with
     the rule it cites, one row per place of Tasks 1 and 2 (eleven rows).
   - `## Citations left for another owner`: every citation of a moved rule outside this item's scope, grouped by the
     owner that handles it, with file and lines: 261216-ned (`.claude/skills/writing-for-readers/SKILL.md`), 261216-nee
     (`docs/tooling.md` and its todo), 261216-nef (`.claude/skills/upstream-contribution/SKILL.md`, its todo, and the
     generated `.claude/CLAUDE.md:443`, whose source is that skill's description), 261216-neh (the two templates and
     their todos); STATE.md lines 134, 229, 246, 253, 254, 337, 361 and 436 (not edited, no todo, for the
     orchestrator); `.planning/notes/explain-from-simple-to-complex.md:84` (planning history, a dated update); the
     upstream records in `docs/upstream/` and the planning history as hit counts per directory, with the reason that
     links out of a record are reason citations (ADR-0029 rule 4).
   - `## Citations checked and left`: every hit that correctly stays with ADR-0013, with its reason (the list in the
     planning facts), and the four `.planning/codebase/` hits and `.claude/CLAUDE.md:299`, which cite markers and
     records.
   - `## ADR-0029 review`: the three questions of ADR-0029 applied to the change in each of the eleven files. Question 3
     for every changed citation: does it point to the owner of the rule that the file uses? Questions 1 and 2 as
     findings only, for anything noticed at the edit sites, for example whether a clause next to a citation restates
     the owner's rule. A "no" is a finding with a proposal; this item edits nothing beyond the planned citations.
   - `## Notes for the orchestrator`: the governed `.github/SECURITY.md` and `renovate.json5` changed in one citation
     each, so the merge hook asks the author once and the pull request needs the `governance-approved` label;
     `mise.upstream.toml` is not governed; ADR-0029 now cites ADR-0044, which only 261216-ned creates, so that line must
     not land without ned (if ned does not merge, change the citation to ADR-0030 before the merge); the item has no
     todo, so it closes none; STATE.md is unchanged.
   - `## Verification` in the form of section 7 of `verify-touched-modules`: each command verbatim, its result and the
     commit it ran on.
   Do not commit the SUMMARY: the orchestrator commits it with the PLAN and STATE.md.
  </action>
  <verify>
    <automated>export LC_ALL=C; nel_norm() { perl -0777 -pe 's/\s+/ /g; s/^ //; s/ $//'; }; nel_sub() { P=$1 perl -0777 -pe 'for my $l (split /\n/, $ENV{P}) { my ($o, $n) = split /\t/, $l, 2; $n = "" unless defined $n; s/\Q$o\E/$n/g or die "guard: planned old text not found: $o\n"; }'; }; nel_guard() { O=$(git show "$BASE:$1") || return 1; test "$(printf '%s\n' "$O" | nel_norm | nel_sub "$2")" = "$(nel_norm < "$1")" || { echo "guard: $1 differs from the starting commit beyond its planned citation"; return 1; }; }; nel_width() { D=$(git diff -U0 "$BASE" -- "$@") || return 1; printf '%s\n' "$D" | awk '/^[+]/ && !/^[+][+][+] / && length > 121 && index(substr($0, 2), " ") { print "line over 120 columns: " substr($0, 2); bad = 1 } END { exit bad }'; }; BASE=$(git log --format=%H -E --invert-grep --grep='^docs\(261216-nel\)' --grep='^fix\(261216-nel\)' -n 1) && test -n "$BASE" && nel_guard .github/SECURITY.md $'published upstream after the author\'s approval.\tpublished upstream after the author\'s approval ([ADR-0030](https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/adr/0030-upstream-publication-after-reviews-and-approval.md)).' && nel_guard renovate.json5 $'(opt-in upstream mise environment, ADR-0013)\t(opt-in upstream mise environment, ADR-0030)' && nel_guard mise.upstream.toml $'repositories (ADR-0013, Publication). mise reads\trepositories (ADR-0030). mise reads' && nel_guard docs/adr/0004-gsd-configuration.md $'This ADR and ADR-0013 record the approval\tThis ADR and ADR-0030 record the approval' && nel_guard docs/adr/0027-axon-held-at-5-4-1-until-5-4-3.md $'The dependency-update advisory of [ADR-0013](0013-upstream-records-and-workaround-markers.md) lists\tThe dependency-update advisory of [ADR-0031](0031-dependency-update-advisory-for-upstream-workarounds.md) lists' && nel_guard docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md $'confirms that a text is clear ([ADR-0013](0013-upstream-records-and-workaround-markers.md), second amendment of 2026-12-12).\tconfirms that a text is clear (ADR-0044).' && nel_guard docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md $'patch that goes upstream, on top of ADR-0013.\tpatch that goes upstream, on top of ADR-0030.' && nel_guard .planning/todos/pending/2026-11-28-find-a-minimal-reproduction-for-up-0015.md $'publish the draft per ADR-0013 (author approval\tpublish the draft per ADR-0030 (author approval' && nel_guard .planning/todos/pending/2026-11-30-check-spike-wrap-up-output-path-when-adopting-the-skills-plugin.md $'output location upstream (ADR-0013 process:\toutput location upstream (ADR-0030 process:' && nel_guard .planning/todos/pending/2026-12-09-adopt-the-feature-sliced-design-skill-and-frontend-skills.md $'through the ADR-0013 upstream steps\tthrough the ADR-0030 upstream steps' && nel_guard .planning/todos/pending/2026-12-11-analyse-the-full-contract-of-annotationbasedtagresolver-and.md $'forum threads first (ADR-0013), then\tforum threads first (ADR-0030), then' && nel_width .github/SECURITY.md renovate.json5 mise.upstream.toml docs/adr/0004-gsd-configuration.md docs/adr/0027-axon-held-at-5-4-1-until-5-4-3.md docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md .planning/todos/pending/2026-11-28-find-a-minimal-reproduction-for-up-0015.md .planning/todos/pending/2026-11-30-check-spike-wrap-up-output-path-when-adopting-the-skills-plugin.md .planning/todos/pending/2026-12-09-adopt-the-feature-sliced-design-skill-and-frontend-skills.md .planning/todos/pending/2026-12-11-analyse-the-full-contract-of-annotationbasedtagresolver-and.md && G=$(git grep -c -F -e 'ADR-0013' -e '0013-upstream-records' -- . ':!.planning/quick' ':!.planning/quick-batches' ':!.planning/phases' ':!.planning/todos/completed' ':!.planning/debug' ':!.planning/spikes' ':!.planning/notes' ':!.planning/codebase' ':!.planning/RETROSPECTIVE.md' ':!.planning/STATE.md' ':!docs/upstream' ':!.claude/CLAUDE.md' ':!.claude/skills/upstream-contribution' ':!.claude/skills/writing-for-readers' ':!.claude/skills/reconcile-knowledge' ':!docs/tooling.md' ':!docs/templates/upstream-issue.md' ':!docs/templates/upstream-record.md' ':!docs/adr/0030-upstream-publication-after-reviews-and-approval.md' ':!docs/adr/0044-*' ':!config/vale/README.md' ':!.planning/PROJECT.md' ':!docs/event-model/create-course.md' ':!.planning/todos/pending/2026-12-14-make-docs-tooling-md-follow-adr-0029.md' ':!.planning/todos/pending/2026-12-14-make-the-upstream-contribution-skill-follow-adr-0029.md' ':!.planning/todos/pending/2026-12-14-make-the-upstream-issue-template-follow-adr-0029.md' ':!.planning/todos/pending/2026-12-14-make-the-upstream-record-template-follow-adr-0029.md') && L=$(printf '%s\n' "$G" | tr '\n' ' ') && { test "$L" = '.github/SECURITY.md:1 build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/UpstreamRecordCheck.kt:1 docs/adr/0013-upstream-records-and-workaround-markers.md:1 docs/adr/0025-uuidv7-identifiers-from-one-generator.md:1 docs/adr/0026-one-narrow-decision-model-per-slice.md:2 docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md:2 docs/adr/0031-dependency-update-advisory-for-upstream-workarounds.md:4 scripts/lint.sh:1 ' || { echo "inventory: ADR-0013 still cited outside the planned set: $L"; false; }; } && W=$(mktemp -d) && printf '%s\n' .github/SECURITY.md renovate.json5 mise.upstream.toml docs/adr/0004-gsd-configuration.md docs/adr/0027-axon-held-at-5-4-1-until-5-4-3.md docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md .planning/todos/pending/2026-11-28-find-a-minimal-reproduction-for-up-0015.md .planning/todos/pending/2026-11-30-check-spike-wrap-up-output-path-when-adopting-the-skills-plugin.md .planning/todos/pending/2026-12-09-adopt-the-feature-sliced-design-skill-and-frontend-skills.md .planning/todos/pending/2026-12-11-analyse-the-full-contract-of-annotationbasedtagresolver-and.md .planning/quick/261216-nel-repoint-the-remaining-citations-of-adr-0013-for-rules-that-b/261216-nel-SUMMARY.md > "$W/ok" && CH=$(git diff --name-only "$BASE") && UT=$(git ls-files --others --exclude-standard) && printf '%s\n%s\n' "$CH" "$UT" | awk 'NR == FNR { ok[$0] = 1; next } $0 != "" && !($0 in ok) { print "changed outside the plan: " $0; bad = 1 } END { exit bad }' "$W/ok" - && LG=$(git log --format=%H -E --grep='^docs\(261216-nel\)' --grep='^fix\(261216-nel\)' "$BASE"..HEAD) && { test "$(printf '%s\n' "$LG" | sed '/^$/d' | wc -l | tr -d ' ')" -ge 2 || { echo 'gate: fewer than 2 commits of this plan'; false; }; } && mise x -- ./gradlew spotlessCheck checkAdrs :architecture-rules:architectureTest :code-rules:architectureTest --console=plain && test ! -s build/reports/governance/adrs.txt && mise x -- scripts/lint.sh</automated>
    <!-- planned-text guards over all eleven files, as the exit status [HEAD=1 EXPECT==0 @650839f6]; dry run on a scratch clone with two commits: passes in zsh and in bash; an extra ADR-0013 line appended to a planned todo fails its guard -->
    <!-- number of files in scope that still cite ADR-0013 [HEAD=17 EXPECT==8 @650839f6 GUARD MUTATION: an added ADR-0013 citation in README.md fails the inventory, dry run]; the gate compares the exact list of files and counts -->
    <!-- files changed or untracked outside files_modified [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: a stray untracked file turns the gate red, dry run] -->
    <!-- commits of this plan since the starting commit [HEAD=0 EXPECT>=2 @650839f6]; a dry run with one commit fails it -->
    After writing the SUMMARY, check it: each of the six section headings of step 3 occurs exactly once
    (`grep -c -x -F` per heading, EXPECT==1), its front matter holds `status: complete`, and each of the eleven edited
    files appears in its Citations repointed table.
  </verify>
  <done>The re-check found no unplanned citation of a moved rule; the guards of all eleven files, the width check, the
  inventory (the planned eight files and counts), the scope check and the commit count pass; `spotlessCheck`,
  `checkAdrs` (empty report), both architecture suites and the full `scripts/lint.sh` pass on the committed tree; the
  SUMMARY holds every section of step 3 with `status: complete` and is left uncommitted.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| citation to owner | A reader or a later task follows a citation to the record that owns a rule; a wrong target sends them to a rule that no longer lives there |
| executor worktree to governed paths | `.github/SECURITY.md` and `renovate.json5` are governed (ADR-0015); their edits reach the main checkout only through the merge hook, which asks the author |
| repository text to vulnerability reporters | `.github/SECURITY.md` tells reporters where vulnerability reports go; an edit to it must not move that channel |
| executor worktree to excluded paths | The task may not edit sibling files, the generated `.claude/CLAUDE.md`, the codebase map, STATE.md, the planning history or the upstream records |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261216-nel-01 | Tampering | rule text around the citations | medium | mitigate | The planned-text guard compares, per file, the starting text with the planned pairs applied against the new text after whitespace normalisation, so any word changed beyond the planned citations fails Tasks 1-3 |
| T-261216-nel-02 | Tampering | governed `.github/SECURITY.md` and `renovate.json5` | medium | mitigate | One citation each, with the Edit tool only; the guard limits each to its citation; `renovate-config-validator --strict` runs through the `renovate` lint step; the merge hook asks the author before the change reaches the main checkout, and the pull request needs `governance-approved` (SUMMARY note) |
| T-261216-nel-03 | Spoofing | the reporting channel in `.github/SECURITY.md` | low | mitigate | The edit adds only an absolute link to ADR-0030 on `main` after the publication clause; the guard proves that the private-reporting lines and every other sentence are unchanged |
| T-261216-nel-04 | Repudiation | stale citations left behind | low | mitigate | Task 3 re-runs the planning greps and stops on an unplanned hit; the inventory gate requires exactly the planned eight files and counts; the SUMMARY lists every citation left for another owner and every one that stays with ADR-0013 |
| T-261216-nel-05 | Elevation of privilege | excluded paths and sibling files | low | mitigate | `files_modified` names only the planned files; Task 3's scope check fails on any changed or untracked file outside them |
| T-261216-nel-06 | Information disclosure | SUMMARY | low | accept | It holds file paths, ADR IDs and gate results only; gitleaks runs in the pre-commit hook and in `scripts/lint.sh` |
| T-261216-nel-SC | Tampering | package installs | low | accept | No package is installed: Spotless, the Gradle tasks and the lint tools use the versions pinned in the catalog and `mise.toml` |
</threat_model>

<verification>
- Task gates: each task's automated verify passes on its commit; Task 3's on the final commit.
- Content: every in-scope citation of the publication process names ADR-0030, the advisory citation in ADR-0027 names
  ADR-0031, the clarity citation in ADR-0029 names ADR-0044; SECURITY.md keeps ADR-0013 for records and markers; the
  guards show that nothing else changed.
- Gates on the committed tree, per `verify-touched-modules`:
  `mise x -- ./gradlew spotlessCheck checkAdrs :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`
  ends `BUILD SUCCESSFUL` with an empty `build/reports/governance/adrs.txt`, and `mise x -- scripts/lint.sh` passes
  every step. No Kotlin or Gradle file changes, so no Qodana run is due.
- Scope: only the files of `files_modified` change; sibling files, the generated `.claude/CLAUDE.md`,
  `.planning/codebase/`, STATE.md, the planning history and `docs/upstream/` are untouched.
</verification>

<success_criteria>
- A reader who follows any in-scope citation of the upstream publication process, of the dependency-update advisory or
  of the rule that the author alone confirms clarity lands on ADR-0030, ADR-0031 or ADR-0044.
- No other text changed, and every gate passes on the committed tree.
- The SUMMARY names every citation of a moved rule that this item left, with the owner that handles it.
</success_criteria>

<output>
Create `.planning/quick/261216-nel-repoint-the-remaining-citations-of-adr-0013-for-rules-that-b/261216-nel-SUMMARY.md` when done
</output>

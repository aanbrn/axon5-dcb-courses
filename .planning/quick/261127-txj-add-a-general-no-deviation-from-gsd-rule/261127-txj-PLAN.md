---
phase: quick-261127-txj
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .claude/CLAUDE.md
autonomous: true
requirements: [AIDEV-03]

estimate:
  tokens: 25000
  raw_tokens: 25000
  tasks: 1
  confidence: low

must_haves:
  truths:
    - "`.claude/CLAUDE.md` contains the author-agreed rule exactly once and word for word: the bold lead-in `**No deviation from GSD.**` followed by the two agreed sentences, with the backticks around `gsd-tools`, the semicolon and the apostrophe in \"author's\" unchanged"
    - "The rule is one paragraph placed directly after the `<!-- GSD:workflow-end -->` line and before the `<!-- GSD:profile-start -->` line, so it reads as the closing paragraph of \"GSD Workflow Enforcement\" and sits outside every GSD-managed marker block, which GSD's CLAUDE.md generator rewrites"
    - "The edit is insertion-only: 4 added lines (one blank separator and three wrapped text lines of at most 120 columns, no trailing whitespace), 0 removed, so no existing heading, marker or section changes"
    - "typos passes on `.claude/CLAUDE.md`, and the pre-commit hook (gitleaks, reuse, typos) passes on the commit"
  artifacts:
    - path: ".claude/CLAUDE.md"
      provides: "The general \"No deviation from GSD\" rule as the closing paragraph of GSD Workflow Enforcement, outside the GSD-managed workflow block"
      contains: "**No deviation from GSD.**"
  key_links:
    - from: "governance/gsd-config-policy.json"
      to: ".claude/CLAUDE.md"
      via: "`claude_md_path` points GSD's CLAUDE.md generator at this file; the generator replaces only the text between `<!-- GSD:<section>-start ... -->` and `<!-- GSD:<section>-end -->`, so a rule placed after `<!-- GSD:workflow-end -->` survives regeneration"
---

<objective>
Add the general "No deviation from GSD" rule, worded as agreed with the author, to the project instructions in
`.claude/CLAUDE.md`, where it reads as the closing paragraph of the GSD Workflow Enforcement section, next to the Agent
Git Workflow section.

Purpose: GSD Workflow Enforcement already says to start work through a GSD command. The new rule extends that to every
step, and makes an agent stop and ask the author when GSD has no mechanism for a situation or a workflow step seems not
to fit, instead of improvising a substitute.

Output: an insertion-only change to `.claude/CLAUDE.md` (one paragraph and one blank separator line), committed
atomically, with the gates that cover `.claude/` green.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md

Facts checked at planning time (HEAD 65b7f56):

- `.claude/CLAUDE.md` has 348 lines. GSD Workflow Enforcement is the managed block from
  `<!-- GSD:workflow-start source:GSD defaults -->` (line 284) to `<!-- GSD:workflow-end -->` (line 297). Line 298 is
  blank, and line 299 is `<!-- GSD:profile-start -->`. Its last sentence is "Do not make direct repo edits outside a GSD
  workflow unless the user explicitly asks to bypass it." Decision Precedence (line 307) and Agent Git Workflow
  (line 317) are hand-written and sit outside any marker.
- GSD's CLAUDE.md generator (`updateSection` in the GSD installation's `bin/lib/profile-output.cjs`) replaces
  everything from `<!-- GSD:<name>-start` to `<!-- GSD:<name>-end -->` and keeps the text outside the markers.
  `governance/gsd-config-policy.json` sets `claude_md_path` to `./.claude/CLAUDE.md`. Text inside the workflow block
  would therefore be lost on the next regeneration.
- Applicable gates. The Spotless Prettier step and `scripts/format-staged.sh` skip `.claude/` (the hook's format job
  does not touch the file). editorconfig-checker excludes `^\.claude/` and Vale lints only README.md, docs/ and .github/,
  so neither applies. typos (`_typos.toml` excludes only the vendored skill under `.claude/`), gitleaks and reuse apply.
  On HEAD, `mise x -- typos --isolated --config _typos.toml --force-exclude .claude/CLAUDE.md` exits 0.
- `governance/governed-paths.txt` has no entry that matches `.claude/CLAUDE.md`. The ADR-0015 edit and merge hooks
  will not ask, and `check-pr.sh` will not require `governance-approved` for this file. The author still reviews the
  diff at merge, as the task description requires (see the output section).
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Add the "No deviation from GSD" paragraph after the GSD workflow block of .claude/CLAUDE.md</name>
  <files>.claude/CLAUDE.md</files>
  <read_first>
    - .claude/CLAUDE.md, lines 284-320: the GSD Workflow Enforcement block and its markers, the Developer Profile block,
      Decision Precedence and the start of Agent Git Workflow (the hand-wrapped bullet style the new paragraph matches)
  </read_first>
  <action>
Insert one new paragraph into `.claude/CLAUDE.md` with the Edit tool. Do not use shell writes.

1. Position. Put the paragraph after the line `<!-- GSD:workflow-end -->` and before the line
   `<!-- GSD:profile-start -->`, with exactly one blank line on each side. Today the two marker lines are separated by
   one blank line. After the edit the order is: the workflow-end marker, a blank line, the three paragraph lines, a
   blank line, then the profile-start marker. The change adds 4 lines and removes none.
   Why here. The paragraph renders as the closing paragraph of "GSD Workflow Enforcement", right after "Do not make
   direct repo edits outside a GSD workflow unless the user explicitly asks to bypass it.", and just above the
   hand-written Decision Precedence and Agent Git Workflow sections. It must stay outside the marker pair: GSD's
   CLAUDE.md generator rewrites everything between `<!-- GSD:workflow-start ...-->` and `<!-- GSD:workflow-end -->`,
   so a rule inside the block would be lost on regeneration. It is also not a bullet of Agent Git Workflow, because
   that section's introduction limits the list to taking a change from branch to `main`, and this rule is general.

2. Wording. Use the author-agreed text exactly. Do not change any word or punctuation, the bold lead-in, the backticks
   around gsd-tools, the semicolon, or the straight apostrophe in "author's":
   **No deviation from GSD.** Every step goes through the GSD command, workflow or `gsd-tools` verb that covers it. When GSD has no mechanism for a situation, or a workflow step seems not to fit, stop and ask the author before doing anything else; an improvised substitute needs the author's explicit approval.

3. Layout. Wrap the paragraph at word boundaries into three lines of at most 120 columns. This matches the
   hand-wrapped Agent Git Workflow section and the repository line width of 120 (quick task 261122-gdy). Each line
   starts at column 1 with no indent and has no trailing whitespace. Line 1 ends with "verb that covers it. When"
   (117 columns). Line 2 starts with "GSD has no mechanism" and ends with "before doing anything" (120 columns).
   Line 3 is "else; an improvised substitute needs the author's explicit approval." (68 columns).

4. Scope. Add nothing else: no heading, no HTML comment, no list marker. Leave every marker line, every other
   section and every other file unchanged.

5. Gates and commit. Run the verify command. Before you commit, run `git diff --numstat HEAD -- .claude/CLAUDE.md` on
   its own (the worktree sandbox refuses compound git commands) and confirm `4	0	.claude/CLAUDE.md`. Commit only
   `.claude/CLAUDE.md` with the subject `docs(quick-261127-txj): add the no-deviation-from-GSD rule to CLAUDE.md`.
   The pre-commit hook runs gitleaks, reuse and typos, and its format job skips `.claude/`.
   If typos or any other gate reports a finding in the new text, stop and report it in the SUMMARY. Do not reword
   (the wording is locked), and do not add an ignore pattern (`_typos.toml` is governed). On HEAD every word of the
   text already appears in the file or is common English, so no finding is expected.
  </action>
  <verify>
    <automated>tr '\n' ' ' < .claude/CLAUDE.md | grep -qF $'**No deviation from GSD.** Every step goes through the GSD command, workflow or `gsd-tools` verb that covers it. When GSD has no mechanism for a situation, or a workflow step seems not to fit, stop and ask the author before doing anything else; an improvised substitute needs the author\'s explicit approval.' && awk '/<!-- GSD:workflow-end -->/{w=1} /<!-- GSD:profile-start -->/{w=0} /No deviation from GSD/{t++; if(w) i++} /^\*\*No deviation from GSD\.\*\*/{f=1} f&&/^$/{f=0} f{n++; if(length>120 || /[[:space:]]$/) bad=1} END{ok=(t==1 && i==1 && n==3 && !bad); print ok ? "placed-once" : "not-placed"; exit !ok}' .claude/CLAUDE.md && mise x -- typos --isolated --config _typos.toml --force-exclude .claude/CLAUDE.md && echo GATES-OK</automated>
    The planner measured these gates on HEAD 65b7f56. The whole chain exits 1 on HEAD. On a simulated copy with the
    paragraph inserted as specified, it prints `placed-once` and `GATES-OK` and exits 0 under both zsh and bash.
    - Joined-lines `grep -qF` of the full agreed text finds the paragraph word for word [HEAD=absent EXPECT==present @65b7f56]
    - The awk gate prints `placed-once` only when "No deviation from GSD" occurs once in the file, that occurrence lies
      between `<!-- GSD:workflow-end -->` and `<!-- GSD:profile-start -->`, and the paragraph is three lines of at most
      120 columns with no trailing whitespace [HEAD=absent EXPECT==present @65b7f56]
    - `mise x -- typos --isolated --config _typos.toml --force-exclude .claude/CLAUDE.md` exit status [HEAD=0 EXPECT==0 @65b7f56 GUARD MUTATION: writing "mechansim" for "mechanism" in the new paragraph makes typos exit 2, verified on a simulated copy]
    - Run on its own before the commit, `git diff --numstat HEAD -- .claude/CLAUDE.md` prints `4	0	.claude/CLAUDE.md` (insertion-only) [HEAD=absent EXPECT==present @65b7f56]
  </verify>
  <done>
    - The joined-lines `grep -qF` of the full agreed text succeeds.
    - The awk gate prints `placed-once`: the rule occurs once, between `<!-- GSD:workflow-end -->` and
      `<!-- GSD:profile-start -->`, as three lines of at most 120 columns with no trailing whitespace.
    - Before the commit, `git diff --numstat HEAD -- .claude/CLAUDE.md` prints `4	0	.claude/CLAUDE.md`, so no
      existing line, heading or marker changed.
    - typos exits 0 on the file. The commit `docs(quick-261127-txj): add the no-deviation-from-GSD rule to CLAUDE.md`
      exists, contains only `.claude/CLAUDE.md`, and passed the pre-commit hook without `--no-verify`.
  </done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| Project instructions to agent behaviour | `.claude/CLAUDE.md` is loaded into every Claude Code session and GSD agent, so its text steers what agents do in the repository |
| GSD generator to project instructions | GSD's CLAUDE.md generator rewrites the marker blocks of `.claude/CLAUDE.md` |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-txj-01 | Tampering | Rule text in `.claude/CLAUDE.md` (author-agreed wording) | medium | mitigate | The verify chain greps the full agreed text verbatim over the joined lines, numstat confirms the change is insertion-only (4 added, 0 removed), and the heading and marker counts stay unchanged. The file is not in `governance/governed-paths.txt`, so no hook prompts. The orchestrator shows the author the diff (`git diff HEAD...<executor branch> -- .claude/CLAUDE.md`) before the merge, as the task description requires |
| T-txj-02 | Denial of Service | The rule lost on CLAUDE.md regeneration | medium | mitigate | The paragraph sits outside every `<!-- GSD:... -->` marker pair, and the placement awk gate checks this, so the generator's `updateSection` keeps it |
| T-txj-03 | Elevation of Privilege | Agent latitude granted by the new rule | low | accept | The rule only narrows what agents may do: an improvised substitute needs the author's explicit approval. It grants no permission and changes no `.claude/settings.json` rule |
| T-txj-SC | Tampering | npm/pip/cargo installs | high | accept | The plan installs no package. It edits one Markdown file and runs only the already pinned typos, gitleaks and reuse, so the package-legitimacy gate has nothing to audit |
</threat_model>

<verification>
- Run the `<automated>` chain of Task 1 from the checkout root, and check that each gate meets its EXPECT value.
- Run `git show --stat --format=%s HEAD` on its own. It shows the subject
  `docs(quick-261127-txj): add the no-deviation-from-GSD rule to CLAUDE.md` and one file, `.claude/CLAUDE.md`, with 4
  insertions.
- Read the GSD Workflow Enforcement region of `.claude/CLAUDE.md` once more. The new paragraph follows "Do not make
  direct repo edits outside a GSD workflow ..." and comes before the Developer Profile block.
</verification>

<success_criteria>
- The author-agreed rule is in `.claude/CLAUDE.md` word for word, once, as the closing paragraph of GSD Workflow
  Enforcement and outside the GSD-managed markers.
- The diff adds 4 lines and removes none. Every gate that covers `.claude/` (typos, gitleaks, reuse) passes.
- One atomic commit, containing only `.claude/CLAUDE.md`.
</success_criteria>

<output>
Create `.planning/quick/261127-txj-add-a-general-no-deviation-from-gsd-rule/261127-txj-SUMMARY.md`. Record:

- the final line numbers of the paragraph and of the two markers around it;
- the outputs of the verify gates and of the pre-commit `git diff --numstat`;
- any gate finding, and confirmation that the wording was not changed;
- the commit hash.

Note for the orchestrator. `.claude/CLAUDE.md` is not in `governance/governed-paths.txt`, so neither the ADR-0015
merge hook nor `check-pr.sh` asks. Show the author the governed-style diff
(`git diff HEAD...<executor branch> -- .claude/CLAUDE.md`) and get the author's confirmation before
`worktree.cleanup-wave` merges it. Whether `.claude/CLAUDE.md` should be added to the governed paths is a separate
decision for the author, and this plan does not change it.
</output>

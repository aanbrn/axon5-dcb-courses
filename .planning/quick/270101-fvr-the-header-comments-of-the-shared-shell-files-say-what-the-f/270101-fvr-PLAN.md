---
phase: quick-270101-fvr
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - scripts/lib/claude-files.sh
  - scripts/lib/claude-md-sections.sh
  - scripts/lib/markdown-links.awk
  - scripts/governance/governed-hook.sh
  - scripts/governance/hook-paths.sh
  - scripts/governance/hook-protocol.sh
  - scripts/lint/harness.sh
  - scripts/lint/claude-tracking.sh
  - scripts/lint/skill-mapping.sh
  - scripts/lint/test-claude-tracking.sh
  - scripts/lint/test-skill-mapping.sh
  - .planning/todos/pending/2026-12-23-stop-the-shared-shell-libraries-from-naming-the-scripts-that.md
  - .planning/todos/completed/2026-12-23-stop-the-shared-shell-libraries-from-naming-the-scripts-that.md
files_deleted:
  - .planning/todos/pending/2026-12-23-stop-the-shared-shell-libraries-from-naming-the-scripts-that.md
autonomous: true
requirements: [CICD-08, AIDEV-08]

estimate:
  tokens: 8000
  raw_tokens: 16000
  tasks: 2
  confidence: high

must_haves:
  truths:
    - "Who adds, renames or removes a script that loads a shared shell file does not have to edit that file, because none of its comments names a script that loads it"
    - "Each header still says what the file holds and how to load it"
    - "The safety facts stay: bash 3.2 with its reason, the Markdown reading that never comes from the linted tree and whose change reaches every check that loads it, and the byte-equal copy of the fixed answer in each hook"
    - "The first commit changes comments only, so the three hooks, the lint steps and the shell tests behave as before"
    - "No function of the seven shared files is named after a script that uses it: the three that were now say what they do, both lint checks print the same findings as before, and their two tests pass with every case"
    - "The whole scripts/lint.sh passes with every shell test in it"
  artifacts:
    - path: "scripts/lib/claude-files.sh"
      provides: "The facts about .claude/, each with a comment that holds for every check that reads it, and the function printable_path"
      contains: "printable_path() {"
    - path: "scripts/lint/harness.sh"
      provides: "The shared setup of the lint tests, with make_skills_env and stage_and_commit for every test that needs skills in its repository"
      contains: "make_skills_env() {"
    - path: "scripts/governance/hook-protocol.sh"
      provides: "The hook protocol, described without a list of hooks"
      contains: "written once for the hooks of this repository (ADR-0015)"
    - path: ".planning/todos/completed/2026-12-23-stop-the-shared-shell-libraries-from-naming-the-scripts-that.md"
      provides: "The closed todo"
      contains: "## Outcome"
  key_links:
    - from: "scripts/lint/link-cycles.sh"
      to: "scripts/lib/markdown-links.awk"
      via: "the check loads the library; the library no longer names the check"
      pattern: "lib/markdown-links\\.awk"
    - from: "scripts/governance/deny-claude-md-managed-edit.sh"
      to: "scripts/governance/hook-protocol.sh"
      via: "the hook sources the protocol; the protocol no longer names the hook"
      pattern: "hook-protocol\\.sh"
    - from: "scripts/lint/skill-mapping.sh"
      to: "scripts/lib/claude-files.sh"
      via: "the check calls printable_path for each skill name that it prints, as claude-tracking.sh does for its paths"
      pattern: "printable_path"
    - from: "scripts/lint/test-skill-mapping.sh"
      to: "scripts/lint/harness.sh"
      via: "the test builds its fixture with make_skills_env and stage_and_commit, as test-claude-tracking.sh does"
      pattern: "make_skills_env"
---

<objective>
The comments of the shared shell files say what a file holds and how to load it, and no longer list the scripts that
load it. The three functions of these files that were named after a user get a name of their own.

Purpose: links run one way, from the user to what it uses (question 3 of ADR-0029). With a list, each new or renamed
user means an edit of the library, and a forgotten edit leaves a wrong comment. That happened twice:
`claude-files.sh` says that one step strips the trailing slash of the skill directory, and two do, and `harness.sh` says
that the cases of one step need the real jq, and those of several do.
Output: one commit with new comments in seven files, and one commit that renames the three functions and closes the
todo.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.claude/skills/verify-before-commit/SKILL.md
@.planning/todos/pending/2026-12-23-stop-the-shared-shell-libraries-from-naming-the-scripts-that.md
</context>

<planning_decisions>

**Corrected in the todo.** Two of its six files are not what it says any more:

| File of the todo                       | Today                                                                                     |
| -------------------------------------- | ----------------------------------------------------------------------------------------- |
| `scripts/governance/hook-common.sh`    | Gone since quick task 261223-ksx, which split it into `hook-protocol.sh`, `governed-hook.sh` and `hook-paths.sh`. All three headers name the hooks, so this plan changes the three |
| `scripts/governance/governed-paths.sh` | Names no user since quick task 261229-qay, so it stays as it is                           |

The other shared files were searched too: `gsd.sh`, `main-checkout.sh`, `sha256.sh` and `usage.sed` in `scripts/lib/`,
`scripts/governance/shell-lexer.sh` and `scripts/ci/github-api-poll.sh` name no script that loads them.

**Comments below the header change too**, where they name a reader: three in `claude-files.sh` and one in `harness.sh`.
Question 3 is asked about the whole file, and two of these comments are the incomplete ones of the objective.

**What stays, and why.** `governed-hook.sh` still names `hook-protocol.sh` and `governed-paths.sh`, because it uses
them. `harness.sh` still names `lint.sh` and its steps, because the harness runs them. The comment of
`claude-md-sections.sh` gives the reason for bash 3.2 in the words of its neighbours, because the reason left with the
name of the hook. `hook-protocol.sh` says "the test of this file" for the test that compares the copies, because that
test loads the file.

**Owners.** ADR-0029 owns the direction of links, ADR-0015 the three shared files of the hooks, and ADR-0028 the
generated sections. The headers of `hook-protocol.sh` and `hook-paths.sh` lose their citation of ADR-0028: it stood
there only for the CLAUDE.md hook, whose name goes. `claude-md-sections.sh` still cites it. ADR-0015 also describes
which hook uses which shared file, as a record may, so no fact is lost.

**The renames.** Three functions carry the name of `claude-tracking`, and each is called for `skill-mapping` too
(question 4):

| Function                 | New name           | What it does                                                                                     | Called by                                            |
| ------------------------ | ------------------ | ------------------------------------------------------------------------------------------------ | ---------------------------------------------------- |
| `claude_tracking_safe`   | `printable_path`   | prints a path with each control character replaced by a question mark                            | `claude-tracking.sh`, `skill-mapping.sh`             |
| `claude_tracking_env`    | `make_skills_env`  | makes a case directory, as its neighbour `make_env` does, whose repository also tracks two skills | `test-claude-tracking.sh`, `test-skill-mapping.sh` |
| `claude_tracking_commit` | `stage_and_commit` | stages the given paths, if any, and commits what is staged                                       | `make_skills_env` and the same two tests             |

None of the new names exists in the scripts yet. The functions stay in their files, because both users of each already
load the file (question 5). One comment of `test-skill-mapping.sh` calls the fixture "of the claude-tracking cases" and
now names `make_skills_env`. The names of the cases, such as `claude-tracking-clean`, stay: they say which step is
tested. Only old plans under `.planning/quick/` still hold the old names, and they are history.

**All other functions of the seven shared files were checked** for the same defect, with the scripts that call each. None
has it:

- `claude-md-sections.sh`: `claude_md_` stands for the file CLAUDE.md, whose sections and markers the functions are
  about, and not for the step `claude-md`. The hook and two more checks call them too.
- `markdown-links.awk`, `governed-hook.sh`, `hook-paths.sh` and `hook-protocol.sh`: every name says what the function
  does or returns.
- `harness.sh`: the other names say what is made, written, run or asserted. `write_claude_md` and
  `write_settings_schema` are named after the files they write.

**Two existing tests prove the renames.** `scripts/lint/test-claude-tracking.sh` has a case for each finding and one for
a file name with a newline, and `scripts/lint/test-skill-mapping.sh` has cases for an unmapped skill and for a wrong
entry of the list. In the scratch copy each of the six calls of `printable_path` was set back to the old name in turn,
and so was one call of the harness functions in each of the three files that hold them. The test of that file failed
every time. So no new test.

**The questions of ADR-0029** for the eleven shell files: one purpose each (1), no rule copied from an owner, since the
bash version is a fact about the file it stands in (2), no comment of a shared file that points back to a user after
this change (3), the names of the files and of their functions fit (4), and nothing moves (5).

**Left alone on purpose.** `governance/governed-paths.txt` names steps beside three libraries. It lists what an edit of a
governed path can switch off, and it is not the library. The headers of `link-anchors.sh` and `link-cycles.sh` name each
other as the second user of the Markdown reading; they are checks, not shared files.

**Proof that the first commit changes comments only.** In a scratch copy of 64e53b54 with the first patch below, `shfmt
-mn`, which drops the comments, gave the same text before and after for each of the six shell files, and so did the awk
file without its comment lines. The second verify command of Task 1 finds the commit by its message and compares it with
its parent, so the later rename and the other items of the batch do not reach it. It failed for a planted change of
`MAX_LINK_HOPS`. The existing tests cover the behaviour: the four hook tests under `scripts/governance/`, and the tests
of the lint steps, which all run through the harness.

**Ran while planning** on the same copy with both patches: `test-hook-protocol.sh` (45 passed), `test-claude-tracking.sh`
(36 passed), `test-skill-mapping.sh` (38 passed), and the five lint steps of Task 1. A search that takes the loaders of
each of the 14 shared files from the code found 20 mentions at 64e53b54 and none after the patch. The third verify
command of Task 1 is its short form.

**Governed.** All eleven shell files (`scripts/lib/**`, `scripts/governance/**`, `scripts/lint/**`), so the pull request
needs the label `governance-approved`.

**Not needed.** No Qodana run, because no Kotlin or Gradle file changes. The work plan has no row for this todo.

**GSD detectors of plan:pre.** API coverage: `detected: false` on this plan. Assumption delta: skipped,
`phase_unresolved`, because a quick task has no section in the roadmap. Schema gate: no schema file. Security: the
threat model below.
</planning_decisions>

<tasks>

<task type="tracer">
  <name>Task 1: Take the names of the loading scripts out of the comments of the shared shell files</name>
  <files>scripts/lib/claude-files.sh, scripts/lib/claude-md-sections.sh, scripts/lib/markdown-links.awk, scripts/governance/governed-hook.sh, scripts/governance/hook-paths.sh, scripts/governance/hook-protocol.sh, scripts/lint/harness.sh</files>
  <read_first>
    - the comments of the seven shell files that the section patch_comments below changes
  </read_first>
  <action>
1. Change the comments of the seven shell files exactly as the section patch_comments below shows, and nothing else. The
   files are governed: use the Edit tool only, never a shell write and never `git apply` without `--check`. When a prompt
   is declined, stop and report.
2. Commit them, with the message
   `docs(scripts): stop the shared shell files from naming their users (quick task 270101-fvr)`. The second verify
   command finds the commit by this message.
3. Run the verify commands on the commit, from the repository root.
  </action>
  <verify>
    <automated>git apply --reverse --check --include='scripts/governance/*' --include='scripts/lib/claude-md-sections.sh' --include='scripts/lib/markdown-links.awk' .planning/quick/270101-fvr-the-header-comments-of-the-shared-shell-files-say-what-the-f/270101-fvr-PLAN.md</automated>
    <fails_when>non-zero exit, with "patch does not apply" for each of the five files whose planned comment is missing or differs. Both patches change scripts/lib/claude-files.sh and scripts/lint/harness.sh, so the first command of Task 2 checks those two</fails_when>
    [VALIDATED: bash -n exit 0] Run while planning: exit 0 on the scratch copy after each of the two commits, exit 1 at 64e53b54 for all five files.
    <automated>git diff -I '^#' --exit-code 'HEAD^{/stop the shared shell files from naming}^' 'HEAD^{/stop the shared shell files from naming}' -- scripts</automated>
    <fails_when>non-zero exit: the output shows a changed line of this commit that is no comment, or git finds no commit with this message</fails_when>
    [VALIDATED: bash -n exit 0] Run while planning: exit 0 after each of the two commits, exit 1 with one planted code change in the first commit, exit 128 at 64e53b54.
    <automated>grep -nE '^#.*(ask-governed-|deny-claude-md-|check-pr|claude-tracking|skill-mapping|claude-md-citations|link-cycles|link-anchors|scripts/(lint/)?test-|test-[a-z*-]+\.sh)' scripts/lib/* scripts/governance/governed-hook.sh scripts/governance/governed-paths.sh scripts/governance/hook-paths.sh scripts/governance/hook-protocol.sh scripts/governance/shell-lexer.sh scripts/lint/harness.sh scripts/ci/github-api-poll.sh; test $? -eq 1</automated>
    <fails_when>non-zero exit: the search prints a comment that names a loading script (14 lines at 64e53b54), or grep itself failed, for example on a missing file</fails_when>
    [VALIDATED: bash -n exit 0] Run while planning: exit 0 on the scratch copy, exit 1 with 14 lines at 64e53b54.
    <automated>mise x -- scripts/lint.sh shellcheck editorconfig reuse typos latin-script</automated>
    <fails_when>non-zero exit, with "lint: failed steps:" or "missing tool(s)" in the output. The shell tests run once, in the last command of Task 2</fails_when>
    [VALIDATED: bash -n exit 0] Run while planning on the scratch copy with both commits: exit 0, 5 passed.
  </verify>
  <done>No comment of a shared shell file names a script that loads it, every header says what the file holds and how to
  load it, and the commit changes comments only.</done>
</task>

<task type="auto">
  <name>Task 2: Name three shared functions after what they do, and close the todo</name>
  <files>scripts/lib/claude-files.sh, scripts/lint/harness.sh, scripts/lint/claude-tracking.sh, scripts/lint/skill-mapping.sh, scripts/lint/test-claude-tracking.sh, scripts/lint/test-skill-mapping.sh, .planning/todos/pending/2026-12-23-stop-the-shared-shell-libraries-from-naming-the-scripts-that.md, .planning/todos/completed/2026-12-23-stop-the-shared-shell-libraries-from-naming-the-scripts-that.md</files>
  <read_first>
    - scripts/lib/claude-files.sh
    - the functions of scripts/lint/harness.sh, scripts/lint/claude-tracking.sh and scripts/lint/skill-mapping.sh that the section patch_rename below changes
  </read_first>
  <action>
1. Rename `claude_tracking_safe` to `printable_path`, `claude_tracking_env` to `make_skills_env` and
   `claude_tracking_commit` to `stage_and_commit` in the six shell files, in each definition, comment and call, and
   change the one comment of `test-skill-mapping.sh`, all as the section patch_rename below shows. The names of the cases
   stay. The files are governed, so the Edit tool applies here too, with `replace_all` where a name stands often.
2. Move the todo from `.planning/todos/pending/` to `.planning/todos/completed/` with one `git mv`, and add the two lines
   of its front matter and the section Outcome as the patch shows.
3. Commit everything as one commit, with the message
   `refactor(scripts): name three shared shell functions after what they do (quick task 270101-fvr)`. Leave
   `.planning/STATE.md` to the orchestrator.
4. Run the verify commands on the commit, from the repository root, in the order given.
  </action>
  <verify>
    <automated>git apply --reverse --check .planning/quick/270101-fvr-the-header-comments-of-the-shared-shell-files-say-what-the-f/270101-fvr-PLAN.md</automated>
    <fails_when>non-zero exit, with "patch does not apply", "No such file or directory" or "already exists in working directory" for each file of both patches whose planned change is missing or differs, the moved todo included; "No valid patches in input" when the plan holds no patch</fails_when>
    [VALIDATED: bash -n exit 0] Run while planning: exit 0 after the second commit, exit 1 after the first one and at 64e53b54, and exit 1 when the todo is copied and not moved.
    <automated>grep -rnE 'claude_tracking_(safe|env|commit)' scripts; test $? -eq 1</automated>
    <fails_when>non-zero exit: the search prints a use of an old name (29 lines at 64e53b54), or grep itself failed</fails_when>
    [VALIDATED: bash -n exit 0] Run while planning: exit 0 after the second commit, exit 1 with 29 lines at 64e53b54.
    <automated>mise x -- ./gradlew spotlessCheck --console=plain --no-watch-fs</automated>
    <fails_when>non-zero exit, or no "BUILD SUCCESSFUL" line</fails_when>
    [VALIDATED: bash -n exit 0] Syntax only: not run while planning, because the machine was under load.
    <automated>mise x -- scripts/lint.sh</automated>
    <fails_when>non-zero exit, with "lint: failed steps:" or "missing tool(s)" in the output. The step shell-tests-and-isolation runs every shell test, test-claude-tracking.sh and test-skill-mapping.sh for the renamed functions included</fails_when>
    [VALIDATED: bash -n exit 0] Syntax only: not run while planning, because the machine was under load. It needs the clean tree after the commit.
  </verify>
  <done>The three functions have their new names in every definition and call, and both checks print the same findings as
  before. The todo is closed with its outcome, and every command of both tasks ends with 0 on the last commit.</done>
</task>

</tasks>

The action of Task 2 has to name what it renames:
<!-- planner-discipline-allow: claude_tracking_(safe|env|commit) -->

<patch_comments>

```diff
diff --git a/scripts/governance/governed-hook.sh b/scripts/governance/governed-hook.sh
index 90306148..f439c596 100644
--- a/scripts/governance/governed-hook.sh
+++ b/scripts/governance/governed-hook.sh
@@ -1,6 +1,6 @@
 # SPDX-License-Identifier: MIT
 # shellcheck shell=bash
-# The governed-path part of the Claude Code hooks ask-governed-edit.sh and ask-governed-merge.sh (ADR-0015): it reads
-# the governed list of the session's tree and matches a path against it, ignoring ASCII case.
+# The shared part of the Claude Code hooks on governed paths (ADR-0015): it reads the governed list of the session's
+# tree and matches a path against it, ignoring ASCII case.
 #
 # Callers export LC_ALL=C and source hook-protocol.sh, whose ask_author these functions call, and governed-paths.sh,
diff --git a/scripts/governance/hook-paths.sh b/scripts/governance/hook-paths.sh
index ffb102c9..4bb73879 100644
--- a/scripts/governance/hook-paths.sh
+++ b/scripts/governance/hook-paths.sh
@@ -1,7 +1,6 @@
 # SPDX-License-Identifier: MIT
 # shellcheck shell=bash
-# How a Claude Code hook reads a path: as written, made absolute, and with its symbolic links followed. Sourced by
-# ask-governed-edit.sh and ask-governed-merge.sh (ADR-0015) and by deny-claude-md-managed-edit.sh (ADR-0028). It defines
-# the limit of followed links and functions, and keeps no other state.
+# How a Claude Code hook reads a path: as written, made absolute, and with its symbolic links followed (ADR-0015).
+# Source this file; it defines the limit of followed links and functions, and keeps no other state.
 #
 # Callers export LC_ALL=C first. Everything runs under bash 3.2, the bash macOS ships, because Claude Code starts the
diff --git a/scripts/governance/hook-protocol.sh b/scripts/governance/hook-protocol.sh
index e983803d..ee66cd57 100644
--- a/scripts/governance/hook-protocol.sh
+++ b/scripts/governance/hook-protocol.sh
@@ -1,11 +1,11 @@
 # SPDX-License-Identifier: MIT
 # shellcheck shell=bash
-# The protocol of a Claude Code PreToolUse hook, shared by ask-governed-edit.sh and ask-governed-merge.sh (ADR-0015) and
-# by deny-claude-md-managed-edit.sh (ADR-0028).
+# The protocol of a Claude Code PreToolUse hook, written once for the hooks of this repository (ADR-0015). Source this
+# file.
 #
 # A hook answers a call in one of three ways and exits 0 in each:
 #   - ask_author <reason>: prints one JSON object with permissionDecision "ask", which sends the call to the author's
 #     permission prompt in every permission mode, auto mode included;
-#   - deny_call <reason>: the same with permissionDecision "deny", which only the CLAUDE.md hook uses;
+#   - deny_call <reason>: the same with permissionDecision "deny";
 #   - no_decision: prints nothing, so the normal permission flow decides.
 # It never returns "allow". It fails closed: install_fail_closed makes any exit that did not go through one of these
@@ -21,5 +21,5 @@
 # hook_fixed_ask is the answer that needs no program: a hook gives it when it cannot load its shared files, and the
 # protocol gives it when jq, which writes the JSON, is unavailable or fails. Each hook therefore keeps a copy of its
-# definition above the first file it loads, and test-hook-protocol.sh keeps each copy byte-equal to the text below.
+# definition above the first file it loads, and the test of this file keeps each copy byte-equal to the text below.
 #
 # A hook may set HOOK_WORK to a temporary directory of its own, which the EXIT trap removes. read_hook_input,
diff --git a/scripts/lib/claude-files.sh b/scripts/lib/claude-files.sh
index 515a9eee..ac747273 100644
--- a/scripts/lib/claude-files.sh
+++ b/scripts/lib/claude-files.sh
@@ -2,17 +2,17 @@
 # shellcheck shell=bash
 # The facts about .claude/ that several checks read, written once (ADR-0029): the CLAUDE.md file, the directory of the
-# project skills, the prefix of GSD's own skill directories and the safe printer of a path in a message. The readers are
-# scripts/lint/claude-tracking.sh, scripts/lint/skill-mapping.sh, scripts/lint/claude-md.sh and
-# scripts/lint/claude-md-citations.sh. Source this file.
+# project skills, the prefix of GSD's own skill directories and the safe printer of a path in a message. Source this
+# file.
 # The constants are exported although no child process needs them: shellcheck checks this file alone and reports a
 # variable that only the sourcing scripts read as unused, and `declare -rx` is the one form that it accepts. The values
 # are public repository paths.
 
-# The CLAUDE.md that the claude-md step checks and the claude-md-citations step takes the names from.
+# The CLAUDE.md of the project, relative to the repository root.
 declare -rx CLAUDE_MD=.claude/CLAUDE.md
-# GSD writes and prunes the skill directories whose names start with this prefix, so they are never project content: the
-# claude-md and claude-tracking steps both leave them out.
+# GSD writes and prunes the skill directories whose names start with this prefix, so they are never project content, and
+# a check leaves them out.
 declare -rx GSD_SKILL_PREFIX=gsd-
-# The directory of the project skills, with the trailing slash that the claude-tracking step strips from listed paths.
+# The directory of the project skills. It ends in a slash, because a check strips it from the front of a listed path and
+# reads the name of the skill from the rest.
 declare -rx CLAUDE_SKILLS_DIR=.claude/skills/
 
diff --git a/scripts/lib/claude-md-sections.sh b/scripts/lib/claude-md-sections.sh
index e71296eb..5c4dc834 100644
--- a/scripts/lib/claude-md-sections.sh
+++ b/scripts/lib/claude-md-sections.sh
@@ -3,8 +3,7 @@
 # The generated sections of a CLAUDE.md (ADR-0028), written once for every reader: their names, the source that
 # generate-claude-md reads for each, the place where its text belongs, the grammar of the GSD markers and the splitter
-# built on it. The readers are the claude-md, claude-md-citations and link-cycles checks under scripts/lint/ and the hook
-# scripts/governance/deny-claude-md-managed-edit.sh. Source this file; it defines functions only and keeps no state. The
-# functions run under bash 3.2, the bash macOS ships, and its awk. A caller captures each result before it uses it, so a
-# failed call never looks like an empty text.
+# built on it. Source this file; it defines functions only and keeps no state. The functions run under bash 3.2, the
+# bash macOS ships, and its awk, because Claude Code starts its hooks with the first bash on PATH. A caller captures
+# each result before it uses it, so a failed call never looks like an empty text.
 
 # claude_md_table: one row per generated section: the name, the source that the generator reads and a detail, separated
diff --git a/scripts/lib/markdown-links.awk b/scripts/lib/markdown-links.awk
index d829bd51..09a1c779 100644
--- a/scripts/lib/markdown-links.awk
+++ b/scripts/lib/markdown-links.awk
@@ -1,8 +1,8 @@
 # SPDX-License-Identifier: MIT
-# The Markdown reading that the link-cycles and link-anchors steps share: the path helpers (norm, dirname_of), the
-# percent-decoding (unpct), the destination of a link as CommonMark reads it (title_end, dest_of) and the fenced code
-# blocks (fence_line, in_fence). Both checks load this file with `awk -f` before their own program, from beside
-# scripts/lint/ and never from the linted tree, so a change here changes both checks. POSIX awk under LC_ALL=C. POSIX awk
-# joins the -f files in order, so the BEGIN block below runs before the BEGIN of the loading program.
+# The Markdown reading that the link checks share: the path helpers (norm, dirname_of), the percent-decoding (unpct),
+# the destination of a link as CommonMark reads it (title_end, dest_of) and the fenced code blocks (fence_line,
+# in_fence). A check loads this file with `awk -f` before its own program, from beside scripts/lint/ and never from the
+# linted tree, so a change here changes every check that loads it. POSIX awk under LC_ALL=C. POSIX awk joins the -f
+# files in order, so the BEGIN block below runs before the BEGIN of the loading program.
 #
 # norm(p) resolves the . and .. segments of a path and returns "" when p leaves the root. dest_of(s, inline) reads the
diff --git a/scripts/lint/harness.sh b/scripts/lint/harness.sh
index afe20b1d..5b7db152 100644
--- a/scripts/lint/harness.sh
+++ b/scripts/lint/harness.sh
@@ -1,5 +1,5 @@
 # SPDX-License-Identifier: MIT
 # shellcheck shell=bash
-# The shared setup of the lint tests, sourced by scripts/test-lint.sh and by every scripts/lint/test-*.sh. A case runs
+# The shared setup of the lint tests. Source this file; it sets no shell option, so each test sets its own. A case runs
 # lint.sh against a temporary git repository, with fake `actionlint`, `zizmor`, `typos` and the other lint tools first on
 # a PATH that holds nothing else but symlinks to the few real tools the script needs. The fakes stand in for every tool
@@ -8,5 +8,4 @@
 # its name, its arguments and whether GH_TOKEN is set, and fails when a marker file says so. So the tests prove which
 # command every step runs, and a case sees a token in the log of the tool that got it.
-# The file sets no shell option: each test sets its own.
 
 SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)
@@ -29,5 +28,5 @@ for tool in bash env git xargs mktemp cp rm cat sed awk grep sort tr head tail w
   if command -v "$tool" >/dev/null 2>&1; then ln -s "$(command -v "$tool")" "$SYSBIN/$tool"; fi
 done
-# The loop skips a missing tool silently, and the latin-script cases need the real rg and jq.
+# The loop skips a missing tool silently, and some cases need the real rg and jq.
 if [[ ! -e $SYSBIN/rg || ! -e $SYSBIN/jq ]]; then
   echo "${0##*/}: rg and jq must be on PATH; run it as mise x -- bash <test script>" >&2
```

</patch_comments>

<patch_rename>

```diff
diff --git a/.planning/todos/pending/2026-12-23-stop-the-shared-shell-libraries-from-naming-the-scripts-that.md b/.planning/todos/completed/2026-12-23-stop-the-shared-shell-libraries-from-naming-the-scripts-that.md
similarity index 52%
rename from .planning/todos/pending/2026-12-23-stop-the-shared-shell-libraries-from-naming-the-scripts-that.md
rename to .planning/todos/completed/2026-12-23-stop-the-shared-shell-libraries-from-naming-the-scripts-that.md
index 88300ab0..3621a6eb 100644
--- a/.planning/todos/pending/2026-12-23-stop-the-shared-shell-libraries-from-naming-the-scripts-that.md
+++ b/.planning/todos/completed/2026-12-23-stop-the-shared-shell-libraries-from-naming-the-scripts-that.md
@@ -11,4 +11,6 @@ files:
   - scripts/lib/markdown-links.awk:2-5
   - scripts/lint/harness.sh:3
+completed: 2027-01-01
+status: completed
 ---
 
@@ -31,2 +33,20 @@ safety stays, such as the bash version and why, or that a change changes both ch
 Proof: no header of these files names a script that sources it, and `mise x -- scripts/lint.sh` passes. Some of these
 files are governed, so the pull request may need the label. Size S.
+
+## Outcome
+
+Closed in quick task 270101-fvr on 2027-01-01.
+
+- No comment of a shared shell file names a script that loads it, and every header says what the file holds and how to
+  load it. The commit of this change touches comments only.
+- `scripts/governance/hook-common.sh` no longer existed. Quick task 261223-ksx had split it into `hook-protocol.sh`,
+  `governed-hook.sh` and `hook-paths.sh`, whose headers still named the hooks, so the three were changed instead.
+- `scripts/governance/governed-paths.sh` needed no change: its header has named no user since quick task 261229-qay.
+- Comments below the headers of `claude-files.sh` and `harness.sh` named readers as well, and two of them had become
+  incomplete. They state the fact now.
+- What a reader needs for safety stayed: the bash version with its reason, that the Markdown reading never comes from
+  the linted tree and that a change of it changes every check that loads it, and that each hook keeps a byte-equal copy
+  of the fixed answer.
+- A second commit renames three functions that were named after one of their two users (question 4 of ADR-0029):
+  `claude_tracking_safe` of `claude-files.sh` to `printable_path`, and `claude_tracking_env` and
+  `claude_tracking_commit` of `harness.sh` to `make_skills_env` and `stage_and_commit`.
diff --git a/scripts/lib/claude-files.sh b/scripts/lib/claude-files.sh
index ac747273..44fcddfa 100644
--- a/scripts/lib/claude-files.sh
+++ b/scripts/lib/claude-files.sh
@@ -17,6 +17,6 @@ declare -rx GSD_SKILL_PREFIX=gsd-
 declare -rx CLAUDE_SKILLS_DIR=.claude/skills/
 
-# claude_tracking_safe <path>: the path for a message, with every control character replaced by a question mark.
-claude_tracking_safe() {
+# printable_path <path>: the path for a message, with every control character replaced by a question mark.
+printable_path() {
   printf '%s' "$1" | tr '[:cntrl:]' '?'
 }
diff --git a/scripts/lint/claude-tracking.sh b/scripts/lint/claude-tracking.sh
index be8979ae..80bee56e 100755
--- a/scripts/lint/claude-tracking.sh
+++ b/scripts/lint/claude-tracking.sh
@@ -33,5 +33,5 @@ fi
 # claude_tracking_untracked <directory> <files>: the finding of check (b); the files are relative to the directory.
 claude_tracking_untracked() {
-  echo "claude-tracking: $(claude_tracking_safe "$CLAUDE_SKILLS_DIR$1") holds files that git does not track: $(claude_tracking_safe "$2")"
+  echo "claude-tracking: $(printable_path "$CLAUDE_SKILLS_DIR$1") holds files that git does not track: $(printable_path "$2")"
   echo "  commit them, and for a new skill first add its exception to .gitignore once the author has admitted it (ADR-0043); or delete them"
 }
@@ -40,5 +40,5 @@ claude_tracking_untracked() {
 claude_tracking_no_skill_md() {
   local shown
-  shown=$(claude_tracking_safe "$CLAUDE_SKILLS_DIR$1")
+  shown=$(printable_path "$CLAUDE_SKILLS_DIR$1")
   echo "claude-tracking: $shown has tracked files but no tracked SKILL.md"
   echo "  commit its SKILL.md, or untrack the directory with git rm -r --cached -- $shown and drop its exception from .gitignore"
@@ -54,5 +54,5 @@ claude_tracking_check() {
 
   while IFS= read -r -d '' path; do
-    shown=$(claude_tracking_safe "$path")
+    shown=$(printable_path "$path")
     echo "claude-tracking: $shown is tracked, but .gitignore ignores it"
     echo "  untrack it with git rm --cached -- $shown, or, when ADR-0014 or ADR-0043 records its admission, add its exception to .gitignore"
diff --git a/scripts/lint/harness.sh b/scripts/lint/harness.sh
index 5b7db152..38f60d03 100644
--- a/scripts/lint/harness.sh
+++ b/scripts/lint/harness.sh
@@ -326,6 +326,6 @@ called_tools() {
 }
 
-# claude_tracking_commit <repo> <message> [<path>...]: stages the paths, if any, and commits what is staged.
-claude_tracking_commit() {
+# stage_and_commit <repo> <message> [<path>...]: stages the paths, if any, and commits what is staged.
+stage_and_commit() {
   local repo=$1 message=$2
   shift 2
@@ -335,7 +335,7 @@ claude_tracking_commit() {
 }
 
-# claude_tracking_env <name>: a fresh case directory in D whose repository tracks the fixture .gitignore and the skills
+# make_skills_env <name>: a fresh case directory in D whose repository tracks the fixture .gitignore and the skills
 # whole (SKILL.md and references/a.md) and only (SKILL.md).
-claude_tracking_env() {
+make_skills_env() {
   D=$TMP/$1
   make_env "$D"
@@ -355,5 +355,5 @@ IGNORE
   printf 'reference\n' >"$D/repo/.claude/skills/whole/references/a.md"
   printf -- '---\nname: only\n---\n' >"$D/repo/.claude/skills/only/SKILL.md"
-  claude_tracking_commit "$D/repo" "the fixture skills" .gitignore .claude/skills
+  stage_and_commit "$D/repo" "the fixture skills" .gitignore .claude/skills
 }
 
diff --git a/scripts/lint/skill-mapping.sh b/scripts/lint/skill-mapping.sh
index 12eb0466..fcc012de 100755
--- a/scripts/lint/skill-mapping.sh
+++ b/scripts/lint/skill-mapping.sh
@@ -113,5 +113,5 @@ skill_mapping_check() {
   while IFS= read -r name; do
     if grep -Fxq -- "$name" "$work/mapped-names" || grep -Fxq -- "$name" "$work/listed"; then continue; fi
-    echo "skill-mapping: $(claude_tracking_safe "$CLAUDE_SKILLS_DIR$name") is mapped to no agent and not listed in $SKILL_MAPPING_LIST"
+    echo "skill-mapping: $(printable_path "$CLAUDE_SKILLS_DIR$name") is mapped to no agent and not listed in $SKILL_MAPPING_LIST"
     echo "  map it in agent_skills of $SKILL_MAPPING_CONFIG and of governance/gsd-config-policy.json, or list it in $SKILL_MAPPING_LIST under the reason that no agent loads it (ADR-0004)"
     findings=$((findings + 1))
@@ -119,5 +119,5 @@ skill_mapping_check() {
 
   while IFS=$tab read -r reason line name; do
-    shown=$(claude_tracking_safe "$name")
+    shown=$(printable_path "$name")
     if ! grep -Fxq -- "$name" "$work/skills"; then
       echo "skill-mapping: $SKILL_MAPPING_LIST:$line: $shown is not a tracked skill"
diff --git a/scripts/lint/test-claude-tracking.sh b/scripts/lint/test-claude-tracking.sh
index 794b5e77..7497aa42 100755
--- a/scripts/lint/test-claude-tracking.sh
+++ b/scripts/lint/test-claude-tracking.sh
@@ -13,5 +13,5 @@ source "$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/harness.sh"
 # directory (whole), and a skill that admits only its SKILL.md (only).
 
-claude_tracking_env claude-tracking-clean
+make_skills_env claude-tracking-clean
 mkdir -p "$D/repo/.claude/skills/gsd-installed"
 printf -- '---\nname: gsd-installed\n---\n' >"$D/repo/.claude/skills/gsd-installed/SKILL.md"
@@ -22,5 +22,5 @@ assert_no_out "claude-tracking: the clean fixture has no finding" '^claude-track
 assert_eq "claude-tracking: no tool is called" "$(called_tools "$D")" ""
 
-claude_tracking_env claude-tracking-new
+make_skills_env claude-tracking-new
 mkdir -p "$D/repo/.claude/skills/new-skill"
 printf -- '---\nname: new-skill\n---\n' >"$D/repo/.claude/skills/new-skill/SKILL.md"
@@ -34,5 +34,5 @@ run_lint "$D" --ci claude-tracking
 assert_code "claude-tracking: the same finding under --ci" 1
 
-claude_tracking_env claude-tracking-only
+make_skills_env claude-tracking-only
 mkdir -p "$D/repo/.claude/skills/only/agents"
 printf 'interface: {}\n' >"$D/repo/.claude/skills/only/agents/openai.yaml"
@@ -42,5 +42,5 @@ assert_out "claude-tracking: the skill and the file are named" \
   '^claude-tracking: \.claude/skills/only holds files that git does not track: agents/openai\.yaml$'
 
-claude_tracking_env claude-tracking-whole
+make_skills_env claude-tracking-whole
 printf 'notes\n' >"$D/repo/.claude/skills/whole/notes.md"
 run_lint "$D" claude-tracking
@@ -49,5 +49,5 @@ assert_out "claude-tracking: the directory and the file are named" \
   '^claude-tracking: \.claude/skills/whole holds files that git does not track: notes\.md$'
 
-claude_tracking_env claude-tracking-lookalike
+make_skills_env claude-tracking-lookalike
 mkdir -p "$D/repo/.claude/skills/whole-copy"
 printf -- '---\nname: whole-copy\n---\n' >"$D/repo/.claude/skills/whole-copy/SKILL.md"
@@ -57,9 +57,9 @@ assert_out "claude-tracking: the lookalike is named" '^claude-tracking: \.claude
 assert_no_out "claude-tracking: the admitted directory is not named" 'skills/whole holds'
 
-claude_tracking_env claude-tracking-no-skill-md
+make_skills_env claude-tracking-no-skill-md
 mkdir -p "$D/repo/.claude/skills/half"
 printf '!/.claude/skills/half/\n' >>"$D/repo/.gitignore"
 printf 'notes\n' >"$D/repo/.claude/skills/half/notes.md"
-claude_tracking_commit "$D/repo" "a skill directory without SKILL.md" .gitignore .claude/skills/half
+stage_and_commit "$D/repo" "a skill directory without SKILL.md" .gitignore .claude/skills/half
 run_lint "$D" claude-tracking
 assert_code "claude-tracking: an admitted directory committed with no SKILL.md" 1
@@ -67,9 +67,9 @@ assert_out "claude-tracking: the directory and SKILL.md are named" \
   '^claude-tracking: \.claude/skills/half has tracked files but no tracked SKILL\.md$'
 
-claude_tracking_env claude-tracking-forced-agent
+make_skills_env claude-tracking-forced-agent
 mkdir -p "$D/repo/.claude/agents"
 printf 'agent\n' >"$D/repo/.claude/agents/x.md"
 git -C "$D/repo" add -f -- .claude/agents/x.md
-claude_tracking_commit "$D/repo" "a forced agent"
+stage_and_commit "$D/repo" "a forced agent"
 run_lint "$D" claude-tracking
 assert_code "claude-tracking: a .claude file added with git add -f" 1
@@ -78,9 +78,9 @@ assert_out "claude-tracking: the forced file is named" \
 assert_out "claude-tracking: the fix names git rm --cached" 'git rm --cached -- \.claude/agents/x\.md'
 
-claude_tracking_env claude-tracking-forced-skill
+make_skills_env claude-tracking-forced-skill
 mkdir -p "$D/repo/.claude/skills/forced"
 printf -- '---\nname: forced\n---\n' >"$D/repo/.claude/skills/forced/SKILL.md"
 git -C "$D/repo" add -f -- .claude/skills/forced/SKILL.md
-claude_tracking_commit "$D/repo" "a forced skill"
+stage_and_commit "$D/repo" "a forced skill"
 run_lint "$D" claude-tracking
 assert_code "claude-tracking: a skill added with git add -f and no exception" 1
@@ -89,5 +89,5 @@ assert_out "claude-tracking: the forced skill file is named" \
 
 # The verdict depends on the index and the .gitignore files of the repository, not on the machine's ignore settings.
-claude_tracking_env claude-tracking-machine
+make_skills_env claude-tracking-machine
 mkdir -p "$D/repo/.claude/skills/new-skill"
 printf -- '---\nname: new-skill\n---\n' >"$D/repo/.claude/skills/new-skill/SKILL.md"
@@ -100,5 +100,5 @@ assert_out "claude-tracking: the skill is still named" '^claude-tracking: \.clau
 assert_no_out "claude-tracking: a tracked file that those lists ignore is no finding" 'CLAUDE\.md'
 
-claude_tracking_env claude-tracking-hostile
+make_skills_env claude-tracking-hostile
 mkdir -p "$D/repo/.claude/skills/new-skill"
 printf 'x\n' >"$D/repo/.claude/skills/new-skill/$(printf 'a\nclaude-tracking: forged line')"
@@ -107,5 +107,5 @@ assert_code "claude-tracking: a file name with a newline" 1
 assert_no_out "claude-tracking: the name cannot start a line of its own" '^claude-tracking: forged line'
 
-claude_tracking_env claude-tracking-all
+make_skills_env claude-tracking-all
 mkdir -p "$D/repo/.claude/skills/new-skill" "$D/repo/.claude/skills/only/agents" "$D/repo/.claude/agents"
 printf -- '---\nname: new-skill\n---\n' >"$D/repo/.claude/skills/new-skill/SKILL.md"
@@ -113,5 +113,5 @@ printf 'interface: {}\n' >"$D/repo/.claude/skills/only/agents/openai.yaml"
 printf 'agent\n' >"$D/repo/.claude/agents/x.md"
 git -C "$D/repo" add -f -- .claude/agents/x.md
-claude_tracking_commit "$D/repo" "a forced agent"
+stage_and_commit "$D/repo" "a forced agent"
 run_lint "$D" claude-tracking
 assert_code "claude-tracking: three kinds of finding in one fixture" 1
diff --git a/scripts/lint/test-skill-mapping.sh b/scripts/lint/test-skill-mapping.sh
index 5dead872..d49a55cd 100755
--- a/scripts/lint/test-skill-mapping.sh
+++ b/scripts/lint/test-skill-mapping.sh
@@ -10,14 +10,14 @@ source "$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/harness.sh"
 # ---------------------------------------------------------------------------------------------------------------------
 # Skill mapping: every tracked skill is mapped in agent_skills or listed with a reason, judged with the real git and jq on
-# the fixture repositories of the claude-tracking cases. The fixture tracks the skills whole and only.
+# the fixture repositories of make_skills_env, which track the skills whole and only.
 
 # skill_mapping_env <name>: a fresh case directory in D. The configuration maps whole for one agent (with a trailing
 # slash) and holds one global: entry, and the list names only under a reason, so the clean fixture passes.
 skill_mapping_env() {
-  claude_tracking_env "$1"
+  make_skills_env "$1"
   printf '{"agent_skills": {"gsd-executor": [".claude/skills/whole/", "global:plugin:skill"]}}\n' \
     >"$D/repo/.planning/config.json"
   printf '# The list.\n\n# Only the main session uses it.\nonly\n' >"$D/repo/governance/unmapped-skills.txt"
-  claude_tracking_commit "$D/repo" "the skill mapping inputs" .planning/config.json governance/unmapped-skills.txt
+  stage_and_commit "$D/repo" "the skill mapping inputs" .planning/config.json governance/unmapped-skills.txt
 }
 
```

</patch_rename>

## Steps of the orchestrator

Remove the row of this todo from `.planning/STATE.md`.

<threat_model>
Security: ASVS level 1, blocking threshold high.

## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| A tool call of an agent -> the governance hooks | Three of the files hold what the hooks use to ask about or deny a call |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-270101-fvr-01 | Tampering | A code line of a hook library or of a check changes unseen inside an edit of comments | medium | mitigate | The second verify command of Task 1 fails on any changed line that is no comment, and the hook tests in the full lint run every answer, with a missing and an empty library |
| T-270101-fvr-02 | Tampering | A fact that protects a reader goes with the names, such as the byte-equal copies or the source outside the linted tree | low | mitigate | The patch keeps each of them, and the first verify command of each task proves the text word for word |
| T-270101-fvr-03 | Spoofing | A missed call of `printable_path` prints no path, or a file name with a newline forges a line of the lint output | low | mitigate | The second verify command of Task 2 finds a call left behind, and test-claude-tracking.sh has the case of a file name with a newline |
| T-270101-fvr-SC | Tampering | npm/pip/cargo installs | low | accept | The plan installs nothing |
</threat_model>

<verification>
- Every verify command of both tasks ends with 0 on the last commit.
- The two commits together touch only the files of the front matter.
</verification>

<success_criteria>
- Who adds or renames a check, a hook or a lint test edits no comment of a shared file.
- A reader of a shared file learns from it what it holds, how to load it and what not to break.
- A reader of a check or a lint test sees from the name of a shared function what it does.
</success_criteria>

<output>
Create `.planning/quick/270101-fvr-the-header-comments-of-the-shared-shell-files-say-what-the-f/270101-fvr-SUMMARY.md` when done.
</output>

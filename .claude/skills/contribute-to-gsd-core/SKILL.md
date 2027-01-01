---
name: contribute-to-gsd-core
description: What work in open-gsd/gsd-core needs on top of upstream-contribution, with the gates that decide the order of the work, the rules of the target to read first, the checks with their commands, what the maintainer keeps asking for and the files that stay untouched. Use it when planning, writing, reviewing or verifying a change for open-gsd/gsd-core, and when answering a review there.
---

# Contribute to gsd-core

This skill says how work in open-gsd/gsd-core, the repository of GSD, is done. It adds what is particular to that
repository to the `upstream-contribution` skill, which holds the steps for every upstream project, and ADR-0030 says
when to load it.

Last refresh: 2026-12-27, against `c8727bc0c710ec4b194f6dbf1151afdfded70921` of `next`.

## The gates that decide the order of the work

1. **No code before the approval label.** "No code before approval." (`CONTRIBUTING.md`, section "The Issue-First
   Rule"). The label is `confirmed-bug`, `approved-enhancement` or `approved-feature` (`CONTRIBUTING.md`, section "Types
   of Contributions"). A chore, which a maintainer confirms (`CONTRIBUTING.md`, section "Proposing an ADR or PRD"),
   needs one of the three on its issue too, or its pull request is closed at once
   (`.github/workflows/auto-close-unsolicited-prs.yml`). Until the issue has the label, only the issue moves.
2. **No draft pull request.** "draft PRs are automatically closed" (`CONTRIBUTING.md`, section "Pull Request
   Guidelines"). So finish the reviews and the checks before the pull request opens.
3. **Every finding is resolved, down to a nit.** "every finding, nits included, must be resolved before approval"
   ([open-gsd/gsd-core#7103](https://github.com/open-gsd/gsd-core/pull/7103#pullrequestreview-6362958008)).
4. **No approval with a merge conflict.** "a conflicting PR cannot be approved or queued"
   ([open-gsd/gsd-core#7127](https://github.com/open-gsd/gsd-core/pull/7127#pullrequestreview-6285608359)), and CI does
   not run on one. Merge the `next` of the upstream, not of your fork, or rebase onto it as `CONTRIBUTING.md`, section
   "A conflicted PR runs no CI", shows. The maintainer accepts both: "A merge of `next` or a rebase are both fine."
   ([open-gsd/gsd-core#7675](https://github.com/open-gsd/gsd-core/pull/7675#pullrequestreview-6564648486)). A merge
   keeps the commits that reviews and replies name. Either one changes `HEAD`, so the full test suite has to pass again,
   and the self-test report of a fix has to name the new commit. Until then a review covers the conflict alone, and an
   approval that the pull request had is taken back: "A conflicting PR is never approved, so the verdict is
   request-changes and the earlier approval is withdrawn."
   ([open-gsd/gsd-core#7210](https://github.com/open-gsd/gsd-core/pull/7210#pullrequestreview-6506813128)). Many
   conflicts are in generated files only. Take either side of those. After every merge or rebase go on with section
   Checks, "After a merge of `next` or a rebase".
5. **A silent pull request is closed.** "Closing as stale: the changes requested in the 2026-12-10 review have had no
   reply or new commit for more than 5 days."
   ([open-gsd/gsd-core#7099](https://github.com/open-gsd/gsd-core/pull/7099#issuecomment-7755074174)). When the answer
   takes longer, say so in time: "A short reply is enough to keep it open if you need more time."
   ([open-gsd/gsd-core#7091](https://github.com/open-gsd/gsd-core/pull/7091#issuecomment-8061609442)).

## Read the rules of the target first

Before you plan or change anything, read these on the branch `next` of the target:

- `docs/contributor-standards.md`, whose section "AI-agent-assisted work" is the official guidance for agents, and what
  that section names: `CONTEXT.md`, the ADRs of the area and the approved scope of the issue;
- `CONTRIBUTING.md` and the template of the kind of change in `.github/PULL_REQUEST_TEMPLATE/`;
- `TESTING-STANDARDS.md` and `docs/TESTING-SUITES.md`, before the first test;
- `docs/branch-protection.md`, section "Self-test report", for a fix.

These rules win on the terms of ADR-0030 (part Pull requests). Resolving a thread needs the approval of the author, like
a push or a published text. `CONTEXT.md` has to be read in full and holds about 700 KB, so read it in parts, and share
the parts among several agents when one cannot hold them.

The project asks for no CLA and no sign-off. It has no inspection profile for IntelliJ IDEA, so the inspection step of
`upstream-contribution` does not apply. Reviews quote a `CLAUDE.md` that the repository does not contain, so take such a
rule from the review itself.

## Write an issue

`CONTRIBUTING.md` asks to fill out the form of a bug report completely. `gh` does not apply the form, so take the fields
and their choices from `.github/ISSUE_TEMPLATE/bug_report.yml` and write them by hand:

- **Each field that you fill in is a section under its label**, as in
  [open-gsd/gsd-core#7321](https://github.com/open-gsd/gsd-core/issues/7321). Only an optional field may stay out. A
  fitting choice of a dropdown stands there word for word, and a detail may follow it. Where no choice fits, use your own
  words.
- **The title is `bug(<area>):` and what goes wrong**, also as in #7321. The area is a command, an agent or another part
  of GSD. The form sets no title, but 97 of 125 recent bug reports have one of this kind (read on 2027-01-01, without
  trek-e and davdittrich, who open most).
- **`GSD Version` starts with the version that you ran.** A version that you only read follows it and is marked as read:
  "1.24.0 (published package). Also read on `next` at 3e11483dd."
  ([open-gsd/gsd-core#6943](https://github.com/open-gsd/gsd-core/issues/6943)).
- **When no real run met the problem, the report says so:** "I found this by reading. I did not run a phase."
  ([open-gsd/gsd-core#7830](https://github.com/open-gsd/gsd-core/issues/7830)). The field `Impact` then names the effect
  on a user who would meet the problem.
- **A bug close to an open epic gets an issue of its own, unless the epic lists it.** The tables in the epic and in its
  comments name the bugs that it covers. What you know about one of these goes into a comment on its issue, or on the
  epic when that issue is closed: "add any new information there"
  ([open-gsd/gsd-core#7924](https://github.com/open-gsd/gsd-core/issues/7924#issuecomment-8225964270)). When a new
  issue belongs to the epic, trek-e adds it to the tables and closes it, or keeps it open with the note "Fix it on its
  own"
  ([open-gsd/gsd-core#7855](https://github.com/open-gsd/gsd-core/issues/7855#issuecomment-8241855953)).
- **When the problem shows in another program, name the part of GSD that causes it.**
  [open-gsd/gsd-core#7777](https://github.com/open-gsd/gsd-core/issues/7777) names the parser that skips a line of
  `xcodebuild`. trek-e closed a report in which GSD has no part
  ([open-gsd/gsd-core#3366](https://github.com/open-gsd/gsd-core/issues/3366#issuecomment-5261019253)).

## Checks

Code that an agent writes gets a worktree of its own (`docs/contributor-standards.md`, section "Worktree isolation"),
and the blocks run there. They share their variables and the directory, so run them in one shell, with the Node.js of
`.nvmrc`. Commit first, because the lints and the full suite read the commits of the branch.

```bash
cd <worktree>
npm ci
git fetch <upstream remote> +next:refs/remotes/origin/next
WORK=$(mktemp -d)
BASE=$(git merge-base HEAD origin/next)
```

The lints compare the branch with `origin/next`. In the clone of a fork that is the `next` of the fork, which lags, so
the fetch points the ref at the upstream branch. With the lagging ref the changeset lint passed on a branch without a
changeset, because it found those of other changes.

So name `origin/next` as the base, never a plain `next`, which is the local branch and lags too. The exception is
`GITHUB_BASE_REF=next` below: those scripts put `origin/` in front of the name themselves.

### One test file, while you write

```bash
npm run build:lib && node --test tests/<file>.test.cjs
```

The tests load the compiled `gsd-core/bin/lib`. Without the build they pass or fail on the old code.

### After a merge of `next` or a rebase

Take these steps in this order, also when git reported no conflict:

1. **Delete each compiled file whose source is gone.** `npm run build:lib` leaves it in `gsd-core/bin/lib`, and
   `git status --short gsd-core/bin/lib` shows it as `??`. Otherwise step 3 writes it into
   `docs/INVENTORY-MANIFEST.json`.
2. **Fit your change to the new code.** Two changes can meet in a file that "merges without a textual conflict"
   ([open-gsd/gsd-core#7127](https://github.com/open-gsd/gsd-core/pull/7127#pullrequestreview-6375421141)), or `next`
   has a new list that your change belongs in. `GRAMMARS` in `src/run-context.cts` lists the flags of some workflows,
   and the full suite can pass while a new flag is missing there. A new setting needs a group in
   `src/mcp-command-policy.cts`, which `tests/mcp-command-policy.test.cjs` checks.
3. **Generate the generated files again**, with the commands of "Lint, for every change", including those for the two
   files that `npm run regen:derived` leaves out.
4. **Run the tests of both changes**, and after them every block of this section that fits the change.
   trek-e asks to "re-run lint and the affected tests"
   ([open-gsd/gsd-core#5818](https://github.com/open-gsd/gsd-core/pull/5818#pullrequestreview-5986909859)).

### Lint, for every change

```bash
npm run build:lib && npm run lint:ci
```

It takes two to three minutes. Its last part installs every runtime from the compiled `gsd-core/bin/lib`, so it needs
the build. When it reports a generated file as stale, run `npm run regen:derived` and commit what changed. That command
leaves out two generated files
([open-gsd/gsd-core#7284](https://github.com/open-gsd/gsd-core/pull/7284#pullrequestreview-6512227718)):

- `docs/CLI-SURFACE-MANIFEST.json`, which a changed verb or flag makes stale. Run `npm run build:lib` and
  `npm run gen:cli-surface-manifest` before `npm run regen:derived`: the manifest is written from the compiled registry,
  and `regen:derived` writes `docs/reference/coverage-matrix.md` from the manifest.
- `tests/fixtures/compact-content-benchmark-baseline.json`, which `npm run lint:ci` does not check either:
  `node scripts/benchmark-compact-content.cjs --check`, and `--write` when it reports a drift. The check "exits 0 even
  when the file is out of date, so read the output"
  ([open-gsd/gsd-core#5635](https://github.com/open-gsd/gsd-core/pull/5635#pullrequestreview-6513307949)).

### The language lint, for a change of English Markdown

```bash
npm run lint:ste -- --base origin/next
```

It checks each line that the branch adds, the changeset included, against `CONTRIBUTING.md`, section "Language policy".
`EXCLUDED_EXACT` and `EXCLUDED_PREFIXES` in `scripts/lint-ste.cjs` name the files that are exempt. `npm run lint:ci`
runs the same script without a base, so it checks only `commands/gsd/`. With the plain `next` it reported 1804
violations on 2026-12-31, all in lines of other changes.

### The launchers, for a change of a verb or of a test with an output path

```bash
npm run build:lib && node --test tests/launcher-registry.test.cjs
```

Since [open-gsd/gsd-core#7875](https://github.com/open-gsd/gsd-core/issues/7875) `gsd_run` writes only to the places
that `docs/explanation/security-model.md`, section "Where `gsd_run` writes", lists, and refuses a path with `..`, while
`gsd_exec` accepts every path. So a test whose output path has `..` or lies elsewhere calls the verb through `gsd_exec`,
and a test in a temporary project gets a home folder outside that project, because the temporary folders do not cover
the files of a home folder. A new word or value flag of a `gsd_run` verb is declared as a path in `src/cli-surface.cts`
or listed as no path in `tests/fixtures/launcher-not-path-inputs.json`, and the test above fails when it is neither. A
flag without a value needs neither.

### Changeset and documentation, for every change that a user sees

```bash
GITHUB_BASE_REF=next node scripts/changeset/lint.cjs
GITHUB_BASE_REF=next node scripts/lint-docs-required.cjs
GITHUB_BASE_REF=next node scripts/lint-default-flip-documentation.cjs
```

`npm run lint:ci` runs none of them. The first fails without a changeset and on `pr: 0`, so run it again once the
changeset carries the number of the pull request. The second fails when the type of the changeset asks for a change
under `docs/`. The third fails when a default changes and no document says so.

### Security scans, for every change

```bash
node scripts/check-npm-integrity.cjs
for scan in prompt-injection-scan secret-scan; do
  bash "scripts/$scan.sh" --diff origin/next || echo "$scan: exit $?"
done
bash scripts/secret-scan-lint.sh --file .secretscanignore
git diff --name-only "$BASE" -- .planning
```

Exit 66 of a scan means that the change has no file for it. The last line must print nothing, because CI refuses a
committed `.planning/`.

The base64 scan, the mutation tests, the comparison of the QA smells and the jobs for other systems and versions of
Node.js stay with CI.

### The full test suite, for the commit that goes to review

```bash
docker run --rm -v "$(git rev-parse --path-format=absolute --git-common-dir):/src.git:ro" \
  -e GSD_EMITTED_BASE="$BASE" node:24 bash -c '
    apt-get -qq update && apt-get -qq install -y jq &&
    git config --global --add safe.directory "*" && git clone -q /src.git /work && cd /work &&
    git checkout -q "$1" && npm ci && npm test
  ' bash "$(git rev-parse HEAD)" >"$WORK/suite.log" 2>&1
echo "exit $?"
awk '/^# (tests|pass|fail|skipped) / {sum[$2] += $3} END {for (name in sum) print name, sum[name]}' "$WORK/suite.log"
```

The checklists of the templates for a fix, an enhancement and a feature ask for a passing `npm test`, and the self-test
report of a fix names the last commit.

It takes about half an hour. It runs in a container because on macOS some tests fail on `next` as well (UP-0022). The
container makes its own clone of the last commit, from the git directory that the worktrees of a clone share, so that
clone has to lie under the home directory, which colima shares. It installs `jq`, which the image lacks: without it
`tests/executor-prompt-stdin.integration.test.cjs` fails with `jq: command not found` (UP-0036, 2026-12-26).

Two halves side by side took about half the time on 2026-12-26: `npm test -- --shard 1/2` in one container and
`npm test -- --shard 2/2` in another, each with its own half of the processors (`--cpuset-cpus`). When a test of
`tests/stall-leftovers.test.cjs` fails that way, run its half again alone, because that test is unstable on busy
processors (UP-0036, 2026-12-26).

`GSD_EMITTED_BASE` is the base commit, as in the `test.yml` of the project. The emitted-attribution gate
(`differential attribution over the real tree`) measures the commits between that base and `HEAD`. Without the variable
it falls back to the refs `upstream/next`, `origin/next` and `next` of the clone, and when those lag it counts commits
that are not part of the branch. Reason: UP-0025, whose first container run failed that test because the `next` and
`origin/next` of the clone pointed at an older commit, and the rerun with the variable passed.

The same gate fails when a workflow or agent file grows and no commit of the branch says why. `CONTRIBUTING.md`, section
"Editing shipped content", has the commit trailer for it. The test alone takes about a minute and a half, so run it
before the container:

```bash
npm run build:lib && GSD_EMITTED_BASE="$BASE" node --test tests/emitted-attribution.test.cjs
```

### Coverage, for a change of code or tests

```bash
npm run build:lib
npx c8 --reporter lcovonly --reports-dir "$WORK/lcov" --temp-directory "$WORK/c8" \
  --include 'gsd-core/bin/lib/<module>.cjs' node --test tests/<file>.test.cjs
awk -F'[:,]' '/^SF/ {file = $2} /^DA/ && $3 == 0 {print file ":" $2} /^BRDA/ && $5 == 0 {print file ":" $2 " branch"}
  END {if (!file) print "no test loads the module"}' "$WORK/lcov/lcov.info"
```

Give it every test file that covers the module. It prints the lines and branches of the compiled module that no test
runs, so look for those of the change among them. For a change under `scripts/`, include the script instead. The limits
of CI are in `test:coverage:report` and `test:coverage:scripts-floor` of `package.json` and in
`scripts/check-coverage-gate.cjs`.

### The package, for a change of `package.json` or the hooks

```bash
npm run build:hooks
node scripts/release-tarball-smoke.cjs --json
```

The second line packs the checkout and installs it below a temporary directory, so it leaves the GSD of this machine
alone.

### The plugin manifest, for a change of the plugin files

```bash
node scripts/run-tests.cjs --files plugin-manifest.test.cjs
```

It needs `claude` on the `PATH`, which the container of the full suite lacks.

### The open pull request, after every push and every edit of its body

```bash
gh pr view <number> --repo open-gsd/gsd-core --json mergeable,closingIssuesReferences \
  --jq '{mergeable, closes: [.closingIssuesReferences[].number]}'
```

`mergeable` shows a conflict with `next`, and `closes` must name the approved issue alone.

## How people write there

Read on 2026-12-27 in the files, in recently merged pull requests and in the conversations on them.

There is no human style to imitate here, because gsd-core is an AI-native project. The recent
reviews of trek-e are marked "AI-assisted review by @trek-e"
([open-gsd/gsd-core#7207](https://github.com/open-gsd/gsd-core/pull/7207#issuecomment-7983825677)), most commits name
Claude as co-author, and the project says "AI assistance is appropriate for every contribution type."
([`contributor-standards.md`](https://github.com/open-gsd/gsd-core/blob/c8727bc0c710ec4b194f6dbf1151afdfded70921/docs/contributor-standards.md#L174)).
So a text follows the rules and the templates of the project, and it is clear and holds nothing superfluous, as every
text of ours. The points below are what a writer needs beyond that.

### The description of a pull request

- **It follows the template, and the counts of test runs stay in the self-test report.** Under `How I verified the fix`
  the template asks for the manual steps or the test that proves the fix. Since 25 December trek-e gives counts in the
  description too ([open-gsd/gsd-core#7499](https://github.com/open-gsd/gsd-core/pull/7499)). Ours do not.
- **It says which ADR or which section of the standards the change follows**, as `docs/contributor-standards.md`,
  section "Pre-work requirements", asks. The template has no place for it.
- **What a reviewer would not expect, a limit included, gets a heading of its own.** The template does not have it:
  `Behavior to know when reviewing`, before `Testing`
  ([open-gsd/gsd-core#7499](https://github.com/open-gsd/gsd-core/pull/7499)).

### A comment or an answer to a review

- **One comment answers the whole review**, because a thread is closed without a reply
  (`docs/contributor-standards.md`, section "CR-loop discipline").
- **Each finding gets a point under the name that the review gave it**, such as Minor 1. The point says what is true now
  ([open-gsd/gsd-core#7092](https://github.com/open-gsd/gsd-core/pull/7092#issuecomment-7607541990)), or why the finding
  stays: "maintainer decision, left as is. Renaming the branch would close the PR."
  ([open-gsd/gsd-core#5454](https://github.com/open-gsd/gsd-core/pull/5454#issuecomment-6315572542)).
- **The comment is short, because that is clearer.** Many answers there retell every finding, commit and test run. Ours
  do not.

### What a patch writes into the files

`docs/contributor-standards.md`, section "Contributor requirements", decides which words a comment and a test use, and
`CONTRIBUTING.md`, section "Code Style", the subject of a commit. A subject keeps to its 72 characters unless it would
lose its meaning, and to its imperative mood, although most recent subjects there state the result. Practice adds:

- **Most functions have a JSDoc, also those that are not exported.** In new code it says only what holds: "A phase id
  with no leading zeros: two spellings that differ by padding only write the same id."
  ([`state-transition.cts`](https://github.com/open-gsd/gsd-core/blob/c8727bc0c710ec4b194f6dbf1151afdfded70921/src/state-transition.cts#L2087)).
- **A comment gives the reason, and names the issue when the behaviour comes from one, often at the start.** "#7107:
  fallback texts written by earlier versions; `--auto` still treats them as unedited."
  ([`profile-output.cts`](https://github.com/open-gsd/gsd-core/blob/c8727bc0c710ec4b194f6dbf1151afdfded70921/src/profile-output.cts#L292)).
- **The name of a test holds the case and the result.** A set of rows for one issue may name it: "#7461 row 2: header
  layout, begin-phase -> both header lines and both keys move"
  ([`state.test.cjs`](https://github.com/open-gsd/gsd-core/blob/c8727bc0c710ec4b194f6dbf1151afdfded70921/tests/state.test.cjs#L32547)).
- **The merge joins the messages of all commits into one, so each of them stays.** For a fix, the text below the subject
  says what a user met
  ([`fa6d574`](https://github.com/open-gsd/gsd-core/commit/fa6d574f4818494f73faf01da4a80413ca32e754)).

### A text of the documentation

`CONTRIBUTING.md`, section "Documentation Updates — Update the Relevant Docs", names the pages for each kind of change
and what is generated from what, and `docs/README.md` sorts the pages into tutorials, how-to guides, reference and
explanation. Practice adds:

- **A fact stands on one page.** Reference states it, the reason goes to `docs/explanation/`, the steps go to
  `docs/how-to/`, and the other pages link it
  ([open-gsd/gsd-core#6882](https://github.com/open-gsd/gsd-core/pull/6882)).
- **A changed behaviour rewrites the text where it stands**, and leaves no trace of the old one
  ([open-gsd/gsd-core#7477](https://github.com/open-gsd/gsd-core/pull/7477)).
- **Only a task of its own gets a new how-to page, with its line in `docs/README.md`.** The page opens with the goal and
  the prerequisites, or says when to use it. Numbered steps follow, each with its command and what to look for in the
  output
  ([`resolve-an-ambiguous-phase-number.md`](https://github.com/open-gsd/gsd-core/blob/c8727bc0c710ec4b194f6dbf1151afdfded70921/docs/how-to/resolve-an-ambiguous-phase-number.md)).
- **A changeset ends with the number of the issue**
  ([`7460-advance-plan-from-plan-files.md`](https://github.com/open-gsd/gsd-core/blob/c8727bc0c710ec4b194f6dbf1151afdfded70921/.changeset/7460-advance-plan-from-plan-files.md)).

## What the maintainer keeps asking for

trek-e reviews the pull requests, and the findings stand in the body of each review. They were read up to 2026-12-27.

- **Bring every text up to the last commit.** That is the pull request body, the changeset, the documentation with its
  translations, the entry of `CONTEXT.md` that the change makes wrong, and the comments near the change. "the PR body
  describes an earlier version of the change"
  ([open-gsd/gsd-core#7127](https://github.com/open-gsd/gsd-core/pull/7127#pullrequestreview-6474752633)). "comments now
  contradict the code"
  ([open-gsd/gsd-core#7424](https://github.com/open-gsd/gsd-core/pull/7424#pullrequestreview-6500975175)).
- **Write each rule once.** "`detectManualEdit` re-derives the write's normalization rather than sharing it"
  ([open-gsd/gsd-core#7103](https://github.com/open-gsd/gsd-core/pull/7103#pullrequestreview-6286092738)). "copies
  `loadReleaseMapFile`"
  ([open-gsd/gsd-core#7213](https://github.com/open-gsd/gsd-core/pull/7213#pullrequestreview-6362961597)).
- **Put code into the module that owns its subject, and a test into the file that its suite asks for.** `CONTEXT.md`,
  section "Glossary — Domain modules and seams", says what each module owns, and a new module gets an entry there
  (`docs/contributor-standards.md`, section "CONTEXT.md"). `docs/TESTING-SUITES.md`, sections "How to place a new test"
  and "Regression tests", and `TESTING-STANDARDS.md`, section "In-process CLI tests: the rules", decide the file of a
  test. On tests that start a real shell: "they belong in `tests/gsd-quick-batch-modes.process.test.cjs`"
  ([open-gsd/gsd-core#6653](https://github.com/open-gsd/gsd-core/pull/6653#pullrequestreview-6052268279)).
- **Write tests that can fail, and mark those that pass on the base with `(control)`.** "the new blocked-section test
  cannot fail"
  ([open-gsd/gsd-core#6246](https://github.com/open-gsd/gsd-core/pull/6246#pullrequestreview-6478658747)). "some rows
  that pass on the base are not labelled `(control)`"
  ([open-gsd/gsd-core#7211](https://github.com/open-gsd/gsd-core/pull/7211#pullrequestreview-6489424775)).
- **Give a parser or a sanitizer a property test, through `tests/helpers/fast-check-setup.cjs`.** "no property test for
  the cell sanitizer"
  ([open-gsd/gsd-core#7075](https://github.com/open-gsd/gsd-core/pull/7075#pullrequestreview-6215028735)). "property
  tests bypass the shared fast-check setup"
  ([open-gsd/gsd-core#6421](https://github.com/open-gsd/gsd-core/pull/6421#pullrequestreview-6223149128)).
- **Keep closing keywords away from every other issue.** "merging this PR closes #7040 without fixing it"
  ([open-gsd/gsd-core#7127](https://github.com/open-gsd/gsd-core/pull/7127#pullrequestreview-6362958218)). "uses a
  GitHub closing keyword"
  ([open-gsd/gsd-core#7194](https://github.com/open-gsd/gsd-core/pull/7194#pullrequestreview-6362959478)).
- **Renew the self-test report of a fix after the last push.** "the `Self-test report` check fails because the report
  names an old commit"
  ([open-gsd/gsd-core#5550](https://github.com/open-gsd/gsd-core/pull/5550#pullrequestreview-6499626084)). "the full
  suite must have passed, with at least one passing test and no failures"
  ([open-gsd/gsd-core#7211](https://github.com/open-gsd/gsd-core/pull/7211#pullrequestreview-6362961035)).

## Never touch

- `CHANGELOG.md`, which the release writes from the changesets (`CONTRIBUTING.md`, section "CHANGELOG Entries").
- A new ADR file in the pull request of another change, because the maintainer owns the ADRs
  (`docs/contributor-standards.md`, section "Governance"). An ADR gets its file only through an approved issue and a
  pull request of its own (`CONTRIBUTING.md`, section "Proposing an ADR or PRD").
- A pushed commit, when you fix a finding of a review: never amend it, make a new one (`docs/contributor-standards.md`,
  section "CR-loop discipline"). The rebase of gate 4 is not such a fix.

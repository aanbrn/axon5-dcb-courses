---
name: contribute-to-axoniq
description: What work in a repository of the AxonIQ organisation needs on top of upstream-contribution, with the rules of the target to read first, the official skill for each kind of work, the CLA, the checks with their commands, what the maintainers keep asking for and the release notes that stay untouched. Use it when planning, writing, reviewing or verifying a change for AxonIQ/AxonFramework or another AxonIQ repository, and when answering a review there.
---

# Contribute to AxonIQ

This skill says how work in a repository of the AxonIQ organisation is done. It adds what is particular to these
repositories to the `upstream-contribution` skill, which holds the steps for every upstream project, and ADR-0030 says
when to load it.

Last refresh: 2026-12-26, against `8f1497e83b3a1419d26878fb749f31700563121b` of `main` of AxonIQ/AxonFramework and the
review comments up to 2026-12-25.

## Read the rules of the target first

Before you plan or change anything, read these in the clone of the target:

- every `AGENTS.md` from the root down to each changed directory;
- `.claude/rules/`, `.editorconfig` and `CONTRIBUTING.md`;
- the skill in `.claude/skills/` that covers the change, if there is one;
- `docs/_samples/README.md`, for a change to a sample;
- the neighbouring files of the change, which show on which page or in which package a subject belongs.

These rules win on the terms of ADR-0030 (part Pull requests), over the plugin of the next section too. When a rule
names a file that is gone, the tree decides: `docs/changes-to-process.md` was removed, but the plugin and
`docs/AGENTS.md` still ask to update it. The plugin also shows Java samples inline, while Axon keeps them in the
`examples` directories of the guide, which `docs/_samples` compiles.

## Load the official skill

The plugin `axoniq-framework-contribution` (ADR-0014) has one skill for each kind of work:

| Work                              | Skill                                   |
| --------------------------------- | --------------------------------------- |
| Code and tests                    | `axoniq-framework-contribute-code`      |
| Documentation                     | `axoniq-framework-contribute-docs`      |
| Review of a change                | `axoniq-framework-contribute-review`    |
| Review comments on a pull request | `axoniq-framework-contribute-pr-comments` |

The skills load only where the plugin is installed. The approval gate of ADR-0030 and the steps of
`upstream-contribution` win over every step of them that posts, commits or pushes.

## Write an issue

Start an issue from the target's own skill, `.claude/skills/issue-from-notes`, which picks the template and says how to
fill it. Add what the maintainers judge its priority by:

- **Who hits the problem, when and how often, in an application and not in a unit test.** "an actual **user application
  example** where you hit this"
  ([AxonIQ/AxonFramework#5379](https://github.com/AxonIQ/AxonFramework/issues/5379#issuecomment-7477640398)). "details
  on **when** a user would hit this problem"
  ([AxonIQ/AxonFramework#5379](https://github.com/AxonIQ/AxonFramework/issues/5379#issuecomment-7478500009)).
- **A workaround, even when it weakens the case.** "Given the extremely easy work around and the slim scope, I have
  marked this as a prio 4."
  ([AxonIQ/AxonFramework#5421](https://github.com/AxonIQ/AxonFramework/issues/5421#issuecomment-8026038696)).

How much each section holds follows from the problem, as the detail tree of `writing-for-readers` says. In the
enhancement example of that skill the description explains the case, and the current and the wanted behaviour take one
sentence each. For a complex problem the maintainers give every section its own material: what happens today stands
under Current Behaviour and the options under Wanted Behaviour, as in
[AxonIQ/AxonFramework#5311](https://github.com/AxonIQ/AxonFramework/issues/5311).

## The CLA

AxonIQ merges a pull request only with a signed Contributor License Agreement (CLA). The CLA bot comments on the pull
request.

## Checks

The commands are those of AxonIQ/AxonFramework. For another repository of the organisation, take them from its build
and its workflows. The blocks share their variables and the directory, so run them in one shell. Stage a new file first,
because `git diff` does not show an untracked one.

```bash
VALE=$(mise which vale) # in this repository
cd <clone>
WORK=$(mktemp -d)
BASE=$(git merge-base HEAD <upstream remote>/main)
git diff --name-only --diff-filter=d "$BASE" >"$WORK/changed"
```

### Line length, for every change

The block prints each added line that is longer than the limit of `.editorconfig`:

```bash
MAX=$(sed -n '/^\[\*\]$/,/^\[/s/^max_line_length *= *//p' .editorconfig)
git diff --no-prefix -U0 "$BASE" -- '*.java' '*.kt' '*.adoc' | perl -CS -sne '
  if (/^diff --git /) { $header = 1 }
  elsif ($header && /^\+\+\+ (.*)/) { $file = $1 }
  elsif (/^@@ \S+ \+(\d+)/) { $header = 0; $line = $1 }
  elsif (!$header && /^\+(.*)/) { print "$file:$line: ", length($1), "\n" if length($1) > $max; $line++ }' -- -max="$MAX"
```

In Java and Kotlin every hit is a finding. In AsciiDoc the neighbouring lines decide, because a table row or a URL that
cannot break may stay.

### Formatter, for every change

The formatter runs on copies of the changed files, and the diff shows what it would change. It needs its own
`idea.properties`, because a running IDE otherwise stops it with "Only one instance of IDEA can be run at a time."

```bash
mkdir -p "$WORK/tree" "$WORK/idea/plugins"
{ echo .editorconfig; grep -E '\.(java|kt|adoc)$' "$WORK/changed"; } | tar -cf - -T - | tar -xf - -C "$WORK/tree"
cp -R "$WORK/tree" "$WORK/before"
cp -R "<IDEA configuration directory>/plugins/asciidoctor-intellij-plugin" "$WORK/idea/plugins/"
for dir in config system log plugins; do echo "idea.$dir.path=$WORK/idea/$dir"; done >"$WORK/idea.properties"
IDEA_PROPERTIES="$WORK/idea.properties" "<IntelliJ IDEA app>/Contents/bin/format.sh" \
  -s axon_code_style.xml -r -m '*.java,*.kt,*.adoc' "$WORK/tree"
diff -ru "$WORK/before" "$WORK/tree"
```

It finds wrong indentation and spacing, missing braces, a misaligned call chain and two AsciiDoc sentences on one line.
It leaves some lines over the limit alone and imports in a wrong order, and it can join an AsciiDoc heading to the list
below it, so read its diff and never copy its result back.

### Javadoc, when a public or protected API changes

```bash
./mvnw -q -B -ntp -pl <module> -am compile dependency:build-classpath -Dmdep.outputFile=target/doclint.cp
javac -Xdoclint:all/protected -proc:none -implicit:none -d "$WORK/doclint" \
  -cp "<module>/target/classes:$(cat <module>/target/doclint.cp)" \
  $(grep '^<module>/src/main/java/.*\.java$' "$WORK/changed")
```

Fix every warning on a line that the change adds. Without `<module>/target/classes` first on the class path, `javac`
does not find the classes of the module itself.

### Samples of the guide, when a page, a sample or an API that a sample uses changes

```bash
./mvnw -q -B -ntp -pl docs/_samples -am test-compile
```

### Tests of the module

```bash
./mvnw -B -ntp -pl <module> -am -Dtest='<package path>/**' -Dsurefire.failIfNoSpecifiedTests=false test
```

Keep `-am`. Without it the sibling modules come from the local Maven repository, perhaps built from another branch.

### The guide, for a change of documentation

```bash
cd docs/_playbook
npm ci --ignore-scripts
PATH="$(dirname "$VALE"):$PATH" npx antora playbook.yaml >"$WORK/antora.log" 2>&1
awk '/\.html/ && !/^\{/ {page = $0} $2 == "error" {print page; print}' "$WORK/antora.log"
```

The verdict is the errors on the changed pages, not the exit status, which errors on untouched pages also make non-zero.
`docs/README.md` of Axon Framework says how to preview the pages in a browser.

### Inspection

The inspection step of `upstream-contribution` takes the profile `.idea/inspectionProfiles/Project_Default.xml`.

## What the maintainers keep asking for

- **Write only what a user needs.** "The section is long for what a user needs"
  ([AxonIQ/AxonFramework#5387](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r4955431046)). "We have not
  been in the habit of writing prose for bug fixes and I don't think we should start with that today."
  ([AxonIQ/AxonFramework#5392](https://github.com/AxonIQ/AxonFramework/pull/5392#discussion_r5044199123)).
- **Guard only against what a user can meet.** "I don't think users can reach this."
  ([AxonIQ/AxonFramework#5406](https://github.com/AxonIQ/AxonFramework/pull/5406#discussion_r4931939724)). "Chances are
  extremely slim users would ever customize the `UnitOfWorkFactory` themselves"
  ([AxonIQ/AxonFramework#5302](https://github.com/AxonIQ/AxonFramework/pull/5302#discussion_r5043783852)).
- **Write each piece of logic once.** "Seems a bit double to do that check again here."
  ([AxonIQ/AxonFramework#5332](https://github.com/AxonIQ/AxonFramework/pull/5332#discussion_r4978429150)). "two maps
  with the same keys, kept in sync by hand"
  ([AxonIQ/AxonFramework#5392](https://github.com/AxonIQ/AxonFramework/pull/5392#discussion_r4966573119)).
- **Announce every change of behaviour, and have the reason ready.** "This is a behavior change too."
  ([AxonIQ/AxonFramework#5302](https://github.com/AxonIQ/AxonFramework/pull/5302#discussion_r5010211237)). "Why decide
  to break behavior" ([AxonIQ/AxonFramework#5332](https://github.com/AxonIQ/AxonFramework/pull/5332#discussion_r4978339724)).

## Leave the release notes to the maintainers

Leave `docs/reference-guide/modules/release-notes/` and `.github/release-notes.yml` alone, even when the review skill of
the plugin asks for a change there. In practice the maintainers write the release notes themselves, mostly in a pull
request of their own for each release, such as
[AxonIQ/AxonFramework#5389](https://github.com/AxonIQ/AxonFramework/pull/5389). Name a change of behaviour in the pull
request body instead, and add a line to the release notes only when a maintainer asks for it.

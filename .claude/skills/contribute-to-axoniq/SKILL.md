---
name: contribute-to-axoniq
description: What work in a repository of the AxonIQ organisation needs on top of upstream-contribution, with the rules of the target to read first, the official skill for each kind of work, the CLA, the checks with their commands, what the maintainers keep asking for and the release notes that stay untouched. Use it when planning, writing, reviewing or verifying a change for AxonIQ/AxonFramework or another AxonIQ repository, and when answering a review there.
---

# Contribute to AxonIQ

This skill says how work in a repository of the AxonIQ organisation is done. It adds what is particular to these
repositories to the `upstream-contribution` skill, which holds the steps for every upstream project, and ADR-0030 says
when to load it.

Last refresh: 2026-12-29, against `cb1a4df1a13322c344cf83d85ef50cc1c6feae0f` of `main` of AxonIQ/AxonFramework.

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

How much each section holds follows from the problem. In the enhancement example of `issue-from-notes` the description
explains the case, and the current and the wanted behaviour take one sentence each. For a complex problem the
maintainers mostly give every section its own material: what happens today stands under Current Behaviour and the
options under Wanted Behaviour, as in
[AxonIQ/AxonFramework#5311](https://github.com/AxonIQ/AxonFramework/issues/5311).

Without push access the REST API silently drops the type of an issue, so a maintainer has to set it, as for
[AxonIQ/AxonFramework#5446](https://github.com/AxonIQ/AxonFramework/issues/5446).

## How people write there

Read on 2026-12-27 in the files of AxonIQ/AxonFramework, in recently merged pull requests and in the conversations on
them. The authors write in different ways, so there is no single style. The declared rules come first, and for the style
follow the main maintainers: abuijze for a fix inside the framework, who opens with what goes wrong for the one who uses
the component, and smcvb for a small change or a page of the guide.

### The title of a pull request

A title is the issue number in brackets, then a sentence that starts with a verb, with names from the code in backticks:
"[#5328] Add `AnnotationBasedKotlinTagResolver` for Kotlin `value` class tag resolution". Without an issue the brackets
go. In December 2026 smcvb renamed pull requests of others to this form, such as
[#5384](https://github.com/AxonIQ/AxonFramework/pull/5384), [#5387](https://github.com/AxonIQ/AxonFramework/pull/5387)
and [#5423](https://github.com/AxonIQ/AxonFramework/pull/5423).

### The description of a pull request

- **abuijze tells the symptom, then the cause, then the change.** "A pooled streaming event processor could claim a
  segment again while it was still releasing it." The cause follows in prose. What behaves differently now can be a list
  after the word "Changes:", as there ([AxonIQ/AxonFramework#5318](https://github.com/AxonIQ/AxonFramework/pull/5318)).
- **smcvb tells the change, then what happened without it.** "This PR ensures we keep the `routingKey` and `priority`
  variables", then "Without this change, we only copied the base message fields", and at the end "By doing the above,
  this PR resolves #5341." ([AxonIQ/AxonFramework#5342](https://github.com/AxonIQ/AxonFramework/pull/5342)).
- **The text names the older branches that the fix concerns.** "The bug is also present on 5.3.x and 5.4.x"
  ([AxonIQ/AxonFramework#5318](https://github.com/AxonIQ/AxonFramework/pull/5318)). smcvb often does so. For a fix of
  abuijze the maintainers mostly ask for the backport in a comment to the bot instead.
- **Most descriptions have no headings.** smcvb hardly ever uses them. abuijze has them in one description of three,
  such as Problem and Solution ([AxonIQ/AxonFramework#5175](https://github.com/AxonIQ/AxonFramework/pull/5175)), and not
  in the latest ones.
- **The reason and the place where the problem surfaced belong to it.** A reviewer asks for the reason when it is
  missing: "The description says what changes, but not why."
  ([AxonIQ/AxonFramework#5396](https://github.com/AxonIQ/AxonFramework/pull/5396#issuecomment-7774277091)).
- **Tests are mentioned in passing, if at all.** "Tests have been added validating the behavior"
  ([AxonIQ/AxonFramework#5302](https://github.com/AxonIQ/AxonFramework/pull/5302)). Some by abuijze count the passed
  tests. Do not imitate that, because most descriptions do without.
- **Left out:** an FAQ, tables and diagrams, which are the way of one author only. The "Summary by CodeRabbit" below
  many descriptions comes from the bot ([AxonIQ/AxonFramework#5342](https://github.com/AxonIQ/AxonFramework/pull/5342)).

### A comment or an answer to a review

- **The first word is the answer, and the commit or the change follows**, in an informal tone. "Good catch. It now takes
  one snapshot of `activeThreads` per log statement"
  ([AxonIQ/AxonFramework#5310](https://github.com/AxonIQ/AxonFramework/pull/5310#discussion_r4644980784)).
- **What was not done stands in the same answer, with its reason.** "I left the sleep in `TimeoutUnitOfWorkFactoryTest`,
  since there it is the unrelated work itself, not a wait."
  ([AxonIQ/AxonFramework#5310](https://github.com/AxonIQ/AxonFramework/pull/5310#discussion_r4644981081)).
- **Disagreement gives the reason from the design, and says what the reviewer is right about when there is something.**
  "Shutdown has to go on regardless", and later "You are right that it should not disappear silently, though"
  ([AxonIQ/AxonFramework#5337](https://github.com/AxonIQ/AxonFramework/pull/5337#discussion_r4720253779)).
- **After a large round one comment says what the pull request is now**
  ([AxonIQ/AxonFramework#5318](https://github.com/AxonIQ/AxonFramework/pull/5318#issuecomment-7160435814)).
- **Left out:** test runs and tables of measurements. smcvb answered a comment with such a table "Frankly, this comment
  was hard to digest"
  ([AxonIQ/AxonFramework#5302](https://github.com/AxonIQ/AxonFramework/pull/5302#discussion_r5003309611)).

### What a patch writes into the files

`AGENTS.md` decides the form of Javadoc (section "Javadoc Guidelines"), of tests (section "Test Guidelines") and of
commits (section "Commit Guidelines"), and `.claude/rules/javadoc-no-spec-references.md` what a Javadoc never names.
Practice adds:

- **The Javadoc of a class says what the class does and how it is used. Most private methods have none.** In
  `AnnotationBasedTagResolver` the only one stands where the name does not tell the rule, "Return the given {@code
  member}'s name.", and explains what is stripped off
  ([`AnnotationBasedTagResolver.java`](https://github.com/AxonIQ/AxonFramework/blob/8f1497e83b3a1419d26878fb749f31700563121b/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java#L211-L229)).
- **The members of a class stand in the order of `axon_code_style.xml`.** Nothing enforces it, and public static
  factories mostly stand before the overriding methods (in 71 of 79 classes on 2026-12-28).
- **A comment in a method says why, without the number of an issue.** "Readers are bounded by this position, so they see
  either none of the batch or all of it, never a prefix."
  ([`InMemoryEventStorageEngine.java`](https://github.com/AxonIQ/AxonFramework/blob/8f1497e83b3a1419d26878fb749f31700563121b/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/inmemory/InMemoryEventStorageEngine.java#L161-L162)).
- **The merge keeps every commit, so each message stays in the history.** For a fix, follow abuijze, whose text below
  the subject mostly says what happened before and then what the commit does about it: "Assert on the exception type
  instead." ([`61e89c7`](https://github.com/AxonIQ/AxonFramework/commit/61e89c7360fa4b1426308c798c21e2d13cedfc13)). Many
  commits leave out the issue number that `AGENTS.md` asks for. Ours have it.

### A text of the documentation

`docs/AGENTS.md`, section "Writing Style", decides the voice and the wording, and the skill
`axoniq-framework-contribute-docs` the layout of a module, its navigation and a page. Practice adds:

- **A page opens with what happens, and not with what the page is about.** "Before invoking a command handler on an
  entity, Axon resolves the identifier of the entity instance the command targets."
  ([`entity-id-resolution.adoc`](https://github.com/AxonIQ/AxonFramework/blob/8f1497e83b3a1419d26878fb749f31700563121b/docs/reference-guide/modules/commands/pages/entities/entity-id-resolution.adoc#L5-L13)).
- **A sentence that ends in a colon introduces a sample, and what follows from it comes after.** "When the same tag
  occurs in many events, you can define your own annotation and meta-annotate it with `@EventTag`:"
  ([`event-publishing.adoc`](https://github.com/AxonIQ/AxonFramework/blob/8f1497e83b3a1419d26878fb749f31700563121b/docs/reference-guide/modules/events/pages/event-publishing.adoc#L242-L254)).
  A `NOTE` holds a trap or a distinction.
- **A feature extends the section on its subject**
  ([AxonIQ/AxonFramework#5172](https://github.com/AxonIQ/AxonFramework/pull/5172)). One that readers meet on several
  pages gets one section with an anchor, and those pages link it
  ([AxonIQ/AxonFramework#5153](https://github.com/AxonIQ/AxonFramework/pull/5153)). A subject with several sections gets
  a page of its own, with its line in `partials/nav.adoc`
  ([AxonIQ/AxonFramework#5219](https://github.com/AxonIQ/AxonFramework/pull/5219)).
- **A Spring property goes to `configuration/pages/spring.adoc`**
  ([AxonIQ/AxonFramework#5302](https://github.com/AxonIQ/AxonFramework/pull/5302)), and what differs from Axon Framework
  4 to the page of its subject in `migration/pages/paths/`
  ([AxonIQ/AxonFramework#5057](https://github.com/AxonIQ/AxonFramework/pull/5057)). The other pages hardly name version
  4.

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

Fix every warning on a line that the change adds, apart from the kinds of the section "Findings of the Javadoc check and
the inspection that may stay". Without `<module>/target/classes` first on the class path, `javac` does not find the
classes of the module itself.

### Samples of the guide, when a page, a sample or an API that a sample uses changes

```bash
./mvnw -q -B -ntp -pl docs/_samples -am test-compile
```

### Tests of the module

```bash
./mvnw -B -ntp -pl <module> -am -Dtest='<package path>/**' -Dsurefire.failIfNoSpecifiedTests=false test
```

Keep `-am`. Without it the sibling modules come from the local Maven repository, perhaps built from another branch.

### Coverage, for a change of code or tests

```bash
./mvnw -B -ntp -Dcoverage -pl <module> -am -Dtest='<package path>/**' -Dsurefire.failIfNoSpecifiedTests=false \
  test org.jacoco:jacoco-maven-plugin:report -Djacoco.dataFile=target/jacoco-ut.exec
python3 -I "$WORK/uncovered.py" "$BASE" $(find . -path '*/target/site/jacoco/jacoco.xml')
```

`uncovered.py` is the script of `upstream-contribution`, section "Checks before every push and every text". Only the
profile `coverage` measures: without `-Dcoverage` the build replaces the setting that JaCoCo needs. CI does not measure,
because its builds run with `-Djacoco.skip=true`.

### The full build, for a change of code or tests

```bash
JAVA_HOME=<home of JDK 21> ./mvnw -B -U -ntp -Pintegration-test -Djacoco.skip=true clean verify \
  -Dsurefire.rerunFailingTestsCount=5 -Dfailsafe.rerunFailingTestsCount=5 -Dparallel=classes -DthreadCount=1 \
  -DforkCount=2 >"$WORK/build.log" 2>&1
echo "exit $?"
grep -A4 '^\[WARNING\] Flakes' "$WORK/build.log"
```

This is the command of `pullrequest.yml`. It needs Docker for the integration tests and took nine minutes. The last line
shows each test that failed first and passed when it ran again. Find out whether the change causes it.

CI also runs this build on JDK 25, all examples, and the versions of Spring Boot. These stay with CI, apart from the
next block.

### One module, for a change under `examples/` or `extensions/spring/`

Run it for each example that changes. For a change under `extensions/spring/`, run it for each entry of the matrix in
`.github/workflows/spring-boot-compatibility.yml`: its module lies in
`extensions/spring/spring-boot-compatibility-tests/`, and the last command gets `-Dspring.boot.version=<version>`:

```bash
MVN=(./mvnw -B -ntp "-Dmaven.repo.local=<a copy of ~/.m2/repository>" -Pexamples,spring-boot-compatibility)
"${MVN[@]}" -pl <module> -am install -DskipTests
"${MVN[@]}" -pl <module> verify
```

`install` writes the modules of the branch into the Maven repository, where builds of other branches would find them, so
each pull request gets a copy of its own (`cp -Rc` on macOS takes no extra space), which stays until the clean-up after
it. Version 4.1.0 of Spring Boot fails and is expected to, as the comment in the matrix says.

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

`upstream-contribution`, section "Inspection of a patch", takes the profile
`.idea/inspectionProfiles/Project_Default.xml`.

With the Maven Wrapper 3.10.3 of `main` the run hangs in "Project configuration", because the IDEA 2026.3.1 in the image
cannot import such a project ([IDEA-397101](https://youtrack.jetbrains.com/issue/IDEA-397101)). So the base and the
patch both get Maven 3.10.2 in the copy, `$BASE` becomes the first of the two commits, and the probe goes into the
second:

```bash
PATCH=$(git rev-parse HEAD) # in the clone
cd "$RUN/project"
git checkout --detach "$BASE"
sed -i '' 's/3\.10\.3/3.10.2/g' .mvn/wrapper/maven-wrapper.properties
git commit -am "Base with Maven 3.10.2"
BASE=$(git rev-parse HEAD)
git read-tree -u --reset "$PATCH"
git checkout "$BASE" -- .mvn/wrapper/maven-wrapper.properties
```

Drop this workaround when the image in `qodana.yaml` holds IDEA 2026.3.2, which has the fix.

### Findings of the Javadoc check and the inspection that may stay

These kinds stay without a new question to the author, who decided so on 2026-12-29 after accepting them on
AxonIQ/AxonFramework#5338, #5387 and #5437:

- a class, method or variable of a sample of the guide that is unused or has no Javadoc;
- a test class or member that is unused, because only reflection reads it, and its unusual name;
- a parameter or a result of a test helper that always has the same value;
- a missing `@param` on a constructor of a record whose own Javadoc describes the parameters;
- a default constructor without a comment, when the neighbouring classes have none either.

The approval message still lists them by kind. Fix every other finding, or show it to the author.

## What the maintainers keep asking for

smcvb, MateuszNaKodach, schananas and hatzlj review the pull requests. Their reviews were read up to 2026-12-28.

### The code

- **Guard only against what a user can meet.** "I don't think users can reach this."
  ([AxonIQ/AxonFramework#5406](https://github.com/AxonIQ/AxonFramework/pull/5406#discussion_r4931939724)). "Chances are
  extremely slim users would ever customize the `UnitOfWorkFactory` themselves"
  ([AxonIQ/AxonFramework#5302](https://github.com/AxonIQ/AxonFramework/pull/5302#discussion_r5043783852)).
- **Look for the nicer path before you show a change.** "Can you perhaps ask your LLM if there's a nicer path that
  eliminates this?"
  ([AxonIQ/AxonFramework#5332](https://github.com/AxonIQ/AxonFramework/pull/5332#discussion_r4978480949)). On an
  argument in a review: "reads like any other LLM cruft"
  ([AxonIQ/AxonFramework#4948](https://github.com/AxonIQ/AxonFramework/pull/4948#discussion_r5045920149)).
- **Write each piece of logic once.** "Seems a bit double to do that check again here."
  ([AxonIQ/AxonFramework#5332](https://github.com/AxonIQ/AxonFramework/pull/5332#discussion_r4978429150)). "two maps
  with the same keys, kept in sync by hand"
  ([AxonIQ/AxonFramework#5392](https://github.com/AxonIQ/AxonFramework/pull/5392#discussion_r4966573119)). A variant of
  a class overrides `protected` methods of it and holds nothing but the difference: "**only** contain the
  `value`-specific logic"
  ([AxonIQ/AxonFramework#5387](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r5076250029)).
- **Put a helper into the class that alone uses it.** "This `static` method belongs to the `TargetGroup`, as it's the
  only user." ([AxonIQ/AxonFramework#5392](https://github.com/AxonIQ/AxonFramework/pull/5392#discussion_r5044184102)).
- **Give a class the form of its neighbours.** On a constructor where other messages have the method `withConverter`:
  "the consistency throughout is important"
  ([AxonIQ/AxonFramework#5416](https://github.com/AxonIQ/AxonFramework/pull/5416#discussion_r5074545724)).
- **Give a class no member that nothing needs, and no more state than its use asks for.** "Why do we need a getter for
  the `Converter` on this class?"
  ([AxonIQ/AxonFramework#5416](https://github.com/AxonIQ/AxonFramework/pull/5416#discussion_r5074477754)). On a future
  that is mainly checked for `null`: "Wouldn't an `AtomicBoolean` suffice?"
  ([AxonIQ/AxonFramework#5384](https://github.com/AxonIQ/AxonFramework/pull/5384#discussion_r5074313793)).
- **Choose a name that says what it holds.** "Can we rename the massively generic `future` to `fetchedEvents` instead?"
  ([AxonIQ/AxonFramework#5384](https://github.com/AxonIQ/AxonFramework/pull/5384#discussion_r5074280926)).
- **Build no logic on what is no public contract, or on what a user may leave out.** On the names that the Kotlin
  compiler mangles: "If it isn't, it's dangerous to base logic on it"
  ([AxonIQ/AxonFramework#5387](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r5075561327)). On the
  `MessageOriginProvider`: "A component users can **decide** to configure and hence is **not** something we can base
  ourselves on here at all."
  ([AxonIQ/AxonFramework#5228](https://github.com/AxonIQ/AxonFramework/pull/5228#pullrequestreview-6530440937)).

### What a user registers and calls

- **Let users register only their own component.** A `ConfigurationEnhancer` of the framework, found through the
  `ServiceLoader`, does the rest: "users don't have to do this `registerDecorator` call at all"
  ([AxonIQ/AxonFramework#5338](https://github.com/AxonIQ/AxonFramework/pull/5338#discussion_r5075788967)).
- **Let users set the executor that a component uses, with the one of the framework as the default.** "Users expect to
  be able to control them fully"
  ([AxonIQ/AxonFramework#5384](https://github.com/AxonIQ/AxonFramework/pull/5384#discussion_r4840602227)).
- **Lead users to the safer way, and deprecate the other one.** "Let's deprecate this constructor in favor of the
  `create` method. With `@deprecated` explaining that users should use `create`."
  ([AxonIQ/AxonFramework#5384](https://github.com/AxonIQ/AxonFramework/pull/5384#discussion_r5074074545)). On
  constructors that take details without their type: "we correctly nudge people to use the version that does take in a
  `detailsType`"
  ([AxonIQ/AxonFramework#5208](https://github.com/AxonIQ/AxonFramework/pull/5208#discussion_r5074731155)).

### The tests

- **Run the change as a user runs it, and compare the result with `main`.** That means with Spring Boot, and with types
  and settings that are less common. On a projection with a generic base class: "breaks with this PR"
  ([AxonIQ/AxonFramework#5332](https://github.com/AxonIQ/AxonFramework/pull/5332#discussion_r4912971662)). On an
  interceptor from a customization bean: "is called 2 times for every event, on main 1 time"
  ([AxonIQ/AxonFramework#5302](https://github.com/AxonIQ/AxonFramework/pull/5302#discussion_r4944482089)).
- **Show what a new order of the start does to other applications.** "'Simply' changing the ordering we're doing things
  in the `SpringComponentRegistry` is, in my eyes, a request for other bugs to come in."
  ([AxonIQ/AxonFramework#4575](https://github.com/AxonIQ/AxonFramework/issues/4575#issuecomment-4428240581)).
- **Test the promised outcome end to end, and see each test fail without the change.** "nothing tests the handler order
  end to end" ([AxonIQ/AxonFramework#5304](https://github.com/AxonIQ/AxonFramework/pull/5304#discussion_r4667530541)).
  "tests pass even without the fix, i tried locally"
  ([AxonIQ/AxonFramework#5299](https://github.com/AxonIQ/AxonFramework/pull/5299#discussion_r4666162398)).
- **Leave out a test that proves nothing of the change, and a mock or a spy that nothing verifies.** "this test can be
  dropped entirely i think"
  ([AxonIQ/AxonFramework#5098](https://github.com/AxonIQ/AxonFramework/pull/5098#discussion_r4164344692)). "I'm not sure
  if those two tests have any real value"
  ([AxonIQ/AxonFramework#5049](https://github.com/AxonIQ/AxonFramework/pull/5049#discussion_r3989895718)). On a `spy`:
  "of the logger that is never verified"
  ([AxonIQ/AxonFramework#5098](https://github.com/AxonIQ/AxonFramework/pull/5098#discussion_r4156714717)).
- **Put a test into the package of what it uses.** "You're using annotations, so this is a test that belongs in the
  annotations package, right?"
  ([AxonIQ/AxonFramework#4125](https://github.com/AxonIQ/AxonFramework/pull/4125#discussion_r4614472508), and the same
  for [a second test](https://github.com/AxonIQ/AxonFramework/pull/4125#discussion_r4614466213)).

### The documentation

- **Write only what a user needs.** "The section is long for what a user needs"
  ([AxonIQ/AxonFramework#5387](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r4955431046)). "We have not
  been in the habit of writing prose for bug fixes and I don't think we should start with that today."
  ([AxonIQ/AxonFramework#5392](https://github.com/AxonIQ/AxonFramework/pull/5392#discussion_r5044199123)). The usual
  case comes first and the edge cases last. On a section that started with them: "it makes technicalities seem far more
  important than the 9-out-of-10 case"
  ([AxonIQ/AxonFramework#5387](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r4841440512)).
- **Check each sentence of the guide against the code, for every case that it covers.** "this doesnt hold for a message
  that arrives serialized"
  ([AxonIQ/AxonFramework#5408](https://github.com/AxonIQ/AxonFramework/pull/5408#discussion_r4946192306)). "this doesn't
  work because the actual method is called" something else
  ([AxonIQ/AxonFramework#4665](https://github.com/AxonIQ/AxonFramework/pull/4665#discussion_r3437690401)).
- **Put a passage beside what it belongs to.** "would move this to L27, just below the target entity id example"
  ([AxonIQ/AxonFramework#5219](https://github.com/AxonIQ/AxonFramework/pull/5219#discussion_r4452041407)).
- **Link inside the guide with `xref`, and give a heading that you link an explicit anchor.** "that should probably
  become an xref instead of a link"
  ([AxonIQ/AxonFramework#5167](https://github.com/AxonIQ/AxonFramework/pull/5167#discussion_r4283071687)). "should be
  explicitly declared, since you reference it"
  ([AxonIQ/AxonFramework#4562](https://github.com/AxonIQ/AxonFramework/pull/4562#discussion_r3259196283)).

### The pull request

- **Announce every change of behaviour, and have the reason ready.** "This is a behavior change too."
  ([AxonIQ/AxonFramework#5302](https://github.com/AxonIQ/AxonFramework/pull/5302#discussion_r5010211237)). "Why decide
  to break behavior" ([AxonIQ/AxonFramework#5332](https://github.com/AxonIQ/AxonFramework/pull/5332#discussion_r4978339724)).
  A changed public signature counts as one: "this is a breaking change on a public constructor"
  ([AxonIQ/AxonFramework#5098](https://github.com/AxonIQ/AxonFramework/pull/5098#discussion_r4155983005)). Agree before
  the merge on what a change stores with the events: "Once this is released, they stay in the event stores of our users"
  ([AxonIQ/AxonFramework#5408](https://github.com/AxonIQ/AxonFramework/pull/5408#pullrequestreview-6536892431)).
- **Keep another concern out of it.** "i expected a separate PR for it"
  ([AxonIQ/AxonFramework#5098](https://github.com/AxonIQ/AxonFramework/pull/5098#discussion_r4155865773)).
- **Compare the finished change with the root `AGENTS.md` once more, because reviews hold it to that file.** "the new
  tests are missing the `// given / // when / // then` sections"
  ([AxonIQ/AxonFramework#5098](https://github.com/AxonIQ/AxonFramework/pull/5098#discussion_r4156714717)). On the tags
  of the Javadoc: "we decided to use fragment style consistently some time ago"
  ([AxonIQ/AxonFramework#4765](https://github.com/AxonIQ/AxonFramework/pull/4765#discussion_r3619597643)). The file does
  not name the licence header, which every new file needs too: "missing the standard Apache license header"
  ([AxonIQ/AxonFramework#5073](https://github.com/AxonIQ/AxonFramework/pull/5073#discussion_r4106372405)).

## Leave the release notes to the maintainers

Leave `docs/reference-guide/modules/release-notes/` and `.github/release-notes.yml` alone, even when the review skill of
the plugin asks for a change there. In practice the maintainers write the release notes themselves, mostly in a pull
request of their own for each release, such as
[AxonIQ/AxonFramework#5389](https://github.com/AxonIQ/AxonFramework/pull/5389). Name a change of behaviour in the pull
request body instead, and add a line to the release notes only when a maintainer asks for it.

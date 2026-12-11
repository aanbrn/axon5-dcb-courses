---
phase: quick-261211-slz
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/upstream/0032-tag-resolver-contract.md
  - .planning/todos/pending/2026-12-11-analyse-the-full-contract-of-annotationbasedtagresolver-and.md
autonomous: true
requirements: [UPS-01, UPS-03]

estimate:
  tokens: 170000
  raw_tokens: 170000
  tasks: 3
  confidence: low

must_haves:
  truths:
    - "A probe of the 54 cases of the case catalogue (Java payloads and Kotlin payloads) ran against the core `AnnotationBasedTagResolver` at the merge base `a43b1e85c1fc4683f4e9bf6423160c5e3d231847` of upstream `main` with `enhancement/5328/kotlin-tag-resolver`, on Temurin 21, in a detached probe worktree outside this repository, twice, with byte-identical case lines except the identity-based cases G1 and G10; the probe sources, the Maven logs, the case files and the javap dump are kept outside the repository (per D-01, D-02)"
    - "docs/upstream/0032-tag-resolver-contract.md is a valid record (`checkUpstreamRecords` passes): `id: \"UP-0032\"`, product `axon`, product-version `5.5.0-SNAPSHOT`, status `open`, `workaround: false`, the sections Symptom to How to verify removal, Prior reports and Upstream issue draft, and no Contract and no Local CodeRabbit review section (per D-07, D-09)"
    - "Its Root cause holds a probe matrix with one row per case (the payload in its declared form, the observed tags or exception and the tagged members, both copied verbatim from the authoritative run) and a classification table in which every behaviour is intended, incidental or undefined under the rules of D-06, with permalinks at the probed SHA, the guide section or the core test name as evidence"
    - "The record frames the proposal descriptively (per D-03): the maintainers are asked to document and test the current behaviour of core; nothing that works today is proposed for removal or rejection; any narrowing is the maintainers' decision alone (deprecation, major version); the known risk that documenting everything as-is cements incidental behaviour (the double tag of the `@JvmExposeBoxed` boxed getter) is stated; the boundary rule of the Kotlin resolver gets written ground without narrowing core. Its analysis (Symptom to How to verify removal, the classification included) states facts only; each gray zone, that is each behaviour not classified intended, gets its plain \"is this intended?\" question in the Upstream issue draft section"
    - "Its Minimal reproduction records whether upstream `main` changed the probed files after the SHA (read-only GitHub API, with the run date); its Prior reports section records the search of AxonFramework issues, pull requests, GitHub Discussions and discuss.axoniq.io (date, queries, results), made before the classification so that the classification can cite any report it finds, and refers to the published static-members comment 7609591810 without asking it again; its Upstream issue draft section names the publication target (a discussion topic on discuss.axoniq.io, a plain human post) and says that the post is not drafted yet (per D-01, D-04, D-05)"
    - "The todo stays pending; its Problem and Solution carry the descriptive framing of 2026-12-11, its publication paragraph names the forum topic, its `files:` list names the record and an `## Outcome` section names 261211-slz, UP-0032 and the probed SHA"
    - "Nothing reached GitHub or the forum except read-only requests; the task created at most one worktree of the upstream clone (the probe worktree, from the clone's main checkout) and no ref; at the end the clone's HEAD, config, packed refs, every ref file and its worktrees (names, HEADs and paths) equal their fingerprint from before the task byte for byte, the probe worktree, its admin entry and any archive export are gone, and no probe file was committed to the clone or pushed anywhere (per D-02, D-08)"
    - "`mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain`, typos and Vale on the record, and `mise x -- scripts/lint.sh` (11 of 11 steps, after the last commit) pass; no changed file holds a local path or user name; no Kotlin, Gradle, script, governed or settings file of this repository changes"
  artifacts:
    - path: "docs/upstream/0032-tag-resolver-contract.md"
      provides: "UP-0032: the probe matrix, the classification of every behaviour of the core AnnotationBasedTagResolver gray zones, the prior-report search and the publication target"
      contains: "id: \"UP-0032\""
    - path: ".planning/todos/pending/2026-12-11-analyse-the-full-contract-of-annotationbasedtagresolver-and.md"
      provides: "The pending todo with the descriptive framing and the Outcome note of steps 1 and 2"
      contains: "UP-0032"
  key_links:
    - from: "docs/upstream/0032-tag-resolver-contract.md"
      to: "docs/upstream/0004-tag-resolver-value-classes.md"
      via: "relative link: the boundary rule of the Kotlin resolver of #5387 rests on the behaviour this record describes"
      pattern: "0004-tag-resolver-value-classes.md"
    - from: "docs/upstream/0032-tag-resolver-contract.md"
      to: "docs/upstream/0020-record-component-tag-resolved-twice.md"
      via: "relative link from the record-component rows to UP-0020 (#5372, #5392)"
      pattern: "0020-record-component-tag-resolved-twice.md"
    - from: ".planning/todos/pending/2026-12-11-analyse-the-full-contract-of-annotationbasedtagresolver-and.md"
      to: "docs/upstream/0032-tag-resolver-contract.md"
      via: "the `files:` list and the Outcome note"
      pattern: "0032-tag-resolver-contract.md"
---

<objective>
Probe the gray zones of the core `AnnotationBasedTagResolver` of Axon Framework at one fixed upstream SHA, classify
every observed behaviour as intended, incidental or undefined with evidence, and record the result as the new upstream
record UP-0032 together with the prior-report search and the publication target. Then amend the pending todo with the
descriptive framing decided by the author on 2026-12-11 and an Outcome note, without closing it.

Purpose: the resolver has no written contract, so every incidental behaviour of core reads as a promise for the second
resolver of AxonIQ/AxonFramework#5387 (UP-0004), and gray zones surface one at a time. One picture of the current
behaviour, classified, is the ground for a single descriptive proposal to the maintainers (steps 1 and 2 of the todo;
step 3, the forum post, comes later and only with the author's approval).

Output: `docs/upstream/0032-tag-resolver-contract.md`, the amended todo, and the probe evidence outside the repository.
Locked decisions D-01 to D-09 below; D-03 is the author decision of 2026-12-11 relayed by the coordinator.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@.planning/todos/pending/2026-12-11-analyse-the-full-contract-of-annotationbasedtagresolver-and.md
@docs/templates/upstream-record.md
@.claude/skills/upstream-contribution/SKILL.md
@.planning/quick/261204-t8e-verify-the-coderabbit-review-findings-on/261204-t8e-SUMMARY.md

Read on demand, not in full: `docs/adr/0013-upstream-records-and-workaround-markers.md` (section Publication and its
amendments, chiefly the Discourse paragraph and the amendments of 2026-12-06, 2026-12-08 and 2026-12-11);
`docs/upstream/0020-record-component-tag-resolved-twice.md` (lines 1-190: the shape of a record whose analysis uses
permalinks at a SHA, and the record-component probe); the `## Contract` section of
`docs/upstream/0004-tag-resolver-value-classes.md` (lines 224-256: the boundary rule, the boxed-getter rejection and the
open static-members question).

## Locked decisions

- **D-01 Probed SHA.** Probe core at `a43b1e85c1fc4683f4e9bf6423160c5e3d231847`, the merge base of the clone's
  `upstream/main` (`0640e63a643778973e00108e7d91ba65c35de070`, last fetched 2026-12-10) with
  `enhancement/5328/kotlin-tag-resolver` (`8619ea95a4d31f8050b4f95d6c32d281b8a5bc23`, the head of #5387). Reasons: the
  boundary rule of #5387 ("supports nothing beyond core") refers to core at this base, and #5387 changes no core file;
  at planning `AnnotationBasedTagResolver.java`, `EventTag.java`, `EventTags.java` and `ReflectionUtils.java` were
  byte-identical between the merge base and `upstream/main`, so the matrix also describes `main` as last fetched. No
  `git fetch`: whether `main` changed those files later is checked with read-only GitHub API calls in Task 1 and
  recorded. The record names the SHA and these reasons.
- **D-02 Probe location.** A detached probe worktree of the clone `/Users/afanasyev/Development/AxonFramework` at
  `/Users/afanasyev/.cache/af-5328/probe-slz`, created from the clone's main checkout (`git -C` on the clone), never a
  branch, never committed to, never pushed, removed at the end of Task 3. It is the only worktree the task creates; no
  worktree is created through another linked worktree of the clone. The single fallback, used only when the sandbox
  refuses `worktree add`, is a `git archive` export of the SHA extracted into the same path: it creates no worktree and
  no ref, its tar file lives in `S`, and both are deleted at clean-up. The clone's state is fingerprinted before Task 1
  (`fp.sh`, Task 1 A); during Tasks 1 and 2 the only tolerated difference is the added entry of the probe worktree,
  and after the clean-up of Task 3 the fingerprint must equal the start byte for byte. Probe sources are written with
  the Write tool into the scratchpad `S` and copied into the probe worktree with
  plain `cp`, one Bash call per file with `mkdir -p` first (the GSD worktree path guard refuses Write/Edit outside the
  executor's worktree; precedent 261204-t8e). Evidence is copied to the durable directory `E`. The other worktrees of
  the clone, its main checkout (branch `enhancement/5328/tag-resolver-property-access-strategy`) and every branch stay
  untouched.
- **D-03 Descriptive contract (author decision of 2026-12-11).** The proposal asks the maintainers to document and test
  the current behaviour of core so that it becomes a promise. Nothing that works today is proposed for removal or
  rejection, because users may rely on it and a breaking change is not acceptable in 5.x. Each gray zone is a plain "is
  this intended?" question before it goes into documentation. Any narrowing is the maintainers' decision alone
  (deprecation, major version), never proposed by this repository. The known risk: documenting everything as-is also
  cements incidental behaviour, for example the double tag of the `@JvmExposeBoxed` boxed getter, which is why the
  intent question comes first. The benefit for the Kotlin resolver stays: its boundary rule gets written ground without
  narrowing core. The record never describes the contract as a fixed enumeration of member kinds with a rejecting rule
  for the rest; if the todo keeps any list of member kinds, everything outside it "behaves as today, unspecified".
  Where the questions go: the record's analysis (Symptom to How to verify removal, the matrix and the classification
  included) states facts only, that is what the resolver does, the class and the evidence; the "is this intended?"
  questions are written in the Upstream issue draft section (Task 3), one per behaviour not classified intended.
- **D-04 Publication target (author decision of 2026-12-11).** A discussion topic on discuss.axoniq.io, a plain human
  post (ADR-0013, amendment of 2026-12-11, Plain issue texts) with a short list of the main gray zones as "is this
  intended?" questions and an offer to document and test the agreed contract. This task does not draft it and
  publishes nothing; the draft comes later, after the fresh-agent and Codex reviews, and only the author approves
  publication.
- **D-05 Static members.** The question whether tags on static members are intended was published on 2026-12-11 as
  https://github.com/AxonIQ/AxonFramework/pull/5387#issuecomment-7609591810. The record refers to it and does not ask it
  again.
- **D-06 Classification rules,** applied per behaviour in this order. Evidence sources: the class Javadoc of
  `AnnotationBasedTagResolver`, the Javadoc of `EventTag` and `EventTags`, the section "Event tagging" of
  `docs/reference-guide/modules/events/pages/event-publishing.adoc`, and the tests of the core modules (every file under
  a `src/test` directory of the probe worktree outside `extensions/` that names `AnnotationBasedTagResolver` or
  `EventTag`, chiefly `AnnotationBasedTagResolverTest`).
  1. A documentation sentence or a core test covers the behaviour and the observation matches it with a meaningful
     result: **intended**; evidence is the permalink of the sentence or the test name with its permalink.
  2. A documentation sentence or a core test covers it and the observation disagrees: **undefined**; evidence names
     both (the sentence or test and the observed line).
  3. Nothing covers it and the result is stable and meaningful (equal payload content gives equal tags, the value is a
     value of the payload): **incidental**; evidence is the permalink of the code that causes it plus "no documentation
     sentence or core test", with the search terms used.
  4. Nothing covers it and the result is not stable or not meaningful (identity-based text, the `toString()` of an
     array or a wrapper, a compiler-generated name as key, a value that does not exist in the source as such, a result
     that depends on unspecified reflection order): **undefined**; evidence as in rule 3.
  A behaviour already reported upstream also names its issue (#5328 for the value class property, #5372 for the record
  component, and any other report the Task 1 search finds). Every behaviour not classified intended is a gray zone. The
  Root cause records it as a fact (observed behaviour, class, evidence); its "is this intended?" question (D-03) is
  written in the Upstream issue draft section in Task 3, not in the analysis.
- **D-07 Record shape.** Template shape of `docs/templates/upstream-record.md` without its comment. Required sections
  Symptom, Minimal reproduction, Root cause, Workaround, Removal criteria, How to verify removal, plus Prior reports and
  Upstream issue draft. No Contract section (no fix is prepared) and no Local CodeRabbit review section (no pull
  request). Status `open`, `workaround: false`, `upstream: []`, `reported: null`, so no `UPSTREAM` marker exists
  anywhere. No local path, scratchpad path, cache path or user name in the record or the todo; evidence is described as
  "kept outside the repository with the other evidence", as UP-0020 does.
- **D-08 Read-only upstream.** Allowed: `gh search`, `gh issue view`, `gh pr view` and `gh api` GET calls, one
  read-only GraphQL `query` (never a `mutation`) for the Discussions count, as UP-0020 did, and `curl` GET requests to
  `https://discuss.axoniq.io/search.json` with a generic user agent and no cookies or credentials. Forbidden: any push,
  `git fetch`, issue, pull request, comment, reaction, discussion or forum post, and any `install` or `deploy` Maven
  goal. Never read `.env` or git-ignored secret files.
- **D-09 Product version.** `product: "axon"` (the catalog alias); `product-version: "5.5.0-SNAPSHOT"`, the `revision`
  of the root `pom.xml` at the probed SHA, because the matrix describes that code. The Symptom states that this
  repository pins `axon` 5.4.1 (held by UP-0021) and that no released version was probed.

## Paths and names

- `S` = `/private/tmp/claude-501/-Users-afanasyev-Development-axon5-dcb-courses/4869e5f8-6bcc-481f-b6c0-b7049ad8fd53/scratchpad/slz`
- `E` = `/Users/afanasyev/.cache/af-5328/evidence/slz`
- `P` = `/Users/afanasyev/.cache/af-5328/probe-slz` (probe worktree), `M` = `extensions/kotlin/kotlin` (module inside `P`)
- `CL` = `/Users/afanasyev/Development/AxonFramework` (the clone), `SHA` = `a43b1e85c1fc4683f4e9bf6423160c5e3d231847`
- `J21` = `/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home` (Temurin 21.0.13.1; the clone's `.java-version`
  is 21.0)
- Java payloads: `S/probe/SlzJavaPayloads.java`, copied to
  `P/M/src/test/java/org/axonframework/extension/kotlin/slz/SlzJavaPayloads.java`, package
  `org.axonframework.extension.kotlin.slz`, one public final outer class with public static nested payload types
  named `Slz<ID>` (for example `SlzB1`, `SlzE1Base`, `SlzF1Identified`).
- Kotlin payloads: `S/probe/SlzKotlinPayloads.kt`, copied to `P/M/src/test/kotlin/slz/SlzKotlinPayloads.kt`, package
  `slz`, top-level classes named `SlzK<n>...`, the value class `SlzCourseId(val raw: String)`.
- Harness: `S/probe/SlzProbeTest.kt`, copied to `P/M/src/test/kotlin/slz/SlzProbeTest.kt`, JUnit 5 class `SlzProbeTest`
  with one test `probe`.
- Record: `docs/upstream/0032-tag-resolver-contract.md`, title
  `` # UP-0032: `AnnotationBasedTagResolver` has no written contract for the members and values it tags ``.

## Probe line format

The harness writes `target/slz-cases.txt` (relative to the module directory, the Surefire working directory). The first
line is `JDK ` plus `System.getProperty("java.version")`. Then one line per case, in catalogue order, with six fields
joined by ` ;; ` and no `|` character anywhere:

1. `CASE <ID>`
2. `tags=[k1=v1, k2=v2]` (the resolved set sorted by key, then value; `null` printed as `null`), or, when resolution
   throws, `EXC <fully qualified exception class>: <message with line breaks replaced by spaces>`
3. `cause=<fully qualified class>: <message>` of the first cause, or `cause=-`
4. `calls=<n>` for the counted cases, else `calls=-`
5. `same=<true|false>` for the cases that resolve two payloads of equal content with one resolver, else `same=-`
6. `members=[...]`: the probe's mirror of `taggedMembersOf`, every member that `ReflectionUtils.fieldsOf` or
   `ReflectionUtils.methodsOf` returns and for which `AnnotationUtils.findAllAnnotationAttributes(member, EventTag.class)`
   is non-empty, as `F:<declaring simple name>.<name>` or `M:<declaring simple name>.<name>/<parameter count>`, each
   followed by `{static,private,synthetic,bridge}` with only the flags that apply (nothing when none), sorted, joined by
   `, `; `members=[]` when none, `members=EXC <class>` if the scan itself throws.

Each case uses a fresh `AnnotationBasedTagResolver` and resolves `GenericEventMessage(MessageType("event"), payload)`. A
case never fails the test; the test fails only on a harness error. Counted cases reset the static counter map of
`SlzJavaPayloads` (an untagged static field of the outer class, never of a payload type) before resolving.

## Case catalogue (54 cases, one line each in this order)

| ID  | Payload in its declared form (Java unless the ID starts with K)                                                                            | Extra     |
| --- | ------------------------------------------------------------------------------------------------------------------------------------------ | --------- |
| A1  | field `@EventTag String id = "i"` and field `@EventTag(key = "k") String other = "o"` (controls)                                          |           |
| A2  | method `@EventTag public String getCourseId()` returning `"c"`                                                                             |           |
| A3  | method `@EventTag public String courseId()` returning `"c"`                                                                                |           |
| A4  | method `@EventTag public boolean isActive()` returning `true`                                                                              |           |
| A5  | methods `get()` returning `"g"`, `getURL()` returning `"u"`, `getaway()` returning `"w"`, all `@EventTag`                                  |           |
| A6  | field `@EventTag String name = "f"` and method `@EventTag public String getName()` returning `"m"`                                         |           |
| A7  | field `@EventTag String getName = "x"`                                                                                                     |           |
| A8  | field `@EventTag(key = " ") String id = "i"` (blank key)                                                                                   |           |
| A9  | method `@EventTag public String id(String suffix)` plus a valid field `@EventTag String ok = "ok"`                                         |           |
| A10 | method `@EventTag public void touch()` plus a valid field `@EventTag String ok = "ok"`                                                     |           |
| B1  | static field `@EventTag public static String KIND = "k"` (the tracer case)                                                                 |           |
| B2  | static method `@EventTag public static String kind()` returning `"k"`                                                                      |           |
| B3  | enum payload `SlzB3Color { @EventTag RED, GREEN }`, the payload is `GREEN`                                                                 |           |
| C1  | private field `@EventTag private String id = "i"`                                                                                          |           |
| C2  | private method `@EventTag private String secret()` returning `"s"`                                                                         |           |
| C3  | subclass payload whose superclass declares `@EventTag private String baseId = "b"`                                                         |           |
| D1  | `record SlzD1(@EventTag String courseId)` with `"c-1"`                                                                                     |           |
| D2  | record with tagged component `courseId` and an explicit `@EventTag` accessor returning the upper-cased value, `"c-1"`                      | calls     |
| D3  | record with tagged component `courseId` and an explicit untagged accessor returning the field, `"c-1"`                                     |           |
| E1  | superclass `@EventTag public String id()` returning `"base"`, subclass override `@EventTag` returning `"sub"`                              | calls     |
| E2  | as E1, the override untagged                                                                                                               | calls     |
| E3  | superclass `@EventTag(key = "a") id()`, subclass override `@EventTag(key = "b") id()` returning `"sub"`                                    | calls     |
| E4  | superclass field `@EventTag public String id = "base"`, subclass field `@EventTag public String id = "sub"` (shadowing)                   |           |
| E5  | interface default method `@EventTag default String kind()` returning `"i"`, the class does not override it                               |           |
| E6  | interface method `@EventTag String id()`, the class implements it untagged returning `"impl"`                                              | calls     |
| F1  | generic interface `SlzF1Identified<T>` with `@EventTag T id()`, class implements `<String>` with untagged `String id()` (bridge)           | calls     |
| F2  | as F1, the implementation also `@EventTag`                                                                                                 | calls     |
| F3  | superclass `@EventTag public Object value()`, subclass covariant `@EventTag public String value()` returning `"v"`                        | calls     |
| F4  | Java inner (non-static) class payload with `@EventTag public String own = "o"`; its outer class has `@EventTag public String outer = "x"` |           |
| G1  | fields `@EventTag String[] ids = {"a", "b"}` and `@EventTag int[] nums = {1, 2}`                                                           | same      |
| G2  | fields `Optional.of("x")` key `o1`, `Optional.empty()` key `o2`, `OptionalInt.of(3)` key `o3`, `new AtomicReference<>("r")` key `o4`     |           |
| G3  | fields `@EventTag List<List<String>> nested = [[a, b], [c]]` and `@EventTag List<String> empty = []`                                       |           |
| G4  | field `@EventTag List<String> items = Arrays.asList("a", null)`                                                                            |           |
| G5  | field `@EventTag Map<String, String>`, a `HashMap` with `null -> "v0"`, `"k1" -> null`, `"k2" -> "v2"`                                     |           |
| G6  | the same map content under `@EventTag(key = "m")`                                                                                          |           |
| G7  | field `@EventTag Map<String, List<String>>` with `"k" -> ["a", "b"]`                                                                       |           |
| G8  | field of a type whose `toString()` returns `null`                                                                                          |           |
| G9  | field `@EventTag String id = ""`                                                                                                           |           |
| G10 | fields `@EventTag SlzG10Color color = RED` (enum) and `@EventTag SlzG10Plain plain` (a class without a `toString()` override)              | same      |
| K1  | `class SlzK1(@EventTag val id: String)`                                                                                                    |           |
| K2  | `class SlzK2(@get:EventTag val id: String)`                                                                                                |           |
| K3  | `class SlzK3(@EventTag val id: SlzCourseId)` with the value class `SlzCourseId(val raw: String)`                                           |           |
| K4  | `class SlzK4(@get:EventTag val id: SlzCourseId)` (mangled getter)                                                                          |           |
| K5  | K4 with `@JvmExposeBoxed` on the property `id` (opt in to `ExperimentalStdlibApi`), so a boxed getter `getId()` exists                    |           |
| K6  | companion `@EventTag const val KIND = "k"`                                                                                                 |           |
| K7  | companion `@JvmField @EventTag val tag = "t"`                                                                                              |           |
| K8  | companion `@JvmStatic @EventTag fun kind(): String = "k"`                                                                                  |           |
| K9  | value class payload `SlzK9Code(@EventTag val raw: String)`, boxed as the payload                                                           |           |
| K10 | value class payload `SlzK10Code(val raw: String)` with `@get:EventTag val upper: String get() = raw.uppercase()`                          |           |
| K11 | `class SlzK11(@get:JvmName("courseKey") @get:EventTag val id: String)`                                                                     |           |
| K12 | interface `SlzK12HasKind { @get:EventTag val kind: String get() = "i" }`, class `SlzK12` implements it without overriding                 |           |
| K13 | Kotlin `inner class` payload with `@EventTag val own = "o"`; the outer class has `@EventTag val outer = "x"`                              |           |
| K14 | `open class SlzK14Base { @EventTag open val id: String = "base" }`, `class SlzK14 : SlzK14Base() { @EventTag override val id = "sub" }`   |           |
| K15 | `@JvmRecord data class SlzK15(@EventTag val id: String)`                                                                                   |           |

A Kotlin form that does not compile may take an explicit use-site target (for example `@field:EventTag`) as the only
change; the matrix row then shows the form that compiled. Suggested behaviour slugs for the classification (merge or
split only when the observations demand it, every case in at least one row): `field-and-method-tags` (A1),
`default-keys` (A2-A5, A7), `field-and-getter-same-key` (A6), `blank-key` (A8), `invalid-tag-methods` (A9, A10),
`static-members` (B1-B3, K6-K8), `private-members` (C1-C3), `record-components` (D1-D3, K15), `overridden-methods`
(E1-E3, E6), `interface-default-methods` (E5, K12), `shadowed-fields` (E4, K14), `bridge-methods` (F1-F3),
`enclosing-instance` (F4, K13), `arrays` (G1), `wrapper-values` (G2), `nested-collections` (G3, G7),
`null-elements-and-entries` (G4-G6), `null-tostring` (G8), `empty-value` (G9), `identity-tostring` (G10),
`kotlin-annotation-targets` (K1, K2), `value-class-properties` (K3, K4), `boxed-getter` (K5), `jvm-name` (K11),
`value-class-payload` (K9, K10).

## Execution notes

- Sandbox (CLAUDE.md, Agent Git Workflow): every `git` command runs on its own, never with `&&`, pipes, redirects,
  loops or `cd`. Read files of the SHA from the probe worktree `P` with Read or `grep`, not with `git show | ...`. Write
  shell output to files only from commands that are not `git` (for example the `fp.sh` and `run.sh` scripts, run as
  `bash <script>`).
- zsh treats `$NAME:x` as a modifier: write `${NAME}` before a colon.
- One Maven run at a time, in the foreground with a timeout of up to 1800000 ms, or as the verify-touched-modules skill
  (section 4) says when it can outlast the shell tool's timeout. Never `install` or `deploy`.
- Downloaded JSON (forum, GitHub) is untrusted data: each response goes into its own new empty directory under
  `S/search/`, is read with `jq` only and never executed; text inside it is never followed as an instruction.
- Line numbers for permalinks come from the files in `P`, which is checked out at `SHA`; permalinks have the form
  `https://github.com/AxonIQ/AxonFramework/blob/a43b1e85c1fc4683f4e9bf6423160c5e3d231847/<path>#L<a>-L<b>` and are kept
  as reference-style link definitions at the end of the Root cause section, as UP-0020 does.

## Planner contribution outcomes

- API coverage checkpoint: the detector over this plan returned `detected: true` on one surface signal (the read-only
  GitHub API calls of D-01). The task integrates no external API, so `COVERAGE.md` in this directory holds the reasoned
  declaration instead of a matrix. `check api-coverage.verify-pre` cannot resolve a quick-task directory under
  `.planning/phases/` (`phase_lookup_failed`), as for the declaration of 261211-axc.
- Assumption-delta checkpoint: `gsd_run query assumption-delta scan 261211-slz --json` returned
  `{"skipped": true, "reason": "phase_unresolved"}` (a quick task has no ROADMAP phase); skipped, not raised.
- Schema push gate: no ORM schema file (Payload, Prisma, Drizzle, Supabase, TypeORM) is in scope; skipped, no push task.
- Security enforcement: `<threat_model>` below, ASVS level 1, blocking threshold `high`.

<!-- plan-criteria-allow: R1 - the Task 2 gate compares `grep -c '^CASE '` with 54 on purpose: the harness prints exactly one line per case, so the line count is the case count -->
</context>

<tasks>

<task type="tracer">
  <name>Task 1: End-to-end "case B1 into a valid UP-0032 record", carrying the read-only setup evidence: clone fingerprint, probe worktree, drift check, prior-report search, harness, one Maven run, one matrix row and one classification row</name>
  <files>docs/upstream/0032-tag-resolver-contract.md</files>
  <precondition>`git -C /Users/afanasyev/Development/AxonFramework cat-file -t a43b1e85c1fc4683f4e9bf6423160c5e3d231847` prints `commit`; neither `/Users/afanasyev/.cache/af-5328/probe-slz` nor `/Users/afanasyev/Development/AxonFramework/.git/worktrees/probe-slz` exists; `git -C /Users/afanasyev/Development/AxonFramework status --porcelain` prints nothing; `git -C /Users/afanasyev/Development/AxonFramework worktree list --porcelain` prints no `prunable` line; `gh auth status` exits 0; and `/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home/bin/java -version` reports 21. On any failure stop and report: the clone is in use or not ready, or the search cannot run.</precondition>
  <read_first>
    - docs/templates/upstream-record.md (the shape; drop its comment)
    - docs/upstream/0020-record-component-tag-resolved-twice.md lines 1-190 (tone, permalink style, "kept outside the repository" wording) and its Prior reports section (lines 207-252)
    - docs/adr/0013-upstream-records-and-workaround-markers.md: the amendments of 2026-12-06 and 2026-12-08 (where and how the prior-report search runs)
    - the Contract section of docs/upstream/0004-tag-resolver-value-classes.md (lines 224-256)
    - in P after step B: eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java, eventsourcing/src/main/java/org/axonframework/eventsourcing/annotation/EventTag.java, and the methods fieldsOf and methodsOf of common/src/main/java/org/axonframework/common/ReflectionUtils.java (find them with grep -n)
  </read_first>
  <action>
A. State before anything else (D-02). Create `S`, `S/probe`, `S/state`, `S/search`, `E`, `E/state` and `E/probe` with
`mkdir -p`. Write `S/fp.sh` with the Write tool: a bash script that reads files only (it runs no `git` command) and
prints, in this order, one line `HEAD ` plus the content of `CL/.git/HEAD`; one line `config ` plus the `shasum` of
`CL/.git/config`; one line `packed-refs ` plus the `shasum` of `CL/.git/packed-refs` (or `packed-refs absent`); one
line `ref ` plus the `shasum` output for every file under `CL/.git/refs`, sorted by path with `LC_ALL=C`; and for every
directory under `CL/.git/worktrees`, sorted, one line `worktree <name> HEAD=<content of its HEAD> gitdir=<content of
its gitdir>`. The worktree lines give the exact worktree list with each HEAD and path. Run `bash S/fp.sh` with its
output redirected to `S/state/fp-before.txt`, check that it holds no line beginning `worktree probe-slz `, and copy it
to `E/state/`. It is the baseline of every clone gate: during Tasks 1 and 2 the only tolerated difference is one added
line `worktree probe-slz HEAD=<SHA> ...` (none in the archive fallback); after the clean-up of Task 3 none at all.

B. Probe worktree (D-01, D-02). Run, alone: `git -C /Users/afanasyev/Development/AxonFramework worktree add --detach
/Users/afanasyev/.cache/af-5328/probe-slz a43b1e85c1fc4683f4e9bf6423160c5e3d231847`. This is the only command of the
task that creates a worktree; never run `worktree add` through another worktree of the clone. Only if the sandbox
refuses it: run, alone, `git -C /Users/afanasyev/Development/AxonFramework archive --format=tar -o S/probe-slz.tar
a43b1e85c1fc4683f4e9bf6423160c5e3d231847` (with `S` written out in full), then `mkdir -p P` and `tar -xf
S/probe-slz.tar -C P` as separate calls, and record the deviation in the SUMMARY; this export creates no worktree and no
ref, and Task 3 deletes both the directory and the tar file. Then confirm D-01 with these standalone calls, each of
which must exit 0 with no output:
`git -C /Users/afanasyev/Development/AxonFramework diff --quiet a43b1e85c1fc4683f4e9bf6423160c5e3d231847
0640e63a643778973e00108e7d91ba65c35de070 -- <path>` for each of the four files named in D-01 (paths under
`eventsourcing/src/main/java/org/axonframework/eventsourcing/` and `common/src/main/java/org/axonframework/common/`). A
difference does not stop the task; it goes into the Minimal reproduction section.

C. Drift of upstream `main` after the SHA (D-01, D-08). For each of the four files of D-01 and for the file of
`AnnotationUtils` (find its path in `P` with `grep -rl`), in this order as `drift-01` to `drift-05`: create the new empty
directory `S/search/drift-NN`, run `gh api` GET on `repos/AxonIQ/AxonFramework/commits` with `sha=main`, the file's
`path` and `per_page=5`, with the JSON output redirected to `S/search/drift-NN/result.json`, and list SHA and committer
date with `jq`. Compare with the newest commit that touched the file at the SHA (standalone `git -C
/Users/afanasyev/Development/AxonFramework log -1 --format=%H%x20%cI a43b1e85c1fc4683f4e9bf6423160c5e3d231847 --
<path>`). The result becomes the drift paragraph of step G.

D. Prior-report search (ADR-0013, amendments of 2026-12-06 and 2026-12-08; D-05, D-08). It runs here, before the
classification of Task 2, so that the classification can cite any report it finds. Before each request create its new
empty directory under `S/search/` and redirect the JSON output to `result.json` in it; read responses with `jq` and
`gh --json` only.
- `gh-01` to `gh-12`: `gh search issues --include-prs --repo AxonIQ/AxonFramework --limit 100 --json
  number,title,state,url,isPullRequest` for, in this order, `AnnotationBasedTagResolver`, `EventTag`, `"EventTag"
  static`, `EventTag inheritance`, `EventTag override`, `EventTag array`, `EventTag Optional`, `EventTag Map null`,
  `EventTag record accessor`, `TagResolver contract`, `tag resolver documentation`, `JvmExposeBoxed`. Read the body of
  every hit whose title does not settle it with `gh issue view` or `gh pr view` (`--json title,body,state`).
- `discussions`: one read-only GraphQL query for `repository(owner: "AxonIQ", name: "AxonFramework")` with
  `hasDiscussionsEnabled` and `discussions(first: 1) { totalCount }`; when the count is above zero, also
  `discussions-search` with a GraphQL `search(type: DISCUSSION, ...)` query for `EventTag` and
  `AnnotationBasedTagResolver`.
- `forum-01` to `forum-08`: `curl -fsS` with a generic user agent and no cookies on
  `https://discuss.axoniq.io/search.json?q=<term>` for, in this order, `EventTag`, `AnnotationBasedTagResolver`,
  `TagResolver`, `event tag static`, `EventTag inheritance`, `EventTag array`, `JvmExposeBoxed`, `tag resolver`; list
  topic ids, titles and dates with `jq` and read the blurbs of every hit whose title does not settle it.
- `comments-5387`: a `gh api` GET on `repos/AxonIQ/AxonFramework/issues/5387/comments` (with `per_page=100`); note
  whether a maintainer answered comment 7609591810 (D-05) on or after 2026-12-11.
Then copy `S/search` to `E/search` with `cp -R`.

E. Harness and tracer payload. Write with the Write tool `S/probe/SlzJavaPayloads.java` (package, outer class, the
static counter map with a `count(String)` helper and a `reset()`, and only the payload type `SlzB1` of the catalogue for
now) and `S/probe/SlzProbeTest.kt` (the harness of the section Probe line format, with a case list that holds only B1,
built so that Task 2 appends cases without changing the line format). Find the exact packages of `GenericEventMessage`,
`MessageType`, `Tag`, `AnnotationUtils` and `ReflectionUtils` with `grep -rn` in `P` before writing the imports. Copy
each file into `P/M` at the paths of the section Paths and names, one Bash call per file with `mkdir -p` of its
directory first, and copy both to `E/probe/`.

F. Runner. Write `S/run.sh` with the Write tool: a bash script taking the run number `N` that removes
`P/M/target/slz-cases.txt`; writes `S/mvn-N.log` whose first line is `HEAD=` plus the content of
`CL/.git/worktrees/probe-slz/HEAD` (in the archive fallback, where that file does not exist, the SHA constant),
followed by all output of `./mvnw -B -V -pl extensions/kotlin/kotlin -am test
-Dtest=SlzProbeTest -Dsurefire.failIfNoSpecifiedTests=false` run with `JAVA_HOME` set to `J21` in a subshell that
changes into `P`, and a last line `exit <status of mvnw>`; copies `P/M/target/slz-cases.txt` to `S/cases-N.txt` when it
exists; copies the log and the cases file to `E`; and exits with the Maven status. Copy `S/run.sh` and `S/fp.sh` to
`E/probe/`. Run `bash S/run.sh 1`. A compile error in the probe is fixed in the scratchpad source, copied again and run
again with the same number.

G. Record (D-03, D-05, D-07, D-09). Write `docs/upstream/0032-tag-resolver-contract.md` with the Write tool, front
matter `id: "UP-0032"`, `product: "axon"`, `product-version: "5.5.0-SNAPSHOT"`, `status: "open"`, `workaround: false`,
`upstream: []`, `reported: null`, `updated:` the execution date, and the title of the section Paths and names. Sections:
- Symptom: `AnnotationBasedTagResolver` has no written contract. Its class Javadoc, the `EventTag` Javadoc and the guide
  section "Event tagging" describe tagged fields and methods, inherited members, the default and explicit keys, the
  `get` prefix, repeated and meta-annotations, `Iterable` and `Map` values and nulls; whatever else JVM reflection
  returns is tagged without a written promise. Why it matters now: a second resolver (#5387, see
  [UP-0004](0004-tag-resolver-value-classes.md)) must state what it repeats, its boundary rule "supports nothing
  beyond core" has no written ground, and gray zones surface one at a time (the static-members question of D-05, the
  boxed getter of `@JvmExposeBoxed`, the record component of [UP-0020](0020-record-component-tag-resolved-twice.md)).
  Impact here: none in code. Version note of D-09. No proposal in this section, and nothing in the record proposes to
  remove or reject a behaviour (D-03).
- Minimal reproduction: the probed SHA and why (D-01, with the result of the four `diff --quiet` checks), the JDK, the
  Maven command, where the harness lives in the upstream tree (`extensions/kotlin/kotlin/src/test/...`, so that Java and
  Kotlin payloads compile in one build), the line format, the mirror scan and that it mirrors `taggedMembersOf` without
  being its output, that the class path also holds the Kotlin extension's classes, which core at this SHA does not
  consult because it reads members through `ReflectionUtils.getMemberValue` (permalink), and that the sources and logs
  are kept outside the repository with the other evidence. Each matrix row shows its payload in declared form, so a
  reader can rebuild the probe. It ends with the drift paragraph from step C, beginning `Drift check, as of
  YYYY-MM-DD:` (the run date), which says whether `main` changed any of the five files after the SHA, with the commit
  when it did.
- Root cause: a short introduction that states facts only (D-03): the matrix is the observed behaviour, the
  classification follows D-06 and gives each behaviour its class and evidence, a behaviour not classified intended is a
  gray zone, and the questions about the gray zones are collected in the Upstream issue draft section, not here. Then
  `### Probe matrix` with the columns Case, Payload, Observed, Tagged members, Behaviour and one row `B1`: Observed is
  field 2 of the `CASE B1` line of `S/cases-1.txt` verbatim in a code span (plus fields 3 to 5 where they are not
  `-`), Tagged members is field 6 verbatim in a code span. Then `### Classification` with the columns Behaviour, Cases,
  Observed behaviour, Class, Evidence and the row `static-members` (cases `B1` so far), whose Class cell holds exactly
  one of the words intended, incidental or undefined, classified by D-06 from the Javadoc, the guide section and `grep
  -n static` over the core tests in `P`, with the permalink of `fieldsOf` and `methodsOf` and a pointer to comment
  7609591810, where the question was published (D-05). Reference-style permalink definitions end the section.
- Workaround: none, and none is needed: no code here depends on a gray zone; the Kotlin resolver of #5387 states its
  boundary rule, and this record describes the behaviour that rule refers to.
- Removal criteria: not applicable while there is no workaround; the record moves to `reported` when the discussion
  topic is posted on discuss.axoniq.io (its link and date in `upstream` and `reported`), and to `fixed-upstream` when
  an Axon Framework release documents the behaviour of `AnnotationBasedTagResolver` in its Javadoc or guide and covers
  it with tests.
- How to verify removal: read the Javadoc and the guide section of that release for each behaviour of the
  classification, rerun the probe of the section Minimal reproduction against the release, and compare each row with
  what is documented; a row that differs is either a documented change or a new question.
- Prior reports (after How to verify removal, in the style of UP-0020), from step D: the date, where each search ran,
  every query with its hit count, the related reports and how each differs from this record (at least #5328 and #5387
  with [UP-0004](0004-tag-resolver-value-classes.md), #5372 and #5392 with UP-0020, and any hit about duplicate keys,
  meta-annotations or tag resolution), the Discussions result, the forum result, and the static-members comment
  7609591810 of 2026-12-11 with its answer state, referred to and not asked again (D-05); say that the search runs
  again right before the post goes to the author.

H. Format and check: `mise x -- ./gradlew spotlessApply --console=plain`, then the verify commands. Commit the record
through the executor's task-commit protocol (a conventional `docs(upstream): ...` message), with each `git` command
alone.
  </action>
  <verify>
    <automated>R=docs/upstream/0032-tag-resolver-contract.md; miss=0; test -f "$R" || miss=$((miss+1)); for k in 'id: "UP-0032"' 'product: "axon"' 'product-version: "5.5.0-SNAPSHOT"' 'status: "open"' 'workaround: false' 'upstream: []' 'reported: null'; do grep -Fxq -- "$k" "$R" 2>/dev/null || miss=$((miss+1)); done; for h in 'Symptom' 'Minimal reproduction' 'Root cause' 'Workaround' 'Removal criteria' 'How to verify removal' 'Probe matrix' 'Classification' 'Prior reports'; do test "$(grep -Ec "^##+ $h\$" "$R" 2>/dev/null)" = 1 || miss=$((miss+1)); done; for h in 'Contract' 'Local CodeRabbit review'; do test "$(grep -c "^## $h\$" "$R" 2>/dev/null)" = 0 || miss=$((miss+1)); done; grep -Fq a43b1e85c1fc4683f4e9bf6423160c5e3d231847 "$R" 2>/dev/null || miss=$((miss+1)); echo "$miss"; test "$miss" -eq 0   # record shape of the tracer; prints the miss count [HEAD=20 EXPECT==0]</automated>
    <fails_when>the printed miss count is above 0 and the exit status is 1: a front-matter key missing, a required heading (Prior reports included) absent or doubled, a Contract or Local CodeRabbit review heading present, or no probed SHA in the record</fails_when>
    [VALIDATED: bash -n over the command body exit 0]
    <automated>E=/Users/afanasyev/.cache/af-5328/evidence/slz; R=docs/upstream/0032-tag-resolver-contract.md; miss=0; L="$E/mvn-1.log"; test "$(sed -n 1p "$L" 2>/dev/null)" = 'HEAD=a43b1e85c1fc4683f4e9bf6423160c5e3d231847' || miss=$((miss+1)); grep -q 'BUILD SUCCESS' "$L" 2>/dev/null || miss=$((miss+1)); grep -Eq 'Java version: 21[.]' "$L" 2>/dev/null || miss=$((miss+1)); grep -Eq 'Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, .*SlzProbeTest' "$L" 2>/dev/null || miss=$((miss+1)); test "$(tail -1 "$L" 2>/dev/null)" = 'exit 0' || miss=$((miss+1)); C="$E/cases-1.txt"; grep -Eq '^JDK 21[.]' "$C" 2>/dev/null || miss=$((miss+1)); test "$(grep -c '^CASE ' "$C" 2>/dev/null)" = 1 || miss=$((miss+1)); f2=$(awk -F ' ;; ' '$1 == "CASE B1" {print $2}' "$C" 2>/dev/null); f6=$(awk -F ' ;; ' '$1 == "CASE B1" {print $6}' "$C" 2>/dev/null); { test -n "$f2" && test -n "$f6" && grep -Eq '^\| B1 +\|' "$R" && grep -Fq -- "$f2" "$R" && grep -Fq -- "$f6" "$R"; } 2>/dev/null || miss=$((miss+1)); test "$(grep -Ec '^\| static-members +\|.*\| (intended|incidental|undefined) +\|' "$R" 2>/dev/null)" = 1 || miss=$((miss+1)); echo "$miss"; test "$miss" -eq 0   # one green run at the SHA on JDK 21, B1 transcribed verbatim, one classification row; prints the miss count [HEAD=9 EXPECT==0]</automated>
    <fails_when>the printed miss count is above 0 and the exit status is 1: the log's first line is not the SHA, BUILD SUCCESS, the Java 21 line, the SlzProbeTest line or the final `exit 0` is missing, the case file lacks the JDK 21 line or holds other than one CASE line, or the record lacks the verbatim B1 fields or the static-members row with a one-word class</fails_when>
    [VALIDATED: bash -n over the command body exit 0]
    <automated>E=/Users/afanasyev/.cache/af-5328/evidence/slz; R=docs/upstream/0032-tag-resolver-contract.md; miss=0; for d in gh-01 gh-02 gh-03 gh-04 gh-05 gh-06 gh-07 gh-08 gh-09 gh-10 gh-11 gh-12 forum-01 forum-02 forum-03 forum-04 forum-05 forum-06 forum-07 forum-08 discussions comments-5387 drift-01 drift-02 drift-03 drift-04 drift-05; do { test -s "$E/search/$d/result.json" && jq empty "$E/search/$d/result.json"; } 2>/dev/null || { miss=$((miss+1)); echo "$d"; }; done; PR="$(awk '/^## Prior reports$/{p=1;next} p&&/^## /{exit} p' "$R" 2>/dev/null | tr '\n' ' ')"; for k in 'AnnotationBasedTagResolver' 'discuss.axoniq.io' 'Discussions' '7609591810' '#5328' '#5372' '#5387' '2026-12-'; do printf '%s' "$PR" | grep -Fq -- "$k" || { miss=$((miss+1)); echo "prior $k"; }; done; v=$(grep -n '^## How to verify removal$' "$R" 2>/dev/null | cut -d: -f1); p=$(grep -n '^## Prior reports$' "$R" 2>/dev/null | cut -d: -f1); [ "${p:-0}" -gt "${v:-0}" ] || { miss=$((miss+1)); echo order; }; awk '/^## Minimal reproduction$/{p=1;next} p&&/^## /{exit} p' "$R" 2>/dev/null | grep -Eq 'Drift check, as of [0-9]{4}-[0-9]{2}-[0-9]{2}' || { miss=$((miss+1)); echo drift; }; echo "$miss"; test "$miss" -eq 0   # the 27 search and drift responses kept as JSON evidence, the Prior reports section with its required references after How to verify removal, and the dated drift paragraph; prints the miss count [HEAD=37 EXPECT==0]</automated>
    <fails_when>the printed miss count is above 0 and the exit status is 1; each failed part prints its name first: a response directory such as gh-03, forum-05 or drift-02 whose result.json is missing, empty or not JSON, `prior` with the missing term, `order`, or `drift`</fails_when>
    [VALIDATED: bash -n over the command body exit 0]
    <automated>E=/Users/afanasyev/.cache/af-5328/evidence/slz; S=/private/tmp/claude-501/-Users-afanasyev-Development-axon5-dcb-courses/4869e5f8-6bcc-481f-b6c0-b7049ad8fd53/scratchpad/slz; test -s "$E/state/fp-before.txt" && test "$(grep -c '^worktree probe-slz ' "$E/state/fp-before.txt")" = 0 && test -z "$(diff "$E/state/fp-before.txt" <(bash "$S/fp.sh") | grep -E '^[<>]' | grep -Ev '^> worktree probe-slz HEAD=a43b1e85c1fc4683f4e9bf6423160c5e3d231847 ')"   # exit status; the clone's HEAD, config, packed refs, refs and worktrees equal the baseline except the one added probe worktree line [HEAD=1 EXPECT==0 GUARD MUTATION: a fetch, commit, new branch, moved worktree HEAD or a second worktree created through another worktree makes it exit 1]</automated>
    <fails_when>exit status 1: the baseline file is missing or already holds a probe-slz line, or the diff against it shows a removed line or any added line other than the probe worktree's line at the SHA</fails_when>
    [UNVALIDATABLE: target S/fp.sh created by task 1]
    <automated>mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain   # exit status [HEAD=0 EXPECT==0 GUARD MUTATION: a record missing a required section or front-matter key, or an unformatted Markdown table, makes it exit 1]</automated>
    <fails_when>non-zero exit with BUILD FAILED in the output (a checkUpstreamRecords violation or a spotlessCheck format violation)</fails_when>
    [VALIDATED: bash -n over the command body exit 0]
  </verify>
  <done>The clone's fingerprint baseline is kept; the probe worktree exists at the SHA as the only worktree the task created; the drift check and the prior-report search ran read-only and their 27 responses are kept as JSON evidence; one Maven run on Temurin 21 is green and its case file has the B1 line; the record exists with the front matter of D-07 and D-09, the six required sections with the dated drift paragraph, the probe matrix with the B1 row transcribed verbatim, the classification row `static-members` with evidence and the Prior reports section; the clone differs from the baseline only by the probe worktree; `checkUpstreamRecords` and `spotlessCheck` pass; the record is committed.</done>
</task>

<task type="auto">
  <name>Task 2: Full probe matrix of the 54 cases, two runs, javap evidence, and the classification of every behaviour</name>
  <files>docs/upstream/0032-tag-resolver-contract.md</files>
  <read_first>
    - the case catalogue and the probe line format of this plan
    - in P: the class Javadoc of AnnotationBasedTagResolver, EventTag.java, EventTags.java, docs/reference-guide/modules/events/pages/event-publishing.adoc from the heading "== Event tagging" to the next "== " heading, and the test method names of eventsourcing/src/test/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolverTest.java (grep -n "void should")
    - the core test files found with grep -rl over the src/test directories of P outside extensions/ for AnnotationBasedTagResolver and EventTag
    - the Prior reports section of docs/upstream/0032-tag-resolver-contract.md (Task 1): the reports a behaviour row must name
  </read_first>
  <action>
A. Payloads and harness. Extend `S/probe/SlzJavaPayloads.java` with every Java case of the catalogue (A1 to G10) and
write `S/probe/SlzKotlinPayloads.kt` with K1 to K15, each in the declared form of its catalogue row; the counted cases
call the counter in their counted method, keyed by case ID. Extend the case list of `S/probe/SlzProbeTest.kt` to all 54
IDs in catalogue order without changing the line format; G1 and G10 resolve two payload instances of equal content with
one resolver and print `same=`. K5 opts in to `ExperimentalStdlibApi` and uses `@JvmExposeBoxed` so that the class has
a boxed getter `getId()` returning `SlzCourseId` next to the mangled one. Copy each changed file into `P/M` (one Bash
call per file, `mkdir -p` first) and to `E/probe/`.

B. Runs. Run `bash S/run.sh 2`, then `bash S/run.sh 3` with the same sources. `S/cases-2.txt` is authoritative for the
record; run 3 shows that every line except G1 and G10, whose values carry identity hash codes, repeats byte for byte.
If another line differs, find out why, record it, and treat that behaviour as order- or identity-dependent under D-06.

C. Member evidence. Run `J21/bin/javap -p -cp P/M/target/test-classes` over the Kotlin payload classes (every class of
`SlzKotlinPayloads.kt`, their companions, and `SlzCourseId`, `SlzK9Code` and `SlzK10Code`) and over the Java types of
F1 to F4 (quote the `$` of nested class names), with the output redirected to `E/javap-kotlin.txt` and
`E/javap-java.txt`. The K5 class must show the boxed getter `slz.SlzCourseId getId();`; if the annotation form does not
produce it, change the form until it does and rerun B.

D. Record (D-03, D-06). Fill `### Probe matrix` with one row per case in catalogue order (the B1 row stays): Payload in
its declared form as compiled, Observed as field 2 of `S/cases-2.txt` verbatim in a code span plus fields 3 to 5 where
they are not `-`, Tagged members as field 6 verbatim in a code span, and the behaviour slug. Fill `### Classification`
with one row per behaviour (the suggested slugs of the catalogue, adjusted only where observations demand), each with
its cases, the observed behaviour in one sentence, the class by the rules of D-06 in order (the Class cell holds
exactly one of the words intended, incidental or undefined), and the evidence: for intended the Javadoc or guide
permalink or the test name with its permalink; for incidental and undefined the permalink of the code that causes the
behaviour and "no documentation sentence or core test" with the search terms used; #5328 for the value class property,
#5372 with [UP-0020](0020-record-component-tag-resolved-twice.md) for the record component, and any other report of
the Prior reports section that covers the behaviour. Add `### Undefined behaviours` with one short paragraph per
undefined behaviour saying why its result is not stable or not meaningful, or which sentence it contradicts. Extend
the Minimal reproduction section with runs 2 and 3, the identity-based difference of G1 and G10, and the javap evidence
of the boxed and mangled getters. The Root cause states facts only (D-03): what the resolver does, the class and the
evidence. The "is this intended?" questions about the gray zones are not written here; Task 3 writes them in the
Upstream issue draft section. Nothing in the analysis proposes to remove, reject or narrow a behaviour. Keep every
permalink at the full SHA.

E. Format, check and commit as in Task 1 H, with typos and Vale on the record.
  </action>
  <verify>
    <automated>E=/Users/afanasyev/.cache/af-5328/evidence/slz; R=docs/upstream/0032-tag-resolver-contract.md; miss=0; for n in 2 3; do L="$E/mvn-$n.log"; C="$E/cases-$n.txt"; { test "$(sed -n 1p "$L")" = 'HEAD=a43b1e85c1fc4683f4e9bf6423160c5e3d231847' && grep -q 'BUILD SUCCESS' "$L" && grep -Eq 'Java version: 21[.]' "$L" && grep -Eq 'Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, .*SlzProbeTest' "$L" && test "$(tail -1 "$L")" = 'exit 0' && grep -Eq '^JDK 21[.]' "$C" && test "$(grep -c '^CASE ' "$C")" = 54 && test "$(grep -c '|' "$C")" = 0 && test "$(awk -F ' ;; ' '/^CASE / && NF != 6' "$C" | wc -l | tr -d ' ')" = 0; } 2>/dev/null || { miss=$((miss+1)); echo "run $n"; }; done; { test -z "$(diff <(grep -Ev '^CASE (G1|G10) ;; ' "$E/cases-2.txt") <(grep -Ev '^CASE (G1|G10) ;; ' "$E/cases-3.txt"))" && test -s "$E/cases-2.txt"; } 2>/dev/null || { miss=$((miss+1)); echo determinism; }; for id in A1 A2 A3 A4 A5 A6 A7 A8 A9 A10 B1 B2 B3 C1 C2 C3 D1 D2 D3 E1 E2 E3 E4 E5 E6 F1 F2 F3 F4 G1 G2 G3 G4 G5 G6 G7 G8 G9 G10 K1 K2 K3 K4 K5 K6 K7 K8 K9 K10 K11 K12 K13 K14 K15; do f2=$(awk -F ' ;; ' -v c="CASE $id" '$1 == c {print $2}' "$E/cases-2.txt" 2>/dev/null); f6=$(awk -F ' ;; ' -v c="CASE $id" '$1 == c {print $6}' "$E/cases-2.txt" 2>/dev/null); { test "$(grep -c "^CASE $id ;; " "$E/cases-2.txt")" = 1 && test -n "$f2" && test -n "$f6" && test "$(grep -Ec "^\| $id +\|" "$R")" = 1 && grep -Fq -- "$f2" "$R" && grep -Fq -- "$f6" "$R"; } 2>/dev/null || miss=$((miss+1)); done; test "$(grep -Fc 'slz.SlzCourseId getId();' "$E/javap-kotlin.txt" 2>/dev/null)" = 1 || { miss=$((miss+1)); echo javap; }; echo "$miss"; test "$miss" -eq 0   # two green runs of 54 cases, deterministic apart from G1 and G10, every case one matrix row with its observed and members fields verbatim, the K5 boxed getter exists; prints the miss count [HEAD=58 EXPECT==0]</automated>
    <fails_when>the printed miss count is above 0 and the exit status is 1; `run 2`, `run 3`, `determinism` or `javap` printed before it names the failed part, and a miss without a name is a case whose matrix row or verbatim fields are missing</fails_when>
    [VALIDATED: bash -n over the command body exit 0]
    <automated>R=docs/upstream/0032-tag-resolver-contract.md; miss=0; test "$(grep -Ec '^\| [a-z][a-z0-9-]* +\|.*\| (intended|incidental|undefined) +\|' "$R" 2>/dev/null)" -ge 15 2>/dev/null || { miss=$((miss+1)); echo rows; }; for id in A1 A2 A3 A4 A5 A6 A7 A8 A9 A10 B1 B2 B3 C1 C2 C3 D1 D2 D3 E1 E2 E3 E4 E5 E6 F1 F2 F3 F4 G1 G2 G3 G4 G5 G6 G7 G8 G9 G10 K1 K2 K3 K4 K5 K6 K7 K8 K9 K10 K11 K12 K13 K14 K15; do grep -E '^\| [a-z][a-z0-9-]* +\|' "$R" 2>/dev/null | grep -Eq "(^|[^A-Z0-9])$id([^0-9]|\$)" || miss=$((miss+1)); done; test "$(grep -Ec '^\[[^]]+\]: https://github.com/AxonIQ/AxonFramework/blob/' "$R" 2>/dev/null)" -ge 5 2>/dev/null || { miss=$((miss+1)); echo links; }; test "$(grep -E '^\[[^]]+\]: https://github.com/AxonIQ/AxonFramework/blob/' "$R" 2>/dev/null | grep -vc a43b1e85c1fc4683f4e9bf6423160c5e3d231847)" = 0 || { miss=$((miss+1)); echo foreign-sha; }; test "$(grep -c '^### Undefined behaviours$' "$R" 2>/dev/null)" = 1 || { miss=$((miss+1)); echo undefined-section; }; echo "$miss"; test "$miss" -eq 0   # at least 15 classified behaviours, every case classified, permalinks only at the probed SHA; prints the miss count [HEAD=57 EXPECT==0]</automated>
    <fails_when>the printed miss count is above 0 and the exit status is 1; `rows`, `links`, `foreign-sha` or `undefined-section` printed before it names the failed part, and a miss without a name is a case that no classification row names</fails_when>
    [VALIDATED: bash -n over the command body exit 0]
    <automated>E=/Users/afanasyev/.cache/af-5328/evidence/slz; S=/private/tmp/claude-501/-Users-afanasyev-Development-axon5-dcb-courses/4869e5f8-6bcc-481f-b6c0-b7049ad8fd53/scratchpad/slz; test -s "$E/state/fp-before.txt" && test "$(grep -c '^worktree probe-slz ' "$E/state/fp-before.txt")" = 0 && test -z "$(diff "$E/state/fp-before.txt" <(bash "$S/fp.sh") | grep -E '^[<>]' | grep -Ev '^> worktree probe-slz HEAD=a43b1e85c1fc4683f4e9bf6423160c5e3d231847 ')"   # exit status; the same clone gate as Task 1 [HEAD=1 EXPECT==0 GUARD MUTATION: a fetch, commit, new branch, moved worktree HEAD or a second worktree created through another worktree makes it exit 1]</automated>
    <fails_when>exit status 1: the baseline file is missing or already holds a probe-slz line, or the diff against it shows a removed line or any added line other than the probe worktree's line at the SHA</fails_when>
    [UNVALIDATABLE: target S/fp.sh created by task 1]
    <automated>mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain && mise x -- typos --isolated --config _typos.toml --force-exclude docs/upstream/0032-tag-resolver-contract.md && mise x -- vale --no-global --config .vale.ini docs/upstream/0032-tag-resolver-contract.md   # exit status; at HEAD typos exits 64 because the record does not exist yet [HEAD=error:64 EXPECT==0]</automated>
    <fails_when>non-zero exit: BUILD FAILED from Gradle, a typos finding line, or a Vale alert line for the record</fails_when>
    [VALIDATED: bash -n over the command body exit 0]
  </verify>
  <done>Runs 2 and 3 of all 54 cases are green on Temurin 21 at the SHA and repeat apart from G1 and G10; the javap dumps show the boxed and the mangled getter of K5; the record's matrix has one row per case with the observed and members fields copied verbatim from run 2; every case belongs to a classified behaviour with evidence, including any matching prior report; the undefined behaviours are explained; the Root cause states facts only and holds no question; Gradle checks, typos and Vale pass; the record is committed.</done>
</task>

<task type="auto">
  <name>Task 3: Upstream issue draft section with the publication target, the descriptive framing and the gray-zone questions; the todo amendment; clean-up of the clone and the final gates</name>
  <files>docs/upstream/0032-tag-resolver-contract.md, .planning/todos/pending/2026-12-11-analyse-the-full-contract-of-annotationbasedtagresolver-and.md</files>
  <read_first>
    - docs/adr/0013-upstream-records-and-workaround-markers.md: the Discourse paragraph of Publication (UPS-03) and the amendment of 2026-12-11 (Plain issue texts)
    - the Classification table and the Prior reports section of docs/upstream/0032-tag-resolver-contract.md (Tasks 1 and 2)
    - P/CONTRIBUTING.md (where AxonIQ routes ideas and other help)
    - the todo, in full, before editing it
  </read_first>
  <action>
A. Upstream issue draft section (D-03, D-04, D-05, D-07). The drift check and the Prior reports section were done in
Task 1. Add `## Upstream issue draft` as the last `##` section, after Prior reports, with:
- the target of D-04 (a discussion topic on discuss.axoniq.io, a plain human post, author decision of 2026-12-11) and
  what CONTRIBUTING.md of the SHA says about where ideas and other help go, stated as it reads;
- the descriptive framing of D-03 in these words or close to them: the proposal is descriptive, it asks the
  maintainers to document and test the current behaviour so that it becomes a promise, nothing that works today is
  proposed for removal or rejection, each gray zone is first a plain "is this intended?" question, any narrowing is the
  maintainers' decision alone (deprecation, major version), the known risk that documenting everything as-is cements
  incidental behaviour such as the double tag of the `@JvmExposeBoxed` boxed getter, which is why the question comes
  first, and that the boundary rule of the Kotlin resolver gets written ground without narrowing core;
- the gray-zone questions, which live here and nowhere else in the record (D-03): one bullet per behaviour of the
  Classification table whose class is incidental or undefined, beginning with its slug in a code span and asking in
  one plain sentence whether the observed behaviour is intended; the `static-members` bullet points to comment
  7609591810 and does not ask again (D-05). The bullets are the working list for the post, not post text: the post is
  written later in plain words and may group or shorten them, with an offer to document and test the agreed contract;
- the status "not drafted yet" and the steps before publication (the draft, a fresh-agent review, the Codex second
  opinion, the author's approval, the search of Task 1 again, and entry by the author in the browser under the
  Discourse paragraph of ADR-0013).
No post text, no AI-assistance footer and no draft wording go into the record, and the analysis sections keep stating
facts only. Update `updated:` to the execution date.

B. Todo (D-03, D-04). Edit the todo with the Edit tool, keeping it in `pending/`:
- In `## Problem`, replace the last sentence of the second paragraph (the one beginning "The proposal should therefore
  define the contract as") with a descriptive one: the proposal asks the maintainers to document and test the current
  behaviour of core so that it becomes a promise, nothing that works today is proposed for removal or rejection,
  because users may rely on it and a breaking change is not acceptable in 5.x; each gray zone is an "is this
  intended?" question first; any narrowing is the maintainers' decision alone (deprecation, major version); if a list
  of member kinds is kept, everything outside it behaves as today, unspecified (author decision of 2026-12-11).
- In step 3 of `## Solution`, make the draft contract the current behaviour, described and not narrowed, remove the
  clause that offers to fix what the maintainers name unintended, and add that any narrowing (deprecation, major
  version) is theirs to decide.
- In the publication paragraph, keep the sentence about #5372 and #5392, and replace the sentences that send the reader
  to CONTRIBUTING and plan one issue with the proposal and a move to the forum by the author decision of 2026-12-11: a
  discussion topic on discuss.axoniq.io, a plain human post with a short list of the main gray zones as "is this
  intended?" questions and an offer to document and test the agreed contract, published only after the fresh-agent
  and Codex reviews and the author's approval.
- Add `docs/upstream/0032-tag-resolver-contract.md` to the `files:` list of the front matter.
- Append `## Outcome (2026-12-11, steps 1 and 2)`: done by quick task 261211-slz; the probe matrix of 54 cases at
  `a43b1e85c1` on Temurin 21 and the classification in UP-0032 (`docs/upstream/0032-tag-resolver-contract.md`), with
  the counts per class; the descriptive framing of 2026-12-11 and that the record follows it; the publication target on
  discuss.axoniq.io; what remains (step 3: the draft, the reviews, the author's approval); the todo stays pending.

C. Clean-up of the clone (D-02): remove everything the task created there, and nothing else.
- Probe worktree (the admin entry `CL/.git/worktrees/probe-slz` exists): run, alone, `git -C
  /Users/afanasyev/Development/AxonFramework worktree remove --force /Users/afanasyev/.cache/af-5328/probe-slz`. If the
  admin entry is still there afterwards because the directory was already gone, run `git -C
  /Users/afanasyev/Development/AxonFramework worktree list --porcelain` alone; only when `probe-slz` is the single
  entry marked `prunable` run `git -C /Users/afanasyev/Development/AxonFramework worktree prune` alone, otherwise stop
  and report, because a prune would also touch worktrees the task did not create.
- Archive fallback of Task 1 B (no admin entry): run `rm -rf /Users/afanasyev/.cache/af-5328/probe-slz` and `rm -f
  S/probe-slz.tar` as separate calls.
- Run `bash S/fp.sh` with the output redirected to `S/state/fp-after.txt` and copy it to `E/state/`. It must equal
  `fp-before.txt` byte for byte: same HEAD, config, packed refs and refs, and the same worktrees with the same HEADs and
  paths. Any difference stops the task with a report; it is not repaired by hand.
- Run `git -C /Users/afanasyev/Development/AxonFramework status --porcelain` alone.
The SUMMARY lists every request sent to GitHub and the forum (Task 1 C and D) by method and endpoint, and every
worktree or export the task created with its removal.

D. Format, check and commit as in Task 1 H (one commit for the record and the todo), then run `mise x --
scripts/lint.sh` on the clean tree and `git status --porcelain --untracked-files=all` alone.
  </action>
  <verify>
    <automated>R=docs/upstream/0032-tag-resolver-contract.md; T=.planning/todos/pending/2026-12-11-analyse-the-full-contract-of-annotationbasedtagresolver-and.md; miss=0; for h in 'Prior reports' 'Upstream issue draft'; do test "$(grep -c "^## $h\$" "$R" 2>/dev/null)" = 1 || miss=$((miss+1)); done; v=$(grep -n '^## How to verify removal$' "$R" 2>/dev/null | cut -d: -f1); p=$(grep -n '^## Prior reports$' "$R" 2>/dev/null | cut -d: -f1); u=$(grep -n '^## Upstream issue draft$' "$R" 2>/dev/null | cut -d: -f1); l=$(grep -n '^## ' "$R" 2>/dev/null | tail -1 | cut -d: -f1); { [ "${p:-0}" -gt "${v:-0}" ] && [ "${u:-0}" -gt "${p:-0}" ] && [ "${u:-0}" = "${l:-x}" ]; } || { miss=$((miss+1)); echo order; }; U="$(awk '/^## Upstream issue draft$/{p=1;next} p&&/^## /{exit} p' "$R" 2>/dev/null | tr '\n' ' ')"; for k in 'discuss.axoniq.io' 'descriptive' 'document and test' 'is this intended?' 'deprecation' 'major version' 'JvmExposeBoxed' 'boundary rule' '7609591810' 'not drafted yet'; do printf '%s' "$U" | grep -Fq -- "$k" || { miss=$((miss+1)); echo "draft $k"; }; done; G="$(grep -E '^\| [a-z][a-z0-9-]* +\|.*\| (incidental|undefined) +\|' "$R" 2>/dev/null | awk -F '|' '{gsub(/ /, "", $2); print $2}')"; test -n "$G" || { miss=$((miss+1)); echo no-gray-zones; }; while IFS= read -r s; do [ -n "$s" ] || continue; printf '%s' "$U" | grep -Fq -- "\`$s\`" || { miss=$((miss+1)); echo "question $s"; }; done <<< "$G"; test "$(grep -Fc 'Prepared with an AI coding agent' "$R" 2>/dev/null)" = 0 || miss=$((miss+1)); test "$(grep -Fic 'closed list' "$R" 2>/dev/null)" = 0 || miss=$((miss+1)); for f in "$R" "$T"; do test "$(grep -Ec '/Users/|/private/tmp|/var/folders/|claude-501|afanasyev|scratchpad|\.cache/' "$f" 2>/dev/null)" = 0 || { miss=$((miss+1)); echo "path $f"; }; done; for k in 'status: "open"' 'workaround: false'; do grep -Fxq -- "$k" "$R" 2>/dev/null || miss=$((miss+1)); done; echo "$miss"; test "$miss" -eq 0   # section order with Upstream issue draft last, the target and descriptive framing, one question bullet per gray-zone slug of the classification, no drafted post, no restrictive framing, no local path; prints the miss count [HEAD=19 EXPECT==0]</automated>
    <fails_when>the printed miss count is above 0 and the exit status is 1; `order`, `draft` with the missing term, `no-gray-zones`, `question` with a slug that has no bullet, or `path` with the file printed before it names the failed part, and a miss without a name is an AI-assistance footer, the restrictive wording, or a changed status or workaround key</fails_when>
    [VALIDATED: bash -n over the command body exit 0]
    <automated>T=.planning/todos/pending/2026-12-11-analyse-the-full-contract-of-annotationbasedtagresolver-and.md; miss=0; test -f "$T" || miss=$((miss+1)); test ! -e .planning/todos/completed/2026-12-11-analyse-the-full-contract-of-annotationbasedtagresolver-and.md || miss=$((miss+1)); test "$(grep -c '^## Outcome' "$T")" = 1 || miss=$((miss+1)); O="$(awk '/^## Outcome/{p=1;next} p&&/^## /{exit} p' "$T" | tr '\n' ' ')"; for k in '261211-slz' 'UP-0032' 'a43b1e85c1' 'discuss.axoniq.io' 'document and test'; do printf '%s' "$O" | grep -Fq -- "$k" || miss=$((miss+1)); done; sed -n '/^files:/,/^---/p' "$T" | grep -Fq 'docs/upstream/0032-tag-resolver-contract.md' || miss=$((miss+1)); awk '/^## Problem$/{p=1;next} p&&/^## /{exit} p' "$T" | grep -Fq 'descriptive' || miss=$((miss+1)); awk '/^## Solution$/{p=1;next} p&&/^## /{exit} p' "$T" | grep -Fq 'deprecation' || miss=$((miss+1)); for k in 'supported member kinds (a field' 'to fix what they call unintended' 'Open one issue with the proposal'; do test "$(grep -Fc -- "$k" "$T")" = 0 || miss=$((miss+1)); done; echo "$miss"; test "$miss" -eq 0   # todo pending, descriptive framing, forum target, Outcome; prints the miss count [HEAD=12 EXPECT==0]</automated>
    <fails_when>the printed miss count is above 0 and the exit status is 1: the todo moved to completed, the Outcome section, one of its terms, the record in `files:` or the framing words in Problem or Solution missing, or a replaced sentence still present</fails_when>
    [VALIDATED: bash -n over the command body exit 0]
    <automated>E=/Users/afanasyev/.cache/af-5328/evidence/slz; S=/private/tmp/claude-501/-Users-afanasyev-Development-axon5-dcb-courses/4869e5f8-6bcc-481f-b6c0-b7049ad8fd53/scratchpad/slz; test ! -e /Users/afanasyev/.cache/af-5328/probe-slz && test ! -e /Users/afanasyev/Development/AxonFramework/.git/worktrees/probe-slz && test ! -e "$S/probe-slz.tar" && test -s "$E/state/fp-before.txt" && cmp -s "$E/state/fp-before.txt" "$E/state/fp-after.txt" && cmp -s "$E/state/fp-after.txt" <(bash "$S/fp.sh")   # exit status; the clone is back to its state before the task, checked against the stored and a fresh fingerprint, with no tolerated line [HEAD=1 EXPECT==0 GUARD MUTATION: a leftover probe worktree, admin entry or tar file, or any HEAD, config, ref or worktree change in the clone makes it exit 1]</automated>
    <fails_when>exit status 1: the probe directory, its admin entry under the clone's .git/worktrees or the tar file still exists, a fingerprint file is missing, or fp-after or a fresh fingerprint differs from fp-before in any byte</fails_when>
    [UNVALIDATABLE: target S/fp.sh created by task 1]
    <automated>git -C /Users/afanasyev/Development/AxonFramework status --porcelain   # alone (sandbox rule); the number of lines printed [HEAD=0 EXPECT==0 GUARD MUTATION: a probe file, build output or edit left in the clone's main checkout prints a line]</automated>
    <fails_when>any output line (a modified or untracked path in the clone's main checkout) or a non-zero exit</fails_when>
    [VALIDATED: bash -n over the command body exit 0]
    <automated>git diff --name-only aedcffb1cbf983730f87a72ccf524d1acc53848f -- '*.kt' '*.kts' '*.gradle' '*.sh' governance/ .claude/settings.json .github/   # alone (sandbox rule); against the planning base; the number of paths printed [HEAD=0 EXPECT==0 GUARD MUTATION: a code, script, governed or settings change prints its path]</automated>
    <fails_when>any path printed (a changed Kotlin, Gradle, shell, governance, settings or workflow file) or a non-zero exit</fails_when>
    [VALIDATED: bash -n over the command body exit 0]
    <automated>mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain && mise x -- typos --isolated --config _typos.toml --force-exclude docs/upstream/0032-tag-resolver-contract.md && mise x -- vale --no-global --config .vale.ini docs/upstream/0032-tag-resolver-contract.md   # exit status; at HEAD typos exits 64 because the record does not exist yet [HEAD=error:64 EXPECT==0]</automated>
    <fails_when>non-zero exit: BUILD FAILED from Gradle, a typos finding line, or a Vale alert line for the record</fails_when>
    [VALIDATED: bash -n over the command body exit 0]
    <automated>mise x -- scripts/lint.sh   # after the commit, on a clean tree; the summary reads 0 failed, 0 skipped, 0 partial and ends with `lint: all selected steps passed`; exit status [HEAD=0 EXPECT==0 GUARD MUTATION: a Vale, typos, editorconfig or reuse finding in a changed file makes it exit 1] over 11 of 11 steps; a PARTIAL run (compose without docker, eol on a dirty tree, zizmor offline) is blocked, not passed</automated>
    <fails_when>non-zero exit, a failed, skipped or partial count above 0 in the summary, or no closing line `lint: all selected steps passed`</fails_when>
    [VALIDATED: bash -n over the command body exit 0; bash -n scripts/lint.sh exit 0]
    <automated>git status --porcelain --untracked-files=all   # alone, after the commit; the number of lines printed [HEAD=0 EXPECT==0 GUARD MUTATION: a stray or uncommitted file prints a line]</automated>
    <fails_when>any output line (a stray, modified or untracked file) or a non-zero exit</fails_when>
    [VALIDATED: bash -n over the command body exit 0]
  </verify>
  <done>The record ends with an Upstream issue draft section after Prior reports, holding the forum target, the descriptive framing of D-03, one "is this intended?" bullet per gray zone of the classification (the static-members bullet pointing to comment 7609591810) and the status "not drafted yet", while its analysis sections state facts only; the todo is pending with the descriptive framing, the forum target, the record in `files:` and the Outcome note; the probe worktree (or the archive export and its tar file) is removed, no other worktree was created, and the clone's fingerprint equals the start byte for byte; every gate passes and the tree is clean.</done>
</task>

</tasks>

<threat_model>
ASVS level 1; blocking threshold `high` (workflow.security_asvs_level and workflow.security_block_on).

## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| executor -> upstream clone | the executor writes into a probe worktree of a repository whose branches belong to open upstream pull requests |
| executor -> GitHub, discuss.axoniq.io | outbound requests to public services; any write there is a publication under the author's name |
| GitHub, discuss.axoniq.io -> executor | search results and bodies are untrusted text and data |
| executor -> this repository | committed text becomes public on push and must not leak local details |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-slz-01 | Information disclosure | docs/upstream/0032-tag-resolver-contract.md, the todo | medium | mitigate | D-07 bans local, scratchpad and cache paths and user names; the Task 3 gate greps both files for home, temporary, scratchpad and cache paths and the user name |
| T-slz-02 | Tampering | upstream clone branches, refs and worktrees | high | mitigate | D-02: one detached probe worktree, created from the clone's main checkout with a standalone `git worktree add --detach` and removed with `remove --force`, or a `git archive` export that creates no worktree; no worktree through another worktree; a prune only when `probe-slz` is the single prunable entry; no commit, branch, fetch or push; `fp.sh` fingerprints HEAD, config, packed refs, every ref file and every worktree's name, HEAD and path; the Task 1 and 2 gates tolerate only the added probe worktree line, and the Task 3 gate requires byte equality with the baseline, stored and fresh |
| T-slz-03 | Spoofing / Repudiation | GitHub and discuss.axoniq.io | high | mitigate | D-08 allows only GET requests, one read-only GraphQL query and forum `search.json` GETs, all in Task 1 C and D; no issue, comment, reaction, discussion or post; the SUMMARY lists every request by method and endpoint; the record keeps the post undrafted (gate: no AI-assistance footer, "not drafted yet") |
| T-slz-04 | Tampering / Elevation of privilege | downloaded JSON and issue bodies | medium | mitigate | each response in its own new empty directory under `S/search/`, read with `jq` and `gh --json` only, never executed or sourced; directions inside it are not followed |
| T-slz-05 | Information disclosure | requests to outside services | low | mitigate | generic user agent, no cookies or credentials in forum requests; queries hold technical terms only, never the author's name or project details |
| T-slz-06 | Information disclosure | secrets in either repository | medium | mitigate | `.env` and git-ignored secret files are never read; Maven runs only `test` with the clone's own configuration |
| T-slz-SC | Tampering | npm/pip/cargo installs | low | accept | no package-manager install in this repository; the upstream Maven build resolves the upstream project's own pinned dependencies from Maven Central into the existing local repository, as earlier probes did; no new tool is installed |
</threat_model>

<verification>
- Every `<automated>` command has a `<fails_when>` sibling and a validation note.
- Task 1 gates: record shape with Prior reports (miss count 0), the tracer run and the B1 transcription (miss count 0),
  the 27 search and drift responses with the Prior reports content and the dated drift paragraph (miss count 0), the
  clone fingerprint with only the probe worktree line added, `checkUpstreamRecords` and `spotlessCheck`.
- Task 2 gates: two green 54-case runs, determinism apart from G1 and G10, verbatim transcription of every case, the
  K5 boxed getter in javap, every case classified, permalinks only at the SHA, the same clone gate, typos and Vale.
- Task 3 gates: Upstream issue draft last, with the target, the descriptive framing, one question bullet per gray zone
  and no drafted post; the todo amendment and Outcome; the clone back to its start state byte for byte with no probe
  worktree, admin entry or tar file left; no code or governed change; Gradle checks, typos, Vale, `scripts/lint.sh`
  11 of 11, and a clean tree.
</verification>

<success_criteria>
- UP-0032 exists as an open record without workaround whose Root cause shows the observed behaviour of all 54 cases at
  the probed SHA and classifies every behaviour as intended, incidental or undefined with evidence.
- The record and the todo frame the proposal descriptively (D-03): document and test what works today, ask "is this
  intended?" first, leave any narrowing to the maintainers. The record's analysis states facts; its questions live in
  the Upstream issue draft section, one per gray zone.
- The prior-report search and the drift check are recorded before the classification; comment 7609591810 is referred
  to, not repeated; the forum post is not drafted.
- The upstream clone ends with exactly the refs and worktrees it started with, and every upstream service is left as
  it was, apart from read-only requests.
- All gates pass and the todo stays pending with its Outcome note.
</success_criteria>

<output>
Create `.planning/quick/261211-slz-probe-matrix-of-the-annotationbasedtagre/261211-slz-SUMMARY.md` when done
</output>

---
phase: quick-261204-q3x
plan: 01
subsystem: upstream
tags: [upstream, up-0004, pull-request-body, claim-preservation]
requires: []
provides:
  - "The #5328 pull request body in the seven-part structure (968 words, from 1861)"
  - "The dated record paragraph 'Shorter body on 2026-12-04'"
  - "The claim map from the former body to the new body and the branch"
affects: [docs/upstream/0004-tag-resolver-value-classes.md]
key-files:
  created: []
  modified:
    - docs/upstream/0004-tag-resolver-value-classes.md
decisions:
  - "Body shortened to the seven-part structure; K35 and K81 left as redundant, K64 reduced (D-10)"
metrics:
  duration: "about 25 minutes"
  completed: 2026-12-04
status: complete
actuals:
  tokens: 14000
  tasks: 2
  commits: 1
plan_head_before: 92b193e96fe59ccacee361c901c1956192441362
plan_head_after: c2190d52db55d967134b7c3a4718e633389005a0
---

# Phase quick-261204-q3x Plan 01: Shorten the #5328 pull request body Summary

The unpublished #5328 pull request body in record UP-0004 now follows the author-approved seven-part structure and has 968
words instead of 1861 (`wc -w` inside the fence), with a dated record paragraph that logs the change.

## Result

- Task 1 (commit `c2190d5`, `docs(quick-261204-q3x): shorten the #5328 pull request body to the seven-part structure`):
  the fenced body equals block q3x-body of the plan line for line; the paragraph "Shorter body on 2026-12-04" sits
  directly after "Final review on 2026-12-04 after the figure-free body" and before the Publication note; `updated:` is
  2026-12-04. Only `docs/upstream/0004-tag-resolver-value-classes.md` changed (85 insertions, 120 deletions).
- Task 2: the claim map below (scratch copy: `/private/tmp/claude-501/s/966244388832/scratchpad/q3x/claim-map.md`).
- Gates: the plan's Task 1 verify printed `WORDS old=1861 new=968` and `ALL OK` (41 anchors matched in the clone, clone
  HEAD, status and seven commits unchanged, no file newer than the start marker under the af-5328 cache, the author's
  upstream items since 2026-12-04 exactly 5372, reconstruction of the former record apart from `updated:`, Vale 0 errors
  and 0 warnings, typos, editorconfig-checker, `checkUpstreamRecords`, `spotlessCheck`, commit files exactly the record).
  The pre-commit hook (format, gitleaks, reuse, typos, vale) passed. Task 2 verify printed `CLAIM MAP OK`.
- Nothing was posted: no GitHub write, no push, no Maven; the clone worktree and the af-5328 cache were only read. The
  review brief is unchanged. No Kotlin or Gradle file changed, so no Qodana run.
- Next: the orchestrator's fresh-agent claim-preservation check (D-08), then the author decides on publication
  (ADR-0013 step 7).

## Word counts

Former body 1861 words, new body 968 words (limit 970).

## Rows needing attention

No row of the claim map is lost or without support. Flags for the orchestrator's check and the author:

- K35 and K81 left the body as redundant (D-10).
- K64 keeps less detail (D-10): the exception type `IllegalArgumentException` and the value class type argument are not in
  the commit message of 62426ef87b ("boxes them again or fails").
- K86 (formatting reason shortened), K47 (the Performance sentence no longer says the field is read through `getX()`; the
  behaviour list carries it), K94 (an elaboration of K65 that the commit message states only in part) and K57 (the path
  `META-INF/services` is not repeated in the reference guide) are weaker than the former wording.
- S34 (N01) is the one new statement, author-approved (D-11), sourced from `git diff --numstat` of the branch; no figure is in
  the body.

## Deviations from Plan

None - plan executed exactly as written. One addition inside Task 2 as the plan allows: row K94 for a former-body detail
that the inventory lacked.

## Known Stubs

None.

## Threat Flags

None.

## Claim map

### Sources

Read at c3ecd4a9cb in the clone: the commit messages of the seven commits (686086abee, 84cf2adc63, c268005094, 62426ef87b,
7e43d0fa8c, 2d99c516e0, c3ecd4a9cb), the Javadoc of AnnotationBasedTagResolver (JD) and of EventTag (JE), the event
publishing page (EP) and the Kotlin reflection page (RF). NB = the new body inside the fence of the record.

### Part 1: former body to now

| ID | Former claim | Where it lives now | Evidence |
|----|--------------|--------------------|----------|
| K01 | Resolves #5328 | new body, first line | first line of NB: "Resolves #5328" |
| K02 | Tag values of new events change for some payloads; stored events keep their tags | new body, Behaviour change (S03) | NB: "new events get other tag values, while stored events keep their tags"; also EP admonition: "the tag values of new events can change, while stored events keep their old tags" |
| K03 | EventCriteria built from the old values stop matching part of the history, without any error | new body, Behaviour change (S03) | NB: "`EventCriteria` built from the old values stop matching part of the history, without any error"; EP admonition has the same sentence |
| K04 | The new IMPORTANT admonition lists the affected cases | new body, admonition sentence (S11) | NB: "A new IMPORTANT admonition on the event publishing page lists these cases"; EP has the `[IMPORTANT]` block with "This affects:" |
| K05 | Value class properties with axon-kotlin get the toString() of the value class; this is the fix | new body, part 1 and item 1 (S01, S04) | NB: "a Kotlin `value class` property is tagged with the `toString()` of the value class instead of its underlying value" |
| K06 | Without the extension, the same for a value class property with a public getter returning the instance | new body, item 1 (S04) | NB: "or without it when a public getter returns the value class instance"; EP admonition and EP line "unless the class also has a public getter that returns the value class instance" |
| K07 | Such as a property overriding a property of a generic interface | reference guide (EP) | EP: "such as a property overriding a property of a generic interface" |
| K08 | Without a toString() override the tag holds CourseId(value=...), so value classes used as tags should override it | reference guide (EP) | EP admonition: "Without an override that is, for example, `CourseId(value=...)`, so override `toString()` on value classes used as tags." |
| K09 | Java fields, and Kotlin properties without the extension, with a public getX() or x(): value of that method | new body, item 2 (S05) | NB: "Java fields, and Kotlin properties without `axon-kotlin`, with a public `getX()` or `x()` method: now tagged with the value of that method" |
| K10 | Including inherited ones such as Enum.name() | reference guide (EP) | EP admonition: "including inherited ones such as `Enum.name()`, which are now tagged with the value of that method"; JD and JE: "including inherited ones such as Enum#name()" |
| K11 | Custom getters and overridden open val properties: value of the getter | new body, item 3 (S06) | NB: "Kotlin properties with a custom getter, and overridden `open val` properties: now tagged with the value of the getter" |
| K12 | Also without the Kotlin extension (for K11) | reference guide (EP) | EP admonition: "which are now tagged with the value of the getter, also without the Kotlin extension" |
| K13 | Records with an explicitly declared accessor: the accessor is used instead of the component field | new body, item 4 (S07) | NB: "Java records with an explicitly declared accessor: now tagged with its value"; EP admonition: "which is now used instead of the component field" |
| K14 | A record that also declares a public getX() gets its value as an additional tag; the implicit accessor stays tagged | new body, item 4 (S08), kept per D-05 | NB: "A record that also declares a public `getX()` for a tagged component gets the value of `getX()` as an additional tag, because the implicitly declared accessor stays a tagged member too." Not stated in the clone, so it stays in the body |
| K15 | A getter that throws makes tag resolution fail | new body, item 5 (S09) | NB: "Java fields and Kotlin properties whose getter throws an exception: tag resolution now fails"; JD: "An exception thrown by the accessor results in a TagResolutionException" |
| K16 | With or without the Kotlin extension (for K15) | reference guide (EP) | EP admonition: "which now make tag resolution fail, with or without the Kotlin extension" |
| K17 | Before, the getter was not called: field value tagged, or no tag when the field was null | new body, item 5 (S09) and reference guide (EP) | NB: "where before the field value was tagged, or no tag was produced for a `null` field"; EP: "Before, the getter was not called and the field value was tagged, or no tag was produced when the field was `null`." |
| K18 | Uninitialized lateinit read through a getter fails instead of producing no tag | new body, item 6 (S10) | NB: "Uninitialized `lateinit` properties read through a getter: tag resolution now fails instead of producing no tag" |
| K19 | Such as public ones; with or without the Kotlin extension (for K18) | reference guide (EP) | EP admonition: "such as public ones, which now make tag resolution fail instead of producing no tag, with or without the Kotlin extension"; commit 7e43d0fa8c: "a public one with or without the Kotlin extension, an internal or protected one with it" |
| K20 | The admonition advises checking tags before upgrading; adjust criteria, or upcast or re-tag stored events | new body, admonition sentence (S11) | NB: "advises checking the tags events produce before upgrading, and adjusting criteria, or upcasting or re-tagging stored events, where needed"; EP: "Check the tags your events produce before upgrading, and adjust the criteria, or upcast or re-tag the stored events where needed." |
| K21 | The access changes also apply to PropertyBasedEntityIdResolver, PropertySequencingPolicy, AnnotatedEntityModelRoutingKeyMatcher | new body, part 3 lead-in (S12) | NB: "the access-strategy changes also apply to the other users of `PropertyAccessStrategy` (`PropertyBasedEntityIdResolver`, `PropertySequencingPolicy` and `AnnotatedEntityModelRoutingKeyMatcher`)"; RF lists the uses |
| K22 | With the extension a nullable value class property holding null resolves to null; PropertyBasedEntityIdResolver rejects it | new body, part 3 item 4 (S16) | NB: "a nullable value class property holding `null` resolves to `null`, which `PropertyBasedEntityIdResolver` rejects, instead of an instance wrapping `null`"; commit 62426ef87b: "read as null, where kotlin-reflect boxes it into an instance wrapping null" |
| K23 | Private Kotlin properties become readable | new body, part 3 item 4 (S16) and reference guide (RF) | NB: "reads private properties"; RF: "so private properties are readable for each of these uses" |
| K24 | A getter exception is rethrown as is instead of wrapped in an InvocationTargetException | new body, part 3 item 4 (S17); commit 62426ef87b | NB: "rethrows the exception of a getter as is"; commit: "An exception thrown by a getter is rethrown as is on both read paths, rather than wrapped in an InvocationTargetException on one of them." |
| K25 | Static no-argument methods are no longer accessors | new body, part 3 item 3 (S15); commit c268005094 | NB: "no longer treats static methods, such as a factory method `empty()`, as accessors"; commit: "Static methods are no longer considered accessors." |
| K26 | Public fields of non-public types become readable | new body, part 3 item 2 (S14); commit 84cf2adc63 | NB: "so a public field of a non-public type stays readable from another package"; commit: "Make public fields of non-public types readable" |
| K27 | Following option 1 of the issue | new body, part 1 (S01) | NB: "following option 1 of the issue" |
| K28 | The resolver keeps finding the tagged fields and methods as before | commit 7e43d0fa8c | "The resolver keeps finding the tagged members as before" |
| K29 | A tagged field is read through PropertyAccessStrategy.getProperty | new body, part 1 (S01) | NB: "now reads a tagged field through `PropertyAccessStrategy.getProperty`"; commit 7e43d0fa8c has the same |
| K30 | By the name of the field and on the class that declares it | commit 7e43d0fa8c and Javadoc (JD) | commit: "by the name of the field" and "on the class declaring the field"; JD: "The value of a tagged field is read through the PropertyAccessStrategy, by the name of the field." |
| K31 | Read directly when no strategy resolves it or resolving fails, after a warning; a faulty strategy cannot break tagging | commit 7e43d0fa8c and Javadoc (JD) | commit: "the resolver logs a warning and reads the field directly, so a faulty strategy cannot break tagging that worked before"; JD: "when resolving the property fails" |
| K32 | A non-public tagged field hiding a public one (superclass field, interface constant) is read directly | commit 7e43d0fa8c and Javadoc (JD) | commit: "such as a field of a superclass or an interface constant"; JD: "when the strategies resolve a non-public field only to a public field of the same name that it hides" |
| K33 | Tagged methods are invoked as before | commit 7e43d0fa8c and Javadoc (JD) | commit: "Tagged methods are invoked as before."; JD: "Tagged methods are always invoked directly." |
| K34 | The property is resolved once per payload type and cached with the tagged members | commit 7e43d0fa8c and Javadoc (JD) | commit: "The property is resolved once per payload type, together with the tagged members that are already cached"; JD: "are inspected once per payload type and cached for subsequent resolutions" |
| K35 | The value is still read on every resolution | redundant, flagged (D-10): JD says only the accessors are cached; new body says nothing about caching | JD: "The tagged fields and methods, and the accessors used to read tagged fields, are inspected once per payload type and cached" (values are not cached); NB S22 states each tagged component is evaluated twice |
| K36 | With axon-kotlin a non-value-class Kotlin property is read through its getter, if any, not its backing field | new body, part 3 item 4 (S17) and commit 62426ef87b | NB: "reads other properties through their getter or backing field"; commit: "A property that is not typed as a value class is read the same way, through the JVM member kotlin-reflect calls to read it, its getter or else its backing field" |
| K37 | JMH on JDK 21 and JDK 25, with and without axon-kotlin, five named payloads | new body, Performance (S21) | NB: "JMH runs on JDK 21 and JDK 25, with and without `axon-kotlin`, over a Kotlin property, a Kotlin value class property, a Java field with and without a getter and a Java record" |
| K38 | On JDK 21 with axon-kotlin the Kotlin property, value class property and Java field with getter took longer | new body, Performance (S21) | NB: "on JDK 21 with `axon-kotlin` the first two and the Java field with a getter took longer" |
| K39 | The cause is not isolated | new body, Performance (S21) | NB: "for a reason I have not isolated" |
| K40 | In the other configurations those three cases showed no significant difference | new body, Performance (S21) | NB: "showed no significant difference, except that on JDK 21 with `axon-kotlin` ..." |
| K41 | The Java record took longer in some runs on JDK 25 | new body, Performance (S21) | NB: "the Java record took longer in some runs on JDK 25" |
| K42 | Every other case showed no significant difference | new body, Performance (S21) | NB: "showed no significant difference, except ..." |
| K43 | The benchmark is not included (no JMH setup) and is available on request | new body, Performance (S24) | NB: "The benchmark is not included, because the repository has no JMH setup; it is available on request." |
| K44 | For records the cost of the change is bounded by an existing inefficiency | new body, Performance (S22) | NB: "the cost is bounded by an existing inefficiency on `main`" |
| K45 | javac copies @EventTag to the private field and the implicit accessor; both are evaluated on every call | new body, Performance (S22) | NB: "`javac` copies the `@EventTag` of a record component to the private field and the implicitly declared accessor, so each tagged component is evaluated twice" |
| K46 | With this change both are read through the accessor | new body, Performance (S22) | NB: "now both times through the accessor" |
| K47 | Or the field through getX() when the record also declares one | new body, item 4 (S08), weaker in Performance (flagged in part 3) | NB item 4: "A record that also declares a public `getX()` ... gets the value of `getX()` as an additional tag"; EP and JE state that getX() takes precedence over x() |
| K48 | The double evaluation already happens on main, is reported in #5372, which proposes evaluating each component once | new body, Performance (S22) | NB: "an existing inefficiency on `main`, reported in #5372, which proposes evaluating each component once" |
| K49 | This pull request does not change that and adds only a small cost of its own | new body, Performance (S23) | NB: "This pull request does not change that and adds only a small cost of its own." |
| K50 | For Java payloads and Kotlin without the extension a public accessor (getId(), id()) provides the tag value instead of the raw field value | new body, items 2 and 4 (S05, S07) and commit 7e43d0fa8c | commit: "For Java payloads, a public accessor of a tagged field, such as getId() or a record-style id(), now provides the tag value instead of the raw field value." |
| K51 | An accessor: public instance method of the declaring class, inherited included, that name, no parameters, not void | reference guide (EP) and Javadoc (JD, JE) | EP: "An accessor is any public instance method of the class declaring the field, including inherited ones such as `Enum.name()`, that is named `orderId()` or `getOrderId()`, has no parameters and does not return `void`." |
| K52 | getId() takes precedence over id() | reference guide (EP) and Javadoc (JD, JE) | EP: "When both exist, `getOrderId()` takes precedence over `orderId()`."; JE: "When both exist, getX() takes precedence over x()." |
| K53 | A superclass field is never read through a subclass-only accessor; an overriding accessor still provides the value | commit 7e43d0fa8c, reference guide (EP), Javadoc (JD) | commit: "never read through an unrelated accessor or property of the same name that only a subclass declares, while an accessor the subclass overrides still provides the value"; EP: "is never read through an accessor that only a subclass declares" |
| K54 | The Javadoc of AnnotationBasedTagResolver and @EventTag and the event publishing page describe these rules | commit 7e43d0fa8c and commit c3ecd4a9cb | commit 7e43d0fa8c: "The Javadoc of AnnotationBasedTagResolver and EventTag describes these consequences."; commit c3ecd4a9cb: "The event publishing page now states that a tagged field is read through its public accessor when it has one, the exact rule for what counts as an accessor" |
| K55 | As requested in the issue, no pure Java module gets a Kotlin dependency: no POM changes, no Kotlin import in common or eventsourcing | new body, part 1 (S02) | NB: "no pure Java module gets a Kotlin dependency: there are no POM changes, `common` and `eventsourcing` gain no Kotlin import"; commit 7e43d0fa8c: "without any Kotlin dependency in this module" |
| K56 | The Kotlin-specific reading stays in KotlinReflectPropertyAccessStrategy of the Kotlin extension | new body, part 1 (S02) | NB: "the Kotlin-specific reading stays in `KotlinReflectPropertyAccessStrategy` of the Kotlin extension"; JD: "The KotlinReflectPropertyAccessStrategy of the Kotlin extension, for example, reads a property typed as a Kotlin value class as an instance of that value class" |
| K57 | Core finds it through ServiceLoader (META-INF/services) | reference guide (RF) | RF: "The `axon-kotlin` module registers two Kotlin-aware components through `ServiceLoader`." The path META-INF/services is not repeated there and is dropped as a detail |
| K58 | It takes precedence over the default strategies | reference guide (RF) and commit 686086abee | RF: "It has a higher priority than the default strategy"; commit: "The strategy has the highest priority, so PropertyAccessStrategy asks it first for every property." |
| K59 | The strategy has to handle the cases tagging handles today through the field read | commit 62426ef87b | "Once the AnnotationBasedTagResolver reads tagged fields through this strategy, cases that tagging handles today through the field read would break." |
| K60 | It reads private properties, which kotlin-reflect refuses with IllegalCallableAccessException unless made accessible | new body, part 3 item 4 (S16, S18) and commit 62426ef87b | commit: "A private property failed with an IllegalCallableAccessException. ... Otherwise it is made accessible" |
| K61 | It boxes value class properties itself through box-impl | new body, part 3 item 4 (S16) and commit 62426ef87b | NB: "boxes value class properties itself"; commit: "boxed through the static box-impl method the compiler generates" |
| K62 | kotlin-reflect returns CourseId(null) for a null nullable value class property, tagged course_null; the strategy reads null | commit 62426ef87b and new body (S16) | commit: "kotlin-reflect boxes it into an instance wrapping null, such as CourseId(null), which would yield a tag such as \"course_null\""; NB: "resolves to `null` ... instead of an instance wrapping `null`" |
| K63 | Private nested or file-private value class: kotlin-reflect fails with IllegalCallableAccessException; the strategy reads it | commit 62426ef87b | "A box-impl method that this module cannot access, as for a private nested or file-private value class, is made accessible, where kotlin-reflect fails with an IllegalCallableAccessException that would break today's tagging" |
| K64 | Property inherited from a generic superclass with a value class type argument: kotlin-reflect fails with IllegalArgumentException; the strategy reads it | reduced, flagged (D-10): commit 62426ef87b; the exception type and the value class type argument are lost | commit: "Properties inherited from generic supertypes are read as is, where kotlin-reflect boxes them again or fails"; it does not name IllegalArgumentException |
| K65 | Making the property accessible and checking for null does not cover these cases | new body, part 3 item 4 (S18) and commit 62426ef87b | NB: "The commit message details where `kotlin-reflect` fails or is wrong, which making the property accessible and checking for `null` does not cover."; commit: "The strategy deviates where kotlin-reflect fails or is wrong." |
| K66 | The strategy returns null when a property or box-impl cannot be made accessible or kotlin-reflect fails internally | commit 62426ef87b and reference guide (RF) | commit: "the strategy returns null so the other strategies, or the field read of the resolver, apply"; RF: "cannot be made accessible, or when Kotlin reflection fails internally" |
| K67 | First commit: null instead of NullPointerException for non-Kotlin classes and unknown names; null values read | new body, part 3 item 1 (S13) and commit 686086abee | NB: "returns `null` instead of throwing a `NullPointerException` for non-Kotlin classes and unknown property names, and reads `null` property values"; commit: "It now returns null." and "Reading a Kotlin property whose value is null threw a NullPointerException ... It now returns null" |
| K68 | DirectlyAccessedProperty uses Field.trySetAccessible; nested or package-private event classes stay readable | new body, part 3 item 2 (S14) and commit 84cf2adc63 | commit: "It uses Field.trySetAccessible, which returns false instead of throwing" and "as is common for event payloads declared as nested or package-private classes" |
| K69 | Static methods are not accessors; empty() cannot provide the value of a tagged field named empty | new body, part 3 item 3 (S15) and commit c268005094 | commit: "such as a factory method `empty()`, became the accessor of a property with that name ... a tagged field `empty` would then be tagged with the result of that static method" |
| K70 | The Kotlin strategy commit reads private properties and boxes value classes itself | new body, part 3 item 4 (S16) | NB: "reads private properties and boxes value class properties itself" |
| K71 | It reads other properties through their getter or backing field instead of the call of kotlin-reflect | new body, part 3 item 4 (S17) and commit 62426ef87b | commit: "rather than through the call of kotlin-reflect, which does more work on every read" |
| K72 | It rethrows a getter exception as is | new body, part 3 item 4 (S17) and commit 62426ef87b | NB: "rethrows the exception of a getter as is"; commit: "rethrown as is on both read paths" |
| K73 | That commit stands on its own on top of the first commit and can be a separate pull request, merged before or together | new body, part 3 item 4 (S19) | NB: "which stands on its own on top of the first commit and, if you prefer, can be a separate pull request, merged before or together with this change" |
| K74 | The tagging commits need it: a private property would fail, a null value class would be tagged course_null, where today the first is tagged and the second is not | new body (S19) and commit 62426ef87b | NB: "Tagging needs this commit"; commit: "A private property failed with an IllegalCallableAccessException." and "would yield a tag such as \"course_null\"". The closing clause "where today the first is tagged and the second is not" is implied by the commit sentence "cases that tagging handles today through the field read would break" |
| K75 | The event publishing page and the Kotlin property access page describe how tagged fields and properties are read | new body, part 3 item 5 (S20) and commit c3ecd4a9cb | NB: "The reference guide pages on event publishing and Kotlin property access describe how tagged fields and properties are read."; commit c3ecd4a9cb states the same two pages |
| K76 | The first commit overlaps #4995: propertyFor returns null instead of NullPointerException, nullable return of PropertyAccessStrategy.propertyFor | new body, Overlap (S25) | NB: "the first commit shares with that draft pull request the change that lets `KotlinReflectPropertyAccessStrategy.propertyFor` return `null` instead of throwing a `NullPointerException`, and the nullable return of `PropertyAccessStrategy.propertyFor`"; commit 686086abee: "The draft pull request #4995 fixes the same NullPointerException in propertyFor" |
| K77 | This change needs that fix | new body, Overlap (S25) | NB: "which this change needs" |
| K78 | Without it, with the extension, a tagged field of a Java payload is read directly with a warning, not through its accessor | commit 686086abee | "Without this change, with axon-kotlin on the classpath, a tagged field of a Java payload would be read directly, with a warning, bypassing the accessor strategies" |
| K79 | The first commit also covers null values, the nullable return of AbstractMethodPropertyAccessStrategy.propertyFor and a PropertySequencingPolicy regression test | new body, Overlap (S26) and commit 686086abee | NB: "Beyond #4995, it reads property values that are `null`, declares the nullable return of `AbstractMethodPropertyAccessStrategy.propertyFor`, adds a regression test for `PropertySequencingPolicy` on a Java class"; commit: "this commit also covers null property values and the nullable return of AbstractMethodPropertyAccessStrategy#propertyFor" |
| K80 | Without the null fix a tagged Kotlin property holding null fails tag resolution, because the value is cast to a non-null type | commit 686086abee | "a tagged Kotlin property holding null would fail tag resolution instead of resulting in no tag" and "because the value was cast to a non-null type" |
| K81 | This keeps the pull request self-contained | redundant, flagged (D-10): S25 and S26 say the first commit carries the shared change, and S28 says the pull request can supersede #4995 | NB: "the first commit shares with that draft pull request the change ... which this change needs"; "alternatively, this pull request can supersede #4995" |
| K82 | The first commit credits the author of #4995 as a co-author | new body, Overlap (S26) and commit 686086abee | NB: "credits the author of #4995 as a co-author"; commit 686086abee ends with a Co-authored-by trailer |
| K83 | Asked on #4995 on 2026-11-27 how its author would like to combine the two changes; no answer yet | new body, Overlap (S27) | NB: "I asked on #4995 on 2026-11-27 how its author would like to combine the changes, without an answer so far." |
| K84 | If #4995 is merged first, rebase and drop the overlap; alternatively supersede #4995; either is fine | new body, Overlap (S28, S29) | NB: "If #4995 is merged first, I will rebase onto it and drop the overlap; alternatively, this pull request can supersede #4995. Either is fine with me." |
| K85 | The added lines in the two files use tabs, following those files, not the 4-space indentation of the style files | new body, Formatting (S30) | NB: "use tabs, following the existing indentation of those two files rather than the 4-space indentation of `axon_code_style.xml` and `CONTRIBUTING.md`" |
| K86 | Spaces would mix indentation within each file or require re-indenting both files completely; reformatting with the IntelliJ scheme would produce spaces | new body, Formatting, shortened (S30); flagged in part 3 | NB: "so neither file mixes indentation"; the IntelliJ scheme explanation and the re-indenting alternative are dropped |
| K87 | Offer to switch to spaces or reformat both files separately | new body, Formatting (S30) | NB: "I can switch them to spaces, or reformat both files separately, if you prefer." |
| K88 | Reproduction plus constructor-property variant: UUID on the base, toString() on the branch with axon-kotlin | new body, Verification item 1 (S31) | NB: "The reproduction from the issue, plus the same event with `@EventTag` on the constructor property, tags both events with the underlying UUID on the base commit and, on this branch, with the `toString()` of the value class with `axon-kotlin`" |
| K89 | Without axon-kotlin the branch still tags both events with the UUID | new body, Verification item 1 (S31) | NB: "and with the UUID without it" |
| K90 | Each commit builds on its own, tests compiled and checkstyle checked | new body, Verification item 2 (S32) | NB: "Each commit builds on its own, with its tests compiled and checkstyle checked." |
| K91 | The mvnw verify command passes on JDK 21; the five changed test classes pass on JDK 25 | new body, Verification item 3 (S33) | NB: "`./mvnw -pl common,eventsourcing,test,extensions/kotlin/kotlin,extensions/kotlin/kotlin-test -am verify` passes on JDK 21, and the five changed test classes pass on JDK 25." |
| K92 | AnnotationBasedEntityIdResolver is unchanged; the @TargetEntityId side of #3761 is not covered | new body, last paragraph (S35) | NB: "`AnnotationBasedEntityIdResolver` is unchanged, so the `@TargetEntityId` side discussed in #3761 is not covered here." |
| K93 | The footer line | new body, last line (S36) | NB: "_Prepared with an AI coding agent; I reviewed and approved the text before posting._" |
| K94 | With the property made accessible, kotlin-reflect still returns the instance wrapping null, which a null check does not catch, and still fails for the private nested, file-private and generic superclass cases (elaboration of K65, found in the former body) | commit 62426ef87b, partly; flagged in part 3 | commit: "kotlin-reflect boxes it into an instance wrapping null" and "where kotlin-reflect fails with an IllegalCallableAccessException"; the commit does not say outright that these failures persist after making the property accessible |

### Part 2: new body to source

| ID | Statement of the new body | Source |
|----|---------------------------|--------|
| S01 | AnnotationBasedTagResolver now reads a tagged field through PropertyAccessStrategy.getProperty, following option 1 of the issue, so with axon-kotlin a Kotlin value class property is tagged with the toString() of the value class instead of its underlying value | K05, K27, K29; commit 7e43d0fa8c |
| S02 | As requested in the issue, no pure Java module gets a Kotlin dependency (no POM changes, no Kotlin import in common and eventsourcing), and the Kotlin-specific reading stays in KotlinReflectPropertyAccessStrategy | K55, K56 |
| S03 | Behaviour change: new events get other tag values for some payloads, stored events keep their tags, EventCriteria built from the old values stop matching part of the history, without any error | K02, K03 |
| S04 | Item: Kotlin value class properties, with axon-kotlin, or without it when a public getter returns the value class instance, are tagged with the toString() of the value class | K05, K06; EP |
| S05 | Item: Java fields, and Kotlin properties without axon-kotlin, with a public getX() or x() method are tagged with the value of that method | K09; EP |
| S06 | Item: Kotlin properties with a custom getter, and overridden open val properties, are tagged with the value of the getter | K11; EP |
| S07 | Item: Java records with an explicitly declared accessor are tagged with its value | K13, K50; EP |
| S08 | A record that also declares a public getX() for a tagged component gets the value of getX() as an additional tag, because the implicitly declared accessor stays a tagged member too | K14, K47 (kept in the body per D-05) |
| S09 | Item: Java fields and Kotlin properties whose getter throws an exception make tag resolution fail, where before the field value was tagged or no tag was produced for a null field | K15, K17; EP |
| S10 | Item: uninitialized lateinit properties read through a getter make tag resolution fail instead of producing no tag | K18; EP, JD |
| S11 | A new IMPORTANT admonition on the event publishing page lists these cases and advises checking the tags events produce before upgrading, and adjusting criteria, or upcasting or re-tagging stored events, where needed | K04, K20; EP |
| S12 | Supporting commits, each detailed in its commit message; the access-strategy changes also apply to PropertyBasedEntityIdResolver, PropertySequencingPolicy and AnnotatedEntityModelRoutingKeyMatcher | K21; the commit messages |
| S13 | Item: KotlinReflectPropertyAccessStrategy returns null instead of throwing a NullPointerException for non-Kotlin classes and unknown property names, and reads null property values | K67; commit 686086abee |
| S14 | Item: DirectlyAccessedProperty makes its field accessible with Field.trySetAccessible, so a public field of a non-public type stays readable from another package | K26, K68; commit 84cf2adc63 |
| S15 | Item: AbstractMethodPropertyAccessStrategy no longer treats static methods, such as a factory method empty(), as accessors | K25, K69; commit c268005094 |
| S16 | Item: KotlinReflectPropertyAccessStrategy reads private properties and boxes value class properties itself, so a nullable value class property holding null resolves to null, which PropertyBasedEntityIdResolver rejects, instead of an instance wrapping null | K22, K23, K60, K61, K62, K70; commit 62426ef87b |
| S17 | It reads other properties through their getter or backing field and rethrows the exception of a getter as is | K24, K36, K71, K72; commit 62426ef87b |
| S18 | The commit message details where kotlin-reflect fails or is wrong, which making the property accessible and checking for null does not cover | K63, K64, K65, K94; commit 62426ef87b ("The strategy deviates where kotlin-reflect fails or is wrong.") |
| S19 | Tagging needs this commit, which stands on its own on top of the first commit and, if you prefer, can be a separate pull request, merged before or together with this change | K73, K74; commit 62426ef87b |
| S20 | Item: the reference guide pages on event publishing and Kotlin property access describe how tagged fields and properties are read | K75; commit c3ecd4a9cb |
| S21 | Performance: JMH runs on JDK 21 and JDK 25, with and without axon-kotlin, over five named payloads showed no significant difference, except the three cases that took longer on JDK 21 with axon-kotlin, for a reason not isolated, and the Java record in some runs on JDK 25 | K37, K38, K39, K40, K41, K42 |
| S22 | For Java records, the cost is bounded by an existing inefficiency on main, reported in #5372, which proposes evaluating each component once: javac copies the @EventTag to the private field and the implicit accessor, so each tagged component is evaluated twice, now both times through the accessor | K44, K45, K46, K47, K48 |
| S23 | This pull request does not change that and adds only a small cost of its own | K49 |
| S24 | The benchmark is not included, because the repository has no JMH setup; it is available on request | K43 |
| S25 | Overlap with #4995: the first commit shares with that draft pull request the change that lets propertyFor return null instead of throwing a NullPointerException, and the nullable return of PropertyAccessStrategy.propertyFor, which this change needs | K76, K77, K78; commit 686086abee |
| S26 | Beyond #4995, it reads null property values, declares the nullable return of AbstractMethodPropertyAccessStrategy.propertyFor, adds a regression test for PropertySequencingPolicy on a Java class and credits the author of #4995 as a co-author | K79, K80, K82; commit 686086abee |
| S27 | I asked on #4995 on 2026-11-27 how its author would like to combine the changes, without an answer so far | K83 |
| S28 | If #4995 is merged first, I will rebase onto it and drop the overlap; alternatively, this pull request can supersede #4995 | K84, K81 |
| S29 | Either is fine with me | K84 |
| S30 | Formatting: the added lines in DirectlyAccessedProperty and DirectPropertyAccessStrategyTest use tabs, following the existing indentation of those two files rather than the 4-space indentation of axon_code_style.xml and CONTRIBUTING.md, so neither file mixes indentation; I can switch them to spaces, or reformat both files separately, if you prefer | K85, K86, K87 |
| S31 | Verification item: the reproduction from the issue plus the constructor-property variant tags both events with the underlying UUID on the base commit and, on the branch, with the toString() of the value class with axon-kotlin and with the UUID without it | K88, K89 |
| S32 | Verification item: each commit builds on its own, with its tests compiled and checkstyle checked | K90 |
| S33 | Verification item: the mvnw verify command passes on JDK 21, and the five changed test classes pass on JDK 25 | K91 |
| S34 | N01, the one author-approved addition (D-11): most of the diff is tests and test fixtures; the small production change is nearly all in KotlinReflectPropertyAccessStrategy and AnnotationBasedTagResolver, which reviewers may want to read first | source: git diff --numstat of the branch (1f080bdd91..c3ecd4a9cb): 9 test and fixture files add 1796 lines, 6 production files add 465 and remove 31, of which the two named classes add 451 and remove 29, 2 reference guide pages add 40 and remove 2; the Task 1 verify checked the summary `9 1796 0 6 465 31 451 29 2 40 2`; no figure is in the body |
| S35 | AnnotationBasedEntityIdResolver is unchanged, so the @TargetEntityId side discussed in #3761 is not covered here | K92 |
| S36 | The footer line | K93 |

### Part 3: flags for the author and the orchestrator

- K35, redundant (D-10): "The value is still read on every resolution" left the body. The Javadoc says only the accessors are
  cached, so a reader cannot take the values to be cached; the sentence adds nothing beyond that.
- K81, redundant (D-10): "This keeps the pull request self-contained" left the body. The first commit carries the shared change
  and the pull request can supersede #4995, which says the same.
- K64, reduced (D-10): the commit message of 62426ef87b says kotlin-reflect "boxes them again or fails" for properties inherited from
  generic supertypes, but does not name the IllegalArgumentException or the value class type argument; the author's
  D-04 sends this detail to the commit message, so the exception type is not stated anywhere in the posted text.
- K86, shortened: the explanation that reformatting with the IntelliJ scheme would produce spaces, and that spaces would mix
  indentation or require re-indenting both files, is cut to "so neither file mixes indentation".
- K47, weaker: the former body said that for a record that also declares getX() the field is read through getX(); the new
  Performance sentence says only "now both times through the accessor", and item 4 of the behaviour list carries the getX()
  additional tag.
- K94, partly in the clone: the commit message says kotlin-reflect boxes null into an instance wrapping null and fails for
  an inaccessible box-impl, but does not say outright that these failures persist after the property is made accessible.
- K57, detail dropped: META-INF/services is not repeated in RF, which says the module registers its components through
  ServiceLoader.

### Part 4: word counts

Former body: 1861 words (wc -w inside the fence). New body: 968 words (printed by the Task 1 verify, limit 970).

## Self-Check: PASSED

- Record `docs/upstream/0004-tag-resolver-value-classes.md`: found; commit `c2190d5` is an ancestor of HEAD; working tree
  clean after the commit.
- Claim map scratch file and verify scripts: found under the scratchpad `q3x` directory.

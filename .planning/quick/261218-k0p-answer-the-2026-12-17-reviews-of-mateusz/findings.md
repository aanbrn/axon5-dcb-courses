# Findings of quick task 261218-k0p

The reviews of MateuszNaKodach of 2026-12-17 on AxonIQ/AxonFramework#5392, #5387 and #4995, the texts that answer them,
and the disposition of every finding of the reviews of those texts. The texts themselves are quoted in UP-0020 (#5392),
UP-0004 (#5387, #4995) and UP-0032 (forum topic 6865).

## Note to text

| Pull request | Note                   | Text that answers it                                   | Change                       |
| ------------ | ---------------------- | ------------------------------------------------------ | ---------------------------- |
| #5392        | 4966572436             | reply-4966572436, body edit                            | `c4dd063f8b` release notes   |
| #5392        | 4966572661             | reply-4966572661                                       | `c4dd063f8b`                 |
| #5392        | 4966572902             | reply-4966572902, body edit                            | `c75863c106` module test     |
| #5392        | 4966573119             | reply-4966573119                                       | `4ef6c89278` `TargetGroup`   |
| #5387        | 4955430429, 7824671768 | comment-5387, reply-4955430429                         | none: waits for topic 6865   |
| #5387        | 4955430630, 7824672203 | reply-4955430630                                       | none: waits for topic 6865   |
| #5387        | 4955430837             | reply-4955430837, body edit                            | `b58282f64e` key fix         |
| #5387        | 4955431046             | reply-4955431046                                       | `d532230b8c` guide           |
| #5387        | 4965049366             | reply-4965049366                                       | `d532230b8c`                 |
| #5387        | 4966347274             | reply-4966347274                                       | none: separate issue offered |
| #4995        | review 6396867460      | reply-4995                                             | none                         |
| topic 6865   | reply of davidjones    | forum-6865-reply                                       | none                         |

## Decisions of the author during the task

- 2026-12-18: the answer in forum topic 6865 sets the strategy. `AnnotationBasedTagResolver` relies entirely on
  reflection, which gives non-obvious behaviour, more so in Kotlin, and nobody has said which of it is intended; a
  `protected` hook would not change that. The topic gets a reply now, and the #5387 comment asks to wait for its
  answer before choosing between the hook and the duplicated member handling.
- 2026-12-18: no recommendation of the hook, because smcvb asked for no change to the Java part; MateuszNaKodach gives
  his view and smcvb decides.
- 2026-12-18: #5392 is named in neither the forum reply nor the #5387 comment, because it is an optimisation, not a
  contract question (decision of 2026-12-11).
- 2026-12-18: the wait is written into the existing todo on the contract instead of a new todo.

## Review findings and dispositions

Three fact rounds (fresh agent on Opus and Codex) and three reader rounds (Opus and Codex) on the texts, the guide
section and the release notes, with the stopping rule set before round 3: round 3 is the last, and its remaining minor
findings become caveats for the author.

Fixed:

- The probes did not disagree on the value class as the entity id type: `EntityIdProbe5387Test` ran with the probe
  branch's unboxing of value class ids in `AnnotationBasedEventCriteriaResolver`, `SwitchProbe5387Test` without it, as
  on `main`. The guide gives both recipes again, and the reply no longer reports a discrepancy.
- The guide named one recipe in one reply and two in another; it now gives both, and the replies match.
- The release notes said "two cases"; they list three, with the method tagged in several declarations or through a
  bridge method, the sixth failure of the compatibility probe, and say what happened before in each case exactly.
- Qodana found `NotNullFieldNotInitialized` and `ConstantValue` on `TargetGroup.readMember`; the holder now starts with
  its first declaration.
- The guide: a value class that implements `Iterable` or `Map` is expanded; the two rejected kinds of member; the
  conditions of the entity lines; key and value in the migration criteria; when the aggregate-based JPA engine starts a
  new aggregate; the `-<hash>` instead of "the mangled part"; the unused `value-class-tag` region.
- The #5387 body counted 41 tests where there are 44.
- The comment and the replies first said that either option tags everything as core does and that the forum answer
  decides the hook choice; both were wrong, and the texts now follow the author's direction above.
- The reply on enum entries did not admit that rejecting a tagged enum entry breaks a payload that core tags today.
- The exception chain of the module test, the reader findings on unexplained steps and terms, the order of the forum
  reply so that its ask comes in the first paragraph.
- The formatter rewrapped one Javadoc line of the module test.

Refuted:

- CodeRabbit on #5387 (run 25 of UP-0004): `$$"$delegate"` needs Kotlin 2.2, and the module builds with 2.5.0; the
  example names might clash, and the samples module compiles.
- Round 3: replies to 4955430837, 4965049366 and 4966347274 "dropped": they were outside the round-3 bundle, not dropped.

Declined, shown to the author as caveats:

- The formatter puts indentation on the blank lines of the two text blocks of the module test; the compiler strips
  that whitespace, and trailing whitespace would be noise in the diff.
- "Everything else is tagged as `AnnotationBasedTagResolver` tags it" holds for the tags; on the Kotlin path the
  resolver skips bridge methods, which give the same tags, and reports failures as `KotlinTagResolutionException`.
- The guide's migration example shows two values of one explicit key; the changed key of a getter tagged without a key
  is covered by the sentence "key and value", not by the example.
- Accepting the `@JvmExposeBoxed` getter "as core does" cannot reproduce core's `id-<hash>` key once the `-<hash>` is
  dropped; the reply promises acceptance, not core's exact tags.
- With event-tag tracing, a handler can resolve tags of a stored event again and meet the Kotlin resolver's rejection;
  exotic, left out of the guide.
- The release notes describe a single-pass `Iterable` per resolved member group; two independent members sharing one
  single-pass object still traverse it separately.

# Fresh-agent review, round 1 (261211-fxe)

Verbatim report of the fresh `general-purpose` agent dispatched with `REVIEW-BRIEF-fxe.md` (placeholders replaced),
path-scrubbed.

Review of dbaee55391 (PUB..HEAD in `<W>`) and the two draft replies.

Probe (run in a scratchpad copy of HEAD, since deleted): a temporary ProbeTest ran both resolvers on `@JvmInline value class PLabels(val data: Map<String,String>)` and `PItems(val data: List<String>)`, tagged through `@get:` and `@field:`:

```
PGetters OLD=[items-Nnb0Pnk=a, items-Nnb0Pnk=b, lk=eu, region=eu]
PGetters NEW=[items=PItems(data=[a, b]), labels=PLabels(data={region=eu}), lk=PLabels(data={region=eu})]
PFields  OLD=[items=a, items=b, region=eu]
PFields  NEW=[items=PItems(data=[a, b]), labels=PLabels(data={region=eu})]
```

(`lk` is `@get:EventTag(key = "lk")` on a wrapped Map.) This matches `AnnotationBasedTagResolver.createTagsForValue` at BASE (eventsourcing/.../AnnotationBasedTagResolver.java:163-189) and `tagsForValue` plus `TaggedMember.of` in the Kotlin resolver at HEAD.

**F-01 (minor, checks 1 and 3).** eventsourcing.adoc:107 at HEAD says "Now it gets one tag with the `toString()` of the value class." Line 106 now sits between it and line 105, so "it" grammatically refers only to "A wrapped `Map` tagged without a key". Line 107 also still does not give the new key. CodeRabbit's prompt asked for exactly that ("the new resolver emits one tag under the property name `labels`"), so this may draw another round.
Proposed line 107 (106 columns): "Now such a member gets one tag with the `toString()` of the value class, under the key of a single value."

**F-02 (nit, checks 2 and 3).** eventsourcing.adoc:105 says "under the member's own key". "Own key" is defined nowhere. For a getter without a key, the probe shows that key is the mangled name (`items-Nnb0Pnk`), which a reader may not connect to line 102.
Proposed (about 111 columns): "Such a member was tagged once per entry or item of the wrapped value, under the key it had for a single value."

**F-03 (minor, check 2).** draft-reply-4883082462.md:1-3 says "A wrapped `Iterable`, and a wrapped `Map` with an explicit key, were tagged once per item or entry value under the member's own key". For a wrapped Map with an explicit key, the key is the annotation key (BASE line 177, probe `lk=eu`), not anything "of the member". For a keyless getter, the key was the mangled name.
Proposed paragraph:
"Right, thanks: the note did not say under which key the expanded tags were stored. dbaee55391 adds it. A wrapped `Iterable`, and a wrapped `Map` with an explicit key, were tagged once per item or entry value under the key a single value would get (the explicit key, the field name or the mangled getter name), and a wrapped `Map` tagged without a key used its entry keys instead, so `labels` wrapping `{"region": "eu"}` was tagged `region=eu`. Now it gets one tag under `labels` with the `toString()` of the value class. The behavior stays as it is, and only the note changes."
If F-02 is applied, the reply can mirror the guide's wording instead.

**F-04 (minor, check 2).** draft-reply-4881477590.md:1-2 says line 102 covers "a value class getter or function that holds one value, where the old key was the mangled JVM name". That is too narrow: a keyless getter of a value class wrapping an `Iterable` also had the mangled key, once per item (probe `items-Nnb0Pnk=a`).
Proposed first sentence: "Line 102 stays as it is: it states the key change for a value class getter or function tagged without a key, whose old key was the mangled JVM name, also for the items of a wrapped `Iterable`."
The rest of the paragraph stays.

**Per check:**

1. The commit addresses both comments minimally: a two-line replacement of one sentence, with behaviour unchanged. Its only gap is F-01.
2. The new guide statements are true: per-item or per-entry tags, entry keys for a keyless wrapped Map even through a getter, never the JVM name, and one tag with `toString()` now. The commit message is true. Of the replies, the `region=eu` / `region=EU` examples and "one tag under `labels`" are verified. F-03 and F-04 are imprecise.
3. Lines 99-108 stay consistent, apart from the "it" antecedent (F-01). Line 103 (value class that is itself a Map) does not conflict with the new 106. The PR body ("keys, for a mangled getter or function, and the expanded entries or items of a value class that wraps a `Map` or an `Iterable`") still holds after the commit. The replies fit their threads, including CodeRabbit's reply 4883107110 about line 102.
4. Both replies end with the required disclosure paragraph and stay under 120 columns (max 118). Paragraphs read correctly when joined, code names are in code spans, and there are no external links. Each added guide line is one sentence (113, 97, 108, 61 columns).
5. The subject `[#5328] Name the old tag keys of value classes wrapping collections`, the `Refers to #5328.` line and the one-sentence-per-line AsciiDoc all match the earlier commits of the PR.
6. Nothing else a maintainer would raise.

Verdict: nothing is a hard blocker. Fix F-01, F-03 and F-04 before publication. F-02 is optional.

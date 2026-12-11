@smcvb, #5392 changes how `AnnotationBasedTagResolver` reads tagged members, which affects this pull request.

A payload type that this resolver hands to `AnnotationBasedTagResolver` as a whole follows #5392 unchanged. For the
payload types it resolves itself, it repeats the member handling of `main`, bridge methods aside, so after #5392 it
would still traverse an `Iterable` once per key (a single-pass `Iterable` would again tag only its first key), read
every tagged declaration separately where #5392 reads the declarations of one member once, and not prefer a
declaration that Axon can read without `setAccessible`.

I will adapt this pull request once #5392 is decided. Would you prefer the alternative from the description for that:
a `protected` hook in `AnnotationBasedTagResolver`, which changes nothing in its own behavior, for how the value of a
tagged member is read and what its default key is, such as `readValue(Member, Object)` and `defaultKeyOf(Member)`, so
that this resolver reuses its discovery and grouping instead of repeating them?

_Prepared with an AI coding agent; I reviewed and approved the text before posting._

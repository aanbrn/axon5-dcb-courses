@smcvb, this pull request depends on #5392, which changes how `AnnotationBasedTagResolver` reads tagged members.

A payload type without a value class member is resolved by `AnnotationBasedTagResolver` as a whole, so it follows #5392
unchanged. For the other payload types, this resolver repeats the member handling of `AnnotationBasedTagResolver` as it
is on `main` today. After #5392, it would differ from core for those payload types in three points:

- It creates the tags of an `Iterable` value once per key. A single-pass `Iterable` tagged with two keys then yields
  tags for the first key only, where core traverses it once for all keys.
- It invokes a method tagged both in a supertype and in its override once per declaration, where core invokes it once.
- It reads each tagged declaration itself, with no fallback to a declaration that needs no `setAccessible`. In a module
  that does not open the payload's package to Axon, a method tagged both in a public interface of an exported package
  and in the implementing class then fails to resolve, where core reads it through the interface method.

I will adapt this pull request once #5392 is decided. One question for that: would you prefer the alternative that the
description offers, a `protected` hook of two methods in `AnnotationBasedTagResolver`, `readValue(Member, Object)` and
`defaultKeyOf(Member)`? This resolver would then override only how a tagged member's value is read and what its default
key is, and reuse the discovery, grouping and expansion of `AnnotationBasedTagResolver` instead of repeating them, so
the two could not drift apart.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._

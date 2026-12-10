@smcvb, #5392 changes how `AnnotationBasedTagResolver` reads tagged members, which affects this pull request.

A payload type without a tagged value class member is resolved by `AnnotationBasedTagResolver` as a whole, unless this
resolver rejects one of its members, so it follows #5392 unchanged. For a payload type that this resolver resolves
itself, it repeats the member handling of `AnnotationBasedTagResolver` as it is on `main` today. After #5392, besides
the value class handling and the exception type that this resolver adds, it would differ from core for those payload
types in four points:

- It creates the tags of an `Iterable` value once per key. A single-pass `Iterable` tagged with two keys then yields
  tags for the first key only, or fails to resolve, where core traverses it once for all keys.
- It invokes a tagged method once for every declaration of it that it finds, such as one in a supertype and its
  override, where core invokes it once.
- It reads each tagged declaration itself, with no fallback to a declaration that Axon can read without
  `setAccessible`. In a module that neither exports nor opens the payload's package to Axon, a method tagged both in a
  public interface of an exported package and in the implementing class then fails to resolve, where core reads it
  through the interface method.
- It reads a tagged record component through its field and through its tagged accessor separately, where core reads
  the accessor once for both, so an explicit accessor that returns another value adds a tag. This concerns a Java
  record that inherits a tagged value class member from a Kotlin interface.

I will adapt this pull request once #5392 is decided. One question for that: would you prefer the alternative that the
description offers, a `protected` hook of two methods in `AnnotationBasedTagResolver`, `readValue(Member, Object)` and
`defaultKeyOf(Member)`? This resolver would then override only how a tagged member's value is read and what its default
key is, and reuse the discovery, grouping and expansion of `AnnotationBasedTagResolver` instead of repeating them.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._

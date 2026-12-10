@smcvb, a note on the order of this pull request and #5387.

#5387 adds an opt-in `AnnotationBasedKotlinTagResolver` to the Kotlin extension. It builds on core's tagging: it hands a
payload type without a value class member to `AnnotationBasedTagResolver` as a whole, and for the other payload types it
repeats the member handling of `AnnotationBasedTagResolver`. So it should follow the semantics that this pull request
introduces.

I suggest deciding this pull request first. Once it is decided, I will adapt #5387 to the outcome, as described in a
comment there.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._

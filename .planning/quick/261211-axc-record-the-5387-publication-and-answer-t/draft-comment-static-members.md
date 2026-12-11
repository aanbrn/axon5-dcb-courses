@smcvb, a question that decides part of this resolver's contract: `AnnotationBasedTagResolver` also reads static
members, because `ReflectionUtils.fieldsOf` and `methodsOf` do not filter them out, and its tests cover none. In Kotlin
these are the companion object members that the JVM places in the class, such as `const val` properties. A payload type
whose tagged members need neither boxing nor a different default key is handed to `AnnotationBasedTagResolver`, so such
a member is tagged there, and this resolver supports these members only so that the member keeps its tag when the
payload also has a value class property. If tags on static members, which have one value for every event of the type,
are not intended, I would rather reject them here and can propose filtering them out in core.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._

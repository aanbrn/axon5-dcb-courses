Right, thanks: the type comparison could not tell the delegate field from a backing field that holds the underlying value. Fixed in 60e101aafd: the `<property>$delegate` field is excluded from boxing by its name, so `@delegate:EventTag` tags stay as `AnnotationBasedTagResolver` gives them, while backing fields and getters of value class properties are still boxed when they hold the underlying value. The delegate test now has a property of a value class over `Lazy`, which fails without the fix.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._

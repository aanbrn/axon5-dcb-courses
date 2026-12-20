# Code Review

**Reviewed:** retry package of the command service
**Depth:** standard
**Status:** issues_found

## Findings

### F-1: The validity rule of the back-off is written in two places

**Files:** `FullJitterRetryPolicy.kt:38-41`, `ConflictRetryProperties.kt:33-39`

The rule that the base is at least 1 ms and that the cap is not below the base is checked in the `init` block of
`FullJitterRetryPolicy` and again in the `init` block of `ConflictRetryProperties`. Two classes own one rule, so a
change to the rule has to be made twice and the two messages can drift apart.

**Fix:** keep the rule in one place and make the other class rely on it.

### F-2: `ceilingAfter` can overflow `Long` for a large base

**File:** `FullJitterRetryPolicy.kt:66`

`baseMillis shl shift` is unchecked. For a large base, such as a base of several days with a shift of 20, the shifted
value wraps around to a negative number, and `random.nextLong` then throws on a negative bound.

**Fix:** replace the shift with `Math.multiplyExact(baseMillis, 1L shl shift)` so that an overflow fails loudly.

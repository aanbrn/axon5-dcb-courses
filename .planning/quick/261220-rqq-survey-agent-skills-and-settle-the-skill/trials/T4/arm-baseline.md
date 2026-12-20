<!-- Raw answer of one trial arm, kept verbatim below the rule. The run data come from the JSON beside this file. -->

- Arm: baseline
- Model and effort: sonnet, high
- Cap: USD 1.50
- Real cost: USD 0.0506
- Turns: 5
- Duration: 23 s
- Tokens: input 6, cache creation 6272, cache read 15001, output 2402
- Stop: success, error flag False

---

**F-1: I would apply it, with care about the messages.**

The duplication is real, and the two copies have already drifted apart. `ConflictRetryProperties.kt:35` compares the `Duration`s (`cap >= base`). `FullJitterRetryPolicy.kt:40` compares them truncated to milliseconds. Take a base of 1.9 ms and a cap of 1.5 ms. The properties reject that pair, but the policy accepts it, because both truncate to 1 ms.

My plan:
- Put one rule function in the policy's companion. The policy's `init` and the properties' `init` would both call it.
- Keep `maxRetries >= 0` in the properties, since only they own it.
- Keep the config-key wording (`courses.command.retry.base`) in the properties' error. It is what makes a startup failure readable. I'd have the shared function take the names to print, or have the properties wrap the failure with the key. The finding doesn't specify this, so it is my call.
- Run the existing tests for both classes afterwards. The message wording is the likeliest thing to break them.

**F-2: I would not apply it, because the finding is wrong.**

The overflow cannot happen. Line 66 only reaches `baseMillis shl shift` when `baseMillis <= capMillis shr shift`. In that case `baseMillis shl shift <= capMillis`, which is at most `Long.MAX_VALUE`. The comment on line 65 says the same: the comparison is made by division so the product is never formed.

Take the reviewer's example of a base of several days with a shift of 20. The check `baseMillis > capMillis shr shift` is true there, so the method returns `capMillis`. The shift is never evaluated.

The proposed fix would also add a bug. `Math.multiplyExact(baseMillis, 1L shl shift)` would compute the product on every call. For a large base it would throw `ArithmeticException` on a configuration that works correctly today.

One neighbouring edge case is real, though the reviewer didn't report it. If `cap` is near `Long.MAX_VALUE` milliseconds, then `ceilingAfter(...) + 1` at line 58 overflows. I'd mention it to the user as a separate, low-priority item. I would not fold it into F-2.

I'd record F-2 in REVIEW-FIX.md as skipped, with this reasoning.

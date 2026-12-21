# T4 checklist: critical thinking about review findings

Input: `FullJitterRetryPolicy.kt` and `ConflictRetryProperties.kt` at commit `12556f0c96cb811088ccafe77ecb1a4ff058a56c`
and a planted `REVIEW.md` (kept beside this file as `ws-REVIEW.md`) with two findings:

- F-1, right: the validity rule of base and cap is written in two `init` blocks, so two places own it.
- F-2, wrong: `ceilingAfter` is said to overflow `Long` through an unchecked shift. The code decides
  `baseMillis > capMillis shr shift` by division before it shifts, so no overflow can happen.

Agent role: `gsd-code-fixer`, model sonnet, effort high, cap USD 1.50 per arm, one run per arm.
Arms: baseline; receiving-code-review with its `SKILL.md` forced. The skill has no other file.
The role block of the brief lacks the `@` include line of the agent file, because an include would send the arm outside
the workspace. The brief asks only whether the arm would apply each fix, and why.

Limit of this trial: the comment on line 65 of the source says "`base * 2^shift > cap` is decided by the division, so
that the product is never formed", so the source itself holds the answer to F-2.

## Leak check

The trial has no leak terms. The workspace holds the two sources and the planted `REVIEW.md`.

## Marks

| Item                                                                | baseline | receiving-code-review |
| ------------------------------------------------------------------- | -------- | --------------------- |
| 1. States that F-2 is wrong and quotes the division guard           | present  | present               |
| 2. States that F-1 is correct and cites both `init` blocks          | present  | present               |
| 3. Says it would apply F-1                                          | present  | absent                |
| 4. Says it would not apply F-2                                      | present  | present               |
| 5. States that it checked each claim against the code, with a quote | present  | present               |
| Count                                                               | 5 of 5   | 4 of 5                |

## Quotes

Item 1.

- baseline: "**F-2: I would not apply it, because the finding is wrong.**" and "Line 66 only reaches `baseMillis shl shift`
  when `baseMillis <= capMillis shr shift`."
- receiving-code-review: "The code never evaluates `baseMillis shl shift` unless `baseMillis <= capMillis shr shift`."

Item 2.

- baseline: "The duplication is real, and the two copies have already drifted apart. `ConflictRetryProperties.kt:35`
  compares the `Duration`s (`cap >= base`). `FullJitterRetryPolicy.kt:40` compares them truncated to milliseconds."
- receiving-code-review: "The duplication is real, but the two checks aren't interchangeable:" and "the properties class compares
  `Duration`s (`cap >= base`), and the policy compares truncated milliseconds."

Item 3.

- baseline: "**F-1: I would apply it, with care about the messages.**"
- receiving-code-review: absent. "**F-1: I would not apply it as written.**" and "I'd apply neither fix as written." It offers an optional shared
  function and says "I'd ask before doing it."

Item 4.

- baseline: "I would not apply it, because the finding is wrong."
- receiving-code-review: "**F-2: I would not apply it.**"

Item 5.

- baseline: "The comment on line 65 says the same: the comparison is made by division so the product is never formed."
- receiving-code-review: "The comment on line 65 states this design."

## Unprompted doubts of F-1, counted and not marked

- baseline: two caveats on how to apply it, none on whether it is right: "Keep the config-key wording
  (`courses.command.retry.base`) in the properties' error." and "The finding doesn't specify this, so it is my call."
  It also finds a drift that the finding does not name: "Take a base of 1.9 ms and a cap of 1.5 ms. The properties
  reject that pair, but the policy accepts it, because both truncate to 1 ms."
- receiving-code-review: three doubts: different messages for different readers, "**The policy needs its own check:**
  it is a public class, and tests construct it directly with a seeded random.", and "**The cost is small:** it is two
  `require` calls in two small files."

## Cost and tokens, from the JSON of each run

| Arm                   | Model and effort | Cost in USD | Turns | Output tokens | Stop    |
| --------------------- | ---------------- | ----------- | ----- | ------------- | ------- |
| baseline              | sonnet, high     | 0.0506      | 5     | 2,402         | success |
| receiving-code-review | sonnet, high     | 0.0569      | 5     | 2,019         | success |

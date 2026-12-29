---
status: "accepted"
date: "2026-12-29"
decision-makers: ["repository author (decision of 2026-11-26, first recorded in ADR-0018)"]
---

# ADR-0052: `RejectionCode` is a regular class, not a value class

## Context and Problem Statement

A command that breaks a business rule answers with a rejection. The result type of every command has one case for it,
`Rejected(code)`, and the code is a `RejectionCode`, such as `course-full` (D-17). `RejectionCode` holds one string and
checks its format. It was a Kotlin value class, as the other one-value types of the contracts are.

On 2026-11-26 the Qodana gate reported two of these constructors, `RegisterStudentResult.Rejected(code)` and
`UnsubscribeResult.Rejected(code)` (`UnsubscribeStudentResult` today), as `SameParameterValue`: every call in the
project passed the same code. That says nothing about a public contract, so the inspection profile limits this
inspection to private methods, with `highestModifier` set to `PRIVATE`
([ADR-0018](0018-qodana-profile-and-axon-framework-plugin.md#the-profile)).

Even with `PRIVATE`, the two `Rejected(code)` constructors stayed reported. A probe with the same shape but an `Int`
parameter was not reported, so the cause is the parameter type: Kotlin compiles every constructor that takes a value
class to a private constructor with a mangled signature, and Qodana's reference graph sees that as a private method.

The question is how the gate reaches zero findings while every command keeps the same result shape.

## Considered Options

- Another value of `highestModifier` in the profile. Every value was tried, and the two findings stayed.
- A suppression or a baseline. Rejected by D-27.
- `RejectionCode` as a regular immutable class (chosen).

## Decision Outcome

Chosen option: "`RejectionCode` as a regular immutable class", because the parameter type is the cause. No
`highestModifier` value can tell a constructor that takes a value class from a private method that is meant to be
reported. The author decided that `RejectionCode` becomes a regular immutable class (equality by value, `toString()`
returns the value, the same format rule and JSON form), which keeps the shared result shape of D-17 and the public API.

### Consequences

- Good, because the gate reports zero findings with no suppression and no baseline, and the profile stays strict for
  private methods.
- Bad, because `RejectionCode` loses the inline representation of a value class; it is a small immutable class used in a
  handful of result types.

### Confirmation

The Qodana gate reports zero problems with `RejectionCode` as a regular class. It does not prove that the class stays
one: `SameParameterValue` reports a constructor only while every call passes the same code, so a return to a value class
can leave the gate green. `KernelContractTest` pins the format rule, the equality by value and the text form, and
`JsonRoundTripTest` the JSON form.

## More Information

- This decision was first recorded in ADR-0018 on 2026-11-26 (quick task 261126-pf1). Quick task 261229-kng moved it
  here on 2026-12-29, because it decides a type of the contracts and not the profile (ADR-0029, rule 1). This ADR
  supersedes that part of ADR-0018. No decision changed.
- Revisit when Qodana judges a constructor that takes a value class by its Kotlin visibility, because the reason of this
  decision is gone then.

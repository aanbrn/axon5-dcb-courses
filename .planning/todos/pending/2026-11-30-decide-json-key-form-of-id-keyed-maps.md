---
created: 2026-11-30T06:30:00.000Z
title: Decide the JSON key form of ID-keyed maps
area: docs
severity: minor
files:
  - backend/serialization-jackson/src/main/kotlin/io/github/aanbrn/courses/serialization/CoursesJsonModule.kt
  - backend/serialization-jackson/src/test/kotlin/io/github/aanbrn/courses/serialization/JsonRoundTripTest.kt
---

## Problem

Today jackson-module-kotlin writes an ID-keyed map key as the raw UUID and rejects the TypeID form; the TypeID form needs a key serializer and a key deserializer. `CoursesJsonModule` KDoc and `JsonRoundTripTest` pin the current behaviour (review WR-02, quick task 261124-oyk).

## Solution

When the first ID-keyed map appears in a contract, decide the JSON key form and record it in an ADR.

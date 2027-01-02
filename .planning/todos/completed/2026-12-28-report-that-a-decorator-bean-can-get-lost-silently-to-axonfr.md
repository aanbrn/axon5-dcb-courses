---
created: 2026-12-28T06:42:52.444Z
title: Report that a decorator bean can get lost silently to AxonFramework
area: upstream
severity: minor
files:
  - docs/upstream/0001-decision-capture-extension-point.md
completed: 2027-01-02
status: completed
---

## Problem

A `DecoratorDefinition` declared as a Spring bean can go missing without an error, so the component stays undecorated.
Found on 2026-12-28 in a review of AxonIQ/AxonFramework#5338 (UP-0001), at upstream `main` `9f1a6fd38f`.

`SpringComponentRegistry` initializes once, just before the first suitable bean is created. Its
`scanForDecoratorDefinitions()` calls `getBeansOfType`, which skips a bean whose configuration class is itself still
being created. When the class that declares the decorator is that first bean, the decorator is left out.

Seen with Spring Boot 3.5.16, without JPA, when both of these hold:

- the application declares its own `Executor`, so Spring Boot does not create `applicationTaskExecutor`, whose early
  creation otherwise starts the scan;
- the decorator is declared in the main application class.

With the decorator in a separate `@Configuration` class the same application works, which is the workaround. Only the
decorator that #5338 had then was tried. Since `b90adfe83a` its users declare no decorator bean.

## Solution

The author decided on 2026-12-28 not to work on this now. When it is taken up, follow the `upstream-contribution` skill:

1. Search AxonIQ/AxonFramework for an existing report.
2. Reproduce it with a plain decorator, without the code of #5338.
3. Try the way that `invokeEnhancers()` of the same class uses since `869289343a` for `ConfigurationEnhancer` beans: get
   the names first, then each bean by its name. It is not checked whether this finds the decorator or only turns the
   silent loss into a failure at startup.
4. Look into the probe with an own `Executor` and JPA, which did not start at all. The cause is unknown and can lie in
   the probe.

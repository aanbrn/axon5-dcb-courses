---
title: "Event model overview"
description: "One board with the four commands of the command service and their events on one timeline, with a link to the page of each slice."
---

# Event model overview

The command service of Phase 3 handles four commands. Each one is a slice with its own page, its own decision model and
its own consistency boundary. This page puts them on one timeline, in the order a user meets them: a student is
registered, a course is created, the student subscribes to the course, and the student gives the seat up again.

## Board

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="overview-dark.svg">
  <img src="overview-light.svg" alt="One timeline of eight frames: the command RegisterStudent and the event StudentRegistered, the command CreateCourse and the event CourseCreated, the command SubscribeStudent and the event StudentSubscribed, and the command UnsubscribeStudent and the event StudentUnsubscribed.">
</picture>

Source: [`overview.mmd`](overview.mmd)

An event that another slice reads appears once, at the position where it is first appended. `SubscribeStudent` reads
`StudentRegistered` and `CourseCreated` from earlier on the timeline, and `UnsubscribeStudent` reads the subscription of
a student to a course, so each of those events keeps one position on the board and the same type name on every page
that names it.

## Slices

| Command              | Page                                          | Boundary of the decision                                                                                                |
| -------------------- | --------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------- |
| `RegisterStudent`    | [Register student](register-student.md)       | The registrations of the one student, so two registrations of different students never conflict.                        |
| `CreateCourse`       | [Create course](create-course.md)             | The creations of the one course ID and of the one normalised name, so only a creation of the same ID or name conflicts. |
| `SubscribeStudent`   | [Subscribe student](subscribe-student.md)     | The seats of the one course and the courses of the one student, so only a change on either axis conflicts.              |
| `UnsubscribeStudent` | [Unsubscribe student](unsubscribe-student.md) | The subscriptions of the single pair of course and student, so no other pair conflicts.                                 |

## Checks

`EventModelPageArchitectureTest` fails the build when a command handler has no page named by the kebab-case of its
command class, when a page lacks its diagram source or one of its renderings, when this board and the slice diagrams
disagree on a frame, or when an example names a test that its linked test classes do not declare. `checkDiagrams`
fails when a committed SVG no longer matches its source (ADR-0017).

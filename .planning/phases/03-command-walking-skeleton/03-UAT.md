---
status: partial
phase: 03-command-walking-skeleton
source: [03-01-SUMMARY.md, 03-02-SUMMARY.md, 03-03-SUMMARY.md, 03-04-SUMMARY.md, 03-05-SUMMARY.md, 03-06-SUMMARY.md, 03-07-SUMMARY.md, 03-08-SUMMARY.md, 03-09-SUMMARY.md, 03-10-SUMMARY.md, 03-11-SUMMARY.md, 03-12-SUMMARY.md, 03-13-SUMMARY.md, 03-14-SUMMARY.md, 03-15-SUMMARY.md, 03-16-SUMMARY.md, 03-17-SUMMARY.md, 03-18-SUMMARY.md, 03-19-SUMMARY.md, 03-20-SUMMARY.md, 03-21-SUMMARY.md, 03-22-SUMMARY.md, 03-23-SUMMARY.md, 03-24-SUMMARY.md, 03-25-SUMMARY.md]
started: 2026-11-30T02:51:52Z
updated: 2026-12-01T04:34:15.979Z
---

## Current Test

[testing complete]

## Tests

### 1. An exhausted conflict retry ends in a typed overload
expected: A command whose append keeps conflicting is retried with capped full-jitter back-off (base 5 ms, cap 250 ms) up to `courses.command.retry.max-retries` (default 25), then fails as `CommandOverloadedException` with code `command-overloaded` and the attempt count, and its message carries no store text. Evidence: FullJitterRetryPolicyTest (7), ConflictRetryTest (8), CommandOverloadedJsonTest (2). Prose-derived: 03-05-SUMMARY has no coverage block.
result: pass

### 2. Decision records and publisher logs hold no payloads or user-entered names
expected: The prohibition on payloads and user-entered names in a record and in publisher logs holds, including for course-name tag values of later slices Why a human: The structural gate greps the event for payload fields and a test asserts a typed name never reaches a record, but whether a normalised course-name tag value counts as a user-entered name is a policy call (see Threat Flags).
result: pass

### 3. Concurrent creations of one course name yield exactly one course on Axon Server
expected: Concurrent creations of one name on Axon Server yield exactly one course Why a human: The concurrent proof on Axon Server is plan 03-11; this plan proves the decision on the in-memory fixture only (T-03-35 concurrency half).
result: pass

### 4. Slice page template embeds light and dark SVGs and links the .mmd source
expected: The slice template embeds both SVG variants through <picture> with prefers-color-scheme, links the .mmd source, has no Mermaid block, and says the Phase 2 template was never checked for rendering Not auto-passed because the SUMMARY coverage block is invalid (verification kind `command` is outside the allowed set). Claimed evidence: grep -c '<picture>' docs/templates/event-model-slice.md prints 2; grep -c '```mermaid' prints 0 (command, pass).
result: pass

### 5. Register-student page describes the four RegisterStudentTest cases
expected: The register-student page describes the four cases of RegisterStudentTest, each ending with its Test: line, plus the boundary, the rejection code and the related ADRs Not auto-passed because the SUMMARY coverage block is invalid (verification kind `command` is outside the allowed set). Claimed evidence: grep -c 'RegisterStudentTest' docs/event-model/register-student.md prints 1 (command, pass).
result: pass

### 6. Committed SVGs come from renderDiagrams and pass checkDiagrams
expected: The committed SVGs are produced by renderDiagrams from register-student.mmd with the pinned mermaid-cli image and pass checkDiagrams Not auto-passed because the SUMMARY coverage block is invalid (verification kind `integration, command` is outside the allowed set). Claimed evidence: mise x -- ./gradlew checkDiagrams checkAdrs spotlessCheck (integration, pass); head -c 30 docs/event-model/register-student-dark.svg | grep -c 'diagram source-sha256' prints 1 (command, pass).
result: pass

### 7. Command service exposes only health (liveness and readiness) over HTTP
expected: The command service is a Spring Boot application; health, with liveness and readiness, is the only exposed HTTP endpoint Not auto-passed because the SUMMARY coverage block is invalid (verification kind `component` is outside the allowed set). Claimed evidence: backend/command-service CommandServiceComponentTest#the health endpoints answer and no other actuator endpoint is exposed (component, pass).
result: pass

### 8. RegisterStudent and CreateCourse through the Spring CommandGateway
expected: RegisterStudent through the Spring CommandGateway yields Registered, then Rejected(student-already-registered); CreateCourse yields Created, and the same normalised name yields Rejected(course-name-taken) Not auto-passed because the SUMMARY coverage block is invalid (verification kind `component` is outside the allowed set). Claimed evidence: backend/command-service CommandServiceComponentTest (three tests tagged STUD-01, COURSE-01, COURSE-02) (component, pass).
result: pass

### 9. A command through the gateway leaves a committed DecisionRecorded event
expected: A command through the gateway leaves a committed DecisionRecorded event under its decision tag; the recorder is DecisionRecordPublisher Not auto-passed because the SUMMARY coverage block is invalid (verification kind `component` is outside the allowed set). Claimed evidence: backend/command-service CommandServiceComponentTest#a command leaves a committed decision record in the store under its decision tag; #the Axon configuration holds the production tag resolver, capture engine and retrying command bus (component, pass).
result: pass

### 10. One GeneralConverter; stored StudentRegistered holds the TypeID
expected: One GeneralConverter serves Axon and a stored StudentRegistered payload holds the TypeID, never the raw UUID (T-03-12) Not auto-passed because the SUMMARY coverage block is invalid (verification kind `component` is outside the allowed set). Claimed evidence: backend/command-service CommandServiceComponentTest#the stored registration holds the TypeID of the student and no raw UUID; #exactly one general converter serves Axon (component, pass).
result: pass

### 11. courses.command.retry.* binds and reaches the enhancer bean
expected: courses.command.retry.* binds to ConflictRetryProperties and reaches the enhancer bean Not auto-passed because the SUMMARY coverage block is invalid (verification kind `component` is outside the allowed set). Claimed evidence: backend/command-service CommandServiceComponentTest#the retry properties bind from courses command retry and reach the enhancer bean (component, pass).
result: pass

### 12. Spring path on a real Axon Server and the 40-way retry proof
expected: The Spring path against a real Axon Server and the 40-way retry proof Why a human: Plan 03-18 runs the Spring application on Axon Server; this plan proves the wiring without it (D-30).
result: pass

### 13. 40-way subscription race and narrow boundary on Axon Server
expected: 40-way concurrent subscription race and the narrow-boundary proof on Axon Server Why a human: The concurrency proof on Axon Server is plan 03-17; this plan proves the decisions on the in-memory fixture only (T-03-13 concurrency half).
result: pass

### 14. Concurrent same-key sends and the byte-payload interceptor path on Axon Server
expected: Concurrent same-key sends on Axon Server (T-03-17 race half) and the Axon Server byte-payload path of the interceptor Why a human: The concurrent same-key proofs on Axon Server are plan 03-18; this plan proves the mechanism on the in-memory fixture, and the existing Axon Server integration tests pass with keyed commands (first-use path only).
result: pass

### 15. The event catalogue guards event evolution
expected: A new or changed event without a catalogue entry, a D-25 tag row, a golden JSON file for every version, or with a property type outside the permissive set fails the build. Evidence: EventTagsTest (9), GoldenEventJsonTest (5), EventsPackageArchitectureTest (5), GoldenFileArchitectureTest (6). Prose-derived: 03-14-SUMMARY has no coverage block.
result: pass

### 16. Interceptor order in Spring and an idempotent RegisterStudent resend
expected: In the Spring context the command interceptors include IdempotencyInterceptor and RejectionCodeInterceptor in that wrapping order, and a RegisterStudent resent through the gateway with its key returns Registered with one StudentRegistered in the store Not auto-passed because the SUMMARY coverage block is invalid (verification kind `component` is outside the allowed set). Claimed evidence: backend/command-service CommandServiceComponentTest (the command interceptors include idempotency and rejection code) (component, pass).
result: pass

### 17. Create-course page describes nine cases and three rejection codes
expected: The create-course page describes nine cases of CreateCourseTest and DecisionCaptureIntegrationTest, each ending with its Test: line, plus the two-criterion boundary and the three rejection codes Why a human: Whether the prose describes the same cases as the tests is checked by reading; plan 03-23 adds the rule that resolves the Test: names.
result: pass

### 18. Subscribe-student page describes every rule, the race and the overload
expected: The subscribe-student page describes every rule in order, the freed seat, the narrow boundary, the 40-way race and the overload, with the two-axis boundary and six rejection codes Why a human: Whether the prose describes the same cases as the tests is checked by reading; plan 03-23 adds the rule that resolves the Test: names.
result: pass

### 19. Unsubscribe-student page describes the freed seat and its boundary
expected: The unsubscribe-student page describes the seat given up, not-subscribed for every pair without a seat, the narrow boundary and the concurrent disjoint decisions, with the one-criterion boundary and its codes Why a human: Whether the prose describes the same cases as the tests is checked by reading; plan 03-23 adds the rule that resolves the Test: names.
result: pass

### 20. ADRs read as reference-quality records for readers coming from aggregates
expected: Whether each ADR explains its decision clearly enough for a reader who moves from aggregates to DCB, and whether the prose reads as a reference-quality record Why a human: Clarity and reasoning quality are editorial judgements that Vale, typos, Prettier and checkAdrs cannot assert; the first reader to meet them is the author.
result: issue
reported: "The article Killing the Aggregate explains well why moving from aggregates to DCB is necessary; it is not clear how our ADRs explain it. Resolution chosen: where a decision differs from aggregate practice, ADR-0020 to ADR-0024 get a short bridging paragraph (what one would do with aggregates, why that is worse, what DCB does here: e.g. set validation for course-name uniqueness, deduplication table vs key inside the decision, stream-version conflict vs criteria conflict); the full before/after comparison stays with DOC-07 and DOC-08 in Phase 13."
severity: major

### 21. CI aggregated coverage verification in the integration-test job
expected: CI computes the aggregated verification in the integration-test job, writes the table to the job summary and uploads the HTML report; the build job excludes the root verification Why a human: The workflow can only be exercised by a real GitHub Actions run; the first pull request run must confirm the summary table, the artifact and that the 30 minute job timeout still holds.
result: blocked
blocked_by: other
reason: "Needs a real GitHub Actions run; the phase branch has not been pushed yet, so no CI run exists to confirm the job summary table, the coverage-report artifact and the 30 minute timeout."

### 22. Generated rejection-code catalogue page reads well
expected: The generated page reads well as published documentation (prose, table width, test lists) Why a human: Readability of the rendered page is a judgment no test asserts; the Tests column is wide by design (one table, prose test names).
result: pass

### 23. Event-model overview reads as one timeline with one boundary line per slice
expected: The overview reads as one timeline in the order a user meets the commands, with a clear one-line boundary per slice Why a human: Whether the board and the boundary lines read well is editorial judgment that no test asserts.
result: pass

### 24. Every requirement-tagged test proves its requirement
expected: Every test that carries a requirement tag proves that requirement and none is tagged only to fill the catalogue Why a human: Whether a test proves the rule it is tagged with is a judgment no check can make; the checks only prove that tags name real requirements and that complete domain requirements have a test.
result: pass

### 25. Generated business specification page reads well
expected: The generated page reads well as a published business specification (the Tests column is wide by design, one table per section) Why a human: Readability of the rendered page is a judgment no test asserts.
result: pass

### 26. A RegisterStudent command through the command service's Axon wiring on a real Axon Server returns Registered and appends one StudentRegistered event tagged student=<TypeID>, with an append condition carrying a non-null consistency marker
expected: A RegisterStudent command through the command service's Axon wiring on a real Axon Server returns Registered and appends one StudentRegistered event tagged student=<TypeID>, with an append condition carrying a non-null consistency marker
result: pass
source: automated
coverage_id: 03-01-D1

### 27. Registering an already registered student ID returns Rejected(student-already-registered) as a value and appends nothing
expected: Registering an already registered student ID returns Rejected(student-already-registered) as a value and appends nothing
result: pass
source: automated
coverage_id: 03-01-D2

### 28. A second student registers while another exists and the decision of the second sources none of the first student's events
expected: A second student registers while another exists and the decision of the second sources none of the first student's events
result: pass
source: automated
coverage_id: 03-01-D3

### 29. The student ID is generated by the caller and carried in the command; the handler never generates an ID
expected: The student ID is generated by the caller and carried in the command; the handler never generates an ID
result: pass
source: automated
coverage_id: 03-01-D4

### 30. Plain-Java tests share one slice registration list and a send helper on the test application
expected: Plain-Java tests share one slice registration list and a send helper on the test application
result: pass
source: automated
coverage_id: 03-01-D5

### 31. StudentName cannot be built blank, longer than 100 code points after trimming or with an ISO control character; of() trims and keeps inner whitespace
expected: StudentName cannot be built blank, longer than 100 code points after trimming or with an ISO control character; of() trims and keeps inner whitespace
result: pass
source: automated
coverage_id: 03-02-D1

### 32. Tags holds course-name, idempotency and decision; MessageNamespace holds courses-diagnostics; MetadataKeys names the four metadata keys
expected: Tags holds course-name, idempotency and decision; MessageNamespace holds courses-diagnostics; MetadataKeys names the four metadata keys
result: pass
source: automated
coverage_id: 03-02-D2

### 33. IdempotencyKey is a value class over UUID whose text is the canonical lower-case UUID; parse refuses upper-case, braces and short forms (T-03-32)
expected: IdempotencyKey is a value class over UUID whose text is the canonical lower-case UUID; parse refuses upper-case, braces and short forms (T-03-32)
result: pass
source: automated
coverage_id: 03-02-D3

### 34. Register-student reads as given-when-then decisions on AxonTestFixture over the production enhancer and slices: register, duplicate, other student, boundary criteria
expected: Register-student reads as given-when-then decisions on AxonTestFixture over the production enhancer and slices: register, duplicate, other student, boundary criteria
result: pass
source: automated
coverage_id: 03-02-D4

### 35. shouldHaveAppended is the one definition of the domain tags of an appended event and is used by the decision tests and the tracer integration test on Axon Server
expected: shouldHaveAppended is the one definition of the domain tags of an appended event and is used by the decision tests and the tracer integration test on Axon Server
result: pass
source: automated
coverage_id: 03-02-D5

### 36. CommandServiceTestApplication.send sends a fresh IdempotencyKey in command metadata unless a test passes one
expected: CommandServiceTestApplication.send sends a fresh IdempotencyKey in command metadata unless a test passes one
result: pass
source: automated
coverage_id: 03-02-D6

### 37. normalizeCourseName is the single, idempotent definition of the uniqueness key: NFKC, white space collapse, trim, Locale.ROOT lower case, independent of the default locale
expected: normalizeCourseName is the single, idempotent definition of the uniqueness key: NFKC, white space collapse, trim, Locale.ROOT lower case, independent of the default locale
result: pass
source: automated
coverage_id: 03-03-D1

### 38. CourseName cannot hold a blank, untrimmed, control-character or over-100-code-point value; 1 and 100 code points, supplementary code points counted once, are accepted
expected: CourseName cannot hold a blank, untrimmed, control-character or over-100-code-point value; 1 and 100 code points, supplementary code points counted once, are accepted
result: pass
source: automated
coverage_id: 03-03-D2

### 39. Capacity rejects 0, negatives and 1001, and accepts 1 and 1000
expected: Capacity rejects 0, negatives and 1001, and accepts 1 and 1000
result: pass
source: automated
coverage_id: 03-03-D3

### 40. StudentName, CourseName and Capacity cross JSON only through their validating constructors, failing with the original IllegalArgumentException as cause; the register-student messages round trip unchanged
expected: StudentName, CourseName and Capacity cross JSON only through their validating constructors, failing with the original IllegalArgumentException as cause; the register-student messages round trip unchanged
result: pass
source: automated
coverage_id: 03-03-D4

### 41. A decision that appended nothing records the position its knowledge ends at (knowledgeMarker), and a committed decision records a knowledgeMarker equal to its append marker
expected: A decision that appended nothing records the position its knowledge ends at (knowledgeMarker), and a committed decision records a knowledgeMarker equal to its append marker
result: pass
source: automated
coverage_id: 03-04-D1

### 42. A decision with two source calls records the lowest of the two markers
expected: A decision with two source calls records the lowest of the two markers
result: pass
source: automated
coverage_id: 03-04-D2

### 43. The record carries the code held by DecisionCaptureKeys.REJECTION_CODE, and null when the context holds none
expected: The record carries the code held by DecisionCaptureKeys.REJECTION_CODE, and null when the context holds none
result: pass
source: automated
coverage_id: 03-04-D3

### 44. renderDiagrams renders each docs/**/*.mmd to a light and a dark SVG in one run with the pinned mermaid-cli image and stamps both from the same source bytes
expected: renderDiagrams renders each docs/**/*.mmd to a light and a dark SVG in one run with the pinned mermaid-cli image and stamps both from the same source bytes
result: pass
source: automated
coverage_id: 03-06-D1

### 45. checkDiagrams runs in check without Docker and fails on a changed source, a hand-edited SVG, a missing variant, a changed image, an SVG without source and an unstamped SVG, naming file and reason
expected: checkDiagrams runs in check without Docker and fails on a changed source, a hand-edited SVG, a missing variant, a changed image, an SVG without source and an unstamped SVG, naming file and reason
result: pass
source: automated
coverage_id: 03-06-D2

### 46. image-mermaid-cli is pinned by tag and digest in the catalog, is not a compose image and is read by the existing Renovate image-* manager
expected: image-mermaid-cli is pinned by tag and digest in the catalog, is not a compose image and is read by the existing Renovate image-* manager
result: pass
source: automated
coverage_id: 03-06-D3

### 47. Every command attempt with a command id is published as a payload-free DecisionRecorded event into the DCB context, appended through EventStore.publish(null, ...) outside the unit of work and tagged only decision=<commandId>
expected: Every command attempt with a command id is published as a payload-free DecisionRecorded event into the DCB context, appended through EventStore.publish(null, ...) outside the unit of work and tagged only decision=<commandId>
result: pass
source: automated
coverage_id: 03-07-D1

### 48. Edge DEMO-01 empty, adjacency and ordering: no record without a command id; two attempts of one command share the decision tag and keep their order; one worker drains one FIFO queue
expected: Edge DEMO-01 empty, adjacency and ordering: no record without a command id; two attempts of one command share the decision tag and keep their order; one worker drains one FIFO queue
result: pass
source: automated
coverage_id: 03-07-D2

### 49. record() never blocks or throws: a full queue drops and counts, a failed publish is counted and the publisher keeps accepting records
expected: record() never blocks or throws: a full queue drops and counts, a failed publish is counted and the publisher keeps accepting records
result: pass
source: automated
coverage_id: 03-07-D3

### 50. The namespace rule admits MessageNamespace.DIAGNOSTICS only in the diagnostics package
expected: The namespace rule admits MessageNamespace.DIAGNOSTICS only in the diagnostics package
result: pass
source: automated
coverage_id: 03-07-D4

### 51. CourseCreated carries name and normalizedName; normalizedName carries the course-name tag next to the course tag, and the shape round trips through the shared Jackson mapper
expected: CourseCreated carries name and normalizedName; normalizedName carries the course-name tag next to the course tag, and the shape round trips through the shared Jackson mapper
result: pass
source: automated
coverage_id: 03-08-D1

### 52. An admin creates a course with a client-generated ID, name and capacity; the result is Created and one CourseCreated tagged course and course-name is appended
expected: An admin creates a course with a client-generated ID, name and capacity; the result is Created and one CourseCreated tagged course and course-name is appended
result: pass
source: automated
coverage_id: 03-08-D2

### 53. A normalised name another course holds is rejected as course-name-taken with nothing appended, for case, white-space and NFKC full-width variants; any valid name is accepted when no course exists
expected: A normalised name another course holds is rejected as course-name-taken with nothing appended, for case, white-space and NFKC full-width variants; any valid name is accepted when no course exists
result: pass
source: automated
coverage_id: 03-08-D3

### 54. An existing course ID is rejected as course-already-exists before the name rule, with the same name and with another name
expected: An existing course ID is rejected as course-already-exists before the name rule, with the same name and with another name
result: pass
source: automated
coverage_id: 03-08-D4

### 55. The boundary of the decision is the events of the course ID or the normalised name, restricted to CourseCreated; a course of another name is outside it
expected: The boundary of the decision is the events of the course ID or the normalised name, restricted to CourseCreated; a course of another name is outside it
result: pass
source: automated
coverage_id: 03-08-D5

### 56. ADR-0017 passes checkAdrs and records context, four options, outcome, consequences, confirmation and the revisit condition (GitHub renders Mermaid 11.15+ without an overlapping toolbar)
expected: ADR-0017 passes checkAdrs and records context, four options, outcome, consequences, confirmation and the revisit condition (GitHub renders Mermaid 11.15+ without an overlapping toolbar)
result: pass
source: automated
coverage_id: 03-09-D4

### 57. The capacity harness is gone; capture and retry are proven on the real create-course decision with an append barrier
expected: The capacity harness is gone; capture and retry are proven on the real create-course decision with an append barrier
result: pass
source: automated
coverage_id: 03-11-D1

### 58. N concurrent CreateCourse commands with one normalised name and different IDs on Axon Server end with exactly one CourseCreated and N-1 course-name-taken, with at least one recorded conflict and zero technical failures
expected: N concurrent CreateCourse commands with one normalised name and different IDs on Axon Server end with exactly one CourseCreated and N-1 course-name-taken, with at least one recorded conflict and zero technical failures
result: pass
source: automated
coverage_id: 03-11-D2

### 59. Stored payloads, versioned names, TypeID tags and a sealed command result survive Axon Server storage, now through real commands
expected: Stored payloads, versioned names, TypeID tags and a sealed command result survive Axon Server storage, now through real commands
result: pass
source: automated
coverage_id: 03-11-D3

### 60. A registered student subscribes to an existing course with a free seat: Subscribed and one StudentSubscribed tagged course and student
expected: A registered student subscribes to an existing course with a free seat: Subscribed and one StudentSubscribed tagged course and student
result: pass
source: automated
coverage_id: 03-12-D1

### 61. A student who already holds a seat is rejected as already-subscribed; after unsubscribing the student can subscribe again
expected: A student who already holds a seat is rejected as already-subscribed; after unsubscribing the student can subscribe again
result: pass
source: automated
coverage_id: 03-12-D2

### 62. The per-student limit is the domain constant MAX_COURSES_PER_STUDENT = 3: two courses subscribe, three are rejected as student-course-limit-reached, three with one given up subscribe
expected: The per-student limit is the domain constant MAX_COURSES_PER_STUDENT = 3: two courses subscribe, three are rejected as student-course-limit-reached, three with one given up subscribe
result: pass
source: automated
coverage_id: 03-12-D3

### 63. A full course is rejected as course-full, a course with capacity minus one accepts, and for capacity 1..10 and 0..capacity taken seats the result is Subscribed exactly when seats remain
expected: A full course is rejected as course-full, a course with capacity minus one accepts, and for capacity 1..10 and 0..capacity taken seats the result is Subscribed exactly when seats remain
result: pass
source: automated
coverage_id: 03-12-D4

### 64. A subscribed student unsubscribes over the narrow pair boundary; anything else, including unknown students and courses, is not-subscribed; a freed seat can be taken again
expected: A subscribed student unsubscribes over the narrow pair boundary; anything else, including unknown students and courses, is not-subscribed; a freed seat can be taken again
result: pass
source: automated
coverage_id: 03-12-D5

### 65. An unknown student is rejected as student-not-found before any other rule
expected: An unknown student is rejected as student-not-found before any other rule
result: pass
source: automated
coverage_id: 03-12-D6

### 66. An unknown course is rejected as course-not-found right after the student check
expected: An unknown course is rejected as course-not-found right after the student check
result: pass
source: automated
coverage_id: 03-12-D7

### 67. The subscribe boundary is the course axis OR the student axis and the unsubscribe boundary is the AND of both tags; events of other courses and students stay outside, asserted through the decision record
expected: The subscribe boundary is the course axis OR the student axis and the unsubscribe boundary is the AND of both tags; events of other courses and students stay outside, asserted through the decision record
result: pass
source: automated
coverage_id: 03-12-D8

### 68. A state-changing command sent again with its key returns its original success and appends no event, even after later changes (register, create, subscribe-unsubscribe-subscribe)
expected: A state-changing command sent again with its key returns its original success and appends no event, even after later changes (register, create, subscribe-unsubscribe-subscribe)
result: pass
source: automated
coverage_id: 03-13-D1

### 69. A command rejected by a business rule changed nothing and is decided afresh on resend with the same key (student-not-found, then Subscribed after registration)
expected: A command rejected by a business rule changed nothing and is decided afresh on resend with the same key (student-not-found, then Subscribed after registration)
result: pass
source: automated
coverage_id: 03-13-D2

### 70. The same key with another payload or another command is the typed rejection idempotency-key-reused of that command's result type and appends nothing
expected: The same key with another payload or another command is the typed rejection idempotency-key-reused of that command's result type and appends nothing
result: pass
source: automated
coverage_id: 03-13-D3

### 71. A create command with a client-generated ID is safely repeatable with its key and a new key is a business rejection, never a second entity
expected: A create command with a client-generated ID is safely repeatable with its key and a new key is a business rejection, never a second entity
result: pass
source: automated
coverage_id: 03-13-D4

### 72. A missing or non-canonical key fails as a technical error and appends nothing
expected: A missing or non-canonical key fails as a technical error and appends nothing
result: pass
source: automated
coverage_id: 03-13-D5

### 73. Every event of a keyed command carries the tag idempotency=<key> and the metadata idempotencyKey and commandFingerprint; events published without a context carry none
expected: Every event of a keyed command carries the tag idempotency=<key> and the metadata idempotencyKey and commandFingerprint; events published without a context carry none
result: pass
source: automated
coverage_id: 03-13-D6

### 74. The fingerprint format and its collision resistance: equal commands equal, any differing field or command name different, property order and JSON formatting irrelevant, objects and bytes alike
expected: The fingerprint format and its collision resistance: equal commands equal, any differing field or command name different, property order and JSON formatting irrelevant, objects and bytes alike
result: pass
source: automated
coverage_id: 03-13-D7

### 75. Outcome restoration for all four commands and the completeness of the command list against the contracts package
expected: Outcome restoration for all four commands and the completeness of the command list against the contracts package
result: pass
source: automated
coverage_id: 03-13-D8

### 76. Slice rules: slices never import each other or the capture, retry and idempotency packages, hold exactly one @EventSourced model, and every handler injects a model of its own slice; the service imports no tooling and the contracts import nothing of the service
expected: Slice rules: slices never import each other or the capture, retry and idempotency packages, hold exactly one @EventSourced model, and every handler injects a model of its own slice; the service imports no tooling and the contracts import nothing of the service
result: pass
source: automated
coverage_id: 03-15-D1

### 77. Command-contract rules: StateChangingCommand on every @Command, sealed *Result with one data object and one Rejected(code) implementing Rejection, rejection tables beside their command
expected: Command-contract rules: StateChangingCommand on every @Command, sealed *Result with one data object and one Rejected(code) implementing Rejection, rejection tables beside their command
result: pass
source: automated
coverage_id: 03-15-D2

### 78. Diagnostics isolation: Tags.DECISION only on diagnostics events, exactly one tag per diagnostics event
expected: Diagnostics isolation: Tags.DECISION only on diagnostics events, exactly one tag per diagnostics event
result: pass
source: automated
coverage_id: 03-15-D3

### 79. A reason comment on every @Suppress of the backend and tooling sources
expected: A reason comment on every @Suppress of the backend and tooling sources
result: pass
source: automated
coverage_id: 03-15-D4

### 80. Every event appended by a command carries the metadata commandId (the command message identifier) and attempt (the attempt that committed it); the winner of a conflict carries attempt 1 and the loser's retried record is attempt 2
expected: Every event appended by a command carries the metadata commandId (the command message identifier) and attempt (the attempt that committed it); the winner of a conflict carries attempt 1 and the loser's retried record is attempt 2
result: pass
source: automated
coverage_id: 03-16-D1

### 81. A rejected command's record carries its rejection code (course-name-taken, student-already-registered, idempotency-key-reused); a committed command's record carries none; the hook never changes a result
expected: A rejected command's record carries its rejection code (course-name-taken, student-already-registered, idempotency-key-reused); a committed command's record carries none; the hook never changes a result
result: pass
source: automated
coverage_id: 03-16-D2

### 82. A DecisionRecorded event carries neither idempotencyKey nor commandId metadata and no idempotency tag
expected: A DecisionRecorded event carries neither idempotencyKey nor commandId metadata and no idempotency tag
result: pass
source: automated
coverage_id: 03-16-D3

### 83. 40 students race for a course of capacity 10 on Axon Server: exactly 10 Subscribed, 30 course-full, 10 stored StudentSubscribed events, at least one conflict, zero exceptions
expected: 40 students race for a course of capacity 10 on Axon Server: exactly 10 Subscribed, 30 course-full, 10 stored StudentSubscribed events, at least one conflict, zero exceptions
result: pass
source: automated
coverage_id: 03-17-D1

### 84. At maxRetries = 1 every caller receives a result, a course-full rejection or a CommandOverloaded failure with code command-overloaded after the Axon Server hop; no caller sees AppendEventsTransactionRejectedException; capacity is never exceeded
expected: At maxRetries = 1 every caller receives a result, a course-full rejection or a CommandOverloaded failure with code command-overloaded after the Axon Server hop; no caller sees AppendEventsTransactionRejectedException; capacity is never exceeded
result: pass
source: automated
coverage_id: 03-17-D2

### 85. Ten disjoint subscriptions, and an unsubscription plus a subscription of another pair plus a course creation, all held at the barrier, commit at attempt 1 with no conflict
expected: Ten disjoint subscriptions, and an unsubscription plus a subscription of another pair plus a course creation, all held at the barrier, commit at attempt 1 with no conflict
result: pass
source: automated
coverage_id: 03-17-D3

### 86. Ten concurrent RegisterStudent commands with one key and payload append one StudentRegistered, all return Registered, nine conflicts are recorded
expected: Ten concurrent RegisterStudent commands with one key and payload append one StudentRegistered, all return Registered, nine conflicts are recorded
result: pass
source: automated
coverage_id: 03-18-D1

### 87. Ten concurrent RegisterStudent commands for one student with ten keys append one StudentRegistered; one Registered, nine student-already-registered
expected: Ten concurrent RegisterStudent commands for one student with ten keys append one StudentRegistered; one Registered, nine student-already-registered
result: pass
source: automated
coverage_id: 03-18-D2

### 88. Ten concurrent CreateCourse commands with one client-generated course ID, ten keys and ten names append one CourseCreated; nine course-already-exists
expected: Ten concurrent CreateCourse commands with one client-generated course ID, ten keys and ten names append one CourseCreated; nine course-already-exists
result: pass
source: automated
coverage_id: 03-18-D3

### 89. Decision records for committed, rejected (code and knowledge marker) and conflicting attempts are in the journal; course and student criteria never return one
expected: Decision records for committed, rejected (code and knowledge marker) and conflicting attempts are in the journal; course and student criteria never return one
result: pass
source: automated
coverage_id: 03-18-D4

### 90. Sourcing a rejected decision's criteria from the start and keeping entries with token <= knowledgeMarker reproduces exactly the events it saw
expected: Sourcing a rejected decision's criteria from the start and keeping entries with token <= knowledgeMarker reproduces exactly the events it saw
result: pass
source: automated
coverage_id: 03-18-D5

### 91. The Spring Boot service on a real Axon Server answers the four commands with typed results, tags and stamps every event, and records every decision
expected: The Spring Boot service on a real Axon Server answers the four commands with typed results, tags and stamps every event, and records every decision
result: pass
source: automated
coverage_id: 03-18-D6

### 92. ADR-0020 records decision records as best-effort DecisionRecorded events in the DCB context, the rejected separate context with the probe evidence, the unneeded RecordDecision fallback and a Confirmation that names the isolation, publisher and integration tests
expected: ADR-0020 records decision records as best-effort DecisionRecorded events in the DCB context, the rejected separate context with the probe evidence, the unneeded RecordDecision fallback and a Confirmation that names the isolation, publisher and integration tests
result: pass
source: automated
coverage_id: 03-20-D1

### 93. ADR-0021 records the key as the only, mandatory, permanent idempotency mechanism inside the decision, with fingerprints, idempotency-key-reused, no replay of rejections and the K1 fallback that was not needed
expected: ADR-0021 records the key as the only, mandatory, permanent idempotency mechanism inside the decision, with fingerprints, idempotency-key-reused, no replay of rejections and the K1 fallback that was not needed
result: pass
source: automated
coverage_id: 03-20-D2

### 94. ADR-0022, ADR-0023 and ADR-0024 record the value, event and retry decisions with their rejected alternatives, evidence and enforcing tests; numbering runs 0001 to 0024 without a gap
expected: ADR-0022, ADR-0023 and ADR-0024 record the value, event and retry decisions with their rejected alternatives, evidence and enforcing tests; numbering runs 0001 to 0024 without a gap
result: pass
source: automated
coverage_id: 03-20-D3

### 95. One aggregated Kover report merges the six backend modules over unit, component and integration suites; koverVerify and checkCoverageTiers run in check
expected: One aggregated Kover report merges the six backend modules over unit, component and integration suites; koverVerify and checkCoverageTiers run in check
result: pass
source: automated
coverage_id: 03-21-D1

### 96. Layered thresholds hold: high tier 98.7 % lines and 91.4 % branches (bounds 95/90), whole backend 98.6 % and 90.4 % (bounds 80/70)
expected: Layered thresholds hold: high tier 98.7 % lines and 91.4 % branches (bounds 95/90), whole backend 98.6 % and 90.4 % (bounds 80/70)
result: pass
source: automated
coverage_id: 03-21-D2

### 97. Exclusions exist in one place only, by class pattern with a reason, exclusions win over tier patterns, and no exclusion annotation exists
expected: Exclusions exist in one place only, by class pattern with a reason, exclusions win over tier patterns, and no exclusion annotation exists
result: pass
source: automated
coverage_id: 03-21-D3

### 98. The coverage convention and its tier code are governed paths with matching ask rules
expected: The coverage convention and its tier code are governed paths with matching ask rules
result: pass
source: automated
coverage_id: 03-21-D5

### 99. MarkdownTable renders tables exactly as Prettier 3 formats them (padding, separator, display width, pipe escape, row-width validation)
expected: MarkdownTable renders tables exactly as Prettier 3 formats them (padding, separator, display width, pipe escape, row-width validation)
result: pass
source: automated
coverage_id: 03-22-D1

### 100. RejectionCatalogue reads every RejectionCode literal, its command, rule and referencing tests, and the technical overload code
expected: RejectionCatalogue reads every RejectionCode literal, its command, rule and referencing tests, and the technical overload code
result: pass
source: automated
coverage_id: 03-22-D2

### 101. generateCatalogues writes docs/catalogues/rejection-codes.md and regeneration leaves the committed page unchanged
expected: generateCatalogues writes docs/catalogues/rejection-codes.md and regeneration leaves the committed page unchanged
result: pass
source: automated
coverage_id: 03-22-D3

### 102. check fails on a duplicate, a malformed or an untested rejection code and on a stale committed page
expected: check fails on a duplicate, a malformed or an untested rejection code and on a stale committed page
result: pass
source: automated
coverage_id: 03-22-D4

### 103. One overview board shows all four Phase 3 slices on one timeline, rendered to light and dark SVG through the D-36 pipeline
expected: One overview board shows all four Phase 3 slices on one timeline, rendered to light and dark SVG through the D-36 pipeline
result: pass
source: automated
coverage_id: 03-23-D1

### 104. A rule fails the build when a handled command has no page, diagram source or rendering, or when an example cites a test that no linked class declares
expected: A rule fails the build when a handled command has no page, diagram source or rendering, or when an example cites a test that no linked class declares
result: pass
source: automated
coverage_id: 03-23-D2

### 105. The overview and the slice diagrams agree on every frame, so the shared events appear once with the same type name
expected: The overview and the slice diagrams agree on every frame, so the shared events appear once with the same type name
result: pass
source: automated
coverage_id: 03-23-D3

### 106. The register-student page links ADR-0020, ADR-0021, ADR-0022 and ADR-0023 next to ADR-0007 and ADR-0017
expected: The register-student page links ADR-0020, ADR-0021, ADR-0022 and ADR-0023 next to ADR-0007 and ADR-0017
result: pass
source: automated
coverage_id: 03-23-D4

### 107. The TypeID vector and property tests that prove the format rules carry @Tag(IDEM-04), so the completeness check binds IDEM-04
expected: The TypeID vector and property tests that prove the format rules carry @Tag(IDEM-04), so the completeness check binds IDEM-04
result: pass
source: automated
coverage_id: 03-24-D1

### 108. Requirements parses requirement lines, sections, deferred lines without a checkbox, ignores the traceability table, rejects duplicate and malformed IDs
expected: Requirements parses requirement lines, sections, deferred lines without a checkbox, ignores the traceability table, rejects duplicate and malformed IDs
result: pass
source: automated
coverage_id: 03-24-D2

### 109. Every decision, race and idempotency test carries a requirement tag and a backticked prose name; no production source declares a backticked function name
expected: Every decision, race and idempotency test carries a requirement tag and a backticked prose name; no production source declares a backticked function name
result: pass
source: automated
coverage_id: 03-24-D3

### 110. The committed business-rules page equals the generated page; unknown and wrongly cased tags, an empty catalogue and a complete domain requirement without a tagged test fail
expected: The committed business-rules page equals the generated page; unknown and wrongly cased tags, an empty catalogue and a complete domain requirement without a tagged test fail
result: pass
source: automated
coverage_id: 03-24-D4

### 111. scripts/qodana.sh exits 0 on the phase's final HEAD (0 problems, 53 modules, no baseline, no suppression, plugin loaded)
expected: scripts/qodana.sh exits 0 on the phase's final HEAD (0 problems, 53 modules, no baseline, no suppression, plugin loaded)
result: pass
source: automated
coverage_id: 03-25-D1

### 112. A probe copy with one unannotated unused private function reports only that function (UnusedSymbol and its Annotator duplicate); no annotated Axon member is reported
expected: A probe copy with one unannotated unused private function reports only that function (UnusedSymbol and its Annotator duplicate); no annotated Axon member is reported
result: pass
source: automated
coverage_id: 03-25-D2

### 113. ADR-0018 Confirmation names the phase-end run and its result; checkAdrs and checkQodanaProfile stay green
expected: ADR-0018 Confirmation names the phase-end run and its result; checkAdrs and checkQodanaProfile stay green
result: pass
source: automated
coverage_id: 03-25-D3

### 114. Identifiers generated by the application and by Axon are UUIDv7
expected: Every identifier generated in a service process is a UUIDv7, matching the entity ID policy (IDEM-04, ADR-0007): `IdempotencyKey.random()` (backend/contracts/kernel/.../IdempotencyKey.kt:31, today `UUID.randomUUID()`) and the Axon message identifiers that `GenericMessage` takes from `org.axonframework.common.IdentifierFactory`, whose `DefaultIdentifierFactory` generates UUID v4 unless a custom implementation is registered through `META-INF/services/org.axonframework.common.IdentifierFactory`.
result: issue
reported: "Why do we use UUID v4 when we agreed on v7? Axon has IdentifierFactory and its default implementation generates UUID v4, which means we can provide our own, more correct implementation."
severity: minor

### 115. Decide on WR-01 (clock regression in `Version7UuidGenerator.timeOrdered()`): fix it (keep the last issued millisecond under the existing lock and feed `max(now, last)` to `construct`, plus a regressing-clock test and a global-order test) or narrow the contract wording in `UuidGenerator`, `Version7UuidGenerator`, ADR-0025 and 03-27
expected: The ordering promise and the code agree.
result: pass

### 116. UAT test 20 re-check: read the five `### Coming from aggregates` subsections (ADR-0020 to ADR-0024) as a reader who knows aggregates
expected: Each explains what the aggregate habit is, why it fails here, and what DCB does. Verifier reading: all five do (four sentences each; set validation through lookup table, registry aggregate or reservation saga in ADR-0022; processed-keys set or dedup table in ADR-0021; stream-version versus criteria conflict in ADR-0024; one stream per aggregate versus one fact with several tags in ADR-0023; knowledge marker versus sequence number in ADR-0020).
result: issue
reported: "ADR-0020: It sounds far too technical. It is very hard for a reader to grasp the point. ADR-0021: Slightly clearer, but still too technical. A reader will find it hard to take in from this one paragraph alone. ADR-0022: Correct in principle, but probably clear only to someone who has already built this with aggregates on the previous Axon version; for everyone else the pain of the problem will not be obvious. ADR-0023: The same here: too technical, the pain is not obvious. ADR-0024: Too technical here as well, the pain is not obvious."
severity: minor

### 117. Judge prohibition (03-07): a DecisionRecorded event and the publisher log lines must not store event payloads, sourced event content or user-entered names
expected: Accept that `DecisionRecorded` holds types, tags, criteria, markers and codes only. Verifier verdict (non-authoritative, LLM judgment): PASS. The event has no payload field, the publisher logs batch size and failure type only, and student names never appear. One tension for the author: for `CreateCourse` the criteria strings and the appended-event tags carry `course-name=<normalised course name>`, a transformed user-entered name. The prohibition's second clause allows tags and criteria. (The author ruled PASS on this in UAT test 2.)
result: pass

### 118. Judge prohibitions (03-17, 03-18): concurrency and idempotency proofs are not weakened
expected: Verifier verdict (non-authoritative): PASS. The barrier-driven tests assert zero exceptions and exact counts, use the default retry bound, and never purge the store. I re-ran all ten integration classes on this run (29 tests, 0 failures).
result: pass

### 119. Judge prohibition (03-19): slice pages describe no case, code or boundary criterion that no test proves and no decision model contains
expected: Verifier verdict (non-authoritative): PASS. `EventModelPageArchitectureTest` is green and fails when a page names a test that does not exist. It proves test names exist, not that every prose sentence matches the test body.
result: pass

### 120. Judge prohibition (03-24): no test is tagged with a requirement it does not prove, and no infrastructure test is tagged to fill the catalogue
expected: Verifier verdict (non-authoritative): PASS on a spot check. The new IDEM-04 tags sit on `Version7UuidGeneratorTest`, `UuidGeneratorTest`, `UuidGeneratorIdentifierFactoryTest` and `IdempotencyKeyTest`, which do prove the generator and factory clauses of IDEM-04. Not every tag was read against its test body.
result: pass

### 121. Judge prohibition (03-21): the coverage gate is not reached by lowering thresholds, adding exclusions or asserting nothing
expected: Verifier verdict (non-authoritative): PASS. `checkCoverageTiers` and `koverVerify` are green on this run; thresholds are unchanged (95/90 high tier, 80/70 whole backend) and the gap-closure plans added no exclusion.
result: pass

### 122. Decide how to close the per-student-limit race gap (see `behavior_unverified_items`): add the four-course race test, or accept the unit and overlap evidence
expected: Either a green real-Axon-Server race test for one student over four courses, or an explicit acceptance recorded in the verification
result: pass

### 123. UAT test 21: run the phase branch through GitHub Actions and read the `Integration tests and coverage` job
expected: The job summary shows the coverage table, the `coverage-report` artifact exists, the build job excludes the root `koverVerify`, and the 30 minute job timeout holds
result: blocked
blocked_by: other
reason: "123 blocked"

### 124. UAT test 116 (UAT test 20 re-check): read the six rewritten `### Coming from aggregates` subsections (ADR-0020 to ADR-0024 and ADR-0026) as a reader who knows aggregates and has not met DCB terms
expected: Each tells one concrete moment of the courses domain, how an aggregate design models it, what visibly goes wrong (or, for ADR-0020, what the cost of DCB is) and what DCB does, with no unexplained DCB term. This is the author's reading that closes G-03-116 (UAT gap status is still `failed` in 03-UAT.md until then).
result: pass

## Summary

total: 124
passed: 119
issues: 3
pending: 0
skipped: 0
blocked: 2

## Gaps

- gap_id: G-03-114
  truth: "Every identifier generated in a service process is a UUIDv7, matching the entity ID policy (IDEM-04, ADR-0007): `IdempotencyKey.random()` (backend/contracts/kernel/.../IdempotencyKey.kt:31, today `UUID.randomUUID()`) and the Axon message identifiers that `GenericMessage` takes from `org.axonframework.common.IdentifierFactory`, whose `DefaultIdentifierFactory` generates UUID v4 unless a custom implementation is registered through `META-INF/services/org.axonframework.common.IdentifierFactory`."
  status: resolved
  resolved_by: 03-29-PLAN.md
  resolved_at: 2026-12-01
  reason: "User reported: Why do we use UUID v4 when we agreed on v7? Axon has IdentifierFactory and its default implementation generates UUID v4, which means we can provide our own, more correct implementation."
  severity: minor
  test: 114
  root_cause: "Two independent causes from one policy gap. IdempotencyKey.random() calls UUID.randomUUID() by plan choice (03-02-PLAN.md:109; IdempotencyKeyTest pins version 4; 03-SECURITY.md AR-03-03 cites random v4). No module registers META-INF/services/org.axonframework.common.IdentifierFactory, so Axon falls back to DefaultIdentifierFactory (v4) for every GenericMessage id, including persisted event identifiers and the commandId in decision=<commandId> tags and metadata. IDEM-04, ADR-0007 and PROJECT.md require UUIDv7 for entity IDs only; D-11, ADR-0020 and ADR-0021 name no version and nothing mentions IdentifierFactory."
  artifacts:
    - path: "backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/IdempotencyKey.kt"
      issue: "KDoc says version 4 and random() uses UUID.randomUUID()"
    - path: "backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/TypedId.kt"
      issue: "the only UUIDv7 generator is private to TypedIdCompanion"
    - path: "backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/IdempotencyKeyTest.kt"
      issue: "pins UUID_VERSION_4"
    - path: "backend/command-service/src/main/resources"
      issue: "no META-INF/services IdentifierFactory registration; contracts cannot host it (Axon compileOnly, ContractsArchitectureTest)"
    - path: "docs/adr/0007-kotlin-ids-tags-and-serialization.md"
      issue: "v7 rule scoped to entity IDs only"
    - path: "docs/adr/0021-idempotency-keys-inside-the-decision.md"
      issue: "key described as UUID without a version"
    - path: "docs/adr/0020-decision-records-as-diagnostic-events.md"
      issue: "commandId version unstated"
    - path: ".planning/REQUIREMENTS.md"
      issue: "IDEM-04 covers entity IDs only; docs/catalogues/business-rules.md is generated from it"
    - path: ".planning/phases/03-command-walking-skeleton/03-SECURITY.md"
      issue: "T-03-16 / AR-03-03 rationale relies on 122 random bits of v4"
  missing:
    - "One shared UUIDv7 generator in the kernel used by TypedIdCompanion.random() and IdempotencyKey.random(); keys need fresh random bits per call (JUG timeBasedEpochRandomGenerator), not the per-millisecond counter generator"
    - "A public no-arg thread-safe IdentifierFactory subclass producing UUIDv7 plus exactly one META-INF/services/org.axonframework.common.IdentifierFactory file in a module with Axon at runtime (command-service main or a new shared backend module; decide placement)"
    - "Tests: IdempotencyKeyTest expects version 7; factory unit test (v7, IETF variant, concurrent uniqueness); CommandServiceComponentTest asserts the custom factory is active and stored commandId/event identifiers are v7"
    - "Docs: extend the v7 rule to idempotency keys and Axon message ids (ADR-0007/0020/0021 amendment or a new ADR) with the documented third-party exceptions (UnitOfWorkFactory, JdbcTokenStore config token, Axon Server connector instruction ids); update IDEM-04 and regenerate business-rules.md; update T-03-16/AR-03-03 rationale"
  debug_session: .planning/debug/identifiers-not-uuidv7.md
  author_decisions: |
    2026-11-30, given by the author in the UAT session:
    - Scope: UUIDv7 is required where an identifier is indexed or persisted, not everywhere: every identifier Axon takes from IdentifierFactory and every identifier our own code generates. Third-party transient ids (Axon Server connector instruction and result ids, UnitOfWorkFactory, JdbcTokenStore config token) are out of scope; no upstream record.
    - One source: our own UUIDv7 generation mechanism, designed as an extension point in the manner of Axon's IdentifierFactory, with a properly descriptive name; the project IdentifierFactory delegates to it and application code uses it too.
    - Quality: make it elegant, a showcase piece of the reference project.
- gap_id: G-03-20
  truth: "Whether each ADR explains its decision clearly enough for a reader who moves from aggregates to DCB, and whether the prose reads as a reference-quality record Why a human: Clarity and reasoning quality are editorial judgements that Vale, typos, Prettier and checkAdrs cannot assert; the first reader to meet them is the author."
  status: resolved
  resolved_by: 03-26-PLAN.md
  resolved_at: 2026-12-01
  reason: "User reported: The article Killing the Aggregate explains well why moving from aggregates to DCB is necessary; it is not clear how our ADRs explain it. Resolution chosen: where a decision differs from aggregate practice, ADR-0020 to ADR-0024 get a short bridging paragraph (what one would do with aggregates, why that is worse, what DCB does here: e.g. set validation for course-name uniqueness, deduplication table vs key inside the decision, stream-version conflict vs criteria conflict); the full before/after comparison stays with DOC-07 and DOC-08 in Phase 13."
  severity: major
  test: 20
  root_cause: "Nothing required ADR-0020..0024 to compare a decision with aggregate practice: DOC-03 and its ROADMAP cross-cutting row have no content clause and all aggregate comparison was assigned to DOC-07/DOC-08 (Phase 13); docs/templates/adr.md is plain MADR with no prompt about the practice a decision replaces while doc-page.md defers reasoning to ADRs; plan 03-20 must_haves, options and acceptance criteria were DCB-internal mechanism checklists and its read_first skipped the 03-RESEARCH sections that already contrast aggregates."
  artifacts:
    - path: "docs/adr/0020-decision-records-as-diagnostic-events.md"
      issue: "Context lacks bridge: knowledge marker vs aggregate sequence number; tag isolation vs stream membership"
    - path: "docs/adr/0021-idempotency-keys-inside-the-decision.md"
      issue: "Context does not name the aggregate habit (processed-keys set or dedup table) and why it fails across two aggregates"
    - path: "docs/adr/0022-valid-by-construction-command-values.md"
      issue: "Context does not frame course-name uniqueness as the aggregate set-validation problem (lookup table, registry aggregate, reservation saga)"
    - path: "docs/adr/0023-event-catalogue-and-versioning.md"
      issue: "Context does not contrast one-stream aggregate events with multi-tag facts"
    - path: "docs/adr/0024-bounded-conflict-retry-and-typed-overload.md"
      issue: "Context does not contrast stream-version conflicts with criteria conflicts"
    - path: "docs/templates/adr.md"
      issue: "no guidance to state the practice a decision replaces"
    - path: ".planning/ROADMAP.md"
      issue: "DOC-03 cross-cutting convention row has no content clause"
  missing:
    - "A short (3-5 sentence) 'Coming from aggregates' subsection at the end of Context in each of ADR-0020..0024, using the per-ADR content in the debug session, plus a More Information update note that no decision changed (status and date kept)"
    - "Recurrence guard: guidance line in docs/templates/adr.md and a content clause on the DOC-03 row of ROADMAP cross-cutting conventions so later phases carry it into ADR must_haves"
    - "Keep the full before/after comparison out of scope (DOC-07/DOC-08, Phase 13); do not add aggregates as a Considered Option"
  debug_session: .planning/debug/adrs-lack-aggregate-bridge.md

- gap_id: G-03-116
  truth: "Each `### Coming from aggregates` subsection of ADR-0020 to ADR-0024 lets a reader who knows aggregates grasp what the aggregate habit is, why it fails here and what DCB does"
  status: resolved
  resolved_by: 03-32-PLAN.md
  resolved_at: 2026-12-01
  reason: "User reported: ADR-0020: It sounds far too technical. It is very hard for a reader to grasp the point. ADR-0021: Slightly clearer, but still too technical. A reader will find it hard to take in from this one paragraph alone. ADR-0022: Correct in principle, but probably clear only to someone who has already built this with aggregates on the previous Axon version; for everyone else the pain of the problem will not be obvious. ADR-0023: The same here: too technical, the pain is not obvious. ADR-0024: Too technical here as well, the pain is not obvious."
  severity: minor
  test: 116
  root_cause: "The brief, not the wording: the G-03-20 diagnosis drafted each bridge as an abstract comparison of mechanisms in DCB vocabulary and plan 03-26 dictated it nearly verbatim, with no reader definition, no concrete courses-domain scenario, no visible consequence and no definition of DCB terms; the template, the plan and the ROADMAP deferred per-scenario comparison to DOC-07/DOC-08, and a three-to-five-sentence cap (gated by counting sentences) squeezed the content into 50-70-word sentences. Every check tested presence, position and sentence count, none tested comprehension."
  artifacts:
    - path: "docs/adr/0020-decision-records-as-diagnostic-events.md"
      issue: "Abstract mechanism comparison, undefined DCB terms; the contrast runs the other way (a decision record is a cost DCB adds)"
    - path: "docs/adr/0021-idempotency-keys-inside-the-decision.md"
      issue: "Abstract mechanism comparison, undefined DCB terms, no visible consequence"
    - path: "docs/adr/0022-valid-by-construction-command-values.md"
      issue: "Set-validation pain named but not shown"
    - path: "docs/adr/0023-event-catalogue-and-versioning.md"
      issue: "Abstract mechanism comparison, undefined DCB terms, no visible consequence"
    - path: "docs/adr/0024-bounded-conflict-retry-and-typed-overload.md"
      issue: "Abstract mechanism comparison, undefined DCB terms, no visible consequence"
    - path: "docs/adr/0026-one-narrow-decision-model-per-slice.md"
      issue: "Same defect, written later from the same template (outside the UAT 116 scope)"
    - path: "docs/templates/adr.md"
      issue: "Sentence cap, slot-only guidance, scenarios deferred to DOC-07/DOC-08"
    - path: ".planning/ROADMAP.md"
      issue: "DOC-03 row carries the same content clause into later plans"
  missing:
    - "A reader definition (knows Axon 4 aggregates, does not know DCB terms) and a scenario-first shape: a concrete courses-domain moment, the aggregate design, the visible consequence, the DCB answer with every DCB term avoided or explained"
    - "ADR-0020 framed as the cost DCB adds rather than as an aggregate failure"
    - "The same guidance in the template and the ROADMAP DOC-03 clause, replacing the sentence-count gate with an independent fresh-agent reader test and an undefined-term check"
  debug_session: .planning/debug/coming-from-aggregates-sections-too-technical.md

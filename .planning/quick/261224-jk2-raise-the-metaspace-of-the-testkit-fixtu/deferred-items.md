## Deferred Items

- A heap dump of an exhausted TestKit fixture daemon lands untracked in `build-logic/`
  status: resolved
  **Resolution:** quick task 261224-lj9 left the heap dump out of the fixture daemon arguments (ADR-0033, amendment of
  2026-12-24), and no `.gitignore` entry was added, because no other JVM that the build starts asks for one.
  **What:** the fixture daemons keep `-XX:+HeapDumpOnOutOfMemoryError`, and HotSpot writes `java_pid<pid>.hprof` into
  the working directory of the test JVM, `build-logic/`, which `.gitignore` does not cover. TestKit's default arguments
  had the same flag, so this predates quick task 261224-jk2.

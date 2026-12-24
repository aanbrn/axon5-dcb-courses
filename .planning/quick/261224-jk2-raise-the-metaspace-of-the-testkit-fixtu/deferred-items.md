## Deferred Items

- A heap dump of an exhausted TestKit fixture daemon lands untracked in `build-logic/`
  status: open
  **What:** the fixture daemons keep `-XX:+HeapDumpOnOutOfMemoryError`, and HotSpot writes `java_pid<pid>.hprof` into
  the working directory of the test JVM, `build-logic/`, which `.gitignore` does not cover. TestKit's default arguments
  had the same flag, so this predates quick task 261224-jk2.

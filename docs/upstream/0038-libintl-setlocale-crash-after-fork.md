---
id: "UP-0038"
product: "gettext"
product-version: "1.0"
status: "reported"
workaround: true
upstream:
  [
    "https://lists.gnu.org/archive/html/bug-gettext/2026-11/msg00001.html",
    "https://lists.gnu.org/archive/html/bug-bash/2026-11/msg00004.html",
    "https://lists.gnu.org/archive/html/bug-bash/2026-10/msg00049.html",
  ]
reported: "2026-11-04"
updated: "2026-12-29"
---

# UP-0038: On macOS, a subshell of Homebrew bash can crash when it goes back to the default locale

## Symptom

A shell script sorts a file with `LC_ALL=C sort file` inside a subshell. Under Homebrew bash 5.3.20 on macOS the
subshell sometimes dies with `Segmentation fault: 11` right after the command has finished. Under the bash 3.2 of macOS
it does not.

The defect is not in bash but in `libintl`, the library of GNU gettext that Homebrew bash uses for its locale and the
bash of macOS does not. Homebrew links bash 5.3.20 with gettext 1.0. The product key `gettext` is a host package without
a pinned key in this repository, so the dependency-update advisory never matches this record.

The impact on this repository:

- On 2026-12-22 `scripts/test-lint.sh` gave 532 passed and 2 failed cases with Homebrew bash first on `PATH`, and the
  step `shell-tests-and-isolation` of `scripts/lint.sh` failed with it. Four new runs of the scripts of that day failed
  on 2026-12-29 too, with 2 to 13 failed cases. The crashes hit the checks `claude-md`, `skill-mapping` and
  `renovate-notes`, which ran as functions in a subshell of `scripts/lint.sh` then.
- Since quick task 261222-n01 of the same day each check is a process of its own. So its commands run outside a subshell
  and no longer crash. Three assertions of the shell tests still had such a command in a command substitution. A crash
  there stayed unseen, because `grep` had already printed its answer.
- The tests start every script with a cleared environment, so they meet the defect while a terminal that sets `LANG`
  does not.

## Minimal reproduction

macOS with Homebrew bash first on `PATH`, no locale variable in the environment. One run crashes rarely, so count:

```shell
crashes=0
for run in $(seq 400); do
  env -i /opt/homebrew/bin/bash -c '(LC_ALL=C true; :)' 2>/dev/null || crashes=$((crashes + 1))
done
echo "$crashes of 400 runs crashed"
```

Results of 2026-12-29 on macOS 27.2.1, Apple silicon, bash 5.3.20 and gettext 1.0, both from Homebrew:

| Command                                          | Crashes          |
| ------------------------------------------------ | ---------------- |
| `(LC_ALL=C true; :)`                             | 23 of 400        |
| `x=$(LC_ALL=C grep -c a <<<abc)`                 | 23 of 400        |
| `f() { local LC_ALL=C; }; (f; :)`                | 18 of 400        |
| the same with `declare`, and with `typeset`      | 21 and 26 of 400 |
| `(unset LC_ALL; :)`                              | 28 of 400        |
| `(export LC_ALL=; :)`, and without `export`      | 31 and 33 of 400 |
| `(env LC_ALL=C true; :)`                         | 0 of 400         |
| `(export LC_ALL=C; :)`                           | 0 of 400         |
| `LC_ALL=C true; :`                               | 0 of 400         |
| the first command with `LANG=C.UTF-8` set before | 0 of 400         |
| the first command under `/bin/bash` 3.2          | 0 of 400         |

`LANG` in the place of `LC_ALL` crashed in 18 to 27 of 400 runs. `LC_CTYPE`, `LC_COLLATE` and `LC_MESSAGES` before a
command crashed in none.

Bash is not needed. This C program does the same as the first command:

```c
#include <locale.h>
#include <libintl.h>
#include <sys/wait.h>
#include <unistd.h>

int main(void) {
  int status;
  setlocale(LC_ALL, "");
  if (fork() == 0) {
    setlocale(LC_ALL, "");
    _exit(0);
  }
  wait(&status);
  return WIFSIGNALED(status) ? 1 : 0;
}
```

Save it as `crash.c`, build it with the gettext of Homebrew and run `env -i ./crash` in the loop above. It exits with 1
when its child crashed:

```shell
cc -I/opt/homebrew/include -L/opt/homebrew/lib -lintl crash.c -o crash
```

It crashed in 45 of 400 runs. Without the first `setlocale`, or without `libintl.h` and `-lintl`, it crashed in none.
The author of the report to bug-gettext could not make a C program crash that calls `setlocale` only in forked children,
and this one differs because it calls `setlocale` in the parent too.

## Root cause

Bash sets the locale again when a script changes `LC_ALL` or `LANG`: after a command that had one of them in front of
it, at the end of a function that declared one, after `unset` and with an empty value. When neither of the two has a
value then, bash calls `setlocale(LC_ALL, "")`. In a subshell this runs in a forked child.

`libintl` replaces `setlocale` on macOS. For an empty name it asks macOS for the default locale. When the C library
does not know that locale, such as `en_DE`, `libintl` asks for the preferred languages with
`CFLocaleCopyPreferredLanguages`
([`setlocale.c` line 1543 at the tag `v1.0`](https://cgit.git.savannah.gnu.org/cgit/gettext.git/tree/gettext-runtime/intl/setlocale.c?h=v1.0#n1543)),
and it does so again on every call that sets all parts of the locale at once. Therefore a change of `LC_CTYPE` alone
does no harm. That function belongs to CoreFoundation. The manual page `fork(2)` of macOS calls every framework unsafe
in a forked child before `exec`. The parent makes the same call when it starts, and without that call the child did not
crash.

The crash reports of macOS show this path: `dispose_temporary_env`, `sv_locale`, `reset_locale_vars`,
`libintl_setlocale`, `CFLocaleCopyPreferredLanguages`, `_os_log_preferences_refresh`, with the notes "multi-threaded
process forked" and "crashed on child side of fork pre-exec".

## Workaround

No shell script of this repository puts `LC_ALL` or `LANG` directly before a command, declares one with `local`,
`declare` or `typeset`, removes one with `unset` or gives it an empty value. It writes `env LC_ALL=C sort file`, so
`env` sets the variable and bash has no locale to restore, or it exports the variable near its top.

- `scripts/lint/locale-assignments.sh`: the check that keeps these forms out of every tracked shell script, carrying
  `UPSTREAM: UP-0038`. Its header names what it misses and what it reports although it cannot crash.

## Removal criteria

Homebrew bash uses a gettext release whose `setlocale` no longer calls CoreFoundation in a forked child, or a bash
release that no longer sets the locale there. Then the check, its test and its call in `scripts/lint.sh` can go. The
`env` forms do no harm and can stay.

## How to verify removal

Run the loop of the minimal reproduction on macOS, with the region of System Settings set so that the C library does not
know the locale, for example English with the region Germany. The defect is gone when none of the 400 runs crashes.

## Prior reports

The defect was already reported by others, so nothing was published for this record. The search ran on 2026-12-29, as a
web search and in the archives of the lists bug-bash (October and November 2026), bug-gettext and bug-gnulib (November
and December 2026). The queries were `libintl setlocale CFLocaleCopyPreferredLanguages fork`,
`gettext setlocale macOS CoreFoundation fork crash` and `bash 5.3 segfault subshell LC_ALL=C gettext`.

- [bug-gettext, 2026-11-04](https://lists.gnu.org/archive/html/bug-gettext/2026-11/msg00001.html), also sent to
  bug-gnulib: the same defect with a patch that keeps the first answer of `CFLocaleCopyPreferredLanguages`. No reply was
  in the archives.
- [bug-bash, 2026-11-04](https://lists.gnu.org/archive/html/bug-bash/2026-11/msg00004.html): a patch of the same kind for
  the copy of `libintl` that bash carries. The maintainer of bash
  [answered on 2026-11-12](https://lists.gnu.org/archive/html/bug-bash/2026-11/msg00015.html) that he waits for the
  gettext developers.
- [bug-bash, 2026-10-28](https://lists.gnu.org/archive/html/bug-bash/2026-10/msg00049.html): the same crash in a command
  substitution, with `env LC_ALL=C sort` as a proposed workaround. The maintainer
  [called it a macOS quirk to work around](https://lists.gnu.org/archive/html/bug-bash/2026-10/msg00052.html).
- No issue of Homebrew about it was found.

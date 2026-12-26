#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Shape check for an ADR with a `### Coming from aggregates` subsection (DOC-03, docs/templates/adr.md).
#
# Usage: check-coming-from-aggregates.sh <ADR file> [<base commit>]
#   Always: the subsection opens Context and Problem Statement and is the only one there, `### In this project`
#   follows it, it has two to four paragraphs, it names no decision, upstream, gap or ADR identifier and points to no
#   other section (a phrase such as "named above", "see below", "the Context above" or "the paragraph before"), and no
#   Considered Option is an aggregate design.
#   With a base commit, for an ADR whose subsection is rewritten without changing its decision: the front matter apart
#   from its `date:` line (the day of the last update), the title and the rest of the Context (now under `### In this
#   project`) equal the base, and everything after the Context (from Decision Drivers, or from Considered Options when
#   the ADR has no Decision Drivers) equals the base apart from lines appended at the end, such as a dated update note.
#   The base may be in the old shape or already in the new one, so a later update of the subsection alone also passes.
#
# Prints one PASS or FAIL line per check and a last line `shape: PASS` or `shape: FAIL (<count>)`. Exit status: 0 when
# every check passes, 1 on any FAIL, 2 on a usage error or an ADR file that the base commit does not hold. Run it from
# the repository root with the ADR file as a repository-relative path.
set -uo pipefail

if [[ $# -lt 1 || $# -gt 2 ]]; then
  echo "usage: check-coming-from-aggregates.sh <ADR file> [<base commit>]" >&2
  exit 2
fi
f=$1 base=${2:-} fails=0
if [[ ! -f $f ]]; then
  echo "no file $f" >&2
  exit 2
fi
if [[ -n $base ]] && ! git cat-file -e "$base:$f" 2>/dev/null; then
  echo "the base commit $base holds no file $f" >&2
  exit 2
fi

check() {
  if [ "$2" = "$3" ]; then
    echo "PASS $1"
  else
    echo "FAIL $1: got [$2], want [$3]"
    fails=$((fails + 1))
  fi
}
subsection() { awk '/^### Coming from aggregates$/ { s = 1; next } s && /^#/ { exit } s' "$f"; }
# pointers: decision, upstream, gap and ADR identifiers, names of other sections of the ADR, and words that point up
# or down the document, such as "named above", "see below", "the Context above", "the paragraph before" or "the next
# section". A plain "above", "below", "before", "after" or "next" in a sentence is no pointer.
pointers() {
  subsection | tr '\n' ' ' | grep -oE 'ADR-[0-9]{4}|D-[0-9]+|UP-[0-9]{4}|G-[0-9]{2}-[0-9]+|Decision Drivers|Considered Options|Decision Outcome|More Information|Pros and Cons'
  subsection | tr '\n' ' ' | grep -oiE '\b(see|named|described|mentioned|shown|listed|given|defined|explained|discussed|as|context|section|sections|subsection|table|list|paragraph|paragraphs|heading) (above|below)\b'
  subsection | tr '\n' ' ' | grep -oiE '\b(section|sections|subsection|paragraph|paragraphs|heading) (before|after)\b|\b(previous|preceding|next|following) (paragraph|paragraphs|section|sections|subsection|heading)\b'
}

check opens-context "$(awk '/^## Context and Problem Statement$/ { c = 1; next } c && NF { print; exit }' "$f")" \
  '### Coming from aggregates'
check one-subsection "$(awk '/^## Context and Problem Statement$/ { c = 1; next } /^## / { c = 0 }
  c && /^### Coming from aggregates$/ { n++ } END { print n + 0 }' "$f")" 1
check rest-under-in-this-project "$(awk '/^### Coming from aggregates$/ { s = 1; next } s && /^#/ { print; exit }' "$f")" \
  '### In this project'
check two-to-four-paragraphs "$(subsection | awk 'NF { if (!p) n++; p = 1; next } { p = 0 } END { print (n >= 2 && n <= 4) }')" 1
check reads-on-its-own "$(pointers | wc -l | tr -d ' ')" 0
check no-aggregates-option "$(awk '/^## Considered Options$/ { c = 1; next } /^## / { c = 0 } c' "$f" | grep -ci 'aggregat')" 0

if [[ -n $base ]]; then
  # The base may be in the old shape (the subsection at the end of the Context) or already in the new one (the rest of
  # the Context under `### In this project`), so the heading that ends the subsection is not part of the rest.
  context_rest_then() {
    git show "$base:$f" | awk '/^## Context and Problem Statement$/ { c = 1; next } /^## / { c = 0 }
      /^### Coming from aggregates$/ { s = 1; next } s && /^#/ { s = 0 } /^### In this project$/ { next } c && !s && NF'
  }
  context_rest_now() {
    awk '/^## Context and Problem Statement$/ { c = 1; next } /^## / { c = 0 }
      /^### In this project$/ { i = 1; next } c && i && NF' "$f"
  }
  # The front matter and the title, without the `date:` line of the front matter: the template defines the date as the day
  # of the last update, so an update of the ADR moves it and nothing else in the front matter.
  head_of() {
    awk '/^## Context and Problem Statement$/ { exit } NR == 1 && $0 == "---" { m = 1; print; next }
      m && $0 == "---" { m = 0 } m && /^date:/ { next } 1'
  }
  head_then() { git show "$base:$f" | head_of; }
  head_now() { head_of <"$f"; }
  same_or_changed() { if [ "$1" = "$2" ]; then echo same; else echo changed; fi; }
  # Everything from the first level-2 heading after Context and Problem Statement on; Decision Drivers is optional.
  decision_tail() { awk '/^## Context and Problem Statement$/ { c = 1; next } c && /^## / { d = 1 } d'; }
  tail_then="$(git show "$base:$f" | decision_tail)"
  tail_now="$(decision_tail <"$f")"
  # Unchanged from Decision Drivers on, except for lines appended at the end. The base must be a prefix of the present
  # text that ends at a line boundary, so that text appended to the last line of the base counts as a change.
  NL=$'\n'
  rest=${tail_now#"$tail_then"}
  if [ -n "$tail_then" ] && [ "$rest" != "$tail_now" ] && { [ -z "$rest" ] || [ "${rest#"$NL"}" != "$rest" ]; }; then
    tail_state=same
  else
    tail_state=changed
  fi
  check rest-of-context-unchanged "$(same_or_changed "$(context_rest_then)" "$(context_rest_now)")" same
  check front-matter-and-title-unchanged "$(same_or_changed "$(head_then)" "$(head_now)")" same
  check decision-sections-unchanged "$tail_state" same
fi

if [ "$fails" -eq 0 ]; then
  echo "shape: PASS"
else
  echo "shape: FAIL ($fails)"
  exit 1
fi

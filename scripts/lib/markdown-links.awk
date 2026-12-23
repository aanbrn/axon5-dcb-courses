# SPDX-License-Identifier: MIT
# The Markdown reading that the link-cycles and link-anchors steps share: the path helpers (norm, dirname_of), the
# percent-decoding (unpct), the destination of a link as CommonMark reads it (title_end, dest_of) and the fenced code
# blocks (fence_line, in_fence). Both checks load this file with `awk -f` before their own program, from beside
# scripts/lint/ and never from the linted tree, so a change here changes both checks. POSIX awk under LC_ALL=C. POSIX awk
# joins the -f files in order, so the BEGIN block below runs before the BEGIN of the loading program.
#
# norm(p) resolves the . and .. segments of a path and returns "" when p leaves the root. dest_of(s, inline) reads the
# destination at the start of s: it sets dest_ok, and for an inline link also dest_end, the position in s of the closing
# parenthesis. in_fence(line) returns 1 for every line of a fenced code block, its opening and closing lines included; a
# fence opens with three or more backticks or tildes, indented by up to three spaces, and closes with at least as many of
# the same character. The caller sets fence = "" before the first line of a file.
function norm(p,   n, i, seg, m, out) {
  n = split(p, parts, "/")
  m = 0
  for (i = 1; i <= n; i++) {
    seg = parts[i]
    if (seg == "" || seg == ".") continue
    if (seg == "..") {
      if (m == 0) return ""
      m--
      continue
    }
    m++
    stk[m] = seg
  }
  out = ""
  for (i = 1; i <= m; i++) out = out (i > 1 ? "/" : "") stk[i]
  return out
}
function dirname_of(p,   k) {
  k = length(p)
  while (k > 0 && substr(p, k, 1) != "/") k--
  if (k > 1) return substr(p, 1, k - 1)
  return ""
}
function unpct(t,   out, k, h) {
  out = ""
  while ((k = index(t, "%")) > 0) {
    h = toupper(substr(t, k + 1, 2))
    if (h in hexchar) {
      out = out substr(t, 1, k - 1) hexchar[h]
      t = substr(t, k + 3)
    } else {
      out = out substr(t, 1, k)
      t = substr(t, k + 1)
    }
  }
  return out t
}
function title_end(s, i,   open, closer, c, n) {
  open = substr(s, i, 1)
  closer = (open == "(") ? ")" : open
  n = length(s)
  for (i++; i <= n; i++) {
    c = substr(s, i, 1)
    if (c == "\\") i++
    else if (c == closer) return i
  }
  return 0
}
function dest_of(s, inline,   n, i, c, d, depth) {
  dest_ok = 0
  dest_end = 0
  n = length(s)
  i = 1
  while (substr(s, i, 1) == " " || substr(s, i, 1) == "\t") i++
  d = ""
  if (substr(s, i, 1) == "<") {
    for (i++; i <= n; i++) {
      c = substr(s, i, 1)
      if (c == "\\" && i < n && index(PUNCT, substr(s, i + 1, 1)) > 0) {
        i++
        d = d substr(s, i, 1)
      } else if (c == "<") return ""
      else if (c == ">") break
      else d = d c
    }
    if (i > n) return ""
    i++
  } else {
    depth = 0
    for (; i <= n; i++) {
      c = substr(s, i, 1)
      if (c == "\\" && i < n && index(PUNCT, substr(s, i + 1, 1)) > 0) {
        i++
        d = d substr(s, i, 1)
        continue
      }
      if (c == " " || c == "\t") break
      if (c == "(") depth++
      else if (c == ")") {
        if (depth == 0) break
        depth--
      }
      d = d c
    }
    if (depth != 0) return ""
  }
  if (inline) {
    while (substr(s, i, 1) == " " || substr(s, i, 1) == "\t") i++
    c = substr(s, i, 1)
    if (c == "\"" || c == "'" || c == "(") {
      i = title_end(s, i)
      if (i == 0) return ""
      i++
      while (substr(s, i, 1) == " " || substr(s, i, 1) == "\t") i++
    }
    if (substr(s, i, 1) != ")") return ""
    dest_end = i
  }
  dest_ok = 1
  return d
}
function fence_line(line,   i, n, ch) {
  i = 0
  while (i < 3 && substr(line, i + 1, 1) == " ") i++
  ch = substr(line, i + 1, 1)
  if (ch != "`" && ch != "~") return ""
  n = 0
  while (substr(line, i + n + 1, 1) == ch) n++
  if (n < 3) return ""
  fence_n = n
  fence_rest = substr(line, i + n + 1)
  return ch
}
function in_fence(line,   ch) {
  ch = fence_line(line)
  if (fence != "") {
    if (ch == fence && fence_n >= fence_len && fence_rest ~ /^[ \t]*$/) fence = ""
    return 1
  }
  if (ch != "" && !(ch == "`" && index(fence_rest, "`") > 0)) {
    fence = ch
    fence_len = fence_n
    return 1
  }
  return 0
}
BEGIN {
  PUNCT = "!\"#$%&'()*+,-./:;<=>?@[\\]^_`{|}~"
  for (n = 1; n < 256; n++) hexchar[sprintf("%02X", n)] = sprintf("%c", n)
}

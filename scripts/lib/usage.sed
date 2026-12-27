# SPDX-License-Identifier: MIT
# Prints the header comment of a script as its usage text: from the line after the SPDX line up to `set -euo pipefail`,
# each line without its comment sign. Run it as `sed -n -f <this file> <script>`.
1,2d
/^set -euo/q
s/^# \{0,1\}//
p

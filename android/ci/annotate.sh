#!/usr/bin/env bash
# Publishes the interesting lines of a log as one annotation: annotate.sh <error|notice> <title> <file> <regex>
level=$1 title=$2 file=$3 pattern=$4
[ -f "$file" ] || exit 0
body=$(grep -E -A4 "$pattern" "$file" | head -c 6000 | sed 's/%/%25/g' | awk '{printf "%s%%0A", $0}')
[ -n "$body" ] && echo "::${level} title=${title}::${body}"
exit 0

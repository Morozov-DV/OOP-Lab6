#!/usr/bin/env bash
set -euo pipefail

for FILE in logs/gc-*.log; do
  [[ -e "$FILE" ]] || continue

  echo "=== $FILE ==="
  echo "Young GC pauses: $(grep -c 'Pause Young' "$FILE" || true)"
  echo "Full GC pauses:  $(grep -c 'Pause Full' "$FILE" || true)"

  awk '
    /Pause/ {
      for (i = 1; i <= NF; i++) {
        if ($i ~ /ms$/) {
          value = $i
          sub(/ms$/, "", value)
          total += value
          count++
          if (value > max) max = value
        }
      }
    }
    END {
      if (count > 0) {
        printf "Pause count: %d\n", count
        printf "Average pause: %.3f ms\n", total / count
        printf "Maximum pause: %.3f ms\n", max
        printf "Total pause time: %.3f ms\n", total
      } else {
        print "Pause data not found"
      }
    }
  ' "$FILE"

  echo
done

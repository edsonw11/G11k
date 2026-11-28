#!/usr/bin/env bash
# Runs the rule tests on a plain JVM (no Android, no emulator, no downloads).
# Compiles every class of the pure packages plus tests/*.java and runs every tests/*Test.java.
# Fails when a pure package imports android (keep the logic testable).
set -euo pipefail
cd "$(dirname "$0")/.."
src=android/app/src/main/java/com/g11k/corrida
pure=(track car input player race game look progress edu)
out=build/test-classes
rm -rf "$out" && mkdir -p "$out"
files=()
for p in "${pure[@]}"; do
  while IFS= read -r f; do
    if grep -q "^import android\.\|^import com\.g11k\.corrida\.R;\|^import com\.g11k\.corrida\.render\.\|^import com\.g11k\.corrida\.android\." "$f"; then
      echo "ERROR: $f is in a pure package but imports Android or the render layer" >&2
      exit 1
    fi
    files+=("$f")
  done < <(find "$src/$p" -name '*.java' | sort)
done
javac -Xlint:all -Werror -d "$out" "${files[@]}" tests/*.java
status=0
for t in tests/*Test.java; do
  pkg=$(sed -n 's/^package \(.*\);/\1/p' "$t" | head -1)
  java -cp "$out" "$pkg.$(basename "$t" .java)" || status=1
done
[ $status -eq 0 ] && echo "ALL TESTS PASSED" || echo "SOME TESTS FAILED"
exit $status

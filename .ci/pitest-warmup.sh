#!/bin/bash
# Pre-downloads plugins and dependencies needed by a pitest profile so the real
# mutation run does not hit Maven Central (avoids random HTTP 429).
# Usage: ./.ci/pitest-warmup.sh pitest-design

set -e

PROFILE="${1:?Maven profile required, e.g. pitest-design}"
MAX_ATTEMPTS=5
DELAY=10

for attempt in $(seq 1 "$MAX_ATTEMPTS"); do
  echo "Maven warm-up attempt ${attempt}/${MAX_ATTEMPTS} for ${PROFILE}"
  if ./mvnw -e --no-transfer-progress -P"${PROFILE}" \
      test-compile \
      org.pitest:pitest-maven:help; then
    echo "Warm-up succeeded."
    exit 0
  fi
  if [ "$attempt" -lt "$MAX_ATTEMPTS" ]; then
    echo "Warm-up failed, retrying in ${DELAY}s..."
    sleep "$DELAY"
    DELAY=$((DELAY * 2))
  fi
done

echo "Warm-up failed after ${MAX_ATTEMPTS} attempts."
exit 1

#!/bin/bash

set -e

# Resolve Grape dependencies before running CodeNarc in CI.
max_attempts=5
for ((attempt = 1; attempt <= max_attempts; attempt++)); do
  if groovy ./.ci/codenarc.groovy --versions; then
    exit 0
  fi
  if ((attempt < max_attempts)); then
    echo "CodeNarc Grape warm-up failed (attempt $attempt of $max_attempts)." >&2
    echo "Retrying in 15 seconds..." >&2
    sleep 15s
  fi
done

echo "CodeNarc Grape warm-up failed after $max_attempts attempts." >&2
exit 1

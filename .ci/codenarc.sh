#!/bin/bash

set -e

# Resolve Grape dependencies before running the analysis.
max_attempts=5
for ((attempt = 1; attempt <= max_attempts; attempt++)); do
  if groovy ./.ci/codenarc.groovy --dry-run; then
    break
  fi
  if ((attempt == max_attempts)); then
    echo "CodeNarc Grape warm-up failed after $max_attempts attempts." >&2
    exit 1
  fi
  echo "CodeNarc Grape warm-up failed (attempt $attempt of $max_attempts). Retrying in 15 seconds..." >&2
  sleep 15s
done

CODENARC_REPORT=$(groovy ./.ci/codenarc.groovy ./.ci/ *.groovy)
CLEAN_CODENARC_REPORT="(p1=0; p2=0; p3=0)"
echo "$CODENARC_REPORT"
if [[ "$CODENARC_REPORT" != *"$CLEAN_CODENARC_REPORT"* ]]; then
  exit 1
fi

#!/bin/bash

# Source this script so SDKMAN can update PATH for subsequent commands.
for attempt in 1 2 3 4 5; do
  if (set -o pipefail; curl --fail-with-body -s "https://get.sdkman.io?ci=true" | bash); then
    break
  fi
  if [[ "$attempt" == 5 ]]; then
    return 1
  fi
  sleep 15s
done

# shellcheck source=/dev/null
source "$HOME/.sdkman/bin/sdkman-init.sh" || return 1
for attempt in 1 2 3 4 5; do
  if sdk install groovy; then
    groovy --version
    return $?
  fi
  echo "Groovy installation attempt $attempt failed"
  if [[ "$attempt" == 5 ]]; then
    return 1
  fi
  sleep 15s
done

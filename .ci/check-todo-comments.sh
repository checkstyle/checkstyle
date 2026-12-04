#!/bin/bash

set -e

if [[ -z $1 ]]; then
  echo "path to the TODO checker binary is not set"
  echo "Usage: $BASH_SOURCE <path to the TODO checker binary>"
  exit 1
fi

TODOCHECK_PATH="$1"

if [[ ! -f "$TODOCHECK_PATH" ]]; then
  echo "Error: TODO checker binary path does not exist"
  echo "Usage: $BASH_SOURCE <path to the TODO checker binary>"
  exit 1
fi

# Script expects to be launched from root folder of repository,
# the configuration file is located in the root folder.
"$TODOCHECK_PATH"

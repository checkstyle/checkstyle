#!/bin/bash
# This script contains common bash CI functions
set -e

removeFolderWithProtectedFiles() {
  find "$1" -delete
}

function checkForVariable() {
  VAR_NAME=$1
  if [ ! -v "$VAR_NAME" ]; then
    echo "Error: Define $1 environment variable"
    exit 1
  fi

  VAR_VALUE="${!VAR_NAME}"
  if [ -z "$VAR_VALUE" ]; then
    echo "Error: Set not empty value to $1 environment variable"
    exit 1
  fi
}

function getMavenProperty {
  property="\${$1}"
  ./mvnw -e --no-transfer-progress -q -Dexec.executable='echo' \
                      -Dexec.args="${property}" \
                      --non-recursive org.codehaus.mojo:exec-maven-plugin:1.3.1:exec
}

function getPomVersion {
  getMavenProperty project.version
}

function getPomVersionWithoutSnapshot {
  getPomVersion | sed "s/-SNAPSHOT//"
}

function runDiffGroovyWithRetry {
  # Runs diff.groovy with retries on Groovy Grape artifact download failures.
  # A lightweight probe (--printArgs) forces Grape to initialize and download
  # the required artifacts; it is retried up to 5 times before the real run.
  # All arguments are passed to diff.groovy as is, and the real run is done once.
  local max_attempts=5
  local attempt=1
  while [ "$attempt" -le "$max_attempts" ]; do
    if groovy ./diff.groovy --printArgs "$@"; then
      echo "Groovy Grape artifacts are ready (attempt $attempt of $max_attempts)."
      groovy ./diff.groovy "$@"
      return
    fi
    echo "Groovy Grape initialization failed (attempt $attempt of $max_attempts)."
    if [ "$attempt" -lt "$max_attempts" ]; then
      echo "Retrying in 15 seconds..."
      sleep 15s
    fi
    attempt=$((attempt + 1))
  done
  echo "Error: Groovy Grape failed to download artifacts after $max_attempts attempts."
  exit 1
}

function checkout_from {
  CLONE_URL=$1
  TARGET_SHA=$2
  PROJECT=$(echo "$CLONE_URL" | sed -nE 's/.*\/(.*).git/\1/p')
  mkdir -p .ci-temp
  cd .ci-temp
  if [ -d "$PROJECT" ]; then
    if [ -n "$TARGET_SHA" ]; then
      cd "$PROJECT"
      git checkout "$TARGET_SHA"
      cd ../
    else
      echo "Target project $PROJECT is already cloned, latest changes will be fetched and reset"
      cd "$PROJECT"
      git fetch
      git reset --hard HEAD
      git clean -f -d
      cd ../
    fi
  elif [ -n "$TARGET_SHA" ]; then
    git clone "$CLONE_URL"
    cd "$PROJECT"
    git checkout "$TARGET_SHA"
    cd ../
  else
    for i in 1 2 3 4 5; do
      if git clone --depth 1 "$CLONE_URL"; then
        break
      fi
      sleep 15s
    done
  fi
  cd ../
}

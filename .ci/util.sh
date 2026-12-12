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

function warmupDiffGroovy {
  # Runs diff.groovy in --printArgs mode only, with retries. The probe prints
  # the arguments and exits without running the tool, but Groovy Grape still
  # has to download the artifacts diff.groovy needs at startup, so retrying
  # the probe covers transient download failures. Returns 0 when the probe
  # succeeds. When all attempts fail it returns 1, and set -e in the calling
  # script fails the shell execution before the real run starts.
  local max_attempts=5
  local attempt=1
  while [ "$attempt" -le "$max_attempts" ]; do
    if groovy ./diff.groovy --printArgs; then
      echo "Groovy Grape artifacts are ready (attempt $attempt of $max_attempts)."
      return 0
    fi
    echo "Groovy Grape initialization failed (attempt $attempt of $max_attempts)."
    if [ "$attempt" -lt "$max_attempts" ]; then
      echo "Retrying in 15 seconds..."
      sleep 15s
    fi
    attempt=$((attempt + 1))
  done
  echo "Error: Groovy Grape failed to download artifacts after $max_attempts attempts."
  return 1
}

function warmupGradle {
  # Downloads the Gradle distribution, buildscript plugins and dependency
  # metadata before the real Gradle execution, so a transient network
  # failure while downloading artifacts does not fail the job. This is the
  # Gradle counterpart of the Maven go-offline warm-up in maven-warmup.sh.
  # Extra arguments are passed to Gradle, so callers can supply the same
  # init script and properties that the real execution uses. Returns 0 when
  # the warm-up succeeds. When all attempts fail it returns 1, and set -e in
  # the calling script fails the shell execution before the real run starts.
  local max_attempts=5
  local attempt=1
  while [ "$attempt" -le "$max_attempts" ]; do
    if ./gradlew --version \
        && ./gradlew -q buildEnvironment dependencies "$@"; then
      echo "Gradle artifacts are ready (attempt $attempt of $max_attempts)."
      return 0
    fi
    echo "Gradle warm-up failed (attempt $attempt of $max_attempts)."
    if [ "$attempt" -lt "$max_attempts" ]; then
      echo "Retrying in 15 seconds..."
      sleep 15s
    fi
    attempt=$((attempt + 1))
  done
  echo "Error: Gradle failed to download artifacts after $max_attempts attempts."
  return 1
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

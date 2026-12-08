#!/usr/bin/env bash

set -e

source ./.ci/util.sh

if [[ -z $1 ]]; then
  echo "version is not set"
  echo "Usage: $BASH_SOURCE <version>"
  exit 1
fi

TARGET_VERSION=$1
echo TARGET_VERSION="$TARGET_VERSION"

git checkout "checkstyle-$TARGET_VERSION"

# Restore pom.xml on any exit so a failure after versions:set-property
# does not leave the release-tag checkout with a tracked modification.
trap 'git checkout -- pom.xml' EXIT

echo "Generating web site"
RELEASE_DATE=$(git log -1 --format=%cI "checkstyle-$TARGET_VERSION")
echo RELEASE_DATE="$RELEASE_DATE"
./mvnw -e --no-transfer-progress versions:set-property \
  -Dproperty=project.build.outputTimestamp -DnewVersion="$RELEASE_DATE" \
  -DgenerateBackupPoms=false
./mvnw -e --no-transfer-progress site -Pno-validations \
  -Dmaven.javadoc.skip=false -Djdepend.skip=false

git checkout -- pom.xml
trap - EXIT
git checkout origin/master

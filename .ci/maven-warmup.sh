#!/bin/bash
# Warms up the Maven cache (wrapper, plugins and dependencies) before the real
# Maven execution, so a transient network failure (for example HTTP 429 from
# Maven Central or a failed wrapper download on a cache miss) does not fail
# the job.
#
# Usage: ./.ci/maven-warmup.sh [profile]
#
# When a profile is given, the warm-up also resolves the plugins needed by
# that profile (for example pitest-maven for the pitest profiles), since
# `dependency:go-offline` does not reliably fetch plugin dependencies on its
# own.

set -e

MAX_ATTEMPTS=5
DELAY=10
PROFILE="${1:-}"

# Google mirror of Maven Central, used as a fallback when the wrapper
# distribution cannot be downloaded from the default repository. The variable
# is exported so subsequent steps reuse the same unpacked distribution.
MAVEN_CENTRAL_MIRROR='https://maven-central.storage-download.googleapis.com/maven2/'
export MVNW_REPOURL="${MAVEN_CENTRAL_MIRROR}"

for attempt in $(seq 1 "$MAX_ATTEMPTS"); do
  echo "Maven warm-up attempt ${attempt}/${MAX_ATTEMPTS}"
  # The first invocation also downloads the wrapper distribution (from the
  # mirror above), so transient wrapper-download failures are retried here as
  # well. org.eclipse.m2e:lifecycle-mapping only holds Eclipse m2e settings,
  # it is not published to Maven Central and go-offline fails trying to
  # resolve it.
  if ./mvnw -e --no-transfer-progress \
      dependency:go-offline \
      --define excludeGroupIds=org.eclipse.m2e \
      -Dexec.executable='echo' \
      -Dexec.args='${project.version}' \
      --non-recursive \
      ${PROFILE:+-P"${PROFILE}"} \
      org.codehaus.mojo:exec-maven-plugin:1.3.1:exec; then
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

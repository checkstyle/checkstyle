#!/bin/bash
# Downloads the Maven wrapper, plugins and dependencies before the real Maven
# execution, so a transient network failure (for example HTTP 429 from Maven
# Central or a failed wrapper download on a cache miss) does not fail the job.
# Usage: ./.ci/maven-warmup.sh

set -e

MAX_ATTEMPTS=5
DELAY=10

for attempt in $(seq 1 "$MAX_ATTEMPTS"); do
  echo "Maven warm-up attempt ${attempt}/${MAX_ATTEMPTS}"
  # org.eclipse.m2e:lifecycle-mapping only holds Eclipse m2e settings, it is
  # not published to Maven Central and go-offline fails trying to resolve it.
  if ./mvnw -e --no-transfer-progress \
      dependency:go-offline \
      --define excludeGroupIds=org.eclipse.m2e \
      -Dexec.executable='echo' \
      -Dexec.args="\${project.version}" \
      --non-recursive \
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

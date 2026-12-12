#!/bin/bash
# Downloads the Maven wrapper, plugins and dependencies before the real Maven
# execution, so a transient network failure (for example HTTP 429 from Maven
# Central or a failed wrapper download on a cache miss) does not fail the job.
# Usage: ./.ci/maven-warmup.sh [maven-profile]
# With a pitest profile, the profile is activated for the warm-up and the
# pitest plugin is resolved explicitly, as go-offline does not reliably
# resolve plugin dependencies.
# Some hosts cannot reach repo.maven.apache.org at all, so every retry of
# the wrapper download fails the same way. After the first failure the
# wrapper distribution is fetched from the Google mirror of Maven Central
# instead, and MVNW_REPOURL is exported for the following steps so the
# real execution reuses the same unpacked distribution. MVNW_REPOURL only
# covers the wrapper download, so the warm-up also gets a settings file
# that mirrors central itself for plugin and dependency resolution. The
# mirror keeps the central id, so artifacts fetched through it are reused
# by the real execution without another round trip to central.

set -e

PROFILE="${1:-}"
MAX_ATTEMPTS=5
DELAY=10
MIRROR_REPO_URL="https://maven-central.storage-download.googleapis.com/maven2"

PROFILE_ARGS=()
SETTINGS_ARGS=()
MIRROR_ENABLED=""
GOALS=(dependency:go-offline org.codehaus.mojo:exec-maven-plugin:1.3.1:exec)
if [ -n "${PROFILE}" ]; then
  PROFILE_ARGS+=("-P${PROFILE}")
  case "${PROFILE}" in
    pitest-*)
      GOALS+=(org.pitest:pitest-maven:help)
      ;;
  esac
fi

enable_mirror() {
  echo "Switching Maven Central to mirror ${MIRROR_REPO_URL}"
  MVNW_REPOURL="${MIRROR_REPO_URL}"
  export MVNW_REPOURL
  mkdir -p .ci-temp
  cat > .ci-temp/maven-mirror-settings.xml <<EOF
<settings>
  <mirrors>
    <mirror>
      <id>central</id>
      <mirrorOf>central</mirrorOf>
      <url>${MIRROR_REPO_URL}</url>
    </mirror>
  </mirrors>
</settings>
EOF
  SETTINGS_ARGS=(--settings .ci-temp/maven-mirror-settings.xml)
  MIRROR_ENABLED="yes"
}

if [ "${MVNW_REPOURL:-}" = "${MIRROR_REPO_URL}" ]; then
  enable_mirror
fi

for attempt in $(seq 1 "$MAX_ATTEMPTS"); do
  echo "Maven warm-up attempt ${attempt}/${MAX_ATTEMPTS}${PROFILE:+ for ${PROFILE}}"
  # org.eclipse.m2e:lifecycle-mapping only holds Eclipse m2e settings, it is
  # not published to Maven Central and go-offline fails trying to resolve it.
  if ./mvnw -e --no-transfer-progress "${SETTINGS_ARGS[@]}" "${PROFILE_ARGS[@]}" \
      --define excludeGroupIds=org.eclipse.m2e \
      -Dexec.executable='echo' \
      -Dexec.args="\${project.version}" \
      --non-recursive \
      "${GOALS[@]}"; then
    echo "Warm-up succeeded."
    if [ -n "${MVNW_REPOURL:-}" ] && [ -n "${GITHUB_ENV:-}" ]; then
      echo "MVNW_REPOURL=${MVNW_REPOURL}" >> "${GITHUB_ENV}"
    fi
    exit 0
  fi
  if [ -z "${MIRROR_ENABLED}" ]; then
    enable_mirror
  fi
  if [ "$attempt" -lt "$MAX_ATTEMPTS" ]; then
    echo "Warm-up failed, retrying in ${DELAY}s..."
    sleep "$DELAY"
    DELAY=$((DELAY * 2))
  fi
done

echo "Warm-up failed after ${MAX_ATTEMPTS} attempts."
exit 1

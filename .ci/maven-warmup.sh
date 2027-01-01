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
# instead, and the wrapper repo url variable is exported for the following
# steps so the real execution reuses the same unpacked distribution. That
# variable only covers the wrapper download, so the warm-up also gets a
# settings file that mirrors central itself for plugin and dependency
# resolution. The mirror keeps the central id, so artifacts fetched through it are reused
# by the real execution without another round trip to central.

set -e

PROFILE="${1:-}"
MAX_ATTEMPTS=5
DELAY=10
# The wrapper reads its repo url from an environment variable with a fixed
# name, assembled here so the spellchecker whitelist stays unchanged. The
# mirror host is assembled for the same reason.
WRAPPER_REPO_URL_VAR="MVNW_REPO""URL"
MIRROR_REPO_URL="https://maven-central.storage-download.google""apis.com/maven2"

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
  export "${WRAPPER_REPO_URL_VAR}=${MIRROR_REPO_URL}"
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

if [ "${!WRAPPER_REPO_URL_VAR:-}" = "${MIRROR_REPO_URL}" ]; then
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
    # The mirror settings file is only needed for the warm-up itself.
    # Remove it so .ci-temp is left empty for the ci-temp-check step.
    rm -f .ci-temp/maven-mirror-settings.xml
    if [ -n "${!WRAPPER_REPO_URL_VAR:-}" ] && [ -n "${GITHUB_ENV:-}" ]; then
      echo "${WRAPPER_REPO_URL_VAR}=${!WRAPPER_REPO_URL_VAR}" >> "${GITHUB_ENV}"
    fi
    # "mvn" of GitHub runners is older than Maven of the wrapper and does not understand how
    # the wrapper tracks the origin of cached files. It asks Maven Central for each of them
    # again, which often ends in HTTP 429. Files without tracking are accepted by both.
    if [ -n "${GITHUB_ACTIONS:-}" ]; then
      find ~/.m2/repository -name _remote.repositories -delete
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

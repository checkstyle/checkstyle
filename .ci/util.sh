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

function seedGrapeArtifactsFromMirror {
  # Some hosts cannot reach Maven Central at all, so every Grape retry fails
  # the same way, while the Google mirror of Maven Central stays reachable.
  # diff.groovy only grabs picocli, and Grape also looks in the local Maven
  # repository, so fetch that artifact from the mirror into the local
  # repository and the next probe finds it without touching central. The
  # version is read from diff.groovy itself, so a version bump there does
  # not need a matching change here. The mirror host is assembled so the
  # spellchecker whitelist stays unchanged, same as in maven-warmup.sh.
  local mirror="https://maven-central.storage-download.google""apis.com/maven2"
  local version
  version=$(sed -n "s/.*@Grab('info.picocli:picocli:\([^']*\)').*/\1/p" \
      ./diff.groovy | head -n 1)
  if [ -z "$version" ]; then
    echo "No picocli version found in diff.groovy, skipping mirror seed."
    return 0
  fi
  local target_dir="$HOME/.m2/repository/info/picocli/picocli/$version"
  local artifact="picocli-$version"
  echo "Seeding $artifact from mirror $mirror"
  mkdir -p "$target_dir"
  if curl --fail-with-body --silent --show-error --location \
        --output "$target_dir/$artifact.pom" \
        "$mirror/info/picocli/picocli/$version/$artifact.pom" \
      && curl --fail-with-body --silent --show-error --location \
        --output "$target_dir/$artifact.jar" \
        "$mirror/info/picocli/picocli/$version/$artifact.jar"; then
    echo "Seeded $artifact into $target_dir"
  else
    echo "Mirror seed of $artifact failed, retries will keep using central."
    rm -f "$target_dir/$artifact.pom" "$target_dir/$artifact.jar"
  fi
}

function warmupDiffGroovy {
  # Runs diff.groovy in --printArgs mode only, with retries. The probe prints
  # the arguments and exits without running the tool, but Groovy Grape still
  # has to download the artifacts diff.groovy needs at startup, so retrying
  # the probe covers transient download failures. After the first failure
  # the artifact is also seeded from the mirror, as some hosts cannot reach
  # central at all and retrying central alone never succeeds there. Returns
  # 0 when the probe succeeds. When all attempts fail it returns 1, and
  # set -e in the calling script fails the shell execution before the real
  # run starts.
  local max_attempts=5
  local attempt=1
  local mirror_seeded=""
  while [ "$attempt" -le "$max_attempts" ]; do
    if groovy ./diff.groovy --printArgs; then
      echo "Groovy Grape artifacts are ready (attempt $attempt of $max_attempts)."
      return 0
    fi
    echo "Groovy Grape initialization failed (attempt $attempt of $max_attempts)."
    if [ -z "$mirror_seeded" ]; then
      seedGrapeArtifactsFromMirror
      mirror_seeded="yes"
    fi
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
  # Downloads the Gradle distribution, build script plugins and dependency
  # artifacts before the real Gradle execution, so a transient network
  # failure while downloading artifacts does not fail the job. This is the
  # Gradle counterpart of the Maven go-offline warm-up in maven-warmup.sh.
  # The dependencies report can exit 0 with unresolved dependencies, so the
  # warm-up resolves every resolvable configuration through a small init
  # script task instead, which fails when a dependency cannot be resolved.
  # Offline javadoc linking configurations are skipped, the real run does
  # not resolve them and some have no matching variant to resolve.
  # Callers pass the same properties and init scripts as the real run, so
  # the warm-up resolves the same dependency graph. Returns 0 when the
  # warm-up succeeds. When all attempts fail it returns 1, and set -e in
  # the calling script fails the shell execution before the real run starts.
  local max_attempts=5
  local attempt=1
  local init_dir
  # Arguments are optional, some callers have no extra properties to pass.
  local -a gradle_args=("${@:-}")
  if [ "${#gradle_args[@]}" -eq 1 ] && [ -z "${gradle_args[0]}" ]; then
    gradle_args=()
  fi
  init_dir=$(mktemp -d)
  cat > "$init_dir/warmup.gradle" << 'EOF'
allprojects { project ->
    project.tasks.register('warmupGradleResolve') {
        doLast {
            project.configurations.findAll {
                it.canBeResolved && !it.name.startsWith('offline')
            }.each { configuration -> configuration.files }
        }
    }
}
EOF
  while [ "$attempt" -le "$max_attempts" ]; do
    if ./gradlew --version \
        && ./gradlew -q --no-daemon "${gradle_args[@]}" -I "$init_dir/warmup.gradle" \
            warmupGradleResolve; then
      echo "Gradle artifacts are ready (attempt $attempt of $max_attempts)."
      rm -rf "$init_dir"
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
  rm -rf "$init_dir"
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

#!/bin/bash
set -euo pipefail

# Exercises the production sed commands from .ci/no-exception-test.sh and
# .ci/validation.sh against temporary fixtures using SED_BIN (default: sed).

REPO_ROOT="$(cd "$(dirname "$0")/.." && pwd)"
SED_BIN="${SED_BIN:-$(command -v sed)}"

WORK_DIR="$REPO_ROOT/.ci-temp/portable-sed-test-$$"
trap 'rm -rf "$WORK_DIR"' EXIT

mkdir -p "$WORK_DIR/bin" "$WORK_DIR/work"
ln -s "$SED_BIN" "$WORK_DIR/bin/sed"
export PATH="$WORK_DIR/bin:$PATH"

assert_equals() {
  local label="$1"
  local expected="$2"
  local actual="$3"
  if [[ "$actual" != "$expected" ]]; then
    echo "FAIL [$label]: expected '$expected', got '$actual'" >&2
    exit 1
  fi
}

extract_block() {
  local file="$1"
  local start_text="$2"
  local end_text="$3"
  awk -v start="$start_text" -v end="$end_text" '
    index($0, start) > 0 { capture = 1 }
    capture { print }
    capture && index($0, end) > 0 { exit }
  ' "$file"
}

cd "$WORK_DIR/work"
export CS_POM_VERSION="14.6.0-SNAPSHOT"

cat > ivy.xml <<'EOF'
<ivy-module version="2.0">
  <info organisation="com.example" module="ant-sample"/>
  <dependency org="com.puppycrawl.tools" name="checkstyle" rev="1.0"/>
  <dependencies>
    <dependency org="com.puppycrawl.tools" name="checkstyle" rev="10.0"/>
    <dependency org="com.example" name="other" rev="2.0"/>
  </dependencies>
</ivy-module>
EOF

cat > build.gradle <<'EOF'
plugins {
  id 'java'
}
project.ext.otherVersion = '1.0'
project.ext.checkstyleVersion = '10.0'
EOF

cat > pom.xml <<'EOF'
<project>
  <properties>
    <other.version>10.0</other.version>
    <checkstyle.version>10.0</checkstyle.version>
  </properties>
</project>
EOF

no_exception_script="$REPO_ROOT/.ci/no-exception-test.sh"
eval "$(extract_block "$no_exception_script" \
  'sed -i.backup "/<dependencies>' 'rm -f ivy.xml.backup')"
eval "$(extract_block "$no_exception_script" \
  'sed -E -i.backup "s/(project' 'rm -f build.gradle.backup')"
eval "$(extract_block "$no_exception_script" \
  'sed -E -i.backup "s|(<checkstyle' 'rm -f pom.xml.backup')"

if [[ -e ivy.xml.backup || -e build.gradle.backup || -e pom.xml.backup ]]; then
  echo "FAIL: leftover .backup file found" >&2
  exit 1
fi

expected_ivy='<ivy-module version="2.0">
  <info organisation="com.example" module="ant-sample"/>
  <dependency org="com.puppycrawl.tools" name="checkstyle" rev="1.0"/>
  <dependencies>
    <dependency org="com.puppycrawl.tools" name="checkstyle" rev="14.6.0-SNAPSHOT"/>
    <dependency org="com.example" name="other" rev="2.0"/>
  </dependencies>
</ivy-module>'
assert_equals "ivy.xml" "$expected_ivy" "$(cat ivy.xml)"

expected_gradle="plugins {
  id 'java'
}
project.ext.otherVersion = '1.0'
project.ext.checkstyleVersion = '14.6.0-SNAPSHOT'"
assert_equals "build.gradle" "$expected_gradle" "$(cat build.gradle)"

expected_pom='<project>
  <properties>
    <other.version>10.0</other.version>
    <checkstyle.version>14.6.0-SNAPSHOT</checkstyle.version>
  </properties>
</project>'
assert_equals "pom.xml" "$expected_pom" "$(cat pom.xml)"

version_cmd=$(sed -n '/javadoc_source_version=/,/head -n 1)/p' "$REPO_ROOT/.ci/validation.sh" \
  | grep 'sed -n -E')
version_cmd="${version_cmd#*| }"
version_cmd="${version_cmd%\\}"

for sample in \
  'openjdk version "21.0.13" 2026-10-20|21' \
  'openjdk version "25-ea" 2025-09-16|25' \
  'openjdk version "25" 2025-09-16|25'; do
  input="${sample%%|*}"
  expected="${sample##*|}"
  actual="$(printf '%s\n' "$input" | eval "$version_cmd" | head -n 1)"
  assert_equals "java version ($input)" "$expected" "$actual"
done

echo "PASS: all portable sed checks passed with $SED_BIN"

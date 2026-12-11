#!/bin/bash
set -e

source ./.ci/util.sh

# Validates the URL, checks if it is a raw link, and exits if it is not. We
# expect users to provide a raw gist or GitHub link.
validate_url () {
  URL=$1

  VALID_URL_REGEX='^(https?|ftp|file)://[-A-Za-z0-9\+&@#/%?=~_|!:,.;]*[-A-Za-z0-9\+&@#/%=~_|]'
  VALID_URL_REGEX+='\.[-A-Za-z0-9\+&@#/%?=~_|!:,.;]*[-A-Za-z0-9\+&@#/%=~_|]$'

  if [[ -z "$URL" ]]; then
    # It is ok for a URL to be empty, we use this later in the workflow
    # to determine what "mode" we should generate report with.
    echo "URL is empty."
  elif [[ "$URL" == *: ]]; then
    echo "Parameter '${URL}' is incorrectly formatted, please use the following format:"
    echo "'Parameter name: https://gist.githubusercontent.com/username/gist_id/raw/file'"
    echo "Parameter name and URL must be separated by a colon and single space only."
    exit 1
  elif [[ "$URL" != *"raw"* ]]; then
    echo "URL '${URL}' must be a direct raw link to a gist or GitHub file."
    exit 1
  elif ! [[ "$URL" =~ $VALID_URL_REGEX ]]; then
    echo "URL '${URL}' does not match regexp '${VALID_URL_REGEX}'."
    exit 1
  else
    echo "URL '${URL}' is valid."
  fi
}

# Modifies the given config file to prevent parser failures
setup_config_properties () {
  CONFIG_FILE=$1

  # Add config-level property (Checker)
  CHECKER_MATCH='<module name="Checker">'
  CHECKER_PROP='<property name="haltOnException" value="false"\/>'
  sed -i "s/$CHECKER_MATCH/$CHECKER_MATCH\n  $CHECKER_PROP/g" \
    "$CONFIG_FILE"

  # Add TreeWalker-level properties
  TW_MATCH='<module name="TreeWalker">'
  TW_PROP1='<property name="skipFileOnJavaParseException" value="true"\/>'
  TW_PROP2='<property name="javaParseExceptionSeverity" value="ignore"\/>'
  sed -i "s/$TW_MATCH/$TW_MATCH\n    $TW_PROP1\n    $TW_PROP2/g" \
    "$CONFIG_FILE"
}

case $1 in

# Downloads all files necessary to generate regression report to the parent directory.
download-files)
  checkForVariable "GITHUB_TOKEN"
  mkdir -p .ci-temp
  echo "Downloading files..."

  # Check for projects link from PR, if not found use default from contribution repo
  LINK="${DIFF_PROJECTS_LINK:-$DEFAULT_PROJECTS_LINK}"

  # Determine the extension of the projects file
  PROJECTS_FILENAME=$(basename "$LINK")
  EXTENSION="${PROJECTS_FILENAME##*.}"

  echo "Downloading project list ${LINK}"
  curl --fail-with-body -X GET "${LINK}" \
    -H "Accept: application/vnd.github+json" \
    -H "Authorization: token $GITHUB_TOKEN" \
    -o ".ci-temp/projects.${EXTENSION}"

  if [ -n "$NEW_MODULE_CONFIG_LINK" ]; then
    echo "Downloading new module config ${NEW_MODULE_CONFIG_LINK}"
    curl --fail-with-body -X GET "${NEW_MODULE_CONFIG_LINK}" \
      -H "Accept: application/vnd.github+json" \
      -H "Authorization: token $GITHUB_TOKEN" \
      -o .ci-temp/new_module_config.xml
  fi

  if [ -n "$DIFF_CONFIG_LINK" ]; then
    echo "Downloading diff config ${DIFF_CONFIG_LINK}"
    curl --fail-with-body -X GET "${DIFF_CONFIG_LINK}" \
      -H "Accept: application/vnd.github+json" \
      -H "Authorization: token $GITHUB_TOKEN" \
      -o .ci-temp/diff_config.xml
  fi

  if [ -n "$PATCH_CONFIG_LINK" ]; then
    echo "Downloading patch config ${PATCH_CONFIG_LINK}"
    curl --fail-with-body -X GET "${PATCH_CONFIG_LINK}" \
      -H "Accept: application/vnd.github+json" \
      -H "Authorization: token $GITHUB_TOKEN" \
      -o .ci-temp/patch_config.xml
  fi
  ;;

# Parses the text of the PR description, validates the URLs, and
# sets the environment variables.
# Expects PR description to be in a file called 'text'.
parse-pr-description-text)

  # parse parameters from PR description text
  PROJECTS_FILE_PARAMETER=$(grep "^Diff Regression projects:" .ci-temp/text || true)
  CONFIG_PARAMETER=$(grep "^Diff Regression config:" .ci-temp/text || true)
  NEW_MODULE_CONFIG_PARAMETER=$(grep "^New module config:" .ci-temp/text || true)
  PATCH_CONFIG_PARAMETER=$(grep "^Diff Regression patch config:" .ci-temp/text || true)
  REPORT_LABEL_PARAMETER=$(grep "^Report label:" .ci-temp/text || true)

  echo "Parameters parsed from PR description:"
  echo "PROJECTS_FILE_PARAMETER: '$PROJECTS_FILE_PARAMETER'"
  echo "CONFIG_PARAMETER: '$CONFIG_PARAMETER'"
  echo "NEW_MODULE_CONFIG_PARAMETER: '$NEW_MODULE_CONFIG_PARAMETER'"
  echo "PATCH_CONFIG_PARAMETER: '$PATCH_CONFIG_PARAMETER'"
  echo "REPORT_LABEL_PARAMETER: '$REPORT_LABEL_PARAMETER'"

  # extract URLs from text
  PROJECTS_LINK=$(echo "$PROJECTS_FILE_PARAMETER" | sed -E 's/Diff Regression projects: //')
  CONFIG_LINK=$(echo "$CONFIG_PARAMETER" | sed -E 's/Diff Regression config: //')
  NEW_MODULE_CONFIG_LINK=$(echo "$NEW_MODULE_CONFIG_PARAMETER" | sed -E 's/New module config: //')
  PATCH_CONFIG_LINK=$(echo "$PATCH_CONFIG_PARAMETER" | sed -E 's/Diff Regression patch config: //')
  REPORT_LABEL=$(echo "$REPORT_LABEL_PARAMETER" | sed -E 's/Report label: //')
  # trim
  PROJECTS_LINK=$(echo "$PROJECTS_LINK" | tr -d '[:space:]')
  CONFIG_LINK=$(echo "$CONFIG_LINK" | tr -d '[:space:]')
  NEW_MODULE_CONFIG_LINK=$(echo "$NEW_MODULE_CONFIG_LINK" | tr -d '[:space:]')
  PATCH_CONFIG_LINK=$(echo "$PATCH_CONFIG_LINK" | tr -d '[:space:]')

  echo "URLs extracted from parameters:"
  echo "PROJECTS_LINK: '$PROJECTS_LINK'"
  echo "CONFIG_LINK: '$CONFIG_LINK'"
  echo "NEW_MODULE_CONFIG_LINK: '$NEW_MODULE_CONFIG_LINK'"
  echo "PATCH_CONFIG_LINK: '$PATCH_CONFIG_LINK'"
  echo "REPORT_LABEL: '$REPORT_LABEL'"

  echo "Validating PROJECTS_LINK..."
  validate_url "$PROJECTS_LINK"
  echo "Validating CONFIG_LINK..."
  validate_url "$CONFIG_LINK"
  echo "Validating NEW_MODULE_CONFIG_LINK..."
  validate_url "$NEW_MODULE_CONFIG_LINK"
  echo "Validating PATCH_CONFIG_LINK..."
  validate_url "$PATCH_CONFIG_LINK"

  if [[ -n "$PATCH_CONFIG_LINK" && -z "$CONFIG_LINK" ]]; then
    echo "Error: 'Diff Regression patch config' was provided in PR description," \
         "but 'Diff Regression config' is missing."
    echo "A patch config is the config used on the PR branch and requires a" \
         "base config to diff against."
    echo "Provide both parameters, or use only 'Diff Regression config'" \
         "if the same config should apply to both base and patch branches."
    exit 1
  fi

  ./.ci/append-to-github-output.sh "projects_link" "$PROJECTS_LINK"
  ./.ci/append-to-github-output.sh "config_link" "$CONFIG_LINK"
  ./.ci/append-to-github-output.sh "new_module_config_link" "$NEW_MODULE_CONFIG_LINK"
  ./.ci/append-to-github-output.sh "patch_config_link" "$PATCH_CONFIG_LINK"
  ./.ci/append-to-github-output.sh "report_label" "$REPORT_LABEL"
  ;;

# Adds upstream and forked remotes, then fetches both.
set-upstream)
  MAIN_REPO_GIT_URL="https://github.com/checkstyle/checkstyle.git"
  git remote add upstream "$MAIN_REPO_GIT_URL"
  git fetch upstream

  FORK_REPO_GIT_URL="https://github.com/$USER_LOGIN/checkstyle.git"
  git remote add forked "$FORK_REPO_GIT_URL"
  git fetch forked
  ;;

prepare-environment)
  mv .ci-temp/projects.properties ./.ci-temp/contribution/checkstyle-tester/
  mv .ci-temp/*.xml ./.ci-temp/contribution/checkstyle-tester/
  for i in 1 2 3 4 5; do
    if curl --fail-with-body -s "https://get.sdkman.io" | bash; then
      break
    fi
    echo "SDKMAN installation attempt $i failed, retrying in 15 seconds..."
    sleep 15s
  done
  # shellcheck disable=SC1091
  source "$HOME/.sdkman/bin/sdkman-init.sh"
  for i in 1 2 3 4 5; do
    if sdk install groovy; then
      break
    fi
    echo "Groovy installation attempt $i failed, retrying in 15 seconds..."
    sleep 15s
  done
  echo "$HOME/.sdkman/candidates/groovy/current/bin" >> "$GITHUB_PATH"
  ;;

generate-report)
  cd .ci-temp/contribution/checkstyle-tester
  bash
  REF="forked/$BRANCH"
  REPO="../../../../checkstyle"
  BASE_BRANCH="upstream/master"
  export MAVEN_OPTS="-Xmx5g"
  if [ -f new_module_config.xml ]; then
    warmupDiffGroovy -r "$REPO" -p "$REF" -pc new_module_config.xml -m single\
      -l projects.properties -xm "-Dcheckstyle.failsOnError=false"\
      --allowExcludes
    groovy diff.groovy -r "$REPO" -p "$REF" -pc new_module_config.xml -m single\
      -l projects.properties -xm "-Dcheckstyle.failsOnError=false"\
      --allowExcludes
  elif [ -f patch_config.xml ]; then
    warmupDiffGroovy -r "$REPO" -b "$BASE_BRANCH" -p "$REF" -bc diff_config.xml\
      -pc patch_config.xml -l projects.properties -xm "-Dcheckstyle.failsOnError=false"\
      --allowExcludes
    groovy diff.groovy -r "$REPO" -b "$BASE_BRANCH" -p "$REF" -bc diff_config.xml\
      -pc patch_config.xml -l projects.properties -xm "-Dcheckstyle.failsOnError=false"\
      --allowExcludes
  else
    warmupDiffGroovy -r "$REPO" -b "$BASE_BRANCH" -p "$REF" -c diff_config.xml\
      -l projects.properties -xm "-Dcheckstyle.failsOnError=false"\
      --allowExcludes
    groovy diff.groovy -r "$REPO" -b "$BASE_BRANCH" -p "$REF" -c diff_config.xml\
      -l projects.properties -xm "-Dcheckstyle.failsOnError=false"\
      --allowExcludes
  fi
  ;;

copy-report-to-aws-s3-bucket)
  TIME=$(date +%Y%H%M%S)
  FOLDER="${COMMIT_SHA}_$TIME"
  DIFF="./.ci-temp/contribution/checkstyle-tester/reports/diff"
  LINK="https://${AWS_BUCKET_NAME}.s3.${AWS_REGION}.amazonaws.com"
  aws s3 cp "$DIFF" "s3://${AWS_BUCKET_NAME}/diff/$FOLDER/" \
    --recursive --storage-class STANDARD_IA --quiet
  if [ -n "$LABEL" ]; then
    echo "$LABEL: " > .ci-temp/message
  fi
  echo "$LINK/diff/$FOLDER/index.html" >> .ci-temp/message
  ;;

process-local-repo-config-files)
  # Some properties and modules are explicitly added in the config files to prevent parser failures
  mkdir -p .ci-temp
  # Extract master branch config for the base diff_config
  git -C .ci-temp/checkstyle show upstream/master:"$CONFIG_LINK" > .ci-temp/diff_config.xml
  # Use PR branch config for the patch_config
  cp "$PATCH_CONFIG_LINK" .ci-temp/patch_config.xml

  # This module is added to remove parse failure messages from the report
  TW_MATCH='<module name="TreeWalker">'
  TW_MODULE1='<module name="SuppressionXpathSingleFilter">\n'
  TW_MODULE1+='      <property name="message" '
  TW_MODULE1+='value="Javadoc comment at column \\d+ has parse error"\/>\n'
  TW_MODULE1+='    <\/module>'
  sed -i "s/$TW_MATCH/$TW_MATCH\n    $TW_MODULE1/g" \
    .ci-temp/diff_config.xml
  sed -i "s/$TW_MATCH/$TW_MATCH\n    $TW_MODULE1/g" \
    .ci-temp/patch_config.xml

  setup_config_properties .ci-temp/diff_config.xml
  setup_config_properties .ci-temp/patch_config.xml

  yq ".projects = [.projects[] | select(.name == \"$PROJECT_NAME\")]" \
    "$PROJECTS_LINK" > .ci-temp/projects.yml
  ;;

process-local-repo-config-files-for-baseline-report)
  # Some properties and modules are explicitly added in the config files to prevent parser failures
  mkdir -p .ci-temp

  # Use PR branch config
  cp "$CONFIG_LINK" .ci-temp/baseline_config.xml

  setup_config_properties .ci-temp/baseline_config.xml

  yq ".projects = [.projects[] | select(.name == \"$PROJECT_NAME\")]" \
    "$PROJECTS_LINK" > .ci-temp/projects.yml
  ;;

*)
  echo "Unexpected argument: $1"
  sleep 5s
  false
  ;;

esac
